# Plan: choose how you get your grimoire (full trial, semi-random, fully random)

Status 2026-12-24: **a plan only. Nothing is built.** Source: a player's post (VortalisV2): getting a grimoire takes too long and feels odd; offer a fully random or a semi-random build where you pick your class and maybe the leaves. Read from the code, not played.

## How it works today (from the code)
1. Reach the soul size (`multiverse.minEp`, default 20,000 EP).
2. You get a **Grimoire Summons** item (`WizardSystem.summon`), right-click it, you are carried to the **Tower Wizard's library**.
3. Talk to the wizard: **30 questions in five parts** (nature, hearth, blood, origin, resolve; `Questionnaire`, `LongQuestions`, setting `wizard.longQuestionnaire`, default true). The answers decide the magic, the kingdom, the race blood, the social class and the leaves (3 / 4 / 5; random answers give 78 % / 19 % / 3 %, the best answers give 4 or 5; `LeafRoll`).
4. The grimoire flies to you. (The older way, praying at the altar, is used when `wizard.mode` is off.)

The "too long" part is step 3 (30 questions) and the chain of steps 1 to 3.

## What I would build (smallest first)
A short **first screen** when you talk to the wizard, three buttons:

| Path | What the player does | What is decided for them |
|---|---|---|
| **The full trial** (today's sheet, kept as it is) | answers 30 questions | everything, from the answers |
| **Chosen path** (semi-random) | **picks the magic** from the list of magics open to them (and, as a second click, the kingdom) | leaves rolled with the random-answer odds (78 / 19 / 3 %), blood and social class rolled |
| **Fate** (fully random) | one click | everything rolled, same odds |

**Leaves are the balance point.** Letting players pick 5 leaves for free would make the question trial pointless. Proposal: on the chosen path **leaves are rolled**, and a server setting `wizard.choice.leaves` (default `ROLL`) can be set to `PICK` (the player picks 3 to a cap) for servers that want it; the cap defaults to 4, and 5 still needs the forbidden-start rule exactly as today. The full trial stays the only road to a likely 4 or 5. **Decision for you:** is that right, or should a chosen path give a small leaf penalty or none?

## Not included
- No change to any damage, EP or skill number; no change to the 30 questions (kept, still the default road).
- No change to the Summons item, the 20,000 EP gate or the library trip (these are the other "too long" parts: say if you want the Summons step skipped for players who choose Fate).
- No change to the altar way. Grimoire skills and the "weak iconic moves" are a separate job.

## Design (so the build is small and safe)
- **Server** (rules 9, 11): the choice is a new packet `wizard_choice` (client to server): `mode` (0 full, 1 chosen, 2 fate), `magic id`, `kingdom id`, `leaves`. The server **validates everything**: the player must be at the wizard with no grimoire and no open sheet, the magic must be in the pool the server builds for that player (`MagicFlavors.pool` or the starter pool, the same pool the full trial uses), the leaves are clamped by the setting, and 5 leaves obey `forbiddenStart`. Anything else is refused. State: one small map entry per player (like the existing `PENDING`), cleared on logout.
- **Result:** a new pure function `Questionnaire.resultFromChoice(...)` builds the same `Result` the sheet builds, so the rest (`arrive`, `Heritage`, the cover, devil cover for forbidden) is reused untouched. Pure tests: pool check, clamp, odds over 60,000 seeded rolls, forbidden-start.
- **Client:** one new small screen `GrimoireChoiceScreen` (rule 26: unique design, mock-up for your approval FIRST), with a magic list screen reusing the questionnaire frame. Old sheet screen unchanged.
- **Settings:** server `wizard.choiceScreen` (default true; false = go straight to the 30 questions as today), `wizard.choice.leaves` (ROLL / PICK), `wizard.choice.maxLeaves` (4).
- **Admin / tests** (rules 21, 23): `/multiverse wizard choice <player> full|chosen|fate [magic] [leaves]` forces a path for a test without the EP or the library trip; `/multiverse wizard choice reset <player>` clears an open choice; self-test prefix `wizard.choice` (added to the smoke list before `tier`).
- **Advancements** (rule 24): none needed for the choice itself; the grimoire advancements already fire from `wizard.questionnaire` (the same event is fired on every path, so they keep working).
- **Cost:** two small packets per grimoire per player (once in a lifetime), one map entry; nothing per tick.

## New vs replacement (rule 5)
All NEW. Nothing replaced; the full trial stays the default road.

## Order of work
1. Your answers below. 2. Mock-up of the choice screen (picture) for your yes. 3. Pure rules + tests + packet + server. 4. Screen. 5. Release, then the player-facing guide page.

## Questions for you
1. Leaves on the chosen path: rolled (my recommendation), pickable up to a cap, or something else?
2. "Class": did the player mean the **magic** (my reading) or the **social class** (commoner / noble)? I can offer both on the chosen path.
3. Should **Fate** give a small reward for trusting luck (a number: needs your word), or none?
4. Keep the full trial as the default button, or make the quick paths the default?

## Owner's answers (2026-12-24)
1. **Leaves are rolled** on the chosen path (no pick setting needed: `wizard.choice.leaves` is dropped from the build, one less setting).
2. **The chosen path picks the magic** (not the social class).
3. and 4. not answered yet. Working assumptions until you say otherwise: **Fate gives no reward**, and **the full trial stays the default button**.

Next step: a mock-up picture of the choice screen for your yes (rule 26), then the build.

## Owner's answers, second message (2026-12-24)
- Leaves: rolled (confirmed).
- "Class" = the **social class**, and classes should have **real effects** ("commoner gives extra XP from anything in my mod"). Today `multiverse/SocialClass` (Royalty, Noble, Commoner, Peasant) is **flavour only** and gives nothing. So this is NEW gameplay and every number needs the owner's yes.
- Earlier the owner also said the chosen path "should pick the magic". **Open: does the chosen path pick the magic AND the social class?** (my reading: yes, both.)
- Fate: a **luck-based reward**, small to big. Numbers below are PROPOSALS only.
- Full trial default: explained to the owner (it only decides which button is highlighted first); answer pending.

### Proposal: what each social class does (numbers are guesses for the owner to change)
| Class | Idea | Proposed effect |
|---|---|---|
| Commoner | works hard, learns fast | +10 % EP and mastery gain from every source |
| Peasant | survives with nothing | +10 % max health, small hunger saving |
| Noble | born to mana | +10 % magicule/mana pool and regen |
| Royalty | rarest | +5 % to all three above, and a small price discount at the Hub merchant |
Server setting per class multiplier (default as above, 0 = off), so a server can retune or switch the whole thing off; applied through the existing balance hooks, per player UUID, no per-tick scans.

### Proposal: Fate luck reward
One roll when Fate is taken: 70 % small (one-time +10 % mastery gain for 1 hour), 25 % medium (+25 % for 3 hours and one extra skill page), 5 % big (a permanent +5 % EP gain, only once per player). Bounded: one roll per player per grimoire.

### Not yet known
"Make certain aspects of the Black Clover system function for my mod entirely": which aspects? (to be asked)

## Owner's answers, third message (2026-12-24)
- **Fate reward: yes** (the proposal above: 70 % small, 25 % medium, 5 % big permanent +5 % EP gain once per player). Numbers can still be retuned by server setting.
- Social class should have an impact **across the whole mod**, not only the grimoire (EP, mastery, health, mana, prices, and the other systems).
- Chosen path: owner is unsure whether to pick both magic and class. **My recommendation: pick the magic, roll the class** (if you could pick the class too, everyone would pick the best one and class would mean nothing; a rolled class is also what makes Fate and the full trial feel different). Waiting for the owner's word.
- Asked: what other Black Clover systems could work across the mod (Beast Wills, Djinn, ...): ideas in the reply to the owner, to be picked.

## Owner's answers, fourth message (2026-12-24)
- **Decided:** the chosen path picks the MAGIC only; social class and the other stats are ROLLED. (Replaces the open question above.)
- New direction: the grimoire becomes a journey (locate a Wizard Tower, quests, the Mystic of the Multiversal Realms, the Magic Knight entrance exam). Prompt for the other Claude: `docs/owner/prompts/wizard_tower_and_entrance_exam_prompt.md`. The build of the choice screen waits for that pack.
