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

# Vangeance's other five
Vangeance: straight back, head up, feet still, slow arms; one hand does the work, the other holds the grimoire at the chest (.6, -.2, -.3).

## Mistilteinn Seed (flight 10; tree in the foe sent 40, drawn 60)
| ticks | right arm | left arm | body, legs | spell |
|---|---|---|---|---|
| 0-1 | up from the hip to the front, palm up, seed on it | grimoire | stands | the seed opens two leaf wings |
| 1-3 | flicks forward, fingers open (1, -.1, 0) | grimoire | chest turns 10 degrees with it | seed flies, turning, a torn line of ink and green behind it |
| hit 0-3 | stays out | grimoire | leans 5 degrees forward | shoots break OUT of collar, shoulders, belt |
| 5, 11, 17 | hand closes a little each time | grimoire | stands | a gulp each: strands thicken, light runs up |
| 7-28 | stays out | grimoire | stands | strands close round the foe, a small mistletoe tree on its back, berries fill |
| 43-60 | sinks to the side | grimoire down | straightens | berries burst, wood goes grey, sinks, splinters, leaves |

## Magic Warding Ash (sent 170)
| ticks | right arm | left arm | body, legs | spell |
|---|---|---|---|---|
| 0-3 | straight up, palm open | grimoire | head back a little, half a step apart | an old ash breaks out behind the left shoulder, two long roots run past the feet |
| 2-13 | stays up | grimoire | stands | nine boughs bend over and round, feather leaves come out from the inside to the ends |
| 14-20 | sinks to the side, hand open to the front | grimoire | looks ahead | the fringe hangs at the edge of the view |
| each shot | nothing, no blink | - | - | twigs shoot down, wrap the shot, it goes grey and falls as dead leaves |
| 146-170 | hand turns, palm down | down | stands | all leaves let go at once, the bare boughs sink |

## Mistilteinn Blade (sent 14, drawn 26; arms at speed 1)
| ticks | right arm | left arm | body, legs | spell |
|---|---|---|---|---|
| 0-1.6 | from the hip to the right (.15, .15, 1), hand closes round the seed | grimoire back | chest turned 35 degrees right, weight on the right leg | the seed grows to grip, guard, blade |
| 1.6-3 | through the front (.95, .05, .35) | swings back for balance | chest turns to the left, left foot steps ahead | the edge leaves living wood behind it |
| 3-4.4 | ends low left (.5, -.25, -.9) | behind | chest 40 degrees left, knees bent | the cut is closed, twigs and leaves break out of it |
| 4.4-10 | sinks (.25, -.75, -.6) | to the side | stands up | the braid hangs in the air, then breaks in five |
| 10-17 | to the side, hand opens | grimoire | straight | the sword goes to splinters and leaves; the pieces fall |

## Dracaena Formation (sent 24, drawn 60)
| ticks | right arm | left arm | body, legs | spell |
|---|---|---|---|---|
| 0-1 | out to the side, palm to the front (.85, -.35, -.25) | grimoire | stands | five thick roots stand in the ring, foes go up |
| 2, 9, 16 | the fist turns inwards a third each time, as if wringing a cloth | grimoire | shoulders follow 5 degrees | the roots wring together, splinters burst, light in the knot |
| 4-16 | stays | - | - | the ends open to umbrellas of sword leaves |
| 42-60 | opens, sinks | down | straight | it slackens, turns back, breaks in pieces |

## Spirit Light Tree (sent 100)
| ticks | right arm | left arm | body, legs | spell |
|---|---|---|---|---|
| 0-3 | both hands before the chest, palms up, a seed on them | same, mirrored | head bowed | three shoots run ahead out of the hands |
| 3-14 | opens to the front | opens to the front | lifts the head | they wind into the shining tree |
| 9-18 | half low, open | half low, open | stands | threads tie him and six places to it |
| 14, 34, 54, 74 | hand to the heart | open | a breath | light runs down every thread |
| 76-100 | sinks | sinks | looks up after the leaves | threads break, every leaf drifts to those it was tied to |

