import com.newuniverse.nusmp.skill.pact.PactRules;

/** A simple fight, second by second: what the powers alone do to one foe in 5 minutes. No sword damage is counted. */
public class PactFight {
   record Fight(double perSecond, double best, int used) { }

   static Fight fight(double ep, double mastery, boolean ult, double health, boolean boss, double hitsPerSecond) {
      double sum = 0, best = 0, mana = 100; int seals = 1, used = 0, spent = 0; double pending = 0;
      int[] wait = new int[8]; int collector = 0, conduct = 0, luck = 0; double word = ult ? 1.3 : 1.15;
      int T = 300; double sealHits = 0;
      for (int s = 0; s < T; s++) {
         for (int i = 0; i < wait.length; i++) wait[i]--;
         mana = Math.min(100, mana + (ult ? 1 : .2)); // percent of the maximum; Compound Interest gives Mephisto 1 a second
         if (ult) { sealHits += hitsPerSecond * .7; if (sealHits >= PactRules.HITS_PER_SEAL) { sealHits -= PactRules.HITS_PER_SEAL; seals = Math.min(10, seals + 1); } }
         double b = PactRules.bonus(word, conduct-- > 0, s % 2 == 0, luck-- > 0), d = 0;
         if (collector-- > 0 && s % 3 != 2) { double h = b * PactRules.hit(PactRules.RAW_COLLECTOR + PactRules.RAW_COLLECTOR_SEAL * seals, ep, mastery); d += h; best = Math.max(best, h); }
         // one power each second at most: {number, cost in percent, wait}
         int[][] order = ult ? new int[][]{{0, 5, 60}, {1, 6, 60}, {2, 4, 25}, {3, 4, 60}, {4, 1, 10}, {5, 2, 20}} : new int[][]{{4, 1, 10}, {5, 2, 20}, {6, 2, 30}};
         for (int[] o : order) {
            if (wait[o[0]] > 0 || (o[0] == 1 || o[0] == 2) && seals < (o[0] == 1 ? 10 : 6)) continue;
            double price = PactRules.cost(o[1], spent, ult, false); if (price > mana) continue;
            mana -= price; spent++; used++; wait[o[0]] = o[2]; double h = 0;
            switch (o[0]) {
               case 0 -> collector = 30;
               case 1 -> { pending += PactRules.defaultShare(seals, boss) * health; seals = 0; }
               case 2 -> { h = b * PactRules.hit(PactRules.RAW_LIQUIDATE * seals, ep, mastery); seals = 0; }
               case 3 -> conduct = 12;
               case 4 -> seals = Math.min(10, seals + 1);
               case 5 -> h = b * PactRules.hit(PactRules.RAW_COLLECTION, ep, mastery);
               default -> h = b * PactRules.hit(PactRules.RAW_HANDSHAKE_MAX, ep, mastery) * .5; // half of the foes fall for it
            }
            d += h; best = Math.max(best, h); break;
         }
         double part = Math.min(pending, boss ? health * .04 : health); pending -= part; d += part; best = Math.max(best, part); sum += d;
      }
      return new Fight(sum / T, best, used);
   }

   public static void main(String[] a) {
      System.out.println("stage | EP | mastery | foe's health | a second | best hit | powers used in 5 minutes");
      for (Object[] r : new Object[][]{{false, 1e5, 0.0, 2000.0}, {false, 1e5, 1.0, 2000.0}, {false, 1e6, 1.0, 5000.0}, {true, 1e6, 0.0, 5000.0}, {true, 1e7, 0.5, 20000.0}, {true, 1e7, 1.0, 20000.0}, {true, 4e7, 1.0, 50000.0}, {true, 1e8, 1.0, 200000.0}}) {
         Fight f = fight((double) r[1], (double) r[2], (boolean) r[0], (double) r[3], true, 3);
         System.out.printf(java.util.Locale.US, "%s | %,.0f | %.0f %% | boss %,.0f | %.0f | %.0f | %d%n", (boolean) r[0] ? "Mephisto" : "Silver Tongue", r[1], 100 * (double) r[2], r[3], f.perSecond, f.best, f.used);
      }
   }
}
