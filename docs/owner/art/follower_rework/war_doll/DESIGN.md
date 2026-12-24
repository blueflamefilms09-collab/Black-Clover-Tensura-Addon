# War-Doll Seraph (`war_doll`, SSSR, warrior): look and effects

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet (`renders/`) | Shows |
|---|---|
| `look_before_after.png` | today above, proposal below, same scale |
| `weapon_before_after.png`, `hand_closeup.png` | the shipped halberd and the remake; the hold |
| `walk_check.png` | arms and legs at 45 degrees |
| `fx_judgement_lance.png`, `fx_wing_dive.png`, `fx_annihilation_glaive.png` | three moments each, at dusk, in daylight and from behind |

## 1. Today, against the standard

| Point | Today | Verdict |
|---|---|---|
| Outline | a box head and square armour; the card's six wings and halo are missing | fails |
| Hair | flat hat layer | fails |
| Colours | silver, porcelain, gold, navy, one blue stone | good, kept; gold was the largest colour |
| Weapon | she holds a vanilla **diamond sword**. Her Seraph Wing Halberd is in the mod, but `holdGachaWeapon` never gives it to her | fails |
| Moving parts, glow | none | fails |

**Fault in the mod, already reported for Gale Lancer and checked again here:** `GachaBodyParts.build` turns cubes the wrong way round the x and z axes. Her hip plates should flare out; in the mod they fold inwards. The "today" pictures are drawn the way the loader does it.

## 2. The new look

- **Six jointed wings**, three to a side: gold strut, ball joint, three porcelain feathers with a gold leading edge.
- **Halo:** a whole ring of eight curved blades behind her head. The kit calls it her blades, and several moves take it apart.
- **Hair:** short silver bob in 8 cubes: crown, two fringe halves, side locks, back.
- **Only on her left:** the wing-shaped gold ear receiver and the thin crack of light under the eye.
- **Doll:** dark open joints at waist and elbow with gold balls in them, porcelain limbs.
- **Two long tails** behind: porcelain cloth, navy lining, gold hem.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 47 + 13 = 60 | 60 (SSSR) |
| Halberd | 1249 quads (shipped model 2492) | 2000 |
| Whole follower | 72 + 360 + 1249 = 1681 quads | |
| Skin colours | 35 | 25 to 60 |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow masks | 1.9 % (halo, receiver) and 0.7 % (core) of the painted pixels | 5 % |

### What happened to every part of the shipped version

| Shipped part | Now |
|---|---|
| Porcelain cuirass, gold centre line and side edges | kept, new cut |
| Blue collar stone | kept, grown into the blue core on the chest that the kit describes |
| Gold belt, navy under it | kept |
| Navy tabard in a gold frame with a gold mark | kept, 3D, the mark is now a small gold plate |
| Gold shoulder plates | kept; gold rim, white panel |
| Gold elbow ring, gold bracer with a white panel | kept, now drawn in the skin's outer layer instead of cubes |
| Gold-framed white hip plates | kept as the sides of the skirt halves; they flare out as was meant |
| Six gold and porcelain plates fanned on the back | became the six wings |
| Gold knees, white and gold shins and boots | kept; the shin plate and boot are one piece now |
| Silver hair, blue eyes, slim arms | kept |

**Left out or changed, for the owner to decide:**
- Pink cheeks: gone. The card shows a pale doll's face. Two pixels bring them back.
- White upper arms: the part round the elbow is now a dark open joint.
- Purple shades in the navy cloth at the back: now plain navy.
- The diamond sword gives way to her own halberd.

### Moving groups for the port (described only, no clip exists)

| Group | Turns about | Idle | Running |
|---|---|---|---|
| upper wings | 1.5 left and right, 21.5, 2.9 | 3 degrees up and down, 3 s | same |
| middle and lower wings | 1.8, 19.2, 3.6 and 1.5, 17, 3.4 | 4 degrees, half a beat later than the upper pair | fold back 24 and 42 degrees |
| two tails | 2.4, 14.5, 2.4 | 4 degrees, 2.4 s | 46 degrees back |
| halo | its own middle, 0, 32.5, 8.6 | one turn in 40 s | same |

