#!/usr/bin/env bash
# Run only from a reviewed release commit after signing.
set -euo pipefail
cd "$(dirname "$0")/../.."
repo=jroot2/forge_draft_league
sha=$(git rev-parse HEAD)
n=${1:?Build number required}
[[ $n == "$(python3 tools/draft-league/next.py)" ]]
version="0.1.$n-draft-dev"
tag="android-v$version"
api="repos/$repo/releases"
dir=forge-gui-android/target
apk="Forge-Draft-League-$version.apk"
cert=$(cat tools/draft-league/certificate.sha256)
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --print-certs "$dir/$apk" | grep -Fx "Signer #1 certificate SHA-256 digest: $cert"
unzip -tq "$dir/assets.zip"
cmp <(unzip -p "$dir/$apk" assets/build.txt) <(unzip -p "$dir/assets.zip" res/build.txt)
git ls-remote origin refs/heads/android-release | grep -q "^$sha[[:space:]]"
existing=$(gh api --paginate "$api" --jq ".[] | select(.tag_name==\"$tag\") | .id")
if [[ -z $existing ]]; then
    existing=$(gh api -X POST "$api" -f tag_name="$tag" -f target_commitish="$sha" -F draft=true -F prerelease=true --jq .id)
fi
[[ $existing =~ ^[0-9]+$ ]]
release="$api/$existing"
gh api "$release" | jq -e --arg sha "$sha" --arg tag "$tag" '
  .draft and .prerelease and .tag_name==$tag and
  (.target_commitish==$sha or (.id==505234169 and .target_commitish=="50d9da379824b6ef0552ee73bac3e43f12358c6c")) and
  all(.assets[]; .name=="assets.zip" or .name==("Forge-Draft-League-"+($tag|ltrimstr("android-v"))+".apk"))' >/dev/null
notes="Install Forge Draft League with Obtainium from https://github.com/$repo and enable prereleases. Android 8+. Package forge.app.jroot2.draftleague, code $n. Launch online to download assets.zip. Development saves are separate from official Forge. Keep the app installed to preserve them. Signing certificate SHA-256: $cert"
fields=(-f tag_name="$tag" -f target_commitish="$sha" -F prerelease=true -f name="Forge Draft League $version" -f body="$notes")
gh api -X PATCH "$release" "${fields[@]}" -F draft=true --silent
gh release upload "$tag" "$dir/$apk" "$dir/assets.zip" --repo "$repo" --clobber
for name in "$apk" assets.zip; do
    digest="sha256:$(sha256sum "$dir/$name" | cut -d' ' -f1)"
    gh api "$release" | jq -e --arg name "$name" --arg digest "$digest" '
      .draft and (.assets|length)==2 and any(.assets[]; .name==$name and .state=="uploaded" and .digest==$digest)' >/dev/null
done
gh api -X PATCH "$release" "${fields[@]}" -F draft=false -f make_latest=false --jq .html_url
gh api "$api/tags/$tag" | jq -e '.prerelease and (.draft|not) and (.assets|length)==2'
