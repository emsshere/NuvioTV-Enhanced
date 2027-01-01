# RPC 8 source

This branch contains the TV app, profile-aware settings and the Android adapter used for RPC 8. The [standard edition](https://github.com/emsshere/NuvioTV-Enhanced/tree/enhanced) builds without Discord. The standard edition's manual Actions workflow targets its own package, so use the local target below for this branch.

## Local development

1. Set up JDK 21, the Android SDK and NDK, CMake 3.22.1, Rust with the aarch64-linux-android target, and cargo-ndk. Use your own Nuvio client configuration.
2. Obtain the Android Social SDK separately from Discord under its terms. Put the authorized AAR at `androidApp/discord_partner_sdk.aar` locally. No SDK archive, vendor headers or signing files are included here.
3. Replace the placeholder `APP = 0L` in [Bridge.java](./androidApp/src/main/java/app/presence/Bridge.java) with your application's numeric ID and set the matching `discord-0` callback scheme in [AndroidManifest.xml](./androidApp/src/main/AndroidManifest.xml). Keep credentials out of the app.
4. From the project root, run `bash gradlew -Pnuvio.android.distribution=full :androidApp:assembleFullDebug`. This ARM64 target has debugging disabled and produces an unsigned APK. Sign with your own local key for testing. A different signing certificate cannot update the installed RPC release.

The app version is 1.1.0-beta.13-rpc.8 (178). This source excludes the maintainer's registration details, credentials, private packaging workflow and separately licensed SDK. Check the [project license](./LICENSE) and [Discord Social SDK terms](https://support-dev.discord.com/hc/en-us/articles/30225844245271-Discord-Social-SDK-Terms) before distribution.
