#!/bin/sh
set -e

mkdir -p /app/plugins
if [ -d /app/seed-plugins ]; then
  cp -n /app/seed-plugins/*.jar /app/plugins/ 2>/dev/null || true
fi

exec java ${JAVA_OPTS} -jar /app/app.jar --spring.profiles.active=${SPRING_PROFILES_ACTIVE:-prod}
