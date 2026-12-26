# Social class (7.24.0)

What a class gives and costs. It counts from the day a grimoire accepts you; before that every player is a Commoner in name only. The class never blocks anything.

| Class | You get | You pay |
|---|---|---|
| Commoner | EP +10 %, mastery +10 %, skill learning +5 % | spells hit 3 % weaker |
| Peasant | max health +10 %, speed +3 %, gold stars +10 %, hungry 15 % slower | spells hit 4 % weaker and cost 5 % more |
| Noble | spells hit 4 % harder and cost 3 % less, mastery +5 %, magicule and aura regeneration +10 % | armor -1, Hub prices +5 % |
| Royalty | luck +1, spells cost 5 % less, magicule and aura regeneration +10 %, EP +3 %, Hub prices -5 % | max health -2, gold stars -10 % |

- **Where the numbers are:** `data/anime_multiverse/tower/class_rules.json` (a datapack can replace it, `/reload` applies it). A bad file writes one line in the log and the built-in numbers are used.
- **Server settings** (`anime_multiverse/multiverse-server.toml`, section `class`): `rework` (true; false = the old numbers exactly, for everybody) and `strengthPercent` (100; 0 = no effect, 200 = double). A change reaches online players within two seconds.
- **Admin:** `/multiverse profile class <player>` shows the class and its effects, `/multiverse profile class <player> <class>` sets it. A player without a grimoire shows "nothing until a grimoire accepts you".
- **Where a player sees it:** the wizard's message, and the Multiverse status screen: point at the Mana panel.
- **EP** never raises max magicule by itself: it makes each gain bigger. It works on Tensura's kill gains (`MAGICULE_GAIN`, `AURA_GAIN`) and on this mod's own EP gifts (`TensuraBridge.addBaseEp`), once each.
- **Mastery** reaches Tensura skills, the grimoire, Beast Will, Saiyan forms, weapon forms, lord weapons, devil mastery and the Shinso System. Not included: signed pact deals (ten deals must stay ten) and gacha rolls (they have a daily limit).
- **Gains add up**, they do not multiply: Commoner 10 % + Diamond Kingdom 10 % = 20 %.
- **Cost, worst case per player:** every 40 ticks one lookup and four small values for a Peasant's hunger; attributes are only touched when something changed (32 modifiers at most); no new packets, no entities.
- **Tests:** `ClassRulesTest`, self-test `class.rules`.
