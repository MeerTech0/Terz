<div align="center">
  <img src="assets/terz-icon.png" width="128" alt="Terz icon" />
  <h1>Terz</h1>
  <p>Your music, one beautiful place.</p>
</div>

Terz is a GPL-3.0 Android music app maintained by **Terz Team**. Discover music with optional Spotify-powered recommendations and playlists, then listen through YouTube Music.

## Download

Get the signed Android APK and complete modified source at **[terz-music.vercel.app](https://terz-music.vercel.app/#download)**. Terz requires Android 8.0 or newer and is not on Google Play. Android may ask you to allow installation from your browser or files app.

## Features

- Spotify-powered discovery, search, and library integration (optional account login)
- YouTube Music playback, background listening, queues, and offline downloads
- Playlists, lyrics, local music, and audio controls
- Dark, light, dynamic-color, and selectable frosted Glass themes

## Updates

The v0.9.3 build does not check for updates. Install v0.9.4 from the Terz website once; because the package ID and signing certificate are unchanged, Android upgrades it without clearing app data. From v0.9.4 onward, Terz checks its own release feed and offers an update prompt. Android always requires confirmation before installing a sideloaded APK—updates are **not** silently installed.

For future releases, increment `versionCode`, keep `applicationId` as `com.terz.music`, and sign with the **same private Terz release key**. Never upload the signing key or password. See [release instructions](docs/TERZ_RELEASES.md).

## Build from source

Install JDK 21 and Android SDK Platform 37, then run:

```sh
./gradlew :app:assembleFossRelease
```

The Gradle release output is unsigned. Sign it with your own release key before installing or distributing it.

## License and credits

Terz is licensed under [GPL-3.0](LICENSE). Terz Team maintains the Terz-specific work. Original copyright and contributor notices remain in the source; see [NOTICE](NOTICE.md) and the [source notes](https://terz-music.vercel.app/source-info.txt).

Terz is independent and is not affiliated with Spotify, Google, YouTube, Qobuz, or their affiliates. Third-party services may change or become unavailable.
