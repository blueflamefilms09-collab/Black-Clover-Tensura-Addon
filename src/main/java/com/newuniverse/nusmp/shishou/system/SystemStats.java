package com.newuniverse.nusmp.shishou.system;

import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.ai.attributes.Attributes;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (owner request 5): the Stats page of the System screen: what she reads about the wielder, Tensura first (race, EP, magicule, aura, spiritual), then health, armour, attack and a few Minecraft statistics. Built on the
 * server only when that page is asked for (one short list, at most {@link #MAX_LINES} lines of at most 120 characters, once per page open), so nothing runs per tick. Tensura reads are guarded: a missing capability just
 * leaves its line out.
 */
public final class SystemStats {
    private SystemStats() {}

    public static final int MAX_LINES = 32;
    /** Lane shinso-ui: a line that starts with this is a heading of the Stats page (the wielder block, the sword block), drawn gold. */
    public static final String HEAD = "== ";

    private static String compact(double v) { return SystemGate.compact(v); }

    private static String pair(String label, double cur, double max) { return SystemGate.pair(label, cur, max); }

    /** The three kinds of creature the wielder killed most (the game's own per-kind statistic, one pass over the entity types, only when the page is asked for). */
    private static void hunted(ServerPlayer p, List<String> out) {
        try {
            String[] name = new String[3];
            int[] n = new int[3];
            for (net.minecraft.world.entity.EntityType<?> t : net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE) {
                int k = p.getStats().getValue(Stats.ENTITY_KILLED.get(t));
                if (k <= 0) continue;
                String id = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
                for (int i = 0; i < 3; i++) {
                    if (k > n[i]) { for (int j = 2; j > i; j--) { n[j] = n[j - 1]; name[j] = name[j - 1]; } n[i] = k; name[i] = id; break; }
                }
            }
            for (int i = 0; i < 3 && name[i] != null; i++) out.add("Most hunted " + (i + 1) + ": " + pretty(name[i]) + " x" + n[i]);
        } catch (RuntimeException e) {
            // the statistic is only a nicety: a fault just leaves the lines out
        }
    }

    /** {@code wither_skeleton} becomes {@code Wither Skeleton} */
    static String pretty(String id) {
        StringBuilder b = new StringBuilder();
        for (String w : id.split("_")) { if (w.isEmpty()) continue; if (b.length() > 0) b.append(' '); b.append(Character.toUpperCase(w.charAt(0))).append(w.substring(1)); }
        return b.toString();
    }

    public static List<String> lines(ServerPlayer p, int shinsoPct) {
        List<String> out = new ArrayList<>();
        out.add(HEAD + "You, the wielder ==");
        try {
            String race = RaceAPI.getRaceFrom(p).getRace().map(r -> ((ManasRaceInstance) r).getRaceId().getPath().replace('_', ' ')).orElse("none");
            out.add("Race: " + race);
            IExistence ex = TensuraStorages.getExistenceFrom(p);
            if (ex != null) {
                out.add("Existence points (EP): " + compact(ex.getEP()));
                out.add(pair("Magicule", ex.getMagicule(), EnergyHelper.getMaxMagicule(p)));
                out.add(pair("Aura", ex.getAura(), EnergyHelper.getMaxAura(p)));
                out.add("Spiritual health: " + compact(ex.getSpiritualHealth()));
            }
        } catch (RuntimeException | LinkageError e) {
            out.add("Tensura stats: not readable");
        }
        out.add(pair("Health", p.getHealth(), p.getMaxHealth()));
        out.add("Armour: " + compact(p.getAttributeValue(Attributes.ARMOR)) + "   Attack: " + compact(p.getAttributeValue(Attributes.ATTACK_DAMAGE)));
        out.add("Shinso System mastery: " + shinsoPct + "%");
        out.add("Mobs killed: " + p.getStats().getValue(Stats.CUSTOM.get(Stats.MOB_KILLS)) + "   Deaths: " + p.getStats().getValue(Stats.CUSTOM.get(Stats.DEATHS)));
        out.add("Time played: " + p.getStats().getValue(Stats.CUSTOM.get(Stats.PLAY_TIME)) / 72000 + " h   Walked: " + p.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM)) / 100000 + " km");
        hunted(p, out);
        out.add("Damage dealt: " + compact(p.getStats().getValue(Stats.CUSTOM.get(Stats.DAMAGE_DEALT)) / 10.0));
        sword(p, out);
        return out;
    }

    /** Lane shinso-ui (owner): the sword's own stats under the wielder's: level and progress, mana, durability, rank and stone value, skills open, kills, steps, order. Guarded: no sword data, no block. */
    private static void sword(ServerPlayer p, List<String> out) {
        try {
            if (!com.newuniverse.nusmp.shishou.ShishouData.bound() || p.getServer() == null) return;
            var rec = com.newuniverse.nusmp.shishou.ShishouData.get().record();
            SystemState st = SystemData.get(p.getServer()).state();
            long now = p.level().getGameTime();
            out.add(HEAD + "Shishou, the sword ==");
            out.add("Sword level: " + rec.level() + "   next level " + Math.round(rec.progress() * 100.0) + "%");
            out.add(pair("Sword mana", rec.mana(now), rec.maxMana()));
            out.add("Durability: " + (int) st.durability(now) + " / " + SystemRules.DURABILITY_MAX);
            out.add("Rank " + st.rank() + "   Magic stone value " + compact(st.stone()) + "   Points " + st.points());
            int open = com.newuniverse.nusmp.shishou.ShishouSkill.availableList(rec.level(), rec.learned()).size();
            out.add("Sword skills open: " + open + " / " + com.newuniverse.nusmp.shishou.ShishouSkill.values().length + "   Eaten: " + rec.absorbedCount());
            out.add("Kills: " + rec.kills() + "   Wild kills: " + rec.wildKills() + "   Experience: " + compact(rec.totalExp()));
            out.add("Mana steps: " + rec.manaSteps() + "   Attack steps: " + rec.attackSteps());
            out.add("Pet order: " + rec.petOrder().name().toLowerCase(java.util.Locale.ROOT));
        } catch (RuntimeException | LinkageError e) {
            // the sword block is a nicety: a fault just leaves it out
        }
    }
}
