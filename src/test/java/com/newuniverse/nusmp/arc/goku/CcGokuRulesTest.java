package com.newuniverse.nusmp.arc.goku;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.newuniverse.nusmp.skill.rules.UltimateClass;
import org.junit.jupiter.api.Test;

/** CC Goku (docs/owner/goku_pack): the owner's checks from the pack, plus the no-ceiling rule, the Tensura cap margin and the lore list. Pure maths. */
class CcGokuRulesTest {
    static void ok(boolean b, String w) { assertTrue(b, w); }
    static double base(double p) { return CcGokuRules.baseEp(p, 1e8, 2); }

    @Test void packChecks() {
        ok(base(0) == 1e8 && base(Double.NaN) == 1e8 && base(-5) == 1e8 && base(4e7) == 1e8, "100 million by default");
        ok(base(5e7) == 1e8 && base(6e7) == 1.2e8 && base(1e12) == 2e12, "twice the player");
        ok(base(Double.POSITIVE_INFINITY) == 1e8, "silly numbers");
        ok(CcGokuRules.held(2e9, 1e8) == 2e9 && CcGokuRules.held(1e8, 2e9) == 2e9, "only up in a fight");
        for (double p = 0; p < 1e14; p = p * 3 + 1) for (double share = 0.1; share < 20; share *= 2) ok(CcGokuRules.otherBossEp(Math.max(5e6, p * share), base(p), false) < base(p), "every other boss has less EP, whatever the settings");
        ok(CcGokuRules.otherBossEp(3e6, 1e8, false) == 3e6, "a small boss keeps its EP");
        ok(CcGokuRules.otherBossEp(5e8, 1e8, true) == 5e8, "a boss on the lore list may pass him");
        ok(CcGokuRules.aboveOthers(10, 4800) == 6000 && CcGokuRules.aboveOthers(9000, 4800) == 9000 && CcGokuRules.aboveOthers(5, Double.NaN) == 5, "health and damage above all others");
        for (double p = 1; p < 1e14; p *= 3) {
            ok(base(p) >= 2 * p, "always at least double");
            for (int i = 1; i < CcGokuRules.FORMS.size(); i++) ok(CcGokuRules.formEp(base(p), i) > CcGokuRules.formEp(base(p), i - 1), "every form has more EP");
            ok(CcGokuRules.curve(p * 3) >= CcGokuRules.curve(p), "never weaker with more EP");
            ok(CcGokuRules.curve(p) >= UltimateClass.epScale(p, 12) - 1e-9, "never behind the player's own EP bonus");
            ok(CcGokuRules.curve(p) >= GokuBossMath.epCurve(p, 8) - 1e-9, "never weaker than today");
        }
        for (int i = 1; i < CcGokuRules.FORMS.size(); i++) {
            CcGokuRules.Form f = CcGokuRules.FORMS.get(i), b = CcGokuRules.FORMS.get(i - 1);
            ok(f.damage() > b.damage() && f.hpBelow() < b.hpBelow() && f.timeFrac() > b.timeFrac(), "order " + f.id());
        }
        for (int i = 0; i < GokuLadder.size(); i++) {
            int k = CcGokuRules.fromOldIndex(i);
            ok(CcGokuRules.FORMS.get(k).id().equals(GokuLadder.step(i).id()), "old saves " + i);
            ok(CcGokuRules.formDamage(k, 1) >= GokuLadder.damageMul(i, 1) - 1e-9, "no form hits softer than today: " + GokuLadder.step(i).id());
        }
        ok(CcGokuRules.fromOldIndex(99) == CcGokuRules.FORMS.size() - 1 && CcGokuRules.fromOldIndex(-3) == 0, "bad form number");
    }

    /** Owner's extra rule: no fixed ceiling; he keeps growing with the strongest player. */
    @Test void noCeiling() {
        double prev = 0;
        for (double p = 1e8; p < 1e30; p *= 10) {
            double b = base(p);
            assertEquals(2 * p, b, 2 * p * 1e-12);
            assertTrue(b > prev);
            assertTrue(CcGokuRules.curve(b) > CcGokuRules.curve(prev == 0 ? 1e8 : prev) - 1e-12);
            prev = b;
        }
        assertTrue(base(1e250) > 1e250);
    }

