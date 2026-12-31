#!/usr/bin/env bash
# Package the same card scripts and resources as the Android release.
set -euo pipefail
cd "$(dirname "$0")/../.."
out="$PWD/forge-gui-android/target"
stage=$(mktemp -d)
trap 'rm -rf "$stage"' EXIT
mkdir -p "$stage/res/cardsfolder"
tar -C forge-gui --exclude=res/cardsfolder --exclude='*.xcf' -cf - res | tar -C "$stage" -xf -
(cd forge-gui/res/cardsfolder && zip -q1r "$stage/res/cardsfolder/cardsfolder.zip" . -x cardsfolder.zip)
cp forge-gui/LICENSE.txt forge-gui/release-files/{CONTRIBUTORS,INSTALLATION,ISSUES}.txt "$stage/"
cp "$out/classes/assets/build.txt" "$stage/res/"
(cd "$stage" && zip -q1r assets.zip res *.txt)
unzip -tq "$stage/assets.zip"
mv "$stage/assets.zip" "$out/"
