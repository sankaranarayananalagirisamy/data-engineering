#!/usr/bin/env bash
# Stop the stack. Named volume (and your data) is kept.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v docker-compose >/dev/null 2>&1; then
  echo "error: docker-compose is not on PATH (expected v1.29.x)." >&2
  exit 1
fi

docker-compose -p ansi-sql-hands-on -f docker-compose.yml down
echo "Postgres stopped. Data volume was kept; use ./clean.sh to wipe it."
