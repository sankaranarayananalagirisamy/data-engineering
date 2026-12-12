#!/usr/bin/env bash
# Stop the stack and delete the Postgres data volume.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v docker-compose >/dev/null 2>&1; then
  echo "error: docker-compose is not on PATH (expected v1.29.x)." >&2
  exit 1
fi

docker-compose -p ansi-sql-hands-on -f docker-compose.yml down -v --remove-orphans
echo "Postgres stopped and data volume removed."
