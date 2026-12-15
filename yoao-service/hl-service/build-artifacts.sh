#!/usr/bin/env bash
set -euo pipefail

# 将源码复制到一次性构建容器，排除历史产物和运行时数据。
tar -C /source --exclude='*/target' \
    --exclude='yoao-service/hl-service/.env.*' \
    --exclude='yoao-service/hl-service/plugins' \
    --exclude='yoao-service/hl-service/logs' \
    -cf - pom.xml yoao-base yoao-plugin yoao-service/pom.xml yoao-service/hl-service \
    | tar -xf -

mvn -B -DskipTests -Dmaven.test.skip=true \
    -Dmaven.repo.local=/root/.m2/repository \
    -Daether.syncContext.named.factory=file-lock \
    -Daether.syncContext.named.nameMapper=file-gav \
    -Daether.connector.requestTimeout=60000 \
    -pl yoao-service/hl-service,yoao-plugin/yoao-plugin-system,yoao-plugin/yoao-plugin-customer,yoao-plugin/yoao-plugin-hl \
    -am clean package

modules=(
    yoao-service/hl-service
    yoao-plugin/yoao-plugin-system
    yoao-plugin/yoao-plugin-customer
    yoao-plugin/yoao-plugin-hl
)

for module in "${modules[@]}"; do
    name="${module##*/}"
    jar="$module/target/$name-1.0.0-SNAPSHOT.jar"
    if [[ ! -s "$jar" ]]; then
        printf 'Missing or empty artifact: %s\n' "$jar" >&2
        exit 1
    fi
done

for module in "${modules[@]}"; do
    name="${module##*/}"
    cp -- "$module/target/$name-1.0.0-SNAPSHOT.jar" "/output/$name.jar"
done
