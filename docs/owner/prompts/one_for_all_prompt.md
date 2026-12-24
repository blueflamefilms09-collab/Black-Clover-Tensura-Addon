# Prompt: One For All, research and design pack (copy everything below the line into the Claude on your computer)

---

You are doing the research and design for one skill of my Minecraft mod **Multiverse of Anime** (NeoForge 1.21.1, an addon for Tensura Reincarnated). The skill is **One For All** from My Hero Academia. You do not write the mod's code. You give me one zip, and I hand it to my other Claude chat, which builds it. Talk to me in simple words and short messages.

## What I want
One skill that lets a player become **full endgame Deku**. Each quirk inside One For All is its own part, opened as mastery grows: **Blackwhip, Float, Smokescreen, Danger Sense, Fa Jin and Gearshift up to Top Gear**, on top of the raw power (Full Cowl, the smashes, Shoot Style, Air Force). It should start modest and end as one of the strongest skills in the mod.

## Read these first (repo `blueflamefilms09-collab/Black-Clover-Tensura-Addon`, branch `claude/new-session-hn036o`)
1. `CLAUDE.md`: my rules.
2. `docs/deku_luffy/DEKU_LORE.md`: a big Deku research file I already have. **Do not redo it.** Check it, fix it and fill its gaps.
3. `docs/deku_luffy/DEKU_LUFFY_MASTER.md`, sections 2, 4.1 and 5.1: an older design for a Deku boss, his drops and a first idea of this skill. None of it is built. Use what is good and say what you changed.
4. `docs/new_order.md` and the pictures in `docs/owner/mha/quality/`: New Order is the skill I like. This is the quality to match.
5. `docs/owner/mha/START_HERE.md`: what I like and dislike.

If you cannot open the repo, stop and tell me which files you need.

## Research (deep dive)
English wiki first, Japanese wiki if a page is blocked or thin. Give a source link for every fact. Mark guesses as guesses and list what you could not find. Look for what the lore file is missing:
- **How each quirk looks when it moves**, in the anime: colours, shape, how it starts, holds and ends, the pose, how long it takes, the sound. Include the final season.
- **Growth of each quirk** from the first use to its peak, and how Deku combines them.
- **Limits and recoil**: broken limbs above the safe percentage, Gearshift's time limit and what comes after, Danger Sense being overloaded.
- **The past holders**: names, looks, when they appear.
- **One For All and New Order** (Star and Stripe): what the story says, for how the two skills should meet in the mod.
- The databook stats the lore file could not get.

**Pictures:** download reference pictures for each quirk, the Full Cowl stages, Overdrive, Deku Overlay and the holders. Name them clearly and list the source link of each. They are for study only: put them in `refs_study_only/`, never in the repo and never in the mod.

## Design
For the raw power and for each quirk, tell me:
1. What it does in the game and which key does it (tap, hold, sneak, scroll).
2. Its variants, and what it is like at the start, mastered and at the peak.
3. What it looks like on the player and on the foe.
4. What it costs, how long it lasts, how long it rests, and its recoil.
5. How it combines with the other quirks. At least: Faux 100 Percent, Blackchain, Overdrive, Transmission, fast flight, the slowed smoke, Deku Overlay.

Also design:
- **The percentage**: the player chooses how much power to use. Too much for their mastery hurts them.
- **A screen of its own**, made for One For All and not a copy of New Order's wheel: pick quirks, see what each gives, see the percentage and the recoil.
- **How it meets other powers** in the mod: Tensura skills, Anti-Magic, the Shinso sword, New Order, bosses, and other players.
- **How a player gets it.** The Deku boss is not built, so give a way that works without him and one for later.
- **Passing it on** to another player, and the embers that stay behind. Say if it is worth building in the first version.

## The look I want
- Real 3D and Minecraft-blocky. Nothing painted flat on the ground, nothing that looks like a pasted picture, no flicker.
- It is a **superhero power, not magic**: no magic circles, no runes.
- Effects sit on the body and do not hide the player. The icons must make sense at a glance.
- Every ability must visibly do something and tell the player what it gave.

Make pictures of the icons, each quirk's effect and the screen with free tools on this computer. Show me a few at a time and wait for my yes. Do not copy art or text from the series.

## Limits
- It must work on a server with many players. For each ability give the most targets, effects and moving things it needs, and a lighter version if that is too much.
- Damage and balance numbers are proposals. Show them in a table and let me decide.
- No paid tools and no uploads without telling me the price and getting my yes.
- Do not change the repo and do not push anything.

## Questions to ask me early, each with your recommendation
1. Is it a Unique skill that later evolves into a God-class Ultimate, or a God-class Ultimate from the start? My older design says God class, my newer note says Unique. My build chat recommends the Unique that evolves.
2. In which order do the quirks open, and at what mastery?
3. Can only one player on a server have it, or everyone?
4. How hard should the recoil be?

## Order of work
1. Read the files, then tell me in a few lines what is already there and what is missing.
2. Do the research and give me a short summary.
3. Ask me the questions above.
4. Write the design. Show me pictures and wait for my yes.
5. Make the zip.

## The zip: `One_For_All_for_Claude.zip`
- `READ_ME_FIRST.md`: what this is, where things are, what I chose, what was checked and what was not.
- `design/SPEC.md`: the full design. `design/BALANCE.md`: the numbers and the server cost.
- `design/EVIDENCE.csv`: fact, source link, sure or guess. `design/INTERACTIONS.csv`: how it meets other powers.
- `design/QUESTIONS.md`: what is still open, with your recommendation.
- `design/LORE_FIXES.md`: what to correct or add in `DEKU_LORE.md`.
- `pictures/approved/`: only what I said yes to. `tools/`: the scripts that made them.
- `refs_study_only/`: the downloaded pictures and their source list.

If the zip goes over 30 MB, put `refs_study_only/` in a second zip.
