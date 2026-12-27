# Building BlockPort for Android

## Requirements

- JDK 17 or newer
- Android SDK Platform 35
- Android NDK 27.0.12077973
- CMake 3.22.1

Install the SDK components with:

```bash
sdkmanager "platforms;android-35" "ndk;27.0.12077973" "cmake;3.22.1"
```

Set `ANDROID_HOME` or create `local.properties` in the repository root:

```properties
sdk.dir=/path/to/Android/Sdk
```

## Build

```bash
./gradlew :app:assembleDebug
```

The debug APK is written to:

```
app/build/outputs/apk/debug/app-debug.apk
```

The debug build uses a separate application ID (`com.brener2009.blockport.debug`) and an Android debug signing key. It is suitable for testing, not for publishing as a production release.

## Current scope

This fork hands off to the separately installed official Minecraft Bedrock app. It does not bundle Minecraft, execute the Java runtime, or currently convert Millida's custom Java cosmetics to Bedrock resource packs. See [README.md](README.md).
