package com.newuniverse.nusmp.exam;

import com.mojang.serialization.MapCodec;
import com.newuniverse.nusmp.wizard.tower.TowerBuilder;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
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

/** The one coliseum of a world ({@code worldgen/structure_set/exam_coliseum.json}), made like the great tower: every chunk writes only its own columns. The exams run in its copies ({@link ExamPlace}). */
public final class ColiseumStructure extends Structure {
    public static final MapCodec<ColiseumStructure> CODEC = simpleCodec(ColiseumStructure::new);
    /** Where the land's height is asked: the middle, the wall and the way to the gate. */
    private static final int[][] PROBES = {{0, 0}, {40, 0}, {-40, 0}, {0, 40}, {0, -40}, {70, 0}, {-70, 0}, {0, 70}, {0, -70}, {50, 50}, {-50, 50}, {50, -50}, {-50, -50}, {0, 82}};

    public ColiseumStructure(StructureSettings settings) { super(settings); }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        if (!ExamConfig.enabled() || !ExamConfig.get(ExamConfig.COLISEUM)) return Optional.empty();
        int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
        int[] h = new int[PROBES.length];
        for (int i = 0; i < h.length; i++) h[i] = c.chunkGenerator().getFirstFreeHeight(x + PROBES[i][0], z + PROBES[i][1], Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
        BlockPos anchor = new BlockPos(x, TowerPlan.ground(h, c.chunkGenerator().getSeaLevel(), c.heightAccessor().getMaxBuildHeight()), z);
        return Optional.of(new GenerationStub(anchor, b -> b.addPiece(new Piece(anchor))));
    }

    @Override public StructureType<?> type() { return NUWorldgen.COLISEUM.get(); }

    public static final class Piece extends StructurePiece implements PieceBeardifierModifier {
        private final BlockPos anchor;

        public Piece(BlockPos anchor) {
            super(NUWorldgen.COLISEUM_PIECE.get(), 0, box(anchor));
            this.anchor = anchor;
        }

        public Piece(CompoundTag tag) {
            super(NUWorldgen.COLISEUM_PIECE.get(), tag);
            anchor = BlockPos.of(tag.getLong("Anchor"));
        }

        BlockPos anchor() { return anchor; }

        private static BoundingBox box(BlockPos a) {
            TowerPlan t = ExamPlace.plan();
            return new BoundingBox(a.getX() + t.x0, a.getY() + t.y0, a.getZ() + t.z0, a.getX() + t.x1, a.getY() + t.y1, a.getZ() + t.z1);
        }

        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) { tag.putLong("Anchor", anchor.asLong()); }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos pos, BlockPos pivot) {
            TowerBuilder.build(level, ExamPlace.plan(), ExamPlace.states(), ExamRules.HELD, anchor, Math.max(chunk.minX(), boundingBox.minX()), Math.max(chunk.minZ(), boundingBox.minZ()),
                    Math.min(chunk.maxX(), boundingBox.maxX()), Math.min(chunk.maxZ(), boundingBox.maxZ()), 2);
            ColiseumSite.record(level.getLevel().dimension(), anchor);
        }

        // The land is levelled at the height of the sand's foot, not at the foot of the foundation.
        @Override public BoundingBox getBeardifierBox() { return new BoundingBox(boundingBox.minX(), anchor.getY(), boundingBox.minZ(), boundingBox.maxX(), boundingBox.maxY(), boundingBox.maxZ()); }

        @Override public TerrainAdjustment getTerrainAdjustment() { return TerrainAdjustment.BEARD_BOX; }

        @Override public int getGroundLevelDelta() { return 0; }
    }
}
