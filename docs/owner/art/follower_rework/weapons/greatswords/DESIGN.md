# Greatswords: audit of all 34, and the worst three remade (PREVIEW, nothing is in the mod)

Look at `renders/overview.png` first, then `renders/<id>_before_after.png` (front, on the edge, hilt / guard / blade close-ups, in hand from front / side / back in the dark and in daylight, the hand on the grip).
`renders/next_to_genesis.png` puts the three next to the Genesis Demon-Slayer at one scale.
`renders/audit_1.png` to `audit_3.png` show every current greatsword; the measurements are in `renders/audit.json`.
All pictures are **offline renders**, not in-game screenshots; the note is on the pictures too. They use the mod's real mesh and skin files, vanilla's item lights and hand transform, and the glow at the top of its pulse.

## Audit

The list is every weapon the mod itself classes as a greatsword (`weapon_classes.json`, `weapon_grips.json`), plus Shishou's greatsword form.
Marks 0 to 2 are my judgement from the sheets: outline, 3D detail, skin, light and aura. Length and quads are measured.

| greatsword | blocks in hand | quads | outline | detail | skin | light | sum | note |
|---|---|---|---|---|---|---|---|---|
| **demon_destroyer_sword** | 2.98 | 140 | 1 | 0 | 0 | 0 | **1** | black smear, gap between grip and guard, no glow file: **remade** |
| **severing_greatsword** | 3.33 | 88 | 0 | 0 | 0 | 1 | **1** | a plank 0.61 blocks wide; longer than the 3.00 limit of its class: **remade** |
| **thundercleave** | 2.52 | 92 | 0 | 0 | 0 | 1 | **1** | the same plank in blue, bolt only painted on, box guard: **remade** |
| demon_dweller_sword | 2.47 | 92 | 1 | 0 | 0 | 0 | 1 | next in line: the same black smear, no glow file |
| licht_dweller_sword | 2.47 | 82 | 1 | 0 | 0 | 1 | 2 | white copy of the Dweller |
| licht_destroyer_sword | 2.98 | 164 | 1 | 0 | 0 | 1 | 2 | white copy of the Destroyer |
| rimeheart_runeblade | 2.64 | 92 | 1 | 0 | 0 | 1 | 2 | the same old builder, blurred runes |
| elsdocia_legacy | 2.71 | 118 | 1 | 0 | 1 | 1 | 3 | kept as the old look of Elsdocia, leave it |
| death_gaze | 1.26 | 409 | 1 | 1 | 0 | 1 | 3 | shorter than a longsword; the class minimum is 2.20 |
| black_gunblade_of_envy_rifle | 1.87 | 822 | 1 | 1 | 1 | 0 | 3 | a rifle; only classed as a greatsword |
| stegosaurus_greatsword | 2.52 | 2299 | 0 | 2 | 1 | 1 | 4 | a spine, not a blade |
| krakeblade | 2.52 | 2396 | 1 | 2 | 0 | 1 | 4 | camouflage skin |
| heart_of_the_flame | 2.52 | 1230 | 1 | 1 | 1 | 1 | 4 | the pieces read as gold bars |
| giant_jawblade | 2.52 | 2105 | 2 | 2 | 1 | 0 | 5 | |
| buster_sword | 2.60 | 1851 | 2 | 1 | 1 | 0 | 4 | right shape, no life |
| dream_glass | 2.52 | 1028 | 1 | 1 | 1 | 1 | 4 | |
| drakefang_greatsword | 2.65 | 1110 | 1 | 1 | 1 | 1 | 4 | |
| dragon_slayer | 2.65 | 1013 | 1 | 2 | 1 | 1 | 5 | |
| moonfang_zangetsu | 2.65 | 1066 | 1 | 1 | 1 | 1 | 4 | |
| soul_shatter_blade | 2.52 | 1474 | 1 | 2 | 1 | 1 | 5 | thin for a greatsword |
| null_blade | 2.52 | 2191 | 2 | 2 | 1 | 1 | 6 | |
| shadow_burn | 2.52 | 2066 | 1 | 2 | 1 | 1 | 5 | |
| seifort_holy_sword_sent | 1.96 | 743 | 1 | 1 | 1 | 1 | 4 | the thrown form |
| shishou_form_greatsword | 2.25 | 3782 | 2 | 1 | 1 | 1 | 5 | rich hilt, empty blade |
| djinn amon / bael / belial | 2.74 / 3.07 / 3.20 | 614 / 906 / 594 | 1 | 1 | 1 | 1 | 4 | |
| djinn amon / bael / belial, dark | 3.21 / 3.47 / 3.63 | 2593 / 2154 / 2052 | 2 | 2 | 1 | 2 | 7 | |
| rimeheart_greatblade | 2.65 | 4108 | 2 | 2 | 1 | 2 | 7 | |
| elsdocia | 2.65 | 7040 | 2 | 2 | 1 | 2 | 7 | |
| blackrazor | 2.65 | 5029 | 2 | 2 | 1 | 2 | 7 | |
| demon_slayer_sword | 2.10 | 5604 | 2 | 2 | 2 | 2 | 8 | the bar |

