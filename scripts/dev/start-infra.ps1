# Start Postgres + Redis only (Docker)
$ErrorActionPreference = "Stop"
$Root = Split-Path -Parent (Split-Path -Parent $PSScriptRoot)
Set-Location $Root

Write-Host "Starting LuxeCart infrastructure (Postgres, Redis)..." -ForegroundColor Cyan
docker compose -f docker/compose/docker-compose.infra.yml up -d
Write-Host "Postgres: localhost:5432 | Redis: localhost:6379" -ForegroundColor Green
