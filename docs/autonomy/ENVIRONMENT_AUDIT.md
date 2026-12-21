# OpenCode CLI Environment Audit

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Audited:** 2026-12-21  
**Working directory:** /root/DGX-Minecraft  
**Git repository:** Yankaree/DGX-Minecraft (public, empty, default branch `main`)

---

## 1. OpenCode CLI

| Item | Observed Value / Result | Evidence |
|------|-------------------------|----------|
| CLI version | `opencode v2.6.6` | `opencode --version` |
| Subcommands | `upgrade, update, uninstall, acp, api, debug, auth, mcp, plugin, models, stats, mini, run, session, service, reload, machine, pair, serve` | `opencode --help` |
| Global flags | `--help, --version, --wizard, --completions, --log-level, --print-logs, --standalone, --server` | `opencode --help` |
| `run` flags | `--continue/-c, --session/-s, --fork, --worktree/-w [=name], --model/-m, --agent, --format (default\|json), --file/-f, --title, --archived, --thinking, --auto` | `opencode run --help` |
| `session` subcommands | `list, delete, export, import` | `opencode session --help` |
| `auth` subcommands | `list, login, logout, export, import, switch` | `opencode auth --help` |
| `debug` subcommands | `agents, config, heap-dump, paths` | `opencode debug --help` |

### Configuration / path layout

| Path kind | Path | Source |
|-----------|------|--------|
| config | /root/.config/opencode | `opencode debug config` |
| data | /root/.local/share/opencode | `opencode debug paths` |
| cache | /root/.cache/opencode | `opencode debug paths` |
| state | /root/.local/state/opencode | `opencode debug paths` |
| tmp | /tmp/opencode | `opencode debug paths` |
| bin | /root/.cache/opencode/bin | `opencode debug paths` |
| log | /root/.local/share/opencode/log | `opencode debug paths` |
| repos | /root/.local/share/opencode/repos | `opencode debug paths` |
| db | /root/.local/share/opencode/opencode.db | `opencode debug paths` |

Sessions persist in the Opencode DB; existing sessions observed:
- `ses_d6737c5b4ffecv0EAVG6fI8zRs` — "Drunken Goddess Reflux Minecraft plugin" (12/21/2026)
- `ses_d67401da5ffenJPdpL1GitMuRm` — "Greeting" (12/21/2026)

## 2. GitHub CLI

| Item | Observed Value / Result | Evidence |
|------|-------------------------|----------|
| Version | `gh version 2.46.0 (2025-01-13 Debian 2.46.0-3)` | `gh --version` |
| Auth status | Logged in to github.com account `Yankaree`; Active account: true | `gh auth status` |
| Git protocol | ssh | `gh auth status` |
| Token scopes | `admin:public_key, gist, read:org, repo` | `gh auth status` |
| Repo | `Yankaree/DGX-Minecraft` — public, empty (size 0), default branch `main`, created 2026-12-21 | `gh api repos/Yankaree/DGX-Minecraft` |
| Repo permissions | admin=true, maintain=true, push=true, triage=true, pull=true | `gh api repos/...` |
| Local remote | `origin git@github.com:Yankaree/DGX-Minecraft.git` (fetch + push) | `git remote -v` after `git remote add origin` |
| SSH host check | Passed: `Hi Yankaree! You've successfully authenticated` | `ssh -T git@github.com` |
| Local commits | None (branch `master`, no commits yet) | `git log`, `git status` |

## 3. Java / build toolchain

| Item | Observed Value / Result | Evidence |
|------|-------------------------|----------|
| java | `openjdk version "21.0.13.1" 2026-11-17` (OpenJDK 64-Bit Server VM) | `java -version` (installed via `apt-get install openjdk-21-jdk-headless`) |
| javac | Available (part of openjdk-21-jdk-headless) | `update-alternatives` output |
| maven | NOT installed (was not found before install) | `mvn --version` failed |
| gradle | NOT installed | `gradle --version` failed |
| node | NOT installed | `node --version` failed |

A Maven or Gradle build definition must be created (none exists in the empty repo). Java 21 JDK is available and suitable for PaperMC plugin development (Paper supports Java 17+; Java 21 is a reasonable modern target).

## 4. Native OpenCode agents

`opencode debug agents` returned agent definitions. Confirmed agents (partial; output truncated after `general`):

| Agent ID | Name | Mode | Hidden | Notes |
|----------|------|------|--------|-------|
| build | Build | primary | false | Default agent. Executes tools based on configured permissions. `*` allow except `*.env` read=`ask`, browser=`deny`, skill:browser=`deny`. |
| compaction | Compaction | primary | true | Internal/hidden. |
| explore | Explore | subagent | false | Read-only search agent. Must NOT create/modify/delete files. Read-only shell. Allows grep, glob, webfetch, websearch, read, external_directory. Denies subagent and browser. |
| general | General | (truncated) | ? | Output truncated; full list not yet captured. |

Agents are invoked via `opencode run --agent <id>`. The `explore` agent is explicitly read-only and cannot write files — suitable for research/audit but not implementation. The `build` agent has full write permissions.

### Session / worktree capabilities relevant to multi-agent work

- `opencode run --session <id>` — continue or create a session by ID
- `opencode run --continue` — continue the last session
- `opencode run --fork` — fork the session before continuing
- `opencode run --worktree [=name]` — start a new session in a new git worktree (supports independent working directories for parallel agents)
- `opencode session export/import` — export/import session data as JSON (persistence/recovery)
- No native persistent task queue, distributed locking, heartbeat, or crash-recovery orchestration was observed. These would require custom development (see CAPABILITY_GAPS.md).

## 5. MCP, plugins, skills

| Item | Observed Value | Evidence |
|------|----------------|----------|
| MCP servers | None configured | `opencode mcp list` |
| Plugins | None found | `opencode plugin list` |
| Skills | Not yet enumerated via CLI; `opencode plugin`/`skill` related | — |
| Browser tool | Denied for `build` and `explore` agents | agent permission definitions |

## 6. Models available

`opencode models` listed models across `nvidia/*` and `opencode/*` providers, including:
- `nvidia/nvidia/nemotron-3.5-super-vl-120b-a12b` (current model)
- `nvidia/nvidia/nemotron-3.5-lightning-30b-a3b`
- `nvidia/nvidia/nemotron-3-ultra-550b-a55b`
- `opencode/nemotron-3.5-super-vl-free`
- `opencode/nemotron-3.5-lightning-free`
- plus many others (kimi-k3.1-pro, qwen4-35b-a3b, step-5-preview, glm-5.3-flash, etc.)

No provider authentication status beyond GitHub was verified. Model routing must be based on actually available/configured models only.

## 7. Distinctions

1. **Native OpenCode functionality:** CLI subcommands, native agents (`build`, `explore`, etc.), session management, worktree forking, model listing, auth management.
2. **Features provided by external tools/integrations:** GitHub CLI (`gh`) for repo/PR/CI interaction; apt package manager for Java install.
3. **Functionality requiring custom development:** persistent task queue, heartbeats, distributed locking, CI workflow files, build tooling (Maven/Gradle), the PaperMC plugin itself, orchestration database.
4. **Features unavailable / not yet verified:** full native agent list (truncated), provider auth for non-GitHub models, MCP servers, plugins, hooks/event mechanisms, long-running background operation guarantees.

---

## Next steps

- Capture the complete native agent list (`opencode debug agents` full output).
- Research original DGR mechanics (docs/research/).
- Set up Maven build + PaperMC dependency.
- Create initial repository commit on a feature branch (never `main` directly).
