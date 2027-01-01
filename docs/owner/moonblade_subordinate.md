# Moonblade Dancer and the card followers are Tensura subordinates (6.26.0)

REPLACED: `GachaFollowerEntity` was a plain PathfinderMob. It now extends Tensura's `TensuraHumanoidEntity` (same entity id `gacha_follower`, same class name; followers are never saved, so no old save is touched).
NEW: tamed to the summoner at summon time (`tame(player)`); plain right-click with an empty hand cycles Tensura's order (follow, wander, stay) and writes it back to the card order; sneak + right-click opens Tensura's own equipment screen; the Moonblade pair shows there as fake (untakeable) items. Right-click with an item still gives the trust gift.
KEPT: card summon/recall, order buttons in the Gacha UI, trust, casting brain goal, no saving.
CHANGED BEHAVIOUR: the old sneak + empty hand high-five is replaced by the Tensura equipment screen (FollowerTrust.highFive stays in the code, unreachable). Owner decision: bring it back on another input?
NOT DONE: EP/magicule stat lines in the menu, the Tensura skill menu (Better Subordinates tab, optional mod).
COST (rule 11): N followers x 1 AI tick as before (capped by SERVER_MAX), owner lookup every 40 ticks, one packet per menu open (Tensura's). No new entities, no new per-tick scans.
TESTS: GachaOrderMapTest (pure), self-test `gacha.sub` (tamed, orders drive flags, pair held, unsaved).
CAVEATS: not seen in a game; Tensura brain vs our goal coexistence is unverified; CI is the first compile.
