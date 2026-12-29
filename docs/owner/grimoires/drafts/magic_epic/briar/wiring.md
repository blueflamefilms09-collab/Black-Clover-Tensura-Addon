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

## Charlotte's last two and the first six basic pages
New models briar_lance (head of the spear, 205 faces, 6 joints) and briar_coat (396 faces, 4 joints); new on the sheet: scarlet bark (328,384), scarlet thorn (136,408), bloody thorn (152,410).

| page | what the server sends today | what draws |
|---|---|---|
| scarlet_braided_spear | BLOOM_SPEAR, eye -0.3 -> end, 20 ticks | cast, **34 ticks**, **start at the right hand** (as the tree page), same end. Sword: static `HqBriar.sword`, blade 1 -> 0 in ticks 0-0.8, back in 24-28 |
| rose_scent | BLOOM_SCENT, 70 ticks, r | zone x 1, **84 ticks** so that the third breath (40) runs out; the roses stand where it was cast |
| briar_strike | BLOOM_STRIKE, strikeTicks | cast, **distance / 1.6 + 20 ticks**. The drawing flies 1.6 a tick like the bolt |
| | MAGIC_CIRCLE_EXPLOSION on the body hit | burst x 1.5, 20 ticks |
| thorn_lash | BLOOM_LASH, 22 ticks | cast, **26 ticks**, from the hand. The end draws in by 14 % at ticks 3-5.5; let the far end follow the first foe if that is easy |
| creeping_vines | BLOOM_VINES, feet -> each foe (five at most), 70 ticks | cast, 74 ticks. **The first with size 1, all others with 0.9**: they then have one runner and do not repeat the shoots at the edges of the view |
| | nothing for the ground itself | **new**: one zone at the point aimed at, x 3.2 (times the size of the spell), 74 ticks |
| bleeding_thorn_wall | BLOOM_WALL, 220 ticks | front (+x away from the caster), size 3.5 |
| thorn_reflect | BLOOM_COAT, follows, 400 ticks | **front, turned with the body** (today a zone that does not turn), size 1. Hidden for the wearer's own eyes, who sees the spines at both edges instead |
| | nothing when an attacker is pricked | **new**, short: burst 0.95 on the attacker, 22 ticks, at most one in 10 ticks |
| briar_leap | BLOOM_LEAP, hand -> spot, 34 ticks, the near end follows the hand | cast; **the far end must stay fixed in the world**: length and direction are worked out new every frame, as in the film |
| | BLOOM_LAND at tick 16, 18 ticks | zone x 3.2, **32 ticks**; the 5 damage falls at its tick 0 |

- Longer ticks are only the drawing's tail: no blow, hold or cooldown moves.
- **Wall**: the server sets real root blocks (7 x 3). For the caster the drawing dips in the middle so that one looks over it; with the solid blocks behind it this gap shows blocks. If the owner agrees use an invisible barrier, as for the tree.
- **Edges of the view**: `HqBriar.rim` draws a shoot left and right in the own eyes only (tested by the distance of the eye to the hand or to the feet). It stands about 30 degrees off the middle; at a wide field of view it moves further in, at 110 it is a third of the way out. It is laid out along the cast, so it stays where it was if the player turns away.
- Darkening: spear 0.22 at tick 1.8; strike, lash, wall, leap 0.15 (hits 1.6 a tick; 1.8; 1; 16.2); scent, creeping vines and coat none.
