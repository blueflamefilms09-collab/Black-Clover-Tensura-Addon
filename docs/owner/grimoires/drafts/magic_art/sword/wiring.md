# Sword Magic: wiring

Class `SwordSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take: `SwordSpells.java`, `assets/anime_multiverse/paint_figures/sword_*.txt` (8 models), `tex/magic_kit_draft.png` (firm kit sheet). Source of the models: `models.py` (Blender, through `tools/blender/spell_lib.py`). Colours are fixed in the class; the book colour (0xFFD8E2FF) is not used.

## What the server must add for every row
- A per-spell tag. Today the whole book shares `SWORD_FX1/2/3` and `LIGHT_BLADE`, so the client cannot tell the spells apart. Note: `ElementBook.flow` already puts the old shape in the seed (`ElementFlow.seed`) and `GrimoireBook.vfx` only applies `SpellLooks.casting` to `PAINT*` shapes, so the tag needs its own bits or its own payload field; do not overwrite the old-shape seed.
- A client setting that keeps the old `SwordFlow` / `LIGHT_BLADE` / constructs look (rule: the old style stays; `visual.flowingMagic` off must still work). With the new drawing on, those layers skip tagged effects.
- `MAGIC_CIRCLE` (castCircle, 24 ticks, on the caster) is left as it is on every spell.

## Frames the drawing expects
- cast: drawn from `from` along `to`; len = distance. Ground is taken as about 1.5 blocks below `from`.
- zone: origin on the ground, r = the power below. Zones are drawn world-aligned (no facing needed).
- burst: origin is the middle of a body, ground one block lower. Where the server sends a ground point, raise it by 1.

| id | effects the server sends today (shape, from -> to, ticks, power, delay) | takes its place (power the drawing reads) | hide | server must also send | source |
|---|---|---|---|---|---|
| flying_blade | SWORD_FX1 eye -> eye+look*16, 20, 2.0 | cast (size = p/2) | SwordFlow FX1 | tag only | name: web search summaries; look original |
| thousand_swords | 5 x SWORD_FX1 eye -> eye+dir*18 (fan -24..24 deg), 10, 1.3; SWORD_FX2 feet -> feet+1, 26, 3 | cast (p/1.3) for each, zone (r = 3) for FX2 | SwordFlow FX1, FX2 | tag only | name: web search summaries; look original |
| blade_domain | SWORD_FX1 eye -> eye+look*28, 20, 2.6; SWORD_FX3 (target or 8 ahead)+1 -> same, 26, 1.5 | cast (p/2.6), burst (p/1.5) | SwordFlow FX1, FX3 | tag only | name and ally-magic idea: mod text and web search summaries; sword from the mod's own item model |
| summon_demon_dweller | castCircle only | zone | nothing | **new**: a following effect on the caster's feet, 36 ticks, power 1.5 | sword shape: mod item model / `tools/gen_weapon_models.py` |
| summon_demon_destroyer | castCircle only | zone | nothing | **new**: the same, 36 ticks, power 1.5 | sword shape: mod item model / `tools/gen_weapon_models.py` |
| ripper_cut | 5 x SWORD_FX1 eye -> eye+dir*7 (-36..36 deg), 10, 1.2, delay 0/3/6/9/12 | cast (p/1.2) each time | SwordFlow FX1 | tag only | Jack the Ripper's blades: web search summaries; look original |
| blade_flurry | SWORD_FX1 eye -> eye+look*4, 14, 1.0 | cast (p) | SwordFlow FX1 | tag only | original (mod page) |
| sword_step | SWORD_FX1 old feet+1 -> new feet+1, 12, 1.0 (sent after the teleport) | cast (p); it plays behind the caster, who is already at `to` | SwordFlow FX1 | tag only | original (mod page) |
| light_edge | LIGHT_BLADE eye -> eye+look*38.4, 24, 0.9*s; on hit MAGIC_CIRCLE_EXPLOSION at -> at+1, 20, 0.5 | cast (p/0.9), burst (p*2.7) | LIGHT_BLADE, MAGIC_CIRCLE_EXPLOSION | tag on both; better: end the cast when the bolt hits, or the blade flies on past the target | original (mod page) |
| crescent_wave | SWORD_FX1 eye -> eye+look*38.4, 24, 0.9*s; SWORD_FX3 at -> at, 20, about 0.83 | cast (p/0.9), burst (p/0.83) | SwordFlow FX1, FX3 | tag; same early-hit note as light_edge | original (mod page) |
| light_thrust | LIGHT_BLADE eye -> eye+look*9, 18, 1.2 | cast (p/1.2) | LIGHT_BLADE | tag only | original (mod page) |
| blade_ward | WEAPON_CONSTRUCTS following, feet+1, 200, 1.0 (`sendFollowing`, not through flow) | zone (r = power), anchored at the **feet** (lower by 1) | weapon constructs | tag only | original (mod page) |
| rising_cleave | SWORD_FX1 eye -> eye+look*4.5, 14, 1.125 | cast (p/1.125) | SwordFlow FX1 | tag only | original (mod page) |
| sword_storm | SWORD_FX2 following, feet -> feet+1, 100, r = 5*s; a second MAGIC_CIRCLE at r/1.6 | zone (r = power; size = r/5) | SwordFlow FX2 and its standing solid; the quiet MAGIC_CIRCLE may stay | tag only | original (mod page) |
| skyfall_blades | 5 x SWORD_FX3 ground point -> +1, 20, 0.73*s, at ticks 1/4/8/12/16 | burst (p*1.37), **origin = from + 1** | SwordFlow FX3 | tag only | original (mod page) |
| sovereign_blade | LIGHT_BLADE eye -> eye+look*20, 18, 1.2 | cast (p/1.2) | LIGHT_BLADE | tag only | original (mod page) |

## Cost
At most 1235 faces (sword_storm, one per caster for 5 s); every other drawing is under 900. Sent several times at once: barrage 5 x 171, ripper 5 x 520 (they overlap for about 10 ticks, 2600 faces in the worst tick), skyfall 5 x 329. No new packets except the two summon effects (one each per summon, 60 s cooldown). No entities.

## Seen in server code, not changed
- `skyfall_blades` deals its damage the tick the effect is sent; the drawn sword lands about 3 ticks later.
- `light_edge` and `crescent_wave` draw the trail at full range even when the bolt stops early.
- `longCut` and `line` damage is instant; the drawn slashes take 8 to 11 ticks to reach the far end.
