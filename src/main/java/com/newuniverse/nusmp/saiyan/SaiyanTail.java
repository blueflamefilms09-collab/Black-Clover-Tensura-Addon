package com.newuniverse.nusmp.saiyan;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Why: a young Saiyan has a monkey tail, different at each tree step, and loses it by evolving. Other clients do not know a player's race, so the server sends the tail to draw (0 = none, else the step's
 * place in {@link SaiyanTree#ALL} + 1), the way {@code BlackCatLook} does it: on change (checked once a second) and to whoever starts to see the player. No client class is named here.
 */
public final class SaiyanTail {
    private SaiyanTail() {}

    public record Tail(UUID player, int tail) implements CustomPacketPayload {
        public static final Type<Tail> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "saiyan_tail"));
        public static final StreamCodec<ByteBuf, Tail> CODEC = StreamCodec.composite(net.minecraft.core.UUIDUtil.STREAM_CODEC, Tail::player, ByteBufCodecs.VAR_INT, Tail::tail, Tail::new);
        @Override public Type<Tail> type() { return TYPE; }
    }

    /** Set by the client half; stays null on a dedicated server. */
    public static volatile Consumer<Tail> clientSink;

    private static final Map<UUID, Integer> SENT = new HashMap<>();

    /** The tail of this step: 0 when the step has none, or while the active form draws a tail of its own. */
    public static int tail(String step, boolean formHasTail, java.util.List<String> tailSteps) {
        SaiyanTree.Node n = SaiyanTree.of(step);
        return n == null || formHasTail || !tailSteps.contains(step) ? 0 : SaiyanTree.ALL.indexOf(n) + 1;
    }

    private static int of(ServerPlayer p) {
        if (!SaiyanRaceLink.enabled() || !SaiyanTreeConfig.enabled()) return 0;
        ResourceLocation race = SaiyanRaceLink.current(p);
        if (race == null) return 0;
        SaiyanManager.Run r = SaiyanManager.peekRun(p);
        SaiyanLook.Look look = r == null ? null : SaiyanLook.of(r.form);
        return tail(race.getPath(), look != null && look.tail(), SaiyanTreeConfig.get().tailSteps);
    }

    static void registerPayloads(RegisterPayloadHandlersEvent e) {
        e.registrar("anime_multiverse").optional().playToClient(Tail.TYPE, Tail.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            Consumer<Tail> sink = clientSink;
            if (sink != null) sink.accept(p);
        }));
    }

    static void register(IEventBus bus) {
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
            int tail = of(p);
            if (tail == SENT.getOrDefault(p.getUUID(), 0)) return;
            ResourceLocation race = tail == 0 ? SaiyanRaceLink.current(p) : null;
            if (race != null && SaiyanTree.isSaiyanRace(race.toString()) && !SaiyanTreeConfig.get().tailSteps.contains(race.getPath()))
                com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "saiyan.tail_lost", race.getPath());      // outgrown, not only hidden by a form
            if (tail == 0) SENT.remove(p.getUUID()); else SENT.put(p.getUUID(), tail);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new Tail(p.getUUID(), tail));
        });
        bus.addListener((PlayerEvent.StartTracking e) -> {
            if (e.getEntity() instanceof ServerPlayer viewer && e.getTarget() instanceof ServerPlayer target)          // "no tail" too: he may have lost it while the viewer was away
                PacketDistributor.sendToPlayer(viewer, new Tail(target.getUUID(), SENT.getOrDefault(target.getUUID(), 0)));
        });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> SENT.remove(e.getEntity().getUUID()));
    }
}
