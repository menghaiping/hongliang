# syntax=docker/dockerfile:1.7

FROM eclipse-temurin:17-jre

WORKDIR /app

ENV SPRING_APPLICATION_NAME=hl-service

RUN apt-get update \
    && apt-get install -y --no-install-recommends ffmpeg \
    && rm -rf /var/lib/apt/lists/*

RUN mkdir -p /app/plugins /app/seed-plugins

COPY hl-service.jar /app/app.jar
COPY yoao-plugin-system.jar yoao-plugin-customer.jar yoao-plugin-hl.jar /app/seed-plugins/
COPY --chmod=755 docker-entrypoint.sh /app/docker-entrypoint.sh

EXPOSE 9010

ENTRYPOINT ["/app/docker-entrypoint.sh"]
