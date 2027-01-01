# League Mode — dependency audit and implementation record

Reference: [NeoForge 733046513701](https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec)
Target base: [Forge Draft League android-baseline c831be033890](https://github.com/jroot2/forge_draft_league/commit/c831be033890871052b51cb26906e698ef266285)
Feature branch: `feature/league-mode`. Android remains the primary target.

## Architecture

Put shared game-mode behavior in `forge-gui/src/main/java/forge/gamemodes/league/`, using Forge model/engine classes directly. Mobile screens belong in `forge-gui-mobile/src/forge/screens/league/`; desktop screens/controllers belong in `forge-gui-desktop/src/main/java/forge/screens/home/league/` or the appropriate existing home/match integration. These paths are implementation choices; no new gameplay rules are implied. Follow existing Quest, Planar Conquest, and Rogue mode conventions where useful, without copying their behavior into League. Do not import JavaFX, NeoForge's rendering layer or unrelated gameplay modes.

## League source inventory

| Class | Responsibility | Porting status / dependencies |
| --- | --- | --- |
| LeagueSeason | Six divisions, round-robin, standings, ties, playoffs, save maps | Ported (namespace only), standalone tests pass |
| LeagueRival | Rival identities, style, strength, records | Ported (namespace and Javadoc only), standalone tests pass |
| LeagueNews | Structured news events and serialization | Ported (namespace only), standalone tests pass |
| League | Campaign, economy, AI simulation, decks, persistence, seasons, rotation | Ported: campaign, progression, economy, deterministic simulation, save/load, rotation; Forge save root and preferences; full database tests pending |
| LeagueDecks | AI/player deck building, scaling and style | Ported with isolated pool, booster, and Commander generation dependencies; full Maven and card DB validation pending |
| LeagueCraft | Crafting and dismantling | Ported: original crafting, dismantling, spare cards and printing selection |
| LeagueMarks | Selection of cards to dismantle | Ported: mark/toggle, dust estimate and batch dismantle |
| LeagueDeckContext | Collection-bound deck editing | Ported: native-independent collection and format validation; editor integration pending |
| LeagueMission | Objective generation, scoring, rewards | Ported: all 31 mission kinds, original draw, progress and prizes |
| LeagueMatch | Match scoring and statistics | Ported: source scoring, native Match result/concession read, mission totals; native callback pending |
| LeagueSeating | Match participants and AI profiles | Ported: native RegisteredPlayer and AI identities; launch integration pending |
| LeagueText | Localized division, mission, news and result text | Ported: source divisions, missions, news and rewards; 271 original strings extracted for each of 11 locales; native preferences select the language |
| LeagueCheck | Headless tests for seasons, scores, missions, Standard/Commander and persistence | Season/standings and mission/score portions ported, focused campaign tests added; remaining reference tests pending |
| LeagueMeasure | Calibration checks using real AI games | Pending; AscentPool and SafeAi; preserve behavior being measured |
| LeagueMock | Development scenarios | Pending; AscentPool, League; useful for test fixtures |
| NeoAppLeague | Desktop orchestration and match callbacks | Pending; replace JavaFX controller with native Forge lifecycle and calls |

## Dependency groups identified in pinned source (direct audit)

| Group | Source helpers | Target strategy |
| --- | --- | --- |
| Pool and generation | AscentPool, AscentRun.Mode, AscentSeedDeck, AscentSynergy, GeneratedDecks, NeoCommanderDuels | Trace required functions and dependencies; reuse Forge equivalents where behavior matches; port remaining original algorithms without Ascent campaign UI or state |
| Booster handling | NeoSealed; pack display uses NeoQuestShop and PackContents | Preserve exact pool/booster selection and reveal behavior with Forge card edition/product types and native screen |
| Collection and deck building | AcquiredBook, DeckContext, DeckEditor, SetRotation | Preserve ownership, printing, format, acquisition and rotation semantics; adapt to desktop/mobile Forge deck editors |
| Engine bridge | NeoFormat, NeoGame, DeckRecord, GameStats, SafeAi | Use Forge match and game APIs, with same scoring/concession/real engine failure handling; preserve mission statistics and spectator results |
| Settings and paths | NeoSettings, NeoLook (player name, avatar count, avatar, data root) | Map to Forge preferences, avatar resources and app-specific storage; do not import NeoForge UI settings |
| Localization | NeoText and LeagueText | Use Forge localizer and native text presentation; retain message meaning. |
| Desktop interface | LeagueStartScreen, LeagueSetupScreen, LeagueHomeScreen, LeaguePacksScreen, LeagueCraftScreen, LeagueSeasonScreen, LeagueSetDialog, LeagueDialogs, LeaguePage, LeagueShow, LeagueEmblems and NeoAppLeague | Native Forge screens; match existing functionality without copying UI appearance or visual assets |

The audit above identifies direct and several transitive shared dependencies from source. Before porting each group, trace the full method-level dependency closure and run comparison tests; it is not yet a full verified compile graph. Source behavior remains the reference, not the target strategy.

## Integration references in Forge

- Mobile `forge-gui-mobile/src/forge/screens/home/HomeScreen.java`, `screens/quest/QuestLaunchScreen.java`, and `screens/match/winlose/QuestWinLose.java` show existing home, match launch and reward/return integration; use dedicated League equivalents.
- Desktop `forge-gui-desktop/src/main/java/forge/screens/home/CHomeUI.java` and `VHomeUI.java`, with home/quest controllers and `screens/match/ControlWinLose.java`, provide analogous entry points.
- `forge-gui/pom.xml` already contains TestNG; `test-build.yaml` runs Maven tests on pushes on Java 17 and 21.
- No changes to the game engine, AI module, UI, save directories, app packaging or release workflow in the first slice.

## First slice verification

Standalone model check: compiled LeagueSeason, LeagueRival, LeagueNews and LeagueModelChecks with OpenJDK 21 compiler in source/target 17 mode. The local runtime lacks the JDK 17 release-symbol data (`--release 17` failed), so this is not yet proof of Java 17 runtime/API or Android compatibility. Tests passed: 400 seasons across six divisions, 50 tie-break schedules, playoff reseating and duplicate results, full and partial season serialization, rival persistence and strength bounds, news serialization. The TestNG wrapper is wired for the normal repository build. On 2027-01-01 the first-slice [Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53145275451), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53145275474) and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53145275503) completed successfully.

