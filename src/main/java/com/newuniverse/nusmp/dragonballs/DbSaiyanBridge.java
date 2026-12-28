package com.newuniverse.nusmp.dragonballs;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.saiyan.SaiyanEntry;
import com.newuniverse.nusmp.saiyan.SaiyanTree;

/**
 * The ONLY file of the Dragon Balls that names the Saiyan classes: it fills {@link DbHooks#makeSaiyan} with {@code SaiyanEntry.become} (the same way in as the
 * Saiyan Blood Vial). If the Saiyan code changes, this is the one place to touch. Any failure is logged and answered as "not possible", never thrown into the wish.
 */
final class DbSaiyanBridge {
    private DbSaiyanBridge() {}

    static void install() {
        DbHooks.earnedRace = SaiyanEntry::earnedOnly;
        DbHooks.paths = SaiyanEntry::paths;
        DbHooks.namesPath = SaiyanTree::namesPath;
        DbHooks.switchBranch = (p, text) -> {
            try {
                return SaiyanEntry.switchBranch(p, text);
            } catch (RuntimeException | LinkageError t) {
                LogUtils.getLogger().warn("[anime_multiverse] dragon balls: the Saiyan branch wish could not be applied", t);
                return null;
            }
        };
        DbHooks.makeSaiyan = p -> {
            try {
                return SaiyanEntry.become(p) == SaiyanTree.Entry.OK;
            } catch (Throwable t) {
                LogUtils.getLogger().warn("[anime_multiverse] dragon balls: the Saiyan wish could not be applied", t);
                return false;
            }
        };
    }
}
