# Silver Tongue: a deal maker skill with its own voice

For the Claude that builds Multiverse of Anime. The owner wants this skill for a friend on his server. **First of all it is a Deal Maker**, and works the way Deal Maker and Pazuzu of TR Nightmare do, with a contract book that goes from hand to hand. The other powers are extras on top. Facts about the mod are from the 6.68.0 jar.

## Prompt to start with

> Read `SILVER_TONGUE.md`. The deals come first and must work completely before any extra power is built. Build the skill in the order of "Steps". Delete nothing, add no dependency, put it behind the setting `silverTongue`. All names, pictures, code and lines are our own: never copy code, texts or pictures of TR Nightmare. Server decides everything. Show the owner the screens and the book and wait for a yes. Run the tests.

## What the owner asked for

- **"It should still function like the typical Dealmaker skill"**, with a book as the way for the other player to get the deal. Then other abilities as well. Unique like Deal Maker, Ultimate like Pazuzu.
- The owner says the makers of TR Nightmare allowed us to look at how this skill works, because they have stopped working on it. We rebuild how it works, with our own code, names, texts and pictures.
- **Leave out the systems that belong to TR Nightmare itself**, the owner named souls and turning skills into crystals. Nothing here may need, copy or imitate them. The owner's own idea of powers from before stays.
- The skill explains how it works.
- Its own voice, like the Shinso system. Players can switch: man, woman, old man.
- Every voice in English and Japanese, also switchable.
- Names, chosen by the owner: **Silver Tongue** (Unique) and **Mephisto, Maestro of Bargains** (Ultimate). For the second he said "or something like that", so show it to him once more before the id goes into the mod.

## What the original does

Read from the code of the TR Nightmare jar (1.0.6.6), not played. "Maker" = who has the skill, "partner" = the one who signs.

| | Deal Maker and Pazuzu | Ours |
|---|---|---|
| Type | Unique, 50,000 magicules to get, 1,000 to master | the same |
| Use, wait | 500 magicules (Pazuzu 1,000), 30 s | the same |
| Running deals | 50 / 200 | the same |
| Modes | Deal Creation, Contract Book, End Deal, Storage. Pazuzu also two more | the first four, and Enter Mind for Mephisto |
| How a deal is closed | a written book. Maker hands it over, partner holds it and presses Accept on the last page. The book is used up | the same, with our own book |
| Goods | attributes, skills, items, magicule and aura, awakening souls, names, devil power. Pazuzu also souls | the same **without souls** |
| Partner | gets the skill Devil Host by itself with the first deal, loses it with the last | the same: **Client Under Contract** |
| Borrowed skills | become extra modes of the maker's or the partner's deal skill | the same |
| Growth | power from deals, 25 to 1,000 % | the same numbers |
| Partner breaks it | maker gets the goods and the soul | maker gets the goods, and the partner has **a debt**. Our own system |
| Maker breaks it | impossible | the same |
| Next stage | Deal Maker mastered and 1,000,000 magicule: Pazuzu | the same: Mephisto |

**What we do better**, because it is weak there: ids have to be typed by hand, or even raw code; nothing checks at Accept if the partner really owns what he promises; the written templates are shared by the whole server; distance and number of deals are in the settings but not checked at Accept; nobody is warned of a bad deal.

## The two stages

**Silver Tongue** is the Unique skill. It evolves into **Mephisto, Maestro of Bargains**, the Ultimate. Both open on the page **Deals**. Everything else lies on tabs behind it: **Tricks** for Silver Tongue; **War**, **Law** and **Stage** for Mephisto. With the setting `pactTricks` off, only the deal maker is left, and it is complete without them.

### The modes

| Mode | What it does | Who |
|---|---|---|
| **Make a Deal** | Opens the desk (see below). At the end you get the contract book in your hand. | both |
| **Contract Book** | All your deals: book not signed yet, running, kept, broken. Copy an old one, so you get a new book of it. Only your own, not those of the whole server. | both |
| **End a Deal** | Lists the deals you may end: with a way out for you, or when the other one says yes too. A book that nobody has signed can always be taken back: it becomes an empty book and locked goods return. | both |
| **Storage** | 135 slots, 256 each. Mephisto 243 slots, 512 each, and takes over the old content. | both |
| **Enter Mind** | Choose a deal partner who is online: you go to a quiet room inside his head. Sneak and press to come back. Nobody can attack there. 10,000 magicule, wait 2 minutes. | Mephisto |
| **Borrowed skills** | Every skill you got out of a deal is one more mode, after the others, with all of its own modes. It goes on and off together with this skill. Pressing, holding and letting go are passed on to it. | both |

### The contract book

