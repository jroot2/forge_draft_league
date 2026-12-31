#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/../.."
n=${1:?Supply the next positive Android build number}
[[ $n =~ ^[1-9][0-9]{0,8}$ ]] || exit 2
args=()
if [[ -n ${F:-} ]]; then args+=(-gs "$F/google.xml"); export HOME="$F/home"; fi
mvn "${args[@]}" -B -ntp -P android-dev-build -pl forge-gui-android -am clean package \
    -Dmaven.test.skip=true -Dandroid.sdk.path="$ANDROID_HOME" -Dandroid.buildToolsVersion=35.0.0 \
    -Dapp.id.dev=forge.app.jroot2.draftleague '-Dapp.label.dev=Forge Draft League' \
    -Dsnapshot-version="0.1.$n-draft" -Dandroid.manifest.versionCodeUpdateFromVersion=false \
    -Dandroid.manifest.versionName="0.1.$n-draft-dev" -Dandroid.manifestMerger.versionCode="$n" -Dandroid.manifest.versionCode="$n"