**The folding is needed.** Counted with `walk_check.py`: with the wings unfolded, limbs swinging back 20 to 45 degrees cut into 3 to 5 cubes. Folded, it is 1 cube at 20 and 30 degrees and none at 45. A leg kicked forward passes through the tabard, as it does today.

## 3. The halberd

Every part of the shipped model is there, slimmer: bell foot, porcelain shaft, gold balls, navy wrap with three gold rings and ribbon, gold socket with the blue stone, leaf point with a gold spine, white fan with light lines, blue fan behind it, floating halo with its stars. The feathers are pointed now, like her wings. No particles and no flame cards were added. The only thing not carried over is the pale shimmer painted across the white fan; its light lines stay.

**Hold:** gripped on the navy wrap, as today, with the same direction as the item's display values (101 degrees off a hanging arm). The hand encloses the wrap. It is 2.4 blocks long, my choice for a halberd. The shipped model measures 0.98 blocks in the hold audit, so it is clearly longer in the hand.

`../weapons/gear_lower_ranks` holds an earlier halberd proposal of the weapon job. It drops the ribbon and the blue fan and adds light cards. **The owner should pick one of the two; I suggest this one.**

## 4. The three main effects

The family is **her own body coming apart and locking together again**: feathers, halo blades, gold rings, the blue core (`effects/seraph.py`).

| | Judgement Lance | Wing Dive | Annihilation Glaive |
|---|---|---|---|
| Why this one | strongest active of her Unique | movement | strongest attack of the Ultimate |
| Main shape | a lance of six wing feathers fired through a ring | six great wings that shut to an arrowhead | a wall of cathedral windows |
| Gather | 0 to 12: the halo opens as a gun ring, the feathers lock | 0 to 10: the wings snap open | 0 to 14: a great glaive builds up round the halberd in her hand |
| Act | 12 to 30: it flies 16 blocks, three gates open where it passes | 10 to 20: wings shut, white prow, halo blades drill round her; feathers stay standing on both edges of the way | 14 to 39: it falls; a white crescent runs down the lane and seven windows rise behind it |
| Break | 30 to 44: the head cracks into eight pieces, the feathers fall apart | 20 to 34: wings brake and shed, prow splits in four | 39 to 58: glass flies, frames sink, one after the other |
| Shows the hit | rails 1.4 wide | feathers 1.5 apart | gold sills 2 wide |
| Peak quads | **276** | **257** | **254** |
| Quads at the three pictures | 132 / 246 / 105 | 145 / 231 / 184 | 145 / 195 / 253 |
| Halos | 2 | 2 | 2 |

Peak counted at every tick from 12 viewpoints. All fit the signature budget of 300. No particles beyond these solids.

## 5. Every other move

Not built or rendered. Quads are targets. No move repeats another one's main shape.

| Move | Effect family and main shape | Quads |
|---|---|---|
| Halo Blade Orbit (nova, 4) | the eight halo blades leave her head, circle once at waist height, fly out to the 4 block edge and come back | 130 |
| Glaive Sweep (cone, 6) | one thick porcelain crescent with a gold back follows the halberd; five feathers fall out of its end | 110 |
| Halo Ring Throw (volley, 4 foes) | one solid gold ring per foe; on the hit it tightens round the waist in three clamps and stays for the slowness | 35 per foe |
| Cathedral Light (burst, 5) | one round rose window lies open above the spot, twelve panes tilt like shutters, twelve slanted light bars come down on the real edge | 220 |
| Six-Wing Tempest (nova, 6.5) | two storeys of loose feathers whirl against each other and are flung out; no wings drawn, so it does not look like Wing Dive | 200 |
| Halo Convergence (Ultimate, nova, 9) | three rings of blades fall inwards from 9 blocks, lock over her as one gyroscope and burst | 290 |
| Resurrection Core (Ultimate, heal, 8) | the blue core as a large crystal in a gold cage above her; six ribs open, one small crystal goes to each ally | 180 |
| Wing Lattice (passive) | her own wings spread; one thin gold line along each pair, only while falling | 24 |
| Cracked-Light Ward (passive) | six porcelain plates float at her back and close when the ward re-forms | 36 |
| Halo Sensors (passive) | the halo turns faster; foes keep the vanilla outline | 0 extra |
| Core Reactor (passive) | the core's glow beats slowly | 0 extra |
| Gilded Joints (passive) | gold balls flash for 4 ticks on a hit | 0 extra |
| Porcelain Shell, Sanctified Chassis, Perfect Calibration (passives) | glow mask only: crack, hem, halo | 0 extra |

