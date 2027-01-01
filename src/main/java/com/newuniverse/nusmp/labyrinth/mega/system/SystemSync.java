package com.newuniverse.nusmp.labyrinth.mega.system;

import com.mojang.logging.LogUtils;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;

/** The one place that sends the dungeon's pop-up lines and floor reports to a player; a player without a connection (a fake player of the self-tests) is skipped. */
public final class SystemSync {
    private SystemSync() {}

    private static final Logger LOG = LogUtils.getLogger();

    /** A real player: a connection to send to, and not a fake player of a test or another mod. */
    public static boolean hasConnection(ServerPlayer p) {
        return p != null && !(p instanceof FakePlayer) && p.connection != null;
    }

    /** Sends any payload to a real player; never throws (a player who is just leaving has no connection any more). */
    public static void send(ServerPlayer p, CustomPacketPayload payload) {
        if (!hasConnection(p) || payload == null) return;
        try {
            PacketDistributor.sendToPlayer(p, payload);
        } catch (RuntimeException e) {
            LOG.debug("[anime_multiverse] System packet to {} not sent: {}", p.getGameProfile().getName(), e.toString());
        }
    }

    /** Sends one pop-up line to a real player (a lang key and its arguments; see {@link SystemNet.Toast}). */
    public static void toast(ServerPlayer p, ToastKind kind, String key, String... args) {
        send(p, SystemNet.Toast.of(kind, key, args));
    }
}
