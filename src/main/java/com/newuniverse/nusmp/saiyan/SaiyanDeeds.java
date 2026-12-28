package com.newuniverse.nusmp.saiyan;

import com.mojang.logging.LogUtils;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slf4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: what the tree's steps ask for, and the counting. Counters live in the current race instance's tag (saved and synced with the race, so the evolution screen shows them), as for {@link SaiyanBlood}.
 * Cost: per damage or death event a player check first; a race lookup and at most a few tag writes. No ticking, no world scans.
 */
public final class SaiyanDeeds {
    private SaiyanDeeds() {}

    private static final Logger LOG = LogUtils.getLogger();
    /** A "strong" foe: at least this share of the player's maximum health (shortcut: health only, use EP if it proves too easy). */
    static final double STRONG_SHARE = 0.75;
    static final long LONG_FIGHT_TICKS = 1200L;
    private static final String NEAR_AT = "nusmp_sy_near_at", FIGHT = "nusmp_sy_fight_", TOUCHED = "nusmp_sy_touched_";

    public static void register(IEventBus bus) {
        bus.addListener(SaiyanDeeds::onDeath);
        bus.addListener(SaiyanDeeds::onDamaged);
    }

    public static boolean strong(double foeMaxHealth, double playerMaxHealth) { return foeMaxHealth >= SaiyanBloodRules.WORTHY_HEALTH && foeMaxHealth >= playerMaxHealth * STRONG_SHARE; }

    /** The needs to evolve INTO this step, with weights adding up to 100. */
    public static Map<EvolutionRequirement, Float> requirements(SaiyanTree.Node n) {
        Map<EvolutionRequirement, Float> out = new LinkedHashMap<>();
        float ep = n.awaken() ? (n.deed() == null ? 50.0F : 30.0F) : (n.deed() == null ? 100.0F : 50.0F);
        out.put(new EvolutionRequirement.EPRequirement(SaiyanTreeConfig.get().stats(n).epRequirement), ep);
        if (n.awaken()) out.put(new EvolutionRequirement.AwakenRequirement(), n.deed() == null ? 50.0F : 40.0F);
        if (n.deed() != null) out.put(new Need(n.deed(), n.need()), 100.0F - ep - (n.awaken() ? 40.0F : 0.0F));
        return out;
    }

    private static final class Need extends EvolutionRequirement {
        private final SaiyanTree.Deed deed;
        private final int need;

        Need(SaiyanTree.Deed deed, int need) {
            this.deed = deed;
            this.need = need;
        }

        private int have(ManasRaceInstance inst, LivingEntity entity) {
            if (entity instanceof Player p && (deed == SaiyanTree.Deed.SSJ3 || deed == SaiyanTree.Deed.RITUAL)) {
                SaiyanState s = SaiyanStore.peek(p);
                if (s != null && deed == SaiyanTree.Deed.SSJ3 && s.mastery("super_saiyan_3") >= 1.0) return need;
                if (s != null && deed == SaiyanTree.Deed.RITUAL && s.flags.contains(SaiyanRaceRules.RITUAL_FLAG)) return need;
            }
            CompoundTag t = inst == null ? null : inst.getTag();
            return t == null ? 0 : Math.min(need, t.getInt(deed.tag));
        }

        @Override
        public float getProgress(ManasRaceInstance inst, LivingEntity entity) { return (float) SaiyanBloodRules.share(have(inst, entity), need); }

        @Override
        public Component getRequirementComponent(ManasRaceInstance inst, LivingEntity entity) { return Component.translatableWithFallback(deed.lang(), deed.text, have(inst, entity), need); }
    }

    /** What {@code n} asks, in words, with how much of it this player has done. */
    static String progress(ServerPlayer p, SaiyanTree.Node n) { return new Need(n.deed(), n.need()).getRequirementComponent(race(p), p).getString(); }

    static void onDamaged(LivingDamageEvent.Post e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (e.getSource().getEntity() instanceof ServerPlayer p && victim instanceof Enemy) {
            CompoundTag d = victim.getPersistentData();
            String key = FIGHT + p.getStringUUID();
            if (!d.contains(key)) d.putLong(key, p.level().getGameTime());
        }
        if (victim instanceof ServerPlayer p) {
            if (e.getSource().getEntity() instanceof LivingEntity foe && foe != p) foe.getPersistentData().putBoolean(TOUCHED + p.getStringUUID(), true);
            if (SaiyanBloodRules.nearDeath(p.getHealth(), p.getMaxHealth())) near(p);
        }
    }

