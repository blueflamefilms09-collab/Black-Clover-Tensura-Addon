# The Seabed Temple (5.39.0)

The Hidden Sea Temple realm now follows the Seabed Temple of Black Clover (Grand Magic Zone under the sea east of the Clover Kingdom; Black Bulls arc 5, episodes 39-42).

**Sources (repo rule 10).** blackclover.fandom.com (English page and the /ja page) answered HTTP 402 and could not be read. Used instead: the owner's own summary of the English page (tiered undersea city, central temple maze with different environments such as a sand garden, a solution cave and a mangrove forest, residents in scale-patterned clothes who worship the sea god Leviathan, High Priest Gifso's tournament-style game, a Magic Stone, currents that weaken at the full moon) and the Japanese Wikipedia character list (Gifso, high priest, 88, game magic; Kahono, song magic; Kianto, dance magic with two ceremonial swords; Zio, water magic, the strongest temple mage). Not fetched: the real layout, architecture and colours of the page.

**Built (vanilla blocks, never writes air; `RealmSeabed`, appended to the sea grand plan):** east and west tiered terraces (three each) with scale-roofed houses and lanterns; the temple maze to the south (3 x 2 cells with doors): sand garden, Gifso's game arena (two-colour board, ring of lanterns, dais), mangrove forest, solution cave (calcite floor, dripstone), Leviathan's shrine (coils and a lantern-eyed head), a coral tide pool; seven chests. Gifso, Kahono, Kianto and Zio stand in the maze (`SeabedTemple`).

Cost: about 40,000 blocks (the old +44,000 stay), in the build queue's slices (3000 blocks / 6 ms a tick, once per world). NPC check: one box query per 200 ticks while a player is in the realm.
Not done: no tournament mechanics, no full-moon current rule, no custom skins (default NPC look).
