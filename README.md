# Nuvio TV Enhanced

Browse with the D-pad, pick a source, and resume where you left off. This unofficial Android TV port of [Nuvio Mobile Enhanced](https://github.com/luqmanfadlli/NuvioMobile-Enhanced) by **luqmanfadlli** is designed around the NVIDIA Shield TV Pro (2019). Bring your own sources.

[Download a TV build](https://github.com/emsshere/NuvioTV-Enhanced/releases) · [What's new](./showcase/TV-Preview-2.md) · [Report an issue](https://github.com/emsshere/NuvioTV-Enhanced/issues)

## On the TV

![Nuvio TV home screen with episode information, ratings, and a focused Continue Watching card](./showcase/home.jpg)

| On your remote | What happens |
| --- | --- |
| Hold OK on a Continue Watching card for about a second | The actions menu opens while you hold. Release to keep it open. |
| Left or Right in the sources list | Switch providers. The highlighted tab shows which provider you're browsing. |
| Up or Down in the sources list | Move between streams. The white focus ring marks the current control. |

## Install

Choose the **arm64-v8a.apk** file under **Assets** on the [Releases page](https://github.com/emsshere/NuvioTV-Enhanced/releases) and sideload it on a TV running 64-bit ARM Android. The public package is `com.emsshere.nuvio.tv`. It installs separately from the RPC test app. Performance varies with the device, network and artwork cache.

## Discord Rich Presence preview

The optional [integration source](./integrations/discord/) shows how the active profile controls sharing. The **public APK does not include Discord sharing**. This capture is from the separate integration test.

<img src="./showcase/discord.jpg" alt="Discord preview with episode title, poster, playback progress and FindIt button" width="600">

## Credits

Based on [Nuvio Mobile](https://github.com/NuvioMedia/NuvioMobile) by NuvioMedia. This project is independent of [official Nuvio TV](https://github.com/NuvioMedia/NuvioTV). [GPL-3.0](./LICENSE)
