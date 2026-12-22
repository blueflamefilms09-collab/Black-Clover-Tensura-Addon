package com.newuniverse.nusmp.skill.avatarpath;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.function.IntConsumer;

/**
 * The focus packets. UP: {@link Input} (the keys and look of a focused player, about 10 bytes a tick, ignored unless the server has a focus session for the sender) and {@link Return}.
 * DOWN, to that player only: {@link Focus}, the entity they are steering, or -1. The client sets the plain hook, so this common file names no client class.
 */
public final class AvatarPathNet {
    private AvatarPathNet() {}

    public static final int FORWARD = 1, BACK = 2, LEFT = 4, RIGHT = 8, JUMP = 16, SPRINT = 32, ATTACK = 64;

    /** Set by the client at start-up; null on a dedicated server. */
    public static volatile IntConsumer clientFocus;

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", path); }

    public record Input(float yaw, float pitch, int keys) implements CustomPacketPayload {
        public static final Type<Input> TYPE = new Type<>(id("avatar_input"));
        public static final StreamCodec<FriendlyByteBuf, Input> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeFloat(p.yaw());
            buf.writeFloat(p.pitch());
            buf.writeByte(p.keys());
        }, buf -> new Input(buf.readFloat(), buf.readFloat(), buf.readByte()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Return() implements CustomPacketPayload {
        public static final Type<Return> TYPE = new Type<>(id("avatar_return"));
        public static final StreamCodec<FriendlyByteBuf, Return> STREAM_CODEC = StreamCodec.unit(new Return());
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record Focus(int entity) implements CustomPacketPayload {
        public static final Type<Focus> TYPE = new Type<>(id("avatar_focus"));
        public static final StreamCodec<FriendlyByteBuf, Focus> STREAM_CODEC = StreamCodec.of((buf, p) -> buf.writeVarInt(p.entity()), buf -> new Focus(buf.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Input.TYPE, Input.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) AvatarFocus.input(p, payload); }));
        r.playToServer(Return.TYPE, Return.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) AvatarFocus.end(p.server, p.getUUID(), null); }));
        r.playToClient(Focus.TYPE, Focus.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { IntConsumer c = clientFocus; if (c != null) c.accept(payload.entity()); }));
    }
}
