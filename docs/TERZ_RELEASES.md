# Publishing Terz Android updates

Terz is distributed as a signed APK, not through Google Play. Android does not silently install sideloaded updates: people must confirm the installation.

## Existing installations

- The v0.9.3 build has its updater disabled. People with that version must download and install v0.9.4 once from https://terz-music.vercel.app/; the package ID and signing key are unchanged, so Android updates it in place and preserves app data.
- v0.9.4 and later check `https://terz-music.vercel.app/updates.json` when opened (with a two-hour cache). A newer release shows an in-app prompt and optionally a notification. Tapping it opens the APK download in a browser; Android asks for install confirmation.

## Every subsequent release

1. Keep `applicationId` as `com.terz.music`. Increment `versionCode` and set a numeric `versionName` such as `0.9.5` in `app/build.gradle.kts`.
2. Build `./gradlew :app:assembleFossRelease` with JDK 21 and Android SDK Platform 37. The Gradle release output is unsigned.
3. Sign the APK with **the same private Terz release keystore** used for v0.9.2 onward. Back it up securely. Never commit the keystore, password, access token, or `local.properties` to GitHub. Verify with `apksigner verify --verbose --print-certs` and confirm the signing certificate matches previous releases.
4. Publish the signed `Terz-vX.Y.Z.apk` **and** the complete modified GPL-3.0 source archive under the Terz site's `/downloads/` directory. Verify both public files and their SHA-256 hashes.
5. Update the website's download link and `updates.json` **last**. Set `latest.tag_name` to `vX.Y.Z`, include the APK's HTTPS URL and exact byte size in `assets`, and keep the previous release in `releases` for the changelog. The app only accepts APK URLs on `terz-music.vercel.app` under `/downloads/`.
6. Check the website, manifest, and APK links from a device. Test installing over the previous Terz version before announcing the release.

The source tree retains the GPL-3.0 license and original contributors' copyright notices. Terz Team is the maintainer of the Terz-specific changes.

Discord Rich Presence is disabled in public builds until Terz has its own Discord application ID. To re-enable it, set `TERZ_DISCORD_APP_ID` at build time and register `terzdiscord://oauth2/callback` with that Discord application.
