# Rogue Draft — Preliminary Game Design

**Revision 2.5 | Concept design | 30 December 2026**

This document consolidates the discussions to date. Established design directions are distinguished from provisional rules and implementation questions. No changes to Forge have yet been implemented or tested.

## 1. Concept

Rogue Draft is a proposed single-player competitive Limited mode for Forge. The player undertakes focused expeditions through historical Magic Limited environments, drafts against recurring planeswalker opponents, develops decks and preserves successful creations for a culminating championship against a formidable opponent.

Each expedition is a focused competitive chapter within a sequential campaign. The wider campaign is organised around collecting victorious decks and using them in the final challenge, rather than repeatedly accumulating experience, currency or permanent statistical advantages. After winning the Grand Championship, the player unlocks a separate, finite Commander epilogue using the campaign-wide collection.

## 2. Design objectives

| Pillar | Player experience |
|---|---|
| Improvisation | Discover strategies using incomplete and unpredictable resources. |
| Exploration | Investigate the bounded mechanical design space of a particular historical set or block. |
| Creation | Build, test, refine and preserve decks rather than discard them after three matches. |
| Competition | Develop rivalries and measure improvement against familiar opponents with recognisable styles. |

Additional principles:

- Preserve normal Magic gameplay, genuine booster drafting and shared card scarcity.
- Make drafting decisions consequential beyond the immediate tournament, including through a campaign collection that gives unused draft picks value in post-game Commander deckbuilding.
- Give progression a finite destination; avoid grinding and meaningless accumulation.
- Balance the pleasure of starting afresh against the pleasure of developing an existing creation.
- Keep powerful cards and authentic booster distributions by default. Excessive individual-card power is a secondary concern, not a central design problem.
- Introduce extra mechanics only when they improve the core experience.
- Let each historical environment determine its own expedition structure, so exploring different periods of Magic changes the experience as well as the card pool.

## 3. Campaign structure

**Established direction:** the campaign begins with a short core-set prologue, followed by three main expeditions played in sequence and then the Grand Championship, subject to having at least three eligible archived decks. Winning the championship unlocks a separate Commander epilogue. At each transition to a main expedition, the player chooses from three randomly selected eligible Limited environments. The structure is linear in its stages but branching in its destinations. Special Invitationals are optional side expeditions, separate from the three required main expeditions.

```text
PROLOGUE — CORE SET
    Draft → Three Bo3 Swiss matches → Qualify with 2+ wins
                              |
                     Choose 1 of 3 environments
                              |
EXPEDITION I — Discovery
    Draft → Qualify → Develop → Champion (or elimination)
                              |
                     Choose 1 of 3 environments
                              |
EXPEDITION II — Development
    Draft → Qualify → Develop → Champion (or elimination)
                              |
                     Choose 1 of 3 environments
                              |
EXPEDITION III — Mastery
    Draft → Qualify → Develop → Champion (or elimination)
                              |
                    GRAND CHAMPIONSHIP (if eligible)
              Register three eligible archived decks
                              |
                 Win with each before three losses
                              |
                     COMMANDER EPILOGUE
              Build from the campaign collection
```

Every regular expedition begins with a fresh, constrained card pool. Qualification is required to progress within an expedition; players cannot skip stages or advance simply by accumulating cards. Successful expedition decks are preserved. The introductory draft is a three-match qualification tournament; fewer than two match wins ends the campaign. Defeat in a main expedition ends that expedition without preserving a victorious deck, but the campaign continues to the next scheduled expedition or, after the third, to the Grand Championship eligibility check. The player has fewer preserved decks available for the finale. At least three eligible archived decks are required to unlock the Grand Championship. If the player has fewer than three after the scheduled expeditions, the player fails to qualify for the finale. Unlimited grinding or rerolling of destinations should not be possible.

### Ironman and save integrity

**Established direction:** Rogue Draft is an enforced Ironman mode. Players may suspend and resume the campaign only from its latest committed state; they must not be able to reload an earlier state, undo committed choices, reroll destinations or draft picks, or replay a match to erase its result. Campaign progress must be saved automatically and survive closing and reopening the application. An interrupted session must not offer a means of obtaining a different outcome by reloading. The exact persistence and interrupted-match handling mechanisms require technical investigation. Failed expeditions cannot be retried within the same campaign.

