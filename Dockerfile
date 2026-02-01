FROM maven:3.9.12-eclipse-temurin-21 AS app-builder

WORKDIR /workspace

COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN ./mvnw -B -ntp dependency:go-offline

COPY src src
RUN ./mvnw -B -ntp -DskipTests package

FROM ubuntu:24.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update && \
    apt-get install -y --no-install-recommends ca-certificates curl gnupg && \
    curl -fsSL https://deb.nodesource.com/setup_20.x | bash - && \
    apt-get update && \
    apt-get install -y --no-install-recommends \
      nodejs \
      libreoffice-core \
      libreoffice-writer \
      libreoffice-calc \
      libreoffice-draw \
      poppler-utils \
      p7zip-full \
      ffmpeg \
      fontconfig \
      fonts-dejavu-core \
      fonts-noto \
      fonts-noto-cjk \
      python3 \
      python3-pip \
      unzip \
      zip \
      tar \
      bzip2 \
      libxrender1 \
      libxext6 \
      libgcrypt20 \
      openjdk-21-jre-headless && \
    apt-get clean && \
    rm -rf /var/lib/apt/lists/*

RUN mkdir -p /opt/app/.env
COPY .env/toolsworx-344a5-firebase-adminsdk-fbsvc-adde63d253.json /opt/app/.env/toolsworx-344a5-firebase-adminsdk-fbsvc-adde63d253.json
COPY --from=app-builder /workspace/target/toolsworx-backend-0.0.1-SNAPSHOT.jar /opt/app/toolsworx-backend-0.0.1-SNAPSHOT.jar

RUN cat <<'EOT' >/usr/local/bin/start-toolsworx.sh && chmod +x /usr/local/bin/start-toolsworx.sh
#!/bin/sh
set -e
# export SAL_USE_VCLPLUGIN=gen
exec java -jar /opt/app/toolsworx-backend-0.0.1-SNAPSHOT.jar
EOT

EXPOSE 8080

ENTRYPOINT ["/usr/local/bin/start-toolsworx.sh"]
