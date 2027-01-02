# Development log

This is the shared record of the fork's implementation progress. Append dated entries for meaningful changes, noting commit/PR references, build and test results, known blockers, and the next step. Distinguish reported or planned work from independently verified results; do not mark a task complete without evidence.

## 2026-12-31 — Initial project documentation

- Fork: [jroot2/forge_draft_league](https://github.com/jroot2/forge_draft_league).
- Default branch: `master`. Pre-documentation repository head inspected: [`a1d3b25ee013`](https://github.com/jroot2/forge_draft_league/commit/a1d3b25ee01381faec8902c6eb011a7ecc1ba7b4).
- The development environment has been published, as reported by the project owner. Its configuration and compilation results have not been independently verified here.
- GitHub inspection found no open pull requests, workflow runs or published releases in this fork at the time of this entry. This does not establish whether an environment-local build has succeeded.
- Added the project overview and Rogue Draft design revision 2.5 (30 December 2026), preserving the existing design text and its distinctions between established directions, provisional rules and open decisions. Detailed League Mode requirements have yet to be documented.
- Documentation only; no Forge application code was changed.

## First milestone — Working unmodified Forge baseline

- [x] Forge fork exists and is accessible on GitHub.
- [ ] Verify that the baseline matches official upstream Forge.
- [ ] Verify the build environment and dependencies.
- [ ] Compile the desktop version for Windows.
- [ ] Compile the Android APK.
- [ ] Install and smoke-test both builds (including normal gameplay).
- [ ] Establish automated GitHub builds for repeatable testing.
- [ ] Tag the verified baseline.

Do not start gameplay or interface changes before the baseline milestone is complete.

## Later milestones

- [ ] Port League Mode, based on agreed requirements.
- [ ] Implement Rogue Draft, beginning with the prototype described in its design document.
- [ ] Establish a reliable, repeatable upstream synchronisation and regression-testing workflow.

**Next step:** verify and compile the unmodified desktop and Android baseline; record the actual results here.

## 2026-12-31 — Android development baseline

- Release candidate `android-v0.1.1-draft-dev` based on documentation commit `427f2e5fc18` and Forge code `a1d3b25ee01`. The unmodified desktop and Android builds succeeded before adapting Android packaging. The owner confirmed desktop startup. No gameplay changes.
- Built the Android development package with JDK 17, Maven 3.8.1 and SDK 35. Verified the distinct installed ID, three provider authorities, version code 1, APK alignment, v2/v3 certificates and matching resource archive. The development build uses app-specific storage even on Android 8–10. See [release instructions](ANDROID_RELEASES.md).
- GitHub draft release 505234169 was created. Upload pending network access to uploads.github.com at the time of this commit. No device was attached. Test installation alongside official Forge, save isolation, gameplay and an in-place Obtainium update before declaring device compatibility verified.

## 2026-12-31 — Prepublication signing key replacement

- Replaced the initial certificate from fda2cd48e00 before distributing the APK because the setup snapshot may contain the first key. Verified the new signature, package, provider authorities and version code. Use only the replacement certificate pinned in this commit.
- GitHub draft 505234169 remains pending release asset authentication. The upload host is reachable but rejected the cloud credential with HTTP 401.

## 2026-12-31 — GitHub Actions prerelease automation

- Pushed workflow commit `673b00349ef` to android-baseline and android-release. [Run 52954822046](https://github.com/jroot2/forge_draft_league/actions/runs/52954822046) built the unsigned Android package and assets successfully. The signing step failed before publishing. The repository integration cannot provision Actions secrets (HTTP 403). Provision the two documented secrets with the replacement identity and re-run all jobs.
- actionlint and Bash syntax checks passed. A simulated release using the signed APK and archive accepted matching SHA-256 digests and stopped on a mismatched digest. Real uploads and Obtainium installation are pending.

## 2026-12-31 — Local signing setup for the first release

- The cloud secret was active, but the GitHub API reported the same integration ID and HTTP 403 for Actions secret access. No key was transferred. Revoke the temporary token.
- Added Setup-Forge.ps1 for the owner to run locally with GitHub CLI. It checks the replacement certificate and release branch 673b00349ef, refuses to overwrite existing signing secrets, and requests a full rerun of 52954822046. Verified the certificate with PowerShell 7 and tested provisioning and overwrite refusal with a simulated CLI. The live release is pending.

## 2027-01-01 — Android baseline published

- [GitHub Actions attempt 2](https://github.com/jroot2/forge_draft_league/actions/runs/52954822046/attempts/2) built, signed and published [0.1.1-draft-dev](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.1-draft-dev) from 673b00349ef. The owner provisioned the signing secrets with the Windows helper.
- Downloaded both public files and verified their SHA-256 digests, matching build timestamps, ZIP integrity, APK v2/v3 signatures, pinned certificate, package forge.app.jroot2.draftleague and code 1. The next code resolves to 2. Device installation alongside official Forge, save isolation, gameplay and an in-place Obtainium update still need testing.

## 2027-01-01 — In-place update test

- [Run 53142672891](https://github.com/jroot2/forge_draft_league/actions/runs/53142672891) published [0.1.2-draft-dev](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.2-draft-dev) from 848220e7596 with unchanged application code. Verified both public download digests, matching package ID and signing certificate, code increase from 1 to 2, matching card archive entries and no data directory in assets.zip.
- The owner confirmed that the in-place Obtainium update from 0.1.1-draft-dev to 0.1.2-draft-dev preserved the changed preferences and saved draft on their Android device.

## 2027-01-01 — League Mode reference and model port

- Owner approved a faithful port of current NeoForge League Mode; six divisions, not four. Pinned reference commit `733046513701537275dcf2f133f7a627fb66bcec` in [League_Mode_Design.md](League_Mode_Design.md).
- Created feature branch `feature/league-mode` from the Android baseline `c831be033890`. First implementation commit [`623eecdbf82a`](https://github.com/jroot2/forge_draft_league/commit/623eecdbf82aadb62713da81bcb8f5fa2f0d12bb): three shared League source models (season, rivals, news), origin attribution, headless regression checks, TestNG wrapper, and direct dependency inventory in [League_Porting_Audit.md](League_Porting_Audit.md). No gameplay logic changes in these imported models.
- Local OpenJDK 21 compiler in source/target 17 mode: standalone tests passed 400 simulated seasons, 50 tie-break schedules, save/load, duplicate result protection, rival history and strength, and news. Full Java 17/21 Maven build, Android build and device validation are not yet verified for this branch. Existing APK unchanged. No League entry in the UI yet.
- Next: trace pool/deck helpers and port League campaign, match, mission and economy logic with the remaining reference checks. Do not merge or publish an APK until reviewed and verified.

## 2027-01-01 — League pool and deck-generation port

- Implementation commit [`bcaa8c0055c7`](https://github.com/jroot2/forge_draft_league/commit/bcaa8c0055c75cf31d552e2a1ee869c33e537efb): isolated pool and printing, booster generation, collection acquisition ledger, set rotation, original AI and player deck-generation support including Commander helpers, native default-off art/custom-pack adapters, and regression tests. The campaign controller and native screens are not wired yet. See [League_Porting_Audit.md](League_Porting_Audit.md) for precise adaptation and verification details.
- First slice passed remote [Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53145275451), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53145275474) and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53145275503). New slice: Java 17 syntax check passed for 25 source files, standalone season and collection chronology checks passed. Added full-build power scaling and real database pool tests; their execution and complete compilation remain pending as of this entry.
- Next: campaign controller, match integration and mission/economy model. No Android APK published or release branch updated.

## 2027-01-01 — League port build corrections

- Previous head c17bf4e2e1c0 compiled the new shared sources in Java 17, but [Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53146509621) failed because the tier test loaded QuestEventDifficulty.WILD, which initializes the Quest settings without a GUI. Java 21 was cancelled. [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53146509631) identified two unavailable Files methods in the acquisition ledger; web build passed.
- Replaced QuestEventDifficulty with a League-local enum with the original four generation thresholds; switched acquisition ledger UTF-8 reads/writes to buffered streams, retaining format and temporary-file replacement. Standalone acquisition checks passed again. Remote retest pending. No changes to Quest or audit baseline; no release update.

## 2027-01-01 — League campaign and economy port

- Build corrections [`69891a1e2fb1`](https://github.com/jroot2/forge_draft_league/commit/69891a1e2fb1b08732c9aabd83ecddd3329f039d) passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53147109260), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53147109211) and [iOS audit](https://github.com/jroot2/forge_draft_league/actions/runs/53147109245). No change to release branch or APK.
- Implementation [`f2796df106e7`](https://github.com/jroot2/forge_draft_league/commit/f2796df106e7795ae2e86468543d08eeb9616a19): campaign creation, saves, progression, packs/credits/dust, crafts/marks, collection-bound deck context, missions, simulated fixtures, rotation, native match scoring and mission-stat counters/seating adapters, original League messages in 11 locales. See [League_Porting_Audit.md](League_Porting_Audit.md) for precise adaptation and verification.
- Java 17 syntax parsing passed for all 38 changed/existing source and test files; prior season and acquisition standalone checks passed again. New TestNG cases cover score/mission rules, economy, campaign round-trip and promotion, collection and protected deck copies, crafting, auto-deck, set addition and language. Full remote build and actual execution are pending as of this entry. Native match launch, early event attachment, UI, full Commander/rotation/rival tests remain pending. No APK published.

## 2027-01-01 — Native League match lifecycle

- Previous campaign slice passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53147991672), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53147991669) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53147991689).
- Implementation [`754bea74d307`](https://github.com/jroot2/forge_draft_league/commit/754bea74d307c83ed1ebff9eb790d27a091ef1c7): prepare native player and AI spectator matches, apply original fixture lengths and formats, attach game mission counters, settle player/rival results once, simulate on early spectator exit, preserve retry after engine failure, prevent fixture restart and route native result screens to the campaign callback. See [League_Porting_Audit.md](League_Porting_Audit.md) for adapter details and remaining checks.
- Local syntax parsing passed for all 48 source files; standalone season and collection chronology checks passed again. Added real-database settlement regression checks (success, stale/failed results, duplicate payout protection, actual watched score and deterministic simulation). Full remote compilation/test execution and native match/device validation are pending. Native lobby and result presentation remain to be implemented. Compare original SafeAi and timeout paths before claiming complete fidelity. No release or APK changes.
- Next: verify this build and implement native Android League screens with the shared campaign and match adapters; desktop screens follow.

## 2027-01-01 — Native Android League campaign interface

- Recovery after interrupted session: feature branch still at `efeac5b5d054`; compared all 59 existing local files with the committed tree (58 identical; one older comment in LeagueModelChecks, no functional change). No Android League UI work survived. Previous match integration passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53150181493), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53150181358) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53150181325).
- Implementation [`09471a1e71b5`](https://github.com/jroot2/forge_draft_league/commit/09471a1e71b5f53e9fe63365fd07aee54ae8bfe2): native mobile New/Load League entry, setup and saved campaigns, standings/fixtures/news/missions/rival history, match and reward callbacks, season end/rotation, pack shop/preview/opening, native owned-card deck editor and crafting/batch dismantle. Source reference unchanged. See [League_Porting_Audit.md](League_Porting_Audit.md) for precise implementation and outstanding interface parity.
- Java 17 syntax parse passed for 63 files. Added pack preview regression checks to campaign test; full remote compilation/test execution and Android device validation pending. Native deck inventory/sideboard behavior, settings and detailed visual/collection parity still need verification. Desktop lobby remains outstanding. No release or APK changes.
- Next: verify remote compilation, correct build issues, finish interface parity and test real play before publishing.
- Initial CI rejected eight `Stream.toList()` calls via Forge's Android compatibility Checkstyle rule (Java 17/21 and iOS workflows). Replaced them with `collect(Collectors.toList())` in seven interface classes; local syntax check passed again. Remote rebuild and physical Android validation remain pending.

## 2027-01-01 — Native League functional controls and APK readiness

- Android compatibility correction `5b184e8a85c1` passed [both Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53180170207) and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53180170183).
- Owner reiterated that the ordinary Forge UI must be retained, not NeoForge's visual redesign. Added League-specific settings, the native newest-acquisition/quantity catalog, ownership and rarity filters in pack preview, and an accurate dismantle selection count. No gameplay or visual redesign. See [League_Porting_Audit.md](League_Porting_Audit.md).
- Local Java 17 syntax parsing passed for 65 Java files; all eleven language files contain 317 unique matching keys. Added campaign ledger round-trip and independent native catalog tests. Remote retest pending. The existing `android-release` head is an ancestor of the feature branch and its release workflow is unchanged. No APK published or release branch advanced in this checkpoint.
- Next: verify current compile and tests, then package the signed development APK for the owner's first actual Android playtest. Native match/Commander parity and desktop support remain open; a NeoForge visual copy is not part of this project.
- Native functional control implementation [`a15125bf0cbf`](https://github.com/jroot2/forge_draft_league/commit/a15125bf0cbf00145349638550e9d1f9434f57f8) passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53181399461), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53181399460) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53181399459). The source-diff review found no release workflow, signing, packaging or asset downloader changes; the previous release head `848220e75968` is an ancestor. The release-branch update was rejected by the approval gate because it would automatically sign and publish a prerelease before physical-device verification. No release ref changed, and no new APK is available. Await explicit owner approval for a signed **test** prerelease (not a final or production release) through the existing Obtainium channel, then advance only to the verified source commit.

## 2027-01-01 — First League Android test prerelease initiated

- Owner explicitly approved publishing the experimental signed League APK via Obtainium for physical-device testing. Fast-forwarded `android-release` from `848220e75968` to the verified source commit `a15125bf0cbf` after confirming all three automated checks passed and signing/packaging workflows were unchanged.
- [Android prerelease workflow 53183197078](https://github.com/jroot2/forge_draft_league/actions/runs/53183197078) started. APK and assets publication is pending; do not mark the release or actual Android playtest as verified until the workflow finishes. The test release is not final functional-parity approval.

## 2027-01-01 — First League APK published and launched on Android

- [Release workflow 53183197078](https://github.com/jroot2/forge_draft_league/actions/runs/53183197078) completed both build and release jobs successfully. Its signing logs verified package `forge.app.jroot2.draftleague`, version code 3, version `0.1.3-draft-dev`, pinned signing certificate and APK v2 signature. The workflow published [android-v0.1.3-draft-dev](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.3-draft-dev) with the verified matching assets archive.
- Owner confirmed that the APK launches and League Mode is visible; has not yet started a League campaign. Mark installation/menu visibility confirmed, not campaign creation, gameplay, save/reload or overall parity.
- Compared original Forge source baseline `a1d3b25ee013` against official `Card-Forge/forge` master: 16 new upstream commits touching 273 files. Compared the same baseline with our League feature branch: 94 changed files, 80 added. Three paths overlap: the Android POM, Android `forge/app/Main.java`, and shared `HostedMatch.java`. Overlap is not a merge-conflict result; the next sync should be staged and tested. No upstream merge was performed.

## 2027-01-01 — Custom Android launcher icon

- Owner requested a sky-blue background with five Magic colour dots. Implemented an original five-dot arrangement (white, blue, charcoal, red and green) as fork-specific adaptive and legacy vector resources, with a monochrome layer for themed icons. No upstream icon assets were replaced. The manifest now points to the fork-specific resource; package ID, signing, data paths and game UI are unchanged.
- Icon resources and references checked statically; APK compilation and on-device launcher appearance remain unverified. No release ref or published APK updated by this change. Include in the next approved test prerelease.

## 2027-01-01 — Approved vintage launcher icon

- Owner approved the new original, textured ochre icon: a black perimeter, darker ochre surround, blue-rimmed circular centre and five muted colour dots. Replaced the previous sky-blue placeholder in the fork-specific resources only. The approved artwork was resized to a 192 px standalone bitmap and a 432 px adaptive layer containing the 288 px visible artwork area with dark padding, preserving the circular rim under Android's masks; updated the themed-icon silhouette to match. The manifest, original Forge assets, application ID, gameplay and signing were not changed.
- Validated the PNG dimensions, resource linkage, and central adaptive crop locally. The Android SDK is not installed here; full Android CI and physical launcher verification are pending. No signed prerelease or release branch update was initiated.

## 2027-01-01 — Approved icon in Android menus and startup screens

- Owner approved publishing the next signed test prerelease and requested the same icon in the main menu and loading screen. Added the approved artwork as a bundled optional Android branding texture and native drawable; classic main menu, mode selector and classic loading overlays use the standard skin-logo slot. Classic and Adventure startup splash screens use the fork artwork while retaining their backgrounds, progress indicators and text; native Android loading layouts use the same artwork. Other platforms and the existing Adventure-specific in-game logo fall back to their original branding. No gameplay, account, data path, signing or workflow changes.
- Checked source anchors, XML and asset dimensions; full CI Android compilation and runtime appearance remain pending. Publish only through the existing signed prerelease workflow after reviewing build results.

## 2027-01-01 — Approved branding test release published

- Source commit [`c758e9e5cd77`](https://github.com/jroot2/forge_draft_league/commit/c758e9e5cd77e8e61f67b60674c47ad2a698bb76) passed the [Android build](https://github.com/jroot2/forge_draft_league/actions/runs/53193223128), [Java 17/21 tests](https://github.com/jroot2/forge_draft_league/actions/runs/53193223228) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53193223178). Fast-forwarded the release branch with the owner's explicit approval; no signing or workflow changes.
- [Signed prerelease workflow 53194024193](https://github.com/jroot2/forge_draft_league/actions/runs/53194024193) succeeded. Confirmed the published [0.1.4-draft-dev](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.4-draft-dev) prerelease targets that commit, with the APK and matching assets.zip uploaded. Package `forge.app.jroot2.draftleague`, version code 4, existing signing identity. The owner's on-device verification of the new icon and in-place save persistence is pending.

## 2027-01-02 — 0.1.5 implementation and validation

[Implementation 9421987ca02](https://github.com/jroot2/forge_draft_league/commit/9421987ca02) follows the [approved scope](Release_0.1.5_Scope.md) and [Alesha lists](Alesha_Rogue_Commander_Design.md) merged from master.

- Restored the original launcher, menu and startup branding. The branding files match the revision before the fork artwork. Kept the development package, data paths and signing workflow.
- Loaded Alesha through Rogue Commander's existing deck, rewards and metadata files. Laugh at Fate records a battle maximum on victory or defeat, including repeated returns of the same creature. The native progression rules still apply to custom runs.
- In Constructed, open **Preconstructed deck archive**, choose Standard, Commander or Other, and expand a block or product. Short catalogue descriptions are used where available. Other summaries are inferred from recurring rules text with extra weight for commanders. Commander precons use temporary copies with commanders in the main deck for ordinary Constructed play.
- The focused Maven run passed 38 tests, including native card loading, Rakdos identity, reward filtering, the five-return threshold, a fresh battle, defeat, catalogue browsing data and preserving the original Commander deck. The [Java 17 and 21 checks](https://github.com/jroot2/forge_draft_league/actions/runs/53306645219), [Android build](https://github.com/jroot2/forge_draft_league/actions/runs/53306645294), web and iOS checks passed.
- The local Android build passed with zero Checkstyle violations. Android build tools reported package `forge.app.jroot2.draftleague`, version `0.1.5-draft-dev`, code 5 and the original launcher icon. The resource ZIP passed its integrity test and contained all three Alesha files byte-for-byte, 441 regular precons and 184 Commander precons.
- No new release or signing operation. No Android device was attached. Before publication, playtest Alesha's balance, review inferred deck summaries and archive layout on a phone and Windows, and check a backed-up 0.1.4 update for existing saves and preferences. Publication requires a separate instruction.

Reproduce from the cloud checkout root with the following commands.

```bash
source ../forge-tools/activate
xvfb-run -a mvn -gs "$F/google.xml" -B -ntp -pl forge-gui-desktop,forge-gui-mobile -am test \
  -Dtest='Rogue*Test,League*Test' -Dsurefire.failIfNoSpecifiedTests=false -Dcheckstyle.skip=true
xvfb-run -a bash tools/draft-league/build.sh 5
bash tools/draft-league/resources.sh
"$ANDROID_HOME/build-tools/35.0.0/aapt" dump badging forge-gui-android/target/forge-dev-android-0.1.5-draft.apk
```

## 0.1.5 Android prerelease published

After owner authorization, [workflow 53308343934](https://github.com/jroot2/forge_draft_league/actions/runs/53308343934) built version code 5, checked the pinned development signing identity and verified both uploads. [The public prerelease](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.5-draft-dev) and tag point to fa3a8bcee49. GitHub lists the signed APK and assets.zip as uploaded. On-device update, saved progress, UI and gameplay checks remain pending.

## 0.1.6 — Preconstructed deck archive

[Implementation 5ca04ebb98e](https://github.com/jroot2/forge_draft_league/commit/5ca04ebb98e) adds release years and block year ranges, sorts oldest first and displays inferred mechanics in smaller tinted italics on Android and desktop.

The [pinned paper catalogue](https://github.com/taw/magic-preconstructed-decks-data/tree/39eeb7ea6cfa5f7c7deb5a4661618536deefc1e1) supplies 594 Standard, casual Standard and related introductory lists. The archive reuses 357 matching Forge lists and supplies 237 additional or corrected lists. Quest files remain unchanged. The ten Foundations Beginner Box half-decks appear under Other. Standard includes ten original, explicitly labeled Foundations Starter Collection examples, each independently buildable from a single box. No official Starter Collection deck recipes were verified. Product lists are historical, including introductory decks shorter than 60 cards. The index covers releases through November 2026 and cannot establish completeness outside the source.

To refresh, use the data URL and command in `tools/draft-league/standard_archive.py`. The generator validates the example decks against Starter Collection quantities. Regeneration reproduced the catalogue byte for byte. All 38 focused Rogue and League tests passed, including date order, years, Standard main and sideboard quantities, and all ten FDN color pairs. Phone and Windows visual checks remain pending.

[Release workflow 53331516805](https://github.com/jroot2/forge_draft_league/actions/runs/53331516805) built code 6, checked the development signing identity and verified both uploads. [The public prerelease](https://github.com/jroot2/forge_draft_league/releases/tag/android-v0.1.6-draft-dev) and tag point to 5ca04ebb98e. The signed APK and assets.zip were both listed as uploaded.
