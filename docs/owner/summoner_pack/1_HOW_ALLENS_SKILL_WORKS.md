# How Allen's Summoner skill works, and how strong it really is

Source: the author's own chapters on Kakuyomu (chapter numbers in brackets) and the Hell Mode wiki. The longer lore file is in the pack `hell_mode_allen`, if you have it.

## The skill in one minute

1. Allen makes a **card** from magicules. From Rank E up he also needs a **magic stone** of that rank.
2. The card sits in his **grimoire** (10 slots at the start, 10 more per level, 90 late in the story).
3. **Every card in the book makes Allen himself stronger**, even when it is not used. This is the heart of the skill.
4. He turns a card into a creature. It fights, thinks, scouts and heals on its own.
5. Two cards of one rank can be fused into a higher type.
6. Kills by his creatures give him experience.

| Class skill | What it does |
|---|---|
| Creation | Makes cards. Its level decides the highest rank, H up to S |
| Summoning | Card becomes a creature. Its level is the level of the whole class |
| Synthesis | Fuses two cards of one rank |
| Expansion | +10 slots per level |
| Strengthening | Raises the two main stats of a card |
| Storage | A pocket space in the grimoire. Time stands still in it |
| Sharing | He sees and hears through creatures and orders them from far away |
| Quick Summoning | Creatures appear at once, in the middle of a fight |
| Awakening | Each creature's big move: once a day, faster for higher ranks of command |
| Command | Soldier, General, King: much larger numbers, shorter waiting times |
| Growth (late) | A weak creature's numbers are raised to those of a strong one, up to Rank S |

## Types and recipes (ch. 876)

Insect and Beast are made directly. Bird = Insect + Beast. Grass = Insect + Bird. Stone = Bird + Grass. Fish = Grass + Stone. Spirit = Fish + Bird. Dragon = Stone + Spirit. **Angel = Dragon + Spirit. God = Angel + Dragon.**

The mod says "(not stated)" for the Angel recipe in `SummonerRules`. It can be filled in now.

## How strong is he?

| Moment | Level | HP | Intelligence | Note |
|---|---|---|---|---|
| End of school | 65 | 1,765 | 2,790 | |
| ch. 592 | 230 | 29,765 + 32,000 | | the second number comes from cards and gear |
| ch. 688 | 250 | 35,515 + 47,000 | 56,790 + 57,000 | 90 cards |
| ch. 742 | | 314,987 | 484,832 | the last fight of the story |

So **half of his power, or more, comes from cards and gear, not from his own level**. The skill wins through:

- **Numbers.** He commands a whole army at once. The enemy fights one after the other, he does not.
- **Knowledge.** He sees through birds and spirits 100 km around him.
- **No end.** Fallen creatures are simply made again. Magic, healing and revival come from the creatures too.
- **Cheating death.** Phoenix brings him back once, at the price of every card he holds.
- **Rank S**: each has 40,000 to 50,000 in every stat and a blessing for him. Merus S and Rion give him +10,000 to +30,000 on **all** stats.

Weak points in the story, good for fair fights: his own body is weak early on, everything costs stones, awakened skills wait a day, and creatures can be killed faster than he makes them.

## What the mod has today (6.68.0) and what is missing

| Today | Problem | Fix in this pack |
|---|---|---|
| 12 creatures with a model | 6 only appear for 3 to 4 seconds as a show and cannot fight | all followers fight, guard or help for real (file 2) |
| A hit is a plain mob hit | It never grows with your EP. At 10 million EP the army is weak | hits go through `BalanceLaw` at God grade (file 3) |
| Each has melee and one small effect | No special moves | 1 special and 1 awakened move for each (file 2) |
| Cards in the book give almost nothing | The heart of the skill is missing | blessings per card (file 3) |
| Hayate is the low form, Cerorin the high one; same with Rocanel and Mira | It is the other way round in the story: Hayate and Rocanel are Rank A, Cerorin and Mira Rank B | swap the order, keep the ids. A player's merged card keeps its rank and shows the right creature |
| A fresh Ultimate has mastery 0 | With "EP needs mastery" on, its scale starts at 1, so evolving would make God-grade hits **weaker** than the mastered Unique's | `fightMastery` starts at 0.75 (file 3) |

Correction to something I said earlier in chat: mastering the Ultimate **does** already help the creatures a little (a factor of 2 becomes 2.5). It is still far too little.

I read version 6.68.0. Versions 6.69 to 6.71 were not here, so check what they already changed, above all the card menu. Use its data for the grimoire screen (file 8), do not build a second card system.

Links: [recipes, ch. 876](https://kakuyomu.jp/works/16816452218845319069/episodes/2912051601468701602) · [level 250, ch. 688](https://kakuyomu.jp/works/16816452218845319069/episodes/16818093082213427942) · [ch. 913](https://kakuyomu.jp/works/16816452218845319069/episodes/11054822663874379841)
