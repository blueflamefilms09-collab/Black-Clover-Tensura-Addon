# The Soul Forge screen (7.48.0)

A Soul Forge turns a mastered Unique Skill into its Ultimate. Price: a Genesis Core with a part of your own soul (`soulHealth`, 10 = 5 hearts) and the offering of that skill (`evolutionOfferings`).

| Part | File |
|---|---|
| Rules, price, evolution (unchanged) | `skill/SoulForgeEvolution.java`, `skill/SkillEvolution.java` |
| Server half: what a player sees, the two asks (give the soul, forge the chosen skill) | `skill/SoulForgeMenu.java` |
| Screen: packets, sounds, keys | `client/soulforge/ForgeMenuScreen.java` |
| Everything drawn, and where the mouse hits (no game class) | `client/soulforge/ForgePages.java`, `ForgeModel.java` |
| Shared brushes for menus made from baked pictures | `client/ui/art/ArtInk.java` |
| Pictures: `cd tools/soulforge_ui && python3 bake.py` (a script draws them, about 40 s) | `textures/gui/soulforge_menu/*.png`, `client/soulforge/ForgeAtlas.java` |
| Preview without the game | `tools/soulforge_ui/ForgePreview.java` |
| Pictures in the real game | commit token `[clientshot] [shot-forge]` |

- **Settings** (`anime_multiverse/avatar-soulforge-server.toml`): `soulForgeScreen` (false = chat lines, the first ready skill evolves), `evolveAtForge`, `soulHealth`, `evolutionOfferings`. Game rule `animeMultiverseSkillEvolution` off = the forge says no.
- **Rules on the server:** a press counts only from a living player within reach of a real Soul Forge block (an admin: anywhere), at most every 5 ticks. The client never sends a price or a result.
- **Texts:** `anime_multiverse.soulforge.*` in the language file; other alphabets are drawn with the game's own font.
- **Keys:** up / down choose, enter or space works the anvil, Esc closes.
- **Admin:** `/skilltest forge <player> open`, `/skilltest forge <player>`. **Test:** self-test `avatarpath.forge`, `ForgePagesTest`.
- **Worst case:** one packet of about 60 bytes per skill (at most 64 skills) per press; about 700 faces a frame for the one player who looks at it; 2.2 MB of pictures in the jar.
- **Font:** Metamorphous (SIL Open Font License, `tools/soulforge_ui/fonts/OFL.txt`), baked into the picture.
