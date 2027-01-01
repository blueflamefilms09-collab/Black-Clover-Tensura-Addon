# The standard for the follower rework: looks and ability effects

Status: **preview stage.** Nothing here is in the mod. A look or an effect goes in only after the owner has seen its sheet and said yes (rules 12, 18, 25).
`tool_test.png` is a test of the renderer. It shows the **current** Ember Archmage from the mod and a throwaway effect. It is not a design proposal and not a picture from the game.

## 1. Where the followers stand today (read from the code, 2026-12-24)

| | Today | The bar |
|---|---|---|
| Skin | 15 named followers have their own skin; 14 pass `skin_check.py`, `clockwork` fails (empty hat layer). The Wavecaller Adept has its own cube model and is not counted here. Followers without one share a skin per rarity and role. The five I checked (`moonblade_dancer`, `sr_0`, `ssr_0`, `ur_0`, `sur_0`) all fail with 311 to 437 colours | Every follower its own skin, 25 to 60 colours, 0 FAIL |
| 3D on top | 16 to 30 armour cubes, plus 4 to 19 body-part cubes on five followers. Hair is mostly the flat hat layer | Miren: 70 cubes in 36 bones. Avatars: hair up to 119 cubes, outfits 3 to 26, hats 3 to 17 |
| Motion | Tails sway. Capes, skirts, hair and floating pieces are stiff | Miren's hair, cape and cards move in every clip. Avatar capes sway, pieces circle, wings beat |
| Light | No glow mask on skin or armour, only on weapons | Miren has a glow mask |
| Rarity sign | One flat textured halo quad on the ground | Solid, or left out |
| Abilities | The kit rows say it themselves: "every shape is a stock VfxShape recoloured to the card" (`KitRowsUr`, `KitRowsSur`) | One effect per ability, built for that follower |

The last row is the "copy paste" the owner sees. A new colour on a stock shape never counts as a new effect.

## 2. How the good looks are built

**One law for all of them: one skin pixel = one model unit = one texel.** Hair, armour, cape, props. No blur, no noise, no upscaling.

| Work | Made with | Files | Drawn by |
|---|---|---|---|
| **Guide skins** (Asta, Noelle, Charlotte) | Python: `npc_skin_guide/tools/skin_kit.py`, class `Skin`: text rows of material letters, a 5-step hue-shifted ramp per material, fixed shading rules, one of six fixed heads | 64 x 64 PNG, base + overlay | vanilla player model |
| **Guide armour and hair** | `skin_kit.Armour`: `box(bone, origin, size, art, inflate, rot, pivot)`. Double shells, turned plates | Bedrock `.geo.json` 1.12.0 + 128 x 128 PNG, box UV | GeckoLib, `GachaBodyParts`, or the player-model kit |
| **Avatar creator** | `docs/previews/avatar_looks/bodies/make_bodies*.py`, `styles/make_*.py` (same kit), then `styles/bake_styles.py` | `textures/entity/avatar/{race, cut_*, wear_*}.png`, `geo/entity/pmx_avatar_{cut,wear,hat}_*.geo.json`. Colours a player may choose are stored as key pixels `(material * 8 + step, 0, 255)` | `AvatarLooks.paint` puts the colours in, `AvatarWardrobe` lays body + hair + outfit together once per look and keeps it (256 textures at most), `AvatarCloneRenderer` draws it, bones named `sway_*` move, `AvatarWings` folds and beats (202 quads) |
| **Miren** | The summoner pack's script. Not Blender, not Blockbench (`docs/owner/handoff/miren.md`) | `geo/entity/summon_miren_new.geo.json` (70 cubes, 36 bones), 256 x 256 texture, `_glowmask.png`, 4 clips: idle, walk, attack, ability | GeckoLib `GeoEntityRenderer` + `AutoGlowingGeoLayer`, not drawn past 64 blocks |
| **Approved follower weapons** | Real Blender: `tools/blender/gacha_*.py` to `.glb`, then `gacha_weapons_export.py` | `weapon_meshes/<id>.txt` + `textures/entity/weapon/<id>.png` and `_glow.png` | `WeaponRenderer`: skin layer, additive glow layer, turning `orbit` groups |

