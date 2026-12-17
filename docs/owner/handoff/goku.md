# Lane GOKU: CC Goku (handoff for main)

Branch `claude/lane-goku`. Pack: `docs/owner/goku_pack/`. Everything behind the setting `ccGoku` (false = exactly today's Goku).

## Step 1 (rules, tests, settings)
NEW: `arc/goku/CcGokuRules` (pack file + owner's extra rules), `CcGokuRulesTest` (JUnit, includes the pack's 793 checks as `packChecks`),
settings `ccGoku`, `ccBaseEp`, `ccPlayerMultiplier`, `strongerThanGoku` (empty), `ccNewMoves`, `ccCapMargin` (new, default 0.10), self-test `goku.boss.cc` (covered by prefix `goku.boss` in SMOKE_EXPECT).
CHANGED vs the pack: `CcGokuRules.CEILING` is 1e300 (overflow guard only) instead of 1e15: owner's rule, Goku's EP has no fixed ceiling.
Tensura EP cap: read from bytecode of Tensura 2.0.1.0. `EnergyHelper.setBaseMaxEP` writes half into attribute `tensura:max_magicule` and half into `tensura:max_aura`; both are RangedAttributes with max = Tensura energy config `maxMagicule` / `maxAura` (1e9 each by default), so the cap is 2e9 by default and vanilla attribute code clamps every write. Plan: true EP kept by us (no ceiling, last form at least cap x (1 + ccCapMargin)), attribute gets min(true, cap).
KEPT: everything else.
CAVEATS: nothing seen in a game. Pack numbers for attacks are first values.