    /** Owner's extra rule: above a Tensura base EP cap by a small margin, never clamped in our own numbers. */
    @Test void exceedsTensuraCap() {
        double cap = 2e9;
        double last = CcGokuRules.FORMS.size() - 1;
        int top = (int) last;
        // weak players: Base 1e8, last form 1e9 is under the cap -> lifted to cap x 1.1
        assertEquals(2.2e9, CcGokuRules.trueEp(1e8, top, cap, 0.10), 1.0);
        assertEquals(1.2e8, CcGokuRules.trueEp(1e8, 1, cap, 0.10), 1.0);                 // other forms are not lifted
        // strong players: already far above the cap, nothing is clamped
        assertEquals(CcGokuRules.formEp(2e12, top), CcGokuRules.trueEp(2e12, top, cap, 0.10), 1.0);
        assertTrue(CcGokuRules.trueEp(2e12, 3, cap, 0.10) > cap);
        // no cap known: plain
        assertEquals(1e9, CcGokuRules.trueEp(1e8, top, 0, 0.10), 1.0);
        assertEquals(1e9, CcGokuRules.trueEp(1e8, top, Double.NaN, 0.10), 1.0);
        // what Tensura can hold
        assertEquals(cap, CcGokuRules.written(2.2e9, cap), 0.0);
        assertEquals(5e8, CcGokuRules.written(5e8, cap), 0.0);
        assertEquals(7e9, CcGokuRules.written(7e9, 0), 0.0);
        // the last form is still above every earlier one
        for (int i = 1; i <= top; i++) assertTrue(CcGokuRules.trueEp(1e8, i, cap, 0.1) > CcGokuRules.trueEp(1e8, i - 1, cap, 0.1));
        // a bad margin reads as the default, a huge one is held to 1
        assertEquals(2.2e9, CcGokuRules.trueEp(1e8, top, cap, Double.NaN), 1.0);
        assertEquals(4e9, CcGokuRules.trueEp(1e8, top, cap, 50), 1.0);
    }

    /** Step 3: his health and damage grow with the curve of his Base EP and never stop. */
    @Test void curveFactors() {
        GokuBossMath.Params p = new GokuBossMath.Params(GokuBossMath.Preset.OVERPOWERED, 1.0, 1.0, true, 0.6, 8.0, 0.35, 10);
        double prevH = 0, prevD = 0;
        for (double e = 1e8; e < 1e16; e *= 10) {
            double c = CcGokuRules.curve(e);
            double h = GokuBossMath.healthFactorAt(c, 1, p), d = GokuBossMath.damageFactorAt(c, 1, p);
            assertTrue(h > prevH && d > prevD, "grows at " + e);
            prevH = h; prevD = d;
        }
        // the old path is the same function with the old curve
        GokuBossMath.Reading r = new GokuBossMath.Reading(1e9, GokuBossMath.Source.EP);
        assertEquals(GokuBossMath.healthFactor(r, 3, p), GokuBossMath.healthFactorAt(GokuBossMath.epCurve(1e9, 8.0), 3, p), 1e-12);
        assertEquals(GokuBossMath.damageFactor(r, 3, p), GokuBossMath.damageFactorAt(GokuBossMath.epCurve(1e9, 8.0), 3, p), 1e-12);
        // the pack's table: 1 million player -> health 8.3 / damage 4.66 before the weights (curve of 100 million Base)
        double c = CcGokuRules.curve(1e8);
        assertEquals(8.3, 1 + 0.6 * (c - 1), 0.05);
        assertEquals(4.66, 1 + 0.3 * (c - 1), 0.05);
        // bad numbers do no harm
        assertTrue(GokuBossMath.healthFactorAt(Double.NaN, 1, p) >= GokuBossMath.MIN_FACTOR);
        assertTrue(GokuBossMath.damageFactorAt(Double.POSITIVE_INFINITY, 1, p) <= GokuBossMath.MAX_DAMAGE_FACTOR);
    }

