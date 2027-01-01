# Multiverse of Anime: changelog 5.33.0 to 5.48.1 (for CurseForge)

Everything since the 5.32.0 upload, in plain words. Thank you to everyone who leaves comments: a lot of this is your feedback.

## Short version (paste into the CurseForge box)

**Thanks to AmeneTejiKara** ("played 24 hours and have no idea how to progress") and **Moonslasher** ("why am I spending 100 thousand mana for 20 damage"): both are fixed below.
- NEW: `/multiverse path` tells you what to do next, step by step, and there is a "START HERE" page in the in-game Wiki. Genos (One Punch Man) now waits in the lobby and explains it too.
- FIXED: grimoire spells no longer eat a huge slice of a big mana pool (capped at 2,000 mana per page; setting `grimoireCostCap`).
- NEW: two new places to visit: the Witches' Forest and the Hidden Sea Temple (now the Seabed Temple), reached through little tears in forests and oceans or gates you build.
- NEW: Temple Battle Royale, a fight with the Witch Queen, new bosses, and the first part of the Elf Reincarnation event with its own Shadow Palace dimension.
- FIXED: Goku no longer gives hundreds of millions of EP and drops much better loot. The Wizard King crown no longer gives absurd EP and is a bit stronger.
- NEW: one command turns all Dragon Balls off. Lobby NPCs can no longer be killed.

## Full list

### 5.48.x - The Shadow Palace
- New dimension, the Shadow Palace: ten big round rooms joined by lift tubes (look where you want to go, sneak to flip direction). It is used by the Elf Reincarnation event, and ops can visit with `/multiverse elves palace`. Setting `realms.elfPalace` turns it off.

### 5.47.0 - Elf Reincarnation (first part)
- A new opt-in server event, started by ops with `/multiverse elves start`. Everyone gets an invitation with Join / Decline buttons. Defenders fight waves, then bosses, then a finale. Some players have a hidden chance of waking an "elf soul" with a special ending choice. Early version: more of it is still to come.

### 5.46.0 - New bosses
- The Royal Knights Examiner (parries blows from the front) and Megicula the Curse Devil (curses that spread between fighters standing close). They plug into the quest line.

### 5.45.x - Lobby and shop
- The lobby NPCs (quest giver, merchant and the rest) can't be killed any more, not even by `/kill`. Setting `hub.npcs.unkillable`.
- 17 new things in the shop and 21 new quests for items and bosses from the rest of the mod pack. Ender pearls now cost 900 per 2 (was 700) so quests can't be farmed against the shop.

### 5.44.0 - Temple Battle Royale and the Witch Queen
- Temple Battle Royale in the sea realm: `/multiverse realm game`. Up to 8 players are split into four arenas, each with a priest to beat.
- The Witch Queen has a new blood-magic fight. Water makes her hits weaker.

### 5.43.0 - Bigger Witches' Forest and Seabed Temple
- The Witches' Forest has a great stone wall, towers, a market and new villagers. The sea temple has a barrier gate, whirlpool and priests' quarters.

### 5.42.x - Dragon Balls and the road
- One command, `/multiverse dragonballs disable`, switches the whole Dragon Ball system off (and `enable` back on). A second rule stops wishes from changing Magic Knight ranks.
- Quest bosses now tick off their quests when you kill them, and `/multiverse path` shows your long-term goals too.

### 5.41.0 - Wizard King
- The crown no longer gives hundreds of millions of EP (capped to +50% by default) and the Wizard King is a bit stronger in everything else. Settings `wizardKingRework` and `wizardKingEpMultiplier`.

### 5.40.0 - Goku
- Beating Goku no longer pays about 600 million EP (capped at 500,000, setting `goku_boss.epRewardCap`) and his drops are much better (more Magic Stones, netherite, a Nether Star, totems and more).

### 5.39.0 - Seabed Temple
- The Hidden Sea Temple becomes the Seabed Temple: an undersea city, a maze with Gifso's game arena, a mangrove forest, a solution cave, a tide pool, Leviathan's shrine, and Gifso, Kahono, Kianto and Zio to talk to.

### 5.38.0 - A road through the mod (thanks, AmeneTejiKara!)
- `/multiverse path` shows the order to do things in, with ticks for what you have done and one "Next:" line. A "START HERE" page opens the in-game Wiki. New players get told about it once. Genos from One Punch Man is a new guide in the lobby.

### 5.37.0 - Spell cost (thanks, Moonslasher!)
- A grimoire page's price was a percentage of your whole mana pool, so a big pool paid a fortune. It's now capped at 2,000 mana per page. Setting `grimoireCostCap` (0 = old behaviour).

### 5.36.0 - Djinn Households
- A household member can now use a Half Equip of the lent Djinn, plus a link that gives them bonuses while the owner is equipped, and their assimilation drops faster while the owner is near.

### 5.35.0 - Bigger realms
- Witches' Forest and sea realm are much bigger and better lit. They ask for EP to enter (250,000 and 1,000,000; settings `witchesEp`, `seaEp`, `epGate`). Devil Awakening mastery has more ways to earn it.

### 5.34.0 - Lived-in village
- Four talking witches and a village cat. The Magic Room Key gives you your own private study. Every floor type has its own guardian drops.

### 5.33.0 - Realm Gates
- Two new dimensions, the Witches' Forest and the Hidden Sea Temple. Little tears open in forests and oceans, or build a Witch Gate Sigil / Tide Gate Sigil ring. `/multiverse realm status|enter|home`.

## Not done yet
Elf Reincarnation is only partly built (capital, more elf bosses and more to come). "Gen 1st form" was cut off mid-sentence and is not done. Nothing here has been checked by me in a live game: tell me what feels wrong.
