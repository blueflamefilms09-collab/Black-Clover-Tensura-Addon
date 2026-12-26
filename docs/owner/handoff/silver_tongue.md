# Lane SILVER-TONGUE: changelog text for main (branch `claude/lane-silver-tongue`)

Source of truth: `docs/owner/silver_tongue_pack/SILVER_TONGUE.md` (owner's pack). This is a NEW skill (nothing replaced, nothing deleted), built behind the SERVER setting `silverTongue`.
Nothing here has been seen in a running game: CI compiles, runs the pure tests and the server smoke test only. No Minecraft client was available to the lane session.

## Step 1: rules, settings, art
NEW
- `skill/pact/PactRules.java` (the pack's pure maths, unchanged) and `PactRulesTest` (the pack's 58,962 checks, run by JUnit; also run locally).
- `skill/pact/PactConfig.java` + `PactBoot.java`: SERVER file `anime_multiverse/pact-server.toml` with every setting of the pack (`silverTongue`, `pactMaxUsers`, `pactActiveDeals`, `pactActiveDealsUltimate`, `pactMaxShare`, `pactPower`, `pactTricks`, `pactLockEarly`, `pactDebt`, `pactMajin`, `pactGrowthMax`, `pactProtected`, `pactWager`, `pactWagerDaily`, `pactGraceSeconds`, `courtInPvp`).
- Pack art copied into resources unchanged: `textures/gui/silver_tongue/*` (scroll parts), `textures/skill/silver_tongue/*` (43 moving icons), `textures/skill/silver_tongue.png` + `mephisto.png` and their strips in `textures/skill/anim/`, `textures/item/pact_contract_*` (the books). `skill_icons.json` got `silver_tongue` and `mephisto` appended (styled + animated).
KEPT: everything else.
COST: none yet (no runtime code).

## Step 2 to 5: the deal maker (server, items, screens)
NEW
- Skills (registered last in NUSkills): `silver_tongue` (Unique, mastery 1,000), `mephisto` (Ultimate, class GOD), `client_under_contract` (Unique). Modes of the first two: Make a Deal, Contract Book, End a Deal, Storage; the partner skill: My Contracts, Borrowed, Storage, End a Deal.
- `skill/pact/`: `PactDeal` / `PactGood` / `PactWorth` / `PactWords` (pure), `PactStore` (SavedData `nusmp_pact`, versioned; deals, per-player kept/broken, debts, voice settings, blocks, storage, pending deliveries, 30-day log), `PactService` (write book, sign in one step with `PactRules.whyNot` on live facts, refuse, take back, end, fault/warning/broken, the 5 s sweep, attribute modifiers), `PactGoods` (items, skills copy/lend/give, attributes), `PactMail` (what waits for an offline player), `PactDebts`, `PactStorage` (chest pages), `PactVoice` (subtitle lines, text only), `PactNet` (ONE ask packet up, ONE tell packet down, both bounded), `PactBookItem` (4 books: `pact_contract`, `pact_contract_mephisto`, `pact_contract_signed`, `pact_contract_signed_mephisto`; right click reads, pressing it on a player puts it in his free hand).
- Client: `client/pact/PactScreen` (Deals home, Deal Desk with scale and switches and picker lists, Contract Book, Voice and help; one class, two skins) and `PactBookScreen` (the open contract; Sign half a second after opening; a "Think again" page on a red deal). Uses the pack's scroll parts.
- Admin (rules 21, 23): `/pact grant <player> [silver|mephisto]`, `/pact list [player]`, `/pact log <player>`, `/pact end|undo <deal>`, `/pact fault <deal>`, `/pact age <deal> <hours>` (the time limit runs out now; the sweep runs at once), `/pact clear <player>`, `/pact power <player>`; for everybody `/pact offers on|off`, `/pact block <player>`. `/skilltest` covers the new skills through the registry.
- Self-tests: `pact.skills`, `pact.store`, `pact.flow` (in SMOKE_EXPECT). Pure tests: `PactRulesTest` (58,962 checks), `PactDealTest`.
COST (worst case): no per-tick work. One server sweep every 100 ticks reading only OPEN/RUNNING deals (at most a few hundred); one 5 s reconcile for players who are in a running deal; one ask per 5 ticks per player, one answer to that player only; desk lists capped at 200 skills / 36 items / 60 players, list at 60 deals; store capped at 20,000 deals, 600 log lines, 200 pending things per player.
KNOWN GAPS (honest): goods built are items, skills (copy/lend/give), 12 attributes of the pack's 14 (no single attribute exists for magic power, physical defence, resistance), deal power. NOT built: awakening souls, name as a good, skill ways share / single mode / shell / take away / forbid / lock, lectern reading, 256-per-slot storage (slots hold 64), the "fewer moving things" flag is the vanilla particles setting. Nothing was seen in a game.

## Step 6-7: tricks, Mephisto
NEW: `skill/PactFight` (ten tricks: Handshake, Gag Clause, Small Print, Collection, Pay in Parts, Loan, Honeyed Words, Read the Room, Witness, Poker Face; seals map capped at 512, Your Word on every blow), `skill/PactPower` (pure table + `PactPowerTest`), `skill/PactMephisto` (Enter Mind = camera inside a deal partner's head, sneak to return, invulnerable meanwhile; built powers: Default incl. Foreclosure, Liquidate, Asset Freeze, Exchange, Ironclad, Rewrite, Conduct, House Always Wins, Grand Finale, True Form; Fifth One Free), evolution Silver Tongue (mastered + 1,000,000 max magicule) -> Mephisto in the 5 s sweep.
NOT BUILT (see the last section for the final list).

## Step 9 (part): more Mephisto powers
NEW: Blackmail, Null and Void, Insurance, Surrender (mobs only, not bosses, never players), Ink Wings (flight toggle, cleared at logout/death), Counteroffer (10-tick window; the "too early" penalty is not built). Debt Collector, The Vault, Merger and the Wager Table are still not built.
NEW: The Court (deviation: the three laws are not chosen; it is always one law, "every blow in 24 blocks also hurts the striker 10 %", for 20 s, one per owner) and Last Bargain (a passive: a lethal blow leaves a Mephisto at 30 % health for all his magicule, once per 20 minutes; the other two price options are not built).
NEW: 3 advancements in the skills tab (learn_silver_tongue, learn_mephisto, learn_client_under_contract), hand-written like the other learn_* files (the generator does not own that folder).
NEW: Wager Table as `/pact wager coin|dice|high <stake>` (Mephisto, setting pactWager, daily limit, server roll, stake at most a tenth of max magicule, PactRules odds). Magicule stakes only; no items, no skills, no duel, no table screen.
NEW: Marionette (the foe is pushed as you move for 5 s, bosses 1 s; capped at 64 at once; players cannot tear the strings by jumping).

## Fix after the owner's first game test
- Every skill key now opens the Deals home page of the scroll (was: Make a Deal opened the desk at once). The modes are the buttons on that page.
- Glitching art: the pack's 3x-fine textures were drawn with the game's nearest-neighbour filter (shimmer, torn edges); every pack texture is now switched to linear filtering once. Doubled/smeared text: each string was drawn twice with a shifted copy; now one pass. Overlapping labels on the home page (four long names at 42 px spacing): drawn at 0.7 scale.
- Not yet confirmed in game; if something still glitches, a screenshot and the window size / GUI scale would pin it down (the scroll scales down as a whole when the window is small, which softens the text).

## Final build step (everything the lane could still add)
NEW powers: Forgery (the next blow on you within 10 s is turned on another foe), Clerks (up to 6 foes held by the sleeve: Slowness VI 15 s), Debt Collector (deviation: no bailiff entity; for 30 s two blows every 3 s, raw 12 + 0.8 per seal, on one foe, capped at 64 hunts), Hostile Takeover (tamed creatures of others within 24 blocks that have no more EP than you fight for you for 30 s, then go home), Encore (repeats the last power a deal partner used within 48 blocks in the last minute; at full strength, not 60 %), The Vault (deviation: not a door to a hall; a second chest of 108 places opened anywhere, not in a fight).
NEW deal feature: a task on a deal ("Defeat N <mob>", picked from a list on the desk): the partner's kills count on the server, the deal is kept and ends when done, and breaks when the time limit runs out first. A book written for anybody with a task is the bounty.
FINAL NOT-BUILT LIST (honest): Merger (two skills in one slot); group deals (up to 6 players); deals with creatures and villagers; the Edit passive; Infernal Body, Nobody Reads Mine, The Small Letters, Executor, Open Ledger, Devil's Luck, Intimidation, Company of Mine, Binding Contract and the other always-on passives; Good price (trader prices) and the three other always-on parts of Silver Tongue except Your Word; Wager Table screen, items/skills as stakes and the duel; payments in parts as a deal rule; awakening souls and names as goods; the TR Nightmare god-skills switch; voice recordings (text only, no credits spent); Last Bargain's other two price choices; The Court's choice of laws.

## Passives added last
Infernal Body (30 % less fire damage; darkness and spiritual damage are not covered, holy is not 15 % worse), Devil's Luck (one blow in ten misses a Mephisto; the Looting II part is not built), Executor (a foe that dies with your seals gives 5 % magicule back; the seals do not jump to the next foe).

## Villager deals
A book that only gives items, pressed on a villager: taken at once, counted as a kept deal, Hero of the Village 30 min. Other creature deals (naming, submitting creatures) are not built.

## Second in-game bug (owner's screenshot)
Icons on the Deals page were vertical stripes: the strips lived in textures/skill/ with an animation .mcmeta, and the game did not give the screen the whole strip. The screen now draws copies in textures/gui/silver_tongue/icons/ (no .mcmeta; originals kept). Also fixed: labels overlapping (two short lines now) and the help box cutting its text (wrapped over two lines).

## Third in-game round
- Text too small: the scroll and the book used to shrink to fit and never grew; they now scale UP to fill the window (at most 2.5x), so the text is as large as the window allows. Labels on the Deals page 0.85 instead of 0.7.
- Icons: still animated (the screen steps through the 12 frames itself); the copies without .mcmeta only keep the game from cutting the strip.
- Voices: NO recordings exist. By the owner's rule nothing is spent without a price and a yes; the lines show only as a short subtitle on the action bar. 135 lines x 2 languages = 270 recordings, 12,053 letters (English 8,387, Japanese 3,666). The ElevenLabs connector in this session could not read the account usage (it needs re-connecting with more access), so the exact price is not known. If 1 credit = 1 letter it is about 12,000 credits.

Voice wiring: unfair_target now plays to the maker when the book he writes is a red deal (otherwise offer_sent). how_1 plays on first use.

## Voices as chat messages (owner's decision, no recordings)
Every voice line now appears as a chat message ("The Lady: ...", in the player's chosen voice and language) instead of an action-bar subtitle, and a Silver Tongue / Mephisto holder also gets an `idle` or `low_health` line now and then at random (about once in 7 minutes, limited to once in 10 / 5 minutes by PactVoice). No ElevenLabs credits were spent; recordings can be added later with the same ids.

## Client Under Contract is an EXTRA skill (owner, servers cap Unique skills)
It was registered as Unique; it is now Extra (it still costs nothing, is given by signing a deal and removed with the last deal). Same id, so nothing else changes. A player who already has it keeps it.

## Round with the owner's friends (2026-12-19)
- Voice recordings (owner's yes, small): 9 English lines, 3 voices x 3 moments (signed, warning, done), made with ElevenLabs library voices (Andrew for D'Arby, Beth for Akeno, Arkadius for Master Wu; invented performances, not the real actors), about 285 credits. Files sounds/pact/*.ogg, events pact.<id>, played only to the one player (setting: voice, loudness; English only). Every other line stays chat text. The voices are now called D'Arby (the gambler), Akeno and Master Wu (with Lloyd's manner) in the menu and in chat.
- Guide book: each new maker gets a written book (8 pages) once, each new client a short one.
- Layout: everything on the scroll and in the book is cut (scissor) at the paper edge; the Task button moved inside the paper.
- Mastery: every signed deal gives the maker 100 mastery (Silver Tongue 1,000), and Mephisto now needs the mastery, 1,000,000 max magicule AND at least 10 counted deals (setting pactEvolveDeals, 0 = off).
- Client Under Contract is Extra (c5d93af2).

## Icons redone (main's request)
Silver Tongue, Mephisto and Client Under Contract icons are new 32 px pixel art in a steel palette (bright silver scales on a dark shaded steel disc, steel frame; Mephisto iron and crimson with horns; Client a sheet with a red seal), made by tools/pact/gen_deal_icons.py; the 12-frame strips (textures/skill/extra and anim) have a travelling glint. The old files are kept in textures/skill/classic/pact_old/. The name colour change to silver (6.94.0) is untouched.

Icons, second pass (owner liked the ORIGINAL scales-and-contract icon, wanted it fine-tuned): redrawn crisp in the same composition (gold frame, scales, sealed contract; Mephisto indigo with the crown), no blur; Client Under Contract keeps its original sealed hand. The steel version of the first pass is in git history (30d3dbf9).

## Storage like the Predator (owner: "YES YOU SHOULD") - REPLACED (old chest kept as fallback)
- The Storage mode (Silver Tongue, Mephisto, Client Under Contract) now opens **Tensura's own spatial storage**, the system the Predator uses: `ISpatialStorage` implemented on the skills, `SpatialStorageContainer`, Tensura's screen with scroll bar, its sound, saved in the skill's own data ("SpatialStorage"). Read from the real bytecode (CI API dump), not guessed.
- Size: 135 places (Mephisto 243), up to 256 per stack (Predator: 63 / 128). Code: `skill/pact/PactSpatial.java`.
- Goods in the old paged chest are moved in the first time the new storage opens (nothing lost, nothing doubled); anything that does not fit stays in the old list. The old chest still opens for the Vault and when the player has no deal skill to hold the new one.
- Not seen in a game. Risks: the Tensura screen's behaviour with 135/243 places (Predator has 63) - if it scrolls badly, lower `PLACES`.
- Worst case: one container of <=243 stacks built per press, no ticking work, no extra packets beyond Tensura's one open packet.

## Fix: scroll and book cut off on the right (owner screenshot, 2026-12-21)
- Cause: the clip rectangle (`enableScissor`) works in screen coordinates and ignores the scale-up of the scroll, so everything right of a fixed line was cut ("Silver To", only two and a half icons). Now the rectangle is converted with the same scale and offset in `PactScreen` and `PactBookScreen`. No other cost change.

## Storage is now the Vault of Contracts (owner, 2026-12-21) - REPLACED (the old item storage is kept, behind an admin command)
- The Storage button / mode no longer opens an item storage (Tensura's screen opened nothing in game). It opens `PactVaultScreen`: a steel vault wheel. Turn it once round (drag with the mouse, or A / D, or the arrow keys), with a ticking sound each 30 degrees and an iron door clunk when it opens. Then every contract the player is a party to is a small vault, 4 per screen, with the deal's name, the other player's name, the state (in force / waiting / kept / broken) and the number; click a vault to read that contract (the contract book). Arrow keys or the < > buttons flip the pages. With 0 contracts there are 0 vaults ("Empty" frames), each deal brings one.
- No new packet, no new server logic: it uses the contract list the server already sends (`op list`, at most 60 contracts, asked on opening and when the door opens). Client cost: a few hundred fills per frame.
- Kept, not removed: the item storage code (`PactStorage`, `PactSpatial`, the Tensura spatial storage) and every item already in it. Admins (and the owner, permission 2) open it with `/pact oldstorage`. Mephisto's Vault power is unchanged.
- Admin test: `/pact grant`, `/pact age`, and any deal made with `/pact` commands fill the vaults.
- Not seen in a game. Sounds are the game's own (lever click, iron door, chain, page turn), no new audio file.
