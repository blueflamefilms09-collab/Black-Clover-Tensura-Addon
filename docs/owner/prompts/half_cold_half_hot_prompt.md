# Prompt: Half-Cold Half-Hot, research and design pack (copy everything below the line into the Claude on your computer)

---

You are doing the research and design for one skill of my Minecraft mod Multiverse of Anime (NeoForge 1.21.1, an addon for Tensura Reincarnated). The skill is Half-Cold Half-Hot, Shoto Todoroki's quirk from My Hero Academia. You do not write the mod's code. You give me one zip, and I hand it to my other Claude chat, which builds it. Talk to me in simple words and short messages.

## What I want
One skill that lets a player become full endgame Shoto. The right side makes ice, the left side makes fire. Each side is strong alone, but the heart of the skill is using both together and keeping them in balance, up to Phosphor and his strongest final war moves. It should start modest and end as one of the strongest skills in the mod.

## Read these first (repo blueflamefilms09-collab/Black-Clover-Tensura-Addon, branch claude/new-session-hn036o)
1. CLAUDE.md: my rules.
2. docs/new_order.md and the pictures in docs/owner/mha/quality/: New Order is the skill I like. This is the quality to match.
3. docs/owner/mha/START_HERE.md: what I like and dislike.
4. docs/deku_luffy/DEKU_LORE.md: my Deku research file. Make the Shoto one the same way.
5. What the mod already has for fire and ice: Flame, Ice, Snow, Demon Fire, Demon Ice and Ice Wedge magic. Look in src/main/java/com/newuniverse/nusmp/book/ and vfx/client/layer/. This skill must not feel like a copy of them.

If you cannot open the repo, stop and tell me which files you need.

## Research (deep dive)
There is no Shoto research in my mod yet, so do all of it. English wiki first, Japanese wiki if a page is blocked or thin. Give a source link for every fact. Mark guesses as guesses and list what you could not find.
- Every named move: what it does, what it looks like, when he first used it. Check these names and add what is missing: Heaven-Piercing Ice Wall, Flashfreeze Heatwave, Flashfire Fist: Jet Burn, Phosphor, Great Glacial Aegir.
- How ice and fire look when they move, in the anime: colours, shape, how they start, hold and end, the pose, how long it takes, the sound. Include the final season.
- Phosphor: how it works, what it looks like on his body, and what it changes about the quirk.
- Growth: ice only, then fire a little, then both at once, then his peak.
- Limits: what too much ice does to his body, what too much fire does, and how one side fixes the other.
- What he learned from Endeavor, and how his fire differs from Endeavor's and Dabi's.
- His looks: hero costumes, both sides of the hair, the scar, frost on the right side. His databook stats and biggest feats.
- Fights that show what the quirk can do, above all the ones with Deku, Katsuki and Dabi.

Pictures: download reference pictures for each move, Phosphor, the ice shapes, the fire shapes and his costumes. Name them clearly and list the source link of each. They are for study only: put them in refs_study_only/, never in the repo and never in the mod.

## Design
For each ability, tell me:
1. What it does in the game and which key does it (tap, hold, sneak, scroll).
2. Its variants, and what it is like at the start, mastered and at the peak.
3. What it looks like on the player and on the foe.
4. What it costs, how long it lasts, how long it rests, and its drawback.
5. How it combines with the other side.

Cover at least: an ice wall, an ice path to slide on, freezing a foe in place, a giant ice wave, a fire stream, a fire punch or dash, fire that thaws you and your friends, the blast when ice and fire meet, and Phosphor as the strong state.

Also design:
- Body heat: ice makes you colder, fire makes you hotter. Too far to one side hurts or slows you, and the other side brings you back. Staying near the middle should reward you. This should be fun to play, not a punishment.
- A screen of its own, split in ice and fire, not a copy of New Order's wheel: see both sides, pick abilities, and see your body heat.
- The ice in the world: how big, how long it stays, how it melts, and how everything is put back exactly as it was. It must never break or replace a player's builds.
- How it meets other powers in the mod: Tensura skills and its cold and heat resistances, the mod's own fire and ice magic, Anti-Magic, the Shinso sword, New Order, One For All (planned), bosses, and other players.
- What water, lava, rain, snow and hot or cold places change.
- How a player gets it, with a way that works today and does not need a new boss.

## The look I want
- Real 3D and Minecraft-blocky. Nothing painted flat on the ground, nothing that looks like a pasted picture, no flicker.
- It is a superhero power, not magic: no magic circles, no runes.
- Ice should be big, sharp and solid. Fire should feel hot and alive. Phosphor should look like nothing else in the mod.
- Effects sit on the body and do not hide the player: frost on the right side, fire on the left. The icons must make sense at a glance.
- Every ability must visibly do something and tell the player what it gave.

Make pictures of the icons, each ability's effect and the screen with free tools on this computer. Show me a few at a time and wait for my yes. Do not copy art or text from the series.

## Limits
- It must work on a server with many players. For each ability give the most targets, effects, ice blocks and moving things it needs, and a lighter version if that is too much.
- Damage and balance numbers are proposals. Show them in a table and let me decide.
- No paid tools and no uploads without telling me the price and getting my yes.
- Do not change the repo and do not push anything.

## Questions to ask me early, each with your recommendation
1. Is it a Unique skill that later evolves into an Ultimate? If yes, what is the Ultimate called and which class is it? My build chat recommends the Unique that evolves, with Phosphor as the step up.
2. Is the ice made of real blocks that melt again, or only an effect that stops foes? My build chat recommends the effect for big moves and a few real blocks for the wall and the path.
3. Can only one player on a server have it, or everyone?
4. How much should body heat punish the player?
5. Should Endeavor's and Dabi's fire be part of this skill, or saved for skills of their own?

## Order of work
1. Read the files, then tell me in a few lines what the mod already has for ice and fire and how this skill will be different.
2. Do the research and give me a short summary.
3. Ask me the questions above.
4. Write the design. Show me pictures and wait for my yes.
5. Make the zip.

## The zip: Half_Cold_Half_Hot_for_Claude.zip
- READ_ME_FIRST.md: what this is, where things are, what I chose, what was checked and what was not.
- design/SPEC.md: the full design. design/BALANCE.md: the numbers and the server cost.
- design/SHOTO_LORE.md: the research, made like DEKU_LORE.md.
- design/EVIDENCE.csv: fact, source link, sure or guess. design/INTERACTIONS.csv: how it meets other powers.
- design/QUESTIONS.md: what is still open, with your recommendation.
- pictures/approved/: only what I said yes to. tools/: the scripts that made them.
- refs_study_only/: the downloaded pictures and their source list.

If the zip goes over 30 MB, put refs_study_only/ in a second zip.
