#!/usr/bin/env bash
# Refuse to sign a different application, a reused code or an unexpected signer.
set -euo pipefail
cd "$(dirname "$0")/../.."
n=${1:?Supply the Android build number}
[[ $n == "$(python3 tools/draft-league/next.py)" ]] || { echo "Stale build number"; exit 1; }
version=0.1.$n-draft-dev
id=forge.app.jroot2.draftleague
dir=forge-gui-android/target
bt="$ANDROID_HOME/build-tools/35.0.0"
keydir=${DRAFT_KEY_DIR:-/workspace/forge-release-signing}
cert=$(cat tools/draft-league/certificate.sha256)
actual=$(keytool -exportcert -alias draft -keystore "$keydir/draft.p12" -storepass:file "$keydir/password" | sha256sum | cut -d' ' -f1)
[[ $cert == "$actual" ]] || { echo "Unexpected signing key"; exit 1; }
files=("$dir"/forge-dev-android-*.apk)
[[ ${#files[@]} == 1 ]]
apk=${files[0]}
"$bt/aapt" dump badging "$apk" >"$dir/badging.txt"
grep -F "package: name='$id' versionCode='$n' versionName='$version'" "$dir/badging.txt"
grep -F "application-label:'Forge Draft League'" "$dir/badging.txt"
grep -F "launchable-activity: name='forge.app.Launcher'" "$dir/badging.txt"
"$bt/aapt" dump xmltree "$apk" AndroidManifest.xml >"$dir/manifest.txt"
for provider in SentryInitProvider SentryPerformanceProvider publicfileprovider; do
    grep 'android:authorities' "$dir/manifest.txt" | grep -F "\"$id.$provider\""
done
[[ $(grep -c 'android:authorities' "$dir/manifest.txt") == 3 ]]
"$bt/zipalign" -f -P 16 4 "$apk" "$dir/aligned.apk"
out="$dir/Forge-Draft-League-$version.apk"
"$bt/apksigner" sign --ks "$keydir/draft.p12" --ks-key-alias draft --ks-pass "file:$keydir/password" --out "$out" "$dir/aligned.apk"
"$bt/zipalign" -c -P 16 4 "$out"
"$bt/apksigner" verify --verbose --print-certs "$out" >"$dir/verification.txt"
grep -F "Signer #1 certificate SHA-256 digest: $cert" "$dir/verification.txt"
grep -F 'Verified using v2 scheme (APK Signature Scheme v2): true' "$dir/verification.txt"
