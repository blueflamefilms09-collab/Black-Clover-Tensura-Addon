# Saiyan race tree: FIRST SKETCH (slice 3, not built, waits for the owner's yes)

Every step is a real Tensura race, built like `blackcat/BlackCatRaces`. Tensura lets one race list several next races, so branches work in its menu.
Numbers are first ideas. EP is what the step asks for. Not compared with Tensura's own top races yet: that comes before anything is built.

```
Human -> Saiyan -> Elite Saiyan -> Super Saiyan Blood -+-> Primal Saiyan -----> Primal King
      |                                                +-> Legendary Saiyan --> True Legendary
      |                                                +-> Divine Saiyan --+--> Ultra Instinct
      |                                                                    +--> Ultra Ego
      +-> Half-Saiyan -> Hidden Potential -> Beast
```

| Step | id (new unless marked) | Asks for | Trait in play | Forms it opens |
|---|---|---|---|---|
| Saiyan | `saiyan` (kept) | today's deeds: 20,000 EP, 25 worthy kills, 3 near-death survivals | Zenkai: nearly dying makes you stronger | Kaio-ken, False Super Saiyan |
| Elite Saiyan | `elite_saiyan` | 60,000 EP, 5 foes stronger than you | fights longer, finds strong foes | Super Saiyan |
| Super Saiyan Blood | `super_saiyan_blood` | 200,000 EP, rage: a tamed friend or named companion falls in battle, or 3 more near-deaths | anger adds power | Full Power, 2, 3 |
| Primal Saiyan | `primal_saiyan` | 450,000 EP, Super Saiyan 3 mastered | tail, raw strength, calm mind | 4 |
| Primal King | `primal_king` | 1,200,000 EP, True Hero or True Demon Lord | strongest punches | Full Power 4, 4 Limit Breaker |
| Legendary Saiyan | `legendary_saiyan` | 450,000 EP, win 3 fights that last over a minute against stronger foes | stronger the longer it fights, harder to steer | Legendary (new) |
| True Legendary | `true_legendary` | 1,200,000 EP, True Hero or True Demon Lord | same, no longer loses control | Legendary Full Power (new) |
| Divine Saiyan | `divine_saiyan` | 450,000 EP, the God ritual (with a way to do it alone) | calm god ki, others cannot sense you | God, Blue, Blue Kaio-ken, Perfected Blue |
| Ultra Instinct | `ultra_instinct_saiyan` | 1,500,000 EP, True Hero or True Demon Lord, dodge deeds | dodges by itself | the three Ultra Instinct forms |
| Ultra Ego | `ultra_ego_saiyan` | 1,500,000 EP, True Hero or True Demon Lord, a fight won under 20 % health | stronger the more it is hurt | Ultra Ego (new) |
| Half-Saiyan | `half_saiyan` | second door from Human: 20,000 EP, protect a friend 3 times | learns faster, weaker at first | Super Saiyan, 2 |
| Hidden Potential | `hidden_potential_saiyan` | 300,000 EP, 3 near-deaths | no strain from forms | Ultimate (new) |
| Beast | `beast_saiyan` | 1,300,000 EP, True Hero or True Demon Lord, rage | huge burst, short | Beast (new) |

**Strength, first idea.** The Black Cat's last rank (Thunder Sovereign) has 1,000 health, 1,000,000 aura, attack +6, and asks for 1,000,000 EP. A last-rank Saiyan: about 1,200 health, 1,200,000 aura, attack +7. A bit stronger, and asks for more.

**Old worlds.** Old stage Saiyan stays `saiyan`. Primal becomes `super_saiyan_blood` (its old need was Super Saiyan 3). Divine becomes `divine_saiyan`. Autonomous Martial God becomes `ultra_instinct_saiyan`. Unlocked forms stay unlocked.

**Three ways in, one piece of code:** the evolution, a rare item (idea: "Saiyan Blood Vial", from a Dragon Ball boss), the wish.

**Sources.** English Dragon Ball wiki: Saiyan (Zenkai, hybrids, tail), Legendary Super Saiyan (movies, Super: Broly), Super Saiyan 4 (GT, Daima), Ultra Ego (Super manga), Gohan Beast (Super: Super Hero). Deeds, EP and numbers are my own ideas.

## Update: shown to the owner, waits for the yes
Picture with the current numbers: `docs/previews/dragonball_race_tree.png` (it replaces the numbers above). Last ranks: 2,000,000 EP (Tensura's own last races ask the same), 1200 to 1400 health, attack +8 to +9.
Tensura's numbers, from its jar: Divine Human 980 health / +3, Divine Fighter 940 / +6.5, Divine Oni 1180 / +7, Divine Beast 1180 / +7, Divine Giant 1080 / +14, all 1,000,000 aura, 2,000,000 EP.
Questions asked, with the advice: item and wish Humans only; numbers as above; branch change later by a wish; race branch unlocks God, Blue and Ultra Instinct instead of the Son Goku Ultimate; no Great Ape.
