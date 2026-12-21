# Agent Roles — OpenCode Multi-Agent Architecture

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/ENVIRONMENT_AUDIT.md, OPENCODE_CAPABILITIES.md, CAPABILITY_GAPS.md  
**Date:** 2026-12-21  

---

## 1. Native OpenCode agents (verified)

| Agent ID | Name | Mode | Hidden | Permissions summary | Role fit |
|----------|------|------|--------|---------------------|----------|
| build | Build | primary | false | `*` allow; `*.env` read=ask; browser=deny; skill:browser=deny | Developer / Orchestrator scribe (write) |
| compaction | Compaction | primary | true | `*` allow; env/browser denied | Internal (hidden) — not assigned |
| explore | Explore | subagent | false | Read-only: no file create/modify/delete; allows grep, glob, webfetch, websearch, read; denies subagent + browser | Researcher (read-only) |
| general | General | (truncated) | ? | Full list not captured | Unassigned pending full agent list |

**How agents are invoked:** `opencode run --agent <id> [--session <id>|--worktree <name>|--model <provider/model>] <message>`

---

## 2. Role assignments (mapped to native capabilities)

Because OpenCode native agents do **not** provide a persistent task queue, heartbeats, leases, or crash recovery, the Orchestrator role is fulfilled by this lead session + a lightweight external orchestrator (SQLite) described in ORCHESTRATOR_SPEC.md. Native agents execute assigned tasks; the orchestrator tracks state.

| Role | Native agent | Responsibilities | Constraints |
|------|-------------|------------------|-------------|
| **Orchestrator** | Lead session (build agent as scribe) | Task queue, dependencies, assignment, progress, stall detection, conflict resolution, result validation, next-task selection | Does not blindly trust agent reports; verifies deliverables |
| **Researcher** | explore (read-only) | Original DGR mechanics, Paper/PaperMC APIs, compatibility, source references, uncertain assumptions | Read-only; cannot write docs — output handed to lead/scribe |
| **Architect** | lead session | System architecture, module boundaries, interfaces, state management, compatibility strategy, concurrency/lifecycle risks | — |
| **Developer** | build | Implement assigned modules, write/update tests, keep changes isolated, avoid unrelated modules | Only isolated files; no shared-tree editing |
| **QA Engineer** | build | Test scenarios, run tests (CI), investigate failures, validate invariants, multiplayer edge cases, timeout/recovery | Tests run on GitHub Actions only |
| **Independent Reviewer** | lead session (separate pass) | Independent code review, correctness/security, test coverage, challenge assumptions, detect regressions, reject incomplete work | Does not repeat Developer reasoning |
| **Documenter** | lead session (build as scribe) | GDD, tech specs, decision log, architecture/ops docs, unresolved questions | — |

---

## 3. Worktree / session usage for parallel agents

- `opencode run --worktree <name>` — isolated git worktree per agent, prevents concurrent editing of the same tree
- `opencode run --session <id>` — continue a specific session
- `opencode run --fork` — fork a session before continuing
- Multiple Developer agents may work in parallel **only** when files/responsibilities are sufficiently isolated
- The orchestrator enforces single-agent-per-file at the task level (OpenCode does not enforce this natively)

---

## 4. Role → document ownership

| Role | Owns / maintains |
|------|------------------|
| Orchestrator | docs/autonomy/ORCHESTRATOR_SPEC.md, TASK_SCHEMA.md, RECOVERY_STRATEGY.md, CONTINUOUS_OPERATION.md |
| Architect | docs/autonomy/AUTONOMOUS_ARCHITECTURE.md, MODEL_ROUTING.md |
| Researcher | docs/research/* (with Documenter writing) |
| QA Engineer | docs/autonomy/TEST_PLAN.md |
| Documenter | docs/decisions/*, README.md, all docs |
| Independent Reviewer | reviews all PRs; no document ownership |

---

## 5. What requires custom development (not native)

- Persistent task queue + states (BACKLOG→DONE)
- Heartbeats, leases, checkpoints, retry limits, failure records, recovery
- CI workflows (GitHub Actions)
- Build tooling (Maven), plugin code, tests
- The Orchestrator's decision loop (verifying agent reports, selecting next task)
