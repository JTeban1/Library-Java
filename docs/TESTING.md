# Testing Guide - Library Management System

The integration test exercises the real Controller → Service → DAO → MySQL
flow: book creation, persistence, generated ID, ISBN, other fields and availability.
The guard tests require no database.

## Requirements

- JDK 17 or newer (including `javac`), Bash 4+ (Linux/macOS with Bash 4+ or WSL).
- For integration only: local Docker daemon, OpenSSL, access to pull the official
  `mysql:8.4` image. The script rejects TCP/SSH Docker endpoints.
- MySQL Connector/J 9.4.0 and JUnit console standalone 1.10.0. Their JARs are not
  checked into this repository. Download from Maven Central:

```bash
mkdir -p lib/mysql-connector-j-9.4.0 lib/junit/lib/junit5
curl --fail --location --output lib/mysql-connector-j-9.4.0/mysql-connector-j-9.4.0.jar \
  https://repo.maven.apache.org/maven2/com/mysql/mysql-connector-j/9.4.0/mysql-connector-j-9.4.0.jar
curl --fail --location --output lib/junit/lib/junit5/junit-platform-console-standalone-1.10.0.jar \
  https://repo.maven.apache.org/maven2/org/junit/platform/junit-platform-console-standalone/1.10.0/junit-platform-console-standalone-1.10.0.jar
```

Alternatively use local verified JARs with the `MYSQL_JAR` and `JUNIT_JAR`
environment variables.

## Run

```bash
# No database or Docker required; exercises fail-closed config validation.
bash run_integration_tests.sh --guards-only

# Full integration test; starts a fresh, disposable MySQL container.
bash run_integration_tests.sh
```

The runner compiles the application and tests into a temporary directory, runs
the guard tests, then starts a new MySQL container with a randomly named schema
(`library_db_test_<16 hex characters>`), a randomly generated root password
and a separate restricted `library_test` account. Root credentials never reach
Java. It publishes an automatically assigned port on IPv4 loopback only, waits
for readiness using the restricted account, and removes only that container
and its anonymous volume on exit. No existing database or volume is mounted.

The runner sets `test.mode=true` and supplies the generated port, schema and
test-user password through environment variables. The test helper constructs
the JDBC URL itself; it does not accept a supplied host, JDBC URL, root user,
or application database settings. Both the fixture connection and executable
DAO connection use the same validation. Missing or invalid configuration fails
before JDBC is invoked. The connection verifies the selected schema before
returning it.

Fixture setup creates tables in the fresh schema and fails if they already
exist. Between tests, rows are deleted in foreign-key order; the suite never
drops databases or tables, disables foreign-key checks, or uses root. The
runner keeps logs/build output in a temporary working directory. Do not run
the suite using an existing database or old test properties file.

## Troubleshooting

- **Missing JAR / javac:** follow the requirements above.
- **Docker unavailable:** run `--guards-only`; this does not exercise MySQL.
- **MySQL startup failure:** ensure the local Docker daemon is running and
  has enough disk/memory. Re-run the script; do not point tests at another DB.
- **Interrupted runner:** normal exits remove the container, including on
  INT/TERM. If the process was forcibly killed, identify the exact orphaned
  `library-java-test-...` container with `docker ps -a` and remove only that
  container after confirming it belongs to this test run.

Expected: six guard tests pass, and the full run additionally passes one book
integration test. A guard-only pass is not an integration-test pass.

## Security note

Never commit passwords or remote database connection examples. If a real
credential was previously committed, revoke/rotate it first; replacing the
current file cannot invalidate it or erase previous commits. See
[GitHub's guidance on sensitive data](https://docs.github.com/en/authentication/keeping-your-account-and-data-secure/removing-sensitive-data-from-a-repository).
