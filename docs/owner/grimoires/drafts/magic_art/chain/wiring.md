# Chain Magic: wiring (nothing here is done; no damage, timing or text was changed)
Class HqChain. Figures chain_{spear,arrow,kunai,viper,sting,ball,grapple,hook}.txt (Blender, models.py) and one sheet, tex/magic_kit_draft.png (nearest, whole). rows.txt is ready to use.

| page | rows.txt | what the server could do better |
|---|---|---|
| chain_strike | the bolt's bits hidden, one chain sent with the cast | the chain is always 22 blocks long; stop it at the wall the bolt hits |
| chain_whip | cast 20 ticks | damage at 0, the end of the whip passes the middle at about 3.5 |
| scorpio_chain | cast 20, burst 26 on the foe | drawn to hit at tick 5.8, like the damage |
| pitless_viper | five casts of 14, the last bite sends the coil (burst 26) | the bodies come out of the ground without a torn hole, because a cast does not know where the ground is |
| kunai_chains | one fan of five on the first line (`!`) | with several foes the fan closes on the first one only |
| heavy_chain | cast 14 with the swing, zone 32 where it lands | lands at tick 8, like the damage |
| grapple_chain | cast 18, burst 18 | the near end of the chain runs after the caster by itself; it is not tied to the player |
| chain_aegis | zone following the caster, 160 ticks | a lash every 10 ticks in a fixed order of directions, not at the struck foe |
| chain_cage | zone, 100 ticks | shakes every 20 ticks |
| iron_chain_formation | three chains from the hand (`!`), then the binding as a zone where the foe stood | if the foe is moved the binding stays behind; let the zone follow the foe |
| chain_reckoning | zone round the caster, cast and burst on each foe | nothing |
| chain_hook_throw | the server's own bits hidden, one hook that stops at the first body (`>`) | nothing |
| chain_whirl | zone x3, 30 ticks | nothing |
| chain_downpour | one zone; the circle is hidden | new chains land about every 3 ticks, damage every 10 |
| ultimate_chain | one zone for the whole spell, 250 ticks | the great chains strike at 151, three pulls at about 163, 174 and 185, all falls at 224 |

**Left out: chain_armament.** The chained fists have to follow the player's arms, which a drawing of this kind cannot do. It has no line in rows.txt and keeps its old look.

## Cost at most
Faces of one drawing: formation 2277, kunai 2253, ultimate 2139, cage 2125; every other page under 1900. Far away `chain` takes fewer and bigger links. Parts that are sent several times: viper 916, reckoning on a foe 653, formation cast once per volley. No memory taken while drawing, no new entities, no new packets but the one extra visual of strike, hook and ultimate.

## Sources
The repo's copy of the English wiki (chain_magic, magic_binding_iron_chain_formation) and docs/owner/grimoires/CHAIN_STUDY.md. Canon: iron_chain_formation, pitless_viper, scorpio_chain, heavy_chain. The others are own designs on the mod's description.

## Not seen
Nothing was seen in the real game: only stills in the film tool (first person, from behind, from the front).
