ARG BUILD_IMAGE=eclipse-temurin:21-jdk
ARG RUNTIME_IMAGE=eclipse-temurin:21-jre

FROM ${BUILD_IMAGE} AS build
WORKDIR /workspace
COPY . .
RUN ./gradlew --no-daemon :webhookRelay:installDist

FROM ${RUNTIME_IMAGE} AS runtime
RUN useradd --system --uid 10001 --no-create-home webhookrelay \
    && mkdir -p /var/lib/arrmatey \
    && chown 10001:10001 /var/lib/arrmatey
COPY --from=build --chown=10001:10001 /workspace/webhookRelay/build/install/webhookRelay /opt/webhookRelay
USER 10001:10001
WORKDIR /opt/webhookRelay
EXPOSE 8080
ENTRYPOINT ["/opt/webhookRelay/bin/webhookRelay"]
