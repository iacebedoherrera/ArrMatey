#!/usr/bin/env bash
set -euo pipefail

deploy_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
env_file="$deploy_dir/.env"
ntfy_image="${NTFY_IMAGE:-binwiederhier/ntfy:v2.38.4}"
project_name="${COMPOSE_PROJECT_NAME:-arrmatey-ntfy-ci-${GITHUB_RUN_ID:-local}}"

random_password() {
	python3 -c 'import secrets; print(secrets.token_hex(24))'
}

hash_password() {
	local password="$1"
	printf '%s\n%s\n' "$password" "$password" | docker run --rm --interactive "$ntfy_image" user hash
}

generate_token() {
	docker run --rm "$ntfy_image" token generate | tr -d '\r\n'
}

webhook_password="$(random_password)"
relay_password_hash="$(hash_password "$(random_password)")"
subscriber_password_hash="$(hash_password "$(random_password)")"
relay_token="$(generate_token)"
subscriber_token="$(generate_token)"
topic="arrmatey-ci-${GITHUB_RUN_ID:-local}"

umask 077
cat >"$env_file" <<EOF
COMPOSE_PROJECT_NAME=$project_name
NTFY_IMAGE=$ntfy_image
CADDY_IMAGE=caddy:2.11.9-alpine
NTFY_PUBLIC_URL=https://localhost:18443
HTTPS_HOST_PORT=18443
TAILSCALE_PROXY_PORT=18080
NTFY_CACHE_DURATION=72h
WEBHOOK_EVENT_RETENTION_DAYS=30
WEBHOOK_INSTANCES=radarr:main
WEBHOOK_RADARR_MAIN_USERNAME=arrmatey-integration
WEBHOOK_RADARR_MAIN_PASSWORD=$webhook_password
NTFY_TOPIC=$topic
NTFY_RELAY_TOKEN=$relay_token
NTFY_SUBSCRIBER_TOKEN=$subscriber_token
NTFY_AUTH_USERS='webhook-relay:$relay_password_hash:user,ivan:$subscriber_password_hash:user'
NTFY_AUTH_ACCESS='webhook-relay:$topic:write,ivan:$topic:read'
NTFY_AUTH_TOKENS='webhook-relay:$relay_token:relay,ivan:$subscriber_token:mobile'
EOF

chmod 600 "$env_file"
echo "Wrote isolated smoke-test credentials to $env_file"
