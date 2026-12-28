#!/usr/bin/env bash
set -euo pipefail

deploy_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
repo_root="$(git -C "$deploy_dir" rev-parse --show-toplevel)"
env_file="$deploy_dir/.env"
runtime_dir="$deploy_dir/runtime"
ca_file="$runtime_dir/caddy-root.crt"

if [[ ! -f "$env_file" ]]; then
	echo "Create webhookRelay/deploy/.env from .env.example and set test-only credentials." >&2
	exit 1
fi

set -a
# shellcheck disable=SC1090
source "$env_file"
set +a

for value in \
	"${WEBHOOK_RADARR_MAIN_USERNAME:-}" \
	"${WEBHOOK_RADARR_MAIN_PASSWORD:-}" \
	"${WEBHOOK_SONARR_MAIN_USERNAME:-}" \
	"${WEBHOOK_SONARR_MAIN_PASSWORD:-}" \
	"${FCM_PROJECT_ID:-}" \
	"${FCM_SERVICE_ACCOUNT_FILE:-}" \
	"${FCM_INSTALLATION_ENROLLMENT_KEY:-}" \
	"${FCM_TOKEN_ENCRYPTION_KEY:-}"; do
	if [[ -z "$value" || "$value" == *REPLACE_* ]]; then
		echo "Replace every REPLACE_* value in webhookRelay/deploy/.env before testing." >&2
		exit 1
	fi
done
if [[ ! -r "$FCM_SERVICE_ACCOUNT_FILE" ]]; then
	echo "The configured FCM service-account file is not readable." >&2
	exit 1
fi

compose=(docker compose --project-directory "$deploy_dir" --env-file "$env_file" --file "$deploy_dir/compose.yaml")
base_url="https://localhost:${HTTPS_HOST_PORT:-18443}"

mkdir -p "$runtime_dir"
if ! "${compose[@]}" up --detach --build; then
	echo "The Compose stack did not start cleanly; collecting container status and logs." >&2
	"${compose[@]}" ps --all >&2 || true
	"${compose[@]}" logs --no-color --tail=80 webhook-relay fcm-egress-proxy caddy >&2 || true
	exit 1
fi

ready=false
for _ in $(seq 1 45); do
	if curl --ipv4 --insecure --silent --show-error --fail "$base_url/health/live" >/dev/null; then
		ready=true
		break
	fi
	sleep 1
done
if [[ "$ready" != true ]]; then
	echo "The TLS endpoint did not become ready." >&2
	"${compose[@]}" ps --all >&2
	"${compose[@]}" logs --no-color --tail=80 caddy webhook-relay >&2 || true
	exit 1
fi

"${compose[@]}" cp caddy:/data/caddy/pki/authorities/local/root.crt "$ca_file"
curl --ipv4 --silent --show-error --fail --cacert "$ca_file" "$base_url/health/live" | grep -qx ok

fcm_registration_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
	--cacert "$ca_file" \
	--request POST \
	"$base_url/fcm/installations")
if [[ "$fcm_registration_status" != 401 ]]; then
	echo "Expected the proxied FCM installation route without enrollment credentials to return 401; received $fcm_registration_status." >&2
	exit 1
fi

run_id="$(date +%s%N)"
payload_file="$(mktemp)"
response_file="$(mktemp)"
trap 'rm -f "$payload_file" "$response_file"' EXIT

post_webhook() {
	local source="$1"
	local username="$2"
	local password="$3"
	local fixture="$4"
	local marker="$5"
	local payload_marker="$6"
	local endpoint="$base_url/webhooks/$source/main"
	sed "s/$marker/$payload_marker/" "$fixture" >"$payload_file"

	local unauthorized_status
	unauthorized_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
		--cacert "$ca_file" \
		--header 'Content-Type: application/json' \
		--data-binary "@$payload_file" \
		"$endpoint")
	if [[ "$unauthorized_status" != 401 ]]; then
		echo "Expected unauthenticated $source webhook to return 401; received $unauthorized_status." >&2
		exit 1
	fi

	local incorrect_credentials_status
	incorrect_credentials_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
		--cacert "$ca_file" \
		--user "$username:incorrect-test-password" \
		--header 'Content-Type: application/json' \
		--data-binary "@$payload_file" \
		"$endpoint")
	if [[ "$incorrect_credentials_status" != 401 ]]; then
		echo "Expected invalid $source webhook credentials to return 401; received $incorrect_credentials_status." >&2
		exit 1
	fi

	local accepted_status
	accepted_status=$(curl --ipv4 --silent --show-error --output "$response_file" --write-out '%{http_code}' \
		--cacert "$ca_file" \
		--user "$username:$password" \
		--header 'Content-Type: application/json' \
		--data-binary "@$payload_file" \
		"$endpoint")
	if [[ "$accepted_status" != 202 ]]; then
		echo "Expected authenticated $source webhook to return 202; received $accepted_status." >&2
		exit 1
	fi

	local duplicate_status
	duplicate_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
		--cacert "$ca_file" \
		--user "$username:$password" \
		--header 'Content-Type: application/json' \
		--data-binary "@$payload_file" \
		"$endpoint")
	if [[ "$duplicate_status" != 200 ]]; then
		echo "Expected duplicate $source webhook to return 200; received $duplicate_status." >&2
		exit 1
	fi
}

post_webhook radarr "$WEBHOOK_RADARR_MAIN_USERNAME" "$WEBHOOK_RADARR_MAIN_PASSWORD" \
	"$repo_root/webhookRelay/src/test/resources/fixtures/radarr-7.0.3.10918/grab.json" \
	"radarr-hash-001" "smoke-radarr-$run_id"
post_webhook sonarr "$WEBHOOK_SONARR_MAIN_USERNAME" "$WEBHOOK_SONARR_MAIN_PASSWORD" \
	"$repo_root/webhookRelay/src/test/resources/fixtures/sonarr-4.0.20.3014/grab.json" \
	"sonarr-hash-001" "smoke-sonarr-$run_id"

echo "PASS: TLS health, FCM installation route, webhook authentication, Radarr/Sonarr intake and duplicate handling. FCM device delivery was not tested."
