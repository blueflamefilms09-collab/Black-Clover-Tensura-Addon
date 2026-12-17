# Lane SILVER-TONGUE: changelog text for main (branch `claude/lane-silver-tongue`)

Source of truth: `docs/owner/silver_tongue_pack/SILVER_TONGUE.md` (owner's pack). This is a NEW skill (nothing replaced, nothing deleted), built behind the SERVER setting `silverTongue`.
Nothing here has been seen in a running game: CI compiles, runs the pure tests and the server smoke test only. No Minecraft client was available to the lane session.

## Step 1: rules, settings, art
NEW
- `skill/pact/PactRules.java` (the pack's pure maths, unchanged) and `PactRulesTest` (the pack's 58,962 checks, run by JUnit; also run locally).
- `skill/pact/PactConfig.java` + `PactBoot.java`: SERVER file `nusmp/nusmp-pact-server.toml` with every setting of the pack (`silverTongue`, `pactMaxUsers`, `pactActiveDeals`, `pactActiveDealsUltimate`, `pactMaxShare`, `pactPower`, `pactTricks`, `pactLockEarly`, `pactDebt`, `pactMajin`, `pactGrowthMax`, `pactProtected`, `pactWager`, `pactWagerDaily`, `pactGraceSeconds`, `courtInPvp`).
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
