# Beast Magic: wiring

Rows are in rows.txt. Class: BeastSpells.java (vfx/client/flow). Sheet: beast.sheet -> sheet.jpg.

## Figures and pictures
Figures (copy assets/anime_multiverse/paint_figures/beast_*.txt): beast_bull, beast_lion, beast_wolf, beast_hound, beast_howl, beast_bearpaw, beast_cheetah, beast_rhino, beast_tiger, beast_hawk, beast_stag, beast_primal, beast_bogey.
Picture: tex/magic_kit_draft.png (the sheet of all figures). Made by models.py (Blender through bpy, tools/blender/spell_lib.py); look.py is only a preview helper. No own picture.

## Needs code
- hawk_eye: the eye marks should sit on the foes that glow and follow them (today they are drawn at fixed spots round the caster).
- holy_hunting: the hunt mark and fangs should sit on the target itself, not at the dash's end minus 1.5 blocks.
- pack_hunt: the snaps should go at the foes actually hit (today a wolf lunges out every 10 ticks in turn).
- tiger_pounce: take-off and landing send the same BEAST_FX3, so both draw the claw slam; a second shape (or a flag) would let the take-off be only a kick of dust.
- Hit marks on entities (bull toss, roar knockback, feral weakness, howl weakness, bogeyman blindness) need an effect sent per foe hit.
- beast_charge / cheetah_charge / holy_hunting: the caster is teleported at once, so his own third-person camera sees the beast around and ahead of him, not leaving from him.

## Seen in server code
- feral_claws: ElementBooks cone width 1.0 means the test "dot < 1.0" skips practically every target, so Feral Claws almost never hits. Not changed.

## Sources
.github/wiki/beast_magic.txt, spell_bear_claw.txt, spell_cheetah_charge.txt, spell_rhinoceros_armor.txt (repo copies of the English wiki); Sportskeeda article on chapter 344 (Holy Howling); docs/magic/pages15_batch7.md. Holy Hunting and Bogeyman: no description found, the mod's own reading. tiger_pounce and hawk_eye are marked original.

## Not happy with
- rhinoceros_armor: the lasting armour (shoulder plates, brow and horn) is plainer than the stamping rhino and reads mostly by the horn.
- primal_beast_form: from straight behind the great head shows mane and horns, not its face.
- lions_roar: the lion head is now smaller, lower and farther out to the side so the middle of the view stays free; from some angles it is mostly mane.
- pack_hunt: a wolf passes close in front of a third-person camera now and then.
- beast_charge: from straight behind the bull is partly behind the caster after the first moment.
- Nothing has been seen in the game.
