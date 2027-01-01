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
| League | Campaign, economy, AI simulation, decks, persistence, seasons, rotation | Pending; depends on several shared NeoForge subsystems below |
| LeagueDecks | AI/player deck building, scaling and style | Pending; AscentPool/AscentRun, NeoSealed, NeoCommanderDuels, DeckEditor; uses Forge CardRanker |
| LeagueCraft | Crafting and dismantling | Pending; AscentPool, DeckEditor |
| LeagueMarks | Selection of cards to dismantle | Pending; LeagueCraft and NeoText |
| LeagueDeckContext | Collection-bound deck editing | Pending; Neo DeckContext/DeckEditor, NeoText; adapt to Forge deck editor |
| LeagueMission | Objective generation, scoring, rewards | Pending; League, LeagueMatch |
| LeagueMatch | Match scoring and statistics | Pending; NeoGame, DeckRecord, GameStats, DeckEditor; existing read(Match, RegisteredPlayer, ...) is useful for native Forge |
| LeagueSeating | Match participants and AI profiles | Pending; NeoGame.Seating and NeoFormat; use Forge RegisteredPlayer and GamePlayerUtil |
| LeagueText | Localized division, mission, news and result text | Pending; adapt NeoText lookup to Forge localization, preserve meaning |
| LeagueCheck | Headless tests for seasons, scores, missions, Standard/Commander and persistence | Season/standings portion ported; tests for remaining behaviors pending |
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

Standalone model check: compiled LeagueSeason, LeagueRival, LeagueNews and LeagueModelChecks with OpenJDK 21 compiler in source/target 17 mode. The local runtime lacks the JDK 17 release-symbol data (`--release 17` failed), so this is not yet proof of Java 17 runtime/API or Android compatibility. Tests passed: 400 seasons across six divisions, 50 tie-break schedules, playoff reseating and duplicate results, full and partial season serialization, rival persistence and strength bounds, news serialization. The TestNG wrapper is wired for the normal repository build, which still must run remotely.

## Next implementation work

Trace and port pool/deck helpers and the shared League campaign/match/mission/economy model. Extend the original headless tests to cover creation, collection, match results, simulation, missions, seasons and saves before exposing the mode in native screens. Complete the original mode rather than adopting the first slice as a reduced feature set.
