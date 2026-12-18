package com.newuniverse.nusmp.shishou.linked;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.arc.arena.ArcArena;
import com.newuniverse.nusmp.arc.arena.ArcArenaTravel;
import com.newuniverse.nusmp.arc.nameless.JeanQuest;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (6.88, replaces the 6.8.0 Portal to the Linked Worlds): the old dimension {@code anime_multiverse:linked_worlds} (the floating island and its Dungeon Master) is REMOVED (owner): Nameless, King of the
 * Dead, is the boss of that island now and lives in his own arena dimension ({@code anime_multiverse:arc_arena}, the Floating Island of the Dead, arc/nameless). This class keeps the old DOORS working so
 * nothing dangles: {@code /multiverse linked enter|leave} and the Linked Portal block still exist, and now carry the player to (and back from) Nameless's island through the arena travel. A player who was
 * standing in the removed dimension is put back in the overworld by the game on the next login (the dimension no longer exists). The entity type {@code dungeon_lich} and its class stay registered but inert
 * ({@link LichBossEntity#INERT}); no island is built, no Dungeon Master is spawned. Cost: one map entry per player who used the door, dropped on logout; nothing per tick.
 */
public final class LinkedWorlds {
    private LinkedWorlds() {}

    public static final long ENTER_COOLDOWN = 600L;

    private static final Map<UUID, Long> LAST_ENTER = new HashMap<>();

    public static void init(IEventBus bus, IEventBus game) {
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> LAST_ENTER.remove(e.getEntity().getUUID()));
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("linked")
                .then(Commands.literal("enter").executes(c -> { enter(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("leave").executes(c -> { leave(c.getSource().getPlayerOrException()); return 1; }));
    }

    /** The old door: carries the player to the Floating Island of the Dead (30 second cooldown per player, as before). */
    public static void enter(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        if (ArcArena.in(p)) { p.displayClientMessage(Component.literal("You are already on the island."), true); return; }
        long now = server.overworld().getGameTime();
        Long last = LAST_ENTER.get(p.getUUID());
        if (last != null && now - last < ENTER_COOLDOWN) { p.displayClientMessage(Component.literal("The portal is still settling."), true); return; }
        LAST_ENTER.put(p.getUUID(), now);
        if (JeanQuest.ascend(p, List.of())) p.displayClientMessage(Component.literal("§5The Floating Island of the Dead. Something old waits at its heart."), true);
    }

    public static void leave(ServerPlayer p) { ArcArenaTravel.leave(p); }

    /** Kept only so the retired Dungeon Master class compiles: it never runs (see {@link LichBossEntity#INERT}). */
    public static void collapse(net.minecraft.server.level.ServerLevel sl) {}

    public static void onLichDown(net.minecraft.server.level.ServerLevel sl) {}
}