Four swords share the lowest mark. I took the two with the worst outline (Severing, Thundercleave) and the Destroyer over the Dweller because it is bigger, has the broken hilt, and gives the family its shape.
What the seven lowest of the old set have in common: they come from the 0.50 generator, 82 to 170 quads, with a small skin blown up to 512 pixels, which is why they look blurred.

The upgraded swords (Genesis Demon-Slayer, Elsdocia, Blackrazor) are drawn without most of their moving light, and the dark Djinn swords and Rimeheart Greatblade without their orbiting parts, so the game shows more on those than the sheet does.
The crimson void in the Demon swords' holes is a stand-in picture; the game draws an animated shader there.

## The three remakes

Shared: 200 skin pixels long, one pixel the same size everywhere, a real cross-section (cutting bevels, flats, fuller) that thins to the point, an eight-sided grip with a raised band wound round it, a layered guard, cut stones with facets. Metal is shaded by direction (light upper rim, mid body, dark underside); there is no random speckle on it.

| | Severing Greatsword | Thundercleave | Demon-Destroyer Sword |
|---|---|---|---|
| idea | a blade that was cut through and still holds | the lightning is still inside the crack | worn iron that eats magic |
| blade | bright steel, spear point, everything on one centre line | storm-black, slightly wider toward the point, four low back-swept barbs (steep side toward the guard, long slope toward the tip) | black, widens to a broken point, four bites out of the edges |
| real opening | one long slot with a rod of light in it, three bright beads on the rod | a zigzag crack with a solid bolt in it, both taper to nothing together | three staggered holes onto the crimson void: one below the middle, one above, the big one below near the tip |
| marks | Sword Rain's eight blades, cut shallow and dim, four on each side of the slot, fading toward the tip | gold inlays along both bevels to the shoulder; two stones in the ricasso for its two charges, the bolt runs behind them from the guard stone to the point | a one-pixel uneven crack from hole to hole, brightest at the rims, ending before the tip; rust, old cuts |
| guard | gold wings with six rivets, blue stone, gold tongue pointing into the slot | the gold crossbar with block ends and rivets, a small lightning bolt standing on each block | a four-leaf clover 0.72 blocks wide (the blade is 0.46), light iron rim, thin dark-red inner line, the red four-point star under the stone |
| grip | brown leather | dark blue cord with gold diamond studs between the bands | black |
| floats beside it | four small swords of light, each its own size, distance and lean | three arcs with both feet in the steel, four chips of lightning | five black shards with a red waist, four embers |
| length in hand | 3.00 (was 3.33) | 2.52 (same) | 2.98 (same) |
| blade width | 0.43 (was 0.61) | 0.36 (same) | 0.46 (was 0.47) |

**Where the hand sits**, measured from the hand to the butt, in blocks, old / new: Severing 0.52 / 0.50, Thundercleave 0.37 / 0.42, Destroyer 0.19 / 0.36. The Destroyer's old grip was a short stub with a gap before the guard; the new grip is longer at the butt end, and the hand stays just below the clover as before. Each sheet has a close view of the hand on the grip, before and after.

## Left out, sword by sword

Compared with the shipped meshes and skins, part by part.

**Severing Greatsword**
- Kept or put back: gold guard with its studs, square blue stones in guard and pommel (now cut stones), brown grip, spear point, blue strip with three bright segments (now the rod with three beads), grey steel, blue glow.
- Left out: part of the **width** (0.61 to 0.43). At 0.61 it was the plank the audit marked down.
- Left out: part of the **length** (3.33 to 3.00). 3.00 is the limit of the greatsword class.
- Changed: the **straight crossbar with block ends** is now a pair of wings, 0.95 blocks across (was about 1.08). The straight bar stays on Thundercleave, so the two do not share a guard. If you want the straight bar here too, say so.
- Changed: the blue strip was painted on; it is now an opening with light in it.

**Thundercleave**
- Kept or put back: gold colour (CEA03C), straight crossbar with block ends and studs, gold inlays on both edges, gold grip studs, cyan stones, the bolt from guard to point, dark blue grip, size.
- Changed: four studs in a line on each side of the grip instead of five, now real raised diamonds.
- Changed: the crossbar is 0.82 blocks across (was about 0.88).
- Nothing else is left out.

