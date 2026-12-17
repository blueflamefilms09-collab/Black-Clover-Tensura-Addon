# LANE ART-2 handoff (branch claude/lane-art-2)
Status log:
- [done] Nameless current showcase + redesign proposal: `docs/owner/art/nameless_current/` (NEW previews/proposal; nothing replaced, nothing wired).
- [todo] ember_archmage, winterfang, hollow_star, last_bulwark, crimson_sovereign, veil_empress, fenrir (see lane brief).
Tools: bpy 5.3.1 installed via pip; web Blockbench headless works (`gacha_shot.js`).
- [pushed] ember_archmage v2 proposal: docs/owner/art/npc_designs/ember_archmage/v2/ (bare + armour previews, Blender staff, design.md). Old design kept.
- [cancelled by main] Wavecaller Adept fine-tune: NOT requested by the owner, do not do it.
- [HOLD] winterfang and all other characters wait for main's go.
- [style note from main] Weapons/props/armours must look Minecraft-like (cube-built or low-poly with pixel textures), high quality, not smooth-realistic Blender and not rough. Emberwake (v2 staff) is currently smooth Blender: rework low-poly + pixel texture when told. Keep liked armours, only upgrade.
- [owner asked directly: "Wavecaller first"] Wavecaller Adept v11 fine-tune pushed: docs/owner/art/npc_designs/wavecaller_v11/ (before/after, design.md). v10 kept, nothing wired.
- [note] running wavecaller_v11.py imports tools/gacha_art.py, which rewrites src/.../entity/gacha/tidecaller.png and skill/unlimited_gacha.png as a side effect; those two files must be restored with git checkout after a run (done, not part of any commit).
- [pushed] ember_archmage v3 (owner verdict redo): docs/owner/art/npc_designs/ember_archmage/v3/ (bare/armour x card/idle/combat, real-fire sprites, Cinder Regalia, Blender low-poly staff, particles list). v2 kept. Same gacha_art side effect not involved (v3 does not import it).
- [pushed] ember_archmage v3.1 (owner style rules: hair layering + 3 sway segments, aura on armour only, t-shirt + leggings underclothes, no fingers): docs/owner/art/npc_designs/ember_archmage/v3_1/. v2, v3 kept.
- [NEW DIRECTION, owner in chat] Followers = plain 64x64 player skins; armour comes later from the owner's armour prompt file (NOT made now). Base NPCs for all 7 redone: docs/owner/art/npc_skins/<id>/{skin.png, preview.png, body_parts.geo.json+png}; generator tools/npc_skin_kit/make_gacha_bases.py (kit copied from the owner's npc_skin_guide.zip, refs/ NOT copied). Weapons (Blender, AAA) + skill VFX text still to do per character. Fenrir is a humanoid wolf-man base (decision needed: it was a 4-legged wolf on the card).

## WIRING phase 1 (owner: "Wire them into the mod")
- NEW: the seven approved base skins (textures/entity/gacha/<id>.png) drawn by `client/gacha/GachaNpcLook` + `GachaFollowerRenderer.Skin` on the vanilla player model (slim arms for ember_archmage, hollow_star, veil_empress). Client setting `visual.gachaNpcSkins` (default true) in nusmp-flatprops-client.toml; false = the old rarity/role skins exactly as before (rule 2). Test: GachaNpcSkinFilesTest.
- Cost: no extra draw cost (same player model, one texture lookup); +7 PNG of 64x64 (about 30 KB total).
- NOT yet wired (separate phases): 3D body parts (wolf ears/tails/snout, buns/hair, Winterfang braid) need the mod's playermodel extras for followers; armour (GeckoLib items + NPC armour slots); the Blender weapons (glb baked to item models, WeaponEngravings, Better Combat attributes); the Blender tails.
- Not seen in a game; compiled only in CI.

## WIRING phase 2: 3D body parts (`[smoke-only]`)
NEW: `client/gacha/GachaBodyParts` (reads `gacha_parts/<id>.geo.json`, bakes once, client only) and a `Parts` layer in `GachaFollowerRenderer.Skin` that draws the parts through the follower's head and body transforms (ears, wolf tail, buns, braid, Fenrir snout/ruff). Files: `assets/anime_multiverse/gacha_parts/<id>.geo.json` and `textures/entity/gacha/<id>_parts.png` for ember_archmage, winterfang, crimson_sovereign, veil_empress, fenrir (hollow_star and last_bulwark have none). Behind `visual.gachaNpcSkins` (off = old look, no parts). Test: `GachaBodyPartsFilesTest`.
Worst case: 19 cubes (~114 quads) per follower in view, at most 4 followers per player, no packets, nothing server side.
Caveats: not seen in a running game; tail sway is not animated yet (parts follow walk and head turn only). Tails are the approved cube tails from the skin kit, not the Blender tail meshes.

## WIRING phase 3: approved armour on the followers (`[smoke-only]`)
NEW: `GachaBodyParts.armour(id)` reads `gacha_armour/<id>.geo.json` + `textures/entity/gacha/<id>_armour.png` (all seven approved sets) and the same `Parts` layer draws it on head, body, both arms and both legs (boots ride the legs). Client switch `visual.gachaNpcArmour` (default true; off = skins without armour). The loader now handles head/body/arm/leg groups. Test: `GachaBodyPartsFilesTest.armourFilesAreValidAndBounded`.
Worst case: at most 40 cubes (~240 quads) of armour per follower in view, no packets, client only.
NOT included: armour as items, NPC armour slots, swapping/enchant data (needs a server-side data design; asked as the next step). Not seen in a running game.

