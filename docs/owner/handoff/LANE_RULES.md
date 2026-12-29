# Rules for every lane session (child of the main session session_0174t393fJ2EgwV92FW9SroE)

- Read CLAUDE.md first (rules 1-22). Rule 22: modest usage, no Opus; ask main before starting any costly extra agent. Haiku only for plain research/lookups.
- Work ONLY on your own branch `claude/lane-<name>`. Never touch main/master or the main branch `claude/new-session-hn036o` (merge it INTO yours when told).
- Do NOT edit version lines (gradle.properties, neoforge.mods.toml, README, LIBRARIES) nor CHANGELOG.md. Put your changelog text (NEW / REPLACED / KEPT, COST, TESTS, CAVEATS) in `docs/owner/handoff/<name>.md`; main writes the release.
- Commit with explicit paths (never `git add -A`); message token `[smoke-only]` (CI compiles + runs the smoke test, publishes NO release) for code, `[no-build]` for docs/art only; trailer `Co-Authored-By: Claude <noreply@anthropic.com>`.
- Minecraft/Tensura Java compiles only in CI. After each push: `gh api repos/blueflamefilms09-collab/black-clover-tensura-addon/commits/<sha>/check-runs` (REST only; no gh pr, no GraphQL). If red read the log: `gh api repos/blueflamefilms09-collab/black-clover-tensura-addon/actions/jobs/<job id>/logs | grep -E "error:|FAILED|expected:|AssertionFailed"`, fix, push until build and smoke are green.
- Pure logic gets local JUnit tests (see existing *RulesTest; compile with javac -proc:none against junit-platform-console-standalone). Append new self-test prefixes to SMOKE_EXPECT in `.github/workflows/smoke.yml`.
- No vanilla `ParticleTypes` in mod code (FxSourceScanTest): use the Fx facade. Do not touch Time Magic VFX. Third-party jars and reference art stay out of the repo. Icons offline only via `.claude/skills/skill-icon`; no uploads, no paid tools.
- Server-safe and lag-free (rules 9, 11): server decides, per-player state by UUID, bounded work, state the worst-case cost.
- At each green milestone `send_message` to session_0174t393fJ2EgwV92FW9SroE with branch, sha, NEW/REPLACED/KEPT, caveats. Keep your handoff file current.
