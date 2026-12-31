# Android development releases

Use the GitHub source in Obtainium with https://github.com/jroot2/forge_draft_league and include prereleases. Filter tags with `^android-v0\.1\.[0-9]+-draft-dev$` and APK filenames with `^Forge-Draft-League-.*\.apk$`. Keep version code detection enabled. Open Forge Draft League with internet access for the first resource download. The app fetches assets.zip from its own release. Keep both files available.

The development package is `forge.app.jroot2.draftleague`. Its files are under the app-specific files directory in Forge/data and Forge/cache. Clearing data or uninstalling can delete them. Use in-place updates. Never use the upstream debug APK as an update. Do not copy upstream profile files with absolute paths into the development directory.

## Build and sign

Run from the repository root in the Forge cloud environment. Use a clean checkout and build only one release at a time. The key custodian must provide the original encrypted PKCS12 file draft.p12 (alias draft) and a private password file named password in a restricted directory specified by DRAFT_KEY_DIR. Keep both out of version control, release assets, logs and environment snapshots. Back them up separately in secure storage. Losing the key prevents in-place updates. The public certificate digest is pinned in tools/draft-league/certificate.sha256.

```bash
set -e
source /workspace/forge-tools/activate
n=$(python3 tools/draft-league/next.py)
tag="android-v0.1.$n-draft-dev"
xvfb-run -a bash tools/draft-league/build.sh "$n"
bash tools/draft-league/resources.sh
bash tools/draft-league/sign.sh "$n"
```

The version code is the highest published development tag number plus one. Never delete or reuse a tag. Do not change the app ID, signing certificate or tag naming scheme. Review the build output and test side-by-side installation and an update on a device with backed-up saves. Publish the exact source commit and both artifacts together as a prerelease. For a new release with no existing draft, use the following after confirming the source commit is on GitHub.

```bash
out=forge-gui-android/target
gh release create "$tag" --repo jroot2/forge_draft_league --target "$(git rev-parse HEAD)" \
  --prerelease --latest=false --title "Forge Draft League $tag" --notes-file "$NOTES_FILE" \
  "$out/Forge-Draft-League-0.1.$n-draft-dev.apk" "$out/assets.zip"
```

Verify GitHub reports prerelease true, draft false, and the uploaded SHA-256 digests match the local files. Verify the public download URL for assets.zip matches the URL in AssetsDownloader.
