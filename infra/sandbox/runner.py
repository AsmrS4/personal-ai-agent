#!/usr/bin/env python3
"""Small authenticated Sandbox Runner. Run on a dedicated VM with Docker installed."""
import json
import os
import subprocess
import tempfile
import threading
import time
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from pathlib import Path

HOST = os.getenv("SANDBOX_HOST", "127.0.0.1")
PORT = int(os.getenv("SANDBOX_PORT", "8081"))
TOKEN = os.environ["SANDBOX_TOKEN"]
WORKSPACE_ID = os.environ["SANDBOX_WORKSPACE_ID"]
WORKSPACE_ROOT = Path(os.environ["SANDBOX_WORKSPACE_ROOT"]).resolve(strict=True)
IMAGE = os.getenv("SANDBOX_IMAGE", "personal-agent-powershell:7")
CONTAINER_UID = os.getenv("SANDBOX_CONTAINER_UID", "10001")
CONTAINER_GID = os.getenv("SANDBOX_CONTAINER_GID", "10001")
MAX_TIMEOUT = int(os.getenv("SANDBOX_MAX_TIMEOUT", "30"))
MAX_SCRIPT_BYTES = 64_000
MAX_OUTPUT_BYTES = 20_000


def consume_limited(stream, target: dict, key: str) -> None:
    """Drain a child-process pipe while retaining at most MAX_OUTPUT_BYTES."""
    kept = bytearray()
    truncated = False
    while True:
        chunk = stream.read(4096)
        if not chunk:
            break
        remaining = MAX_OUTPUT_BYTES - len(kept)
        if remaining > 0:
            kept.extend(chunk[:remaining])
        if len(chunk) > remaining:
            truncated = True
    text = kept.decode("utf-8", errors="replace")
    if truncated:
        text += "\n[output truncated]"
    target[key] = text


class Handler(BaseHTTPRequestHandler):
    server_version = "PersonalAgentSandbox/1.0"

    def send_json(self, status: int, payload: dict):
        body = json.dumps(payload).encode("utf-8")
        self.send_response(status)
        self.send_header("Content-Type", "application/json; charset=utf-8")
        self.send_header("Content-Length", str(len(body)))
        self.end_headers()
        self.wfile.write(body)

    def do_POST(self):
        if self.path != "/internal/sandbox/execute":
            self.send_json(404, {"error": "not found"})
            return
        if self.headers.get("Authorization") != f"Bearer {TOKEN}":
            self.send_json(401, {"error": "unauthorized"})
            return
        try:
            length = int(self.headers.get("Content-Length", "0"))
            if length <= 0 or length > MAX_SCRIPT_BYTES + 4096:
                self.send_json(413, {"error": "invalid request size"})
                return
            request = json.loads(self.rfile.read(length))
            if request.get("workspaceId") != WORKSPACE_ID:
                self.send_json(403, {"error": "workspace is not allowed"})
                return
            script = request.get("script", "")
            if not isinstance(script, str) or not script.strip():
                self.send_json(400, {"error": "script is empty"})
                return
            if len(script.encode("utf-8")) > MAX_SCRIPT_BYTES:
                self.send_json(413, {"error": "script too large"})
                return
            timeout = max(1, min(int(request.get("timeoutSeconds", MAX_TIMEOUT)), MAX_TIMEOUT))
            execution_id = str(uuid.uuid4())
            container_name = "personal-agent-" + execution_id[:12]
            started = time.monotonic()

            with tempfile.TemporaryDirectory(prefix="personal-agent-sandbox-") as temp_dir:
                temp = Path(temp_dir)
                script_path = temp / "script.ps1"
                os.chmod(temp, 0o755)
                script_path.write_text(script, encoding="utf-8")
                script_path.chmod(0o444)

                command = [
                    "docker", "run", "--name", container_name,
                    "--network", "none", "--read-only",
                    "--memory", "512m", "--cpus", "1",
                    "--pids-limit", "64", "--cap-drop", "ALL",
                    "--security-opt", "no-new-privileges",
                    "--user", f"{CONTAINER_UID}:{CONTAINER_GID}",
                    "--env", "HOME=/tmp",
                    "--tmpfs", "/tmp:rw,noexec,nosuid,size=32m",
                    "--mount", f"type=bind,src={WORKSPACE_ROOT},dst=/workspace",
                    "--mount", f"type=bind,src={script_path},dst=/job/script.ps1,readonly",
                    "--workdir", "/workspace", IMAGE,
                    "-NoLogo", "-NoProfile", "-NonInteractive", "-File", "/job/script.ps1"
                ]

                timed_out = False
                exit_code = 1
                captured = {}
                process = subprocess.Popen(
                    command, stdout=subprocess.PIPE, stderr=subprocess.PIPE
                )
                stdout_thread = threading.Thread(
                    target=consume_limited, args=(process.stdout, captured, "stdout"), daemon=True
                )
                stderr_thread = threading.Thread(
                    target=consume_limited, args=(process.stderr, captured, "stderr"), daemon=True
                )
                stdout_thread.start()
                stderr_thread.start()
                try:
                    exit_code = process.wait(timeout=timeout)
                except subprocess.TimeoutExpired:
                    timed_out = True
                    subprocess.run(["docker", "kill", container_name],
                                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=5)
                    try:
                        process.wait(timeout=5)
                    except subprocess.TimeoutExpired:
                        process.kill()
                        process.wait()
                    exit_code = 124
                finally:
                    subprocess.run(["docker", "rm", "-f", container_name],
                                   stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, timeout=5)
                    stdout_thread.join(timeout=5)
                    stderr_thread.join(timeout=5)

                payload = {
                    "exitCode": exit_code,
                    "stdout": captured.get("stdout", ""),
                    "stderr": captured.get("stderr", ""),
                    "timedOut": timed_out,
                    "executionTimeMs": int((time.monotonic() - started) * 1000)
                }
                self.send_json(200, payload)
        except Exception as exc:
            self.send_json(500, {"error": str(exc)})

    def log_message(self, fmt, *args):
        print("%s - %s" % (self.address_string(), fmt % args), flush=True)


if __name__ == "__main__":
    ThreadingHTTPServer((HOST, PORT), Handler).serve_forever()
