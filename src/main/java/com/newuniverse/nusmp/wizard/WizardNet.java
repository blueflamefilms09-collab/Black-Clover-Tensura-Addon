package com.newuniverse.nusmp.wizard;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

/** The Tower Wizard's packets: the questions and their answers, and (7.25.0) the three roads and the one that was taken. The server decides everything. */
public final class WizardNet {
    private WizardNet() {}

    public record OpenPayload(CompoundTag sheet) implements CustomPacketPayload {
        public static final Type<OpenPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "wizard_open"));
        public static final StreamCodec<FriendlyByteBuf, OpenPayload> CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, OpenPayload::sheet, OpenPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record AnswerPayload(CompoundTag answers) implements CustomPacketPayload {
        public static final Type<AnswerPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "wizard_answer"));
        public static final StreamCodec<FriendlyByteBuf, AnswerPayload> CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, AnswerPayload::answers, AnswerPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public record RoadsPayload(CompoundTag shelves) implements CustomPacketPayload {
        public static final Type<RoadsPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "tower_choice_open"));
        public static final StreamCodec<FriendlyByteBuf, RoadsPayload> CODEC = StreamCodec.composite(ByteBufCodecs.COMPOUND_TAG, RoadsPayload::shelves, RoadsPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** {@code road}: the ordinal of {@link TowerChoice.Road}; {@code magic}: the wish of the Chosen Path, else empty. */
    public record RoadPayload(int road, String magic) implements CustomPacketPayload {
        public static final Type<RoadPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "tower_choice"));
        public static final StreamCodec<FriendlyByteBuf, RoadPayload> CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, RoadPayload::road, ByteBufCodecs.stringUtf8(64), RoadPayload::magic, RoadPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** 7.26.0: the great tower is near ({@code anchor}) or no longer near; the client draws its candles and books by itself. */
    public record TowerNearPayload(boolean near, net.minecraft.core.BlockPos anchor) implements CustomPacketPayload {
        public static final Type<TowerNearPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "tower_near"));
        public static final StreamCodec<FriendlyByteBuf, TowerNearPayload> CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, TowerNearPayload::near, net.minecraft.core.BlockPos.STREAM_CODEC, TowerNearPayload::anchor, TowerNearPayload::new);
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        var r = event.registrar("1").optional();
        r.playToClient(OpenPayload.TYPE, OpenPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.wizard.QuestionnaireScreen.open(payload.sheet())));
        r.playToServer(AnswerPayload.TYPE, AnswerPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) WizardSystem.answer(sp, payload.answers().getIntArray("A"));
                }));
        r.playToClient(RoadsPayload.TYPE, RoadsPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.wizard.TowerChoiceScreen.open(payload.shelves())));
        r.playToClient(TowerNearPayload.TYPE, TowerNearPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.wizard.TowerMagic.near(payload.near() ? payload.anchor() : null)));
        r.playToServer(RoadPayload.TYPE, RoadPayload.CODEC,
                (payload, ctx) -> ctx.enqueueWork(() -> {
                    if (ctx.player() instanceof ServerPlayer sp) WizardSystem.choose(sp, payload.road(), payload.magic());
                }));
    }
}
