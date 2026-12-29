package com.newuniverse.nusmp.skill.ofa;

import com.newuniverse.nusmp.skill.OneForAllSkill;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** One small packet UP: the power key held and the wheel turned one notch. The server checks the skill and takes at most one every two ticks. */
public final class OfaNet {
    private OfaNet() {}

    public record Power(boolean up) implements CustomPacketPayload {
        public static final Type<Power> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ofa_power"));
        public static final StreamCodec<FriendlyByteBuf, Power> STREAM_CODEC = StreamCodec.of((b, p) -> b.writeBoolean(p.up), b -> new Power(b.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private static final String LAST = "nusmp_ofa_power_at";

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToServer(Power.TYPE, Power.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || !sp.isAlive()) return;
            long now = sp.level().getGameTime(), last = sp.getPersistentData().getLong(LAST);
            if (now - last < 2 && now >= last) return;
            var i = OneForAllSkill.of(sp);
            if (i == null) return;
            sp.getPersistentData().putLong(LAST, now);
            OneForAllSkill.setPower(i, sp, OfaRules.step(OneForAllSkill.power(i), p.up() ? 1 : -1));
        }));
    }
}
