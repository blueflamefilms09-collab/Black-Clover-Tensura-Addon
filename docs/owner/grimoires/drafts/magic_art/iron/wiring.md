# Iron Magic wiring

* `IronSpells.java` goes next to the other MagicArt classes; `MagicArts.ALL` gets `"iron" -> IronSpells::new`; `spell_arts.txt` gets the line `@ iron book_iron` and then the lines of `rows.txt`.
* Copy `assets/anime_multiverse/paint_figures/iron_*.txt`; `tex/magic_kit_draft.png` is this folder's kit picture (no own see-through picture). Figures are made by `models.py` (Blender, `build.sh`).
* Figures: iron_spike 71, casing 160, gauntlet 181, bits (9 loose pieces) 98, sword 68, cuff 167, ball 206, bell_lo/hi 26+43 (a twelfth each), crown 59, guardian relief 196, anvil 80, hammer 26, lodestone 66, war god 605 faces.
* Server effects each row uses: iron_strike's burst is the MAGIC_CIRCLE_EXPLOSION of `impact`; iron_wall's IRON_FX3 is hidden (it starts inside the blocks); iron_curtain's own IRON_FX2 is hidden because it neither follows nor lasts as long as the guard.

## needs code
* iron_strike pierces: nothing is sent where it hits a body, only at the end of its flight or a wall.
* iron_strike, iron_bullet: the flying drawing is not cut when the bolt stops early.
* iron_fist: no hit effect on the 4 extra damage of a punch.
* iron_wall: diagonal casts set the blocks in a staircase; the iron dressing stays straight.
* iron_god_of_war: keeps the yaw of the cast, it does not turn with the player.

## sources
* repo `.github/wiki/iron_magic.txt`, `spell_iron_bullet.txt`, `spell_immovable_guardian_deity.txt` (English wiki copies).
* Iron God of War: web search summaries only (blackclover.fandom.com pages Iron_God_of_War, Yosuga_Musyogatake; WebFetch of the fandom was refused). No picture or design described; the design is our own. The Japanese search gave nothing on these spells.
* All other pages are the mod's own; drawn from their descriptions and code.

## not happy with
* Seen from straight behind, the two bolts are still small once far out (trail, spikelets and fire rails help only for the first half).
* The war god is so big that from close behind only legs and hips are in view; the whole figure reads from 15+ blocks.
* The bell's near wall is left out for whoever stands inside or just behind it, so up close it looks like half a bell.
* iron_fist's gauntlets still read boxy from some sides.
* The anvil's fall could not be filmed pointing down (the film only casts level); the turn is taken from FlowDraw's frame.
* The rust crust is one busy orange-brown; the guardian's tolling is faint by day.
