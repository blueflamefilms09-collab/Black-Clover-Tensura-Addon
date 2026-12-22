<p align="center">
  <img src="src/main/resources/assets/anime_multiverse/textures/gui/four_kingdoms_logo.png" width="140" alt="Multiverse of Anime">
</p>

<h1 align="center">Multiverse of Anime</h1>
<p align="center"><b>A Tensura: Reincarnated addon that drops a dozen anime worlds into one Minecraft.</b><br>
Grimoires, relics, Djinn, Beast Wills, Gacha followers, dungeons and bosses, all on NeoForge 1.21.1.</p>

<p align="center">
  <img alt="Minecraft" src="https://img.shields.io/badge/Minecraft-1.21.1-62b47a?style=for-the-badge">
  <img alt="NeoForge" src="https://img.shields.io/badge/NeoForge-21.1-e8742b?style=for-the-badge">
  <img alt="Java" src="https://img.shields.io/badge/Java-21-5382a1?style=for-the-badge">
  <img alt="Tensura" src="https://img.shields.io/badge/needs-Tensura%3A%20Reincarnated-8a2be2?style=for-the-badge">
</p>
<p align="center">
  <a href="../../releases"><img alt="Latest release" src="https://img.shields.io/github/v/release/blueflamefilms09-collab/Black-Clover-Tensura-Addon?include_prereleases&style=flat-square&label=latest"></a>
  <a href="../../actions/workflows/build.yml"><img alt="Build" src="https://img.shields.io/github/actions/workflow/status/blueflamefilms09-collab/Black-Clover-Tensura-Addon/build.yml?style=flat-square&label=build"></a>
  <a href="../../actions/workflows/smoke.yml"><img alt="Server smoke test" src="https://img.shields.io/github/actions/workflow/status/blueflamefilms09-collab/Black-Clover-Tensura-Addon/smoke.yml?style=flat-square&label=server%20smoke"></a>
</p>

---

## What is in it

| | |
|---|---|
| **Magic and skills** | Black Clover grimoires with kingdoms, covers and pages; Unique and Ultimate skills from many series (Summoner, Argonaut, Nen, Gate of Babylon, Gravity, Time Magic and more); Beast Wills; Djinn |
| **Relics and weapons** | A relic system with worn and held relics, hero weapons, Blender-made 3D weapons with Tensura engravings and Better Combat support |
| **Followers** | The Unlimited Gacha: 47 summonable followers from SR to SUR, trust and gifts, skill kits, a browsable item pool |
| **Worlds and bosses** | Dungeons and labyrinths, arc bosses, sigil bosses, floating-island fights such as Nameless the Lich, NPCs like Jean du Vix |
| **Progress** | Hundreds of advancements in one tab per series, written as in-character quotes |
| **Admin tools** | Every skill and system can be tested: `/skilltest`, `/multiverse ...`, and `nusmp...` game rules (`/multiverse rules` lists them) |
| **Built for servers** | All rules are decided on the server, per-player state is keyed by UUID, effects are budgeted, and CI runs a dedicated-server smoke test on every push |

## Install

1. Install **Minecraft 1.21.1** with **NeoForge 21.1+**.
2. Install the required mods: **Tensura: Reincarnated 2.0.1.0+**, **ManasCore 4.0.0.2+**, Architectury, GeckoLib, SmartBrainLib and TerraBlender. Better Combat and Curios are optional and add melee swings and worn-relic slots.
3. Download `multiverse-of-anime-7.13.0.jar` from the [**Releases**](../../releases) page (every green build publishes a pre-release).
4. Put the jar in the `mods` folder of the **server and every player's client**.

First steps in game: `/tensura edit <player> ability grant anime_multiverse:summoner` gives a skill; settings live in `world/serverconfig/` and `config/`.

## Build it yourself

```
./gradlew build          # Windows: gradlew.bat build   (needs JDK 21)
```

The jar lands in `build/libs/`. The first build downloads Minecraft, NeoForge and the dependency mods. Library versions are listed in [LIBRARIES.md](LIBRARIES.md).

## Find your way around

| Where | What |
|---|---|
| [`CHANGELOG.md`](CHANGELOG.md) | Every release: what is new, replaced and kept, its cost and its tests |
| [`docs/INDEX.md`](docs/INDEX.md) | A map of the design docs, owner notes and tool guides |
| [`docs/README_full.md`](docs/README_full.md) | The long original README with every skill and command |
| [`docs/owner/`](docs/owner) | Owner notes: to-do and removals list, dimension guide, art and skin guides, hand-offs |
| [`CONTRIBUTING.md`](CONTRIBUTING.md) | The ground rules for changing the mod |
| `src/main/java/com/newuniverse/nusmp/` | The mod code, one package per system |
| `src/main/resources/` | Assets and data (models, textures, lang, advancements, loot) |
| `tools/` | Generators and checks: Blender and Blockbench pipelines, advancements, texture and weapon tools |
| `.github/workflows/` | CI: build and tests, server smoke test, release publishing |

## Credits

Built on [Tensura: Reincarnated](https://www.curseforge.com/minecraft/mc-mods/tensura-reincarnated), ManasCore, GeckoLib, Architectury and SmartBrainLib. The anime worlds and characters belong to their creators; this is a fan project.
