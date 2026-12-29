package com.newuniverse.nusmp.arc.goku;

import java.util.List;

/**
 * CC Goku's attack table (docs/owner/goku_pack/data/moves.json, the owner's first values) as pure data and pure rules: in which forms a move may be used, how hard it hits, how much of a player's
 * health one hit may take at most, how long it waits, and the rule that he starts at most one long move (a wait of 30 s or more) every 12 s. No Minecraft type; the entity reads it.
 */
public final class CcGokuMoveTable {
   private CcGokuMoveTable() {}

   /** A long move waits at least this many seconds; one is started at most every {@link #LONG_GAP_TICKS}. */
   public static final int LONG_WAIT_SECONDS = 30, LONG_GAP_TICKS = 12 * 20;

   /** hit = times one punch of his current form; share = at most this share of a player's maximum health per hit (0 = no damage); lastForm "" = to his last form; isNew = one of the 16 attacks of CC Goku. */
   public record Row(String id, String name, String fromForm, String lastForm, double hit, double share, int waitSeconds, boolean isNew) {
      public int waitTicks() { return waitSeconds * 20; }

      public boolean isLong() { return waitSeconds >= LONG_WAIT_SECONDS; }
   }

   /** The 24 moves, in the order of the pack. Ids of the moves he has today keep their ids. */
   public static final List<Row> ROWS = List.of(
      new Row("meteor_combo", "Combo", "base", "", 1.0, 0.1, 3, false),
      new Row("ki_barrage", "Ki Blast Barrage", "base", "", 0.5, 0.04, 8, true),
      new Row("solar_flare", "Solar Flare", "base", "super_saiyan_3", 0.0, 0.0, 25, false),
      new Row("ki_disc", "Destructo Disc", "base", "super_saiyan_3", 1.8, 0.18, 14, false),
      new Row("kamehameha", "Kamehameha", "base", "", 2.5, 0.25, 14, false),
      new Row("zanzoken_cage", "Afterimage Cage", "kaioken", "", 1.4, 0.14, 22, false),
      new Row("kaioken_burst", "Kaio-ken Attack", "kaioken", "super_saiyan_3", 1.8, 0.18, 16, false),
      new Row("instant_transmission", "Instant Transmission", "super_saiyan", "", 1.2, 0.12, 10, false),
      new Row("explosive_wave", "Explosive Wave", "super_saiyan", "", 1.2, 0.12, 18, true),
      new Row("super_kamehameha", "Super Kamehameha", "super_saiyan_2", "", 3.2, 0.3, 24, true),
      new Row("dragon_fist", "Dragon Fist", "super_saiyan_3", "", 3.5, 0.32, 35, true),
      new Row("spirit_bomb", "Spirit Bomb", "super_saiyan_3", "", 4.5, 0.45, 60, false),
      new Row("god_bind", "God Bind", "super_saiyan_god", "", 0.0, 0.0, 30, true),
      new Row("energy_landmine", "Energy Landmine", "super_saiyan_god", "", 1.5, 0.15, 28, true),
      new Row("god_kamehameha", "God Kamehameha", "super_saiyan_blue", "", 3.8, 0.34, 28, true),
      new Row("instant_kamehameha", "Instant Kamehameha", "super_saiyan_blue", "", 3.2, 0.3, 32, true),
      new Row("kaioken_kamehameha", "Kaio-ken Kamehameha x10", "super_saiyan_blue_kaioken", "super_saiyan_blue_kaioken_20", 4.2, 0.38, 34, true),
      new Row("kaioken_20_rush", "Kaio-ken x20 Rush", "super_saiyan_blue_kaioken_20", "super_saiyan_blue_kaioken_20", 4.0, 0.36, 30, true),
      new Row("extreme_kamehameha", "Extreme Kamehameha", "super_saiyan_blue_universe_tree", "super_saiyan_blue_universe_tree", 4.6, 0.42, 40, true),
      new Row("universe_tree_ball", "Universe Tree Ball, Big Bang", "super_saiyan_blue_universe_tree", "super_saiyan_blue_universe_tree", 4.8, 0.45, 70, true),
      new Row("hakai", "Hakai", "super_saiyan_blue", "", 0.0, 0.0, 45, true),
      new Row("ui_counter", "Ultra Instinct Counter", "ultra_instinct_sign", "", 1.6, 0.16, 4, true),
      new Row("silver_kamehameha", "Sliding Kamehameha", "perfected_ultra_instinct", "", 4.8, 0.45, 36, true),
      new Row("final_spirit_bomb", "Universe 7's Spirit Bomb", "mastered_ultra_instinct", "", 5.0, 0.5, 90, true));

