# Lane SILVER-TONGUE: changelog text for main (branch `claude/lane-silver-tongue`)

Source of truth: `docs/owner/silver_tongue_pack/SILVER_TONGUE.md` (owner's pack). This is a NEW skill (nothing replaced, nothing deleted), built behind the SERVER setting `silverTongue`.
Nothing here has been seen in a running game: CI compiles, runs the pure tests and the server smoke test only. No Minecraft client was available to the lane session.

## Step 1: rules, settings, art
NEW
- `skill/pact/PactRules.java` (the pack's pure maths, unchanged) and `PactRulesTest` (the pack's 58,962 checks, run by JUnit; also run locally).
- `skill/pact/PactConfig.java` + `PactBoot.java`: SERVER file `nusmp/nusmp-pact-server.toml` with every setting of the pack (`silverTongue`, `pactMaxUsers`, `pactActiveDeals`, `pactActiveDealsUltimate`, `pactMaxShare`, `pactPower`, `pactTricks`, `pactLockEarly`, `pactDebt`, `pactMajin`, `pactGrowthMax`, `pactProtected`, `pactWager`, `pactWagerDaily`, `pactGraceSeconds`, `courtInPvp`).
- Pack art copied into resources unchanged: `textures/gui/silver_tongue/*` (scroll parts), `textures/skill/silver_tongue/*` (43 moving icons), `textures/skill/silver_tongue.png` + `mephisto.png` and their strips in `textures/skill/anim/`, `textures/item/pact_contract_*` (the books). `skill_icons.json` got `silver_tongue` and `mephisto` appended (styled + animated).
KEPT: everything else.
COST: none yet (no runtime code).
