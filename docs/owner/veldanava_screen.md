# Veldanava skill choice (built, 7.49.0; alive since 7.51.0)

Owner, 2026-12-26: the first pictures looked "too AI made", with no real artwork; the dragon idea is good; too many skills; the skills should match the difficulty the player is on.

**Look.** One 3D scene modelled in Blender (`tools/veldanava_ui/hall/`): Veldanava over the broken throne of the King of the Dead, two to five stands with the skills. The dragon turns to the skill you point at. Names, text and the button are drawn by the game.

**Owner, later on 2026-12-26:** the screen "looks amazing", the dragon looked "buggy", so he was rebuilt as clean cubes and moves live in the game (`client/nameless/hall/`); video in `docs/previews/veldanava_menu/veldanava_dragon.mp4`.

**7.51.0, on the owner's wish:** a boot-up (3.7 s, a click skips it), wings, small things he does by himself (`HallLife`: claws, sneeze, wing shake, tilt, yawn, smoke from the nostrils), own music and sounds (`tools/veldanava_ui/sounds.py`), two buttons for them. `/multiverse menu veldanava` opens it for a test.

**7.52.0, on the owner's wish ("Build the other versions with grimoires, relics and characters"):** three guests, Miren, Asta and Noelle (`tools/veldanava_ui/hall/guest.py` cuts their approved skins into parts, `HallScene.guest`, `HallLife.guest`), and the hall for relics and grimoires (`hall/HallServer`). The dungeon's relic vault opens it (chat line or pedestal, setting `relicHall`), one relic per vault as before. Open for the owner: where players should get grimoires in it; whether every team member should get their own relic. Worst case: 5 stands, one packet per opening, no tick work.

Film with sound: `docs/previews/veldanava_menu/veldanava_guests.mp4`.

**7.67.0, on the owner's wish ("stick with it just being the dragon in the menu", 2026-12-27):** the dragon waits in every hall; setting `hallGuests` (default off) brings the guests back. Pictures only, waiting for the owner's yes: the hall for the dungeon paths (`dragon_paths_idea.jpg`) and for the difficulty (`dragon_difficulty_idea.jpg`), with relics of the mod as the options.

**Owner's changes, 2026-12-26 (picked from choices):** a nobler, calmer dragon (mouth closed, small fangs, sharper head, clean eyes); more skills on harder difficulties; the strength comes from both the difficulty and how well you fought.

**Rules.** After the kill the server draws the skills for each paid player from the list of that player's mode-ladder step and saves them, so closing the screen or logging in again shows the same ones. The player still takes one skill per pick.

- How many: 2 on Normal, 3 on Trial and Purgatory, 4 on Abyss and Hell.
- **Great fight:** one more stand with a skill from the next harder list. My proposal for "great": you did not die in that fight, and you dealt at least your equal share of his health (alone: just do not die). On Hell the extra one is Magic Darkness Transform, which is offered nowhere else.
- Skills the player already has are left out; if too few are left, the list below fills up.

All are plain Tensura skills, checked against Tensura's own files on 2026-12-26.

| Difficulty | Skills it can offer |
|---|---|
| Normal | Poison, Paralysis, Self-Regeneration, Curse, Create Lesser Undead |
| Trial | Shadow Motion, Magic Resistance, Curse Bind, Gravity Field, Shadow Bind |
| Purgatory | Create Greater Undead, Dark Cube, Blood Mist, Darkness Cannon, Corrosion |
| Abyss | True Darkness, Mortal Fear, Black Flame, Hellfire |
| Hell | Gravity Domination, Ultraspeed Regeneration, Infinite Regeneration, Reaper |

With the mode ladder switched off, everybody counts as Normal. The five names that do not exist in Tensura (Fear, Darkness Elemental, Magicule Poison, Instant Regeneration, Death Tornado) are never offered. The old list screen stays behind a setting.

## The other halls (7.52.0, 7.67.0)

Grimoires, relics, dungeon paths and difficulties use the same hall with the dragon (`hall/HallServer`, kinds in `hall/HallRules`). Look at them with `/multiverse menu hall_grimoires|hall_relics|hall_paths|hall_modes`; nothing is given there.
