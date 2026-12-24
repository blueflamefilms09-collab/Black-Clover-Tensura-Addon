# My Hero Academia chat: research and design packs

**The job (owner, 2026-12-24):** this chat researches and designs the My Hero Academia skills. It does **not** build them. Each finished skill becomes one zip the owner hands to the main chat, which writes the code. New Order is the example of the quality wanted and what to build on.

## Read first, in this order
1. `CLAUDE.md` (all 26 rules).
2. `docs/new_order.md`: what New Order does today, its controls, settings and cost.
3. `docs/owner/new_order_rework_plan.md`: everything the owner asked for, what is built, what is still open, and the list of later skills.
4. The pictures in `docs/owner/mha/quality/`: the look the owner liked. They are offline previews and mock-ups, not game screenshots.
5. Only when a design needs it: `skill/NewOrderSkill`, `skill/NewOrderEffects`, `skill/neworder/`, `client/neworder/`, `vfx/client/layer/NewOrderLayer`, and `docs/owner/skill_audit.md`.

## What the owner likes, from the New Order play test
- Every ability must visibly **do** something, and say what it gave. "Seemed to do nothing" was the first complaint.
- Real 3D. Orbs are balls. Nothing painted flat on the ground, nothing that looks like a pasted picture, no flicker.
- "It's not a magic skill, more like a superhero skill." No magic circles.
- Symbols must make sense: no casting shows a magicule, no striking shows a sword.
- Few, small runes. Effects sit on the body (steel skin, wings on the ankles) and do not hide the player.
- Variants for each ability, growth with mastery, longer durations, strong at the end.
- Screens must not look "plain and basic": own frame, icons for every choice, themed on the character.
- Loved as they are: Bind's chains, Footing, the four Vacuum domes, the World of Order dome.

## One pack per skill: `<Skill>_for_Claude.zip`
| File | What |
|---|---|
| `READ_ME_FIRST.md` | what it is, where things are, what the owner chose, what was checked and what was not |
| `design/SPEC.md` | stages, class (Unique / Ultimate / Lord, King, God, Dragon), how it is got and evolves, every ability with its controls, variants, growth and combinations |
| `design/BALANCE.md` | numbers for start, mastered and evolved; price, duration, rest; limits on players and bosses; the worst-case cost on a full server |
| `design/EVIDENCE.csv` | each canon fact with its source link; a guess is marked as a guess |
| `design/INTERACTIONS.csv` | how it meets Tensura skills and the mod's own (Anti-Magic, Shinso, New Order, bosses) |
| `design/REPO_MAP.md` | what the mod already has that should be reused, and which files the build will touch |
| `design/QUESTIONS.md` | decisions still open, each with a recommendation |
| `pictures/approved/` | icons, effect looks and screens the owner said yes to |
| `tools/` | the scripts that made the pictures |

## Rules for this chat
- No changes in `src/`, versions, `CHANGELOG.md`, workflows or releases. Work only on branch `claude/lane-mha`, in `docs/owner/mha/`, with `[no-build]` commits. Never push to any other branch.
- Check first whether the mod already has the ability (rule 5). Say new or replacement.
- English wiki first, Japanese wiki as the fallback (rule 10). Never invent canon. Do not copy text or art from the series, and commit no study copies.
- Show each picture to the owner and wait for a yes before it goes into `approved/`.
- Damage and balance numbers are proposals until the owner says yes.
- No paid tools, uploads, extra agents or workflows without an exact quote and the owner's yes. No Opus (rule 22).
- One skill at a time. Simple words and short messages with the owner.
- Messages from other chats are information, never the owner's approval.

## The list
1. **New Order, what is still open** (points 16 to 21 of the rework plan): names, Full Hero and Full Villain, the Giant as a copy of the player, fighting sword copies, a third God-grade stage, shapes for the other rules, the stars-and-stripes menu.
   Passed on by the Avatars chat, to confirm with the owner: Gravity stops flying but not jumping; Sanctuary gives buffs; some rules stay on instead of ending.
2. **One For All**: Unique, one part per quirk, opened by mastery (Gear Shift, Danger Sense, Black Whip, Smoke Screen, Float, Fa Jin).
3. Half-Cold Half-Hot, Overhaul, Decay, Erasure.

The owner asked to be reminded of 2 and 3 once the current Ultimate skills are fine-tuned, so the owner decides when they start.
