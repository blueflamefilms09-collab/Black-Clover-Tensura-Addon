# Elf Reincarnation event (5.47.0)

From the owner's Elf pack (docs/design/all_packs, Black Clover arc 8). **Built in this release** (no new dimensions): `/multiverse elves start` (op, at your feet = the stage) sends everybody an invitation with **[DEFEND THE KINGDOM] [DECLINE] [WHERE?]** buttons (5 minutes). Joiners (max 16) are taken to the stage and sent home after. Phases: **Glow** (hidden elf souls wake) → **Descent** (5 waves of Possessed Knights, at most 24 alive, one wave a minute, no drops) → **Estates** (Fana, Vetto and Rhya, the arc bosses that already exist) → **Palace climb** (Patolli) → **Finale** (Zagred) → **Spirit Light Tree** (60 s: awakened players choose **[BOND]** or **[RELEASE]**). Lost after 45 minutes or when no defender is left standing. Boss bar shows the phase.

**Elf Soul:** each player has one hidden roll at first login (`realms.elfSoulChance`, 8%); a sleeping soul wakes at the Glow. An awakened defender's pressure meter fills with damage taken (percent of max health); at 100 the elf takes over for 15 s (Strength II, Speed II, Resistance I) and by default hits only monsters (`realms.elfPvp` lets it hit players). Bond = permanent +6% move speed, -5% attack damage (reapplied at login); Release = a keepsake (Totem of Undying).

Settings (server, `nusmp-realms-server.toml`): `realms.elfEvent` (true), `realms.elfPvp` (false), `realms.elfSoulChance` (0.08).

**NOT built (honest list):** the Royal Capital and Shadow Palace dimensions, the shrinking gate and Glamour World, the Sephirot Monument / five-stone trigger, Licht (boss or ally) and Lemiel's side quest, the new elf bosses (Lufulu, Ratri, Kivn, Lira, Drowa+Eclat, Charla, the Kaiser elf), the Dark Elf Patolli phase and Zagred's heart/ooze layer, the Tensura-elf `RaceBuffs` layer, the twice-reincarnated ending, the opt-in "elf side" for players, drops/grimoires from the pack. The existing bosses stand in for the new ones.

**Cost (rule 11):** one event at a time; second-tick scans only the participants; at most 24 knights, 3 bosses at once; no block changes; state dropped at the end, on logout, death and server stop. Packets: boss bar and a few chat lines.