## 6. Port, after the owner's yes

1. **Loader first.** Correct the x and z turn in `GachaBodyParts.build`, for new files only (for example a marker in the geo file). Without it wings, halo and tails point the wrong way. Changing it for all followers needs its own before and after.
2. **Look.** Add the skin, `gacha_parts/` and `gacha_armour/` files and glow masks under new names. Old files stay, behind a client setting. The bones used are ones the loader reads; the id is already in `IDS` and `SLIM`. `GachaBodyPartsFilesTest` allows 24 cubes in a parts file, this one has 47: raise it to the SSSR budget.
3. **Java to write:** a glow pass, the moving groups of section 2 (bones of their own), levels of detail through `PlayerLod`.
4. **Weapon.** Add `war_doll` to `holdsOwnWeapon` and `SERAPH_WING_HALBERD` to `holdGachaWeapon`. Copy the three files of `weapon/`, keep the old model as a variant. Engravings and the Better Combat file exist already. Make a new inventory icon only if wanted. Check grip, size and first person in the game.
5. **Effects.** Append `face` with the unlit switch and `gem` to `OrderMesh`; append one shape at the end of `VfxShape`, ability in the seed; one layer, `vertexBudget` 1200. While Judgement Lance runs, hide the worn halo; while Wing Dive runs, hide the worn wings, so nothing is seen twice.
6. **Timing, a decision for the owner.** `KitEngine` deals the damage in the tick it sends the effect. For the gather to warn a foe, hits must wait: 12 ticks for the lance, 10 for the dive, 19 for the glaive. That changes the fight. Without it the gather shrinks to 2 or 3 ticks.
7. **Length.** The engine sends LINE and DASH effects for 12 to 14 ticks; these run 44, 34 and 58. Wing Dive must follow her (`fxFollowing`). Turn by `inst.followYaw`.
8. **Also:** a setting for the old effects, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

**Worst case (rule 11):** one packet per cast. Four of her casting at once: about 1,100 quads, 4,400 vertices a frame.

## 7. Checklist, honestly

- **Met:** outline, face, hair in cubes, one-sided parts, glow, weapon held in the hand, solids only, four or more layers and three speeds, readable in daylight, all budgets.
- **Open:** gold is still a little above a 10 % accent, because the shipped armour is so gold. Movement is only described. The wings span 2.4 blocks and the halo reaches 2.8 blocks high, so both clip into walls and low ceilings.
- **Not seen in a game**, not tested in first person, with shaders, fog or several players.

## 8. What made it (rules 14 and 15)

- Skin, hair, wings, halo, armour: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Halberd: geometry scripted in **Blender's Python module**, skin painted by the weapon job's script (`source/make_halberd.py`). Not modelled by hand in the Blender window.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild from `source/`: `python3 -B build_look.py`, `<python with bpy> -B make_halberd.py`, `python3 -B look_sheet.py <out.png>`, `python3 -B render_effect.py ../effects/<move>.py <out.png>`. `make_halberd.py` needs `../weapons/gear_lower_ranks/source`.

**New:** hair, wings, halo, tails, core, three effects. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), halberd model, diamond sword, three stock effects. **Kept:** colours, slim arms, all armour parts in the table above, kit numbers.
