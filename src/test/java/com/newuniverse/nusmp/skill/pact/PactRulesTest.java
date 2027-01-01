package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.skill.pact.PactRules.*;
import org.junit.jupiter.api.Test;

/** The owner's pack test (58,962 checks of PactRules), unchanged in its checks, run by JUnit. It throws an AssertionError when a rule is broken. */
class PactRulesTest {
   private static int n;
   static void ok(boolean b, String w) { n++; if (!b) throw new AssertionError(w); }

   @Test void everyRuleHolds() {
      for (Rank r : Rank.values()) {
         ok(PactRules.skillWorth(r, How.GIVE, 0) > PactRules.skillWorth(r, How.COPY, 0) && PactRules.skillWorth(r, How.COPY, 0) > PactRules.skillWorth(r, How.LEND, 0), "giving costs most, lending least");
         ok(PactRules.skillWorth(r, How.GIVE, 1) == 2 * PactRules.skillWorth(r, How.GIVE, 0), "mastered is worth double");
         if (r.ordinal() > 0) ok(PactRules.skillWorth(r, How.LEND, 0) > PactRules.skillWorth(Rank.values()[r.ordinal() - 1], How.LEND, 1), "a higher rank is always worth more");
      }
      double two = 2 * PactRules.skillWorth(Rank.UNIQUE, How.GIVE, 0), five = PactRules.attributeWorth(5, 1e6);
      ok(PactRules.needsSecondYes(two, five), "the example of the wiki, two Unique skills for 5 % health, gives a red warning");
      ok(!PactRules.needsSecondYes(100, 100) && !PactRules.needsSecondYes(100, 40) && PactRules.needsSecondYes(1, 0), "a fair deal has no warning, a gift has one");
      ok(PactRules.balance(0, 0) == 0 && PactRules.balance(Double.NaN, 5) == 1 && PactRules.balance(5, Double.NEGATIVE_INFINITY) == -1, "silly numbers");
      for (double x = 0; x < 1e9; x = x * 4 + 1) for (double y = 0; y < 1e9; y = y * 4 + 1) ok(Math.abs(PactRules.balance(x, y) + PactRules.balance(y, x)) < 1e-12 && Math.abs(PactRules.balance(x, y)) <= 1, "both sides see the same scale");
      ok(PactRules.timeShare(0) == 1 && PactRules.timeShare(500) == 1 && PactRules.timeShare(1) < PactRules.timeShare(50), "time");
      double sum = 0; for (int i = 0; i < 50; i++) sum += PactRules.allowedShare(sum, 0.1, 0.5);
      ok(Math.abs(sum - 0.5) < 1e-9 && PactRules.allowedShare(0, 5, 7) == 0.9, "50 deals together never take more than the limit, and never all");
      Outcome t = PactRules.end(End.BROKEN_BY_TARGET), m = PactRules.end(End.BROKEN_BY_MAKER);
      ok(t.makerKeeps() && !t.targetKeeps() && !t.makerStillOwes(), "target breaks it: the maker keeps all");
      ok(m.targetKeeps() && m.makerStillOwes(), "the maker can not get out");
      ok(!PactRules.broken(0, 999999, 10) && !PactRules.broken(1, 10, 10) && PactRules.broken(1, 11, 10) && PactRules.broken(2, 0, 10), "one warning first");
      for (Game g : new Game[]{PactRules.COIN, PactRules.DICE, PactRules.HIGH}) {
         double back = 0; for (int i = 0; i < g.outcomes(); i++) back += PactRules.pay(g, i, 1);
         ok(back < g.outcomes() && g.houseShare() > 0 && g.houseShare() < 0.05, "the house wins a little, never more than 5 %: " + g.id());
         ok(Math.abs(1 - back / g.outcomes() - g.houseShare()) < 1e-9, "the odds on the screen are the true ones");
         ok(PactRules.pay(g, -1, 5) == 0 && PactRules.pay(g, 0, -5) == 0 && PactRules.pay(g, 0, Double.NaN) == 0, "no money out of nothing");
         System.out.printf("%s: chance %.1f %%, pays %.2f, house %.1f %%%n", g.id(), 100.0 * g.winning() / g.outcomes(), g.payout(), 100 * g.houseShare());
      }
      int over = 0; for (int i = 1; i < 7; i++) for (int j = 1; j < 7; j++) if (i + j > 7) over++; ok(over == PactRules.HIGH.winning(), "over seven with two dice");
      double paid = 0; for (int i = -2; i < 20; i++) paid += PactRules.instalment(57, 10, i); ok(Math.abs(paid - 57) < 1e-9, "the whole blow is paid");
      ok(PactRules.loanBack(1000, 1000) == 360 && PactRules.loanBack(100, 1000) == 120 && PactRules.loanBack(Double.NaN, 5) == 0, "loan");
      ok(PactRules.word(0, 0, true) == 1 && PactRules.word(999, 0, false) == 1.25 && PactRules.word(999, 0, true) == 1.5 && PactRules.word(0, 99, true) == 1 && PactRules.word(10, 1, false) < PactRules.word(10, 0, false), "your word");
      for (int i = 0; i <= 100; i++) for (int j = 0; j <= 100; j++) for (int k = 0; k < 2; k++) {
         double[] e = PactRules.exchange(i / 100.0, j / 100.0, k == 1); double m0 = Math.max(.01, i / 100.0), t0 = Math.max(.01, j / 100.0);
         ok(e[0] >= m0 - 1e-9 && e[1] <= t0 + 1e-9 && e[1] >= .01 - 1e-9 && e[0] <= 1 + 1e-9, "never kills, never hurts yourself"); if (k == 1) ok(t0 - e[1] <= .1 + 1e-9, "bosses lose 10 % at most");
      }
      ok(Math.abs(PactRules.defaultShare(99, false) - .4) < 1e-9 && Math.abs(PactRules.defaultShare(10, true) - .1) < 1e-9 && PactRules.defaultShare(-3, false) == 0, "Default never kills from full health");
      ok(PactRules.holdTicks(120, 1e6, 1e6, false) == 120 && PactRules.holdTicks(120, 1e6, 1e6, true) == 40 && PactRules.holdTicks(120, 1e9, 1, false) == 120 && PactRules.holdTicks(120, 1, 1e12, false) == 24 && PactRules.holdTicks(120, 1e6, 4e6, false) == 60, "holding");
      ok(Math.abs(PactRules.hit(20, 1e7, 1) - 253) < 1e-9 && PactRules.hit(20, 1e12, 1) == 276 && PactRules.hit(10, 10, 0) == 8.5 && PactRules.hit(Double.NaN, 1e7, 1) == 0, "same as the formula of the mod");
      for (int m1 = -2; m1 < 40; m1++) for (int b = -2; b < 40; b++) { double q = PactRules.finaleShare(m1, b, true, false); ok(PactRules.finaleShare(m1, b, false, false) <= .75 + 1e-9 && PactRules.finaleShare(m1, b, false, true) <= .4 && q <= .12 + 1e-9 && q / PactRules.bossParts(q) <= .04 + 1e-9, "the last note"); }
      for (int m1 = 0; m1 < 12; m1++) { double q = PactRules.defaultShare(m1, true); ok(q / PactRules.bossParts(q) <= .04 + 1e-9, "Default on a boss"); } ok(PactRules.bossParts(.1) == 3 && PactRules.bossParts(0) == 1, "Exchange on a boss: three parts");
      ok(PactRules.bonus(1.5, true, true, true) == 2.5 && PactRules.bonus(1, false, false, false) == 1 && PactRules.taken(1.5, true) >= .3 && PactRules.taken(99, true) == .3 && PactRules.taken(1, false) == 1, "bonuses have an end");
      ok(PactRules.foreclosure(10, .25, 10, 6, true, false, false) && !PactRules.foreclosure(10, .25, 10, 6, true, true, false) && !PactRules.foreclosure(10, .25, 10, 6, true, false, true) && !PactRules.foreclosure(9, .25, 10, 6, true, false, false) && !PactRules.foreclosure(10, .26, 10, 6, true, false, false) && !PactRules.foreclosure(10, .2, 10, 6.1, true, false, false) && !PactRules.foreclosure(10, .2, 10, 5, false, false, false), "foreclosure");
      ok(PactRules.pierce(0, true) == .2 && PactRules.pierce(1, true) == 1 && PactRules.pierce(.5, true) > .59 && PactRules.pierce(.99, false) == 0 && PactRules.pierce(1, false) == .2, "pierce");
      for (double d = 0; d < 300; d += 7) for (double w = 0; w < 300; w += 11) { double[] r = PactRules.ironclad(d, w); ok(r[0] >= 0 && r[1] >= 0 && Math.abs(d - r[0] - (w - r[1])) < 1e-9 && (r[0] == 0 || r[1] == 0), "wall"); }
      ok(PactRules.healthClause(true, true) == 0.06 && PactRules.healthClause(false, false) == 0.02 && PactRules.collateral(999) == 1.25 && PactRules.collateral(-5) == 1, "health and collateral");
      int free = 0; for (int i = 0; i < 100; i++) { if (PactRules.cost(5, i, true, false) == 0) free++; ok(PactRules.cost(5, i, false, false) == 5 && PactRules.cost(30, i, true, false) == 30 && PactRules.cost(30, i, true, true) == 15 && PactRules.cost(-3, i, true, false) == 0, "great ones are never free"); } ok(free == 20, "each fifth");
      ok(PactRules.surrenders(.1, 5, 5, false, false, false) && !PactRules.surrenders(.1, 5, 5, false, true, false) && PactRules.surrenders(.1, 5, 5, false, true, true) && !PactRules.surrenders(.1, 5, 6, false, false, false) && !PactRules.surrenders(.05, 9, 5, true, false, true) && !PactRules.surrenders(0, 9, 5, false, false, true) && !PactRules.surrenders(Double.NaN, 9, 5, false, false, true), "surrender");
      PactRules.Attempt good = new PactRules.Attempt(PactRules.Book.OPEN, true, false, true, true, 5, true, true, 3, 50, false, false); ok(PactRules.whyNot(good).isEmpty(), "a good book can be signed");
      for (PactRules.Book k : PactRules.Book.values()) for (int bits = 0; bits < 512; bits++) for (double dist : new double[]{0, 100, 100.1, Double.NaN}) for (int deals : new int[]{0, 49, 50}) {
         boolean hand = (bits & 1) == 0, maker = (bits & 2) != 0, right = (bits & 4) == 0, online = (bits & 8) == 0, own = (bits & 16) == 0, room = (bits & 32) == 0, red = (bits & 64) != 0, twice = (bits & 128) != 0;
         boolean yes = PactRules.whyNot(new PactRules.Attempt(k, hand, maker, right, online, dist, own, room, deals, 50, red, twice)).isEmpty();
         ok(yes == (k == PactRules.Book.OPEN && hand && !maker && right && online && dist <= 100 && own && room && deals < 50 && (!red || twice)), "signing works only if everything is right");
      }
      ok(PactRules.dealPower(0, 0) == 25 && PactRules.dealPower(7, 0) == 74 && PactRules.dealPower(10, 0) == 95 && PactRules.dealPower(35, 0) == 270 && PactRules.dealPower(9999, 0) == 1000 && PactRules.dealPower(-5, -5) == 25 && PactRules.dealPower(0, 999) == 0 && PactRules.dealPower(0, Double.NaN) == 25, "power from deals");
      for (int d = 0; d < 300; d++) ok(PactRules.dealPower(d + 1, 0) > PactRules.dealPower(d, 0) - 1e-9 && PactRules.dealPower(d, 10) <= PactRules.dealPower(d, 0), "more deals never make weaker");
      double left = 5000, got = 0; for (int i = 0; i < 100; i++) { double q = PactRules.debtPay(1000, left); ok(q >= 0 && q <= 250 && q <= left, "a quarter at most"); left -= q; got += q; }
      ok(left == 0 && got == 5000 && PactRules.debtPay(Double.NaN, 5) == 0 && PactRules.debtPay(5, -1) == 0, "a debt is paid once, not more");
      ok(PactRules.countedDeals(new int[]{100, 1, -4, 2}) == 6 && PactRules.countedDeals(new int[0]) == 0 && PactRules.openTricks(4) == 4 && PactRules.openTricks(99) == 10 && PactRules.openTricks(-1) == 0, "hundred deals with one friend count as three");
      ok(PactRules.elementBoost(0) == 2.5 && PactRules.elementBoost(100) == 20 && PactRules.elementBoost(200) == 37.5 && PactRules.partnerShare(1000, false) == 40 && PactRules.partnerShare(1000, true) == 0 && PactRules.partnerShare(Double.POSITIVE_INFINITY, false) == 0, "element and partners");
      System.out.println(n + " checks passed");
   }
}
