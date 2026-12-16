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

## STEP 2 (UR part done, SUR waiting)
Merged KIT-A's framework (`origin/claude/lane-kit-a`, merge commit, no rebase).
NEW: `skill/kit/KitRowsUr` (3 UR kits: dawnbreaker, ember_archmage, winterfang = 15 skills: 9 extras, 3 uniques, 3 ultimates; 30 wheel moves + 9 extra moves, 24 unique + 6 ultimate passives), 36 icons (32 px `textures/skill/<id>.png`, 64 px `textures/skill/hd/<id>.png`; contact sheet `kit-b_icons.png`; painter `tools/gacha_kits/`), wiki chapter `codex/wiki/49_follower_skills_ur.json`, admin ids appended to `docs/owner/admin_skill_testing.md`, gifts and loved items (they come from the catalog, so `FollowerTrustRules` is untouched), the design docs in `docs/gacha/kits/`.
SHARED FILES TOUCHED (small, KIT-A's framework): `KitSpec.Rank` gets UR (x3.0, 3 extras, 1 unique, 1 ultimate) and SUR (x4.0, 4 extras, 2 uniques, 2 ultimates) with `uniques` / `ultimates` counts (append only, ordinal safe); `KitRules` (MAX_ACTIVES 16 -> 40, `problems` and `gifts` use the rank counts; UR/SUR gifts the rest at Sworn, decision G-1); `KitCatalog.ALL` (+1 line of 3 kits); `KitCatalogTest` (rank rule and gift test read the rank fields). KIT-A's 8 rows are untouched.
REPLACED: nothing. KEPT: everything, the Adept, KIT-A's kits, every old icon.
VFX (stock shapes, recoloured to the card, for the later effect pass): LIGHT_BLADE, DIVINE_HALO, WING_FX1, HERO_SPEAR, DIVINE_PILLAR, LIGHT_FLARE, DIVINE_SIGIL, DIVINE_RAY, FX_SPIRIT_NOVA, FX_SPIRIT_CATACLYSM (Dawnbreaker); FIRE_SPEAR, FIRE_BURST, FLAME_EXPLOSION, FIRE_SPIRAL, DEMON_METEOR, FIRE_LION, FIRE_PILLAR, FX_SPIRIT_AURA, FLAME_TRAIL, FX_FIRE_ERUPTION, FIRE_WILD (Embers); SLASH_BLADES, ICE_FX1, SNOW_FX1, SLASH_WAVE, ICE_WEDGE_FX1, SNOW_FX2, DEMON_ICE_FX1, ICE_FX2, SNOW_FX3, ICE_FX3, ICE_WEDGE_FX2 (Winterfang). No Time Magic shape.
COST: no new engine code; per cast and per passive pass the framework's own bounds hold (<= 8 damage calls, 5 packets, 0 spawned entities, one pass a second, one follower cast per 40 ticks). Domains and ultimates use the framework's radius cap 12 and range cap 24 (the design said 14-18, 24-30 blocks).
TESTS: pure check (javac of the kit package + a checker run: `KitRules.problems`, unique ids and names, icons 32x32, VFX shapes exist, gifts) = ALL OK locally; the JUnit run and the Minecraft compile happen in CI.
CAVEATS (honest): not seen in a game. The framework cannot express the design's special passives, so they use the nearest kind: Ashen Rebirth (once-per-8-min revive) is Regeneration II, Unbroken Vigil (survive a lethal hit) is Resistance II, Rime Counter (freeze the attacker) is a slow aura, Holy Edge / Frostbite Fangs are Strength, Heat Haze / Radiant Plate are Damage Resistance. Domains are a CONTROL aura (radius 12, no sky tint); ultimates are three wheel moves instead of one big cast; "awakened form at trust 6" and the single-target / homing / summon (Pack Call wolves, Phoenix Dive bird) behaviour are NOT built, they are buffs, volleys and dashes with the same name. These need new framework features and are listed for the owner.
NOT DONE: the five SUR kits (Hollow Star, Last Bulwark, Crimson Sovereign, Veil Empress, Fenrir): the Rank (SUR) and gift rules are ready, but each needs 8 icons (not made yet: main told me to stop after the UR icons) and the KitCatalogTest requires an icon per row.
