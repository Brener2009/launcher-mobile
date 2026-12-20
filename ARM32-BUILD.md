# ARMv7 / 32-bit compatibility

This fork is configured to package both `arm64-v8a` and `armeabi-v7a` native libraries in the debug APK. Its runtime-selection code uses the separate ARM32 manifest at `manifest-armeabi-v7a.json`.

**Important limitation:** this does not provide the full modern Java runtime set on 32-bit Android. The repository's runtime component sources declare an ARMv7 OpenJDK 8 runtime, while the newer Java runtimes come from the ARM64 runtime pack. This means an ARMv7 device may install and open the launcher, but modern Minecraft versions that require Java 17 or newer are not guaranteed to run. The APK must be tested on a real 32-bit device.

## Build

The GitHub Actions workflow builds one debug APK containing both ARM ABIs:

```bash
./gradlew --no-daemon --stacktrace -Pmillida.abis=arm64-v8a,armeabi-v7a :app:assembleDebug
```

Artifact: `landscape-launcher-arm64-arm32-debug-apk`.

The APK is debug-signed and uses the debug application ID `net.millida.launcher.debug`; it is a test build, not the official signed release.
