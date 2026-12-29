# Sealing Magic: can one player be sealed all the time?

Only a list and a proposal. Nothing was changed.

**Short answer: yes.** Two pages of the basic book are enough to keep one player's grimoire shut about nine tenths of the time, with four it is always shut. Nothing in the rules stops it; only the caster's mana does.

What a seal does: the player cannot cast any grimoire spell and gets "Your grimoire has been sealed!". Weapons and other skills still work. Creatures and bosses are not sealed, they only get weaker for the time.

"Wait" is the real time until the spell can be used again on the normal server setting (60%), before gear shortens it.

## 1. The pages today
| Page | On one player | Wait | Shut, if only this page is used | Can be spammed? |
|---|---|---|---|---|
| `seal_stamp` Sealing Stamp | shut 2 s, slow | 3 s | 67% | **Yes, the worst:** cheap, and up to 4 foes |
| `seal` Seal | shut 5 s, weaker | 9 s | 56% | **Yes** |
| `branching_array` Branching Array (Secre only) | everyone near shut 5 s | 9 s | 56% | **Yes**, a whole group |
| `random_seal` Sigil Combo | random: shut 5 to 13 s, **or** nearly unable to move 5 to 13 s, **or** loses 12 to 28% mana at once and 2% more each second | 5 s | about 1 in 3 casts shuts | **Yes.** The hold ignores both the 12 s pause and the 3 s limit all other holding spells obey |
| `trinity_seal` Trinity Seal | shut 6 s, loses 30% mana | 18 s | 33% | Together with others |
| `eternal_prison` Eternal Prison (Secre only) | locked in a cube 6 s, cannot be hurt either | 18 s | 33% | Has the 12 s pause, but ignores the 3 s limit |
| `grand_seal` Grand Seal | everyone near shut 4 s | 18 s | 22% | Together with others |
| `forbidden_seal_art` Forbidden Seal Art | shut 8 s, held up to 3 s | 45 s | 18% | Little |
| `sealing_chains` Sealing Chains | shut and held up to 3 s | 5 s, but 12 s pause | 25%, then less | **No, this one is fair:** each repeat within 30 s lasts half as long, then a quarter |
| `sealing_needles`, `seal_rune_lattice`, `seal_gate_closing`, `seal_sigil_burst`, `seal_sigil_field`, `seal_pillars` | hurt, "Magic Jamming" 1.5 to 2.5 s, some slow | 4 to 14 s | 0% | No: the jamming does not stop a grimoire today (see `quiet_spells.md`) |
| `seal_barrier`, `seal_ward_mark`, `protective_seal`, `inverse_release`, `wound_sealing`, `orbital_bind` | protect or heal | | | No |

**The two worst together:** Seal for 5 seconds, Stamp for 2, about one second free, then again.

**Four more things that were found**
- A short seal **replaces** a long one: a Stamp right after a Trinity Seal shortens it from 6 to 2 seconds. That was a mistake; fixed: the seal that ends later stays (`ManaLaw.seal`).
- A player with 300 health or more counts as a boss, so a very strong player is shut for 1 second only. The problem above hits weaker players.
- **Key Magic is even worse than Sealing:** Janus Baptism shuts a player for 5 seconds and can be cast every 5 seconds. One page is enough to shut somebody the whole time, and it also stops the player's other skills.
- Other pages can shut a grimoire too: Locked Domain (Key Magic: as long as you stand in it, 7 s), and Iron Chain Formation (Chain Magic, has the 12 s pause). A rule should count for all of them.

## 2. Proposal: one rule for every seal
| Rule | Today | Proposal |
|---|---|---|
| Longest single seal on a player | 13 s | 5 s; signature pages 6 s; bosses 1 s as today |
| Free time after a seal | none | **6 seconds in which that player cannot be sealed again, by anybody** |
| Sealed again within 30 s | full length | half, then a quarter (the rule Sealing Chains already has) |
| Short seal on a long one | shortens it | the longer one stays |
| Sigil Combo, holding form | 5 to 13 s, no pause | 3 s at most, uses the shared 12 s pause |
| Sigil Combo, mana form | up to about half of the mana in one cast | 30% at most from one target in 30 s, Trinity Seal counted in |
| Stamp | shuts 2 s | shuts 1 s; damage and slowness stay |
| Eternal Prison | 6 s | 3 s on players, 6 s on creatures |
| Way out | an ally's page | Ward Mark set before eats one seal; an ally can free you, as today |

**What this gives:** in the first 11 seconds a player is shut for 5 at most, then 2.5 out of 8.5, then about 1.3 out of 7.3. Never more than 45%, and over half a minute about a third, no matter how many sealers there are.

Costs nothing noticeable: two small numbers per sealed player, no extra creatures, no extra messages. One setting would bring back today's behaviour, and one admin command would clear a player's seal and its pause.

The Sealing ultimate is not part of this list; it has its own approved numbers.

## 3. Questions for you
1. The rule in section 2: yes?
2. Six free seconds after a seal: is that right, or 4 (harder) or 8 (softer)?
3. Should it also count for Key and Chain Magic? Recommendation: yes, or everybody just changes the book.
4. Should very strong players (300 health or more) be shut as long as other players? Recommendation: yes, once the rule is in.
