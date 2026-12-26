# UI upgrades (owner, 2026-12-25): "Upgrade all the starred UIs, start with Gacha"

Rules: every UI gets its own design, at least as good as the New Order menu. A picture first, then the owner's yes, then the build. A skill that evolves gets a
second look for its Ultimate. Nothing a menu can do today is lost. **Gacha: the cards and the characters on them are never changed; only the menu.**

Order: 1 Gacha (built, 7.46.0) - 2 Avatar creation older screens - 4 Avatar inventory and right-click menu - 9 Veldanava skill choice - 10 Real Double list - First pictures (2026-12-25) turned down; second design shown 2026-12-26 (`docs/previews/veldanava_menu/`, `docs/owner/veldanava_screen.md`), waiting for the owner's yes.
11 Djinn panel - 12 Hero weapon HUD and corruption bar - 13 Weapon Book - 14 Weapon Tracker - 15 Lord weapon and Greed bars - 16 Relic Forge -
18 Beast Will HUD and confirm - 19 Devil Contract HUD - 20 Saiyan HUD - 21 Meditation - 23 Quest Giver and tracker - 24 Merchant shop - 26 Companion talk screens -
27 Dungeon Map - 30 Tower Wizard questions - 33 Multiverse Status - 35 Wiki book - 36 Engraving and Compatibility Codex - 37 Four Kingdoms - 38 Grimoire slot -
39 Notices and page-unlocked pop-ups.

11 (Djinn) and 20 (Saiyan) are also in the two prompts in `docs/owner/prompts/`: whoever builds those does the panel, so it is not made twice.
Leave alone: the other numbers of the list (3, 5-8, 17, 22, 25, 28, 29, 31, 32, 34, 40).
Gacha film and pictures: `python3 tools/gacha_ui/film.py film out.mp4` / `still <outdir>`; the film is `docs/previews/gacha_menu/gacha_menu.mp4`. Owner notes (2026-12-25): gems centred,
cooler boxes and lettering, and a wish animation inspired by Genshin Impact when a player wins a character.

**2, found 2026-12-25:** the old creation screens (Genesis Core `AvatarBuilderScreen`, Soul Forge `SoulForgeScreen`) are off for players since 7.29.0 (`forgeMakesAvatars=false`, `soulCoresEnabled=false`).
What players use today is the Soul Forge turning a Unique Skill into its Ultimate, and that has only chat lines. Proposed instead: a Soul Forge screen for it, pictures in `docs/previews/soul_forge/`
(first pictures of the look). **Approved, built and released in 7.48.0**: `docs/soul_forge.md`. 4 (Avatar inventory, right-click menu) also opens only for old companions that already exist.
