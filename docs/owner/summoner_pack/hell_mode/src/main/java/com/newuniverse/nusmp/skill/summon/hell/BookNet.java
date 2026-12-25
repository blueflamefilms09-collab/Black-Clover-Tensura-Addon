package com.newuniverse.nusmp.skill.summon.hell;

import java.util.*;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/** Tells the owner and the team that a grimoire is open. Others get nothing, so a changed client cannot show it either. */
public final class BookNet {
    private BookNet() {}
    public record Show(UUID owner, boolean open, boolean ultimate) implements CustomPacketPayload {
        public static final Type<Show> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "grimoire_in_hand"));
        public static final StreamCodec<RegistryFriendlyByteBuf, Show> STREAM_CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, Show::owner, ByteBufCodecs.BOOL, Show::open, ByteBufCodecs.BOOL, Show::ultimate, Show::new);
        @Override public Type<Show> type() { return TYPE; }
    }
    private static final Map<UUID, Set<UUID>> SEEN = new HashMap<>();

    /** Once a second for every Summoner, and when the book opens or closes. open = the screen is open, or a skill of the book was used in the last 5 s. Sends only what changed. */
    public static void sync(ServerPlayer owner, boolean open, boolean ultimate, BookViewers.Who rule) {
        Set<UUID> had = SEEN.getOrDefault(owner.getUUID(), Set.of()), now = new HashSet<>(); if (!open && had.isEmpty()) return;
        if (open) for (ServerPlayer v : BookViewers.of(owner, rule)) { now.add(v.getUUID()); if (!had.contains(v.getUUID())) PacketDistributor.sendToPlayer(v, new Show(owner.getUUID(), true, ultimate)); }
        for (UUID u : had) if (!now.contains(u)) { ServerPlayer v = owner.server.getPlayerList().getPlayer(u); if (v != null) PacketDistributor.sendToPlayer(v, new Show(owner.getUUID(), false, ultimate)); }
        if (now.isEmpty()) SEEN.remove(owner.getUUID()); else SEEN.put(owner.getUUID(), now);
    }
    /** A player logged out: a closed client forgets everything, so it must be told again next time. Call sync(owner, false, ..) first if the owner leaves. */
    public static void left(UUID player) { SEEN.values().forEach(s -> s.remove(player)); SEEN.remove(player); }
}