This is the heart of the skill. It is an **item**, `pact_contract`, a **16 x 16 pixel book in the style of Minecraft's own**, own drawing: brown leather for Silver Tongue, black with small horns for Mephisto. An open one shows a quill, a signed one a red seal with a moving glint. It behaves like the written book of the game: hold it and right click to read, arrows and mouse wheel turn the pages, with a page sound, it lies on a lectern, where everybody may read and nobody may sign. Better than the normal one: it opens in our own screen, with the scale, the buttons and the name.

1. The maker presses **Write the book** on the desk. His name is written in, and the book lies in his hand. The server saves the deal; the book only carries its number. What the maker promises is locked away now (setting `pactLockEarly`, else when it is signed).
2. He **hands it over**: throw it, put it in a chest, trade it. Or press it on somebody who stands before you: it goes into his free hand, if he has one free and is not in a fight.
3. The partner holds it and opens it. Left page: title, who made it, **You give**, **You get**, the scale and one honest sentence about it. Right page: rules, small print, the maker's name, and the buttons **Sign** and **Refuse**. Longer deals get more pages, the buttons are always on the last one.
4. **Sign** writes the partner's name in. Then the server checks everything once more, `PactRules.whyNot`: book in the hand, not used, not your own book, written for you or for anybody, maker online, within 100 blocks, both really own the goods, both have room, the maker has a deal left. One thing wrong: the reason is shown and **nothing has changed**. All right: all goods change hands in one step.
5. Is it a very bad deal, a page comes first that names the worst loss, and Sign has to be pressed again.
6. The book becomes a signed one and stays with the partner as a paper to read. Each deal is also in the Contract Book of the maker and in the deal skill of the partner. **One time**: the book is used up. Not one time: the maker can write the same one again for others.

A copied book is worth nothing, the first signature counts. A burnt or lost open book: take it back in the Contract Book. Pictures: `images/book_unique.jpg`, `book_unique_signed.jpg`, the same for Mephisto. The item, enlarged: `images/books.gif`.

### Client Under Contract, the skill of the partner

Whoever signs and is no deal maker gets this skill by himself, and loses it with his last deal. Id `client_under_contract`, Unique, costs nothing. Nobody has it together with Silver Tongue or Mephisto.

The name was chosen by the owner: **Client Under Contract**.

| Mode | What it does |
|---|---|
| **My Contracts** | What you gave, what you got, how long it still runs |
| **Borrowed** | Switch single things you got on and off |
| **Storage** | The goods that wait for you |
| **End a Deal** | Hold it for 60 s, with a bar. Only deals with a way out for you |
| further modes | the skills you got |

Switched on, it brings the things you were lent, and a share of the maker's strength if that is in the deal. Switched off, they rest. It can always be read, also without magicule.

### What can be traded

| Good | How |
|---|---|
| **Skills** | *Copy* (both have it), *lend* (giver cannot use it meanwhile), *give* (giver loses it), *share* (both have it, works every second time), *single modes*, *whole skill*, *shell* (it shows, but does nothing), *take away*, *forbid to switch it*, *lock to one mode*. Skills with a storage can only be given |
| **Attributes** | Percent of 14: health, armour, toughness, attack, speed, luck, magicule, aura, how fast both come back, magic power, physical and magic defence, resistance. The giver has less as long as it runs |
| **Magicule, aura** | Share of the maximum |
| **Items** | Click them in the inventory |
| **Awakening souls** | A number. These are Tensura's own points for awakening, not the soul system of TR Nightmare |
| **Name** | The maker names the partner: submit, evolve or a gift, with or without him as master |
| **Deal power** | A share of the maker's power from deals. Only the maker gives it. From 20 % on the partner may use the skills of his element, from 25 % on a share of his attributes |
| **Service** (new) | see "New functions" |

### Growing by deals

A deal maker without deals is weak, one with many is strong. Same numbers as the original, `PactRules.dealPower`:

- Power = 25 %, +5 for each deal up to 200, minus what you gave away, then +2 for each deal. At most 1,000 %. Your maximum of magicule and aura is multiplied by it. From fights you get 75 % less magicule and aura.
- **Changed:** only 3 deals with the same partner count (`countedDeals`). Else two friends sign 200 empty books and one of them has ten times his EP.
- **Element:** rolled when you learn the skill, shown on the Deals page. 50 % wind, water, earth or fire; 35 % space, light or dark; 10 % lightning, time, war or arcane; 5 % holy, unholy or storm. It brings matching skills of Tensura and a bonus to one attribute, which grows with your power (`elementBoost`).
- **Winning together:** kills one of you something while the skill is on, the partner gets 4 % of its max magicule and aura as well. Not for players and tamed creatures.
- Turning the skill on counts as becoming a demon lord's kind (Majin), as in the original. Setting `pactMajin`.
- Damage goes by EP, so this growth is already in the table under "Power". Do not multiply twice.

### When somebody breaks it

