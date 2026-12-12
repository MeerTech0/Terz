#!/bin/sh
set -eu

repo="https://github.com/MeerTech0/Terz.git"
release="https://github.com/MeerTech0/Terz/releases/download/v0.9.5"
workdir="$(mktemp -d)"
trap 'rm -rf "$workdir"' EXIT HUP INT TERM

git clone --depth 1 --branch main "$repo" "$workdir/source"
cp "$workdir/source/website/index.html" .
cp "$workdir/source/website/source-info.txt" .
cp "$workdir/source/website/updates.json" .
mkdir -p assets downloads
cp "$workdir/source/website/assets/terz-icon.png" assets/
cp "$workdir/source/website/assets/terz-mark.svg" assets/
curl -fsSL --retry 3 --max-time 180 "$release/Terz-v0.9.5.apk" -o downloads/Terz-v0.9.5.apk
curl -fsSL --retry 3 --max-time 180 "$release/Terz-source-v0.9.5.tar.gz" -o downloads/Terz-source-v0.9.5.tar.gz
printf '%s  %s\n' \
  '2340c9f6fe56b9e61cf8dd70317ddfca280d081ba4cf0d28506bc61203a62b28' 'downloads/Terz-v0.9.5.apk' \
  'c20998627b50c17a26cbf3ab700e58eed9a42b55c6833507ec55fa62848fa14f' 'downloads/Terz-source-v0.9.5.tar.gz' \
  > downloads/SHA256SUMS
sha256sum -c downloads/SHA256SUMS
