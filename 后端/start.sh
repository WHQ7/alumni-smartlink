#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
exec java -jar target/alumni-platform-backend-1.0.0.jar "$@"