- The maker cannot break a deal.
- The partner breaks it when he no longer gives what he promised, checked every 5 s. First one warning and 5 minutes to repair it (`broken`). Then: the maker keeps all, owes nothing, borrowed skills and attributes go back, and the partner has a **debt**. That stands in every book, on the page with the rules. Without `pactDebt` there is no debt.
- **Debt**, our own system: as big as the worth of what he got out of the deal, in magicule (1 point = 1,000). Of all magicule he earns, a quarter goes to the maker until it is paid (`debtPay`). He can also pay at once with items or magicule in his own deal skill. It never takes what he already has, and after 14 days the rest is forgiven. Both see the number.
- While he has a debt, a small red seal hangs beside his name, and the desk shows it to everybody who wants to make a deal with him.
- *No violence* in a deal: the two cannot hurt each other at all.

### Bounty

The last switch on the desk. The book is for everybody: "bring me", "defeat", "protect". The reward is locked away at once.

### The extras

From here on: powers for a fight. Silver Tongue opens **one trick for each deal that counts**, in the order of the table, so all ten after ten deals (`openTricks`). Nobody has to read ten powers on the first day, and they are a reward for dealing.

### What the powers cost

Like every other skill of Tensura: **magicule and a wait**. Nothing to collect, no points, no bar of its own. "Cost" in the tables is a share of the maximum of magicule, 500 at least (Mephisto 1,000).

**Seals** are only one thing: a stamp of wax on a foe, at most 10. You see them as small red stamps floating round him. They last 20 s, each new one starts the time again. Small Print sets one, Mephisto sets them by hitting. The more seals, the harder the big powers hit. That is the whole rule. The owner found the first version, seals as a second kind of energy, too complicated.

### Silver Tongue: 10 powers

| Power | What it does | Cost | Wait |
|---|---|---|---|
| Handshake | Touch a foe. For 10 s the first who hits the other takes 3 times that damage himself (raw 25 at most). | 2 % | 30 s |
| Gag Clause | The skill the foe used last is forbidden for 6 s. | 2 % | 25 s |
| Small Print | A seal on the foe. His bad effects last twice as long. You do 10 % more damage to a foe with a seal. | 1 % | 10 s |
| Collection | Golden chains pull everybody with a seal to you, 24 blocks, and hurt: raw 12. | 2 % | 20 s |
| Pay in Parts | For 8 s blows do not hurt at once. You pay them in 10 parts over 10 s. | 3 % | 40 s |
| Loan | 30 % of your magicule at once. 60 s later you pay back 120 % of it. Cannot pay: it comes out of your health, never below 10 %. | 1 % | 90 s |
| Honeyed Words | Creatures around you stop fighting for 8 s. Bosses wait 1 s. Ends when you hit. | 2 % | 45 s |
| Read the Room | Shows health, EP, strongest skill and weakest resistance of one target, and if a player's offer is bad for you. | nothing | 5 s |
| Witness | A ghostly clerk stands beside you and takes the next 3 blows. | 2 % | 35 s |
| Poker Face | You choose what others see when they appraise you. On and off. | nothing | none |

**Always on:** *Your word* (1 % damage and defence for each kept deal, up to 25 %, each broken one costs 5 %), *Good price* (traders 20 % cheaper), *Nobody talks me over* (no charm, no mind control), *Polyglot* (all creatures and players can be dealt with, whatever they speak).

### Mephisto: all of the above, and 27 more

The owner wants a ton more powers and passives, on the level of the God skills of TR Nightmare. Counted in its 1.0.6.6 jar: Nodens has 22 modes, Gilgamesh 21, Azathoth 10. Mephisto has the five deal modes, 27 powers of his own, the ten from before, and 16 that are always on. Three tabs: **War**, **Law**, **Stage**.

The ten powers above get 50 % longer or stronger and wait 25 % less.

#### War, against foes

| Power | What it does | Cost | Wait |
|---|---|---|---|
| Default | All seals come due. 4 % of max health for each seal, 10 at most, bosses a quarter. The finisher. **Foreclosure**, only mastered: ten seals end a foe with at most 60 % of your EP and a quarter of his health left. Never bosses or players. | 6 % | 60 s |
| Debt Collector | A horned bailiff with a scythe hunts one foe for 30 s. Two blows every 3 s, raw 12 and 0.8 more for each seal. He walks through walls and cannot be hurt, only outrun or sent away when you fall. | 5 % | 60 s |
| Liquidate | Every seal within 24 blocks melts into burning gold that rains down: one drop for each seal, raw 6 each, 5 blocks wide. Every drop is a hit of its own. Eats the seals. | 4 % | 25 s |
| Asset Freeze | For 8 s the foe's magicule and aura do not come back, and what he spends costs double. You get a tenth of it. | 4 % | 45 s |
| Hostile Takeover | Summoned and tamed creatures of a foe within 24 blocks fight for you for 30 s. Then they go home unhurt by you. Not named ones with more EP than you. | 6 % | 90 s |
| Blackmail | A letter he does not want to be read: for 15 s every attack on you costs the foe 3 % of his own health. Bosses 0.5 %. | 3 % | 40 s |
| Marionette | Strings of ink: for 5 s the foe moves as you move. Throw him off a cliff or into his friends. Players keep their camera and can tear the strings by jumping 5 times. | 5 % | 60 s |
| Exchange | You and the foe swap your shares of health. Only if you have less. Bosses lose 10 % at most. | 6 % | 120 s |
| Forgery | Catch one attack and write somebody else's name on it: it flies at another foe. | 3 % | 30 s |
| Clerks | Six ghostly clerks write, carry, and hold foes by the sleeve for 15 s. | 5 % | 70 s |

