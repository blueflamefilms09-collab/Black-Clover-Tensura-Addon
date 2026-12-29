# War-Doll Seraph (`war_doll`, SSSR, warrior): look and effects

**Preview only. Nothing here is in the mod; the owner decides.** Every picture is an offline render, not a picture from the game.

| Sheet (`renders/`) | Shows |
|---|---|
| `look_before_after.png` | today above, proposal below, same scale |
| `closeups.png` | face, ear receiver, reactor core, wing joints, halo, tails |
| `silhouette_check.png` | her and the Dawnbreaker Knight as black shapes |
| `weapon_before_after.png`, `hand_closeup.png` | the shipped halberd and the remake; the hold |
| `walk_check.png` | a stride at 20, 30 and 45 degrees |
| `fx_judgement_lance.png`, `fx_wing_dive.png`, `fx_annihilation_glaive.png` | three moments each, at dusk, in daylight and from behind |

**Three questions for the owner:** the length of the halberd (section 3), which halberd proposal to use (section 3), and the hit timing (section 6).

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

- **Six mechanical wings**, three to a side: upper arm, dark open joint with a gold pin, forearm, then long pointed blade feathers in stepped lengths, longest at the leading edge. The upper wing carries three feathers, the middle one three, the lower one two.
- **Halo:** eight loose curved blades, all swept the same way, with gaps between them and a thin gold inner edge. It is about a quarter smaller than in the first draft and clears the shoulders. It still covers part of the back of the head when seen from straight behind.
- **Hair:** cool silver-blue bob in 12 cubes: a crown of two plates that fall away from a parting left of the middle, three fringe locks of different length, side locks, three back parts, two flicked ends.
- **Only on her left:** the gold wing receiver, now outside the hair and rising over the crown, and the crack of light from under the eye to the jaw.
- **Face:** one thin lash row, clear white beside the iris, pale mouth, pink cheeks. The eyes sit one pixel higher than in the template, which makes room for the mouth, the cheeks and the crack.
- **Doll:** one dark row at elbow, waist and knee, and the rest is porcelain. White leads now; gold is trims, belt and centre line.
- **Core:** the blue core lies sunk behind a raised gold frame.
- **Two long tails** behind, each bent in the middle: porcelain cloth, navy lining with purple, gold hem.

**Against the Dawnbreaker Knight:** hers is an X of thin blades with an open ring of loose blades above the head. His is a level fan of broad feathers with a closed ring round the head.

| Number | Value | Limit |
|---|---|---|
| Cubes on the skin | 49 + 11 = 60 | 60 (SSSR) |
| Halberd | 1796 quads (shipped model 2492) | 2000 |
| Whole follower | 72 + 360 + 1796 = 2228 quads | |
| Skin colours | 39 | 25 to 60 |
| `skin_check.py`, skin and both pieces | 0 FAIL | 0 FAIL |
| Glow masks | 1.3 % (halo, receiver) and 1.4 % (core, star) of the painted pixels | 5 % |

### What happened to every part of the shipped version

| Shipped part | Now |
|---|---|
| Porcelain cuirass, gold centre line | kept, new cut |
| Gold side edges of the cuirass | shortened: kept at the collar corners only; the full edge made gold the main colour. Say so if you want it back |
| Blue collar stone | kept, grown into the blue core on the chest that the kit describes |
| Gold belt, navy under it | kept |
| Navy tabard in a gold frame with a gold mark | kept, to mid-thigh; gold hems above and below instead of a full frame, the mark is a gold star round a white core |
| Purple shades in the cloth at the back | kept, there and in the lining of the tails |
| Gold shoulder plates | kept, white with one gold trim |
| White upper arms | kept |
| Gold elbow ring, gold bracer with a white panel | kept in the skin's outer layer: gold ring, white bracer, gold wrist trim |
| Gold-framed white hip plates | kept as the skirt halves on the legs, white with a navy and a gold trim |
| Six gold and porcelain plates fanned on the back | became the six wings |
| Gold knees, white and gold shins and boots | kept, now in the skin's outer layer instead of cubes (the cubes went to hair and tails) |
| Silver hair, blue eyes, pink cheeks, slim arms | kept |

**Left out:** only the vanilla diamond sword. Her own halberd takes its place.

### Moving groups for the port (described only, no clip exists)

