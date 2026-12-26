# Veldanava skill choice: second design (proposal, not built)

Owner, 2026-12-26: the first pictures looked "too AI made", with no real artwork; the dragon idea is good; too many skills; the skills should match the difficulty the player is on.

**Look.** One 3D scene modelled in Blender (`tools/veldanava_ui/hall/`): Veldanava over the broken throne of the King of the Dead, three stands with the skills. The dragon turns to the skill you point at. Names, text and the button are drawn by the game.

**Rules (proposal).** After the kill the server draws 3 skills for each paid player from the list of that player's mode-ladder step and saves them, so closing the screen or logging in again shows the same 3. Skills the player already has are left out; if fewer than 3 are left, the list below fills up. All are plain Tensura skills, checked against Tensura's own files on 2026-12-26.

| Difficulty | Skills it can offer |
|---|---|
| Normal | Poison, Paralysis, Self-Regeneration, Curse, Create Lesser Undead |
| Trial | Shadow Motion, Magic Resistance, Curse Bind, Gravity Field, Shadow Bind |
| Purgatory | Create Greater Undead, Dark Cube, Blood Mist, Darkness Cannon, Corrosion |
| Abyss | True Darkness, Mortal Fear, Black Flame, Hellfire |
| Hell | Gravity Domination, Ultraspeed Regeneration, Infinite Regeneration, Reaper |

With the mode ladder switched off, everybody counts as Normal. The five names that do not exist in Tensura (Fear, Darkness Elemental, Magicule Poison, Instant Regeneration, Death Tornado) are never offered. The old list screen stays behind a setting.
