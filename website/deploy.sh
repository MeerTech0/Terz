#!/bin/sh
set -eu

repo="https://github.com/MeerTech0/Terz.git"
release="https://github.com/MeerTech0/Terz/releases/download/v0.9.6"
workdir="$(mktemp -d)"
trap 'rm -rf "$workdir"' EXIT HUP INT TERM

git clone --depth 1 --branch main "$repo" "$workdir/source"
cp "$workdir/source/website/index.html" .
cp "$workdir/source/website/source-info.txt" .
cp "$workdir/source/website/updates.json" .
mkdir -p assets downloads
cp "$workdir/source/website/assets/terz-icon.png" assets/
cp "$workdir/source/website/assets/terz-mark.svg" assets/
curl -fsSL --retry 3 --max-time 300 "$release/Terz-v0.9.6.apk" -o downloads/Terz-v0.9.6.apk
curl -fsSL --retry 3 --max-time 300 "$release/terz-v0.9.6-source.zip" -o downloads/terz-v0.9.6-source.zip
printf '%s  %s\n' \
  '01462d94052d3ccb4c1bd3211e161d18fde2617ccf922b1b4ce57767dafc95a9' 'downloads/Terz-v0.9.6.apk' \
  '6158e8cbfba618bfe9aa9560de544cdceeedae1d7ceece5538972594c7a9ce04' 'downloads/terz-v0.9.6-source.zip' \
  > downloads/SHA256SUMS
sha256sum -c downloads/SHA256SUMS
