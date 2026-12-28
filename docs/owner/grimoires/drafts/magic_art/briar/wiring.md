# Briar Magic drawings (BriarSpells, rows.txt)

Figures: none (no Blender or Blockbench models). Pictures: none of our own; kit textures only. Not drawn: ultimate_briar.
briar.sheet shows thorn_reflect, queen_of_briars and briar_whirl as zones because they follow the caster (zone = ground at the feet).

## Needs code
- queen_of_briars: the blue-rose bind on the strongest foe sends no effect; send one on that target for the length of the bind.
- queen_of_briars: the gown is turned once, at the cast; to turn with the body the drawing needs the followed entity's body yaw.
- thorn_reflect, queen_of_briars: the prick on an attacker (BriarBook.onTakenDamage) sends no effect.
- briar_leap: BLOOM_LEAP follows the player, so its far end slides with the leap; hidden and replaced by a standing cast along the aim. Better: send BLOOM_LEAP with a fixed far end.
- corpse_hunting_briar_tree, bramble_cage: vine, tree and cage stay where the target was.
- wild_rose_thicket: the field's ground circle is MAGIC_CIRCLE, the same shape as the cast circle, so it was left as it is.

## Sources
- Repo copies of the English Black Clover wiki (.github/wiki): Briar Magic, Corpse-Hunting Briar Tree, Queen of Briars.
- Search summaries of the English wiki (fandom page itself blocked, HTTP 402): Scarlet-Braided Beautiful Battle Spear, Blue Rose Paradise, Charlotte Roselei.
- Japanese search: no spell list found.
- Original (from the mod's own description and code): every other page.

## Not happy with
- Casts that run straight along the look (briar_strike, briar_leap, thorn_lash after the crack) still bunch up behind the caster; from the side they read well.
- thorn_javelin from behind at 20 blocks: only the slanted butt end with its leaves shows above the caster.
- creeping_vines is small from 10 blocks behind (the patch is only 3.2 blocks).
- queen_of_briars: 2226 faces for 60 s on one player, close to the limit; after a turn a rose cane can pass in front of her eyes.
- Not seen in a game: movement, first-person view, the drawn height of followed effects.
