
$ErrorActionPreference = 'Stop'

$root = Split-Path -Parent $PSScriptRoot
$envPath = Join-Path $root '.env'
$baseUrl = 'http://localhost:4000'

if (!(Test-Path $envPath)) {
    throw ".env not found: $envPath"
}

# Read .env
$values = @{}
$lines = [System.Collections.Generic.List[string]]::new()

foreach ($line in Get-Content $envPath) {
    $lines.Add($line)

    $trimmed = $line.Trim()
    if ($trimmed -and !$trimmed.StartsWith('#') -and $trimmed.Contains('=')) {
        $pair = $trimmed.Split('=', 2)
        $values[$pair[0].Trim()] = $pair[1].Trim()
    }
}

$masterKey = $values['LITELLM_MASTER_KEY']
$existingKey = $values['LITELLM_API_KEY']

if ([string]::IsNullOrWhiteSpace($masterKey)) {
    throw 'LITELLM_MASTER_KEY not found in .env'
}

# Wait until LiteLLM is ready
$ready = $false

for ($i = 0; $i -lt 45; $i++) {
    try {
        Invoke-RestMethod `
            -Uri "$baseUrl/health" `
            -TimeoutSec 3 | Out-Null

        $ready = $true
        break
    }
    catch {
        Start-Sleep -Seconds 2
    }
}

if (!$ready) {
    throw 'LiteLLM no answer from localhost:4000'
}

$headers = @{
    Authorization = "Bearer $masterKey"
}

# Reuse existing key if it is still valid
if (![string]::IsNullOrWhiteSpace($existingKey) -and
    $existingKey -notlike '*change*' -and
    $existingKey -notlike '*placeholder*') {

    try {
        $encodedKey = [uri]::EscapeDataString($existingKey)

        Invoke-RestMethod `
            -Uri "$baseUrl/key/info?key=$encodedKey" `
            -Method GET `
            -Headers $headers `
            -TimeoutSec 15 | Out-Null

        Write-Host 'Existing LITELLM_API_KEY is valid.'
        Write-Host 'New key no need.'
        return
    }
    catch {
        $status = 0

        if ($_.Exception.Response -and $_.Exception.Response.StatusCode) {
            $status = [int]$_.Exception.Response.StatusCode
        }

        if ($status -notin @(400, 404)) {
            throw "Check failed. HTTP $status"
        }

        Write-Host 'Key not found. Creating new.'
    }
}

# Generate a new application key
$payload = @{
    models = @('agent-model')
    key_alias = 'personal-agent-app'
    key_type = 'llm_api'
} | ConvertTo-Json -Depth 5

$response = Invoke-RestMethod `
    -Uri "$baseUrl/key/generate" `
    -Method POST `
    -Headers $headers `
    -ContentType 'application/json' `
    -Body $payload `
    -TimeoutSec 30

$newKey = [string]$response.key

if ([string]::IsNullOrWhiteSpace($newKey)) {
    throw 'LiteLLM no answer.'
}

# Update .env
$updated = $false

for ($i = 0; $i -lt $lines.Count; $i++) {
    if ($lines[$i] -match '^\s*LITELLM_API_KEY\s*=') {
        $lines[$i] = "LITELLM_API_KEY=$newKey"
        $updated = $true
    }
}

if (!$updated) {
    $lines.Add("LITELLM_API_KEY=$newKey")
}

$encoding = [System.Text.UTF8Encoding]::new($false)

[System.IO.File]::WriteAllLines(
    $envPath,
    $lines.ToArray(),
    $encoding
)

Write-Host 'New LITELLM_API_KEY saved in .env.'
