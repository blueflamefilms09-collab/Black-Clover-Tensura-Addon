# Crystal Magic: wiring

Class `CrystalSpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 15 pages. `ultimate_crystal` is left to its own system. Colours are fixed in the class (clear blue crystal, white edges, seven spectrum colours); the book colour is not read. `CrystalFlow` stays as it is; the rows below hand these pages to the new class.

## Files to take
- `CrystalSpells.java`
- `assets/anime_multiverse/paint_figures/crystal_{helm,geode}.txt` (blocky figures, modelled and painted by script in Blender: `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the kit sheet both figures are painted on, read as `NAMES.length - 1`; merge it with the other lanes' kit sheets or rename it)

## Client and data
1. `MagicArts.ALL`: add `entry("crystal", CrystalSpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`: add the line `@ crystal book_crystal` and under it the lines of `rows.txt`.

## Needs code
- Crystal Scope: the helm takes the caster's facing at the cast and does not turn with the head afterwards.
- Prism Dome: the reflect flash has no direction, so the mirror plate faces the viewer; send the shot's direction to face the plate at it.
- Crystal Tide: drawn flat to 16 blocks; it does not stop at walls or follow the ground.
- Grand Prism Cannon: its three CRYSTAL_FX3 sends (charge, hit, end) are told apart by their length (22, 18, 28 ticks); changing those lengths changes the look.

## Sources
- `.github/wiki/crystal_magic.txt`, `.github/wiki/spell_crystal_scope.txt` (helm, two telescopes, strap with a mouthpiece)
- `docs/magic/pages15_batch4.md` (refraction_veil, geode_trap, crystal_tide are the mod's own)
- Web search summaries only (the fandom page answered 402); they added nothing on Crystal Magic. All pages but Crystal Scope follow the mod's description and code.

## Not happy with
- Crystals are now firm, shaded solids (dark and bright ridges), not see-through glass; panes (dome, veil, mirrors) stay clear.
- Hits seen from straight behind the target line (Strike, Shards) are still partly behind the caster's body.
- Shatter Burst, the crystal closing over the foe is short (5 ticks) and hidden behind the caster from straight behind.
- Crystal Armor reads as a mantle of crystal with mirrors more than a suit.
- Prism Beam's three split rays each draw a small prism of their own.
- Not seen in the game: first person (the helm sits round the own eyes and relies on the worn-effect fade), night, motion.
