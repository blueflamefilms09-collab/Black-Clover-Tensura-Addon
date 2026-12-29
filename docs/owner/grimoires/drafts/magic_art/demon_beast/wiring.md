# Demon Beast Magic: wiring

Rows are in rows.txt. Class: DemonBeastSpells.java (vfx/client/flow). Sheet: demon_beast.sheet -> sheet.jpg. 15 pages (ultimate_demonbeast is left to the other system).

## Figures and pictures
Figures (copy assets/anime_multiverse/paint_figures/demon_beast_*.txt): hound, elk, boar, lion, maw, paw, cerberus, porcupine, serpent, hydra, pelt, scute.
Picture: tex/magic_kit_draft.png (the sheet of all figures). Made by models.py (Blender through bpy, tools/blender/spell_lib.py); look.py is only a preview helper. No own picture. No Blockbench models.
Worst case per drawing: under 2200 faces (underworld_stampede 2059 in the last run), sent once per cast; cerberus and the claws are drawn once (cast!).

## Needs code
- cerberus_triple_bite: the three bolts need an index so each head flies to its own target (today all three heads are drawn on the first bolt and close at its end).
- hydras_many_heads: the zone is sent once at the cast place; the server strikes from heads round the caster's current place, so the zone should follow the caster.
- hydras_many_heads / chimera_hunting_ground: a bleed pulse and a bite share DEMON_BEAST_FX3 and are told apart only by power.
- terror_howl: the eyes and fear marks cannot sit on the foes hit (needs an effect per foe).
- chimeras_roar: knock and fear marks per foe likewise.
- chimera_fang_lunge / horned_spirit_rush: the caster is teleported at once, so his own third-person camera sees the beast arriving, not leaving him.

## Seen in server code
- Nothing broken seen. DEMON_BEAST is not one of the new attributes, so bolt and volley impacts come as MAGIC_CIRCLE_EXPLOSION.

## Sources
- chimeras_roar: .github/wiki/spell_chimera_s_roar.txt (copy of the English wiki).
- demon_porcupine_stingers, hydras_regrowth: name only from .github/wiki/demon_beast_magic.txt (copy of the English wiki); the effect follows the mod's description and code.
- The magic itself (Vetto, third eye, regrown arm): .github/wiki/demon_beast_magic.txt and web search summaries. The fandom page itself could not be fetched (HTTP 402).
- chimera_tail_lash, cerberus_triple_bite, underworld_stampede: original (docs/magic/pages15_batch7.md).
- All others: the mod's description and code.

## Not happy with
- From straight behind, the shots that go far (stingers, stampede, cerberus, fang lunge) get small or hide behind the caster's own body near the end.
- The porcupine quill that sticks in a wall is small.
- hydras_many_heads: seen from behind, a single head's strike is mostly end-on; the three heads 2.2 blocks out can cross the caster's own view (the server strikes from there).
- chimeras_roar: from behind, the lion head is read by its horns and mane more than by its face.
- Not seen in a game: motion, first person, several casts at once.
