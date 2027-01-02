# Forge Draft League — Release 0.1.5 scope

**Approved by project owner:** 2 January 2027  
**Status:** Approved scope only. Implementation, validation and publication pending.

This release contains only the four changes below. Do not add further features or change the approved designs without the owner's explicit agreement.

## 1. Restore original Forge branding

- Restore the original Forge Android application icon, main-menu logo and loading/startup-screen branding.
- Retain the original Forge menu backgrounds. The proposed brown menu-background redesign was a preview only and was not approved for implementation.

## 2. Add Alesha to Rogue Commander

Follow the approved `Alesha_Rogue_Commander_Design.md` in the project's design materials. Do not substitute a generic generated deck or invent replacement mechanics.

- Commander: Alesha, Who Laughs at Fate (Rakdos).
- 35 starting library cards, plus the commander.
- Curated reward pool of 175 cards, with all cards from the final Rakdos Standard deck represented in the pool or starting/basic-land supply as specified in the design.
- Three development paths: sacrifice and tokens; attrition and recursion; commander-focused combat.
- Unlock — **Laugh at Fate:** return at least five creature cards from your graveyard to the battlefield in a single battle. The same card may count more than once. Any commander may qualify; progress resets between battles; victory is not required.
- The general agreed rule for new Rogue Commander unlock conditions is that they must be achievable within a single run.

The deck and reward pool still require validation against Forge's card database, native Rogue Commander behavior and gameplay balance. Preserve existing player progress, saved runs and the original commander roster.

## 3. Preconstructed deck archive menu

- Accessible within Constructed, using the existing native Forge interface.
- Three top-level categories: **Standard** (block/set precons), **Commander**, and **Other**.
- Expand a block or product grouping in place to reveal decks, separated by individual set or product where applicable, avoiding unnecessary intermediate screens.
- Show each deck's mana colors and a concise description of its defining mechanics or gimmicks.
- Selecting a deck allows it to be used in Constructed.
- Populate the initial menu from Forge's existing catalogue. The eventual approved goal is a complete historical archive of officially released retail preconstructed decks, including Commander precons; adding missing releases is progressive and not a requirement to complete the entire archive in 0.1.5.

## 4. Incremental Android resource updates

- Decouple APK updates from resource updates. An APK-only update must reuse compatible installed resources without requiring a full resource download.
- Reuse Forge's existing incremental updater (`AssetsDownloader`, `IncrementalUpdater` and `AssetManifest`) rather than introduce a parallel update system.
- Ensure fork APKs resolve the correct resource package for their release. Publish the matching `assets.manifest.gz` and referenced resource archives, and verify that the download host supports the partial-file requests used by the updater.
- Compare installed resources against the target manifest; download and verify only changed or missing resource files, including entries inside resource archives. If nothing has changed, proceed directly to the game without a resource download.
- Keep the full resource package available for first installation and recovery when incremental updating cannot succeed. Avoid repeat downloads of successfully installed resources; preserve the existing failure/retry behavior.
- Preserve saved games, user decks, Rogue Commander progress, downloaded card images and other user data. Do not treat user data or image caches as replaceable release resources.

Before publication, validate an in-place Android upgrade from the previous signed fork APK with existing data, a code-only update with no resource download, an update with changed deck/card files (only changed resources downloaded and verified), and a clean installation. Verify the full-download fallback and interrupted-update recovery without loss of user data. Record the observed update download sizes in the release validation notes.

## Release boundary

Other approved quality-of-life work (unified startup and Other Modes grouping) and Rogue Draft are outside this release's scope. Maintain the existing Android application ID, update signing identity, saved-data compatibility and Forge's native visual style.

This document authorizes the release scope, not an immediate APK publication. Implement, verify, and publish through the established workflow only when separately instructed.
