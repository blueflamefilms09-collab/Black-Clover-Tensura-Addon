package com.newuniverse.nusmp.wizard.tower;

import com.mojang.serialization.MapCodec;
import com.newuniverse.nusmp.multiverse.MultiverseConfig;
import com.newuniverse.nusmp.world.NUWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.TerrainAdjustment;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceSerializationContext;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;

import java.util.Optional;

/**
 * 7.26.0: the one great Grimoire Tower of a world ({@code worldgen/structure_set/great_tower.json}: one ring, one tower). Only {@code tower.mode = LIBRARY} keeps it away. Its step is vegetal_decoration, after every surface structure: a village on the same land loses its houses to the tower, not the other way round. One piece; each
 * chunk writes only its own columns, so the cost is spread over the 58 chunks it stands in.
 */
public final class TowerStructure extends Structure {
    public static final MapCodec<TowerStructure> CODEC = simpleCodec(TowerStructure::new);
    /** Where the land's height is asked: the middle, the wall, the yard and the road. */
    private static final int[][] PROBES = {{0, 0}, {30, 0}, {-30, 0}, {0, -30}, {0, 32}, {38, 38}, {-38, 38}, {38, -38}, {-38, -38}, {0, 52}, {0, 80}};

    public TowerStructure(StructureSettings settings) { super(settings); }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        if (MultiverseConfig.get(MultiverseConfig.TOWER_MODE) == MultiverseConfig.TowerMode.LIBRARY) return Optional.empty();              // exactly as before 7.26.0
        int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
        int[] h = new int[PROBES.length];
        for (int i = 0; i < h.length; i++) h[i] = c.chunkGenerator().getFirstFreeHeight(x + PROBES[i][0], z + PROBES[i][1], Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
        BlockPos anchor = new BlockPos(x, TowerPlan.ground(h, c.chunkGenerator().getSeaLevel(), c.heightAccessor().getMaxBuildHeight()), z);
        return Optional.of(new GenerationStub(anchor, b -> b.addPiece(new Piece(anchor))));
    }

    /** Does the great tower stand in this chunk, or right beside it? For the small features of the land, which would be built into its hall. */
    public static boolean isNear(WorldGenLevel level, BlockPos pos) {
        for (Structure s : level.getChunk(pos).getAllReferences().keySet()) if (s instanceof TowerStructure || s instanceof com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceStructure || s instanceof com.newuniverse.nusmp.exam.ColiseumStructure) return true;
        return false;
    }

    @Override public StructureType<?> type() { return NUWorldgen.GREAT_TOWER.get(); }

    public static final class Piece extends StructurePiece implements PieceBeardifierModifier {
        private final BlockPos anchor;

        public Piece(BlockPos anchor) {
            super(NUWorldgen.GREAT_TOWER_PIECE.get(), 0, box(anchor));
            this.anchor = anchor;
        }

        public Piece(CompoundTag tag) {
            super(NUWorldgen.GREAT_TOWER_PIECE.get(), tag);
            anchor = BlockPos.of(tag.getLong("Anchor"));
        }

        public BlockPos anchor() { return anchor; }

        private static BoundingBox box(BlockPos a) {
            TowerPlan t = TowerPlan.get();
            return new BoundingBox(a.getX() + t.x0, a.getY() + t.y0, a.getZ() + t.z0, a.getX() + t.x1, a.getY() + t.y1, a.getZ() + t.z1);
        }

        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) { tag.putLong("Anchor", anchor.asLong()); }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos pos, BlockPos pivot) {
            TowerBuilder.build(level, anchor, Math.max(chunk.minX(), boundingBox.minX()), Math.max(chunk.minZ(), boundingBox.minZ()), Math.min(chunk.maxX(), boundingBox.maxX()), Math.min(chunk.maxZ(), boundingBox.maxZ()), 2);
            TowerSite.record(level.getLevel().dimension(), anchor);
        }

        // The land is filled and carved at the yard's height, not at the foot of the foundation; the road's end meets the land by itself.
        @Override public BoundingBox getBeardifierBox() { return new BoundingBox(boundingBox.minX(), anchor.getY(), boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ() - 14); }

        @Override public TerrainAdjustment getTerrainAdjustment() { return TerrainAdjustment.BEARD_BOX; }

        @Override public int getGroundLevelDelta() { return 0; }
    }
}