   public static Row row(String id) {
      for (Row r : ROWS) if (r.id().equals(id)) return r;
      return null;
   }

   /** May this move be used in the form at this place of play (0 = Base .. 13 = Mastered)? Unknown ids are not limited. */
   public static boolean allowedAt(String id, int rank) {
      Row r = row(id);
      if (r == null) return true;
      int from = CcGokuRules.indexOfId(r.fromForm());
      int last = r.lastForm().isEmpty() ? CcGokuRules.FORMS.size() - 1 : CcGokuRules.indexOfId(r.lastForm());
      return rank >= from && rank <= last;
   }

   /** The share of a player's health one hit of this move may take: the move's own, never above the share in force ({@code maxHitPercent} 30 %, Omega 50 %); no row = the share in force. */
   public static double hitShare(String id, double inForce) {
      Row r = row(id);
      double f = Double.isFinite(inForce) && inForce > 0.0 ? inForce : 0.3;
      return r == null || !(r.share() > 0.0) ? f : Math.min(r.share(), f);
   }

   /** May he start a move with this wait now? Long moves only every {@link #LONG_GAP_TICKS} ticks after the last long one. */
   public static boolean longAllowed(String id, long now, long lastLongAt) {
      Row r = row(id);
      return r == null || !r.isLong() || now - lastLongAt >= LONG_GAP_TICKS;
   }

   /** A unit vector turned from {@code a} toward {@code b} by at most {@code maxAngle} radians (he turns slowly while firing a beam). Bad or zero vectors give a back unchanged unit {@code a} (or +z). */
   public static double[] turnToward(double[] a, double[] b, double maxAngle) {
      double[] u = unit(a), v = unit(b);
      double dot = Math.max(-1.0, Math.min(1.0, u[0] * v[0] + u[1] * v[1] + u[2] * v[2]));
      double ang = Math.acos(dot), lim = Math.max(0.0, Double.isFinite(maxAngle) ? maxAngle : 0.0);
      if (ang <= lim || ang < 1e-9) return v;
      double[] w = {v[0] - u[0] * dot, v[1] - u[1] * dot, v[2] - u[2] * dot};      // the part of the goal that is square to where he looks: the direction he turns into
      if (w[0] * w[0] + w[1] * w[1] + w[2] * w[2] < 1e-12) w = Math.abs(u[1]) < 0.9 ? new double[] {-u[2], 0, u[0]} : new double[] {0, u[2], -u[1]};   // exactly behind: any square direction
      w = unit(w);
      return unit(new double[] {u[0] * Math.cos(lim) + w[0] * Math.sin(lim), u[1] * Math.cos(lim) + w[1] * Math.sin(lim), u[2] * Math.cos(lim) + w[2] * Math.sin(lim)});
   }

   private static double[] unit(double[] a) {
      double x = a != null && a.length >= 3 && Double.isFinite(a[0]) ? a[0] : 0, y = a != null && a.length >= 3 && Double.isFinite(a[1]) ? a[1] : 0, z = a != null && a.length >= 3 && Double.isFinite(a[2]) ? a[2] : 0;
      double l = Math.sqrt(x * x + y * y + z * z);
      return l < 1e-9 ? new double[] {0, 0, 1} : new double[] {x / l, y / l, z / l};
   }

   /** Is {@code p} within {@code r} of the segment {@code a}..{@code b}? (the line of a fist or a ball) */
   public static boolean nearSegment(double[] p, double[] a, double[] b, double r) {
      double dx = b[0] - a[0], dy = b[1] - a[1], dz = b[2] - a[2], l2 = dx * dx + dy * dy + dz * dz;
      double t = l2 < 1e-9 ? 0 : Math.max(0, Math.min(1, ((p[0] - a[0]) * dx + (p[1] - a[1]) * dy + (p[2] - a[2]) * dz) / l2));
      double cx = a[0] + dx * t - p[0], cy = a[1] + dy * t - p[1], cz = a[2] + dz * t - p[2];
      return cx * cx + cy * cy + cz * cz <= r * r;
   }
}
