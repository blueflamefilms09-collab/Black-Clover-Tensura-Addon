package com.newuniverse.nusmp.labyrinth.mega.declutter;

import com.mojang.serialization.MapCodec;
import com.newuniverse.nusmp.labyrinth.mega.RegionContext;
import com.newuniverse.nusmp.labyrinth.mega.safe.SafeRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;

import java.util.HashSet;
import java.util.Set;

/**
 * Why: the game side of {@link DeclutterRules}: a {@code StructureProcessor} in the {@code mega_interior} list (first, so the region theme and the mod compat swap see the simpler room), which looks at
 * every block of a Mega-Dungeon room while the sector generator places it and returns the block, nothing, or a plain stand-in. Outside the generator (a datapack, {@code /place}, the rift pockets, the hub)
 * {@link RegionContext#current()} is null and the block is returned untouched; with {@code declutter.enabled=false} it is too. Blocks the rules do not know cost one identity-set lookup; a removed
 * block entity is simply never created (the template's NBT is dropped with the block), a waterlogged block is replaced by water so no bubble of air is left. Never throws: a fault leaves the block.
 */
public final class DeclutterProcessor extends StructureProcessor {
    public static final MapCodec<DeclutterProcessor> CODEC = MapCodec.unit(DeclutterProcessor::new);

    private static volatile Set<Block> known;

    public DeclutterProcessor() {}

    @Override
    protected StructureProcessorType<?> getType() { return SafeRegistry.DECLUTTER.get(); }

    private static Set<Block> known() {
        Set<Block> k = known;
        if (k == null) {
            Set<Block> s = new HashSet<>();
            for (Block b : BuiltInRegistries.BLOCK) {
                ResourceLocation key = BuiltInRegistries.BLOCK.getKey(b);
                if ("minecraft".equals(key.getNamespace()) && DeclutterRules.candidate(key.getPath())) s.add(b);
            }
            known = k = s;
        }
        return k;
    }

    @Override
    public StructureTemplate.StructureBlockInfo processBlock(LevelReader level, BlockPos piecePos, BlockPos structureOrigin,
                                                             StructureTemplate.StructureBlockInfo original, StructureTemplate.StructureBlockInfo placed,
                                                             StructurePlaceSettings settings) {
        try {
            RegionContext.Active ctx = RegionContext.current();
            if (ctx == null || placed == null) return placed;
            BlockState state = placed.state();
            if (state == null || state.isAir() || !known().contains(state.getBlock())) return placed;
            DeclutterRules.Settings s = DeclutterConfig.settings();
            if (!s.enabled()) return placed;
            BlockPos at = placed.pos();
            ResourceLocation key = BuiltInRegistries.BLOCK.getKey(state.getBlock());
            String prop = null;
            if (state.hasProperty(DoorBlock.HALF)) prop = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.UPPER ? "upper" : "lower";
            else if (state.hasProperty(BlockStateProperties.AXIS)) prop = state.getValue(BlockStateProperties.AXIS).getName();
            String out = DeclutterRules.decide(key.toString(), hasContents(placed.nbt()), ctx.markers().containsKey(at.above()), at.getX(), at.getY(), at.getZ(), prop, s);
            if (out == DeclutterRules.KEEP) return placed;
            BlockState next;
            if (out.equals(DeclutterRules.AIR)) {
                next = state.getFluidState().isEmpty() ? Blocks.AIR.defaultBlockState() : state.getFluidState().createLegacyBlock();
            } else {
                ResourceLocation rl = ResourceLocation.tryParse(out);
                if (rl == null || !BuiltInRegistries.BLOCK.containsKey(rl)) return placed;
                next = BuiltInRegistries.BLOCK.get(rl).defaultBlockState();
            }
            return new StructureTemplate.StructureBlockInfo(at, next, null);
        } catch (RuntimeException e) {
            return placed;
        }
    }

    /** Items or a loot table in the block entity's data. */
    static boolean hasContents(CompoundTag nbt) {
        if (nbt == null) return false;
        return nbt.contains("LootTable") || (nbt.contains("Items") && !nbt.getList("Items", 10).isEmpty());
    }
}
