package com.newuniverse.nusmp.skill.summon.hell;

import com.newuniverse.nusmp.skill.LordOfSummonsSkill;
import com.newuniverse.nusmp.skill.SummonerSkill;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import io.github.manasmods.tensura.util.EnergyHelper;
import java.util.function.BooleanSupplier;
import net.minecraft.core.Holder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.*;
import net.minecraft.world.entity.player.Player;

/** Ties HellRules to Tensura. EP growth uses Tensura's own attributes MAGICULE_GAIN and AURA_GAIN: no mixin, and EP that a player has is never touched. SERVER ONLY. */
public final class HellMode {
    private HellMode() {}
    private static final String KEY = "anime_multiverse_hell_mode";
    private static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "hell_mode");
    private static BooleanSupplier on = () -> true;

    /** Call once at mod start. enabled = the setting summoner.hellMode. */
    public static void register(BooleanSupplier enabled) {
        on = enabled;
        SkillEvents.SKILL_MASTERY.register((inst, who, now) -> {          // every way to gain mastery of this skill passes here, MasteryBoost too
            double old = inst.getMastery();
            if (on.getAsBoolean() && who instanceof ServerPlayer p && isSummoner(inst) && old >= 0 && now.get() > old) now.set(old + (now.get() - old) * HellRules.growth(state(p, inst).level()));
            return EventResult.pass();
        });
    }
    public static boolean isSummoner(ManasSkillInstance i) { return i != null && i.getSkill() instanceof SummonerSkill; }

    /** Saved on the player, not in the skill: it stays after death and when the Unique becomes the Ultimate. */
    public static HellRules.State state(ServerPlayer p, ManasSkillInstance inst) {
        CompoundTag all = p.getPersistentData().getCompound(Player.PERSISTED_NBT_TAG), t = all.getCompound(KEY);
        if (t.getInt("level") > 0) return new HellRules.State(t.getInt("level"), t.getDouble("points"));
        double m = isSummoner(inst) ? Math.max(0, inst.getMastery()) / Math.max(1, inst.getMaxMastery()) : 0; HellRules.State s = new HellRules.State(HellRules.startLevel(m, inst != null && inst.getSkill() instanceof LordOfSummonsSkill), 0); save(p, s); return s;
    }
    /** Admin: sets the Hell level of a player (points back to 0). */
    public static void setLevel(ServerPlayer p, int level) { save(p, new HellRules.State(Math.max(1, Math.min(1_000_000, level)), 0)); }

    private static void save(ServerPlayer p, HellRules.State s) {
        CompoundTag root = p.getPersistentData(), all = root.getCompound(Player.PERSISTED_NBT_TAG), t = new CompoundTag(); t.putInt("level", s.level()); t.putDouble("points", s.points()); all.put(KEY, t); root.put(Player.PERSISTED_NBT_TAG, all);
    }

    /** Once a second for every player, and at login: inst = the Summoner skill the player has, or null. Without the skill (or with the setting off) growth is normal again. */
    public static void refresh(ServerPlayer p, ManasSkillInstance inst) {
        double f = on.getAsBoolean() && isSummoner(inst) && inst.getMastery() >= 0 ? HellRules.growth(state(p, inst).level()) - 1 : 0; put(p, TensuraAttributes.MAGICULE_GAIN, f); put(p, TensuraAttributes.AURA_GAIN, f);
    }
    private static void put(LivingEntity e, Holder<Attribute> a, double f) {
        AttributeInstance i = e.getAttribute(a); if (i == null) return; AttributeModifier had = i.getModifier(ID);
        if (had == null ? f == 0 : had.amount() == f) return; i.removeModifier(ID); if (f != 0) i.addTransientModifier(new AttributeModifier(ID, f, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    /** A foe fell by the player or one of the followers. Returns the number of levels gained, for the message. Not for players, own creatures and mobs from spawners. */
    public static int killed(ServerPlayer p, ManasSkillInstance inst, LivingEntity foe, boolean boss) {
        if (!on.getAsBoolean() || !isSummoner(inst) || foe instanceof Player) return 0;
        HellRules.State a = state(p, inst), b = HellRules.add(a, HellRules.points(EnergyHelper.getMaxEP(foe), EnergyHelper.getMaxEP(p), boss)); save(p, b); if (b.level() != a.level()) refresh(p, inst); return b.level() - a.level();
    }
    /** Goes into the hit and the health of every follower, before BalanceLaw.cap. */
    public static double power(ServerPlayer p, ManasSkillInstance inst) { return on.getAsBoolean() && isSummoner(inst) ? HellRules.power(state(p, inst).level()) : 1; }
}
