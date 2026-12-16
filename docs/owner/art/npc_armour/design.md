# Base NPC armours (previews, NOT wired)

Built with the skin guide's `Armour` class (`tools/npc_skin_kit/make_gacha_armour.py <id>`): a GeckoLib-style `armour.geo.json` + 128x128 `armour.png` per character, same pixel size as the base skin, face left free. `overview.png` shows all seven (front, three-quarter, side, back) over the base skins; each folder also has `preview.png`, `preview_without.png`, and Ember has `compare.png`.
All designs are original (own names, shapes, colours), one per character:
- **ember_archmage - Cinder Regalia** (owner approved): crimson/black/gold plate, ruby emblem, flame tabard, cape, pauldrons with small gold horns, circlet.
- **winterfang - Frostmane Plate**: frost-blue steel with silver trim, white wolf-fur mantle and fur-cuffed bracers/greaves, ice gems and ice spikes on the pauldrons, no cape (tail stays free).
- **hollow_star - Starless Vestments**: indigo armour-robe with gold trim and a star emblem, night-sky cape with star dots, open side robe panels, gold shoulder plates and a star-crown band.
- **last_bulwark - Bastion Plate**: heavy stone-and-gold slabs with glowing cyan runes, huge pauldrons with moss, tasset slab, big gauntlets and greaves.
- **crimson_sovereign - Sanguine Coat**: black plate with crimson trim, ruby chest gem, high collar, gold spiked pauldrons, split coat-tail, five-point gold crown band.
- **veil_empress - Petal Veil Gown**: rose-and-silver bodice, three layered veil skirt panels with ragged hems, shoulder veils, long back veil, crown with a hanging veil, anklets (barefoot).
- **fenrir - Gleipnir Harness**: dark steel harness crossed by gold chains, grey fur mantle, spiked shoulder guards, shackle-band armguards, chain belt with hanging links.
Checks: `tools/npc_skin_kit/skin_check.py` passes for every skin and armour geo (the Last Bulwark skin got a stone overlay to pass).
Honest limits: first pass from the guide's `02_ARMOUR.md` (the owner's new armour prompt file has not reached me); previews only, static (not with arms and legs swinging), nothing seen in a game; enchant/swap storage is separate work; each armour is one small geo.json plus one 128x128 PNG (tens of KB).
