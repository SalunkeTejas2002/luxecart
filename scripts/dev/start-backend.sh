#!/usr/bin/env bash
# Sequential backend startup (single terminal). For parallel, use separate tmux panes.
set -euo pipefail
BACKEND="$(cd "$(dirname "$0")/../../backend" && pwd)"
cd "$BACKEND"

echo "Build once, then start each service in its own terminal:"
echo "  ./mvnw -pl discovery-server spring-boot:run"
echo "  ./mvnw -pl config-server spring-boot:run"
echo "  ./mvnw -pl api-gateway spring-boot:run -Dspring-boot.run.profiles=local"
echo "  ./mvnw -pl auth-service spring-boot:run"
echo "  ./mvnw -pl product-service spring-boot:run"
echo ""
echo "Or full Docker stack:"
echo "  docker compose -f docker/compose/docker-compose.dev.yml up --build"
