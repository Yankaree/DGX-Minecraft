# GitHub Integration — Development Workflow

**Project:** Drunken Goddess Reflux (DGR) Minecraft PaperMC Plugin  
**Repo:** https://github.com/Yankaree/DGX-Minecraft  
**CLI:** gh 2.46.0, authenticated as Yankaree (ssh, repo scope)  
**Date:** 2026-12-21  

---

## 1. Repository state

| Item | Value |
|------|-------|
| Owner | Yankaree |
| Repo | DGX-Minecraft (public) |
| Default branch | main |
| Permissions | admin/maintain/push/triage/pull |
| Secret scanning | enabled |
| Secret scanning push protection | enabled |
| Dependabot security updates | disabled |
| Merge allowed | squash, merge, rebase |

---

## 2. Git workflow (rules)

- **Never commit directly to `main`.** `main` is the protected production line.
- Use feature branches: `feature/milestone-<n>-<short-name>`.
- Isolated worktrees when multiple agents need independent directories (`opencode run --worktree`).
- Never let multiple agents edit the same working tree simultaneously.
- Commit coherent, focused changes.
- Create pull requests for review; keep PRs small and focused.
- Link implementation tasks to PRs (task schema records `branch` and `pr`).
- Preserve existing project history.

## 3. Branch lifecycle

1. Create branch from `main`: `git checkout main && git checkout -b feature/<name>`
2. Implement + test (CI validates).
3. Push branch: `git push -u origin feature/<name>`
4. Create PR: `gh pr create --base main --head feature/<name> ...`
5. Review + CI pass.
6. **Merge requires explicit user approval** (security boundary). Lead does not self-merge.
7. Delete feature branch after merge.

---

## 4. CI workflow (`.github/workflows/ci.yml`)

Triggers: push to `main`, `feature/**`, `milestone/**`; PR to `main`.

Jobs:
1. **Checkout** — actions/checkout@v4
2. **Set up JDK 21** — actions/setup-java@v4 (temurin, cache: maven)
3. **Compile** — `mvn -B -q clean compile`
4. **Test** — `mvn -B -q test`
5. **Package** — `mvn -B -q package -DskipTests`
6. **Upload artifact** — `dgr-plugin-jar` (target/*.jar, 7-day retention)

**Policy:** Builds and tests run exclusively on GitHub Actions. No local builds/tests.

---

## 5. CI failure procedure

1. Retrieve logs: `gh run view <run-id>` or GitHub Actions tab.
2. Identify root cause.
3. Create bounded debugging task (FIXING state).
4. Fix issue on feature branch; re-push; CI re-runs automatically.
5. Escalate repeated or ambiguous failures to the user.
6. Do not claim success until CI has actually passed.

---

## 6. gh commands used

- `gh --version` — verify CLI
- `gh auth status` — verify authentication
- `gh repo view Yankaree/DGX-Minecraft` — inspect repo
- `gh api repos/Yankaree/DGX-Minecraft` — repo metadata/permissions
- `gh run list --repo Yankaree/DGX-Minecraft` — CI runs
- `gh run view <id>` — CI logs
- `gh pr create` — create pull request
- `gh pr view <n>` — PR details
- `gh workflow list` — list workflows

---

## 7. Existing CI (as of 2026-12-21)

- Workflow: `CI` (ID 462542907), active.
- Runs validated: Milestone 1 (main + branch), Milestone 2 + 3 (branch + PR) — all success.
