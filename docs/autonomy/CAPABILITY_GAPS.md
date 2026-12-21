# OpenCode Capability Gaps

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Date:** 2026-12-21  
**Source:** ENVIRONMENT_AUDIT.md, OPENCODE_CAPABILITIES.md

---

## Gap 1: No native persistent task queue or orchestrator

**Evidence:** `opencode debug agents`, `opencode --help`, and `opencode run --help` expose no task-queue, scheduler, or orchestration primitive. Sessions exist but are conversational, not task-oriented.

**Consequence:** The required autonomous multi-agent workflow (persistent queue, dependencies, ownership, leases, heartbeats, checkpoints, retries, recovery) cannot be provided natively.

**Recommendation:** Build a lightweight external orchestrator backed by SQLite initially (one orchestrator is sufficient). Escalate to PostgreSQL/Redis/message queues only on a verified requirement. Do not build unnecessary infrastructure.

**Task states:** BACKLOG, READY, CLAIMED, RUNNING, RESEARCHING, IMPLEMENTING, BUILDING, TESTING, REVIEWING, FIXING, DONE, BLOCKED, CANCELLED.

## Gap 2: No native heartbeats, leases, or crash recovery

**Evidence:** No heartbeat/lease concept in `opencode run`, `opencode session`, or agent definitions. `session export/import` provides manual JSON persistence but no automatic resume.

**Consequence:** If an agent session is interrupted, task state and checkpoints are not automatically preserved or recovered by OpenCode.

**Recommendation:** The external orchestrator owns leases, heartbeats, checkpoints, and recovery logic. Agent workproducts are committed to git (the durable record), so recovery can re-check out a branch and reassign.

## Gap 3: No native distributed locking or multi-tree coordination guard

**Evidence:** `opencode run --worktree [=name]` supports independent working directories, but OpenCode itself does not prevent two agents from editing the same file in different sessions.

**Consequence:** Parallel agents must be assigned to sufficiently isolated files/responsibilities by the orchestrator (human-orchestrated convention), not enforced by OpenCode.

**Recommendation:** Enforce single-agent-per-file at the orchestrator/task level; use git branches + worktrees for isolation; never let multiple agents edit the same working tree simultaneously.

## Gap 4: Read-only native subagents for research

**Evidence:** The `explore` agent is explicitly read-only: "You MUST NOT create, modify, delete, move, or copy files, including temporary files and reports" and denies `subagent` and `browser`.

**Consequence:** Research agents can gather evidence but cannot write research docs directly. A writer/coder agent (or the orchestrator acting as scribe) must produce the documentation files.

**Recommendation:** Use `explore` for broad read-only searches; use `build` (or this lead session) to author files based on explore output.

## Gap 5: Browser tool denied

**Evidence:** `browser` = `deny` and `skill: browser` = `deny` for `build` and `explore` agents.

**Consequence:** Agents cannot browse the web natively. Web research must use `webfetch` / `websearch` tools (available to this session and the `explore` agent) rather than an in-agent browser.

**Recommendation:** Continue using `webfetch`/`websearch` for original-game and technical research.

## Gap 6: Full native agent list not yet verified

**Evidence:** `opencode debug agents` output was truncated after `general`; the complete set of native agent IDs/modes/permissions is not fully captured.

**Consequence:** Model/agent routing policy cannot yet be finalized.

**Recommendation:** Re-run `opencode debug agents` and capture full output before writing MODEL_ROUTING.md and AGENT_ROLES.md.

## Gap 7: Build tooling and CI absent

**Evidence:** Repository is empty (no commits). No pom.xml, build.gradle, plugin.yml, or GitHub Actions workflows exist. Java 21 JDK installed via apt; Maven/Gradle not installed.

**Consequence:** No reproducible build or CI exists yet.

**Recommendation:** Milestone 1 (Project Foundation) creates Maven build + PaperMC dependency + GitHub Actions.

## Gap 8: Non-GitHub provider authentication not verified

**Evidence:** `gh auth` and `opencode auth` confirm GitHub only. Other model providers (nvidia, opencode) listed by `opencode models` but auth/config not verified.

**Consequence:** Model routing must not assume provider credentials exist.

**Recommendation:** Verify provider auth before routing tasks to a specific provider model.

---

## How gaps are addressed

| Gap | Addressed by | Owner document |
|-----|--------------|----------------|
| Task queue/orchestrator | External SQLite orchestrator (custom) | ORCHESTRATOR_SPEC.md, TASK_SCHEMA.md |
| Heartbeats/leases/recovery | External orchestrator + git commits | RECOVERY_STRATEGY.md, ORCHESTRATOR_SPEC.md |
| Distributed locking | Orchestrator-enforced single-agent-per-file + worktrees | AGENT_ROLES.md, GITHUB_INTEGRATION.md |
| Read-only research agents | explore for research; build/lead for writing | AGENT_ROLES.md |
| Browser denied | webfetch/websearch tools | — |
| Full agent list | Re-run debug agents | MODEL_ROUTING.md, AGENT_ROLES.md |
| Build + CI | Maven + GitHub Actions | GITHUB_INTEGRATION.md, TEST_PLAN.md |
| Provider auth | Verify before routing | MODEL_ROUTING.md |
