# Lane KIT-B handoff (branch `claude/lane-kit-b`)

Followers: dawnbreaker, ember_archmage, winterfang (UR); hollow_star, last_bulwark, crimson_sovereign, veil_empress, fenrir (SUR).

## STEP 1 (done): design docs, docs only
NEW: `docs/gacha/kits/README.md` (shared conventions, fight casting rules, gift ladder, VFX vocabulary, icon rules) and one design per character `docs/gacha/kits/<id>.md`:
extras, unique(s) with passives (auto-on for the follower, one toggle for the player) and actives, domain, ultimate(s) with awakened forms, VFX identity (palette, hero shape, Souls / Elden-Ring cues), icon brief per skill, worst-case cost, admin ids.
Totals: UR kit = 3 extras + 1 unique (8 passives, 7 actives incl. domain) + 1 ultimate = 12 registered ids (passives sit inside the unique toggle); SUR kit = 4 extras + 2 uniques (8p+7a, 5p+5a) + 2 ultimates = 20 ids; 8 kits = 3x12 + 5x20 = 136 registered skill ids.
REPLACED: nothing. KEPT: everything (docs only).
Wiki research: not needed (all eight are original characters); no source fetched.
Not built: no Java, no icons, no VFX, nothing seen in a game.

## Decisions for the owner / main
* G-1: SUR gifts at Sworn (unique II, both ultimates, extras 3-4); the spec text only fixes extra / unique / ultimate. Drop the second ultimate from L5 if it should stay the follower's own.
* Skill id prefixes: `dawn_ ember_ winter_ hollow_ bulwark_ sovereign_ veil_ gleipnir_` (collision check against `NUSkills` happens at wiring).
* Tensura base-skill ids in the passive tables are by NAME; exact ids are confirmed against the Tensura jar at wiring (study copy only).
* Fenrir: card-only today (cards, flavour, art); body is the generic humanoid follower until the quadruped model lane wires `fenrir.bbmodel`. The Beast Will Fenrir is a different system and untouched.

## STEP 2 (waiting)
Needs KIT-A's framework on `origin/claude/lane-kit-a` (KitSpec catalogue, generic skill class, registration, gifts, fight casting, icon hook). At the time of this commit that branch did not exist on origin.
Plan once it lands: merge it (no rebase); catalogue rows for my 8 in my OWN file; append gifts to `FollowerTrustRules.gifts` and loved / hated items; fight casting rows; icons at `textures/skill/<id>.png` + contact sheet `docs/owner/handoff/kit-b_icons.png`; wiki chapter in `codex/wiki`; admin ids appended to `docs/owner/admin_skill_testing.md`; stock `VfxShapes` recoloured listed here.
