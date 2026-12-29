package com.newuniverse.nusmp.skill.avatarpath;

/**
 * The numbers of the skills "Creator of Avatars" (Unique) and "God of Avatars" (Ultimate). Pure maths, no Minecraft class, so the tests run
 * with a plain main. Only the server calls it. Every number here is a default: the build reads the settings and passes them in where a
 * method takes them.
 */
public final class AvatarRules {
   private AvatarRules() {
   }

   /**
    * The Tensura race families an avatar can be made as. BOTH skills can make every one; the Creator just needs more for the harder
    * ones. The avatar starts as the family's first race (or any race Tensura lets a player start as, see the guide) and then evolves
    * along Tensura's own evolution lines, read live from Tensura, never written here. Tier: 1 common, 2 uncommon, 3 rare.
    */
   public enum Family {
      HUMAN("tensura:human", 1), GOBLIN("tensura:goblin", 1), ORC("tensura:orc", 1), BEASTFOLK("tensura:beastfolk", 1),
      LIZARDMAN("tensura:lizardman", 1), MERFOLK("tensura:merfolk", 1), HARPY("tensura:harpy", 1), SLIME("tensura:slime", 1),
      ELF("tensura:elf", 2), DWARF("tensura:dwarf", 2), OGRE("tensura:ogre", 2), GIANT("tensura:giant", 2),
      WIGHT("tensura:wight", 2), VAMPIRE("tensura:ghoul", 2), DAEMON("tensura:lesser_daemon", 3);

      public final String baseRace;
      public final int tier;

      Family(String baseRace, int tier) {
         this.baseRace = baseRace;
         this.tier = tier;
      }
   }

   /** Max EP the owner needs to make an avatar of this tier. Creator: 0, 1 million, 5 million. God: 0, 0, 1 million. */
   public static double makeNeedsEp(Family f, boolean ult) {
      return switch (f.tier) { case 1 -> 0; case 2 -> ult ? 0 : 1_000_000; default -> ult ? 1_000_000 : 5_000_000; };
   }

   /** How many of the family's medium items are used up. Creator: 1, 2, 4. God: always 1. */
   public static int mediumCount(Family f, boolean ult) {
      return ult ? 1 : 1 << (f.tier - 1);
   }

   /**
    * How hard an avatar's evolution is, as a multiplier on Tensura's own evolution requirements. God: as for a player (1.0).
    * Creator: 1.5, and 2.0 for the last (divine) step. Every stage is open to both; the Creator just works harder for it.
    */
   public static double evolveFactor(int toStage, boolean lastStep, boolean ult) {
      return ult ? 1.0 : lastStep ? 2.0 : 1.5;
   }

   private static double pos(double v) {
      return Double.isFinite(v) && v > 0 ? v : 0.0;
   }

   private static double frac(double v) {
      return Double.isFinite(v) ? Math.max(0.0, Math.min(1.0, v)) : 0.0;
   }

   // ------------------------------------------------------------------ how many: the unlock ladder (owner's spec, section 2)
   /** Steps bought with Karma points, in the webtoon's order. Prices are the story's numbers; the server can change them (setting). */
   public enum Unlock {
      CARRY(300_000, 0), MIND_HUB(400_000, 0), SECOND(500_000, 1), THIRD(600_000, 1), PERSONA(700_000, 1),
      CUSTOMIZE(800_000, 1), PROJECTION(900_000, 0), CLOUD(1_000_000, 1), TRAIT_CHOICE(1_100_000, 1);

      public final long price;
      public final int addsSlots;

      Unlock(long price, int addsSlots) {
         this.price = price;
         this.addsSlots = addsSlots;
      }
   }

   /**
    * Avatars you may own. Unique: 1 at the start, +1 for each bought step that gives one (6 steps), +1 at half and +1 at full mastery
    * ("natural growth" in the story): 9 at most. Ultimate: 12. Projection gives no place (the story says so).
    */
   public static int slots(java.util.Set<Unlock> bought, double mastery, boolean ult, int settingMax) {
      int n = 1;
      for (Unlock u : bought) n += u.addsSlots;
      double m = frac(mastery);
      n += (m >= 0.5 ? 1 : 0) + (m >= 1 ? 1 : 0);
      if (ult) n = Math.max(n, 9) + 3;
      return Math.max(1, Math.min(settingMax > 0 ? settingMax : 64, n));
   }

   /** The next step you may buy, or null. Steps go in order: no skipping. */
   public static Unlock next(java.util.Set<Unlock> bought) {
      for (Unlock u : Unlock.values()) if (!bought.contains(u)) return u;
      return null;
   }

