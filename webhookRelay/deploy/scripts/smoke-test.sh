#!/usr/bin/env bash
set -euo pipefail

deploy_dir="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)"
repo_root="$(git -C "$deploy_dir" rev-parse --show-toplevel)"
env_file="$deploy_dir/.env"
fixture="$repo_root/webhookRelay/src/test/resources/fixtures/radarr-7.0.3.10918/grab.json"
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
	"${NTFY_TOPIC:-}" \
	"${NTFY_RELAY_TOKEN:-}" \
	"${NTFY_SUBSCRIBER_TOKEN:-}" \
	"${NTFY_AUTH_USERS:-}" \
	"${NTFY_AUTH_ACCESS:-}" \
	"${NTFY_AUTH_TOKENS:-}"; do
	if [[ -z "$value" || "$value" == *REPLACE_* ]]; then
		echo "Replace every REPLACE_* value in webhookRelay/deploy/.env before testing." >&2
		exit 1
	fi
done

compose=(docker compose --project-directory "$deploy_dir" --env-file "$env_file" --file "$deploy_dir/compose.yaml")
base_url="https://localhost:${HTTPS_HOST_PORT:-18443}"

mkdir -p "$runtime_dir"
"${compose[@]}" up --detach --build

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
	"${compose[@]}" logs --no-color --tail=80 caddy ntfy webhook-relay >&2 || true
	exit 1
fi

"${compose[@]}" cp caddy:/data/caddy/pki/authorities/local/root.crt "$ca_file"
curl --ipv4 --silent --show-error --fail --cacert "$ca_file" "$base_url/health/live" | grep -qx ok
curl --ipv4 --silent --show-error --fail --cacert "$ca_file" "$base_url/v1/health" | grep -q '"healthy"'

run_id="$(date +%s%N)"
payload_file="$(mktemp)"
response_file="$(mktemp)"
trap 'rm -f "$payload_file" "$response_file"' EXIT
sed "s/radarr-hash-001/smoke-$run_id/" "$fixture" >"$payload_file"

unauthorized_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
	--cacert "$ca_file" \
	--header 'Content-Type: application/json' \
	--data-binary "@$payload_file" \
	"$base_url/webhooks/radarr/main")
if [[ "$unauthorized_status" != 401 ]]; then
	echo "Expected unauthenticated webhook to return 401; received $unauthorized_status." >&2
	exit 1
fi

incorrect_credentials_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
	--cacert "$ca_file" \
	--user "$WEBHOOK_RADARR_MAIN_USERNAME:incorrect-test-password" \
	--header 'Content-Type: application/json' \
	--data-binary "@$payload_file" \
	"$base_url/webhooks/radarr/main")
if [[ "$incorrect_credentials_status" != 401 ]]; then
	echo "Expected invalid webhook credentials to return 401; received $incorrect_credentials_status." >&2
	exit 1
fi

accepted_status=$(curl --ipv4 --silent --show-error --output "$response_file" --write-out '%{http_code}' \
	--cacert "$ca_file" \
	--user "$WEBHOOK_RADARR_MAIN_USERNAME:$WEBHOOK_RADARR_MAIN_PASSWORD" \
	--header 'Content-Type: application/json' \
	--data-binary "@$payload_file" \
	"$base_url/webhooks/radarr/main")
if [[ "$accepted_status" != 202 ]]; then
	echo "Expected authenticated webhook to return 202; received $accepted_status." >&2
	exit 1
fi

anonymous_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
	--cacert "$ca_file" \
	"$base_url/$NTFY_TOPIC/json?poll=1")
if [[ "$anonymous_status" != 401 && "$anonymous_status" != 403 ]]; then
	echo "Expected anonymous ntfy read to be denied; received $anonymous_status." >&2
	exit 1
fi

anonymous_publish_status=$(curl --ipv4 --silent --show-error --output /dev/null --write-out '%{http_code}' \
	--cacert "$ca_file" \
	--header 'Content-Type: text/plain' \
	--data 'unauthorized test message' \
	"$base_url/$NTFY_TOPIC")
if [[ "$anonymous_publish_status" != 401 && "$anonymous_publish_status" != 403 ]]; then
	echo "Expected anonymous ntfy publish to be denied; received $anonymous_publish_status." >&2
	exit 1
fi

delivered=false
for _ in $(seq 1 20); do
	messages=$(curl --ipv4 --silent --show-error --fail --cacert "$ca_file" \
		--header "Authorization: Bearer $NTFY_SUBSCRIBER_TOKEN" \
		"$base_url/$NTFY_TOPIC/json?poll=1")
	if [[ "$messages" == *Arrival* ]]; then
		delivered=true
		break
	fi
	sleep 1
done
if [[ "$delivered" != true ]]; then
	echo "The authenticated webhook event did not appear in the authorized ntfy topic." >&2
	exit 1
fi

echo "PASS: TLS healthchecks, webhook authentication, ntfy ACL and event delivery."
