# Armour that looks like Hinata's

Pictures: `images/hinata_layers.png`, `examples/preview_charlotte_armour.png`. Files to study: `refs/hinata_armour/` (do not ship), `examples/charlotte_armour.geo.json` and `.png` (made here, free to use in the mod).

## 1. What Tensura does

Hinata starts in her coat, which is only skin. When her last phase begins, she puts on real items: chestplate, leggings and boots of the Holy Armaments, and a new sword. **No helmet**, so the face stays visible. The armour is a GeckoLib model drawn over the player model, 128 x 128.

Three layers make the depth: skin base, skin overlay, armour.

| Part | Boxes (w x h x d, +bigger) |
|---|---|
| Chest | 9x6x6 +.1 over 8x10x4 +.52 over 8x3x4 +.35, a gem 2x2x1, six flat wings 6 x 13 or 14 turned by 0 and 50 degrees |
| Each arm | shoulder: 5x2x5 twice (0 and +.15) and 5x4x5 +.3, two plates 1x6x7; sleeve 4x12x4 +.26; gauntlet 4x6x5 +.1 and 3x5x4 +.5 |
| Each leg | 4x11x4 +.3; skirt plank 5x10x6 turned 7.5; hip plates 2x5x7 turned 25 and 1x2x5 turned 20; small clasps |
| Boots | 5x7x5 +.1 |

## 2. Rules

1. **Double shells.** Two boxes of nearly the same size, the outer one with holes. This gives edges and depth for free.
2. **Big shoulders, narrow waist, something hanging** (skirt plates, cloth, belt ends). That is what is seen from far.
3. **One pixel = one unit.** Same pixel size as the skin.
4. **Turned plates.** Hips 20 to 25 degrees, skirt 5 to 10, shoulders 5 to 15. Nothing thinner than 1, except wings and cloth (0 thick).
5. **Metal:** 5 shades, one hard light line on the upper edge, one dark line under it, a warm bounce at the bottom. Trim in the second colour. A gem or emblem is the only saturated spot.
6. **No box through another** when arms and legs swing to 45 degrees. Leave a gap of 0.1 so faces do not flicker.
7. 30 to 60 boxes for a set. More is not seen.
8. Keep the face free.

## 3. Build

- **GeckoLib** (as Hinata and most of your mod): `GeoArmorRenderer`. Bones in your mod: `bipedHead/armorHead`, `bipedBody/armorBody`, `bipedRightArm/armorRightArm` and so on up to `armorLeftBoot`. The class `Armour` in `tools/skin_kit.py` writes exactly this with `save()`, and the NPC version (`x_` bones) with `save(stem, kit=True)`.
- **Vanilla layer** for simple guards: `textures/models/armor/<name>_layer_1.png` and `_layer_2.png`, 64 x 32. Cheap, good for crowds.
- Use **real items** in the NPC's armour slots. Then the player can win them, they break, and they protect.
- Keep the `.bbmodel` next to the result if you use Blockbench.

```python
from skin_kit import Armour              # see charlotte() in examples/make_examples.py for a whole set
a = Armour({"m": "#b9c4d6", "g": "#d9a93c", "b": "#2c5fa8"})
```

`python tools/skin_check.py npc.png --geo armour.geo.json armour.png` also checks the pixel size of the armour.

## 4. When it is put on

Like Hinata: story coat first, full armour at the last phase. Sequence for a boss: stagger or short talk, 20 ticks of light from the feet up, boots, legs, chest appear 5 ticks apart with a metal sound, then `enrage()`. The armour values count from the moment it is visible.

Humanoid bosses: Dante (dark coat with gold, heavy shoulders), Vanica (tight dress, blood-red armour from phase 2), Zenon (bone plates that grow), Lucius (white and gold robe, wings), Kakashi (flak jacket, arm guards; keep the mask and the headband as 3D parts). These are suggestions: check them against pictures the owner gives you.
