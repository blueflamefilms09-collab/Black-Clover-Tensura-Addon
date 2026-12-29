# Prompt for the other Claude: the Grimoire Master Plan (research, pictures, designs, spells, effects, and the generator for mixed magics)

Copy everything below the line into the other Claude and attach `grimoire_research_pack.zip` (it holds this prompt, the full spell list, pictures of the books as they are now, and the code files named below).

---

You are working for the owner of the NeoForge 1.21.1 Minecraft mod **Multiverse of Anime** (Java 21, needs Tensura Reincarnated). **The Black Clover grimoires are meant to be the main focus of this mod.** Research and design everything that makes them great, then hand back one zip that another Claude (the "grimoire chat", which holds the code) builds from without having to ask questions. The owner talks in plain words, so keep your replies short and simple.

**You do not change the mod.** You deliver research, reference pictures, original drawings, tables, data files, and one small tested generator (section 8).

If you have the repo, read `CLAUDE.md` first: its rules bind you. The ones that matter most here: nothing existing is removed; English wiki first, Japanese wiki as fallback, and say which source each fact came from; Minecraft-like look (blocky, clean shapes, pixel textures), never realistic; everything must stay cheap on a public server; balance numbers are proposals until the owner says yes. Use no Opus model, no extra agents and no paid tools without the owner's yes.

## 1. What the owner already likes: keep it

- The **page turning** and the **smooth opening and closing** of the book. Perfect, do not redesign.
- The **three-leaf, four-leaf and double-heart** emblems are a good starting point. They are not final: improve them wherever you can (for example a stem that really grows out of the leaves).
- The **new air round the books**: stars in the magic's own colours, dark smoke for the five-leaf rank, always *around* the book and never over it, never a lot at once. Four-leaf-rank books keep a light shimmer even when closed.
- **Fire's flames and Dark's moons** on the covers. These two are the bar for every other magic's cover signs.
- **Julius's book**: no cover, loose pages spinning endlessly.
- **Time Magic's effects are the quality bar** for all others (time bubble, clock, numeral ribbons). Its files are never edited. You may propose *extra* Time spells as separate additions, clearly marked optional.
- **Sealing Magic** is the second best. It may be improved.
- No spell circle behind a book, except for magics that really work with sigils (sealing, time, curse-warding, or a spell that draws one).

## 2. What is wrong today

- Most cover signs, and most emblems (five-leaf, spades, single and broken hearts, diamonds), do not read as what they are. They were drawn without pictures to look at.
- The picture page shows only the magic's general symbol, and the writing is made-up scribble.
- All books have nearly the same outline.
- Many spells look alike, and the owner says some do not do what their name and text promise.
- **Mixed magics are weak.** When a player's two magics have no known blend, the mod makes a "born" magic: a name glued from two word lists (Eye + Briar can become "Psychebloom"), two colours, and three spells drawn with **four generic shapes** (beam, ring, wave, rain). Nothing of either parent's real effects is used. The owner got Eye + Briar and it "became some weird thing".

## 3. Reference pictures (do this first; everything visual depends on it)

Collect real pictures: anime screenshots, manga panels, official art, wiki files, and **good fan-made versions** (fan art, fan-made grimoire covers, prop replicas, vector emblems). At least two pictures per item wherever they exist, seen from the front if possible.

