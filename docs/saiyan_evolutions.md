# Saiyan evolutions (5.11.0)

Owner request: the forms and the race must be real evolutions you go up to, not a list you pick from.

## What was already there (KEPT)
* **Forms are earned**, never given: `SaiyanForms.missing` checks Battle Power, Zenkai breakthroughs, training points, the mastery of the form before it (`parent`, `parent2`) and, for the higher ones, the Son Goku Ultimate. The check runs every five seconds (`SaiyanFormEngine.unlockCheck`). Chain: Base -> Super Saiyan -> Full Power / Super Saiyan 2 -> Super Saiyan 3 / Super Saiyan 4 -> Super Full Power 4 -> Limit Breaker; Super Saiyan God -> Blue -> Perfected Blue / Blue Kaio-ken / Ultra Instinct Sign -> Perfected -> True Ultra Instinct; Kaio-ken and False Super Saiyan from the start.
* **The race has four stages** (`SaiyanRaceRules`): Saiyan, Primal Saiyan (Super Saiyan 3 and a high Battle Power), Divine Saiyan (the Super Saiyan God ritual), Autonomous Martial God (Perfected Ultra Instinct, high Battle Power and Zenkai). A stage only rises.

## What changed
* **REPLACED (default only):** `phase.race.realRace` is now **on by default** (it was off, so the stages never ran on a new server and the race looked like a flag). `false` restores the old behaviour. A server that already has `anime_multiverse/saiyan-phase2-server.toml` keeps the value it holds: set `realRace = true` there.
* **NEW:** every evolution is an event (`SaiyanEvolutionFx`, setting `phase.race.evolutionFx`, default on): a title ("EVOLUTION" + the form's name, or "YOUR BLOOD RISES" + the stage), thunder and a level-up sound, a burst of motes in the form's colour, and a line "Next evolutions: ..." that names the forms that evolve out of the one just earned and the first two things each still needs (`SaiyanForms.childrenOf`, `missing`). `false` = the one chat line and the level-up sound of before.
* **KEPT:** every requirement number, the form table, mastery, the stage rules, the buffs and the commands (`/saiyan forms`, `/saiyan stage`).

## Cost (rule 11)
No tick work. Once per evolution of one player: three small title packets, two sounds, one mote burst through the Fx budgets (24 requested, capped by them). Nothing stored, nothing per tick, no client class on the server (pinned by `SaiyanEvolutionSourceScanTest`).

## Not done / honest caveats
* The forms do not yet have a dedicated trial each (for example "survive X while at low health" for Super Saiyan); they still ask for Zenkai breakthroughs, which already are the near-death trigger. If you want a story trial per form, that is a separate release.
* The Great Ape / moon forms stay out (earlier decision: no ape forms; `phase.owner_decisions.apeForms` exists and is off).
* Not seen in a game.
