# Start here

A pack for the Claude session that builds the mod **Multiverse of Anime** (NeoForge 1.21.1, needs Tensura). It works in a cloud session: no Minecraft and no paid tools are needed to make and check skins, hair and menus.

Checked against **6.34.0**. The live source always wins. If something is named differently there, use that and say so.

## What is inside

| Read | For |
|---|---|
| `01_SKINS.md` | How skins work, how Tensura paints, how to paint, colour wheel |
| `02_ARMOUR.md` | Armour with Hinata's depth |
| `03_COMBAT_AI.md` | Smart fighting and casting, weapon draw without crouching, humanoid bosses |
| `04_SAIYAN_HAIR.md` | The approved hair, and how it flows |
| `05_SAIYAN_SYSTEM.md` | 12 uniques, 12 God ultimates, all abilities, one window |
| `06_POPUP_MENUS.md` | Every menu as a pop-up like the Shinso skill |
| `07_PROMPTS.md` | Short prompts for single jobs |

Folders: `tools/` (paint, colour, render, check), `examples/`, `templates/`, `images/`, `combat_ai/`, `saiyan_hair/`, `saiyan_skills/`, `menu_system/` (Java, ready to add), `refs/` (pictures from other mods: study only, **never ship**).

## First prompt to copy

```
Unzip npc_skin_guide.zip next to my mod's source. Read 00_START_HERE.md completely, then the guide for the job I name. Look at the pictures in images/ before you paint anything.
My job for you now: <one line, or a prompt from 07_PROMPTS.md>
```

## A good order

1. Saiyan hair (small, seen at once). 2. Combat AI on one NPC, then the bosses. 3. The main characters' looks, in groups. 4. The pop-up window with the Saiyan System. 5. The 24 skills. 6. All other menus.

Use one session for each. Each ends with a build that works.

## Tools

Python 3.9 or newer: `pip install "pillow>=10.1" numpy`. Run from this folder.

```
python examples/make_examples.py
python tools/skin_check.py examples/asta.png
python tools/skin_render.py examples/asta.png look.png --geo examples/pmx_asta_spikes.geo.json examples/pmx_asta_spikes.png
python saiyan_skills/make_pairs.py
```

Java tests, after the files are in the mod (JDK 21; all are a plain `main`): `SoulsBrainSim`, `SaiyanHairCheck`, `PanelPreview <folder textures/gui> <out folder>`.

## Rules of this mod's owner

- Never delete old things. A new behaviour gets a setting that brings the old one back.
- Before adding something, look whether the mod has it already.
- The server decides everything that counts. No client classes in common code. Multiplayer first, no lag.
- Pure rules get a test. Raise the version. Hand over a build.
- Show pictures and say in plain words what you will build, before you build it. Wait for his yes on looks. The 12 Saiyan characters are already approved.
- Do not spend his Forge GUI credits.
- Say honestly what you did not test.

## What was tested, and what was not

Tested outside the game: all Java compiles against 6.34.0; the AI in simulated fights; hair limits and motion; every page, click and key of the pop-up; the three example skins and their 3D parts; the 24-skill table against its own rules.

**Not tested: nothing here has run inside Minecraft.** The skill numbers are a design and have not been balanced in play.
