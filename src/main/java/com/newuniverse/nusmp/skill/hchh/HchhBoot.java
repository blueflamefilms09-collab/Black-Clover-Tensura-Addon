package com.newuniverse.nusmp.skill.hchh;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.HalfColdHalfHotSkill;
import com.newuniverse.nusmp.skill.HchhHeat;
import com.newuniverse.nusmp.skill.HchhIce;
import com.newuniverse.nusmp.skill.HchhMoves;
import com.newuniverse.nusmp.skill.NUSkills;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** The one entry point of Half-Cold Half-Hot: ticks, the ice's protection, {@code /shoto heat|melt|info} (permission 2) and the self-test. */
public final class HchhBoot {
    private HchhBoot() {}

    private static boolean done;

    private static void gone(ServerPlayer p) {
        HchhMoves.forget(p.getUUID());
        HchhIce.melt(p.server, p.getUUID(), p.level().dimension(), p.blockPosition(), -1);
    }

    public static synchronized void init(net.neoforged.bus.api.IEventBus modBus) {
        if (done) return;
        done = true;
        FrostBlocks.BLOCKS.register(modBus);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p)) return;
            HchhHeat.tick(p);
            HchhMoves.tick(p);
        });
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            HchhIce.tick(e.getServer());
            HchhMoves.tickGrips(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) gone(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) gone(p); });
        NeoForge.EVENT_BUS.addListener((LivingDeathEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) gone(p); });
        NeoForge.EVENT_BUS.addListener((BlockEvent.BreakEvent e) -> {
            if (e.getLevel() instanceof ServerLevel level && HchhIce.broken(level, e.getPos())) e.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ExplosionEvent.Detonate e) -> {
            if (e.getLevel() instanceof ServerLevel level) e.getAffectedBlocks().removeIf(pos -> HchhIce.broken(level, pos));
        });
        NeoForge.EVENT_BUS.addListener((LivingIncomingDamageEvent e) -> {
            if (e.getEntity().level().isClientSide || e.getSource().getEntity() == null) return;
            float extra = HchhMoves.shatter(e.getEntity());
            if (extra > 0) e.setAmount(e.getAmount() + extra);
        });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("shoto").requires(s -> s.hasPermission(2))
                .then(Commands.literal("heat").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("heat", IntegerArgumentType.integer(-100, 100)).executes(c -> {
                    HchhHeat.set(EntityArgument.getPlayer(c, "player"), IntegerArgumentType.getInteger(c, "heat"));
                    return 1;
                }))))
                .then(Commands.literal("info").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    var i = HalfColdHalfHotSkill.of(p);
                    c.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + (i == null ? ": no Half-Cold Half-Hot" : ": heat " + Math.round(HchhHeat.get(p)) + ", mastery " + (int) i.getMastery() + "/" + i.getMaxMastery())), false);
                    return i == null ? 0 : 1;
                })))
                .then(Commands.literal("melt").executes(c -> { HchhIce.melt(c.getSource().getServer(), null, null, null, -1); return 1; })
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> { gone(EntityArgument.getPlayer(c, "player")); return 1; })))));
        SelfTests.register("skill.hchh", s -> {
            var skill = NUSkills.HALF_COLD_HALF_HOT.get();
            if (!"half_cold_half_hot".equals(skill.getRegistryName().getPath())) return Result.fail("wrong id");
            if (skill.getModes(skill.createDefaultInstance()) != 6) return Result.fail("wrong number of moves");
            if (HeatRules.push(-70, HeatRules.FIRE, 20) != -30) return Result.fail("wrong rebound");
            return Result.ok("6 moves, heat rules hold");
        });
    }
}
