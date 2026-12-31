# Android development releases

Use the GitHub source in Obtainium with https://github.com/jroot2/forge_draft_league and include prereleases. Filter tags with `^android-v0\.1\.[0-9]+-draft-dev$` and APK filenames with `^Forge-Draft-League-.*\.apk$`. Keep version code detection enabled. Open Forge Draft League with internet access for the first resource download. The app fetches assets.zip from its own release. Keep both files available.

The development package is `forge.app.jroot2.draftleague`. Its files are under the app-specific files directory in Forge/data and Forge/cache. Clearing data or uninstalling can delete them. Use in-place updates. Never use the upstream debug APK as an update. Do not copy upstream profile files with absolute paths into the development directory.

## Automated prereleases

Push a reviewed commit containing the workflow to the dedicated `android-release` branch to publish it. Ordinary work on `master` and `android-baseline` does not publish an APK. Only give trusted maintainers write access and protect this branch in GitHub settings. Anyone who can change and run a workflow with access to signing secrets can use the key.

```bash
git push origin HEAD:refs/heads/android-release
```

[Check the workflow runs](https://github.com/jroot2/forge_draft_league/actions/workflows/draft-league-android.yml). Use the repository Actions tab filtered by branch if the workflow is absent on master. The first job builds from source without signing secrets. The second job signs with Android Build Tools 35 and uses GitHub's short-lived workflow token to publish the APK and resources. No ongoing personal access token is required. The job verifies the certificate and remote SHA-256 digests before marking the release public. Only a matching unpublished draft can be retried. Re-run all jobs after fixing secrets. Do not re-run a successful release because each full run allocates the next code.

### One-time GitHub Actions settings

Set the two repository secrets below with a trusted GitHub CLI login and a private copy of the active key. Never submit the values in chat. Back up the key and password separately. GitHub does not allow recovering the original values from the secrets API.

```bash
base64 < "$DRAFT_KEY_DIR/draft.p12" | tr -d '\n' | gh secret set DRAFT_KEYSTORE_BASE64 -R jroot2/forge_draft_league
gh secret set DRAFT_KEYSTORE_PASSWORD -R jroot2/forge_draft_league < "$DRAFT_KEY_DIR/password"
```

## Manual build and sign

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
