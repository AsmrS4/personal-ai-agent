$ErrorActionPreference = 'Stop'

Set-Location (Split-Path -Parent $PSScriptRoot)

Write-Host '1. starting PostgreSQL & LiteLLM...'

docker compose up -d postgres litellm

if ($LASTEXITCODE -ne 0) {
    throw 'Error while Docker Compose starting'
}

Write-Host '2. Check virtual LLM-key...'

& .\scripts\ensure-lite-llm-key.ps1

if ($LASTEXITCODE -ne 0) {
    throw 'LLM-key checking failed'
}

Write-Host '3. Run Java-app...'

& .\scripts\run-app.ps1