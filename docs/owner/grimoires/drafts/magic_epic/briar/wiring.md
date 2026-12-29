# Wiring (nothing here is done; no damage, timing or text was changed)
Class HqBriar, pages as in the list. Models paint_figures/briar_{sword,rose,crown,gown}.txt + magic_kit_draft.png (Blender, models.py). From row 384 the sheet holds the living briar (bark, thorn, roses, leaf, petals, earth): keep it whole and unfiltered (nearest).

| page | what the server sends today | what draws |
|---|---|---|
| corpse_hunting_briar_tree | BLOOM_VINES, from the feet to the foe's feet, 40 ticks | cast; **start it at the right hand** (1.1 above the ground, 0.7 ahead, 0.34 right), end at the foe's feet |
| | BLOOM_TREE, 110 ticks | zone x 3 |
| | sword | static `HqBriar.sword(m, hand, direction, size, blade)`, ticks 0-61, blade as in BriarStage |
| queen_of_briars | BLOOM_QUEEN, follows, 1200 ticks | front, turned with the body, size 1. Crown, collar and dress are hidden for the wearer's own eyes |
| | BLOOM_LASH to every foe, 22 ticks | cast from the hand |
| | nothing for the foe held by blue roses | **new**: burst 2, following that foe, as long as `ticks` (up to 120); leave out its red lash if possible, today it gets one too |
| blue_rose_paradise | BLUE_ROSE_PARADISE, 100 ticks, size r x 1.5 | zone x 0.667 |

- The crown sits on the head: it has to turn with the head, the gown with the body. In the film both are one direction. The crown covers a helmet; hide the helmet item while it is worn or lift the crown by 0.06.
- The tree stands round the root blocks the server sets (3 x 3, 4 high): the canes are wide enough at the foot, but the blocks will be seen between them. If the owner agrees, replace them by an invisible barrier; the hold is the same.
- Foes: the film shows 3 (at most 2053 faces). The server allows 4, and four full ones would pass the 2600 of the mesh (measured 2723). So **with four foes send every cast with size 0.95 and every tree but the nearest one's with 2.85**: then they hunt with one vine each and those trees have fewer thorns; measured: 1963 faces.

## Light (rule for every page)
The screen darkens only through `HqBriar.dark(t, hit, most)`: at most 0.22, eight ticks from the hit, then daylight. Hit ticks: tree 22 after the vines arrive (29.5 in the film), queen 1.6, paradise 3.

## Queen of Briars, after the correction
Nothing new to send. The hanging whip belongs to the worn piece (zone) and is drawn for the arm as `queen` holds it from tick 16 on; if the player moves the arm for something else, the whip has to follow the hand bone instead (`HELD`, first point = the hand). Page cost now up to 1995 faces with three foes in the picture.
