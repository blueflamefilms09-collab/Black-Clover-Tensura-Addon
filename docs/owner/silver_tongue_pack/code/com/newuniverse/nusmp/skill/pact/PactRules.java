package com.newuniverse.nusmp.skill.pact;

/** Deals of the Silver Tongue. Pure maths, no Minecraft classes. Only the server calls it. */
public final class PactRules {
   public enum Rank { COMMON, EXTRA, UNIQUE, ULTIMATE }
   public enum How { COPY, LEND, GIVE }
   public enum End { DONE, AGREED, ADMIN, BROKEN_BY_TARGET, BROKEN_BY_MAKER }

   /** What happens to the goods at the end: who keeps what he got, and whether the maker still owes something. */
   public record Outcome(boolean makerKeeps, boolean targetKeeps, boolean makerStillOwes) {
   }

   /** One game of the Wager Table. payout = what comes back for a stake of 1, with the stake. */
   public record Game(String id, int winning, int outcomes, double payout) {
      public double houseShare() { return 1.0 - payout * winning / outcomes; }
   }

   public static final Game COIN = new Game("coin", 1, 2, 1.95);
   public static final Game DICE = new Game("dice_exact", 1, 6, 5.8);
   public static final Game HIGH = new Game("dice_over_seven", 15, 36, 2.3);

   private PactRules() {
   }

   private static double pos(double v) {
      return Double.isFinite(v) && v > 0 ? v : 0.0;
   }

   /** Worth in points. 1 point = 1,000 EP. */
   public static double epWorth(double ep) {
      return pos(ep) / 1000.0;
   }

   public static double skillWorth(Rank r, How how, double mastery) {
      double base = switch (r) { case COMMON -> 10; case EXTRA -> 60; case UNIQUE -> 500; case ULTIMATE -> 5000; };
      double share = switch (how) { case COPY -> 0.6; case LEND -> 0.3; case GIVE -> 1.0; };
      return base * share * (1.0 + Math.min(1.0, pos(mastery)));
   }

   /** percent of an attribute, of somebody with this EP. */
   public static double attributeWorth(double percent, double ownerEp) {
      return pos(percent) / 100.0 * Math.max(50.0, epWorth(ownerEp));
   }

   /** A thing for a limited time is worth less. 0 or less = for ever. 100 hours or more count as for ever. */
   public static double timeShare(double hours) {
      return !Double.isFinite(hours) || hours <= 0 ? 1.0 : Math.min(1.0, 0.05 + 0.95 * hours / 100.0);
   }

   /** -1 = the target gives all and gets nothing, 0 = fair, 1 = the target gets all. */
   public static double balance(double targetGives, double targetGets) {
      double a = pos(targetGives), b = pos(targetGets);
      return a + b == 0 ? 0.0 : (b - a) / (a + b);
   }

   /** Under this the target sees a red warning and has to confirm a second time. It never forbids a deal. */
   public static boolean needsSecondYes(double targetGives, double targetGets) {
      return balance(targetGives, targetGets) < -0.5;
   }

   /** The largest share of EP, magicule or aura that all deals of one player together may take. already and wanted are shares, 0.1 = 10 %. */
   public static double allowedShare(double already, double wanted, double limit) {
      return Math.max(0.0, Math.min(pos(wanted), Math.min(0.9, pos(limit)) - pos(already)));
   }

   /** The rule of the first Deal Maker: the maker cannot break a deal. If the target breaks it, the maker keeps everything and owes nothing. */
   public static Outcome end(End e) {
      return switch (e) {
         case DONE -> new Outcome(true, true, false);
         case AGREED, ADMIN -> new Outcome(false, false, false);
         case BROKEN_BY_TARGET -> new Outcome(true, false, false);
         case BROKEN_BY_MAKER -> new Outcome(true, true, true); // refused: the deal simply goes on
      };
   }

   /** First missed payment or hit: a warning. Broken after the second one, or when the time to repair it is over. */
   public static boolean broken(int faults, long ticksSinceFault, long graceTicks) {
      return faults >= 2 || faults == 1 && ticksSinceFault > Math.max(0, graceTicks);
   }

   /** roll comes from the server's random source: 0 up to, not including, game.outcomes(). */
   public static double pay(Game g, int roll, double stake) {
      return roll >= 0 && roll < g.winning() ? pos(stake) * g.payout() : 0.0;
   }

   // ---- the contract book ----

   /** OPEN: written by the maker, in somebody's hands. SIGNED: the deal runs. REFUSED and TAKEN_BACK: an empty book. */
   public enum Book { OPEN, SIGNED, REFUSED, TAKEN_BACK }

   /** What the server saw at the moment somebody pressed Sign. */
   public record Attempt(Book book, boolean bookInHand, boolean isMaker, boolean rightPerson, boolean makerOnline, double distance,
                         boolean bothOwnTheGoods, boolean bothHaveRoom, int makerDeals, int limit, boolean red, boolean saidYesTwice) {
   }