    /** Step 4: the 14 forms are the old eleven (same indices) plus three; the order of play is the pack's list. */
    @Test void ladderOfFourteen() {
        assertEquals(14, GokuLadder.CC_TOTAL);
        for (int r = 0; r < 14; r++) {
            int idx = GokuLadder.idxAtRank(r);
            assertEquals(CcGokuRules.FORMS.get(r).id(), GokuLadder.stepAny(idx).id(), "rank " + r);
            assertEquals(r, GokuLadder.rankOf(idx));
            assertEquals(idx, GokuLadder.indexOfAny(CcGokuRules.FORMS.get(r).id()));
            assertEquals(CcGokuRules.FORMS.get(r).isNew(), GokuLadder.ccOnly(idx), "new flag " + r);
        }
        // old worlds: an old index keeps its index; the pack's conversion lands on the same form
        for (int i = 0; i < GokuLadder.size(); i++) {
            assertEquals(i, GokuLadder.idxAtRank(CcGokuRules.fromOldIndex(i)), "old save " + i);
            assertEquals(i, GokuLadder.toOldIndex(i));
        }
        // switched off again: a new form falls back to the older form before it
        assertEquals(0, GokuLadder.toOldIndex(11));
        assertEquals(6, GokuLadder.toOldIndex(12));
        assertEquals(6, GokuLadder.toOldIndex(13));
        // the old eleven are untouched
        assertEquals(11, GokuLadder.STEPS.size());
        // never skipped, never down, one at a time, with the dwell
        int rank = 0;
        for (long t = 0; t < 1_000_000 && rank < 13; t += 20) {
            int n = GokuLadder.ccNext(rank, 0.0, 10_000_000L, 14400L, GokuLadder.MIN_DWELL + 1, 13);
            assertTrue(n == rank || n == rank + 1);
            rank = n;
        }
        assertEquals(13, rank);
        assertEquals(5, GokuLadder.ccNext(5, 0.0, 99999L, 14400L, GokuLadder.MIN_DWELL - 1, 13), "dwell holds");
        assertEquals(12, GokuLadder.ccNext(12, 0.0, 99999L, 14400L, 999L, 12), "top holds");
        assertEquals(2, GokuLadder.ccTarget(1, 13, 0.0, 1e9, 3), "no player above him: just the next form");
        assertEquals(5, GokuLadder.ccTarget(1, 13, 8e9, 1e9, 3), "a player far above: skips ahead, at most maxSkip");
        // damage of every form at least as hard as the old one with the same id
        for (int i = 0; i < GokuLadder.size(); i++) assertTrue(GokuLadder.ccDamageMul(i, 1.0) >= GokuLadder.damageMul(i, 1.0) - 1e-9, "damage " + i);
        for (int r = 1; r < 14; r++) assertTrue(GokuLadder.ccDamageMul(GokuLadder.idxAtRank(r), 1.0) > GokuLadder.ccDamageMul(GokuLadder.idxAtRank(r - 1), 1.0));
        // looks data exist for every form and never throw
        for (int i = 0; i < 14; i++) {
            assertTrue(GokuLadder.rgb(i) != 0 || i == 0);
            assertTrue(GokuLadder.skin(i) != null);
            assertTrue(GokuLadder.speedMul(i, 1.0) >= 0.5);
            assertTrue(GokuLadder.ccReduction(i) <= GokuLadder.MAX_REDUCTION + 1e-9);
        }
        assertTrue(GokuLadder.ccDefense(GokuLadder.idxAtRank(13)) >= GokuLadder.ccDefense(GokuLadder.idxAtRank(7)));
    }

