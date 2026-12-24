"""The rune alphabets: original 16x16 pixel drawings, one line per glyph: `name | meaning | strokes`.

Strokes (2x2 pen, x and y 0..14 = top-left of the pen; upper and lower-case are different commands):
  L poly line     M poly line + its mirror image    Q curve start-control-end    W the same + mirror
  C ring cx,cy,r  D 2x2 dot                         K star chart: 1px lines with a 2x2 star at every point
1-pixel tools (x and y 0..15):
  S 1px line      Z 1px line + mirror               F filled polygon             G filled + mirror
  O filled disc cx,cy,r (pen coordinates)           U erased disc                N four-pointed star x,y
"""

# palette: highlight, light, mid, deep, ink (outline); then the additive glow colour
ELEMENTS = {
"fire": (("#fff3b0", "#ffc13d", "#ff7a1a", "#c92f0c", "#2e0a08"), "#ff6a1c", """
ember      | what is left waits            | M7,1-1,7-7,13 D7,7
hearth     | the fire kept at home         | M7,0-1,6-1,14-4,14 G7,6-4,11-7,15
flame tongue | the fire that speaks        | L8,0-3,6-2,10-5,14-9,14-12,10-11,5-8,8-8,0 D7,11
sun        | the first fire                | C7,7,3 L7,0-7,1 L7,13-7,14 L0,7-1,7 L13,7-14,7 D2,2 D12,2 D2,12 D12,12
ash        | the end of burning            | L0,1-14,1 L3,5-11,5 D7,9 D2,10 D12,10 D5,13 D10,13
torch      | fire that is carried          | L7,9-7,14 M2,4-3,7-7,9 L4,14-10,14 G7,0-4,4-7,7
spark      | the beginning                 | L7,0-7,4 L7,10-7,14 M1,1-4,4 M1,13-4,10 D0,7 D14,7
kindling   | what is given to the fire     | L0,13-14,9 L0,9-14,13 G7,0-3,5-7,8
smoke      | the sign seen from afar       | Q5,14-16,10-7,7 Q7,7-0,4-9,0 D2,12 D12,2
wildfire   | fire without a master         | L0,14-0,5-4,10-7,0-10,10-14,5-14,14-0,14
"""),
"water": (("#effcff", "#8fe6ff", "#36aef0", "#1a5fc4", "#081c44"), "#2ba6ff", """
wave       | the force that returns        | Q0,11-1,0-9,2 Q9,2-14,4-10,7 L10,7-8,6 L0,13-14,13
drop       | the smallest sea              | M7,0-2,7-2,11-5,14-7,14 D8,9
spring     | water that rises              | L7,4-7,14 W6,4-1,-2-0,7 D7,0 D3,10 D11,10 L3,14-11,14
tide       | the breath of the sea         | Q0,3-4,-2-7,2 Q7,2-10,6-14,2 Q0,8-4,3-7,7 Q7,7-10,11-14,7 Q0,13-4,8-7,12 Q7,12-10,16-14,12
whirlpool  | the pull below                | L7,6-9,8-7,10-4,9-3,6-5,2-10,1-14,5-14,9-11,13-5,14-1,12
shell      | the sea remembered            | L7,14-7,3 M7,14-0,6-2,1-7,0 M7,14-4,4
fish       | life in the deep              | Q0,7-6,-2-11,7 Q0,7-6,16-11,7 L11,7-14,3 L11,7-14,11 D4,6
rain       | the gift from above           | D3,0 O3,3,1.7 D11,0 O11,3,1.7 D7,7 L7,8-7,9 O7,11,2.4
trident    | the hand that rules the tide  | L7,0-7,14 M1,1-1,6-4,9-7,9 M4,13-7,13
pearl      | patience                      | C7,4,3 W0,7-2,14-7,14 D7,4
"""),
"ice": (("#ffffff", "#d3f4ff", "#8cc8ee", "#4a7fc0", "#142849"), "#7cc8ff", """
snowflake  | no two are the same           | L7,0-7,14 M1,3-7,7 M1,11-7,7 Z4,0-7,3 Z4,15-7,12 Z0,6-3,4 Z0,9-3,11
icicle     | the slow blade                | L0,0-14,0 G0,2-3,2-2,8 G5,2-7,2-7,15
frost fern | cold that grows               | L7,0-7,14 M2,1-7,5 M1,5-7,10 M3,11-7,14
glacier    | the patient giant             | L0,14-4,3-7,9-10,1-14,14-0,14
crystal    | the perfect form              | M7,0-1,4-1,10-7,14 M7,0-5,6-7,14
shard      | the broken edge               | L10,0-3,7-7,8-4,14 L10,0-11,7-4,14
hoarfrost  | the white morning             | M0,0-4,4 M0,14-4,10 D7,0 D7,14 D0,7 D14,7 M7,5-5,7-7,9
frozen lake | still above, deep below      | L0,2-14,2 L0,12-14,12 L9,2-5,5-9,8-6,12 S1,6-3,6 S12,9-14,9
snowdrift  | the road is gone              | Q0,10-4,1-8,8 Q8,8-11,12-14,5 L0,13-14,13 D2,1 D9,2
avalanche  | the mountain lets go          | L1,1-13,13 L0,7-6,13 D9,2 D13,6 D1,13
"""),
"storm": (("#ffffff", "#e7e2ff", "#a99bff", "#5a48e0", "#150f3c"), "#8e7dff", """
bolt       | the sky's answer              | L10,0-3,7-11,7-4,14
fork       | one strike, many ends         | L8,0-4,4-9,6-7,9 L7,9-2,14 L7,9-13,14
thunderhead | the storm gathers            | L0,7-3,6-3,2-7,0-10,2-11,5-14,7-0,7 L9,9-5,12-9,12-6,14
rod        | come here                     | L7,2-7,14 L3,14-11,14 D7,0 S2,1-4,3-2,5-4,7 S13,1-11,3-13,5-11,7
charge     | plus and minus                | L2,0-2,5 L0,2-5,2 L9,12-14,12 L13,1-1,13
static     | the hair stands up            | L0,1-5,1-1,6-5,6 L9,7-13,7-9,12-13,12 D11,2 D3,11
storm eye  | calm inside                   | C7,7,6 L9,3-5,7-9,7-5,11
drum       | thunder is beaten             | L1,1-13,1 L1,13-13,13 M1,1-3,7-1,13 L8,4-6,7-8,7-6,10
lash       | rain with a will              | L4,0-1,5 L9,0-6,5 L14,0-11,5 L6,8-2,14 L12,8-8,14
crown bolt | king of the high air          | L0,13-14,13 L0,13-0,4-5,8-9,0-7,6-10,8-14,4-14,13
"""),
"wind": (("#ffffff", "#d8ffe9", "#86ebc2", "#2f9f8c", "#0c3337"), "#5fe8b8", """
gust       | the push                      | L0,4-9,4-12,2-10,0-7,1 L0,8-14,8 L0,12-6,12-9,14
funnel     | the sky's finger              | L0,0-14,0 L2,4-12,4 L4,8-11,8 L5,11-9,11 L7,14-8,14
feather    | weight given up               | Q1,14-3,2-13,0 Q13,0-14,9-5,9 S4,13-11,3 L5,9-3,12
wing       | the wind owned                | L0,1-14,1 L0,1-3,6-13,6 L3,6-6,11-11,11 L6,11-8,14
weathervane | it always knows        | L7,0-7,14 L2,5-13,5 L10,2-13,5-10,8 L0,2-2,5-0,8 L4,14-10,14
kite       | held by one thread            | M7,0-1,5-7,11 D7,5 S8,12-10,13-8,14-6,15
breath     | the living wind               | Q0,3-7,-3-14,3 Q2,8-7,3-12,8 Q4,13-7,9-10,13
seed       | carried far from home         | L7,5-7,14 M1,1-7,6 L7,0-7,5 M0,6-3,6 D3,12
curl       | it comes round again          | L0,14-9,14-14,10-14,4-10,0-5,0-2,3-2,7-5,9-8,8-8,5
banner     | the wind made visible         | L1,0-1,14 L1,1-14,1-10,4-14,8-1,8
"""),
"earth": (("#ffe9b8", "#e0b468", "#a87436", "#69431f", "#22140b"), "#e39a3a", """
mountain   | what does not move            | M7,0-0,13 L0,14-14,14 G7,6-4,11-7,11
boulder    | the weight                    | L2,1-11,1-14,5-14,13-0,13-0,5-2,1 L4,5-8,5 D9,9
root       | hold on                       | L7,0-7,14 M7,4-2,8-2,14 M2,10-0,12 L3,0-11,0
fault      | the ground decides            | L0,1-5,1-5,8-0,8 L14,5-9,5-9,12-14,12 S0,5-3,5 S12,9-15,9 D5,12 D9,1
cave       | shelter                       | M0,14-0,5-4,1-7,1 M4,14-4,8-7,5
pillar     | hold it up                    | L0,0-14,0 L0,14-14,14 L3,0-3,14 L11,0-11,14 L7,4-7,10
ore        | the gift inside the stone     | L0,0-14,0-14,14-0,14-0,0 G7,3-3,7-3,8-7,12
wall       | stand together                | L0,1-14,1 L0,7-14,7 L0,13-14,13 L4,1-4,7 L10,7-10,13 L0,7-0,13 L14,1-14,7
anvil      | shape it                      | L0,1-14,1-10,5-10,8-13,13-1,13-4,8-4,5-0,1
terrace    | step by step                  | L0,13-14,13 L2,9-12,9 L4,5-10,5 L6,1-8,1 M0,9-0,13 M2,5-2,9 M4,1-4,5
"""),
"light": (("#ffffff", "#fff4bd", "#ffd65c", "#d6942a", "#4a2c0c"), "#ffdc72", """
dawn       | the dark ends here            | L0,10-14,10 W2,10-1,4-7,4 L7,0-7,1 M0,3-2,5 L3,14-11,14
halo       | the mark of grace             | M7,0-2,0-0,2-2,5-7,5 L7,8-7,14 M3,10-7,10
guiding star | follow                      | G7,0-6,5-0,7-0,8-6,10-7,15
lantern    | light for others              | M7,0-5,2-2,4-2,11-5,14-7,14 G7,5-5,8-7,11
ascent     | the straight path up          | L7,0-7,14 M1,6-7,0 M1,11-7,5
seraph     | the wings above               | O7,1,1.6 L7,5-7,14 M4,6-0,2-0,6-2,9-4,10 M5,13-3,14
grail      | mercy                         | L0,0-14,0 M1,0-2,5-7,8 L7,8-7,14 M3,14-7,14
mirror     | the truth, sent back          | C7,5,5 L7,11-7,14 M4,14-7,14 S6,7-9,4
crown      | light that serves             | L1,13-13,13 L1,13-0,3-4,8-7,1-10,8-14,3-13,13 S4,11-11,11
blessing   | open hands                    | W0,4-0,14-7,14 G7,0-5,4-7,8 M4,9-7,11
"""),
"dark": (("#f0d4ff", "#c07cf2", "#8238c8", "#4a1a86", "#0f061c"), "#8a35e0", """
eclipse    | the light is covered          | C7,7,6 O8,6,3.5
void       | nothing is here               | G0,0-7,0-2,7-2,8-7,15-0,15
veil       | do not look                   | L0,0-14,0 L1,0-1,12 L5,0-5,8 L9,0-9,14 L13,0-13,10
raven      | the messenger                 | F0,5-4,2-7,1-9,3-11,7-15,13-11,12-7,12-5,9-4,5 U6,3,0.4 S8,12-8,15 S10,12-10,15
fang       | the hunger                    | L0,1-14,1 G1,3-6,3-3,14 S7,6-8,6
closed eye | it sees anyway                | W0,4-2,10-7,10 M1,8-0,11 M4,11-3,14 L7,11-7,14
chain      | bound                         | M7,0-4,0-3,3-4,6-7,6 M7,8-4,8-3,11-4,14-7,14 L7,4-7,10
scythe     | the last harvest              | L11,0-9,14 Q11,1-4,-1-0,7 L6,8-12,8
thorn      | touch and bleed               | L7,0-7,14 L7,6-1,1 L7,10-13,5 L7,14-1,9
abyss      | it goes on down               | M0,0-7,5 M1,5-7,9 M3,10-7,13
"""),
"blood": (("#ffd9d0", "#ff6b62", "#d8182c", "#7f0a22", "#23040b"), "#e0122e", """
heart      | the price                     | M7,3-4,0-1,1-0,4-1,8-7,14
drop       | the coin                      | G7,0-3,7-2,11-4,14-7,15 U5,10,0.8
vein       | the road inside               | L7,0-6,4-8,8-6,14 L6,4-1,7-1,11 L8,8-13,10-13,14 D11,4
chalice    | what is poured is owed        | M0,1-1,7-7,10 L7,10-7,14 M3,14-7,14 G7,0-5,4-7,7
wound      | the door                      | L1,13-13,1 L2,5-8,11 L6,1-12,7
pact       | two, bound                    | C4,7,4 C10,7,4
rose       | beauty with thorns            | C7,4,4 D7,4 L7,9-7,14 M2,9-7,13
pulse      | still alive                   | L0,8-3,8-6,1-8,14-10,7-14,7
bat        | the thirst at night           | G0,1-5,6-6,3-7,5-7,14-5,10-3,12-2,9-0,11
lineage    | blood remembers               | L7,0-7,6 L1,6-13,6 M1,6-1,9 L7,6-7,9 M1,12-1,13 L7,12-7,13
"""),
"moon": (("#ffffff", "#dfe8ff", "#a9b9ec", "#5d6cb8", "#151a3e"), "#9db4ff", """
new moon   | hidden, not gone              | C7,7,6
crescent   | it grows                      | O7,7,7 U10,5,6
half moon  | two sides of one face         | C7,7,6 F1,7-2,3-7,1-7,14-3,12
full moon  | nothing is hidden             | O7,7,7 U4,5,1.2 U10,9,1.7 U9,3,0.7
gibbous    | almost                        | C7,7,6 O5,7,4
tide pull  | the far hand                  | O7,3,3.2 Q0,9-3,6-7,9 Q7,9-11,12-14,9 Q0,13-3,10-7,13 Q7,13-11,16-14,13
twin moons | day and night share a sky     | W0,0-7,7-0,14 D7,7
owl        | awake while you sleep         | M0,0-7,6 M0,0-0,9-4,14-7,14 M3,7-3,8 G7,9-6,10-7,13
moon gate  | walk through at midnight      | M1,14-1,5-4,1-7,1 O7,7,2.6 L5,14-9,14
moon hare  | luck from the moon            | L3,0-5,6 L11,0-9,6 C7,10,3.6
"""),
"star": (("#ffffff", "#ffe9ae", "#d5a6ff", "#7b52d6", "#170f38"), "#b98cff", """
polaris    | the fixed point               | N7,7 Z7,0-7,15 S0,7-15,7 S0,8-15,8 Z3,3-5,5 Z3,12-5,10
dipper     | pour out the night            | K0,2-4,1-8,4-9,9-14,10-14,4-8,4
falling star | make the wish               | N11,3 S9,6-1,14 S6,5-1,10 S11,9-6,14
orbit      | all things circle             | C7,7,6 N7,7 U12,2,2.2 D12,2
corona     | the crown of the north        | K0,2-2,9-7,12-12,9-14,2 N7,4
triangle   | three make a spell            | K7,0-0,12-14,12-7,0 N7,8
serpent    | wisdom that winds             | K1,0-7,2-3,7-11,8-7,13-14,14
gate       | the door between worlds       | K2,14-1,5-7,0-13,5-12,14 N7,8
hunter     | he walks in winter            | K2,0-5,7-1,14 K12,0-9,7-13,14 K5,7-7,6-9,7
archive    | the sky is a book             | M0,5-5,5-7,7 M0,5-0,12-5,12-7,14 L7,7-7,14 N7,1
"""),
"soul": (("#f4fff0", "#a8ffcf", "#45d79e", "#1a7f74", "#06262a"), "#3fe0a0", """
wisp       | one that stayed               | L10,0-5,3-2,8-4,13-9,14-12,11-11,7-7,7-6,10
skull      | what stays                    | M7,0-3,0-0,3-0,8-3,10-3,14-7,14 M4,5-4,6 S7,9-8,9 S6,12-6,15 S9,12-9,15
candle     | remember me                   | G7,0-5,3-7,5 L3,7-11,7-11,14-3,14-3,7 S6,9-6,11
grave      | rest                          | M7,0-4,0-1,3-1,14 L0,14-14,14 L7,3-7,10 M4,5-7,5
ferry      | the crossing                  | L0,9-14,9 W0,9-1,14-7,14 L6,0-6,9 L6,1-12,6-6,6
bell       | the call                      | M7,0-4,2-3,8-0,11-7,11 L6,14-8,14
hourglass  | the time that was given       | L1,0-13,0 L1,14-13,14 M2,1-12,13 G7,10-5,13-7,13
bones      | the frame                     | L3,3-11,11 L11,3-3,11 M0,3-3,0 M0,11-3,14
echo       | the voice after               | D0,7 Q3,3-7,7-3,11 Q8,0-15,7-8,14
return     | not yet                       | L10,13-4,13-0,9-0,4-4,0-10,0-14,4-14,8 L10,5-14,9
"""),
"nature": (("#faffd0", "#c3f06a", "#6cbd3c", "#2f7330", "#0e2413"), "#8ee04a", """
leaf       | the green hand                | Q1,13-0,1-13,1 Q13,1-13,13-1,13 S2,14-10,5
seed       | everything, small             | M7,3-3,6-3,11-7,14 L7,0-7,9
sprout     | it begins                     | L7,5-7,14 W7,7-1,8-0,1 W0,1-6,1-7,7
vine       | it finds the way              | Q5,14-13,10-7,7 Q7,7-1,4-9,0 F0,12-1,8-4,9-3,12 F15,2-14,6-11,5-12,2
oak        | the old friend                | O7,4,5 L7,9-7,14 M3,14-7,14
blossom    | the short joy                 | O7,1,2.4 O7,13,2.4 O1,7,2.4 O13,7,2.4 D7,7 D3,3 D11,3 D3,11 D11,11
acorn      | the forest folded             | L1,5-13,5 M1,5-3,2-7,1 D7,0 M3,7-4,11-7,14
mushroom   | the quiet helper              | L0,7-14,7 W0,7-0,0-7,0 M5,8-5,14-7,14 D5,3 D10,4
antler     | the forest's king             | L7,8-7,14 M7,8-2,6-0,1 M3,6-5,1 M4,14-7,14
tree ring  | every year is kept            | C7,7,6 C7,7,3 D7,7 S13,3-10,6
"""),
"mind": (("#ffffff", "#ffd2f4", "#f07cd0", "#9a3aa8", "#2c0b3a"), "#ff7ad6", """
open eye   | I see                         | W0,7-3,1-7,1 W0,7-3,13-7,13 O7,7,2.4
third eye  | I see behind it               | M7,0-0,13 L0,14-14,14 O7,9,2.4
dream      | the other room                | L0,0-7,0-0,7-7,7 L9,9-13,9-9,13-13,13 D12,3
labyrinth  | lost in thought               | L7,8-7,4-11,4-11,11-3,11-3,0-14,0-14,14-0,14
key        | the thought that opens        | C7,3,3 L7,7-7,14 L7,10-11,10 L7,14-12,14
puppet     | another's hand                | L1,0-13,0 S2,2-2,8 S13,2-13,8 S7,2-7,4 S8,2-8,4 O7,5,1.6 M1,9-7,9 L7,8-7,11 M3,14-7,11
mirror self | who looks back               | L7,0-7,14 G4,2-0,14-4,14 
riddle     | ask again                     | L1,4-3,0-10,0-12,3-11,6-7,8-7,10 L7,13-7,14
tablet     | written, not forgotten        | L1,0-13,0-13,14-1,14-1,0 S5,4-10,4 S5,7-8,7 S10,7-10,7 S5,10-10,10
order      | everything in its place       | C7,7,6 L7,1-7,13 L1,7-13,7
"""),
"venom": (("#fbffc2", "#cdf23c", "#86b81c", "#8a2f9c", "#1d0a26"), "#b4e81e", """
serpent    | it was here first             | L10,0-4,0-1,3-4,6-10,7-13,10-10,14-2,14 D13,1 S15,0-15,1
fang       | the promise                   | L0,0-14,0 G0,2-5,2-5,8-3,15
drip       | wait for it                   | L0,1-14,1 L2,1-2,5 L11,1-11,7 L6,1-6,3 O11,12,1.8 D2,9
web        | every thread tells            | Z7,0-7,15 S0,7-15,7 S0,8-15,8 Z0,0-7,7 Z0,15-7,8 Z7,1-2,2-1,7 Z1,8-2,13-7,14 Z7,4-4,4-4,7 Z4,8-4,11-7,11
spider     | the weaver                    | O7,9,2.8 O7,4,1.4 Z6,6-2,4-2,0 Z5,8-0,7 Z5,10-0,12 Z5,11-3,15
slit eye   | it does not blink             | W0,7-3,1-7,1 W0,7-3,13-7,13 L7,4-7,10
scales     | the second skin               | M7,0-4,3-7,6 L3,7-0,10-3,13-6,10-3,7 L11,7-8,10-11,13-14,10-11,7
coil       | it tightens                   | L7,8-8,6-11,8-9,12-5,12-2,8-3,3-8,0-13,2
widow mark | red under black               | G2,0-7,0-7,15-2,15-6,8-6,7
twin snakes | poison and cure            | W1,1-1,6-7,7 W7,7-1,8-1,13 D3,0 D11,0 D3,14 D11,14
"""),
}


def glyphs(el):
    """[(name, meaning, strokes)] of one element, in atlas order."""
    return [tuple(p.strip() for p in line.split("|")) for line in ELEMENTS[el][2].strip().splitlines()]
