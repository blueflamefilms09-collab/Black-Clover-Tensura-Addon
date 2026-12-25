# Devil M1 and magic boost (5.99.0)

Why: double contracts (grimoire + devil) should stand beside Djinn. Source of the numbers: `devil/DevilM1Rules.java`, game side `devil/DevilM1.java`, hooks in `DevilCombat` (melee) and `GrimoireBook` (spells).

## Melee (M1): once a second, from 20 % assimilation
Replaces the old generic effect behind SERVER `devil.attribute.customM1` (false = old behaviour). Every blow also adds devil-magic damage (the plan's share of the blow x power x effectScale; 15 % of max health at most against a player).
| Devil / attribute | M1 | Area | Magic share |
|---|---|---|---|
| Astaroth / TIME | time bubble: the foe and up to 4 near it are stopped in place, Slowness VII, Mining Fatigue IV, Wither (decay) ~5 s | 2.5 | 0.20 |
| Megicula / CURSE | Wither II, Weakness II, Bad Luck 10 s; jumps to 1 more foe | 3 | 0.30 |
| Lucifero / GRAVITY | slams the foe(s) down, Slowness IV | 3 | 0.20 |
| Beelzebub / SPATIAL | tears space: heavy magic damage, 1 more foe takes half | 6 | 0.45 |
| Nahamah / FLAME | burns up to 4 foes around the target | 3 | 0.20 |
| Liebe / ANTI_MAGIC | strips protections, Weakness II | - | 0.35 |
| Zagred / WORD | "Halt": Weakness III, Slowness V 1.5 s | - | 0.20 |
| the other attributes | their old effect, plus devil-magic damage | - | 0.20 |
Foes in the area take half the magic damage and the same effects. Allies and the host's pets are skipped. Effect lengths scale with the power (shorter while the devil is only partly let in).

## Magic boost (SERVER `devil.attribute.boostMagic`, `boostScale`)
With a devil let in: spells last up to +75 % longer (effects the cast puts on foes, and helping effects it puts on the caster), areas and beams up to +75 % wider, and every spell hit carries the devil's own damage on top (up to +50 % of the hit, never more than 15 % of a player's health). The boost is half the melee power (0 to 1.5), so it grows with the tier and the assimilation.

## Cost (rule 11)
Melee: one blow a second per host, one small box query, at most 5 foes. Spells: one attachment lookup per hit and per area query; a thread-local set only around one cast on the server thread (always cleared). No per-tick work, no packets beyond one burst of 24 motes for the time bubble. Not included: spirits (next release), new models, a visible bubble mesh.
