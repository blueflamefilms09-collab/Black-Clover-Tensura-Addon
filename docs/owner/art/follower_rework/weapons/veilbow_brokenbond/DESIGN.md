# Veilbow and Brokenbond, rebuilt (PREVIEW, nothing is in the mod)

Waiting for the owner's yes. Nothing under `src/` was changed; the shipped weapons are as they were.
All pictures are offline renders from a script (the repo's software rasteriser, no bloom), **not in-game**.

| Look at | What it shows |
|---|---|
| `veilbow_before_after.png`, `brokenbond_before_after.png` | front, side, three-quarter, back: old on top, new below |
| `veilbow_in_hand.png`, `brokenbond_in_hand.png` | on the follower's own skin (body only, no armour, ears or tail), plus first person |
| `veilbow_draw_stages.png` | the three draw stages, old and new |
| `veilbow_close.png`, `brokenbond_close.png` | details of the new models |

## What was wrong

- **Veilbow:** a plain grey stick arc with a brown grip and white balls for light, no aura. It was also **held the wrong way round**: the string pointed at the enemy. Every other bow
  checked in the mod (Legendary Bow, Embrasure, Spirit of Boreas, The Reaver) has the string on the archer's side. The palm also sat between grip and string, because the mesh stated no grip point.
- **Brokenbond:** the chain stood stiffly upwards from the handle like a rod, with the blade balanced on its end, so nothing read as a weapon you hold. Edge-on it was a flat white slab.

## New design

**Veilbow (Veil-Dancer Empress).** A slim recurve bow made of two strands, plum lacquer on the archer's side and pearl on the back. They part in the middle of each limb and light is woven
between them, held by gold clasps. Layered petal plates grow off the back, the tips end in half-open buds, silk ribbons fall from them, a five-petal blossom with a heart of light sits on the
riser. The string is a line of light. While drawn, an arrow of light lies on the string (the shipped rule stays: magic arrow, no physical one).

**Brokenbond (Fenrir).** A chain sickle: a wrapped navy haft with the gold ribbon Gleipnir wound round it, a wolf's head that bites a frost crescent. The blade has a dark back, a ground
face with ice runes and a white cutting edge, ice spikes along the back. From the pommel hangs the snapped gold-and-iron chain with the broken shackle at its end, cold light in the break. The
chain falls downwards in the third-person hold. In first person it sticks out to the left instead of hanging, because the mesh is rigid.

Kept from the old ones: names, item ids, stats, engravings, abilities, colours, the idea of each weapon.

## Glow and aura

Everything uses what `WeaponRenderer` already draws; no new Java, shader or particle.

1. **Glowing parts** (layer 2 copies): string, woven light, heart, cutting edge, runes, eyes, broken shackle.
2. **Aura with volume** (layer 2 only): strips of light that start at the surface and fade outwards in 8 pixel steps, to both sides and to the front and back, so it also shows edge-on. Crossed
   stepped discs round the heart, the buds, the pommel stones and the break. Rose for the Veilbow; ice blue, with a little gold along the chain, for the Brokenbond.
3. **Moving parts** (`orbit` lines): four petals drift round each bow tip, five ice splinters turn inside the crescent.
4. **Pulse:** the `glow` line breathes between 0.70 and 1.0 (bow), 0.65 and 1.0 (sickle). The renders show the peak, 1.0.

The glow map must stay **straight alpha**. If it read as premultiplied, the game would choose vanilla's `eyes` blend, ignore the alpha and draw the strips as solid cards. `build.py` asserts this
with the same rule as `vfx/TextureAlpha`.

## Cost

| Mesh | Old quad lines | New quad lines | body / glow / moving |
|---|---|---|---|
| Veilbow at rest | 294 | 2062 | 1184 / 806 / 72 |
| Veilbow drawn (each stage) | 382 | 2154 | 1208 / 874 / 72 |
| Brokenbond | 1674 | 1738 | 1007 / 681 / 50 |

- Budget 2800 quad lines per mesh (`bl_lib.QUAD_BUDGET`); the build stops above it. Moving quads are drawn twice (body and glow), so the worst case per weapon on screen is 2226 quads a frame.
- No server work, no packets, no entities, no ticks.
- These two have no low-detail mesh, so like every plain weapon mesh they are drawn in full at any distance. The Veilbow is about 7 times the old one: with many Empress followers on screen, decide
  at port time whether it also needs a low-detail mesh.
- Skins 256 x 256, about 25 KB for both weapons; mesh text about 1.7 MB unpacked.

## How it was made (rules 14 and 15)

- **Blender 5.3.1, yes, but headless and scripted:** the geometry is Blender meshes made by `src_tools/build.py` through the Blender Python module and the repo's `tools/blender/bl_lib.py`
  (read only). Nobody modelled it by hand in the Blender window. Sources: `model/*.blend`, `model/*.glb` (these leave out the aura strips, which exist only in the mesh files).
- **Textures:** painted by the script, one texel per mesh unit, not baked and not drawn in an image editor.
- **Blockbench:** not used.
- Rebuild: `<venv with bpy numpy pillow>/bin/python -B src_tools/build.py`, then `python3 -B src_tools/render.py`.

## Port steps (only after the owner's yes)

1. Keep the old look: copy the old meshes and skins to a classic folder and add a client setting that draws them, like `weapon_meshes/classic_style`. This needs a few lines in `WeaponRenderer`.
2. Copy `mesh/*.txt` to `weapon_meshes/` and `mesh/*.png` to `textures/entity/weapon/`. File names already match, the draw stages included. The item models stay as they are.
3. Take both ids out of the default list of `tools/blender/gacha_weapons_export.py`, or a later run overwrites the new meshes.
4. Run `tools/weapon_grip/grip_table.py --write` (the grip points moved, now stated by `gripxyz`), `tools/safe_additive/scan_textures.py`, and `tools/relics/bow_size.py --table` and `--hold`.
   Bow size is worked out as 1.35 blocks in third person, the target for its tier.
5. New inventory icons, if wanted: the current ones show the old shapes (rule 7 keeps the old sprite unless the owner says otherwise).
6. Optional, a swinging chain: `tools/weaponmotion/build_swing.py` only knows chains above the grip. It needs a small addition for a chain below it, with the shackle and the chain's aura riding on
   the links. Not written or tried.
7. Tests: `BowDisplayGuardTest`, `BowSizeTest`, `WeaponMeshesTest`, the grip golden and the additive texture tests; then version, changelog and a `[clientshot]` run to see both in a real client.

## Not checked

- Never seen in a game: colours, aura strength in daylight, the pulse and the orbits. The render has no bloom and its light is only close to the game's.
- No Java test was run on the new meshes, and the hold was checked by eye in the renders only. No left-hand render.
- At full draw the arm hides most of the arrow in the side view.
