# Poison Magic drawings (art "poison", book book_poison)

Install: PoisonSpells.java, rows.txt, assets/anime_multiverse/paint_figures/poison_*.txt, tex/magic_kit_draft.png (from models.py, Blender).

Figures (Blender, baked): poison_badger, poison_basilisk, poison_toad, poison_sting, poison_claw, poison_house, poison_doll, poison_hand, poison_mask, poison_bottle, poison_cauldron, poison_bomb, poison_needle. No own painted picture.

Materials and colours are those of PoisonFlow.java (wet violet), plus sickly green, acid lime, blight mustard and a mint for the antidote.

## Needs code
- acid_ball: Tensura's own AcidBallProjectile entity keeps drawing beside the new ball; hide its model or accept both. The drawing flies to 20 blocks or a wall even if the entity hits a creature first.
- venom_bolt: the server's bolt homes on a target up to 20 blocks away and reaches about 23; the badger runs straight 10 blocks. It needs the drawing to follow the bolt.
- venom_bolt, venom_needle_volley, verbotenes_obst, blight_spit: the flight is drawn to the length of the trail the server sends, not to where the bolt really stops.
- paralytic_sting: the scorpion stays where the foe was stung; nothing follows the foe.
- curse_workers_neighbor: nothing on the cleansed allies or cursed foes themselves. The second version in book_curse (CurseArts.neighbor, a drain thread with CURSE_FX1) is a different spell with the same id and has no row here (take.py takes one book per art).
- venom_rain: the quiet MAGIC_CIRCLE ring the server sends keeps its old look (same shape as the cast circle, so no row).
- withering_touch, plague_nova, pestilence_stream: nothing drawn on the affected creature itself.

## Sources
- English wiki (Black Clover fandom), read as search extracts only (page fetch blocked, HTTP 402): Aufwachen Dachs, Violett Schirm, Verbotenes Obst, Dwelling of the Poison Cloud, Curse-Worker's Neighbor, Poison Magic. Also extracts from anibase and otakusnotes. Japanese search: nothing spell-specific.
- "Basilisk's Breath": no canon entry found; drawn from the name and the approved basilisk head of PoisonFlow.
- The mod's own spells (no search): acid_ball, and from docs/magic/pages15_batch7.md venom_needle_volley, blight_spit, badger_burrow, withering_touch, miasma_mantle, antidote_draught, paralytic_sting, poison_fog_bomb, venom_rain, pestilence_stream, deluge_of_venom.

## Not happy with
- From straight behind, the flying things (acid ball, needles, fruit, blight gob) get small and partly hide behind the caster's head in the last third.
- blight_spit and venom_needle_volley hits are still modest from 10 blocks (both now reach higher than the target).
- venom_needle_volley: the server sends four casts (one per needle); the preview shows one.
- paralytic_sting: from behind the claws are hard to see; the tail hook carries it.
- badger_burrow: from behind the furrow piles up into one low mound; only the leaping badger reads well.
- toxic_cloud: the preview films the curtain end-on; its umbrella shape was checked face-on with a zoomed-out camera. From inside, the canopy is above the eyes.
