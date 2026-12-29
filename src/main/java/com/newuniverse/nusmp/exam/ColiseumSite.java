package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.labyrinth.gen.LabyrinthLocate;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.structure.Structure;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Where the coliseums of this server stand (made with the world, or put there by an admin), what is held by them ({@code wizard.tower.TowerGuard} does the holding), and the gate that leads into the exam. */
public final class ColiseumSite {
    private ColiseumSite() {}

    static final TagKey<Structure> TAG = TagKey.create(Registries.STRUCTURE, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "exam_coliseum"));
    private static final int GATE_EVERY = 20;
    /** Asked for every block change of the server, so it is a plain array. */
    private static volatile WorldSites.Site[] standing = {};
    /** Where the one of this world will be when nobody has been there yet: looked up once per server start. */
    private static BlockPos coming;
    private static boolean searched;
    /** Who stands in the gate and was asked already; they are asked again only after they have left it. */
    private static final Set<UUID> AT_GATE = new HashSet<>();

    static void record(ResourceKey<Level> dimension, BlockPos anchor) { WorldSites.record(WorldSites.Kind.COLISEUM, dimension, anchor); }

    /** From {@link WorldSites}, whenever its list was read or changed. */
    public static void refresh(List<WorldSites.Site> sites) { standing = sites.stream().filter(s -> s.kind() == WorldSites.Kind.COLISEUM).toArray(WorldSites.Site[]::new); }

    static void onStopped() {
        standing = new WorldSites.Site[0];
        coming = null;
        searched = false;
        AT_GATE.clear();
    }

    static void forget(UUID id) { AT_GATE.remove(id); }

    /** The anchor of a coliseum within {@code range} blocks (flat), or null. */
    public static BlockPos near(Level level, BlockPos at, int range) {
        for (WorldSites.Site s : standing) {
            long dx = s.pos().getX() - at.getX(), dz = s.pos().getZ() - at.getZ();
            if (dx * dx + dz * dz <= (long) range * range && s.dimension() == level.dimension()) return s.pos();
        }
        return null;
    }

    /** The coliseum of the Overworld nearest to here, whether it stands already or not; null in an old world whose place for it was taken. */
    static BlockPos find(MinecraftServer server, BlockPos from) {
        ServerLevel over = server.overworld();
        var known = WorldSites.get(server).nearest(WorldSites.Kind.COLISEUM, over.dimension(), from);
        if (known.isPresent()) return known.get().pos();
        if (!searched) {
            searched = true;
            BlockPos at = over.findNearestMapStructure(TAG, from, LabyrinthLocate.LOCATE_RADIUS_CHUNKS, false);
            var start = at == null ? null : LabyrinthLocate.startAt(over, TAG, at);
            coming = start != null && start.getPieces().get(0) instanceof ColiseumStructure.Piece p ? p.anchor() : null;
        }
        return coming;
    }

    /** {@code /multiverse path coliseum}: which way and about how far, never exact coordinates. */
    public static void hint(ServerPlayer p) {
        BlockPos c = find(p.server, p.blockPosition());
        String line = c == null ? "This world has no coliseum. /multiverse exam takes you to the exam from anywhere."
                : p.level() != p.server.overworld() ? "The coliseum stands in the Overworld. Go back there and ask again."
                : com.newuniverse.nusmp.guide.PathGuide.coliseumHint(c.getX() - p.getBlockX(), c.getZ() - p.getBlockZ());
        p.sendSystemMessage(Component.literal(line).withStyle(ChatFormatting.YELLOW));
    }

    public static boolean holds(Level level, BlockPos pos) {
        for (WorldSites.Site s : standing)
            if (s.dimension() == level.dimension() && ExamRules.held(pos.getX() - s.pos().getX(), pos.getZ() - s.pos().getZ()) && ExamPlace.plan().inBox(0, pos.getY() - s.pos().getY(), 0)) return true;
        return false;
    }

    /** Does the coliseum refuse this block change? Server side; off with {@code exam.coliseumUnbreakable} and for the mod's own building. */
    public static boolean refuses(Level level, BlockPos pos) {
        return standing.length > 0 && !level.isClientSide() && holds(level, pos) && ExamConfig.get(ExamConfig.UNBREAKABLE) && !DungeonGuard.inInternal();
    }

    /** Through the dark of the gate into the exam. Once a second, a look at each player's place. */
    static void tick(MinecraftServer server) {
        if (standing.length == 0 || server.getTickCount() % GATE_EVERY != 7 || !ExamConfig.enabled()) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            if (ExamDirector.sessionOf(p.getUUID()) != null) continue;                                    // in the exam, or on the way
            BlockPos a = near(p.level(), p.blockPosition(), ExamRules.HELD);
            if (a == null || !ExamRules.inGate(p.getX() - a.getX() - 0.5, p.getY() - a.getY(), p.getZ() - a.getZ() - 0.5)) { AT_GATE.remove(p.getUUID()); continue; }
            if (!AT_GATE.add(p.getUUID()) || p.tickCount < 100 || p.isSpectator()) continue;                // just came home, or just logged in here
            if (ExamBook.passed(p) && ExamDirector.refusal(p) == null)
                p.sendSystemMessage(Component.literal("You have passed the exam already.").withStyle(ChatFormatting.GOLD).append(ExamSession.button(" [Take it again]", "/multiverse exam")));
            else ExamDirector.ask(p);
        }
    }
}
