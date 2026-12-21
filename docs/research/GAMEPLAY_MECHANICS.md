# Gameplay Mechanics — Drunken Goddess Reflux Minecraft Adaptation

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/research/ORIGINAL_GAME_RESEARCH.md (verified fan wiki, Steam v1.0 Build 27229662)  
**Status:** Research informing implementation. Accepted decisions (4.x) override/adapt where noted.

---

## 1. Mechanic registry

Each entry records: original name, behavior, trigger, effects, duration/limitations, interactions, Minecraft representability, multiplayer implications, decision (preserve/adapt/postpone/exclude), confidence, source.

### 1.1 Three-shot-glass duel (core loop)

| Field | Value |
|-------|-------|
| Original name | 3-glass Russian roulette drinking duel |
| Original behavior | 3 mystery shot glasses of differing ABV; player picks one and drinks; opponent (Femme) takes from remaining; first to overflow intoxication cap loses |
| Trigger | Start of each duel/round |
| Effects | Intoxication rises; overflow = vomit = lose |
| Duration | One duel |
| Interactions | Modified by Femme's Deception rules and Drunken Deception cards |
| Representable in Minecraft | Yes (adapted as 3 shared cups) |
| Multiplayer implications | Original is 1v1 vs. demon; Minecraft is N-player with 3 shared cups — see conflict 4.5 |
| Decision | ADAPT (3 shared cups, one reservation each) |
| Confidence | High (wiki gameplay page) |
| Source | drunkengoddessreflux.org/wiki/gameplay/ |

### 1.2 Intoxication

| Field | Value |
|-------|-------|
| Original name | Intoxication / max intoxication cap |
| Original behavior | Rises when drinking; overflow cap = vomit = lose duel; per-duel cap |
| Trigger | Drinking a shot |
| Effects | Toward cap; overflow loses duel |
| Duration | Persists through duel; Player Level fills cumulatively |
| Interactions | Cool Off lowers current but shrinks cap; cards modify gain |
| Representable in Minecraft | Yes |
| Multiplayer implications | Accepted Decision 4.3: every player starts at 0; elimination threshold 200 (fixed, not per-duel cap); scoreboard displays intoxication; eliminated → spectator |
| Decision | ADAPT (fixed threshold 200, elimination, scoreboard) per Accepted Decision 4.3 |
| Confidence | High |
| Source | wiki gameplay page; Accepted Decision 4.3 |

### 1.3 Overkill (+10)

| Field | Value |
|-------|-------|
| Original name | Overkill |
| Original behavior | Exceeding max cap by 10+ triggers Overkill; bonus coins + room events; Overkill loss can trigger *Darling Died* ending |
| Trigger | Intoxication exceeds cap by 10+ |
| Effects | Bonus coins, room events, ending flags |
| Duration | Immediate |
| Interactions | Cards/rules that raise ABV increase Overkill risk |
| Representable in Minecraft | Partially (coins/room events/endings not in initial scope) |
| Multiplayer implications | No coin economy in initial version (Accepted Decision 4.6); could map to a scoring/achievement concept later |
| Decision | POSTPONE (no coin system initially) |
| Confidence | High |
| Source | wiki gameplay page |

### 1.4 Card phase (intoxication gate)

| Field | Value |
|-------|-------|
| Original name | Drunken Deception card phase |
| Original behavior | Play cards whose minimum intoxication requirement is met; greyed-out if too sober; Brain Fog adds +20 to all thresholds |
| Trigger | Before picking a glass, each round |
| Effects | Card effects applied; some end card phase early (Double-Fist) |
| Duration | One selection phase per round |
| Interactions | Card levels Lv.1–4; gates 1/14/26/38 typical |
| Representable in Minecraft | Yes (card eligibility by intoxication) |
| Multiplayer implications | Each player has own hand; server-authoritative card activation |
| Decision | ADAPT (Milestone 6, after research approval) |
| Confidence | High |
| Source | wiki gameplay + cards pages |

---

