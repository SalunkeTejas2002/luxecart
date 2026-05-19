# LuxeCart - Enterprise folder scaffold (structure only)
$root = Resolve-Path (Join-Path $PSScriptRoot "..\..")

$dirs = @(
  "docs/architecture", "docs/api/contracts", "docs/deployment",
  "docker/compose", "docker/images",
  "scripts/dev", "scripts/ci", ".github/workflows",
  "frontend/luxecart-web/public/assets/images",
  "frontend/luxecart-web/public/assets/icons",
  "frontend/luxecart-web/src/app/providers",
  "frontend/luxecart-web/src/app/router/guards",
  "frontend/luxecart-web/src/app/router/routes",
  "frontend/luxecart-web/src/app/store/slices/auth",
  "frontend/luxecart-web/src/app/store/slices/cart",
  "frontend/luxecart-web/src/app/store/slices/catalog",
  "frontend/luxecart-web/src/app/store/slices/checkout",
  "frontend/luxecart-web/src/app/store/slices/orders",
  "frontend/luxecart-web/src/app/store/slices/ui",
  "frontend/luxecart-web/src/app/store/slices/user",
  "frontend/luxecart-web/src/app/store/slices/wishlist",
  "frontend/luxecart-web/src/app/store/middleware",
  "frontend/luxecart-web/src/app/hooks",
  "frontend/luxecart-web/src/components/ui",
  "frontend/luxecart-web/src/components/layout",
  "frontend/luxecart-web/src/components/product",
  "frontend/luxecart-web/src/components/cart",
  "frontend/luxecart-web/src/components/checkout",
  "frontend/luxecart-web/src/components/auth",
  "frontend/luxecart-web/src/components/common",
  "frontend/luxecart-web/src/components/admin",
  "frontend/luxecart-web/src/features/auth/components",
  "frontend/luxecart-web/src/features/auth/hooks",
  "frontend/luxecart-web/src/features/catalog/components",
  "frontend/luxecart-web/src/features/catalog/hooks",
  "frontend/luxecart-web/src/features/cart/components",
  "frontend/luxecart-web/src/features/checkout/components",
  "frontend/luxecart-web/src/features/orders/components",
  "frontend/luxecart-web/src/features/wishlist/components",
  "frontend/luxecart-web/src/features/reviews/components",
  "frontend/luxecart-web/src/layouts/customer",
  "frontend/luxecart-web/src/layouts/admin",
  "frontend/luxecart-web/src/layouts/auth",
  "frontend/luxecart-web/src/pages/public",
  "frontend/luxecart-web/src/pages/customer",
  "frontend/luxecart-web/src/pages/admin/dashboard",
  "frontend/luxecart-web/src/pages/admin/products",
  "frontend/luxecart-web/src/pages/admin/orders",
  "frontend/luxecart-web/src/pages/admin/users",
  "frontend/luxecart-web/src/pages/admin/inventory",
  "frontend/luxecart-web/src/pages/errors",
  "frontend/luxecart-web/src/services/api",
  "frontend/luxecart-web/src/services/http",
  "frontend/luxecart-web/src/services/auth",
  "frontend/luxecart-web/src/utils/constants",
  "frontend/luxecart-web/src/utils/helpers",
  "frontend/luxecart-web/src/utils/validators",
  "frontend/luxecart-web/src/styles", "frontend/luxecart-web/src/types", "frontend/luxecart-web/src/config",
  "frontend/luxecart-web/tests/unit", "frontend/luxecart-web/tests/integration", "frontend/luxecart-web/tests/e2e",
  "backend/parent",
  "backend/infrastructure/api-gateway/src/main/java/com/luxecart/gateway/config",
  "backend/infrastructure/api-gateway/src/main/java/com/luxecart/gateway/filter",
  "backend/infrastructure/api-gateway/src/main/java/com/luxecart/gateway/handler",
  "backend/infrastructure/api-gateway/src/main/resources",
  "backend/infrastructure/discovery-server/src/main/java/com/luxecart/discovery",
  "backend/infrastructure/discovery-server/src/main/resources",
  "backend/infrastructure/config-server/src/main/java/com/luxecart/config",
  "backend/infrastructure/config-server/src/main/resources/config",
  "backend/shared/common-lib/src/main/java/com/luxecart/common/dto",
  "backend/shared/common-lib/src/main/java/com/luxecart/common/exception",
  "backend/shared/common-lib/src/main/java/com/luxecart/common/util",
  "backend/shared/common-lib/src/main/java/com/luxecart/common/constants",
  "backend/shared/security-lib/src/main/java/com/luxecart/security/jwt",
  "backend/shared/security-lib/src/main/java/com/luxecart/security/config",
  "backend/shared/event-contracts/src/main/java/com/luxecart/events"
)

$services = @("auth","user","product","cart","order","payment","inventory","notification","review","wishlist")
$layers = @("controller","service/impl","repository","entity","dto/request","dto/response","mapper","config","security","exception","util","validation","client","event")

foreach ($svc in $services) {
  foreach ($layer in $layers) {
    $dirs += "backend/services/$svc-service/src/main/java/com/luxecart/$svc/$layer"
  }
  $dirs += "backend/services/$svc-service/src/main/resources/db/migration"
  $dirs += "backend/services/$svc-service/src/test/java/com/luxecart/$svc"
}

foreach ($rel in $dirs) {
  $path = Join-Path $root $rel
  New-Item -ItemType Directory -Force -Path $path | Out-Null
}

Get-ChildItem -Path $root -Recurse -Directory | ForEach-Object {
  $items = Get-ChildItem $_.FullName -Force -ErrorAction SilentlyContinue
  if (-not $items) {
    New-Item -ItemType File -Path (Join-Path $_.FullName ".gitkeep") -Force | Out-Null
  }
}

Write-Host "LuxeCart structure created at $root"
