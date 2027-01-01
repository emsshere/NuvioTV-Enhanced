## TV Preview 2 · Faster startup and remote navigation

**Download the arm64-v8a APK** under Assets for a 64-bit ARM Android TV device. This is the public TV package. You can install it alongside the separate RPC preview.

![Home screen showing the focused episode and Continue Watching row](./home.jpg)

### What's new

- **Startup and profiles.** The TV can show cached profiles while the rest of the app loads. When you select a profile, the other avatars move aside and the selected one zooms toward the center.
- **Continue Watching.** TV thumbnails use smaller image requests. The row preloads nearby cards and cancels outdated requests when you change direction.
- **Sources.** Press Left or Right from a stream to switch providers. The selected provider now limits the best-match recommendations. A darker background, clearer focus outlines and a resume indicator make the screen easier to read from the couch.

### Fixes

- Holding OK opens the actions menu after about one second. Releasing OK no longer immediately activates the first menu item.
- The focused control is easier to distinguish from the selected provider or recommended stream.
- Fixed startup ordering around automatic profile selection and refined the player options panel for TV remotes.

### Discord integration preview · source only

The separate test build shows cover art, genres, episode names, progress, paused playback and a **FindIt** link. Sharing is scoped to the signed-in profile. The public APK excludes the Discord runtime and sharing controls.

<img src="./discord.jpg" alt="Discord Rich Presence test showing episode details and a FindIt link" width="560">

[Report a problem](https://github.com/emsshere/NuvioTV-Enhanced/issues) with your TV model, Android version and the remote buttons you pressed. Please leave out personal details, account codes and playback URLs.
