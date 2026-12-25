package com.newuniverse.nusmp.labyrinth.gate;

import com.newuniverse.nusmp.shishou.linked.LinkedWorlds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * Why (6.9.0, rerouted 6.88): the Portal to the Floating Island (it was the Linked Worlds; that dimension and its Dungeon Master are replaced by Nameless's island) as a block. A {@link GateBlock} (no collision, bedrock-hard, translucent; walking into it travels) whose travel is {@link LinkedWorlds#enter}: a server-side entry
 * with its own 30 second cooldown per player, the island built first, the Lich stood up when nobody has fought it for 10 minutes. Inside the Linked Worlds the same block takes you back
 * ({@link LinkedWorlds#leave}). Cost: nothing per tick (the block has no ticking and no block entity); one check when a player stands in it.
 */
public class LinkedPortalBlock extends GateBlock {
    public LinkedPortalBlock(BlockBehaviour.Properties props) { super(props); }

    @Override
    protected void travel(ServerPlayer p, BlockPos pos) {
        if (com.newuniverse.nusmp.arc.arena.ArcArena.in(p)) LinkedWorlds.leave(p);
        else LinkedWorlds.enter(p);
    }
}
