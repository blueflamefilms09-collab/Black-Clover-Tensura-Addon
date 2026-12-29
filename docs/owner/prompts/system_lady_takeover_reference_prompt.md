# Prompt for your LOCAL session: how TR Nightmares' Ego / Auto Battle Mode takes over (copy everything below the line)

---
You are helping build "The System Lady" (GOD Ultimate) for the NeoForge 1.21.1 mod `anime_multiverse` (repo blueflamefilms09-collab/black-clover-tensura-addon, branch `claude/lane-system`). I want her Authority Transfer to work like TR Nightmares' ego management / Auto Battle Mode: she FULLY takes control of the player, chooses and fires the player's skills by herself, and the player can take control back. Read only; do not edit the repo; keep jars and long wiki text OUT of the repo. Write ONE file `TAKEOVER_REFERENCE.md` in `claude-knowledge/`.

Please read `trnightmare-*.jar` (config classes, language file, class and method names; decompile only what you need) and the TR Nightmares wiki (English first, Japanese as fallback, name the source of every entry), and report:
1. **Auto Battle Mode / Ego (the takeover skill):** its exact id, who has it, how it starts and stops (key, command, condition), how long it lasts, what it costs (MP, EP, cooldown), what the player can and cannot do while it runs, and what happens when the player dies or logs out.
2. **How it chooses actions:** which skills it uses and in what order, how it picks a target, how often it acts (ticks), whether it uses the player's own mana and cooldowns, whether it moves the player, and how it stays safe (never attacks allies, tamed animals, players).
3. **The code path:** the class and method names that make the server press a skill FOR a player (skill instance, mode, activation call, mana payment, cooldown set). Quote signatures from the jar, not guesses, so I can call the same thing from my mod.
4. **Messages and visuals:** the chat/action-bar texts, sounds, particles, HUD changes and any GUI it shows.
5. **Compatibility gotchas:** what breaks when another mod also presses skills for a player; per-player state storage; multiplayer and dedicated-server behaviour.
6. **Anime reference for Shishou's System Lady (Reincarnated as a Sword, S2 ep 5):** exactly what she says and does when she takes over, what the screen shows, and what "Consolidation" looks like (her asking to take skills and make a new one).
Mark every fact as [jar], [wiki en], [wiki ja] or [guess]; list what you could not read.
---
