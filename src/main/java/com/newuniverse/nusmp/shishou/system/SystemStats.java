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

    public static final int MAX_LINES = 18;

    private static String compact(double v) { return SystemGate.compact(v); }

    private static String pair(String label, double cur, double max) { return SystemGate.pair(label, cur, max); }

    public static List<String> lines(ServerPlayer p, int shinsoPct) {
        List<String> out = new ArrayList<>();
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
        out.add("Damage dealt: " + compact(p.getStats().getValue(Stats.CUSTOM.get(Stats.DAMAGE_DEALT)) / 10.0));
        return out;
    }
}
