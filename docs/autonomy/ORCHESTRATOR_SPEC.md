# Orchestrator Spec — External Task Orchestrator

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/CAPABILITY_GAPS.md (Gap 1: no native task queue)  
**Date:** 2026-12-21  

---

## 1. Why an external orchestrator

OpenCode native agents/sessions provide conversational execution and session persistence, but **no** persistent task queue, heartbeats, leases, checkpoints, retry limits, or automatic crash recovery (verified via `opencode debug agents`, `opencode run --help`, `opencode session --help`). A lightweight external orchestrator owns task state; OpenCode agents execute the work.

**Database:** SQLite initially (one orchestrator is sufficient). Escalate to PostgreSQL/Redis/message queues only on a verified requirement. Do not build unnecessary infrastructure.

---

## 2. Task states

`BACKLOG` → `READY` → `CLAIMED` → `RUNNING` → {`RESEARCHING`\|`IMPLEMENTING`\|`BUILDING`\|`TESTING`\|`REVIEWING`\|`FIXING`} → `DONE`  
Terminal/alternative: `BLOCKED`, `CANCELLED`.

| State | Meaning |
|-------|---------|
| BACKLOG | Task entered, not yet prioritized |
| READY | Dependencies met, ready to claim |
| CLAIMED | Accepted by an agent, not yet started |
| RUNNING | Agent actively working |
| RESEARCHING | Research sub-phase |
| IMPLEMENTING | Implementation sub-phase |
| BUILDING | Build sub-phase |
| TESTING | Test sub-phase |
| REVIEWING | Review sub-phase |
| FIXING | Rework after review/CI failure |
| DONE | Complete, verified |
| BLOCKED | Waiting on external decision/approval (e.g., AD-4.5) |
| CANCELLED | Withdrawn |

---

## 3. Task schema

| Field | Type | Description |
|-------|------|-------------|
| id | TEXT PK | Unique task ID |
| title | TEXT | Short title |
| description | TEXT | Full description + acceptance criteria |
| state | TEXT | One of task states above |
| owner_agent | TEXT | Agent/session ID assigned |
| dependencies | TEXT | JSON array of task IDs |
| milestone | TEXT | Milestone number/name |
| branch | TEXT | Git feature branch |
| pr | TEXT | GitHub PR URL/number |
| leases_until | DATETIME | Lease expiry |
| heartbeat_at | DATETIME | Last heartbeat |
| attempts | INTEGER | Attempt count |
| max_attempts | INTEGER | Retry limit |
| created_at | DATETIME | |
| updated_at | DATETIME | |
| completed_at | DATETIME | |
| result_summary | TEXT | Outcome notes |
| failure_record | TEXT | Last failure reason |

---

## 4. Orchestrator responsibilities

- Maintain the task queue; break work into independent tasks
- Assign tasks to agents based on role and isolation
- Track dependencies; only promote to READY when deps are DONE
- Monitor progress via heartbeats; detect stalled/failed tasks
- Detect conflicts (multiple agents same file) and prevent
- Collect and validate agent results (do not blindly trust)
- Decide next ready task
- Maintain project-wide consistency
- On failure: preserve logs/checkpoint, retry within limits, reassign or escalate

---

## 5. Leases and heartbeats

- When a task is CLAIMED, a lease is set (`leases_until`).
- The agent must heartbeat (`heartbeat_at`) while RUNNING.
- If `leases_until` passes without heartbeat, the task returns to READY (reassignable).
- Retry up to `max_attempts`; beyond that, mark BLOCKED and escalate.

---

## 6. Checkpoints and recovery

- Agent workproducts are committed to git (durable record) before a task is marked DONE.
- On interruption: the orchestrator resumes by re-checking out the task's branch and reassigning.
- `opencode session export/import` provides session-level recovery as a supplement.

---

## 7. Idempotency

- Tasks are idempotent: re-running a task produces the same result (same branch, same changes).
- Git is the source of truth; the orchestrator reconciles with git state on startup.

---

## 8. Budget and concurrency limits

- Concurrency: limited number of parallel agents (avoid unbounded parallelism).
- One agent per file at a time (enforced by orchestrator).
- No infinite retry loops; max_attempts capped.
