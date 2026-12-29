# Cotton and Food: what the story does, what our pages do, smallest change (29 Dec, a proposal; nothing is changed, all numbers stay)
Sources: stills of episodes 105 and 114, season summaries for 25, 45, 48, 53, 113, 137, 164. "List only" = named in our page list, no picture seen.
**Cotton in the anime:** sheep cooks work round one table, carry plates about and feed tired friends, who then blaze in the aura of their OWN magic. A giant sheep crushes foes; cotton is a springboard.
**Food in the anime (from 114):** the sheep becomes a giant grey wolf with a red napkin, fork and knife. It sucks whole spells into its mouth, and Charmy fights on, stronger, in an orange aura.

| Cotton page | Real or ours | Today | Smallest change |
|---|---|---|---|
| sleeping_sheep_strike | real | hits, slows, blinds | the foe falls asleep in the wool, a hit wakes it |
| sheep_cook | real | heals and feeds everyone at once, no mana | plates are carried to each friend, eating gives MANA back (the biggest gap) |
| sheep_bondage, cotton_cloud, fluffy_sheep_cushion | list only | hold / carry / catch | keep |
| gourmets_bite, gluttons_banquet | belong to FOOD | eat mana and shots | list under Food (the second doubles a page there) |
| cotton_candy_snack | ours, fits | small heal | a sheep hands it over, a little mana |
| drowsy_wool_mist, sleepy_sheep_parade, ultimate_cotton | ours, fit | damage and slowness | end in real sleep |
| cotton_ball_toss, wool_volley | ours, plain shots | damage | hits stick as wool that holds |
| cotton_spring, lamb_charge, sheep_stampede, warm_wool_blanket, cotton_meadow, wool_wall | ours, fit | | keep |

| Food page | Real or ours | Today | Smallest change |
|---|---|---|---|
| glutton_s_banquet | real | eats shots, gives mana and health, then bites | works like the anime; the gain must be SEEN (orange aura) |
| silver_platter, full_stomach, hearty_meal, midnight_feast, banquet_table, mana_munch | ours, fit | eat shots / heal, feed, give mana | keep |
| restoring_plate | ours, fits | heals only | a little mana |
| starving_rush | ours | bites that heal | the bites take mana |
| fork_skewer, carving_cleave | ours, straying | thrown fork, knife cut | the wolf's cutlery: what it spears, shots too, goes to its mouth |
| food_strike | ours, straying | plain bolt | serves back a piece of eaten magic |
| pie_barrage | ours, straying | five pies | cooked from eaten spells: stronger right after eating |
| rotten_feast, spice_burst, syrup_flood | ours, stray furthest | poison, fire, slow field | badly digested magic, spat back after eating; or a question for the owner |
| ultimate_food | ours, fits | a maw pulls foes in | also eats every spell in the area |

## Built, switched off: all numbers (2026-12-29)
Each magic has a switch: `anime_multiverse/magic-functions-server.toml` (`cotton`, `food`, `blood`), or `/multiverse functions <magic> true`. Damage, costs and waits of the pages stay as they are, except where the table says so.

| Magic | What | Now | New | Why |
|---|---|---|---|---|
| Cotton | Sheep Cook, mana for each friend | none | 10% | friends who ate fight on; once in 45 s |
| Cotton | Cotton Candy Snack, mana | none | 2% | a snack, once in 10 s |
| Cotton | Sleeping Sheep Strike, Drowsy Wool Mist | slow for 3 s / 5 s | real sleep, 3 s | their names; a hit wakes |
| Cotton | Sleepy Sheep Parade | slow for 4 s | real sleep, 4 s (players 3 s) | the same |
| Cotton | Ultimate Cotton | its harmful effects | those, then sleep, 5 s (players 3 s) | the same |
| Cotton | rest before the same foe sleeps again | - | 10 s | nobody is kept asleep |
| Cotton | Cotton Ball Toss, Wool Volley | push / slow | also held 1.5 s, then 5 s without | wool sticks |
| Food | Glutton's Banquet, a flying grimoire spell | flies through | eaten: 5% mana and 1 heart | the wolf eats spells |
| Food | spells that give mana in one meal | no limit (arrows) | 6 of the newly eaten kind (30%) | no endless mana |
| Food | Restoring Plate, mana | none | 3% | a plate brings mana back |
| Food | Starving Rush, mana taken | none | 3% of the foe's | a hungry bite |
| Food | Giant Fork, Carving Knife | damage only | up to 3 flying spells (3% each), 2% of the foe's mana | the wolf's cutlery |
| Food | Feast Strike after eating | 8 | 12, three times | eaten magic served back |
| Food | Pie Barrage while well fed (15 s) | 5 a pie | 6.5 a pie | stronger after a meal |
| Food | Ultimate Food | damage | also eats 6 spells a blow, 5% each | the same maw, bigger |
| Blood | Puppet Bloodflow | hit, held up to 3 s | also steered; blow of 4 on the next foe, once a second | she moves Asta like a doll |
| Blood | Scaffold of Fresh Blood | one burst | also stands 5 s, holds 6 foes up to 3 s once | her lake of blood |
| Blood | Blood Cocoon | 25% for yourself | 25% for you or the friend you look at | she heals Asta |

A boss is held 1 second at most, and holding the same one again soon gets shorter: that law is older and stays.

Questions for you:
1. Are these numbers all right? Then the three switches go on.
2. Puppet Bloodflow also steers players. All right on your server?
3. Rotten Feast, Spice Burst and Syrup Flood are not from the anime. Leave them, or let them spit out badly digested magic after a meal?
