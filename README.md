# BlockPort for Android

BlockPort is an independent GPL-3.0 fork of the Millida Android launcher, reworked as a lightweight entry point for the **official Minecraft Bedrock app on Android**.

## Current behavior

- Opens the Minecraft Bedrock app already installed on the phone (`com.mojang.minecraftpe`).
- Offers a Play Store hand-off when Bedrock is not installed.
- Uses the official Bedrock hand-off for Bedrock server links; the Java + ViaProxy path is not exposed.
- Does not show Millida onboarding or a Millida sign-in screen.
- Uses BlockPort name, cube icon, and a blue color palette.

Minecraft Bedrock remains a separate app. Its Microsoft/Xbox sign-in and multiplayer permissions are handled inside Minecraft, not by BlockPort.

## Cosmetics status

The original Millida wardrobe is built around a custom Java-side model renderer and Millida account-backed ownership/model endpoints. Those assets are **not automatically Bedrock resource packs**. This fork does not yet convert or synchronize Millida cosmetics into Bedrock. A future shared cosmetic feature must distribute Bedrock-compatible resource packs/add-ons to every participating client (or use a Bedrock server resource-pack flow where supported); this README does not claim that cross-player visibility is implemented.

## Build a debug APK

Requirements listed in `BUILDING.md`: JDK 17+, Android SDK Platform 35, NDK 27.0.12077973 and CMake 3.22.1.

```bash
./gradlew :app:assembleDebug
```

APK output:

```
app/build/outputs/apk/debug/app-debug.apk
```

A GitHub Actions workflow also builds and uploads a debug APK artifact for the `bedrock-first-rebrand` branch.

## License and notices

The source is licensed under GPL-3.0; see [LICENSE](LICENSE) and [THIRD-PARTY.md](THIRD-PARTY.md). This is an independent fork, not an official Millida, Minecraft, Mojang, or Microsoft application. Minecraft is a trademark of Mojang Synergies AB / Microsoft.
