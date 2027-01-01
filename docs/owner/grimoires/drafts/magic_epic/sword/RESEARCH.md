# Sword Magic: research and sorting

Sources: [ja] Japanese Wikipedia, page of the series; [on] otakusnotes.com "power of Licht"; [cr] titles and thumbnails of the official Crunchyroll clips (episodes 118-119 and around); [pr] prydwen.gg (mobile game). The English fandom wiki could not be opened. The pictures are in `ref/`, for study only.

## (a) Who shows this magic, and how
**Licht**, chief of the elves, attribute "sword", four-leaf grimoire, first owner of the swords Asta carries [ja]. In his hand the Demon-Dweller turns from black to shining; it goes dark again when it leaves him [ja]. In the story he uses only the Dweller and the Demon-Destroyer, never the Demon-Slayer [ja].
- Body: he does nothing big. Running, he goes low with the sword trailing behind; standing, one plain cut; he also blocks with the arms over the head [cr].
- Look: long loose white hair, wide white robe, purple sash; white-silver sword with a row of four-pointed notches; a flat, strong yellow-gold aura with a hard saw-toothed edge [cr]. We use the saw edge and the colours in our own drawing.
- Lumiere's huge cross-shaped sword of light belongs to Light Magic, so no cross-shaped bursts here.

**Canon spells**: Origin Flash (ch. 148: one giant cut with the Dweller, it stopped a storm) [ja][on]; Origin Flash Barrage (ch. 206, many of them over a wide area) [ja][on]; Demon-Dweller Sword: Conquering Eon (ch. 207: takes in the mana of his friends, one cut) [ja][on]; Protecting Light (ch. 210, with Lumiere) and Spirit Light Tree (with Vangeance) [ja][on].

**Sword Summoning**: I found no named character whose magic is "calling swords out of cuts in space". Mars, Jester and Patolli make blades with crystal, mirrors/light and light. So half B is an original magic of this mod and its names are ours.

## (b) Every page
| Page | Goes to | Name | Remark |
|---|---|---|---|
| flying_blade | A, Licht only | canon: Origin Flash | done |
| thousand_swords | A, Licht only | canon: Origin Flash Barrage | five cuts from the hand, not five summoned swords |
| blade_domain | A, Licht only | canon: Conquering Eon | done |
| summon_demon_dweller | A, Licht only | canon sword | white in the hand, dark when it leaves it |
| summon_demon_destroyer | A, Licht only | canon sword | same |
| sword_step | A, basic | original | step, then one cut |
| crescent_wave | A, basic | original | must not become a clean pastel crescent |
| light_thrust | A, basic | original | "light" is misleading here; idea: Straight Thrust |
| rising_cleave | A, basic | original | cut from below |
| sovereign_blade | A, basic | original | too close to Conquering Eon: make it steel, no gold, no helpers |
| blade_flurry | A, basic | original | its text speaks of summoned blades; new text: cuts by hand |
| light_edge | B (propose) | original | a thrown blade: becomes one slit, one sword, one shot |
| sword_storm | B | original | done |
| skyfall_blades | B (propose) | original | five slits straight over the target |
| blade_ward | B (propose) | original | swords stand round the user |
| ultimate_sword | B (propose) | original: Thousand Blades Heaven | the ultimate of half B |
| ripper_cut | does not belong | Slash Magic, Jack the Ripper | move to the Slash book |

Nothing is removed; every move needs the owner's yes.

**Missing in A**: Protecting Light, Spirit Light Tree, one real cut for the Demon-Destroyer (it undoes spells), a guard with the sword that cuts a spell in two, and an ultimate (half A has none once Thousand Blades Heaven moves).
**Missing in B (ideas only, no page, nothing drawn)**: a wall of swords as a shield, a sword that pins one enemy to the ground, changing places with a sword that stands in the field, a slit that swallows an attack and gives it back.

## Wiring notes (drawings only so far, nothing is in the mod)
- **Demon-Destroyer**: the blue ball is `HqSword.foreign`, drawn only while `HqSword.film` is true (the film sets it; in the game it stays false). What the sword does is `undone(m, s, dur, x0, y0, R, len, p)` and works on whatever was cancelled. From the server it needs: the tick of the cancel (s = 0), the place of the cancelled spell seen from the user (now fixed at 4.4 blocks ahead, 0.1 above the hand), its size R (half its height; hold it between 0.4 and 1.6), and one main colour for the threads (now SKY / BLUE / ICE: main, darker, lighter). The spell's own picture must stop on that tick. Today's page only gives the sword, so without a cancel only the sword coming out of the book may be drawn; the swing belongs to the cancel.
- **Sword Step**: the picture stays where he started, he moves with the page's own 6 block dash. The film moves him on ticks 3-6; if the server moves him on tick 0, start the picture at t = 3.
- **Crescent Wave**: flight (ticks 5-14) and burst are one drawing over the length of the shot. With the page's real bolt, draw the flight at the bolt and start the burst where it lands.
- **Light Edge**: one drawing over the whole shot (out of the book 2-7, thrown on 7, in flight 7-13). With the page's real bolt, draw the flight at the bolt and the hit where it lands. If the server shoots on tick 0 the picture comes 7 ticks late.
- **Skyfall Blades**: the five places use the page's own ring formula (3.0, 0.8, angle k * 2.4), but the server counts the angle in world directions, so this drawing must not be turned with the caster. Server hits: ticks 1, 4, 8, 12, 16; blades land on 8, 11, 15, 19, 24.
- **Blade Ward**: the page lasts 200 ticks, the film 100; everything is counted from the start and from the end, so it stretches. The blow that is answered (`STRUCK` = 54) is drawn only while `film` is true; in the game the counter needs the tick and the side of each real hit, sent to the drawing. The attacker's ball is `foreign`, film only.
- **Thousand Blades Heaven**: `LOOSE` = 150 is the page's own wind-up (150 ticks); a server setting can stretch it between 100 and 400, then the drawing needs the real release tick; the three beats 150, 160, 170 follow the page's own pulses 0, 10, 20 after the release. A cancelled wind-up needs an early end, which is not drawn.
- **Damage falls on tick 0** for the hand pages, the cuts are seen on ticks 4-9. Nothing was changed; it is a question for later.
- The steel sword (`sword_steel`) and the leather sheath are props of the films; in the game it is the sword in the hand.

## (c) Not known
- No text source describes the exact posture or colours of Origin Flash; that part comes from a handful of stills and from the clip titles, not from watching the scenes.
- Chapter numbers come from one fan site only.
- The mobile game lists a "Light Swords" skill for Licht [pr]; the manga text I found does not support it, so it is left out.
