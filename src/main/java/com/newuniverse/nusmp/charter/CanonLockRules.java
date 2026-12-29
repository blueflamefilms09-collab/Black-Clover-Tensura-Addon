package com.newuniverse.nusmp.charter;

import java.util.UUID;

/** Why (owner): a character grimoire is one of one: it belongs to the first player who binds it in a world. Pure, so the rule is a test. */
public final class CanonLockRules {
    private CanonLockRules() {}

    /** May this player bind the grimoire whose owner of record is {@code master} (null = nobody yet)? */
    public static boolean mayBind(boolean lockOn, DropLedger.Claim master, UUID who) {
        return !lockOn || master == null || who.equals(master.id());
    }

    /** Anti-Magic has only the one grimoire (Asta's); every other magic also has a basic grimoire. */
    public static boolean hasBasicVersion(String magic) { return !"ANTI_MAGIC".equals(magic); }
}
