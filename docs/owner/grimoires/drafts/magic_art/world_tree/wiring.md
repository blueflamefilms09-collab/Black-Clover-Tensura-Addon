# World Tree Magic: wiring

Class `WorldTreeSpells` (package `com.newuniverse.nusmp.vfx.client.flow`), art name `world_tree`, book `book_world_tree`.

## Files to take
- `WorldTreeSpells.java`
- `assets/anime_multiverse/paint_figures/world_tree_*.txt` (11 figures)
- `tex/magic_kit_draft.png`: the figures' skin sheet. Give it its own name when it goes in (e.g. `magic_kit_world_tree`), append that name to `MagicMesh.NAMES` (a `magic_kit_` name is firm) and point `KIT` in the class at it (today `KIT = NAMES.length - 1`).
- `models.py` is the source of the figures (Blender through `spell_lib`, `K = 1.8`, own bark painter).
- `MagicArts.ALL`: add `"world_tree", WorldTreeSpells::new`.

## spell_arts.txt
```
@ world_tree book_world_tree
mistilteinn_seed TREE_ROOTS=zone*1.5 TREE_DRAIN=cast
root_bind TREE_ROOTS=zone*1.5 TREE_DRAIN=cast
magic_tree_descent TREE_ROOTS=zone TREE_DRAIN=cast
budding_of_yggdrasil TREE_ROOTS=zone TREE_DRAIN=cast
william_magic_warding_ash TREE_CANOPY=zone WORLD_TREE_FX2=hide TREE_ROOTS=hide
william_great_tree_mistilteinn TREE_ROOTS=zone TREE_CANOPY=hide WORLD_TREE_FX1=hide TREE_DRAIN=cast
william_mistilteinn_blade WORLD_TREE_FX1=cast TREE_FX3=burst TREE_DRAIN=cast
dracaena_formation WORLD_TREE_FX3=zone*3
sapling_lance WORLD_TREE_FX1=cast WORLD_TREE_FX3=burst*2
mana_root_sip TREE_DRAIN=cast
mistilteinn_thorn_barrage WORLD_TREE_FX1=cast MAGIC_CIRCLE_EXPLOSION=burst*4
branch_sweep TREE_CANOPY=cast
canopy_shelter TREE_CANOPY=zone*3
heartroot_mending ELF_CIRCLE=zone*3
warding_root_net TREE_ROOTS=zone*3
spirit_light_tree WORLD_TREE_FX2=zone*3
root_eruption TREE_ROOTS=zone*3
mana_drinking_field TREE_DRAIN=zone*3
world_tree_awakening WORLD_TREE_FX2=zone*3
```
`MAGIC_CIRCLE` (cast circle, every page) is left as it is. Every tag is by page and shape, so no page code changes for the looks. `visual.flowingMagic` off = old looks.

## Rows
`s` = book size factor. "Part" = what the drawing puts in the old effect's place.

