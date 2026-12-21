# Continuous Operation — Event-Driven Autonomous Operation

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/CAPABILITY_GAPS.md, ORCHESTRATOR_SPEC.md  
**Date:** 2026-12-21  

---

## 1. Goal

Sustained, useful progress rather than endless model calls. Event-driven operation where supported; otherwise orchestrator-driven polling of the task queue.

## 2. Useful triggers

| Trigger | Source | Response |
|---------|--------|----------|
| Task completed | Orchestrator / agent | Update state, run tests, review, resolve deps, select next |
| Pull request created | GitHub | Review, CI check |
| CI failed | GitHub Actions | Retrieve logs, bounded debugging task, fix, re-run |
| CI passed | GitHub Actions | Mark task DONE, merge (with approval), select next |
| Agent failed | Orchestrator | Preserve logs/checkpoint, retry within limits, reassign/escalate |
| Lease expired | Orchestrator | Return task to READY, reassign |
| User approved blocked decision | User input | Move BLOCKED → READY, select next |
| New task in backlog | Orchestrator / user | Prioritize, select if READY |

## 3. Agent finish cycle

When an agent finishes:
1. Validate its output.
2. Update task state (→ DONE or → FIXING).
3. Run relevant tests (CI).
4. Review changes (Independent Reviewer).
5. Resolve dependencies (promote blocked tasks to READY).
6. Select the next ready task.

## 4. Agent failure cycle

When an agent fails:
1. Preserve logs and checkpoint.
2. Determine whether the task can safely resume.
3. Retry within configured limits (`max_attempts`).
4. Reassign when appropriate.
5. Escalate persistent failures to the user.

**Avoid:** infinite retry loops, repeated same-subject research, unnecessary model calls, unbounded parallel agents, multiple agents same file, endless refactoring, features without project justification.

## 5. When no task is ready

- Inspect the backlog.
- Identify missing dependencies.
- Improve existing documentation or tests when justified.
- Otherwise wait for a new event.

## 6. Session recovery

The system must recover from interrupted sessions without losing decisions or task state:
- Git commits = durable work record.
- SQLite orchestrator = task state.
- `opencode session export/import` = session recovery.
