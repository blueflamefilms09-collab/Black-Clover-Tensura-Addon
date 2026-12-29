package com.newuniverse.nusmp.wizard.tower;

import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.multiverse.WorldSites;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** 7.26.0: the server smoke tests {@code tower.find} (a new world has its tower, and it is really built) and {@code tower.guard} (its blocks are held, its hidden chest has one real item). */
final class TowerSelfTests {
    private TowerSelfTests() {}

    static void register() {
        SelfTests.register("tower.find", TowerSelfTests::find);
        SelfTests.register("tower.guard", TowerSelfTests::guard);
        SelfTests.register("tower.mages", TowerSelfTests::mages);
        SelfTests.register("tower.light", TowerSelfTests::light);
    }

    private static Result find(MinecraftServer server) {
        BlockPos spawn = server.overworld().getSharedSpawnPos(), a = TowerSite.find(server, spawn);
        if (MultiverseConfig.get(MultiverseConfig.TOWER_MODE) == MultiverseConfig.TowerMode.LIBRARY) return Result.ok("skipped: tower.mode is LIBRARY");
        if (a == null) return Result.fail("no great tower in this world (right for a world from before 7.26.0, wrong for a new one)");
        double far = Math.sqrt((double) a.getX() * a.getX() + (double) a.getZ() * a.getZ());
        if (far > 1500 && TowerSite.near(server.overworld(), a, 1) == null) return Result.fail("the tower would stand " + (int) far + " blocks from the middle");
        server.overworld().getChunk(a);
        WorldSites.flush(server);                                                    // one chunk of it, from its foundation to its dome
        BlockPos floor = a.offset(0, TowerPlan.HALL - 1, 0);
        String want = TowerPlan.get().name(0, TowerPlan.HALL - 1, 0), is = BuiltInRegistries.BLOCK.getKey(server.overworld().getBlockState(floor).getBlock()).toString();
        if (!want.startsWith(is)) return Result.fail("the middle of the hall is " + is + ", the plan says " + want);
        return TowerSite.holds(server.overworld(), floor) ? Result.ok("the tower stands " + (int) far + " blocks from the middle") : Result.fail("the tower that was built is not known");
    }

