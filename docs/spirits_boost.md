# Spirits update (6.2.0): spirits at Djinn level

Djinn acts: 5-12 raw through the balance law (45 % cap), x1.35 in Full Equip. Spirit casts were 7-12 raw but recast every 1.5-4.5 s with only a 0.6-1.6 power factor, the Light beam was 3-4.5 raw (cap 5), and the Spirit Dive lent only half of its attack bonus to spells.

Setting: `spiritcontrol` server config `spiritBoost` (default true). false = the old numbers everywhere.

- Spirit Control (Salamander, Sylph, Undine, Gnome, Lord ...): cast damage x(1 + 0.6 x trust/100), recast cooldown x(1 - 0.3 x trust/100). `maxDamagePerCast` (60) and the server casts per second ceiling still stand.
- Spirit of Light: beam raw x1.5 (cub) / x1.6 (seraph), raw cap 5 -> 8. Still goes through `LightBook.lightHit`, the balance law and its caps.
- Spirit Dive (Fire, Water, Wind, Earth): the dive lends spells 0.8 of its attack bonus (was 0.5).

Cost: no new entities, packets, scans or ticks; only multipliers on existing casts. Worst case is unchanged: casts per second stay capped (24 server-wide), beam hits stay capped (pierce 4, 256 candidates).
Not included: new models, VFX, spirit AoE. Not seen in a game.
