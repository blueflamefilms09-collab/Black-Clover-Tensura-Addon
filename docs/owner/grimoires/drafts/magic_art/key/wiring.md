# Key Magic drawings (KeySpells)

Class `KeySpells.java`, rows in `rows.txt`, sheet `key.sheet`.

## Figures (Blender, `models.py`, `assets/anime_multiverse/paint_figures/key_*.txt`, sheet `tex/magic_kit_draft.png`)
key_spike, key_skull, key_janus, key_master, key_spear, key_pick, key_door, key_doom, key_vault, key_wall, key_lock, key_plug, key_pins, key_book, key_bookstone, key_mask.

## Needs code
- janus_abigail: the element of each door bolt is not sent (all KEY_FX1), so every bolt braids all four elements.
- gate_of_keys: the gate's own bolts and hits come from the prop's tick, so they are not tagged and keep the old look.
- key_guard: the great keys' strikes and ends come from the prop's tick, same as above.
- door_step: the knock-back at the exit has no effect of its own (drawn as part of the exit door); master_key's melee bonus has none.

## Sources
- .github/wiki/key_magic.txt, .github/wiki/spell_janus_abigail.txt, .github/wiki/spell_doom_s_gate.txt (repo copies of the English wiki); blackclover.fandom.com was blocked (HTTP 402).
- https://www.anibase.net/it/character/moL8A/Conrad-Leto (search result; names only).
- Japanese search gave no visual detail. The other spells are the mod's own: drawn from their description and server code.

## Not happy with
- From behind the caster, hits 9 blocks off sit partly behind the caster's own body (lock_pick, skeleton_keys, janus_abigail's hit); from the side they are full size.
- lock_pick and door_step cast are the thinnest of the set.
- doom_s_gate's beam is a disk of rings and winding lines when seen exactly end-on.
- Nothing was seen in the game: not first person, not bloom, not movement.
