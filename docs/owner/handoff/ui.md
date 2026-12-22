# Lane UI hand-over

## Stage 1 (design only; no Java, no assets, nothing for the changelog)
NEW: `docs/owner/handoff/ui/AUDIT.md`, `ui/DESIGN_LANGUAGE.md` (includes the boot-up storyboard), `ui/mockups/*.png`, `tools/ui_newlook/make_mockups.py`. REPLACED: none. KEPT: everything.
COST / TESTS: none (no mod change).
CAVEATS: mock-ups are Pillow drawings, not game screenshots; the font is Pillow's bitmap font, not Minecraft's; names, numbers, spell text and the player figure are invented; some skills in the grid are shown locked only as an example; only the Core and Black Clover skins are drawn.
OPEN QUESTIONS for the owner: (1) approve the "World Seal" look? (2) our own Skills tab next to Tensura's screen (proposed), or only restyle the way in? (3) HUD magicule/aura bars: hide Tensura's own bars, or leave theirs and draw only our skill slots and notices?
STATUS: owner approved the World Seal look.

## Owner decisions after the mock-ups
* `mockups/hud.png` is rejected: no magicule/aura bars and no skill slots of ours (Tensura has its own). No new HUD. Only the custom quest tracker and the page-unlocked toast may be restyled later, if needed, with a new mock-up first. This answers open question 3.
* Skills (later message): our own page, only what the player knows, grouped by anime ("Black Clover" in full, "DB", "DM"). Text must be smooth. Boot-up redone as a magical Black Clover grimoire.

## Stage 2: the F7 menu (CLIENT setting `visual.newUi`, default on)
NEW: World Seal kit (`client/ui/kit/`: SealKit, SealGeom, SealFont, GrimoireBoot); ribbon tabs; grimoire boot-up; smooth font (Carlito TTF, `font/ui2,3,4,6.json`, one access-transformer line `Font.fonts`); Skills page inside the hub (known skills by anime, `SkillSeries`); settings "New menu look", "Grimoire boot-up", "Play the boot-up again"; screenshot scene `[shot-newui]`; `tools/ui_newlook/BootPreview.java`.
REPLACED (only with the setting on): the ring view, its intro and the Skills launcher.
KEPT: the whole old menu (setting off), Tensura's skill window (row at the bottom of the Skills page), every other screen, the HUD.
COST: client only, no packets, no server work, no tick work. Menu frame: a few hundred flat fills. Boot: under 1,500 fills per frame for 2.4 s. Skills list is built when the page opens or is refreshed, not per frame. Font file 0.6 MB.
TESTS: SealLookTest, SkillSeriesTest, GrimoireBootTest, existing hub source-scan tests.
CAVEATS: the boot preview is the real drawing code outside the game; font and layout are unseen in game until the `[shot-newui]` pictures land. A skill nothing maps shows under "Multiverse" (Unbreakable Will, Immortal Will, Forge, Silver Tongue, Unlimited Gacha, Adaptability, Avatars). "Gacha followers" and "Hell Mode" are our group names. Only the hub uses the new font; screens it opens keep Minecraft's.
