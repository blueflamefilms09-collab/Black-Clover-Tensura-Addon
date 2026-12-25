package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.skill.hchh.HeatRules;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.Level;

/** The heat bar of one player: kept on the player, drifting back once a second, with the light penalties of the outer zones. It never kills. */
public final class HchhHeat {
    private HchhHeat() {}

    private static final String HEAT = "nusmp_hchh_heat";

    public static float get(ServerPlayer p) { return p.getPersistentData().getFloat(HEAT); }

    public static void set(ServerPlayer p, float v) {
        p.getPersistentData().putFloat(HEAT, HeatRules.clamp(v));
        show(p);
    }

    static void add(ServerPlayer p, int side, float amount) { set(p, HeatRules.push(get(p), side, amount)); }

    static void clear(ServerPlayer p) { p.getPersistentData().remove(HEAT); }

    /** The number the screen shows rides the skill's own tag; written only when it moves by 5 or reaches the middle. */
    private static void show(ServerPlayer p) {
        var i = HalfColdHalfHotSkill.of(p);
        if (i == null) return;
        int now = Math.round(get(p)), was = i.getOrCreateTag().getInt("HchhHeat");
        if (Math.abs(now - was) < 5 && !(now == 0 && was != 0)) return;
        i.getOrCreateTag().putInt("HchhHeat", now);
        i.markDirty();
        io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p).markDirty();   // without this the screen only learns the heat at the next cast
    }

    /** Once a second. */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % 20 != 0 || !p.getPersistentData().contains(HEAT) || HalfColdHalfHotSkill.of(p) == null) return;
        var level = p.level();
        boolean wet = p.isInWaterOrRain();
        float temp = level.getBiome(p.blockPosition()).value().getBaseTemperature();
        float rest = level.dimension() == Level.NETHER || temp >= 1.5f ? 20 : temp <= 0.15f ? -20 : 0;
        float h = HeatRules.drift(get(p), rest, wet ? 9 : 3);
        set(p, h);
        if (!level.getGameRules().getBoolean(NUGameRules.HCHH_HEAT_PENALTY) || p.isCreative() || p.isSpectator()) return;
        int zone = HeatRules.zone(h);
        if (zone < HeatRules.COLD) return;
        boolean limit = zone == HeatRules.LIMIT;
        if (h < 0) {
            p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, limit ? 1 : 0, false, false));
            if (limit) p.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 30, 0, false, false));
        } else {
            p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 30, limit ? 1 : 0, false, false));
            if (limit) p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, false, false));
        }
        if (limit && p.tickCount % 60 == 0 && p.getHealth() > 1f) p.setHealth(Math.max(1f, p.getHealth() - 1f));
    }
}
