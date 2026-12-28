# Fire Magic drawings (class FireSpells), wiring

Pages of `FireSpells.pages()`, in this order: exploding_fireball, sol_linea, calderos, leo_rugiens, spiral_flame, wild_bursting_flame,
ignis_columna, calidos_brachium, crimson_lion_king, phoenix_flare, shining_flame_cross, combo_eruption, leo_parma, salamanders_breath,
exploding_buckshot. Not drawn here: flame_armour, spirit_channeling, spirit_dive, ultimate_*.

Files to install: `FireSpells.java` (vfx/client/flow), `assets/anime_multiverse/paint_figures/fire_*.txt` (7 figures) and
`tex/magic_kit_draft.png` (their sheet, the KIT = NAMES.length-1 slot; merge with the other groups' sheets if the slot is shared).
Figures are modelled in Blender from `models.py`. No own picture (`magic_own_draft`) is used.

Every page also sends `castCircle` (MAGIC_CIRCLE, 24 ticks, at the caster). It stays; it is not listed again below.
"colour" 0 = the shape's default (VfxSpawn.send with colour 0). s = `GrimoireBook.size`. Damage, timing and hit areas do not change.

## Needed from the integrator
* Zones are drawn in world axes today. `shining_flame_cross` and `leo_parma` zones need +x = the caster's flat look: send from = the point,
  to = the point + flat look, and turn these two zones in FlowDraw the way "other" looks are turned (`turn = atan2`). Calderos must stay unturned.
* A spell's own zone size is clamped to 0.7 .. 14 and cast/burst size to 0.25 .. 4 (FlowTrios.size). All numbers below fit.

## Rows

| id | server sends today (shape, from -> to, ticks, power, colour, delay) | drawing that takes its place; old effects to hide | server must send in addition | source |
|---|---|---|---|---|
| exploding_fireball | only the circle. The fire ball is a Tensura entity (FIRE_BALL: 10 damage, speed 1.6, burn 80) with its own render | cast (pitched ball with a tumbling seam and a comet tail, 1.6 blocks a tick like the entity); burst (petals of flame, then smoke). Keep the entity (rules), hide its look or leave it under the drawing | cast: eye -> eye+look*16, 10 ticks, power 1.0. burst at the entity's impact point, 22 ticks, 1.0 | Black Clover wiki (Magna Swing page, mirror) |
| sol_linea | only the circle. Tensura FIRE_LANCE (14 damage, speed 2.4, burn 100) | cast (small rayed sun at the hand, a straight gold spear wound with two threads, 2.4 blocks a tick); burst (eight-point star, for a hit). Same note on the entity | cast: eye -> ray-clipped end (up to 28), 16 ticks, 1.0. burst per pierced target / at the end, 16 ticks, 0.45 | TV Tropes (Mereoleona), repo docs/magic/character_spells.md |
| calderos | at tick 10, for each of 5 points (aim c, c +/- 2.5s on world x and z): FLAMEFX_ZONE pt -> pt+up, 34 t, 1.5s, colour 0; FLAMEFX_BURST pt -> pt+up, 24 t, 0.7s | zone (all five cauldrons at once: they break out and boil for ticks 0..10, pillars at tick 10). Hide all 10 effects | ONE zone at c, sent at cast time (tick 0), 40 ticks, power 2.5s (the arm length) | repo docs/magic/basic_grimoires.md; name not found on any wiki (docs/vfx_remake/fire_research.md); look original |
| leo_rugiens | FlameProps.lion entity (feet p+flat*1.5 -> aim, run 22, linger 12, scale 1.1s); FLAMEFX_CAST p+1.2up+flat*1.5 -> aim+0.6up, 22 t, 1.0s; at tick 22: FLAMEFX_BURST end, 26 t, 1.5s. RAVAGER_ROAR sound | cast (blocky lion of fire bounding, arrives at 0.65*dur, then roars); burst (jaws of fire with fangs snap shut, ring). Hide both FLAMEFX and the lion entity's render (keep the sound) | the cast must be sent with 34 ticks (arrives at tick 22) | repo docs/magic/character_spells.md (English wiki) |
| spiral_flame | FLAMEFX_CAST eye -> eye+dir*22, 22 t, 1.2s; FLAMEFX_BURST at the bolt's end, 24 t, 1.1s | cast (drill cone, three fins, wound wake); burst (five-arm pinwheel) | nothing | repo docs/magic/character_spells_gold.md (Japanese sources) |
| wild_bursting_flame | FLAMEFX_ZONE p -> p+up, 34 t, power r=5.5s; FLAMEFX_BURST at ticks 0, 6, 12, 24 t, power reach/2.4 | zone (three rings of outward flame walls at ticks 0, 6, 12 reaching .55r, .775r, r). Hide the zone and the three bursts | nothing | repo docs/magic/character_spells_gold.md (Japanese sources) |
| ignis_columna | FLAMEFX_ZONE c -> c+up, 50 t, power 2.64s; FLAMEFX_BURST c, 26 t, 1.6s | zone (one tower about 10 blocks: painted column, wound red bands, crown, rising stones). Hide both | nothing | repo docs/magic/character_spells.md (English wiki); no pillar description found, look original |
| calidos_brachium | 2x FLAMEFX_CAST eye+/-side*1.2 -> +look*8, 16 t, 1.5; at tick 6 per target FLAMEFX_BURST t+1up -> t, 20 t, 0.9 | cast (BOTH arms from one message, they clap at tick 6); burst per target (star of the blow). Hide the FLAMEFX | ONE cast eye -> eye+look*8, 18 ticks, 1.5 (instead of the two) | repo docs/magic/character_spells_gold.md (English wiki) |
| crimson_lion_king | FlameProps.lion (feet p+flat*2 -> +flat*24, run 26, linger 16, 2.4s); FLAMEFX_CAST feet+1.6up -> end+1.6up, 26 t, 2.2s; at tick 26: FLAMEFX_BURST end, 30 t, 2.6s; FLAMEFX_ZONE end, 40 t, 4s. Sound | cast (crowned crimson lion between two walls of fire); burst (crown of flame and a pillar); zone (cracked burning ground). Hide all three FLAMEFX and the lion entity's render | the cast with 42 ticks (the lion arrives at min(26, .65*dur) = tick 26) | repo docs/attributes/flame_rebuild.md; no canon spell page found (docs/vfx_remake/fire_research.md); look original |
| phoenix_flare | FlameProps.phoenix entity (speed 1.1, 20 t, 1.2s); FLAMEFX_CAST eye -> eye+dir*22, 20 t, 1.3s; FLAMEFX_BURST at the bolt's end, 28 t, 1.8s | cast (blocky phoenix flapping, shedding feathers, gold healing ring at the caster); burst (sunburst of rays and feathers). Hide the FLAMEFX and the phoenix entity's render | nothing | repo docs (mod's own approximation, not verified canon); look original |
| shining_flame_cross | FIRE_BURST c, 18 t, 1.4s; FLAME_TRAIL a1->a2 and b1->b2, 16 t, 0.9, colour 0 (arm = 3.2s along the caster's flat forward and side) | zone (blasts popping outward along four arms, burning lines, a tall four-point shine). Hide all three | ONE zone at c (to = c + flat look), 20 ticks, power 3.2s; turned (see above) | repo docs/magic/basic_grimoires.md (wiki page; anime/manga not confirmed) |
| combo_eruption | FLAME_TRAIL eye -> eye+dir*20, 14 t, 0.9s; per bolt impact (4 bolts, ticks 0,3,6,9) FIRE_BURST, 14 t, 0.9s | cast (arms of fire at both sides, four swelling fireballs on the bolts' paths); burst per impact (little volcano). Hide the trail and the bursts | the cast eye -> eye+dir*20 with 22 ticks, 1.0 (the trail's message with a longer time) | repo docs/magic/basic_grimoires.md (wiki page; anime/manga not confirmed) |
| leo_parma | FIRE_LION eye -> target middle, 14 t, 0.8; FIRE_PILLAR at target, 40 t, 1.6; FIRE_BURST at target, 20 t, 1.2 | cast (a flame lion's paw flies out); zone (it stands behind the target, pads to the caster, claws hooked over him, two fire bands round the legs; squeezes on the damage ticks). Hide all three | cast 9 ticks (same message); zone at the target (to = target + flat look), 60 ticks, power 1.0; turned (see above). The paw does not follow a target that is moved (slowed 7, so it barely walks) | repo docs/magic/character_spells.md (Japanese search: Leo Palma) |
| salamanders_breath | FIRE_SPIRAL eye -> eye+look*14s, 20 t, 1.8s; FLAME_TRAIL same line, 20 t, 1.2s; FIRE_BURST end, 20 t, 1.6s | cast (salamander head at the shoulder pouring a wide cone of fire). Hide all three | one cast: the spiral's message with 24 ticks (or 20), power 1.8s | repo docs/magic/character_spells.md (English wiki) |
| exploding_buckshot | FLAMEFX_CAST eye -> eye+look*11s, 16 t, 1.2s; 2x FLAME_TRAIL eye -> end+/-side*2.2s, 14 t, 0.8s; FLAMEFX_BURST end, 18 t, 1.2s | cast (one ball cracks into a swarm of pellets that each pop). Hide all four | the same cast with 20 ticks, 1.2s | Black Clover wiki (Magna Swing page, mirror) |

## Noticed in the server code (not changed)
* `FlameArts` class javadoc says every successful cast puts the Flame armour on for 5 s; no page but Flame Armour does.
* `FireBook`'s old static methods (fireball, solLinea, ...) are unused since the Tensura shots.
