# World Tree Magic: movements and wiring
Plain player, six normal parts. Directions are forward / up / to the right. William is calm: slow arms, straight back, head up, feet still. The film has the right arm only; the rest is for the game.

## Budding of Yggdrasil (sent 100 ticks, drawn 140)
| ticks | body | tree |
|---|---|---|
| 0-3 | right hand from the hip straight up (.35, 1, .1), palm open; left hand holds the grimoire at the chest (.6, -.2, -.3); head back | the tips of two roots break the ground behind him and run forward on both sides; small roots rise in the field; foes are wound and drained (first drain at 0) |
| 3-6 | stands | the two great roots meet ahead of him, land is torn up |
| 3-17 | arm stays up until 14 | the trunk drives up where they meet |
| 11-30 | arm sinks, 14 to 20, open hand forward | boughs, crown, long strings of leaves; the crown goes over his head |
| 20, 40, 60, 80 | left hand closes a little each time | drain: light out of the foes, along the field roots, the great roots, up the trunk, into the crown |
| 96-113 | hand sinks to the side | leaves let go, crown first, then the boughs draw in |
| 109-126 | stands | the trunk goes down from the top |
| 110-140 | looks after them | roots sink, leaves lie on the ground and curl up |

## Great Tree Mistilteinn (sent 130, drawn 150)
| ticks | body | tree |
|---|---|---|
| 0-3 | right arm up, then slowly down to the side, palm to the ground | ten roots are out, thick as a man; the foes are drunk from |
| each 20 from 0 to 100 | the fingers of the hanging hand close, chest rises (a breath) | a gulp: the root swells where the light is and the swelling runs to the foot of the tree at the rim; 9 ticks later the tree jumps a piece higher and every root stays thicker |
| 60-100 | stands | forks in two again and again, leaves in pairs, berries that fill with light |
| 101-122 | both arms out low, palms up, head back | the berries break, the light comes down on him |
| 116-150 | arms sink | wood goes grey, roots shrink and break in three, leaves fall |

## Magic Tree Descent (sent 400, drawn 400; the film shows it with 200)
| ticks | body | tree |
|---|---|---|
| 0-3 | right arm straight up, palm to the sky, head back | clouds close in, a shadow on the ground |
| 4-7 | the hand comes down hard, palm to the ground (.9, -.6, .1) | five roots thicker than a house door fall out of the clouds and ram in at 6 |
| 7-14 | hand stays down | claws spread, land breaks up, six thinner roots come after, two only hang |
| every 20 | nothing | what is drunk runs UP into the clouds |
| last 34 | hand turned up and raised slowly | they let go, sway and are drawn back into the clouds |

## Rows for spell_arts.txt (the drawing is turned to where he looks: `front`)
```
@ world_tree book_world_tree
budding_of_yggdrasil TREE_ROOTS=front:140 TREE_DRAIN=cast
william_great_tree_mistilteinn TREE_ROOTS=front:150 TREE_CANOPY=hide WORLD_TREE_FX1=hide TREE_DRAIN=cast
magic_tree_descent TREE_ROOTS=front TREE_DRAIN=cast
```
In place of the same three rows of the older draft. A TREE_ROOTS with a radius under 2 on the Budding page is a shot caught in the air; it is drawn as such, 20 ticks.
Files: HqWorldTree.java, assets/anime_multiverse/paint_figures/wt_*.txt, tex/magic_kit_draft.png (own name, appended to MagicMesh.NAMES, KIT pointed at it), models.py. HqStage.java and TreeFilm.java are for the film only.

## Real blocks the server places (seen in the code)
- **Magic Tree Descent:** a real tree at the middle for 400 ticks, mangrove roots 3 blocks high at 3 blocks round it. The five middle roots go round the trunk, the outer ones round its leaves. Fits as it is (tried with a plain stand-in tree 2 blocks thick). The real tree is there from tick 0, the roots fall at 6: better grown at 6.
- **Budding of Yggdrasil:** six real trees and root pillars at 0.8 of the radius and a giant one at 0.45 of the radius in front of him, 200 ticks. The ring is no trouble. **The giant one stands 5.4 blocks before his eyes and hides the world tree** (tried, it does). Wish: grow it at 1.55 of the radius, where it stands inside the drawn trunk, or leave it out while the new drawing is on. Looks only, no damage hangs on it.
- **Great Tree Mistilteinn:** no blocks.

## Cost
Most faces alone: Budding 1904, Great Tree 2202, Descent 1803. The threads from each foe to the caster are casts of their own, about 110 to 150 faces each. In the film with five foes Budding reaches 2648 together: over 2300 on the screen, but no single drawing is.
