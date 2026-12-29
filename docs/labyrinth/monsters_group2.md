# Dungeon monsters, group 2 (floors 21 to 50, 7.91.0)

| Monster | Takes the place of (floors 21 to 50) | Archetype | Abilities |
|---|---|---|---|
| Warcamp Orc | Boar-Tusk Hunter | brute | enrage, cleave |
| Marsh Lizardman | Dripstone Skink Skulker | assassin | lunge, shield bash |
| Oathless Knight | Burnt Parish Sexton | tank | cleave, bulwark, war cry |
| Censer Cultist | Skull Lantern Penitent | caster | fire bolt, dread gaze |
| Runestone Golem | Pebble Sentry | tank | stoneskin, ground slam |
| Lantern Bat | Pit Bat Swarmlord | flier | swarm call, vampiric bite |

- Setting `foundry.newMonsters` (server; false = the older ones). Admin: `/multiverse mega foundry spawn <id>`. Self test: `foundry.fresh` covers both groups.
- Models, textures and eight clips each: `python3 -B tools/dungeon_monsters/build_group2.py` (made by script, not in Blockbench). Key frames: `docs/previews/monsters/group2_frames.jpg`. Seen in the real client: `docs/previews/monsters/group2_ingame.jpg` (movement and sound not judged).
- Worst-case cost: no more monsters than before (they replace others, same caps). The models are 8 to 11 bones of plain boxes, like group 1.