## Second slice: pool, boosters and deck generation

- Ported `LeaguePool`, `LeaguePoolArt`, `LeagueStablePrint`, `LeagueSetRotation`, `LeagueAcquiredBook`, `LeagueCardRules`, `LeagueBoosters`, `LeagueDecks`, and the required Commander generation, synergy, tribal/theme and bracket/copy-limit helpers into the League package. Source locations and pinned revision are recorded in each imported file. Constructed (called Standard by NeoForge) uses the selected pool, not Standard rotation legality. Preserve source generation and weakness scaling, printing/rarity and snow-basic ownership rules.
- Native adapters: use Forge's card database and booster products, native preferred art and custom-card flag, with League-specific default-off settings for remembering art and inserting custom cards in boosters. No NeoForge custom editor or settings UI is imported. Native integration with saved art and custom cards requires behavioral tests. Pool warning keys remain placeholders for the upcoming native localization mapping. No UI, campaign controller, collection economy or match callback yet.
- Local checks: parsed all 25 affected/existing League and preferences/test source files with Java 17 syntax; compiled and executed the original first-slice standalone checks and new acquisition ledger checks, including rebase, additions, removals, reacquisition, malformed rows and file round-trip. Passed. Added TestNG tests for power thresholds and actual DB pool selection/printing/basic ownership; full remote compilation and test execution pending. No APK or release branch changed.

## Second slice build corrections

