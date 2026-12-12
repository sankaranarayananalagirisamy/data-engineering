#!/usr/bin/env bash
# Start the local Postgres learning stack.
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if ! command -v docker-compose >/dev/null 2>&1; then
  echo "error: docker-compose is not on PATH (expected v1.29.x)." >&2
  exit 1
fi

COMPOSE=(docker-compose -p ansi-sql-hands-on -f docker-compose.yml)

echo "Starting Postgres..."
"${COMPOSE[@]}" up -d

echo "Waiting for Postgres to become healthy..."
for _ in $(seq 1 60); do
  status="$(docker inspect -f '{{if .State.Health}}{{.State.Health.Status}}{{end}}' ansi-sql-postgres 2>/dev/null || true)"
  if [[ "${status}" == "healthy" ]]; then
    echo
    echo "Postgres is ready."
    echo "  host:     localhost"
    echo "  port:     5432"
    echo "  user:     learner"
    echo "  password: learner"
    echo "  database: hands_on"
    echo
    echo "Connect:"
    echo "  docker-compose -p ansi-sql-hands-on -f docker-compose.yml exec postgres psql -U learner -d hands_on"
    echo "  psql postgresql://learner:learner@localhost:5432/hands_on"
    exit 0
  fi
  sleep 1
done

echo "error: Postgres did not become healthy in time. Check logs with:" >&2
echo "  docker-compose -p ansi-sql-hands-on -f ${SCRIPT_DIR}/docker-compose.yml logs postgres" >&2
exit 1
