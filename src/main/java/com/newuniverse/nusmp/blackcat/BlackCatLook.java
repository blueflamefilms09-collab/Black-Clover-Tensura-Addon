package com.newuniverse.nusmp.blackcat;

import com.newuniverse.nusmp.NUSMP;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Why: other players' clients do not know a player's race, so the server tells them the rank (0-6) that decides the ears and tail. Sent only on change (checked once a second per player) and when someone
 * starts to see the player, to that player and those tracking them. Also the client setting that shows or hides the parts. No client class is named here.
 */
public final class BlackCatLook {
    private BlackCatLook() {}

    public enum Show { AUTO, ON, OFF }

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<Show> SHOW;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        SHOW = b.comment("Black Cat ears, tail and gold eyes. AUTO = shown, except when TR Nightmares is installed (its own beast ears would overlap).").defineEnum("showCatParts", Show.AUTO);
        SPEC = b.build();
    }

    public record Step(UUID player, int step, float pounce) implements CustomPacketPayload {
        public static final Type<Step> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "black_cat_step"));
        public static final StreamCodec<ByteBuf, Step> CODEC = StreamCodec.composite(net.minecraft.core.UUIDUtil.STREAM_CODEC, Step::player, ByteBufCodecs.VAR_INT, Step::step, ByteBufCodecs.FLOAT, Step::pounce, Step::new);
        @Override public Type<Step> type() { return TYPE; }
    }

    /** Set by the client half; stays null on a dedicated server. */
    public static volatile Consumer<Step> clientSink;

    /** Last step sent, per player; only players on the line have an entry. */
    private static final Map<UUID, Integer> SENT = new HashMap<>();

    static void registerPayloads(RegisterPayloadHandlersEvent e) {
        e.registrar(NUSMP.MODID).optional().playToClient(Step.TYPE, Step.CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            Consumer<Step> sink = clientSink;
            if (sink != null) sink.accept(p);
        }));
    }

    /** The step, with the pounce distance the player's own client applies (0 below step 2 or with traits off). */
    private static Step message(UUID id, int step) {
        BlackCatConfig c = BlackCatConfig.get();
        return new Step(id, step, BlackCatRules.step(step) >= 2 && c.traits ? (float) Math.max(0, Math.min(1, c.pounceDistance)) : 0);
    }

    static void register(IEventBus bus) {
        bus.addListener((PlayerTickEvent.Post e) -> {
            if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 0) return;
            int step = BlackCat.rankOf(p);
            if (step == SENT.getOrDefault(p.getUUID(), 0)) return;
            if (step == 0) SENT.remove(p.getUUID()); else SENT.put(p.getUUID(), step);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, message(p.getUUID(), step));
        });
        bus.addListener((PlayerEvent.StartTracking e) -> {
            if (e.getEntity() instanceof ServerPlayer viewer && e.getTarget() instanceof ServerPlayer target)
                PacketDistributor.sendToPlayer(viewer, message(target.getUUID(), SENT.getOrDefault(target.getUUID(), 0)));
        });
        // the client forgets everything when it leaves, so forget what was sent too: the next tick check sends it again
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> SENT.remove(e.getEntity().getUUID()));
    }
}
