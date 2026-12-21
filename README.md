# Drunken Goddess Reflux Minecraft — Project

A PaperMC plugin adapting Drunken Goddess Reflux (PUKEY GODDESS SHOT TRICK) mechanics to Minecraft multiplayer.

## Project status

Milestone 0 (Repository and Environment Audit) in progress. See docs/.

## Repository structure

- `docs/autonomy/` — OpenCode environment audit, capabilities, gaps, agent roles, model routing, architecture, orchestrator spec, task schema, recovery, GitHub integration, test plan, continuous operation, security policy, implementation roadmap, operations runbook.
- `docs/research/` — Original game research, gameplay mechanics, cards & rules, multiplayer adaptation, sources.
- `docs/decisions/` — Decision log (accepted decisions, unresolved conflicts).
- `src/main/java/org/drunkengoddessreflux/dgr/` — Plugin source.
- `src/test/java/org/drunkengoddessreflux/dgr/` — Unit tests.
- `.github/workflows/ci.yml` — GitHub Actions CI (build + test only; no local builds/tests per project policy).

## Build & test

Builds and tests run exclusively on GitHub Actions. Do not run builds/tests locally.

- `mvn -B clean compile` — compile
- `mvn -B test` — run unit tests
- `mvn -B package` — package plugin jar

## Accepted gameplay decisions

See docs/autonomy/ and the master directive section 4. Key decisions:
- PaperMC plugin, vanilla items/interfaces, no mandatory resource pack
- Multiplayer mandatory, server-authoritative
- Intoxication starts at 0; elimination threshold 200
- Exactly 3 shared cups per round, values 0–6, hidden, one reservation each
- 15-second selection deadline, auto-select on expiry, snapshot-based simultaneous resolution
- Basic Drunken Deception cards after research/verification (no coin system initially)

## Contributing

- Never commit directly to `main`. Use feature branches.
- Create pull requests for review.
- Builds and tests must pass on GitHub Actions before merge.
