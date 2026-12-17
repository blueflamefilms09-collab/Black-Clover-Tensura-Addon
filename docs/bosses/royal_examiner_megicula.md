# Royal Knights Examiner and Megicula (5.46.0)

**Source note (rule 10):** the English fandom wiki answered HTTP 402 to the session's fetcher (Megicula, Royal Knights Selection Test), and ja.wikipedia's overview of Black Clover has no page for either; it only confirmed that Noelle's group learned of the demon (メギキュラ), that Asta nullified its magic with anti-magic, and that the exam (王撰騎士団選出試験) was a team tournament. The canon examiner is not named there. So both fights are built on what the mod already had (the Megicula kit in `devil_kits.json`: a curse-warding devil) and on the series as remembered. Not verified against a wiki.

## Royal Knights Examiner (`royal_examiner`, Tier 3, Holy road, floors 40-80, 2600 HP)
Grants the quest placeholder `future/royal_knights_boss`. Signature: **Parry Stance** — blows from the front are turned (no damage, thrown back); three parries wind him (60 ticks open, x1.4). Go round him, wait it out, or use anti-magic. Kit: Wind Blades, Slash, Thrust Lane, Test of Speed, Trial Circle, Crescent Sweep, Final Verdict (locked circle then two rings; a burst breaks the cast).

## Megicula (`megicula`, Tier 4, Abyssal road, floors 60-100, 4800 HP)
Grants `future/devil_arc_megicula`. Signature: **the curse** (1.5 dmg/s, 10 s, jumps to anyone within 3 blocks of a cursed fighter; at most 16 cursed) and **Curse Ward** (takes 35% of every blow; anti-magic cuts through, ends the ward, lifts every curse, leaves him open). Kit: Curse Bolts, Hex Claw, Dark Lance, Hex Field, Rotting Aura, Curse Nova, Withering Death.

## Cost (rule 11)
No entity spawns, no block changes. Per boss: moves use the framework's budgets; Megicula's curse tick runs once a second over at most 16 fighters within 40 blocks (one list scan). Cleared on fight end and on his death.

## Not included
Custom 3D models (the shared person body is used), boss drop tables / trophies / charter grimoire items, voice lines, Better Combat files (bosses, not weapons).
