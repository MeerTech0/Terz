#!/bin/sh
set -eu

repo="https://github.com/MeerTech0/Terz.git"
release="https://github.com/MeerTech0/Terz/releases/download/v0.9.7"
workdir="$(mktemp -d)"
trap 'rm -rf "$workdir"' EXIT HUP INT TERM

git clone --depth 1 --branch main "$repo" "$workdir/source"
cp "$workdir/source/website/index.html" .
cp "$workdir/source/website/source-info.txt" .
cp "$workdir/source/website/updates.json" .
mkdir -p assets downloads
cp "$workdir/source/website/assets/terz-icon.png" assets/
cp "$workdir/source/website/assets/terz-mark.svg" assets/
curl -fsSL --retry 3 --max-time 300 "$release/Terz-v0.9.7.apk" -o downloads/Terz-v0.9.7.apk
curl -fsSL --retry 3 --max-time 300 "$release/terz-v0.9.7-source.zip" -o downloads/terz-v0.9.7-source.zip
printf '%s  %s\n' \
  '2f9bd6ed24209a966511320bc512a1f9a9883622ab22c07e6ea9c0e53705ef7b' 'downloads/Terz-v0.9.7.apk' \
  '0b410f6e14c9576746b55d6edff5758088b61ac35c5b4224cfebb6d32bb6a006' 'downloads/terz-v0.9.7-source.zip' \
  > downloads/SHA256SUMS
sha256sum -c downloads/SHA256SUMS
