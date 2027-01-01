---
name: weapon-look
description: The owner's look standard for new or reworked weapons, relics, armours and outfits. Read before drawing any of them.
---
Owner, 2026-12-24. Lives in the repo for Claude; nothing here or in `tools/` is packed into the mod jar.

## Weapons and weapon relics
Standard: the remade Void Origin katana, or better. Build with `tools/weaponkit/` (`python -B samples.py <out>`; needs bpy, numpy, pillow, numba).
- One recipe per item, so no two look alike. Edge side right for the type (mesh -x), hilt matching the blade.
- Same length, same `place` line, same grip point as the old mesh. Pixel texture, temper line, glow, aura, a few sparks. At most 1500 quads.
- Keep what gave the old item its identity; if a part is left out, say so and ask.
- Previews first, the owner's yes, then the mod. Old models stay (rule 2). Non-weapon relics (charms, lanterns) come after the weapons.

## Armours and outfits
Standard: the avatar creator's outfits, or better. Recent armours that fall short get upgraded, shown before/after first (rule 19). Keep any armour the owner said looked good.