#### Law, protection and control

| Power | What it does | Cost | Wait |
|---|---|---|---|
| The Court | 24 blocks, 20 s, a dark hall of justice. You pick 3 laws from the list below. They bind everybody, you too. | 8 % | 180 s |
| Ironclad | A wall of sealed paper round you and friends within 6 blocks, 10 s. It takes damage up to twice your health. Half of what is left heals you. | 6 % | 70 s |
| Null and Void | Strikes one thing from the record: a domain, a barrier, a running power or an effect. Against somebody stronger only half of its time. | 6 % | 60 s |
| Counteroffer | Press at the right moment, half a second: the blow goes back with 150 % (raw 60 at most) and the foe stands still for 2 s. Too early: you wait 4 s. | 1 % | 8 s |
| Insurance | A friend signs, for 5 minutes: falls he below 30 % health, he is healed by 40 % and cannot be hurt for 1 s. You get the magicule back when it pays out. | 3 % | 60 s |
| Rewrite | The last 5 seconds never happened, for you: place, health, effects. Not after death. | 5 % | 90 s |
| Surrender | A foe with less than 10 % health and not more EP than you may live: a creature joins you, a player pays a price that both see. He must say yes. | 2 % | 30 s |
| Last Bargain | You would die: you stay at 30 % and may choose what it costs: all your magicule, a tenth of your maximum for an hour, or a borrowed skill. | nothing | 20 min |

#### Stage, the maestro himself

| Power | What it does | Cost | Wait |
|---|---|---|---|
| Conduct | You raise the baton for 12 s. Your team and followers hit on your beat: +30 % damage, +20 % speed. Press in time with the beat for +10 % more. | 4 % | 60 s |
| Encore | Repeats the last power that a partner of a running deal used near you, at 60 %. | 4 % | 40 s |
| Grand Finale | You raise the baton for 4 s and a dark orchestra rises behind you. Then the last note in 32 blocks: 25 % of max health, +3 % for each seal, +2 % for each beat you hit in Conduct, at most 75 %, and never less than raw 60. Players 40 % at most, bosses 12 %. A hard hit while you conduct ends it. | 30 % | 10 min |
| House Always Wins | 15 s of luck: all your hits are critical, theirs never are, and one in four misses. | 7 % | 120 s |
| True Form | 60 s: horns, a coat of contracts, a baton of bone. All powers cost half. Afterwards they cost double for 60 s. | 10 % | 10 min |
| Ink Wings | Flight on wings of wet ink. Drops of it slow foes below you. | 1 % each 10 s | - |
| The Vault | A door of black iron to your own hall: 108 places for things, and up to 5 doors to places you have been. Friends may walk through. Not during a fight. | 2 % | 30 s |
| Merger | Two of your skills share one slot, with the modes of both. Nothing is lost, you can split them again. Not King class, not two Ultimates. | 10 % | 10 min |
| Wager Table | See below. Also as a duel: both put up the same stake, best of three. | nothing | - |

**Laws for The Court:** no flight. No healing. No teleport. No summons. Nobody may run out. Every blow also hurts the one who strikes, 10 %. No weapon. No magic. Only one blow each second. Bosses obey at most one of them. Two Courts cannot overlap: the one with more EP stays.

#### Always on (16)

| Passive | What it does |
|---|---|
| Your Word | 1 % damage and defence for each kept deal, up to 50 %. A broken one costs 5 % |
| The Small Letters | Instant-death skills do nothing to you while you have a running deal |
| Nobody Reads Mine | Your skills cannot be copied or stolen |
| Binding Contract | This skill cannot be sealed, switched off or taken away. The seals work through resistances |
| Edit | A running deal may be changed if both agree, old and new side by side |
| Infernal Body | 30 % less darkness, fire and spiritual damage. Holy damage hurts 15 % more |
| Clause of Health | 2 % health and spiritual health a second, double in The Court. Normal healing blocks stop it |
| Compound Interest | 1 % of your magicule and aura a second, also in a fight |
| Collateral | Half a percent more max magicule for each running deal, up to 25 % |
| Hidden Clause | Your first blow on each foe sets a seal by itself, then every eighth one |
| Executor | Dies a foe with seals, they jump to the next one, and you get 5 % magicule back |
| Open Ledger | You see EP, health and skills of everybody, and foes with a seal through walls |
| Devil's Luck | One blow in ten misses you. Better loot, as with Looting II |
| Intimidation | Who has less than a quarter of your EP needs 3 s to dare to attack you. No fear, charm or mind control on you |
| Fifth One Free | Every fifth power costs nothing. Not those for 10 % and more |
| Company of Mine | Your followers and partners nearby get a fifth of Your Word |