   /** How many avatars may be awake and fighting near enemies at the same time. The others keep doing their job, slowly. */
   public static int awake(boolean ult) {
      return ult ? 6 : 3;
   }

   /** Raw damage of an avatar's plain blow, once a second: 1.5 x its body share. */
   public static double meleeRaw(int stage) {
      return 1.5 * bodyShare(stage);
   }

   /** Seconds between two signature powers of one avatar, when it is left to fight on its own. */
   public static final int SIGNATURE_EVERY = 8;

   // ------------------------------------------------------------------ making one
   /** Magicule to make an avatar. It is not lost: it becomes the avatar's own starting magicule. */
   public static double makeCost(double maxMagicule, boolean ult) {
      double m = pos(maxMagicule);
      return ult ? Math.max(20_000, m * 0.05) : Math.max(5_000, m * 0.10);
   }

   /** Most EP an avatar can reach, against its maker's EP. In the webtoon they outgrow their maker, so the Ultimate lets them catch up. */
   public static double avatarEpCap(double ownerEp, boolean ult) {
      return pos(ownerEp) * (ult ? 1.0 : 0.5);
   }

   /** Stage = how many evolutions the avatar's race has gone through, plus 1 (Tensura tells the build). Kept between 1 and 5. */
   public static int stage(int evolutionsDone) {
      return Math.max(1, Math.min(5, 1 + evolutionsDone));
   }

   /** Share of the maker's max health and attack an avatar gets: 50 % at stage 1, then 70, 90, 110, 130 %. */
   public static double bodyShare(int stage) {
      return switch (Math.max(1, Math.min(5, stage))) { case 1 -> 0.5; case 2 -> 0.7; case 3 -> 0.9; case 4 -> 1.1; default -> 1.3; };
   }

   // ------------------------------------------------------------------ Karma: points, never EP
   /**
    * Karma points for one deed of an avatar: a creature slain (by kind), a biome or dimension entered, a stage reached, a boss.
    * The first time gives full points; each repeat of the same thing gives less (owner's choice): 1/2, 1/3, 1/4 ... never zero.
    * The server counts per avatar and per thing (creature kind, biome, dimension, boss). No EP, magicule or mastery flows to the owner.
    */
   public enum Deed {
      KILL(2_000), BIOME(3_000), DIMENSION(25_000), STAGE_UP(50_000), BOSS(100_000);

      public final long points;

      Deed(long points) {
         this.points = points;
      }
   }

   /** Most Karma a player can get in one real hour, so a staged farm cannot buy the ladder in a night. */
   public static final long KARMA_HOUR_CAP = 150_000;

   /** Points of a deed done {@code timesBefore} times already: full, then a half, a third... at least 1. */
   public static long deedPoints(Deed d, int timesBefore) {
      if (d == null) return 0;
      return Math.max(1, d.points / (1 + Math.max(0, timesBefore)));
   }

   /** What one deed really gives, given what was already earned this hour. Never negative, never above the hour cap. */
   public static long karma(Deed d, int timesBefore, long earnedThisHour, long hourCap) {
      return Math.max(0, Math.min(deedPoints(d, timesBefore), hourCap - Math.max(0, earnedThisHour)));
   }

   // ------------------------------------------------------------------ dismiss, loss and the vessel
   /** Dismiss keeps the avatar whole (wounds, gear, growth). No timer, only a short wait against spam. */
   public static final int DISMISS_WAIT_SECONDS = 3;

   /** Real seconds before a destroyed avatar's place opens again: 7 days in the story; the Ultimate 2 days. Saved as a clock time. */
   public static long lossSeconds(boolean ult) {
      return ult ? 2L * 86_400 : 7L * 86_400;
   }

   /** Seconds a killed avatar waits in "pending death": time for a race's own revival, or for a vessel change (the Hans case). */
   public static final int PENDING_DEATH_SECONDS = 30;

   /** What a fresh avatar keeps from the one that was lost: nothing. Using the old name does not bring back its skills. */
   public static double keptFromLost(double oldEp) {
      return 0.0;
   }

   /** Seconds the danger warning shows before your own body can be hit hard while you are in an avatar. The real body is never safe. */
   public static final int DANGER_WARNING_SECONDS = 2;

   // ------------------------------------------------------------------ damage
   /** Raw damage of an avatar's strongest race power, by family tier and stage, for BalanceLaw.damage with the avatar as the caster. */
   public static double signatureRaw(Family f, int stage) {
      double base = 6 + 2.5 * (f.tier - 1);
      return base * (1 + 0.35 * (Math.max(1, Math.min(5, stage)) - 1));
   }

