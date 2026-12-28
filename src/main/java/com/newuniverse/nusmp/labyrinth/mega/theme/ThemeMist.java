package com.newuniverse.nusmp.labyrinth.mega.theme;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.Map;
import java.util.WeakHashMap;

/** 7.80.0: tells a player's client the mist colour of the sector it stands in (-1 = none). One int, sent only when it changes; the client draws it or not ({@code client.mega.ThemeMistClient}). */
public record ThemeMist(int colour) implements CustomPacketPayload {
    public static final Type<ThemeMist> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "theme_mist"));
    public static final StreamCodec<FriendlyByteBuf, ThemeMist> CODEC = StreamCodec.of((b, p) -> b.writeInt(p.colour()), b -> new ThemeMist(b.readInt()));
    /** Keyed by the player object, so a new login or a respawn is told again. */
    private static final Map<ServerPlayer, Integer> TOLD = new WeakHashMap<>();

    static void register(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(TYPE, CODEC, (p, ctx) -> ctx.enqueueWork(() -> com.newuniverse.nusmp.client.mega.ThemeMistClient.receive(p.colour())));
    }

    static void tell(ServerPlayer p, int colour) {
        Integer before = TOLD.put(p, colour);
        if ((before == null ? -1 : before) != colour && p.connection.hasChannel(TYPE)) PacketDistributor.sendToPlayer(p, new ThemeMist(colour));
    }

    @Override
    public Type<ThemeMist> type() { return TYPE; }
}
