# Release APK signing

Release signing is configured through the ignored, local `key.properties` file in the repository root. The file is not present in this checkout, so no release signing credentials have been supplied and no signed release APK has been produced.

After the owner provides a keystore and its credentials, create `key.properties` locally with these fields:

```properties
storeFile=path/to/owner-provided-keystore.jks
storePassword=owner-provided-store-password
keyAlias=owner-provided-key-alias
keyPassword=owner-provided-key-password
```

Use the owner-provided values only. Keep `key.properties` and the keystore out of Git. `storeFile` is resolved relative to the repository root.

Build the release APK with:

```powershell
.\gradlew :app:assembleRelease
```

The expected output is `app/build/outputs/apk/release/app-release.apk`. Verify its signature with the Android SDK's `apksigner verify --verbose --print-certs` command before delivery. Without all four local properties, Gradle leaves the release variant unsigned; do not describe that artifact as a signed release.

The debug APK is signed with the local debug key for development installation. It is not the signed release deliverable.