Why Miren and the avatars look good, in the order it matters:
1. **Outline.** Hat, hair to the knees, split cape, skirt. You know her as a black shape.
2. **Three depths:** skin, overlay, cubes. Hair is strands of cubes at different angles, not a shell.
3. **Two colours and one accent.** Purple, white, and pink only on hem, cuffs and cards.
4. **A clear face:** 2-wide eyes, dark lash, white, iris.
5. **Something of their own floats or hangs,** and it is a real little object: cards, flames, skulls, bees.
6. **It moves** when they stand still.

## 3. How the good effects are built

**New Order (the main model).** Java only, no model files. `vfx/client/OrderMesh` is one reusable list of quads with these shapes: `ball`, `ribbon`, `ring`, `disc`, `dome`, `puddle`, `box`, `cube`, `bar`. `FlagSword` is 29 boxes: white core, red edges, raised ridge, layered diamonds for the point, three feathers per wing. `NewOrderLayer` places them and moves them.
- Every face gets a fixed sun shade (`0.46 + 0.54 * light`), so a box reads as a solid. Nothing is lit by the world.
- Closed shapes drop the faces that look away. All faces are sorted far to near, because the effect buffer writes no depth. So shapes that cut deeply through each other can show the wrong one on top.
- It opens and closes over 8 ticks. Rules can ride on the body (`followEntity`).
- Limit 400 quads per effect. A shape past the limit is silently left out.

**Time Magic (read only, rule 3).** To be exact: this is **not** solid geometry. `TimeMagicLayer` draws painted pictures on camera-facing quads, planes and bent bands. It is good because of three things to copy, not its cards: **layers** (sphere, glow, numeral band, sparkles), **every layer moving at its own speed** (precession, scroll, twinkle, hands that run back), and **a clear opening, hold and close** (`easeOutBack` over 6 ticks, 8 ticks fade).

**The rule for followers:** solids from New Order, layering and rhythm from Time Magic.

**Bloom.** The mod has no screen bloom. `VfxBloom.glow` is two additive soft halos round a bright point (1.6 x and 3.2 x its size). `VfxVertexBuffer.beam` with the glow picture does the same along a line. The tool draws exactly these, so the owner does not say yes to a glow the game cannot show. These halos are the only flat quads allowed, and only round a solid that is already there.

## 4. Checklist: a follower's look

All must be yes before the sheet goes to the owner.

- [ ] Known by the outline alone, and different from every other follower. Hat or hair, shoulders, something hanging.
- [ ] `skin_check.py` with `--geo` for each piece: 0 FAIL. 25 to 60 colours, 5-step ramps, hue shift.
- [ ] Face from one of the six fixed heads, not covered. Masked ones: a readable visor or eyes.
- [ ] Hair has cubes: fringe, side locks, back, at 3 or more different angles. No bare box head.
- [ ] Armour as double shells, turned plates, a gap of 0.1 between shells. Nothing cuts through at 45 degree arm and leg swings.
- [ ] One thing only on one side. One prop of their own, as a real object.
- [ ] About 60 / 30 / 10 main, second, accent. The gem or emblem is the only saturated spot.
- [ ] A glow mask for what gives light, on less than about 5 % of the surface.
- [ ] At least two moving groups while idle (hair, cape, tail, floating prop). List them with angle and speed.
- [ ] The weapon has the follower's materials and colours, and the hand really holds it.
- [ ] Rarity is seen in shape and material (more layers, a floating part, light), not in a colour change of a lower rank.
- [ ] Original design. No copied art. `refs/` stays out of the repo.
- [ ] Put next to `docs/owner/miren_preview.png` and `docs/previews/avatar_looks/styles/sheet_sorcerers.png`: it matches them. If not, do not show it.
- [ ] Before and after shown together, groups of 6 at most.

## 5. Checklist: an ability effect

