# Original Game Research — Drunken Goddess Reflux

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Researched:** 2026-12-21  
**Primary source:** drunkengoddessreflux.org (unofficial fan wiki, verified Dec 11, 2026, Steam v1.0 Build 27229662)  
**Official game:** Steam store page (app 4150720), Alliance Arts / WHO YOU, released Dec 8, 2026, $4.99  
**Confidence note:** The wiki is fan-run and explicitly states it is not affiliated with Alliance Arts or WHO YOU. All gameplay facts below cite wiki sources; treat as verified-by-wiki, not official developer documentation.

---

## 1. Game identity

| Attribute | Value | Source |
|-----------|-------|--------|
| Title | Drunken Goddess Reflux (JP: PUKEY GODDESS SHOT TRICK; CN: 酒鬼女神的酒诡) | wiki homepage |
| Developer | Alliance Arts, WHO YOU (Fuyuki Hayashi) | wiki |
| Publisher | Alliance Arts | wiki |
| Release | Dec 8, 2026 (Steam Windows, Build 27229662 v1.0) | wiki |
| Platform | Windows PC (Steam), Steam Cloud | wiki |
| Price | $4.99 / ¥666 | wiki |
| Genre | Single-player Russian-roulette drinking survival / card duel | wiki |
| Core loop | 3-glass shot duel vs. Femme Soule; win 3 duels per Story Level; explore Pandemonium between matches | wiki gameplay |

**Important:** The original game is SINGLE-PLAYER (player vs. Femme Soule demon). The Minecraft adaptation is MULTIPLAYER (server-authoritative, multiple players). See MULTIPLAYER_ADAPTATION.md.

---

## 2. Core duel loop (verified, v1.0)

| Step | Name | Behavior | Source |
|------|------|----------|--------|
| 1 | Bar setup | 3 mystery shot glasses of differing ABV appear, sometimes altered by Femme's active rule. Coins can be spent on *Change* to reroll. | wiki gameplay |
| 2 | Card phase | Play Drunken Deception cards whose minimum intoxication requirement is met. Greyed-out cards = too sober. | wiki gameplay |
| 3 | Trade shots | Player picks a glass and drinks; Femme takes from remaining glasses. Intoxication rises toward each side's cap. | wiki gameplay |
| 4 | Settlement | First to overflow their intoxication cap vomits and loses. Exceeding cap by 10+ = Overkill (+10 bonus coins / room events). | wiki gameplay |
| 5 | Progression | Win 3 duels per Story Level to claim keys (Silver L1, Golden L2, endgame L3). | wiki gameplay |

---

## 3. Intoxication & Overkill (verified)

| Concept | Behavior | Source |
|---------|----------|--------|
| Intoxication | Rises when drinking; compared to a max cap. | wiki gameplay |
| Max intoxication cap | Per-character cap; overflow = vomit = lose duel. | wiki gameplay |
| Overkill (+10) | Triggered when intoxication exceeds max cap by 10+ points. Overkilling Femme = extra coins + room visits. Taking Overkill loss can trigger *Darling Died* ending. | wiki gameplay |
| Player Level | Fills from cumulative intoxication; persists across New Games and Game Overs. | wiki gameplay |
| Candles (lives) | Unlocked at Player Levels 3, 6, 10 (max 3 lives). Losing with a candle = wake in restroom; losing with 0 = *Perdition* (Game Over). | wiki gameplay |
| Cool Off cost | Lowers current intoxication but permanently shrinks Max Intoxication cap for the run; 3× use in a match triggers *Self-Pollution* bad ending. | wiki gameplay |

**Minecraft adaptation note (Accepted Decision 4.3):** Elimination threshold = 200. Reaching/exceeding 200 = immediate elimination. Scoreboard displays intoxication. This differs from the original (per-duel cap + lives), which is an explicit adaptation decision for multiplayer.

---

## 4. Drunken Deception cards (verified, 12 total)

| Card | Type | Effect (v1.0) | Intoxication gate (typical) | Lv.1–4 scaling |
|------|------|---------------|-----------------------------|----------------|
| Check | Basic | Reveal ABV of 1 hidden shot glass. | 1–2 | Lv.2–4 add chances to reveal additional glasses (up to 90% bonus at Lv.4) |
| Double-Fist | Basic | End card phase; drink 2 glasses while Femme takes the last 1. | 1–2 | Up to 50% chance to halve intoxication taken from the 2 glasses |
| Cool Off (Ice Pick) | Basic | Lower current intoxication (−8 at Lv.2), permanently lower Max Intoxication cap. | 1–2 | Lv.1 lowers max cap by 3; Lv.2 by 2; 3×/match = Self-Pollution bad ending |
| Demon's Blessing | Special | Multiply/double ABV of a chosen shot glass. | — | Combo piece for pushing into +10 Overkill |
| Bell of Confusion | Special | Force Femme to drink 2 glasses instead of 1 (backfire/skip risk at low levels). | — | Success scales to 100% forced double-drink at Lv.4 |
| Breakthrough | Special | Smash a target shot glass off the bar (clear dangerous glass / skip drinking). | — | Higher levels yield bonus Check utility alongside removal |
| Doping | Special | Generate Demon's Liver status cards based on drinks consumed to mitigate incoming intoxication. | — | Higher levels improve mitigation efficiency |
| Heaven or Hell | Special | Flip coin to transform selected glass into Water (ABV −3) or Hellspirytus (ABV 9). | — | Coin spin slows: 50% Lv.2, 25% Lv.3, 10% Lv.4 |
| Resetting Shot | Special | Reroll/refresh cards currently in hand. | — | Bonus chance to draw Check: 25% Lv.2, 50% Lv.3, guaranteed Lv.4 |
| Pukey Kiss | Special | Transfer accumulated intoxication onto Femme; win = Goddess Fragment. Counts down from max intoxication. | — | Unlocked via Lustful Soul I → Asmoretto; Lv.2/3 grant +1/+2 Check cards |
| Demon's Liver | Status | Generated by Doping; temporarily reduces ABV/intoxication taken when drinking. | — | Reduction scales with Doping rank |
| Bad Buzz | Status | Forced into hand by Hangover rule (Lv.4+); increases intoxication gain while held (2 turns). | — | Persists 2 turns then discards |