## WIRING phase 4: the seven Blender weapons as items (`[smoke-only]`)
NEW items (all in NUItems, creative tab list): `emberwake_staff` (Ember Archmage, staff), `rimefang_dagger` (Winterfang, one dagger held in both hands), `starless_orrery` (Hollow Star, staff), `bastion_aegis` (Last Bulwark, vanilla shield path via `GachaShieldItem`, added to `ShieldSet.IDS`), `sanguine_regalia` (Crimson Sovereign, longsword), `veilbow` (Veil Empress, vanilla bow via `GachaBowItem`), `brokenbond` (Fenrir, chain-fang, class whip).
NEW files: meshes `weapon_meshes/<id>.txt`, skins `textures/entity/weapon/<id>(_glow).png`, icons `textures/item/<id>.png`, models `models/item/<id>(_icon).json`, lang names + descriptions, `weapon_classes.json` (assets + tools), `WeaponGrades`, `WeaponEngravings` (engravings from each weapon's design.md), Better Combat files (`gen_attributes.py`), grip golden + BC manifest refreshed. Tools: `tools/blender/gacha_weapons_export.py` (GLB -> mesh), `tools/blender/gacha_weapon_icons.py` (icons from the mesh preview). Followers hold their weapon (`GachaFollowerEntity.holdGachaWeapon`, fake item, drop chance 0).
Worst case: 1508 quads for the Brokenbond (budget 2800), others under 1000; no ticks, no packets.
CAVEATS (not seen in a running game): the spinning rings, motes and stars are NOT exported (the mesh is the rest pose); the hold/grip of staffs, bow and shield uses the mesh-header default (`orient manual`, grip 0.12) and may need a nudge in game; bow draw stages are not modelled; no admin command yet (items are in the creative tab, `/give` works); the Winterfang pair is split into one dagger item. Unrelated: `gen_attributes.py --check` reports `sage_forge_hammer.json` out of date (existing drift, not touched).

## Test sweep after phase 4 (local, standalone JUnit)
Ran 1100+ file-reading test classes locally (javac -proc:none + junit console + gson; 99 classes need Minecraft classes and only compile in CI). Real failures, all from the new weapons, fixed: the Bastion Aegis now sits in `ShieldSet.CLASS_ONLY` (a vanilla ShieldItem outside the relic shield look; it blocks server side but has no lowered-shield client pose), `BowSize` lists `veilbow`, the Veilbow got the vanilla bow display and a half-turn so its belly faces up-left (`bow_vanilla.py` placement), the Rimefang Dagger got its thickened copy `weapon_meshes_sz/rimefang_dagger.txt` (`weapon_sizes.py`), grip golden refreshed. Environment-only misses (test resources not on my classpath) pass once added. Left alone: `sage_forge_hammer.json` and the other bows' meshes that the generators want to rewrite (existing drift, not mine).

## WIRING phase 5: the follower armour as real items (`[smoke-only]`)
NEW (28 items, 7 sets, naming as ArmorEngravings: helmet `_hood`, chest = set id, `_leggings`, `_boots`): `cinder_regalia` (Ember Archmage), `frost_hunter` (Winterfang), `starweaver_vestments` (Hollow Star), `bastion_plate` (Last Bulwark), `crimson_king` (Crimson Sovereign), `imperial_veil` (Veil Empress), `fenrir_bindings` (Fenrir). Code: `gachaarmour/GachaArmourItems` (register + materials + creative tab; worn texture = the follower's `<npc>_armour.png`), client `gachaarmour/GachaArmourClient` (a player wears the same approved 3D armour: the geo is baked per set and slot through `GachaBodyParts.armourPiece` and put on the vanilla humanoid armour model). Engravings per set added to `ArmorEngravings.SETS`. Icons / models / lang from `tools/npc_skin_kit/make_gacha_armour_item_assets.py`.
Defence: points helmet/chest/legs/boots, e.g. Bastion Plate 4/9/7/4 (toughness 4, knockback 0.1), mage sets 2/6/5/2, Fenrir 2/5/4/2; between iron and netherite-plus.
Cost: no ticks, no packets; client bakes at most ~40 cubes per piece once, only for worn pieces in view.
Admin: creative tab (armour) and `/give anime_multiverse:<id>`; no recipes or drops (owner decides how they are obtained). Followers keep their own armour layer (not duplicated by the items).
NOT done: advancements, recipes, drops; slim-arm pivot offset (0.5 px) ignored; not seen in a game; 16x16 icons are generated silhouettes in set colours (placeholder quality).

## Tail sway (`[smoke-only]`)
NEW: `client/gacha/GachaTailSway` (pure maths, `GachaTailSwayTest`) and a sway in `GachaFollowerRenderer.Skin.Parts`: the tail group (Winterfang, Fenrir body parts) is turned about its root (geo 0,12,3.5) by an idle wag (0.12 rad) plus a walk swing (0.30 rad x walk speed), capped at 0.45 rad. Client only, behind `visual.gachaNpcSkins`. Cost: two sines per tailed follower in view per frame, no allocation beyond one 3-float array, no packets. Not seen in a game; the swing is a flat left-right yaw (no lift or whip yet).