**Demon-Destroyer Sword**
- Kept or put back: three staggered holes, the big four-leaf clover, the red star, black grip, chipped broken point, length, black iron.
- Changed: the clover is 0.72 blocks across (was about 0.72); its leaves are hearts instead of plain rounds, and it closes over the four square gaps the old one had between the leaves.
- Changed: the holes have torn outlines instead of square ones. The old pommel block is smaller and has a red stone.
- Left out: the empty gap between grip and guard, which was a fault.

## Glow and aura

Everything uses the mesh file's existing layers (0 body, 1 void, 2 additive glow that pulses), so the renderer needs **no new Java**.

1. **Light in the steel:** a copy of the lit blade strips 0.07 pixel above the face; the glow skin lights the edge, slot, veins and marks. On Thundercleave it grows from the guard and dies toward the point, so no panel edge shows.
2. **Solid light:** the rod, the bolt and the arcs are four-sided bars in the body layer with a wider see-through bar round them. They stay visible in daylight, where additive light almost vanishes.
3. **Aura:** a skirt of light round the outline (7 to 8.5 pixels) and a fin on each flat (5.5 to 6), so it shows from the front and on the edge. Calm waves on Severing, slow teeth on Thundercleave, ragged flame on the Destroyer. It is never thinner than 1.6 pixels, so the line along the edge has no gaps.
4. **Small lights** beside the blade: four to nine per sword. They stand still and only pulse. Moving them needs the `up/` orbit files, see "To decide". They are part of the mesh, not particles.

Pulse speed is the old one or close: Severing slow, Thundercleave quick, Destroyer slow (it had none). No flashing. Aura alpha at the blade is at most 140 of 255, on the Destroyer 88 in deep crimson. Additive red over a light sky always turns a little pink; it is now a thin faint edge, not a band.

## Budget

| | body | void | glow | total | before | skin + glow file |
|---|---|---|---|---|---|---|
| Severing Greatsword | 758 | 0 | 408 | 1166 | 88 | 4 KB |
| Thundercleave | 1108 | 0 | 738 | 1846 | 92 | 7 KB |
| Demon-Destroyer Sword | 1056 | 42 | 634 | 1732 | 140 | 7 KB |

The builder stops above 1900; the rework standard allows 2000 and the game caps a mesh at 3000. Worst case: 1846 quads a frame for each visible holder. No packets, ticks or entities.
This is 12 to 20 times the old meshes, which were nearly empty. For crowds the port should add a low-detail copy (body only, or the old mesh).

## How it was made (rules 14 and 15)

Scripted through Blender's Python module (bpy 5.3.1, no window). The script lays out the quads, Blender holds the mesh, UVs and smoothing, saves `models/*.blend`, and the game file is exported from that mesh.
The skins are painted pixel by pixel by the same script. **Nothing was modelled by hand in Blender, nothing was baked, and Blockbench was not used.**
The atlas, box and plate helpers and the viewer come from the katana preview next door (`../katanas/tools`), so keep both folders together.

Rebuild: a venv with `bpy pillow numpy numba`, then in `tools/`: `python -B build_greatswords.py`, `python -B audit.py`, `python -B compare.py`.

Checked on the files: winding and normals agree on every quad (the game hides back faces), normals are unit length, UVs are inside the skin, quads are under the cap, clear glow pixels are black.
**Not checked:** the game itself, first person, the left hand, item frames, the ground, any Java test.

## Port steps (only after your yes)

1. Copy the three current meshes and skins to a new `classic_greatswords` folder and add a client setting that draws them (rule 2). `plainMesh` in `WeaponRenderer.java` already has this pattern for the style waves.
2. Copy `models/<id>.txt` to `weapon_meshes/` and both PNGs to `textures/entity/weapon/`. The Destroyer's `_glow.png` is a new file. Icons, item models, ids, engravings and Better Combat files stay.
3. Remove the three from the output list of `tools/gen_weapon_models.py`, and `thundercleave` from `tools/relics/weapon_fixes.json`, or the next run overwrites or rescales them. Move the builder and the shared helpers to `tools/blender/`.
4. Check `tools/relics/test_weapon_scale.py` and `retarget_weapon_sizes.py`: Severing drops from 3.33 to 3.00 blocks; the other two keep their length. This is only the picture; the attack reach does not change.
5. Regenerate the grip table and golden (`grip_table.py --write`), run `scan_textures.py`, `MeshCapTest`, `WeaponAttributesTest` and the self-tests, then `[clientshot]` for first and third person.
6. The three display presets (`tools/relics/display_presets.py`) set the first-person size from the old length, so check it for Severing. Check the Destroyer too, because its hand point moved.

## To decide

- Yes / no / changes for each of the three.
- Dweller, both Licht swords and the Rimeheart Runeblade next, in the same style? The Destroyer's clover guard and void holes would carry over to Licht's white one.
- Death Gaze: longer (1.26 to about 2.3 blocks), or move it to the longsword class?
- Should the small swords, arcs and shards circle the blade? That needs `up/` files with an orbit group for each.