### Prologue — Core Set Invitational

The opening stage is deliberately shorter and simpler than a main expedition:

- Select a draftable core set (e.g. Magic 2012, Core Set 2021 or Foundations); offering two or three randomly selected core sets is a working proposal.
- Complete a traditional eight-player, three-booster draft and build a minimum 40-card deck.
- Play a three-round Swiss mini-tournament against the original draft pod, with each match played best of three.
- No supplementary drafts, legacy choices, optional objectives or elaborate economy.
- Winning at least two of the three matches qualifies the player for Expedition I. Fewer than two match wins ends the campaign; a single match defeat is not sufficient to eliminate the player.

Upon qualifying through the prologue, archive the introductory deck and its final eligible sideboard. It counts towards Grand Championship eligibility without substituting for any of the three scheduled main expeditions.

### Choosing the next expedition

After the prologue and each of the first two main expeditions, the player is offered **three distinct randomly selected eligible regular environments**. Environments already attempted in the current campaign cannot recur. All unvisited regular environments are eligible at any of the three main expedition stages. Competitive difficulty increases through the strength of the opposition, not inherent difficulty ratings or stage restrictions on the historical environments. Each option shows the set or block, its mechanical character, and the likely level of opposition. Choosing one commits the player to that stage; the unchosen options are not added as extra mandatory expeditions.

A route might be:

| Stage | Offered environments | Selected example |
|---|---|---|
| Prologue | Magic 2012, Core Set 2021, Foundations | Magic 2012 |
| Expedition I | Innistrad block, Mirage block, Bloomburrow | Innistrad block |
| Expedition II | Theros block, Dominaria, Kaladesh block | Kaladesh block |
| Expedition III | Zendikar block, Duskmourn, Amonkhet block | Duskmourn |

This is illustrative, not a fixed sequence or chronological requirement. All three destination choices are regular environments. Special Invitationals unlocked by achievements are offered separately as optional side expeditions; they add to the campaign if accepted, never replace a main expedition or count towards the three scheduled main expeditions.

The detailed presentation of destination previews and the opponent difficulty curve remain to be tested.

There is no requirement for another layer of roguelite progression across completed campaigns. Persistent career records can provide continuity without changing the strength of the starting card pool.

## 4. Historical Limited environments

**The unit of an expedition is a historical Limited environment, not a plane.**

### Regular environments

- Traditional block era: each historical block is one environment, from Ice Age through Ixalan.
- Standalone era: Dominaria (2018) onwards, each draftable main expansion is a separate environment, even if consecutive expansions share a setting.
- Draftable core sets are reserved for the introductory environment pool, not main expedition choices.

The 25 historical blocks are Ice Age, Mirage, Tempest, Urza, Masques, Invasion, Odyssey, Onslaught, Mirrodin, Kamigawa, Ravnica, Time Spiral, Lorwyn–Shadowmoor, Alara, Zendikar, Scars of Mirrodin, Innistrad, Return to Ravnica, Theros, Tarkir, Battle for Zendikar, Shadows over Innistrad, Kaladesh, Amonkhet and Ixalan.

