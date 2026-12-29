package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.particle.fx.Fx;
import com.newuniverse.nusmp.particle.fx.FxTone;
import com.newuniverse.nusmp.particle.fx.ThemeKey;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.VanillaGameEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the traits of the line (owner's numbers, all in {@link BlackCatConfig}), decided on the server. The pounce's push itself is done by the player's own client (movement is the client's), told the
 * number in {@link BlackCatLook.Step}. Cost: per player on the line one check every 2 s (night eyes, ki body), a crouch counter, and Hunter's Nose at most 16 mobs with one packet each, once per wait.
 */
final class BlackCatTraits {
    private BlackCatTraits() {}

    static final String EDGE_AT = "nusmp_bc_deaths_edge";
    private static final ResourceLocation KI = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "black_cat_ki_body");
    private static final int NOSE_CAP = 16;
    private static final ThemeKey SPARKS = ThemeKey.of("relic.element.storm");

    private static final class State {
        int crouch;
        long noseAt, clearAt, pounceAt;
        final List<Entity> lit = new ArrayList<>();
    }

    private static final Map<UUID, State> STATES = new HashMap<>();

    static void register(IEventBus bus) {
        bus.addListener(BlackCatTraits::tick);
        bus.addListener(BlackCatTraits::fall);
        bus.addListener(BlackCatTraits::quiet);
        bus.addListener(BlackCatTraits::damage);
        bus.addListener(EventPriority.HIGH, BlackCatTraits::death);
        bus.addListener(BlackCatTraits::jump);
        bus.addListener(BlackCatBond::taken);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> STATES.remove(e.getEntity().getUUID()));
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> STATES.remove(e.getEntity().getUUID()));
    }

    /** The player's step while traits are on, else 0. */
    static int step(Entity e) {
        return e instanceof ServerPlayer p && BlackCatConfig.get().traits && BlackCatConfig.get().enabled ? BlackCat.stepOf(p) : 0;
    }

    /** Admin: Hunter's Nose and Death's Edge are ready again. */
    static void ready(ServerPlayer p) {
        p.getPersistentData().remove(EDGE_AT);
        STATES.remove(p.getUUID());
    }

    private static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        State s = STATES.get(p.getUUID());
        long now = p.level().getGameTime();
        if (s != null && !s.lit.isEmpty() && now >= s.clearAt) {
            for (Entity m : s.lit) if (m.isAlive()) glow(p, m, false);
            s.lit.clear();
        }
        if (p.tickCount % 40 == 0) upkeep(p);
        if (!p.isShiftKeyDown()) { if (s != null) s.crouch = 0; return; }
        if (s == null) STATES.put(p.getUUID(), s = new State());
        if (++s.crouch != 40) return;
        BlackCatConfig c = BlackCatConfig.get();
        double wait = c.noseWaitSeconds * 20 * (c.sharedSkills && BlackCatBond.active(p) ? c.sharedNoseWait : 1);
        if (c.noseRange <= 0 || !BlackCatRules.ready(now, s.noseAt, (long) wait) || step(p) < 1) return;
        double range = Math.min(c.noseRange, 32);
        List<LivingEntity> found = p.level().getEntitiesOfClass(LivingEntity.class, p.getBoundingBox().inflate(range), m -> m instanceof Enemy && m.isAlive() && m.distanceToSqr(p) <= range * range);
        if (found.isEmpty()) return;
        s.noseAt = now;
        s.clearAt = now + c.noseGlowSeconds * 20L;
        for (LivingEntity m : found.subList(0, Math.min(NOSE_CAP, found.size()))) { glow(p, m, true); s.lit.add(m); }
    }

    /** The glow is sent to this one player only: the entity's own flag byte with the glow bit added, and the real byte again afterwards. */
    private static void glow(ServerPlayer p, Entity m, boolean on) {
        byte flags = 0;
        var values = m.getEntityData().getNonDefaultValues();
        if (values != null) for (var v : values) if (v.id() == 0 && v.value() instanceof Byte b) flags = b;
        if (on) flags |= 0x40;
        p.connection.send(new ClientboundSetEntityDataPacket(m.getId(), List.of(new SynchedEntityData.DataValue<>(0, EntityDataSerializers.BYTE, flags))));
    }

    private static void upkeep(ServerPlayer p) {
        int step = step(p);
        if (step > 0) {                                               // advancements: once each, and the ranks below too: a rank passed between two looks (or set by an admin) would lock the quest page
            for (int i = 1; i <= step; i++) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(p, "blackcat.step", String.valueOf(i));
            for (int i = 1, rank = BlackCat.rankOf(p); i <= rank; i++) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(p, "blackcat.rank", String.valueOf(i));
            if (BlackCatBond.active(p)) com.newuniverse.nusmp.quests.NusmpEvents.fireOnce(p, "blackcat.bond", null);
        }
        BlackCatConfig c = BlackCatConfig.get();
        AttributeInstance regen = p.getAttribute(TensuraAttributes.AURA_REGENERATION_MULTIPLIER);
        if (regen != null) {
            double bonus = (step > 0 ? c.kiBody : 0) + (c.sharedSkills && BlackCatBond.active(p) ? c.sharedRegen : 0);
            if (bonus > 0) regen.addOrUpdateTransientModifier(new AttributeModifier(KI, bonus, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else if (regen.getModifier(KI) != null) regen.removeModifier(KI);
        }
        // 15 s at a time, so it never reaches the last 10 s where night vision flickers
        if (step > 0 && c.nightEyes && p.level().getMaxLocalRawBrightness(p.blockPosition()) <= 7) p.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 300, 0, true, false, false));
    }

    private static void fall(LivingFallEvent e) {
        if (step(e.getEntity()) > 0) e.setDamageMultiplier(e.getDamageMultiplier() * (float) Math.max(0, 1 - BlackCatConfig.get().fallReduction));
    }

    private static void quiet(VanillaGameEvent e) {
        var h = e.getVanillaEvent();
        if ((h.is(GameEvent.STEP) || h.is(GameEvent.HIT_GROUND)) && step(e.getCause()) > 0) e.setCanceled(true);
    }

    private static void damage(LivingIncomingDamageEvent e) {
        BlackCatConfig c = BlackCatConfig.get();
        var source = e.getSource();
        if (source.is(DamageTypeTags.IS_LIGHTNING)) {
            int step = step(e.getEntity());
            if (step == 3 && c.lightningImmune) { e.setCanceled(true); return; }
            if (step >= 2) e.setAmount(e.getAmount() * (float) Math.max(0, 1 - c.stormHide));
        }
        // melee only: the player is the direct cause and it is a plain attack, so no spell, arrow or bolt
        if (e.getEntity() instanceof ServerPlayer hurt && BlackCatArts.dodge(hurt, source, e.getAmount())) { e.setCanceled(true); return; }
        if (e.getEntity() instanceof ServerPlayer hurt) e.setAmount(BlackCatBond.armour(hurt, e.getAmount()));
        if (!source.is(DamageTypes.PLAYER_ATTACK) || !(source.getDirectEntity() instanceof ServerPlayer p)) return;
        e.setAmount(BlackCatBond.melee(p, e.getEntity(), e.getAmount()));          // the bond does not depend on the traits switch
        e.setAmount(BlackCatArts.strike(p, e.getEntity(), e.getAmount()));
        float charge = BlackCatArts.discharge(p, e.getEntity());
        traits(e, p, c);
        if (charge > 0) e.setAmount(e.getAmount() + charge);
    }

    /** The step's own bonuses on a melee hit. */
    private static void traits(LivingIncomingDamageEvent e, ServerPlayer p, BlackCatConfig c) {
        int step = step(p);
        if (step == 0) return;
        State s = STATES.get(p.getUUID());
        long now = p.level().getGameTime();
        if (step >= 2 && s != null && s.pounceAt > 0 && p.onGround()) {
            if (now - s.pounceAt <= 60) e.setAmount(e.getAmount() * (float) (1 + c.pounceDamage));
            s.pounceAt = 0;
        }
        if (BlackCatAwakening.active(p)) { e.setAmount(BlackCatAwakening.melee(p, e.getEntity(), e.getAmount())); return; }   // replaces the chance proc while on
        int oneIn = step == 1 ? c.sparkOneIn : c.boltOneIn;
        double extra = oneIn > 0 ? BlackCatRules.lightning(step, p.getRandom().nextInt(oneIn), c.sparkDamage, c.boltDamage) : 0;
        if (extra > 0) {
            e.setAmount(e.getAmount() + (float) extra);
            LivingEntity t = e.getEntity();
            Fx.send(t.level(), SPARKS, FxTone.DARK, t.getX(), t.getY(0.6), t.getZ(), step == 1 ? 8 : 16, 0.3, 0.08);
        }
    }

    private static void jump(LivingEvent.LivingJumpEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isSprinting() || step(p) < 2) return;
        STATES.computeIfAbsent(p.getUUID(), k -> new State()).pounceAt = p.level().getGameTime();
    }

    private static void death(LivingDeathEvent e) {
        if (step(e.getEntity()) != 3 || e.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        ServerPlayer p = (ServerPlayer) e.getEntity();
        int wait = BlackCatConfig.get().deathsEdgeWaitSeconds;
        long now = p.level().getGameTime();
        if (wait <= 0 || !BlackCatRules.ready(now, p.getPersistentData().getLong(EDGE_AT), wait * 20L)) return;
        p.getPersistentData().putLong(EDGE_AT, now);
        e.setCanceled(true);
        p.setHealth(1);
        p.invulnerableTime = 20;
        p.displayClientMessage(net.minecraft.network.chat.Component.translatable("anime_multiverse.black_cat.deaths_edge"), true);
        com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "blackcat.deaths_edge");
    }
}