   /** Empty = signed, all goods change hands in one step. Otherwise the reason, and nothing at all has changed. */
   public static String whyNot(Attempt a) {
      if (a.book() != Book.OPEN) return "used";                 // a book works once, copies of it are worth nothing
      if (!a.bookInHand()) return "not_in_hand";
      if (a.isMaker()) return "own_book";
      if (!a.rightPerson()) return "other_name";                // written for somebody else
      if (!a.makerOnline()) return "maker_away";
      if (!(a.distance() <= MAX_DISTANCE)) return "too_far";
      if (a.makerDeals() >= a.limit()) return "too_many";
      if (!a.bothOwnTheGoods()) return "goods_missing";         // nobody gives what he does not have
      if (!a.bothHaveRoom()) return "no_room";
      if (a.red() && !a.saidYesTwice()) return "second_yes";
      return "";
   }

   public static final double MAX_DISTANCE = 100;

   /** Power from deals, in percent of your own max magicule and aura. Starts at 25: without deals a deal maker is weak.
    *  7 for each deal (the 5 of them end at 200), minus what you gave away. 0 to 1,000. */
   public static double dealPower(int deals, double givenAway) {
      int d = Math.max(0, deals);
      return Math.min(1000.0, Math.max(0.0, Math.min(200.0, 25.0 + 5.0 * d) - pos(givenAway)) + 2.0 * d);
   }

   /** Only these count for dealPower: signed deals, and from the same partner at most 3. So nobody gets strong by signing a hundred empty deals with a friend. */
   public static int countedDeals(int[] signedWithEachPartner) {
      int sum = 0;
      for (int v : signedWithEachPartner) sum += Math.max(0, Math.min(3, v));
      return sum;
   }

   /** Bonus of the element, in points of its attribute: 2.5 to 20 at 100 % power, 17.5 more for each further 100 %. The given away part is already out of power. */
   public static double elementBoost(double power) {
      return 2.5 + pos(power) / 100.0 * 17.5;
   }

   /** Debt of somebody who broke a deal: a quarter of what he earns goes to the maker until it is paid. Never more than is left, never from what he already has. */
   public static double debtPay(double earned, double left) {
      return Math.min(pos(left), 0.25 * pos(earned));
   }

   /** Partners win together: each partner gets this share of the max magicule and aura of a killed foe. Never from players or from a partner's own creatures. */
   public static double partnerShare(double foeMax, boolean foeIsPlayerOrTamed) {
      return foeIsPlayerOrTamed ? 0.0 : 0.04 * pos(foeMax);
   }

   /** The ten tricks of Silver Tongue open one after the other, one for each counted deal. */
   public static int openTricks(int countedDeals) {
      return Math.max(0, Math.min(10, countedDeals));
   }

   // ---- the powers in a fight ----

   /** Pay in Parts: what is still to be paid of one blow. The whole sum is always paid, only later. */
   public static double instalment(double damage, int parts, int part) {
      return part < 0 || part >= Math.max(1, parts) ? 0.0 : pos(damage) / Math.max(1, parts);
   }

   /** Loan: the magicule that has to be given back. 30 % of the maximum at most, 20 % interest. */
   public static double loanBack(double borrowed, double max) {
      return Math.min(pos(borrowed), 0.3 * pos(max)) * 1.2;
   }

   /** Keeping your word makes you stronger: 1 % for each kept deal, up to 25 %, the evolved skill up to 50 %. Each broken deal costs 5 %. */
   public static double word(int kept, int broken, boolean ultimate) {
      double v = 0.01 * Math.max(0, kept) - 0.05 * Math.max(0, broken);
      return 1.0 + Math.max(0.0, Math.min(ultimate ? 0.5 : 0.25, v));
   }

   /** Exchange: both swap their share of health. Bosses lose at most 10 % of their health by it. Returns {mine, theirs}, as shares of 1. */
   public static double[] exchange(double mine, double theirs, boolean boss) {
      double a = Math.max(0.01, Math.min(1.0, pos(mine))), b = Math.max(0.01, Math.min(1.0, pos(theirs)));
      if (a >= b) return new double[]{a, b}; // never makes you worse
      double down = boss ? Math.min(b - a, 0.1) : b - a;
      return new double[]{a + down, b - down};
   }

   /** Default: damage as a share of the foe's max health. Each seal 4 %, ten seals at most; bosses a quarter of it. */
   public static double defaultShare(int seals, boolean boss) {
      return 0.04 * Math.max(0, Math.min(10, seals)) * (boss ? 0.25 : 1.0);
   }

   /** How long a forbidding power holds, in ticks. Somebody with much more EP shakes it off sooner. */
   public static int holdTicks(int base, double makerEp, double foeEp, boolean boss) {
      double k = pos(foeEp) == 0 ? 1.0 : Math.sqrt(Math.max(1.0, pos(makerEp)) / foeEp);
      return (int) Math.round(Math.max(0, base) * Math.max(0.2, Math.min(1.0, k)) * (boss ? 1 / 3.0 : 1.0));
   }

   // ---- Mephisto on the level of the god skills ----