| Group | Turns about | Idle | Stride of 20 to 45 degrees |
|---|---|---|---|
| upper wings | 1.5 left and right, 20.5, 3.2 | 3 degrees up and down, 3 s | same |
| middle wings | 1.8, 18.8, 3.6 | 4 degrees, half a beat later | lift over the swinging arm |
| lower wings | 1.5, 15.6, 3.6 | 4 degrees, half a beat later | swing out and back, below the arm and beside the leg |
| two tails (upper and lower half) | 2.2, 14.5, 3.2 | 4 degrees, 2.4 s, the lower half later | back, a little more than the leg |
| tabard | 0, 11.6, -3.5 | none | forward, 1.3 times the leading leg |
| halo | its own middle, 0, 34.8, 6.9 | one turn in 40 s | same |

**These groups are needed.** With them `walk_check.py` finds **no cut** standing and at 20, 30 and 45 degrees, in both directions. It tests arms, legs, shoulder plates and skirt against wings, tails and tabard, and the halberd against body, legs, skirt, wings and tails; contact under 0.3 pixel is allowed. Without the groups the limbs do cut through. The angles for every stride are in `source/build_look.py`.

## 3. The halberd

Two full wings of broad overlapping feathers again, as shipped: warm ivory in front with the light lines and the pale shimmer, periwinkle blue behind with gold quills. The white and the blue layer stand apart, so the head has a little more body from the side. Everything else of the shipped model is there too: bell foot, porcelain shaft, gold balls, navy wrap with three gold rings, ribbon, gold socket with the blue stone, leaf point with a gold spine, floating halo with its stars. No particles and no flame cards were added.

**Hold:** gripped on the navy wrap, where the shipped one is held, and pointing the same way (101 degrees off a hanging arm). The hand encloses the wrap. The foot is short, so it touches neither skirt nor tail nor wing.

**Question 1, length.** The remake is **1.85 blocks** long. The shipped one measures **0.98 blocks** in the hold audit, so the remake is nearly twice as long in her hand. The first draft had 2.4. Is 1.85 right, or should it stay nearer to 0.98? It is one number in the item file. At 1.85 the point dips into the ground when she runs with a full 30 to 45 degree swing.

**Question 2, which one.** `../weapons/gear_lower_ranks` holds an earlier halberd proposal of the weapon job. It drops the ribbon and the blue fan and adds light cards. I suggest this one.

## 4. The three main effects

The family is **her own body coming apart and locking together again**: feathers, halo blades, gold rings, the blue core (`effects/seraph.py`).

| | Judgement Lance | Wing Dive | Annihilation Glaive |
|---|---|---|---|
| Why this one | strongest active of her Unique | movement | strongest attack of the Ultimate |
| Main shape | six feathers wound round the blue core, fired through a ring | six great wings that shut to an arrowhead | a row of cathedral windows |
| Gather | 0 to 12: the halo leaves her head and opens as a ring at her weapon side, clear of face and chest; six separate feathers lock round the core | 0 to 10: the wings snap open | 0 to 14: a great glaive builds up round the halberd in her hand |
| Act | 12 to 30: it flies 16 blocks, three gates open where it passes | 10 to 20: the wings fold to one V, four plates close to a pointed prow with the halberd inside, halo blades race behind her shoulders | 14 to 39: it falls; a white crescent runs down the lane and five windows rise behind it, each taller than the last |
| Break | 30 to 44: at the point of impact the core snaps, the feathers open round it, the head splinters | 20 to 34: wings brake and shed, prow splits in four | 39 to 58: glass flies, arches fall into their pieces, one after the other |
| Shows the hit | short gold feather marks 1.4 apart | feathers 1.5 apart | two unbroken gold edges 2 apart |
| Taken off her meanwhile | halo, ticks 2 to 30 | wings to tick 23, halo ticks 10 to 21 | halo, ticks 2 to 16 |
| Peak quads | **249** | **228** | **291** |
| Quads at the three pictures | 100 / 231 / 134 | 132 / 207 / 109 | 129 / 291 / 246 |
| Halos | 2 | 2 | 2 |

Each window: a thick gold arch of six pieces with jambs, a white frame set back in it, and glass in the middle of the wall that shows her six wings round the core. There were seven narrow windows in the first draft; there are five wider ones now, on the same 22 blocks.

