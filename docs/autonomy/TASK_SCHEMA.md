# Task Schema — Serialized Task Record

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/ORCHESTRATOR_SPEC.md  
**Date:** 2026-12-21  

---

## 1. Storage

SQLite table `tasks` (one orchestrator). Schema below. Escalate only on verified requirement.

```sql
CREATE TABLE IF NOT EXISTS tasks (
    id TEXT PRIMARY KEY,
    title TEXT NOT NULL,
    description TEXT NOT NULL,
    acceptance_criteria TEXT,
    state TEXT NOT NULL CHECK (state IN (
        'BACKLOG','READY','CLAIMED','RUNNING','RESEARCHING','IMPLEMENTING',
        'BUILDING','TESTING','REVIEWING','FIXING','DONE','BLOCKED','CANCELLED'
    )),
    owner_agent TEXT,
    dependencies TEXT,        -- JSON array of task IDs
    milestone TEXT,
    branch TEXT,
    pr TEXT,                  -- GitHub PR URL or number
    leases_until DATETIME,
    heartbeat_at DATETIME,
    attempts INTEGER DEFAULT 0,
    max_attempts INTEGER DEFAULT 3,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    completed_at DATETIME,
    result_summary TEXT,
    failure_record TEXT
);
CREATE INDEX IF NOT EXISTS idx_tasks_state ON tasks(state);
CREATE INDEX IF NOT EXISTS idx_tasks_milestone ON tasks(milestone);
```

---

## 2. State transition rules

| From → To | Condition |
|-----------|-----------|
| BACKLOG → READY | All dependencies DONE; prioritized by orchestrator |
| READY → CLAIMED | Agent assigned; lease set |
| CLAIMED → RUNNING | Agent starts work; heartbeat begins |
| RUNNING → RESEARCHING/IMPLEMENTING/BUILDING/TESTING/REVIEWING/FIXING | Sub-phase entered |
| Any → FIXING | Review or CI failure requires rework |
| FIXING → TESTING/REVIEWING | Rework complete, re-validate |
| Any → DONE | Acceptance criteria met; CI passed; reviewed |
| Any → BLOCKED | External decision/approval needed (e.g., AD-4.5) |
| Any → CANCELLED | Task withdrawn |
| RUNNING → READY | Lease expired without heartbeat (reassignable) |

---

## 3. Example task (Milestone 2)

```json
{
  "id": "M2-001",
  "title": "Implement Match lifecycle + Player states",
  "description": "Pure Java Match/Player/MatchState/PlayerState/MatchManager with join/leave, intoxication, elimination threshold 200.",
  "acceptance_criteria": [
    "Join/leave player transitions WAITING correctly",
    "Intoxication 199 not eliminated; 200 eliminated; >200 eliminated",
    "Simultaneous elimination is order-independent",
    "Eliminated players become spectators and cannot participate",
    "Unit tests pass on GitHub Actions"
  ],
  "state": "DONE",
  "milestone": "2",
  "branch": "feature/milestone-2-match-system",
  "pr": "https://github.com/Yankaree/DGX-Minecraft/pull/1"
}
```
