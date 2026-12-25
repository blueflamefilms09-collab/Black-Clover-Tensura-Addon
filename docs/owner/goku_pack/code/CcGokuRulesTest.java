import com.newuniverse.nusmp.arc.goku.*;
import com.newuniverse.nusmp.skill.rules.UltimateClass;

/** Plain main, needs the mod's jar (6.68.0 or newer) on the classpath. Stops with an error if a rule is broken, then prints the tables of the guide. */
public class CcGokuRulesTest {
   static int n;
   static void ok(boolean b, String w) { n++; if (!b) throw new AssertionError(w); }
   static double base(double p) { return CcGokuRules.baseEp(p, 1e8, 2); }
   static double health(double c) { return 1 + 0.6 * (c - 1); }
   static double damage(double c) { return 1 + 0.3 * (c - 1); }

   public static void main(String[] a) {
      ok(base(0) == 1e8 && base(Double.NaN) == 1e8 && base(-5) == 1e8 && base(4e7) == 1e8, "100 million by default");
      ok(base(5e7) == 1e8 && base(6e7) == 1.2e8 && base(1e12) == 2e12, "twice the player");
      ok(base(1e300) == CcGokuRules.CEILING && base(Double.POSITIVE_INFINITY) == 1e8, "silly numbers");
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
      double[][] rivals = {{99999, 99999, 99}, {100000, 165000, 150}, {48000, 260000, 480}, {32000, 0, 420}, {24000, 0, 600}, {24000, 58000, 120}, {3000, 3200, 100}};
      for (double p = 0; p < 1e14; p = p * 3 + 1) for (double[] r : rivals) for (double cut : new double[]{10000, 30000, 100000, 1e9}) for (int bars : new int[]{1, 14}) {
         double h = CcGokuRules.targetHealth(base(p), CcGokuRules.RIVAL_HEALTH, 30000, 100), s = CcGokuRules.targetHealth(base(p), CcGokuRules.RIVAL_SPIRIT, 0, 100);
         ok(h >= 100 * r[0] && s >= 100 * r[1], "100 times the health of every boss");
         ok(CcGokuRules.targetAttack(base(p), 0, 1, 0, 100) >= 100 * r[2], "100 times the attack, already in Base");
         ok(cut * bars * CcGokuRules.toughness(h, cut, bars) >= h * 0.999999, "the game's health limit takes nothing away");
      }
      ok(CcGokuRules.toughness(Double.NaN, 0, 0) >= 1 && CcGokuRules.toughness(5, 1e9, 1) == 1, "toughness never makes him weaker");
      ok(CcGokuRules.targetHealth(1e8, 1e5, 0, 1) == 1e5 && CcGokuRules.targetHealth(1e8, 1e5, 2e7, 100) == 2.5e7, "the setting works; a stronger boss of this mod lifts him");
      for (double p = 1e6; p < 1e13; p *= 10) ok(CcGokuRules.targetHealth(base(p * 10), 1e5, 0, 100) >= CcGokuRules.targetHealth(base(p), 1e5, 0, 100), "grows with the player");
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
      System.out.println(n + " checks passed");
      for (int i = 0; i < CcGokuRules.FORMS.size(); i++) { CcGokuRules.Form f = CcGokuRules.FORMS.get(i); System.out.printf("| %d | `%s` | %.1f | %,.0f | %,.0f | %.2f |%n", i, f.id(), f.ep(), CcGokuRules.formEp(base(0), i) / 1e6, CcGokuRules.formEp(base(1e9), i) / 1e6, f.damage()); }
      for (double p : new double[]{1e6, 1e8, 1e9, 1e10}) System.out.printf("strength | %,.0f | %,.1f | %,.1f | %,.0f | %,.0f |%n", p / 1e6, CcGokuRules.targetHealth(base(p), 1e5, 0, 100) / 1e6, CcGokuRules.targetHealth(base(p), 260000, 0, 100) / 1e6, CcGokuRules.targetAttack(base(p), 0, 1, 0, 100), CcGokuRules.targetAttack(base(p), 13, 1, 0, 100));
      double t = GokuBossMath.epCurve(1e8, 8);
      for (double p : new double[]{1e6, 5e7, 1e8, 1e9, 1e10, 1e11, 1e12}) { double c = CcGokuRules.curve(base(p)); System.out.printf("| %,.0f | %,.0f | %,.0f | %.1f | %.1f | %.2f | %.2f |%n", p / 1e6, base(p) / 1e6, base(p) * 10 / 1e6, health(t), health(c), damage(t), damage(c)); }
   }
}
