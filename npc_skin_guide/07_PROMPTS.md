# Prompts to copy

Put your own words where the <brackets> are. One job per session works best.

## One NPC

```
Read 00_START_HERE.md, 01_SKINS.md, 02_ARMOUR.md and 03_COMBAT_AI.md. Look at images/before_after.png and images/faces.png.

Make the NPC <name> from <anime> for my mod.
- Look: <hair, clothes, colours, weapon>. Head template: <hinata / shizu / folgen / asta / noelle / charlotte>.
- Hair colour <name, #hex or hue,sat,bright>, eye colour <...>.
- Armour: <none / light / full, when does it put it on>.
- Fights like: <sword, magic, support>. Strength: <GRUNT / KNIGHT / CAPTAIN / BOSS / LEGEND>.

1. Write the look in 5 lines: materials, three main colours, one asymmetry, what is on the overlay, what is 3D.
2. Paint with tools/skin_kit.py. Copy the closest example and change it.
3. Run skin_check.py. Fix every FAIL. Render from the front, the side and the back and LOOK at it. Compare with Hinata. Improve at least twice.
4. Show me the picture. Only after my yes: put it into the mod with the Souls brain, the draw and stow animation (no crouching), spawn rules, drops and English text.
5. Build, run the tests, tell me what you could not test.
```

## Repaint many NPCs

```
Read 00_START_HERE.md and 01_SKINS.md. Run tools/skin_check.py over all skins in my mod that have a player shape, and give me a list: FAIL first, the most important characters first.
Repaint them in groups of 6. Show me one picture per group, before and after. Change nothing in the mod before I say yes. Keep the old pictures behind a setting.
```

## One humanoid boss

```
Read 00_START_HERE.md, 01_SKINS.md, 02_ARMOUR.md and 03_COMBAT_AI.md.
Remake the look and the fighting of <Dante / Vanica / Zenon / Lucius / Kakashi / ...>.
Keep every phase, move, drop and rule he has. New: skin and armour for each form, weapon draw animation, and SoulsBossMind for choosing moves (data row in boss_tags.json).
Show me the picture of every form first. Then build. Test that he learns: early rolls, shield, drinking, side steps.
```

## Armour only

```
Read 02_ARMOUR.md. Make the armour set <name> for <character>: <colours, style>. Depth like Hinata's Holy Armaments, but a new design. 30 to 60 boxes, one pixel size with the skin. Use the Armour class in tools/skin_kit.py. Show it on the NPC from four sides and with arms and legs swung.
```

## Saiyan hair only

```
Read 00_START_HERE.md and 04_SAIYAN_HAIR.md. Build SaiyanSpikes and HairFlow into my mod for players and the Goku boss, with the two settings. The shape is approved: do not redesign it. Show me every form from the front, the side and the back, in the game if you can.
```

The long prompts are in their guides: Saiyan system in `05_SAIYAN_SYSTEM.md` section 7, menus in `06_POPUP_MENUS.md` section 8.
