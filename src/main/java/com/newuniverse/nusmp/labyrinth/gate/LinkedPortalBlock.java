package com.newuniverse.nusmp.labyrinth.gate;

import com.newuniverse.nusmp.shishou.linked.LinkedWorlds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Why (6.9.0): the Portal to the Linked Worlds as a block. A {@link GateBlock} (no collision, bedrock-hard, translucent; walking into it travels) whose travel is {@link LinkedWorlds#enter}: a server-side entry
 * with its own 30 second cooldown per player, the island built first, the Lich stood up when nobody has fought it for 10 minutes. Inside the Linked Worlds the same block takes you back
 * ({@link LinkedWorlds#leave}). Cost: nothing per tick (the block has no ticking and no block entity); one check when a player stands in it.
 */
public class LinkedPortalBlock extends GateBlock {
    public LinkedPortalBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    protected void travel(ServerPlayer p, BlockPos pos) {
        if (p.level().dimension() == LinkedWorlds.LEVEL) LinkedWorlds.leave(p);
        else LinkedWorlds.enter(p);
    }
}