**Card conflicts with accepted decisions:**
- Double-Fist: "drink 2 glasses" conflicts with 4.4 (one cup per player per round) — document and propose multiplayer adaptation, do not silently change cup rules.
- Cool Off permanently lowers max cap — has no direct equivalent in the fixed-threshold Minecraft model; adaptation question.
- Pukey Kiss transfers intoxication to opponent — multiplayer adaptation needed (target selection among players).

**No coin/economy system in initial version (Accepted Decision 4.6).** The original uses coins for Change and Souls; the Minecraft version omits this initially.

**Card distribution, activation timing, ownership, usage limits, round availability remain design questions** — do not invent final rules.

---

## 5. Femme's Deception rules (verified, 8 total)

| Rule | Change cost | Level | Effect |
|------|-------------|-------|--------|
| Water Chaser | 50 coins | Lv.1–2 | Adds Water (ABV −3) to shot-glass pool |
| Double | 100 coins | Lv.1–2 | Doubles every drink's ABV (×2), doubles coins, fills Femme's rule gauge twice as fast |
| Hellspirytus | 100 coins | Lv.1+ | Adds Hellspirytus (ABV 9) to pool |
| Triple | 100 coins | Lv.3–5 | Triples every drink's ABV (×3) and coin values; triggers Femme's next rule on very next turn |
| Astaquila | 200 coins | Lv.3–5 | Halves Femme's current intoxication; adds Astaquila (ABV = her halved intoxication) to pool |
| Armageddon | 200 coins | Lv.3–5 | Replaces drink pool with only Water (−3) and Hellspirytus (9) |
| Brain Fog | 200 coins | Lv.3–5 | Increases minimum intoxication requirement for every card by +20 |
| Hangover | 200 coins | Lv.4–5 | Converts a random card in hand into Bad Buzz curse |

**Rule triggers:** Every three drinks Femme takes, she activates a new rule. On higher Story Levels and 99 Showdowns, multiple rules can stack.

**Candidate rules for Minecraft (Accepted Decision 4.7):** Water Chaser, Double, Hellspirytus, Triple, Astaquila, Armageddon, Brain Fog, Hangover. Number of rules, activation timing, duration, expiration, stacking, interactions unresolved until researched/documented.

---

## 6. Drinks / ABV (verified)

| Drink | Default ABV | How it appears |
|-------|-------------|----------------|
| Hellmouth (base) | 1 | Default pool |
| Hellquila (base) | 5 | Default pool |
| Water | −3 | Water Chaser / Armageddon / Heaven or Hell |
| Hellspirytus | 9 | Hellspirytus / Armageddon / Heaven or Hell |
| Astaquila | Dynamic | Femme's Astaquila rule (Lv.3+); ABV = half of Femme's newly halved intoxication |
| Lucifabsinthe | 1 | Prideful Soul I (Sin Soul, 50 coins) |
| Belphemead | 1 | Slothful Soul I |
| Asmoretto | 1 | Lustful Soul I (after One-Night Stand) — unlocks Pukey Kiss |
| Satavodka | 5 | Wrathful Soul I |
| Mammotreau | 5 | Greedy Soul I |
| Leviavit | 5 | Envious Soul I |
| Beelzebourbon | 5 | Gluttonous Soul I |

---

## 7. Sources

| # | Source | Type | Checked |
|---|--------|------|---------|
| 1 | https://drunkengoddessreflux.org/ | Fan wiki (homepage) | 2026-12-21 |
| 2 | https://drunkengoddessreflux.org/wiki/gameplay/ | Gameplay, cards, drinks, Overkill | 2026-12-21 |
| 3 | https://drunkengoddessreflux.org/wiki/cards/ | Cards & Femme's rules database | 2026-12-21 |
| 4 | https://store.steampowered.com/app/4150720/Drunken_Goddess_Reflux/ | Official Steam store page | cited by wiki |

**Source reliability:** The wiki explicitly disclaims affiliation with Alliance Arts/WHO YOU and labels itself unofficial. Facts are sourced to Steam store, Steam Community Guides, Steam achievements, and Games Press (Alliance Arts press release). Treat gameplay mechanics as "verified by fan wiki" — confirm against official sources where possible before finalizing card/rule implementations.

---

## 8. Verified vs. interpretation vs. new

| Category | Examples |
|----------|----------|
| Verified original-game mechanics | 3-glass duel, card intoxication gates, Overkill +10, Player Level/Candles, card effects table, Femme's rules table, drink ABVs |
| Reasonable interpretations | Cup values 0–6 (Minecraft design decision, not from original), 15-second selection (Minecraft design decision) |
| New Minecraft-specific mechanics | Elimination threshold 200, server-authoritative match state, shared cups reserved by one player, snapshot-based simultaneous resolution, scoreboard |
| Unresolved questions | Card distribution, activation timing, ownership, usage limits, round availability; dynamic rule count/timing/stacking; three-cup vs. player-count conflict |
