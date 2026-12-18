# AM-09: Synthetic FCM send (isolated prototype)

This procedure sends **one message**—an FCM data-only payload—to the Android prototype `com.dnfapps.arrmatey.fcmprototype`. It does not modify the normal ArrMatey app's sender or receiver, use webhooks or the homelab, or constitute an on-device transport test. Iván performs the Android steps manually; do not automate installation or sending in CI.

## Existing functionality and changes

The `:fcmPrototype` module already had a `FirebaseMessagingService`, a validator for `schema=am09.fcm.synthetic.v1` and `event_id`, a local test notification, and parser unit tests. The initial screen did not retrieve or display the token. This change adds local token display/copy (without logging or recording its value) and `tools/send_synthetic_fcm.py`, a one-request sender for the official HTTP v1 endpoint. The request body contains only `message.token`, `message.data`, and Android options; it does **not** include a `notification` field or visible text sent by FCM. The prototype posts the local notification after accepting the envelope.

## Local setup requirements — Iván

1. In Firebase/GCP, use a **test** project and register an Android app with the exact application ID `com.dnfapps.arrmatey.fcmprototype`. Enable the Firebase Cloud Messaging API in that project. The same project must be used for `google-services.json` and the send endpoint.
2. Download that test project's `google-services.json` and place it at `fcmPrototype/google-services.json` in the local repository copy. `.gitignore` already excludes this file and the root-level equivalent; do **not** remove the ignore rule, commit the file, or share it in chat. The Google Services plugin is applied to this module only when the file exists.
3. On a local machine with Android/Gradle and Python 3, build the prototype. Do not use release-signing credentials:

   ```bash
   ./gradlew :fcmPrototype:testDebugUnitTest :fcmPrototype:assembleDebug
   ```

4. Manually install and open `fcmPrototype/build/outputs/apk/debug/fcmPrototype-debug.apk` on Iván's phone. Grant notification permission if Android requests it. The screen retrieves the FCM token, displays it locally, and offers **Copy token**. Treat the token as a sensitive routing credential: do not paste it into an issue, PR, chat, logs, public screenshots, or shell history. Use it only at the script's hidden-input prompt, then clear it from the clipboard.
5. On a local machine, authenticate `gcloud` as an identity authorized to send FCM to the test project (for example, with `cloudmessaging.messages.create` permission), without downloaded JSON keys or repository secrets:

   ```bash
   gcloud auth login
   ```

   Run the sender from the repository root. `--project` takes the public Firebase/GCP project ID, not a credential. The script prompts for the phone's token using hidden input, generates a random `event_id`, and makes exactly one request. It does not retry automatically or print the device or OAuth token:

   ```bash
   python3 fcmPrototype/tools/send_synthetic_fcm.py --project TEST_PROJECT_ID
   ```

6. If FCM accepts the request, the script prints the `event_id` and returned message name. On the phone, verify that the local test notification arrived. Manually record send/receive times and the result without copying the token. Endpoint acceptance does not prove delivery to the device.

The equivalent payload is `data: {schema: "am09.fcm.synthetic.v1", event_id: "<unique-id>"}`, with Android high priority and an explicit `60s` TTL. The TTL is a configured condition for this attempt, **not** experimental confirmation of the device's actual delivery/expiration behavior. Do not run the script until the test project is configured and local authorization is in place.

## Troubleshooting and limitations

- If `fcmPrototype/google-services.json` is missing, the build may still complete, but Firebase Messaging will not have project configuration and the token will not be available. The screen will explain the problem; the local file must be registered for the package above.
- For authentication/permission errors (HTTP 401/403), Iván should check the active `gcloud` account, enabled API, and permission to send to the project. Do not put a service account, access token, or FCM token in the repository or chat.
- A token/project mismatch or invalid token will usually produce a target error. Verify that the prototype app and sender use the same Firebase project. The script makes one attempt and exits on error; it does not resend.
- No installation or physical device tests were performed as part of this work. No measurements or results are claimed for normal latency, Wi-Fi versus mobile data, TTL, or deduplication. Extended battery testing is out of scope by owner decision.

## Iván's checklist (complete after manual testing)

- [ ] Add the test Firebase project's `fcmPrototype/google-services.json` locally; confirm the package is `com.dnfapps.arrmatey.fcmprototype` and keep the file out of Git.
- [ ] Check `git status --ignored` to confirm the JSON is ignored before publishing changes.
- [ ] Build the APK and run the module unit tests; manually install/open it and grant notification permission.
- [ ] Copy the token on the phone; provide it only to the sender's hidden prompt using locally authorized `gcloud`; confirm FCM acceptance and notification receipt. Record the time, `event_id`, and evidence without the token.
- [ ] Run and document normal-latency, Wi-Fi/mobile-data, TTL/expiration, and duplicate-delivery tests separately. Do not infer these results from message acceptance.
- [ ] After sharing results, clear the token from the clipboard. If exposed, invalidate/rotate it by reinstalling or refreshing the app token as appropriate.
