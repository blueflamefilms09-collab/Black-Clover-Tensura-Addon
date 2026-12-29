# Stacking effects (owner's idea, 29 Dec): a proposal, nothing is built or changed yet

**Decided by the owner:** some spells hit hard; others are weaker, but every hit adds a stack of the magic's effect.
Most stacks on one target: **3** for basic grimoires, **6** for four-leaf, **10** for five-leaf (cover tier 3 / 4 / 5, so the matching Spade, Heart and Diamond covers count the same; the black and the god-tier book count as five-leaf).
Examples named: Glass = bleeding, Spatial = the damage that cannot be healed, Ice = Minecraft's freezing plus a second one.

**Waits for the owner's yes:** every number below.

## Rules
- Quick spells (recharge up to 8 s) add one stack per hit, at most one every half second per caster and target, so a spell of many small hits does not fill it at once. They hit 15% lighter.
- Big spells (longer recharge, ultimates) add no stack and hit 15% harder.
- A new stack starts the time again. Bosses feel half. Players too, and they are never held longer than 1 second.
- The effects that hurt take a share of the hit that caused them, so they grow with the caster and stay under the balance law's caps. The leaf power (four-leaf x2.5, five-leaf x6 damage) is already in that hit.

## The effects

| Effect | One stack | Full at 3 / 6 / 10 | Lasts | Ends early by |
|---|---|---|---|---|
| Bleeding | 3% of the hit each second | 9 / 18 / 30% each second | 6 s | any healing spell |
| Burning | 3% of the hit each second | 9 / 18 / 30% each second | 6 s | water |
| Poisoned | 2% of the hit each second | 6 / 12 / 20% each second | 10 s | milk, healing spell |
| Freezing | frost on the body (the vanilla look), 5% slower | 15 / 30 / 50% slower; at full: frozen solid 1 / 1.5 / 2 s, then the stacks are gone and it cannot freeze solid again for 8 s | 6 s | fire |
| Shocked | attacks 4% slower | 12 / 24 / 40% slower | 5 s | time |
| Severed space | 3% of maximum health cannot be healed (Tensura's Severance) | 9 / 18 / 30%; bosses 10% at most | 60 s | time |
| Crushed | 4% slower, falls faster | 12 / 24 / 40% slower; at full no jumping | 5 s | time |
| Drained | mana comes back 6% slower | 18 / 36 / 60% slower | 8 s | time |
| Cursed | healing works 5% less | 15 / 30 / 50% less | 10 s | Curse-Warding Magic |
| Cracked | armour counts 3% less | 9 / 18 / 30% less | 8 s | time |
| Dazed | sees and aims worse: 3% of its hits miss | 9 / 18 / 30% miss | 5 s | time |

## Which magic gives which
- **Bleeding:** Glass, Slash, Sword, Sword Summoning, Bone, Blood, Briar, Cherry Blossom, Thread, Nail, Spike, Beast, Scale, Body
- **Burning:** Flame, Magma, Explosion, Demon Fire, Black Oil
- **Poisoned:** Poison, Poison Plant, Fungus, Mercury, Copper, Bronze
- **Freezing:** Ice, Snow, Ice Wedge, Demon Ice
- **Shocked:** Lightning, Storm, Shakudo
- **Severed space:** Spatial, Compass, Permeation, Switching
- **Crushed:** Gravity, Earth, Rock, Stone, Sandstone, Iron, Mud, Chain, Water, Demon Water, Vortex, Mineral
- **Drained:** Dark, Shadow, World Tree, Plant, Vine, Tree, Food, Recombination, Sealing, Anti-Magic
- **Cursed:** Curse, Soul, Soul Corpse, Demon Beast, Demon Light, Ash, Red Ochre
- **Cracked:** Light, Star, Steel, Crystal, Corundum, Wind, Wing, Creation, Legion, Barrier, Key
- **Dazed:** Mist, Sand, Smoke, Mirror, Sound, Song, Dream, Bubble, Cotton, Painting, Eye, Eyeball, Butoh, Kotodama, Game, Dice, Air, Gel, Mucus
- **As it is today:** Time (its own effects), Copy and Transmutation (they use the effect of the magic they take), Curse-Warding, Modification (becomes an item), Reinforcement

## Cost
Only creatures with a stack are looked at, once a second, at most 256 on a server; no new entities; the icon and the number travel with the ordinary effect packet. One setting switches it off (= today), one admin command gives and clears stacks.
