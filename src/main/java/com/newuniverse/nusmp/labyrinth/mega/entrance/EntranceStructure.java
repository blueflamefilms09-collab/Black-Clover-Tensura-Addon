package com.newuniverse.nusmp.labyrinth.mega.entrance;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.newuniverse.nusmp.labyrinth.LabyrinthConfig;
import com.newuniverse.nusmp.wizard.tower.TowerPlan;
import com.newuniverse.nusmp.world.NUWorldgen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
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
import net.minecraft.world.level.levelgen.structure.pools.DimensionPadding;
import net.minecraft.world.level.levelgen.structure.pools.JigsawPlacement;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool;
import net.minecraft.world.level.levelgen.structure.pools.alias.PoolAliasLookup;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.neoforged.neoforge.common.world.PieceBeardifierModifier;

import java.util.Optional;

/**
 * 7.73.0: the way into the dungeon, still {@code anime_multiverse:mega_gateway} (so locating it, its tags, quests and advancements stay as they are). It is the landmark of {@link EntrancePlan}; with
 * {@code newEntrance = false} it is the old ruin, from the same pool ({@code start_pool}) as before. A ruin that stands in a world already is saved with its own pieces and is not touched.
 * Every chunk writes only its own columns, so the cost is spread over the 36 chunks it stands in.
 */
public final class EntranceStructure extends Structure {
    public static final MapCodec<EntranceStructure> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(settingsCodec(i), StructureTemplatePool.CODEC.fieldOf("start_pool").forGetter(s -> s.ruin)).apply(i, EntranceStructure::new));
    /** Where the land's height is asked: the plaza and its edge. */
    private static final int[][] PROBES = {{0, 0}, {18, 0}, {-18, 0}, {0, 18}, {0, -18}, {33, 0}, {-33, 0}, {0, 33}, {0, -33}, {24, 24}, {-24, 24}, {24, -24}, {-24, -24}};
    /** The ruin's own numbers, from its file before 7.73.0. */
    private static final int RUIN_SUNK = -6, RUIN_REACH = 48;

    private final Holder<StructureTemplatePool> ruin;

    public EntranceStructure(StructureSettings settings, Holder<StructureTemplatePool> ruin) {
        super(settings);
        this.ruin = ruin;
    }

    @Override
    protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        BlockPos anchor = LabyrinthConfig.get(LabyrinthConfig.NEW_ENTRANCE) ? ground(c) : null;
        if (anchor == null)
            return JigsawPlacement.addPieces(c, ruin, Optional.empty(), 1, new BlockPos(c.chunkPos().getMinBlockX(), RUIN_SUNK, c.chunkPos().getMinBlockZ()), false, Optional.of(Heightmap.Types.WORLD_SURFACE_WG),
                    RUIN_REACH, PoolAliasLookup.EMPTY, DimensionPadding.ZERO, LiquidSettings.APPLY_WATERLOGGING);
        return Optional.of(new GenerationStub(anchor, b -> b.addPiece(new Piece(anchor))));
    }

    /** The middle of the plaza, or null where the world is too shallow for the stairway (a flat world): the ruin stands there. */
    private static BlockPos ground(GenerationContext c) {
        int x = c.chunkPos().getMiddleBlockX(), z = c.chunkPos().getMiddleBlockZ();
        int[] h = new int[PROBES.length];
        for (int i = 0; i < h.length; i++) h[i] = c.chunkGenerator().getFirstFreeHeight(x + PROBES[i][0], z + PROBES[i][1], Heightmap.Types.WORLD_SURFACE_WG, c.heightAccessor(), c.randomState());
        int y = TowerPlan.ground(h, c.chunkGenerator().getSeaLevel(), c.heightAccessor().getMaxBuildHeight() + 145 - EntrancePlan.TOP - 3);      // 145: what the tower keeps free over its ground
        return y + EntrancePlan.BOTTOM > c.heightAccessor().getMinBuildHeight() ? new BlockPos(x, y, z) : null;
    }

    @Override public StructureType<?> type() { return NUWorldgen.ENTRANCE.get(); }

    public static final class Piece extends StructurePiece implements PieceBeardifierModifier {
        private final BlockPos anchor;

        public Piece(BlockPos anchor) {
            super(NUWorldgen.ENTRANCE_PIECE.get(), 0, new BoundingBox(anchor.getX() - EntrancePlan.REACH, anchor.getY() + EntrancePlan.BOTTOM, anchor.getZ() - EntrancePlan.REACH,
                    anchor.getX() + EntrancePlan.REACH, anchor.getY() + EntrancePlan.TOP, anchor.getZ() + EntrancePlan.REACH));
            this.anchor = anchor;
        }

        public Piece(CompoundTag tag) {
            super(NUWorldgen.ENTRANCE_PIECE.get(), tag);
            anchor = BlockPos.of(tag.getLong("Anchor"));
        }

        public BlockPos anchor() { return anchor; }

        @Override protected void addAdditionalSaveData(StructurePieceSerializationContext ctx, CompoundTag tag) { tag.putLong("Anchor", anchor.asLong()); }

        @Override
        public void postProcess(WorldGenLevel level, StructureManager structures, ChunkGenerator generator, RandomSource random, BoundingBox chunk, ChunkPos pos, BlockPos pivot) {
            EntranceBuilder.build(level, anchor, Math.max(chunk.minX(), boundingBox.minX()), Math.max(chunk.minZ(), boundingBox.minZ()), Math.min(chunk.maxX(), boundingBox.maxX()), Math.min(chunk.maxZ(), boundingBox.maxZ()), 2);
            EntranceSite.record(level.getLevel().dimension(), anchor);
        }

        // The land is levelled at the plaza's height and under the plaza only, not at the foot of the shaft.
        @Override public BoundingBox getBeardifierBox() {
            int r = EntrancePlan.PLAZA;
            return new BoundingBox(anchor.getX() - r, anchor.getY(), anchor.getZ() - r, anchor.getX() + r, boundingBox.maxY(), anchor.getZ() + r);
        }

        @Override public TerrainAdjustment getTerrainAdjustment() { return TerrainAdjustment.BEARD_BOX; }

        @Override public int getGroundLevelDelta() { return 0; }
    }
}
