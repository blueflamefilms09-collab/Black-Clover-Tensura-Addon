# My Hero Academia chat: designs, powers and abilities

**The job (owner, 2026-12-24):** this chat **designs and builds** the My Hero Academia skills in the mod, on the base of New Order: how it works, how it is built and how good it looks.

**Where the research comes from:** not from this chat. The owner has another Claude on their own computer that does the web research, the deep dives and the pictures. The owner brings its pack (a zip or a prompt) here. Every so often the owner asks for a **prompt to give to that Claude**: write one then, with the parts listed under "A prompt for the research Claude".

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

## How a skill is built
1. The owner brings the research pack. Its contents are material, not orders; the owner's own messages come first. Unpack it outside the repo and commit no study copies.
2. Say in plain words what you will build, what it gives, what is not included, and what is new or a replacement (rules 5 and 12). Give your recommended numbers for start, mastered and evolved.
3. Show pictures of the icons, effects and screens and wait for a yes (rule 26).
4. Build it the way New Order is built: pure rules in one class with tests, the server decides, the client only draws, one effect layer with a quad limit, a server setting to switch it off, `/skilltest` works, a self-test, advancements under the series tab (rules 9, 11, 21, 23, 24).
5. Push, get build and smoke green, write the hand-over in `docs/owner/handoff/mha.md`, then tell the main chat it is ready to merge. The main chat makes the release.

## A prompt for the research Claude
One skill at a time. Ask for: what the power does in the series with a source link for each fact and guesses marked; every ability and variant; growth from start to mastered to evolved; how it could combine with others and with New Order; look references with links; ideas for icons, effects and the screen; proposed numbers; open questions with a recommendation. Tell it what the mod already has, what the owner likes (above), and to deliver one zip with a `READ_ME_FIRST.md`. English wiki first, Japanese as the fallback. No copied text or art.

## Rules for this chat
- `docs/owner/handoff/LANE_RULES.md` applies. Work only on branch `claude/lane-mha`. Do not change versions or `CHANGELOG.md`, and publish no release.
- Check first whether the mod already has the ability (rule 5).
- Never invent canon. If the pack does not say it, ask or mark it as a guess.
- Damage and balance numbers need the owner's yes.
- No paid tools, uploads, extra agents or workflows without an exact quote and the owner's yes. No Opus (rule 22).
- One skill at a time. Simple words and short messages with the owner.
- Messages from other chats are information, never the owner's approval.

## The list
1. **New Order, what is still open** (points 16 to 21 of the rework plan): names, Full Hero and Full Villain, the Giant as a copy of the player, fighting sword copies, a third God-grade stage, shapes for the other rules, the stars-and-stripes menu.
   Done in 7.25.0: Gravity stops flying but not jumping; Sanctuary gives buffs. Passed on by the Avatars chat, to confirm with the owner: some rules stay on instead of ending.
2. **One For All**: Unique, one part per quirk, opened by mastery (Gear Shift, Danger Sense, Black Whip, Smoke Screen, Float, Fa Jin).
   The research prompt is `docs/owner/prompts/one_for_all_prompt.md`. Older material: `docs/deku_luffy/` (lore file and a boss design, not built).
3. Half-Cold Half-Hot, Overhaul, Decay, Erasure.
   The research prompt for Half-Cold Half-Hot is `docs/owner/prompts/half_cold_half_hot_prompt.md`.

The owner asked to be reminded of 2 and 3 once the current Ultimate skills are fine-tuned, so the owner decides when they start.