Thinking is faster as well: the waits run down 10 % quicker.

**Strength in Tensura terms.** Everything is a share or goes by EP, so it fits a 100,000 EP player and a 100 million EP boss. Forbidding powers get shorter against somebody stronger (`holdTicks`): the same EP, full time; four times as much EP, half; never less than a fifth. Bosses: a third. Damage: see **Power** below.

**The same switch as the god skills.** If TR Nightmare is there and its game rule `god_skills` is off, the powers for 10 % and more are off too. Without TR Nightmare they are on. No dependency: only look the rule up by name.

**How it plays:** put seals on foes (Small Print, Hidden Clause), hold them in The Court, hit on the beat with Conduct, then choose: Default for one foe, Liquidate for a group, Grand Finale for everybody.

### Power

Silver Tongue sits with the Unique skills of TR Nightmare, Mephisto with its God class. Use the mod's own formula, `BalanceLaw.damage(owner, target, raw, mastery, class)`, with the raw numbers from `PactRules`. Do not write a second one. `PactRules.hit` is only a copy for the tests.

| | Silver Tongue | Mephisto |
|---|---|---|
| Class | Unique, `null` | `UltimateClass.GOD` (grows up to x12 with EP) |
| Mastery | 1,000 | 50,000 |
| Price of a power | "Cost" in the table, 500 magicule at least | the same, 1,000 at least |
| Ignores resistance (`pierce`) | 0, mastered 20 % | 20, 40, 60, 80, 100 % at 0, 25, 50, 75, 100 % mastery |
| All damage bonuses together | x 2.5 at most (`bonus`) | x 2.5 |
| All protection together | 70 % less at most (`taken`) | the same |

