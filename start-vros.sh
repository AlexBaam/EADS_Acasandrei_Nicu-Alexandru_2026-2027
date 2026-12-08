#!/usr/bin/env bash
# =====================================================================================
# Starts the whole VROS system in the right order:
#   1. checks: JDK 17, Docker, PostgreSQL on localhost:5432
#   2. docker compose up -d      (Keycloak :8180, Kafka :9092, Kafka UI :8085)
#   3. waits until Kafka really answers
#   4. starts VehicleRegulationProject  -> waits until http://localhost:8080 answers
#      (VROS runs Flyway and creates the Kafka requests topic)
#   5. starts OptimizationWorker        -> waits until it has joined its consumer group
#   6. keeps running and shows the logs; Ctrl+C stops both applications
#
# Usage:   ./start-vros.sh            normal start
#          ./start-vros.sh --stop-docker   also stop the Docker containers on Ctrl+C
#          WORKER_SOLVER_SIMULATEDDELAYMS=4000 ./start-vros.sh
#                                     demo mode: every job takes ~4 s, so progress bars and
#                                     parallel solving are visible (env vars reach both apps)
# Logs:    logs/vros.log, logs/worker.log
# =====================================================================================
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
VROS_DIR="$ROOT/VehicleRegulationProject"
WORKER_DIR="$ROOT/OptimizationWorker"
LOG_DIR="$ROOT/logs"
VROS_LOG="$LOG_DIR/vros.log"
WORKER_LOG="$LOG_DIR/worker.log"
STOP_DOCKER=false
[[ "${1:-}" == "--stop-docker" ]] && STOP_DOCKER=true

# Default JDK 17 location on this machine; override with: JAVA_HOME=/other/jdk ./start-vros.sh
DEFAULT_JDK17="$HOME/.jdks/ms-17.0.21.0.2"

VROS_PID=""
WORKER_PID=""
exec 3>&1   # fd 3 = the real terminal, so messages inside silenced checks still show up

green()  { printf '\033[32m%s\033[0m\n' "$*"; }
yellow() { printf '\033[33m%s\033[0m\n' "$*"; }
red()    { printf '\033[31m%s\033[0m\n' "$*"; }
step()   { printf '\n\033[1;36m▶ %s\033[0m\n' "$*"; }

port_open() { (exec 3<>"/dev/tcp/$1/$2") 2>/dev/null; }

# wait_for <description> <timeout seconds> <command...>
wait_for() {
  local what="$1" timeout="$2"; shift 2
  local start=$SECONDS
  printf '  waiting for %s ' "$what"
  until "$@" >/dev/null 2>&1; do
    if (( SECONDS - start >= timeout )); then
      echo; red "  ✗ $what not ready after ${timeout}s"; return 1
    fi
    printf '.'; sleep 2
  done
  echo; green "  ✓ $what ready ($((SECONDS - start))s)"
}

# Stops an application started with setsid: kills the whole process group (mvnw + java)
stop_app() {
  local name="$1" pid="$2"
  if [[ -n "$pid" ]] && kill -0 "$pid" 2>/dev/null; then
    echo "  stopping $name (pid $pid)"
    kill -TERM -- "-$pid" 2>/dev/null || true
    for _ in {1..15}; do kill -0 "$pid" 2>/dev/null || return 0; sleep 1; done
    kill -KILL -- "-$pid" 2>/dev/null || true
  fi
}

cleanup() {
  trap - INT TERM EXIT
  step "Shutting down"
  # stop the log followers started at the end of the script
  jobs -p | xargs -r kill 2>/dev/null || true
  stop_app "OptimizationWorker" "$WORKER_PID"   # reverse order of start
  stop_app "VROS" "$VROS_PID"
  if $STOP_DOCKER; then
    echo "  stopping Docker containers"
    (cd "$VROS_DIR" && docker compose stop) || true
  else
    yellow "  Docker containers keep running (stop them with: cd VehicleRegulationProject && docker compose stop)"
  fi
  green "  done"
}
trap cleanup INT TERM EXIT

# app_died <pid> <log> <name>: true (and prints the log tail) if the process has exited
app_died() {
  if ! kill -0 "$1" 2>/dev/null; then
    { echo; red "  ✗ $3 stopped unexpectedly. Last lines of $2:"; tail -n 30 "$2"; } >&3
    return 0
  fi
  return 1
}

# ------------------------------------------------------------------------------------
step "1/5 Checking prerequisites"

# java_major <jdk dir>: prints the major version of that JDK (e.g. 17), or nothing
java_major() {
  [[ -x "$1/bin/java" ]] || return 0
  "$1/bin/java" -version 2>&1 | head -n1 | sed -E 's/.*version "([0-9]+).*/\1/'
}

