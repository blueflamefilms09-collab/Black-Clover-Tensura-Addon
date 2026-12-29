# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqDemonBeast, all 16 pages. Figures paint_figures/demon_beast_{hound,pup,elk,boar,lion,maw,paw,cerberus,porcupine,serpent,hydra}.txt + tex/magic_kit_draft.png (Blender, models.py then pictures.py on the same sheet; pic.py beside them). Keep the sheet whole and unfiltered (nearest).

The look: an aura like shaggy black hair with a violet rim, out of which the beasts push their heads, paws and tails. They come, bite, and fall apart into rags of hair; torn ground stays.

- **claw rend / cerberus**: the first bolt draws all three (`!`).
- **stingers**: the porcupine stands behind the caster (from the launch burst); the seven quills are one own cast (`+cast@20`), the server's bolts are hidden.
- **hydras_many_heads**: the zone stays where it was cast, while the server strikes from heads round the caster's current place: the zone should follow the caster.
- **demon_beast_mantle / underworld_hide**: follow the caster, do not turn with the body, so nothing is worn: hair and scales round the body for two seconds.
- **ultimate_demonbeast**: `+front~s:262` (wind-up 170): eyes first, the pack climbs out from 62, the great hound behind the caster from 84, three crossings from 171 on.
- blow(): roar 3, howl 5, ultimate 171.

## Sources
Card demon_beast in magic_cards/A.md and the repo wiki copy (.github/wiki/demon_beast_magic.txt, spell_chimera_s_roar.txt, spell_hydra_s_regrowth.txt). Canon: Chimera's Roar (circles behind, horned lion's head round the arm, blast from the mouth), Demon Porcupine's Stingers (name only), Hydra's Regrowth (two circles). The black-violet colour is the mod's choice (not confirmed by a source); every beast is an own design. The other pages are the mod's own.

## Seen in still pictures only
Movement, sound and feel in the game were not seen. In first person the roar's lion head fills the lower right quarter; underworld hide, regrowth and the mantle are hardly seen by the caster.
