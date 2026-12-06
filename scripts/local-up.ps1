$ErrorActionPreference = "Stop"
if (!(Test-Path ".env")) { Copy-Item ".env.example" ".env"; Write-Host "Review .env and replace sample credentials." }
docker compose up --build
