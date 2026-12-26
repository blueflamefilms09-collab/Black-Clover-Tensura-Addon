package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.skill.NewOrderEffects;
import com.newuniverse.nusmp.skill.NewOrderRuntime;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import io.github.manasmods.tensura.event.TensuraEntityEvents;
import io.github.manasmods.tensura.event.TensuraSkillEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;

/** The one entry point of New Order and Themis: the SERVER settings, the events, the admin commands {@code /neworder info|clear <player>} and {@code /neworder rebel <owner> <thief>} (permission 2), {@code /neworder giveback} for a thief and the self-tests. */
public final class OrderBoot {
    private OrderBoot() {}

    private static boolean done;

    public static synchronized void init(net.neoforged.bus.api.IEventBus modBus, ModContainer container) {
        if (done) return;
        done = true;
        container.registerConfig(ModConfig.Type.SERVER, OrderConfig.SPEC, "anime_multiverse/neworder-server.toml");
        modBus.addListener(OrderNet::registerPayloads);
        OrderSelfTests.register();
        NeoForge.EVENT_BUS.addListener(NewOrderRuntime::onTick);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOW, NewOrderEffects::onIncoming);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onDamaged);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onFall);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onKnockback);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onHeal);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onEffect);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, NewOrderEffects::onTeleport);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onDeath);
        SkillEvents.ACTIVATE_SKILL.register((skill, user, key, mode) -> { NewOrderEffects.onCast(user); return EventResult.pass(); });
        TensuraSkillEvents.SKILL_PLUNDER.register(NewOrderEffects::onPlunder);
        NeoForge.EVENT_BUS.addListener(NewOrderEffects::onThief);
        TensuraEntityEvents.INSTANT_TRANSMISSION_EVENT.register((who, by, to, type) -> NewOrderEffects.stopsWarp(who) ? EventResult.interruptFalse() : EventResult.pass());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) NewOrderRuntime.onLogout(p); });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> NewOrderRuntime.onStopping());
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("neworder")
                .then(Commands.literal("giveback").executes(c -> NewOrderEffects.giveBack(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("rebel").requires(s -> s.hasPermission(2)).then(Commands.argument("owner", EntityArgument.player()).then(Commands.argument("thief", EntityArgument.entity()).executes(c -> {
                    if (!(EntityArgument.getEntity(c, "thief") instanceof net.minecraft.world.entity.LivingEntity t)) return 0;
                    NewOrderEffects.rebel(EntityArgument.getPlayer(c, "owner"), t);              // as if that one had tried to steal it
                    return 1;
                }))))
                .then(Commands.literal("info").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    c.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": " + NewOrderRuntime.info(p)), false);
                    return 1;
                })))
                .then(Commands.literal("clear").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    NewOrderRuntime.clear(p);
                    c.getSource().sendSuccess(() -> Component.literal("Ended every rule of " + p.getGameProfile().getName() + "."), true);
                    return 1;
                })))));
    }
}
