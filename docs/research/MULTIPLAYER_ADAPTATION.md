# Multiplayer Adaptation — Drunken Goddess Reflux

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/research/ORIGINAL_GAME_RESEARCH.md  
**Key constraint:** Original game is SINGLE-PLAYER (player vs. Femme Soule demon). Minecraft adaptation is MULTIPLAYER (N players, server-authoritative).

---

## 1. Original → Multiplayer mapping

| Original (single-player) | Minecraft multiplayer adaptation | Basis |
|--------------------------|----------------------------------|-------|
| Player vs. Femme Soule (1 demon opponent) | N players compete against each other | Accepted Decision 4.2 (multiplayer mandatory, server-authoritative) |
| Femme holds cards/rules against player | Server holds/rules apply to all players | Server-authoritative |
| Per-duel intoxication cap | Fixed elimination threshold 200 | Accepted Decision 4.3 |
| 3 glasses shared between player & Femme | 3 shared cups, each reservable by one player | Accepted Decision 4.4 |
| Player picks 1 glass, Femme takes remaining | Every eligible player selects exactly 1 cup | Accepted Decision 4.4 |
| First to overflow loses | Reaching ≥200 = immediate elimination; → spectator | Accepted Decision 4.3 |
| Win 3 duels per Story Level | Victory condition unresolved (last standing? first to X?) | Unresolved question |

---

## 2. The three-cup vs. player-count conflict (Accepted Decision 4.5)

**The conflict:** Exactly 3 shared cups; each cup reservable by one player only; every eligible player must select exactly 1 cup; match may contain more than 3 eligible players. These cannot all hold when >3 eligible players.

**Prohibited workarounds (do not implement without approval):**
- Generate extra cups
- Allow multiple players to reserve the same cup
- Exclude players
- Change the mandatory selection rule
- Alter the three-cup rule

**Candidate alternatives (documented, NOT implemented):**

| Alternative | Description | Consequences |
|-------------|-------------|--------------|
| A. Cap eligible players at 3 per match | Only 3 players may be eligible/active each round; others wait/spectate | Excludes players from active play; contradicts "every eligible player must select" unless eligibility is redefined |
| B. Rotating subsets | 3 players selected per round to cup-select; others spectate or queue | Rotation complexity; players may sit out multiple rounds |
| C. Sequential sub-rounds | Multiple 3-cup sub-rounds per match round so all players eventually select | Prolongs round; simultaneous-resolution purity compromised across sub-rounds |
| D. Re-define "eligible" | Eligibility itself is limited to 3 (e.g., first 3 to join) | Redefines participation; may feel arbitrary |

**Status:** Unresolved. Documented in docs/decisions/. Continue implementing unrelated systems while this remains open. Do not implement a workaround without explicit user approval.

---

## 3. Server-authoritative responsibilities (Accepted Decision 4.2)

The server owns all gameplay state. Clients must never be trusted:

- Match state
- Player participation
- Cup ownership
- Selection deadlines
- Random generation
- Drinking resolution
- Intoxication values
- Card effects
- Dynamic rules
- Elimination
- Spectator transitions
- Victory conditions

---

## 4. Intoxication & elimination in multiplayer (Accepted Decision 4.3)

- Every player begins at intoxication 0.
- Elimination threshold = 200.
- Reaching/exceeding 200 = immediate elimination.
- Scoreboard displays each active player's intoxication + match info.
- Eliminated players → spectator mode.
- Spectators cannot participate in active gameplay.

---

## 5. Simultaneous resolution (Accepted Decision 4.4)

All drinking results resolve simultaneously in one logical server-side resolution:
1. Snapshot match + player state
2. Calculate all outcomes without mutating live state
3. Commit results atomically (logical gameplay level)
4. Apply intoxication
5. Eliminate players
6. Evaluate victory conditions
7. Begin next round if appropriate

Player processing order must never affect gameplay outcomes.

---

## 6. Player states

| State | Can select cup | Can drink | Can activate cards | Spectates |
|-------|----------------|-----------|--------------------|-----------|
| Active/eligible | Yes | Yes | Yes | No |
| Selected (cup reserved, awaiting resolution) | No (already selected) | Yes | Yes | No |
| Eliminated | No | No | No | Yes |
| Spectator | No | No | No | Yes |

---

## 7. Selection flow (per round)

1. 3 cups generated, values 0–6 random, hidden.
2. Eligible players select exactly 1 cup each (15-second deadline).
3. Cannot change after confirmation.
4. Deadline expiry → server auto-selects an available cup for unselected eligible players.
5. All selections finish before drinking resolution.
6. Simultaneous resolution; intoxication applied; eliminations; victory check; next round.

---

## 8. Open multiplayer design questions

1. Victory condition for N players (last standing, first to X wins, etc.).
2. How players join/leave mid-match.
3. Reconnection and disconnect handling during selection/resolution.
4. Whether intoxication threshold 200 scales with player count.
5. Card target selection in multiplayer (Double-Fist, Pukey Kiss, Bell of Confusion).
6. Dynamic rule application across N players.
