package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.gacha.GachaRules.Rarity;
import com.newuniverse.nusmp.gacha.GachaStageRules.Stage;
import com.newuniverse.nusmp.gacha.GachaStageRules.Table;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** The two stages of the Unlimited Gacha: weak Unique, unbound Ultimate, and the old single stage kept behind the setting. */
class GachaStageRulesTest {
    private static Table t(Stage s) { return GachaStageRules.table(s, GachaStageRules.DEFAULT_UNIQUE_CEILING, GachaStageRules.DEFAULT_UNIQUE_COST_MULT); }

    @Test void theWeakStageIsGarbageAndTheUnboundOneIsNot() {
        Table weak = t(Stage.UNIQUE), op = t(Stage.ULTIMATE), old = t(Stage.LEGACY);
        assertEquals(Rarity.SR.ordinal(), weak.ceiling());
        assertEquals(Rarity.EX.ordinal(), op.ceiling());
        assertTrue(weak.capTotal() < old.capTotal() && old.capTotal() < op.capTotal());
        assertTrue(weak.epShare() < old.epShare() && old.epShare() < op.epShare(), "followers weaker, then normal, then stronger");
        assertTrue(weak.dailyCap() < old.dailyCap() && old.dailyCap() < op.dailyCap());
        assertTrue(GachaStageRules.cost(weak, 1000, 1) > GachaStageRules.cost(old, 1000, 1), "the weak stage pays double");
        assertTrue(GachaStageRules.cost(op, 1000, GachaRules.TEN) < GachaStageRules.cost(old, 1000, GachaRules.TEN), "the unbound ten-roll is cheap");
        assertEquals(GachaRules.cost(1000, GachaRules.TEN), GachaStageRules.cost(old, 1000, GachaRules.TEN), 1e-9, "the old stage prices exactly as before");
        assertEquals(GachaRules.cost(1000, 1), GachaStageRules.cost(old, 1000, 1), 1e-9);
    }

    @Test void theCeilingTurnsEverythingAboveItIntoError() {
        Table weak = t(Stage.UNIQUE);
        assertEquals(Rarity.SR, GachaStageRules.clamp(Rarity.SR, weak));
        assertEquals(Rarity.E, GachaStageRules.clamp(Rarity.SSR, weak));
        assertEquals(Rarity.E, GachaStageRules.clamp(Rarity.EX, weak));
        for (Rarity r : Rarity.values()) assertEquals(r, GachaStageRules.clamp(r, t(Stage.ULTIMATE)), "nothing is capped at the unbound stage");
        Table soft = GachaStageRules.table(Stage.UNIQUE, Rarity.SSSR.ordinal(), 1.0);
        assertEquals(Rarity.SSSR, GachaStageRules.clamp(Rarity.SSSR, soft), "the server can soften the ceiling");
        assertEquals(Rarity.EX.ordinal(), GachaStageRules.table(Stage.UNIQUE, 99, 1.0).ceiling(), "a ceiling is bounded");
        assertEquals(0, GachaStageRules.table(Stage.UNIQUE, -5, 1.0).ceiling());
    }

    @Test void stageFollowsTheSkillAndTheSetting() {
        assertEquals(Stage.UNIQUE, GachaStageRules.stageOf(true, false));
        assertEquals(Stage.ULTIMATE, GachaStageRules.stageOf(true, true));
        assertEquals(Stage.LEGACY, GachaStageRules.stageOf(false, false), "the setting off restores the old behaviour");
        assertEquals(Stage.LEGACY, GachaStageRules.stageOf(false, true));
    }

    @Test void followerCapsPerStage() {
        Table weak = t(Stage.UNIQUE), op = t(Stage.ULTIMATE);
        assertTrue(GachaStageRules.fits(weak, Rarity.SR, 0, 1));
        assertFalse(GachaStageRules.fits(weak, Rarity.SR, 0, 2), "two followers at most at the weak stage");
        assertTrue(GachaStageRules.fits(weak, Rarity.UR, 0, 0), "a UR drawn before the stages existed can still be commanded, one of them");
        assertFalse(GachaStageRules.fits(weak, Rarity.UR, 1, 0));
        assertTrue(GachaStageRules.fits(op, Rarity.UR, 1, 3));
        assertFalse(GachaStageRules.fits(op, Rarity.UR, 2, 3), "six in all, two of the highest ranks");
        assertFalse(GachaStageRules.fits(op, Rarity.SR, 2, 4));
        assertEquals(0.0, GachaStageRules.effectiveEp(op, -4), "no negative power");
        assertEquals(150.0, GachaStageRules.effectiveEp(op, 100), 1e-9);
    }
}
