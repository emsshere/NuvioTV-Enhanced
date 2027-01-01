## Nuvio TV Enhanced · RPC 8

Built for Android TV remotes and tested on NVIDIA Shield TV Pro (2019). Download the **arm64-v8a.apk** asset for a 64-bit ARM device running Android TV 9 or newer. This edition installs separately from the standard TV app.

![Continue Watching on NVIDIA Shield TV](./home.jpg)

### What's new on TV

- The profile chooser can open from cached data while other content loads. Select a profile to bring its avatar forward as the others move aside.
- Continue Watching loads smaller thumbnails and preloads nearby cards. Rapid scrolling cancels outdated artwork requests.
- Press Left or Right from the source list to switch providers. Best match follows the selected provider. A darker background and clearer focus outlines help distinguish recommendations from the control you're on.

### Remote and navigation fixes

- Hold OK for about a second to open the actions menu. Releasing the button leaves the menu open.
- Fixed startup ordering around automatic profile selection and refined the player options panel.
- Improved focus handling in Discord settings when reconnecting and changing sharing options.

### Discord Rich Presence

<img src="./discord.jpg" alt="A Discord activity card with cover art, episode title, elapsed time and FindIt" width="600">

- Link with a phone. Sharing is opt-in per profile, with separate browsing and paused playback controls.
- Show movie or series artwork, up to three genres, episode names, playback progress and paused position when available.
- **👀FindIt** links to a catalog listing or a title search. The browsing card links to this project.

Open **Settings → Services → Integrations → Activity sharing → Discord Rich Presence** to get started. Disable duplicate Nuvio sharing in MireuTV if you use both apps.

### Installation notes

This is a preview. The package is `com.emsshere.nuvio.tv.rpc`. Existing Cinema 8 Fix users already have this build. Install future RPC updates manually from Releases. Performance varies by device and network. The optional Shield optimization used during testing runs on the individual device.

[Report an issue](https://github.com/emsshere/NuvioTV-Enhanced/issues) with your TV model, Android version and steps to reproduce it. Keep account codes and playback URLs private.
