package com.newuniverse.nusmp.multiverse;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * 7.24.0: what a social class gives and costs, as pure numbers ({@code docs/social_class.md}). Two tables: {@link #OLD} is the 1.11.0 one ({@code class.rework = false}), {@link #BUILT_IN} the
 * owner's of 2026-12-23, which {@code data/anime_multiverse/tower/class_rules.json} may replace. The game side (who counts, attributes, prices) is {@code mana/Heritage}.
 */
public final class ClassRules {
    private ClassRules() {}

    /** One thing a class can change. {@code neutral} = nothing changes: 0 for a share or points that are added, 1 for a multiplier. */
    public enum Effect {
        EP_GAIN("ep_gain", 0, false, true, "%s more EP gained", "%s less EP gained"),
        MASTERY_GAIN("mastery_gain", 0, false, true, "%s more mastery", "%s less mastery"),
        LEARNING_GAIN("learning_gain", 0, false, true, "%s faster skill learning", "%s slower skill learning"),
        REGEN("magicule_and_aura_regen", 0, false, true, "%s more magicule and aura regeneration", "%s less magicule and aura regeneration"),
        HEALTH_SHARE("max_health_share", 0, false, true, "%s more max health", "%s less max health"),
        HEALTH("max_health", 0, true, true, "+%s max health", "-%s max health"),
        SPEED("movement_speed", 0, false, true, "%s faster", "%s slower"),
        ARMOR("armor", 0, true, true, "+%s armor", "-%s armor"),
        LUCK("luck", 0, true, true, "+%s luck", "-%s luck"),
        SPELL_POWER("spell_power", 1, false, true, "spells hit %s harder", "spells hit %s weaker"),
        SPELL_COST("spell_cost", 1, false, false, "spells cost %s more", "spells cost %s less"),
        STARS("stars", 1, false, true, "%s more gold stars", "%s fewer gold stars"),
        HUNGER("hunger_use", 1, false, false, "hungry %s faster", "hungry %s slower"),
        HUB_PRICE("hub_price", 1, false, false, "Hub prices %s higher", "Hub prices %s lower");

        public final String id;
        public final double neutral;
        private final boolean points, moreIsBetter;
        private final String up, down;

        Effect(String id, double neutral, boolean points, boolean moreIsBetter, String up, String down) {
            this.id = id; this.neutral = neutral; this.points = points; this.moreIsBetter = moreIsBetter; this.up = up; this.down = down;
        }

        private static Effect byId(String id) {
            for (Effect e : values()) if (e.id.equals(id)) return e;
            return null;
        }

        /** The smallest and largest value a file may give, and the clamp after {@code class.strengthPercent}: a price or a cost never reaches 0. */
        private double min() { return points ? -100 : neutral - 0.9; }
        private double max() { return points ? 100 : neutral + 5; }

        private String words(double v) {
            double d = Math.abs(v - neutral);
            String n = String.format(Locale.ROOT, "%.1f", points ? d : d * 100).replaceFirst("\\.0$", "");
            return String.format(Locale.ROOT, v > neutral ? up : down, points ? n : n + "%");
        }
    }

    /** What each class changes; an effect that is not listed is neutral. */
    public record Table(Map<SocialClass, Map<Effect, Double>> rows) {
        public double get(SocialClass c, Effect e) { return rows.getOrDefault(c, Map.of()).getOrDefault(e, e.neutral); }

        /** The value with its distance from neutral scaled ({@code class.strengthPercent}: 0 = no effect, 200 = double). */
        public double get(SocialClass c, Effect e, int strengthPercent) {
            double v = e.neutral + (get(c, e) - e.neutral) * strengthPercent / 100.0;
            return Math.max(e.min(), Math.min(e.max(), v));
        }

        /** The good ({@code true}) or the bad side of a class in words, made from the numbers; "none" when there is none. */
        public String describe(SocialClass c, boolean good, int strengthPercent) {
            List<String> out = new ArrayList<>();
            for (Effect e : Effect.values()) {
                double v = get(c, e, strengthPercent);
                if (Math.abs(v - e.neutral) > 1e-9 && v > e.neutral == (good == e.moreIsBetter)) out.add(e.words(v));
            }
            return out.isEmpty() ? "none" : String.join(", ", out);
        }
    }

    public static final Table OLD = new Table(Map.of(
            SocialClass.COMMONER, Map.of(Effect.LEARNING_GAIN, 0.05),
            SocialClass.PEASANT, Map.of(Effect.HEALTH, 4.0, Effect.SPEED, 0.03, Effect.STARS, 1.1, Effect.SPELL_POWER, 0.96, Effect.SPELL_COST, 1.05),
            SocialClass.NOBLE, Map.of(Effect.MASTERY_GAIN, 0.05, Effect.ARMOR, -1.0, Effect.SPELL_POWER, 1.04, Effect.SPELL_COST, 0.97),
            SocialClass.ROYALTY, Map.of(Effect.LUCK, 1.0, Effect.HEALTH, -2.0, Effect.SPELL_COST, 0.95, Effect.STARS, 0.9)));

    public static final Table BUILT_IN = new Table(Map.of(
            SocialClass.COMMONER, Map.of(Effect.EP_GAIN, 0.10, Effect.MASTERY_GAIN, 0.10, Effect.LEARNING_GAIN, 0.05, Effect.SPELL_POWER, 0.97),
            SocialClass.PEASANT, Map.of(Effect.HEALTH_SHARE, 0.10, Effect.SPEED, 0.03, Effect.STARS, 1.1, Effect.HUNGER, 0.85, Effect.SPELL_POWER, 0.96, Effect.SPELL_COST, 1.05),
            SocialClass.NOBLE, Map.of(Effect.SPELL_POWER, 1.04, Effect.SPELL_COST, 0.97, Effect.MASTERY_GAIN, 0.05, Effect.REGEN, 0.10, Effect.ARMOR, -1.0, Effect.HUB_PRICE, 1.05),
            SocialClass.ROYALTY, Map.of(Effect.LUCK, 1.0, Effect.SPELL_COST, 0.95, Effect.REGEN, 0.10, Effect.EP_GAIN, 0.03, Effect.HUB_PRICE, 0.95, Effect.HEALTH, -2.0, Effect.STARS, 0.9)));

    private static volatile Table loaded = BUILT_IN;

    /** The table of the data file in use. */
    public static Table loaded() { return loaded; }

    static void install(Table t) { loaded = t; }

    /** Reads the data file. A class the file leaves out keeps its built-in row; anything wrong throws, and the caller keeps the built-in table. */
    public static Table parse(String json) {
        Map<SocialClass, Map<Effect, Double>> rows = new EnumMap<>(BUILT_IN.rows());
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        for (Map.Entry<String, JsonElement> row : root.entrySet()) {
            SocialClass c = SocialClass.byName(row.getKey());
            if (c == null) throw new IllegalArgumentException("unknown class " + row.getKey());
            Map<Effect, Double> m = new EnumMap<>(Effect.class);
            for (Map.Entry<String, JsonElement> v : row.getValue().getAsJsonObject().entrySet()) {
                Effect e = Effect.byId(v.getKey());
                if (e == null) throw new IllegalArgumentException("unknown effect " + v.getKey());
                double d = v.getValue().getAsDouble();
                if (!(d >= e.min() && d <= e.max())) throw new IllegalArgumentException(row.getKey() + "." + e.id + " = " + d + " is outside " + e.min() + " to " + e.max());
                m.put(e, d);
            }
            rows.put(c, m);
        }
        return new Table(Collections.unmodifiableMap(rows));
    }

    /**
     * The exhaustion to leave after a stretch of play when hunger runs at {@code use} of its normal speed (0.85 = 15 % slower): the exhaustion spent since the last sample, every point of food
     * or saturation it already cost included (4 each), is given back in part. Eating, or a bar that did not get worse, changes nothing. It never raises the exhaustion, so the hunger ban holds.
     */
    public static float slowerHunger(int lastFood, float lastSaturation, float lastExhaustion, int food, float saturation, float exhaustion, double use) {
        if (food > lastFood || saturation > lastSaturation || use >= 1.0) return exhaustion;
        double spent = exhaustion - lastExhaustion + 4.0 * (lastFood - food + Math.ceil(lastSaturation - saturation - 1e-3));
        return spent <= 0 ? exhaustion : (float) (exhaustion - spent * (1.0 - use));
    }
}
