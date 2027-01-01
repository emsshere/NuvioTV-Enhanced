# RPC 8 source

The [RPC 8 release](https://github.com/emsshere/NuvioTV-Enhanced/releases/tag/rpc-8) includes the Android TV app and Discord Rich Presence. The [release tag](https://github.com/emsshere/NuvioTV-Enhanced/tree/rpc-8) preserves the public source for this version.

Use the local build steps below for RPC 8. When dispatched on `enhanced`, the manual TV prerelease workflow builds the pinned [standard edition](https://github.com/emsshere/NuvioTV-Enhanced/tree/ad04e4ef528cdef97b904086549ab355dc5de359) without Discord.

## Local development

1. Set up JDK 21, the Android SDK and NDK, CMake 3.22.1, Rust with the aarch64-linux-android target, and cargo-ndk. Use your own Nuvio client configuration.
2. Obtain the Android Social SDK separately from Discord under its terms. Put the authorized AAR at `androidApp/discord_partner_sdk.aar` locally. No SDK archive, vendor headers or signing files are included here.
3. Replace the placeholder `APP = 0L` in [Bridge.java](./androidApp/src/main/java/app/presence/Bridge.java) with your application's numeric ID and set the matching `discord-0` callback scheme in [AndroidManifest.xml](./androidApp/src/main/AndroidManifest.xml). Keep credentials out of the app.
4. From the project root, run `bash gradlew -Pnuvio.android.distribution=full :androidApp:assembleFullDebug`. This ARM64 target has debugging disabled and produces an unsigned APK. Sign with your own local key for testing. A different signing certificate cannot update the installed RPC release.

The app version is 1.1.0-beta.13-rpc.8 (178). This source excludes the maintainer's registration details, credentials, private packaging workflow and separately licensed SDK. Check the [project license](./LICENSE) and [Discord Social SDK terms](https://support-dev.discord.com/hc/en-us/articles/30225844245271-Discord-Social-SDK-Terms) before distribution.

## Integration and profile checks

[DiscordTv.kt](./composeApp/src/commonMain/kotlin/com/nuvio/app/DiscordTv.kt) connects the TV interface to the Android driver. [Bridge.java](./androidApp/src/main/java/app/presence/Bridge.java) handles sharing preferences, playback details and FindIt. [PhoneLink.java](./androidApp/src/main/java/app/presence/PhoneLink.java) handles phone authorization. [SessionStore.java](./androidApp/src/main/java/app/presence/SessionStore.java) uses Android Keystore to protect each profile’s session. [presence.cpp](./androidApp/src/main/cpp/presence/presence.cpp) connects the driver to the Social SDK.

To check profile isolation, start playback on a profile with sharing turned on. Switch to a second profile with sharing turned off. Verify the previous activity disappears, stays hidden during playback and only returns when you switch back to an enabled profile. Keep account codes and session data out of bug reports.
