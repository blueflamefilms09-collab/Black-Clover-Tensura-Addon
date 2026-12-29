package com.newuniverse.nusmp.skill.hchh;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The skill's own ice: a slippery sheet 1..8 eighths high (flat paths and smooth ramps) and clusters of spikes. No items, no drops; only {@code HchhIce} places them and it takes them back. */
public final class FrostBlocks {
    private FrostBlocks() {}

    static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NUSMP.MODID);
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;

    private static final class Sheet extends Block {
        private static final VoxelShape[] SHAPES = new VoxelShape[9];
        static { for (int n = 0; n <= 8; n++) SHAPES[n] = Block.box(0, 0, 0, 16, n * 2, 16); }

        Sheet(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(LAYERS, 2)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LAYERS); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return SHAPES[s.getValue(LAYERS)]; }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter level, BlockPos pos) { return true; }
    }

    private static final class Spikes extends Block {
        private static final VoxelShape SHAPE = Block.box(1, 0, 1, 15, 15, 15);
        Spikes(Properties p) { super(p); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return SHAPE; }
        @Override protected VoxelShape getCollisionShape(BlockState s, BlockGetter level, BlockPos pos, CollisionContext c) { return Shapes.empty(); }
        @Override protected boolean propagatesSkylightDown(BlockState s, BlockGetter level, BlockPos pos) { return true; }
    }

    private static BlockBehaviour.Properties ice() {
        return BlockBehaviour.Properties.of().mapColor(net.minecraft.world.level.material.MapColor.ICE).strength(0.5f).sound(SoundType.GLASS).noOcclusion().noLootTable().pushReaction(PushReaction.DESTROY);
    }

    public static final DeferredBlock<Block> PATH = BLOCKS.register("frost_path", () -> new Sheet(ice().friction(0.98f)));
    public static final DeferredBlock<Block> SPIKES = BLOCKS.register("frost_spikes", () -> new Spikes(ice().lightLevel(s -> 3)));
}
