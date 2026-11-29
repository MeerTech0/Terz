# Terz website

This folder contains the static landing page and `updates.json` release feed. Signed APKs and source archives are deliberately **not** committed to Git: they are published at `https://terz-music.vercel.app/downloads/` with the site deployment.

For each release, publish the signed APK and complete GPL-3.0 source archive as GitHub Release assets. Update the site links, `updates.json`, and the asset names and expected SHA-256 hashes in `deploy.sh`. The Vercel build runs `deploy.sh` to fetch both assets and verify them before the new site is promoted. Verify all public URLs before announcing the update. See [Terz release instructions](../docs/TERZ_RELEASES.md).

Do not upload the signing keystore, its password, API tokens, or `local.properties`.
