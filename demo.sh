#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
if [ ! -f secret.env ]; then
  umask 077
  {
    echo "POSTGRES_PASSWORD=$(openssl rand -hex 20)"
    echo "RABBITMQ_DEFAULT_PASS=$(openssl rand -hex 20)"
    echo "JWT_SECRET=$(openssl rand -hex 32)"
  } > secret.env
fi
bash gradlew -I gradle/demo.gradle --max-workers=2 bootJar
docker compose -f compose.demo.yaml up -d --build
echo "App: http://localhost:8080/api/   Demo mail: http://localhost:8025/"
