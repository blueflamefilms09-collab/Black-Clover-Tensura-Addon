# Plant Magic: wiring

Class `PlantSpells` (package `com.newuniverse.nusmp.vfx.client.flow`). 20 pages, order as in `pages()`. Looks only: damage, timing and server code do not change. Seen only in the film pictures (`sheet.jpg`), not in a game.

## Files to take
- `PlantSpells.java`
- `assets/anime_multiverse/paint_figures/plant_*.txt` (17 figures)
- `tex/magic_kit_draft.png`: copy as `textures/particle/magic_kit_plant.png`
- `models.py` is the art source (Blender).

## Integration
1. `MagicMesh.NAMES`: append `"magic_kit_plant"` at the end (the `magic_kit_` prefix makes it firm).
2. In `PlantSpells`: `KIT = NAMES.length - 1` is right only for the film. Make it `picture("magic_kit_plant")`.
3. `MagicArts.ALL`: add `Map.entry("plant", PlantSpells::new)`.
4. `spell_arts.txt`: append

```
@ plant book_plant
guidepost PLANT_FX1=cast PLANT_FX3=burst PLANT_FX2=zone
hundred_flowers PLANT_FX2=zone
yggdrasil ELF_CIRCLE=zone*2.2 EARTH_RISE=hide PLANT_FX2=zone
briar_prison THREAD_WEB=zone SEAL_CHAINS=hide PLANT_FX2=zone
seed_bloom PLANT_FX1=cast PLANT_FX3=burst PLANT_FX2=zone
healing_bloom PLANT_FX1=cast PLANT_FX2=zone
flower_sprite PLANT_FX3=burst PLANT_FX2=zone
ivy_barrier PLANT_FX2=front
petal_storm PLANT_FX2=zone
mimosa_magic_flower_cannon PLANT_FX1=cast PLANT_FX3=burst PLANT_FX2=zone LIGHT_FLARE=hide
mimosa_dream_healing_cradle PLANT_FX3=burst PLANT_FX2=zone PLANT_FX1=hide
mimosa_princess_healing_robe PLANT_FX3=burst PLANT_FX2=zone PLANT_FX1=hide
mimosa_flower_princess_utopia PLANT_FX2=zone PLANT_FX3=hide TREE_FX2=hide LIGHT_FLARE=hide
magic_flower_bullet PLANT_FX1=cast PLANT_FX3=burst PLANT_FX2=zone
pollen_puff PLANT_FX3=cast PLANT_FX2=zone
bloom_leap PLANT_FX3=burst PLANT_FX2=zone
sunflower_beam PLANT_FX1=cast PLANT_FX2=zone
wisteria_ward PLANT_FX3=burst PLANT_FX2=zone
lullaby_blossom PLANT_FX2=zone
princess_healing_flower_garden PLANT_FX2=zone
```

`PLANT_FX2=zone` on every page is for the cast circle (`PlantBook.castCircle`: `PLANT_FX2`, following, 22 ticks, 0.66..1.76). `zone()` draws it as a small ring of blooms when ticks = 22 and size < 1.8. On pages whose other `PLANT_FX2` has no drawing (cannon, cradle, robe) that other effect draws nothing, which hides it.

## Spell rows
Colour: the book colour unless named. Delay 0 unless named. Nothing extra has to be sent by the server for any row.