1. **Emblems.** Three-leaf, four-leaf, five-leaf clover (Asta's: how the leaves are cut, how they sit, the worn cover round it); single, double and **triple** spade; single, double, **triple** and **broken** heart; single, **double, triple**, **five-sided** and broken diamond; any other emblem you find. For each: does it exist in the anime or manga, or only in fan work? The mod has these 14 now: three-leaf, four-leaf, five-leaf, spade, double spade, triple spade, heart, two hearts, cracked heart, diamond, five-sided diamond, cracked diamond, black magic, god tier. Triple heart, double diamond and triple diamond would be new.
2. **Every named grimoire** shown on screen: front, back, spine, open pages, the glow when it opens, how it floats, how it is carried on the belt.
3. **Holsters and bags** for grimoires: belts, straps, satchels, book harnesses.
4. **Real old books** (public museum and library pictures): leathers, clasps, corner pieces, raised bands, stitched spines, chains, gilded and painted edges, embossing, damage (burns, water, mould, worm holes, cracks), illuminated pages, ornamental alphabets.
5. **Spell effects** of Black Clover for every magic in section 9 that has them, and the effects of the mod **Iron's Spells 'n Spellbooks**, which the owner calls one of the best.

Put pictures in `refs/<topic>/` with an `index.csv`: file, what it shows, source link, episode or chapter if known, official or fan-made, artist if known. **They are study material only.** They never go into the mod, and nothing is traced or copied: every emblem, sign and page in your pack is a **new drawing of your own**. If you cannot get a picture, write down exactly what is missing; never pretend.

## 4. Emblems and cover signs (original drawings)

- **Emblems:** draw all 14, better than today, plus the new ones. Start from the three the owner likes (three-leaf, four-leaf, double heart) and keep their feel. Deliver each as SVG with filled closed outlines, no text, no gradients, square view box, and a PNG preview at 512 px, 64 px and **16 px**. It must still read at 16 px. Leaves must look like real clover leaves, readable one by one, joined in the middle, with the stem attached.
- **Cover signs:** one unmistakable sign per magic (105, section 9), plus two smaller companion marks for corners, border and spine. The test: someone who sees only the sign guesses the magic. Say which picture each is based on.
- **Icon set:** the owner wants a *massive* one. On top of the above: one small icon per spell (all of them), one per book shape, binding, clasp, leather, condition and rank. Flat, two or three tones, readable at 16 px and 32 px. Make the drawing rules first, then a full set for one magic, then the rest.

## 5. The book itself: every part a book can have

Give a catalogue with a picture, a one-line description and a drawing or measured sketch for each. Aim for these numbers:

| Part | How many | Notes |
|---|---|---|
| Outline (shape) | 16+ | the 9 of today (bound, tall, torn, silk, cord, bone, plate, crystal, bark) plus **heart, star, spade, clover, diamond, round, thin, very thick, huge, pocket size**, scroll, loose spinning pages |
| Binding | 10+ | raised bands, open stitching, cord-wrapped, ring-bound, riveted metal, grown wood, bone hinge, folded silk, chained, no spine |
| Cover material | 20+ | the 13 of today (calf, scorched, stone, silk, frost, metal, cloud, night, moss, blotch, hide, shell, ruin) plus new ones: scale, feather, glass, coral, lacquer, woven thread, parchment, obsidian ... |
| Clasps, corners, straps | 15+ | locks, chains, buckles, claws, roots, ribbons, seals |
| Page edges | 8+ | plain, gilded, painted, burnt, torn, wet, frosted, inked black |
| Paper | 8+ | parchment, vellum, black paper, blue paper, translucent, stained |
| Condition | 4 | pristine, handled, worn, ruined, with damage that fits the magic (fire is singed, water soaked, ...) |

Then the **rules for putting them together**: which parts fit which magic, and how social class (royalty, noble, commoner, peasant), leaf rank and rarity change them. Devil books come both brand new and tattered. Two players with the same magic should nearly always hold visibly different books. Odd shapes must still be able to open, turn pages and close: give the hinge line and the page outline for each.

**Carrying the book:** the hip belt of today looks bad. Design 6 or more holders that a player could craft and wear (belt harness, shoulder strap, satchel or mail bag, back carrier, chained, floating free) with materials and a sketch from three sides.

## 6. The pages

- **Left page:** a drawing of **the spell on that page**, not the magic's symbol. One line of brief per spell for all spells; finished drawings for the first batch (section 10).
- **Right page:** text the player can **really read**, in beautiful cursive: the spell's name, two or three short lines on what it does in the voice of an old spell book, and an incantation. Write it for every spell. Choose or design a cursive that stays readable at a small size on a Minecraft book; give the font file with its licence (free to ship in a mod, for example OFL), and test pictures at the real size.
- **Devil books** use an invented script nobody can read, but the same spell always gives the same signs. Design the alphabet.
- **Page styles:** borders, initials, margins and ink per magic, so an ice page does not look like a fire page.
- **Unlocking pages:** as in the anime, a new page appears at a turning point. Research how that works in the story. Then design two ways side by side: **mastery** (what the mod has now, stays) and **finding pages in the dungeons**, which are being reworked (the finished dungeon plan is in `docs/owner/dungeon_pack`; fit to it, do not change it). Say what the player finds, how it joins the book, what is seen and heard at that moment, and what happens with a duplicate or a page of another magic.

## 7. Spells: how many, what quality, and do they do what they say

The mod has 1,790 spells in 106 books today; every book has at least 15. Section 9 gives a target per magic: 24 for the great magics, 20 for the ones with named users, 18 for the rest, which is 334 new ones. *These targets are the grimoire chat's suggestion, not the owner's decision; say so if you would choose differently.* **Better comes before more:** fix the weak spells of a magic before adding any.

For every spell, one row in `spells/<magic>.csv`: id (existing ids never change), name, canon or invented, source, what it **does** (one mechanic you could explain in a sentence), verdict (**keep / rework / new**), what is wrong today (only if you read the code), role (attack, area, defence, movement, control, summon, support, signature), the four effect beats below, sound idea, icon brief, page picture brief, page text, incantation. Numbers for damage, cost and cooldown only as clearly marked proposals.

**No two spells in one book may share both role and mechanic.** Each book needs a mix of roles, one signature spell, and at least one trick no other magic has.

**The quality bar for effects** (the time bubble, the sigils, Iron's Spells). Every spell has four beats:
1. **Cast:** something gathers at the hand or book, 5 to 15 ticks.
2. **Body:** a real *shape* that belongs to the magic (a thorn vine, a clock face, a wave with a crest), not a coloured ball or beam.
3. **Hit:** a burst with a clear direction, plus a mark on the ground or target.
4. **Fade:** pieces that fall, melt, wither or drift the way that material would.

Plus: three or more tones and one bright core colour; soft edges; big calm shapes first, small details second; movement that eases in and out. Study *why* Iron's Spells looks good (few shapes, strong silhouettes, layered quads, good timing) and write it as rules. Do not copy its code, textures or names.

**Cost limits, always:** no shader files needed; at most 100 quads (400 corner points) per effect; at most 64 effects alive on a client; few small packets, sent once to nearby players only; no extra entities where an effect will do; server zones pulse every 10 ticks or slower. Give the worst case per effect.

Magics that have no effect file under their own name today, so probably the plainest (some borrow a family's file; check): Explosion, Magma, Mist, Sand, Sword, Shadow, Poison, Sealing, Reinforcement, Creation, Copy, Illusion, Dream, Steel, Cotton, Mineral, Red Ochre, Rock, Sandstone, Skin, Switching, Tongue, Stone.

## 8. Mixed magics: the generator (deliver a design AND working code)

97 magics can be rolled, which gives 4,656 possible pairs. Of the pairs whose parents have nothing in common, 2,106 have no known blend and become a "born" magic today. Nobody can draw that many by hand, so the effects have to **truly merge by rule**, and the best pairs get a hand-made touch on top.

History you should know: an older merge generator was **removed in version 1.93.0 at the owner's request** (its description is still in `docs/magic_merge.md`). It recoloured the parents' effects and played them at the same spot. The new one must not be that again: it has to make **one new thing**, not two things on top of each other.

**The idea to work out: every magic gets a "genome"**, one data record in `genomes.json`:

- `palette`: core, main, edge, shadow
- `body`: the shapes it is made of (tongue of flame, vine, eye, shard, ribbon, droplet, feather, gear ...)
- `surface`: what covers a shape (thorns, scales, frost, cracks, veins, ink)
- `growth`: how it appears (grows, unfolds, condenses, cracks open, is drawn)
- `motion`: how it moves (whips, drifts, pulses, spirals, falls)
- `hit` and `fade`: how it lands and how it ends
- `rule`: its one special gameplay idea (Eye: sees and marks a target; Briar: roots, bleeds, returns damage)
- `sound`, `sign` (the cover sign's parts), `book` (material, binding, shape)
- `words`: name parts and epithets

**Mixing rule:** one parent gives the **body and motion**, the other the **surface, hit and rule**, and one feature of each is *swapped into* the other. Which parent leads is chosen by the magics themselves, never by the order the player got them. The result is always the same for the same pair, so every player with that pair has the same magic, while the *book* still differs per player.

**The example to get right first: Eye + Briar.** Not green beams with eyes beside them, but for instance: thorn vines whose roses **open as eyes**. The caster looks at a target; an eye-rose blooms on it and marks it; briars burst out wherever a marked target runs; a wall of thorns that watches, and lashes only what it sees. Cover: an iris made of petals behind crossed briars. A name with a meaning, not two glued word halves.

Every mixed magic gets: a name (with a rule against ugly or silly results), a colour set, a sign, a book, page style, and **12 spells**: 4 that are the first parent's idea in the second one's material, 4 the other way round, and 4 that only exist because both are there. Also decide and explain: what happens for pairs that already blend into a known magic (Fire + Water gives Glass today), three-way mixes (later, not now), and devil magics and Anti-Magic (never mixed today).

**Deliver as code:** plain Java 21 without any Minecraft classes: `MagicGenome` (the record), `MixRules` (two genomes in, one mixed genome and 12 spell descriptions out), a small command-line preview that draws the result for any pair as a picture, and tests. Tests must show: the same pair gives the same result in both orders; all 4,656 pairs give a result without an error; no two pairs share a name; every effect stays inside the limits of section 7; and across all pairs the silhouettes really differ (say how you measure it). Existing players keep their magic: today's `born` data (parents, name, signature) must stay loadable, and the new look can be switched off by a server setting.

Also hand-write the **60 best pairs** (name, one-line idea, sign, two special spells) so the famous combinations feel made by a person.

## 9. All 105 magics

"Now" and "Target" are numbers of spells. "Nature" is how the mod classes the magic for mixing. "Book" is today's shape and leather. Every spell name is in `grimoire_spell_list.md`.

| # | Magic | Now | Target | Nature | Book today | Named users in the mod |
|---|---|---|---|---|---|---|
| 1 | **Flame Magic** | 33 | 33 | hot | bound, calf | Fuegoleon, Mereoleona, Leopold, Magna, Floga |
| 2 | **Explosion Magic** | 15 | 20 | hot + gust | bound, scorched | - |
| 3 | **Magma Magic** | 15 | 20 | hot + stone | bark, scorched | - |
| 4 | **Water Magic** | 22 | 24 | flow | silk, silk | Noelle, Lolopechka |
| 5 | **Ice Magic** | 15 | 24 | cold + flow | crystal, frost | - |
| 6 | **Mercury Magic** | 19 | 20 | flow + metal | silk, metal | Nozel |
| 7 | **Mist Magic** | 15 | 18 | flow + gust | silk, cloud | - |
| 8 | **Wind Magic** | 27 | 27 | gust | tall, moss | Yuno |
| 9 | **Star Magic** | 15 | 24 | gust + bright | tall, night | - |
| 10 | **Storm Magic** | 17 | 20 | gust + flow | cord, cloud | Kaiser |
| 11 | **Earth Magic** | 15 | 24 | stone | bark, stone | - |
| 12 | **Plant Magic** | 21 | 24 | green | bark, moss | Mimosa |
| 13 | **Sand Magic** | 15 | 18 | stone + gust | bound, stone | - |
| 14 | **Light Magic** | 24 | 24 | bright | tall, silk | Karna, Lemiel |
| 15 | **Lightning Magic** | 24 | 24 | bright + gust | bound, silk | Luck, Gadjah |
| 16 | **Sword Magic** | 16 | 24 | bright + body | plate, metal | - |
| 17 | **Dark Magic** | 29 | 29 | shade | cord, night | Yami |
| 18 | **Shadow Magic** | 25 | 25 | shade + space | cord, night | Nacht |
| 19 | **Poison Magic** | 18 | 20 | soul + shade | silk, blotch | Gordon |
| 20 | **Spatial Magic** | 21 | 24 | space | tall, calf | Finral, Langris |
| 21 | **Mirror Magic** | 20 | 20 | space + bright | crystal, metal | Gauche |
| 22 | **Gravity Magic** | 18 | 24 | space + body | cord, night | Dante |
| 23 | **Time Magic** | 17 | 24 | time | bound, calf | Julius |
| 24 | **Sealing Magic** | 21 | 24 | time + space | plate, calf | Secre |
| 25 | **Reinforcement Magic** | 15 | 20 | body | plate, calf | - |
| 26 | **Beast Magic** | 15 | 20 | body + green | bark, hide | - |
| 27 | **Bone Magic** | 18 | 24 | body + soul | bone, shell | Zenon |
| 28 | **Blood Magic** | 17 | 24 | body + soul | silk, blotch | Vanica |
| 29 | **Creation Magic** | 16 | 20 | maker | crystal, silk | - |
| 30 | **Copy Magic** | 15 | 18 | mind | tall, calf | - |
| 31 | **Illusion Magic** | 15 | 20 | mind + bright | cord, night | - |
| 32 | **Dream Magic** | 16 | 20 | mind + time | silk, cloud | Dorothy |
| 33 | **Anti-Magic** | 15 | 24 | never rolled | torn, ruin | Asta |
| 34 | **Steel Magic** | 19 | 20 | metal + body | plate, metal | Klaus |
| 35 | **Thread Magic** | 20 | 20 | maker | cord, silk | Vanessa |
| 36 | **Transmutation Magic** | 17 | 20 | stone + maker | crystal, calf | Grey |
| 37 | **Ash Magic** | 19 | 20 | hot + shade | torn, scorched | Zora |
| 38 | **Cotton Magic** | 18 | 20 | maker + green | silk, cloud | Charmy |
| 39 | **Recombination Magic** | 19 | 20 | maker + body | plate, stone | Henry |
| 40 | **Painting Magic** | 28 | 28 | maker + mind | tall, silk | Rill |
| 41 | **World Tree Magic** | 21 | 21 | green + stone | bark, moss | William |
| 42 | **Dice Magic** | 15 | 18 | mind | bound, night | - |
| 43 | **Slash Magic** | 17 | 20 | body + bright | tall, hide | Jack |
| 44 | **Compass Magic** | 16 | 20 | space + mind | bound, calf | Letoile |
| 45 | **Kotodama Magic** | 16 | 24 | never rolled | cord, ruin | Zagred |
| 46 | **Game Magic** | 15 | 18 | mind + maker | plate, night | - |
| 47 | **Demon Beast Magic** | 15 | 20 | never rolled | bone, ruin | - |
| 48 | **Body Magic** | 16 | 18 | body | bound, hide | - |
| 49 | **Eye Magic** | 16 | 18 | mind + bright | silk, blotch | - |
| 50 | **Eyeball Magic** | 15 | 18 | shade + mind | bone, blotch | - |
| 51 | **Curse Magic** | 19 | 19 | never rolled | torn, night | - |
| 52 | **Curse-Warding Magic** | 16 | 20 | soul + time | cord, silk | - |
| 53 | **Demon Fire Magic** | 15 | 20 | never rolled | bone, scorched | - |
| 54 | **Demon Ice Magic** | 15 | 20 | never rolled | bone, shell | - |
| 55 | **Demon Light Magic** | 15 | 20 | never rolled | bone, night | - |
| 56 | **Demon Water Magic** | 15 | 20 | never rolled | bone, blotch | - |
| 57 | **Barrier Magic** | 15 | 18 | space | plate, silk | - |
| 58 | **Key Magic** | 15 | 18 | space + mind | plate, calf | - |
| 59 | **Chain Magic** | 15 | 18 | metal + body | plate, metal | - |
| 60 | **Butoh Magic** | 19 | 20 | maker + body | cord, silk | Kiato |
| 61 | **Briar Magic** | 19 | 20 | green + body | tall, moss | Charlotte |
| 62 | **Cherry Blossom Magic** | 18 | 20 | green + gust | silk, silk | Kirsch |
| 63 | **Fungus Magic** | 15 | 18 | green + shade | bark, blotch | - |
| 64 | **Food Magic** | 16 | 18 | maker + hot | bound, calf | - |
| 65 | **Crystal Magic** | 15 | 20 | gem | crystal, frost | - |
| 66 | **Corundum Magic** | 15 | 18 | gem + metal | crystal, calf | - |
| 67 | **Bronze Magic** | 15 | 18 | metal + stone | plate, hide | - |
| 68 | **Copper Magic** | 15 | 18 | metal | plate, calf | - |
| 69 | **Iron Magic** | 15 | 18 | metal | plate, stone | - |
| 70 | **Black Oil Magic** | 15 | 18 | shade + flow | silk, night | - |
| 71 | **Gel Magic** | 15 | 18 | flow + maker | silk, blotch | - |
| 72 | **Glass Magic** | 15 | 18 | gem + hot | crystal, metal | - |
| 73 | **Bubble Magic** | 15 | 18 | flow + bright | silk, silk | - |
| 74 | **Ice Wedge Magic** | 15 | 18 | cold | crystal, frost | - |
| 75 | **Legion Magic** | 15 | 18 | maker + body | plate, hide | - |
| 76 | **Air Magic** | 15 | 18 | gust | tall, cloud | - |
| 77 | **Hair Magic** | 15 | 18 | body | cord, hide | - |
| 78 | **Memory Magic** | 15 | 18 | mind + time | tall, night | - |
| 79 | **Mineral Magic** | 16 | 20 | stone + gem | crystal, stone | Mars |
| 80 | **Modification Magic** | 15 | 18 | maker + body | plate, metal | - |
| 81 | **Mucus Magic** | 15 | 18 | flow + body | silk, blotch | - |
| 82 | **Mud Magic** | 15 | 18 | stone + flow | bark, blotch | - |
| 83 | **Nail Magic** | 15 | 18 | body + metal | bone, hide | - |
| 84 | **Permeation Magic** | 15 | 18 | space + shade | tall, stone | - |
| 85 | **Poison Plant Magic** | 15 | 18 | green + soul | bark, blotch | - |
| 86 | **Red Ochre Magic** | 15 | 18 | stone + maker | bark, scorched | - |
| 87 | **Rock Magic** | 15 | 18 | stone | bound, stone | - |
| 88 | **Sandstone Magic** | 15 | 18 | stone | bound, stone | - |
| 89 | **Scale Magic** | 15 | 18 | body | bone, shell | - |
| 90 | **Shakudo Magic** | 15 | 18 | metal + gem | plate, night | - |
| 91 | **Skin Magic** | 15 | 18 | body | torn, hide | - |
| 92 | **Smoke Magic** | 15 | 18 | shade + hot | cord, cloud | - |
| 93 | **Snow Magic** | 15 | 18 | cold + gust | silk, frost | - |
| 94 | **Song Magic** | 18 | 20 | maker + gust | tall, silk | Kahono |
| 95 | **Soul Corpse Magic** | 21 | 21 | soul + shade | bone, ruin | Rades |
| 96 | **Soul Magic** | 17 | 20 | soul | silk, night | Lucius |
| 97 | **Sound Magic** | 15 | 18 | gust + maker | tall, calf | - |
| 98 | **Spike Magic** | 15 | 18 | stone + body | bone, shell | - |
| 99 | **Switching Magic** | 15 | 18 | space + mind | plate, silk | - |
| 100 | **Tongue Magic** | 15 | 18 | body | bone, hide | - |
| 101 | **Tree Magic** | 15 | 18 | green | bark, hide | - |
| 102 | **Stone Magic** | 15 | 18 | stone | bound, stone | - |
| 103 | **Vine Magic** | 15 | 18 | green | tall, moss | - |
| 104 | **Vortex Magic** | 15 | 18 | gust | silk, calf | - |
| 105 | **Wing Magic** | 15 | 18 | gust + body | tall, silk | - |

A 106th book, **Forbidden Magic**, belongs to no magic of its own; it is in the spell list. Also list canon magics that are missing here.

For **each** magic write one page, `magics/<number>_<magic>.md`: what it is in the story and how it behaves (with sources), who uses it, what it must feel like in one sentence, colours (four hex values), shapes, movement, sound, cover sign, book parts, page style, its genome, its spells (keep, rework, new), and its one trick no other magic has.

## 10. The order, and what to hand back

This is far too much for one sitting. Work in batches and hand over a **complete, usable zip after each**, so building can start early. Tell the owner the plan and the rough size before you start, and get a yes.

1. **Batch 1:** all reference pictures and the emblems (sections 3 and 4), the drawing rules, and one magic finished from end to end as the example: **Briar**.
2. **Batch 2:** the generator with the genomes of all 105 magics, and Eye + Briar worked out completely.
3. **Batch 3:** the book-part catalogue, the holders, the pages, the fonts and the devil script.
4. **Batch 4 and on:** about ten magics per batch with everything from section 9. Start with the ones that need it most: Explosion, Magma, Mist, Sand, Sword, Shadow, Poison, Sealing, Reinforcement, Creation, Copy, Illusion, Dream, Steel, Cotton, Mineral, Red Ochre, Rock, Sandstone, Skin, Switching, Tongue, Stone.

`grimoire_master_pack_<batch>.zip`:

- `README_FOR_CLAUDE.md`: how to use it, what is guessed, what could not be fetched
- `00_FOR_THE_OWNER.md`: one page in plain words, with pictures
- `refs/` + `index.csv`, `emblems/`, `signs/`, `icons/` (SVG and PNG)
- `books/` (catalogue, rules, holders), `pages/` (font, script, borders, texts)
- `magics/`, `spells/*.csv`, `genomes.json`, `generator/` (Java, tests, preview pictures)
- `EFFECT_RULES.md`: the quality rules and the cost per effect
- `OPEN_QUESTIONS.md`: every decision the owner still has to make, each with your recommended answer

Before you hand over, check it yourself: open every picture at its real size and look at it, run the tests, count that all 105 magics and all spell ids are there, and say honestly what is unfinished. Never call something done that you did not look at.
