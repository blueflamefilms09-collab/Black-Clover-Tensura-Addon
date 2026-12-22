# Prompt: one system that takes a player from Normal mode up to Hell Mode (copy everything below the line into the other Claude session)

---

You are working on the NeoForge 1.21.1 mod **Multiverse of Anime** (package `com.newuniverse.nusmp`, needs Tensura Reincarnated). Repo: `blueflamefilms09-collab/Black-Clover-Tensura-Addon`. Read `CLAUDE.md` first (26 owner rules). Talk to me in simple words. The source always wins over notes: check what is really built first.

## What I want (my words, from a voice message)
A system **in my mod** that lets a player go from **Normal mode all the way up to Hell Mode**, if there is a way to do it. Today "Hell Mode" exists only as the Summoner skill's own slow-growth levels (`docs/owner/summoner_pack/9_HELL_MODE_AND_MAGIC.md`, `hell_mode/src/HellRules`, `HellMode`: slow start, no last level, strongest in the end, EP is never cut, only the growth is slower). I want the idea lifted into the whole mod as a **mode ladder**: Normal -> harder steps -> Hell Mode, with bigger risk and bigger reward at every step.

## Questions you must ask me BEFORE designing (one short list, I answer, then you continue)
1. Is it per player (each chooses and can climb) or per world (admin sets it for the server)? My guess: per player, with an admin cap per server.
2. Can a player go back down? Is there a cost to climb (an item, a quest, a boss, EP)?
3. What gets harder at each step (enemy strength, EP growth speed, death penalty, fewer healing items, boss mechanics) and what is the reward (drops, EP bonus, titles, cosmetics, access to content)? Never cut a player's EP; slow the growth instead.
4. How many steps, and what are they called (I like in-world names, not just numbers)?
5. How does it interact with the Summoner's own Hell Mode levels, the dungeon floors and the realms? (The Summoner levels must keep working; old saves must load.)

## Then build (propose first, wait for my yes, then vertical slices green in CI)
- Pure rules class + test (numbers per step), server-side per-player state by UUID that survives death and logout, a server setting to switch the whole system off (off = the old behaviour), and a way for admins to set or reset a player's mode (rules 21, 23: `/multiverse mode set|get|reset`, a `nusmp...` game rule or server config, `/skilltest` unaffected).
- A small client display (the mode name and next-step hint in the F7 menu and the HUD). **Do not start the UI yet**: the UI lane is making the new design language; ask me for the mock-up first and match it.
- Advancements for entering each step and for Hell Mode, through the generator (rule 24; never re-run `tools/quests/gen_advancements.py` in full). Tutorial hook: add one line about the mode ladder to `GuideBook` page 8 only if I say yes.

## Hard rules
- Add the new, keep the old; keep every id and old save compatible.
- Server decides everything; no client classes in common code; no `Minecraft.getInstance()` outside `client/` (rule 9).
- No lag on a public server: no per-tick world scans, bounded work per player, state the worst-case cost (rule 11). Do not change existing damage or balance numbers without asking me.
- CI is the only build; commit with explicit paths; no uploads or paid tools without my yes.
- Tell me at the end: NEW, REPLACED, KEPT, worst-case cost, and what was not played in a game.