The block-to-set transition is documented by Wizards of the Coast in [Metamorphosis 2.0](https://magic.wizards.com/en/news/making-magic/metamorphosis-2-0-2017-06-12) and [Stages of Design](https://magic.wizards.com/en/news/making-magic/stages-of-design).

### Environment versus draft format

An environment defines its overall card pool and mechanical identity; a draft format specifies the actual boosters used at a given stage. A block can contain several draft formats, including mechanical resets or standalone draft phases. Full-block expeditions must not imply that all constituent sets were historically drafted together.

**Established direction:** use bonus boosters to express the progression of historical blocks. Begin with the original expansion and introduce subsequent expansions through the development stages in release order, where appropriate to the environment’s historical structure. For example, an Extended Theros expedition begins with a Theros draft, awards Born of the Gods boosters after its first tournament and Journey into Nyx boosters after its second tournament. Standalone environments award additional boosters from the same expansion. Compact profiles, blocks with unusual release structures and any necessary deviations from this baseline remain to be defined individually.

The master catalogue should eventually record:
- Environment ID, name, category, dates, editions and plane.
- Valid draft formats and booster definitions.
- Expedition-specific stage sequence, draft and development formats, pool-retention rules, and compact/extended variants.
- Dominant mechanics and archetypes.
- Associated opponents and champion candidates.
- Eligibility and unlock conditions.
- Forge compatibility and any known exceptions.

Products unsuitable for conventional booster draft should not be included by default.

## 5. Main expedition structure

### Common framework and environment-specific structures

**Established direction:** expeditions should not all use an identical internal structure. Each environment can have its own progression, reflecting its mechanical identity, release structure and historical draft formats. All expedition variants should preserve a common competitive arc: initial shared draft, qualification, opportunities to develop a deck or collection, a decisive championship, and preservation of the victorious deck. The stage count, booster mix, retention rules and competition formats may vary within that framework.

Illustrative expedition profiles (proposals, not finalized rules):

| Environment | Expedition identity | Possible progression |
|---|---|---|
| Innistrad block | Explore a changing block, including its mechanical reset. | Initial Innistrad draft; development drawing on Dark Ascension; a distinct Avacyn Restored stage in an extended expedition, with carryover rules adapted to the change in mechanics. |
| Scars of Mirrodin block | Explore the changing artifact and Phyrexian themes. | Introduce the later block expansions at development stages, adapting the collection and strategy as the environment evolves. |
| Bloomburrow | Explore a single, tightly defined Limited design space. | Initial draft followed by supplementary booster openings within the same expansion; deepen an existing archetype or pivot to a different one using the retained pool. |

These are campaign-specific examples, not claims about historical sanctioned booster configurations. Each profile must distinguish authentic draft formats from intentional campaign-specific formats, especially where a block contains a standalone draft phase. Card-pool availability, deck continuity, pod participation, eligibility and competitive balance must be defined for every variant. Avoid bespoke rules that do not meaningfully express the environment's identity.

### Baseline templates

**Established direction:** the finished mode offers Compact and Extended campaign lengths as a toggle selected at campaign creation. Extended is the preferred play experience; implement and test the four-match Compact template first to validate the core loop, not as the preferred long-term format. The templates are reference points rather than mandatory structures for every environment:

| Phase | Function | Player matches |
|---|---|---:|
| Arrival and initial draft | Join an eight-player pod and build a deck from the drafted collection. | — |
| Qualifying tournament | Compete against the original pod; qualification is required to continue. | 3 |
| Development | Retain the eligible card pool, open placement-based bonus boosters and refine the deck. | — |
| Environment championship | Face a lore-related champion, wherever possible, using an enhanced simulated draft pool. | 1 |
| Outcome | Preserve the deck on victory; on defeat, end the expedition without a champion deck. Continue the campaign in either case. | — |
| Total | Compact main expedition | 4 |

An additional regional championship (three more matches) provides the preferred seven-match Extended reference template, potentially with a further development phase before its final. When an expedition advances from an eight-player tournament to another eight-player tournament, retain the three qualifiers (including the player if qualified) and fill the remaining five seats with new opponents selected from the wider recurring opponent pool. No simulated parallel qualification tournaments are required. Environment-specific profiles may adapt the sequence to fit the chosen campaign length. Match counts and development rules must be verified by playtesting.

### Campaign length

| Stage | Compact format | Extended main expeditions |
|---|---:|---:|
| Prologue | 3 | 3 |
| Expedition I | 4 | 7 |
| Expedition II | 4 | 7 |
| Expedition III | 4 | 7 |
| Grand Championship | 3–5 | 3–5 |
| Total matches | 18–20 | 27–29 |
| Individual games (best of three) | 36–60 | 54–87 |

These are illustrative, successful-campaign counts for the baseline templates, excluding failed attempts, extra invitationals, qualification playoffs and the post-championship Commander epilogue. Environment-specific expedition variants may change these totals; compact variants should remain short and extended variants should justify their added length. The compact format retains the central draft–test–refine–retest loop while reducing the risk of a cumbersome campaign.

## 6. Drafting, tournaments and qualification

Core rules:

- Eight-player shared draft pods; AI competitors actually draft from the same packs.
- Opponent decks derive from their drafted pools.
- Normal Limited deckbuilding: minimum 40 cards, basic lands freely available, nonbasic copies limited by acquisition.
- Authentic card pools and booster distributions by default.

Provisional tournament rules:

| Parameter | Working proposal |
|---|---|
| Format | Three Swiss rounds |
| Matches | Best of three |
| Qualification | Top three of eight |
| Elimination | Fourth through eighth |
| Tiebreaks | Game-record seeding and decisive best-of-three qualification playoffs |

Ties affecting qualification are resolved through decisive best-of-three playoff duels rather than statistical tiebreakers alone. Seed tied players by their individual game record (game win percentage in the Swiss rounds). Where the number of tied players exceeds the remaining qualification places by more than can be resolved in a single duel, use a playoff bracket with the highest seeds receiving any necessary byes. For example, when three players share a 2–1 match record and two places remain, the best game record earns automatic qualification and the other two play a decisive Bo3 for the final place. Ties affecting placement rewards only are resolved by individual game record without additional matches. A further tiebreaker for identical game records and unusual multi-player playoff configurations remains to be defined and tested. Failure to qualify ends the current expedition, but after the introductory stage it does not end the campaign. Qualification remains necessary to progress within an expedition; elimination means losing the opportunity to archive that expedition’s champion deck rather than restarting or abandoning the campaign. The prologue uses a fixed two-match-win threshold rather than a top-three placement requirement; champion encounters use their own qualification formats.

## 7. Development and deck continuity

Drafting is the main means of acquiring resources, but not every encounter needs a fresh full draft.

**Established direction:** retain the existing deck and eligible card pool within the expedition and develop it by opening extra boosters. Full fresh redrafts and legacy-card resets are excluded from the current development design. Players may rebuild or refine their deck using the retained pool and newly acquired cards.

Within an expedition, players should be able to understand their decks through play and decide whether to refine an established strategy or reinvent it. Resource acquisition must remain finite: no grinding to acquire unlimited boosters or bypass competitive challenges.

### Placement-based development

**Established direction:** tournament placement determines the extra boosters awarded to qualifying participants. Retain the existing eligible pool and add the contents of the awarded boosters; no full redraft, card-exchange menu or legacy-card retention choice is required for the current design. The confirmed initial testing baseline is three boosters for first place, two for second and one for third; these quantities are balancing parameters that may be adjusted after playtesting. Booster sets follow the environment-specific historical progression described in Section 4, with all bonus boosters coming from the original set in standalone environments. AI competitors should be subject to equivalent rules.

Between expeditions, victorious decks are preserved in a Hall of Champions. They do not automatically supply cards to the next regular expedition. This protects the blank-slate nature of each new Limited environment. The qualifying prologue deck and victorious Special Invitational decks are also preserved and eligible for the Grand Championship.

**Established direction:** archive the exact winning main deck together with its final eligible Limited sideboard. The main deck remains fixed between championship matches; normal Limited sideboarding is allowed within each best-of-three match using only that archived sideboard. Do not permit full deck reconstruction or mixing cards from different archived decks. The preserved deck should record its origin, composition, competitive record and relevant achievements.

### Deck export restriction

**Established direction:** no decklist may be exported from an active Rogue Draft campaign until that specific deck has been saved in the permanent deck archive (the Hall of Champions for victorious Limited decks). Disable decklist copying, file export and equivalent built-in sharing or export routes before archival. Once archived, the saved decklist may be exported for retrospective analysis. The purpose is to prevent easy external deck evaluation or optimisation during the competitive run, including through AI assistants. Normal in-game deck viewing and editing remain available.

### Campaign collection

Maintain a separate campaign-wide collection of cards legitimately acquired from the prologue, all three main expeditions, and any completed or attempted special expeditions, subject to the final acquisition rules. This collection is distinct from the Hall of Champions and from the currently eligible Limited pool. Unused draft picks and sideboard cards remain relevant. Cards from completed expeditions remain in the campaign collection but cannot be reused in subsequent Limited stages merely because they are recorded there. The collection is used for the post-championship Commander epilogue, not to bypass normal Limited resource restrictions. Record ownership without duplicating cards when archiving decks.

## 8. Planeswalker opponents and the competitive circuit

The opponents should be familiar planeswalkers from across Magic's history, with lore-inspired competitive personalities rather than anonymous AI seats.

Illustrative profiles: Jace favours control and information; Chandra aggressive tempo and direct damage; Liliana attrition and recursion; Garruk creature combat; Nissa mana development and land synergies; Tezzeret artifact engines.

Personality parameters may include preferred colours and mechanics, mana curve, risk tolerance, synergy versus raw power, willingness to change colours, signal-reading, drafting competence and gameplay proficiency.

These are tendencies, not rigid colour restrictions. Opponents must adapt to the actual draft. The same planeswalker should be able to draft differently in different environments while remaining recognisable.

**Established direction:** maintain a large recurring pool of opponents, which may include local specialists, travelling competitors, veterans and champions. Draw five new opponents from this pool to fill the vacancies after an initial eight-player tournament in an extended expedition; the three qualifiers advance together. The five newcomers need not have competed in simulated parallel qualifying tournaments. The player can encounter the same rival across expeditions and campaigns. Generate each newcomer’s initial card pool through a simulated draft using the expedition’s original draft format, then grant bonus boosters from the development-stage expansion so that the newcomer has a comparable finite card pool to the returning qualifiers. In standalone environments, bonus boosters come from the original set. Each newcomer builds its own deck from its generated pool rather than receiving a predetermined deck. For the initial testing baseline, each newcomer receives a randomly assigned one, two or three bonus boosters, comparable to the qualification rewards. Quantities remain adjustable through playtesting. Roster selection criteria remain to be defined.

Career records should track head-to-head matches, tournament results, successful decks and championship achievements. These records persist independently of mechanical progression. Defeating a rival who has historically beaten the player should feel significant.

For ordinary competitors, difficulty should primarily arise from stronger drafting and gameplay, not artificial starting advantages. **Established direction:** each expedition champion is associated with that environment’s lore whenever possible and builds a deck from a simulated draft pool with extra development boosters beyond ordinary competitor rewards. The champion uses the same historical booster progression and legal Limited deckbuilding rules. The precise extra-booster allowance is an open balancing parameter. Forge's ability to model distinct AI personalities and skill levels requires technical investigation.

## 9. Special Invitationals

**Established direction:** stronger or more experimental sets are optional special expeditions unlocked by completing particular tasks during regular expeditions.

### Eligibility and purpose

| Category | Examples | Role |
|---|---|---|
| Modern Horizons | MH1, MH2, MH3 | High-powered, cross-mechanic Limited |
| Masters | Modern Masters, Eternal Masters, Ultimate Masters | Powerful historical archetypes |
| Remastered | Dominaria Remastered and similar products | Reinterpreted historical environments |
| Experimental | Mystery Booster and other compatible experimental formats | Unusual drafting constraints and interactions |
| Future optional formats | Chaos Draft, custom historical cubes | Further experiments, outside the initial scope |

Special Invitationals should encourage experimentation and exceptional performance rather than merely increase the quantity of content available. Higher-powered decks could provide valuable options in the final championship, but ordinary expeditions must remain sufficient to win the campaign.

### Optional tasks

Tasks can reward exceptional competitive performance, creative deckbuilding or personal rivalry milestones. They should never replace the normal qualification requirements.

Illustrative tasks, subject to balance and feasibility:
- Complete a regular expedition undefeated.
- Win a later competitive encounter with a second materially distinct deck using the current collection.
- Win an expedition with a monocolour deck or a challenging multicolour deck.
- Win without rares or mythics.
- Use cards from all three expansions of an eligible block in a victorious deck.
- Defeat a veteran rival against whom the player has a negative career record.

**Established direction:** each main expedition offers one optional challenge, revealed after the initial draft so it can relate to the player’s available materials. Task availability must account for the actual environment and stage. A three-expansion challenge, for example, cannot apply to a standalone expedition. The specific challenge catalogue, selection logic and thresholds remain provisional. Develop optional challenges and Special Invitationals only after the basic campaign works. Their first implementation uses a single competitive challenge: finish the three-round qualifying tournament with a 3–0 match record. Add further competitive, deckbuilding and rivalry-based challenges later.

### Invitation lifecycle

**Established direction:**
1. Complete the optional challenge during a main expedition.
2. Earn a single-use invitation to a randomly selected compatible special environment.
3. Offer the invitational separately from the three regular destination choices. Accept it after the current expedition, or store it until a later expedition transition, including the transition after Expedition III and before the Grand Championship eligibility check. Multiple earned invitations may be stored.
4. On victory, preserve its champion deck and return to the main campaign at the same stage. No special expedition replaces a main expedition or counts towards the three scheduled main expeditions. Its archived deck counts towards the three-deck Grand Championship minimum and can compensate for defeat in a main expedition.
5. On defeat, return to the main campaign without a champion deck from that invitational. The used invitation is not refunded.
6. Unused invitations expire when the player enters the Grand Championship. Special Invitationals do not offer challenges that unlock further Invitationals.

The three scheduled main expeditions can therefore yield up to three invitations; the optional content is finite and cannot be chained indefinitely.

Special expeditions should be appropriately demanding, but their benefits must not make them compulsory in practice. Completion records may persist across campaigns without providing automatic card advantages.

## 10. The Grand Championship

**Established direction:** the Grand Championship is a multi-deck duel against an exceptionally powerful adversary from Magic’s history. The adversary commands three thematically coherent decks, faced in a predetermined order of increasing difficulty. After qualifying through the prologue and completing or being eliminated from the three scheduled main expeditions, the player must have at least three eligible archived decks to enter. Expedition defeats reduce the available repertoire and may prevent qualification.

- Register exactly three eligible archived decks, selected from the qualifying core-set prologue, victorious main expeditions and victorious Special Invitationals. All three sources count equally towards the minimum deck count.
- Play a series of best-of-three matches against the final opponent, using each archived main deck and its own eligible sideboard under normal Limited sideboarding rules. The player faces the adversary’s three decks in their fixed, escalating order. Each match victory unlocks the next adversary deck; on a match defeat, that adversary deck remains the current challenge. Recorded defeats cannot be undone.
- Select a registered deck that has not yet won a championship match for each match; a deck that loses may be selected again for a subsequent match, without undoing the recorded loss.
- Each registered deck must contribute one match victory. After its victory, that deck is retired from the championship and cannot be selected again.
- Win the championship by securing three match victories, one with each registered deck, before accumulating three match defeats. Three match defeats end the championship unsuccessfully.
- The finale therefore consists of three to five best-of-three matches. A larger archived repertoire offers greater choice during registration, not additional attempts or extra registered decks.

The multi-deck duel preserves the identity of the player's creations and prevents relying exclusively on a single strongest deck. The separate Commander epilogue remains the place for cross-expansion deckbuilding.

**Established direction:** the long-term design includes a roster of possible final adversaries, with one adversary selected for each campaign. The minimum viable prototype will develop and balance a single adversary and its three themed, escalating decks before expanding the roster.

**Open decisions:** the identity of the prototype adversary, the composition of its three decks, the precise difficulty progression and the eventual roster selection mechanism remain to be defined and tested.

### Commander epilogue — post-championship challenge

**Established direction:** keep Commander separate from the main Limited campaign. Winning the Grand Championship unlocks an optional, finite post-game challenge in which the player constructs a new Commander deck from the campaign collection. The existing championship remains the competitive culmination of the Limited journey; the epilogue is its creative culmination.

- Combine the legitimately acquired cards from across the campaign, including the prologue, regular expeditions, optional Special Invitationals and unused draft picks.
- Choose an eligible commander from the acquired collection and construct a 100-card singleton Commander deck, respecting normal colour identity and deckbuilding rules, with basic lands freely available.
- Face a finite set of challenging opponents using the resulting deck. Opponents, encounter count, difficulty and defeat/retry rules are provisional.
- The epilogue neither replaces the Grand Championship nor requires a parallel Commander deckbuilding project during the regular expeditions. It does not turn the campaign into an open-ended collection grind.

This should make drafting feel closer to paper Magic: even cards that never made a Limited deck may become valuable components of a later constructed deck. Test whether compact and extended campaigns reliably produce enough legal, distinct cards within at least one acquired commander's colour identity. If the 100-card requirement proves impractical, consider a 60-card singleton, Brawl-style variant without a Standard-only restriction; this is a contingency to test, not the chosen default.

## 11. Lessons from existing Forge modes

| Mode | Retain | Avoid |
|---|---|---|
| Draft | Shared pods, uncertainty, distinctive Limited formats | Disposable decks |
| Quest | Constrained collections and deck development | Open-ended grinding and diminishing returns |
| Planar Conquest | Distinct environments and directed advancement | Endless accumulation |
| Rogue Commander | Focused runs and consequential choices | Redundant progression layers |

The progression system is primarily the collection of decks the player has created and proven worthy through competition, complemented by a campaign-wide collection that supports the separate Commander epilogue.

## 12. Outstanding decisions

| Priority | Decision |
|---|---|
| High | Build a master catalogue of regular and special historical environments. |
| High | Test the three-match prologue and Compact campaign template first; then develop the preferred Extended template and campaign-start length selection. Test game-record playoff seeding, byes and placement tiebreaks; define a fallback for identical game records. |
| High | Design environment-specific expedition profiles for historical blocks and standalone sets, including how stage structure, draft formats and retained collections adapt to mechanical changes. |
| High | Test and balance the confirmed 3/2/1 bonus-booster ladder and equivalent AI rewards; specify the bonus booster release sequence for individual historical expedition profiles. |
| High | Test archived main-deck preservation and normal Limited sideboarding in the finale. |
| High | Investigate differentiated AI drafting personalities and lore-related champion selection; prototype simulated draft-pool generation and test newcomer and champion booster allowances. |
| Medium | After the core campaign works, implement and test the 3–0 qualification challenge and single-use invitation lifecycle; expand the challenge catalogue and selection logic later. |
| High | Test the three-option destination selection, exclusion of previously attempted environments, destination previews and opponent difficulty progression. |
| High | Define and balance one Grand Championship adversary and its three themed decks for the minimum viable prototype; expand to a roster later. |
| Medium | Test campaign duration and increasing opponent difficulty. |
| Medium | Test Commander epilogue collection sufficiency, commander eligibility, encounter count and whether a shorter singleton format is needed. |
| Low | Consider relics, currencies and special draft privileges only if needed. |

## 13. Development approach

The first practical design task is the environment catalogue. The minimal core prototype should first validate the core-set prologue, destination selection, the Compact regular expedition template, placement-based booster development, deck archival and the Grand Championship before introducing a large roster or complex progression. Optional challenges and Special Invitationals are deferred until the basic campaign works; their first implementation will use the 3–0 qualifying-tournament challenge and the established single-use invitation lifecycle. The final challenge in the minimum viable prototype uses one adversary with three predetermined, progressively harder thematic decks; a roster of alternative final adversaries is deferred until the initial prototype is validated. After validating the Compact prototype, develop the preferred Extended format and expose both lengths as a campaign-start toggle. Then prototype contrasting block and standalone environment profiles in both length variants to test their mechanical identity, continuity and pacing. After the core campaign is working, prototype the Commander epilogue with actual campaign-generated collections, rather than hand-picked card pools. Exact implementation paths and Forge APIs must be verified against its current codebase.

---

**Core design statement:** Rogue Draft is a finite competitive journey through Magic's history. Players improvise within constrained environments, refine distinctive decks, develop rivalries and preserve their finest creations for an ultimate championship. Exceptional performance or experimentation can open optional, more demanding Limited environments. After the Limited championship, the Commander epilogue lets the player create something new from the collection accumulated across that journey.