- [ ] It belongs to this follower: their material, their prop, their weapon. Without the name you could say whose it is.
- [ ] Made of solids with thickness. Seen from the side, from above and from behind it is still a thing. No picture lying on the ground, no crossed cards, no magic circle as a picture.
- [ ] At least 4 layers: bright heart, solid body, a frame or ring that moves the other way, small debris.
- [ ] At least 3 speeds or directions. Nothing turns as one block.
- [ ] Three clear moments: gather (at least 8 ticks, so a foe can react), act, break apart. It breaks into pieces; it does not only fade.
- [ ] It shows what it does: the hit area, the direction, who is helped.
- [ ] 3 to 5 steps of the follower's ramp and one near-white. The near-white and the hot edges are unlit (`lit=False`).
- [ ] Halos only round solids, 4 at most. Still readable in **daylight**, where halos nearly vanish.
- [ ] It does not hide the player or the foe for more than a few ticks. No flashing faster than 3 times a second.
- [ ] Within the budget below. The footer of the sheet prints the peak.
- [ ] No two abilities of one follower share the same main shape.

## 6. Budgets (rule 11)

**Limits the code already has:** effect buffer 400 vertices (100 quads) per effect unless a layer raises it; `OrderMesh` 400 quads; New Order draws 12 full effects a frame and one ring for the rest and beyond 48 blocks; all effects together 40,000 / 14,000 / 6,000 vertices a frame on high / medium / low; 64 / 40 / 24 effects at once. Followers: 4 per player, 60 per server. A follower casts at most once in 40 ticks, with 8 hits and 5 effect packets at most. A weapon mesh: 3000 quads (the jar build cuts the smallest quads of a bigger one).

