# Base NPC armours for the 8 ART-1 NPCs (previews, NOT wired)

Built from the guide's `02_ARMOUR.md` (Hinata-style double shells, one pixel size with the skin, face left free) with `tools/npc_skins/make_base_armours.py`.
Per NPC folder: `armour.geo.json` + `armour.png` (128x128, GeckoLib bones) and `armour_preview.png` (front, 3/4, side, back over the base skin and 3D hair) and `armour_without.png`.
All designs are original, one silhouette each (ART-2's seven armours were checked so none repeat: plate/regalia, frost hunter, mage robes, bastion, king, empress, shackles).

| NPC | Armour | Type |
|---|---|---|
| stonehide | Rubble Harness | leather X-harness, stacked stone-slab pauldrons, stone belt, abs stay bare |
| cinder_sage | Ashen Cantor's Vestments | scholar-mage: standing collar, burnt open coat, ember mantle, book pouch |
| gale_lancer | Zephyr Leaf-Mail | light wind knight: leaf faulds, leaf pauldrons |
| aurora_maid | Aurora Maid Livery | lace headband and bow, corset, apron, puff-sleeve guards, frilled skirt |
| void_fletcher | Eclipse Ranger Kit | archer: quiver, asymmetric left mantle, silver right guard |
| war_doll | Seraph Porcelain Plate | pearl plates, gold ball joints, short back wing-plates, navy sash |
| clockwork | Brass Horologist Plate | riveted brass, clock-face dial chest, cog pauldrons and back cog |
| dawnbreaker | Sunforged Mail | gold breastplate with sun disc, white tabard, orange cape, ray crown |

Honest limits: sizes of boxes are whole texels (the kit needs ints); box counts are about 25-40 per set including the mirrored side (guide says 30-60);
no helmets that cover faces; swung-pose check done (`armour_swing.png`: right arm back 40, left arm forward 40, right leg forward 32, left leg back 32; front, 3/4, side, back). Findings, all fixed: Gale faulds, Dawnbreaker tabard and Aurora skirt frills now ride on the leg bones (mirrored halves), Clockwork cog pauldrons made shallower (6x6) so they clear the chest when swung; nothing seen in a game; not wired, no enchant/swap storage;
wiring into the follower/NPC render is the main lane's step. Pixel-size check (`skin_check.py skin.png --geo armour.geo.json armour.png`): all 8 armour geo + texture pairs PASS. The same run flagged the base skins of cinder_sage, void_fletcher and war_doll (overlay 100% filled): FIXED by leaving some overlay rows empty (BLANK_OVERLAY in make_base_npcs.py; look unchanged, now all three pass skin_check); clockwork has an empty hat layer (a helmeted construct, no hair; passes with `--no-hair`).
