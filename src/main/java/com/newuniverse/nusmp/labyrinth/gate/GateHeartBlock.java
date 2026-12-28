package com.newuniverse.nusmp.labyrinth.gate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

/** 7.73.0: the middle block of the great round gate at the foot of the dungeon's entrance. It works like every other gate block; its block entity only marks where the client draws the turning gate and its light. Never ticks. */
public final class GateHeartBlock extends GateBlock implements EntityBlock {
    public GateHeartBlock(BlockBehaviour.Properties props) { super(props); }

    @Override protected RenderShape getRenderShape(BlockState state) { return RenderShape.INVISIBLE; }

    @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new Heart(pos, state); }

    public static final class Heart extends BlockEntity {
        public Heart(BlockPos pos, BlockState state) { super(GateRegistry.GATE_HEART_BE.get(), pos, state); }
    }
}
