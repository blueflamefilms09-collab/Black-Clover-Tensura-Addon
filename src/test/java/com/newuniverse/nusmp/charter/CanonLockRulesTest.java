package com.newuniverse.nusmp.charter;

import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** A character grimoire belongs to the first player who binds it, and the drop claim can follow that player. */
class CanonLockRulesTest {
    private static final UUID A = new UUID(1, 1), B = new UUID(2, 2);

    @Test
    void onlyTheMasterMayBind() {
        DropLedger masters = new DropLedger();
        assertTrue(CanonLockRules.mayBind(true, masters.claim("yami"), B), "nobody has it yet");
        masters.markDropped("yami", A, "Ayla", 1);
        assertTrue(CanonLockRules.mayBind(true, masters.claim("yami"), A), "the master may bind it again");
        assertFalse(CanonLockRules.mayBind(true, masters.claim("yami"), B));
        assertTrue(CanonLockRules.mayBind(false, masters.claim("yami"), B), "the switch restores the old way");
        assertTrue(CanonLockRules.mayBind(true, masters.claim("asta"), B), "the other grimoires are untouched");
    }

    @Test
    void theDropClaimFollowsWhoeverBoundIt() {
        DropLedger drops = new DropLedger();
        drops.markDropped("dante", B, "Bram", 1);
        drops.hand("dante", new DropLedger.Claim(A, "Ayla", 2));
        assertEquals(A, drops.claim("dante").id());
        assertFalse(drops.markDropped("dante", B, "Bram", 3), "the boss still never drops a second one");
        drops.hand("zenon", new DropLedger.Claim(A, "Ayla", 2));
        assertTrue(drops.hasDropped("zenon"), "a grimoire bound before its boss fell is not dropped either");
    }

    @Test
    void onlyAntiMagicHasNoBasicGrimoire() {
        assertFalse(CanonLockRules.hasBasicVersion("ANTI_MAGIC"));
        assertTrue(CanonLockRules.hasBasicVersion("DARK"));
    }
}
