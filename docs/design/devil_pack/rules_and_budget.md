# Rules and budget: the Devil Contract pack

65 devils across 9 series groups: 25 supreme, 25 high, 13 mid and 2 low, with 458 arts in total. Each writer's full notes are in `_notes_by_series.md`: conflicts, gaps, decisions and the source line for every devil. This file holds the rules that apply to the whole pack, plus the combined lists.

## 1. Capacity: keep the proposal (10 points; Low 1, Mid 2, High 5, Supreme 7; at most 6 Low and 3 Mid)
Why the proposal works: one Supreme (7) leaves 3 points, enough for a Mid plus a Low or three Lows, but never a second Supreme or a High. A player can also hold exactly two Highs (5 + 5). That is the main build choice, "one god or two lords", and it is a good one.

Combinations that become too strong, with the rule for each:
- **Two Highs that both stop or freeze time, or both control minds**, for example Black Clover Astaroth's line, a Fairy Tail gate with Macro, or a Blue Exorcist King. Rule: one *hard control* art (time stop, freeze, mind control, forced stand-still) can be active per player. A second one is locked out until the first ends.
- **Lilith + Nahamah, 10 points.** This pairing is canon. Allow the optional fusion art (Black Clover part A notes), because together they take the whole budget.
- **Nacht's four devils (8 points as Mids)** go over the 3-Mid cap. Keep the cap and add a set bonus for holding 2 or 3 of them (Black Clover part B notes).
- **A Supreme plus Liebe.** Liebe's piercing on top of a Supreme ultimate is the highest burst in the pack. Liebe's arts don't stack with a Supreme ultimate's damage multiplier.

Scarcity note: 25 Supremes is a lot. Consider making Supremes **unique per server** (one holder each) or **quest-locked**. The owner decides.

