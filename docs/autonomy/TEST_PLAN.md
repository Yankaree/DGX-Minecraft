# Test Plan — DGR Minecraft Plugin

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** Accepted Decisions 4.3–4.7; docs/research/*  
**Policy:** Builds and tests run exclusively on GitHub Actions (no local builds/tests).  
**Date:** 2026-12-21  

---

## 1. Test philosophy

Testing is part of implementation, not a final optional phase. The suite validates **invariants**, not merely that methods execute. Pure Java classes (Match, Player, Cup, MatchManager) are unit-testable without a Bukkit server; Paper-dependent code (DgrPlugin) is tested via compilation + CI.

---

## 2. Test categories

| Category | Focus | Example |
|----------|-------|---------|
| Unit | Pure Java classes in isolation | Player intoxication, Cup reservation |
| Integration | Match + Player + Cup together | Match lifecycle, join/leave, elimination |
| Match lifecycle | WAITING→SELECTING→RESOLVING→ENDED | startMatch, generateCups |
| Multiplayer | N players, server-authoritative | reserveCup exclusivity, simultaneous elimination |
| Selection timeout | 15-second deadline, auto-select | (future, scheduler) |
| Auto-selection | Server picks cup for unselected player | (future, AD-4.5 gated) |
| Cup reservation | Exclusive reservation, one per player | CupTest, MatchCupTest |
| Hidden value | Cup value not exposed to players | Cup.getValue() server-side only |
| Snapshot consistency | Resolution doesn't mutate during calc | (future Milestone 4) |
| Simultaneous resolution | All outcomes computed before commit | (future Milestone 4) |
| Intoxication boundary | 199 / 200 / >200 | MatchTest |
| Elimination | Immediate at >=200; spectator transition | MatchTest |
| Spectator isolation | Spectators cannot participate | MatchTest |
| Match termination | End state, victory eval | (future, victory condition unresolved) |
| Reconnect/disconnect | leavePlayer during selection/resolution | MatchTest |
| Invalid/duplicate selection | reserveCup validation | MatchCupTest |
| Reservation conflict | Two players same cup | MatchCupTest |
| Server shutdown/restart | State persistence | (future) |

---

## 3. Explicitly required tests (from master directive section 9)

| Test | Status | Location |
|------|--------|----------|
| Intoxication 199 | Done | MatchTest.intoxication199NotEliminated |
| Intoxication 200 | Done | MatchTest.intoxication200Eliminated |
| Intoxication above 200 | Done | MatchTest.intoxicationAbove200Eliminated |
| Simultaneous eliminations | Done | MatchTest.simultaneousEliminationBothPlayers |
| Multiple players threshold same round | Done | MatchTest.simultaneousEliminationBothPlayers |
| Selection deadline expiration | Future | (scheduler not yet implemented) |
| Player disconnect during selection | Partial | MatchTest.leaveDuringResolvingTransitionsToSpectator |
| Player disconnect during resolution | Partial | MatchTest.leaveDuringResolvingTransitionsToSpectator |
| Invalid selection attempts | Done | MatchCupTest.reserveCupRejectsUnknownPlayer, Eliminated, UnknownCup |
| Duplicate selection attempts | Done | MatchCupTest.oneCupPerPlayer |
| Cup reservation conflicts | Done | MatchCupTest.reserveCupExclusive |
| Match termination | Future | (victory condition unresolved) |
| Server shutdown/restart | Future | (persistence not yet implemented) |

---

## 4. Current test coverage (Milestones 1–3)

- `DgrPluginTest` — plugin name constant, threshold constant (smoke)
- `PlayerTest` — initial intoxication 0, add, select/clear cup, negative rejection, equals by UUID
- `MatchTest` — join/leave, start lifecycle, 199/200/>200, simultaneous elimination, spectator, leave during resolving, counts
- `MatchManagerTest` — create/get/remove/duplicate
- `CupTest` — value range, reject out-of-range, reserve/release, exclusivity, null rejection, equality
- `MatchCupTest` — 3 cups, values 0-6, cup IDs 0/1/2, exclusivity, one per player, release, leave releases, regen clears

All run via `mvn -B test` on GitHub Actions.

---

## 5. Future test needs (Milestones 4–8)

- Snapshot-based simultaneous resolution consistency
- Cup selection 15-second deadline + auto-selection (blocked by AD-4.5 for >3 players)
- Card interaction tests (Milestone 6)
- Dynamic rule interaction tests (Milestone 7)
- Version compatibility tests (Milestone 8)
- Reconnection/disconnect during selection & resolution
- Match termination + victory condition
- Server shutdown and restart state

---

## 6. CI test execution

- Command: `mvn -B -q test`
- Surefire includes `**/*Test.java` and `**/*Tests.java`
- Failures fail the build; PR cannot merge until green
