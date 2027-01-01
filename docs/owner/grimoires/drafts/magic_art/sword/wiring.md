# Sword Magic: wiring

Files: `SwordSpells.java`, `rows.txt`, `assets/anime_multiverse/paint_figures/sword_*.txt` (8 Blender models, `models.py`), `tex/magic_kit_draft.png`. Colours are fixed in the class.

## Needs code
- light_edge, crescent_wave: the bolt's cast is drawn at full range (38 blocks) even when the bolt stops early; the server would have to end or shorten it at the hit.
- blade_ward: the answering cut on an attacker (thorns) sends nothing; a hit effect there needs a new send.
- skyfall_blades: damage lands the tick the effect is sent, the drawn sword about 3 ticks later.

## Sources
Spell names: web search summaries; sword shapes: the mod's own item models / `tools/gen_weapon_models.py`; looks of the eleven page-15 spells: original.

## Not happy with
- Casts that fly straight away (Origin Flash, Light Edge, Crescent Wave) get small behind the caster after about 10 blocks.
- Light Thrust is thin from the side late in its life.
