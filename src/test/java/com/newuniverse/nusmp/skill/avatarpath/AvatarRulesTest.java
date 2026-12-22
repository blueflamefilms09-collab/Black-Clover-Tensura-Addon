package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarRules;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Unlock;
import com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Deed;

/** The pack's plain main (Stops with an error if a rule is broken), run by the build as one JUnit test. */
public class AvatarRulesTest {
   @org.junit.jupiter.api.Test
   void rules() {
      main(new String[0]);
   }

   static int n;

   static void ok(boolean b, String w) {
      n++;
      if (!b) throw new AssertionError(w);
   }

   public static void main(String[] a) {
      // slots and the ladder
      java.util.EnumSet<Unlock> b = java.util.EnumSet.noneOf(Unlock.class);
      ok(AvatarRules.slots(b, 0, false, 0) == 1 && AvatarRules.next(b) == Unlock.CARRY, "one avatar at the start");
      int last = 1;
      for (Unlock u : Unlock.values()) {
         ok(AvatarRules.next(b) == u, "steps come in order");
         b.add(u);
         int now = AvatarRules.slots(b, 0, false, 0);
         ok(now == last + u.addsSlots && now >= last, "a step adds what it says, never takes");
         if (u == Unlock.PROJECTION) ok(now == last, "Projection adds no place");
         last = now;
      }
      ok(AvatarRules.next(b) == null && AvatarRules.slots(b, 1, false, 0) == 9, "the full Unique: 9 avatars");
      ok(AvatarRules.slots(b, 1, true, 0) == 12 && AvatarRules.slots(java.util.EnumSet.noneOf(Unlock.class), 0, true, 0) == 12, "the Ultimate: 12");
      for (int i = 0; i <= 100; i++) {
         double m = i / 100.0;
         ok(AvatarRules.slots(b, m, true, 0) >= AvatarRules.slots(b, m, false, 0), "the Ultimate never has fewer");
         if (i > 0) ok(AvatarRules.slots(b, m, false, 0) >= AvatarRules.slots(b, (i - 1) / 100.0, false, 0), "mastery never takes a place away");
      }
      ok(AvatarRules.slots(b, 1, true, 4) == 4 && AvatarRules.slots(b, Double.NaN, false, 0) == 7, "setting and silly numbers");
      ok(AvatarRules.awake(true) > AvatarRules.awake(false), "awake limit");
      // making
      ok(AvatarRules.makeCost(0, false) == 5_000 && AvatarRules.makeCost(1e6, false) == 100_000 && AvatarRules.makeCost(1e8, true) == 5e6 && AvatarRules.makeCost(Double.NaN, true) == 20_000, "cost");
      // stages
      ok(AvatarRules.stage(0) == 1 && AvatarRules.stage(3) == 4 && AvatarRules.stage(99) == 5 && AvatarRules.stage(-2) == 1, "stages follow the race's evolutions");
      for (Family f : Family.values()) {
         ok(f.baseRace.startsWith("tensura:"), "every family starts as a Tensura race");
         ok(AvatarRules.makeNeedsEp(f, true) <= AvatarRules.makeNeedsEp(f, false) && AvatarRules.mediumCount(f, true) <= AvatarRules.mediumCount(f, false), "every race is open to both; the Creator needs more");
         for (int s = 2; s <= 5; s++) ok(AvatarRules.signatureRaw(f, s) > AvatarRules.signatureRaw(f, s - 1) && AvatarRules.bodyShare(s) > AvatarRules.bodyShare(s - 1), "a higher stage is always stronger");
      }
      ok(AvatarRules.makeNeedsEp(Family.HUMAN, false) == 0 && AvatarRules.makeNeedsEp(Family.DAEMON, false) > AvatarRules.makeNeedsEp(Family.ELF, false), "rarer races cost more");
      for (int s = 2; s <= 5; s++) ok(AvatarRules.evolveFactor(s, s == 5, true) == 1.0 && AvatarRules.evolveFactor(s, s == 5, false) > 1.0, "evolving is harder for the Creator, never closed");
      ok(AvatarRules.avatarEpCap(1e6, false) == 5e5 && AvatarRules.avatarEpCap(1e6, true) == 1e6, "avatar EP cap");
      // karma: full the first time, less each repeat, never zero, capped an hour
      long got = 0;
      for (int k = 0; k < 10_000; k++) got += AvatarRules.karma(Deed.BOSS, 0, got, AvatarRules.KARMA_HOUR_CAP);
      ok(got == AvatarRules.KARMA_HOUR_CAP, "karma never passes the hour cap");
      ok(AvatarRules.deedPoints(Deed.KILL, 0) == 2_000 && AvatarRules.deedPoints(Deed.KILL, 1) == 1_000 && AvatarRules.deedPoints(Deed.KILL, 3) == 500, "a repeat gives less");
      for (Deed dd : Deed.values()) for (int r = 1; r < 5_000; r++) ok(AvatarRules.deedPoints(dd, r) <= AvatarRules.deedPoints(dd, r - 1) && AvatarRules.deedPoints(dd, r) >= 1, "always less or equal, never zero");
      ok(AvatarRules.karma(null, 0, 0, 1_000_000) == 0 && AvatarRules.karma(Deed.KILL, 0, 5_000_000, 1_000_000) == 0 && AvatarRules.deedPoints(Deed.KILL, -4) == 2_000, "no karma out of nothing");
      ok(AvatarRules.karma(Deed.DIMENSION, 0, 0, 1_000_000) == 25_000, "a first counts in full");
      // loss
      ok(AvatarRules.lossSeconds(false) == 604_800 && AvatarRules.lossSeconds(true) < AvatarRules.lossSeconds(false), "seven days, the Ultimate less");
      ok(AvatarRules.keptFromLost(1e9) == 0, "a lost avatar is gone for good");
      ok(AvatarRules.PENDING_DEATH_SECONDS > 0 && AvatarRules.DISMISS_WAIT_SECONDS < 10, "pending death and dismiss");
      // legion limit
      for (boolean ult : new boolean[]{false, true}) {
         double dealt = 0;
         for (int i = 0; i < 1000; i++) dealt += AvatarRules.legionFit(500, dealt, 100_000, true, false, ult);
         ok(Math.abs(dealt - AvatarRules.legionCapShare(true, false, ult) * 100_000) < 1e-6, "a legion never passes the boss limit in one second");
         dealt = 0;
         for (int i = 0; i < 1000; i++) dealt += AvatarRules.legionFit(50, dealt, 40, false, true, ult);
         ok(dealt <= 8 + 1e-9, "all avatars together take at most 20 % of a player a second");
      }
      ok(AvatarRules.legionFit(500, 0, 100, false, false, true) == 500, "no limit on common creatures");
      ok(AvatarRules.vsPlayer(10) == 5, "half against players");
      // prices
      for (AvatarRules.Price p : new AvatarRules.Price[]{AvatarRules.DEPLOY_U, AvatarRules.DEPLOY_X, AvatarRules.CONVERGE_U, AvatarRules.CONVERGE_X, AvatarRules.LEGION, AvatarRules.BARRAGE, AvatarRules.TWO_FACES, AvatarRules.BODY_SWAP, AvatarRules.POWER_LEND})
         ok(p.of(0) == p.floor() && p.of(1e9) == 1e9 * p.share() && p.waitSeconds() > 0, "every price has a floor and a wait");
      ok(AvatarRules.DEPLOY_X.waitSeconds() < AvatarRules.DEPLOY_U.waitSeconds() && AvatarRules.CONVERGE_X.waitSeconds() < AvatarRules.CONVERGE_U.waitSeconds(), "the Ultimate waits less");
      ok(AvatarRules.projectSeconds(0, false) == 600 && AvatarRules.projectSeconds(1, false) == 1_200 && AvatarRules.projectSeconds(0, true) > 600, "projection: 10 minutes, more with mastery");
      ok(AvatarRules.projectReuseSeconds(false) == 86_400 && AvatarRules.cloudSlots(false, true) == 0 && AvatarRules.cloudSlots(true, false) == 9, "projection once a day; cloud");
      ok(AvatarRules.projectAtOnce(true) == 2 && AvatarRules.projectAtOnce(false) == 1 && AvatarRules.LEND_SECONDS > 0, "double projection, lending");
      // getting it
      ok(!AvatarRules.canGetUnique(false, 1e9) && !AvatarRules.canGetUnique(true, 299_999) && AvatarRules.canGetUnique(true, 3e5), "getting the Unique");
      ok(!AvatarRules.canEvolve(true, true, 2e6, 2) && AvatarRules.canEvolve(true, true, 2e6, 3) && !AvatarRules.canEvolve(false, true, 1e9, 4) && !AvatarRules.canEvolve(true, false, 1e9, 4), "evolving");
      ok(AvatarRules.hit(10, 1e7, 1, 12) > AvatarRules.hit(10, 1e5, 1, 12) && AvatarRules.hit(10, 0, 0, 12) == 8.5, "the copy of the formula");
      System.out.println("AvatarRules: " + n + " checks passed");
   }
}
