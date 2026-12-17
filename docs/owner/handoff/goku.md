# Lane GOKU: CC Goku (handoff for main)

Branch `claude/lane-goku`. Pack: `docs/owner/goku_pack/`. Everything behind the setting `ccGoku` (false = exactly today's Goku).

## Step 1 (rules, tests, settings)
NEW: `arc/goku/CcGokuRules` (pack file + owner's extra rules), `CcGokuRulesTest` (JUnit, includes the pack's 793 checks as `packChecks`),
settings `ccGoku`, `ccBaseEp`, `ccPlayerMultiplier`, `strongerThanGoku` (empty), `ccNewMoves`, `ccCapMargin` (new, default 0.10), self-test `goku.boss.cc` (covered by prefix `goku.boss` in SMOKE_EXPECT).
CHANGED vs the pack: `CcGokuRules.CEILING` is 1e300 (overflow guard only) instead of 1e15: owner's rule, Goku's EP has no fixed ceiling.
Tensura EP cap: read from bytecode of Tensura 2.0.1.0. `EnergyHelper.setBaseMaxEP` writes half into attribute `tensura:max_magicule` and half into `tensura:max_aura`; both are RangedAttributes with max = Tensura energy config `maxMagicule` / `maxAura` (1e9 each by default), so the cap is 2e9 by default and vanilla attribute code clamps every write. Plan: true EP kept by us (no ceiling, last form at least cap x (1 + ccCapMargin)), attribute gets min(true, cap).
KEPT: everything else.
CAVEATS: nothing seen in a game. Pack numbers for attacks are first values.

## Step 2 (EP), step 3 (curve)
NEW: `GokuEpCap` (reads Tensura's base EP cap), `GokuBoss.ccBase/ccTrueEp/trueEp()`, `GokuBossMath.healthFactorAt/damageFactorAt` (old functions call them with the old curve, same numbers).
With `ccGoku`: Base EP = max(ccBaseEp, ccPlayerMultiplier x strongest player within 64 blocks), held up during a fight, forgotten after; forms multiply it; last form at least Tensura cap x (1 + ccCapMargin); the attribute gets min(true EP, cap); the true EP is saved on the boss (tag GokuTrueEp). Health and damage factors use `CcGokuRules.curve(Base EP)` (never stops growing).
Worst case cost: nothing new per tick; one extra compare per scan (every 100 ticks) and one Tensura write only when the number changed.

## Step 4a (14 forms, no looks yet)
NEW: `GokuLadder.CC_NEW_STEPS` (Kaio-ken, Blue Kaio-ken x20, Blue Universe Tree Power) appended as indices 11, 12, 13; `GokuLadder.CC_ORDER` = order of play; `rankOf/idxAtRank/stepAny/ccNext/ccTarget/ccDamageMul/ccDefense`.
DECISION (differs from the pack text): the old eleven keep their indices (the new three are appended), so old saves need NO number conversion: an old index still means the same form. `CcGokuRules.fromOldIndex` is tested to agree (idxAtRank(fromOldIndex(i)) == i). The mark `GokuCc` is saved on the boss. If `ccGoku` is switched off, a form only CC Goku has falls back to the older form before it (`toOldIndex`).
Move gates in CC mode: Kaio-ken attack up to SS3, Spirit Bomb from SS3, UI dodge from Ultra Instinct Sign (by place of play). Old Goku unchanged.
NOT DONE on purpose: looks of the three new forms (skin/hair/aura mapping in GsLooks, GsHairLayer, GsBodies, GokuFx) wait for the owner's yes on `docs/owner/handoff/goku_previews/cc_forms.png`. Until then the client shows the three new forms with the last look in its list (a wrong look): do not release step 4a alone to players.
Boss bar notches still use the old ladder's health lines.
