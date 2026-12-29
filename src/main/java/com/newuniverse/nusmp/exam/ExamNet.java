package com.newuniverse.nusmp.exam;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;

/** The exam's packets. The client only asks; every answer is checked again on the server ({@link ExamDirector}). */
public final class ExamNet {
    private ExamNet() {}

    /** {@code scores}: percent per test, then the points; {@code hands}: bits; {@code stars}: given now. */
    public record Result(List<Integer> scores, int hands, int stars) implements CustomPacketPayload {
        public static final Type<Result> TYPE = new Type<>(id("exam_result"));
        public static final StreamCodec<FriendlyByteBuf, Result> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(8)), Result::scores, ByteBufCodecs.VAR_INT, Result::hands,
                ByteBufCodecs.VAR_INT, Result::stars, Result::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static final int READY = 0, SHOOT = 1;

    /** Phase, test (9: none), seconds left, copy, ring, and three numbers of the test ({@link ExamTask}). */
    public record State(List<Integer> v) implements CustomPacketPayload {
        static final State OVER = new State(List.of(ExamSession.Phase.OVER.ordinal(), 9, 0, 0, 0, 0, 0, 0));
        public static final Type<State> TYPE = new Type<>(id("exam_state"));
        public static final StreamCodec<FriendlyByteBuf, State> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.list(8)), State::v, State::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** {@link #READY} or {@link #SHOOT}: where the player looks is read on the server. */
    public record Act(int what) implements CustomPacketPayload {
        public static final Type<Act> TYPE = new Type<>(id("exam_act"));
        public static final StreamCodec<FriendlyByteBuf, Act> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Act::what, Act::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** The squad whose hand is taken, 0 to 8. */
    public record Choose(int squad) implements CustomPacketPayload {
        public static final Type<Choose> TYPE = new Type<>(id("exam_squad"));
        public static final StreamCodec<FriendlyByteBuf, Choose> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, Choose::squad, Choose::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    private static ResourceLocation id(String path) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", path); }

    static void register(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(Result.TYPE, Result.CODEC, (m, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.exam.ExamResultScreen.open(m)));
        r.playToClient(State.TYPE, State.CODEC, (m, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.exam.ExamClient.state(m.v())));
        r.playToServer(Act.TYPE, Act.CODEC, (m, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) ExamDirector.act(p, m.what()); }));
        r.playToServer(Choose.TYPE, Choose.CODEC, (m, ctx) -> ctx.enqueueWork(() -> { if (ctx.player() instanceof ServerPlayer p) ExamDirector.choose(p, m.squad()); }));
    }

    static void send(ServerPlayer p, CustomPacketPayload m) { if (!(p instanceof FakePlayer) && p.connection.hasChannel(m.type())) PacketDistributor.sendToPlayer(p, m); }
}
