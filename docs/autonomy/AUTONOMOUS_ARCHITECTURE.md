# Autonomous Architecture — OpenCode Multi-Agent System

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/ENVIRONMENT_AUDIT.md, OPENCODE_CAPABILITIES.md, CAPABILITY_GAPS.md, AGENT_ROLES.md  
**Date:** 2026-12-21  

---

## 1. Architecture overview

The autonomous system uses OpenCode CLI as the primary agent runtime, augmented by a lightweight external orchestrator (SQLite) for persistent task state that OpenCode does not provide natively.

```
+---------------------+      git + GitHub      +---------------------+
|  OpenCode CLI       | <--------------------> |  GitHub (source of  |
|  (agent runtime)    |      (branches/PR/CI)  |  truth / durable   |
+---------------------+                        |  record)            |
        |                                      +---------------------+
        | invoke agents
        v
+---------------------+
|  Native agents      |
|  build, explore,    |
|  compaction, general|
+---------------------+
        |
        v
+---------------------+
|  External orchestrator (SQLite) |
|  task queue, leases, heartbeats, |
|  checkpoints, recovery            |
+---------------------+
```

---

## 2. Module boundaries (repository)

| Module | Path | Responsibility | Dependencies |
|--------|------|----------------|--------------|
| Plugin entry | `src/main/java/.../dgr/DgrPlugin.java` | JavaPlugin lifecycle, logging, config | Paper API |
| Match core | `src/main/java/.../dgr/match/Match.java` | Match lifecycle, players, states, cups | none (pure Java) |
| Match registry | `src/main/java/.../dgr/match/MatchManager.java` | Server-authoritative match registry | Match |
| Player | `src/main/java/.../dgr/match/Player.java` | Intoxication, state, cup selection | none (pure Java) |
| Cup | `src/main/java/.../dgr/match/Cup.java` | Cup value (0-6), reservation | none (pure Java) |
| Build | `pom.xml` | Maven, Paper API, JUnit 5 | — |
| CI | `.github/workflows/ci.yml` | Build, test, artifact upload | — |
| Docs | `docs/` | Research, decisions, autonomy | — |

Match/Player/Cup are pure Java (no Bukkit dependency) so they are unit-testable without a server. Only DgrPlugin depends on Paper API.

---

## 3. State management

- All gameplay state is server-authoritative (AD-4.2): match state, player participation, cup ownership, intoxication, elimination, spectators.
- Client values are never trusted as authoritative.
- Intoxication and player state live in `Match`/`Player` (in-memory). Persistence across restarts is a future concern (not in Milestone 0–3).
- Cup values are generated server-side via `Random` and kept hidden (AD-4.4).

---

## 4. Concurrency and lifecycle risks

| Risk | Mitigation |
|------|------------|
| Multiple agents editing same file | Orchestrator enforces single-agent-per-file; worktrees for isolation |
| Concurrent match mutation | `synchronized` methods on `Match`; server-authoritative single-threaded gameplay |
| CI failure blocking progress | Bounded debugging task; fix and re-run; escalate repeated failures |
| Session interruption | Git commits are the durable record; orchestrator SQLite holds task state; `opencode session export/import` for session recovery |
| AD-4.5 three-cup conflict (>3 players) | Not worked around; documented; blocks cup-selection resolution until approval |

---

## 5. What is native vs. custom

| Component | Native OpenCode | Custom development |
|-----------|-----------------|--------------------|
| Agent invocation | `opencode run --agent` | — |
| Sessions / worktrees | `opencode session`, `--worktree`, `--fork` | — |
| Task queue / state | Not provided | External SQLite orchestrator |
| Heartbeats / leases | Not provided | External orchestrator |
| Build / test | Not provided | Maven + GitHub Actions |
| Plugin code | Not provided | Java + Paper API |
| CI | Not provided | GitHub Actions workflow |

---

## 6. Directory layout (autonomy docs)

- `docs/autonomy/ENVIRONMENT_AUDIT.md` — CLI, GitHub, Java, agents, models, MCP, plugins
- `docs/autonomy/OPENCODE_CAPABILITIES.md` — verified native capabilities
- `docs/autonomy/CAPABILITY_GAPS.md` — gaps and how addressed
- `docs/autonomy/AGENT_ROLES.md` — role mapping (this file's companion)
- `docs/autonomy/MODEL_ROUTING.md` — model routing policy
- `docs/autonomy/AUTONOMOUS_ARCHITECTURE.md` — this document
- `docs/autonomy/ORCHESTRATOR_SPEC.md` — external orchestrator design
- `docs/autonomy/TASK_SCHEMA.md` — task states and schema
- `docs/autonomy/RECOVERY_STRATEGY.md` — interruption recovery
- `docs/autonomy/GITHUB_INTEGRATION.md` — git/GitHub workflow
- `docs/autonomy/TEST_PLAN.md` — test strategy
- `docs/autonomy/CONTINUOUS_OPERATION.md` — event-driven operation
- `docs/autonomy/SECURITY_POLICY.md` — autonomy boundaries
- `docs/autonomy/IMPLEMENTATION_ROADMAP.md` — milestones
- `docs/autonomy/OPERATIONS_RUNBOOK.md` — ops procedures
- `docs/decisions/AD-4.x.md` — accepted + unresolved decisions
- `docs/research/*` — original game research
