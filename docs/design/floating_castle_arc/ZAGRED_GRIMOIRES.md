# Zagred's two grimoires: Basic and Genesis

Both grimoires hold **Kotodama Magic**, the mod's existing player magic with 18 Words (`book/KotodamaWords`). They use the same Words, the same casting and the same counters. What changes is **how many** Words a grimoire holds and **how strong** they are. The numbers live in `code/ZagredGrimoires.java` (pure, checked).

| | **Basic**: Grimoire of the Word Devil | **Genesis**: The Five-Leaf Grimoire of Zagred |
|---|---|---|
| Id | `zagred_grimoire` | `five_leaf_grimoire_genesis` |
| Grade | UNIQUE (pink) | **GENESIS** (white, the mod's tier 7) |
| How you get it | 2% per fighter on every Zagred kill | **`one_of_one`**: issued through the God of Order's ledger, so **only one exists in the world**. The first Zagred kill on the server that rolls it gets it; after that it never drops again while it exists |
| Words | **6**: Reverse, Halt, Swords, Fall, Heal, Shatter (what he used before his grimoire changed) | **All 18 (3×)**: Halt, Shatter, Heal, Sludge, Trident, Swords, Seal, Reject, Fall, Reveal, Sleep, Petrify, Fear, Banish, Reverse, Drain, Redact, Overwrite |
| Strength (damage, healing, duration) | ×1 | **×5 on binding, rising evenly to ×10 at full grimoire mastery** |
| Range | ×1 | ×1.5 → ×2 |
| Cooldowns | ×1 | ×0.6 → ×0.4 (never lower: no spam) |
| Extra powers | none | three five-leaf powers (below) |
| Look | black cover, one red mouth-shaped clasp, red-black letters on the pages | the corrupted five-leaf clover: a black cover with a **five-leaf clover** of dark veins, pages that whisper, a mouth on the spine that opens when a Word is spoken |

## Genesis: the three five-leaf powers (canon: what the five-leaf grimoire gave Zagred)

1. **Underworld Hounds** (summon). Up to 3 small underworld beasts for 30 s, which eat magic projectiles aimed at you and bite for 6 (×grimoire strength, under the PvP cap). Cooldown 3 minutes. Canon: the monsters from his mouths and portals.
2. **Dismantling Trident** (weapon art). Conjures his trident for one throw: a 12-block line that **breaks one magic barrier or shield** it touches and deals heavy damage. It never breaks blocks in claimed land. An Anti-Magic hit cuts it (canon: Asta's sword cut it). Cooldown 2 minutes.
3. **Flood of the Underworld** (ultimate). A 6-block pool for 6 s that drains magicules from mobs in it, and from players only where PvP is on. Cooldown 10 minutes. Canon: the flood that ate magic and life force. Toned down: no block changes, and it never spreads.

## Safety rules (so a Genesis item can't wreck a server)

- **PvP cap:** "5× to 10× stronger" applies to the Word's own numbers. A hit on a **player** is still capped by the mod's `BalanceLaw` (the cap of a sliver of a player's health that every boss and skill obeys). It is a monster-raid and PvE powerhouse, not a one-shot PvP button.
- **Bound:** the Genesis grimoire binds to its first owner. It can't go into containers, can't be duplicated, and drops are blocked (like the mod's other ledger relics).
- **Lost means back in play:** if it is destroyed (lava, void), the ledger frees the slot and the next Zagred kill can roll it again. If the owner hasn't logged in for a configurable time (suggested 30 days), the ledger can also reclaim it (server setting, off by default).
- **One-time announcement:** when it drops, the whole server gets one chat line: "The Five-Leaf Grimoire of Zagred has chosen <player>."
- **Mastery:** it uses the grimoire's existing mastery (Kotodama use). ×10 is reached only at full mastery, so it is earned.

## Code

- **Numbers:** `code/ZagredGrimoires.java`, with the word lists, strength, range and cooldown multipliers. Checked: Genesis has exactly 3× the Words of the basic one and contains all of them, and strength is 5 at 0 mastery, 10 at full mastery and capped there.
- **Where to hook it:** where `KotodamaWords` scales a Word's numbers from the caster's grimoire, read the held grimoire's kind and multiply by `ZagredGrimoires.power(kind, mastery)`, then let `BalanceLaw` cap player damage as usual.
- **Genesis drop:** goes through the boss table's `one_of_one` (`drops/zagred.json`), the same as the mod's other once-per-world relics.