Java 17 compiled the shared source at c17bf4e2e1c0, but one test failed while initializing unrelated Quest preferences. Java 21 was cancelled. The iOS link audit rejected two Files methods; web GUI passed. Corrected those issues with a private League generation tier enum (identical original thresholds) and buffered UTF-8 I/O (same ledger representation and replacement). Standalone ledger checks again passed. Correction commit `69891a1e2fb1` passed [both Java 17 and 21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53147109260), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53147109211) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53147109245).

## Third slice: campaign model, economy, missions and native match bridge

- Ported the pinned League campaign, missions, crafting and batch marks, owned-card deck context, match scoring, native registered seating and text formatting. Original save fields, progression, credits/dust/packs, mission conditions, AI simulation and set-rotation logic retained. Forge's native user directory and profile/avatar settings replace NeoForge settings. The file reader/writer use buffered UTF-8 streams; test roots are explicit and load IDs are restricted to generated IDs. The two original game formats retain their source save identifiers.
- Extracted mission-specific game-event counters and match aggregation from GameStats. Native `LeagueMatch.read` uses the pinned Match/concession/result logic. The actual match launch/return and early-game event subscription are **not connected yet**. No gameplay engine modification and no unrelated NeoForge presentation code.
- Copied the League strings and required rotation/pool messages from the pinned source into separate UTF-8 properties (271 distinct keys per locale, identical key sets across eleven locales). Language uses Forge's preference; source literal placeholder substitution and English fallback are preserved. No new UI screens.
- Locally parsed all 38 Java sources with Java 17 syntax; prior standalone season and acquisition tests passed. Added score/concession, all mission kinds, reward constant, real-database campaign/save, ownership, crafting, automatic deck, set addition, promotion, language tests in the existing TestNG build. Full Maven compilation and test execution pending for these new changes. Actual Commander campaign/deck generation, real match events, spectator/engine error and native UI tests are outstanding.

## Fourth slice: native match lifecycle and fixture settlement

- Prior campaign slice passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53147991672), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53147991669) and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53147991689).
- `LeagueMatchSession` prepares the original League opponents and decks, applies the pinned per-fixture format/series length and native preference equivalents, launches a native HostedMatch and attaches the mission collector before each game. A session is associated with its exact native Match, not the general Constructed/Commander mode, so ordinary games and recordings do not receive League settlement.
- `LeagueFixtureSettlement` binds outcomes to the specific unplayed fixture and season; only a terminal result pays, stale/duplicate callbacks cannot settle a new fixture, watching to completion records the actual result and WATCH progress, early exit uses the seeded simulation, and an engine exception does not settle the fixture. Player abandonment uses the reference score rules and no restart is offered in either native win/lose UI. Finished callbacks return to the native screen, supplying the payout and missions for the upcoming League UI. No general engine changes.
- Native Forge's match runner/sideboarding, spectator controls and preference UI are used rather than NeoForge's separate renderer. The reference SafeAi guard and timeout/shutdown differences still require comparison; real human, spectator, concession, engine-failure, draw and multi-game behavior must be exercised end-to-end on Android and desktop. No League lobby/entry yet, and no APK is being published.
- Local Java 17 syntax check passed for 48 source files; standalone season and collection chronology checks passed again. Extended the real-database campaign TestNG test to cover successful and repeated player settlement, stale/failed results, deterministic early spectator exit and actual watched results. Full remote compilation/test execution is pending.

## Fifth slice: native Android League interface

