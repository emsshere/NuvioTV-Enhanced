# Nuvio TV Enhanced

An unofficial Android TV port of [Nuvio Mobile Enhanced](https://github.com/luqmanfadlli/NuvioMobile-Enhanced) with remote controls, quick profile selection and optional Discord Rich Presence. Tested on NVIDIA Shield TV Pro (2019).

[Releases](https://github.com/emsshere/NuvioTV-Enhanced/releases) · [What's new in RPC 8](./showcase/RPC-8.md) · [Build instructions](./RPC-SOURCE.md) · [Report a bug](https://github.com/emsshere/NuvioTV-Enhanced/issues)

![Nuvio TV home screen with the current episode, ratings and Continue Watching](./showcase/home.jpg)

## Discord Rich Presence

Share what you're watching on the profile you choose. Friends can see the cover, playback progress, genres and episode title when available. **👀FindIt** opens the movie or series listing.

<img src="./showcase/discord.jpg" width="640" alt="Discord shows the episode name, genres, artwork, elapsed time and FindIt button">

1. In the **RPC edition**, open **Settings → Services → Integrations → Activity sharing → Discord Rich Presence**.
2. Select **Link with your phone** and approve the one-time code on Discord.
3. Turn on **Share on Discord** for this profile. Choose whether to show browsing and paused playback separately.

Other profiles have their own settings. A profile with sharing disabled doesn't publish activity. If you also use MireuTV, switch off its Nuvio sharing to avoid duplicate updates.

## Using the remote

| On your remote | What happens |
| --- | --- |
| Hold OK on Continue Watching for about a second | Open the actions menu while holding. Release without selecting the first item. |
| Left or Right from a stream | Switch between provider tabs. |
| Up or Down in the stream list | Move between sources. The white outline marks the focused control. |

## Install

Look for **RPC 8** under [Releases](https://github.com/emsshere/NuvioTV-Enhanced/releases). Choose the **arm64-v8a.apk** asset for Android TV 9 or newer with a 64-bit ARM operating system. Sideload it and open **Nuvio TV Enhanced RPC**. Bring your own sources.

RPC 8 uses `com.emsshere.nuvio.tv.rpc` and installs alongside the standard TV edition. The in-app updater still shows an older testing message. Use [GitHub Releases](https://github.com/emsshere/NuvioTV-Enhanced/releases) for updates.

## Source code

The default branch includes the RPC 8 app and its Discord integration. [Build RPC 8](./RPC-SOURCE.md) with your own Discord registration and a separately obtained Social SDK. For a build without Discord, use the [standard TV source](https://github.com/emsshere/NuvioTV-Enhanced/tree/ad04e4ef528cdef97b904086549ab355dc5de359).

## Credits

Thanks to **luqmanfadlli** for [Nuvio Mobile Enhanced](https://github.com/luqmanfadlli/NuvioMobile-Enhanced) and NuvioMedia for [Nuvio Mobile](https://github.com/NuvioMedia/NuvioMobile). This project is independent of [official Nuvio TV](https://github.com/NuvioMedia/NuvioTV). [GPL-3.0](./LICENSE)
