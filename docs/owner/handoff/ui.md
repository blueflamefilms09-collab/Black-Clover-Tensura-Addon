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
SEEN IN GAME: screenshot run of 2026-12-22 (`docs/previews/ingame/system_newui_*.jpg`): boot-up, Status, Skills with five series, Codex, Settings. Release with this code: v7.9.0-b1638.
CAVEATS: not clicked by a person; other GUI scales and window sizes unseen; only one boot frame captured in game. A skill nothing maps shows under "Multiverse". "Gacha followers" and "Hell Mode" are our group names. Only the hub uses the new font. No 9-slice texture atlas: the kit is flat fills. The boot-up is 2.4 s (owner asked for a magical grimoire), not the 1.2 s of the first design. No HUD work (owner keeps Tensura's bars and said no main-screen UI unless needed).
FOUND, not fixed (outside this lane): `/skilltest grant` answers "Granted" even when learning fails for lack of magicule (`skill/admin/SkillAdmin.grant` ignores what `learnSkill` returns).

## Black Clover grimoire skin (owner: "Build grimoire skin")
NEW: `client/ui/kit/GrimoireSkin`: on the Skills tab of the new menu: leather cover, parchment, spine fold, red ribbons, clover seal; the groups spread over two pages (Tensura and the "open Tensura's skill screen" button on the right), the grimoire's icon on the Black Clover card. CLIENT setting `visual.grimoireSkin` (default on), Settings row "Grimoire skin on Skills". REPLACED: the night look of that one tab (switch off to get it back). KEPT: every other tab, the old menu.
COST: client only; about 1,300 flat fills and one 16x16 icon quad more than the night look, no allocation per frame.
CAVEATS: only the Skills tab wears it.
