#!/usr/bin/env bash
set -euo pipefail
FRONTEND="$(cd "$(dirname "$0")/../../frontend/luxecart-web" && pwd)"
cd "$FRONTEND"

if [[ ! -f .env ]]; then
  cp .env.example .env
  echo "Created .env from .env.example"
fi

if [[ ! -d node_modules ]]; then
  npm install
fi

npm run dev
