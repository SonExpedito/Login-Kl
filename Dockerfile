FROM debian:bookworm-slim

RUN apt-get update \
    && apt-get install -y --no-install-recommends ca-certificates \
    && rm -rf /var/lib/apt/lists/* \
    && useradd --system --no-create-home appuser

WORKDIR /app

COPY --chmod=755 target/login /app/login

USER appuser

EXPOSE 8083

ENTRYPOINT ["/app/login"]