    /** Step 5: the attack table. */
    @Test void moveTable() {
        assertEquals(24, CcGokuMoveTable.ROWS.size());
        assertEquals(16, CcGokuMoveTable.ROWS.stream().filter(CcGokuMoveTable.Row::isNew).count());
        // ids unique, forms exist, hits are what the pack says
        java.util.Set<String> ids = new java.util.HashSet<>();
        for (CcGokuMoveTable.Row r : CcGokuMoveTable.ROWS) {
            assertTrue(ids.add(r.id()), "unique " + r.id());
            assertTrue(CcGokuRules.indexOfId(r.fromForm()) >= 0 && CcGokuRules.FORMS.stream().anyMatch(f -> f.id().equals(r.fromForm())), "from form of " + r.id());
            assertTrue(r.lastForm().isEmpty() || CcGokuRules.FORMS.stream().anyMatch(f -> f.id().equals(r.lastForm())), "last form of " + r.id());
            assertTrue(r.share() <= 0.5 + 1e-9 && r.hit() >= 0.0 && r.waitSeconds() >= 3, "numbers of " + r.id());
            assertEquals(r.hit() == 0.0, r.share() == 0.0, "no hit = no share " + r.id());
        }
        // Instant Transmission: the row has the move's real id, from Super Saiyan on, 10 s, at most 12 %
        assertFalse(CcGokuMoveTable.allowedAt(GokuMoves.TRANSMIT, CcGokuRules.indexOfId("super_saiyan") - 1));
        assertTrue(CcGokuMoveTable.allowedAt(GokuMoves.TRANSMIT, CcGokuRules.indexOfId("super_saiyan")));
        assertEquals(200, CcGokuMoveTable.row(GokuMoves.TRANSMIT).waitTicks());
        assertEquals(0.12, CcGokuMoveTable.hitShare(GokuMoves.TRANSMIT, 0.3), 1e-12);
        // windows by place of play
        assertTrue(CcGokuMoveTable.allowedAt("kamehameha", 0) && CcGokuMoveTable.allowedAt("kamehameha", 13));
        assertFalse(CcGokuMoveTable.allowedAt("zanzoken_cage", 0));
        assertTrue(CcGokuMoveTable.allowedAt("zanzoken_cage", 1));
        assertTrue(CcGokuMoveTable.allowedAt("solar_flare", 4) && !CcGokuMoveTable.allowedAt("solar_flare", 5));
        assertTrue(CcGokuMoveTable.allowedAt("kaioken_20_rush", 8) && !CcGokuMoveTable.allowedAt("kaioken_20_rush", 7) && !CcGokuMoveTable.allowedAt("kaioken_20_rush", 9));
        assertTrue(CcGokuMoveTable.allowedAt("final_spirit_bomb", 13) && !CcGokuMoveTable.allowedAt("final_spirit_bomb", 12));
        assertTrue(CcGokuMoveTable.allowedAt("ui_counter", 10) && !CcGokuMoveTable.allowedAt("ui_counter", 9));
        assertTrue(CcGokuMoveTable.allowedAt("unknown_move", 0));
        // limits: the move's own, never above the share in force (30 % classic, 50 % Omega)
        assertEquals(0.04, CcGokuMoveTable.hitShare("ki_barrage", 0.3), 1e-12);
        assertEquals(0.3, CcGokuMoveTable.hitShare("god_kamehameha", 0.3), 1e-12);
        assertEquals(0.34, CcGokuMoveTable.hitShare("god_kamehameha", 0.5), 1e-12);
        assertEquals(0.5, CcGokuMoveTable.hitShare("final_spirit_bomb", 0.5), 1e-12);
        assertEquals(0.3, CcGokuMoveTable.hitShare("nope", 0.3), 1e-12);
        assertEquals(0.3, CcGokuMoveTable.hitShare("ki_barrage", Double.NaN) > 0 ? 0.3 : 0.0, 1e-12);
        // one long move per 12 s
        assertTrue(CcGokuMoveTable.longAllowed("dragon_fist", 1000, 1000 - 240));
        assertFalse(CcGokuMoveTable.longAllowed("dragon_fist", 1000, 1000 - 239));
        assertTrue(CcGokuMoveTable.longAllowed("ki_barrage", 1000, 999));
        assertTrue(CcGokuMoveTable.longAllowed("kamehameha", 1000, 999));
        // the turn: at most the angle, toward the goal; zero and bad vectors do no harm
        double[] t = CcGokuMoveTable.turnToward(new double[] {1, 0, 0}, new double[] {0, 0, 1}, Math.toRadians(7.5));
        assertEquals(Math.toRadians(7.5), Math.acos(t[0]), 0.01);
        assertTrue(t[2] > 0);
        double[] same = CcGokuMoveTable.turnToward(new double[] {0, 0, 1}, new double[] {0, 0, 1}, 0.1);
        assertEquals(1.0, same[2], 1e-9);
        double[] bad = CcGokuMoveTable.turnToward(new double[] {0, 0, 0}, new double[] {Double.NaN, 1, 1}, 0.1);
        assertEquals(1.0, Math.sqrt(bad[0] * bad[0] + bad[1] * bad[1] + bad[2] * bad[2]), 1e-9);
        // he reaches the goal in finitely many steps
        double[] d = {1, 0, 0};
        for (int i = 0; i < 40; i++) d = CcGokuMoveTable.turnToward(d, new double[] {0, 0, 1}, Math.toRadians(7.5));
        assertEquals(1.0, d[2], 1e-6);
        // a line of a punch
        assertTrue(CcGokuMoveTable.nearSegment(new double[] {5, 0, 1}, new double[] {0, 0, 0}, new double[] {9, 0, 0}, 1.5));
        assertFalse(CcGokuMoveTable.nearSegment(new double[] {5, 0, 3}, new double[] {0, 0, 0}, new double[] {9, 0, 0}, 1.5));
    }

