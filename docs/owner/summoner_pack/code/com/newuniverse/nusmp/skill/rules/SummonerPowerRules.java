package com.newuniverse.nusmp.skill.rules;

/** Numbers for the reworked Summoner. Pure maths, no Minecraft classes. */
public final class SummonerPowerRules {
   /** Raw hit by rank H..S. Goes through BalanceLaw.damage(owner, target, raw, fightMastery, GOD for the Ultimate / null for the Unique). */
   private static final double[] RAW = {2.0, 3.0, 4.5, 6.5, 9.0, 12.0, 15.0, 22.0, 32.0};
   private static final double[] HP = {40, 60, 90, 140, 200, 300, 450, 650, 900};
   public static final double HP_ATTRIBUTE_CAP = 1024.0;
   public static final double MAX_REDUCTION = 0.8;
   public static final int FULL_ATTACKERS = 6;
   public static final double SWARM_SHARE = 0.35;
   /** Ultimate only: each hit reaches TR Nightmare's God grade (250), the whole army together stays where it was. */
   public static final double GOD_HIT = 1.25;
   public static final double GOD_SWARM_SHARE = 0.12;

   private SummonerPowerRules() {
   }

   private static int rank(int r) {
      return Math.max(0, Math.min(8, r));
   }

   /** 0 = H ... 8 = S. The Unique stops at B, the Ultimate at A, the mastered Ultimate reaches S. */
   public static int topRank(Tier tier, double masteryFrac) {
      return switch (tier) {
         case BASE, MASTERED -> Math.min(6, SummonerRules.summoningLevel(masteryFrac) - 1);
         case ULTIMATE -> 7;
         case ULTIMATE_MASTERED -> 8;
      };
   }

   /** Growth: a low-rank card fights with a higher rank's numbers. Only the mastered Ultimate has it. */
   public static int grownRank(int cardRank, Tier tier, boolean growthOn) {
      return growthOn && tier == Tier.ULTIMATE_MASTERED ? 8 : rank(cardRank);
   }

   /** Soldier, General, King as in the story: x1.5, x2, x3. */
   public static double command(int cmd) {
      return cmd == 1 ? 1.5 : cmd == 2 ? 2.0 : cmd == 3 ? 3.0 : 1.0;
   }

   /** The n-th follower (0 = first) hitting the same target. */
   public static double swarmShare(Tier tier, int n) {
      return n < FULL_ATTACKERS ? 1.0 : tier.ultimate() ? GOD_SWARM_SHARE : SWARM_SHARE;
   }

   public static double rawHit(Tier tier, int rank, int cmd, double abilityMult, double armyPower) {
      double p = Double.isFinite(armyPower) ? Math.max(0.0, Math.min(5.0, armyPower)) : 1.0;
      return (tier.ultimate() ? GOD_HIT : 1.0) * RAW[rank(rank)] * command(cmd) * Math.max(0.0, abilityMult) * p;
   }

   /** Never weaker than the creature is today. */
   public static double finalHit(double scaledByBalanceLaw, double todaysHit, double swarmShare) {
      return Math.max(scaledByBalanceLaw, todaysHit) * swarmShare;
   }

   /** ownerScale = UltimateClass.epScale(...), 1 to 12 for GOD. */
   public static double wantedHealth(int rank, int cmd, double ownerScale, double todaysHealth) {
      double s = 1.0 + (Math.max(1.0, ownerScale) - 1.0) * 0.35;
      return Math.max(todaysHealth, HP[rank(rank)] * command(cmd) * s);
   }

   public static double attributeHealth(double wanted) {
      return Math.min(HP_ATTRIBUTE_CAP, wanted);
   }

   /** HP above the 1024 limit becomes damage reduction, so it is not lost. */
   public static double reduction(double wanted) {
      return wanted <= HP_ATTRIBUTE_CAP ? 0.0 : Math.min(MAX_REDUCTION, 1.0 - HP_ATTRIBUTE_CAP / wanted);
   }

   /** Card slots in the grimoire: 10 at the start, 90 at the end. */
   public static int slots(Tier tier, double masteryFrac) {
      return 10 + 10 * topRank(tier, masteryFrac);
   }

   /** Points of one card: H 1 ... S 9. Growth doubles them. */
   public static int cardPoints(int rank, boolean growth) {
      return (rank(rank) + 1) * (growth ? 2 : 1);
   }

   /** Player bonus from the cards he holds; it gets close to cap and never passes it. */
   public static double blessing(double points, double cap) {
      return cap * (1.0 - Math.exp(-Math.max(0.0, points) / 150.0));
   }

   /** Goes into BalanceLaw.damage as masteryFrac. Without the 0.75 floor a fresh Ultimate (mastery 0) would hit far weaker than the mastered Unique it came from. */
   public static double fightMastery(Tier tier, double masteryFrac) {
      double m = Double.isFinite(masteryFrac) ? Math.max(0.0, Math.min(1.0, masteryFrac)) : 0.0;
      return switch (tier) {
         case BASE -> m;
         case MASTERED, ULTIMATE_MASTERED -> 1.0;
         case ULTIMATE -> 0.75 + 0.25 * m;
      };
   }

   /** God grade, step 0..4 (0, 25, 50, 75, 100 % mastery of the Ultimate). The Unique never has a step. */
   public static int godStep(Tier tier, double masteryFrac) {
      return !tier.ultimate() ? -1 : tier == Tier.ULTIMATE_MASTERED ? 4 : UltimateClass.milestone(masteryFrac);
   }

   /** Share of the target's resistance and armour that a follower ignores: 20, 40, 60, 80, 100 %. Azathoth ignores all of it. */
   public static double pierce(int godStep) {
      return godStep < 0 ? 0.0 : 0.2 * (Math.min(4, godStep) + 1);
   }

   /** Below this share of health a weaker foe is ended: 0, 0, 25, 50, 100 %. The last step is Azathoth's rule: under 60 % of your EP, one hit is enough. */
   public static double verdictHealth(int godStep) {
      return godStep < 2 ? 0.0 : godStep == 2 ? 0.25 : godStep == 3 ? 0.5 : 1.0;
   }

   /** Divine Verdict: ends a weak, already beaten foe. Never a player, never a boss. */
   public static boolean verdict(int godStep, double ownerEp, double targetEp, double healthShare, boolean boss, boolean player) {
      return godStep >= 2 && !boss && !player && ownerEp > 0 && targetEp < ownerEp * UltimateClass.GOD.killBelow && healthShare <= verdictHealth(godStep);
   }

   /** Extra damage as a share of max health, at most once a second per target for the whole army. Bosses and players take a tenth. */
   public static double shred(int godStep, double ownerEp, double targetEp, boolean boss, boolean player) {
      return godStep < 1 || !(targetEp < ownerEp * UltimateClass.GOD.shredBelow) ? 0.0 : (boss || player ? 0.003 : 0.03);
   }

   /** Spirit Power, the bar of the God arts: 1,000 to 5,000. */
   public static int spiritMax(int godStep) {
      return godStep < 0 ? 0 : 1000 * (Math.min(4, godStep) + 1);
   }

   /** Bar gain for a kill. A foe much weaker than the player gives almost nothing, so a mob farm does not fill it. */
   public static int spiritGain(double ownerEp, double targetEp, boolean boss) {
      double ratio = ownerEp > 0 && targetEp > 0 ? Math.min(1.0, targetEp / ownerEp) : 0.0;
      return (int)Math.round((boss ? 500 : 60) * Math.max(0.02, ratio));
   }
}
