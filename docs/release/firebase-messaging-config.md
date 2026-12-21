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

The Firebase App Distribution workflow reads the protected Environment secret
`GOOGLE_SERVICES_JSON`, validates that it contains the release application, and
materializes the file at the path above only for the build. Configure that secret
in the `arrmatey-firebase-release` GitHub Environment before running the workflow.
The workflow removes the temporary file afterward and does not print its
contents. Never commit the JSON. Running the workflow distributes the release to
testers and must be explicitly authorized.
