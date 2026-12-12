# Realm design pack (5.43.0)

Source: the owner's packs in `docs/design/seabed_temple` and `docs/design/witches_forest` (canon research from the English fandom wiki; not compiled code).
Built as `realm/RealmPack.java`, appended last to `RealmGrand` (vanilla blocks, build queue slices, version bump so existing realms get it once).

NEW in the Witches' Forest: Great Stone Wall (r100, 420 posts, 8 watch towers, gate on the south road), Domina's secret passage in the west wall, Witch Market (3 stalls), golem yard, east camp (Eye of the Midnight Sun) and west camp (Diamond Kingdom) outside the wall; NPCs Akimo, Elvira Aguirre, Samantha Kravitz, Dominante Code.
NEW in the Hidden Sea Temple: Barrier Gate arch with Mana Whirlpool (magma under water) on the west road, Priests' Quarters (three houses, dance floor, song stage); NPC Seabed Citizen.

NOT built (needs custom entities, dimensions or models): the pack's r128 dome and own dimension, ziggurat temple, Temple Battle Royale engine, Witch Queen blood fight, Double Invasion event, security golems, Salamander. The existing Queen boss, Gifso and Seabed arena stay.

Cost: about 60,000 blocks once per realm per world, written 3000 blocks / 6 ms a tick at most; no entities, packets or new ticks. The new NPCs ride the existing 200-tick ensure (one box query, at most 9 spawns).

## 5.44.0 additions
Temple Battle Royale (`realm/game/TempleGame`, rules in `TempleGameRules`) and the Witch Queen's blood fight (`realm/fight/WitchQueenFight`, numbers in `WitchFightRules`). Both tick once a second from `RealmService.inside`, only while a player is in the realm. See CHANGELOG 5.44.0 for what is and is not built.