   /** The mod's own formula (BalanceLaw.damage) once more, only for tests and the simulation. In the game call BalanceLaw.damage(owner, target, raw, mastery, class). mastery 0 to 1. */
   public static double hit(double raw, double ep, double mastery) {
      double e = Math.min(12.0, 1.0 + Math.max(0.0, Math.log10(Math.max(1.0, pos(ep))) - 3.0) * 2.5);
      return pos(raw) * e * (0.85 + 0.3 * Math.max(0.0, Math.min(1.0, pos(mastery))));
   }

   // Raw damage for that formula. 20 raw from a mastered Mephisto at 10 million EP is 253: one blow of Azathoth's blade is 250.
   public static final double RAW_COLLECTION = 12;
   public static final double RAW_HANDSHAKE_MAX = 25;     // what comes back is never more than this
   public static final double RAW_COLLECTOR = 12;         // each blow, and 0.8 more for each seal
   public static final double RAW_COLLECTOR_SEAL = 0.8;
   public static final double RAW_LIQUIDATE = 6;          // for each seal, 10 at most
   public static final double RAW_COUNTER_MAX = 60;
   public static final double RAW_FINALE = 60;            // at least this, also when the share is small
   public static final int HITS_PER_SEAL = 8;             // Hidden Clause
   public static final double MOST_BONUS = 2.5;           // Your Word, Conduct and luck together
   public static final double LEAST_TAKEN = 0.3;          // all protection together never takes away more than 70 %

   /** All bonuses to damage together. */
   public static double bonus(double word, boolean conduct, boolean onBeat, boolean luck) {
      return Math.min(MOST_BONUS, Math.max(1.0, word) * (conduct ? onBeat ? 1.4 : 1.3 : 1.0) * (luck ? 1.5 : 1.0));
   }

   /** Part of a blow that still hurts: Your Word, then Infernal Body for darkness, fire and spiritual damage. */
   public static double taken(double word, boolean infernal) {
      return Math.max(LEAST_TAKEN, 1.0 / Math.max(1.0, word) * (infernal ? 0.7 : 1.0));
   }

   /** Grand Finale: share of the foe's max health. Never kills from full health. Players 40 % at most (the server's own limit for one hit), bosses 12 %. */
   public static double finaleShare(int seals, int beats, boolean boss, boolean player) {
      double v = 0.25 + 0.03 * Math.max(0, Math.min(10, seals)) + 0.02 * Math.max(0, Math.min(10, beats));
      return boss ? v * 0.16 : player ? Math.min(0.4, v) : v;
   }

   /** Damage by share on a boss is paid in parts, one each second, so that no part is over 4 % of its health and nothing gets lost in the limits for bosses. */
   public static int bossParts(double share) {
      return Math.max(1, (int) Math.ceil(pos(share) / 0.04 - 1e-9));
   }

   /** Foreclosure, the god rule of Mephisto (mastered): ten seals end a foe who has at most 60 % of your EP and a quarter of his health left. Never bosses or players. */
   public static boolean foreclosure(int seals, double healthShare, double makerEp, double foeEp, boolean mastered, boolean boss, boolean player) {
      return mastered && !boss && !player && seals >= 10 && healthShare <= 0.25 && pos(foeEp) <= 0.6 * pos(makerEp);
   }

   /** How much of the foe's resistance the damage of Mephisto ignores: 20 % when new, all of it when mastered. Silver Tongue: nothing, mastered 20 %. */
   public static double pierce(double mastery, boolean ultimate) {
      double m = Math.max(0.0, Math.min(1.0, pos(mastery)));
      return ultimate ? 0.2 * (1 + Math.floor(m * 4 + 1e-9)) : m >= 1 ? 0.2 : 0.0;
   }

   /** Ironclad: what still hurts, and what is left of the wall. Returns {damage, wall}. */
   public static double[] ironclad(double damage, double wall) {
      double d = pos(damage), w = pos(wall), stop = Math.min(d, w);
      return new double[]{d - stop, w - stop};
   }

   /** Clause of Health, for each second, as a share of max health. Off for 5 s after a deal was broken by the owner's own fault. */
   public static double healthClause(boolean inCourt, boolean trueForm) {
      return 0.02 * (inCourt ? 2 : 1) * (trueForm ? 1.5 : 1);
   }

   /** Collateral: more max magicule for running deals, half a percent each, 25 % at most. */
   public static double collateral(int running) {
      return 1.0 + Math.min(0.25, 0.005 * Math.max(0, running));
   }

   /** What a power costs, as a share of max magicule in percent. Fifth One Free: each fifth costs nothing, the great ones (10 % and more) always cost. */
   public static double cost(double percent, int usedBefore, boolean fifthFree, boolean trueForm) {
      if (fifthFree && percent < 10 && usedBefore % 5 == 4) return 0;
      return pos(percent) * (trueForm ? 0.5 : 1.0);
   }

   /** Surrender: only somebody nearly beaten and not stronger than you. Bosses never; a player has to say yes himself. */
   public static boolean surrenders(double healthShare, double makerEp, double foeEp, boolean boss, boolean player, boolean saysYes) {
      return !boss && healthShare > 0 && healthShare <= 0.1 && pos(foeEp) <= pos(makerEp) && (!player || saysYes);
   }
}