# The first seven basic ones (young wood, hardly any light)
| page | right arm | left arm | body, legs | spell, ticks |
|---|---|---|---|---|
| Root Bind (60) | 0-2 forward, hand open; closes a bit at 10, 20, 30, 40; at 49-51 PULLS to the hip | fist at the hip | at 49 one step back, weight on the back leg | 0-3 five shoots leap, 4-12 the feet draw in, a jerk each 10, 44-51 leash runs taut, 53 it tears |
| Sapling Lance (flight 24, hit 20) | 0-1 from behind the hip, underhand throw, out at 2 | ahead for balance | step with the left foot, chest turns through | torn-out sapling grows out of the hand, flies point first; hit: shoots and leaves burst in all directions, 11 leaves off |
| Mana Root Sip (16) | out, hand half closed as round a straw | side | leans back 5 degrees with every gulp | root hooks on, gulps start at 2, 6, 10, leaves open at the hand; 12 whips back |
| Mistilteinn Thorn Barrage (flight 14, hit 20) | flat hand swept from the left hip to the front, open at 1 | side | chest turns 20 degrees | four darts part, bow and meet at the foe; sprigs stand out of the wounds until 12 to 15 |
| Branch Sweep (sent 14, drawn 22) | same path as the blade but slower: right 0-1.6, through 3, left 4.4 | back | chest turns right to left, knees bent, feet still | branch rises at the right, sweeps over the whole view, stops left, sheds leaves, goes back into the ground from 13 |
| Root Spring (sent 12, drawn 30) | thrown back and down | thrown back and down | crouch in tick 0, flies stretched, lands with bent knees 5-8 | coil opens behind, two roots run past, their ends curl up like fern heads at both sides, leaves on them from 5; in the ground at 26 |
| Canopy Shelter (sent 30, drawn 160 like the protection) | straight up, turns once as if tying a knot at 12, down at 14 | out to the side | stands | saplings up 0-4, bow 4-12, knot 11, roof 8-18; 138 the knot opens, they spring back, leaves fly |

## Rows for spell_arts.txt
```
mistilteinn_seed TREE_ROOTS=zone*1.5:60 TREE_DRAIN=cast
william_magic_warding_ash TREE_CANOPY=zone*1.5 WORLD_TREE_FX2=hide TREE_ROOTS=hide
william_mistilteinn_blade WORLD_TREE_FX1=cast:26 TREE_FX3=burst TREE_DRAIN=cast
dracaena_formation WORLD_TREE_FX3=zone*3:60
spirit_light_tree WORLD_TREE_FX2=front*3
root_bind TREE_ROOTS=front*1.5 TREE_DRAIN=cast
sapling_lance WORLD_TREE_FX1=cast WORLD_TREE_FX3=burst*2
mana_root_sip TREE_DRAIN=cast
mistilteinn_thorn_barrage WORLD_TREE_FX1=cast MAGIC_CIRCLE_EXPLOSION=burst*4
branch_sweep TREE_CANOPY=cast:22
root_spring TREE_ROOTS=cast:30
canopy_shelter TREE_CANOPY=zone*3:160
```
Scales are read from the code that sends them; to be checked once in the game.

## Wishes to the server (looks only)
- **Warding Ash:** a swallowed shot sends nothing today. For the catch it needs one TREE_CANOPY at the place of the shot, radius 1 (drawn under 2 = the catch), 24 ticks, at most 6 a second. Without it the ash stands there and shots simply vanish.
- **Seed on a block:** a real little tree stands there 400 ticks; the drawing (radius under 2) lays only roots, no crown, round it.
- **Root Bind:** two real mangrove root blocks under the foe for 100 ticks; the foe is pulled away at 50, they stay behind. Better 50.
- **Thorn Barrage:** with one foe all four casts have the same line. The drawing counts casts of the same age and length and bows each to its own side. It counts on all casts of one frame being drawn one after the other.
- **Shelter:** protection lasts 160, the effect is sent for 30; the row draws it to the end. It stands where it was cast and does not walk with the caster.

## Cost of these twelve (most faces, all parts of the page together as filmed)
Seed 1206, Warding Ash 1017 with a catch, Blade 1169, Dracaena 1061, Spirit Light Tree 1583, Root Bind 561, Sapling Lance 217, Mana Root Sip 160, Thorn Barrage 352 (four darts and four hits), Branch Sweep 233, Root Spring 335, Canopy Shelter 797.
Files: HqWorldTreeMore.java (new, needs HqWorldTree.java beside it), models wt_seed, wt_blade, wt_thorn; pages.sh and filmall.sh make the films.
