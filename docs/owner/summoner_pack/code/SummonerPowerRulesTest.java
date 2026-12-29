import com.newuniverse.nusmp.skill.rules.*;

/** Plain main: exits with an error if a rule is broken, then prints the tables used in 3_POWER_NUMBERS.md. */
public class SummonerPowerRulesTest {
   static int checks;
   static void ok(boolean b, String what) { checks++; if (!b) throw new AssertionError(what); }

   static double scale(Tier t, double ep) { return UltimateClass.epScale(ep, t.ultimate() ? UltimateClass.GOD.epCap : 12.0); }
   /** Same steps as BalanceLaw.damage with epNeedsMastery on, without the server's own factors. */
   static double hit(int rank, int cmd, Tier t, double mastery, double ep) {
      double m = SummonerPowerRules.fightMastery(t, mastery);
      return SummonerPowerRules.rawHit(t, rank, cmd, 1, 1) * (1 + (scale(t, ep) - 1) * m) * (0.85 + 0.3 * m);
   }

   public static void main(String[] a) {
      Tier[] t = Tier.values();
      for (int r = 0; r <= 8; r++)
         for (int c = 0; c <= 3; c++) {
            double h = SummonerPowerRules.rawHit(Tier.ULTIMATE, r, c, 1, 1);
            if (r > 0) ok(h > SummonerPowerRules.rawHit(Tier.ULTIMATE, r - 1, c, 1, 1), "rank up hits harder");
            if (c > 0) ok(h > SummonerPowerRules.rawHit(Tier.ULTIMATE, r, c - 1, 1, 1), "command up hits harder");
            for (double s = 1; s <= 10; s += 3) {
               double w = SummonerPowerRules.wantedHealth(r, c, s, 0);
               ok(SummonerPowerRules.attributeHealth(w) <= 1024, "hp limit");
               double red = SummonerPowerRules.reduction(w);
               ok(red >= 0 && red <= 0.8, "reduction range");
               ok(red == 0.8 || Math.abs(SummonerPowerRules.attributeHealth(w) / (1 - red) - w) < 1e-6, "no hp lost");
            }
         }
      ok(SummonerPowerRules.topRank(Tier.BASE, 0) == 0 && SummonerPowerRules.topRank(Tier.MASTERED, 1) == 6, "unique H to B");
      ok(SummonerPowerRules.topRank(Tier.ULTIMATE, 0) == 7 && SummonerPowerRules.topRank(Tier.ULTIMATE_MASTERED, 1) == 8, "ultimate A, S");
      ok(SummonerPowerRules.slots(Tier.BASE, 0) == 10 && SummonerPowerRules.slots(Tier.ULTIMATE_MASTERED, 1) == 90, "slots");
      ok(SummonerPowerRules.blessing(1e9, 1.5) <= 1.5 && SummonerPowerRules.blessing(0, 1.5) == 0, "blessing cap");
      ok(SummonerPowerRules.finalHit(1, 50, 1) == 50, "never weaker than today");
      ok(Double.isFinite(SummonerPowerRules.rawHit(Tier.BASE, 99, 9, 1, Double.NaN)), "bad input");
      ok(SummonerPowerRules.grownRank(0, Tier.ULTIMATE, true) == 0 && SummonerPowerRules.grownRank(0, Tier.ULTIMATE_MASTERED, true) == 8, "growth");
      for (double ep = 1e3; ep <= 1e9; ep *= 3) {
         double uni = hit(6, 0, Tier.MASTERED, 1, ep), last = uni;
         for (double m = 0; m <= 0.99; m += 0.11) { double h = hit(7, 0, Tier.ULTIMATE, m, ep); ok(h > last, "evolving and mastering never makes hits weaker, EP " + ep); last = h; }
         ok(hit(8, 0, Tier.ULTIMATE_MASTERED, 1, ep) > last, "mastered ultimate is the strongest");
      }
      ok(SummonerPowerRules.godStep(Tier.MASTERED, 1) == -1 && SummonerPowerRules.godStep(Tier.ULTIMATE, 0.5) == 2 && SummonerPowerRules.godStep(Tier.ULTIMATE_MASTERED, 0) == 4, "god steps");
      ok(SummonerPowerRules.pierce(-1) == 0 && Math.abs(SummonerPowerRules.pierce(9) - 1.0) < 1e-9, "pierce range");
      ok(SummonerPowerRules.rawHit(Tier.MASTERED, 6, 0, 1, 1) == 15 && SummonerPowerRules.swarmShare(Tier.MASTERED, 9) == 0.35, "the Unique did not change");
      ok(hit(7, 0, Tier.ULTIMATE, 0, 1e7) >= 250, "a new Ultimate hits like Azathoth, at the EP where TR Nightmare opens its God grade");
      ok(SummonerPowerRules.verdict(4, 1e6, 5e5, 1, false, false) && !SummonerPowerRules.verdict(3, 1e6, 5e5, 0.6, false, false) && SummonerPowerRules.verdict(2, 1e6, 5e5, 0.2, false, false), "verdict steps");
      ok(SummonerPowerRules.verdict(4, 1e6, 5e5, 0.2, false, false), "verdict works");
      ok(!SummonerPowerRules.verdict(4, 1e6, 1, 0.01, true, false) && !SummonerPowerRules.verdict(4, 1e6, 1, 0.01, false, true) && !SummonerPowerRules.verdict(1, 1e6, 1, 0.01, false, false) && !SummonerPowerRules.verdict(4, 1e6, 7e5, 0.01, false, false), "verdict never on bosses, players, early or strong foes");
      ok(SummonerPowerRules.shred(4, 1e6, 9e5, false, false) == 0 && SummonerPowerRules.shred(4, 1e6, 1e5, true, false) < 0.01, "shred gate");
      ok(SummonerPowerRules.spiritGain(1e7, 10, false) <= 2 && SummonerPowerRules.spiritGain(1e6, 1e6, true) == 500 && SummonerPowerRules.spiritGain(0, 0, false) >= 0, "bar gain");
      System.out.println(checks + " checks passed");

      System.out.println("today: creature numbers (rank step 3, normal)");
      for (Tier x : t) for (SummonRules.Card c : SummonRules.Card.values()) {
         SummonSpecies s = SummonSpecies.forCard(c, SummonerRules.maxRank(x)); double f = SummonerRules.rankFactor(SummonerRules.maxRank(x));
         System.out.printf("%s %s %s hp %.0f hit %.0f%n", x, c, s.id, SummonRules.health(c, x) * f * s.hpMul * SummonSpecies.power(x), SummonRules.damage(c, x) * f * s.dmgMul * SummonSpecies.power(x));
      }
      System.out.println("LADDER | stage | EP | normal | General | King | hp King/reduction | 16 followers, one round");
      Object[][] stage = {{"Unique 0 %", Tier.BASE, 0.0, 0}, {"Unique 50 %", Tier.BASE, 0.5, 3}, {"Unique mastered", Tier.MASTERED, 1.0, 6}, {"Ultimate 0 %", Tier.ULTIMATE, 0.0, 7}, {"Ultimate 50 %", Tier.ULTIMATE, 0.5, 7}, {"Ultimate mastered", Tier.ULTIMATE_MASTERED, 1.0, 8}};
      for (Object[] g : stage) for (double ep : new double[]{1e5, 1e6, 1e7, 4e7}) {
         Tier x = (Tier)g[1]; double m = (Double)g[2]; int r = (Integer)g[3]; double army = 0;
         for (int i = 0; i < 16; i++) army += SummonerPowerRules.swarmShare(x, i) * hit(r, x.ultimate() ? (i == 0 ? 3 : i < 4 ? 2 : 1) : 0, x, m, ep);
         double w = SummonerPowerRules.wantedHealth(r, x.ultimate() ? 3 : 0, 1 + (scale(x, ep) - 1) * SummonerPowerRules.fightMastery(x, m), 0);
         System.out.printf("| %s (%s) | %,.0f | %.0f | %s | %s | %.0f + %.0f%% | %.0f |%n", g[0], SummonerRules.rankLetter(r), ep, hit(r, 0, x, m, ep), x.ultimate() ? Math.round(hit(r, 2, x, m, ep)) : "-", x.ultimate() ? Math.round(hit(r, 3, x, m, ep)) : "-", SummonerPowerRules.attributeHealth(w), 100 * SummonerPowerRules.reduction(w), army);
      }
      for (int n : new int[]{10, 30, 60, 90}) System.out.printf("%d rank A cards: %.0f%% of the blessing cap%n", n, 100 * SummonerPowerRules.blessing(n * SummonerPowerRules.cardPoints(7, false), 1));
   }
}
