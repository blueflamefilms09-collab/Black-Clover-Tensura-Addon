# Gravity Magic: wiring

Class `GravitySpells` (package `com.newuniverse.nusmp.vfx.client.flow`), 18 pages. Colours are fixed in the class (black, violet, crimson); the book colour is not read.

## Files to take
- `GravitySpells.java`
- `assets/anime_multiverse/paint_figures/gravity_{rubble,fist,sword,anchor,weight,demon}.txt` (modelled and painted by script in Blender: `models.py`, run with `build.sh`)
- `tex/magic_kit_draft.png` (the firm kit sheet those six models are painted on, read as `NAMES.length - 1`; merge it with the other lanes' kit sheets or rename it)

## Client and data
1. `MagicArts.ALL`: add `entry("gravity", GravitySpells::new)`.
2. `assets/anime_multiverse/spell_arts.txt`: add the line `@ gravity book_gravity` and under it the lines of `rows.txt`.

## Needs code
- The old rock-sword prop (GRAVITY_2) and orb prop (GRAVITY_1) still show and double with the drawing: skip them while flowing magic is on (keep them for the off setting).
- Anchor Weight: the anchor stands where the foe was at the cast; it should follow the foe for as long as the hold lasts.
- Pressure Craft launch: the server sends a 12-block line but the bolt flies up to 32; the drawing flies 2.66 times the line and does not know where the blade really stops. Send the real end.
- Demon King and Gravity Well: the floor MAGIC_CIRCLE rings stay in the old look. A `MAGIC_CIRCLE=hide` row would also hide the cast circle.
- Weighted Blows: the effect on each melee hit is sent outside a cast, so it keeps its old look.
- FlowDraw (looks wrong): a burst of one of these drawings that follows an entity standing on the ground is lifted twice (a.y + 1, then translate 1 more). Featherfall is drawn as a zone to avoid it.

## Sources (search summaries only; the fandom pages answered "402 Payment Required")
- blackclover.fandom.com/wiki/Dante_Zogratis, /wiki/Gravity_Magic
- bclover.jp/en/character/dante.php
- villains.fandom.com/wiki/Dante_Zogratis
- vsbattles.fandom.com/wiki/User_blog:Epsilon_R/Dante_(Black_Clover)
- sportskeeda.com/anime/who-dante-black-clover-explained
- Found: Heavy Infighting, Presence of the Demon King, Evil God's Pressure Craft, Gravity Singularity. The other 14 pages were not found and follow the mod's own description and code.

## Not happy with
- Casts seen from straight behind (Pressure Craft sword, Jab, Gladiator fists) are still partly behind the caster; wings and rings carry them.
- Weightless Burst fills much of the screen for its first moments (slabs behind the caster are kept low and small).
- The Demon King's shade reads as horns, chest and wings more than a whole king.
- Gravity Sphere's end is much stronger from the side than from behind.
- The stone splinters of the broken sword are flat-shaded.
- Featherfall is quiet on purpose, maybe too quiet.
- Not seen in the game: first person, night, motion.
