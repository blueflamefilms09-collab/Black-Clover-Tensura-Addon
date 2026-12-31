# Grimoire lane notes (branch claude/lane-grimoires)

## Plan (owner said yes to the safe way)
One "Grimoire" skill as a face over the old books. The books stay learned and keep pages, unlock bits, mastery and cooldowns: no save is converted.
Rejected: a true merge into one skill (every save converted, a second conversion to switch back).

## Slice 1: the one skill
- **NEW:** skill `anime_multiverse:grimoire` (`grimoireone/`), EXTRA type (a Unique one could be refused to a second player), free to learn. Modes = the open book's pages, plus "Next Book" with two or more books. Taking a grimoire in hand opens it.
- **NEW:** server setting `grimoire.oneSkill` (`anime_multiverse/grimoire-server.toml`, default true). false = the skill is taken away and every book is listed again.
- **REPLACED:** nothing removed. The books and `page_*` skills are left out of Tensura's skill list (client mixin) and the hub's Skills tab while the player has the Grimoire skill. Key slots already bound to a book still work and still show.
- **KEPT:** every old skill id, character spell sets, Ultimates, commands, quests, advancements.
- **Admin:** the setting above; `/skilltest` covers the new skill; self-test `grimoire.one`.
- **Cost:** per player one lookup every 5 ticks and a walk over the grimoire ids once a second; no new packets (normal skill sync), no rendering.

## Not done / not checked
- Nothing seen in a game: the list hiding (mixin) is the main risk. If Tensura changes that method the mixin silently does nothing and the books show again.
- The floating grimoire's page flip with the new skill is not checked.
- Icon is a placeholder (the Forbidden grimoire icon). No advancement.
- A key set to Grimoire page N casts a different spell after Next Book.
- The Codex still lists each book's pages (that is wanted for now).

## Slice 2: the clover grimoires (the generator upgraded)

Asked for by the owner on 2026-12-24: keep the page turning and the smooth opening and closing of the film, give every style its own book, and "upgrade the current grimoire generator" of the mod with it.

- **NEW:** every one of the 105 magics has its own book: one of nine shapes (bound, tall, torn, silk, cord, bone, plate, crystal, bark), its own leather, engraved cover, spine, handwriting, page picture and
  spell circle. Named owners who share a magic have their own sheets (Mereoleona, Leopold, Magna, Langris, Karna, Floga, Gadjah, Lolopechka). Fusion books carry both parents' covers, cut diagonally.
  All 14 covers have a raised emblem.
- **NEW:** smooth opening and closing, six pages turning when the book opens, three on a change of spell, a circle and the magic's signs round the book, a flash on a cast.
- **NEW:** client setting `visual.cloverGrimoires` in `anime_multiverse/grimoire-client.toml` (default true). false = the book of before, exactly. `visual.classicGrimoires` still wins over both.
- **REPLACED (look only, behind that setting):** the one-shape revamp book, its three opening steps, rune ring and halo, for grimoires.
- **KEPT:** the revamp and classic books and their code, item ids, inventory of magics and colours, cast bursts and flutter motes, Julius's drum, the two codexes, the cheap classic copy for owners 24 to 64 blocks away,
  all Time Magic effects. While a picture is still being painted the book of before is shown for a moment.
- **Removed:** only this lane's own film tool `tools/blender/grimoire_clover_anim.py` (never part of the mod); `tools/grimoire_revamp/preview_clover.py` replaces it.
- **Made in Blender** (`bpy` 5.3): shapes `tools/blender/grimoire_clover.py`. The cover sheets are drawn by a script, `tools/blender/grimoire_designs.py`. Pictures come from the mod's own Java
  (`tools/grimoire_revamp/DumpClover.java` + `preview_clover.py`), in `docs/owner/grimoires/previews/`.
- **Cost, worst case:** at most 700 quads per open book within 24 blocks; nothing over the network, no server work, no entities. Painting a look takes about 10 ms, one at a time, on a background thread.
  At most 128 looks are kept (0.44 MB of video memory each, 56 MB if all are in use). Jar: about 1.2 MB before compression.
- **Admin:** `/multiverse grimoire canon <player> <book>` for the named books; any other look with
  `/give @s anime_multiverse:grimoire[custom_data={Cover:"SPADE",Magic:"ICE"}]` (add `Fusion:"ICE:FLAME"` for a fused one).
- **Tests:** `CloverGrimoireTest`.
- **Seen in the real game client** (software drawing, on GitHub): hip, opening, page turning, open from both sides, own view, closing, in the hand and in the inventory, day and night; pictures
  `docs/previews/ingame/system_grim_*.jpg`. To repeat it: a commit with `[clientshot] [shot-grimoires]` (`client/debug/GrimoireShots.java`, CI only).
- **The shimmer of rare books** (four-leaf, forbidden) stays in the inventory and in the hand; the book at the hip and the summoned one are drawn without it, because it tinted black and green covers purple.
- **Not checked:** shader packs, a frame-rate measurement with many players, sitting / swimming / flying poses.

## Slice 3: your own copy of a book, its size and its air

Asked for by the owner on 2026-12-24.

- **NEW:** two players with the same magic no longer hold the same book. Shape, gilding and wear come from social class, cover rarity, magic rarity and a fixed roll written on the book (`grimoire/BookMake.java`):
  pristine, handled, worn or ruined. The damage fits the magic: fire is singed, water soaked, ice rimed, plants mossy, metal rusted, stone cracked, the rest scuffed. Chances pristine / handled / worn / ruined:
  royalty 70/24/6/0, noble 45/34/16/5, commoner 25/38/27/10, peasant 8/24/40/28, devil books 30/18/22/30. A four-leaf-rank book is never worse than handled. Looks only, no power.
- **NEW:** the air round a book goes by rank and never covers it (a test checks that). Three leaves: three faint stars, open book only. Four-leaf rank (four-leaf, two spades, two hearts, five-sided diamond, legend):
  eight circling stars open, four at the hip. Five-leaf rank (five-leaf, three spades, black magic): a wreath of dark smoke. Stars wear three tones of the magic's own colour and use the star of the Shishou weapon.
- **NEW:** client setting `visual.openGrimoireSize` (0.25 to 1.0, default 0.5): the open book is half as big. 1.0 = the size of slice 2. The book at the hip keeps its size. **7.57.1 (owner: "tiny"): the setting is now `visual.grimoireOpenSize`, default 1.0 = the normal size.**
  2026-12-26 (owner: "they are tiny, fix them back to the normal size"): replaced by `visual.grimoireOpenSize` (0.25 to 1.5, default 1.0 = the original size); the new name so that saved files with 0.5 do not keep the books small.
- **REPLACED:** the spell circle behind every open book: only sealing, time and curse-warding magic keep it. The magic signs that drifted out of the open pages: now the stars. The five-leaf emblem: five separate leaves
  on pale ground. The stems of the three-, four- and five-leaf emblems now grow out of the leaves.
- **KEPT:** page turning, opening and closing, Julius's drum, the named characters' books as they were drawn, Time Magic effects.
- **Back to before:** server setting `GRIMOIRE_UNIQUE_LOOKS` off = every book as drawn; `visual.cloverGrimoires` off = the older books.
- **Admin:** `/anime_multiverse grimoire condition <player> <pristine|handled|worn|ruined|own>` (`own` = back to the rolled one).
- **Cost:** still at most 700 quads per open book; the air is at most 18 quads for smoke and 16 for stars, half of that at the hip. No packets, no server ticks, no entities.
- **Not checked:** shader packs, frame rate with many players, sitting / swimming / flying.
- **Not done yet (asked for):** a picture and readable cursive per spell on the pages (devil books unreadable), heart / star / spade shaped, thick and thin books, page unlocks in dungeons. The research prompt for these is
  `docs/owner/prompts/grimoire_master_prompt.md`.

## Slice 4: the redrawn covers, in the mod ("Put them in the mod", 2026-12-25)

- **NEW:** command `/anime_multiverse grimoire book <player> <magic>` (permission 2): an unbound three-leaf book of any magic, to look at its cover.
- **NEW:** client setting `visual.greatCovers` in `anime_multiverse/grimoire-client.toml` (default true, takes effect at once). false = the covers, colours, metal, stars and sparkles of slice 3.
  It only counts while the clover grimoires are on, so the older looks keep their older colours.
