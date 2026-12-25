# Veilbow and Brokenbond, rebuilt (PREVIEW, nothing is in the mod)

Waiting for the owner's yes. Nothing under `src/` was changed; the shipped weapons are as they were.
All pictures are offline renders from a script (the repo's software rasteriser, no bloom), **not in-game**.

| Look at | What it shows |
|---|---|
| `veilbow_before_after.png`, `brokenbond_before_after.png` | front, side, three-quarter, back: old on top, new below (the bow is shown the way it is held, its mesh hangs upside down in the hand) |
| `veilbow_in_hand.png`, `brokenbond_in_hand.png` | on the follower's own skin (body only, no armour, ears or tail), a close view, plus first person |
| `veilbow_draw_stages.png` | the three draw stages from the side, old and new |
| `veilbow_full_draw.png` | full draw from above, from the front, the weapon alone from the archer's side, and first person: string, nock, shaft and head all visible |
| `veilbow_close.png`, `brokenbond_close.png` | details of the new models |

## What was wrong

- **Veilbow:** a plain grey stick arc with a brown grip and white balls for light, no aura. It was also **held the wrong way round**: the string pointed at the enemy. Every other bow
  checked in the mod (Legendary Bow, Embrasure, Spirit of Boreas, The Reaver) has the string on the archer's side. The palm also sat between grip and string, because the mesh stated no grip point.
- **Brokenbond:** the chain stood stiffly upwards from the handle like a rod, with the blade balanced on its end, so nothing read as a weapon you hold. Edge-on it was a flat white slab.

## New design

**Veilbow (Veil-Dancer Empress).** A slim recurve bow made of two strands: plum lacquer on the archer's side, silver-pearl on the back (cool shade below, warm light on top, a faint step of
rose and aqua). They part in the middle of each limb; between them two thin strands of light cross in a regular braid, bright core and rose edge, over a dark bed. Gold clasps hold them.
Four folded petals grow off each limb and shrink from the riser to the tip. Each tip ends in one half-open flower, four petals round a core of light. A long and a short silk ribbon, pink to
pearl with a lighter hem and a forked end, trail down and back. The riser has a five-petal blossom on both faces and a small one with a cut heart stone turned to the enemy.
While drawn, the limbs really bend: tips move back 11 units and inwards about 8 percent at full draw, and string, petals, clasps, ribbons and light follow. The arrow of light has a broad crossed head that
reaches about 16 units past the riser at full draw (the shipped rule stays: magic arrow, no physical one).

**Brokenbond (Fenrir).** A chain sickle: a wrapped navy haft with the gold ribbon Gleipnir wound round it, and a wolf's head whose open jaws hold a frost blade. The wolf: stepped brow,
dark nose, dropped lower jaw, white fangs on the blade, slanted glowing eyes, two pointed ears, a jagged ruff over the gold collar; navy, slate, pale slate and frost. The blade is widest at the
jaws and tapers all the way to a needle that reaches forwards. Its section is real geometry: narrow edge bevel, ground face, a step up, a raised spine, a dark back. Four clean 5 x 7 runes sit on
dark insets, one per ground face, evenly spaced. From the pommel ring hangs the snapped gold-and-iron chain with the broken shackle and cold light in the break. It is a rigid mesh, so its line is a
compromise: it hangs at about 35 degrees below level in third person and down and to the left in first person.

## Kept from the shipped version

Names, item ids, stats, engravings, abilities. **Veilbow:** gold ferrules, brown leather grip (now with pearl cord), silver limbs, pink flowers at the tips, the light at the riser and the
pearl of light on the string. **Brokenbond:** navy grip with gold bands, gold ring at its end, broken shackle, gold-and-iron chain, blue frost crescent with a white edge.

## Left out or changed (owner, please say if you want any of it back)

- Veilbow: one tip of the old bow was a pink fan, the other a flower. Both are flowers now; the silk ribbons take over the fan's idea.
- Veilbow: the string now faces the archer. In the shipped one it faces the enemy. The hand still holds the grip.
- Brokenbond: the chain used to run from the grip to the blade. It now hangs from the end of the grip, because a rigid chain between hand and blade looks like a bent rod.
- Brokenbond: the old crescent had two horns and a gold clamp on its crown. The new blade has one point, and the gold sits on the collar under the wolf's head.

## Glow and aura

Everything uses what `WeaponRenderer` already draws; no new Java, shader or particle.

1. **Glowing parts** (layer 2 copies): string and its pearl, braid, hearts, flower tips, cutting edge, runes, fangs, ice spikes, eyes, broken shackle.
2. **Aura with volume** (layer 2 only): strips of light that start at the surface and fade outwards in 8 pixel steps, to both sides and to the front and back, so it also shows edge-on. On the Brokenbond's blade the strips run from the
   jaws to the needle, also slanting back over the crown, every spike has its own, and width and strength run out to nothing at both ends. Crossed
   stepped discs round the heart, the buds, the pommel stones and the break. Rose for the Veilbow; ice blue, with a little gold along the chain, for the Brokenbond.
3. **Moving parts** (`orbit` lines): four petals drift round each bow tip, five ice splinters turn inside the crescent.
4. **Pulse:** the `glow` line breathes between 0.70 and 1.0 (bow), 0.65 and 1.0 (sickle). The renders show the peak, 1.0.

The glow map must stay **straight alpha**. If it read as premultiplied, the game would choose vanilla's `eyes` blend, ignore the alpha and draw the strips as solid cards. `build.py` asserts this
with the same rule as `vfx/TextureAlpha`.

## Cost

| Mesh | Old quad lines | New quad lines | body / glow / moving |
|---|---|---|---|
| Veilbow at rest | 294 | 2282 | 1396 / 814 / 72 |
| Veilbow drawn (each stage) | 382 | 2406 | 1442 / 892 / 72 |
| Brokenbond | 1674 | 1927 | 1155 / 722 / 50 |

- Budget 2800 quad lines per mesh (`bl_lib.QUAD_BUDGET`); the build stops above it. Moving quads are drawn twice (body and glow), so the worst case per weapon on screen is 2478 quads a frame.
- No server work, no packets, no entities, no ticks.
- These two have no low-detail mesh, so like every plain weapon mesh they are drawn in full at any distance. The Veilbow is about 8 times the old one: with many Empress followers on screen, decide
  at port time whether it also needs a low-detail mesh.
- Skins 256 x 256, about 18 KB for both weapons; mesh text about 1.9 MB unpacked.

## How it was made (rules 14 and 15)

- **Blender 5.3.1, yes, but headless and scripted:** the geometry is Blender meshes made by `src_tools/build.py` through the Blender Python module and the repo's `tools/blender/bl_lib.py`
  (read only). Nobody modelled it by hand in the Blender window. Sources: `model/*.blend`, `model/*.glb` (these leave out the aura strips, which exist only in the mesh files).
- **Textures:** painted by the script, one texel per mesh unit (finer on the blade, the braid and the ribbons, so runes and hems stay clean), not baked and not drawn in an image editor.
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
- At full draw the forearm still hides the middle of the shaft in the plain side view, and the bow's upper flower comes close to the hair; the other views show the whole arrow.
