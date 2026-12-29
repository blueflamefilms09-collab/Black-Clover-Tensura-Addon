package com.newuniverse.nusmp.multiverse;

import com.newuniverse.nusmp.multiverse.ClassRules.Effect;
import com.newuniverse.nusmp.skill.MasteryBoost;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/** The social class table: the shipped file, today's numbers behind {@code class.rework = false}, the strength setting, the words made from the numbers, and the hunger sample. */
class ClassRulesTest {
    private static final ClassRules.Table NEW = ClassRules.BUILT_IN;

    @Test
    void theShippedFileIsTheBuiltInTable() throws Exception {
        ClassRules.Table file = ClassRules.parse(Files.readString(Path.of("src/main/resources/data/anime_multiverse/tower/class_rules.json")));
        for (SocialClass c : SocialClass.values()) for (Effect e : Effect.values()) assertEquals(NEW.get(c, e), file.get(c, e), 1e-9, c + " " + e);
    }

    @Test
    void theOwnersTable() {
        assertEquals(0.10, NEW.get(SocialClass.COMMONER, Effect.EP_GAIN));
        assertEquals(0.10, NEW.get(SocialClass.COMMONER, Effect.MASTERY_GAIN));
        assertEquals(0.97, NEW.get(SocialClass.COMMONER, Effect.SPELL_POWER));
        assertEquals(0.03, NEW.get(SocialClass.ROYALTY, Effect.EP_GAIN));
        assertEquals(0.0, NEW.get(SocialClass.NOBLE, Effect.EP_GAIN));
        assertEquals(1.05, NEW.get(SocialClass.NOBLE, Effect.HUB_PRICE));
        assertEquals(0.85, NEW.get(SocialClass.PEASANT, Effect.HUNGER));
        for (SocialClass c : SocialClass.values()) {
            assertNotEquals("none", NEW.describe(c, true, 100), c + " gets nothing");
            assertNotEquals("none", NEW.describe(c, false, 100), c + " pays nothing");
        }
    }

    /** The 1.11.0 numbers, written out by hand: {@code class.rework = false} must give exactly these. */
    @Test
    void theOldTableIsTodaysNumbers() {
        Map<SocialClass, double[]> cost = Map.of(SocialClass.ROYALTY, new double[]{0.95, 1.0, 0.9}, SocialClass.NOBLE, new double[]{0.97, 1.04, 1.0},
                SocialClass.COMMONER, new double[]{1.0, 1.0, 1.0}, SocialClass.PEASANT, new double[]{1.05, 0.96, 1.1});
        cost.forEach((c, v) -> {
            assertEquals(v[0], ClassRules.OLD.get(c, Effect.SPELL_COST));
            assertEquals(v[1], ClassRules.OLD.get(c, Effect.SPELL_POWER));
            assertEquals(v[2], ClassRules.OLD.get(c, Effect.STARS));
            for (Effect e : new Effect[]{Effect.EP_GAIN, Effect.REGEN, Effect.HEALTH_SHARE, Effect.HUNGER, Effect.HUB_PRICE}) assertEquals(e.neutral, ClassRules.OLD.get(c, e), c + " " + e);
        });
        assertEquals(4, ClassRules.OLD.get(SocialClass.PEASANT, Effect.HEALTH));
        assertEquals(0.03, ClassRules.OLD.get(SocialClass.PEASANT, Effect.SPEED));
        assertEquals(-1, ClassRules.OLD.get(SocialClass.NOBLE, Effect.ARMOR));
        assertEquals(0.05, ClassRules.OLD.get(SocialClass.NOBLE, Effect.MASTERY_GAIN));
        assertEquals(1, ClassRules.OLD.get(SocialClass.ROYALTY, Effect.LUCK));
        assertEquals(-2, ClassRules.OLD.get(SocialClass.ROYALTY, Effect.HEALTH));
        assertEquals(0.05, ClassRules.OLD.get(SocialClass.COMMONER, Effect.LEARNING_GAIN));
        assertEquals("none", ClassRules.OLD.describe(SocialClass.COMMONER, false, 100));
    }