| id | effects sent today (shape, from -> to, ticks, power, colour, delay) | replaced by / hidden | source |
|---|---|---|---|
| guidepost | circle .6; `PLANT_FX1` eye -> healed one's middle, 14, 0.8; `PLANT_FX3` their feet -> +1, 24, 0.6 | cast (signpost, wisp, flower path; nothing when healing yourself); burst (flower strands and heal marks) | name: English Black Clover wiki, Magic Flower Guidepost (search summary, no look given); look original |
| hundred_flowers | circle 1.2; `PLANT_FX2` c -> c+1, 160, 6 | zone | original (the page's own design) |
| yggdrasil | circle 1.6; `ELF_CIRCLE` feet, 60, 4; `EARTH_RISE` feet-3x -> feet+3x, 30, 1.2 | zone r 8.8 (roots, four log trunks, leaf crown); `EARTH_RISE` hidden | English Black Clover wiki, World Tree Magic (search summary: huge magic trees); look original |
| briar_prison | circle 1.1; `THREAD_WEB` aim -> +1, 100, 3.5, 0xFF3A8A3A; `SEAL_CHAINS` aim+1 -> aim, 100, 1.4, 0xFF4A9A40 | zone (briar cage with blue roses); chains hidden | English Black Clover wiki, Charlotte's Briar Magic (search summary: briars, blue roses); look original |
| seed_bloom | circle .7; `PLANT_FX1` eye -> eye+dir*40.8, 24, 0.9; `PLANT_FX3` at the hit, 22, 0.7, when the bolt ends | cast (winged seed); burst (giant poppy, roots) | original |
| healing_bloom | circle 1; `PLANT_FX1` eye -> aim, 12, 0.8; `PLANT_FX2` c -> c+1, 170, 5..6.5; the bud prop's `PLANT_FX3` pulses every 20 ticks (not tagged) | cast (lobbed bud); zone (great lily, a wave every 20 ticks, middle left free for the bud model). The prop pulses keep the old look | original |
| flower_sprite | circle 1.1; `PLANT_FX3` 1.2 ahead, 1.6 up -> +1, 26, 0.9 | burst (bud opening into a small fairy, lifted over the eyes). The familiar stays its model | original |
| ivy_barrier | circle .8; `PLANT_FX2` wall foot -> +1, 120, 3 | front (vines and flowers on both faces of the real 5x3 leaf wall) | original |
| petal_storm | circle 1.2; `PLANT_FX2` following the caster, 160, 5*size | zone | original |
| mimosa_magic_flower_cannon | circle 1.0; `PLANT_FX2` mouth, 18, 1.4, pink; `LIGHT_FLARE` mouth, 14, 1; `PLANT_FX1` mouth -> end, 14, 1.3*size; `PLANT_FX3` end -> +1, 22, 1.2 | cast (flower under the sight line, solid beam); burst (crystal star); `PLANT_FX2` and flare hidden | English Black Clover wiki, Magic Cannon Flower (search summary: a large flower fires a mana beam) |
| mimosa_dream_healing_cradle | circle 1.0; `PLANT_FX1` eye -> ally, 14, 0.9; `PLANT_FX2` following ally, 50, 2.2; `PLANT_FX3` following ally, 50, 1.2, gold | burst (woven cradle, four waves on ticks 0, 10, 20, 30); others hidden | Mimosa spell name; no description found; look original |
| mimosa_princess_healing_robe | circle 1.0; `PLANT_FX1` eye -> ally, 14, 0.8; `PLANT_FX3` following ally, 160, 1.4; `PLANT_FX2` following ally, 60, 1.6 | burst (petal gown, collar, flower wreath); others hidden | English wiki spell list, name only; look original |
| mimosa_flower_princess_utopia | circle 2.0; `PLANT_FX2` c -> c+1, 280, 8*size; `PLANT_FX3` c -> c+2, 280, r*0.6; `TREE_FX2` 120; `LIGHT_FLARE` c+6, 40, 2 | zone (flower palace); the other three hidden | fan and wiki search summaries (great plants that heal allies); look original |
| magic_flower_bullet | circle .7; `PLANT_FX1` eye -> eye+dir*38.4, 24, 0.9*size; `PLANT_FX3` at the hit, 20, 0.6*size | cast (spinning bud, five petals); burst (flat five-petal pop) | canon name (repo marks it from the English wiki, Mimosa); look original |
| pollen_puff | circle .6; `PLANT_FX3` eye -> eye+look*5*size, 14, 1.25 | cast (dandelion and yellow cloud) | original |
| bloom_leap | circle .7; `PLANT_FX3` feet -> feet+flat*4.8+up 1, 14, 1; 14 ticks later `PLANT_FX3` feet -> +1, 16, 1 (hurts 3.5) | burst: ticks < 15 = take off (flower and corkscrew vines), else landing (leaf slam, vine crown) | original |
| sunflower_beam | circle .8; `PLANT_FX1` eye -> eye+look*16*size, 18, 1.2 | cast (sunflower turns, gold beam) | original |
| wisteria_ward | circle 1; `PLANT_FX3` feet -> +1, 30, max(0.5, r/3) | burst (wisteria ring overhead) | original |
| lullaby_blossom | circle .7; `PLANT_FX2` target -> +1, up to 60, 0.9+width | zone at the target (bellflower, sound rings, notes) | original |
| princess_healing_flower_garden | circle 1; `PLANT_FX2` c -> c+1, 100, 7 (heals every 20) | zone (hedged garden) | canon name (repo marks it from the English wiki, Mimosa); look original |

Not drawn: blossom_dress (worn Blossom armour already has a model), ultimate_plant.

## Cost
Client only. At most 2041 faces per effect (ivy_barrier); garden and utopia about 1930; most under 1000. Counts fall with `m.some`. No allocation while drawing. One extra texture. No new packets, entities or tick work; with `visual.flowingMagic` off the old looks are back.

## Seen in server code, not changed
- The cast circle and the real areas share `PLANT_FX2`; only ticks and size tell them apart. A lullaby on a very thin target whose control time is exactly 22 ticks would draw as the circle.
- The take off and the landing of bloom_leap share `PLANT_FX3`; they are told apart by 14 against 16 ticks, so those numbers must stay.
- The ivy effect carries no direction; `front` supplies it.
- The seed_bloom and magic_flower_bullet casts are sent to full range and keep flying after the bolt has hit (same today).
