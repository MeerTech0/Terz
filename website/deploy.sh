#!/bin/sh
set -eu

repo="https://github.com/MeerTech0/Terz.git"
release="https://github.com/MeerTech0/Terz/releases/download/v0.9.4"
workdir="$(mktemp -d)"
trap 'rm -rf "$workdir"' EXIT HUP INT TERM

git clone --depth 1 --branch main "$repo" "$workdir/source"
cp "$workdir/source/website/index.html" .
cp "$workdir/source/website/source-info.txt" .
cp "$workdir/source/website/updates.json" .
mkdir -p assets downloads
cp "$workdir/source/website/assets/terz-icon.png" assets/
cp "$workdir/source/website/assets/terz-mark.svg" assets/
curl -fsSL --retry 3 --max-time 180 "$release/Terz-v0.9.4.apk" -o downloads/Terz-v0.9.4.apk
curl -fsSL --retry 3 --max-time 180 "$release/Terz-source-v0.9.4.tar.gz" -o downloads/Terz-source-v0.9.4.tar.gz
printf '%s  %s\n' \
  '805bcb6178df588780ba21326046d1fbd15b2ac8ce7fa599c64b2da5717c2a65' 'downloads/Terz-v0.9.4.apk' \
  '8f28eb03322388ac940022a5fcf9bdd3f6c4eb9c56ee6ff24e29c8b71edc02fd' 'downloads/Terz-source-v0.9.4.tar.gz' \
  > downloads/SHA256SUMS
sha256sum -c downloads/SHA256SUMS
