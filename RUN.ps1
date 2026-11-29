Set-Location -LiteralPath $PSScriptRoot

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Error "Maven 3.8 or later is required and must be available on PATH."
    exit 1
}

& mvn compile exec:exec
exit $LASTEXITCODE
