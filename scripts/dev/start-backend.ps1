# Start backend microservices locally (requires JDK 17, infra running)
# Opens separate windows per service — run start-infra.ps1 first
$ErrorActionPreference = "Stop"
$Backend = Join-Path (Split-Path -Parent (Split-Path -Parent $PSScriptRoot)) "backend"
if (-not (Test-Path $Backend)) { throw "Backend folder not found: $Backend" }

$mvnw = Join-Path $Backend "mvnw.cmd"
$services = @(
  @{ Name = "discovery-server"; Delay = 0 },
  @{ Name = "config-server";    Delay = 15 },
  @{ Name = "api-gateway";      Delay = 30; Profile = "local" },
  @{ Name = "auth-service";     Delay = 45 },
  @{ Name = "product-service";  Delay = 50 }
)

Write-Host "LuxeCart backend — starting services in new windows..." -ForegroundColor Cyan
Write-Host "Ensure Postgres/Redis are up (scripts/dev/start-infra.ps1)" -ForegroundColor Yellow

foreach ($svc in $services) {
  $pl = $svc.Name
  $profile = if ($svc.Profile) { "-Dspring-boot.run.profiles=$($svc.Profile)" } else { "" }
  $cmd = "cd '$Backend'; Start-Sleep -Seconds $($svc.Delay); & '$mvnw' -pl $pl spring-boot:run $profile"
  Start-Process powershell -ArgumentList "-NoExit", "-Command", $cmd
  Write-Host "  -> $pl (delay $($svc.Delay)s)" -ForegroundColor Gray
}

Write-Host "`nGateway: http://localhost:8080 | Eureka: http://localhost:8761" -ForegroundColor Green
