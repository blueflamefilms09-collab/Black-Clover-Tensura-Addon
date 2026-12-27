# Multiverse of Anime: changelog 5.18.0 to 5.32.0 (for CurseForge)

## 5.32.0
- New command `/unattune` for every player: lets go of the relic in your hand (main or off hand). `/unattune all` lets go of every relic attuned to you that you carry, `/unattune powers` clears your meditation attunement (Djinn, Beast Will, devil powers). You can attune again at any time.

## 5.31.1
- Internal test fix for the Ice and Fire removal. No game change.

## 5.31.0
- Hidden-dungeon bosses fight differently: the secret boss of every realm and the master of every tomb now has two of five new moves (a shockwave ring you must jump, meteor impacts, chains that root you, a gravity pull, a slash line), chosen per boss so no two realms fight alike. A third move and faster casting arrive in the second phase. Every move is shown on the floor for 2 seconds first.
- Each of those bosses has a coloured aura and a crown of light.
- Setting `rift.bossMoves` (server) turns the new moves off.

## 5.30.2
- Ice and Fire creatures no longer spawn in the dungeon at all: they are removed from every dungeon roster and the whole mod is banned from dungeon levels.

## 5.30.1
- Hidden dungeons: chests, pedestals and Sigil chests no longer refill when a looter breaks or takes them. They are placed once.
- Hidden dungeons: leaving through the exit portal returns you to the floor you came from (the way home is saved twice, and a repeated exit call can no longer throw you to the lobby).
- Dying no longer resets the dungeon portal to floor 1: your deepest floor, rest anchor and waypoint survive death.

## 5.30.0
- Every one of the 36 Djinn light weapons has its own style (scales, waves, feathers, flames, frost, gears, eyes, bolts, bells, horns, claws, thorns, chains, gilded edges), with rounder orbs and spikes. Shapes, sizes and the dark weapons are unchanged.
- The Ice and Fire sirens are banned from the dungeon for good (a test fails the build if they come back).

## 5.29.0
- Relics now work with Sophisticated Backpacks and Sophisticated Storage: a unique relic in a backpack counts as carried by its holder, and duplicates inside backpacks are found.

## 5.28.4
- The Crucible vault pick and its catastrophe no longer crash the server on a missing class of another mod; they refuse the pick and log the full error instead.

## 5.28.3
- (Docs) Prompt for making icons for this mod's own skills.

## 5.28.2
- The original Djinn weapon designs are back (the 5.25.0 redesign was withdrawn).

## 5.28.1
- Merged grimoire covers get a gilt seam between the two parents' designs.

## 5.28.0
- The dungeon is survivable: mob strength bonuses are halved by default (setting `dungeonEase`), and one monster hit can take at most 30% of your max health (boss 50%). Settings `hitCapEnabled`, `hitCapShare`, `bossHitCapShare`.

## 5.27.1
- Fix: Sigil of Affinity recipe (amethyst shard instead of a page scrap).

## 5.27.0
- Grimoire flicker fixed (pages and book).
- Every magic has its own cover sigil; merged grimoires show both parents' sigils on one cover.
- New item: Sigil of Affinity. Click to pick a magic, sneak-click to re-forge your grimoire into it (levels reset, cover stays).

## 5.26.0
- Genesis Core rework: the Unique/Ultimate skill you give an Avatar is now bound to you for good, so an Avatar can no longer be used to copy skills. Setting `boundSkills` (Soul Forge config) switches this off.

## 5.25.3
- Fix: the Tower Wizard no longer gives another grimoire to a player who stored theirs in a chest.

## 5.25.2 / 5.25.1
- Fixes: the dark Djinn weapons keep their upgraded models; refreshed grip data and render caps.

## 5.25.0
- Djinn weapon ability animations: thrust, slash, spin, slam, raise and dash for weapon acts; the Djinn call raises a hand; Extreme Magic gathers with both arms and releases with a slam.
- (The detail redesign of the weapons in this version was withdrawn in 5.28.2.)

## 5.24.1
- Fix: the Djinn's spiked gauntlet no longer pokes through the weapon in your hand.

## 5.24.0
- The Djinn panel now starts in the top-left corner (drag it anywhere with F9). It shows Trust and Mastery as percentages. New wiki entry about Djinn and Spirit trust.

## 5.23.0
- New: five Veldanava skill cards (Sandalphon, Israfil, Jibril, Solomon, Hercules). Very hard to get: a late-game recipe, the Mana Zone gate, 100 experience levels, a confirm click, one per life.
- The rune spells (Mana Method, True Magic, Rune Field) are paused behind a setting until they are remade.
- The in-game wiki is easier to read: Quick Start, What is new, Veldanava and Rune entries.

## 5.22.0
- Skills level up faster: a setting multiplies mastery gain for almost every skill in the mod (default 3x; 1.0 is the old speed).

## 5.21.0
- All config files now live in one folder: `config/anime_multiverse/` (server files in `serverconfig/anime_multiverse/` of each world). Names and values are unchanged. Old client files move automatically; copy edited values of old world server files by hand.

## 5.20.0
- Layered effects now cover wind, ice, light, fire pillars and eruptions, and lightning arcs.

## 5.19.0
- New: Sigil of Release (frees you of the Sword of Greed and the other sin weapons) and Sigil of Ascension (raises your grimoire one cover rung). Both need a confirming sneak-click.

## 5.18.0
- New layered effect sheets for water, wind, earth, ice, dark, light, nature, space and seal magic, drawn on top of the old impacts. A client setting switches it off.
