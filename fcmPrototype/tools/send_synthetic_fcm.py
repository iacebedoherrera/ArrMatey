#!/usr/bin/env python3
"""Send exactly one AM-09 data-only message using the local gcloud identity."""

import argparse
import getpass
import json
import re
import subprocess
import sys
import urllib.error
import urllib.request
import uuid

SCHEMA = "am09.fcm.synthetic.v1"


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--project", required=True, help="Firebase/GCP project ID (not a credential)")
    parser.add_argument("--event-id", default=None, help="Optional test event ID; generated when omitted")
    args = parser.parse_args()

    if not re.fullmatch(r"[A-Za-z0-9:-]{1,256}", args.project):
        parser.error("invalid project ID")
    event_id = args.event_id or f"am09-{uuid.uuid4().hex[:12]}"
    if not re.fullmatch(r"[A-Za-z0-9_-]{1,64}", event_id):
        parser.error("event ID must match [A-Za-z0-9_-]{1,64}")

    token = getpass.getpass("Paste the prototype app's FCM token (input hidden): ").strip()
    if not token:
        print("No token supplied; nothing sent.", file=sys.stderr)
        return 2

    try:
        access_token = subprocess.run(
            ["gcloud", "auth", "print-access-token"],
            check=True,
            capture_output=True,
            text=True,
        ).stdout.strip()
    except FileNotFoundError:
        print("gcloud CLI not found; install/authenticate it locally first.", file=sys.stderr)
        return 2
    except subprocess.CalledProcessError as error:
        print(f"Could not get local gcloud access token (exit {error.returncode}).", file=sys.stderr)
        return 2
    if not access_token:
        print("gcloud returned an empty access token; nothing sent.", file=sys.stderr)
        return 2

    body = {
        "message": {
            "token": token,
            "data": {"schema": SCHEMA, "event_id": event_id},
            "android": {"priority": "HIGH", "ttl": "60s"},
        }
    }
    request = urllib.request.Request(
        f"https://fcm.googleapis.com/v1/projects/{args.project}/messages:send",
        data=json.dumps(body).encode("utf-8"),
        headers={
            "Authorization": f"Bearer {access_token}",
            "Content-Type": "application/json; charset=utf-8",
        },
        method="POST",
    )
    # Never print the request, registration token, or OAuth token.
    del access_token, token
    try:
        with urllib.request.urlopen(request, timeout=30) as response:
            result = json.loads(response.read().decode("utf-8"))
            print(f"FCM accepted one data-only test message; event_id={event_id}")
            if isinstance(result, dict) and isinstance(result.get("name"), str):
                print(f"FCM message name: {result['name']}")
            return 0
    except urllib.error.HTTPError as error:
        # Error response only; it does not contain our request body or token.
        print(f"FCM HTTP {error.code}: {error.read().decode('utf-8', errors='replace')}", file=sys.stderr)
        return 1
    except urllib.error.URLError as error:
        print(f"FCM request failed: {error.reason}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
