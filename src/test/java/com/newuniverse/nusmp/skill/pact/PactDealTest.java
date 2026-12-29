package com.newuniverse.nusmp.skill.pact;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class PactDealTest {
    static PactDeal deal() {
        PactDeal d = new PactDeal(UUID.randomUUID());
        d.maker = UUID.randomUUID(); d.target = UUID.randomUUID(); d.makerName = "Flex";
        d.targetGets.add(PactGood.skill("anime_multiverse:spearhead", PactRules.How.GIVE, 0));
        d.targetGives.add(PactGood.attribute(PactGood.Attr.HEALTH, 5, 240));
        return d;
    }

    @Test void sentenceReadsLikeThePack() {
        PactDeal d = deal();
        assertEquals("Flex gives you Spearhead for ever. You give Flex 5 % health for 10 days.", PactWords.sentence(d, id -> "Spearhead"));
    }

    @Test void goodsAreValidatedAndClamped() {
        assertFalse(new PactGood(PactGood.Kind.ATTRIBUTE, "nonsense", 5, null, 0, null).valid());
        assertFalse(PactGood.attribute(PactGood.Attr.LUCK, 99, 0).valid());
        assertFalse(PactGood.item("stone", 1, "").valid());   // needs a namespace
        assertTrue(PactGood.item("minecraft:stone", 64, "").valid());
        assertEquals(0.0, new PactGood(PactGood.Kind.ITEM, "a:b", Double.NaN, null, -4, null).amount());
        assertTrue(PactGood.skill("a:b", PactRules.How.GIVE, 99).permanent());
        assertEquals(0L, PactGood.skill("a:b", PactRules.How.GIVE, 99).hours());
        assertFalse(PactGood.skill("a:b", PactRules.How.LEND, 99).permanent());
    }

    @Test void worthIsMoreForGivingThanForLending() {
        double give = PactWorth.of(PactGood.skill("a:b", PactRules.How.GIVE, 0), id -> PactRules.Rank.UNIQUE, 1e6);
        double lend = PactWorth.of(PactGood.skill("a:b", PactRules.How.LEND, 0), id -> PactRules.Rank.UNIQUE, 1e6);
        assertTrue(give > lend);
        // the wiki's example: two Unique skills for 5 % health is a red deal for the one who gives the skills
        double two = 2 * give, five = PactWorth.of(PactGood.attribute(PactGood.Attr.HEALTH, 5, 240), null, 1e6);
        assertTrue(PactRules.needsSecondYes(two, five));
        assertEquals(PactGood.Kind.SKILL, PactWorth.worst(List.of(PactGood.item("a:b", 1, ""), PactGood.skill("a:c", PactRules.How.GIVE, 0)), id -> PactRules.Rank.EXTRA, 1).kind());
    }

    @Test void makerCanNeverBreakAndPartnerGetsOneWarning() {
        PactDeal d = deal(); d.status = PactDeal.Status.RUNNING; d.signedAt = 0;
        assertFalse(d.fault(1000, 6000));            // first fault: a warning
        assertEquals(1, d.faults);
        assertFalse(d.graceOver(1000 + 50 * 6000, 6000));
        assertTrue(d.graceOver(1000 + 50 * 6001, 6000));
        d.repaired();
        assertEquals(0, d.faults);
        d.fault(10, 6000);
        assertTrue(d.fault(20, 6000));               // the second one breaks it
    }

    @Test void endingNeedsAWayOut() {
        PactDeal d = deal(); d.status = PactDeal.Status.RUNNING;
        assertFalse(d.mayEnd(UUID.randomUUID()));
        d.wayOut = PactDeal.WayOut.MAKER;
        assertTrue(d.mayEnd(d.maker)); assertFalse(d.mayEnd(d.target));
        assertTrue(d.sayEnd(d.maker));
        d.wayOut = PactDeal.WayOut.AGREED;
        assertFalse(d.sayEnd(d.maker)); assertTrue(d.sayEnd(d.target));
        d.status = PactDeal.Status.OPEN;
        assertFalse(d.mayEnd(d.maker));
    }

    @Test void timeRunsOut() {
        PactDeal d = deal(); d.status = PactDeal.Status.RUNNING; d.signedAt = 1000; d.durationMillis = 5000;
        assertFalse(d.timeIsUp(5999)); assertTrue(d.timeIsUp(6000));
        d.durationMillis = 0; assertFalse(d.timeIsUp(Long.MAX_VALUE));
    }
}