    /** The 100 times (pack v2): at least 100 times the health, spiritual health and attack of the strongest bosses of the three mods, whatever the game's health limit is. */
    @Test void hundredTimes() {
        double[][] rivals = {{99999, 99999, 99}, {100000, 165000, 150}, {48000, 260000, 480}, {32000, 0, 420}, {24000, 0, 600}, {24000, 58000, 120}, {3000, 3200, 100}};
        for (double p = 0; p < 1e14; p = p * 3 + 1) for (double[] r : rivals) for (double cut : new double[] {10000, 30000, 100000, 1e9}) for (int bars : new int[] {1, 14}) {
            double h = CcGokuRules.targetHealth(base(p), CcGokuRules.RIVAL_HEALTH, 30000, 100), s2 = CcGokuRules.targetHealth(base(p), CcGokuRules.RIVAL_SPIRIT, 0, 100);
            ok(h >= 100 * r[0] && s2 >= 100 * r[1], "100 times the health of every boss");
            ok(CcGokuRules.targetAttack(base(p), 0, 1, 0, 100) >= 100 * r[2], "100 times the attack, already in Base");
            ok(cut * bars * CcGokuRules.toughness(h, cut, bars) >= h * 0.999999, "the game's health limit takes nothing away");
        }
        ok(CcGokuRules.toughness(Double.NaN, 0, 0) >= 1 && CcGokuRules.toughness(5, 1e9, 1) == 1, "toughness never makes him weaker");
        ok(CcGokuRules.targetHealth(1e8, 1e5, 0, 1) == 1e5 && CcGokuRules.targetHealth(1e8, 1e5, 2e7, 100) == 2.5e7, "the setting works; a stronger boss of this mod lifts him");
        // the pack's table: 1 million player -> 10.0 million health, 26.0 million spiritual health, 60,000 attack in Base, 360,000 in the last form
        assertEquals(1.0e7, CcGokuRules.targetHealth(base(1e6), CcGokuRules.RIVAL_HEALTH, 0, 100), 1e4);
        assertEquals(2.6e7, CcGokuRules.targetHealth(base(1e6), CcGokuRules.RIVAL_SPIRIT, 0, 100), 1e4);
        assertEquals(60000, CcGokuRules.targetAttack(base(1e6), 0, 1, 0, 100), 1.0);
        assertEquals(360000, CcGokuRules.targetAttack(base(1e6), 13, 1, 0, 100), 1.0);
        assertEquals(1.0e8, base(1e6), 1.0);                                   // EP stays 100 million (owner's final decision)
    }

    @Test void idsMapToForms() {
        for (int i = 0; i < CcGokuRules.FORMS.size(); i++) assertEquals(i, CcGokuRules.indexOfId(CcGokuRules.FORMS.get(i).id()));
        assertEquals(0, CcGokuRules.indexOfId("nope"));
        assertEquals(0, CcGokuRules.indexOfId(null));
    }

    @Test void loreList() {
        assertFalse(CcGokuRules.listed("", "anime_multiverse:lucius"));
        assertFalse(CcGokuRules.listed(null, "x"));
        assertTrue(CcGokuRules.listed("lucius, Dante", "anime_multiverse:lucius"));
        assertTrue(CcGokuRules.listed("anime_multiverse:dante", "dante"));
        assertFalse(CcGokuRules.listed("lucius", "luciusx"));
        assertFalse(CcGokuRules.listed("lucius", null));
    }
}