## 2. Pack-wide rules (every art obeys these; the programmer builds them once)
1. **Hard-control immunity.** After any time stop, freeze, stun, root, sleep, mind control or forced stand-still ends, the target is immune to all hard control for 3× its length (at least 4 s). Bosses take 25% of the duration or are immune where an art says so. One shared tag, `devil_cc_immune_until`, covers it.
2. **Time stop.** Lasts at most 3 s, hits at most 4 non-boss targets, and is never used on players in PvP unless the server allows it. A target with a "time-unbound" art (Black Clover Astaroth's holder, E.N.D.) is not stopped.
3. **Mind control.** Works only on non-boss mobs at or under the health cap the art states. On players it becomes a short forced stand-still or slow (1.5 s at most) and follows rule 1.
4. **Instant kills** (Memento Mori, Curse Crucifixion, Lullaby's song, Darkness's ultimate, Chainsaw Devour and others). These erase only non-boss mobs under the art's health cap. Against players and bosses they deal a capped percentage of max health, shown per art.
5. **Cheat death** (Control's Pact, Chainsaw's Heart Restart, Keyes' revive and others). One per player per 10 minutes across all their contracts, and it can't fire twice in a row.
6. **Summons.** A player has at most 6 summons at once across all contracts. A new summon replaces the oldest.
7. **Teleports and dashes.** After any devil teleport there is a 1 s shared lockout, so shadow and spatial teleports can't be chained.
8. **Silences and magic seals** (Chainsaw Devour, Testarossa's Magic Canceler, Anti-Magic arts). These don't stack. The longest one applies, capped at 8 s, and the target then has 8 s of silence immunity.
9. **No block damage.** Explosion-themed arts (Bomb, Gun, Carrera and others) use explosion particles and sound and deal entity damage only. A named ultimate that "destroys" terrain shows cosmetic debris or restores the blocks.
10. **Status effects.** Use the vanilla list in `_HOUSE_RULES.md`. Haste, slow falling and invisibility also appear in Black Butler and Berserk and are allowed. **Hunger is never used.**
11. **Elements.** Water or rain halves fire arts. Holy and light arts deal 1.25× to devils. Anti-Magic counters every devil art except where an art's `counter` field says otherwise.
12. **Self-harm costs** (Chainsaw Man's body-part flavour, Lucifer's Borrowed Vessel) are paid in health or a short weakness on the holder, never hunger. They can never kill the holder; health stops at 1.

## 3. Balance table (one row per devil; strongest art = its ultimate, or its hardest-hitting art)
| Devil | Series | Rank | Pts | Strongest art | Damage | Weakness (its counter) |
|---|---|---|---|---|---|---|
| Lucifero | Black Clover | supreme | 7 | King of Devils' Descent | extreme | Anti-Magic cuts the aura; scattering beyond 10 blocks; outlast the 12s |
| Beelzebub | Black Clover | supreme | 7 | Dominion of the Lowest Floor | extreme | Anti-Magic; leaving the cube before it seals (1s); equal spatial magic |
| Astaroth | Black Clover | supreme | 7 | The Vanished Hour | extreme | Anti-Magic users are not frozen; bosses immune to the freeze; only 3s |
| Megicula | Black Clover | supreme | 7 | Malevolent Femcantation | extreme | Anti-Magic or anti-curse ends it early; killing the holder; spreading beyond 14 blocks |
| Lucifugus | Black Clover | high | 5 | Fall of House Faust | extreme | Leave before it seals (1s); Light Magic at Arcane strength or Anti-Magic breaks the dome |
| Adramelech | Black Clover | high | 5 | Hoarder's Daybreak | extreme | Leave the radius; Dark Magic shield absorbs strikes; hit the airborne holder |
| Baal | Black Clover | high | 5 | Atmospheric Execution | extreme | Break line of sight during the 2s mark window; interrupting the holder cancels it |
| Belphegor | Black Clover | high | 5 | Fourth-Floor Abyss | extreme | Leave the sphere; Demon Fire or strong fire evaporates a hole (shortens to 4s) |
| Asmodeus | Black Clover | high | 5 | Fools' Crusade | extreme | Water arts melt them; focus the holder; Anti-Magic |
| Lilith | Black Clover | high | 5 | Feathered Glacier | extreme | Be outside 8 blocks; Demon Fire or fire resistance cuts freeze time in half; bosses immune to the freeze |
| Nahamah | Black Clover | high | 5 | Hell's Left Hand | extreme | 1s wind-up tell; Demon Ice or water halves damage; leave the area |
| Zagred | Black Clover | mid | 2 | Word: Fall | high | Moving out of the shadow in the 1 s warning; it is easy to read. |
| Gimodelo | Black Clover | mid | 2 | Hound Jaws | high | Staying more than 6 blocks away; light-based spells or a light source above the target cancel the heads (house |
| Slotos | Black Clover | mid | 2 | Stampede Kick | high | Sidestepping the straight line; bodies that turn to fire or mist in canon would pass through: elemental shapes |
| Plumede | Black Clover | mid | 2 | Dark Prison Hunting Ground | mid | Leaving the dome, light-element area spells (cancel early), Anti-Magic. Glowing from another source still show |
| Walgner | Black Clover | mid | 2 | Dawn Crow | low | Being behind or beside the holder; a deafness-style resistance or Anti-Magic cleanse; the 15 s immunity stops  |
| Liebe | Black Clover | low | 1 | Brotherhood Spark | high | Outlasting it: the 30 s timer and the 10 s backlash window are the opening. Cannot be refreshed early. |
| Control Devil (Makima) | Chainsaw Man | supreme | 7 | Conquest | extreme | Bosses do not kneel; Anti-Magic shrinks the duration to 3 s; the caster is rooted while it lasts. |
| Darkness Devil | Chainsaw Man | supreme | 7 | Door in the Sky | extreme | Light: every source of fire or light-based magic within the area reduces the final pulse by 20% (max 60%). Ant |
| Chainsaw Devil (Pochita) | Chainsaw Man | supreme | 7 | Devour (Erasure) | extreme | Must close to 8 blocks; the 0.5 s lunge can be dodged; Anti-Magic prevents the seal. |
| Satan | Blue Exorcist | supreme | 7 | Gehenna Gate | extreme | Destroying the gate's heart (a hittable point, 60 hp) ends it early; bosses take half beam damage. |
| Lucifer | Blue Exorcist | supreme | 7 | Let There Be Light | extreme | Interrupting the holder during the 3s charge (any hit over 4 hearts cancels it, half cooldown refunded); being |
| Mephisto Pheles (Samael) | Blue Exorcist | supreme | 7 | Verweile Doch | low | Anti-Magic holders and bosses resist; it cannot be recast on the same target within 60s. |
| Diablo (Noir, Primordial Black) | That Time I Got Reincarnated as a Slime | supreme | 7 | End of World | extreme | Break line of sight or leave 12 blocks during the cast; Anti-Magic halves it. |
| Testarossa (Blanc, Primordial White) | That Time I Got Reincarnated as a Slime | supreme | 7 | Nihilistic End | extreme | Leave 12 blocks during stage 1; Anti-Magic halves it. |
| Carrera (Jaune, Primordial Yellow) | That Time I Got Reincarnated as a Slime | supreme | 7 | Abyss Annihilation | extreme | Get 10+ blocks from the core in the 2s; Anti-Magic halves it. |
| Ultima (Violet, Primordial Violet) | That Time I Got Reincarnated as a Slime | supreme | 7 | Limit End | extreme | Clear Rot (milk, Anti-Magic cleanse) before the 3s ends; never let Rot stack. |
| Guy Crimson (Rouge, Primordial Red) | That Time I Got Reincarnated as a Slime | supreme | 7 | Abyss Throne | extreme | Scatter beyond 12 blocks during the 2s; Anti-Magic halves it. |
| Misery (Vert, Primordial Green) | That Time I Got Reincarnated as a Slime | supreme | 7 | Emerald Cathedral | high | Leave before it closes (1s raise); Anti-Magic ends it early with no collapse. |
| Rain (Bleu, Primordial Blue) | That Time I Got Reincarnated as a Slime | supreme | 7 | Masterpiece: Blue Requiem | high | Leave 12 blocks; kill doubles to cut the volley; Anti-Magic halves it. |
| Hall of Hell (the Twelve Demons) | Dororo | supreme | 7 | Open the Hall of Hell | extreme | leaving the ring; an attacker who breaks line to the holder; Anti-Magic shortens it to 6s |
| Void | Berserk | supreme | 7 | The Interstice | extreme | leaving the sphere; Anti-Magic shortens it to 6s; it ends if the holder is knocked out |
| Slan | Berserk | supreme | 7 | Sea of the Goddess | extreme | water-based shields, leaving the tide, Anti-Magic halves it |
| Ubik | Berserk | supreme | 7 | The Fortune Teller's Tent | high | area attacks that pop all decoys at once; leaving the tent; Anti-Magic |
| Conrad | Berserk | supreme | 7 | The Rising Altar | extreme | ranged and flying attackers reach the holder; Anti-Magic shortens it to 6s; undead ignore the poison |
| Femto | Berserk | supreme | 7 | Hawk of Darkness | extreme | Anti-Magic shortens it to 6s; leaving the sphere; magic damage still hits the holder |
| Mard Geer Tartaros | Fairy Tail | supreme | 7 | Memento Mori | extreme | Devil Slayer magic holders are immune; leave the mist during the 1.5s wind-up; Anti-Magic cancels the cast. |
| E.N.D. (Etherious Natsu Dragneel) | Fairy Tail | supreme | 7 | Demon King's Inferno | extreme | Water or rain zones halve it; leaving the radius; fire immunity. |
| Gun Devil | Chainsaw Man | high | 5 | November 18th | extreme | Full cover; Anti-Magic ends it; the caster cannot move while firing. |
| Bomb Devil | Chainsaw Man | high | 5 | Carpet of Fuses | extreme | Water: charges that land in water fizzle. Run outward between blasts. |
| Sebastian Michaelis | Black Butler | high | 5 | True Form: Tea-Brown No More | extreme | a Death-Scythe-like holy or anti-demon weapon, Anti-Magic, or simply leaving the 10-block sphere |
| Azazel | Blue Exorcist | high | 5 | Manifestation of the King of Spirits | extreme | Getting beyond 10 blocks between waves; Anti-Magic halves it. |
| Iblis | Blue Exorcist | high | 5 | Serpent Queen of Fire | extreme | Water and ice arts deal double to her in this form; bosses take 50% from the sweep. |
| Egyn | Blue Exorcist | high | 5 | Sea God's Tide | extreme | Climbing above the 3-block wave height; bosses are not dragged and take 50%. |
| Astaroth | Blue Exorcist | high | 5 | Pestilence King | extreme | A fatal verse: a holy/exorcism art or Anti-Magic ends the form at once; bosses take 50%. |
| Amaimon | Blue Exorcist | high | 5 | Colossus of the King of Earth | extreme | The colossus has an eye weak point; striking the holder in it ends the art. Bosses take 50%. |
| Beelzebub | Blue Exorcist | high | 5 | Hive Sovereign | extreme | Area fire; killing the moth ends the swarm's speed bonus. Bosses take 50%. |
| Kyôka | Fairy Tail | high | 5 | Enhancement Torrent | high | Leaving the radius; Anti-Magic; killing the holder's momentum with knockback. |
| Seilah | Fairy Tail | high | 5 | Demonic Eye Unleashed | extreme | Staying out of the arc; strong shields; Anti-Magic during the 1s charge. |
| Silver Fullbuster | Fairy Tail | high | 5 | Eternal Frost Seal | high | Being outside the radius; fire-immune or ice-immune targets take half; Anti-Magic. |
| Tempester | Fairy Tail | high | 5 | Magical Barrier Particles | high | Leaving the cloud; wind arts blow it away early; non-mages lose no mana. |
| Jackal | Fairy Tail | high | 5 | Final Detonation | extreme | Getting out during the 1.2s glow; blast resistance. |
| Franmalth | Fairy Tail | high | 5 | Amaterasu Formula 28 | extreme | Leaving the seals during the 1.2s trace; Anti-Magic breaks the seals. |
| Torafuzar | Fairy Tail | high | 5 | Sea of Darkness | high | Leaving the radius; flight above the dome; stunning the holder. |
| Keyes | Fairy Tail | high | 5 | Judgment of Malefic Star | extreme | Breaking line of sight; Anti-Magic; light/holy arts halve it. |
| Ezel | Fairy Tail | high | 5 | Tenga Goken: Five Swords | extreme | Leaving the 20-block line; strong shields; Anti-Magic during the 0.5s wind-up. |
| Angel Devil | Chainsaw Man | mid | 2 | Usage: Five Years / Ten Years | high | Deny Years (armour), kite the caster for 10 s. |
| Fox Devil | Chainsaw Man | mid | 2 | Kon! | high | Step out of the smoke puff during the 0.5 s telegraph; Speed halves the damage. |
| Curse Devil | Chainsaw Man | mid | 2 | Curse: Crucifixion | high | Clear the marks (break contact for 10 s), Anti-Magic, or kill the caster first; cannot start without 3 marks. |
| Future Devil | Chainsaw Man | mid | 2 | Foreseen Counter | mid | Do not attack into the stance; ranged attacks are not countered. |
| Ghost Devil | Chainsaw Man | mid | 2 | Take More of Me | high | Magic or enchanted weapons can cut it; a target who feels no fear (full health) is ignored by its grabs. |
| Claude Faustus | Black Butler | mid | 2 | Steel-Cutting Thread | mid | fire burns the thread early; blocking with a shield stops the cut |
| Deliora | Fairy Tail | mid | 2 | Disaster Strike | high | Ice shields block it; line of sight. |
| Lullaby | Fairy Tail | mid | 2 | Lullaby | high | Hitting the holder; leaving the 10 blocks; bosses take only the wither. |
| Lamy | Fairy Tail | low | 1 | Slip Guard | low | Melee; beams; area damage. |

## 4. Conflict list (merged; details per series in `_notes_by_series.md`)
- **Two Astaroths** (Black Clover `astaroth`, Blue Exorcist `astaroth_be`): time versus rot. They don't overlap, but use different display names in game.
- **Two Beelzebubs** (`beelzebub` spatial, `beelzebub_be` insects/NOT CANON): different shapes. Same naming fix.
- **Two Lucifers** (`lucifero` gravity, `lucifer_be` light): fine.
- **Gravity:** Lucifero owns wide gravity fields; Femto's Crushing Point is a single point. Carrera's design has no gravity at all, to stay clear of Tensura's Gravity Collapse.
- **Time:** Black Clover Astaroth, Guy Crimson's Time Stop (1.5 s, 4 targets) and others → rules 1–2.
- **Shadow teleports** (Nacht's devils, Lucifugus and others) → rule 7.
- **Mind control** (Control Devil, Seilah's Macro, Megicula's Unbound Slave, Diablo with no charm) → rule 3.
- **Instant kills and cheat death** → rules 4–5.
- **Silences** (Chainsaw Devour, Testarossa, Liebe) → rule 8.
- **Tensura Reincarnated overlap:** names and powers were checked against version 2.0.1.3. Misery's "Spatial Motion" has the same name as a base-mod skill, so rename it in game.

## 5. Cannot research, or thin canon (marked NOT CANON in the files)
- **Black Clover:** no wiki looks for Astaroth, Baal, Belphegor or Asmodeus. Most arts for Baal, Belphegor and Asmodeus are design guesses anchored on their Paladin hosts. Gimodelo's Hunting Howl is a full guess.
- **Chainsaw Man:** Bomb Devil's full form (the wiki only covers Reze); Control is based on Makima, not Nayuta.
- **Blue Exorcist:** Beelzebub and Azazel have almost no canon powers. Egyn's kin shapes are guesses.
- **Tensura:** Misery (Vert) and Rain (Bleu) are mostly guesses, as are all Primordial horns and wings except Ultima's twelve wings.
- **Black Butler / Berserk:** Void's stitched eyes, Slan's wings, Conrad's jaw and Femto's helm details are from memory and marked as such.
- **Fairy Tail:** none; all from the English wiki.

## 6. Needs the owner's decision
1. Make Supremes unique per server or quest-locked? (section 1)
2. Black Clover: Astaroth and Megicula share one ruler seat; can both be contracted? Add Baal, Belphegor, Asmodeus, Lucifugus and Adramelech to the mod's `Devil` enum.
3. Liebe: keep him Low (recommended) or raise him to Mid; he should never merge. Zagred is Mid by canon; raise him to High so he can merge?
4. Chainsaw Man: Chainsaw as Supreme, Gun as High, and Control as Makima rather than Nayuta.
5. Blue Exorcist: is Mephisto Supreme or High? Is Satan contractable at all?
6. Tensura: should Guy keep Time Stop? Ids use the names they took (Diablo and so on), not the colours.
7. Dororo as one Supreme contract (current) or separate `asura` and `nue` entries?
8. Berserk: should Ubik and Conrad drop to High?
9. Black Butler: raise Claude Faustus to High (spare merge lines exist)? Add Hannah as a Low?
10. Fairy Tail: Silver is human but held a Nine Demon Gates seat, so keep or drop him? Show E.N.D. only as "E.N.D." rather than Natsu? Rename the id `end` to `end_zeref`?
