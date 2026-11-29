# Terz website

This folder contains the static landing page and `updates.json` release feed. Signed APKs and source archives are deliberately **not** committed to Git: they are published at `https://terz-music.vercel.app/downloads/` with the site deployment.

For each release, place the signed APK and complete modified GPL-3.0 source archive in `website/downloads/` locally, update the site links and `updates.json` with the exact APK size and SHA-256, and deploy them together to the existing Vercel project. Verify all public URLs before announcing the update. See [Terz release instructions](../docs/TERZ_RELEASES.md).

Do not upload the signing keystore, its password, API tokens, or `local.properties`.
