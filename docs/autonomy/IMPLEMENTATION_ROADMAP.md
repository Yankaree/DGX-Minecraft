# Implementation Roadmap — DGR Minecraft Plugin

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** Master directive section 8; docs/research/*; docs/decisions/*  
**Date:** 2026-12-21  

---

## Completed

| Milestone | Status | Summary |
|-----------|--------|---------|
| M0 Repository & Environment Audit | Done | OpenCode audit, GitHub auth, repo inspected, research docs, decision log |
| M1 Project Foundation | Done | Maven + Paper API, DgrPlugin, plugin.yml, JUnit 5, CI workflow, README |
| M2 Core Match System | Done | Match/Player/MatchState/PlayerState/MatchManager; join/leave; intoxication threshold 200; elimination; spectator |
| M3 Shared Cup System | Done | Cup (value 0-6, exclusive reservation); Match: generateCups (exactly 3), reserve/release cup; AD-4.5 respected (no workaround) |

## In progress / next

| Milestone | Status | Summary | Blockers |
|-----------|--------|---------|----------|
| M4 Simultaneous Resolution | Not started | Snapshot → calculate → commit → elimination → victory → next round | Victory condition unresolved |
| M5 Multiplayer Presentation | Not started | Scoreboard, match status, intoxication, selection feedback, spectator, messaging | Needs Paper/Bukkit API code |
| M6 Basic Deception Cards | Not started | Card definitions, effects, activation, validation, tests | Card effects unverified; no coin system initially; AD-4.6 |
| M7 Dynamic Rules | Not started | Rule definitions, random selection, activation/expiration, stacking | Rule effects unverified; AD-4.7 |
| M8 Compatibility & Expansion | Not started | Version adapters, resource pack, GeyserMC, performance | Compatibility strategy TBD |

## Milestone ordering rationale

Reordered only when technical dependencies justify it. M4 (resolution) depends on M3 (cups) being partially implemented. M5 (presentation) needs PaperMC server API (Bukkit scheduler, scoreboard) — requires a server environment for integration tests. M6/M7 depend on research verification (cards/rules effects).

## Unresolved blockers (require user approval)

- **AD-4.5 Three-cup vs player-count:** Cannot select cups for >3 players without violating one of the three rules. No workaround implemented. Awaiting decision.
- **Victory condition:** Not defined for N-player multiplayer (last standing? first to X wins?).
- **Card distribution/timing/ownership/limits:** Not yet specified (AD-4.6).
- **Dynamic rule count/timing/stacking:** Not yet specified (AD-4.7).
