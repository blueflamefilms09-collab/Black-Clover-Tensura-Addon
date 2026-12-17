package com.newuniverse.nusmp.arc.goku;

import java.util.List;

/** CC Goku: EP, forms and growth. Pure maths, no Minecraft classes. The server calls it; nothing here comes from a client. */
public final class CcGokuRules {
   public static final double BASE_EP = 1.0E8;
   public static final double PLAYER_MULT = 2.0;
   /** Overflow guard only (owner: Goku's EP has no fixed ceiling and keeps growing with the strongest player). Far above anything a double player can reach. */
   public static final double CEILING = 1.0E300;
   /** How far above Tensura's base EP cap his last form stands, as a share (0.10 = 10 % above the cap). Default of the setting {@code ccCapMargin}. */
   public static final double CAP_MARGIN = 0.10;
   /** From here on a player's own EP bonus no longer grows (UltimateClass.epScale reaches 12). */
   private static final double KNEE = Math.pow(10, 7.4);
   private static final double PER_TENFOLD = 2.0;

   /** With form bars on, one bar is this share of what it was (14 bars instead of 11 would make the fight longer): 11 / 14. */
   public static final double BAR_SHARE = 11.0 / 14.0;

   /** The owner's decision: 100 times the strongest bosses of base Tensura, TR Nightmare and Tensura More Skills (setting ccStrength). */
   public static final double STRENGTH = 100.0;
   /** Highest values of those bosses. Health: Avalon Novari. Spiritual health: Beretta. Attack: Zeldris. Read again when one of the mods is updated. */
   public static final double RIVAL_HEALTH = 100000.0, RIVAL_SPIRIT = 260000.0, RIVAL_ATTACK = 600.0;
   /** Weights of GokuBossMath today. */
   private static final double HEALTH_WEIGHT = 0.6, DAMAGE_WEIGHT = 0.3;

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

   /** The index of the form with this id, 0 (Base) when unknown. */
   public static int indexOfId(String id) {
      for (int i = 0; i < FORMS.size(); i++) if (FORMS.get(i).id().equals(id)) return i;
      return 0;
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

   /**
    * His TRUE EP in a form: {@link #formEp}, and in the last form never below {@code cap x (1 + margin)}, so on a server with a Tensura base EP cap he ends above it (a small margin).
    * The number is not clamped here; Tensura itself holds only {@link #written} of it. {@code cap} 0 or not a number = no cap known, nothing is lifted.
    */
   public static double trueEp(double baseEp, int form, double cap, double margin) {
      double e = formEp(baseEp, form);
      if (form < FORMS.size() - 1 || !(cap > 0.0) || !Double.isFinite(cap)) return Math.min(CEILING, e);
      double m = Double.isFinite(margin) ? Math.max(0.0, Math.min(1.0, margin)) : CAP_MARGIN;
      return Math.min(CEILING, Math.max(e, cap * (1.0 + m)));
   }

   /** What can be written into Tensura's attributes: the true EP, held at its cap (Tensura clamps every write to it). cap 0 or not a number = no cap known. */
   public static double written(double trueEp, double cap) {
      double e = pos(trueEp, 1.0);
      return cap > 0.0 && Double.isFinite(cap) ? Math.min(e, cap) : e;
   }

   /** Is a list entry (comma-separated setting {@code strongerThanGoku}) naming this boss? Case-insensitive, with or without the namespace. */
   public static boolean listed(String list, String bossId) {
      if (list == null || bossId == null || bossId.isBlank()) return false;
      String id = bossId.contains(":") ? bossId.substring(bossId.indexOf(':') + 1) : bossId;
      for (String t : list.split(",")) {
         String x = t.trim();
         if (x.contains(":")) x = x.substring(x.indexOf(':') + 1);
         if (!x.isEmpty() && x.equalsIgnoreCase(id)) return true;
      }
      return false;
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

   /** 1 at 100 million EP, more when the player makes him stronger. Never under 1. */
   private static double growth(double baseEp, double weight) {
      return Math.max(1.0, (1.0 + weight * (curve(baseEp) - 1.0)) / (1.0 + weight * (curve(BASE_EP) - 1.0)));
   }

   /** Health he must be worth, all bars together. rival = RIVAL_HEALTH or RIVAL_SPIRIT, ownStrongest = the strongest other boss of this mod. */
   public static double targetHealth(double baseEp, double rival, double ownStrongest, double strength) {
      return aboveOthers(pos(rival, RIVAL_HEALTH) * pos(strength, STRENGTH), ownStrongest) * growth(baseEp, HEALTH_WEIGHT);
   }

   /** The game cuts max health off (Tensura: 10,000, TR Nightmare: 100,000). So his bar stays small and every hit is divided by this. */
   public static double toughness(double targetHealth, double realMaxHealth, int bars) {
      return Math.max(1.0, pos(targetHealth, 1.0) / (pos(realMaxHealth, 1.0) * Math.max(1, bars)));
   }

   /** Damage of one punch before the limits. The limit per hit (capHit) always comes after it. */
   public static double targetAttack(double baseEp, int form, double formStrength, double ownStrongest, double strength) {
      return aboveOthers(RIVAL_ATTACK * pos(strength, STRENGTH), ownStrongest) * growth(baseEp, DAMAGE_WEIGHT) * formDamage(form, formStrength);
   }

   /** A Goku saved by an older version: his old form number (0 to 10) to the new one. */
   public static int fromOldIndex(int old) {
      int seen = -1;
      for (int i = 0; i < FORMS.size(); i++) if (!FORMS.get(i).isNew && ++seen >= Math.max(0, old)) return i;
      return FORMS.size() - 1;
   }
}
