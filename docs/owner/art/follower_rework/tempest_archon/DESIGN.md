# Tempest Archon (UR, mage): new look, proposal

Preview only, nothing here is in the mod. All pictures are offline renders, not pictures from the game.

**From the card:** dark skin, eyes of gold lightning, white hair torn sideways by the wind with braids in gold cuffs, gold hoops, royal-blue and white toga with gold cloud borders, a sun buckle with a storm-blue stone, two gold tassels, broad gold bracers, the one great blue mantle over their left shoulder, and the staff with the blue eye in gold claws. The three floating storm drums are in the card too (the first reading missed them).
**From ROSTER.md:** the broken crown of ruins. Marble pieces with gold points and the three drums share one ring that turns slowly above the head, so it stays one object. A long beard belongs to others: the card's short white beard is only painted along the jaw, nothing hangs.
**Changed on purpose:** the card's bare chest is covered by a fitted blue shirt under the toga.

**Colours:** white (lilac shadows), royal blue, gold; storm blue only in the eye of the staff, the buckle and the cracks of the marble.

| Part | Tool | Count |
|---|---|---|
| Skin 64 x 64 | script-made, `skin_kit.py`, base head "folgen", face repainted | |
| Eyes, hair, braids, earrings, crown and drums | script-made (fallback), `source/build_look.py` | 57 cubes |
| Toga, belt, tassels, skirt, train, mantle, arm gold | script-made (fallback), same file | 28 cubes |
| Staff "Eye of the First Storm" | modelled in the Blender 5.3 Python module by script, `weapon/make_staff.py` (`.blend` kept) | 1147 quads, 2.75 blocks long |

85 cubes in total (limit 85). `skin_check.py` with `--geo`: 0 FAIL. Nothing was made in Blockbench.

**Staff:** dark storm-wood with a gold thread winding up it, blue grip between two gold rings, a thorned neck, two gold storm arms that leave the ring open on one side, a blue eye with a white-hot middle, small forks of lightning. The cloud round the eye turns (orbit 3).

**Moving groups:** `source/groups.txt`: crown, mane in two lengths, back hair, braids, earrings, mantle in two lengths, front cloths, tassels, train. The line was tried with the mod's baker without changing it: it loads, 21 groups.

**Weak points**
- While the crown turns, a drum passes close behind the head of the staff; from the front the two overlap for a moment.
- The long locks of the mane are straight pieces with bends, not the soft curls of the card.
- From their right, the upright staff stands in front of a part of the hair.
- With an arm swung 45 degrees back the left forearm comes close to the mantle.
- The mane blows to one side like the Heavenpiercer's ponytail. Colour, crown and drums keep the two apart.
- Motion, sway angles and the hold in the game's own poses have not been seen in the game.
