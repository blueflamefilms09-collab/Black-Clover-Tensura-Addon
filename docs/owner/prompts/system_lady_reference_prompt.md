# Prompt for your LOCAL session: gather what the System Lady needs (copy everything below the line)

---
You are helping build "The System Lady", a GOD-class Ultimate skill for the NeoForge 1.21.1 mod `anime_multiverse` (repo blueflamefilms09-collab/black-clover-tensura-addon, branch `claude/lane-system`). She must be on par with Raphael (Tensura: Reincarnated) and 50 times stronger in feel, and she should mostly DRIVE the magics and skills that already exist in base Tensura Reincarnated, TR Nightmares (trnightmare jar), Tensura Mysticism, Tensura Ascension and any other Tensura add-on jars in my mods folder, plus our own anime-inspired versions. Read only; do not edit the repo. Jars and wiki text stay OUT of the repo except your written file.

Write ONE file, `ENGINE_REFERENCE.md`, in the folder `claude-knowledge/` (I will copy it to `docs/research/shishou/design/`). Sections:

1. **Raphael / Great Sage / Beelzebuth / Azathoth chain**: every ability and mode, its real in-mod id (`mod:skill_id`, mode ids), what it does, costs, cooldowns, and the class (Unique/Ultimate/God). Read the language files and the config classes in the jars; where you only have wiki text say so. English wiki first, Japanese wiki as fallback, and say which source each entry came from.
2. **A catalogue of castable base magics** from every Tensura jar I have: for each, `skill id`, `mode names`, `needs a target? (self / entity / block / area)`, `is it safe to trigger from the server for a player`, `damage kind`. I want at least 80 entries, sorted into: attack, defence, space/time, support/heal, summon, detection, utility, control.
3. **How another mod can trigger a skill in code**: the exact classes and method calls used by ManasCore / Tensura to activate a skill mode for an entity (skill instance, mode, `onPressed`/`onActivate`, mana payment, cooldown). Quote class names and signatures from the jar, not guesses.
4. **Anime visual reference** for Shishou's "Announce-san / System Lady": what each spell looks like in the anime (colours, shapes, magic circles, timing) for: Inferno Burst, Dimension Jump, Dimension Sword, Quick Zone, Core Pierce (Heavensight), Complex Doppelganger convergence, Skill Taker, Form Transformation / guardian armour, Unleash Potential. One short paragraph each: shape, colour (hex), size, duration, sound idea.
5. **Rune ring / magic circle variants**: for each school (fire, space-time, light, dark, wind, water, earth, support, soul/void) propose a ring design: number of rings, symbols, colours, rotation, size, and where it appears relative to the caster (under the feet, at the hand, at the target).

Rules: mark every fact as [jar], [wiki en], [wiki ja] or [guess]; list what you could not read; no copied long text, summaries only.
---