    private static void near(ServerPlayer p) {
        ManasRaceInstance inst = race(p);
        if (inst == null) return;
        CompoundTag t = inst.getOrCreateTag();
        long now = p.level().getGameTime();
        if (!SaiyanBloodRules.nearGapOver(now, t.contains(NEAR_AT) ? t.getLong(NEAR_AT) : -1L)) return;
        t.putLong(NEAR_AT, now);
        add(inst, SaiyanTree.Deed.NEAR, 1);
        add(inst, SaiyanTree.Deed.RAGE, 1);
    }

    static void onDeath(LivingDeathEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide) return;
        // a companion that falls to a monster: its owner's rage
        if (v instanceof OwnableEntity pet && e.getSource().getEntity() instanceof Enemy && pet.getOwner() instanceof ServerPlayer owner) add(race(owner), SaiyanTree.Deed.RAGE, 3);
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || v == p || !SaiyanBloodRules.worthyKill(v instanceof Enemy, v.getMaxHealth(), v instanceof Player)) return;
        ManasRaceInstance inst = race(p);
        if (inst == null) return;
        if (v instanceof Mob m && protecting(p, m.getTarget())) add(inst, SaiyanTree.Deed.FRIEND, 1);
        if (!strong(v.getMaxHealth(), p.getMaxHealth())) return;
        CompoundTag d = v.getPersistentData();
        String me = p.getStringUUID();
        add(inst, SaiyanTree.Deed.STRONG, 1);
        if (d.contains(FIGHT + me) && p.level().getGameTime() - d.getLong(FIGHT + me) >= LONG_FIGHT_TICKS) add(inst, SaiyanTree.Deed.LONG, 1);
        if (!d.getBoolean(TOUCHED + me)) add(inst, SaiyanTree.Deed.CLEAN, 1);
        if (SaiyanBloodRules.nearDeath(p.getHealth(), p.getMaxHealth())) add(inst, SaiyanTree.Deed.EGO, 1);
    }

    /** The foe was after another player or a tamed animal. */
    private static boolean protecting(ServerPlayer p, LivingEntity target) {
        return target != null && target != p && (target instanceof Player || target instanceof TamableAnimal a && a.isTame());
    }

    /** The race instance if the player is a Human (the Half-Saiyan's way in) or in the tree; else null. */
    private static ManasRaceInstance race(ServerPlayer p) {
        try {
            ManasRaceInstance inst = RaceAPI.getRaceFrom(p).getRace().orElse(null);
            if (inst == null) return null;
            String id = String.valueOf(inst.getRaceId());
            return id.equals("tensura:human") || SaiyanTree.isSaiyanRace(id) ? inst : null;
        } catch (RuntimeException | LinkageError ex) {
            LOG.warn("Saiyan tree: the race of {} could not be read ({})", p.getGameProfile().getName(), ex.toString());
            return null;
        }
    }

    private static void add(ManasRaceInstance inst, SaiyanTree.Deed deed, int by) {
        if (inst == null) return;
        CompoundTag t = inst.getOrCreateTag();
        int have = t.getInt(deed.tag), now = Math.min(SaiyanBloodRules.COUNT_CAP, have + by);
        if (now == have) return;
        t.putInt(deed.tag, now);
        inst.markDirty();
    }

    /** Admin: fills every deed of the player's current race (also the Human to Saiyan ones). False if the player is neither Human nor Saiyan. */
    public static boolean fill(ServerPlayer p) {
        ManasRaceInstance inst = race(p);
        if (inst == null) return false;
        for (SaiyanTree.Deed d : SaiyanTree.Deed.values()) add(inst, d, 100);
        CompoundTag t = inst.getOrCreateTag();
        t.putInt(SaiyanBloodRules.TAG_KILLS, SaiyanBloodRules.COUNT_CAP);
        t.putInt(SaiyanBloodRules.TAG_NEAR, SaiyanBloodRules.COUNT_CAP);
        inst.markDirty();
        return true;
    }
}
