package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.avatar.cast.SimulatedPlayerCaster;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.player.PlayerDestroyItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.item.ItemTossEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingUseTotemEvent;

import java.util.UUID;

/** The exam's rules for blows: only the two of a pair can hurt each other, only while their duel runs, and nobody goes under one point of health. No totem is used up, nothing is dropped. */
final class ExamGuard {
    private ExamGuard() {}

    static void register(IEventBus bus) {
        bus.addListener(EventPriority.HIGHEST, ExamGuard::onIncoming);
        bus.addListener(EventPriority.LOWEST, ExamGuard::onDamage);
        bus.addListener(EventPriority.HIGHEST, ExamGuard::onDeath);
        bus.addListener(EventPriority.HIGHEST, ExamGuard::onTotem);
        bus.addListener(EventPriority.HIGHEST, ExamGuard::onToss);
        bus.addListener(EventPriority.HIGHEST, ExamGuard::onUse);
        bus.addListener((ArmorHurtEvent e) -> { if (ExamDuel.of(e.getEntity().getUUID()) != null) e.setCanceled(true); });
        bus.addListener((PlayerDestroyItemEvent e) -> { ExamDuel d = ExamDuel.of(e.getEntity().getUUID()); if (d != null && !e.getOriginal().isEmpty()) d.broken.add(e.getOriginal().copyWithCount(1)); });
    }

    /** {@code /kill} and the void: those are no blows, they always count. */
    private static boolean real(DamageSource s) { return s.is(DamageTypes.GENERIC_KILL) || s.is(DamageTypes.FELL_OUT_OF_WORLD); }

    private static boolean inside(LivingEntity e) { return e instanceof ExamRivalEntity || e instanceof ServerPlayer && ExamDirector.inside(e.getUUID()); }

    /** Whose blow it is: a rival's body double strikes for the rival, a summoned helper for its owner. */
    static UUID striker(Entity by) {
        if (by == null) return null;
        if (by instanceof SimulatedPlayerCaster c) return c.avatarId();
        if (by instanceof OwnableEntity o && o.getOwnerUUID() != null) return o.getOwnerUUID();
        return by.getUUID();
    }

    static void onIncoming(LivingIncomingDamageEvent e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide || real(e.getSource())) return;
        Entity by = e.getSource().getEntity();
        if (victim instanceof ExamRivalEntity r && r.job() == ExamRivalEntity.Job.WALL) {
            if (!r.foe().equals(striker(by))) e.setCanceled(true);
            victim.invulnerableTime = 0;                                              // every part of a spell counts
            return;
        }
        if (inside(victim)) {
            ExamDuel d = ExamDuel.of(victim.getUUID());
            UUID other = d == null ? null : victim instanceof ExamRivalEntity ? d.player : d.rival.getUUID();
            if (d == null || !ExamRules.mayHurt(victim.getUUID(), other, striker(by), d.fighting())) e.setCanceled(true);
        } else if (by instanceof SimulatedPlayerCaster c && ExamDuel.of(c.avatarId()) != null || by instanceof ExamRivalEntity) e.setCanceled(true);
    }

    static void onDamage(LivingDamageEvent.Pre e) {
        LivingEntity victim = e.getEntity();
        if (victim.level().isClientSide) return;
        if (victim instanceof ExamRivalEntity r && r.job() == ExamRivalEntity.Job.WALL) {
            ExamDirector.wallHit(r, e.getNewDamage());
            e.setNewDamage(0f);
        } else if (ExamDuel.of(victim.getUUID()) != null) e.setNewDamage(ExamRules.clamp(e.getNewDamage(), victim.getHealth(), victim.getAbsorptionAmount()));
    }

    /** Something that does not go through a blow (a drained soul, another mod) would kill: it leaves one point, and the duel sees it. {@code /kill} kills. */
    static void onDeath(LivingDeathEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !ExamDirector.inside(p.getUUID())) return;
        if (real(e.getSource())) { ExamDirector.dead(p); return; }
        e.setCanceled(true);
        p.setHealth(1f);
    }

    static void onTotem(LivingUseTotemEvent e) { if (inside(e.getEntity()) && !real(e.getSource())) e.setCanceled(true); }

    /** The pot of the seed. */
    static void onUse(PlayerInteractEvent.RightClickBlock e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !(ExamDirector.task(p.getUUID()) instanceof ExamTask.Growing g) || !g.pot.equals(e.getPos())) return;
        if (e.getHand() == InteractionHand.MAIN_HAND) g.use();
        e.setCanceled(true);
        e.setCancellationResult(InteractionResult.CONSUME);
    }

    static void onToss(ItemTossEvent e) {
        if (!(e.getPlayer() instanceof ServerPlayer p) || !ExamDirector.inside(p.getUUID()) || e.isCanceled()) return;
        var stack = e.getEntity().getItem().copy();
        p.getInventory().add(stack);
        if (stack.isEmpty()) e.setCanceled(true); else e.getEntity().setItem(stack);          // no room: the rest falls like anywhere else, and the player can pick it up
        p.inventoryMenu.sendAllDataToRemote();
    }
}
