package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.tensura.entity.human.CloneEntity;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.WalkTarget;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;

import java.util.Comparator;

/**
 * The two orders with a job. Train: it looks for monsters near its spot and practises when there are none. Work: it harvests and replants the ripe crops around its spot into its own bag.
 * Both run on the body's 5 s look and only while the maker is online. Cost of one look: one search for monsters in a 32 block box, or one read of 17 x 5 x 17 blocks and at most {@link #HARVEST} crops cut.
 */
final class AvatarJobs {
    private AvatarJobs() {}

    static final int HARVEST = 8, FIELD = 8;
    private static final double SIGHT = 16, REACH = 16;                       // blocks, blocks squared

    static void tick(CloneEntity c, AvatarRoster.Owner o, AvatarRoster.Individual i, ServerPlayer maker) {
        if (maker == null || c.isStatic() || c.getTarget() != null || !AvatarPathConfig.enabled() || !AvatarPathConfig.jobs()) return;
        if (i.order == AvatarRecords.Order.TRAIN) train(c, o, maker);
        else if (i.order == AvatarRecords.Order.WORK) work(c, i, maker);
    }

    private static void train(CloneEntity c, AvatarRoster.Owner o, ServerPlayer maker) {
        if (c.getHealth() < c.getMaxHealth() * 0.5f) return;                  // it rests first
        Mob foe = c.level().getEntitiesOfClass(Mob.class, c.getBoundingBox().inflate(SIGHT, 6, SIGHT),
                        m -> m instanceof Enemy && m.isAlive() && AvatarCombat.mayHurt(c.getServer(), maker.getUUID(), m) && c.hasLineOfSight(m))
                .stream().min(Comparator.comparingDouble(c::distanceToSqr)).orElse(null);
        if (foe != null) {
            c.setTarget(foe);
            return;
        }
        c.swing(InteractionHand.MAIN_HAND);
        AvatarGrowth.grow(c, AvatarRules.practice(EnergyHelper.getBaseMaxEP(c)), AvatarRules.avatarEpCap(EnergyHelper.getMaxEP(maker), o.god));
    }

    private static void work(CloneEntity c, AvatarRoster.Individual i, ServerPlayer maker) {
        if (!(c.level() instanceof ServerLevel level) || !level.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) return;
        BlockPos spot = c.isWandering() ? c.getWanderPos() : c.blockPosition(), far = null;
        if (!spot.closerThan(c.blockPosition(), 24)) spot = c.blockPosition();
        double best = Double.MAX_VALUE;
        int cut = 0;
        for (BlockPos at : BlockPos.betweenClosed(spot.offset(-FIELD, -2, -FIELD), spot.offset(FIELD, 2, FIELD))) {
            if (!level.isLoaded(at)) continue;
            BlockState state = level.getBlockState(at);
            if (!ripe(state)) continue;
            double d = at.distToCenterSqr(c.position());
            if (d > REACH) {
                if (d < best) { best = d; far = at.immutable(); }
                continue;
            }
            if (cut >= HARVEST) continue;
            if (!AvatarKit.hasRoom(c)) {
                if (!i.full) AvatarPathService.say(maker, "bag_full", "%s's bag is full, so it stops working.", i.name);
                i.full = true;
                return;
            }
            if (harvest(c, level, at.immutable(), state, maker)) cut++;
        }
        i.full = false;
        if (cut > 0) c.swing(InteractionHand.MAIN_HAND);
        else if (far != null) c.getBrain().setMemory(MemoryModuleType.WALK_TARGET, new WalkTarget(far, 1, 1));
    }

    private static boolean ripe(BlockState s) {
        return s.getBlock() instanceof CropBlock crop ? crop.isMaxAge(s) : s.getBlock() instanceof NetherWartBlock && s.getValue(NetherWartBlock.AGE) == NetherWartBlock.MAX_AGE;
    }

    /** Claims and protections see an ordinary block break by the maker. One seed of the harvest goes back into the ground. */
    private static boolean harvest(CloneEntity c, ServerLevel level, BlockPos at, BlockState state, ServerPlayer maker) {
        if (!level.mayInteract(maker, at) || NeoForge.EVENT_BUS.post(new BlockEvent.BreakEvent(level, at, state, maker)).isCanceled()) return false;
        ItemStack seed = state.getBlock().getCloneItemStack(level, at, state);
        boolean sown = false;
        for (ItemStack s : Block.getDrops(state, level, at, null, c, c.getMainHandItem())) {
            if (!sown && s.is(seed.getItem())) { s.shrink(1); sown = true; }
            if (!s.isEmpty() && !AvatarKit.store(c, s)) c.spawnAtLocation(s);
        }
        level.levelEvent(2001, at, Block.getId(state));
        BlockState young = state.getBlock() instanceof CropBlock crop ? crop.getStateForAge(0) : state.getBlock().defaultBlockState();
        level.setBlockAndUpdate(at, sown ? young : net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
        return true;
    }
}