| id | server sends today (shape, from -> to, ticks, power) | part / hidden | server would have to send additionally (optional) | source |
|---|---|---|---|---|
| mistilteinn_seed | TREE_DRAIN eye -> eye+dir*20, 10, .3 (bolt); hit: TREE_ROOTS t -> t+1, 40, 1.6; TREE_DRAIN foe -> caster, 16, .5; block: TREE_ROOTS, 30, 1.2 | cast (seed, chosen by ticks < 13), zone r=power*1.5, cast (drink, ticks >= 13) | end the flight when the bolt hits early | ja summary (renote 14074): name; look original |
| root_bind | TREE_ROOTS t, 60, 2.0; TREE_DRAIN foe -> caster, 16, .5 every 10 ticks to 50 | zone r 3, cast | nothing | original |
| magic_tree_descent | TREE_ROOTS to -> to+1, 400, r = 8*size*(..); TREE_DRAIN to+6 up -> friend, 18, .4 every 20 ticks | zone r=power, cast (leaves to a friend) | grow the real tree about 28 ticks late, so it appears where the drawn one lands (today it is there from tick 0 and the two overlap for 5 s; the drawn tree is gone by tick 105) | ja summary (renote 14074): name; fandom search summary (Magic Knights Entrance Arc): a tree descends; look original |
| budding_of_yggdrasil | TREE_ROOTS c, 100, r = 12*size*(..); per caught shot TREE_ROOTS pos, 20, .6; TREE_DRAIN foe -> caster, 16, .5 every 20 ticks | zone r=power (r < 2 is drawn as the shot snatch), cast | nothing | ja summary (renote 14074): healing spell of that name; look original |
| william_magic_warding_ash | TREE_CANOPY c, 170, 4*s; WORLD_TREE_FX2 c, 170, 5*s; TREE_ROOTS c, 40, 5*s | zone on TREE_CANOPY; other two hidden | TREE_CANOPY following the caster; a small effect at each swallowed shot (none today) | ja summary (renote 14074): name; look original |
| william_great_tree_mistilteinn | TREE_CANOPY c, 130, 6*s; TREE_ROOTS c, 130, 9*s; WORLD_TREE_FX1 c, 130, 6.3*s; TREE_DRAIN foe -> caster, 40, .8 (up to 3) | zone on TREE_ROOTS, cast (harvest); CANOPY and FX1 hidden | nothing | ja summary (renote 14074): name; look original |
| william_mistilteinn_blade | WORLD_TREE_FX1 eye-.4 -> end (8*s), 14, 1.3*s; TREE_FX3 end, 18, 1.0; TREE_DRAIN foe -> caster, 20, .6 | cast (sword, ticks < 17), burst, cast (sap home, ticks >= 17) | nothing; keep those tick counts | name only (unverified blog mentions); look original |
| dracaena_formation | WORLD_TREE_FX3 c -> c+1, 24, 1.5*size | zone r=power*3 | ticks 40 would let the dragon trees stand longer | ja summary (renote 14074): name; look original |
| sapling_lance | WORLD_TREE_FX1 eye -> eye+dir*38.4, 24, .9*s; impact WORLD_TREE_FX3, 20, .6*s | cast, burst p=power*2 | end the flight on an early hit | original |
| mana_root_sip | TREE_DRAIN foe -> caster, 16, .6 | cast | ticks 24 reads better | original |
| mistilteinn_thorn_barrage | 4x WORLD_TREE_FX1 eye -> foe, 14, .6; impact MAGIC_CIRCLE_EXPLOSION, 20, .35 | cast, burst p=power*4 (1200-face class: 157 / 238) | nothing | original |
| branch_sweep | TREE_CANOPY eye -> eye+look*6, 14, 6*size/4 | cast | nothing | original |
| canopy_shelter | TREE_CANOPY c -> c+1, 30, 2 | zone r=power*3 | ticks 120 (ctx.fx limit) and following; the buff lasts 160 | original |
| heartroot_mending | ELF_CIRCLE c -> c+1, 30, 7/3 | zone r=power*3 | nothing | original |
| warding_root_net | TREE_ROOTS at -> at+1, 24, 4/3 | zone r=power*3 | ticks 60-80 to match the 4 s slow | original |
| spirit_light_tree | WORLD_TREE_FX2 centre -> +1, 100, 8/3 | zone r=power*3 | following the caster | original (name of a union spell per docs/magic/pages15_batch7.md) |
| root_eruption | TREE_ROOTS c -> c+1, 24, 2 | zone r=power*3 | nothing | original |
| mana_drinking_field | TREE_DRAIN centre -> centre+1, 80, 2 (the stream shape used as an area) | zone r=power*3 | nothing | original |
| world_tree_awakening | WORLD_TREE_FX2 centre -> +1, 100, 8/3 | zone r=power*3 | nothing | original |

## Left
- root_spring (TREE_ROOTS from+1 -> dest+1, 12 ticks): not drawn.
- living_root_wall: real mangrove-root blocks plus EARTH_SPIKES 16 ticks: not drawn.
- ultimate_worldtree: skipped as told.

## Cost
Client only. Most faces at once: budding 2260, great tree 2243, awakening 2142, ash 2059; all casts under 420, all bursts under 910. No allocation while drawing. No new server work or packets; the hidden effects are still sent and simply not drawn.

## Seen in server code, not changed
- Magic Warding Ash swallows shots with no effect at all, so the player cannot see the block.
- canopy_shelter and others send their effect where the caster stood (not following), and canopy's lasts 30 ticks against a 160-tick buff.
- mana_drinking_field uses TREE_DRAIN (a from-to stream) with centre -> centre+1 as an area.
- Bolt trail effects keep flying after the bolt has already hit.

## Added: root_spring, living_root_wall
No new model or texture (the ROOT figure and the class's own stems, leaves, cracks). Rows (also in `rows.txt`):
```
root_spring TREE_ROOTS=cast:30
living_root_wall EARTH_SPIKES=front*2.5:160
```
living_root_wall: `*2.5` turns the sent power 0.8 into 2 = how far along the facing's side the wall's middle lies from the effect's start (the server starts the effect 2 blocks left of the middle). The sheet line uses size 0.01 only so the film's caster stands in front of the middle. Real blocks last 160 ticks, same as the drawing.
Needs code: nothing. The EARTH_SPIKES row must be by page, other Earth pages use that shape too.
Sources: original (`docs/magic/pages15_batch7.md`).
Not happy with: the wall's lattice is pale and busy, seen edge-on it is a stack of blocks; root_spring's side roots read as sticks from 10 blocks; not seen in the game (also not how it sits on the real wall blocks).