   /** God of Avatars: every raw number of its avatars is this much bigger. The owner wants it well above Mephisto. */
   public static final double GOD_POWER = 1.75;

   /** Raw damage after the God bonus. Pass this to BalanceLaw.damage. */
   public static double raw(double r, boolean ult) {
      return ult ? pos(r) * GOD_POWER : pos(r);
   }

   /** Against players avatars hit for half. */
   public static double vsPlayer(double damage) {
      return pos(damage) * 0.5;
   }

   /**
    * The legion limit: all avatars of one maker together take at most this share of a target's max health in one second.
    * Bosses 1 % (Ultimate 4 %), players 20 %, anything else no limit.
    */
   public static double legionCapShare(boolean boss, boolean player, boolean ult) {
      if (player) return 0.20;
      if (boss) return ult ? 0.04 : 0.01;
      return Double.POSITIVE_INFINITY;
   }

   /** How much of a new hit still fits under the legion limit this second. */
   public static double legionFit(double hit, double dealtThisSecond, double targetMaxHealth, boolean boss, boolean player, boolean ult) {
      double cap = legionCapShare(boss, player, ult) * pos(targetMaxHealth);
      return Math.max(0, Math.min(pos(hit), cap - pos(dealtThisSecond)));
   }

   /** Copy of the mod's formula for the tests only, without the late-game factor and the small share of the target's health. Use BalanceLaw.damage in the game. */
   public static double hit(double raw, double ep, double mastery, double epCap) {
      double m = frac(mastery);
      double s = ep > 1000 ? Math.min(epCap, 1 + (Math.log10(ep) - 3) * 2.5) : 1;
      return pos(raw) * s * (0.85 + 0.3 * m);
   }

   // ------------------------------------------------------------------ modes: price and wait (price = share of max magicule, floor)
   public record Price(double share, double floor, int waitSeconds) {
      public double of(double maxMagicule) {
         return Math.max(floor, pos(maxMagicule) * share);
      }
   }

   public static final Price DEPLOY_U = new Price(0.02, 500, 10), DEPLOY_X = new Price(0.01, 1_000, 3);
   public static final Price CONVERGE_U = new Price(0.05, 2_000, 600), CONVERGE_X = new Price(0.03, 4_000, 120);
   public static final Price LEGION = new Price(0.15, 20_000, 300), BARRAGE = new Price(0.06, 8_000, 40), TWO_FACES = new Price(0.08, 10_000, 120);

   /** God only. Body Swap: you and any avatar trade places at once, any distance, any dimension. Power Lending: one avatar uses another's race power. */
   public static final Price BODY_SWAP = new Price(0.03, 5_000, 30), POWER_LEND = new Price(0.04, 5_000, 60);

   /** Seconds a lent power stays with the avatar that borrowed it. */
   public static final int LEND_SECONDS = 180;

   /** How many avatars you can project at the same time: Creator 1, God 2 (Double Projection). */
   public static int projectAtOnce(boolean ult) {
      return ult ? 2 : 1;
   }

   /** Focus (move your mind to an avatar) and Return focus cost nothing and have no wait, as in the story. Only a 1 s guard against spam. */
   public static final int FOCUS_GUARD_TICKS = 20;

   /** Projection: the avatar stays where it is; you wear its form and powers. 10 minutes once a day; mastery adds up to 10 minutes more. */
   public static int projectSeconds(double mastery, boolean ult) {
      return (ult ? 1_200 : 600) + (int) (frac(mastery) * 600);
   }

   /** Real seconds between two Projections: a rolling day (Ultimate half a day). */
   public static long projectReuseSeconds(boolean ult) {
      return ult ? 43_200 : 86_400;
   }

   /** Avatar Cloud: shared item slots. 9 when unlocked, 27 for the Ultimate. */
   public static int cloudSlots(boolean unlocked, boolean ult) {
      return !unlocked ? 0 : ult ? 27 : 9;
   }

   /** How to get the skills. Unique: Body Double mastered and 300,000 max EP. Ultimate: Avatar mastered, the whole ladder bought, 2 million max magicule and one avatar at stage 3. */
   public static boolean canGetUnique(boolean bodyDoubleMastered, double maxEp) {
      return bodyDoubleMastered && pos(maxEp) >= 300_000;
   }

   public static boolean canEvolve(boolean avatarMastered, boolean ladderDone, double maxMagicule, int bestAvatarStage) {
      // bestAvatarStage: an avatar whose race has evolved twice (stage 3)
      return avatarMastered && ladderDone && pos(maxMagicule) >= 2_000_000 && bestAvatarStage >= 3;
   }
}
