# Firebase Cloud Messaging build configuration

The Android release application uses Firebase Cloud Messaging with its registered
Firebase Android app.

The Firebase client configuration is intentionally not committed. Keep
`google-services.json` out of the public repository. To build the release
variant locally, place the Firebase Console download at:

```text
composeApp/src/release/google-services.json
```

The Google Services Gradle plugin reads this file for the release variant. The
debug variant uses a different application ID and is not registered; its Google
Services processing is disabled.

The current CI workflows do not provision this file. Before building or
distributing a release through CI, configure protected CI storage and a workflow
step that materializes the file at the path above. Do not commit the JSON or
print its contents in CI logs. Firebase App Distribution remains a separate
step and must not be started without explicit authorization.
