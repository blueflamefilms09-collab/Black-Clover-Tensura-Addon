import com.newuniverse.nusmp.skill.avatarpath.AvatarRules;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family;

/**
 * A simple fight, second by second, against one boss for 5 minutes: what the avatars alone do. The maker's own sword is not counted.
 * Each awake avatar strikes once a second (AvatarRules.meleeRaw) and uses its signature power every 8 seconds. The Ultimate adds
 * Barrage every 40 s (every awake avatar fires once more). The legion limit cuts each second. Damage by the copy of the mod's formula.
 */
public class AvatarFight {
   record Fight(double perSecond, double best) { }

   static Fight fight(double ownerEp, double mastery, boolean ult, double bossHealth) {
      Family[] team = ult ? new Family[]{Family.DAEMON, Family.LIZARDMAN, Family.WIGHT, Family.OGRE, Family.ELF, Family.VAMPIRE} : new Family[]{Family.OGRE, Family.WIGHT, Family.VAMPIRE};
      double avatarEp = AvatarRules.avatarEpCap(ownerEp, ult) * 0.8; // grown, not quite at the cap
      int stage = AvatarRules.stage(avatarEp >= 50e6 ? 4 : avatarEp >= 10e6 ? 3 : avatarEp >= 1e6 ? 2 : avatarEp >= 1e5 ? 1 : 0), // shortcut: grown avatars have evolved about this often
           awake = Math.min(team.length, AvatarRules.awake(ult));
      double cap = 12, sum = 0, best = 0; int T = 300;
      for (int s = 0; s < T; s++) {
         double second = 0;
         for (int i = 0; i < awake; i++) {
            double h = AvatarRules.hit(AvatarRules.raw(AvatarRules.meleeRaw(stage), ult), avatarEp, mastery, cap);
            if ((s + i) % AvatarRules.SIGNATURE_EVERY == 0) h += AvatarRules.hit(AvatarRules.raw(AvatarRules.signatureRaw(team[i], stage), ult), avatarEp, mastery, cap);
            if (ult && s % AvatarRules.BARRAGE.waitSeconds() == 0) h += AvatarRules.hit(AvatarRules.raw(AvatarRules.signatureRaw(team[i], stage), ult), avatarEp, mastery, cap);
            h = AvatarRules.legionFit(h, second, bossHealth, true, false, ult);
            second += h; best = Math.max(best, h);
         }
         sum += second;
      }
      return new Fight(sum / T, best);
   }

   public static void main(String[] a) {
      System.out.println("stage | maker EP | mastery | boss health | avatars awake | a second | best hit");
      for (Object[] r : new Object[][]{{false, 3e5, 0.0, 2000.0}, {false, 1e6, 1.0, 5000.0}, {true, 2e6, 0.0, 5000.0}, {true, 1e7, 0.5, 20000.0}, {true, 1e7, 1.0, 20000.0}, {true, 4e7, 1.0, 50000.0}, {true, 1e8, 1.0, 200000.0}}) {
         boolean u = (boolean) r[0];
         Fight f = fight((double) r[1], (double) r[2], u, (double) r[3]);
         System.out.printf(java.util.Locale.US, "%s | %,.0f | %.0f %% | %,.0f | %d | %.0f | %.0f%n", u ? "God" : "Creator", r[1], 100 * (double) r[2], r[3], AvatarRules.awake(u), f.perSecond, f.best);
      }
   }
}