    @Test
    void strengthScalesTheDistanceFromNeutral() {
        for (SocialClass c : SocialClass.values()) for (Effect e : Effect.values()) {
            assertEquals(e.neutral, NEW.get(c, e, 0), 1e-9);
            assertEquals(NEW.get(c, e), NEW.get(c, e, 100), 1e-9);
            assertEquals(e.neutral + 2 * (NEW.get(c, e) - e.neutral), NEW.get(c, e, 200), 1e-9);
        }
        assertEquals("none", NEW.describe(SocialClass.NOBLE, true, 0));
        ClassRules.Table cheap = ClassRules.parse("{\"NOBLE\":{\"spell_cost\":0.2}}");
        assertTrue(cheap.get(SocialClass.NOBLE, Effect.SPELL_COST, 200) > 0, "a cost must never reach zero");
    }

    @Test
    void theWordsComeFromTheNumbers() {
        assertEquals("10% more EP gained, 10% more mastery, 5% faster skill learning", NEW.describe(SocialClass.COMMONER, true, 100));
        assertEquals("spells hit 3% weaker", NEW.describe(SocialClass.COMMONER, false, 100));
        assertEquals("10% more magicule and aura regeneration, 5% more mastery".length(), NEW.describe(SocialClass.NOBLE, true, 100).split(", spells")[0].length());
        assertEquals("-1 armor, Hub prices 5% higher", NEW.describe(SocialClass.NOBLE, false, 100));
        assertEquals("-2 max health, 10% fewer gold stars", NEW.describe(SocialClass.ROYALTY, false, 100));
        assertTrue(NEW.describe(SocialClass.PEASANT, true, 100).endsWith("hungry 15% slower"));
        assertEquals("spells hit 1.5% weaker", NEW.describe(SocialClass.COMMONER, false, 50));
    }

    @Test
    void aBadFileIsRefused() {
        for (String bad : new String[]{"", "[]", "{\"KING\":{}}", "{\"NOBLE\":{\"wings\":1}}", "{\"NOBLE\":{\"spell_cost\":0}}", "{\"NOBLE\":{\"ep_gain\":99}}", "{\"NOBLE\":{\"ep_gain\":\"NaN\"}}", "{\"NOBLE\":3}"})
            assertThrows(RuntimeException.class, () -> ClassRules.parse(bad), bad);
        ClassRules.Table one = ClassRules.parse("{\"noble\":{\"luck\":3}}");
        assertEquals(3, one.get(SocialClass.NOBLE, Effect.LUCK));
        assertEquals(1.0, one.get(SocialClass.NOBLE, Effect.SPELL_POWER), "a row in the file replaces the whole row");
        assertEquals(0.10, one.get(SocialClass.COMMONER, Effect.EP_GAIN), "a class the file leaves out keeps its row");
    }

    /** Plays vanilla's food rule in small steps and samples it every 40 ticks: 15 % less exhaustion is what remains, over many bars. */
    @Test
    void hungerRunsAtTheGivenSpeed() {
        assertEquals(500 / 0.85, distance(0.85), 6);
        assertEquals(500, distance(1.0), 6);
        assertEquals(3f, ClassRules.slowerHunger(10, 0f, 1f, 14, 2f, 3f, 0.85), "eating is never taxed or paid");
        assertEquals(1f, ClassRules.slowerHunger(10, 0f, 3f, 10, 0f, 1f, 0.85), "another relic lowered it: nothing to give back");
        assertTrue(ClassRules.slowerHunger(20, 5f, 0f, 20, 5f, 2f, 0.85) < 2f);
    }

    /** Exhaustion a player with 125 points of food can spend until the bar is empty. */
    private static double distance(double use) {
        int food = 120, lf = food;
        float sat = 5f, ex = 0f, ls = sat, le = ex;
        double walked = 0;
        for (int t = 1; food > 0; t++) {
            ex += 0.03f;
            walked += 0.03;
            if (ex > 4f) { ex -= 4f; if (sat > 0) sat = Math.max(sat - 1, 0); else food--; }
            if (t % 40 == 0) { ex = ClassRules.slowerHunger(lf, ls, le, food, sat, ex, use); lf = food; ls = sat; le = ex; }
        }
        return walked;
    }

    /** Whole points keep a 10 % bonus on average instead of losing it to rounding. */
    @Test
    void wholePointsKeepTheirShare() {
        assertEquals(3, MasteryBoost.whole(3.0, 0.999));
        assertEquals(4, MasteryBoost.whole(3.3, 0.29));
        assertEquals(3, MasteryBoost.whole(3.3, 0.31));
        assertEquals(0, MasteryBoost.whole(0, 0));
    }
}
