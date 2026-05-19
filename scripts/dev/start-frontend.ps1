# Start LuxeCart React frontend (Vite dev server)
$ErrorActionPreference = "Stop"
$Frontend = Join-Path (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)) "frontend\luxecart-web"
if (-not (Test-Path $Frontend)) { throw "Frontend not found: $Frontend" }

if (-not (Test-Path (Join-Path $Frontend ".env"))) {
  Copy-Item (Join-Path $Frontend ".env.example") (Join-Path $Frontend ".env")
  Write-Host "Created .env from .env.example" -ForegroundColor Yellow
}

Set-Location $Frontend
if (-not (Test-Path "node_modules")) {
  Write-Host "Installing npm dependencies..." -ForegroundColor Cyan
  npm install
}

Write-Host "Starting Vite dev server..." -ForegroundColor Cyan
npm run dev
