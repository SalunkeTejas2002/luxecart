# Start LuxeCart infrastructure locally (requires Maven on PATH and JDK 17)
# Run from repository root: .\scripts\dev\start-infra-local.ps1

$backendRoot = Resolve-Path (Join-Path $PSScriptRoot "..\..\backend")

Write-Host "LuxeCart infrastructure - start each service in order:" -ForegroundColor Cyan
Write-Host ""
Write-Host "1. Discovery Server (port 8761):" -ForegroundColor Yellow
Write-Host "   cd $backendRoot"
Write-Host "   mvn -pl infrastructure/discovery-server spring-boot:run"
Write-Host ""
Write-Host "2. Config Server (port 8888):" -ForegroundColor Yellow
Write-Host "   mvn -pl infrastructure/config-server spring-boot:run"
Write-Host ""
Write-Host "3. API Gateway (port 8080):" -ForegroundColor Yellow
Write-Host "   mvn -pl infrastructure/api-gateway spring-boot:run -Dspring-boot.run.profiles=local"
Write-Host ""
Write-Host "Eureka UI: http://localhost:8761" -ForegroundColor Green
Write-Host "Config test: http://localhost:8888/api-gateway/default" -ForegroundColor Green
Write-Host "Gateway health: http://localhost:8080/actuator/health" -ForegroundColor Green