Peak counted at every tick from 24 viewpoints. All fit the signature budget of 300. No particles beyond these solids. During the dive the prow hides her upper body from the front for about 8 ticks.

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
2. **Look.** Add the skin, `gacha_parts/` and `gacha_armour/` files and glow masks under new names. Old files stay, behind a client setting. The bones used are ones the loader reads; the id is already in `IDS` and `SLIM`. `GachaBodyPartsFilesTest` allows 24 cubes in a parts file, this one has 49: raise it to the SSSR budget.
3. **Java to write:** a glow pass, the moving groups of section 2 (bones of their own), levels of detail through `PlayerLod`.
4. **Weapon.** Add `war_doll` to `holdsOwnWeapon` and `SERAPH_WING_HALBERD` to `holdGachaWeapon`. Copy the three files of `weapon/`, keep the old model as a variant. Engravings and the Better Combat file exist already. Make a new inventory icon only if wanted. Check grip, size and first person in the game.
5. **Effects.** Append `face` with the unlit switch and `gem` to `OrderMesh`; append one shape at the end of `VfxShape`, ability in the seed; one layer, `vertexBudget` 1200 (300 quads). Hide the worn halo and wings in the ticks named in section 4, as the sheets show it, so nothing is seen twice.
6. **Timing, a decision for the owner.** `KitEngine` deals the damage in the tick it sends the effect. For the gather to warn a foe, hits must wait: 12 ticks for the lance, 10 for the dive, 19 for the glaive. That changes the fight. Without it the gather shrinks to 2 or 3 ticks.
7. **Length.** The engine sends LINE and DASH effects for 12 to 14 ticks; these run 44, 34 and 58. Wing Dive must follow her (`fxFollowing`). Turn by `inst.followYaw`.
8. **Also:** a setting for the old effects, quad-count test, file tests, self-test, an admin way to trigger each effect, a picture from the CI game client.

**Worst case (rule 11):** one packet per cast. Four of her casting at once: about 1,160 quads, 4,660 vertices a frame.

## 7. Checklist, honestly

- **Met:** outline (also beside the Dawnbreaker Knight), face, hair in cubes, one-sided parts, glow, white before gold, weapon held in the hand, no cuts in the stride, solids only, four or more layers and three speeds, readable in daylight, all budgets.
- **Open:** movement is only described, no clip exists. The wings span about 2.8 blocks and the halo reaches 2.6 blocks high, so both clip into walls and low ceilings. Tips of blades and feathers are pixel steps, as everything made of cubes is. The crack in the face is painted bright but has no glow mask, because the preview tool has none for the skin. In shade the gold still turns darker, but no longer brown in the paint.
- **Not seen in a game**, not tested in first person, with shaders, fog or several players.

## 8. What made it (rules 14 and 15)

- Skin, hair, wings, halo, armour, tails: **script-made (fallback)** with `skin_kit.py` (`source/build_look.py`). Not Blender, not Blockbench, no `.bbmodel`.
- Halberd: geometry scripted in **Blender's Python module**, skin painted by the weapon job's script (`source/make_halberd.py`). Not modelled by hand in the Blender window.
- Effects: Python shapes for the preview, to be rewritten as Java shapes.
- Rebuild from `source/`: `python3 -B build_look.py`, `<python with bpy> -B make_halberd.py`, `python3 -B look_sheet.py <out.png>` (same for `closeups.py`, `silhouette_sheet.py`, `walk_check.py`, `hand_sheet.py`, `weapon_sheet.py`), `python3 -B render_effect.py ../effects/<move>.py <out.png>`. `make_halberd.py` needs `../weapons/gear_lower_ranks/source`.

**New:** hair, wings, halo, tails, core, three effects. **Replaced if approved:** skin and armour piece (old ones stay behind a setting), halberd model, diamond sword, three stock effects. **Kept:** colours, slim arms, all armour parts in the table above, kit numbers.

## The hold, second round
The weapon stands upright in the fist: values in `source/look_after.json` (length, grip, tilt, twist, pose), the same angles in HOLD of `tools/followers/bake_fx.py`. The halberd is 14 units longer in the shaft than the shipped one and its navy wrap sits where her fist closes (`source/make_halberd.py`, Blender module).
