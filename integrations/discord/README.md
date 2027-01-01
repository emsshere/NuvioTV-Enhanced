# Discord Rich Presence integration

For the complete RPC edition, see [RPC 8 source and setup](https://github.com/emsshere/NuvioTV-Enhanced/blob/rpc/cinema-8/RPC-SOURCE.md).

This directory contains the project's own Android adapter source for the separate integration preview. It is outside the public Android source sets. The standard TV APK has no Discord SDK, no account-linking screen and no activity publisher.

The TV UI exposes a `DiscordDriver` interface in [DiscordTv.kt](../../composeApp/src/commonMain/kotlin/com/nuvio/app/DiscordTv.kt). The Android activity looks for a driver at runtime. Without one, the TV skips activity sampling and hides the integration entry.

- `Bridge.java` handles profile changes, sharing preferences, playback metadata and the FindIt destination. The application ID is unset in this example.
- `PhoneLink.java` handles phone authorization. `SessionStore.java` stores the linked session under the active profile using Android Keystore.
- `presence.cpp` connects the adapter to the separately supplied Social SDK.

The adapter requires a separately licensed Discord Social SDK and your own application registration. No SDK files, credentials, signing material or private packaging scripts are included. Keep credentials and session data out of source control and bug reports.

For testing, switch from a sharing profile to a second profile with sharing disabled. Check that the previous activity disappears, stays hidden during playback, and only returns when an enabled profile is active again.
