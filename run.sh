#!/usr/bin/env bash
# Dùng: ./run.sh          (build, chạy server + 1 client)
#       ./run.sh server | client [host] | test
set -e
cd "$(dirname "$0")"

if [ "$1" = "test" ]; then ./mvnw -B test; exit; fi

./mvnw -B -q -DskipTests package
case "$(uname -s)" in MINGW*|MSYS*|CYGWIN*) SEP=';' ;; *) SEP=':' ;; esac
CP="target/classes${SEP}target/lib/*"

case "$1" in
  server) exec java --enable-native-access=ALL-UNNAMED -cp "$CP" server.ServerMain ;;
  client) exec java --enable-native-access=ALL-UNNAMED -cp "$CP" client.ClientMain "${2:-localhost}" ;;
  *)
    java --enable-native-access=ALL-UNNAMED -cp "$CP" server.ServerMain &
    SERVER_PID=$!
    trap 'kill $SERVER_PID 2>/dev/null' EXIT
    sleep 2
    java --enable-native-access=ALL-UNNAMED -cp "$CP" client.ClientMain
    ;;
esac
