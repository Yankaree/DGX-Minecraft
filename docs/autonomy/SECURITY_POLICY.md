# Security Policy — Autonomy Boundaries

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Date:** 2026-12-21  

---

## 1. Autonomous actions (allowed without approval)

- Research and inspect files
- Create documentation
- Implement approved features
- Create branches
- Commit changes
- Run tests (via GitHub Actions only)
- Create pull requests
- Inspect CI results
- Perform bounded debugging and retries

## 2. Require explicit user approval before

- Merging into `main`
- Publishing releases
- Changing repository permissions
- Changing secrets or authentication
- Destructive operations
- Deleting important branches or project data
- Changing accepted gameplay rules
- Resolving major design conflicts on behalf of the user (e.g., AD-4.5 three-cup conflict)

## 3. Never

- Expose tokens or credentials in logs
- Commit secrets
- Copy credentials into agent prompts unnecessarily
- Execute untrusted scripts without inspection
- Disable security checks merely to make CI pass
- Modify unrelated repositories

## 4. Credentials observed in environment (do not log/expose)

- GitHub OAuth token in `~/.config/gh/hosts.yml` (gh auth) — scoped to `repo`, never logged
- OpenCode auth integrations — never logged
- These are used only by `gh` and `opencode` tooling; never copied into prompts or code

## 5. Least privilege

- `gh` token has `repo` scope (sufficient for PRs, CI, repo inspection).
- No admin operations performed unless required.
- No `sudo` beyond installing the Java JDK (environment setup).

## 6. Secrets in code

- No API keys, tokens, or credentials in source code, config, or docs.
- `plugin.yml` contains no secrets.
- `pom.xml` contains no secrets.
