# Wavecaller Staff, rework (PREVIEW, nothing is wired into the mod)

Look at `before_after.png`, `head_closeup.png`, `in_hand_upright.png`, `in_hand.png`, `first_person.png`, `aura_dark.png`, `aura_motion.gif`.
All pictures are offline Blender renders. Nobody has seen this staff in the game yet.

## What changed

| Complaint | Before | Now |
|---|---|---|
| Far too thick | shaft 0.100 block, grip 0.138 (bands 0.175) | shaft 0.049, grip 0.059 (bands 0.076) |
| Orb barely visible | a 0.06 x 0.11 block teal chip hidden on the middle tine | a floating water orb, 0.29 block across, nothing in front of it but a short cradle prong |
| No magic | no glow at all | glow, aura shells, two water streams, a climbing current, droplets |
| Plain cubes | 18 cubes, one flat colour per face | painted 256 px skin: polished gold steps, coral wrap with gold thread, navy lacquer with a winding water rune-line |

Length 2.49 blocks (was 2.16); inside the mod's "staff" size class (2.0 to 2.6).

Silhouette: slim shaft, stepped gold collar with a water gem, an open lyre-shaped fork with wave curls on the outside, two barbed
crystal side points. The middle point is not attached: it floats over the orb. Coral ribbons under the collar, a water crystal at the
foot. Colours are the Adept's own (`textures/entity/gacha/wavecaller.png`): navy, gold, coral, teal.

## Glow and aura

Everything uses passes `WeaponRenderer` / `WeaponUpgrade` already have; no new shader and no particles.

1. **Glow** (layer 2, additive, slow pulse 0.65 to 1.0): crystals, the rune-line, and a faint warm light on the gold round the orb.
2. **Aura shells** (layer 2): the shapes of the orb, fork and shaft, a little larger and turned inside out. The additive pass culls back
   faces, so only a rim of light shows round the part. Four steps round the orb, three round the fork and the shaft; brighter toward the head.
3. **Moving parts** (`orbit` lines, degrees per tick): orb 1.6, light lines over the orb 2.2 the other way, stream one 5.0, stream two -4.0,
   the helix on the shaft 4.0 (a turning helix looks as if the water climbs to the orb), droplets round the head -1.5.

## Cost

| | quads |
|---|---|
| body | 448 |
| glow and aura shells | 968 |
| moving parts | 454 (each drawn twice, body and glow) |
| in the mesh file | 1870 (the renderer's cap is 3000) |
| drawn per staff per frame | 2324 |

No server cost, no packets, no entities. At most four followers per player, so at worst about 9,300 quads for one player's four copies.
A plain mesh has no far-distance version, and each moving part switches render buffers twice (12 switches). For crowds, add the two-line
distance check in step 6 before release.

## Port steps (after the owner's yes)

1. Copy `staff_mesh.txt` to `weapon_meshes/wavecaller_staff.txt`; `staff_skin.png` and `staff_skin_glow.png` to
   `textures/entity/weapon/wavecaller_staff.png` and `wavecaller_staff_glow.png`.
2. Keep today's look: rename the current block model to `models/item/wavecaller_staff_icon.json` (slot icon, as every mesh weapon has).
   `icon_64.png` is an optional new flat icon.
3. Make `models/item/wavecaller_staff.json` a `minecraft:builtin/entity` model with the display values below and
   `"nusmp_display_preset": "manual"`.
4. Add `NUItems.WAVECALLER_STAFF` to the item list in `WeaponRenderer.WEAPONS`, behind a client setting that restores the old model.
5. Run `tools/weapon_grip/grip_table.py --write` and `tools/safe_additive/scan_textures.py`. Class, engravings and the Better Combat file exist already.
6. In `WeaponUpgrade.draw`, skip the moving parts beyond 24 blocks (all plain meshes with `orbit` lines gain from it).
7. Run the asset, grip, mesh-cap and ServerSafety tests, then look at it in a game: both hands, Better Combat swings, item frame, shader pack.

Display values used in the pictures (left hand mirrors them):

| | rotation | translation | scale |
|---|---|---|---|
| first person | 0, -90, 62 | 1.13, 3.2, 1.13 | 0.5 |
| third person, option A (today's, `in_hand.png`) | 0, -90, 55 | 0, 4, 0.5 | 0.85 |
| third person, option B (`in_hand_upright.png`) | 0, -76, -14 | 0, 4, 0.5 | 0.85 |

## Decision for the owner

**How should it be held?** Option A keeps the sword grip: the staff points forward and swings line up with Better Combat. Option B stands it
beside the holder and suits a caster far better, but Better Combat's staff swings were made for option A and have not been checked with B.
Recommended: B for the follower, A for players (that needs a small hook in the follower's hand layer, since both share one item model).

## How it was made

- Geometry and skins come from `build_staff.py`. It ran inside Blender 5.3 (the Python module, no window), which holds the scene
  (`staff.blend`) that the mesh file is exported from. The shapes are scripted, not sculpted by hand in Blender; Blockbench was not used.
- Pictures: `render_staff.py`, Blender Cycles set up to copy the game's item lighting, nearest-pixel textures, additive glow and hand
  placement. It adds no bloom. Real light levels, fog, hand sway and shader packs will look different.

## Known limits

- The fork is turned to face the viewer when held, so in an item frame it is seen edge-on.
- From the side the near tine covers a thin strip of the orb.
- The aura is additive: strong at night, fainter against a bright sky or snow.
- In option B the head stands close to the Adept's hat brim, and from some angles it covers part of his face.
