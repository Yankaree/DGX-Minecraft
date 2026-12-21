# Recovery Strategy — Interruption and Failure Recovery

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Based on:** docs/autonomy/CAPABILITY_GAPS.md (Gap 2: no native heartbeats/leases/crash recovery)  
**Date:** 2026-12-21  

---

## 1. What OpenCode provides natively

- Sessions persist in `opencode.db`; `opencode session export/import` provides JSON session persistence/recovery.
- `opencode run --session <id>` continues or creates a session.
- `opencode run --continue` continues the last session.

**Not provided natively:** automatic resume, heartbeats, lease expiry handling, crash recovery of in-progress work.

## 2. Recovery sources (durable record)

| Source | What it survives | Recovery mechanism |
|--------|------------------|--------------------|
| Git commits on branches | All accepted code + docs | `git checkout <branch>`; reopen worktree |
| GitHub PRs + CI | Reviewed + validated changes | `gh pr <number>`; `gh run <id>` |
| SQLite task DB (orchestrator) | Task state, leases, attempts | Orchestrator reconciles on restart |
| `opencode session export` | Conversation/session state | `opencode session import` |
| docs/decisions/* | Accepted decisions (durable) | Re-read on restart |

## 3. Recovery procedure (after interruption)

1. **Re-establish session:** `opencode run --continue` or `opencode run --session <id>`.
2. **Reconcile task state:** Orchestrator reads SQLite + git; marks RUNNING tasks with expired leases as READY.
3. **Check in-progress branch:** `git status` on the task's feature branch; if uncommitted work exists, either commit (coherent) or stash/reset to last commit.
4. **Verify CI:** `gh run list`; if CI failed on the last push, create a bounded debugging task (FIXING state).
5. **Resume next ready task:** Orchestrator selects highest-priority READY task with dependencies met.
6. **Reassign if agent unavailable:** If the original agent/session is gone, assign a new agent/session to the task.

## 4. Failure handling

| Failure | Response |
|---------|----------|
| Agent crash mid-task | Preserve logs/checkpoint; task returns to READY after lease expiry; reassign |
| CI failure | Bounded debugging task (FIXING); fix, re-push, re-run CI; escalate repeated failures |
| Test failure | Same as CI failure; investigate root cause, not just symptoms |
| Orchestrator downtime | SQLite file persists; restart orchestrator; reconcile with git |
| Decision needed (blocked) | Task stays BLOCKED; request user approval; resume when approved |

## 5. Anti-regression rules

- No infinite retry loops: `max_attempts` capped (default 3).
- No repeatedly researching the same subject: record findings in docs/research/; cite sources.
- No unbounded parallel agents: concurrency limited by orchestrator.
- No marking complete without evidence: DONE requires CI pass + review.
