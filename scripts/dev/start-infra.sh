#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/../.." && pwd)"
cd "$ROOT"
echo "Starting LuxeCart infrastructure (Postgres, Redis)..."
docker compose -f docker/compose/docker-compose.infra.yml up -d
echo "Postgres: localhost:5432 | Redis: localhost:6379"
