# OpenCode Capabilities (verified)

**Source:** `opencode --help`, `opencode run --help`, `opencode session --help`, `opencode auth --help`, `opencode debug agents`, `opencode debug config`, `opencode debug paths`, `opencode models`, `gh --version`, `gh auth status`.  
**CLI version:** opencode v2.6.6  
**Date:** 2026-12-21

---

## A. Native capabilities confirmed

### 1. Command-line interface
- `opencode <subcommand> [flags] [<directory>]`
- Subcommands: upgrade, update, uninstall, acp, api, debug, auth, mcp, plugin, models, stats, mini, run, session, service, reload, machine, pair, serve.
- Global flags: --help, --version, --wizard, --completions, --log-level, --print-logs, --standalone, --server.

### 2. `opencode run` (run OpenCode with a message)
Flags:
- `--continue, -c` — continue the last session
- `--session, -s` — session ID to continue, or create if it does not exist
- `--fork` — fork the session before continuing
- `--worktree, -w [=name]` — start a new session in a new git worktree, optionally named
- `--model, -m` — model in `provider/model#variant` format
- `--agent` — agent to use
- `--format` — output format (`default` \| `json`)
- `--file, -f` — file to attach
- `--title` — session title
- `--archived` — create archived session (useful for scripted/CI runs)
- `--thinking` — show thinking blocks
- `--auto` — auto-approve permissions not explicitly denied

### 3. Session management (`opencode session`)
Subcommands: list, delete, export, import.
- Sessions persist (observed in opencode.db).
- `session export` / `session import` provide JSON-based session persistence and recovery.

### 4. Native agents
Confirmed via `opencode debug agents`:
- `build` (Build) — default/primary agent, not hidden, full `*` permissions except env reads require ask, browser denied, skill:browser denied.
- `compaction` (Compaction) — primary, hidden.
- `explore` (Explore) — subagent, not hidden, **read-only** (no file creation/modification/deletion; read-only shell; allows grep, glob, webfetch, websearch, read, external_directory; denies subagent and browser).
- `general` (General) — observed in output but details truncated; full list not captured.

Agents are selected with `opencode run --agent <id>`.

### 5. Worktree / parallel sessions
- `opencode run --worktree [=name]` creates a session in a new git worktree, enabling independent working directories.
- `opencode run --fork` forks a session before continuing.
- Multiple sessions can coexist (observed two existing sessions).

### 6. Authentication & credentials
- `opencode auth list/login/logout/export/import/switch` manages integrations and credentials.
- GitHub CLI (`gh`) is separately authenticated as `Yankaree` with `repo` scope; SSH protocol; host key added to `~/.ssh/known_hosts`; `ssh -T git@github.com` succeeds.

### 7. Models
- `opencode models` lists available models across providers (`nvidia/*`, `opencode/*`, etc.).
- Current model: `nvidia/nvidia/nemotron-3.5-super-vl-120b-a12b`.

### 8. Configuration & paths
- Config sources: /root/.config/opencode, /root/.opencode.
- Data/cache/state/log/tmp/repos/db paths under /root (see ENVIRONMENT_AUDIT.md).

---

## B. Capabilities NOT confirmed / not present

| Capability | Status | Evidence |
|------------|--------|----------|
| Persistent task queue | Not present natively | No subcommand or agent exposes a task queue |
| Heartbeats / leases | Not present natively | No such mechanism observed |
| Distributed locking | Not present natively | No such mechanism observed |
| Crash recovery / automatic resume | Not present natively | Session export/import exist but no auto-resume |
| MCP servers | None configured | `opencode mcp list` = none |
| Plugins | None installed | `opencode plugin list` = none |
| Hooks / event mechanisms | Not observed | No hooks subcommand or event config |
| OpenCode SDK / server API | `acp` (Agent Client Protocol) and `serve` (v2 API/web server) subcommands exist; not yet investigated in depth | `opencode --help` |
| Headless / non-interactive operation | `opencode run` with message + `--auto` suggests scriptable; `--archived` for CI runs; not yet tested | `opencode run --help` |
| Long-running background execution | `service` subcommand exists; not investigated | `opencode --help` |
| Browser tool | Denied for `build` and `explore` agents | agent permission definitions |

---

## C. Capabilities requiring custom development

1. **Orchestrator / task queue** — persistent task states, dependencies, ownership, leases, heartbeats, checkpoints, retry limits, recovery. Suggested: SQLite (one orchestrator), escalate to PostgreSQL/Redis only on verified requirement.
2. **Build tooling** — Maven or Gradle pom/build file, PaperMC dependency, plugin.yml, Java source.
3. **CI workflows** — GitHub Actions (build, test, static checks, artifacts).
4. **PaperMC plugin implementation** — match system, cup system, resolution, scoreboard, cards, dynamic rules.
5. **Tests** — unit + integration tests for all gameplay invariants.

---

## D. Model-routing implications (preliminary)

Use multiple providers when actually available. Do not hardcode unavailable model IDs. Route by task:
- Research / architecture / review: strong reasoning models.
- Coding: reliable code-generation models.
- QA / documentation: balanced models.

Avoid expensive models for simple repetitive tasks. Final routing policy belongs in docs/autonomy/MODEL_ROUTING.md after model availability is confirmed per provider.