- Verified the native match lifecycle checkpoint passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53150181493), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53150181358), and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53150181325).
- New Game and Load Game both enter the native campaign list. Setup offers the reference format, series length, unrestricted/date-range/manual/random set choices, Alchemy option, commander search/pick and shared validation. The native set picker keeps checked sets when searching; expensive work runs in a blocking loading overlay off the UI thread.
- Native campaign hub shows the current day/fixtures, all six standings, rival profiles, history, calendars and decks, missions and swapping, news, career, native match/spectator launch and result/reward dialogs. Season end displays position/prize/playoffs and permits original optional set addition/validated rotation. Rotation is not applied until explicitly confirmed.
- Packs: choose edition, buy 1/5/10, open 1 or up to 10, inspect new cards and missions. Added League-only read-only weighted pack preview derived from pinned PackContents (ordinary packs only); two read-only BoosterSlot getters avoid reflection without changing draw behavior. Pack preview probabilities remain approximate as upstream. Added real-DB preview smoke check to campaign test.
- Decks: League-only native FDeckEditor configuration and storage, owned active printings, source series-dependent sideboard and basic-land editions, active deck selection, creation/edit/delete/view, native collection and auto-build with confirmation. Craft screen provides search, rarity/missing filters, printing and cost choice, batched spare-copy dismantling and extras. Native layout consists of standard Forge controls; no NeoForge visual assets used. Copied supporting picker/deck/preview strings from the same reference for all eleven languages.
- Remaining fidelity/presentation work: inspect native layout/touch and verify all operations on a real device; richer card art and stand-alone avatar presentation, acquisition-ordered collection sorting, detailed pack preview breakdown, and settings controls for the previously ported custom-pack/preferred-art options need comparison/implementation. Desktop League lobby and settings still pending. Native timeout/SafeAi paths require comparison. No Android APK or release branch changed; Java 17 syntax check passed for 63 files, full remote build and actual native interface tests pending.

## Sixth slice: native functional controls and readiness for first Android test

- Previous Android interface checkpoint (5b184e8a85c1) passed [Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53180170207) and [iOS link audit](https://github.com/jroot2/forge_draft_league/actions/runs/53180170183). The owner reiterated that Forge's regular interface, not NeoForge's visual redesign, is required. Native layout/style differences are intentional and are not an APK blocker.
- Added native League settings checkboxes for the existing default-off preferred-art and custom-booster-card adapters. These apply only to League; no NeoForge visual components or unrelated settings are imported.
- Native deck editor uses an isolated owned-card catalog configuration with quantity and New sorting, supplied by the existing campaign acquisition ledger. The existing Quest column layout is reused without sharing settings/state, with chronological descending and name tie-break defaults. The original sideboard policy is applied to both the primary sections and tabs. Pack preview now groups by rarity, shows estimated pack totals and owned/unowned counts, and filters All/Missing/Owned. Dismantle select-all first applies changed search text before selecting, so the count shown matches the selection. Added native labels and copied applicable source preview strings for all eleven languages.
- Local Java 17 syntax check passed for 65 files and locale key consistency passed (317 keys in each of 11 files). Regression tests added for saved acquisition timestamp and the independent catalog configuration. Full remote build and real device validation pending for this slice.
- APK gate: confirm the new automated build, review the first-test flows, then use the existing signed Android prerelease workflow. The feature branch contains the identical Android release workflow, and the previous Android release head is an ancestor; no app ID/signing/asset workflow changes are needed. Real device and Android packaging are not yet verified. A test prerelease is not final parity approval. Native match timeout/SafeAi, end-to-end Commander, save/reload and desktop UI still need verification/implementation; visual resemblance to NeoForge is deliberately excluded.

## Next implementation work

Verify the native functional additions and produce the first signed Android test APK via the established development prerelease channel once the compile and review gates pass. Exercise Android League flows in real use, correct functional differences from the pinned reference and implement desktop native screens.

### Automated verification

Implementation `a15125bf0cbf` passed [both Java 17/21 Test build](https://github.com/jroot2/forge_draft_league/actions/runs/53181399461), [web GUI](https://github.com/jroot2/forge_draft_league/actions/runs/53181399460) and [iOS compatibility gate](https://github.com/jroot2/forge_draft_league/actions/runs/53181399459). Source review found no changes to the established Android signing/publish workflow or Android packaging. No device or APK validation yet. Starting the signed development release was blocked by the approval gate pending the owner's explicit approval of the first pre-device-test release; the release branch has not advanced.
