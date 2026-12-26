# Multiverse of Anime: changelog 5.18.0 to 5.24.1 (for CurseForge)

## 5.24.1 (fix)
- Fixed: the Djinn's spiked gauntlet no longer pokes through the weapon in your hand. While a Djinn weapon is held, that hand shows the weapon; the rest of the armour stays.

## 5.28.2
- The original Djinn weapon designs are back. The 5.25.0 redesign was withdrawn; a per-Djinn style upgrade that keeps each original shape will come later.

## 5.28.1
- Merged grimoire covers get a gilt seam between the two parents' designs.

## 5.28.0
- Dungeon is survivable: mob strength bonuses are halved by default (setting `dungeonEase`), and one monster hit can take at most 30% of your max health (boss 50%). Settings `hitCapEnabled`, `hitCapShare`, `bossHitCapShare`.

## 5.27.1
- Fix: Sigil of Affinity recipe (amethyst shard instead of a page scrap).

## 5.27.0
- Grimoire flicker fixed (pages and book).
- Every magic has its own cover sigil; merged grimoires show both parents' sigils on one cover.
- New item: Sigil of Affinity. Click to pick a magic, sneak-click to re-forge your grimoire into it (levels reset, cover stays).

## 5.26.0
- Genesis Core rework: the Unique/Ultimate skill you give an Avatar is now bound to you for good. You can no longer copy it onto yourself (no more making an NPC to farm skills). The Avatar still uses it. Setting `boundSkills` in the Soul Forge config switches this off.

## 5.25.3
- Fix: the Tower Wizard no longer gives another grimoire to a player who stored theirs in a chest or the ender chest (an exploit that allowed unlimited grimoires).

## 5.25.2
- Fix: the dark Djinn weapons keep their upgraded models (nothing missing, same hand placement).

## 5.25.1
- Fix: restored the older upgraded dark Djinn meshes and glow textures that a rebuild had overwritten; refreshed grip data and render caps.

## 5.25.0
- Djinn weapons redesigned: all 36 light weapons get wrapped grips with hand-guards, glowing pommels with tassels, rune bands, spike crowns, halos, ribbons and tip gems; Amon, Vinea, Zagan, Paimon and Barbatos have their own signature pieces.
- Weapon ability animations: thrust, slash, spin, slam, raise and dash for weapon acts; the Djinn call raises a hand; Extreme Magic gathers with both arms and releases with a slam.
- Fix (5.24.1): the Djinn gauntlet no longer overlaps the weapon in your hand.

## 5.24.0
- The Djinn panel now starts in the top-left corner instead of the middle-bottom of the screen. Top-right is a new choice, bottom positions are still available, and you can drag it anywhere with F9. Existing settings keep their position.
- The panel shows Trust and Mastery as percentages, for example "Trust 40%  Mastery +8%" (each trust point gives +0.2% ability mastery gain).
- New wiki entry: how Djinn trust and Spirit trust work.

## 5.23.0
- New: five Veldanava skill cards (Sandalphon, Israfil, Jibril, Solomon, Hercules). Very hard to get: a late-game recipe, the Mana Zone gate, 100 experience levels, a confirm click, and only one per life.
- The rune spells (Mana Method, True Magic, Rune Field) are paused behind a setting until they are remade. Nothing was deleted.
- The in-game wiki is easier to read: new Quick Start, "What is new", Veldanava and Rune entries.

## 5.22.0
- Skills level up faster: a new setting multiplies mastery gain for almost every skill in the mod (default 3x; 1.0 is the old speed). Devils keep their own setting.

## 5.21.0
- All config files now live in one folder: `config/anime_multiverse/` (server files in `serverconfig/anime_multiverse/` of each world). Names and values are unchanged. Old client files are moved automatically; copy edited values of old world server files by hand if you want to keep them.

## 5.20.0
- Layered effects now cover wind, ice, light, fire pillars and eruptions, and lightning arcs.

## 5.19.0
- New: Sigil of Release (frees you of the Sword of Greed and the other sin weapons) and Sigil of Ascension (raises your grimoire one cover rung). Both need a confirming sneak-click.

## 5.18.0
- New layered effect sheets for water, wind, earth, ice, dark, light, nature, space and seal magic, drawn on top of the old impacts. A client setting switches it off.
