#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")"
repo="$(pwd -P)"
mode="${1:-}"
if [[ $# -gt 1 || ( -n "$mode" && "$mode" != "--guards-only" ) ]]; then
  echo "Usage: $0 [--guards-only]" >&2
  exit 2
fi

for tool in java javac; do
  command -v "$tool" >/dev/null || { echo "JDK 17+ required: missing $tool" >&2; exit 1; }
done
mysql_jar="${MYSQL_JAR:-$repo/lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar}"
junit_jar="${JUNIT_JAR:-$repo/lib/junit/lib/junit5/junit-platform-console-standalone-1.10.0.jar}"
for jar in "$mysql_jar" "$junit_jar"; do
  [[ -r "$jar" ]] || { echo "Missing dependency: $jar (see docs/TESTING.md)" >&2; exit 1; }
done
mysql_jar="$(cd "$(dirname "$mysql_jar")" && pwd -P)/$(basename "$mysql_jar")"
junit_jar="$(cd "$(dirname "$junit_jar")" && pwd -P)/$(basename "$junit_jar")"

tmp="$(mktemp -d)"
container=""
cleanup() {
  if [[ -n "$container" ]]; then
    if ! docker rm -f -v "$container" >/dev/null 2>&1; then
      echo "Could not confirm cleanup; inspect the exact container $container." >&2
    fi
  fi
  rm -rf "$tmp"
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

mkdir -p "$tmp/classes"
mapfile -d '' sources < <(find "$repo/src" "$repo/tests" -type f -name '*.java' -print0)
javac --release 17 -encoding UTF-8 -cp "$mysql_jar:$junit_jar" -d "$tmp/classes" "${sources[@]}"

# Run with an isolated working directory so audit files cannot affect the repo.
cd "$tmp"
unset LIBRARY_TEST_DB_PORT LIBRARY_TEST_DB_SCHEMA LIBRARY_TEST_DB_PASSWORD
java -jar "$junit_jar" execute --class-path "$tmp/classes:$mysql_jar" \
  --select-class config.LocalTestDatabaseTest --fail-if-no-tests
[[ "$mode" == "--guards-only" ]] && exit 0

for tool in docker openssl; do
  command -v "$tool" >/dev/null || { echo "Missing $tool; integration test was not run." >&2; exit 1; }
done
# Respect an explicitly selected local daemon, never SSH/TCP Docker hosts.
endpoint=""
if [[ -n "${DOCKER_CONTEXT:-}" ]]; then
  endpoint="$(docker context inspect --format '{{.Endpoints.docker.Host}}' "$DOCKER_CONTEXT")"
elif [[ -n "${DOCKER_HOST:-}" ]]; then
  endpoint="$DOCKER_HOST"
else
  endpoint="$(docker context inspect --format '{{.Endpoints.docker.Host}}' "$(docker context show)")"
fi
case "$endpoint" in
  unix:///*|npipe:////./pipe/*) ;;
  *) echo "Use a local Docker daemon (Unix socket or named pipe)." >&2; exit 1 ;;
esac
unset DOCKER_CONTEXT
export DOCKER_HOST="$endpoint"
docker info >/dev/null
suffix="$(openssl rand -hex 8)"
export LIBRARY_TEST_DB_SCHEMA="library_db_test_$suffix"
export LIBRARY_TEST_DB_PASSWORD="$(openssl rand -hex 24)"
# Root password is random, never given to Java. Container-local user has
# privileges only on the newly created test schema.
export MYSQL_ROOT_PASSWORD="$(openssl rand -hex 24)"
export MYSQL_PASSWORD="$LIBRARY_TEST_DB_PASSWORD"
container="$(docker run -d --rm --name "library-java-test-$suffix" \
  --publish 127.0.0.1::3306 \
  --env MYSQL_ROOT_PASSWORD --env MYSQL_PASSWORD \
  --env MYSQL_DATABASE="$LIBRARY_TEST_DB_SCHEMA" --env MYSQL_USER=library_test \
  mysql:8.4)"
unset MYSQL_ROOT_PASSWORD MYSQL_PASSWORD

# Docker assigns an unused loopback port. No bind mounts or named DB volumes.
binding="$(docker port "$container" 3306/tcp)"
[[ "$binding" =~ ^127\.0\.0\.1:([0-9]{1,5})$ ]] || {
  echo "Expected exactly one IPv4 loopback port binding." >&2; exit 1;
}
export LIBRARY_TEST_DB_PORT="${BASH_REMATCH[1]}"

# Wait for final TCP server and restricted user/schema, not temporary init.
export MYSQL_PWD="$LIBRARY_TEST_DB_PASSWORD"
ready=0
for ((i=0; i<90; i++)); do
  if docker exec --env MYSQL_PWD "$container" mysql --protocol=TCP \
      -h 127.0.0.1 -u library_test --database="$LIBRARY_TEST_DB_SCHEMA" \
      -e 'SELECT 1' >/dev/null 2>&1; then
    ready=1
    break
  fi
  sleep 2
done
unset MYSQL_PWD
[[ "$ready" == 1 ]] || { echo "Disposable MySQL did not become ready." >&2; exit 1; }

java -Dtest.mode=true -jar "$junit_jar" execute \
  --class-path "$tmp/classes:$mysql_jar" \
  --select-class integration.BookManagementIntegrationTest --fail-if-no-tests
