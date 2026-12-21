# Operations Runbook — DGR Minecraft Plugin

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Date:** 2026-12-21  

---

## 1. Daily / per-cycle routine

1. Check CI: `gh run list --repo Yankaree/DGX-Minecraft --limit 5`
2. Check PRs: `gh pr list --repo Yankaree/DGX-Minecraft`
3. Check orchestrator task queue (SQLite): next READY task with dependencies met
4. If CI failed: create bounded debugging task; fix; re-push; re-run CI
5. If a task is done: review, merge (with approval), select next
6. If blocked (e.g., AD-4.5): await user approval; do not work around

## 2. Common gh commands

```bash
# CI status
gh run list --repo Yankaree/DGX-Minecraft --limit 10
gh run view <run-id>
gh run view <run-id> --log

# PRs
gh pr list --repo Yankaree/DGX-Minecraft
gh pr view <n> --repo Yankaree/DGX-Minecraft
gh pr checks <n> --repo Yankaree/DGX-Minecraft

# Repo
gh repo view Yankaree/DGX-Minecraft
gh auth status
```

## 3. Creating a feature branch

```bash
git checkout main
git pull origin main
git checkout -b feature/milestone-<n>-<short-name>
# implement
git add -A
git commit -m "..."
git push -u origin feature/milestone-<n>-<short-name>
gh pr create --base main --head feature/milestone-<n>-<short-name> --title "..." --body "..."
```

## 4. CI failure debugging

```bash
gh run list --repo Yankaree/DGX-Minecraft --limit 1   # latest run
gh run view <run-id> --log                              # full logs
# Identify root cause, fix on branch, re-push
git push origin <branch>                                # CI re-runs automatically
```

## 5. Merging (requires user approval)

The lead must **not** self-merge into `main`. Once CI passes and review is done, request user approval, then merge via GitHub PR UI or `gh pr merge <n> --repo Yankaree/DGX-Minecraft --squash`.

## 6. Session recovery

```bash
opencode session list
opencode run --continue            # or --session <id>
# Reconcile: git status, check CI, resume next READY task
```

## 7. Escalation triggers

- CI fails repeatedly on same issue
- A task is BLOCKED awaiting user decision (e.g., AD-4.5)
- No READY tasks and backlog empty
- Agent failure beyond max_attempts

## 8. What not to do

- Do not commit directly to `main`
- Do not self-merge PRs
- Do not run Maven locally (CI only)
- Do not work around AD-4.5 without approval
- Do not expose tokens/secrets