- **REPLACED:** 72 of the 113 covers (71 magics and Gadjah's own book): one great picture round the emblem. The old sheets are in `textures/grimoire_clover/old/` (415 KB); `designs.txt` marks the redrawn ones with `great`.
- **REPLACED:** the made-up book colours of 30 magics (green Snow, teal Mud, purple Tree) by leather, metal and glow after their spell colours (`BookPalette.FITTING`). Only books read them (`bookCover`, `bookTrim`, `bookGlow`):
  born magics and profiles still use `BookPalette.glow` and did not change.
- **REPLACED:** redrawn and newly coloured books get a paler metal on mid-tone leather. The other 41 covers are painted exactly as before (a test compares Fire).
- **REPLACED:** the stars are 1.5 times as big, never dim, and have a soft glow and a white heart. As many as before (8 / 4 / 3), still round the book.
- **REPLACED (by nothing):** the sparkles that drifted out of the pages of an open book, and the puff of them when it opened. A cast still sparks.
- **KEPT:** page turning, opening and closing, sizes and shapes, the pages, Asta's smoke, Julius's drum, Time Magic effects and Time's cover.
- **Cost:** stars of an open four-leaf book 40 quads (was 16), three-leaf 15 (was 6), at the hip 20 (was 8), two more draw calls; the whole book stays under 700 quads (tested). Fewer particles. No packets, no server work, no entities.
- **Not in it, waiting for the owner:** thin / thick / huge / pocket sizes and the two pages per spell. Running `tools/blender/grimoire_clover.py` would write the sizes into the mod: only after a yes.
- **Seen in the game** (CI client): `previews/slice4_ingame.jpg`; the setting was switched off and on in the same run.
- **Not checked:** shader packs, frame rate with many players.

## Slice 4 design history

- Pictures: `previews/slice4_pages.jpg`, `slice4_covers.jpg`, `slice4_shapes.jpg`.
- Owner's decision: **normal book shapes only**. The heart, star, spade, clover, diamond and moon books were tried and dropped; do not bring them back.
- Proposed NEW: four sizes of the normal book (thin, thick, huge, pocket), two sharp pages per spell (drawing left, readable cursive right, devil writing for the devil books), great covers for 11 magics: one picture fills the board and the emblem is part of it (`l_great_*` in `tools/blender/grimoire_designs.py`).
- Pages are painted by `tools/grimoire_revamp/page_design.py` (needs the research pack); the painter for the game is still to be written. Magics without drawings show their sign instead.
- The pack's Briar icon files show eyes, not roses; its Briar page drawings are right and are used instead.
- Second round ("Improve the covers first"): the stamped signs of the pack were too small and are gone; the 11 covers were redrawn as great covers. For the pale books the preview uses a lighter metal: in `CloverPainter.metal` the limit `c < .55f` becomes `.74f` and the metal goes towards `0xFFFBEE` with `min(.85, .45 + ...)`. In the mod it only applies to redrawn or newly coloured books.
- The owner sent the research pack a second time. Against the first one only wording changed: it now says the owner approved the look of the Star + Briar mix ("Star Thorn"), as the model for how a mix shows both parents. That is the pack's word; confirm it with the owner before building the mixes. Covers, pages, emblems, spells and code are identical.
- Third round ("Redraw the others too"): 60 more magics and Gadjah's own book redrawn as great covers (`l_great_*`), 72 books with the first 11. The other covers keep their drawing. Previews: `previews/slice4_covers_more_1..5.jpg`.
- Found: 30 magics have no entry in `BookPalette`, so their books get a made-up colour in the game (green Snow, teal Mud, purple Tree). The fix gives them leather, metal and glow after the spell colours in `WikiBooks`, and holds the lighter metal for pale books. In the mod since 2026-12-25 (`BookPalette.FITTING`).

## Slice 5: sharp books at every size (fix)

The owner: the new books look choppy and pixelated in the inventory and when held, compared to the first ones. Two causes, both fixed:

- The painted pictures had no smaller sizes, so a book in a slot, at the hip or far away showed only every third or fourth dot of its cover. `CloverBooks.Picture` now gives the game five sizes of every picture (each the mean of
  the one before) and reads between them. The render types ask for the old hard filter on every bind; the texture keeps its own.
- The covers were 128 x 160 dots, too coarse for a book held in front of your face. Every sheet is drawn at twice that now (same drawings, `FINE = 2` in `tools/blender/grimoire_designs.py`), and the painter takes both sizes.
- NEW: nothing in the game's rules. REPLACED: the sheets of `textures/grimoire_clover/` by the same drawings, twice as fine. KEPT: `old/` and `visual.greatCovers = false` (those books keep the old, coarse size, but shrink cleanly too).
- Cost: still one picture painted at a time on a background thread (about 40 ms instead of 10). Video memory: the first 32 looks 2.4 MB each, the other 96 0.6 MB each, 135 MB at the very most (was 56 MB). Jar + 0.9 MB. No server work, no packets.
- Admin: `/anime_multiverse grimoire book <player> <magic>` as before.
- Seen in the game (client screenshot run on the first half of this slice): clean in the inventory next to the books of before, sharp in the hand. Not seen: shader packs, a real graphics card.
- Also in this slice: in a slot the closed book is 14 % bigger and turned 15 degrees more to you, and its emblem is half as big again, so the leaves can be counted.

## Slice 6: books after the anime, page symbols, symbol generator ("Put all three in", 2026-12-25)

- **REPLACED:** the covers of 44 named owners by books drawn after their own in the anime, see CANON_BOOKS.md (`tools/blender/grimoire_canon.py`, up to six colours each). Redrawn a third time after the owner's "you're just skimming": Asta is soot-black
  and in tatters, Karna has no straps, Rades has a thin book (new body `thin` in `mesh.txt`, for him alone), Gadjah, Fuegoleon, Lemiel, Mars and most others are laid out as in their picture.
- **REPLACED:** the near-black five-leaf on Asta's own book by a worn brown one (owner: "Make it a bit brighter"). Only his book.
- **NEW:** the metal of a redrawn cover stands up from the leather (chains, vines, frames, bones), and the leaves stand on it. In a slot it lies flat, there it would be thinner than a dot.
- **NEW:** a soft light round every book, behind it, in the colour of its magic; 32 owners have the light the anime shows (`BookPalette.OWNER_GLOW`).
- **REPLACED:** the left page of all magics: one engraved drawing with light and shade (`tools/blender/grimoire_plates.py`). New drawings: sword, anti-magic, sand (dunes), time (hourglass), dream (dream catcher), ash, cotton, game. Those eight wear them on the cover too.
- **NEW:** `grimoire/SymbolMaker.java` + `grimoire_clover/signs.txt`: the sign of a mixed magic, made while the book is painted. The more solid magic leads and is the body, the other joins it (crown, behind, heart, halves, circle, buds; slice 7 reworked them) and
  leaves its surface on the outline (thorns, frost, drips, sparks, ... 17 kinds). The order of the pair does not matter; all 5,460 pairs come out different.
- **NEW:** `/anime_multiverse grimoire book <player> <magic> [second magic]` and `/anime_multiverse grimoire canon <player> <owner>` (permission 2). Advancement "A Sign of Its Own" (event `grimoire.fused`).
- **KEPT:** page turning, opening and closing, the text page, smoke and stars, normal book shapes, Julius's spinning book without a cover, Zagred's design (nobody has a picture of his), Time Magic effects. No magic was removed or renamed.
- **Back to before:** `visual.greatCovers = false` in `anime_multiverse/grimoire-client.toml`: old covers, old pages, flat metal, no light (`textures/grimoire_clover/old/`, 113 sheets).
- **Cost:** per open book 28 quads more (8 raised metal, 20 light), 730 at the very most (tested), one draw call more. Pictures are a third taller: 139 MB of video memory at the very most (96 different looks at once, was 128). Painting stays on the background thread.
  Jar about + 2 MB. No server work, no packets, no entities.
- **Not checked:** shader packs, frame rate with many players, a real graphics card.
- **Not done:** the four sizes as a choice, new pages per spell, holders, page unlocks in dungeons, effects of mixed magics.

## Slice 7: the light follows the book, designed covers for mixed magics (2026-12-25)

- **REPLACED:** the light round a book was a flat rectangle behind it ("a weird box around it"). `CloverDraw.glow` now works out the outline of the covers as the viewer sees them, closed, open and on the way, and the light starts there. Behind the book, never on it.
  The older round halo cut through the spine of an open book and washed it out: it is only drawn with the old covers now, and its flash on a cast is on the outline.
- **REPLACED:** the cover of a mixed magic was its parents' two covers cut on the diagonal ("looks so bad"). `grimoire/CoverMaker.java` designs one book per pair: the more solid magic's leather, a border inlaid in the other one's colour with a ribbon of its kind
  (17 surfaces: lightning, waves, leaves, cut stones, a key pattern, ...) and its small sign in the corners, the pair's own sign in metal and enamel in a medallion (6 shapes, 3 wreaths), the clover in a boss of its own, a matching back and spine.
  Rules: one deep leather, one inlay clearly lighter or darker, one metal, bright colours only as enamel. All 5,460 pairs are tested for colours that can be told apart. The same pair has the same book whichever magic comes first. Always straight corners.
- **REPLACED:** four of the six ways two drawings join (`SymbolMaker`): the second one looks for the freest place beside the first instead of a fixed one, circles leave the middle clear, halves are two whole drawings across a curved seam.
- **KEPT:** everything else; the books of single magics and named owners only get the new light. `visual.greatCovers = false` still brings back the old covers and no light. Admin: `/anime_multiverse grimoire book <player> <magic> <second magic>`.
- **Cost:** the light is at most 96 quads per book (was 20), 810 quads for an open book at the very most (tested); its outline takes about 20 microseconds per book and frame and allocates nothing. The halo's 20 quads are gone. No new pictures, no server work, no packets; jar unchanged.
- Client screenshot run: the grimoire scene is taken in full HD now.

## Slice 8: a page per spell (samples, waiting for the owner; nothing of it is in the mod)

- Nine drawings: Leo Rugiens, Exploding Fireball, Calidos Brachium; Sea Dragon's Roar, Sea Dragon's Cradle, Valkyrie Dress; Dark Cloaked Avidya Slash, Black Hole, Dark Cloaked Dimension Slash. Picture: `previews/slice8_spell_pages_samples.jpg`.
- Left the spell in the engraved style of slice 6, right its name in readable cursive over the writing the owner wants to keep. Drawn from the spells' names and effects in the mod, not traced from anime pictures.
- Made by `tools/grimoire_revamp/spell_pages/`, painted by the mod's own `CloverPainter.page` at twice the detail of today's pages (384 x 512 dots a page).

## Slice 9: a page per spell, Fire, Water, Dark, Wind and Anti-Magic (2026-12-25)

- **NEW:** an open book shows the spell its owner has chosen: 82 pictures (Fire 21, Water 17, Dark 15, Wind 21, Anti-Magic 8), each in the page style the owner approved (slice 8), with its name in cursive on the right. In a devil's book the name is in signs nobody can read.
  Changing the spell turns the book to it with the page turning of before: the old spell goes over with the first page, the new one arrives with the last. Everybody near sees the same pages. A book opens where its owner left it.
  Previews: `previews/slice9_open_books.jpg`, `previews/slice9_all_spells.jpg`.
- **NEW:** `/anime_multiverse grimoire turn <player> <page>` (permission 2): opens a floating grimoire at a spell to look at it; unlocks nothing. Advancement "Every Spell Has a Page" (event `grimoire.turned`). Self-test `visual.spell_pages`.
- **REPLACED:** nothing. **KEPT:** the pages of before for every spell without a picture (all other magics, and the pages every book shares), the page turning, opening and closing, Julius's spinning book, Time Magic. Damage and costs were not touched.
- **Back to before:** `visual.spellPages = false` in `anime_multiverse/grimoire-client.toml`; takes effect at once.
- **How:** `tools/grimoire_revamp/spell_pages/` (`main_magics.py` the drawings, `export.py` writes them), `grimoire/SpellPage` (puts a page together), `grimoire/CloverLeaves` (which spell lies where while pages turn), `CloverBooks` (pictures), `GrimoireSummon` (who has which page open).
  Drawn by our own script from the spells' names and effects, not traced. The handwriting is the font Dancing Script (Open Font License, text next to it).
- **Cost, worst case:** jar + 0.55 MB. Network: at most one small packet (page name, under 30 bytes) per player every 2 ticks, only while that player changes spells, only to players who see them; no work per tick beyond one comparison. No entities.
  Video memory: at most 16 spell pages at once, 2 MB each = 34 MB; further open books show the common pages. Painting a page takes 35 to 80 ms on a background thread, one at a time; until then the common page is there. Quads: the same as before (each page is drawn with its own picture, one more draw call per picture on the book, mostly one).
- **Not checked:** shader packs, a real graphics card, several players at once. The mod's client and the network code compile only in CI.
- **Next:** the other magics.

## Slice 10: a page for every spell of all 105 magics, and pages that mixed books make themselves (2026-12-25)

- **NEW:** every spell the mod had on 2026-12-25 (4,834) has a page in the style the owner approved. The 82 drawings of slice 9 stay; every other spell gets one from the page generator (`grimoire/SpellSign`): a shape chosen by what the spell is called
  (about 170 things in 20 arrangements, 686 pictures), dressed in what its magic is made of: something grows from the outline (flames, thorns, drips, frost, bolts, ... 28 kinds) and a grain runs through the colour (waves, bricks, wood, cracks, ... 18 kinds).
  No two spells of one book have the same picture. All 105 magics have empty pages of their own (frame, corner signs, circle, handwriting). Previews: `previews/slice10_other_magics.jpg`.
- **NEW:** in a mixed book the other magic grows out of the spell, in its own colour: an ice lance with bolts, a smoke snake that drips blood, a wave on fire. The drawings of slice 9 do that too. Preview: `previews/slice10_mixed_books.jpg`.
- **REPLACED:** the paper of a devil's book is a little lighter on spell pages and its stains keep off the writing, because the names could not be made out. Self-test `visual.spell_pages` now counts all magics (fails under 95 %) and logs the spells without a picture.
- **KEPT:** the drawings of slice 9, the text page, the page turning, the common pages (a spell added later has them until it gets a line). No spell, damage or cost was touched, and no magic was reworked: this only changes what the pages show.
- **Back to before:** `visual.spellPages = false` in `anime_multiverse/grimoire-client.toml`. Admin: `/anime_multiverse grimoire book <player> <magic> [second magic]`, then `/anime_multiverse grimoire turn <player> <page>`.
- **For a new spell:** add `MAGIC page Name` to `tools/grimoire_revamp/spell_pages/spell_names.txt` (the self-test logs what is missing), run `assign.py`, then `export.py signs`; `by_hand.txt` overrules the words. `SpellSignTest` says what is wrong.
- **Cost, worst case:** as slice 9: at most 16 spell pages in memory (34 MB), one painted at a time on a background thread, dressing adds a few milliseconds to it. The list (60 KB) is read once. No server work, packets, entities or quads more. Jar + 3.2 MB (packed with `pack.py` after `export.py`, not a dot changed). Jar of this branch about 493 MB, limit 500 MB.
- **Not checked:** shader packs, a real graphics card, several players at once.

## Slice 11: every Briar spell as a real 3D model (2026-12-25)
The look is the owner's own pack (`effects/briar_3d`, its films are the quality the rest of the magic is built to). Preview, before next to after: `previews/slice11_briar_3d.jpg`.
- **NEW:** 19 spells draw as solid models: canes with four sides, thorns, folded leaves, roses with 14 to 24 petals (`vfx/client/layer/BriarBloomLayer.java`, `BriarArt.java`, five textures, 148 KB). 22 shapes appended after `NEW_ORDER`: one per spell, the landing of Briar Leap (`BLOOM_LAND`), and three no spell uses yet (`BLOOM_SEED`, `BLOOM_GRAB`, `BLOOM_STAR_THORN`). `VfxBlend.SOLID`: opaque, writes depth, hard pixels; every other blend works as before.
- **REPLACED:** the flat Briar pieces of these spells: Briar Strike, Thorn Lash, Creeping Vines, Bleeding Thorn Wall, Rose Scent, Thorn Reflect, Briar Leap, Briar Garden, Corpse-Hunting Briar Tree, Queen of Briars, Rose Garden Bloom, Thorn Spike Row, Thorn Javelin, Bramble Cage, Briar Whirl, Healing Rose, Wild Rose Thicket, Blue Rose Paradise, Scarlet-Braided Battle Spear. `visual.solidSpells = false` in `anime_multiverse/grimoire-client.toml` plays the old pieces again (`SolidSpells.old`), without a restart.
- **KEPT:** damage, cost, cooldowns, reach and when a blow lands. `BRIAR_FX1/2/3` stay for everything else that uses them.
- **Not the same as in the films:** the thorns of Briar Leap come up where the player lands, not where they aimed, because the blow is there. In the caster's own view the crown and collar of the Queen and the top ring of Thorn Reflect are left out, and the spear flies beside the eye: they stood in front of the lens.
- **Thorn Javelin** bursts a second time in the picture 20 ticks after it hits. That burst does no damage: it would be a balance change, so the owner decides.
- **Admin:** `/skilltest` gives the book; self-test `magic.briar_solid` casts all 19 at a foe.
- **Cost, worst case:** one spell draws at most 1,315 faces (Blue Rose Paradise from inside), hard limit 1,400; most stay under 600. Packets per cast: 1 to 3 as before or fewer (Rose Garden Bloom 1 instead of 7, Wild Rose Thicket 1 instead of 6 pictures); Creeping Vines one for each foe, at most 5; Queen of Briars 1 + at most 6. No entities. All through the existing packet budget, range and distance culling.
- **Not checked:** shader packs, a real graphics card, a fight with many players.

## Slice 12: mixed magics in 3D, built from both parents (2026-12-25) - SWITCHED OFF until the owner says yes
The owner: "eye magic and like briar magic, and it became some weird thing. Like you need to actually make it so the different VFFX actually merge together to make new ones". Preview: `previews/slice12_mixes.jpg` (before next to after); the films were sent in the chat.
- **NEW:** a generator that builds the six forms (lance, nova, wave, orb, rain, spiral) of the Signature, Fusion and Born spells from the parts of both magics (`vfx/MixParts.java`: 32 bodies, 17 surfaces, 11 motions, a colour for each of the 105 magics, from the owner's pack `generator/genomes.tsv`; `vfx/client/layer/BornMagicSolid.java`). The more solid magic gives the big body and the motion, the other one grows on it as a collar or a crown, winds round the spine, and gives the hit. Order never matters: Eye + Briar = Briar + Eye. A wizard with one magic gets the same forms in that magic alone. One 4 KB texture (`tools/gen_mix_solid_texture.py`).
- **REPLACED (only when `visual.solidMixes` is on, CLIENT, default off for now):** the two-coloured sparks and rings, which were the same for every pair. Off = those, unchanged.
- **KEPT:** damage, cost, cooldown, reach, timing and names. Lucius, the tower and the ultimates still use the old `BORN_*` shapes: they send a random seed, so only the new `MIX_*` shapes (appended last) are read as two magics.
- **Admin:** `/anime_multiverse grimoire mix <player> <magic> <magic>` plays the six forms in front of the player, no damage. `/anime_multiverse grimoire book <player> <magic> <magic>` gives the book. Self-test `magic.mixed_solid` casts all six forms with a pair, the pair turned round and one magic alone.
- **Cost, worst case:** no new packet and no longer packet (both magics ride in 16 bits of the seed that were random before). One effect draws at most 1,200 body faces and about 50 of light (measured on 18 pairs with the heaviest bodies: lance 1,021, nova 1,242, wave 1,102, orb 391, spiral 560 and three at once, rain 338 and up to five at once). No entities. Existing range, budget and distance rules.
- **Test pins moved:** `KiBlastMathTest` (which shape is the last one) and `WindMcSourceScanTest` (the line that keeps pixel textures sharp) were written for the code before slice 11 and stopped its build; they now check the new order and the new line.
- **Not checked:** all 5,460 pairs by eye (all 32 bodies were looked at, and about a dozen pairs), shader packs, a real graphics card, a fight with many players. The names and spell texts of the pack are not used: names stay as they are.

## Holders for the book: proposal, not in the mod (2026-12-25)
Six designs made in Blender by `tools/blender/grimoire_holders.py`: `previews/holders_proposal.jpg`. The owner chooses which go in.
Second round after the owner's notes ("clips popping off", "chains", "on its side", each holder its own way of sitting): `tools/blender/grimoire_holders2.py`, `previews/holders2_proposal.jpg` (top closed, below open), film in the chat. Belt cradle, shoulder strap, satchel, back straps, chest chains with padlocks, thigh case on its side; every clip, claw and lock has a hinge that opens before the book flies out. 136 to 219 faces each, chains 780. Not in the mod yet.

## Slice 13: mixed magics as spells with a name, and fire and water never mix (2026-12-26)
The owner about slice 12: eyelids clip, fire and ice do not look like it, "why does time magic have chains", "Rain doesn't even look like Rain", water looks "like blocks", lightning and sword "should show lightning and actual swords"; "try to build around their actual like what they're called and their description"; "some magics just should never mix. Like that should be a rule".
- **NEW, on:** the rule. Fire magics (Flame, Explosion, Magma, Ash) and water magics (Water, Ice, Ice Wedge, Snow, Mist, Mercury, Gel, Bubble, Mucus) are never paired in a new grimoire (`MagicFlavors.neverMix`, `Questionnaire.result`); the next attribute that fits takes the place. SERVER setting `wizard.fireAndWaterNeverMix` in `anime_multiverse/multiverse-server.toml`, default true, false = as before. Fire + water used to give Glass or Mist Magic: those two still come up by themselves. Books players already have are kept. Test `NeverMixTest`.
- **REPLACED, on (owner 2026-12-26: "Use the named spells"):** the three pages of a mixed grimoire (`signature_spell`, `born_spell_2`, `born_spell_3`) no longer cast the wizard's lance, orb, nova ... when both magics are among the 14 that are drawn. They cast three named spells: the attack of each magic done with the other one, and an area spell of the more solid one. SERVER setting `wizard.namedMixedSpells` in `anime_multiverse/multiverse-server.toml`, default true, false = the old forms. Pairs with one of the other 91 magics keep the old forms until those are drawn and shown.
- **How they are built:** words, order and way of hitting in `vfx/MixSpells.java` (names and ideas from the owner's pack, `generator/genomes.tsv`), drawing in `vfx/client/layer/BornMagicSpells.java`, materials in `particle/mix_stuff.png` (17 KB, `tools/gen_mix_stuff_texture.py`), casting in `SignatureSpell.performNamed`. The 14: Flame, Water, Ice, Lightning, Storm, Gravity, Soul Corpse, Time, Star, Briar, Eye, Chain, Sword, Beast.
- **How they hit:** an attack reaches 16 blocks and hurts when the picture arrives: some along the whole way, the others 2.5 blocks round the end. The area spell covers 4.6 blocks, 20 blocks away at most, and looks for foes three times. A foe is hurt once per cast. The damage per hit, the riders, the cost and the cooldown are the old ones; who is hit follows the new form.
- **Looked at:** all 267 spells of the 89 allowed pairs, one picture each (`previews/slice14_all_attacks.jpg`, `slice14_all_areas.jpg`). In the first round the second magic was missing or hidden in about a third of them (Beast never showed, Gravity and Time had no area spell of their own); each magic now has its own way to go with a flying spell (`escort`), to stand round an area (`round`) and to burst.
- **KEPT:** the six forms of slice 12 (for all other pairs, and for everybody with the setting off), damage, cost, cooldown. Time Magic's own effects and files are untouched: the clock is drawn here.
- **Admin:** `/anime_multiverse grimoire mix <player> <magic> <magic>` plays the three named spells first (both magics among the 14) and writes their names in the chat, then the six forms; it also says when a pair is fire and water.
- **Cost, worst case:** one effect at most 1,200 faces (hard cap; measured over all 267 spells, every 3 ticks: attacks at most 879, areas at most 1,158), one effect packet per cast as before, no entity, same range and budget rules. On the server: one ray to the ground and at most three searches for foes near one point per cast. The rule is one comparison when the questionnaire is read.
- **Test:** `MixPartsTest` (names, order, three different names per pair), self-test `magic.mixed_named` (all three slots must hurt the foe, on a real server).
- **Open for the owner:** should other opposites never mix either (Light and Dark give Illusion Magic today)?
- **Not checked:** in a running game, shader packs, many players.

## Slice 14: named spells for the other 91 magics (2026-12-26) - ON (owner, after seeing the pictures and the film: "Switch on all 91")
With slice 13 the named spells cover 14 magics; these are the rest, so every mix of the 105 has three spells with a name and a look of its own. Previews: `previews/slice15_91_attacks.jpg`, `slice15_91_areas.jpg`.
- **NEW, on:** a row for each of the 91 in `vfx/MixSpells.TABLE` (names and ideas from the owner's pack, `generator/genomes.tsv`) and a look in `vfx/client/layer/BornMagicForms.java`. A magic is what it is made of (fire, gas, liquid, lava, clear stone, rope, light, thing) plus one of 14 ways to attack and 11 ways to fill an area; what makes it that magic is drawn for it: grass blocks, chessmen, dice, cakes and bread, bells, notes and a drum, mushrooms, a stone circle, soldiers, sheep, doors of dark, plates with runes, panes of memory. Three grey tiles more in `particle/mix_stuff.png` (17 -> 20 KB).
- **REPLACED:** the lance, orb, nova, wave, rain and spiral of every mix that slice 13 did not reach. Only a book with one magic (its Signature Spell) casts those now. SERVER setting `wizard.namedMixedSpells = false` brings them back for all. Mixed books players already have change too; how a spell hits follows its new form.
- **KEPT:** the 14, the six old forms, damage, cost, cooldown. Time Magic's own files are untouched.
- **Admin:** `/anime_multiverse grimoire mix <player> <magic> <magic>` now plays and names the spells of any two magics.
- **Looked at:** each of the 91 as the leading magic with two or three partners and as the second magic with an attack and an area, one picture each. Not all 5,460 pairs.
- **Cost, worst case:** same hard cap, 1,200 faces for one effect; measured with the costliest partner (Chain) the areas reach at most 1,176 and the attacks 987. One effect packet per cast, no entity, no new packet, same range and budget rules. Jar + 40 KB at most.
- **Test:** `MixPartsTest`: all 105 have a row, a look and three different names per pair. Self-test `magic.mixed_named` casts all three spells of each of the 105 at a foe on a real server (315 casts).
- **Not checked:** in a running game, shader packs, many players.

## Survey: existing spells whose effect does not fit their name (2026-12-26, from reading the code, nothing changed)
723 pages were read; 567 name their effect in the spell itself, the other 156 build it in a helper and are still to be read. The clear cases, for the owner to say yes or no to:
- **Same common puff as everybody (`WIKI_MAGIC_*`), nothing of their own:** Thorn Dart (Vine), Mud Ball, Mud Wave (Mud), Mucus Shot (Mucus), Splinter Shot, Heartwood Charge (Tree), Venom Thorn (Poison Plant).
- **The effect of another magic:** Steel Spikes (earth spikes), Blazing Steel Shot and Returning Lance (a thread, no steel and no lance), Crushing Weight (earth spikes), Gravity Well (a space rift), Time Reversal on the Living (a ring of water), Life Exchange (a thread), Initiative (the shards of Kotodama), Temple Shuffle (a space rift).
- Left out on purpose: Time Magic (its effects are not to be touched), and spells of characters, whose effect is another file of the same element.

## Slice 16: the quality of the follower magic for all magics (2026-12-26) - DRAFT, NOT IN THE MOD
Owner, in this chat: "Yes, start the upgrade" (asked: first three test spells, then Time and Sealing Magic, then the others in groups; films first, old looks behind a setting, no change of damage or cost). The wish came through the follower skills chat: every magic at the quality of the follower attacks, close to its own design; Time Magic may go above its present look, never below. This is the owner's yes for touching the Time Magic look, but only with a film old next to new first; the present files stay.
- **Drawn, waiting for the owner's look:** Burning Starfall (Star + Flame), Watching Garden (Briar + Eye), Heavy Front (Storm + Gravity). Sources and film tool in `tools/vfx_flow/` (outside the build), film `previews/slice16_three_flowing.mp4`, picture `slice16_three_flowing.jpg`.
- **Same as now:** range 4.6 and the hits at 8, 20 and 32 ticks. New: the picture lasts 58 ticks instead of 46 (the fade), no damage in it.
- **Worst case faces at once:** 1522 / 2373 / 1543 (now 222 / 850 / 519; the limit of `MagicMesh` is 2600, ours today 1200). Needs fewer pieces far away and a cap on how many are drawn whole at once, like the followers have (12).
- **Blocked until merged:** `MagicMesh` and the shader come with the release of `claude/lane-gacha-skills`.
- **Not checked:** a real game, daylight, shader packs. Only these three areas exist, not the attacks of these pairs and not the other mixes.

## Slice 17 (film only, not in the mod): Time Magic and Sealing Magic, same design, better quality
Owner said (typed): keep the numerals of the anime; the bottom looked "really finicky", "the orb buildup is cool"; "compare it from the like already existing version in game to the new version ... as similar to the original as possible. With just the upgraded quality"; also research how chain magic works in the anime (`CHAIN_STUDY.md`). The first draft (flames, rings and shock waves on the ground, spiral ribbon, seals in the air) was thrown out for that reason.
- **Kept from `TimeMagicLayer`** (its files are untouched): places, sizes, colours, speeds, length, the ribbon XII to XI in blue on white, the dial with minute marks, arrow hands with a crossbar, gold threads, thin gold line on the ground, small sparkles, nothing under the glass ball.
- **Better:** everything drawn four times as sharp; the ball is a real ball that builds up from the ground and shuts at the top; ribbons run out and off; the dial is written; solid hands with a fan of light behind them; every rain thread is its own line with glints; ball highlight.
- **Different on purpose:** the acceleration dial lies at the feet (today it cuts through the waist and the upper ribbon floats over the head).
- **Sealing, kept from `SEAL_CHAINS` / `SEAL_TRINITY`:** gold seal circle on the ground, rune band at the chest, chains round the body; three circles that meet and crystallise. **Better:** chains with real links that come out of the circle, wind tight round the body and pull taut to the ground (Revchi's binding), a solid padlock that snaps shut; a see-through crystal that breaks.
- Sources: English Black Clover wiki, https://blackclover.fandom.com/wiki/Chrono_Stasis , https://blackclover.fandom.com/wiki/Chrono_Anastasis and the chain pages in `CHAIN_STUDY.md`. The anime's own ribbon (white numerals big and small, mixed with C D L M, on pale blue) is painted too, `magic_numerals_anime.png` by `film/sigils2.py`, not used.
- Cost: at most 1867 faces (stasis), 1070 (clock), 265 (rewind), 355 (acceleration), 823 (seal chains), 620 (trinity) of 2600 allowed. Grigora can show 16 stasis balls at once: needs the reduced ball before it goes into the mod.
- Not done: in-game version (waits for `MagicMesh` and its shader on main, behind a client setting that restores today's look), daylight, shaders, the cast orbit of Sealing. Then all other magics in groups.
- Films: `previews/slice17_time.mp4`, `previews/slice17_seal.mp4` (left the effect in the game, right the new one, then a close-up at half speed), `.jpg` = still sheets.
- **PAUSED here on the owner's word (2026-12-26):** "once you give me the new reworked of sealing and time magic and like the other magics you did start, just go in and pause your stuff and we'll come back to other magics later." **Both looks approved (typed, 2026-12-26: "Use both looks").** Next when they are back: the in-game version of the three flowing spells, Time and Sealing (as soon as `MagicMesh` and its shader are on main; behind a client setting that restores today's look), then the other magics.

## Slice 18 (film only, not in the mod): owner's four corrections to slice 17
Typed 2026-12-26: "ceiling magic for the chains part should be 3D chains"; time acceleration: only the rotating ribbon "closer to the body or like on the arms themselves. That is it ... it rotates. As they get like a speed boost"; Chrono Anastasis: "I believe in the show it just stops swords or something"; Trinity Seal: "why is it a crystal? It's supposed to be like a box."
- **REPLACED (drafts only):** flat chain picture -> solid links bent from a square bar, every second one turned so they hook together (far away: the flat one); acceleration dial and two ribbons -> version A one ribbon round the chest, version B one round each arm, spin grows for 45 ticks, then stays steady; Anastasis gold threads -> 64 swords of light that fall, stop dead with the hands (tick 16 to 28) and fly back up into the clock as the hands run back; Trinity crystal -> clear box, each of the three seals shuts one pair of walls, one ring of writing round it, shut exactly at the hit (tick 24).
- **KEPT:** clock face, numerals, hands, ground line, the three circles, seal circle, rune band, lock; every damage number, time and range.
- **Research (English wiki):** https://blackclover.fandom.com/wiki/Chrono_Anastasis and the page of episode 93: Licht drops his Arrows of Judgment, the spell "stops and erases" them; it rewinds time in the area. The gold lines in the anime picture are those arrows. The mod's page already deletes enemy projectiles under the clock, mends blocks and heals allies, so no rule changes. https://blackclover.fandom.com/wiki/Trinity_Seal_Magic : three mages, rings of writing that close round the target and crystallise mana, no box. The clear cube is https://blackclover.fandom.com/wiki/Eternal_Prison (Secre), which the mod already has (`SEAL_CUBE`). The owner asked for the box on Trinity Seal, so it gets one, in gold, with the ring of writing of the anime.
- The swords in the film are part of the effect. In the game, real enemy projectiles are still removed at once by the server; letting them hang and fly back would be a later step.
- Cost: chains 2280 faces at most in the test pictures (cap 2600), clock 1330, trinity 560, acceleration 146. Films: `previews/slice18_time.mp4`, `previews/slice18_seal.mp4`.
- **Owner's pick (typed, 2026-12-26): "Ribbon on the arms"** = version B for Time Acceleration. In the game it has to follow the swinging arms of the player model, not stand still beside the body as in the film. Version A stays in the draft code only. Lane is paused again. `MagicMesh` is now on `claude/new-session-hn036o` (seen 2026-12-26), so the in-game version is no longer blocked: merge that branch first, then build it behind a client setting.

## Slice 19: Time Magic, Sealing Magic and three mixed spells as flowing magic, IN THE MOD (2026-12-26)
Owner (typed): "Put them in the mod". The looks are those of slices 16 to 18 with the four corrections.
- **NEW, on:** `vfx/client/flow/` (`FlowSpells`, `TimeFlow`, `SealFlow`, `BurningStarfall`, `WatchingGarden`, `HeavyFront`, `FlowParts` = the drawing, no Minecraft in it; `FlowDraw` puts it in the world; `TimeArms` = the ribbons on the arms), six pictures `particle/magic_{sigil_star,sigil_thorn,sigil_clock,numerals,sigil_seal,runes_seal}.png` (200 KB), CLIENT setting `visual.flowingMagic` (`config/anime_multiverse/grimoire-client.toml`, takes effect at once).
- **REPLACED on screen (off = back at once, the old code is untouched):** `TIME_STASIS`, `TIME_CLOCK`, `TIME_REWIND`, `TIME_ACCEL`, `SEAL_CHAINS`, `SEAL_TRINITY`, and the area of Star + Flame, Briar + Eye, Storm + Gravity.
- **KEPT:** damage, cost, range, hit times (8, 20, 32 ticks), packets. The mixed areas are shown for 60 ticks instead of 46 (they burn out, no damage in it). The same shapes in other colours (Merlin's violet, Rhya, the green briar prison, relics, weapons, Revchi) and Lucius's trail of 6-tick balls keep the old look. Lucius's and Merlin's Time Magic in the magic's own colour gets the new one.
- **Time Acceleration:** a player's ribbons use the arms of the model as posed in that frame; other bodies get a walk swing; first person shows it on the arm, also with an item in the hand. "Borrowed Second" now follows its caster (picture only).
- **Cost, worst case:** faces of the first of a kind / the 2nd and 3rd / every further one: stasis 1867 / 482 / 331, clock 1332 / 816 / 649, chains 2305 / 747 / 699, garden 2373 / 1621 / 1410, the rest below 1550; half the detail beyond 32 blocks, a quarter beyond 64; hard cap 2600. No new packet, no entity, nothing on the server, no allocation per frame.
- **Admin:** `/anime_multiverse vfx <time_stasis|time_clock|time_rewind|time_accel|seal_chains|seal_trinity> [power]` (the two seals now stand on the spot you look at); `/anime_multiverse grimoire mix <player> flame star`.
- **Tests:** `FlowSpellsTest`. Real game pictures: commit tokens `[clientshot] [shot-flow]` (`client/debug/FlowShots`).
- **Changed after looking at the real game (day and night):** the far half of a numeral ribbon showed through the near one; daylight drowned the clock hands (light behind them -> a darker fan); the splinters of the Trinity Seal were plain white against the sky -> gold glass; numerals on your own arm stood on their head; the Sealing Barrier hid its caster behind giant chains and a padlock bigger than they are -> `SealFlow.ward`: three chains turn wide round the caster, low rune band, eyes free (1769 faces). The ribbon of Chrono Stasis could be seen edge-on as one flat band -> it leans towards whoever looks, so it is an open ring from every side (owner's yes, 2026-12-26). Pictures: `previews/slice19_time.jpg`, `slice19_seal.jpg`, `slice19_mixed.jpg`.
- **Not done:** real enemy projectiles are still removed at once under the clock (no hang and fly back); the small cast orbit of Sealing; the attacks (not areas) of the three pairs; all other magics (paused on the owner's word).

## Slice 20: the effects of all magics, group 1 (Chain, Dark, Lightning, Mercury, Crystal), IN THE MOD (2026-12-26)

Owner: "get all magic vfx effect and stuff done first", and after the old / new sheets and the film (typed): "Put them in the mod".

- **NEW, on:** `ChainFlow`, `DarkFlow`, `LightningFlow`, `MercuryFlow`, `CrystalFlow` (three drawings each: attack, area, impact; `vfx/client/flow`, on `FlowTrio` and `FlowSolids`), `FlowTrios` (which shape, which colours, how large, what stays), hooked up in `FlowDraw`. Three ends for a chain: snake heads (Pitless Viper), iron ball (Heavy Chain), heavy point (Scorpio Chain); the kind travels in the seed of the effect, no new packet.
- **NEW, admin:** `/anime_multiverse grimoire show <player> <magic> <page>` casts any page of any magic at once, without grimoire, cost, cooldown or learning (it is the real spell: it hits). `/anime_multiverse vfx <chain_fx1 .. crystal_fx3> [power]` puts areas and impacts on the spot you look at.
- **REPLACED on screen (`visual.flowingMagic` off = back at once, the old code is untouched):** `CHAIN_FX1-3`, `DARKFX_CAST/ZONE/BURST`, `LIGHTNINGFX_CAST/ZONE/BURST`, `MERCURY_FX1-3`, `CRYSTAL_FX1-3`, in the colour of their grimoire, without a colour, or in the colours of Revchi (chain) and Mars (crystal). The flat flipbook over dark and lightning impacts is left out with the new look, and so is the separate spear body of the mercury spells (the new spear is the body; the Silver Blade keeps its sword).
- **KEPT:** every damage number, cost, range, cooldown and hit time. Gold, pink, white and green chains or bolts of weapons, relics and other characters. Gloom Cloak (an attack shape worn as a cloak).
- **Changed on the server (looks only):** a lingering field (`ElementBook.field`) whose area stands sends its picture once for the whole time in its true radius, not again at every pulse (it would be built up twice a second). Fewer packets than before. The warning of Crystal's falling strike is as wide as the strike.
- **Things that last:** a chain that holds somebody flies at once and then stays tight; Chain Armament and Crystal Armor stay on the body until they end.
- **Lightning is blue** as in the approved pictures. The Lightning grimoire's own colour is yellow, so its spells were yellow in the game before.
- **Cost, worst case, faces (first of a kind / the next ones / the rest):** chain attack 1382 / 1371 / 128, area 2253 / 2240 / 910, impact 1561 / 1545 / 519; dark 328 / 1160 / 574 at most; lightning 792 / 2081 / 890; mercury 705 / 1310 / 1366; crystal 176 / 1046 / 404. Hard cap 2600 per effect. "The next ones" are the 2nd to 5th attack and the 2nd and 3rd area or impact; 40 percent of the detail beyond 32 blocks, 20 percent beyond 64. No entity, no new packet, no allocation per frame in the drawing.
- **Size of the jar:** no picture added.
- **Tests:** `FlowSpellsTest` (all sizes, lengths and times the books send). Game pictures: commit tokens `[clientshot] [shot-trio]` (`client/debug/TrioShots`): from the side, beside the older looks, at night, and real pages from the caster's own eyes.
- Previews (tool, old next to new): `previews/slice20_{chain,chain_special,dark,lightning,mercury,crystal}.jpg`.
- First build with group 1: pre-release `v7.54.0-b2163` (commit `370afdc15`; build, server smoke test and game pictures green).
- Fixed after the first game pictures: a chain link never fills the caster's own eyes (`FlowSolids.link` shrinks near the camera); crystal splinters are clear with bright edges instead of white; **Crystal Armor** is armour now (collar, belt and greaves of crystal, face free, breaks at its end: `CrystalFlow.armour`) and no longer a star out of the belly; mercury's splash and drops are rounder; a thin lightning arc keeps at least nine bends. After the second pictures: lightning is thin and calm beside the caster's eyes and hardly glows when seen along its length (`FlowSolids.arc`), an attack bolt has at least 12 bends; mercury's crown has eight rounded lobes instead of eleven sharp teeth. The collar of Crystal Armor lies flat so it never crosses the face; the caster's own chain runs out of the picture instead of ending in the air. Worst case now: Chain 2253, Lightning 2081, Mercury 2126, Crystal 1262 faces; a fifth of the detail: at most 917. `TrioShots`: a fresh villager before every real page, earlier pictures of Thunder God's Boots.

## Slice 21 (DRAFT, not used by the game yet): the effects of all magics, group 2 (Memory, Soul, Soul Corpse, Song, Sound)

- NEW (drafts, wait for the owner's yes): `MemoryFlow`, `SoulFlow`, `SoulCorpseFlow`, `SongFlow`, `SoundFlow` (`vfx/client/flow`). Nothing calls them.
  Memory: film that unrolls, photographs that bleach white, everything comes a second time (echo, flashback). Soul: hollow-eyed souls of pale fire. Soul Corpse: five threads and a coffin nail, hands of bone under a turning puppeteer's cross, leaning graves. Song: five brass lines with solid notes, a clef. Sound: rings of pressed air, a wave form, ground that stands in waves.
- REPLACED: nothing yet. KEPT: colours, sizes, times, damage and costs; the themes of the old layers (film, reels and frames; soul vortex; threads, hands and graves; staff and notes; wave form and equaliser).
- Cost, worst case, faces (full / half detail / fifth): Memory 472 / 394 / 375, Soul 1935 / 872 / 855, Soul Corpse 1543 / 714 / 703, Song 2166 / 876 / 758, Sound 1529 / 699 / 648. Limit 2600 and 1000 in a crowd. No picture added.
- Previews, old next to new, from the preview tool: `previews/slice21_{memory,soul,soul_corpse,song,sound}.jpg`.
- To hook up: rows in `FlowTrios` (`of`, `ALL`, `COLORS`, `size`), the zones in `SolidSpells.stands`, the head of the five layers, `VfxCommand`, `FlowSpellsTest`, scenes in `TrioShots`.

## Slice 22 (DRAFT, not used by the game yet): the effects of all magics, group 3 (Transmutation, Modification, Mud, Nail, Shakudo)

- NEW (drafts, wait for the owner's yes): `TransmutationFlow` (one constructor argument: metal, flowers for Flowering, sand for Quagmire), `ModificationFlow`, `MudFlow`, `NailFlow`, `ShakudoFlow` (`vfx/client/flow`); `FlowSolids.swirl` (climbing lines of light). Nothing calls them.
  Transmutation: stone turns to brass and jade on the way, plates of ground flip over one by one. Modification: needles sew the target up, claws lift the ground in cut blocks, a block is twisted, cut and pulled apart on threads of light. Mud: a wet clod, a bubbling pit, a spout. Nail: forged nails that stay stuck, a rain of them with red-hot wire along the rim, a hammer that drives the great nail home in three blows. Shakudo: black-violet alloy inlaid with gold, a hall of slabs, broken ground mended with gold.
- REPLACED: nothing yet. KEPT: colours, sizes, times, damage and costs; the themes of the old layers.
- Cost, worst case, faces (full / half detail / fifth): Transmutation 1702 / 869 / 562, Modification 926 / 408 / 385, Mud 2294 / 934 / 811, Nail 1531 / 859 / 719, Shakudo 697 / 422 / 367. Limit 2600 and 1000 in a crowd. No picture added.
- Previews: `previews/slice22_{transmutation,modification,mud,nail,shakudo}.jpg`. To hook up: as slice 21; ROSE and SAND choose the look of Transmutation.

## Slice 23: groups 2 and 3 IN THE MOD (2026-12-26)

Owner, after the old / new sheets and films of slices 21 and 22 (typed): "Put all ten in".

- **NEW, on:** Memory, Soul, Soul Corpse, Song, Sound, Transmutation, Modification, Mud, Nail and Shakudo Magic as flowing magic: attack, area and impact (rows in `FlowTrios`, the ten layers ask `FlowDraw` first).
- **NEW, not in the films shown to the owner:** `NailFlow.armour` (Nail Mail: nails that hang round the body like scales) and `ShakudoFlow.armour` (Shakudo Plate Armor: plates with gold in them under a golden collar), because the
  approved impacts would have dropped a hammer or a slab on the caster. Preview `previews/slice23_armour.jpg`.
- **REPLACED on screen (`visual.flowingMagic` off = back at once, the old code is untouched):** `<MAGIC>_FX1`, `_FX2`, `_FX3` of the ten, in the colours of their grimoire (and Rades's grey, the gold of the Shakudo constructs), or without a colour.
- **KEPT:** damage, cost, range, cooldowns, hit times. The same shapes in other colours (Zepar's violet, howls and horns of relics and skills) keep the old look.
- **Changed on the server (looks only):** a lingering field of the ten sends its area once for its whole time in its true radius (`SolidSpells.stands`, `wide`). A binding spell that shows an area puts it on the one it binds, not on its caster
  (`ElementBook.bind`; Imprint of Ideals, Shakudo's shackle).
- **On the ground:** the impacts of Soul, Soul Corpse, Mud, Nail and Shakudo look for the floor (at most two blocks down) and stand on it. An impact worn on a body is drawn at body size. The small flash the first five wear at every cast is a small impact now.
- **Cost, worst case, faces (first of a kind / the next ones / the rest):** Memory 472 / 394 / 375, Soul 1935 / 872 / 855, Soul Corpse 1543 / 712 / 703, Song 2166 / 876 / 740, Sound 1529 / 699 / 580, Transmutation 1702 / 869 / 562,
  Modification 926 / 408 / 385, Mud 2417 / 878 / 811, Nail 1558 / 858 / 741, Shakudo 697 / 422 / 367. Hard cap 2600 per effect. Fewer packets than before, no entity, no picture added.
- **Admin:** `/anime_multiverse grimoire show <player> <magic> <page>`; `/anime_multiverse vfx <memory_fx2 .. shakudo_fx3> [power]`.
- **Tests:** `FlowSpellsTest` (it found a broken corner in Soul Corpse's first moment: a direction of length zero, fixed in `FlowParts.axes`). Game pictures: `[clientshot] [shot-trio]`.
- **Not checked:** movement, sound and feel, shader packs, several players at once.

## Slice 24: the effects of all magics, group 4 (Scale, Spike, Gravity, Slash, Spatial), IN THE MOD (2026-12-27)

Owner, after the old / new sheets and the film (typed), to "Should the five new looks of group 4 go into the mod?": "Yes, and keep working".

- **NEW, on:** `ScaleFlow`, `SpikeFlow`, `GravityFlow`, `SlashFlow`, `SpatialFlow` (rows in `FlowTrios`, the five layers ask `FlowDraw` first) and `FlowSolids.rock` (a torn piece of rock instead of a cube).
  Scale: a dragon's tail of overlapping scales, a hide that grows over the ground and bristles in waves, a coat of scales that is shed. Spike: spikes that burst out of spikes, a garden that stabs up, a crown. Gravity: a black ball that
  bends light and drags stones in, rings of weight that come down on the field, everything drawn to one point and then pressed flat. Slash: curved blades with a ridge and a white edge, whirling blades that cut the ground, a flurry of
  cuts that opens all at once. Spatial: gates with a night sky in them, a tear that runs from gate to gate, splinters of space.
- **NEW, not in the film shown to the owner:** `ScaleFlow.armour` (Scale Mail: four rows of overlapping scales on the body) and `SpikeFlow.armour` (Spike Armor: three closed bands of stone with spikes). Before, both spells showed the impact on
  their wearer. Preview `previews/slice24_armour.jpg`.
- **REPLACED on screen (`visual.flowingMagic` off = back at once, the old code is untouched):** `<MAGIC>_FX1`, `_FX2`, `_FX3` of the five, in the colours of their grimoire or without a colour.
- **KEPT:** damage, cost, range, cooldowns, hit times. The same shapes in other colours (the slashes of Zarick, Zuta, the Examiner and Sinbad, the teal and black gates of the Golden Dawn) keep the old look, and so do the older named shapes
  (`SLASH_WAVE`, `SPATIAL_RIFT`, `GRAVITY_WELL`, `GRAVITY_LANES`, `GRAVITY_IMPACT`, ...).
- **Changed on the server (looks only):** a nova, and the hit of a bolt, that show an AREA of a flowing magic (Razor Flurry, Weightless Burst, Archangel Shootdown) now send its true radius; before, a third of it.
- **On the ground:** the impacts of Spike and Gravity look for the floor (at most two blocks down). An area opened at chest height by a bolt stands on the ground under it.
- **Cost, worst case, faces (first of a kind / the next ones / the rest):** Scale 1943 / 878 / 295, Spike 2173 / 1215 / 961, Gravity 1369 / 743 / 538, Slash 835 / 418 / 385, Spatial 1553 / 839 / 601. Hard cap 2600 per effect. No packet, entity or
  picture added.
- **Admin:** `/anime_multiverse grimoire show <player> <magic> <page>`; `/anime_multiverse vfx <scale_fx2 .. spatial_fx3> [power]`.
- **Tests:** `FlowSpellsTest`. Game pictures: `[clientshot] [shot-trio]`, with `[trio:scale|spike]` only the takes that have one of the words.
- **Not checked:** movement, sound and feel, shader packs, several players at once.

## Slice 23b: groups 2 and 3 seen in the game, repairs

- FIXED: Nail and Shakudo sent their ATTACK at every cast in place of a magic circle, standing still from the caster's feet to the eyes: with solid nails and lances the caster looked into one. `ElementBook.castCircle` now sends it worn (Scale, Spike
  and Hair too: their older looks now move with the caster), and the client opens a small ring of nails / slabs round the feet (`FlowTrios.ringed`).
- FIXED: any face of a flowing magic closer than 1.7 blocks to the eye fades, gone at 0.7 (`FlowTrios.near`): the puppeteer's cross, the film and the lances no longer fill the caster's view. Others see them as before.
- NEW: Soul Bind shows the ring of souls on its target for the 60 ticks it drains it (`SOUL_FX2`, one more packet a cast); before, there was only a short flight of souls at each of its three pulses. The spell takes enemies only, so the pictures use a husk.
- NOT done: `SONG_RING` and `SONG_NOTES` (Harmony) and other older named shapes keep the old flat look; they come with the older named shapes. A volley of nails plays the hammer at every nail that hits, as the old look did.
- Cost: the distance test only, no allocation; the ring uses a fifth of the detail. Damage, costs, times unchanged.

## Slice 24b: group 4 seen in the game, repairs (2026-12-27)

- FIXED: magic circles on the ground were torn into strips where they lie on the grass (z-fighting; seen under the caster of Dimensional Armour and Death Scythe). `VfxVertexBuffer.flush` now draws every see-through effect with vanilla's own decal
  offset (`polygonOffset(-1, -10)`), so all flat circles of the mod profit. Firm bodies are drawn as before.
- FIXED: Unopening Red Room was not red: its cube had the violet of the book. It is sent in red now (`WikiSpells.redRoom`); the other senders of `SPACE_CUBE` keep their colours. The first game picture showed that the colour alone was
  not enough: `ArcaneSpellLayer2.cube` now gives the red one full walls of red glass and red beams (18 faces more).
- FIXED: the splash of Mud lay in the ground at its end and was torn the same way (`FlowWet.crown` lifts it a little; Blood uses it too).
- OPEN, needs the owner: the Red Room shows two sets of gates (the four golden gates it always had, and the gates of the new area). Spike Lance and Scale Dragon Tail are so large that they cover part of the caster's own view.
- Cost: no packet, no face more.

## Slice 25: the effects of all magics, group 5 (Ash, Barrier, Beast, Blood, Bone), DRAFTS, NOT SWITCHED ON (2026-12-27)

- **NEW, drawn, no caller yet:** `AshFlow`, `BarrierFlow`, `BeastFlow`, `BloodFlow`, `BoneFlow`; old next to new: `previews/slice25_*.jpg`.
  Ash: a coal that drags billows of ash and smothers its target, a burnt field with embers in its cracks and charred trees, branches that close like a trap. Barrier: frames that line up like a barrel for a ram of light, a dome of thick
  hexagonal panes that flies together, panes that snap shut round the body and burst. Beast: a head with jaws, fangs and a mane of beast-fire, fangs out of the ground with three beasts running their rounds, a paw that tears and a roar.
  Blood: a jet with a hardened point that turns into thorns, the Blood Cage (a red cell on ropes over a pool), a cell that bursts into hooked whips. Bone: three arms of bone twisted into one lance, a cage of ribs, arms with claws to all sides.
- **Shared:** the wet body of Mud moved from `MudFlow` to `FlowWet`, Blood uses it too; Mud looks the same.
- **Cost, faces (first / next / rest):** Ash 2148 / 827 / 527, Barrier 936 / 724 / 306, Beast 2023 / 1295 / 977, Blood 2220 / 1000 / 898, Bone 2297 / 947 / 497. Hard cap 2600.
- **After the yes:** rows 20 to 24 in `FlowTrios`, the five layers, own colours only (Vanica, Zenon, Vetto and the relics decide by colour), worn uses (Ash circle, Barrier Armour, Rhino Shield), the ground under Ash and Bone, `TrioShots`.

## Slice 26: the effects of all magics, group 6 (Air, Black Oil, Body, Briar, Bronze), DRAFTS, NOT SWITCHED ON (2026-12-27)

- **NEW, drawn, no caller yet:** `AirFlow`, `BlackOilFlow`, `BodyFlow`, `BriarFlow`, `BronzeFlow`; old next to new: `previews/slice26_*.jpg`.
  Air: a pressed bullet with bow waves, a clear dome with scarves of wind, a ball that bursts into curls. Black Oil: a magenta drop bound in tar, a pool with a rim of tar and floating candle flames, pillars of tar. Body: a fist on an arm of
  muscle, a beating cable of muscle with heat and steam, fists to all sides. Briar: a braided thorn whip with a blue rose that winds round the target, a hedge of looping briars, the Corpse-Hunting Briar Tree. Bronze: the spiked cannonball,
  shields out of molten seams with three running lizards, the shooting star with wings of bronze feathers.
- **Cost, faces (first / next / rest):** Air 1776 / 546 / 470, Black Oil 2124 / 814 / 765, Body 2220 / 788 / 759, Briar 2203 / 528 / 522, Bronze 1688 / 683 / 628. Hard cap 2600. No entities, no packets, no new files in the jar but the classes.
- **After the yes:** rows in `FlowTrios`, the five layers, own colours only, worn uses (`AirBook.castCircle`, the air armour, `BlackOilArts`, `BronzeArts`), the ground under Black Oil, Body and Briar, `TrioShots`.
- **Repair (in the mod):** the puddle that is left of Mud's splash still flickered in the game: the splash's two skins came to lie at the same height. They keep a small gap now (`FlowWet.crown`). The Red Room was seen in the game: walls of red glass, clearly red.

## Slice 27: the effects of all magics, group 7 (Bubble, Butoh, Cherry Blossom, Compass, Copper), DRAFTS, NOT SWITCHED ON (2026-12-27)

- **NEW, drawn, no caller yet:** `BubbleFlow`, `ButohFlow`, `CherryFlow`, `CompassFlow`, `CopperFlow`; old next to new: `previews/slice27_*.jpg`.
  Bubble: a soap bubble that swallows the target and pops, a dome of soap skin in foam, a pop into many bubbles. Butoh: water crescents with silk sleeves, a dancing whirlpool with curling waves, a turning splash. Cherry Blossom: a flight of
  real petals, a grove that grows, one blossom that opens and lets its petals go. Compass: a needle out of a small compass and a rose in the target's back, a great dial with a sweeping needle, eight needles that fire at once. Copper: a slug
  that unrolls a wire and winds it round the target, a field of plates and coiled rods with arcs, a springing coil that discharges.
- **FOUND:** Compass Magic never had effects: `CompassLayer` is a placeholder that draws one dot of glow. The same placeholder stands in for Dice, Imitation (Copy), Light, Painting and World Tree (all cast by spells) and Kotodama (its three shapes are not cast by anything). They are the next group.
- **CHANGED DRAFT:** Bronze's burst has shorter spikes and longer wing feathers (`previews/slice26_bronze.jpg`).
- **Cost, faces (first / next / rest), dearest move:** Bubble 2263 / 910 / 753, Butoh 2104 / 1038 / 956, Cherry Blossom 2202 / 708 / 496, Compass 2284 / 632 / 561, Copper 1548 / 865 / 697. Hard cap 2600. No entities, no packets, no new files in the jar but the classes.
- **After the yes:** rows in `FlowTrios`, the layers, own colours only, worn and following uses (`BubbleArts`, `ButohArts`, `ButohDash`, `CherryBlossomArts`, `CopperArts`), `TrioShots`.

## Slice 28: the effects of all magics, group 8 (Light, Dice, Copy, Painting, World Tree), DRAFTS, NOT SWITCHED ON (2026-12-27)

- **FOUND:** `LightLayer`, `DiceFxLayer`, `ImitationLayer`, `PaintingLayer` and `WorldTreeLayer` are the same placeholder as `CompassLayer`: one dot of glow. `KotodamaFxLayer` too, but no spell casts its shapes.
- **NEW, drawn, no caller yet:** `LightFlow` (moon, red and gold), `DiceFlow`, `ImitationFlow`, `PaintingFlow`, `WorldTreeFlow`; old next to new: `previews/slice28_*.jpg`.
  Light: crescents that fly, a moon over a wide shaft of light, a full moon that breaks into crescents. Dice: two dice that clap together on the target, a craps table with rolling dice, a great die that bursts into a handful. Copy: a lance and
  two pale doubles that throw it again, a ring of pages that write themselves with walking doubles, six doubles that step out of one. Painting: three braided strokes from a great brush, a palette with riding brushes, a splash of every colour.
  World Tree: braided roots that drink the target's mana, trunks that close to a roof of leaves, roots that rear up and burst into leaf.
- **Cost, faces (first / next / rest), dearest move:** Light 1718 / 725 / 523, Dice 2195 / 647 / 369, Copy 831 / 344 / 260, Painting 2160 / 870 / 690, World Tree 2257 / 850 / 608. Hard cap 2600. No entities, no packets, no new files in the jar but the classes.
- **After the yes, at the hook-up:** the five layers; Light only gets moon white and moon red from `CharacterArtsGold`, and `LIGHT_FX2` of Lunatic Crisis is a ray from eye to end, not a place; `WORLD_TREE_FX1` of Great Tree Mistilteinn is sent as a
  place (power 6.3, 130 ticks) and must be drawn as one; `RhyaBoss` sends Copy in the colour of the copied magic; `DICE_FX1` and `DICE_FX3` are also sent at the caster's feet; Painting, Dice and Copy fields repeat, check that they do not stack.

## Slice 29: seven new magics' effects IN THE MOD: Blood, Air, Black Oil, Briar, Bubble, Copper, Painting (2026-12-27)

- **Owner's yes (typed):** "You can go on and input them to the mod"; Air, Briar, Painting, Copper, Bubble "amazing / perfect", Black Oil "good". **Held back by the owner:** Butoh, Light, Copy, Cherry Blossom, World Tree, Dice, Compass, Beast, Body, Bronze, and then
  Ash, Barrier and Bone ("not every single magic functions the same"): their drafts stay unused and are drawn again after how the magic works in the anime.
- **NEW:** `FlowTrios` 20 to 26; the attack, area and impact of these seven play the new 3D look. Painting had only a dot of glow before.
- **REPLACED:** nothing removed; `visual.flowingMagic = false` (CLIENT) brings the older looks back. Areas are drawn at their true radius. A sender with a colour of its own (Charlotte's blue briars, a boss) keeps the older look.
- **FIXED:** `ElementBook` asks which shape a magic really draws before it decides whether an area stands: Blood's (and Shakudo's, Scale's, Spike's, Nail's) fields were sent again at every pulse with a third of their radius; now once, for the whole time, at the radius that
  hurts. Fewer packets. Herd of Red Beasts keeps its older look: a bolt that stands still for five seconds is no bolt.
- **Side effect:** with `visual.solidSpells` off, Briar's pages play their older pieces, and those are drawn with the new look unless `visual.flowingMagic` is off too.
- **Cost, faces (first / next / rest), dearest move:** Blood 2220 / 1000 / 898, Air 1776 / 546 / 470, Black Oil 2124 / 814 / 765, Briar 2203 / 528 / 522, Bubble 2263 / 910 / 753, Copper 1548 / 865 / 697, Painting 2160 / 870 / 690. Hard cap 2600. No entity, no new packet, no new file in the jar but classes.
- **Admin:** `/multiverse vfx` takes the areas and impacts of the seven; `anime_multiverse grimoire show <player> <magic> <page>` casts a page. Damage, costs, times unchanged. No advancements: no new content.

### How the held-back magics work (English Black Clover wiki, for the redraw)

- **Ash** (Zora): traps. A magic circle set beforehand in the air, on a thing or on oneself swallows a spell and sends it back doubled, then is gone; streams of ash join allies and show them the traps; streams from the hands drain mana; balls of packed ash dull the senses.
- **Barrier** (Jester): honeycomb walls of small hexagons, resized, reshaped, moved; formed into swords, arrows and cannons that fire beams; bandages; old barriers drawn back into the body.
- **Bone** (Zenon): the user's own bones. They sprout from the body, join, branch and stretch far; bone splinters shot out of a hole in the palm; a bone sword coated in space; armour and weapons out of his own bones (owner).
- **Bronze** (Sekke): a see-through ball with peaks round himself, and a larger one with a cannon in front and balls at its sides; a dark bronze lizard that crawls out of the grimoire; a winged bronze bike on two balls. Owner: shields and constructs.
- **Painting** stays as it is (owner: paint that comes up out of the ground is cool); wanted: better looking summons and weapons, and more damage (table first).

## Slices 30-32: thirteen magics drawn again from how they work in the anime (NOT in the mod, waiting for the owner's yes)

The owner said no to the first drafts of these thirteen: they did not match the anime. Redrawn from stills and spell pages:

| Magic | What it does now | Faces near (attack / area / impact) |
|---|---|---|
| Light | Licht's: sword of judgment, arrows of judgment raining, starburst of the lamp | 367 / 1901 / 668 |
| Dice | dice are thrown and hop; the numbers that come up are what counts | 938 / 2207 / 2077 |
| Compass | a needle that bends its way to the target; a dial that catches spells and sends them back | 823 / 1599 / 797 |
| Cherry Blossom | petals only: streams, a blizzard, a clone of petals | 1940 / 2130 / 2268 |
| World Tree | roots and a great tree built of log and leaf cubes | 903 / 1779 / 1197 |
| Bone | Zenon: bones come out of the body, hold, stab and slide back in | 2126 / 2206 / 1714 |
| Barrier | Jester: violet honeycomb, as cannon, dome and shell | 1074 / 1392 / 1022 |
| Ash | Zora: a trap that swallows a spell and throws it back bigger | 738 / 1901 / 1357 |
| Beast | he becomes the beast; giant crescent slashes | 1193 / 2227 / 2281 |
| Bronze | Sekke: bronze shields, a cannon, a dome | 1328 / 1832 / 1442 |
| Dance (Butoh) | bands like a soap film, bubbles, the Sea God's shaft of light; no water blades, no pink silk | 1342 / 1712 / 1718 |
| Body | Dante: flesh in round lumps that grows back; a hole in the palm that fires | 1582 / 688 / 2254 |
| Copy | two books, the writing runs from one into the other; a plain bolt | 205 / 522 / 316 |

Pictures: `previews/slice30_*` to `slice32_*`. Code drafts: `drafts/*.java.txt` (package `vfx.client.flow`; they replace the unused drafts of the same names there; the moonlight LightFlow stays, renamed, for Karna's moon spells). Seen only in the workbench in daylight, not in the game.
In the pages the OLD rows of Light, Dice, Compass, World Tree and Copy show the shared FX shapes, which were only a dot of glow; Light, Dice, Compass and World Tree books have older shapes of their own as well.
Before hooking up: Light only by the Light book's colour (LIGHT_BLADE / LIGHT_FLARE are shared), Barrier only 6AD0FF, Bone not B48CFF (Dainsleif), Ash sends r / 1.5.

## Owner's wishes per magic (typed, 2026-12-27). Not built yet unless it says so

General: look at how each magic's own spells work and upgrade the effects of those; mostly just the effects. A few magics may have several kinds (Spatial above all; Lightning, Dark). A magic may hand out a real item to cast with, as Painting gives easel and brush (Dice: dice; Game), and that item must not face the wrong way or look odd. Magics that show nothing but plain glowing/star particles are broken and have to be fixed.

| Magic | The owner's words, shortened |
|---|---|
| Chain, Dark, Mercury, Crystal | looks stay ("amazing", "really good"); Dark should also have other looks (Nacht's shadow kind) |
| Lightning | several styles: the Heart Kingdom user; Luck with worn lightning pieces that give buffs, plus blasts |
| Air, Briar, Black Oil, Spike, Gravity, Nail, Mud | good; Mud only some attacks to make sense |
| Scale | looks good, "doesn't function like that" |
| Slash | the slashes are better than before; the player must have real scythes on the arms, like Jack |
| Spatial | several kinds: portals (Finral) and carving space out (Langris) |
| Transmutation | Grey: first only changes the own body / looks, later learns to transmute what is touched or pointed at |
| Modification | changes the own body: a boost in one thing and a nerf in another; perhaps better as an item ("modification magic upgrade"); must not summon things in front |
| Memory | likes the pictures; would only show memories; probably not kept |
| Song | singing (perhaps with voice chat, or every ability plays a real song), healing; Song and Dance (Butoh) buff each other within some blocks |
| Sound | likes it; should work like Musa's magic in Winx Club: music that moves, hits and lifts as waves and notes |
| Soul Corpse | Rades: raising the undead; effects liked |
| Soul | Lucius: changes the magic in a person; has to look and work like his |
| Body | debuffing the body; the new drawing (flesh that grows back) does not show that, so Body is drawn once more |
| Bronze | summons real bronze things |
| Light | must look like Light Magic, not moonlight (new drawing in slice 30) |
| Dice | summon dice and throw them, with a real item |
| Shakudo | the owner does not know what it is: a dark copper-gold alloy from Japan |

Found while checking: the FX shapes of Light, Dice, Compass, Copy, World Tree and Kotodama were never drawn: their layers are stubs that show one dot of glow. The new drawings of slices 30 to 32 replace five of them; Kotodama is still open.

## Slice 33: Tongue, Hair and Skin removed; Reinforcement as four crafted spells

Owner: "do fully remove them", "reinforcement is a spell, or a set of ... 3, 4 spells that the player can craft. Starting from iron all the way up to like Hihikone".

- **REMOVED:** Tongue, Hair and Skin Magic: books, spells, ultimates, signature forms, effects, props, icons, covers, page pictures, sigils, texts, quests, advancements. The three names stay in the enum (their numbers are saved in item models and packets) and the three book ids stay as empty husks.
- **REPLACED:** the Reinforcement grimoire by four crafted spells (`book/CraftedSpells`): Iron, Magisteel, Adamantite, Hihi'irokane. A page is crafted (four ingots in the corners, four Tensura magic crystals on the sides, paper in the middle), using it writes the spell into the player's grimoire. The spells are the last four pages of every book, hidden until written, and stay with the player through death and a change of magic.

| Spell | Buff | Lasts | Waits | Crystal |
|---|---|---|---|---|
| Iron | Speed II, Jump Boost II | 8 s | 10 s | low |
| Magisteel | Strength II | 10 s | 18 s | medium |
| Adamantite | Resistance I, Absorption I, thorns | 11 s | 20 s | high |
| Hihi'irokane | Strength II, Resistance II, Speed I | 14 s | 60 s | high |

The numbers are those of four pages of the old book. They can be worn together, as the old pages could.
- **Old worlds:** at login a removed book is exchanged (Hair to Thread, Skin and Tongue to Body, Reinforcement to Beast) with its cover, leaves, opened pages and mastery, plus one Sigil of Affinity; a former Reinforcement owner gets all four spells. Fused books that name a removed magic name the new one.
- **Illusion:** in no roll, tower choice or quest any more; its book, spells and existing owners stay.
- **Changed by it:** the Mana Zone asked for progress in the Reinforcement book; it asks for three of the four crafted spells now. "Every magic" goals count 100. Elsdocia counts 101.
- **KEPT:** character hair, the "Tongue" shape of a mixed spell part, aura and prop numbers.
- **Admin:** `/anime_multiverse grimoire crafted <player> give|take <iron|magisteel|adamantite|hihiirokane|all>`. **Self-test:** `magic.crafted_spells`. **Advancements:** `magic/crafted_iron`, `magic/crafted_hihiirokane`.
- **Cost:** no tick work; one number per player, sent only when it changes; a cast is one buff cast with one effect packet.
- **Not done:** the effect of the four spells is the old aura, not drawn new; not seen in the game.

## Slice 34: arm scythes of Slash Magic and Body Magic redrawn (previews only, waiting for the owner's yes)

- **Slash**: `previews/slice34_slash_arms.jpg` / `.mp4`. A scythe of mana on each forearm that follows the posed arm (the way the Time Acceleration ribbon does), in first person too. The whole change is ready as
  `drafts/slash_arms.patch` (`git apply`): `SlashArms`, `TimeArms` (now for both), `FlowDraw`, `FlowSpells`, `SlashCompassMercuryLayer`, the shimmer of SLASH in `armour_policy.json` = the scythes for three
  seconds after every Slash spell, and `scythe_*` pictures in `FlowShots`. Only the green of the Slash book on a followed body; bosses and relics that borrow the shape keep the old look. Cost: 410 faces for one
  player, less far away; one small packet a cast, in place of the shimmer sent today. Local tests (66) pass with it; it has not been compiled against Minecraft.
- **Body**: `previews/slice34_body.jpg`, `drafts/BodyFlow.java.txt` (replaces the lumps). At most 783 / 1,195 / 1,134 faces.
- `tools/vfx_preview/stubs/.../flow/FlowDraw.java`: the old-look film tool did not compile any more without it.

### Found by the server and client runs of slice 33, fixed

- A book item of a removed magic (in a chest, an item frame, another player's hands) crashed the client: `GrimoireItem.look` read the raw tag. It reads the successor now; `magic.crafted_spells` builds the book of every
  magic and checks that every picture it asks for is loaded.
- The exchange at login used a priced `learnSkill`: a player with few magicules lost the old book and got none. It is free now, the old book goes last, and a unique-skill rule that refuses the first magic gives the next free one.
- `magic.mana_method.access` and `MagicKeysTest` still described the book before the crafted spells.

## Slice 35: Luck's Thunder God's Gloves and Boots (preview only, waiting for the owner's yes)

- `previews/slice35_luck_gear.jpg`, `drafts/ThunderGear.java.txt`: plates of hard lightning with claws on both hands, plates with toe claws and bolt spikes on both feet, small arcs over them. Meant for the pages
  `thunder_gods_gloves` (gloves) and `thunder_boots` (boots), which already give the buffs; numbers untouched. At most 750 faces for all four. Hands go through `TimeArms`, as in `drafts/slash_arms.patch`; the legs need the same for the leg parts.

## Slice 36: anime pictures first (owner, 2026-12-27)

Owner rule for this lane: every armour, ornament, blade or other worn / held piece of a magic is modelled in **Blender** and only AFTER looking at real pictures from the anime. The pictures are study only and are never committed.
How to get them: the wiki pages show a bot check, but the wiki's own open interface answers: `https://blackclover.fandom.com/api.php?action=query&titles=<page>&generator=images&prop=imageinfo&iiprop=url&format=json`.

What the pictures show (the first tries did not match):
- **Slash Magic** (`Slash Magic.png`, `Death Scythe.png`): ONE broad fin per forearm, thin as glass, pale grey green with opal flecks and a fine dark outline. Its foot runs along the outside of the forearm from the elbow to the wrist, the long bulging cutting edge is on the HAND side, the hollow back on the elbow side, the tip swings back over the elbow. The arm itself glows bright green with torn, flame-like ends. No bracers.
- **Thunder God's Gloves** (`Thunder God's Gloves.png`): white, segmented plate gauntlets with long claws, pale cyan seams, thin lightning around them, up to the elbow.
- **Thunder God's Boots** (`Thunder God's Boots 2.png`, `Luck thunder god's boots.png`): white greave up to the knee with tall points flaring at the top, a zigzag seam down the front, a ring of points at the ankle and a long pointed toe.

Crafted spells seen in the game (`docs/previews/ingame/system_grim_10_crafted_*`): four pages, four items, the cast; the server test exchanges an old Reinforcement book. Tests: 3 stale tests now know the four removed magics.

Built after those pictures (WAITING for the owner's yes, not in the mod):
- Models made in **Blender 5.3** by `tools/blender/magic_wear.py` (modelled, lit and baked there): forearm fin 389 faces, glove 406, boot 246. Exported to `drafts/magic_wear/*.txt`, drawn by `drafts/MagicWear.java.txt` (same frame as the arm pieces of `drafts/slash_arms.patch`).
- Worst case: two fins 782 faces, two gloves + two boots with lightning 1,696. No entities, no packets of their own, nothing made per frame.
- REPLACES the two first drafts: `drafts/ThunderGear.java.txt` and the `SlashArms` class inside `drafts/slash_arms.patch` (its hook-up is still the one to use, with `MagicWear.fin`).
- Previews: `previews/slice36_slash_fin.jpg`, `slice36_thunder_gear.jpg`, `slice36_worn.mp4` (own renderer, not the game).
- Not done: legs need the same hook as the arms; first person view; a test in the game.

## Slice 37: second version of the worn pieces (owner, 2026-12-27: "Change something first"; all three pieces; direction, size, shape, colour and glow)

- **Direction**: the back of the hand and the blade look FORWARD now (74 / 78 degrees from the outside to the front), as in the anime; with the arm raised the fin stands up from the forearm. Before they stuck out sideways like wings.
- **Fin**: foot 0.74 instead of 0.62 and fuller, cream with soft small flecks in the middle, thin white cutting line on the hand side instead of a thick band.
- **Gloves**: bigger forearm and hand, thicker white claws, angular blue patches, two thick bolts and four thin ones. **Boots**: two shin plates, taller points, longer and slimmer toe, few thin bolts so that the boot stays visible.
- Faces: fin 774, glove 447, boot 323. Worst case seen in the preview tool: two fins 1,552; two gloves and two boots together with lightning under 2,160.
- Previews `previews/slice37_*`. Still drafts, WAITING for the owner's yes. In the mod the fin needs a lighter version for far players (the third and later one must stay under 1,000 faces).

## Slice 38: third version of the worn pieces (owner, 2026-12-27: "Still needs changes"; "They're just too big ... I liked the original one you had, like two or so videos back ... the gauntlets look ginormous ... they just need to be like smaller")

- **Blades**: back to the GREEN scythe of slice 34 (the pale fin of slices 36 and 37 is out; its model stays in the tool as `fin`). Modelled in Blender now (`blade`), about 40 percent shorter, on the outside of the forearm, turned round: the sharp white side and the tip look FORWARD (slice 34 had them backward), without the torn lines along the edge.
- **Gloves and boots**: hugging the arm and leg (half width .134 to .152 on an arm of .125) and made of light, not of plates: no baked metal shading, white hot currents run through electric blue, uneven bolts as the rim, lines of lightning into every claw that are drawn anew all the time.
- Faces, worst case seen in the preview tool: two blades 344; two gloves and two boots with lightning under 1,500 (slice 37: 1,552 and 2,160). No entities, no packets of their own.
- Previews `previews/slice38_*`. Drafts, WAITING for the owner's yes. Not checked: first person, a real game.
- Slice 35/36 build `b0d76c0a5` is released: v7.54.0-b2201, build and server smoke test green, jar 429,989,631 bytes.

## Slice 39: the worn pieces are IN THE MOD (owner, 2026-12-27: "Put them in the mod")

- **REPLACED**: Forearm Blades and Edge Guard (Slash): the two flat lights beside the body became the green blades on the arms; the short shimmer after every other Slash spell is the same blades for three seconds (`armour_policy.json`), Jack's own flourish too. Thunder God's Gloves: the ring of lightning round the body for 20 s became the gloves on the hands.
- **NEW**: Thunder God's Boots are worn for the 5 s in which the stored charge waits. Shapes `THUNDER_GLOVES`, `THUNDER_BOOTS`, appended last.
- **KEPT**: all damage, cost, wait and buffs. The old looks come back with the client setting `visual.flowingMagic = false`. The shape `SLASH_BLADES` of relics, bosses and other skills in other colours keeps its look.
- **How**: `MagicWear` reads the Blender models once (`assets/anime_multiverse/magic_wear/*.txt`, 93 KB together); `TimeArms` gives the frames of arms AND legs from the posed player model, other bodies get the swing of their walk; over a chestplate or boots the pieces are 42 percent wider so that the armour does not hide them; casting again does not make a piece grow a second time; in first person the pieces are drawn with the hand (light halos are left out there).
- **Cost** (`FlowSpellsTest`): blades 344 faces, gloves under 900, boots under 700 for the nearest wearer; for the fourth wearer on 344, 530, 430. One packet per cast to players nearby, no entities, no work per tick on the server, no allocation per frame.
- **Admin**: `/anime_multiverse vfx slash_blades | thunder_gloves | thunder_boots` puts them on without a spell.
- Models made in Blender: all three (`tools/blender/magic_wear.py`).

## Slice 40: Sealing Magic closes things in, in the colour each player picks (owner's yes 2026-12-27: "Yes, players pick colour")
Pictures: `previews/slice40_sealing_colours.jpg`, `slice40_sealing_steps.jpg`, film `slice40_sealing.mp4`.
- REPLACED (visual.flowingMagic off = the older look): Trinity Seal = three overlapping boxes, locked into a star, crushed to a point at the blow (SEAL_STAR); Sealing Barrier = an orb like the time bubble with three chains and locks round it, thin from inside (SEAL_WARD); Seal = an orb with three bands of script (SEAL_ORB); Grand Seal and Forbidden Seal Art = one clear box (SEAL_BOX). The four shapes stand after THUNDER_BOOTS. Drawn by `flow/SealBoxes`.
- NEW: `/sealcolor` for every player: gold (as before), blue, blue_gold, blue_silver; without a word it lists the four to click, and the first seal a player casts tells them once. Kept by the server with the player, through death (`seal/SealColor`, `seal/SealTint`); everybody sees the colour of the one who casts. It colours the whole Sealing book: the four above, Sealing Chains, the circle of the cast, the pages of the fifteen. Books merged with Sealing wear it on the spells above.
- KEPT: Sealing Chains keeps its chains; Secre's own spells keep their blue, Sigil Combo its rolled colours; relics, bosses, whips and kits that send SEAL_CHAINS / SEAL_TRINITY in other colours keep their look; every number (damage, time, reach) is untouched.
- Cost: as many effects sent as before (one per target, or one for the barrier), nothing per tick. Most faces: star 521, barrier 2280, orb 1314, box 304; a third or fifth of it from the second on in a frame, far away less.
- Admin: `/anime_multiverse vfx seal_star | seal_ward | seal_orb | seal_box` (in your own colour), `/anime_multiverse grimoire sealcolor <player> <color>`, `/anime_multiverse grimoire show <player> sealing <page>`.
- Tests: FlowSpellsTest (limits, four colours), KiBlastMathTest (order), self-test `magic.seal_colors`; scenes in `[shot-flow]`: crush, orb, box, ward, ward_out, ward_front, blue_*, bluegold_*, silver_*.

## Slice 41: no cloth shows through the gloves and boots (fix)
Seen in the game pictures of slice 39: the cuff of a sleeve came through the glove at the wrist, the sole of the shoe through the boot when a leg swings back (the boot had no sole under the heel).
- FIXED: `MagicWear.fit` wears the glove 13% and the boot shaft 16% wider up to its narrow part (claws and toe keep their size), the sole lies under the shoe; the boot has a sole face (`tools/blender/magic_wear.py`, `thunder_boot.txt`). Cost: 1 face more per boot, worked out once when the model is read.
- FIXED (owner: "the claws aren't facing inwards like they should be in first person"): in your own view the gloves are turned half round (`TimeArms.hand`), palms and claws towards each other, thumbs up; before / after `previews/slice41_claws_first_person.jpg`. Seen by others: unchanged.
- KEPT: size of claws, toes and flares, colours, timing. Test: `FlowSpellsTest.noClothShowsThroughGlovesAndBoots`.

## Slice 42: slices 40 and 41 seen in the game; the build of them fixed
- SEEN in the real client: claws curl inwards (empty hands and sword); every seal, old next to new; all four colours (`previews/slice42_game_*.jpg`). The two blue-and-gold scenes were empty the first time: the picture run cut "old_" out of "bluegold_" (`FlowShots`), the game itself was right.
- FIXED: the jar build of 25d0552bf failed on `SkillAnime2VfxAssetTest` (the Sealing book had its own copy of the shared circle and burst). Now `GrimoireBook.colorFor(player)` gives the colour and the shared code sends them. No change in looks, cost or numbers.
- Local check: about 72 test classes need the game and only run in CI; before a push, look through them for texts of the changed files as well.

## Slice 43: five more magics drawn: Sand, Mist, Magma, Explosion, Storm (shown 2026-12-27, owner: "Put all five in", see slice 44)
Pictures `previews/slice43_*.jpg` (old next to new), film `previews/slice43_five_magics.mp4`, code `vfx/client/flow/<Name>Flow.java` + shared `FlowSoft.java` (soft puffs, soft tubes, ghosts, lumps of fire).
- Sand (Alecdora Sandler, English wiki): packed spear / whirling dune / armoured gauntlets that press. Mist (Nebra Silva, English wiki): a hand of mist with water bullets / Illusion Vortex, a low dome with mist copies / Sealing Spectral Hands. Magma, Explosion, Storm have no page on the English wiki: drawn after their spells in the book (Magma Geyser, Supervolcano; Delayed Charge, Volatile Ground, Megaton Crater; Squall Front, Thundercloud, Storm Maelstrom).
- Found: Sand and Mist send ONE look for every spell (at most 14 flat glow dots). Storm's book sends the Fairy Tail storm shapes with a random seed, and the seed decides what is drawn, so a spell can draw next to nothing.
- Hook up by new shapes or by the book's own colour only (D8B878, C8D2E0, E0451A, FF8C1A, 96D7FF): SAND_MAGIC / MIST_MAGIC / STORM_* / FLAME_* are also sent by bosses, Fairy Tail storms and other skills, which keep their look.
- Most faces (first / next / rest): Sand 1038/553/475, Mist 1098/768/768, Magma 1464/946/920, Explosion 1797/958/870, Storm 1897/1096/818.

## Slice 44: Sand, Mist, Magma, Explosion and Storm Magic in the mod (owner's yes 2026-12-27: "Put all five in")
- REPLACED (visual.flowingMagic off = exactly the shape each page used before, a field pulsing as before): the effects of these five books. 15 new shapes `SAND_FX1` .. `STORM_FX3` at the end of `VfxShape`. No page was changed: `vfx/ElementFlow` picks attack, area or impact from how a spell is sent (it goes somewhere / it is a field / it stands), and the older shape travels in the seed.
- Special cases: Mist and a Sand spell round its caster (Dust Veil, Chilling Haze, Mist Cloak) open the area, not the hands; binds (Mist Prison, Quicksand Tomb) hold their target in the hands for as long as it is held; Eruption and Lava Flow raise the volcano on the middle of their line; Mist Doubles, Sand Mirage and Sand Wall open the area; Sand Cyclone draws its true radius.
- In first person the caster sees through a blast they stand in themselves (Supervolcano, Tempest Ring, Shockwave Ring).
- KEPT: every number; Tensura's own projectiles (Sand Spear, Steam Ball, Magma Bullet, Lava Lance, Heat Sphere, Storm Lance ...); STORM_BOLT, Area Helix, Vortex Shield; the coats of Blast Ward, Obsidian Crust and Rain Curtain; SAND_MAGIC / MIST_MAGIC / STORM_* / FLAME_* of bosses, weapons and other skills.
- CHANGED with it: Sand and Mist show a real magic circle and healing ring where every shape used to become glow dots.
- Cost: a field is one packet instead of one per pulse, everything else as many as before. Most faces first / next / rest: Sand 1038/553/475, Mist 1098/768/768, Magma 1464/946/920, Explosion 1797/958/870, Storm 1897/1096/818; less from 32 blocks on.
- Admin: `/anime_multiverse vfx sand_fx1` .. `storm_fx3`, `/anime_multiverse grimoire show <player> <magic> <page>`. Tests: `FlowSpellsTest.fiveElementsPickTheirPicture`, limits, self-test `magic.element_flow`; scenes in `[shot-trio]` `[trio:sand|mist|magma|explosion|storm]`.
- Not done: no sounds of their own; several players at once not tested.

## Slice 45: slice 44 seen in the game, five things fixed; next five drawn (Ice, Plant, Steel, Smoke, Snow)
Game pictures `previews/slice44_game.jpg` and `docs/previews/ingame/system_trio_255..309`; server test and picture run of a95f0d1f3 green.
- FIXED: a volcano or ball of fire round its caster hid their whole view (Supervolcano, Shockwave Ring): firm faces have no transparency, so "see through your own blast" did nothing to them. `FlowDraw.put(.., hides)` draws them see-through for the caster only; others see them as before.
- FIXED: a puff or arm of mist, sand dust or smoke right before the eye showed as a hard-edged sheet; `FlowSoft.clear` lets it go before its bulge folds over its rim (test `aPuffAroundTheEyeIsNotDrawn`).
- FIXED: the tornado had a hard outline and corners in its bands. Storm now 1850/1096/818 attack, 1839/913/705 area, 2137/911/721 impact.
- CHANGED: the magic circle under an area of the five magics has a quarter of its light (it was a white glare); the mines of Explosion's area are 1.4 times larger, their blasts 1.5 times.
- DRAWN, NOT IN THE MOD (waits for the owner's yes): pictures `previews/slice45_<name>.jpg` (old next to new), film `previews/slice45_five_magics.mp4`, code `drafts/<Name>Flow.java.txt` (they need `heap` from `drafts/FlowSoft.java.txt`).
  - Ice: a row of fangs / Cage of Infinite Hail / Ice Funeral, a ball of needles that shatters. Plant (Mimosa Vermillion): vines with a bud that opens and fires / a garden of big flowers / one giant flower that closes and opens. Steel (Klaus Lunettes): the turning lance / a riveted castle wall / a steel coffin. Smoke (Lotus Whomalt): a rolling arm of smoke / Smoke Prison / Smoke Binding Cross Prison. Snow (Fragil Tormenta, Neige): a wave of snow / Miniature Garden with little snowmen / Snow Lime Rock. English wiki texts and pictures were studied, none are in the repo.
  - Most faces first / next / rest: Ice 1281/675/555, Plant 2178/986/826, Steel 2088/1264/976, Smoke 1824/944/784, Snow 2268/1198/982.
  - Hook up: Ice, Plant, Smoke, Snow have shapes of their own (`ICE_FX1-3` ...); Steel shares EARTHFAM_* with Earth, Mineral, Rock, Red Ochre, Sandstone and Stone and needs shapes of its own (as `ElementFlow` does).

## Slice 46: main line 7.64.0 merged into this lane (owner 2026-12-27: "Push everything you have so far into the main chat.")
- For the main chat: everything of slices 37 to 45 is in this branch on top of f18e7cce8 (7.64.0), so taking it over needs no conflict work. Version and CHANGELOG are the main line's, untouched.
- Conflicts, both sides kept: `VfxShape` (the main line's three shapes first, then THUNDER_GLOVES .. STORM_FX3), `VfxManager`, `FlowDraw.put`, `KiBlastMathTest`, SMOKE_EXPECT (+ `magic.seal_colors`, `magic.element_flow`).
- Ice, Plant, Steel, Smoke and Snow: the owner said "Put all five in" the same day; they are still drafts here and come with the next slice.

## Slice 47: Ice, Plant, Steel, Smoke and Snow in the mod (owner 2026-12-27: "Put all five in")
- NEW: `IceFlow`, `PlantFlow`, `SteelFlow`, `SmokeFlow`, `SnowFlow` (ids 99..110 and 96..98 for Steel in `FlowTrios`); shapes `STEEL_FX1..3` appended after `STORM_FX3`; `FlowSoft.heap`. A small quiet ring round the feet at a cast: flowers (Plant), rolling smoke (Smoke), heaps of snow and flakes (Snow); Crystal Ice Shield: a ring of ice blades that stays with its wearer.
- REPLACED: the looks of these five, by colour (Ice 9FE6FF and Heath Grice 7FD0FF; Plant and Mimosa's four colours; Smoke 82788F, 9A90B2; Snow E7F7FF, BFE6FF). Steel's pages sent the general threads, spikes and earth shapes; `ElementFlow` gives them the lance (goes somewhere), the castle wall (round yourself, a field) or the coffin (on somebody else), also for Klaus's Blazing Piercing Lance, Armored Wall and Thunder Arrow. Two pages sent an impact along a line (Endless Ice Fangs, Pollen Puff): they show their attack.
- KEPT: every older look, `visual.flowingMagic` off plays it; other colours of these shapes (Sinbad, djinn, bows, ultimates, kit skills) are as before. Damage, cost, range, times: untouched. With the switch off, three pages differ a little from before: Frozen Ground has its field without the small burst at every pulse, Jotunn's Ice Floe marks its spot with the field, Klaus's wall has no extra spikes.
- FIXED: mist, sand, storm, smoke and steel dust were cut by the ground with a hard straight edge; `FlowSoft.floor` lets a puff rest on it and fade there (test `aPuffRestsOnTheGround`).
- SIZE: areas of these five are drawn at their true radius (at most 8 blocks from the fifteen new pages, 14 at all). The Frost Crystal sends one area every 80 ticks instead of every 20.
- COST: most faces first / next / rest: Ice 1281/675/555, Plant 2178/986/826, Steel 2088/1264/976, Smoke 1824/944/784, Snow 2268/1198/982; the rings at most 400. No new entity, no new packet; Frozen Ground sends 1 packet instead of 5, the Frost Crystal 3 instead of 10.
- ADMIN: `/anime_multiverse vfx steel_fx1|steel_fx2|steel_fx3` (and ice, plant, smoke, snow), `/anime_multiverse grimoire show <player> <magic> <page>`. Self-test `magic.element_flow` casts 30 spells of ten magics.
- NOT DONE: no sounds of their own; ivy blocks, snow golem, smoke clones and the healing flower prop are the older models.

## Slice 48: the game pictures of the five looked at, two red checks repaired
- REPAIRED: the list of expected self-tests (smoke.yml) had two names after its last entry since the 7.64.0 merge, so the builds of dcbc9561b and bfee78cd3 were red. It is the main line's list again (7.65.0, ded55ece2 merged).
- REPAIRED: the self-test `magic.element_flow` cast three fields with one player; a player holds two at a time. Each magic now starts with none. The spells were never wrong.
- FIXED, seen in the pictures: a blast you stand in is see-through in third person too (Ice Funeral, Whiteout); the steel lance is closed at its back; mist and smoke have no hard edge on the ground or where an arm turns to the eye.
- FIXED: Plant Magic no longer draws the flat leaves, petals and green beams of before over its new flowers (`SkillAnime2Grim`; they come back with `visual.flowingMagic` off).
- KEPT: damage, cost, range, colours. No new packets; the steel lance has 9 faces more.
- NOT DONE: sounds of their own for these magics; nothing tried with several players.

- REPAIRED after slice 48: a wrong class path in `SkillAnime2Grim` stopped the build of cddfeb66a; 4f8264049 has it right.

## Slice 49: drafts of Glass, Fungus, Key, Gel and Iron (NOT in the mod, waits for the owner)
- Drafts `drafts/{Glass,Fungus,Key,Gel,Iron}Flow.java.txt`; they need the new `profile`, `turn` and `lathe` of `drafts/FlowSolids_slice49.java.txt` (put them into `FlowSolids`, keep the rest of it). Old next to new: `previews/slice49_*.jpg`.
- Source: English Black Clover wiki (texts and pictures, study only): Hamon Caseus (Verre Fleur, Verre Epee, Le Chateau de Verre), En Ringard (Running, Talking, Heavy and Towering Mr. Mushroom), Conrad Leto (keys, Janus Abigail), Sally (Sticky Salamander), Gareth and Yosuga (Iron Bullet, Immovable Guardian Deity, Iron God of War).
- Changed on purpose: Key glows cyan like in the anime (was yellow and violet); Iron's area is the Guardian Deity (was a bell), its impact the God of War's fist (was an anvil).
- COST, most faces first / next / rest: Glass 1378/708/708, Fungus 2204/1035/897, Key 1716/985/979, Gel 2152/859/742, Iron 2074/974/842.
- Drawn by code in the effects engine, not in Blender: they live one or two seconds and change shape while they play.

## Slice 50: two flaws seen in the pictures of 4f8264049, and main line 7.66.0 merged
- FIXED: mist and frost right before the eye left a pale streak with straight sides on the grass; soft puffs thin out within some three blocks of the eye (`FlowSoft.clear`) and their lower rim is not pulled so far towards it.
- FIXED: Whiteout covered its caster in third person at first; a blast round your own body is always see-through for you, however far the camera stands (`FlowDraw`). Others see it whole.
- MERGED: 0d8c531e0 (7.66.0). Order in `VfxShape`: the main line's shapes, then STEEL_FX1..3.
- KEPT: damage, cost, range, colours, packets, faces.

## Slice 51: drafts of Sword, Mirror, Earth, Poison and Shadow (NOT in the mod, waits for the owner)
- Drawn after the anime pictures on the English Black Clover wiki (study only, not committed). Drafts `drafts/{Sword,Mirror,Earth,Poison,Shadow}Flow.java.txt` with `FlowSolids_slice51.java.txt` (= slice 49's, plus `rimmed` and `rim`); pages `previews/slice51_*.jpg`.
- Sword: Origin Flash (white crescent with a golden rim), a ring of Licht's swords with slashes racing round, Conquering Eon (a great sword falls). Today it borrows WIND_SLASH, so hook up by colour D8E2FF.
- Mirror: framed mirror with a thick ray (Reflect Ray), Mirror Array with the bouncing ray, mirrors on all sides that fire and break.
- Earth: Witch Hunter Claws, pillars of earth, Mother Earth with yellow eyes and both fists.
- Poison: Basilisk's Breath, a torn curtain of poison (Violett Schirm), the forbidden fruit (Verbotenes Obst). VIOLET as in the anime; the book is green (8BD13C) today: the owner decides.
- Shadow: two long arms from a gate, Dark Garden Invitation, Dark Prison Hunting Ground.
- Worst case, most faces near / further / far or crowd: Sword 1556/731/606, Mirror 1927/533/474, Earth 1290/924/627, Poison 2294/1008/876, Shadow 2251/1026/948 (limits 2300/1700/1000). No entities, no new packets.
- Slice 50 checked in the game pictures of 7b4022261: Whiteout shows its caster, no streak in the mist.

## Slice 52: the ten looks in the mod (owner's yes 2026-12-28: "Put all ten in"), and what the owner found in the game
- NEW, the ten: Glass, Fungus, Key, Gel, Iron, Sword, Mirror, Earth, Poison (violet, `8BD13C` is drawn as `9A40D0`) and Shadow use the drawings of slices 49 and 51. New shapes at the end of `VfxShape`: SWORD_FX1..3. Single looks beside the three of a magic: one door (Janus Abigail, Doom's Gate), earth spikes, the split ground, the wave.
- KEPT: damage, cost, range. With `visual.flowingMagic` off every one of them looks as before. Violett Schirm keeps its curtain (now violet), Mirror Array as a line, Earth Rise, Shadow Unite.
- REPLACED: every grimoire is its own skill with its own icon again (owner: "each grimoire has its own skill, and then the icon actually matches"). The one Grimoire skill beside the books was also why a player got two skills for one book (Ice: the Unique book and a second one). Setting `grimoire.singleSkill` (new name, default false; the old `grimoire.oneSkill` in a file is no longer read) brings it back. A key that was bound to the one Grimoire skill has to be bound again.
- NEW: grimoires are on the blacklist of the Tensura RPG System's skill shops (`mixin/SkillShopBlacklistMixin`), so they are neither offered nor sold; `GrimoireGuard` refuses them from any other mod as before.
- REPLACED: at the tower your own book flies to you again. The book of light stays behind `tower.flyAsLight` (server, default false; `/multiverse wizard arrival` still shows it).
- NEW: every other flying book in the tower is a book of light in a magic's colour (`lightBooks` in `tower-client.toml`, default true).
- NEW: the great tower is bright inside, old towers too (`wizard/tower/TowerGlow`, setting `tower.brightInside`, admin `/multiverse tower light on|off`). 816 invisible lights; the darkest place to stand on has light 10 (it was 1 on average).
- FIXED: the open book in third person is about half as big (0.85 instead of 1.6; `GrimoireCarry.OUTSIDE`). The relics lane had asked to leave `GrimoireFloatClient` alone; the owner reported this directly. Your own first-person view, NPCs and the setting `grimoireOpenSize` are unchanged.
- FIXED: the old book models no longer flash up in the creative tab before the new ones: while a picture is being painted nothing is drawn, and four are painted at once instead of one. The old models stay for `visual.cloverGrimoires` off, `classicGrimoires` and far away owners.
- COST: most faces near / further / far: Glass 1378/708/708, Fungus 2204/1035/897, Key 1716/985/979, Gel 2152/859/742, Iron 2074/974/842, Sword 1556/731/606, Mirror 1927/533/474, Earth 1290/924/627, Poison 2294/1008/876, Shadow 2251/1026/948. Tower books: about 730 faces instead of 1,176. Tower lights: once per tower and server start, one chunk every second tick, at most 300 blocks in one step, nothing afterwards. No new entity, no new packet.
- ADMIN: `/anime_multiverse grimoire show <player> <magic> <page>`, `/anime_multiverse vfx sword_fx1|sword_fx2|sword_fx3` (and the others), `/multiverse tower light on|off`. Self-tests: `tower.light` and `grimoire.shop` (new), `grimoire.one`, `magic.element_flow` (now twenty magics).
- NOT DONE: sounds. The owner's rule for them (2026-12-28): our own, from free material, never ElevenLabs (CLAUDE.md rule 30).

## Asked for by the owner on 2026-12-28, to come after slice 52
- Spatial Magic in two styles: Finral (portals, getting away) and Langris (carving space, with a swipe of the hand). Hand movements for the magics that have them in the anime. The new looks in the mixed and combined spells too.
- Spell numbers may be corrected where the real ones are found; every change in a table with its source.
- Sword Magic gets its swords as it levels up; Anti-Magic starts with one sword, the others are found or earned from the Asta NPC.
- Harder ways from three to four and to five leaves, as in the anime, and the same for the other kingdoms: a table first, then the owner's yes.
- Lucius Zogratis: his magic and his full-arena boss fight. The four kingdoms in the world, bandits, quest givers to find, start in your kingdom (teleport or coordinates). NPCs of the hub (Black Bulls first) by the NPC skin guide, a quest screen for each with their head, quests only for owners of a character's grimoire. Previews first (rules 18, 25, 26).

## Status 2026-12-28
- Build v7.67.0-b2322 (efcecdee8) released; build and server test green. With the RPG System installed the server test fails about twenty checks on the main line too (run of 7f456efe2); not from this lane.
- NEXT: the owner's answers (leaf table, order of the list above); then Flame, Creation, Dream, Anti-Magic, Thread. Open questions for the owner: the thirteen redrawn magics (slices 30 to 34), Memory, Modification as an item, what replaces Illusion, rounder fireballs and lava, whether the tower becomes the only way to a grimoire.

## Slice 53: the thirteen redrawn magics in the mod; Memory and Illusion removed (owner's yes 2026-12-28)
- NEW drawings in the game: Light, Dice, Compass, Cherry Blossom, World Tree, Bone, Barrier, Ash, Beast, Bronze, Butoh, Body, Imitation (slices 30 to 34). Karna's moon spells keep the old soft drawing (`MoonlightFlow`, not used by the Light books).
- KEPT: damage, cost, range; Dice D20, Compass Lock and Array, Ash Formation, Butoh afterimage and ripple. With `visual.flowingMagic` off everything looks as before.
- REMOVED: Memory (books become Dream) and Illusion (books become Mirror), free Sigil of Affinity with each. 99 grimoire magics. Their two cast advancements are deleted.
- COST: no new entities, packets or ticks; drawing inside the MagicMesh cap (2600 faces), client only.
- ADMIN: `/anime_multiverse vfx light_fx1` (and `dice_fx2`, `bone_fx3`, ...), `/anime_multiverse grimoire show <player> <magic> <page>`.
- NOT DONE: sounds. Still to come from the owner's answers: tower as the only way to a grimoire (plus the rare blessed second book), Modification as an item, Scale Magic as Damnatio Kira's balance scales.
- NEW: server setting `grimoiresOnlyFromTheTower` (rebirth config, default true). While on, the Twin Grimoire trait is off and the Sigil of the Second Book goes through the Tower Wizard instead of handing a book out. false = as before. Admin grimoire commands, creative books and the altar on top of the towers are unchanged (the altar has no recipe and drops nothing).
- WAITING FOR THE OWNER: the chance of the blessed second grimoire; whether the Sigil of the Second Book and Zagred's Kotodama reward stay; the Modification item's numbers.

## Slice 54: Scale Magic as Damnatio Kira's balance scales (owner's yes 2026-12-28: "Put scales in")
- REPLACED: the reptile-scale drawing (`ScaleFlow`) by golden balances and weights: cast (a balance tips, a weight comes down on the foe), a flying weight for each shot of a volley, gold rings for the slide, a great winged balance for the area, falling weights for the impact, weights hanging round the body for the armour.
- REPLACED names (page ids, damage, cost, cooldowns unchanged): Scale Regulate, Weightless Step, Falling Weights, Tipped Verdict, Scale Dominate, Weight Volley, Counterweight, Rebalance.
- KEPT: the Scale Serpent and Scale Shield summons (still reptile models), the floating balance the volley starts from, the old look with `visual.flowingMagic` off.
- COST: inside the MagicMesh cap (2600 faces), client only; no new entities, packets or ticks.
- ADMIN: `/anime_multiverse vfx scale_fx1|scale_fx2|scale_fx3`, `/anime_multiverse grimoire show <player> scale <page>`.

## Slice 55: the thirteen redrawn magics were not reaching the screen (found in the in-game pictures)
- FIXED: slice 53 listed the thirteen drawings but no layer called them, so the old looks still showed. `VfxManager` now draws every magic that has a drawing in `FlowTrios` (`FlowDraw.redrawn`).
- Light's screenshot takes send the Light book's colour (its drawing is only for that book).
- KEPT: the old looks behind `visual.flowingMagic` = off.

## Owner's decisions on second books and boss magics (2026-12-28, typed)
- The Sigil of the Second Book and the Kotodama grimoire from beating Zagred STAY, although the tower is the only source of a first grimoire.
- A second book is to come from the full quest system (not built yet): the quests give it, or give the crafting recipe for the Sigil after enough quests (the number is not decided).
- Some magics come only from bosses, because nobody is born with them (Kotodama / Word Soul from Zagred already works that way).
- TODAY the Sigil still has an open recipe (`recipe/sigil_of_the_second_book.json`); not changed.

## Slice 56: leaves like the anime (owner, typed 2026-12-28: "Can you set that up? ... up that 5% to like a 15%")
- NEW: SERVER setting `leafUpgradesLikeTheAnime` (default true) and `despairDeathChance` (0.15). A four-leaf or double-spade grimoire can darken when its owner dies, now on the grimoire book too.
- REPLACED (with the setting on): the altar adds no leaf; the Sigil of Ascension does nothing and has no recipe. KEPT: the items, relics, bonds, devil contracts.
- ADMIN: `/anime_multiverse grimoire despair <player>`. Advancement `start/despair_leaf`. COST: one roll per player death.
- KNOWN: dying on purpose can farm the roll (about 7 deaths on average).
- Built since (section "Calling a devil" at the end): summoning a devil with that devil's relic (guaranteed) or through a Dark/Shadow mage. Still open: the Infernal Contract's instant pact stays until then. Canon: a sacrifice and Forbidden Magic summon a devil; the Devil-Binding Ritual uses a relic linked to the devil (English wiki, Devil / Devil Host).

## Slice 57: spell book and spell wheel (owner, typed 2026-12-28: "Book and wheel")
- NEW: key G opens the spell book (16 spells a spread, click picks, right-click stars for the wheel); hold H for the wheel (8 starred spells). Both rebindable. The pick goes onto the ability slot holding the grimoire; the server checks it. Advancement `start/spell_pick`.
- KEPT: the Tensura mode button works as before; costs and damage unchanged.
- SETTINGS: SERVER `grimoire.spellPicker` (false = no picking from these screens); CLIENT `spell-picker-client.toml` (the stars). ADMIN: `/anime_multiverse grimoire pick <player> <page>`; self-test `grimoire.pick`.
- COST: one small packet per pick (at most one per 4 ticks a player); screens draw only while open.
- REPLACED (scales): the weight is straight-sided instead of bell-shaped; a volley throws one weight a shot instead of drawing a balance each; the cast balance is smaller and to the side; the burst's middle weight is under half the size.
- NOT DONE: with grimoires bound to two slots the first one is used.

## Owner's play-test feedback (2026-12-28, in the grimoire chat). OPEN LIST, do not lose
- REMOVE: Mana Strike ("Scrap it completely"). Done: its page number stays as an empty hidden page.
- Every spell gets its own drawing that looks like what it is called, not a recolour of a shared effect (Painter first: Brushstroke, Spring of Restriction, Camouflage still old PNG; Heat-Infused Ice is "just colours"; Living Illustration's effect is fine). Signature spells too.
- Painted figures (Living Illustration): keep the designs; fix the weapons, how they are held, the armour and look.
- Time Magic: each spell unique, upgraded, never below today's quality; show before and after.
- Grimoire skill icons up to the gacha skill icons' quality (they show as Unique skills: "fine").
- Spells that do nothing by themselves become passives (Counter Palette); counter spells have a 25% chance to fire when hit by magic (by a physical hit if the spell is physical). Show the list of spells first.
- No spam: what was just sealed cannot be sealed again for a while. Seal Magic can seal one spell of the target for a good while, a stat (aura, magicule or health regeneration, or its use), all magic (closing the magic channels), or freeze injuries, poison and potion effects. Numbers: a table, then the owner's yes.
- Sword Magic: a basic holder gets magic weapons of their type; a named one (Licht's) gets the swords in the grimoire and draws them under their spells.
- Fix right click and shift right click on the Black Clover weapons (Asta's, Yami's katana, all).
- Asta starts with the first sword of the anime (Demon-Slayer); the others come from dungeons or the coming quest system.
- ASKED (question, nothing to build yet): how to change the grimoire's holster. There is no option today.

## Every spell its own look: Painter, batch 1 (2026-12-28)

Owner: every spell gets the upgraded VFX style and a shape that matches the spell; use the wiki description where one exists
(Painting Magic and its spell pages, English Black Clover fandom wiki).

- NEW: a spell can tag its effect (`vfx/SpellLooks`, in the effect's seed, no new packet) and is then drawn by its own code
  (`vfx/client/flow/PaintSpells`). Screenshot scene `[shot-paint]`. Test `SpellLooksTest`.
- REPLACED (look only; `visual.flowingMagic` off shows the old one): Brushstroke (brush, one thick stroke, puddle), Spring of
  Restriction (thrown line, a spring of paint whose coils climb the body and set), Camouflage (scenery-coloured strokes paint you
  away in two seconds), Invasion of Heat-Infused Ice (painted circle pours ice with a hot core, crystals close over the target, steam).
- KEPT: damage, cooldowns, gameplay.
- Cost: at most about 1,400 faces for one effect; same number of packets as before.
- Admin: `/skilltest grant <player> book_painting`.
- Not done: the other Painting spells (Living Illustration's effect stays, owner), the painted figures' weapons and armour, every
  other magic, signature spells.

## Painter, batch 2 (2026-12-28, owner saw the film and pictures first: "Put all five in")

- NEW: figures sculpted in Blender from blocks with pixel textures (`tools/blender/painting_spells.py`: war god, cloud god,
  earth fist, rubble, star sword), moved joint by joint in the game (`PaintFigure`), scenes in `PaintGrand`. Three textures:
  `magic_kit_painting` (sampled hard, `WindMc.isPixelTexture`), `magic_storm_painting`, `magic_paint_splash`.
- REPLACED (look only; the first version of this batch was turned down by the owner and is gone): Souterrain Giant's Strong
  Arm, Deux Tempetes of Fire and Ice, God's Game, Master of Valhalla, Elemental Quintet (sword and the five strokes).
- KEPT: damage, cooldowns, timing, the painted knights, and the older looks with `visual.flowingMagic` off.
- The Quintet sword is now sent level from chest height, because its whirl stands on the ground. Seen in the game first,
  then moved so that both gods fit the screen from behind the player and in first person. A storm of the Deux Tempetes shrinks
  for a viewer it comes close to (half size in first person, gone right at the camera); others see it whole.
- Cost, most faces at once: arm 1701, storms 2294, God's Game 1418, Valhalla 2533, Quintet sword 2054, one stroke 317 (limit
  2600 per effect). Unchanged packets: one extra effect per cast, the Quintet six in all.
- Admin: `/skilltest grant <player> book_painting`. Pictures in the game: commit token `[shot-paint]`.
- Not done: Painted Menagerie and the smaller Painting pages, the painted knights' weapons and armour.


## Painter, batch 3 (2026-12-28, owner saw the film and pictures first: "Put all six in")

- NEW: seven more block figures sculpted in Blender (`tools/blender/painting_spells.py two`: serpent neck and coil, vouivre, earth
  giant, wave and rider, siren, hall, shield-maiden), scenes in `PaintLegends`. Two textures: `magic_kit_painting_two`,
  `magic_flow_painting`. Looks 9 to 14 in `SpellLooks`.
- REPLACED (look only): Souterrain Groundswell, Sirene's Game, Four-Headed Lindworm, Phantom Dragon Vouivre's Shout, Souterrain
  Giant, Twilight of Valhalla. God's Game: the cloud god's raised arm is lowered so that his face is seen.
- KEPT: damage, cooldowns, timing, and the older looks with `visual.flowingMagic` off (their effects are still sent, hidden).
- Cost, most faces at once: groundswell 2092, sirens 2097, lindworm 2508, vouivre 1368, her shout's burst 441, giant 1418, hall
  2505 (limit 2600 per effect). One extra effect per cast (Vouivre's Shout two); at most 8 effect packets a cast (giant, over 3 s).
- Admin: `/skilltest grant <player> book_painting`. Pictures in the game: commit token `[shot-paint]`.
- Not done: the eleven smaller Painting pages, Counter Palette as a passive (list for the owner first), the painted knights' gear.
- Known: the serpent, the wave and the sirens grow with the spell's size; the giant and the vouivre keep one size.

## Every spell its own drawing: the connection (2026-12-28, drafts only so far; no spell is switched over yet)

- NEW: `vfx/SpellArts` + `assets/anime_multiverse/spell_arts.txt`: one line for each page says which of its effects are drawn as its own
  art, how large, how long, turned to the caster or not, and what is sent in addition. `BookPage.cast()` marks the cast; bolts, fields
  and delayed blows of `SpellRuntime` keep the mark. `vfx/client/flow/MagicArts` finds the drawing. The table is empty, so nothing looks
  different yet. `visual.flowingMagic` off = the old looks.
- Cost: no new packet unless a line asks for one (`+`), at most 2600 faces for one effect (`MagicArtsTest`).
- Drafts for the owner: `docs/owner/grimoires/drafts/magic_art/`. Tool: `tools/magic_art/`.
- Admin: `/anime_multiverse grimoire show <player> <magic> <page>`.

### Found while drawing, to fix when the drawings go in (not fixed yet)
- `BarrierArts.dome`: Voodoo Kingdom's weapon rain uses `if (skip(t) || hit++ >= 3) break;`, so one creative or dead player inside ends the rain for everybody after them. Skipped ones should be passed over (`continue`).
- `BarrierArts.lock` (Spatial Lock): bosses are slowed for 1 second, the page text says 2 seconds. Text or number: ask the owner (balance).
- Cotton: the hits of Sleeping Sheep Strike and Sheep Bondage are drawn where the caster aims, not on the foe.
- Every folder in `drafts/magic_art` lists more of these under "needs code" in its `wiring.md`.
- `DiceBook.gamblersFallacy`: after a rolled 1 the later dice are still shown and can fumble again (they do no damage); the check comes too late.
- `random_encounter` (Game): the board is sent 4 blocks wide but hurts within 6 blocks; the new drawing is drawn at 6.
- Demon Water, Drowned Chains: sends its floor effect from the caster's eye to the target, so the old look draws it at the eye.
- Reported while drawing group 10 (from the helpers, still to be checked in the code before anything is changed):
  - Ice Wedge, Wedge Wall: the V is built with its point next to the caster; the text says it points at the enemy.
  - Ice Wedge, Wedge Driver: sends a direction where a place is expected (harmless with the new drawing).
  - Air, Vacuum Seal: the effect stays where the target stood before the pull.
  - Text and code differ: Air Blade (text 12 blocks, code 18), Iron Strike and Iron Bullet (distances), Iron Curtain (text 3 absorption hearts, code 6), Gehenna Game (text 7 wide, code 14 wide). Numbers stay as they are until the owner decides which is right.
  - Iron Anvil: seen level from behind, the falling anvil covers the whole view; check in the game before it goes in.
- Reported while drawing group 11 (still to be checked in the code):
  - The Domain page of Nail, Permeation, Scale and Shakudo (and the other books made the same way): the text says "around you", the code bursts where you aim. The owner decides which is right.
  - Scale: Weight Volley's trail is 16 blocks, its bolts fly about 22; the heal text says a sixth, the code 0.15.
  - Sandstone Domain and Guard: the text says armour is forged on the body, no armour is put on.
  - Poison Plant: Foxglove Seize (see its wiring.md), Pitcher Swallow's mouth is not checked against walls, foes a Venom Thorn passes through get no hit effect.

- Main line (merged 2026-12-28): the picture numbers of `MagicMesh` are KIT_PAINTING 103, PAINT_SPLASH 104, STORM_PAINTING 105, FLOW_PAINTING 106, KIT_PAINTING_TWO 107 there; the next free one is 108. Merge the main line before handing out more.
- Reported while drawing group 12 (still to be checked in the code):
  - Sound, Mach Step: the shock ring is sent where the dash ends, the text says it is left where you started.
  - Switching (`WikiBooks.displace`): PULL may push the foe away like PUSH.
  - Song, Heal Lullaby: heals within 8 blocks, its ring is sent 3 blocks wide (the new drawing is drawn at 8).
- Reported while drawing group 13 (still to be checked in the code):
  - `ElementBook.dash`: only the landing place is checked for room, so a dash can go through a wall and hurt foes behind it (read in the code: true; shared by every dash page).
  - `SignatureSpell` ORB: the flying orb is sent for its full way and is not stopped when it bursts early.
  - `ElementBook.line` with STONE_SPIKES starts at the eye and follows the look up and down; the spikes are drawn on the ground (Granite Lance, Colossus Stampede).
  - Wing, Hawk Strike: takes a target up to 24 blocks away, the hawk may never reach one beyond about 14.
  - Bronze Strike still has the text "a stub spell of Bronze Magic".
- Signature Spells: `drafts/magic_art/signature` draws the six forms for every magic of `MixParts`, mixes included. Connecting it: `BornMagicLayer` (MIX_* shapes), behind a setting that keeps `BornMagicSolid`; see its wiring.md.
- Repaired drafts of groups 1 to 3 (24 folders, all with `rows.txt` now, 416 rows; `rest` also has `rows_light.txt` for book_light). Reported on the way, still to be checked in the code:
  - Fire, Grand Slam: the burst is always sent 18 blocks out, hit or not; Soul Chain Deathmatch: the chain keeps its first two end points while both ends move.
  - Water, Riptide Undertow (`Batch2.pull`): the picture does not grow with mastery, the pull does.
  - Earth, March of Holy Fools: drawn from the eye along the look; Mud Wall Cliff: the effect lasts 16 ticks, the wall 160.
  - `ElementBook.empower`: the worn zone starts one block above the feet.
  - Sealing, Grand Seal: no cap on the number of foes sealed at once.
  - Waterball, Frost Lance, Frost Ball, Exploding Fireball, Sol Linea fly as Tensura projectiles: nothing is sent where they hit, and their own look has to be hidden when the new drawings go in.
- Repaired drafts of forty more magics (Mercury to Air; before and after pictures shown to the owner). Reported on the way: Beast, Feral Claws: checked in the code: `cone(13, 4, 1.0, ...)` in ElementBooks asks for a look direction of exactly 1.0, so it hits almost nothing (other cones should be compared; not changed yet).
- Repaired drafts of the last 37 magics and the Signature Spells (before and after pictures made). To do at install: the game shader `follower_magic.fsh` line 20 should throw away `d <= 0.004` in place of `d <= 0.0` (rounding can draw see-through pixels dark, seen in the picture tool). Vortex foam comes from `water_tiles.py` (run after models.py).

## The owner on the drafts of all magics (typed, 2026-12-28): NOT good enough, do not install them
- "these aren't as high quality as the gotcha follower skills. I mean, I do like that they have like a sort of blocky design to them, but I feel like you could have did way better."
- "especially for like the main character magics, like anti magic, wind magic, star magic, Yami's dark magic, like his dark dimension and slash ... have like a screen ... you actually see like there's like an actual slash in whatever direction they were slicing, in first person or in third person in that direction ... that should be all spells in general. I want them to be epic looking, like triple A Souls like quality. Like if they were from high dev Skyrim Magic mods." - "But still with like the same idea that they have from like Black Clover."
- "I'm looking at Sealing Magic, and you like completely changed some of the old stuff ... some things like don't even make sense."
- So: the bar is the gacha follower skills (`vfx/client/follower/magic`): painted flames that burn away at the edges, real light, smoke, sparks, a gather, a hit and a collapse. Blocky figures stay. Samples first, the owner says yes, then the rest, main characters first.
- Sealing: Seal, Grand Seal, Sealing Chains, Trinity Seal, Barrier and Forbidden Seal Art KEEP the approved look of the mod (their draft rows are out of `rows.txt`). The other pages are to be redone in the same orb, box and chain design.
- Sealing, typed 2026-12-28: "supposed to be like based off of Sekre ... there could be like the Sealing Magic in the sense of like Japanese sealing, but then also like Sekre's version of sealing." So two families: Secre Swallowtail's (blue, her branching lines and seal circles) and Japanese sealing (paper seals, brush script); each page says which it is.
- Sword Magic, typed 2026-12-28: "it should actually be the user with the sword in their hand, and then like that's the requirement for them using that the magic. And then it like they slash in whatever direction ... that's how they cast their spells." "Since it'd be different compared to like regular magic from like casting from your hands". "the slashes should look like epic". "the spells look cool, but that's not how sword magic works in the anime. At least that's not how Lick's [Licht's] sword magic works".
- "There should be a difference between like the main characters' magics and then the typical basic versions of them." (named holder = own set and look, everybody else = the basic version)
- "anti magic is an exclusive only Asta thing. So there should only be an Asta version of it. And it should be inspired by all of his fight scenes from the anime. No custom looking things. Like it should be fully inspired, like design and everything, and how he actually does all the executions of the spells." (research every move first; drawn by us, no copied frames; who may still get an Anti-Magic grimoire is a rule change: ask before changing it)
- Sealing papers: the mix of Secre's newer spells with papers "thrown at demonic entities" read as one muddle to the owner: keep the two families apart.
- Asta, typed: "like for one sword, it like absorbs all the magic ... you're just giving him random custom spells, and it's not even based off of his actual character. And like all the spells he does in the actual anime." So each sword does what it does in the anime, and his page list is checked against his real moves (which made-up pages stay is asked first: nothing is removed without a yes).
- "Like I feel like you just rushed through some of these things ... ice magic looks cool, but it doesn't look like ice. It looks more like crystals in a sense." So: ice = frosted, cloudy, blue-white with cracks, rime, cold mist and snow; no clear faceted gems.
- Earth, typed: "I'm looking at earth magic. And it actually looks like really good, but ... function wise should be based off of Black Clover, but then have like higher quality or even same quality". And the rule for ALL magics: "concept wise, execution wise, they should be based off of Black Clover. But then it's like look and designs should be unique to my own mod, so that no copyright or whatever." So also for Asta: what he does and how he does it = the anime; the drawing of it = ours. Earth: keep the drawings, raise the light, dust and weight.
- Yami, typed: "There should be a difference between Yami's dark magic and then regular dark magic ... Yami's dark magic, he actually has the sword in his hand, and like does all his spells like dark dimension slash or black hole ... I believe black hole is actually close to him when he does it." "And even the same for like any of their like mana zones. They should be fully inspired and take inspiration from how they function in the actual anime." (check on the wiki where Black Hole sits before moving it; a changed place is a change of function: say it, then do it)
- Custom moves, typed: "Yami, Asta, Licht, they should actually have like custom animations ... all the magic should have custom animations for execution. But mainly like Yami, Asta, Licht, Yuno ... majority of them are weapon based." Order: Yami, Asta, Licht, Yuno, then the rest.
- FIRST SAMPLE of the new level (drawing test only, shown 2026-12-28, waits for the owner's yes): Dark Cloaked Dimension Slash, `drafts/magic_epic/`, film `previews/epic_dimension_slash.mp4`. Gather, black sickle with a white-hot rim along the swing, the screen itself is cut along the same line and slides apart for under half a second, the tear stays open with the night inside, black smoke, then it falls shut. At most 2116 faces of the 2600 allowed. In the game this still needs: the swing direction sent once with the cast (one small number, checked by the server), the screen cut as a CLIENT setting that can be turned off (flashing), only on the caster's own screen, and the sword arm's own movement.
- Asta's pages that are not in the anime as far as found: Dispelling Thrust, Black Sweep, Black Guard, Null Zone (marked original). Nothing removed: the owner decides.

## Redo of all magics (typed, 2026-12-28): "To be honest, just redo all the magics." "using inspiration from the manga ... Manga and anime." "high def, high quality AAA souls like looks"
- Dark: "two different versions of dark magic, Yami's and then regular magic, and then they should have different looks. Yami's is all tied to him using his sword, while typical dark magic would be the player summoning like dark things". "a lot of the spells you have are actually cool", but they are mixed: sort each page into Yami's (sword) or regular (summoned darkness). Avidya Slash "looks like really weird ... needs to be redone".
- Lightning: "supposed to have like multiple types because it's supposed to be based off of Luck, the one guy from the Heart Kingdom [Gaja] ... those are like the styles": Luck's fighting style, the version with armour pieces on the body, "Rajas / Rajins" (name to be found), and the third user (name to be found).
- Yuno: Spirit of Boreas, Euros, Notos, Zephyr: "It's supposed to be him in a full on magical armor, and then he gets different weapons."
- Water, Sea Dragon's Nest: some "look really cool when it comes to the execution", others "look like you just threw them together". Fire: "literally all of them look like you just rushed through them".
- How it is done now: read the manga/anime move first, then design ours, then draw at the level of the Dimension Slash sample; approved looks (Sealing six, Earth's designs, Painter, Time) stay.
- SAMPLES 2 and 3 (drawing tests, shown 2026-12-28): Avidya Slash (drinks a spell on its way, 1046 faces at most) and Asta's Demon-Dweller Sword (drinks a spell, throws it back as the Black Slash, 1114 faces). `MOVES_RESEARCH.md` holds what each user does. In work, three spells each, by helpers: lightning (Luck / Gaja / Ragus), wind (Yuno's spirit armour and weapons), fire (Fuegoleon / Mereoleona / Magna), water (Noelle), regular Dark (summoned darkness), star. Guide: `drafts/magic_epic/BRIEF2.md`. After them: Licht, Asta's other swords, Yami's Black Hole and Black Moon, Secre and paper seals, ice, light, then all others.

## Second round of words on the slash sample (typed, 2026-12-28)
- "it looks like you're copying Genshin Impact, and that's probably what people are gonna think." The spiral in the tear goes, and everything that smells of that game.
- "it's not even like the full screen slash. It looks cool. That's what I wanted. And the whole different camera shake or color change." So: keep the screen cut, shake and colour change. "the actual slash itself is not even in the center like it should be. It's slightly off to the side. So you do need to fix that." "But so far, that actually looks really good though."
- Moves: "sword based magics especially should have custom combat animations ... holding his hand like a katana, and then he pulls it out and slashes the air. And then puts it back."
- "do your research image wise."
- Sword Magic is split: the version of the one who first had Asta's grimoire (Licht) "uses actual swords"; and "the version that actually summons swords and you could call it sword summoning magic or something. Or spatial sword magic." -> new magic, working name Sword Summoning Magic; the enum entry is appended at the end.
- Light belongs to Patry (Patolli) and Lumiere. "so many main characters ... that showcase their magics. That should have their own exclusive versions and designs for their magics." "make sure all their names are actually tied to the magic they're based off of."
- Helpers: "do make multiple agents that are using Opus 5.6. In medium mode ... they're actually doing the full research. And then making the spells." "every single element and magic that I didn't tell you to remove." (removed: Tongue, Hair, Skin, Memory, Illusion; Reinforcement = four crafted spells; Modification to become an item)
- SAMPLE 4 (shown 2026-12-28, replaces sample 1 as the draft of Dimension Slash): `EpicYami`. Hand on the grip, draw at tick 6.6, cut, the cut stands open while the sword goes back, the click of the sheath at tick 30 claps it shut. Ink and dry brush hairs, no galaxy, no spiral. Dead centre on the crosshair; what would lie under the ground is laid onto it along the line from the viewer's own eye, so the cut is one straight line for everybody. 2145 faces at most (limit 2600). Film only so far: screen cut, black and white flash, negative half, body movement. In the game: swing angle sent with the cast, screen part as CLIENT setting (flashing), body animation, hit stays at its tick.
- Helpers now run on the model the owner asked for, medium effort: lightning, wind, fire, water, regular dark, star, light (Patry, dark elf, Lumiere), sword (Licht | Sword Summoning Magic).
- SAMPLE 4, version 3 (shown 2026-12-28 after "Change something first": the slash itself, color and screen, the sword move, more power). World goes blood red while black fire stands out of the sheath; the cut is a wide wound with one white lip; the view lies in three pieces (red, violet, paper white); turf slabs heave up along a slit from him to the target; at the click of the sheath (tick 32) the painted world breaks into pieces that rain down. 2403 faces at most (limit 2600), 50 ticks. For the game: crouch, twist, draw, shake the blade off, sheathe as body animation; the three colours and the flashes only on the caster's own screen, CLIENT setting to turn them off; hit stays where it is, the ending does no extra damage.
- SAMPLE 4, version 4 (shown 2026-12-28 after "Still needs changes"; chosen in the dialog: "More black fire", "Yami purple", "Just close it", "Smoother body"). Both lips of the wound burn with solid black flames in gusts that lean the way of the cut, violet edges; the world and the screen pieces are dark purple / violet / near black instead of red and white; at the click of the sheath (tick 32) the cut only claps shut, a thin line runs out and the last drops fall: no shatter, no flash at the end. The body has elbows and knees now, hips turn first and shoulders follow, the arm reaches out with the cut, the blade is flicked and slides back along the sheath. Drawing test only; in the game the body needs bending joints or a close match without them.
- First looks at the helpers' films: fire good (Calidos Brachium, Leo Rugiens); sent back with faults: Origin Flash (even teeth, off centre in third person, stiff arm), Apocalypra Astrauza (clutter of signs), Quartile Hasta (weak finish, too glossy).
- Owner, typed after version 4: "You work on the other magics as well. if you're not already."
- FIRST FILMS of the redo (drawing tests, shown 2026-12-28, wait for the owner's yes): fire = Calidos Brachium, Leo Rugiens, Exploding Fireball; light = Patry's swords, dark elf Patry, Lumiere's greatsword; ice = Heavenly Ice Fang (rough matt ice, wind-blown rime, hoarfrost on the ground, comes down as snow; the first film hit the 2600 face limit, the trimmed one has at most 1983). Sources, body moves and server points in `drafts/magic_epic/<magic>/`. Open for the owner: seven moon pages in Light (own Moonlight Magic?), Absolute Monarch (King Augustus' light), own page for Patry's swords, new pages for dark elf and Lumiere's greatsword.
- Lightning, first films (drawing tests, shown 2026-12-28, wait for the owner's yes): Thunder Fiend (Luck, armour pieces, five thunder drums), Apocalypra Astrauza (Gaja, one huge bolt), Thunderbird Cavalry (Ragus, bow and storm bird). "Rajas / Rajins" is read as Raijin, the thunder god with drums on the back: our interpretation, no source names it. For the owner: does Thunder Fiend get a rush and punch (no attack today)? Cavalry as one hit instead of eight slow bolts? Two missing Gaja spells?
- Regular Dark, first films (drawing tests, shown 2026-12-28, wait for the owner's yes): Eclipse Fall, Black Star, Abyssal Pit. Cold grey-blue and bone edges, no violet black fire, that stays Yami's. Book as sorted by the helper: 18 pages Yami, 2 Ichika, 10 regular; nothing moved. For the owner: Black Star as a regular page (one thrown star) plus Ichika's own swarm? Gloom Cloak stays regular and Ichika gets her own armour page? The drawings need later hit times on the server (Black Star tick 45, Eclipse Fall tick 28, both hit at tick 0 today): only after a yes.
- Wind: research, moves and drafts saved; Spirit Storm and Zephyr's cut are good, the worn armour (wings read as planks) goes back for a rebuild in Blender before the owner sees it. Server points for later (only after a yes): Spirit Storm is a whirl round the player today and is drawn as an aimed stream; Zephyr's cut does no damage of its own today; Boreas hits at tick 0, drawn at tick 40 to 48.
- Ice: Endless Ice Fangs (ice and space magic: fangs out of holes in the air as well as the ground, at most 2236 faces) and Cage of Infinite Hail (ice and mist, at most 2246 faces) drawn, being filmed. Endless Ice Fangs needs the distance to the struck foe, or it ends at the full length of the line.
- Swords, first films (drawing tests, shown 2026-12-28, wait for the owner's yes): Origin Flash and Conquering Eon (Licht, real sword in hand, full body moves), Sword Storm (Sword Summoning, swords out of torn slits). Sorting proposal, nothing moved: Licht only = flying_blade, thousand_swords, blade_domain, summon_demon_dweller, summon_demon_destroyer; basic sword in hand = sword_step, crescent_wave, light_thrust, rising_cleave, sovereign_blade, blade_flurry; to Sword Summoning = sword_storm, skyfall_blades, blade_ward, light_edge, ultimate_sword; does not belong = ripper_cut (Jack's Slash Magic). Server points for later: hits at tick 7 and 26 instead of 0, Sword Storm at the aim point instead of round the caster.
- Star, first films (drawing tests, shown 2026-12-28, wait for the owner's yes): Never Never Land, Quartile Hasta, Quartile Flagellum (all Yuno). Sorted: 10 pages Yuno, 13 basic. For later: Never Never Land's picture lasts 40 ticks today, its effect 200; Black Neverland's text says 8 blocks wide, it is 16.
- Ice: Ice Funeral (at most 2153 faces) and Ice Prison (at most 1693) drawn, being filmed. Ice Prison is one zone in the draft; the page sends a zone and then a burst when it breaks, to be split when it is wired in.
- Water, first films (drawing tests, shown 2026-12-28, wait for the owner's yes): Valkyrie Dress, Sea Dragon's Nest, Sea Dragon's Roar (all Noelle; four models made in Blender). The Roar's dragon is hard to read and is being redrawn. Sorted: 16 pages Noelle, one each Solid, Selena, Rhya, 5 basic; spirit_channeling does not belong to Water; Lolopechka has no page. For later: worn armour must follow the drawn player's limbs.

## Words on the first films (typed, 2026-12-28, evening)
- Looks good: everything shown so far except what follows. That is the look only, not a yes to install.
- Ice: "the only one that doesn't look good is the ice magic. It looks weird." Then, about the second try: "get inspiration from some other Ice Magic mods. Or some Ice Magic from like Skyrim"; "what you're currently building doesn't look that good"; the dome "looks cool, but I like it. You should just redesign it in general." -> REPLACED in the drafts: horns with a striped picture. NEW: masses of thin jagged splinters that lean the way of the blow, milky frosted faces, cold light in the heart, white-out of driven frost, snow on the ground. The dome of Cage of Infinite Hail is KEPT. Study: Skyrim's Ice Spike / Ice Storm / Blizzard, Elden Ring's cold sorceries, an ice spike breakdown at 80.lv (pictures looked at only, nothing copied or committed).
- Lightning: Luck uses the Thunder God's Gloves and Boots the mod already has. Thunder Fiend is refilmed with them; gear and drawing together up to about 2760 faces, to be brought down at wiring.
- Sword: Licht's films again with the normal player model; the slash of light "should be like a pure white and gold", not black and yellow.
- Domes: "you use what is already made for like Sealing Magic or Time Magic's dome, but like recolored and designed for these"; "Just fix the dome issues with anything." -> `Dome.java` in the drafts, one ball for all. Star (Never Never Land) and Water (Sea Dragon's Nest: "could be done a little better. Like the dome part of it") are being rebuilt on it.
- Light: "needed to like get recolored and fixed", "Especially like its output for some of the spells." -> white body, gold edge, no black or orange; in work.
- Every film now shows the normal player model.
- Ice, new look, filmed and shown 2026-12-28 (waits for the owner's yes): Heavenly Ice Fang (at most 1124 faces), Cage of Infinite Hail (2005, the dome kept), Ice Funeral (1186), Ice Prison (1005). Endless Ice Fangs is held back: the lances round the foe read as a flower; now five tears on all sides with lances right through the foe. Weak: Ice Funeral is bare in first person, the shape inside Ice Prison is boxy.
- Sword, second films, shown 2026-12-28 (wait for the owner's yes): Origin Flash (1149 faces), Conquering Eon (1946), Sword Storm (1615), all with the normal player model (six parts, no bent elbows; key frames in `drafts/magic_epic/sword/MOVES.md` and `poses/*.json`) and light in pure white with a gold edge. Going back for: arms filling the first-person view before Conquering Eon's blow, dust that looks like wood, the draw of Origin Flash hardly seen in first person, the great sword's tear leaving the picture. For the owner later: the sheath is a film prop today; closing cuts for Demon-Dweller / Demon-Destroyer would be a new damage rule.
- OWNER, typed 2026-12-28: "Is this the right look for Ice yes" -> the splinter look IS the look of Ice Magic; every other Ice page follows it. "yes light magic is good" -> read as the answer to the question about the white-and-gold slash (new Light films had not been shown yet): white body, gold edge is the light for Light and Sword Magic. Both are yeses to the look, not to installing.
- Ice: Endless Ice Fangs redone as a closing jaw (one wide tear, teeth from above, ice from below; at most 2163 faces), shown. Six more drawn: Frost Lance (702), Frost Ball (713), Ice Needle (350), Ice Slicer (1056), Icicle Bridge (2156), Jotunn's Ice Floe (1058). Left: Frozen Ground, Blizzard Crown, Dissolve, Crystal Ice Shield (use the shared dome), Absolute Zero Coffin.
- Wind (Yuno), second films, shown 2026-12-28 (wait for the owner's yes): Spirit of Zephyr (left half armour, one wing, sword; 1822 faces), Spirit of Boreas (full armour, two wings, halberd; 2277), Spirit Storm (2211). Models made with Blender's Python module by script. Next: Euros (bow), Notos (shield), both our own designs. For the owner later: Zephyr's cut at tick 32 has no hit on the server.
- Water, second films, shown 2026-12-28 (wait for the owner's yes): Sea Dragon's Nest on the mod's own dome with whirlpools on the glass and the dragon swimming round it (2208 faces); Sea Dragon's Roar with a new dragon head built in Blender by script (2106). Going back for: the dragon's body across the first-person view, the flat blue ball at the end, eight-sided whirlpools, falling water that looks like icicles.
- Ice Magic drawn completely in the approved look (16 pages, drawings only). Last five: Frozen Ground (968 faces), Blizzard Crown (1323), Dissolve (1580), Crystal Ice Shield on the mod's own dome (1610), Absolute Zero Coffin (923). Frost Lance now grows out of the right hand and Icicle Bridge lies lower, so neither covers the first-person view. Server timing unchanged. To check when wiring: the coffin's three bursts against the server's three pulses, Dissolve's reach (6 blocks) and the shield's length (10 s) against the film's shorter times.
- OWNER, typed 2026-12-28: "yes to what you asked" -> answer to "Do Yuno's armour and the water dome look right to you?". Read as: the look of Yuno's spirit armour (Zephyr, Boreas) and of Sea Dragon's Nest on the shared dome is right; the rest of Yuno and Noelle follows them. A yes to the look only, not to installing.
- Ice, two repairs before showing: Absolute Zero Coffin bursts outward instead of hanging in the air; frost stands on the glass of Crystal Ice Shield in first person.
- Lightning, second films, shown 2026-12-28 (wait for the owner's yes): Thunder Fiend, Thunder God's Boots and Gloves with the mod's own gear (at most 2271 faces with the gear), Raijin's Thunder Drums, Thunderbird Cavalry, Apocalypra Astrauza. Held back for more work: Raging Lightning, Keraunos, Lightning Stomp, Lightning Surge, Thunderclap Crumbling Orb, Tenjiolia, Pulsaranta, Judgment Bolt, Black Lightning Battle Fiend.
- For the owner later (Lightning): a black version of Luck's gear for Black Lightning Battle Fiend? Thunder Fiend's rush and punch as a real attack? Thunderbird Cavalry one big hit instead of eight bolts? pages for Irial Astrauza and Nadarasu do Astrauza? Judgment Bolt is no known Gaja spell.
- Ice, the other eleven spells shown 2026-12-28 (epic_ice_4_eleven.mp4). Ice Magic is now drawn and shown completely; installing waits for the owner.
- Water, third films, shown 2026-12-28 (wait for the owner's yes): Valkyrie Dress (1503 faces), Sea Dragon's Cradle on the shared dome (2240), Sea Dragon's Wrath (2173), Sea Dragon's Waterball (2091). The Nest's and the Roar's faults are repaired (2108, 2000).
- Wind, third films, shown 2026-12-28 (wait for the owner's yes): Spirit of Euros (bow, 2249) and Spirit of Notos (shield, 2288, shared dome). Sources give only the weapons; armour, crowns and wings of these two are our own designs. Going back for: Notos' great shield that looks like ribs, Euros' spiky arrow-bird.
- Light, second films, shown 2026-12-28 (wait for the owner's yes): recoloured to the white and gold of the sword films. Shown: Imperial Swords, Sword of Judgment, Divine Punishment, Arrows of Judgment, Lumiere's greatsword, Lamp of Avior Gloria, Healing Ray, Protecting Light (shared dome), Conviction (dark elf, black and white). Held back: Heaven-Splitting Flash, Quintet, Clover Bow, Bright Judgment Whip, thrown Lamp of Avior.
- For the owner later (server timing, nothing changed): Euros' damage falls at tick 0 but the arrow lands at 21-22; Notos protects from tick 0 but the dome stands from 9-14 and must follow the caster; Waterball needs a packet at its real hit.
- Light, third films, shown 2026-12-28 (wait for the owner's yes): the five held-back pages repaired (Heaven-Splitting Flash 969 faces, Quintet 1120, Clover Bow 1512, Bright Judgment Whip 1943, thrown Lamp of Avior 1080) and the five dark elf pages of the Demon Light book redrawn under their own ids (at most 2259). When wiring: Heaven-Splitting's cloud deck must stay away under a roof; the whip has one id in two books, so the picture is chosen by the book. Left: basic Light pages, the other Demon Light pages.
- OWNER, typed 2026-12-28: "Does Lightning Magic look right to you now? Yes for Lucks version" -> the look of Luck's lightning (Thunder Fiend, Boots, Gloves, Thunder Drums) is right. Gaja's Apocalypra Astrauza and Ragus' Thunderbird Cavalry have no yes; asked what should change. A yes to the look only, not to installing.
- Star, second films, shown 2026-12-28 (wait for the owner's yes): Never Never Land and Black Neverland on the mod's own dome, recoloured (2240 and 2056 faces), Quartile Flagellum (1657), Quartile Hasta (1263). Spirits are now our own little night moths. Six more Yuno pages are drafts.
- Fire, second films, shown 2026-12-28 (wait for the owner's yes): Mereoleona's Brachium Barrage (1518 faces), Purgatory (2112, blue as in the Japanese wiki), Purgatory Abyss (1420, darker blue is our choice), Hellfire Incarnate (2213), Flame Burial (1917); Leopold's Spiral Flame (1495), Crimson Eruption (1902), Wild Bursting Flame (about 1725); Leo Rugiens repaired (2267). Held back: Deep Spiral Flame (first person empty). For the owner later: Barrage, Wild Bursting Flame and Purgatory hit 1-5 ticks before the picture; Crimson Eruption's picture needs 62 ticks, the server sends 30.
- Regular Dark, second films, shown 2026-12-28 (wait for the owner's yes): Abyssal Pit (2156 faces), Black Star (1160), Eclipse Fall (2294), Shadow Embrace (1311), Black Hole Collapse (1221), Umbral Lance (753), Gloom Cloak (1206), Devouring Shade (1046), Ultimate Dark (1925, on the shared dome). The eight that are no flagships are the mod's own ideas, not canon. Held back: Midnight Wave, Void Snare. For the owner later: Midnight Wave and Devouring Shade hurt at once, the picture hits at about 10 and 7 ticks; Devouring Shade's text still says "the shadow of the blade".
- Demon Light, rest of the book, shown 2026-12-28 (wait for the owner's yes): Light Prison (898, shared dome), Purging Light (750), Prism Breaker (160), Strike (128), Eclipse Domain (534), Dawn (362). Held back: Blinding Flash, Light Step, Veil, Fallen Dawn. When wiring: Dawn needs the caster's look direction; Blinding Flash and the whip have one id in two books.
- Lightning, third films, shown 2026-12-28: Luck's nine other pages in the look that has the owner's yes (at most 2239 faces); basic pages in sea green (Spark Shot 920, Chain Lightning 2039, Thunder Arrow 1034, Thunder Lance 1046, Volt Step 1299, Volt Barrage 852, Static Aegis 1346 on the shared dome, Thunderstorm Field 1589, Thunder Sovereign's Verdict 2212) and Salim in violet (2134): these wait for the owner's yes. The mod has no black version of Luck's gloves and boots; only the bolts are black. Gaja and Ragus stopped until the owner says what they think.
- Spatial Magic started (drawings): Finral = gates, Langris = carving space out, plus a basic version.
- Demon Light: Blinding Flash (426), Light Step (210), Veil (536) and Fallen Dawn (892) repaired, the whole book is drawn. When wiring: Blinding Flash needs the places of the foes hit (at most four). Basic Light pages: first half drawn, sent back (too plain).
- Wind, fourth films, shown 2026-12-28 (wait for the owner's yes): Saint Spirit of Zephyr (2165), Swift White Hawk (894), Heavenly Wind Ark (1263), Wind Blades Shower (1683), and Notos (2109) and Euros (2174) repaired. Held back: Tornado Fang (looks like a neat spiral), Sylph's Breath, Spirit's Hushed Dance, Gale White Bow. Models from Blender (`forge.py`). When wiring: the model sheet grew to 1024 x 1024 and must be merged with the others; Ark, Notos, Dance and Saint follow the caster; the Ark is only a picture, it carries nobody.
- Sword, second films, shown 2026-12-28 (wait for the owner's yes): slashes pure white with a gold edge, moves on the plain Minecraft player as the owner asked. Origin Flash (1149 faces), Origin Flash Barrage (2298, at the limit), Conquering Eon (1943), Demon-Dweller (1853), and Sword Storm (1787) for Sword Summoning. Held back: Demon-Destroyer (1251, the spell it cuts looks like a scribble). When wiring: the first-person arm needs its own small piece of code (keys between ticks); closing cuts of Dweller and Destroyer have no damage behind them; run `split.py` after `models.py`.
- Water, fourth films, shown 2026-12-28 (wait for the owner's yes): Noelle's Spirit Dive (1895 faces), Sea Dragon God Form (1647), Black Dragon Form (1950, shared dome, no source found, the look is ours), Mermaid Form (1631), Scale Mail (1582), Torrent (1449), Sea Dragon God Vortex (1941). Held back: Waterball (1535), Tide Lance (1711), Point-Blank Roar (2089), Sea Dragon God Tail (2016). When wiring: worn forms must follow body and arms, Mermaid hides the legs, Spirit Dive has no effect today and needs its own trigger, the giant goes through a low roof.
- Light, basic pages, shown 2026-12-28 (wait for the owner's yes): Light Speed (1807 faces), Photon Lance (927), Radiant Flare (2248), Radiant Ward (2207, shared dome), Dawn Beam (1658 with one foe hit; only the two nearest foes may get the full hit picture, not built yet), Dawn of Judgment (wind-up 1552, release 2162). Not drawn: the moon pages (`karna_*`) and `absolute_monarch`, they wait for the owner's sorting. Mirror Magic started (drawings).
- Dark, third films, shown 2026-12-28 (wait for the owner's yes): Ichika's Black Crescent Moon (1402 faces, real katana, indigo and silver, look is ours because no source describes it), Midnight Wave (1863), Void Snare (1046), Devouring Shade (1046), Ultimate Dark (1863) repaired. Regular Dark is complete as drawings. When wiring: Crescent Moon is one effect of 46 ticks in place of three; its damage lands at once today, the picture arrives at tick 12; Devouring Shade's victim is only shaken in the film.
- Spatial, first drawings (not shown yet): Langris' Archangel's Crash accepted by me (320 faces); Fallen Angel Gate and Dimension Collapse sent back. For the owner later: Archangel's Crash and Archangel Shootdown have the same Japanese name (one spell on two pages?); Myriad Black to Valtos?; Unopening Red Room, Crevice Men and Different Dimension Sphere have no known user (basic look?). When wiring: the old gate frames in `MagicProps` still draw over the new gate.
- Lightning: Volt Barrage (1592), Thunder Arrow (1034), Thunder Sovereign's Verdict (2212) and Pulsaranta (2194) repaired.
- Mirror, first films, shown 2026-12-28 (wait for the owner's yes): Gauche's Large Reflect Refrain (1922 faces), Real Double (317), Full Reflection (801). Glass with a real reflection, frames from Blender, violet and rose beams (frame shape and beam colour are ours). When wiring: Real Double's effect must start at tick 0 (today tick 10); reflections use the real skins of caster and foe, the film's Steve skin must not ship; tint the reflected sky at night, in caves and other dimensions; hide the old mirror props. For the owner later: in the original Mirrors Brigade is an army of copies and Reflect Refrain an attack, in the mod a wall and a shield.
- Water, fifth films, shown 2026-12-28 (wait for the owner's yes): Waterball (1608 faces), Point-Blank Roar (2279), Sea Dragon God Tail (2149) repaired, Mermaid Form has a scale bodice (1645); plus an idea for a new page for Solid, a sea serpent that binds (1907; needs the owner's yes, no page exists). Held back: Tide Lance, Holy Water Assassination Bullet (Solid), Cascade Destroyer (Selena), Aqua Curtain (Rhya): the water looks like ice or rock.
- Star, third films, shown 2026-12-28 (wait for the owner's yes): Yuno's Star Seed (279 faces), Quartile Scutum (1240), Quintile Atrum Scutum (1880), Quintile Atrum Hasta (1752), Quintile Atrum Flagellum (2173). Sent back: Star Conjunction (too thin in first person) and the black stars (read as red from far away). When wiring: Atrum Hasta is one 30-tick effect from the start of the charge; Atrum Flagellum's picture lasts 27 ticks, hits stay at 4, 8 and 12; a wall cut short by terrain needs its real size sent.
- Mirror, second films, shown 2026-12-28 (wait for the owner's yes): Reflect Ray (361 faces), Large Reflect Ray (624), Reflect Refrain (580), Double Reflect Refrain (1477), Mirrors Brigade (868), Mirror Step (551), Reflect Iris (906 for one foe), Full Reflection corrected (1045). When wiring: an effect event per returned shot (Reflect Refrain, Mirrors Brigade); Mirror Step needs a second effect at the old place; Reflect Iris one effect per foe and a simpler picture for far foes (six at once would pass the limit); mirrors stay upright when aiming steeply.
- Sword, third films, shown 2026-12-28 (wait for the owner's yes): Demon-Destroyer cuts a real ball of magic (1499 faces), plain steel for everyone else: Blade Flurry (417), Sword Step (473), Crescent Wave (868), Rising Cleave (465), Sovereign Blade (703). Origin Flash Barrage lowered to 2183. Held back: Light Thrust (hardly visible). For the owner later: a new name for Light Thrust ("Straight Thrust"?), damage at tick 0 while the cuts are seen at ticks 4 to 9.
- Wind, fifth films, shown 2026-12-28 (wait for the owner's yes): Fanzell's Slicing Wind Emperor (1798), Wintry Wind (1402), Gale (939), Whirlwind (1471); Yuno's Tornado Fang (1483) and Gale White Bow (1295) repaired; Hushed Dance (585) accepted. Held back: Mountain Retreat (grey smoke), Sylph's Breath (Sylph's existing model has hair like a fist from behind in the cast pose). When wiring: hide the item in the main hand for Fanzell's pages; Whirlwind needs the line from eye to target for 60 ticks and the real height of the held foe.
- Fire, fourth films, shown 2026-12-29 (wait for the owner's yes): Fuegoleon's Sol Linea (1052 faces), Ignis Columna (1084), Spirit Dive (1093), Flame Armour (1165, original); Mereoleona's Hellfire Incarnate (2207), Purgatory (2256), Flame Burial (2081) repaired; Leopold's Deep Spiral Flame (2189) and Brachium Barrage (1761) accepted. Held back: Salamander's Breath, Leo Palma. When wiring: Sol Linea needs a cast effect; Spirit Dive hides the ghost of the spirit; Deep Spiral Flame's damage still goes out in four diagonals; for the owner later: damage ticks of Salamander's Breath (0, picture 8) and Leo Palma (0, 20, 40, picture 4, 22, 40).
- Water, sixth films, shown 2026-12-29 (wait for the owner's yes): Rhya's Aqua Curtain (1671 faces), Selena's Cascade Destroyer (1820), Noelle's Tide Lance (2039), Solid's Holy Water Assassination Bullet (1514), basic Riptide Undertow (719): see-through falling water in place of the hard chunks. Held back: Aqua Javelin, Riptide Dash. When wiring: Aqua Curtain's free window turns with the caster's view; Cascade Destroyer's drawn masses fly straight while the server's balls home in.
- Dark, fourth films, shown 2026-12-29 (wait for the owner's yes): two drafts for NEW pages for Ichika, no page exists: Black Star as a swarm (1195 faces, 60 ticks), Black Warrior armour (1890, 96 ticks); Black Crescent Moon's trench has depth (1652). A yes to new pages needs: server rules (moving the caster along the path, holding, push and pull, wearing time), a table of damage, cost and cooldown for the owner first, a player layer for the armour, advancements.
- Sword Summoning, first films, shown 2026-12-29 (wait for the owner's yes): Thousand Blades Heaven (2214 faces), Skyfall Blades (760), Blade Ward (1142); Sword Magic: Light Thrust rebuilt (598), Blade Flurry with three directions (417). Held back: Light Edge. When wiring: Skyfall's hits are at ticks 1, 4, 8, 12, 16 and in world directions, the blades land at 8, 11, 15, 19, 24; Blade Ward needs tick and side of each real hit; Thousand Blades Heaven needs the real release tick (100 to 400) and a picture for a cancelled wind-up.
- Spatial, first films, shown 2026-12-29 (wait for the owner's yes): Finral's Fallen Angel Gate (728 faces for two gates), Fallen Angel Wingbeat (1487), Door of Fate (517, with Vanessa's threads); Langris' Archangel's Crash (320), Archangel's Annihilation (518); basic Dimension Collapse (218). Held back: Spatial Auto-Guard, Archangel Shootdown, Archangel Destruction (holes read as flat black bubbles). When wiring: two colours (sky, ground) and the first-person flag set by the game before drawing; hide the old gate frames of `MagicProps`; Auto-Guard needs an event where a shot vanishes.
- Wind, sixth films, shown 2026-12-29 (wait for the owner's yes): basic Towering Tornado (1785 faces), Gust Lane (1230), Thief's Wind Cloud (660); Sylph's Breath (1612) with Sylph's small form, Mountain Retreat (1515) repaired. Sent back: Crescent Kamaitachi and Cutting Breeze (too thin from behind). OPEN QUESTION: Sylph's powered form, hair turned back and to the side instead of straight up (picture `previews/sylph_hair.png`; same blocks, only turned; model of the mod, so only with the owner's yes).
- Water, seventh films, shown 2026-12-29 (wait for the owner's yes): basic Riptide Dash (822 faces), Tidal Geyser (860), Aqua Javelin (1018); Tide Lance again (2039). Held back: Ultimate Water, Sea God's Deluge (1944; the wind-up is good, the release wave is a flat disc). When wiring: the ultimate's wind-up picture must stop when the cast is broken and scale with the server settings (pulses at 0, 10, 20 after 180 ticks); no check for ceilings.
- Mirror, last films, shown 2026-12-29 (wait for the owner's yes); all 21 pages are drawn. Mirrors Slash (633 faces), Mirrors Meteorite (1073), Mirrors Meteor Dragon (1024), Glass Garb (367): no source shows these four, the shapes are ours. Basic, wood and iron: Shard Shot (166), Glint Flash (280), Silver Backing (126), Prism Split (479), Hall of Mirrors (1407, shared dome), Mirror Array (300), ultimate Infinite Reflection Hall (1613). Mirrors Brigade 1190, Reflect Iris with six foes 1067. When wiring: see `drafts/magic_epic/mirror/wiring.md`; the film's Steve picture must come out of the sheet.
- Slash, first films, shown 2026-12-29 (wait for the owner's yes): Jack's Slash Wave (1233 faces), Death Scythe (1703), Lunatic Slash (1451), with the mod's own forearm blades (`MagicWear`, unchanged). Sword Summoning: Light Edge redone (497). When wiring: posed arms from `TimeArms` each frame, whole-body turn for Death Scythe; Lunatic Slash draws ten fixed directions while the server's ten bolts fly at random angles. `ripper_cut` in the Sword book belongs to this magic (owner decides).
- Shadow, first films, shown 2026-12-29 (wait for the owner's yes): Nacht's Unite Mode Canis (1621 faces with the worn pieces), Atonement Monument (1781 with three foes, 2218 with four), Shadow Travel (320). Black paper cut-outs with a pale edge, coloured eyes per devil; designs ours. 14 pages Nacht, 12 basic; names not confirmed: Canis x Equus, Kids' Playground, Walpurgis as a field. When wiring: Travel as one drawing from start to end; worn pieces on the body parts and the older Canis overlay hidden while it shows.
- Wind, seventh films, shown 2026-12-29 (wait for the owner's yes); all 28 pages are drawn. Heavenfall Tempest, the ultimate (2197 faces), Killing Kakara Blade (1277), Liable Tempest (2054), Wind Veil (1018), Piercing Tornado Needle (1043), Crescent Kamaitachi (1068) and Cutting Breeze (744) redone. When wiring: Heavenfall's wind-up as one drawing of 140 ticks, cut off when the cast breaks, release 100 ticks; Kakara's cuts open at tick 6 at the middle of the dash (damage at 0); the needle's extra tornado effect must not be sent as well; the veil follows the player. See `drafts/magic_epic/wind/WIRING.md`.
- Mist, first films, shown 2026-12-29 (wait for the owner's yes): Sea of Fog (1704 faces), Mist Doubles (1458); held back: Mist Prison (2080, the hand looks like stone). Users: Nebra Silva and Foyal Migusteau, 8 basic pages. OPEN QUESTION: `steam_ball` stays in Mist, or Water/Fire?
- Water: Ultimate, Sea God's Deluge, redone and shown (2298 in the wind-up, 2913 with its echoes together); all Water pages drawn except Lolopechka and Solid's serpent (owner decides).
- Mercury, first films, shown 2026-12-29 (wait for the owner's yes): Nozel's Silver Eagle (1585 faces), Silver Star of Execution (1747, shared dome), Silver Rain (1579, filmed with 10 drops). 8 pages Nozel, ultimate in Nozel's style, 11 basic. When wiring: hide the old eagle, cage and cloud dome; rain picture 70 ticks instead of 50, hits unchanged. WISH, owner decides: lift the eagle's rider about one block so it flies free of the ground.
- Fire, fifth films, shown 2026-12-29 (wait for the owner's yes): Magna's Soul Chain Deathmatch (898 faces), Prison Kill Buckshot (1201), Exploding Buckshot (1367), Grand Slam (1578), Flame Rope Binding Formation (916), Flame-Lightning Explosive Cannon (1348), Gambler's Base Run (939); Salamander's Breath redone (893). Held back: Leo Palma (2115, paws look like hands), Theresia's Shining Flame Cross (2112, reads as candles). For all fire pages: less screen darkening, only a short moment at the hit. OPEN: Soul Chain's even split of mana is not in the mod; Base Run as a real four-tick run (both game changes, owner decides).
- Spatial, second films, shown 2026-12-29 (wait for the owner's yes): Langris' Archangel Destruction (1271 faces for five) and Auto-Guard (603); Valtos' Blackout (691) and Myriad Black (924 for five casts, user probable); Sacred Mana Domination (1604 for both places, shared dome). Held back: Archangel Shootdown (561, too small). When wiring: the server must announce each shot Auto-Guard removes; Shootdown needs the real length; Blackout as one drawing from the old place to the new one; the old rift prop hidden.
- Rule for all drafts from now on: screen darkening at most a quarter and at most 8 ticks at the hit. Earlier films that stay dark longer get this when they are built in.
- Slash, second films, shown 2026-12-29 (wait for the owner's yes): Jack's Final Slash (1673 faces), Adaptive Edge (931), Ripper Dash (1737), Forearm Blades (968), Death Scythe and Lunatic Slash refilmed; basic Rending Cut (931), Cross Slash (809), Crescent Salvo (1271), Razor Flurry (1212), Edge Guard (899), Severing Line (899). First films with the new light rule. When wiring: Adaptive Edge's damage is at the cast, the third stroke lands at tick 15.6 (owner decides); Ripper Dash starts at its tick 3; Edge Guard's thrown-back blow starts at a real hit.
- Storm, first films, shown 2026-12-29 (wait for the owner's yes): Kaiser's Area Helix (2260 faces, shared dome), Eye of the Storm (1785), Downburst (1925, looks like a mushroom cloud, shape is being redone). No named Storm user found; two pages are Kaiser Granvorka's, who uses Vortex Magic. OPEN QUESTION: move `kaiser_*` to the Vortex book? When wiring: Area Helix replaces the four effects sent today; Downburst needs the true radius and hurts at tick 0 while the picture lands at 4.
- Briar, first films, shown 2026-12-29 (wait for the owner's yes): Charlotte's Corpse-Hunting Briar Tree (2053 faces with three foes, leaner form 1963 with four), Queen of Briars (1544), Blue Rose Paradise (1596). The great rose is our own idea. Sword, rose, crown and gown made in Blender. OPEN QUESTIONS: `briar_prison` in the Plant book, locked to Charlotte, move here? Hide the server's root blocks under the tree? When wiring: vines start at the hand; a new effect for the foe held by blue roses; crown turns with the head, gown with the body.
- Shadow, second films, shown 2026-12-29 (wait for the owner's yes): Walpurgis Night (1909 faces with four foes), Unite Equus (1043), Felis (1167), Gallus (1199), Canis x Felis (1789), Canis x Equus (1690, pair not confirmed in the source); Canis and Shadow Travel touched up. When wiring: old worn overlays of Equus and Felis hidden; Walpurgis drawn once for 100 ticks, not on every pulse; the distance limit must also cover the worn pieces (up to 1800 faces a player).
- Spatial, basic pages, first round of 2026-12-29 NOT shown: idea (space folded like paper) is good, drawings too flat (76 to 196 faces); sent back together with Archangel Shootdown. When wiring: the server's `riftProp`, `gateProp`, the Spatial Cut shot and the four old gates of the Red Room must be hidden.
- Star, fourth films, shown 2026-12-29 (wait for the owner's yes): Yuno's black stars redone, now really black (Hasta 1294 faces, Flagellum 1647, Scutum 1111, Black Neverland 1649) and Star Conjunction stronger (804); basic Supernova (1070), Comet (717), Constellation (905), Starfall (932), Star Shield (1122, shared dome), Star Shot (387), Twinkle Dart (344). When wiring: Starfall one zone of 72 ticks at the start; Star Shield a zone that follows for 200 ticks; `HqStarPlain.java` next to `HqStar.java`.
- Thread, first films, shown 2026-12-29 (wait for the owner's yes): Vanessa's Rouge (970 faces, new yarn cat of 154 faces made in Blender, our own design), Dancing Doll (778), Arachne's Web (1284). OPEN QUESTIONS: may the new cat replace the mod's present Rouge cat; is the ultimate "Crimson Loom of Fate" Vanessa's or basic. Names not confirmed in a source: Arresting Dark Weave, Dancing Doll, Arachne's Web, Thread Trap. When wiring: a real mob keeps its own pose while it dances, unless changed; web pull 14 ticks after the server's damage (`PULL`); Rouge's thread should follow what was really turned aside; web is drawn for flat ground.
- Slash, last basic pages, shown 2026-12-29 (wait for the owner's yes): Blade Cyclone (1903), Reaper Field (1219), Parrying Blades (609; flick only when a shot is really taken, server takes three), Hamstring Cut (720). HELD BACK: ultimate Dimension-Cleaving Heaven (1865), the sky does not split, only a white strip.
- Mercury, second films, shown 2026-12-29 (wait for the owner's yes): Nozel's Silver Blade (498 faces), Silver Guardian (1646, shared dome), Silver Bullet (558), Silver Spear (604), Silver Shining Regal Spear (543); basic Quicksilver Pool (541), Silver Needles (208), Mercury Whip (285), Silver Skate (400), Silver Dome (1064, shared dome), Silver Shackles (677). Being touched up: Guardian's coat (reads as cracked stone, must read as metal). OPEN QUESTION: hide the mod's present Mercury armour while the Guardian's coat is worn? When wiring: Regal Spear one effect of 47 ticks that follows the hand (server resends every 2 ticks); Silver Dome is shown 60 ticks but guards 120; Shackles last as long as the hold.
- Briar, touch-up ordered 2026-12-29: Queen of Briars' rose dress is two loose clumps at the hips, must close into one gown; the whip stays in the hand after the strike.
- Spatial, basic pages second round, shown 2026-12-29 (wait for the owner's yes): Unopening Red Room (1230 faces, shared dome), Rift Burst (1233), Crevice Men (374), Spatial Cut (755), Rift Step (1434), Gate Swap (1096), Gate Strike (725) and Langris' Archangel Shootdown (662). Not drawn yet: Different Dimension Sphere, the ultimate. When wiring: Crevice Men needs the distance to the first foe hit; old `riftProp`, `gateProp`, Spatial Cut shot and the Red Room's four old gates hidden; new fields in the magic_kit sheet.
- Shadow, third films, shown 2026-12-29 (wait for the owner's yes): Nacht's Dark Hunting Ground (1650 faces, shared dome), Second Sight (846), Walgner's Call (1976 with three foes), Kids' Playground (578, name not confirmed), Dark Garden Invitation (1645 for both ends). HELD BACK: the first four basic pages (Shadow Needles, Grasping Hands, Shadow Slip, Umbral Shroud), too plain and nothing to see in first person. When wiring: body hidden/shown at the right tick (Dark Garden 5.5, Slip 4.6, Shroud drawn until 14); Walgner's burst centre is sent 0.4 too high.
- Mist, second films, shown 2026-12-29 (wait for the owner's yes): ultimate "The One in the Fog" (1818 faces; its raised fingers still look like beads, being touched up), Concealing Fog (520), Mist Prison redone with a hand of real mist (2037), Mist Veil (890), Mist Ambush (456). Fixed without showing again: Mist Doubles in first person, stripes off Ultimate Water's crown. HELD BACK: Condensed Mist Bullets, Mist Step, Dew Needles (too small and plain). When wiring: the ultimate needs one fixed direction and one wind-up of 140 ticks (server resends every 40); measure the cost of the big soft fog patches on a weak graphics card in the game.
- Mercury complete as drawings (20 pages), last films shown 2026-12-29 (wait for the owner's yes): ultimate Silver Tide Requiem (2221 faces, test its speed first), Liquid Metal Tide (1187), Silver Wing Barrage (1152), Silver Wave (582), Mercury Vortex (628), Toxic Quicksilver (339). Touched up and shown: Silver Guardian's coat (1646) and Queen of Briars' closed gown with the whip kept in the hand (2019). When wiring: the ultimate one picture for the whole wind-up, removable when the cast breaks; Silver Wave shown 22 ticks, Vortex 36; Wing Barrage's damage comes about two ticks before the feathers land at 13 blocks (left alone).
- Star complete as drawings (23 pages), last films shown 2026-12-29 (wait for the owner's yes): ultimate Stellar Rain of Ruin (2220 faces), Meteor Swarm (787), Star Beam (727), Stardust Field (1209), Star Chain (1522), Orbit Barrage (1460), Twinkle Dart's hit redone (343). When wiring: Meteor Swarm one zone of 70 ticks started 16 before the first strike, old falling rock off; ultimate two zones (wind-up told apart by length over 90 ticks, needs another sign if the config shortens it); Stardust one zone of 100 ticks; Star Chain one effect of 60 ticks, last 11 at once when the hold ends early.
- Pace, 2026-12-29 03:40 UTC: 267 page ids have a film of that name in the helpers' folders (Light and Ice use other file names and come on top), out of about 1,650 ids in the page lists, removed magics included.
- Fire, basic pages, shown 2026-12-29 (wait for the owner's yes): ultimate Crimson Sun Descent (1596 faces), Calderos (1616), Phoenix Flare (839), Combo Eruption (818), Fireball for everybody but Magna (352), Cinder Jab (385), Smoulder Veil (444). Fixed and shown: Leo Palma's lion paws (1699), Shining Flame Cross as one standing cross (854). When wiring: the ultimate needs one start for all 160 ticks (server resends every 40); Phoenix's model is drawn about 2 blocks above its real position today, the new drawing puts it on the crosshair (hit unchanged), tell the owner when it goes in. Excelitius Leonum and Crimson Lion King are drawn as plainer lions, because of their names.
- Briar, second films, shown 2026-12-29 (wait for the owner's yes): Charlotte's Scarlet Braided Spear (768 faces) and Rose Scent (1109; roses being made darker and fuller); basic Bleeding Thorn Wall (983; being lowered in the caster's own view), Thorn Reflect (677), Briar Leap (1252), Creeping Vines (1114 with three foes), Thorn Lash (297), Briar Strike (389). OPEN QUESTION: the wall's real root blocks (7 x 3) would show in the dip; make them invisible as for the tree? When wiring: two pictures the server does not send today (ground patch of Creeping Vines, prick on an attacker of Thorn Reflect); coat turns with the body; far end of the leap vine fixed in the world.
- Storm, second films, shown 2026-12-29 (wait for the owner's yes): Kaiser's Vortex Shield (1697 faces), Downburst with its new shape (2258), Thunderhead Strike (1472), Squall Front (1240), Storm Maelstrom (2160). Held back: Tempest Ring (1503, looks like a black tyre), Thundercloud (1104, only hangs there), Rain Curtain (934, too plain); all clouds get more light and shape. When wiring: Maelstrom and Ring need the true radius; Strike needs the foe's feet as origin; Vortex Shield replaces the effects sent today; the picture lands 2 to 5 ticks after the server's hit (timing not changed). CHECK FOR ALL MAGICS: the preview draws texture by texture in order of first use; wrong order gave clouds black outlines. Look whether the game draws in the same order.
- Shadow, plain pages, shown 2026-12-29 (wait for the owner's yes): ultimate Endless Night Banquet (2192 faces, shared dome), Shadow Prison (1466), Shadow Realm (1436, shared dome), Endless Night (953), Shadow Eruption (1185), Veil of Night (705), Doppelganger (1164), Shadow Double (599), Shadow Slip (847), Shadow Needles (2003), Umbral Shroud (565). Held back: Grasping Hands (1395, the hands are one black clump). First-person rim to be made thinner. When wiring: give `HqShadowPlain.wide/high` the player's real field of view; ultimate one zone of 110 ticks started 40 before the release; Needles need a message at the first bolt's hit; drawings of Slip, Doppelganger, Veil run longer than what the server sends; foes only sink and jerk in the film.
- Yami's last 17 Dark pages given to the Dark helper 2026-12-29, at the level of Dimension Slash version 4 (`src/EpicFilm.java`).
- Mist, third films, shown 2026-12-29 (wait for the owner's yes): ultimate The One in the Fog (1011 faces), Vapor Lance (1266), Mist Step (201), Steam Ball (524). Held back: Condensed Mist Bullets (1280, doubled clouds), Dew Needles (1641, small and in threes), Rolling Fog (309, looks like a carpet), Chilling Haze (341, looks like white ferns, too near to Ice), Morning Mist (314, a sun and no mist), Mist Cloak (182, a blob).
- Bubble, first films, shown 2026-12-29 (wait for the owner's yes): Paplo's Bubble Refresher (1238), Great Bubble (1011, shared dome), ultimate Million Bubble Prison (2194, shared dome). Only user found is Paplo Espuma, only one known spell; the look is our own. When wiring: both ultimates' wind-up as one picture; check the bubble ultimate's height; hide the small copies of Great Bubble the server sends for caught foes; `rows.txt` untried.
- Slash complete as drawings; ultimate Dimension-Cleaving Heaven redone (2247 faces, the sky splits at tick 140), shown 2026-12-29 (wait for the owner's yes). When wiring: rift is drawn 56 blocks out, a short view distance hides its ends.
- Thread, second films, shown 2026-12-29 (wait for the owner's yes): Vanessa's Arresting Dark Weave (789), Dancing Doll: Recall (538), Arachne's Web fixed (1384); basic Mending (687), Thread Whip (625), Red Thread (294). Rouge fixed (970, not shown again). Held back: Thread Trap (689, looks like a fence), Reinforcement (603, looks like a striped shirt). When wiring: Recall's server pull starts at the cast, the picture's at tick 8 (timing needs the owner's yes, else shift the drawing); Weave must stretch to the real hold; Thread Trap in three parts.
- Spatial complete as drawings (21 pages), last films shown 2026-12-29 (wait for the owner's yes): ultimate World's Edge Collapse (1924 faces), Different Dimension Sphere (1190, shared dome), Gate Strike with darker edges (725). When wiring: only the first of the ultimate's repeated wind-up effects may be drawn; pictures stop when the cast breaks.
- Gravity, first films, shown 2026-12-29 (wait for the owner's yes): Dante's Presence of the Demon King (876), Evil God's Pressure Craft (830), Gravity Singularity (870). No block of the world is changed, pits are drawn. When wiring: hide the old stone sword of Pressure Craft; foes kneel only in the film; pits need level ground. OPEN QUESTION: Gravity Singularity is Dante's spell, but everybody can get the page; make it Dante's own?
- Briar, third films, shown 2026-12-29 (wait for the owner's yes): fixed Rose Scent (1252 faces) and Bleeding Thorn Wall (967); Bramble Cage (785), Thorn Spike Row (475), Wild Rose Thicket (1789), Briar Whirl (459), Healing Rose (588), Rose Garden Bloom (1482). Held back: ultimate Thorn Empress Garden (2293, her head reads as a bundle of sticks from afar), Briar Garden (1063, a heap), Thorn Javelin (362, too small). When wiring: Garden, Cage and Thicket need one small extra packet each (root from the caster's feet); ultimate one picture of 262 ticks, removed when the cast breaks; Whirl needs a full body turn.
- Mist complete as drawings (16 pages); six redone pages shown 2026-12-29 (wait for the owner's yes): Mist Cloak (498 faces), Morning Mist (616), Chilling Haze (541), Rolling Fog (292), Condensed Mist Bullets (290), Dew Needles (374).
- Bubble, second films, shown 2026-12-29 (wait for the owner's yes): Great Bubble with fine soap bands (1029), Bubble Burst (1439, water column being lightened), Bubble Barrier (1150), Bubble Trap (882), Bubble Ride (206), Foam Blind (1575), Bubble Strike (327), Bubble Barrage (474). When wiring: Mist Bullets, Dew Needles and Bubble Barrage are ONE drawing for the whole volley, hide the server's separate shapes; Barrier's popped skin needs the page name; Bubble Burst one block higher; Mist Cloak's fade from the feet needs code. `ultimate_bubble` has about 10 faces to spare.
- World Tree, first films, shown 2026-12-29 (wait for the owner's yes): Vangeance's Budding of Yggdrasil (1904 faces), Great Tree Mistilteinn (2202), Magic Tree Descent (1803). Sorting: 8 pages Vangeance's, 14 basic. OPEN QUESTION: Budding's real tree of blocks stands in front of the new drawn tree and hides it; grow it inside the drawn trunk (1.55 of the radius) or leave it out while the new look is on? Mod differs from the source (not changed): Budding heals in the source, Dracaena crushes one target, Mistilteinn Blade is given to an ally. When wiring: threads to each foe add 110 to 150 faces each; Descent's real tree would look better grown at tick 6.
- Yami's Dark Magic, first six, shown 2026-12-29 (wait for the owner's yes; same ink, black fire and purple edge as Dimension Slash v4): Iai Slash (1337 faces), Avidya Slash (1269), Death Thrust (1970), Black Hole (1293), Black Moon (1823), Dimension Slash: Equinox (1978). Eleven pages open. FOR THE OWNER when wiring: damage lands at tick 0 today, the cuts are seen at 4.8 / 5 / 8.6 / 11, so either the hit waits for the cut or the wind-up is lost; Black Hole pulls to a spot up to 12 blocks away today but is drawn close to Yami as the owner asked, so the pull would move too. Needs a screen effect in the mod (split picture, one-blink ink picture, shake) with its own off switch because of the flash; server's effect times too short (34 / 32 / 36 / 46 ticks needed).
- Shadow complete as drawings: Grasping Hands redone (943, real open hands, shown 2026-12-29), thin first-person edges on eleven pages.
- Gravity, second films, shown 2026-12-29 (wait for the owner's yes): Dante's Presence of the Demon King with the new upper edge (876 faces), Heavy Infighting (207), Heavy Infighting: Gladiator (748); basic Gravity Well (309), Ground Slam (201), Lightened Step (275), Gravity Jab (141). Held back (look like loose blocks, not magic): Gravity Sphere, Crushing Weight, Weighted Blows. When wiring: both Infightings and Weighted Blows need `frontburst`; nobody can stand on Lightened Step's turf; the holes need level ground, check on slopes and water.
- Fire, last films, shown 2026-12-29 (wait for the owner's yes): Excelitius Leonum (2270 faces, four lions together), basic Ignis Columna (844). Held back: Crimson Lion King (fills the caster's whole view at the start, head and mane not readable). Without a drawing: `purgatory_cremation` (owner), `spirit_channeling` (not fire).
- Ash started: 6 pages Zora's, 14 basic. Ash Snare Trap (1037), Counter Trap Magic (1515), Revelation of the Cowardly (2099) held back: Zora's biting jaws look like a stone arch. QUESTION FOR THE OWNER later: who may see a hidden trap (everybody, or only Zora and allies)? When wiring: a waiting seal must end when its trap fires; Revelation needs the real traps' positions.
- Bubble complete as drawings; last films shown 2026-12-29 (wait for the owner's yes): Rainbow Cocoon (2006 faces), Bubble Bath (2154), Bubble Whirl (1166), Bubble Burst (924, milky now), Bubble Skin (239), Bubble Mines (359; 705 for five), Soap Slide (1702).
- Cotton, first films, shown 2026-12-29 (wait for the owner's yes): Charmy's Sleeping Sheep Strike (608), Sheep Cook (1561), Sheep Bondage (741); nine Blender models. Sorting: 5 pages Charmy's, 2 belong to Food Magic (`gluttons_banquet`, `gourmets_bite`), 12 basic. FOR THE OWNER when wiring: the drawn sheep is about 10 by 7 blocks, the server only hurts within 2.2 blocks; larger hit area or smaller sheep? Old sheep and cloud entities must be hidden on these pages.
- Storm, third films with the new painted cloud, shown 2026-12-29 (wait for the owner's yes): ultimate Heaven's Wrath Typhoon (2117 faces), Thundercloud (649), Tempest Ring (1622), Tempest Barrage (1521), Thunder Sphere (330), Squall Step (913), Storm Lance (454), Hailstone Volley (1059), Static Snap (683). Held back: Rain Curtain (1510, looks like striped cloth), Gust Jab (385). The seven older Storm films get the new cloud too. When wiring: the cloud picture's light sits in its alpha (own name at the end of the picture list); Rain Curtain's washed-aside arrows are only in the film, the server does not turn shots aside; Typhoon sends 80 of 130 wind-up ticks, reaches 50 blocks to each side and 11 to 17 up, roofs cut into it; Lance and Sphere are real projectiles, hide those.
- Briar complete as drawings (20 pages); last three shown 2026-12-29 (wait for the owner's yes): ultimate Thorn Empress Garden (2300 faces, at the limit), Briar Garden (1434), Thorn Javelin (458).
- Plant, first films, shown 2026-12-29 (wait for the owner's yes): Mimosa's Flower Princess Utopia (1652), Magic Flower Cannon (784), Dream-Healing Flower Cradle (1667). Sorting: 4 pages carry Mimosa's name, `guidepost` is Mimosa's too, `princess_healing_flower_garden` very likely; 14 basic; `briar_prison` fits Briar, `yggdrasil` fits World Tree (nothing moved, owner decides). When wiring: show the Cradle's garland (hidden today), Cannon 40 ticks and its burst 34, Briar Garden needs a grip burst on each held foe.
- Thread, third films with thicker silk, shown 2026-12-29 (wait for the owner's yes): ultimate Crimson Loom of Fate in rose silk without a cat (2075 faces), Thousand Threads (1991), Thread Cage (2143), Puppet Strings (1367), Razor Weave (1229), Thread Trap (1306) and Reinforcement (1885) redone, Tripwire Snare (1133), Silk Swing (810), Stitching Threads (1474), Thread Needle (490). The eight earlier pages were refilmed with the thicker threads. Held back: Thread Cocoon (2042), Crimson Loom (1047). When wiring: ultimate's blows at 160/170/180, loom 18 blocks ahead needs free space; Tripwire 5, Razor Weave 8.5, Crimson Loom 21 ticks later than the server's hit; Reinforcement needs the posed legs and the slim-arm model.
- Ash, Zora's six, shown 2026-12-29 (wait for the owner's yes), with real biting jaws: Ash Snare Trap (1185 faces), Counter Trap Magic (1626), Revelation of the Cowardly (2263), Mine Trap (1095), Pitfall Trap (560), Ash Absorbing Formation (1239). Weak: from the foe's side one sees the back of the jaws. FOR THE OWNER: do other players see waiting traps? Does a caught player see out between the teeth (my advice: yes)?
- Fire: Crimson Lion King redone (1316, own lion model `fire_king`), shown 2026-12-29. Fire is complete as drawings except the two pages waiting for the owner.
- Yami, second six, shown 2026-12-29 (wait for the owner's yes): Dark Cloaked Guard (1103 faces, the mod's own 17 `dark_arm_*` parts unchanged, only the ink is new), Black Blade (909), Deep Black Blade (1491), Avidya Wild Slash (1267), Dark Cloaked Crossing Slash (1379), Dark Cloaked Afterimage (1473). Repaired: Equinox (2030), Death Thrust (1970), Black Moon (2139), Black Hole (1223), Avidya Slash (1269), Shadow Slip (583). When wiring: the long blade stays on the sword for the whole buff (30 s / 20 s) and replaces the dark blade prop; Wild Slash takes the server's real directions and its 0,3..15 rhythm (cuts seen 4,7..19); the Guard's armour closes ~13 ticks later than today and needs a signal when it is taken off; Afterimage and Crossing Slash hit at tick 0, cuts seen at 5 and 4.6/9.
- Gravity, third films, shown 2026-12-29 (wait for the owner's yes): ultimate Collapse of the Star (777 faces), Weightless Burst, Anchor Weight, Falling Weight, Pressure Lane, Inward Pull, Featherfall; redone: Gravity Sphere, Weighted Blows. The basic pages share one mark now: grey-violet strokes pressed downwards. Held back: Crushing Weight (looks like a bristly fence). When wiring: only the first wind-up packet of the ultimate starts the picture, the star hangs 13 blocks ahead while the server's middle is the caster; Anchor stops when the foe is freed early.
- Plant, second films, shown 2026-12-29 (wait for the owner's yes): Mimosa's Princess-Healing Flower Robe (492 faces), Princess-Healing Flower Garden (1939), Guidepost (551); basic Dream World of a Hundred Flowers (768), Healing Bloom (573), Flower Sprite (233), Petal Storm (597), Ivy Barrier (492), Seed Bloom (305). Utopia, Cradle on yourself and Cannon touched up. Held back: Blossom Dress (leaves hang like a beard). When wiring: hide the old prop flower and creature; Robe follows the wearer and lasts 400 ticks; Ivy Barrier's drawing 240 like the real leaves; Guidepost from feet to feet; stop Seed Bloom's seed when the bolt lands.
- Thread complete as drawings (21 pages); Crimson Loom (1673 faces, deep red cloth) and Thread Cocoon (1981) redone and shown 2026-12-29 (wait for the owner's yes). `HqThread` needs its own picture `tex/magic_own_draft.png` now.
- Cherry Blossom, first films, shown 2026-12-29 (wait for the owner's yes): Kirsch Vermillion's Magic Cherry Blossom Blizzard (1705), Dance of 100 Million Cherry Blossoms (1450), Clones of the Beautiful Me (1205). Sorting: these 3 are Kirsch's by Japanese Wikipedia, 16 basic; no picture of the spells could be opened, so shapes and poses are ours; the great fan comes from our own page text. FOR THE OWNER: `beautifying_bloom`, `blossom_blessing`, `scent_of_spring` are close to Plant. When wiring: the clones run 240 ticks on the server, the film 134; stretch the middle part.
- Cotton, second films, shown 2026-12-29 (wait for the owner's yes): Charmy's Cotton Cloud (491 faces), Sleeping Sheep Strike (620) and Sheep Bondage (777) with the new sheep face; basic Sheep Stampede (1484), Sleepy Sheep Parade (919), Wool Wall (472), Cotton Candy Snack (220), Warm Wool Blanket (345), Drowsy Wool Mist (173), Cotton Spring (294), Cotton Meadow (449), Lamb Charge (227), Cotton Ball Toss (158). Held back: ultimate Cloud Sheep Dreamland and Fluffy Sheep Cushion (look like hay, not white wool; the ultimate also fills the view), Wool Volley. When wiring: one cast draws all five shots of Wool Volley and Parade; Cotton Cloud hangs on the ridden cloud for 300 ticks and the old cloud is hidden; Wool Wall stands round real blocks (flicker?).
- Yami's Dark Magic complete as drawings (17 pages); last five shown 2026-12-29 (wait for the owner's yes): Black Blade Shadow Strike (1913 faces), Crescent Barrage (1017), Dusk (1586), Black Cocoon (1437), Avidya Blunt Strike (975); Afterimage (1883) and Black Moon (2187) repaired. When wiring: Shadow Strike hits and moves at tick 0, cut seen at 9.6; Blunt Strike 6.2; Barrage's five leave 9.6-14.2; the jump must be shown as a run of ~3 ticks; Cocoon needs a signal when hit; real foe positions for Barrage, Dusk, Blunt Strike, Shadow Strike. After the shared files changed, nine older Yami films were not checked again. FOR THE OWNER: Shadow Strike's hit happens behind the player's back; turn the player round?
- World Tree, second films, shown 2026-12-29 (wait for the owner's yes): Vangeance's Spirit Light Tree (1591 faces), Dracaena Formation (1061), Mistilteinn Seed (1206), Magic Warding Ash (1017), Mistilteinn Blade (1169); basic Canopy Shelter (797), Root Bind (561), Root Spring (335), Branch Sweep (233), Sapling Lance (217), Mana Root Sip (160). Held back: Mistilteinn Thorn Barrage (too small and messy). The old bark is warmer and mossy now; the first three films still show the grey one. When wiring: Warding Ash needs one small server message per swallowed shot; Thorn Barrage's four darts leave on one line; Root Bind's real root blocks stay 100 ticks although the foe is free at 50; Canopy Shelter stays where it was cast.
- Plant complete as drawings (without `briar_prison` and `yggdrasil`, which the owner has to sort); last ones shown 2026-12-29 (wait for the owner's yes): ultimate Forest of the World (2111 faces), Wisteria Ward (1082), Lullaby Blossom (385), Sunflower Beam (262), Magic Flower Bullet (178), Bloom Leap (659), Pollen Puff (168), Blossom Dress redone (453, ends in the mod's own Blossom armour). When wiring: the armour has to arrive at ticks 18-25; the ultimate is one effect from the start of the cast; Bloom Leap's landing needs its own mark.
- Explosion, first films, shown 2026-12-29 (wait for the owner's yes): Megaton Crater (931), Delayed Charge (579), Chain Detonation (476). No Black Clover character with this attribute found; all 16 pages stay basic. When wiring: Delayed Charge's waiting circle and the caster's own circle have the same name (draw only where the power is above 2, or an own shape) - must not go in without that check; the flash needs a setting; Megaton's damage at 0, picture 1.9.
- Gravity complete as drawings (19 pages): Crushing Weight redone (764), shown 2026-12-29. The foes sink with the plate only in the film.
- Storm complete as drawings except Gust Jab (its white outline looks like a selection frame); shown 2026-12-29 (wait for the owner's yes): Rain Curtain redone (714 faces), Eye of the Storm (1571), Downburst (2038), Storm Maelstrom (1928), Thunderhead Strike (1176), Squall Front (970), all with the new cloud.
- Vortex, first films, shown 2026-12-29 (wait for the owner's yes): ultimate Maelstrom Abyss (2297 faces, almost at the limit), Great Vortex (1541), Spiral Lance (1634). Sorting: Kaiser Granvorka is the only known user, no page name is canon, all 16 basic; `kaiser_area_helix` and `vortex_shield` lie in the Storm book (owner decides). When wiring: Great Vortex walks inside the drawing, anchor it where it was cast; the Abyss only looks like a hole on level ground.
- Cotton complete as drawings; last ones shown 2026-12-29 (wait for the owner's yes): ultimate Cloud Sheep Dreamland (1613 faces), Fluffy Sheep Cushion (687), Wool Volley (188). All wool is one step whiter in the shared sheet.
- Food, first films, shown 2026-12-29 (wait for the owner's yes): ultimate Grand Banquet of Ruin (1880), Glutton's Banquet (1219). Held back: Giant Fork (too small, unclear at the end). Sorting: Charmy's 6 (Glutton's Banquet, ultimate, Mana Munch, Midnight Feast, Silver Platter, Hearty Meal), basic 11; only Glutton's Banquet and Glutton's Banquet Cook are names from the story. When wiring: the ultimate's wind-up needs one picture of 190 ticks, the broth is flat and cuts through slopes, the banquet keeps the direction it was cast in.
- Cherry Blossom, basic pages 1, shown 2026-12-29 (wait for the owner's yes): Petal Step (787 faces), Razor Petal Stream (784), Blossom Snare (790), Petal Fan (1130), Sakura Strike (443), Blossom Blessing (792). Held back: Beautifying Bloom (the mirrored tree reads as a bush lying down), Petal Veil (bare angular crown). Kirsch's three got small corrections (rounder blossoms, wider clone circle, thinner blizzard). When wiring: Petal Fan's server hit at once, the surf needs up to 11 ticks; Petal Step's cuts belong on each foe really hit; Blessing's blows must follow the real ones; Snare's opening must follow the real end (bosses 20 ticks).
- Curse, first films, shown 2026-12-29 (wait for the owner's yes): Withering Hex (2147 faces), Gordon's Curse-Worker's Neighbor (1714). Held back: Curse Epidemic (the strips read as paper banners, too near the paper seals). Main risk when wiring: the writing on the skin has to follow real bodies.
- For the owner to decide (Curse): pages that are in two books (Aufwachen Dachs, Neighbor, Dwelling of the Poison Cloud also in Poison; the ash formation also in Ash, where it is kept for Zora; Sekke Poison Lizard also in Bronze): one look for both? Ultra Giant Bull suits Henry's Recombination Magic. Curse Warding lays curses in the story, three of our pages protect against them: keep both meanings?
- Ash, basic pages 1, shown 2026-12-29 (wait for the owner's yes): Ash Soldiers (601 faces for both), Ash Step (667), Ash Lash (643), Ash Shroud (308, becomes the mod's own ash armour), Ash Bullets (416). Held back: Ash Cloud (lumps like cauliflower), Cursed Ash (too quiet). Zora's jaws have a back now. When wiring: each soldier needs its state (walks, foe near, just struck), known on the client already; Ash Bullets: one coal per bolt, since the server scatters them; end the waiting heap when the trap springs; model sheet 1024x1024.
- Poison Plant, first nine pages, shown 2026-12-29 (wait for the owner's yes): Toxic Garden (2055 faces), Burrowing Venom Vine (987), Trap Maw (699), Pitcher Swallow (826), Miasma Bloom (1155), Venomflora Armor (378, ends in the mod's own armour), Antivenom Graft (828), Venom Thorn (296), Spore Burst (1120). User in the story: Digit Taliss; Toxic Garden matches the one named spell found (ja.wikipedia). When wiring: hide the old bloom and trap props; armour pieces at ticks 13-20; cast circle and armour shimmer need their own marks; Toxic Garden is near the face limit.
- For the owner to decide (Poison Plant): the mod's Venomflora armour is bright neon green and clashes with the new violet look; recolour it?
- Vortex 2, shown 2026-12-29 (wait for the owner's yes): Spiral Gale (1341 faces), Maelstrom Core (1733), Vortex Shot (679), Whirlpool (1261), Vortex Step (1158), Vortex Mantle (935), Eddy Bolt (868). Spiral Lance now lies slanted (1569), Maelstrom Abyss without dune peaks (2127). Storm complete as drawings with Gust Jab redone (1863). When wiring: Whirlpool and Abyss only on level ground; Vortex Shot and Eddy Bolt need the true distance to the hit; hide the old prop VORTEX_1; Spiral Gale 18 and Vortex Step 16 ticks drawn, server sends 14 and 12.
- Food 2, shown 2026-12-29 (wait for the owner's yes): Midnight Feast (2120 faces), Mana Munch (491), Silver Platter (1262), Hearty Meal (1064), Giant Fork redone (248), and the two food pages of the Cotton book: Glutton's Banquet short form (493), Gourmet's Bite (614). The ultimate's pot has a floor now and is swallowed at the end. When wiring: Cotton's two pages are drawn by HqFood; steam needs tex/magic_own_draft.png; table, pot and runners are for flat ground; Hearty Meal costs about 180 faces per healed friend.
- Explosion 2, shown 2026-12-29 (wait for the owner's yes): ultimate Dawn Detonation (878 faces), Grand Explosion (564), Carpet Blast (862), Volatile Ground (472), Shockwave Ring (684), Cluster Bomb (528), Heat Sphere (180), Flash Bang (418), Blast Leap (484), Blast Step (198), Burst Shot (76). Held back: Blast Ward (charges strapped round the body: not a look for this mod, redone as something that floats round the caster), Powder Burst (brown lumps fill the view). When wiring: Burst Shot and Heat Sphere have no server picture; the ultimate keeps the direction of its first tick and must stop when the cast breaks; `HqExplosion.flash` needs the player's setting.
- Poison Plant complete as drawings (16 pages); last seven shown 2026-12-29 (wait for the owner's yes): ultimate Venom Bloom (2164 faces), Foxglove Seize (1728), Hemlock Haze (1536), Venom Pod Burst (699), Toxic Thorn Volley (578), Nightshade Dart (623), Stinging Nettle Whip (377). When wiring: Venom Bloom and Hemlock Haze are one continuous effect each (hide the repeated ones), Venom Bloom needs the caster's direction and a clean end when the cast breaks; one more visual message per cast for Thorn Volley, Pod Burst, Foxglove, Hemlock; Antivenom one per healed friend, at most six.
- Magma 1, shown 2026-12-29 (wait for the owner's yes): ultimate Planet's Core Eruption (1810 faces), Eruption (2064), Magma Pool (1051). No user of magma or lava magic found in the story, so all 16 pages are basic with one look. When wiring: three new pictures (crust, melt, rock sheet) must count as "firm" or the magma turns see-through; Eruption is drawn for 36 ticks while the server sends 18; level ground expected.
- Vortex 3, shown 2026-12-29 (wait for the owner's yes): Undertow (1286 faces), Maelstrom Ring (1351), Cyclone Lance (1208), Swirl Kick (733). Held back: Whirlpool Snare (outline of a fir tree), Centrifuge (hardly visible in first person).
- World Tree complete as drawings (22 pages); last ones shown 2026-12-29 (wait for the owner's yes): ultimate Yggdrasil Awakening (2291 faces), World Tree Awakening (1112), Great Root Eruption (1421), Mana-Drinking Field (772), Heartroot Mending (512), Warding Root Net (623), Living Root Wall (734), Mistilteinn Thorn Barrage redone (209). When wiring: the ultimate's wind-up needs its real length and radius 19, and the server's repeats every 40 ticks must not start new pictures; Budding with five foes reaches 2648 faces over several drawings. For the owner: the Mana-Drinking Field follows the caster on the server but the drawing stays where it was cast.
- Blood 1, shown 2026-12-29 (wait for the owner's yes): Red Beast (Vanica, 1332 faces); Scaffold of Fresh Blood (Witch Queen, 1730, 2000 with six foes), Curse-Breaking Blood Cocoon (Witch Queen, 816); basic Crimson Rain (1140), Blood Pact (938), Blood Whip (369). Held back: Lifeblood Scythe (the scythe can hardly be seen), Blood Bullet (runs down the foe like bleeding). Whose spell (ja.wikipedia): Vanica = Red Beast, Herd of Red Beasts; Witch Queen = Scaffold, Cocoon, Puppet Bloodflow; Scythe and Blood Spikes not confirmed; the rest basic. When wiring: Scaffold one visual per held foe, at most six; the page only slows, so a foe who walks off leaves an empty frame; Crimson Rain's first volley lands at tick 4 while damage comes at 0. For the owner: may the caster walk and fight inside the Cocoon?
- Curse 2, shown 2026-12-29 (wait for the owner's yes): Effigy Curse (1520 faces), Joyful Destructive Ash (Catherine, 1171), Ash Absorbing Formation (Catherine, 1346), Aufwachen Dachs (1542, caster not confirmed), Sekke's Poison Lizard (1280), Curse Epidemic redone (2107), Withering Hex (1848) and Curse-Worker's Neighbor (1844) with changed letters (these two replace the first films). Held back: Dwelling of the Poison Cloud (brown lumps fill the view). When wiring: Lizard and Ash Absorbing Formation need one effect that follows instead of a new picture every 3 / 20 ticks; Badgers one effect for all bolts; Joyful Ash's second blast is drawn at tick 31.5 for a 9-block throw; Effigy's damage comes at once, the stab at tick 7; check in the game how the see-through cloth is sorted.
- Food complete as drawings (19 pages); the ten basic ones shown 2026-12-29 (wait for the owner's yes): Banquet Table (1196 faces), Syrup Flood (484), Rotten Feast (339), Spice Burst (262), Starving Rush (228), Carving Cleave (176), Full Stomach (153), Restoring Plate (138), Food Strike (95), Pie Barrage (77 per pie). When wiring: four rows turn a server power back into a size (food_strike x2; restoring_plate, spice_burst, syrup_flood x3), not tried yet; Syrup Flood: draw only the first of the pictures renewed every 10 ticks, 80 ticks long; level ground for table, ham and syrup.
- Asta 1, shown 2026-12-29 (wait for the owner's yes): Black Divider (238 faces), Black Hurricane (370), Infinite Slash (259). When wiring: the held sword's position every frame and the body poses are needed; the server must send an effect where a spell is cut (today nothing); Black Hurricane one zone that follows the player instead of eight slashes; damage at tick 0, blade in the middle at 4.3 (Divider) and about 2 (Infinite Slash).
- FOR THE OWNER, Asta's pages (sources: comicbook.com, cbr.com, ja.wikipedia, epicdope; text only). Not found in the story: Dispelling Thrust, Black Sweep, Black Guard, Null Zone. In doubt: Flight (sources: Asta rides the Demon-Slayer, not the Demon-Dweller), Black Slash Barrage (name not found), Magic-Negating Barrier (no barrier found), Infinite Slash (only the Equinox found by name). None of these is changed or removed without a yes. Also: should Black Hurricane need a greatsword in hand (today it needs none)?
- Explosion complete as drawings (16 pages); Blast Ward (204 faces, seven floating cores, nothing worn) and Powder Burst (283) redone, shown 2026-12-29. When wiring: the server has to say which core goes off.
- REJECTED BY THE OWNER 2026-12-29 (see below), do not wire: Sealing 1, shown 2026-12-29: Secre's Inverse Release (427 faces), Closing Gate (673), Grand Seal of Ages (1618); paper seals: Sealing Stamp (179). The six approved looks are untouched.
- REJECTED BY THE OWNER 2026-12-29 (see the feedback section below), do not wire: Sealing, the split shown to the owner 2026-12-29: Secre = Inverse Release, Closing Gate, Grand Seal of Ages, Sealing Needles, Rune Lattice, Sigil Field, Pillars of Seal; paper seals = Sealing Stamp, Ward Mark, Protective Seal, Sigil Burst. Stamp, Ward Mark and Protective Seal are in Secre's own grimoire today. Settled already: players pick the seal colour (`/sealcolor`), so Secre's new pages must follow it. When wiring: level ground for walls and slabs; Closing Gate's hit comes at tick 0, the slam at tick 7; the ultimate's wind-up sent once for 210 ticks; the stamp must stop at the hit.
- Magma 2, shown 2026-12-29 (wait for the owner's yes): Obsidian Crust (1491 faces), Lava Whip (884), Ember Splash (881), Volcanic Bomb (872), Lava Lance (869), Magma Bullet (717), Molten Stride (712); the ultimate (2174) and Eruption (2224) got finer stone. When wiring: Obsidian Crust needs the new figure file `obsidian_skin.txt`, narrower pieces for slim arms and a setting for the splinters in first person.
- Vortex complete as drawings (16 pages); Whirlpool Snare (1109) and Centrifuge (1637) redone, shown 2026-12-29. For the owner: Centrifuge's push comes at once, the picture lets go at tick 8.8.
- Blood complete as drawings (18 pages), shown 2026-12-29 (wait for the owner's yes): Herd of Red Beasts (2106 faces), Crimson Sea Reaping (1818), Scaffold (1663, smaller), Sanguine Eruption (1482), Crimson Rain (1308), Crimson Thorn Sigil (1184), Hemorrhage (1143), Jets of Blood (880), Blood Frenzy (702), Puppet Bloodflow (640), Blood Spikes (630), Blood Surge (628), Lifeblood Scythe (543, redone), Blood Bullet (358, redone). Owners in the story: both Red Beasts = Vanica; Scaffold, Cocoon, Puppet Bloodflow = the Witch Queen; the rest not confirmed. When wiring: Scythe's and Hemorrhage's damage comes at tick 0, the picture about 4 ticks later; Blood Frenzy's claws must follow the hands; Puppet Bloodflow's threads follow caster and foe; herd and ultimate are one zone each and hide today's effects.
- Cherry Blossom complete as drawings (19 pages), shown 2026-12-29 (wait for the owner's yes): Everlasting Sakura Grove (2262 faces), Ten Thousand Petals (2261), Petal Veil (2248, redone as a weeping cherry), Beautifying Bloom (1783, redone), Scent of Spring (1279), Sakura Lance (1008), Petal Cyclone (948), Blossom Spring (926), Falling Petal Rain (752), Petal Burst (655). For the owner: the Grove's four real block trees stand where the drawn ones stand, only one of the two can stay. When wiring: Petal Burst's damage at tick 0, the blossom open at tick 5; Blossom Spring's landing drawn at the player; Scent of Spring needs the healed friends' places; the ultimate's `BLOW` follows the wind-up.
- Sword work still open: `ripper_cut` not drawn (Jack's Slash); the five Sword Summoning pages wait for the owner's yes to the split.

## Owner feedback 2026-12-29 (stands above everything older in this file)

- RULE: the main spells follow the character and how the magic works in Black Clover; extra pages may be our own idea in the same language. No named spell is drawn without looking at real pictures first (study only, never committed).
- RULE: no worn armour, coat, cape, wings or back piece on the caster unless the anime shows that character with it. Ash gets none (Ash Shroud's armour goes; what the page does instead is still to be proposed).
- Sealing: the paper seals, gates and stamps are rejected. Back to the orbs and cubes; add crack-like sigils on bodies. What the anime shows (episode 118): the hands frame the target, a clear glass cube with thin blue edges closes round it, tips onto its corner, turns grey, rings of white-blue signs open round it; opening and healing send glowing cracks with right-angled turns over the body. The six approved looks stay.
- Curse: liked, the markings on bodies and the marked hand that absorbs above all. Grey bands become bandages with black, red and gold runes; the cape goes; the lizard in the Curse book is now "Cursed Lizard" (page id unchanged), Sekke's Poison Lizard stays in the Bronze book.
- Blood: the look is liked, but it must be the Witch Queen's magic (scaffold, puppet, cocoon, scythe as in the anime: glowing red veins, red dome, red motes).
- Cotton = the sheep that cook and all the fun things (Charmy starts with it). Food = eats and absorbs the magic thrown at you, gives buffs and mana regeneration (Charmy learns it later).
- World Tree: looks good; adjust the art style to William Vangeance's.
- Ash: Zora's trap sigils that swallow a spell and send it back about twice as strong are the core.
- Cherry Blossom: Kirsch (Mimosa's brother); illusions first, attacks may stay beside them.
- Function changes from this (moving pages between Food and Cotton, Ash absorbing and doubling, clones that draw attacks) come as a short table for the owner's yes first; damage and timing unchanged until then.
- Open: Sekke has no character set, so his Poison Lizard can not be reserved for him yet; locking it now would take it from everybody.
- Later the same day, the owner on Yami: Dimension Slash (version 4) is top tier, the last Yami video (Shadow Strike, Crescent Barrage, Dusk, Black Cocoon, Blunt Strike) is low quality beside it. Cause: the lead's own rule that the sky stays bright; withdrawn for Yami, Asta, big sword cuts and ultimates. All five are redone at the level of Dimension Slash, the twelve earlier ones checked.
- Read as Cotton: looks good, but does not work as in the anime. Keep the look, propose the behaviour.
- Crimson Lion King: rejected (box animal with fire stuck on). Redo as a lion made of flame; list every other creature with the same fault.
- Ash, Zora's six (first video): liked, keep them. Traps are placed once and then react by themselves when stepped on, attacked or hit by a spell, without the spell staying in the slot. Code today (read, not played): laid once and independent of the slot, but Pitfall and Mine wait only 5 s, Snare 8 s, Counter Trap 10 s and moves with the caster, the one under Ash Cloud 30 s; only Counter Trap reacts to spells. New waiting time and number per player: asked, wait for the owner's yes.
- Thread: pure red like Vanessa's, not pink; Rouge and the Red Thread of Fate as in episode 64 (the world turns flat red with black silhouettes when fate changes; the cat unravels and winds itself together again); the owner's own cat model is upgraded, no new yarn cat; Crimson Loom and Crimson Loom of Fate are the mod's own ideas and lose the cloth look.
- For all magics: cooler and more 3D, no flat sheets or sticks as the main thing.
- SPACE CUTS: every Dimension Slash and anything alike in Slash, Sword, Anti-Magic, Yami's Dark and all of Spatial must look as if space and time split and bend, with a short colour switch of the screen and back, as in the anime. One shared effect, draft `drafts/magic_epic/SpaceCut.java.txt` (cut + lens, four palettes). When wiring it becomes one screen shader with a client setting to turn it off (flashing), for the caster and viewers near by, one at a time.
- TWO VERSIONS: characters cast through their own weapon (Yami's katana, Charlotte's sword whose blade turns into thorny vines, a whip), the normal version by hand.
- STAR: all of it rejected, the stars themselves first (flat, outlined, no glow). Replaces the older "Star looks good". Light is drawn as light: no black outlines on light, stars, fire, lightning, energy.
- NACHT: Shadow Magic rejected; the four devils (Gimodelo, Slotos, Plumede, Walgner) and what each lets Nacht do must carry it.
- SPELL ARMOUR: a temporary real armour over the worn one, like the Djinn equip, for a limited time, much longer with a mastered grimoire. Today (`armour_policy.json`, `ArmourState`): 9 magics have an armour page of their own (Flame, Water, Mercury, Earth, Lightning, Dark, Beast, Corundum; forms for Wind, Shadow, Anti-Magic); it adds to the worn armour, has no time limit and ends when the mana runs out. Times: asked, wait for the owner's yes.
- ROUGE is a very strong spell that lasts long and is only won from the Witch Queen in the Witches' Forest after a cinematic fight: 15% for a normal Thread user, 30% for the bearer of Vanessa's grimoire (final numbers, owner). Model: the owner's first cube cat (`RougeCatModel`), upgraded; not the person-shaped remodel (`arc_rouge`), not the yarn cat.
- CHARACTER GRIMOIRES ARE ONE OF ONE for every magic: once a player has one, nobody else can get it; the basic version stays open to all. Anti-Magic has no basic version (Asta only). Today only boss drops (Charter) and Zagred's book are locked per world; other character grimoires come only from the creative tab and admin commands.
- ARMOUR QUALITY: Nacht's forms, all Spirit Dives and every spell armour reach the quality of the newer armours (Djinn, outfits).
- ALL MAGICS: "triple A Souls like quality".
- WIND is liked very much ("actually looks so OP") and is now the bar for all magics; every film is compared with it and with the anime before it is shown.
- NACHT: Canis "semi looks good, could look way better": keep the base, raise it a lot; the same for all other forms.
- AUTO-GUARD spells: below mastery only when in the slot and cast; mastered: 50% chance to go up by themselves when an attack lands. Every such page says in its text what it does at which mastery. (in work)
- STATUS EFFECTS: magics give fitting ones, Tensura's own where they exist (space damage that stops healing past a point) and custom ones of ours. Table first, then the owner's yes for the numbers.
- Curse's lizard renamed "Cursed Lizard" (same page id); Sekke's Poison Lizard belongs to Sekke's grimoire.
- SLASHES (all magics): real anime slashes drawn along the swing, never a flat picture hanging in the air ("Not like PNGs just pasted in the air").
- STAY CLOSE to how a magic works and to its character's spells; extra spells may exist but must not stray. No domes without a source. Mirror = Gauche: rays, bounced rays, throwing back, the double. Glass Garb is the mod's own (no source): on the list for the owner, not removed.
- SPATIAL GATES rejected: real gates that split and bend space and time to open.
- "A lot of the spells look amazing"; the ones that stray too far from the character's magic get fixed. LIQUIDS must look and move like liquid (stylised, not realistic). FUEGOLEON'S FIRE rejected, all of it again; SALAMANDER small and big rebuilt to the quality of Veldanava's dragon (rule 29).
- COMPOUND MAGIC PACTS (new, owner): two players whose magics have a common spell (Mirror + Eye = Reflect Iris and the others) are asked in chat whether they want a pact; with it they can cast the compound spells while they are within a range that depends on the magics. List of all pairs first (`compound_magic.md`), then the system.
- EVERY MAGIC LOOKS LIKE WHAT IT IS: light like (bending) light, shadow like dark shadows, water like water, and so on (owner). First rule for all drawings.
- ARMOUR FORMS such as Yuno's Spirit of Zephyr and Boreas must be real armour equips that last a while, unless the anime says otherwise (then the story's limit wins). Today Spirit of Zephyr is a 30 second wind effect round the player, not a worn form of its own.
- All 143 films checked against Wind: `film_check.md`.
- SPIRITS (owner, 29 Dec): characters with a spirit have none of its spells, summons or forms until they have really acquired the spirit. Ways: the Tensura way, or a scroll from a cleared dungeon of the mod (10% chance, a random one of four; each spirit its own scroll). Found: Sylph, Undine and Salamander appear for whoever holds the character's book, Gnome for whoever has the Earth book; no check of the spirit. Being built.
- YUNO'S SPIRITS (owner): weapons must match the anime, all green in different hues, armour and weapons half solid and half glowing wind.
- LIGHTNING (owner): Raging Lightning looks like real lightning and stays; Chain Lightning, Thunder Arrow and Static Aegis look weird and get redone, the rest of the book is compared with the anime page by page.
- SIZE (owner): good looking, but the mod must not grow absurdly; release 7.89.0 is 431 MB. New magic is drawn by code and reuses pictures.
- APPROVED (owner, 29 Dec): spell armour 3 minutes, 15 when mastered (limits from the anime win); Ash traps wait 5 minutes, react on their own, 3 per player, damage unchanged.
- SEALING redrawn after Secre: Inverse Release, Grand Seal of Ages (ultimate), Closing Gate, Sealing Stamp; the approved Seal once as today and once with crack sigils to choose. Drawings only. `previews/epic_sealing_2.mp4`.
- SEAL (owner, 29 Dec): the approved Seal WITH crack sigils on the body. In the game the cracks must be a layer on the target's own model, so they turn and walk with it.
- SEALING (owner, 29 Dec): the new look is good. The ultimate (Grand Seal of Ages) changes: it closes round whoever the caster faces (or the area in front), one box that crushes again and again as Secre does, each crush adds a layer at another angle, shrinks what is inside and tries to kill it. HARD LIMIT of the owner: at most three cubes, three rings / spirals, three chains, for the server's sake. Today: centred on the caster, control only, damage 14. New damage needs the owner's yes.
- REPLACED (owner's numbers, 29 Dec): what the Sealing ultimate does (`SealCrush`, `SealCrushRules`): closes on the faced target, three crushes 8 / 14 / 32, shrinks, ends a foe under 20 percent (never boss or player). KEPT: page id, gate, wind-up, mana, cooldown; `ultimate.sealingCrush = false` = the old spell. Admin: `/multiverse ultimatetest <page id> [ticks]`. The new picture (cubes, rings, chains) is still a drawing; the game shows the old seal effects on the target until it is installed.

## Mastered guards go up by themselves (`book/guard/`)
- **NEW:** at 75% mastery of the grimoire (the mod's threshold, `masteryFrac >= 0.75`) a guard page has a 50% chance to be cast by itself when a blow or shot of a foe is about to land, also out of the slot. Normal mana, cooldown and mastery points. The grimoire must be summoned, as for any cast.
- One roll per attack, then 3 seconds without a roll (won or lost), so many small hits are one roll. A shot that wakes a shot-stopping guard is stopped as well; a blow meets the guard's own protection. With two ready guards the one made for that attack goes first.
- **The list and everything sorted out of it:** `data/anime_multiverse/auto_guards.json` (77 guards; walls and zones, armour pages, spirit forms, traps, Anti-Magic, once-a-day pages and non-guards are named under `left_out`).
- **Text:** the Codex, the Four Kingdoms menu and the "new page" message add one line with the rule and the player's own mastery.
- **Settings** (`autoguard-server.toml`): `enabled` (false = the old way), `chance`, `masteryNeeded`. **Admin:** `/multiverse autoguard force|test <player>`. Self-test `autoguard.list`.
- **Cost:** nothing per tick. At most one look through one book's pages every 3 seconds per player who is being hit (a player whose guards are all recharging is looked at once per hit). No new packets.

## Spirit Scroll icons (29 Dec)
- NEW: four 32 px icons (Sylph, Undine, Salamander, Gnome), own designs, painted by `tools/grimoire_revamp/spirit_scrolls/paint.py <out dir>`; preview `previews/spirit_scrolls.png`. They replace the helper's recoloured placeholders when the spirit change is merged. Not seen in the game yet.

## The four spirits have to be won (`spirithold/`)
- **NEW rule:** Sylph, Undine, Salamander and Gnome answer only a player who really holds them. One server check, `SpiritHold.held`: the spirit's slot is theirs; or, while the slot is free, the bond on record or a Tensura spirit of the element (any level). A spirit that chose somebody else answers nobody else.
- **It gates:** the summon (key, spirit pages, command), the big forms, casting through the spirit, Spirit Dive and Spirit Burst, and these pages in every grimoire that has them: Wind `sylphs_breath`, `spirit_storm`, `spirits_hushed_dance`, `liable_tempest`, `spirit_of_zephyr`, `spirit_of_boreas`, `spirit_of_euros`, `spirit_of_notos`, `saint_spirit_of_zephyr`; Fire `salamanders_breath`. Water and Earth have no page of their own that belongs to the spirit (Gnome Plate is a plain guard page with that name, left open).
- **Losing the spirit** shuts the pages within a second and ends the summon; the unlock is remembered and comes back with the spirit. Holders of a slot or a bond keep everything.
- **Shut pages** are listed in the Codex with how to get the spirit in front of the text, and are called "Sealed Page (Sylph)" in the slot.
- **Fuegoleon's flaming arm** comes from the Salamander in the sources and `FuegoleonArm` already asks for it, so nothing was locked there.
- **NEW: four Spirit Scrolls** (`spirit_scroll_*`), one per spirit, tradeable, refused and kept when the spirit is taken, already yours, or you hold another bond. Same result as the first Spirit Dive, without the Spirit Charm. TEMPORARY ICONS: the old spirit scroll recoloured; real art to come.
- **The drop:** one 10% roll per cleared dungeon, then an even pick of the four, dropped at the altar. Cleared = the Guardian of a Mega Dungeon sector (`GuardianAltarBlockEntity.finish`) or the Peak boss of the Labyrinth (`PeakAltarBlockEntity.finish`). Not included: Decennial bosses, Rift Pockets, lockdown rooms, the Crucible vault, the realms, the arena (none of them ends a dungeon run).
- **Fixed on the way:** `GrimoireBook.hasSpirit` ignored a LESSER spirit (the first level has number 0), so such a player could not dive.
- **Settings** (`spirits-server.toml`): `needTheSpirit` (false = the grimoire alone is enough, the old way), `scrollChance`. **Admin:** `/multiverse spirit holders | scroll <player> <spirit> | take <player> <spirit> | droproll [force]`. Self-tests `spirithold.rules`, `spirithold.gate`.
- **Cost:** per player once a second four map look-ups; the grimoire is synced only when an answer changes. At most one item entity per cleared dungeon.

## Spell armours are temporary, and a mastered grimoire keeps them longer (`book/ArmourTimes`)
- **NEW rule:** a spell armour lasts **3 minutes**, **15 minutes** from 75% mastery of its grimoire on. It still ends when the mana runs out, at death, when knocked out, or when its page is cast again. It is drawn over the armour that is worn and takes no slot. An armour already worn when the update comes gets its time from that moment.
- **For:** Flame Armour, Valkyrie Dress, Sea Dragon's Scale Mail, Mermaid Form, Sea Dragon God Form, Silver Guardian, Thunder Fiend, Black Lightning Battle Fiend, Raging Lightning, Dark Cloaked, Gem Plate Armour (Ideal Closer), Gnome Plate, Primal Beast Form, and the four Spirit Dives.
- **REPLACED:** Yuno's Spirit of Zephyr (a 30 second overlay), Boreas, Euros, Notos and Saint Zephyr (one moment each) are now **worn forms**. The spell of the page happens once, as the form goes on, with its old numbers. Zephyr keeps its speed, jump, glide and its wind against shots for as long as it is worn. The other four give the look only; no new bonus was invented.
- **REPLACED:** the Sea Dragon God Form's own five minutes: they had no source, so it follows the normal times.
- **KEPT, open question for the owner:** Nacht's Unite modes stay at 30 seconds and free. Longer times would also keep Equus' 40% physical cut up for minutes.
- **KEPT:** Devil Union (five minutes, from the story), the Djinn's 90 seconds, the Black Dragon Form (90 seconds and the exhaustion, the mod's own balance).
- **The story's own limits** live in `data/anime_multiverse/armour_limits.json` with their source. Only Devil Union has one; for all others no source was found.
- **Left out:** the 94 magics that wear no armour in the anime (`armour_policy.json`, NONE), the guard pages of basic grimoires, Unite Canis x Equus (a 15 second burst). Already in the mod but not from the anime: Gnome Plate, Mermaid Form's land tail, Black Dragon Form, Primal Beast Form as an armour.
- **Settings** (`armour-times-server.toml`): `timed` (false = the old way for all of it), `seconds`, `secondsMastered`. **Admin:** `/multiverse armour left <player> | set <player> <seconds>`. Self-test `armourtime.forms`.
- **Cost:** one number compared per wearer per second. A worn Zephyr: one small box search for shots every 4 ticks and one effect packet per 5 seconds, as before while it ran.

## Star, second try: the star itself (29 Dec; a drawing, waits for the owner's yes)
- NEW film `previews/epic_star_light_1.mp4`, draft `drafts/magic_epic/star2/`: a ball of 210 needles of light in real depth, Yuno's ice blue and violet, the basic one white and gold. 533 faces at most, 85 in the reduced mode. Next: Stellar Star Rain and the other Star spells with it.
- Cotton and Food: what each page should do, `cotton_food_functions.md` (proposal).

## New slash and Cherry Blossom illusions (29 Dec; drawings, wait for the owner's yes)
- `previews/epic_slash_new_1.mp4`, draft `drafts/magic_epic/slash2/` (`HqEdge`, 1,075 faces): white and gold, three directions, hit, glowing cut, furrow. To fix: four-pointed sparkle, seed-like sparks.
- `previews/epic_cherry_illusions_1.mp4`, draft `drafts/magic_epic/cherry2/`: clones (426 faces), Blizzard (1,158), Petal Step (463), Petal Veil (2,342: too many, to be cut). Lists: `cherry_slash_proposals.md`.

## Zora's ash traps wait by themselves (`book/AshTraps`)
- **REPLACED:** Ash Snare Trap, Pitfall Trap, Mine Trap and Counter Trap Magic waited 5 to 10 seconds. Now a trap is laid once and **waits up to 5 minutes**, wherever its page went since. It goes off when a foe **steps on it, strikes it or hits it with a spell**. Damage, reach and effects are the old ones.
- **Three per player**, a fourth replaces the oldest; 120 on the whole server.
- **Counter Trap Magic** now lies where you stood instead of walking with you. It has three charges: each swallowed spell, step or blow uses one, for the old 14 damage.
- **Revelation of the Cowardly** still answers the next three foes who strike YOU, now for 5 minutes instead of 30 seconds. These three are carried, not laid, so they do not count towards the three traps.
- **Never fires on** you, your team, party, pets, summons, villagers, creative players, or anyone you cannot harm.
- **Gone** at logout, dimension change and server stop. They stay when you die, and hold still while you are dead. A trap in an unloaded chunk is there again when the chunk comes back.
- **What counts as a spell:** every bolt and beam of a grimoire in its way, a spell aimed at a place that covers it (up to 8 blocks), and every flying projectile, blow and explosion with a foe behind it. A foe's shield or search round their own body does not.
- **KEPT:** the small trap Ash Cloud leaves (30 seconds), the Moon Trap (5 seconds).
- **Settings** (`ash-traps-server.toml`): `waiting` (false = the old way), `seconds`, `perPlayer`, `serverCap`. **Admin:** `/multiverse ashtraps list | clear <player> | age <player> <seconds>`. Self-test `ashtrap.waiting`.
- **Cost:** nothing while no trap lies. At most 120 small box searches every 5 ticks (240 if all were counter traps), only in loaded chunks; one prop entity per trap; two effect packets when laid, two or three when it goes off.

## Sealing ultimate: the picture that goes with the new crush (29 Dec; a drawing, not in the mod: today the game still shows the old picture with the new crush)
- `previews/epic_sealing_ultimate_2.mp4`, draft `drafts/magic_epic/sealing/` (1,440 faces, no new textures). At most three cubes, rings and chains. To come: glass stays in the walls, fewer links at crush 2 and 3.
- To wire (see `wiring.md`): the wind-up picture as one piece with its age, one release picture of 55 ticks without the two extra ones, size 4 (boss 14), flash behind the flashing-effects setting.
- Question for the owner: should the cube pull everyone inside to its middle? Today whoever stands at the edge ends up outside the closed cube.

## Salamander rebuilt, big and small (29 Dec; a drawing, waits for the owner's yes)
- `previews/salamander_big.jpg`, `salamander_small.jpg`, `salamander_moves.mp4`; sources and finished game files in `drafts/salamander/` (`all.sh` rebuilds, `out/` = files for the mod). Cubes placed and shadows baked by a script running in Blender, on the parts of Veldanava's dragon; not modelled by hand.
- Faces near, with fire: big 638 -> 980, small 502 -> 693. Files smaller than today's.
- To wire: face counts in FireCastLod and its tests, FRAME_QUADS with several dragons, the mouth point (new mouth 0.6 block higher idle, 0.5 lower mid-breath), call `look_round`, swap the five mood plates, setting for the old look. The Great Spirit entity (`spirit_salamander*`) keeps its old look for now.

## Yami's Black Blade Shadow Strike redone, Curse with bandages (29 Dec; drawings, wait for the owner's yes)
- `previews/epic_yami_shadow_strike.mp4`, draft `drafts/magic_epic/yami2/` (2,227 faces): sinks into the shadow, rises behind the foes, draws and cuts, the picture blinks in two colours and splits, the wound closes with the click of the sheath. Only the name is known from the story.
- `previews/epic_curse_bandages.mp4`, draft `drafts/magic_epic/curse2/` (2,226 faces): bandages with black and red runes, marked hand, no cape.
- To wire: the server turns the player round at about tick 6 of the dash; darkening, blink, split and the closing ground as screen effects, each with a client off switch; foes are not really cut in the game.
- Which Yami pages cut space: Dimension Slash (as approved), Equinox (full), Shadow Strike (.6), Iai (.5). Black Hole and Black Moon only bend the picture. No proof in the story for the armour of Dark Cloak and the mantle of Gloom Cloak (for the owner).
- Salamander, second draft (same day): forked antlers with gold tips, gold-edged plates, shaped legs, thinner tail on the small one, fire deep orange. `previews/salamander_{big,small,daylight}_2.jpg`; `drafts/salamander/out/` holds the new files. Faces near with fire and face: big 1,004, small about 700. To wire as well: FireCastDraw must draw the fire on the TRANSLUCENT layer at full brightness (with today's ADDITIVE layer it turns pale against the sky). `salamander_moves.mp4` still shows the first draft.

## Right click and sneak + right click of the weapons (`item/WeaponClicks`)
- **FIXED for all magic weapons at once.** Causes and the table per weapon: `weapon_clicks.md`. Main one: with your own grimoire in the off hand the right click did nothing; and the sneak technique was locked while the first one recharged.
- Setting `weaponClicks.reliable` (`weapon-clicks-server.toml`, false = the old way). Admin `/multiverse weaponclick check|reset <player>`. Self-test `weaponclick.rules`. Not seen in a game.

## Asta's swords (`book/BladeNeeds`)
- **As it was:** the grimoire gave the Demon-Slayer at the start and the other three at full mastery; all pages worked without any sword.
- **NEW:** a page named after a later sword works only for a player who has it (carried, in a Curios slot or stored in the grimoire). Without it: a red line in the spell text, a message on casting, no cost, no recharge. Demon-Dweller: Black Slash, Flight. Demon-Destroyer: Causality Break. Demon-Slasher: Infinite Slash, Infinite Slash Equinox. Swords a player already owns stay theirs.
- **Black Divider is open from the start** (also for existing players) and never waits for a sword: the first page of the book belongs to the Demon-Dweller, so a new Asta would have had no spell to train with.
- **Where the others come from.** The Demon-Slasher Katana already lies in Grimoire Towers (2 in 15 per chest). For all three a drop is built and **switched off**: one roll for each Anti-Magic holder near the altar of a cleared dungeon (Guardian of the Mega Dungeon, Peak boss of the Labyrinth), next missing sword in story order.

| Chance per cleared dungeon | Clears for one sword (average) | Clears for all three |
|---|---|---|
| 10% | 10 | 30 |
| **15% (proposed)** | 7 | 20 |
| 25% | 4 | 12 |

- **Until the owner picks a chance, full mastery still brings the three swords**, otherwise nobody could get the Dweller and the Destroyer. As soon as `antiMagicSwordChance` is above 0, mastery no longer does.
- Settings `antiMagicPagesNeedTheirSword`, `antiMagicSwordChance` (`blades-server.toml`). Admin `/multiverse blades check|roll <player>`, `give <player> <sword>`. Self-test `blades.asta`. Not seen in a game.

## Sword Magic needs a real sword in the hand (`book/BladeNeeds`)
- **NEW:** Origin Flash, Origin Flash Barrage, Conquering Eon, Blade Flurry, Sword Step, Crescent Wave, Light Thrust, Rising Cleave and Sovereign Blade are cast only with a sword in either hand. Without one: a message, no cost, no recharge; the spell text says it.
- **Counts as a sword:** everything in the game's sword tag (also from other mods), this mod's sword and greatsword tags, and this mod's own blades (katanas, rapiers, daggers, relic swords). Not: staffs, spears, halberds, clubs, axes, bows, shields; and not a sword bound to someone else.
- **Without the rule:** the five pages that move to Sword Summoning; the two pages that draw Licht's swords (they are how one gets a sword); Ripper Cut (Jack's own Slash Magic: his blades grow from his limbs).
- Origin Flash no longer says that a sword appears in the hand.
- Setting `swordMagicNeedsASword` (`blades-server.toml`, false = the old way). Admin `/multiverse blades check <player>`. Self-test `blades.sword`. Not seen in a game.

## List: which armour pages really dress the player
- `docs/owner/grimoires/armour_pages.md` (list only, nothing changed): 21 pages, the Spirit Dives and Nacht's Unite modes dress the player; 36 pages promise a suit and draw none; Ideal Closer is the clearest gap. Four proposals wait for the owner.

## Fuegoleon's fire: the lions (29 Dec; drawings, wait for the owner's yes)
- `previews/epic_fire_lions.mp4` (Leo Rugiens, the same from the front, Crimson Lion King, Sol Linea), draft `drafts/magic_epic/fire2/`. Faces 2,175 / 2,003 / 1,340; 67 KB of textures. Damage and timing unchanged.
- "Crimson Lion King" is the squad's name, no spell of the story; the page stays as an own spell. Leo Rugiens is Fuegoleon's, not Mereoleona's (`docs/attributes/flame_rebuild.md` says otherwise). That the small sun with the ray is Sol Linea is our reading.
- To wire: darkening with a client off switch, drawn once however many cast; far-away version for several lions at once.
- For the owner: Counter Trap Magic throws back a fixed 14 today; in the story Zora's trap returns the spell doubled. Proposal: twice the swallowed spell's own damage, at least 14, at most 40, bosses' spells swallowed but returned at most at 40.
- Creatures to redo after these: Salamander's Breath, Lion's Roar, Herd of Red Beasts, Bear Claw; half good: Phoenix Flare, Thunderbird Cavalry, Red Beast, Sea Dragon's Wrath, Mirrors Meteor Dragon.

## Three guard pages wear what the anime shows (`book/DressedPages`)
- **REPLACED (only the picture):** Ideal Closer wears the finished corundum suit, Mars's Mineral guard (Nemean Armor) the finished mineral suit, Unite Canis x Equus the wolf's head and claws on the heavy plate. The suit lies over the worn armour and lasts **exactly as long as the protection already did** (20, 9 and 15 seconds). Strength, cost and recharge are unchanged.
- **KEPT:** Gem Plate Armour and its look. A worn spell armour (Flame Armour, ...) stays the one that shows.
- Comes back after a relog or in a new dimension for the time that is left; gone on death.
- What 3 / 15 minutes would change: table in `armour_pages.md`, part 5. Not switched on.
- **Rhinoceros Armor is built but switched off** (`off` in `armour_policy.json`): the borrowed model does not read as a rhinoceros. The old effect stays, the text promises no rhinoceros, until it has a model of its own.
- Setting `dressCanonPages` (`armour-times-server.toml`, false = the old flash). Admin `/multiverse armour dress <player> <page> <seconds>`. Self-test `armourtime.dressed`.
- **Cost:** one small packet per cast to nearby players; one suit per player, the rhinoceros is 89 cubes. Seen only in a drawing outside the game (`docs/previews/dressed_pages.png`), not in a game.

## Spell texts no longer promise a suit that is not drawn
- **REPLACED (words only):** 52 page texts and 19 book descriptions of invented armours (Glass Garb, House Armour, Dimensional Armour, the elemental guards and domains, ...) now say what the spell does: the magic guards or hardens the body for so many seconds. Copper Plating was found on the way and is fixed too. Names, numbers and effects are unchanged.
- The descriptions of Song, Soul, Sound, Memory and Transmutation said that every cast dresses you; that ended with 1.99.0.
- A test (`GrimoirePageTextTest`) now fails when a page text promises a suit and the page has none in `armour_policy.json`.

## Asta can store all four swords in the grimoire (`anim/WeaponStore`)
- **NEW:** Store Weapon of the Anti-Magic grimoire takes the Demon-Dweller, Demon-Destroyer and Demon-Slasher like the Demon-Slayer. The first weapon stored is the first drawn; the book holds eight. A stored sword still counts for its pages.
- **KEPT:** Sword Magic stores its own Demon-Dweller and Demon-Destroyer as before.
- **FIXED:** dying in the half second while a weapon was drawn out could lose it; now it stays in the book. A stored weapon whose mod is no longer installed was deleted on drawing; now it stays, and the next one comes out. Full mastery no longer brings a sword that lies in the book.
- Stored swords live in the grimoire's own data: death and logout do not touch them. Losing the grimoire gives them back (next section).
- Setting `antiMagicStoresEverySword` (`blades-server.toml`, false = only the Demon-Slayer; swords already inside can always be drawn). Admin `/multiverse blades give <player> <sword>`, `check <player>`. Self-test `blades.asta` stores and draws each sword. Not seen in a game.

## Proposal: techniques for Spirit of Zephyr, Spirit of Boreas and Magna's bat
- Only a table with numbers, at the end of `docs/owner/grimoires/weapon_clicks.md`. Nothing built. Found on the way: their plain hits (8, 10, 7) never got a grade, while comparable weapons hit for 60 to 175.

## Stored weapons are never lost with the grimoire
- FIXED: a grimoire that is replaced, taken, released, reset, or slips away gives the weapons in it back: into the inventory, else at the feet, where only their owner can pick them up and they do not fade. One hook for every way (`GrimoireBook.onForgetSkill` -> `WeaponStore.giveBack`); a grimoire whose magic was removed from the mod gives them back before its data moves to the new book.
- A grimoire that is refused and comes back does not hold them a second time; a weapon being stored in the same moment stays in the hand.
- Limit: a weapon whose own mod is no longer installed cannot be read and is written to the server log instead. No setting: the old behaviour was data loss.
- Try it: store a sword, then `/skilltest revoke`. Self-test `blades.returned`. Not seen in a game.

## Calling a devil: a boss artifact is certain, Dark and Shadow mages 25% (the owner's yes)
- ALREADY THERE: `/devil call`, the circle, the four blows, the chance by rank (35 to 90%), the devil's core as a relic (+35 points), the EP rule, the trial fight, offers and contracts.
- REPLACED (`summon.artifactCertain`, false = as before): who carries an artifact of the devil is answered for certain, needs no Infernal Contract, and keeps the artifact. Artifacts: the devil's core, and now what the bosses always drop: Lucifero and Dante (Lucifero), Vanica (Megicula), Zenon (Beelzebub), Lucius (Astaroth).
- NEW (`devil.ritual.darkMagesCall`, `darkCallPercent` = 25): a player with a Dark or Shadow grimoire begins the Black Clover ritual with nothing in hand. With a contract in the bag the contract is spent and the rank's chance counts, as before.
- UNCHANGED: a devil that comes still asks for its EP and its trial; one ritual a minute; the seven other worlds keep their own conditions; Liebe has only his core, Lucifugus has no artifact (no boss of his in the mod).
- ADMIN: `/devil odds <player> <devil>` says what the player brings and the chance; `/devil cooldown <player> reset` also ends the minute between two rituals. Self-test `devil.phase2.summon`. No new packet, entity or tick work.
- FOR THE OWNER: a Dark mage may try once a minute for free (four blows each time), so patience gets the devil. A longer rest is one number if that is too easy.

## Repaired spells (`magic.spellFixes`, `spell-fixes-server.toml`, false = as before)
- FIXED, one shared rule (`DashRules` through `SpellFixes.dashEnd`): a dash walks outwards and ends at the first wall; nobody behind it is hurt. A single block is run over. Used by every `ElementBook.dash` page and by Keraunos, Bull Thrust, Flame Step, Pane Step, Swift White Hawk, Cursed Step, Thunder Boots (both), Ebb Step and the Soul Corpse swap. Not touched: Time's Hourglass Step, Key's door step and Permeation (they go through walls on purpose), and steps behind a target.
- FIXED: Switching pulls (also signature spells made with Spatial, Compass, Key, Switching or Vortex). Feral Claws hits within 60 degrees to each side (it was 0 degrees: only a foe exactly in the middle); damage and reach unchanged. Voodoo Kingdom's rain passes over creative and dead players. A 1 ends Gambler's Fallacy: no more dice. Bronze Strike has a text.
- FIXED: the point of the Wedge Wall looks at the enemy (the drawing in `drafts/magic_art/ice_wedge` has to turn with it: x = 0.7 * (3 - |w|)). Hawk Strike flies on until it is at its foe (before it turned back after about 14 blocks). Granite Lance, Colossus Stampede and March of Holy Fools run along the ground like the other rows of spikes, so they no longer hit a foe high in the air.
- FIXED, picture only (no switch): Drowned Chains, Foxglove Seize and five other holds are drawn under the foe, not at the caster's eye; Vacuum Seal follows the foe; Random Encounter's board is 6 wide like its reach; Heal Lullaby's ring is 8 wide; Mach Step's ring stays where the step began; Grand Slam bursts where each fireball ends; Weight Volley's trail is as long as its flight; whirls that pull grow with mastery; Pitcher Swallow's mouth stands in front of a wall; the orb of a signature spell ends at a wall; Wedge Driver's direction.
- CHECKED, no fault: Sandstone's armour text (already repaired), the worn field of the guard pages (it is drawn at the feet), Mud Wall Cliff (its 16 ticks are the rising; the wall itself stands 8 s), Cotton (the sheep and its hit are at the foe's place; only the new drawing aims elsewhere).
- LEFT for the new looks: flying pictures that go on after the bolt met a foe, Magna's soul chain between two moving ends, a hit effect for each foe Venom Thorn goes through, the Tensura projectiles of Water, Ice, Fire and Light.
- Texts whose number was wrong: `fault_numbers.md`.
- COST: one look for room per half block, at most 3 heights, once per dash (at most about 120 small checks); Grand Slam sends 3 bursts in place of 1. Admin: `/skilltest grant`, then cast. Self-tests `spellfix.dash`, `spellfix.pull`. Test `DashRulesTest`. Not seen in a game.

## Ice in its new look: built in, switched off (`newLooks.ice`, `new-looks-client.toml`, default false)
- NEW, not shown to anyone yet: `IceSpells` (15 of the 16 pages; the ultimate is sent from outside its page and keeps the old look), its picture `magic_kit_ice.png`, the shared `Dome`, and the first lines in `spell_arts.txt`.
- KEPT: the old look, exactly as before, for every player who does not switch. The server does the same for both.
- NEW for every later magic: a switch per magic made from the table, `newLooks.screenEffects`, extra drawings that end at the first body or run over the ground, hidden Tensura projectiles, at most five drawings at once. How the next magic goes in, the table's words, the cost and what is still to do: `install_pattern.md`.
- COST: one small packet more per cast on 6 pages, also while the look is off; at most 2163 faces for a drawing, 9659 for five; about 41 KB in the jar.
- ADMIN: `/anime_multiverse grimoire show <player> ice <page>` with the switch on. Pictures in the game: `[shot-trio] [trio:new_|was_]`. Test `MagicArtsTest`. Not seen in a game.
- FIXED on the way: `SignatureSourceScanTest` was red since the change "a boss artifact calls its devil for certain", because `devil/phase2` named the package of the boss drops. Now that package tells `Phase2` how to read its item (`Phase2.bossOf`); the check of the four bosses moved to the self-test `bossdrops2.devils`.

## Ultimates can have their own drawing (Ice is the first, still switched off)
- NEW: `UltimateManager` keeps the cast of its page (`SpellArts.now()`) and sends its pictures under it; words `~s`, `~0`, `~-34` in the table say when a drawing starts. The coffin of Ultimate Ice begins 34 ticks before the release, so that its three blows fall with the three pulses. The circle and the ice of the wind-up stay as they were, so foes are still warned.
- A cast that breaks off ends its drawing (one packet). Players with the old look get the same old pictures; the extra packets draw nothing there.
- Numbers, damage and timing are unchanged. Self-test `magic.ultimate.art`: tagged effects, sent once, ended when broken off, a page without a line as before. Not seen in a game.

## Wind in its new look: 19 of 28 pages built in, switched off (`newLooks.wind`, default false)
- NEW: `WindSpells`, its picture `magic_kit_wind.png` (the film-only man, Sylph and the unused armours are blanked out), five models (bow, rain sword, ark, plain sword, turf) and 19 lines in `spell_arts.txt`. No other code for a page. KEPT: the old look for everyone who does not switch; damage, cost, range, timing.
- NUMBERS IN THE EFFECTS: Wind sends none, so nothing is lost with the old look.
- STILL ON THE OLD LOOK, being drawn: Spirit of Zephyr, Boreas, Euros, Notos, and Saint Spirit of Zephyr, which wears Zephyr's armour and sword.
- STILL ON THE OLD LOOK, need more than a line: Spirit Storm (the drawing is a stream you aim, the spell a whirl round the caster that hurts for 5 s; needs a decision about the hit area), Sylph's Breath (Sylph must stand small at the left shoulder), Swift White Hawk (the bird must take the place of the flying player), Wind Veil (the cloak must turn with the player: one line in `FlowDraw` for `front` on a body).
- When the forms are ready: take the whole draft again (`take.py`); the class here holds only what the 19 pages use, `HITS` and `lift` must be put back in.
- FIXED for all Ultimates: their drawing was cut to a radius of 14 (release: 4) blocks; now up to 24. A release that rises from the ground is no longer drawn one block too high.
- FACES (full / half / a fifth of the detail): Tornado Fang 1483/935/784, Hushed Dance 585/411/364, Gale White Bow 1298/1052/987, Heavenly Wind Ark 1263/991/916, Wind Blades Shower 1809/1541/1474, Slicing Wind Emperor 1797/1594/1553, Wintry Wind 1395/1313/1295, Gale 939/680/626, Mountain Retreat 1514/1051/919, Whirlwind 1471/1277/1216, Crescent Kamaitachi 1130/895/830, Towering Tornado 1785/1108/920, Gust Lane 1230/615/423, Cutting Breeze 754/642/619, Thief's Wind Cloud 660/330/267, Piercing Tornado Needle 1043/795/726, Killing Kakara Blade 1276/958/893, Liable Tempest 2053/1459/1283, Ultimate Wind 2184/1394/1183. Five at once stay under 10000.
- JAR: about 196 KB (picture 124, class 54, models 21). NETWORK: one small packet more per cast on 6 pages, two for the Ultimate; no entity, nothing per tick.
- KNOWN: the plain sword of the five Slicing Wind Emperor pages is drawn beside the item in the player's hand; Wintry Wind and Cutting Breeze are drawn along the look, a homing blade may bend off; Whirlwind stands 60 ticks also on a boss that is held shorter.
- ADMIN: `/anime_multiverse grimoire show <player> wind <page>` with the switch on; `/multiverse ultimatetest ultimate_wind 100`. Pictures: `[shot-trio] [trio:new_|was_]`. Test `MagicArtsTest`. Not seen in a game.
## Repairs after the first real pictures of Ice (still switched off)
- Endless Ice Fangs: the upper jaw is deep blue ice with a white rim, no longer a black cut-out. Frost Lance and Ice Needle: the ice on the foe is a third larger and breaks at tick 30, not 21.
- RULE FOR ALL NEW LOOKS: clods, cubes and broken ice are not drawn within two blocks of the camera and grow to full size at three (`MagicArt.debris`). In Ice and Wind now, in every magic that follows.
- `/anime_multiverse grimoire show` was refused for a second control spell within 12 s, although it promises "no cooldown" (that is why Ice Prison was missing in one take): it clears that wait first (`BalanceLaw.endControl`). Real casts keep it.
- Pictures: Frozen Ground, Cage of Infinite Hail and Jotunn's Ice Floe are aimed at the foe's feet. `[trio:cast:wind|back:wind]` picks one magic. Not seen in a game yet.

## Vortex Magic: do not touch (owner, typed, 2026-12-29)
- KEPT: "the only ones I'm gonna say don't touch are Vortex was fine". Vortex stays in the mod as it is: look, damage and timing. Its redraw (`previews/epic_vortex_1-4.mp4`, 16 pages) stays a preview and is not built in unless the owner asks for it. Changes to shared drawing code must leave Vortex as it was.

## Spirit of Zephyr covers half the body (owner, typed, 2026-12-29)
- REPLACED, only for Spirit of Zephyr: the spirit coat covers the wearer's left half, with one wing and half a crown that stands still, as in the anime (episodes 115, 118 to 120). It is the coat the mod already had, cut along the middle by code; nothing is redrawn. `modeArmor.zephyrHalf = false` (client) gives the whole coat back.
- KEPT, by the owner's word: every weapon, Boreas, Euros, Notos and Saint Spirit of Zephyr, the Spirit Dive page, all numbers. The redrawn green forms are thrown out and are not built in.
- Other Wind mages than Yuno get the left half of their plainer coat, too (two small models from `gen_worn_modes.py`: `wings_wind_left`, `crown_starblades_left`).
- HOW: two names at the end of `ModeArmor.Mode`, `WIND_ZEPHYR` and `WIND_ZEPHYR_YUNO`, only on the wire and never saved. An old client does not know them, so server and client need the same version, as always.
- COST: 1488 instead of 2792 vertices in the preview; no new packet, entity or tick work.
- ADMIN: `/anime_multiverse grimoire show @s wind spirit_of_zephyr`. Self-test in the check of the wind armour; `ModeArmorWindV2Test`. Pictures: `docs/previews/mode_armor_wind_v2/zephyr_half.png` (drawn by the mod's own code outside the game), `[shot-trio] [trio:spirit_of_zephyr]` in the game.

## Time Magic: gifts that stay, the ward of twelve swords, stolen seconds (owner, typed, 2026-12-29)
- NEW Time steal: 15 % on a time mage's hit: 2 s stolen. Foe: Slowness III for 2 s, and a player's running cooldowns get 2 s longer. Mage: the grimoire pages' cooldowns run 2 s further (not the Ultimate), Speed IV for 2 s. Once per foe every 10 s, once a second per mage.
- REPLACED the three buff pages by gifts (`TimeRules.Gift`): Time Acceleration (Speed II, Haste II; mastered III), Borrowed Future (Strength I, 10 % of blows miss; mastered II, 20 %), Borrowed Second (every 4 s 1 HP and 1 s off the grimoire's cooldowns; mastered every 3 s, 2 HP). 5 minutes per cast; with full mastery always on, casting switches one off and on. `timeMagic.gifts = false` = the old short buffs.
- ADDED to Chrono Anastasis (the turning back of blocks, wounds and spells is as before): a ward of 6 s (mastered 10 s) with twelve swords: up to twelve blows that have an attacker are taken back. Cast again during it or up to 10 s after: every foe within 10 (14) blocks, ten at most, takes 4.5 per held blow, six at most = 27 (a signature hit is 26). Sneak + cast: the same with the blows received in the last 30 s, without ward and clock. `timeMagic.anastasisWard = false` = the plain spell.
- SETTINGS `serverconfig/anime_multiverse/time-magic-server.toml`. ADMIN `/multiverse timemagic gifts|ward|blows|steal <player>`. Tests `TimeRulesTest`, self-tests `timemagic.gifts|ward|steal`. Advancement "Two Seconds, Thank You".
- COST: a hit costs one random number, the look-up only when it comes up; three effects a second per time mage; no entity, no scan; a return draws ten swords at most.
- NOT DONE: the new pictures (`previews/time_magic_old_new.jpg`) wait for the owner; until then the ward uses today's bands of numerals and swords.

## Spirit forms fly, and the Flying Broom (owner, typed, 2026-12-29)
- NEW: the wind forms with wings fly while worn (double jump, as every flight): Zephyr 1.2 times, Boreas 1.4, Spirit Dive 1.4, Saint 1.6 times the normal flying speed, sprinting doubles it. Euros and Notos have no wings and do not fly. When a form ends in the air its wearer floats down for 10 s. The Mega-Dungeon's flight ban holds.
- NEW item and entity `flying_broom`: use it to sit on it, forward flies where you look (0.7 blocks a tick = 14 blocks a second), back brakes, sneak gets off and the broom goes back into the bag. Recipe: 2 sticks, amethyst shard, hay block, phantom membrane. The exam lends one with `BroomEntity.put(level, player, ItemStack.EMPTY)` + `startRiding`.
- MODEL: 35 cubes, model, skin and sprite made by our own scripts, not in Blockbench. Picture `previews/flying_broom.jpg`.
- SETTINGS `serverconfig/anime_multiverse/flight-server.toml` (`spiritWings`, `brooms`, `broomSpeed`). ADMIN: `/give`, `/multiverse armour`, the settings. Tests `FlightRulesTest`, self-tests `windflight.wings`, `broom.ride`. Advancements "The Wind Carries Me", "Mind Your Head on the Rafters".
- COST: two small checks a second per player; one entity per rider, about 200 faces.

## Light in its new look: 17 of 20 pages built in, switched off (`newLooks.light`, default false)
- NEW: `LightSpells`, `LightPatry`, `LightPlain`, `LightLamps`, one picture `magic_kit_light.png`, seven models, 17 lines in `spell_arts.txt`, and the word `!prop`: the server's own models of a page (Judgment's shards, the whip, the lamp) are not shown beside the new drawing. KEPT: the old look and its models for everyone who does not switch; damage, cost, range, timing.
- NUMBERS IN THE EFFECTS: Light sends none.
- NO DARK SCREEN: the standing dark of the films came from the film, not from the drawings, and is not here. The class says `dark = false`, and where the light strikes the ground is lit in gold. Only `MagicScreen`'s short dim (8 ticks, at most a quarter) is left.
- STILL ON THE OLD LOOK (no drawing exists): Absolute Monarch, Karna: Gibbous Ray, Karna: Moon Trap. DRAWN BUT NO PAGE in the mod: Conviction of Darkness, Lumiere's greatsword and clover bow. Demon Light belongs to another book.
- NEEDS MORE THAN A LINE, left out of the drawing: the shield of Protecting Light on friends (only the caster gets it), Radiant Ward's flash at every blow, Dawn Beam's flash at every foe.
- FACES (full / half): Judgment 924/840, Divine Punishment 1068/862, Healing Ray 812/764, Lamp of Avior 809/760, Light Speed 1365/1360, Bright Judgment Whip 2055/1912, Heaven-Splitting Flash 1066/947, Arrows of Judgment 1618/1524, Avior Lamp 1080/973, Photon Lance 876/876, Radiant Flare 2293/1784, Radiant Ward 2207/1920, Dawn Beam 1036/1036, Protecting Light 987/937, Storm of Light 1809/1802, Quintet Sword 1299/1166, Ultimate Light 1904/1904. Five at once: 9973 at most (10000 allowed).
- JAR: about 100 KB (picture 47, models 6, classes about 45). NETWORK: one small packet more per cast on 9 pages, one number more per model; no entity, nothing per tick.
- KNOWN: some pages hurt before the picture strikes (whip, arrows, storm); Heaven-Splitting Flash opens the sky 9 blocks up, in a cave it goes through the roof; Divine Punishment stays where it began; Judgment always shows six shards.
- ADMIN: `/anime_multiverse grimoire show <player> light <page>` with the switch on; `/multiverse ultimatetest ultimate_light 100`. Pictures: `[shot-trio] [trio:cast:light|back:light]`. Test `MagicArtsTest`. Not seen in a game.
## Lightning in its new look: 21 of 25 pages built in, switched off (`newLooks.lightning`, default false)
- NEW: `LightningSpells` (made from `drafts/magic_epic/lightning2`), two pictures, six models (bird, bow, drum, giant, lance, clods), 25 lines in `spell_arts.txt`. KEPT: the old look for everyone who does not switch; damage, cost, range, timing.
- LUCK'S LOOK ONLY WITH HIS GRIMOIRE: a line `<page>/luck` is used when the caster holds Luck's grimoire (`SpellArts.of(book, page, who, yaw)`, decided on the server). Raging Lightning, Lightning Surge, Thunder Drums and Lightning Stomp have both: his bolts with the dark blue border, and thin real lightning for everybody else. Thunderclap Crumbling Orb and Keraunos can only be cast with his grimoire, so they have one line. The sage's and the archer's pages keep their own colours.
- NUMBERS IN THE EFFECTS: Lightning sends none.
- STILL ON THE OLD LOOK, need more than a line: Thunder Fiend, Black Lightning Battle Fiend, Thunder God's Boots, Thunder God's Gloves. Their bolts sit on moving arms and legs, so the drawing needs the limbs of each caster in every frame; the gloves and boots themselves (`MagicWear`) are in the game already.
- NO LASTING DARK: the clouds over Thunderstorm Field, Thunder Drums and the Ultimate are storm grey instead of black; nothing darkens the world but `MagicScreen`'s short dim.
- A NEWER DRAFT exists only in the scratch folder of the drawing helper (touch-ups for Keraunos, Surge, Stomp); it is not approved and not used.
- FACES (full / half): Apocalypra Astrauza 1284/1135, Thunderbird Cavalry 1801/1694, Crumbling Orb 1219/1202, Keraunos 1824/1762, Raging Lightning 2186/1788 (Luck 1332/1278), Surge 479/479 (313/310), Drums 1624/1408 (1175/1151), Stomp 2206/1785 (1353/1273), Tenjiolia 598/585, Pulsaranta 752/746, Judgment Bolt 1639/1583, Rising Salim 1465/1426, Chain 638/571, Thunder Lance 1811/1519, Spark Shot 1048/879, Volt Step 1951/1625, Thunder Arrow 1107/951, Static Aegis 1884/1554, Volt Barrage 269/237, Thunderstorm Field 1890/1560, Ultimate 2105/1281. Five at once stay under 10000.
- JAR: about 250 KB (pictures 174, models 38, class 38). NETWORK: one small packet more per cast on 6 pages, two for the Ultimate; no entity, nothing per tick.
- KNOWN: Judgment Bolt hurts at tick 0, its bolts walk out until tick 4; which blow Lightning Surge shows is read from the length of the jump; Thunderbird Cavalry shows one arrow and one thunder while the server's eight slow bolts still hit one after the other; Volt Barrage and Chain Lightning use several of the five places at once.
- ADMIN: `/anime_multiverse grimoire show <player> lightning <page>` with the switch on (hold Luck's grimoire for his look); `/multiverse ultimatetest ultimate_lightning 100`. Pictures: `[shot-trio] [trio:cast:lightning|back:lightning]` (without Luck's look). Test `MagicArtsTest`. Not seen in a game.
## Sealing in its new look: 4 pages and the crack sigils, switched off (`newLooks.sealing`, default false)
- NEW: `SealingSpells` (from `drafts/magic_epic/sealing`), `SealCracks` (cracks of light on a body), two pictures, one model (the grimoire in Sealing Stamp), 5 lines in `spell_arts.txt`. KEPT: Seal, Grand Seal, Sealing Chains, Trinity Seal, Barrier and Forbidden Seal Art look exactly as approved; damage, cost, range, timing.
- CRACKS ON THE BODY: Seal (chosen by the owner), Sealing Stamp, Inverse Release; nowhere else. On players and every other humanoid model they are a layer of its own renderer, so they turn, walk and swing with it, 24 faces; over worn armour they lie outside it. Every other body (spider, slime, dragon, babies, bosses with their own model): once on the front and once on the back, 2 faces. Invisible bodies get none. At most 32 marked bodies.
- ULTIMATE: the wind-up is drawn on the foe the seal is locked on and follows it; the release lasts 55 ticks with the crushes at 0, 20 and 40; never more than three cubes, rings and chains. A shorter wind-up (a test, or a seal that turned to another foe) closes in the time that is left. With `ultimate.sealingCrush = false` (the older spell) the older picture stays.
- COLOUR: the player's own (`/sealcolor`), also for the Ultimate and Inverse Release. NUMBERS IN THE EFFECTS: Sealing sends none.
- STILL ON THE OLD LOOK (their drawings were rejected or never made): Sealing Needles, Ward Mark, Rune Lattice, Protective Seal, Sigil Burst, Sigil Field, Pillars of Seal. Trinity Seal and Forbidden Seal Art with cracks are only proposals.
- FACES (full / half): Sealing Stamp 552/228, Inverse Release 612/452, Closing Gate 2156/1032, Ultimate 1432/1432. Five at once stay under 10000.
- JAR: about 255 KB (pictures 233, classes about 20). NETWORK: one small packet more for a sealed body, two for each friend freed (at most three), two for the Ultimate; no entity, nothing per tick.
- KNOWN: Closing Gate hurts at tick 0, the cube shuts at tick 10, and it runs its whole line through walls; Sealing Stamp's cube stays 40 ticks on a boss whose seal lasts 20; in first person the sealed player does not see the cracks on their own body; in Inverse Release the caster counts as one of the three friends shown.
- ADMIN: `/anime_multiverse grimoire show <player> sealing <page>` with the switch on; `/multiverse ultimatetest ultimate_sealing 210`; `/sealcolor`. Pictures: `[shot-trio] [trio:cast:sealing|back:sealing]`. Tests `MagicArtsTest`, `SealCracksTest`, self-test `magic.ultimate.art`. Not seen in a game; `SealCracks` was not compiled against Minecraft here.
- VORTEX (owner, 2026-12-29: don't touch): no line, no file and no number of it was changed; shared drawing code changed only for pages that have a line in `spell_arts.txt`.

## The colour switch (owner: great cuts turn the screen to other colours for about a second and back)
- NEW, shared: `ScreenColours` (the rules, tested without the game), `ColourSwitch` (draws it), shader `colour_switch`, `MagicArt.colours(spell, dur)`. No drawing asks for it yet; the slashes, Yami, Dimension Slash and Anti-Magic get their line when they are installed.
- RULES: fast in (2 ticks), soft out, at most 22 ticks, once in 3 seconds for a player, never two at once, within 24 blocks of the caster or the foe. While it plays, and for a drawing that has it, `MagicScreen`'s short dim stays away, so the light changes only once.
- OFF: `newLooks.colourSwitch` (default on, looks only) and the game's own "Hide Lightning Flashes". If the shader cannot be built or a draw fails once, the screen keeps its colours.
- COST: only while it plays: one copy of the picture and one face a frame, about 8 MB of graphics memory at 1080p, given back at the end. No packet, no server work.
- ADMIN / TEST: `/anime_multiverse colourswitch` (own screen only). `MagicArtsTest.theScreenTurnsOnceAndBack`.
- The hand and the menus keep their colours. With a shader pack (Iris) it has not been looked at.
- SEEDS: with a magic's new look off, an effect gets back what its seed said (roots, dice, words) and the older shape of Sand, Mist, Magma, Explosion, Storm, Steel and Sword (`SpellArts.plain`).

## Magic Knights Entrance Exam, slice 5a and 5b (package `exam/`; plan: `docs/owner/wizard_tower_pack/04_EXAM.md`)
- NEW: `/multiverse exam` opens the exam in one of four copies of the coliseum in the arena dimension (built once, 2,000 blocks a tick at most, from `coliseum.bin`). The duel: one of seven rivals (Sekke, Salim, Klaus, Leopold, Magna, Luck, Yuno; never the same twice), as strong as the player, casts the real pages of a real grimoire. Whoever is at one point of health first has lost; nobody dies.
- NEW: the nine captains on their balcony, their hands, the result screen, one squad to choose, the stars once, and Yami's last question (a minute on your feet) when no hand goes up.
- KEPT: health, magicule, effects and tools are given back after the duel. Items cannot be dropped in the coliseum. Leaving, a restart or a death ends it without a penalty and brings the player home.
- SETTINGS: `anime_multiverse/exam-server.toml` (`exam.enabled` false = no exam, no "Applicant" label, nothing built). Players who had a grimoire before count as knights.
- ADMIN: `/multiverse exam start <player> [test] | skip <player> | score <5 numbers> | pass <player> <squad> | squad <player> <squad or none> | reset <player> | par <player> | rival <player> <name> | stopall | coliseum rebuild <1-4>`.
- COST: at most 4 exams of 8 players; for each player one rival, for each exam nine still captains (at most 17 people in one place). Damage events ask one hash map. One packet per player and exam (the result). The screen: under 400 quads.
- STAND-INS until their own looks are made: Sekke wears Finral's, Salim Gauche's, Rill Kiato's, Kaiser Marx's.
- Self-tests: `exam.rules`, `exam.session`, `exam.tests`, `exam.build`. Pure: `ExamRulesTest`.
- LIMITS: a healing spell or a push from a friend beside the ring is not blocked. A tool that breaks through something else than a blow (a bow at its last shot) is not given back.

### Slice 5c: the four small tests (before the duel, each with a card and a line at the top of the screen)
- NEW, flight: eight rings, 90 seconds. Everybody who cannot fly, or likes one better, is lent a Flying Broom (`BroomEntity`; it goes away by itself). A ring counts only when it was flown through, not faster than one and a half times the broom. Five seconds outside: back at the last ring.
- NEW, strength: one practice hit, then three tries. The rings break at 60, 80, 100, 115 and 130 percent of the practice hit (the plan's 40 to 125 percent need a table of usual hits, which has to be measured in a game first). A slap to begin with does not help much: the practice hit counts for at least 2 x root(EP / 1000). All damage of two seconds is one hit.
- NEW, aim: ten marks on fixed ways, 45 seconds, the attack button shoots a bolt that is the same for everybody. The server decides from where the player looks, with the delay of their line allowed for.
- NEW, seed: right click plants it, then hold right click or cast spells while the leaves are up. Pouring while they are down costs a step. The magicules come back afterwards. There is no seed item in the bag: nothing to lose or to leave behind.
- LOOKS: ring, wall, mark and pot are the Modeler's scripted cube models (not made in Blender or Blockbench). Only the player who takes the test sees their own.
- COST: at most ten models a frame for one player (the wall: about 1,070 faces), nothing outside the exam. One packet of eight small numbers when one of them changes (about one a second, at most four). The pot is one invisible block that is taken away again.
- KEPT: magicules. LIMIT: a weapon used on the wall wears as usual.

### Slice 5d: the empty road
- NEW: of 100 players 3 have no feeling for mana (`exam.emptyRoadPercent`, 0 = off). Rolled once, at the seed test of the first exam a player takes themselves (not one an admin starts), and kept. Their seed never moves; if they win the duel or pass the last question, Yami's hand goes up in any case.
- After the exam they are asked, and nothing changes until they say yes (`/multiverse exam emptyroad yes` or `no`, also as buttons in the chat). Yes: a new devil contract starts at 25 percent mastery (one that is held already is not touched), the bond grows twice as fast (the daily cap stays), Devil Awakening lasts a quarter longer, devils call three times as often, own spells cost 10 percent more. No magic is taken away, no anti-magic is given.
- Admin: `/multiverse exam emptyroad give|offer|clear <player>`. Self-test `exam.empty`. Advancement "Not Even a Sprout" (hidden).

### Slice 5e: the coliseum in the world and the squads' gifts
- NEW, building: one coliseum in the Overworld, about 970 to 1,850 blocks from 0,0 (`worldgen/structure_set/exam_coliseum.json`), never beside the great tower. Only in land nobody has been to yet; an old world gets one with `/multiverse exam coliseum place`. Same plan and same writer as the great tower's (`TowerBuilder.build` takes any plan now). Settings `exam.coliseum`, `exam.coliseumUnbreakable`.
- NEW, gate: whoever walks through the dark of the south gate is in the exam, and comes home to the same spot. Who has passed gets a question in the chat first. `/multiverse path coliseum` tells the way, `/multiverse exam` still works from anywhere.
- NEW, gifts (`exam.squadGifts`, `exam.squadGiftPercent`): Golden Dawn a star more for a quick mission, Silver Eagle beasts of rank A or better count three times, Crimson Lions 10 percent more mastery for 15 minutes of play after a mission, Blue Rose half as much time again, Black Bull kills under half health count twice, Green Mantis every fourth kill counts twice, Purple Orca Hub prices 5 percent lower for a game day after a mission.
- WAITS: the gifts of Aqua Deer (swap a task of the Mystic) and Coral Peacock (the Mystic's coin). The Mystic, the tasks and the coin are not in the mod; the texts say so.
- NOT BUILT: the crowd on the stands, watching a running exam, the Tower Keeper who takes you there, birds in the way, the robes of the other eight squads, own looks for Sekke, Salim, Rill and Kaiser.
- COST: the building is written chunk by chunk with the world, once. Standing: one look at each player's place a second, one array look for a block change. No entities. The gifts are read at a kill of a mission, at a price and at the class bonus.
- Admin: `/multiverse exam coliseum where|jump|place|forget|rebuild`, `/multiverse exam squad <player> <squad>` for a gift. Self-tests `exam.gifts`, `exam.coliseum`. Advancement "The Robe Fits".

## What Cotton, Food and Blood Magic do (2026-12-29; `book/MagicWork*`, `CottonWork`, `FoodWork`, `BloodWork`)
Every magic has its switch in `anime_multiverse/magic-functions-server.toml`, all OFF until the owner has said yes to the numbers. Off = every page is what it was. The looks stay. Admin: `/multiverse functions` (what is on), `functions <magic> <true|false>`, `functions try <what>` (shows one function without the switch or a cooldown). Texts: a page says one line more while its switch is on (`tools/lang/magic_works.json`). Numbers: `MagicWorkRules`, and the table in `cotton_food_functions.md`. No advancement: nothing new is learned.
### Cotton
- NEW: Sheep Cook: a cook sheep carries a plate to each friend; healing and food come with the plate, plus mana, and the friend blazes for 3 seconds in the colour of their own magic. Cotton Candy Snack is handed over the same way.
- NEW: real sleep (Sleeping Sheep Strike, Drowsy Wool Mist, Sleepy Sheep Parade, the Ultimate): no walking, striking or casting; any damage wakes; ten seconds of rest after it. The shared law of control still cuts it (players 3 s, bosses 1 s, less when repeated).
- NEW: Cotton Ball Toss and Wool Volley stick and hold, once in about six seconds for one foe.
- KEPT: Sheep Bondage, Wool Wall and Warm Wool Blanket already hold and shield; every other page.
- COST: at most 8 sheep of 2.5 seconds for a cast, one cocoon for a sleeper (none for the Ultimate). No scan and no tick of its own; one small task per hit of a sleep page.
- Self-test `works.cotton`; pure `MagicWorkRulesTest`.
### Food
- FOUND: Glutton's Banquet ate projectiles only (arrows, Tensura's shots). Most spells of this mod's grimoires fly as `SpellRuntime.Bolt`, which is no entity: the wolf let them through.
- NEW: the banquet (both books) swallows those too, for mana and health; an orange aura shows the meal, which lasts 15 seconds and gives mana for six swallowed or speared spells. Feast Strike serves eaten magic back (three pieces at most), pies are heavier while well fed, the fork and the knife spear flying spells, bites take the foe's mana, Restoring Plate gives mana, the Ultimate eats spells with every blow.
- KEPT: Silver Platter, Full Stomach, Hearty Meal, Midnight Feast, Banquet Table, Mana Munch, Gourmet's Bite. NOT TOUCHED, a question for the owner: Rotten Feast, Spice Burst, Syrup Flood (nothing of the kind is in the anime).
- COST: no entity. One look through the flying spells (a short list) with each step of a banquet; the fork asks for the shots round its point eight times. At most one aura packet in two seconds.
- Self-test `works.food`.
### Blood
- NEW: Puppet Bloodflow steers the foe's body (up to 3 seconds, a boss 1): it walks where the caster looks and strikes the nearest other foe within 2.5 blocks once a second with a fixed blow, never with its own weapon or spells. A creature also turns on that foe by itself. One puppet for a caster. Free at once: water, Anti-Magic in hand, cover, more than 20 blocks, the caster's fall.
- NEW: the Scaffold of Fresh Blood stands for 5 seconds as it is drawn and holds whoever steps in, once each, six at most, nobody in water. It uses the shared 12 second lock; without it the page is what it was.
- NEW: the Curse-Breaking Blood Cocoon closes round the friend the caster looks at; its drawing stands there too (`SpellArts.Cast.round`). KEPT: all other pages, the healing 25 percent, no gore.
- The Witch Queen's own fight is not changed: it waits for the answers to `witch_queen_fight.md`.
- COST: no entity. A puppet: one velocity packet a tick for at most 60 ticks and one small foe query a second. A net: one foe query of its own size every half second for five seconds. A cast every 15 seconds or slower.
- Self-test `works.blood`.

## 29 December, second delivery: the exam, more new looks, the ward drawing

**NEW**
- Magic Knights Entrance Exam, all tests, the empty road, the coliseum in the Overworld, seven of nine squad gifts (package `exam/`, settings `exam-server.toml`). Players: `/multiverse exam`, `/multiverse exam emptyroad yes|no`, `/multiverse path coliseum`. Admins: `/multiverse exam start|skip|score|pass|squad|reset|par|rival|stopall`, `emptyroad give|offer|clear`, `coliseum where|jump|place|forget|rebuild`.
- New looks behind `newLooks.<magic>` (client): see the `@` lines of `spell_arts.txt`. Ice is on by default (seen in the real game); every other one is off until it was looked at.
- Chrono Anastasis: twelve golden swords light up per blow taken and fall on the foes when it ends.
- `/multiverse armour dress` shows armour pages too (look only).

**REPLACED:** Ice's old look is the setting `newLooks.ice = false` now. **KEPT:** everything else.

**Cost:** exam at most 4 at once with 8 players each, 2,000 blocks a tick while a copy is built; drawings at most 2,300 faces each and 10,000 for five at once.

**Not done:** the gifts of Aqua Deer and Coral Peacock, the crowd on the stands, robes of eight squads, the looks of Sekke, Salim, Rill and Kaiser (they wait for the owner's word).

## Hand-over to the main chat (owner, 29 December: "can you pull and push everything that you have so far to the main chat?")
- Main line 7.91.0 (84d3029c8) is merged into this lane, both sides kept. Version and CHANGELOG are the main line's.
- On top of the second delivery: Black Asta in two steps and Nacht's quest (`asta-union-server.toml`, `/devil union status|half|full|reset|binding|training <player>`); Cotton, Food and Blood functions, OFF until the owner has said yes to the numbers (`magic-functions-server.toml`, `/multiverse functions`).
- Nacht has a contract in the main line and the quest here: a sneaking right click goes to the quest while it is open, else to the contract.
- Yuno's five spirit forms wear the green redesign (`newLooks.yuno_forms`, on; off = the old coat). REPLACED: Spirit of Zephyr's halved cloth coat, by a half of that design. Weapons untouched. At most 876 faces near, 201 from 20 blocks.
- REPLACED: the clean four-pointed stars that circled the casting circle (and flew out of its burst) are soft motes of light now, for every magic (owner: no clean four-pointed sparkles).
- 567 spells looked at in real game pictures (run 52568855346); faults go back to their drawings before a magic is switched on.
- NEW, ON (owner, 29 Dec: "Land on the foe"): `functions.aim` (`/multiverse functions aim false` = as before): a spell that falls on the point you look at falls on the creature you look at. Today the aim goes through bodies and the spell lands on the ground far behind (18 blocks when looking down 5 degrees). Travel spells (Mirror Step, vine and briar leaps, Dark Garden Invitation, gates), puppets, weapons and relics keep the old aim (`GrimoireBook.spot`). Cost: one ray per cast. Self-test `works.aim` (in SMOKE_EXPECT).
- FIXED: after an Ultimate the caster's blackout and dizziness (the exhaustion for burning all mana) come 3 seconds later, so the caster sees the Ultimate land. The shock, slowness, weakness, cost and cooldown come at once as before.
- FIXED: Inversion Pulse, Tangle Field, Shuffling Barrage (Switching), Serpent Arm (Butoh) and Hooked Chain (Chain) now pull as their page says; vanilla ignores a push below 0, so nothing moved. Switch `spell-fixes-server.toml`, self-test `spellfix.pull`. Not exact: Tangle Field pulls to the caster, its text says to the middle of the field.

### On top of cb7dfedb8 (29 December, 18:05)
- FIXED: pages that promise a pull and pushed (`Pages15Kit.knock` below 0: Inversion Pulse, Tangle Field, Shuffling Barrage, Butoh's Serpent Arm, Chain Hook Throw), behind `magic.spellFixes`. The blackout after an Ultimate starts 3 seconds later, so its caster sees it.
- NEW, switched off: about 73 redrawn magics with 1,250 pages in `spell_arts.txt`; one switch each in `new-looks-client.toml`. Only Ice is on. The Tensura projectile behind a hidden shot shows no hit particles of its own (`HiddenShotHitMixin`, client only, one pass over at most 64 running effects per particle packet).
- NEW, admin: with `animeMultiverseAdminSkillTest` an operator can cast Black Neverland and Quintile without stars and heirs.
- KEPT: every old look (switch off = as before), damage, cost and timing; Vortex untouched; Time not switched on until the owner has answered.
- Found by looking at real pictures: faces nearer than 0.7 blocks to the eye are invisible and whole from 1.7 blocks on (`FlowTrios.near`); drawings for the caster's own eyes sit 1.8 blocks away.

### Hand-over version 4b463576a (29 December, 18:53)
- FIXED (test tool only): `tools/page_counts.py` took a drawing for a book of the same class name (Scale, Shakudo, Spike, Ash, Thread, Soul Corpse) and counted 10 pages instead of 15. No page was missing. It skips `vfx/client` now and reads in a fixed order.
- NEW, switched off: 92 redrawn magics in `spell_arts.txt`, one switch each in `new-looks-client.toml`; only Ice is on.
- After it, on this branch only until its own checks are green: Gel, Mud, Curse Warding, Spike, Ice Wedge (the last two first drafts), new looks for Body, Creation, Kotodama (words stay English, owner), Permeation, Switching, and the fixes for the caster's own eyes. All 1,450 pages are inside the drawing budget (2,300 faces; 1,925 at half detail).
- Seen in pictures of the real game (361 spells of 23 magics). Being fixed: skull heads in Choking Fumes, an old star circle in Venom Rain, old gold bells beside Scale, about nine spells whose caster sees next to nothing.

### Stopping point (29 December, evening; the owner goes on with it on Sunday 3 January)
- NEW, switched ON: 75 redrawn magics (one switch each in `new-looks-2-client.toml`; false = the old look). REPLACED: their old looks as the default. The file has a new name because the first one (`new-looks-client.toml`, only in 7.92.0) keeps "false" for them; delete the old file if you like.
- FIXED since 4b463576a: skull faces (Smoke, Key, Game, Fungus), the old star circle on 16 pages, old gold bells beside Scale, the four-pointed sparkles of Wing, Dice and Briar, about 40 spells that were too small, hidden or in the way for their caster (`InView`, `OwnEye`), Snow Drift, Scale Slide, Corundum Rush and Echo Step stood in the ground.
- Cost as before: at most 2,300 faces a page, 9,992 of 10,000 for five at once. Nothing on the server.
- STILL TO FIX, switched off (old look): Body, Curse Warding, Soul Corpse, Switching, Permeation, Creation (Ultimate all white for a moment), Ice Wedge (roof crosses), Kotodama (its words were never seen cast). Never photographed: Fire, Crystal, Corundum, Bronze, Copy, Mineral, Demon Beast. Waits for the owner: Time.
- STILL TO FIX, on: a few single pages are weak for their caster (Barrier Step, Barrier Lattice, Spike Vault, Feather Mantle, Gel Skin, Mud Slide, Rail Dash, Blossom Spring); sparkles at the draw of Demon Destroyer and Demon Dweller and in Thread Reinforcement; Ash Barricade is a real wall before the eyes.
- NOT REDRAWN: Mucus, Black Oil, Demon Light, Nail. Untouched on purpose: Vortex, Earth.
- AFTER 15ef9758f, saved on this branch for Sunday, not built and not seen in the game: 3627c9cf0 (about 40 weak pages made clearer, ice church without crosses, the old circle gone from Permeation, no white screen in the Ultimates of Creation and Permeation). First thing on Sunday: pictures of these pages (`TrioShots` now brings foes close enough for the 35 pages that were never cast), then take the magics that pass out of `NewLooks.WAIT`. Weakest still: Feather Mantle, Quickening Curse, Soul Abductor, Gel Skin.
- Asked by the owner (typed to the main chat, 29 December): the old looks of finished magics go for good. About 60 single pages of 16 finished magics have no new drawing yet: Sealing 16, Mirror 10, Wind 8, Light 7, Water 4, Song 4 and others.
- Seen in the pictures of c8ed48933 (162 spells): Butoh, Dice, Fungus, Poison, Poison Plant, Rock and Snow read well; star circle, Dracaena and Sound Boom are fixed. STILL too weak for the caster although enlarged (switched on): Glass Strike, Shard Volley, Iron Strike, Silver Needles, Silver Wing Barrage, Avidya Slash, Black Star, Steel Needle, Cutting Breeze, Thread Needle, Holy Water Bullet, Twinkle Dart, Star Seed. Look at first on Sunday; the hit may be over between two pictures (3, 8, 14 ticks). Still refused in the scene: Infinite Slash Equinox, Demon Ice Shatter, Shadow Travel, Sound Resonance, Imagination Manifestation.
- TO DO on Sunday (owner, typed, 29 December: "Add Food on Sunday"): Charmy's grimoire gets the full set of Food spells next to Cotton, opening with mastery, and Gourmet's Bite is shown again. Today `character_spells/charmy.json` lists only Glutton's Banquet (60% mastery and Sheep Cook cast 3 times), and `BasicSignatures` reserves Gourmet's Bite for her although her list lacks it, so no one can get it. Same check for the basic Cotton book that leans to Food. Page ids are saved: append only.
- TO DO after the reset (owner, typed, 31 December), CHARACTER AND BASIC GRIMOIRES APART, for every magic:
  - "make sure that the grimoires are separate between the basic forms and then the character exclusive ones ... World Tree and then there's William['s] World Tree, and they should actually have difference in design and difference in actual like power scaling."
  - A character's grimoire holds ONLY that character's spells, in his design, never the basic pages ("Yami's grimoire ... still has like the regular basic dark magic spells when it should only have his spells"). Basic spells stay in the basic grimoire. Checked 31 December: Yami's list (`yami.json`) already names only his 15 spells, so first find out why the owner still sees basic Dark pages (older version, a basic Dark book, or the hiding in `CharacterSets.hidden` failing in the game). Others are mixed: Magna's 15 include spells of the Vermillions (Calidus Brachium Purgatory, Excelitius Leonum), William's 21 have 14 shared pages, Mimosa's 19 have 13, Kirsch's 17 have 12.
  - "let's say a 20% chance that the player gets a character exclusive grimoire, the only one not being acquirable from that is going to be like Word Soul Magic, and Anti Magic." Today the normal roll (`GrimoireAcceptance.grant`) never gives a character's book; they come from boss drops. One of one per world stays (owner, 29 December).
  - First a table for the owner: spells per character, which characters come out short, and the power numbers. Nothing is taken out or changed in strength before the yes. Saved page ids stay.
- Magna: his film (29 December) was shown again on 31 December; Fire is still in `NewLooks.WAIT`, so the game shows the old look until it is photographed and switched on.
