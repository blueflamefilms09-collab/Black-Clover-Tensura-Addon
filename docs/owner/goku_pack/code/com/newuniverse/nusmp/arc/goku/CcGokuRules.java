package com.newuniverse.nusmp.arc.goku;

import java.util.List;

/** CC Goku: EP, forms and growth. Pure maths, no Minecraft classes. The server calls it; nothing here comes from a client. */
public final class CcGokuRules {
   public static final double BASE_EP = 1.0E8;
   public static final double PLAYER_MULT = 2.0;
   /** Safety limit only. Far above any player, and double still counts exactly here. */
   public static final double CEILING = 1.0E15;
   /** From here on a player's own EP bonus no longer grows (UltimateClass.epScale reaches 12). */
   private static final double KNEE = Math.pow(10, 7.4);
   private static final double PER_TENFOLD = 2.0;

   /** Every other boss of the mod stays at or under this share of Goku's Base EP. */
   public static final double OTHERS = 0.9;
   /** Goku has at least this many times the health and damage of the strongest other boss. Same as GokuOmegaMath.MARGIN. */
   public static final double MARGIN = 1.25;

   /** hpBelow and timeFrac mean the same as in GokuLadder.Step. ep = times his base EP, damage = times his base damage. */
   public record Form(String id, double ep, double damage, double hpBelow, double timeFrac, boolean isNew) {
   }

   /** Ids that GokuLadder has today keep their id. */
   public static final List<Form> FORMS = List.of(
      new Form("base", 1.0, 1.0, 2.0, 0.0, false),
      new Form("kaioken", 1.2, 1.4, 0.92, 0.06, true),
      new Form("super_saiyan", 1.5, 1.75, 0.85, 0.13, false),
      new Form("super_saiyan_2", 1.8, 2.1, 0.78, 0.2, false),
      new Form("super_saiyan_3", 2.2, 2.6, 0.7, 0.28, false),
      new Form("super_saiyan_god", 2.7, 2.9, 0.62, 0.36, false),
      new Form("super_saiyan_blue", 3.3, 3.3, 0.54, 0.44, false),
      new Form("super_saiyan_blue_kaioken", 4.0, 4.0, 0.46, 0.52, false),
      new Form("super_saiyan_blue_kaioken_20", 4.8, 4.3, 0.38, 0.6, true),
      new Form("super_saiyan_blue_universe_tree", 5.8, 4.6, 0.3, 0.68, true),
      new Form("ultra_instinct_sign", 6.8, 4.9, 0.22, 0.76, false),
      new Form("perfected_ultra_instinct", 8.0, 5.2, 0.14, 0.84, false),
      new Form("true_ultra_instinct", 9.0, 5.6, 0.07, 0.92, false),
      new Form("mastered_ultra_instinct", 10.0, 6.0, 0.02, 0.98, false));

   private CcGokuRules() {
   }

   private static double pos(double v, double fallback) {
      return Double.isFinite(v) && v > 0 ? v : fallback;
   }

   private static Form form(int i) {
      return FORMS.get(Math.max(0, Math.min(FORMS.size() - 1, i)));
   }

   /** EP in Base: 100 million, or twice the strongest player near him if that is more. */
   public static double baseEp(double strongestPlayerEp, double floor, double mult) {
      return Math.min(CEILING, Math.max(pos(floor, BASE_EP), pos(strongestPlayerEp, 0.0) * pos(mult, PLAYER_MULT)));
   }

   /** EP of any other boss. mayPass = its id is on the owner's list of bosses that are stronger than Goku in their lore. */
   public static double otherBossEp(double wanted, double gokuBaseEp, boolean mayPass) {
      double w = pos(wanted, 1.0);
      return mayPass ? w : Math.min(w, pos(gokuBaseEp, BASE_EP) * OTHERS);
   }

   /** Health or damage of Goku. strongestOther = the highest value of all other bosses that are not on the list. Lifts Goku, never weakens a boss. */
   public static double aboveOthers(double goku, double strongestOther) {
      return Math.max(pos(goku, 0.0), pos(strongestOther, 0.0) * MARGIN);
   }

   /** During a fight he only goes up. So a strong player cannot leave to make him weak for the others. */
   public static double held(double baseAtStart, double baseNow) {
      return Math.max(pos(baseAtStart, 0.0), pos(baseNow, 0.0));
   }

   public static double formEp(double baseEp, int form) {
      return pos(baseEp, BASE_EP) * form(form).ep;
   }

   /** formStrength is the preset's number, as GokuLadder.damageMul takes it. */
   public static double formDamage(int form, double formStrength) {
      return 1.0 + (form(form).damage - 1.0) * Math.max(0.0, Double.isFinite(formStrength) ? formStrength : 1.0);
   }

   /** Takes the place of GokuBossMath.epCurve(ep, epCap). Same curve at first, but it never stops. Feed it his BASE EP: the form is already in formDamage. */
   public static double curve(double ep) {
      double e = pos(ep, BASE_EP);
      return e <= KNEE ? 1.0 + 2.5 * Math.max(0.0, Math.log10(Math.max(1.0, e)) - 3.0) : 12.0 + PER_TENFOLD * Math.log10(e / KNEE);
   }

   /** A Goku saved by an older version: his old form number (0 to 10) to the new one. */
   public static int fromOldIndex(int old) {
      int seen = -1;
      for (int i = 0; i < FORMS.size(); i++) if (!FORMS.get(i).isNew && ++seen >= Math.max(0, old)) return i;
      return FORMS.size() - 1;
   }
}