## 2. Card effects adapted for Minecraft (candidate, Milestone 6)

These are proposals pending research/spec approval. Do not implement until approved.

| Card | Original effect | Minecraft adaptation candidate | Conflict notes |
|------|----------------|-------------------------------|----------------|
| Check | Reveal ABV of 1 hidden glass | Reveal value of 1 cup | Does not conflict with hidden-value rule if revealed only to holder |
| Double-Fist | Drink 2 glasses, Femme takes last | Drink from 2 cups? | CONFLICTS with one-cup-per-player (4.4) — propose adaptation, do not silently change |
| Cool Off | Lower intoxication, permanently lower max cap | Lower current intoxication | Permanent cap reduction has no equivalent in fixed-threshold model — adaptation question |
| Demon's Blessing | Double ABV of a glass | Double a cup's value | — |
| Bell of Confusion | Femme drinks 2 glasses | Force another player to take extra? | Multiplayer target selection needed |
| Breakthrough | Smash a glass | Remove a cup from pool | Reduces cups below 3 — conflict with 4.4 |
| Doping | Generate status cards to mitigate intoxication | Status effect reducing gain | — |
| Heaven or Hell | Flip coin: glass → Water (−3) or Hellspirytus (9) | Randomize cup value to low/high | — |
| Resetting Shot | Reroll cards in hand | Reroll available cards | — |
| Pukey Kiss | Transfer intoxication to Femme | Transfer intoxication to another player | Multiplayer target selection needed |

---

## 3. Dynamic rules (candidate, Milestone 7)

| Rule | Original effect | Minecraft adaptation candidate |
|------|----------------|-------------------------------|
| Water Chaser | Add Water (−3) to pool | Add a −3 cup option |
| Double | ×2 ABV, ×2 coins | ×2 cup values |
| Hellspirytus | Add Hellspirytus (9) | Add a high-value cup |
| Triple | ×3 ABV | ×3 cup values |
| Astaquila | Halve opponent intoxication, add dynamic cup | Halve a player's intoxication |
| Armageddon | Pool = only Water (−3) and Hellspirytus (9) | Restrict cup values to extremes |
| Brain Fog | +20 to all card thresholds | Raise card eligibility gates |
| Hangover | Random card → Bad Buzz curse | Apply penalty status |

Unresolved: number of rules per round, activation timing, duration, expiration, stacking, interactions (Accepted Decision 4.7).

---

## 4. Minecraft-specific mechanics (new, not from original)

| Mechanic | Behavior | Source |
|----------|----------|--------|
| Shared cup system | 3 cups per round, values 0–6 random, one reservation each, hidden until resolution | Accepted Decision 4.4 |
| Selection deadline | 15 seconds, auto-select on expiry, cannot change after confirm | Accepted Decision 4.4 |
| Snapshot-based simultaneous resolution | Snapshot → calculate → commit → eliminations → victory → next round | Accepted Decision 4.4 |
| Scoreboard | Displays intoxication + match info | Accepted Decision 4.3 |
| Spectator mode | Eliminated players cannot participate | Accepted Decision 4.3 |

---

## 5. Unresolved questions

1. Three-cup vs. player-count conflict (Accepted Decision 4.5) — cannot all hold when >3 eligible players.
2. Card distribution, activation timing, ownership, usage limits, round availability.
3. Dynamic rule count per round, timing, duration, expiration, stacking, interactions.
4. Whether elimination threshold 200 scales with player count.
5. Victory condition for N-player (last standing? first to X?).

---

## 6. Confidence levels

- High: core 3-glass loop, card list/effects, Femme's rules, drink ABVs, Overkill, Player Level/Candles (all directly from wiki gameplay/cards pages).
- Medium: Minecraft adaptations (threshold 200, 15s selection, snapshot resolution) — these are accepted design decisions, not original mechanics.
- Low: multiplayer adaptations of opponent-targeting cards (Double-Fist, Pukey Kiss, Bell of Confusion) — unverified, require design.
