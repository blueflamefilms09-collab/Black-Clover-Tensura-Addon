# The Appraisal Ceremony: a way to get the mod's skills

In Hell Mode children are appraised at the age of five. Here each player can be appraised, next to the witch shop, which stays.

Do not mix this up with the **Acceptance Ceremony** that already gives grimoires.

## How it works

1. Touch an **Appraisal Altar** (a crystal on a stone base; place one at the spawn, players can also make one).
2. Three lights rise. Each is one skill with icon, name and one line of text. Choose one.
3. The first ceremony is free. Each later one costs one **Appraisal Stone** (from bosses, and sold by the witch shop) and one Minecraft day of waiting.
4. Closing the screen does not change the three lights. There is no new roll.
5. After 10 ceremonies the player chooses freely from all that are left.
6. A skill the player has never comes again. Ultimates are rare. If an Ultimate grows out of a Unique in the mod, only the Unique comes.

## Future skills come by themselves

The code reads the list of registered skills each time. **Every new skill of the mod is in the ceremony without any work.** Only what stands in `ceremony/rules.json` is left out.

When you add a skill that belongs to a system, a companion, a weapon or a grimoire, add its id (or the start of its id) to that file.

## What can be gotten so far (6.68.0)

145 skills are registered in the main list, 26 are in the ceremony:

Summoner, Argonaut, Firebolt, Liaris Freese, Airiel, Hestia, Freya, Hephaestus, Loki, Wynn Fimbulvetr, Rea Laevateinn, Arc's Ray, Futsu no Mitama, Uchide no Kozuchi, Hell Walker, Hell Conqueror, Hawk Eye, Spirit Card, Unbreakable Will, Immortal Will, Hati, Devil's Footprints, Adolla Burst, Book Maker, The Almighty, The Visionary.

Not direct, but reached by growing: Summoner of Beginnings (Summoner), Hero Argonaut (Argonaut), All Fiction (Book Maker).

**Check with the owner:** do Hell Conqueror, Immortal Will, The Almighty, The Visionary and Adolla Burst grow out of another skill? If yes, add the pair to `first_form`. Versions 6.69 to 6.71 were not available, so their skills are missing from this list, but the code finds them.

## What is left out, and why

| Left out | Reason |
|---|---|
| all grimoires, books and pages, Forbidden Magic, spirit and anti-magic lords, Wizard King | grimoire system |
| Ki, Saiyan Prodigy and the `db_` skills | Dragon Ball system |
| Nen | Nen system |
| `bw_` skills | Beast Will system |
| Sharingan, Mangekyo, Kamui | Sharingan system |
| Shinso System, System Lady, Unlimited Gacha | own systems |
| Shishou, Adaptability, Gate of Babylon, Hercules, Solomon, the angels, devil magic, the sin weapons, Forge | bosses, quests or weapons give them |
| companion skills (Wave Lash ... Clocktower Sovereign) | belong to companions |
| `dawn_`, `ember_`, `winter_`, `hollow_`, `bulwark_`, `sovereign_`, `veil_`, `gleipnir_` | belong to armour and weapons |

The owner decides. To let one in, take it out of the file.

## The party skills

Sword Lord (Krena), the Axe user (Dogora), Cecile, Keel, Sophie, Formar, Merle, Luke, Rosalina, Igunomas and Shia are designed in file 6. **They are not in the mod yet, so they cannot be gotten yet.** As soon as they are registered they are in the ceremony. Show the first one as "Sword Lord". Add each Ultimate with its Unique to `first_form`.

## Connect

`CeremonyRules` and `Ceremony` (server) are written and the rules are tested. **Not written:** altar block, stone item, screen, packets, waiting time. For the screen use the cards of the grimoire (`GrimoireBook`), not a new style. The client only sends "light number n". `Ceremony.choose` checks everything.
