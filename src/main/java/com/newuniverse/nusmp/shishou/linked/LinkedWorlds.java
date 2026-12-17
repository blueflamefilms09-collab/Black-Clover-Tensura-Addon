package com.newuniverse.nusmp.shishou.linked;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why (6.8.0): the Portal to the Linked Worlds, built on the pattern of the Mega-Dungeon (one new dimension with a flat void generator, its own dimension type, one saved record, travel by one server-validated entry). The
 * dimension {@code anime_multiverse:linked_worlds} holds the floating dungeon island ({@link LinkedIsland}) and its Dungeon Master ({@link LichBossEntity}). Entry: {@code /multiverse linked enter} (everyone; a
 * 30 second cooldown per player, the island is built layer by layer first, the Lich stands up when nobody has fought it for 10 minutes) and {@code leave} (back to where you entered, or the world spawn). A portal block
 * and structure are the NEXT step; the command is the stand-in. Cost: building is one layer per tick for 26 ticks, once; the tick listener does nothing else; one map entry per visiting player, dropped on logout.
 */
public final class LinkedWorlds {
    private LinkedWorlds() {}

    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "linked_worlds"));
    public static final long ENTER_COOLDOWN = 600L, LICH_RESPAWN = 12000L;

    private static boolean wanted;
    private static final Map<UUID, Long> LAST_ENTER = new HashMap<>();
    private static final Map<UUID, ResourceKey<Level>> FROM_DIM = new HashMap<>();
    private static final Map<UUID, BlockPos> FROM_POS = new HashMap<>();

    public static void init(IEventBus bus, IEventBus game) {
        game.addListener((ServerTickEvent.Post e) -> tick(e.getServer()));
        game.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { UUID id = e.getEntity().getUUID(); LAST_ENTER.remove(id); FROM_DIM.remove(id); FROM_POS.remove(id); });
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("linked")
                .then(Commands.literal("enter").executes(c -> { enter(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("leave").executes(c -> { leave(c.getSource().getPlayerOrException()); return 1; }));
    }

    private static void tick(MinecraftServer server) {
        ServerLevel sl = server.getLevel(LEVEL);
        if (sl == null) return;
        if (!wanted) return;
        LinkedData d = LinkedData.get(server);
        if (d.layersBuilt() < LinkedIsland.TOTAL_LAYERS) {
            LinkedIsland.buildLayer(sl, d.layersBuilt());
            d.setLayers(d.layersBuilt() + 1);
        }
        if (d.layersBuilt() >= LinkedIsland.TOTAL_LAYERS) wanted = false;
    }

    public static void enter(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null) return;
        ServerLevel sl = server.getLevel(LEVEL);
        long now = server.overworld().getGameTime();
        Long last = LAST_ENTER.get(p.getUUID());
        if (sl == null) { p.displayClientMessage(Component.literal("The Linked Worlds are not available."), true); return; }
        if (p.level() == sl) { p.displayClientMessage(Component.literal("You are already in the Linked Worlds."), true); return; }
        if (last != null && now - last < ENTER_COOLDOWN) { p.displayClientMessage(Component.literal("The portal is still settling."), true); return; }
        LinkedData d = LinkedData.get(server);
        if (d.layersBuilt() < LinkedIsland.TOTAL_LAYERS) {                                   // the island is made first, one layer per tick; the visitor asks again
            wanted = true;
            p.displayClientMessage(Component.literal("§5The island is forming. Try again in a few seconds."), true);
            return;
        }
        LAST_ENTER.put(p.getUUID(), now);
        FROM_DIM.put(p.getUUID(), p.level().dimension());
        FROM_POS.put(p.getUUID(), p.blockPosition());
        BlockPos to = LinkedIsland.ARRIVAL;
        p.teleportTo(sl, to.getX() + 0.5, to.getY(), to.getZ() + 0.5, p.getYRot(), 0f);
        if (now - d.lichDefeatedAt() >= LICH_RESPAWN && sl.getEntitiesOfClass(LichBossEntity.class, new net.minecraft.world.phys.AABB(-64, 0, -64, 64, 256, 64)).isEmpty()) {
            LichBossEntity lich = LinkedEntities.LICH.get().create(sl);
            if (lich != null) { lich.moveTo(0.5, LinkedIsland.TOP_Y + 1, 4.5, 180f, 0f); sl.addFreshEntity(lich); }
        }
        p.displayClientMessage(Component.literal("§5The Linked Worlds. Something old waits at the heart of the island."), true);
    }

    public static void leave(ServerPlayer p) {
        MinecraftServer server = p.getServer();
        if (server == null || p.level().dimension() != LEVEL) return;
        ResourceKey<Level> dim = FROM_DIM.getOrDefault(p.getUUID(), Level.OVERWORLD);
        ServerLevel to = server.getLevel(dim) != null ? server.getLevel(dim) : server.overworld();
        BlockPos at = FROM_POS.containsKey(p.getUUID()) && to.dimension() == dim ? FROM_POS.get(p.getUUID()) : to.getSharedSpawnPos();
        p.teleportTo(to, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, p.getYRot(), 0f);
    }

    /** The island falls: everyone in the dimension is sent home. */
    public static void collapse(ServerLevel sl) {
        for (ServerPlayer p : sl.players()) { p.displayClientMessage(Component.literal("§cThe island crashes!"), false); leave(p); }
    }

    public static void onLichDown(ServerLevel sl) {
        if (sl.getServer() != null) LinkedData.get(sl.getServer()).setDefeated(sl.getServer().overworld().getGameTime());
    }
}
