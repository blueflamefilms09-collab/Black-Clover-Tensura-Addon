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

    /** How to draw one avatar, or a player inside one: its race family ("" = your own skin), colour choices and race id ("" = draw it as it is again). */
    public record Look(int entity, String family, int hair, int eyes, String race, AvatarLooks.Style style) implements CustomPacketPayload {
        public static final Type<Look> TYPE = new Type<>(id("avatar_look"));
        public static final StreamCodec<FriendlyByteBuf, Look> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeVarInt(p.entity());
            buf.writeUtf(p.family(), 32);
            buf.writeVarInt(p.hair());
            buf.writeVarInt(p.eyes());
            buf.writeUtf(p.race(), 128);
            buf.writeVarIntArray(p.style().ints());
        }, buf -> new Look(buf.readVarInt(), buf.readUtf(32), buf.readVarInt(), buf.readVarInt(), buf.readUtf(128), AvatarLooks.Style.of(buf.readVarIntArray(8))));

        @Override public Type<Look> type() { return TYPE; }
    }

    public static volatile java.util.function.Consumer<Look> clientLook;

    /** One effect of the skill ({@link AvatarShow}): the main body, the two ends, the other bodies by entity id, and the looks of those that are not in the world. */
    public record Show(int kind, int main, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, int[] others, java.util.List<Look> looks, long seed) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(id("avatar_show"));
        public static final StreamCodec<FriendlyByteBuf, Show> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeByte(p.kind());
            buf.writeVarInt(p.main());
            buf.writeVec3(p.from());
            buf.writeVec3(p.to());
            buf.writeVarIntArray(p.others());
            buf.writeCollection(p.looks(), Look.STREAM_CODEC::encode);
            buf.writeLong(p.seed());
        }, buf -> new Show(buf.readByte(), buf.readVarInt(), buf.readVec3(), buf.readVec3(), buf.readVarIntArray(AvatarShow.MOST),
                buf.readCollection(FriendlyByteBuf.limitValue(java.util.ArrayList::new, AvatarShow.MOST), Look.STREAM_CODEC::decode), buf.readLong()));
        @Override public Type<Show> type() { return TYPE; }
    }

    /** Set by the client. */
    public static volatile java.util.function.Consumer<Show> clientShow;

    public record Focus(int entity) implements CustomPacketPayload {
        public static final Type<Focus> TYPE = new Type<>(id("avatar_focus"));
        public static final StreamCodec<FriendlyByteBuf, Focus> STREAM_CODEC = StreamCodec.of((buf, p) -> buf.writeVarInt(p.entity()), buf -> new Focus(buf.readVarInt()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** A button of the Mind Web: what, which avatar (by birth order in the list) and a word. */
    public record Act(String action, int number, String word) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(id("avatar_act"));
        public static final StreamCodec<FriendlyByteBuf, Act> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeUtf(p.action(), 16);
            buf.writeVarInt(p.number());
            buf.writeUtf(p.word(), 128);            // a skill or race id can be long
        }, buf -> new Act(buf.readUtf(16), buf.readVarInt(), buf.readUtf(128)));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** The creation screen's choices. */
    public record Create(String family, String name, int hair, int eyes, int size, int build, int weapon, String essence, java.util.List<String> skills, AvatarLooks.Style style) implements CustomPacketPayload {
        public static final Type<Create> TYPE = new Type<>(id("avatar_create"));
        public static final StreamCodec<FriendlyByteBuf, Create> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeUtf(p.family(), 128);          // a family, or another mod's race id
            buf.writeUtf(p.name(), 32);
            buf.writeVarInt(p.hair());
            buf.writeVarInt(p.eyes());
            buf.writeVarInt(p.size());
            buf.writeVarInt(p.build());
            buf.writeVarInt(p.weapon());
            buf.writeUtf(p.essence(), 16);
            buf.writeCollection(p.skills(), (b, s) -> b.writeUtf(s, 128));
            buf.writeVarIntArray(p.style().ints());
        }, buf -> new Create(buf.readUtf(128), buf.readUtf(32), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readVarInt(), buf.readUtf(16),
                buf.readCollection(net.minecraft.network.FriendlyByteBuf.limitValue(java.util.ArrayList::new, 64), b -> b.readUtf(128)), AvatarLooks.Style.of(buf.readVarIntArray(8))));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** What the Mind Web shows, sent to its one player when something changes. */
    public record Web(net.minecraft.nbt.CompoundTag state, boolean open) implements CustomPacketPayload {
        public static final Type<Web> TYPE = new Type<>(id("avatar_web"));
        public static final StreamCodec<FriendlyByteBuf, Web> STREAM_CODEC = StreamCodec.of((buf, p) -> {
            buf.writeNbt(p.state());
            buf.writeBoolean(p.open());
        }, buf -> new Web(buf.readNbt(), buf.readBoolean()));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Set by the client. */
    public static java.util.function.BiConsumer<net.minecraft.nbt.CompoundTag, Boolean> clientWeb;

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToServer(Input.TYPE, Input.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) AvatarFocus.input(p, payload); }));
        r.playToServer(Return.TYPE, Return.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) {
            AvatarFocus.end(p.server, p.getUUID(), null);
            AvatarPossession.end(p, false);
        } }));
        r.playToServer(Create.TYPE, Create.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) AvatarActions.create(p, payload); }));
        r.playToServer(Act.TYPE, Act.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) AvatarActions.run(p, payload.action(), payload.number(), payload.word()); }));
        r.playToClient(Look.TYPE, Look.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (clientLook != null) clientLook.accept(payload); }));
        r.playToClient(Show.TYPE, Show.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (clientShow != null) clientShow.accept(payload); }));
        r.playToClient(Web.TYPE, Web.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { if (clientWeb != null) clientWeb.accept(payload.state(), payload.open()); }));
        r.playToClient(Focus.TYPE, Focus.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> { IntConsumer c = clientFocus; if (c != null) c.accept(payload.entity()); }));
    }
}
