# Wiring (nothing here is done; no damage, range, cost, timing or text was changed)
Class HqIron, one picture: magic_kit_draft.png (8 tiles of 16 texels: forged, hammered, riveted, rust, leather, cast iron, mail, earth). No figures from files, no Blender models: every body is built, outlined and broken in code. `models.py` paints the picture.

**No picture seen** (the anime could not be reached from this chat; drawn from the wiki text and the research card): iron_bullet, immovable_guardian_deity, iron_god_of_war. The other pages are the mod's own. The guardian figure on the bell is left out on purpose (plain bands and knobs instead).

| page | what the server sends | what draws it |
|---|---|---|
| iron_strike | IRON_FX1, end MAGIC_CIRCLE_EXPLOSION | cast, head at .9 + 1.6 x t; the hit: the spike sticks, tips over, breaks |
| iron_bullet | IRON_FX1, end IRON_FX3 | cast, head at 1.75 + 1.8 x t; the hit peels the casing open, 2.5 blocks |
| iron_shrapnel | IRON_FX1 | cast; the fist bursts at 1.6 (damage at 0), splinters to the end of the cone |
| iron_sword_rain | IRON_FX2, 8 x IRON_FX1 (down), 8 x IRON_FX3 | eight swords hang in a ring and leave at 2, 5, 8 ... as the falling ones are sent; each lands at 5 and stands 44 ticks |
| iron_shackles | IRON_FX1, IRON_FX2 (30 to 90 ticks) | chains fly to the foe in 3 ticks, cuffs shut at 2.8 (root at 0) |
| iron_charge | IRON_FX1 from -> to | the ball rolls the way in 2.8 ticks to where the caster already stands and springs open round them |
| iron_fist | IRON_FX3 on the body, 400 ticks | two fists for 18 ticks, struck together at 9, then three knuckle plates round the hips. The drawing keeps the direction of the cast, that is why nothing stays at the hands |
| iron_wall | IRON_FX2, IRON_FX3 | 170 ticks, as long as the real blocks and a little thicker, so that they are hidden in it |
| immovable_guardian_deity | IRON_FX2 160 ticks, IRON_FX3 | bell on the ground at 4 (protection from 0), lifts at 16 to 26 so that everybody sees and is seen, tolls at 40, 60, 80 ... like the damage |
| rust_field | IRON_FX2 140 ticks, IRON_FX3 every 40 | girders rise and rot, broken from 106 on |
| iron_god_of_war | IRON_FX2 240 ticks, IRON_FX3 every 20 | seven blocks tall, stands over the mage, foot and mace come down at 20, 40, 60 ... like the damage |
| iron_anvil | IRON_FX2, IRON_FX1 (down), IRON_FX3 | lands at 20 like the damage; 70 ticks after it |
| iron_filings | IRON_FX3 | cast, 5 blocks |
| magnetic_pull | IRON_FX2 (sent as r / 2.5) | zone at its real radius |
| iron_curtain | IRON_FX2 | 160 ticks at the place of the cast. The caster's own eyes see only the lower half |
| ultimate_iron | IRON_FX2, IRON_FX3 | one drawing from the start of the wind-up, 240 ticks, turned to the look: forged 74 to 130, flung up 142, lands at 170, struck at 180 and 190 like the three pulses, breaks at 212. The anvil stands .86 r before the caster, never on them |

- Darkening: bell 4, god of war 8, anvil 0, for 8 ticks each; the ultimate at 170. None other.
- No memory per frame.
