package com.newuniverse.nusmp.blackcat;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.saiyan.SaiyanBloodRules;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.race.template.EvolutionRequirement;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import org.slf4j.Logger;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: what each evolution of the line asks for. The counters live in the race instance's tag (saved and synced with the race, so the evolution screen shows them), as for {@code SaiyanBlood}, whose
 * pure rules (worthy kill, edge of death, the gap between two counted survivals) are reused. Cost: per damage or death event, a player check and a tag check before anything else.
 */
public final class BlackCatDeeds {
    private BlackCatDeeds() {}

    private static final Logger LOG = LogUtils.getLogger();
    public static final String KILLS = "nusmp_bc_kills", WICKED = "nusmp_bc_wicked", EDGE = "nusmp_bc_edge", EDGE_AT = "nusmp_bc_edge_at";
    /** On a wicked foe: the one player who hurt it, or "" once a second one did. */
    private static final String HURT_BY = "nusmp_bc_hurt_by";
    public static final TagKey<EntityType<?>> WICKED_FOES = TagKey.create(Registries.ENTITY_TYPE, ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "wicked_foes"));

    private static boolean fast(LivingEntity e) {
        return e != null && !e.level().isClientSide && NUGameRules.blackCatFastEvolve(e.level());
    }

    /** The needs to evolve INTO this step (Tensura asks the target race). */
    public static Map<EvolutionRequirement, Float> requirements(int step, LivingEntity entity) {
        BlackCatConfig c = BlackCatConfig.get();
        boolean fast = fast(entity);
        Map<EvolutionRequirement, Float> out = new LinkedHashMap<>();
        if (!c.enabled) {
            out.put(new Deed("nusmp_bc_closed", 1, "closed", "This race is turned off on this server (%s / %s)"), 100.0F);
        } else if (step == 1) {
            out.put(new EvolutionRequirement.EPRequirement(1.0), 100.0F);          // from Tensura's Beastfolk: free
        } else if (step == 2) {
            int kills = BlackCatRules.need(c.tigerKills, fast), wicked = BlackCatRules.need(c.tigerWicked, fast);
            out.put(new EvolutionRequirement.EPRequirement(fast ? c.tigerEp / 10 : c.tigerEp), 40.0F);
            if (kills > 0) out.put(new Deed(KILLS, kills, "kills", "Worthy foes beaten: %s / %s"), 30.0F);
            if (wicked > 0) out.put(new Deed(WICKED, wicked, "wicked", "Wicked foes beaten alone: %s / %s"), 30.0F);
        } else {
            int edge = BlackCatRules.need(c.celestialNearDeath, fast);
            out.put(new EvolutionRequirement.EPRequirement(fast ? c.celestialEp / 10 : c.celestialEp), 40.0F);
            if (edge > 0) out.put(new Deed(EDGE, edge, "edge", "Edge-of-death survivals: %s / %s"), 30.0F);
            out.put(new EvolutionRequirement.AwakenRequirement(), 30.0F);
        }
        // Tensura adds the weights up to 100, so a switched-off deed hands its share to the EP need
        float sum = 0;
        for (float w : out.values()) sum += w;
        if (sum < 100.0F) out.merge(out.keySet().iterator().next(), 100.0F - sum, Float::sum);
        return out;
    }

    private static final class Deed extends EvolutionRequirement {
        private final String key, lang, fallback;
        private final int need;

        Deed(String key, int need, String lang, String fallback) {
            this.key = key;
            this.need = need;
            this.lang = "anime_multiverse.blackcat.need." + lang;
            this.fallback = fallback;
        }

        private int have(ManasRaceInstance inst) {
            CompoundTag t = inst == null ? null : inst.getTag();
            return t == null ? 0 : t.getInt(key);
        }

        @Override
        public float getProgress(ManasRaceInstance inst, LivingEntity entity) { return (float) SaiyanBloodRules.share(have(inst), need); }

        @Override
        public Component getRequirementComponent(ManasRaceInstance inst, LivingEntity entity) { return Component.translatableWithFallback(lang, fallback, have(inst), need); }
    }

    static void onDamaged(LivingDamageEvent.Post e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (e.getSource().getEntity() instanceof ServerPlayer p && victim.getType().is(WICKED_FOES)) {
            CompoundTag d = victim.getPersistentData();
            String me = p.getStringUUID();
            if (!d.contains(HURT_BY)) d.putString(HURT_BY, me);
            else if (!d.getString(HURT_BY).equals(me)) d.putString(HURT_BY, "");
        }
        if (victim instanceof ServerPlayer p && SaiyanBloodRules.nearDeath(p.getHealth(), p.getMaxHealth())) count(p, 2, EDGE, BlackCatBond.deeds(p), p.level().getGameTime());
    }

    static void onDeath(LivingDeathEvent e) {
        if (!(e.getSource().getEntity() instanceof ServerPlayer p) || e.getEntity() == p) return;
        LivingEntity v = e.getEntity();
        if (SaiyanBloodRules.worthyKill(v instanceof Enemy, v.getMaxHealth(), v instanceof Player)) count(p, 1, KILLS, BlackCatBond.deeds(p), -1L);
        CompoundTag d = v.getPersistentData();
        boolean helped = d.contains(HURT_BY) && !d.getString(HURT_BY).equals(p.getStringUUID());
        if (BlackCatRules.soloWickedKill(v.getType().is(WICKED_FOES), v.getMaxHealth(), BlackCatConfig.get().wickedMinHealth, helped)) count(p, 1, WICKED, BlackCatBond.deeds(p), -1L);
    }

    /** Adds to a counter if the player is at that step; {@code now >= 0} also enforces the gap between two counted survivals. Returns false if not counted. */
    static boolean count(ServerPlayer p, int step, String key, int by, long now) {
        try {
            ManasRaceInstance inst = RaceAPI.getRaceFrom(p).getRace().orElse(null);
            if (inst == null || !BlackCatRaces.id(step).equals(inst.getRaceId())) return false;
            CompoundTag t = inst.getOrCreateTag();
            if (now >= 0) {
                if (!SaiyanBloodRules.nearGapOver(now, t.contains(EDGE_AT) ? t.getLong(EDGE_AT) : -1L)) return false;
                t.putLong(EDGE_AT, now);
            }
            t.putInt(key, Math.min(SaiyanBloodRules.COUNT_CAP, Math.max(0, t.getInt(key) + by)));
            inst.markDirty();
            return true;
        } catch (RuntimeException | LinkageError ex) {
            LOG.warn("Black Cat: a deed of {} was not counted ({})", p.getGameProfile().getName(), ex.toString());
            return false;
        }
    }
}
