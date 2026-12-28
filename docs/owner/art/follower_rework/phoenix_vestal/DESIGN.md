# Phoenix Vestal (SSSR, healer): new look, preview only

Nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** red-brown hair pinned up in rolls and falling long behind, lotus diadem with a ruby, big gold flower and tassels on their right, flame mark between the brows, calm amber eyes, red gown with gold edges, very wide white sleeves with a gold phoenix feather sewn on, lotus with a ruby heart on the sash, a golden bowl in both hands with the phoenix of golden fire rising out of it.
**Changed from the card:** the two long feather plumes looked like antennae in blocks. In their place: two short gold hairpins with flowers, set close to the rolls of hair, and a red cord tied in a bow, which also goes round the long hair behind. The card shows no legs; gown, train and ribbons there are my own.

**Colours:** red silk, white silk, warm gold; ruby is the only bright spot. Hair red-brown, kept darker than the silk.

| Part | Count | Made with |
|---|---|---|
| Skin 64x64, slim arms, head "charlotte" of the six fixed heads | | script-made (`skin_kit.py`) |
| Hair, pins, cord | 39 cubes | script-made (fallback, not Blockbench) |
| Robe, sash, sleeves, ribbons | 36 cubes | script-made (fallback, not Blockbench) |
| Phoenix and bowl | 1288 quads (limit 1500) | modelled in Blender 5.3.1 by script (`weapon/make_phoenix.py`, `.blend` and `.glb` kept), colours painted by script |

Together 75 cubes (limit 75). Glow on 0.5 % of the pieces. `skin_check.py` with `--geo`: 0 FAIL. The baker reads look and groups (tried outside the repo): 1,799 quads with glow, 26 groups.

**Moves:** hair, locks, cord, tassels, sleeves, gown, train, ribbons (`source/groups.txt`); by itself: the ring of fire tongues that walks round the phoenix.

**Rebuild:** `weapon/make_phoenix.py` (Python with bpy), then `source/build_look.py`, then `source/sheets.py`.

**Weak points:**
- The phoenix beats its wings in the mod (`flap` in `tools/followers/bake_looks.py`: each wing is a group of its own, 13 degrees, 34 ticks). The still pictures here show them at rest.
- The bowl hangs on the right arm only. Both arms must move together, or the left hand leaves it. If an arm swings free, the wide sleeve turns with it like a board (see the 45 degree picture from behind).
- The handles are inside the fists, so in play the hands seem to hold the rim of the bowl.
- Seen from the front, the bowl and wings cover most of the breast of the robe.
- Not seen in the game yet.
