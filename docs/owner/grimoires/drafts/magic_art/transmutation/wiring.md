# Transmutation Magic: wiring notes (rows.txt is the table)

Class `TransmutationSpells`, 17 pages. `ultimate_transmutation` is left out (ultimate_*).

## Figures and pictures
* `assets/anime_multiverse/paint_figures/transmutation_*.txt` (made by `models.py` in Blender, pixel textures): 13 blocks, 6 ground slabs, spike, rod, weight, bolt, link, tip, crystal, blade, poppy, tulip, daisy, 11 armour pieces.
* `tex/magic_kit_draft.png`: their texture sheet (goes on the last picture slot, the kit).
* `out/`, `cls/`, `peek.py`, `transmutation.sheet`, `sheet.jpg`, `some.jpg` are working files.

## Needs code
* iron_spikes: a bigger spell walks up to 16 blocks, the drawing stops at 8 (FX2 power is fixed at 1.1); send the spike count as power.
* alchemic_blades: cast and blade hits send the same shape; the drawing tells them apart by power (over 1.55 = cast). A shape of its own for the hit would be safer.
* alchemic_copper_bolts: the cast drawing flies on after the bolt has hit; stop it on impact.
* alchemist_armour: the plate is shown only while it is forged (36 ticks) though the effect lasts 400; a worn form would have to follow the player.
* living_statue: the server sends the stone case for 30 ticks, the hold is 60 to 80; rows stretch it to 60. Sending the control time would match it.
* grand_transmutation: the description says Gilded Plate forms for 5 s, but `shortArmour()` in `TransmutationArts` is empty, so nothing is given and no plate is drawn.

## Sources
* Web search summaries about Grey's Transmutation / Transformation Magic and Magic Convert (sportskeeda, anibase.net, otakusnotes); the English fandom page was blocked (HTTP 402) and was not read.
* Repo: `docs/magic/pages15_batch8.md`, `docs/magic/character_spells_bulls.md`; `.github/wiki` has no Transmutation page. The mod's own descriptions and server code.
* Most pages are the mod's own spells, so what they show comes from their descriptions.

## Not happy with
* Seen from behind, a shot or a hit far down the look line is partly behind the caster's body (copper bolt after about 8 ticks, lead weights, blade hit, sentinel blow).
* Ground spells (salt flats, living statue ground, quagmire) read flat from eye height.
* The brass alchemy circle is shared by several spells as the school's mark.
* Not seen in the game: only in the film tool.
