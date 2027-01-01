# League Mode — approved reference

Approved by the project owner on 1 January 2027: port everything faithfully. The earlier reference to four divisions was a mistake.

## Source of requirements

The reference is [AdrianLopez98/NeoForge at commit 733046513701537275dcf2f133f7a627fb66bcec](https://github.com/AdrianLopez98/NeoForge/tree/733046513701537275dcf2f133f7a627fb66bcec), specifically the League Mode code under `forge-gui-neo/src/main/java/forge/neo/league/`, its application controller, screens, supporting systems and tests. The pinned behavior is authoritative where this summary is incomplete. Both source and target repositories use GPLv3; retain origin/attribution, license notices and record modifications. Do not copy NeoForge visual assets or visual redesign; use Forge's normal interface and controls. Do not add or rebalance gameplay, omit features, import unrelated modes, or silently change the reference rules.

## Scope of the faithful port

- Six divisions (Bronze through Legend), eight competitors in each, with 47 persistent AI rivals. Seven regular round-robin match days, followed by promotion/relegation playoffs as applicable. Preserve original standings, tie-breaking, promotion and relegation rules.
- Standard and Commander league creation, selectable card-pool configuration, match settings, and progression from the lowest division to winning the highest.
- Original opponent generation, decks, strength, AI profiles, identities, career statistics and rivalry, including simulated AI fixtures and watching AI-vs-AI matches.
- Original starter collection, pack economy, credits, dust, pack opening, crafting and dismantling; owned-card deck construction and format restrictions; original missions, rewards and match statistics; season progression, new sets and optional rotation as in the pinned implementation.
- League creation, selection, deletion, saving and resuming, fixtures and standings, news, career/results, season end, deck editing, match launch and return, reward presentation and access to all League functions.
- Android is primary; desktop Windows also supported using the shared implementation. Forge's existing gameplay, card database, native interface and AI remain the foundation.

The original source is the requirements oracle, not the list above alone. Any unavoidable behavioral difference from the pinned implementation must be documented and brought to the owner before it becomes an accepted design change.

## Delivery

Use incremental commits on a feature branch based on the verified Android baseline. Do not publish a playable release until it is actually buildable and has been reviewed. Preserve the existing app ID, signing certificate, save isolation and Obtainium workflow; do not make unrelated changes to Forge.