**Budgets for this rework (my proposal, to be confirmed with the owner's yes to the first group):**

| What | Limit |
|---|---|
| Cubes on top of the skin (hair + parts + armour + prop) | SR, SSR 45; SSSR 60; UR, SUR 80 (= 480 quads) |
| Weapon mesh | 2000 quads for everything in the hands (today's follower weapons have 192 to 1674, a Moonblade pair 2376) |
| Textures of one follower | skin 64 x 64, pieces 128 x 128 (256 x 256 only for one GeckoLib model), one glow mask |
| Normal ability | 160 quads at its peak, 1 packet |
| Signature ability | 300 quads at its peak, 2 packets. 400 is the wall, not the goal |
| Full follower effects in one frame | 12, nearest first; the rest and all beyond 48 blocks draw one ring |

Worst case at these limits: 12 x 300 quads = 14,400 vertices a frame for effects. That fits "high" and is just over "medium", where the manager already drops the farthest. One UR follower: 72 skin + 480 + 2000 = about 2,550 quads; a full party of 4 about 10,000.

**Open problem for the port:** the follower renderer has no levels of detail today. 60 followers in one place would be about 150,000 quads, most of it weapons. So the port must use `PlayerLod`: beyond 24 blocks no overlay and no hair or prop cubes, beyond 64 blocks no glow; and the weapon's own level-of-detail copies must be confirmed to work in a follower's hand.

## 7. The preview tool

`_tool/preview.py` (Python, pillow, numpy; about 10 seconds for a full test). It reads the mod's files and writes only the picture you name.

```
python3 -B docs/owner/art/follower_rework/_tool/preview.py look   <follower.json> <out.png>
python3 -B docs/owner/art/follower_rework/_tool/preview.py effect <effect.py> <out.png> [follower.json]
python3 -B docs/owner/art/follower_rework/_tool/preview.py test   <out.png>
```

- **look:** front, three-quarter, right side, back. Skin base and overlay, any number of geo pieces, glow masks, weapons as geo or as the mod's mesh, a pose per limb.
- **effect:** three moments you choose, each at dusk and in daylight, with the follower in it. It checks every tick from four sides and stops with an error over 400 quads.
- **test:** both sheets from `_tool/examples/` and a self-check. Copy the two example files to start.
- It warns when a piece uses something the follower loader cannot read (section 8).

What it copies from the game: Minecraft's axes, the two entity lights, cut-out pixels, `OrderMesh`'s shade, culling and drawing order, `VfxBloom`'s halos with the mod's own glow picture. Checked against Miren: the result matches `docs/owner/miren_preview.png`.

What it does **not** show: shadows, fog, world light on the body, animation clips, first person, how the hand really holds a weapon (position and angle are set by hand in the json; the game uses the item's display values and grip table), enchantment glint, shader packs. **A sheet is never proof of how it looks in the game.**

## 8. How an approved preview gets into the mod

**Look, simple route** (vanilla player model, `GachaBodyParts`): fits when only the tail sways, as today.
1. Skin to `textures/entity/gacha/<id>.png`; id into `GachaNpcLook.IDS`, and `SLIM` for slim arms.
2. Hair and parts to `gacha_parts/<id>.geo.json` + `<id>_parts.png`; armour to `gacha_armour/<id>.geo.json` + `<id>_armour.png`.
3. The loader reads **only** the bones `x_head`, `x_body` and `armorHead`, `armorBody`, `armorRightArm`, `armorLeftArm`, `armorRightLeg`, `armorLeftLeg`, `armorRightBoot`, `armorLeftBoot`; only box UV; only rotation on cubes. `x_arm_r` and other names are left out without a word, and per-face UV loses the whole piece. The tool warns about all three.
4. To be added in Java: a glow pass, sway for more bones than the tail, levels of detail.

**Look, full route** (GeckoLib, like Miren): for UR and SUR with several moving groups. One geo with the body in it, glow mask, clips idle, walk, attack, ability. Then the skin's overlay must be cubes in the geo, and the held weapon and worn armour need their own layers.

**Weapon:** Blender to `.glb`, then `tools/blender/gacha_weapons_export.py`; after it the grip table, engravings (rule 6) and Better Combat file (rule 13).

**Effect:** the tool's `Fx` has the names and arguments of `OrderMesh`, so an effect file is rewritten line by line.
1. Append the shapes marked `(*)` in the tool to `OrderMesh`: `gem`, `face`, and the unlit switch. They do not exist there yet. Halos go through `VfxBloom.glow` and `buf.beam`.
2. One new shape appended at the end of `VfxShape` (never in the middle: ids are positions). As in New Order, one shape can carry all follower effects, with the ability in the seed.
3. One layer class, registered in `VfxManager`, with `vertexBudget` and `hardVertexCap` set to the true peak. The frame limit counts the **declared** number, so do not declare 1600 for a small effect.
4. The kit row's `.shape("...")` names the new shape. In the tool the follower looks along +z at 0,0,0; in the layer turn by `inst.followYaw`.
5. No new vectors per quad per frame where it can be avoided; one shared mesh, as `NewOrderLayer` does.

**Every port also needs:** a client setting that brings the old look or effect back, old files kept (rules 2, 25), tests (`GachaNpcSkinFilesTest`, `GachaBodyPartsFilesTest`, a quad-count test like `NewOrderLayerTest`), a self-test, an admin way to trigger each effect (rules 21, 23), and a picture from the CI game client. Only that last picture may be called in-game.

## 9. Which tool made it: say it every time (rules 14, 15)

| Label in the hand-over | When |
|---|---|
| Made in Blender | Modelled in Blender or the `bpy` module, `.glb` or `.blend` kept |
| Made in Blockbench | Made in the app, `.bbmodel` kept |
| Script-made (fallback) | `skin_kit.py`, or any script that writes a geo json. This is the case for the guide's armour, the avatars' pieces and Miren |
| Java shapes | Effects through `OrderMesh` |

**Tools in this session (tested 2026-12-24):**
- **Blender: usable, without a window.** `python3 -m venv v && v/bin/pip install bpy pillow` gives Blender 5.3.1 as a module. A Cycles render on the processor works. The mod's own pipeline also works: `tools/blender/legendary.py --only sword --trial <folder>` modelled, baked and exported a sword in 92 seconds. **EEVEE does not work** (no `libEGL`, no graphics card), so scripts that need it, such as `tools/neworder/fx3d.py`, cannot run here. The module goes into a temporary folder and must be installed again each session.
- **Blockbench: not installed.** I did not try to install it. Until it runs, geo pieces made by script are labelled "script-made (fallback)".
- `preview.py` itself is a script and not Blender. Nothing in `tool_test.png` was newly modelled: the staff in it is the mod's existing Blender-made weapon, the skin and armour are existing script-made files.