**Measured against TR Nightmare 1.0.6.6** (settings of the owner's pack): one blow of Azathoth's Imaginary Blade is 250. Raw 20 from a mastered Mephisto at 10 million EP is 253. The blade costs 1,000 Nihility and a mastered Azathoth gets 500 a second without doing anything, so about 125 damage a second for long.

**A simulated fight** of 5 minutes against one boss (`code/PactFight.java`). Only the powers, no sword, 3 hits a second given or taken:

| | EP | Mastery | Boss health | Damage a second | Best hit |
|---|---|---|---|---|---|
| Silver Tongue | 100,000 | 0 % | 2,000 | 6 | 73 |
| Silver Tongue | 100,000 | 100 % | 2,000 | 8 | 99 |
| Silver Tongue | 1 million | 100 % | 5,000 | 11 | 141 |
| Mephisto | 1 million | 0 % | 5,000 | 82 | 659 |
| Mephisto | 10 million | 50 % | 20,000 | 129 | 1,004 |
| **Mephisto** | **10 million** | **100 %** | **20,000** | **147** | **1,154** |
| Mephisto | 40 million | 100 % | 50,000 | 170 | 2,000 |
| Mephisto | 100 million | 100 % | 200,000 | 220 | 8,000 (4 %) |

- Silver Tongue does little damage itself on purpose: it holds, protects and makes your other attacks count. One hit lies in the upper quarter of the Unique skills there (from 100).
- Mephisto keeps up with Azathoth in damage, and has more control and protection, but the big powers need seals on the foe first.
- **Damage by share on bosses** (Default, Exchange, Grand Finale) is paid in parts, one a second, never over 4 % each (`bossParts`). TR Nightmare limits bosses to 750 or 4 % for a hit, whichever is more, and 12 % for a second. Without the parts most of it would be lost.
- Players: the limit of the server for one hit (40 %) stays above all.

**Steps of Mephisto with mastery:** 0 % all deal modes, the passives and 18 powers. 25 % Hostile Takeover, Null and Void, House Always Wins, Merger. 50 % Marionette, Rewrite, The Vault. 75 % True Form and the third law in The Court. 100 % Grand Finale and Foreclosure. One number for the owner if it is too strong or too weak: `pactPower`.

**Evolving**, as in the original: Silver Tongue mastered and 1,000,000 max magicule. Deals, storage, debts and element come along.

## The scroll screens

Not a grey box but an open scroll. It is **always open**: it fades in within 0.15 s at its full size and is gone as fast. No rolled up state anywhere, the owner did not like how the two rods looked next to each other. Both stages have the same layout, so it is **one screen class with two skins**.

| | Silver Tongue | Mephisto |
|---|---|---|
| Paper | thick parchment with dents and folds, lit from the upper left, bends where it runs onto the rolls | the same in nearly black, deeply burnt, torn open by glowing claw marks |
| Rods | round rolls of paper, gold ends with a red stone that sparkles | a spine, with a demon head on each corner: eyes glow, jaw moves, blood drips from a fang |
| Details | a golden scale with chains, wax seal with a silver tongue | a scale of dark iron and bone, blood running down, one big eye that **follows the mouse**, wax seal with a skull, red light pulsing behind |
| Sound | paper, quill, wax | the same, deeper, with a whisper |

- Pages: **Deals** first, always. Then **Tricks**, or **War**, **Law**, **Stage**. The modes open the desk, the list or the storage. Below them the fields for borrowed skills. At the bottom: running deals, power from deals, **Always on** (Mephisto), **Voice**, **?**.
- `screen_*_deals` first page, `screen_*_make` the desk, `screen_*_made` the desk with the finished book, `screen_*_list` the Contract Book, `book_*` what the partner sees. The book itself: `textures/gui/silver_tongue/book_*.png`, 3 times as fine, text and buttons drawn on it.
- Signing is one button: **Write the book** for the maker, **Sign** for the partner. Press it: the quill writes your name on the line, then the seal comes down. The name is the one Tensura gave the player (`IExistence.getName()`), and without one his Minecraft name. The server fills it in, nobody types it. Long names get smaller so that they fit the line.
- The cross in a switch is drawn as two lines in the exact middle of the box, not as a letter.
- Title of the second stage: MEPHISTO big and light, "Maestro of Bargains" small below it. The first try in dark red was hard to read for the owner.
- Pictures: `images/scroll_unique.gif`, `images/scroll_ultimate.gif`. Still ones: `images/screen_*.jpg`.
- **Nothing is flat**, the owner asked for that: light from the upper left, raised buttons and frames, shadow below every part.
- Pieces for the game, in `textures/gui/silver_tongue/`, drawn 3 times as fine as the game's own pixels, so draw them at a third of their size. `_` strips have 12 frames below each other, 3 ticks each:
  - `paper_*`, `rod_*`: one picture. `knob` (28 x 28, first stage) and `demon` (40 x 40, second), one on each end of a rod. The knob is turned over at the bottom, the demon is not.
  - `scale_*` (96 x 96), `stamp_*` (34 x 34): strips. The scale in the pictures leans to one side. For other deals turn beam and bowls in code, or make more strips with `scale(sk, t, lean)`, lean -1 to 1.
  - `eye` (40 x 40): 25 frames, 5 rows looking up to down, 5 steps each from left to right. Take the one nearest to the direction of the mouse, full turn from 60 pixels distance on. `eye_lid`: 3 frames for a blink every 4 to 8 s, with nobody moving the mouse for 5 s it closes halfway. It sits at the right on the pages with powers, and on top of the scale when making a deal. Only one at a time.
  - `drip` (8 x 8): head of a blood drop. The trail is its top row, stretched, half as wide. The places, lengths and widths are `DRIP` in the tool. `claw_glow` pulses over the paper.
- The screen is 384 x 232 in the game's own pixels. Smaller window: scale the whole scroll down, never cut it. Setting "fewer moving things" for a player: blood, glow and eye stand still. Text with the game's own font, so that every language works.
- 43 moving ability icons (the four shared modes also as `*_mephisto`), and 4 books in `textures/item/` (16 x 16), in `textures/skill/silver_tongue/`, 64 x 64, painted in full colour on a wax seal: bright red for the first stage, black wax with a glowing red edge and two small horns for the second. Made by `tools/paint_icons.py`. The first simple ones were not good enough for the owner.
- **The owner has seen the screens: "it looks amazing".** He liked the icons of the first stage best. Then he asked for: the cross in the middle, a sign button with the name, far better icons and scale, one eye that follows the mouse, better demons, blood, claw marks, and 3D instead of flat for both. All of it is in here. Show him once more. Made by `tools/make_scrolls.py`, so changes are quick.

## The Deal Desk

What **Make a Deal** opens. Three parts:

- Left: what the **target gives**. Right: what the **target gets**. A big golden scale between them.
- A "+" on each side opens a list to click: skills the giver really has, attributes with a slider, items from the inventory, EP, name, service. Search field. No typing of ids anywhere.
- Below: rules as switches. time limit, payments, no violence, way out (for you, for them, or both), one time, for whom (a name or anybody), conditions, bounty, fine print (free text, only text). A title is needed, the desk suggests one. A half finished deal is kept when you close it.
- One sentence in plain words, always up to date: "Flex gives you Spearhead for ever. You give Flex 5 % health for 10 days."

**The scale** shows the worth of both sides (`PactRules`, 1 point = 1,000 EP). It only informs. It never forbids a deal.

| | Copy | Lend | Give |
|---|---|---|---|
| Common skill | 6 | 3 | 10 |
| Extra | 36 | 18 | 60 |
| Unique | 300 | 150 | 500 |
| Ultimate | 3,000 | 1,500 | 5,000 |

Mastered counts double. Things for a limited time count less (`timeShare`). The wiki's own example, two Unique skills for 5 % health, comes out deep red.

## Signing

The steps are under "The contract book". Also:

- The button works only half a second after the page has opened, so that nobody signs by a stray click. No book can be pushed into a hand during a fight.
- Anybody can switch off books that others press on them (`/pact offers off`) or block one player. Without that, nobody has to pick a book up.

## New functions

- **It explains itself.** On first use the voice explains the skill in three lines and the desk marks the part it talks about. `?` on the desk repeats it. Every switch and every good has a sentence when the mouse is on it.
- **Conditions the server counts.** "Defeat 10 orcs", "bring 64 diamonds", "reach 1 million EP", "protect me for 20 minutes". Both see a bar. The reward comes by itself.
- **Locked goods.** What you promise is put away when you sign. Nobody can spend it or die and lose it.
- **One warning.** A first fault gives 5 minutes to repair it. The second one breaks the deal (`broken`). A blow that hits by accident does not end a deal.
- **Group deals.** Up to 6 players, each with their own side. It starts when all have signed.
- **Deals with creatures.** A creature that can be named or submits: food, energy or protection for its service. Villagers: better prices for a favour. Never with bosses.
- **Name in the trade.** Kept and broken deals are shown on your card. Broken ones fade after 14 days.
- **Wager Table** (Ultimate). Bet items, magicules, or things from deals, against the house or another player. The chance is written on the table. The server rolls, never the player's computer.

| Game | Chance | Pays, with the stake | The house wins |
|---|---|---|---|
| Coin | 50 % | 1.95 | 2.5 % |
| Guess one die | 16.7 % | 5.8 | 3.3 % |
| Two dice, over seven | 41.7 % | 2.3 | 4.2 % |

Against another player the house takes nothing. Never real money. Not for skills rarer than Extra unless both have confirmed twice. Daily limit 20 bets, can be changed. The whole table can be switched off.

## Protection

- **Limits together:** all deals of one player take at most 50 % of his EP, magicules or aura (`allowedShare`), and of each attribute.
- **Never for sale:** skills on the owner's list `pactProtected`, race skills, owner only skills, both skills of this file, King class Ultimates, the last copy of anything that only one player on the server can have.
- **No copies from nothing:** "lend" takes it from the giver until it comes back. Copies cannot be passed on. EP from a deal does not count as earned.
- **Death** changes nothing. **Logout** stops the clock of conditions; payments that came due wait and get one day.
- **Character reset:** the deals of that player end as agreed, lent things go back.
- **Log and undo:** every deal is written down for 30 days. Admin: `/pact log <player>`, `/pact undo <deal>`, `/pact end <deal>`.
- Fine print is shown as plain text. It can never run a command or act as a link.
- Everything is saved with a version number in the world data, like the other systems of the mod.

## The voice

| | Who | How |
|---|---|---|
| `gent` | The Dealer, a man | A gentleman gambler, after the gamblers of JoJo. Calm, polite, sure he will win. Never loud. |
| `lady` | The Lady, a grown woman | After Akeno Himejima, the friend's wish: gentle, elegant, teasing, enjoys it a little too much when somebody loses. Low and slow. Never sexual: children may play. |
| `elder` | The Old Master, an old man | Starts like Sensei Wu, calm and slow, with a wise saying. Then the mask slips and Lloyd's chatty, sarcastic side from Dragons Rising comes out: faster, corrects himself, cannot stop talking, admits things by accident. Old voice, the energy of an annoying kid. He keeps mentioning a goat. |

- 16 powers of Mephisto have a line of their own (`power_*`). They go before `idle`, and the same one comes at most once a minute.
- All lines: `voice/lines.json`, 45 moments x 3 voices, English and Japanese (270 recordings). Made by `tools/make_lines.py`. They are our own lines, not from a series. Let somebody who speaks Japanese read the Japanese ones once.
- **Recordings are not in this zip.** They come after the owner has chosen the voices. Until then the line appears as text only, and nothing breaks.
- **Own voices only.** Voices made new, in the same mood. Never a copy of the real voice actors, and no sound cut out of an episode.
- Recording the Old Master: the change from wise to chatty in the middle of the line is the joke, so leave a short pause there. From two videos the owner sent (Wu's sayings, Lloyd in Dragons Rising) only the way of talking was taken, no line. The owner also asked for the style of the followers of Lloyd's other self. The videos do not show them, so that part is still open.

**How to play them.** Use what the System Lady uses: `Voice.say(ServerPlayer, id, ticks)`.

- Put the ids into `VoiceCatalog`, roles `pact_gent`, `pact_lady`, `pact_elder`, and the same with `_ja`.
- Files: `sounds/voice/pact_lady/pact_lady_signed.ogg`, Japanese `sounds/voice/pact_lady_ja/pact_lady_ja_signed.ogg`. Mono, about 25 KB each like those of the System Lady.
- Subtitles always, in the language of the player's game. `lines.json` has both.
- **Settings of each player**, in the skill's `?` page: voice man / woman / old man / off, language English / Japanese, loudness. They are saved on the server for the player, since the server picks the id. Each player hears his own chosen voice, also when he signs the deal of somebody else.
- Not more than one line in 4 seconds; a warning or a broken deal goes first. `idle` at most once in 10 minutes. `low_health` once in 5 minutes.

### How the voices should sound

A video model of Google (Gemini, the small one, because the big one was busy) listened to the owner's three videos. This is what it heard, not a measurement:

| | Heard | Use for the recording |
|---|---|---|
| Master Wu | low, deep, a bit raspy, slow, even, small pauses | first half of each line of the Old Master |
| Lloyd, sarcastic | higher, young, quick; short phrases, a pause before the joke, then dry or fake surprised; the pitch climbs when annoyed | second half: the same old throat, but this speed and these jumps |
| High School DxD part | Japanese, rather low, even, breathy, calm, sure of herself | the mood of the Lady, without the sexy part |

- The model says the High School DxD clip shows **Rias, not Akeno**, and it is the Japanese voice. Akeno's English voice, which the friend wants as the model for the mood, is in none of the videos. It still has to be heard.
- Lloyd's other self and his followers are in none of the videos either.
- Text for designing the Old Master: "Old man, deep and slightly raspy. Begins slow and solemn like a wise teacher, then suddenly talks fast, dry and sarcastic, pitch jumping up when annoyed, short pause before each joke."
- Text for the Lady: "Grown woman, low and smooth, soft breath, slow and even, very polite. A quiet smile in every word, a small pleased laugh when somebody loses."
- Text for the Dealer: "Man around 45, calm, warm and low, exact words, unhurried, amused, never raises his voice."

**No recordings and no voice tests yet.** The owner said "not yet". Ask before spending credits. The owner wants all voices made with his **ElevenLabs** account, not with another service. All 270 lines together are about 12,000 letters.

## Settings

| Setting | Default |
|---|---|
| `silverTongue` | true |
| `pactMaxUsers` | 0 = no limit. How many players may have the skill |
| `pactActiveDeals`, `pactActiveDealsUltimate` | 50, 200 |
| `pactMaxShare` | 0.5 |
| `pactPower` | 1.0 (0 to 5) |
| `pactTricks` | true. Off: only the deal maker, no extra powers |
| `pactLockEarly`, `pactDebt`, `pactMajin` | true |
| `pactGrowthMax` | 1000 percent |
| `pactProtected` | empty list of skill ids |
| `pactWager`, `pactWagerDaily` | true, 20 |
| `pactGraceSeconds` | 300 |
| `courtInPvp` | true |

How players get it: 50,000 magicules like the original, and an admin can give it. If it should also be in a shop, ask the owner.

## Icons

`assets/…/skill/silver_tongue.png` and `mephisto.png`, each with its moving strip in `anim/`. The scale tips, the seal glows. See `images/icons.gif`. Every further icon for this skill has to move too.

## Steps

1. `PactRules.java` and its test. Settings.
2. Saving deals, the contract book as an item, signing in one step, the end of a deal, the log. Test with two fake players: nothing may be lost or doubled, also when the server stops in the middle, and not with two copies of one book.
3. Goods: items and EP first, then attributes, skills with all their ways, names, deal power.
4. The desk and the open book. Picture to the owner.
5. Silver Tongue with its four modes, borrowed skills as modes, the skill of the partner, growing, element, winning together, breaking. **Now it is a complete deal maker. Let the owner play it before going on.**
6. Mephisto with his five modes and the room in the mind.
7. The ten tricks, one at a time, each tried on a creature, a boss and a player.
8. Conditions, payments, bounty, group deals, creatures. Voices: catalogue, subtitles, player settings. Then the recordings.
9. The passives and 27 powers of Mephisto, War first, then Stage, then Law. The Court and Null and Void last, because they touch everything. Put powers that work alike on the same code: seals, holding, walls, summoned helpers.
10. In the game: two players, one fair deal, one red deal, one refused, one broken by each side, one logout in the middle.

## What was checked

- `PactRules`: 58,962 checks passed. Giving is worth more than copying, copying more than lending; both sides see the same scale; 50 deals together never pass the limit; the maker can not get out; a book is signed only if every single thing is right; a hundred deals with one friend count as three; the chances on the table are the true ones.
- **Not checked:** nothing was run in Minecraft. The skill itself is designed, not coded. How the original behaves was read from its code, not played. The worth of skills is a first guess. The strength is calculated with the mod's formula and a simple simulation, **not played**: other bonuses of the server (mana power, late game, difficulty) come on top.