    /** The lights of one square of the tower, high over the spawn: they go in, they shine, a stone in their way stays, and all of them come out again. */
    private static Result light(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos(), a = new BlockPos(spawn.getX(), 170, spawn.getZ());
        java.util.List<int[]> cells = TowerGlow.cells().stream().filter(c -> c[0] >= 0 && c[0] < 8 && c[2] >= 0 && c[2] < 8 && c[1] < 60).toList();
        if (cells.size() < 3) return Result.fail("only " + cells.size() + " lights in the middle of the tower");
        BlockPos stone = a.offset(cells.get(0)[0], cells.get(0)[1], cells.get(0)[2]);
        DungeonGuard.internal(() -> level.setBlock(stone, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
        try {
            int in = TowerBuilder.glowAt(level, a, cells, true), again = TowerBuilder.glowAt(level, a, cells, true), shine = level.getBlockState(a.offset(cells.get(1)[0], cells.get(1)[1], cells.get(1)[2])).getLightEmission();
            int out = TowerBuilder.glowAt(level, a, cells, false);
            return in == cells.size() - 1 && again == 0 && shine == 15 && out == in && level.getBlockState(stone).is(Blocks.STONE) ? Result.ok(TowerGlow.cells().size() + " lights in the tower, " + in + " of them put in and taken out")
                    : Result.fail("of " + cells.size() + " lights " + in + " went in, " + again + " a second time, light " + shine + ", " + out + " came out");
        } finally {
            DungeonGuard.internal(() -> level.setBlock(stone, Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS));
        }
    }

    /** All eight stand in a row, and the nine books are real ones of nine different magics. */
    private static Result mages(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos s = level.getSharedSpawnPos();
        var p = SelfTests.standIn(level, "tower2", s.getX() + 0.5, 200, s.getZ() + 0.5);
        java.util.Set<String> magics = new java.util.HashSet<>();
        for (String name : TowerFolk.MAGICS)
            magics.add(GrimoireItem.data(GrimoireItem.createUnbound(GrimoireCover.THREE_LEAF, MagicType.valueOf(name), null)).getString("Magic"));
        int n = TowerMage.line(p, true);
        for (TowerMage m : level.getEntitiesOfClass(TowerMage.class, p.getBoundingBox().inflate(48), TowerMage::isNoAi)) m.discard();
        return n == TowerFolk.LOOKS.size() && magics.size() == TowerFolk.MAGICS.size() ? Result.ok(n + " mages, " + magics.size() + " different grimoires") : Result.fail(n + " mages stood there, " + magics.size() + " different grimoires");
    }

    /** A tower that is only written in the list, high over the spawn: nothing of it is built, and every block it touches is put back. */
    private static Result guard(MinecraftServer server) {
        ServerLevel level = server.overworld();
        BlockPos spawn = level.getSharedSpawnPos(), a = new BlockPos(spawn.getX() + (TowerSite.near(level, spawn, 260) != null ? 600 : 0), 170, spawn.getZ()), wall = a.offset(0, TowerPlan.HALL - 1, 0), chestAt = a.offset(TowerPlan.SECRET[0], TowerPlan.SECRET[1], TowerPlan.SECRET[2]);
        if (TowerSite.near(level, a, 260) != null || !MultiverseConfig.get(MultiverseConfig.TOWER_UNBREAKABLE)) return Result.ok("skipped: a tower stands here, or tower.unbreakable is off");
        BlockState before = level.getBlockState(wall), chestBefore = level.getBlockState(chestAt);
        WorldSites sites = WorldSites.get(server);
        TowerSite.record(level.dimension(), a);
        WorldSites.flush(server);
        try {
            if (level.setBlock(wall, Blocks.DIRT.defaultBlockState(), Block.UPDATE_CLIENTS) || level.getBlockState(wall).is(Blocks.DIRT)) return Result.fail("a block could be put into the tower");
            DungeonGuard.internal(() -> level.setBlock(wall, Blocks.STONE.defaultBlockState(), Block.UPDATE_CLIENTS));
            if (!level.getBlockState(wall).is(Blocks.STONE)) return Result.fail("the mod's own building was refused");
            level.destroyBlock(wall, true);
            level.removeBlock(wall, false);
            if (!level.getBlockState(wall).is(Blocks.STONE)) return Result.fail("a block of the tower could be broken");
            DungeonGuard.internal(() -> level.setBlock(chestAt, Blocks.CHEST.defaultBlockState(), Block.UPDATE_CLIENTS));
            if (!TowerBuilder.fillSecret(level, a) || !(level.getBlockEntity(chestAt) instanceof ChestBlockEntity c)) return Result.fail("the hidden chest was not filled: tower.secretItem = " + MultiverseConfig.get(MultiverseConfig.TOWER_SECRET_ITEM));
            int items = 0;
            for (int i = 0; i < c.getContainerSize(); i++) { ItemStack s = c.getItem(i); items += s.getCount(); }
            if (items != 1 || c.getLootTable() != null) return Result.fail("the hidden chest holds " + items + " items, loot table " + c.getLootTable());
            c.clearContent();
        } finally {
            DungeonGuard.internal(() -> {
                level.setBlock(chestAt, chestBefore, Block.UPDATE_CLIENTS);
                level.setBlock(wall, before, Block.UPDATE_CLIENTS);
            });
            sites.forget(WorldSites.Kind.GREAT_TOWER, a);
        }
        return level.setBlock(wall, before, Block.UPDATE_CLIENTS) || level.getBlockState(wall) == before ? Result.ok("held, and let go again") : Result.fail("the place is still held after the tower was forgotten");
    }
}