# The system default may be a newer JDK (e.g. 27), so look for a JDK 17 in the usual places
# instead of trusting JAVA_HOME / PATH blindly. First match wins.
MAVENRC_JDK=""
[[ -f "$HOME/.mavenrc" ]] && MAVENRC_JDK=$(sed -nE 's/^(export )?JAVA_HOME=["'\'']?([^"'\'']*)["'\'']?.*/\2/p' "$HOME/.mavenrc" | tail -n1)
JDK17=""
for candidate in "${JAVA_HOME:-}" "$MAVENRC_JDK" "$DEFAULT_JDK17" \
                 "$HOME"/.jdks/*17* /usr/lib/jvm/*17* "$HOME"/.sdkman/candidates/java/17*; do
  [[ -n "$candidate" ]] || continue
  if [[ "$(java_major "$candidate")" == "17" ]]; then JDK17="$candidate"; break; fi
done
if [[ -z "$JDK17" ]]; then
  red "  ✗ No JDK 17 found (JAVA_HOME is ${JAVA_HOME:-unset}; Lombok fails on newer compilers)."
  echo "    Run with: JAVA_HOME=/path/to/jdk-17 ./start-vros.sh"
  exit 1
fi
export JAVA_HOME="$JDK17"
export PATH="$JAVA_HOME/bin:$PATH"
green "  ✓ Java 17 ($JAVA_HOME)"

command -v docker >/dev/null || { red "  ✗ docker not found"; exit 1; }
docker info >/dev/null 2>&1 || { red "  ✗ Docker daemon is not running"; exit 1; }
green "  ✓ Docker"

if port_open localhost 5432; then
  green "  ✓ PostgreSQL on localhost:5432"
else
  red "  ✗ PostgreSQL is not reachable on localhost:5432 – start it first (e.g. sudo systemctl start postgresql)"
  exit 1
fi

for port in 8080; do
  if port_open localhost "$port"; then
    red "  ✗ port $port is already in use – is VROS already running?"; exit 1
  fi
done

mkdir -p "$LOG_DIR"

# ------------------------------------------------------------------------------------
step "2/5 Starting infrastructure (Keycloak, Kafka, Kafka UI)"
(cd "$VROS_DIR" && docker compose up -d)

kafka_ready() {
  docker exec vros-kafka /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:9092
}
wait_for "Kafka" 90 kafka_ready
wait_for "Keycloak" 120 curl -sf http://localhost:8180/realms/vros \
  || yellow "  Keycloak is not ready yet – VROS still starts (Keycloak tokens work once it is up)"

# ------------------------------------------------------------------------------------
step "3/5 Starting VehicleRegulationProject (log: logs/vros.log)"
: > "$VROS_LOG"
( cd "$VROS_DIR" && exec setsid ./mvnw -q spring-boot:run ) >"$VROS_LOG" 2>&1 &
VROS_PID=$!

vros_ready() {
  app_died "$VROS_PID" "$VROS_LOG" "VROS" && exit 1
  curl -s -o /dev/null http://localhost:8080/
}
wait_for "VROS on http://localhost:8080" 240 vros_ready

# ------------------------------------------------------------------------------------
step "4/5 Starting OptimizationWorker (log: logs/worker.log)"
: > "$WORKER_LOG"
( cd "$WORKER_DIR" && exec setsid ./mvnw -q spring-boot:run ) >"$WORKER_LOG" 2>&1 &
WORKER_PID=$!

worker_ready() {
  app_died "$WORKER_PID" "$WORKER_LOG" "OptimizationWorker" && exit 1
  grep -q "optimization-workers: partitions assigned" "$WORKER_LOG"
}
wait_for "worker to join consumer group 'optimization-workers'" 180 worker_ready

# ------------------------------------------------------------------------------------
step "5/5 Everything is running"
cat <<EOF
  VROS API      http://localhost:8080
  Swagger UI    http://localhost:8080/swagger-ui.html
  Live jobs     http://localhost:8080/live/optimization.html   (WebSocket/STOMP)
  Keycloak      http://localhost:8180/admin   (admin / admin)
  Kafka UI      http://localhost:8085
  Logs          logs/vros.log  logs/worker.log

  Press Ctrl+C to stop VROS and the worker.
  Showing both logs below ([vros] / [worker]):
EOF

# Follow both logs with a prefix, until Ctrl+C or until one application exits
tail -n 0 -F "$VROS_LOG"   2>/dev/null | sed -u 's/^/[vros]   /' &
tail -n 0 -F "$WORKER_LOG" 2>/dev/null | sed -u 's/^/[worker] /' &

while kill -0 "$VROS_PID" 2>/dev/null && kill -0 "$WORKER_PID" 2>/dev/null; do
  sleep 2
done
red "One of the applications stopped – see the logs above."
