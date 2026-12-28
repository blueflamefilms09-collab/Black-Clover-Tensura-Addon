# Mirror Magic: wiring

Class `MirrorSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). Files to take:

- `MirrorSpells.java`
- `assets/anime_multiverse/paint_figures/mirror_*.txt` (4 models: `mirror_dragon_head`, `mirror_dragon_neck`, `mirror_double`, `mirror_blade`)
- `tex/magic_kit_draft.png` (their firm kit sheet; the class asks for `NAMES.length - 1`, so give it its own name, e.g. `magic_kit_mirror`, add it to `MagicMesh.NAMES` and point `KIT` at it)

Models made in Blender through `tools/blender/spell_lib.py` (`models.py`). The dragon pieces are built from `tools/veldanava_ui/hall/dragon.py` (rule 29). Mirrors, rays and glass are copied from `MirrorFlow` (private there) with a see-through glass and two more outlines. Colours are fixed in the class; the book colour is not used.

In `MagicArts.ALL` add `Map.entry("mirror", MirrorSpells::new)`.

## spell_arts.txt (ready lines)

```
@ mirror book_mirror
reflect_refrain MIRROR_FX3=burst +front@0:80
real_double MIRROR_STEP=frontburst:36
reflect_ray MIRROR_FX1=cast
large_reflect_ray MIRROR_RAY=cast
full_reflection +front:160
mirror_array MIRROR_ARRAY=zone
mirror_step MIRROR_STEP=frontburst +front@0:18
mirrors_slash MIRROR_FX1=cast*2
mirrors_meteorite MIRROR_FX3=burst +zone@32*4.5:48
reflect_iris MIRROR_FX2=zone MIRROR_FX1=cast:30
double_reflect_refrain MIRROR_ARRAY=cast MIRROR_RAY=hide MIRROR_SHATTER=hide
mirrors_brigade MIRROR_FRAME=zone*3.57 MIRROR_ARRAY=hide MIRROR_SHATTER=burst
shard_shot MIRROR_RAY=cast MIRROR_SHATTER=burst*2
glint_flash MIRROR_FX1=burst
silver_backing MIRROR_FX2=zone
prism_split MIRROR_RAY=cast*1.7
large_reflect_refrain MIRROR_RAY=cast
hall_of_mirrors MIRROR_FX3=hide +zone@24*5:80
mirrors_meteor_dragon MIRROR_RAY=cast MIRROR_SHATTER=burst MAGIC_CIRCLE_EXPLOSION=hide
```

`MAGIC_CIRCLE` (castCircle) is left as it is on every spell. `glass_garb` gets no line (its worn form is `client.aura.MirrorAura`). The Eye book's own `reflect_iris` (`EyeArts`) is a different spell and is not covered here.

## Per spell

"prop" = a `MIRROR_1` / `MIRROR_2` entity (`MirrorRebuild.mirrorProp / bladeProp / followingMirror`). VIOLET = 0xFFB89CFF.

| id | the server sends today (shape, from -> to, ticks, power, colour, delay) | what takes its place; old effects hidden | server must also send | source |
|---|---|---|---|---|
| reflect_refrain | prop at eye+look*1.6, 80; MIRROR_FX3 pane -> +1, 24, 1.0, VIOLET, when the last shot is turned | front zone: clear pane, four small mirrors, a light running round them. FX3 = burst: the pane breaks | nothing | wiki (search summary) |
| real_double | prop at at+1.1, 30; after 10: MIRROR_STEP at -> at+2, 20, 1.9, VIOLET, per double; then the `MirrorDoubleEntity`. Sneak swap: props only | frontburst: tall glass, a glass double walks out and comes apart over the real entity, two thin reflections peel off; hides STEP | nothing (the sneak swap keeps the old props) | wiki (Real Double, search summary) |
| reflect_ray | prop at eye+look*1.3, 30; 3-5 x MIRROR_FX1 eye+look*1.3 -> +24, 12, 0.9, VIOLET, every 4 from 2 | cast each: mirror over the right shoulder, one ringed lance; hides FX1 | nothing | wiki (search summary) |
| large_reflect_ray | MIRROR_RAY eye+look*1.2 -> +30, 16, 2.2, book colour; damage at 4 | cast: see-through great round mirror before the caster, beam about 1.7 thick; hides RAY | nothing | wiki (search summary) |
| full_reflection | prop (great mirror, follows), 160; no VfxShape | front zone on the caster: three arched panes, a light thrown across them | nothing (the `+front` line) | wiki (search summary) |
| mirror_array | MIRROR_ARRAY following, feet+1, 800, power = mirrors (3-5), VIOLET. On a lost mirror: MIRROR_FX3 and MIRROR_ARRAY again | zone on the caster: that many mirrors of mixed shapes orbit; hides ARRAY | see note 2 | original (mod page) |
| mirror_step | props at both ends, 16; MIRROR_STEP to -> to+2, 18, 1.9, VIOLET | at the new spot (frontburst): arched door behind, swings shut, breaks. At the old spot (`+front`): the same, standing | nothing | original (mod page) |
| mirrors_slash | 5 x prop 7; 5 x MIRROR_FX1 eye+d*2.5 -> +5 (fan -46..46 deg), 10, 0.5, VIOLET | cast each: the blade-edged mirror spins flat behind a crescent of cut light, crossed slashes at the end; hides FX1 | nothing | wiki (Mirrors Slash, search summary) |
| mirrors_meteorite | 6-10 x: prop blade falling from hit+9 at 4+4k; 8 later MIRROR_FX3 hit+0.5 -> +1.5, 24, 1.5, VIOLET | burst each: the blade slammed point down, glare, razor glass. `+zone` at the aim: mirrors high in the sky over a marked ring; hides FX3 | nothing | wiki (search summary) |
| reflect_iris | MIRROR_FX2 feet -> +1, 40, 3.2; per foe (up to 6): 3 props and MIRROR_FX1 eye-0.25 -> foe middle, 10, 0.9, VIOLET | FX2 = zone: ring of mirrors opening eyes. FX1 = cast: eye-mirrors at the shoulders, gaze to a great eye behind the foe, three bands that hold him | nothing | wiki (union attack, search summary) |
| double_reflect_refrain | MIRROR_ARRAY a+dir*4 -> a+dir*18, 22, 1.5; 2 x MIRROR_RAY a -> end+-2, 14, 1.2; MIRROR_SHATTER end -> +1, 16, 1.2 (a = eye-0.3) | ARRAY = cast: two doubles beside the caster, two crossing zigzags between mirrors, end burst; hides RAY x2 and SHATTER | nothing | wiki (search summary) |
| mirrors_brigade | MIRROR_FRAME following, feet+1, 160, 1.4*r/5; MIRROR_ARRAY feet+0.3 -> +1.5, 40, r = 5; MIRROR_SHATTER feet+1 -> +2, 12, 1.0, when shots are turned | FRAME = zone: closed wall of large square mirrors. SHATTER = burst: flash round the wall; hides ARRAY | nothing | wiki (search summary) |
| shard_shot | MIRROR_RAY eye -> +38.4, 24, 0.9; on hit MIRROR_SHATTER at -> at, 20, 0.6 | cast: a long glass splinter breaking out of its own mirror. burst: star of glass blades; hides both | better: end the cast when the bolt hits, or the splinter flies on | original (mod page) |
| glint_flash | MIRROR_FX1 feet -> +1, 24, 1.33, VIOLET | burst: hand mirror raised, long needles of glare, white rings to 4 blocks; hides FX1 | nothing | original (mod page) |
| silver_backing | MIRROR_FX2 following, feet+1, 160, 1.0 | zone on the caster: quicksilver wells up, silver plates circle the body; hides FX2 | nothing | original (mod page) |
| prism_split | 3 x MIRROR_RAY eye -> target or +20, 14, 0.6; a small MAGIC_CIRCLE_EXPLOSION per hit (kept) | cast each: mirror, prism, three coloured strands that wind and close; hides RAY | nothing (on one target the three draw over each other) | original (mod page) |
| large_reflect_refrain | MIRROR_RAY eye -> +20, 18, 1.2 | cast: seven tall mirrors down both sides, one thick ray thrown between them; hides RAY | nothing | wiki (Large Reflect Refrain) |
| hall_of_mirrors | MAGIC_CIRCLE at aim, 80, r/1.6; MIRROR_FX3 every 10 for 80, r/3 | `+zone` at the aim: eight tall arched mirrors facing in, corridors in the glass, crossing light; hides the FX3 pulses | nothing | original (mod page) |
| mirrors_meteor_dragon | MIRROR_RAY eye -> +22, 30, 2.5; MIRROR_SHATTER end -> +1, 30, 3.0; MAGIC_CIRCLE_EXPLOSION at end, 1.4 | RAY = cast: mirror-glass dragon flies to the end. SHATTER = burst: meteor landing 10 ticks later; hides the circle explosion | nothing | name: wiki navigation (mod comment); look original |

## Server notes (nothing in the repo was changed)

1. **Old mirror props will draw on top of the new art.** `spell_arts.txt` does not touch entities. Suggested: give props spawned during a page cast that has a row (`SpellArts.now() != null`) one more param bit, and let `MirrorPropPainter` skip those when `visual.flowingMagic` is on. That keeps the old look with the setting off, and keeps the block / intercept / swap mirrors, which are not casts. Gameplay is in `MirrorWorks`, not in the props.
2. `loseMirror` runs outside `SpellArts.during`, so its MIRROR_FX3 and the resent MIRROR_ARRAY come out untagged: after the first lost mirror the array switches back to the old look. Keep the `SpellArts.Cast` in the `Array` record and resend inside `during`; the resend also has to replace the first drawing, or the old count stays on screen.
3. `+zone` / `+front` places are found with a look clip. With a Mana Zone aim override, `hall_of_mirrors` and `mirrors_meteorite` damage can land away from the drawing. `hall_of_mirrors` damage radius is 5 x size; the drawing is fixed at 5.
4. Instant damage, later picture: `double_reflect_refrain` (about 9 ticks to the far end), `mirrors_meteor_dragon` (dragon arrives at 12, landing at 10), `large_reflect_refrain` (10).
5. `doubleReflectRefrain` and `mirrorsBrigade` send their rays through `fx`, their array through `vfx` / `sendFollowing`; no problem, only noted because the rows rely on all of them running inside the cast.
6. In `double_reflect_refrain` the drawing starts 4 blocks ahead of the caster (where MIRROR_ARRAY is sent) and reaches back to him; it tilts with his look.

## Cost

Client only; no new packets except one `PAINT_TRAIL` carrier for each `+` line cast (6 spells). No entities, no server work per tick.
Faces per drawing: at most 1863 (large_reflect_refrain), double_reflect_refrain 1762, iris ring 1674, brigade wall 1648 (8 s), hall 1410 (4 s), mirror array 657 (40 s per holder), everything else under 1200.
Sent several times at once: iris gaze up to 6 x 1180 for 1.5 s (the worst case here; the mesh budget thins rings and counts, not the mirrors themselves), real double up to 3 x 667, slash 5 x 246, meteorite up to 10 x 294 (overlapping about 6), ray volley 5 x 623, prism 3 x 420.
Not measured in game.

## Not checked

Drawn only in the offline film (`draw.sh`), never in the real client (rule 28), so blending, first-person view and the overlap with the doubles entity and the worn Glass Garb are unseen. Rule 21 and 23 need nothing new (looks only; `visual.flowingMagic` is the switch).
