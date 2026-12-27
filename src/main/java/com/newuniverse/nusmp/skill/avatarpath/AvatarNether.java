package com.newuniverse.nusmp.skill.avatarpath;

import com.newuniverse.nusmp.skill.avatarpath.AvatarMind.Need;
import io.github.manasmods.tensura.entity.human.CloneEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.PortalShape;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;

import java.util.Optional;

/**
 * Its journeys to the Nether: it builds a real portal of ten obsidian beside its home, steps through, gathers ore, glowstone and wart for some minutes, and comes back the way it went.
 * Tensura's clones cannot change worlds, so the avatar is stored and set out again on the other side, as when it follows its maker. One crossing a minute on the whole server; the far side is
 * loaded in the background first.
 */
final class AvatarNether {
    private AvatarNether() {}

    static final int STAY = 600;                                                    // looks of 10 ticks
    private static long lastTrip = -1200;

    /** Lava turned to obsidian with its two buckets, as a player casts a portal. */
    static boolean scoop(CloneEntity c, ServerLevel level, BlockPos at, ServerPlayer maker) {
        if (!level.getFluidState(at).isSource() || AvatarKit.count(c, Items.OBSIDIAN) >= 14 || AvatarKit.count(c, Items.WATER_BUCKET) == 0 || !AvatarHands.mayTouch(level, maker, at) || !AvatarKit.hasRoom(c)) return false;
        level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
        AvatarKit.store(c, new ItemStack(Items.OBSIDIAN));
        level.playSound(null, at, net.minecraft.sounds.SoundEvents.LAVA_EXTINGUISH, net.minecraft.sounds.SoundSource.BLOCKS, 0.6f, 1.6f);
        return true;
    }

    /** Where the portal stands: on the side of the house its garden is not. */
    private static BlockPos site(AvatarMind m) { return AvatarLife.world(m, -AvatarHouse.half(m.homeStyle) - 5, 1, 3); }

    private static ServerLevel other(ServerLevel level) { return level.getServer().getLevel(level.dimension() == Level.NETHER ? Level.OVERWORLD : Level.NETHER); }

    static boolean go(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, AvatarLife.Job j, ServerPlayer maker) {
        switch (j.phase) {
            case 0 -> {
                j.doing = "building a Nether portal";
                BlockPos at = m.portal != 0 ? BlockPos.of(m.portal) : site(m);
                if (!AvatarLife.go(c, level, j, at, 3.5)) return j.stuck <= 40;
                if (level.getBlockState(at).is(Blocks.NETHER_PORTAL)) { j.phase = 1; return true; }
                m.portal = 0;
                return raise(c, level, i, m, j, maker);
            }
            case 1 -> {
                j.doing = "stepping through the portal";
                return cross(c, level, i, m, j, maker, BlockPos.of(m.portal));
            }
            case 3 -> {
                if (level.dimension() != Level.NETHER) { j.count = 1; return false; }
                j.doing = "searching the Nether";
                if (j.wait++ > STAY || !AvatarKit.hasRoom(c) || m.need(Need.FOOD) < 25 || c.getHealth() < c.getMaxHealth() * 0.5f) { j.phase = 4; j.age = 0; j.heading = null; return true; }
                return loot(c, level, m, j, maker);
            }
            default -> {
                if (level.dimension() != Level.NETHER) { j.count = 1; return false; }
                j.doing = "on its way home from the Nether";
                BlockPos back = BlockPos.of(m.netherPortal);
                if (!AvatarLife.go(c, level, j, back, 3) && j.stuck <= 60) return true;
                if (j.age > 1100) j.age = 1000;                                       // it never gives this up: nobody stays down there
                return cross(c, level, i, m, j, maker, back);
            }
        }
    }

    /** The frame without its corners, block by block, then the fire. */
    private static boolean raise(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, AvatarLife.Job j, ServerPlayer maker) {
        BlockPos in = site(m);
        Direction.Axis axis = m.homeTurn % 2 == 0 ? Direction.Axis.X : Direction.Axis.Z;
        Direction side = Direction.fromAxisAndDirection(axis, Direction.AxisDirection.POSITIVE);
        BlockPos[] frame = {in.below(), in.relative(side).below(), in.relative(side.getOpposite()), in.relative(side.getOpposite()).above(), in.relative(side.getOpposite()).above(2), in.relative(side, 2),
                in.relative(side, 2).above(), in.relative(side, 2).above(2), in.above(3), in.relative(side).above(3)};
        for (BlockPos p : new BlockPos[]{in, in.above(), in.above(2), in.relative(side), in.relative(side).above(), in.relative(side).above(2)}) {
            BlockState s = level.getBlockState(p);
            if (s.isAir()) continue;
            if (!s.canBeReplaced() && !AvatarLife.rock(s) || !AvatarHands.dig(c, level, maker, p)) return ++j.count < 0;
            return true;
        }
        for (BlockPos p : frame) {
            BlockState s = level.getBlockState(p);
            if (s.is(Blocks.OBSIDIAN)) continue;
            if (!s.canBeReplaced()) {
                if (!AvatarLife.rock(s) || !AvatarHands.dig(c, level, maker, p)) return !AvatarLife.rock(s) ? false : ++j.digging < 30;
                return true;
            }
            if (AvatarKit.count(c, Items.OBSIDIAN) == 0) return false;
            if (AvatarHands.place(c, level, maker, p, Blocks.OBSIDIAN.defaultBlockState())) AvatarKit.use(c, Items.OBSIDIAN, 1);
            else if (!AvatarHands.spent(level) && ++j.digging > 30) return false;
            return true;
        }
        if (AvatarKit.count(c, Items.FLINT_AND_STEEL) == 0 && !AvatarBook.of(level).obtain(c, Items.FLINT_AND_STEEL, 1, true, 1, new int[]{AvatarBook.TRIES})) return false;
        Optional<PortalShape> shape = net.neoforged.neoforge.event.EventHooks.onTrySpawnPortal(level, in, PortalShape.findEmptyPortalShape(level, in, axis));
        if (shape.isEmpty()) return false;
        shape.get().createPortalBlocks();
        level.playSound(null, in, net.minecraft.sounds.SoundEvents.FLINTANDSTEEL_USE, net.minecraft.sounds.SoundSource.BLOCKS, 1, 1);
        m.portal = in.asLong();
        AvatarLife.say(maker, i, "portal", "I have built a portal to the Nether. Wish me luck.");
        return true;
    }

    private static boolean cross(CloneEntity c, ServerLevel level, AvatarRoster.Individual i, AvatarMind m, AvatarLife.Job j, ServerPlayer maker, BlockPos portal) {
        ServerLevel to = other(level);
        var held = AvatarPathService.held(maker);
        if (to == null || held.isEmpty()) return false;
        boolean down = to.dimension() == Level.NETHER;
        long now = level.getGameTime();
        if (now - lastTrip < 1200 && now >= lastTrip && down) { j.age--; return true; }                             // one new crossing a minute on the whole server
        double scale = net.minecraft.world.level.dimension.DimensionType.getTeleportationScale(level.dimensionType(), to.dimensionType());
        BlockPos there = !down && m.portal != 0 ? BlockPos.of(m.portal) : to.getWorldBorder().clampToBounds(portal.getX() * scale, portal.getY(), portal.getZ() * scale);
        AvatarLanding.open(to, there, i.id);
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (to.getChunkSource().getChunkNow((there.getX() >> 4) + x, (there.getZ() >> 4) + z) == null) { j.age--; return true; }
        BlockPos arrive = !down && to.getBlockState(there).is(Blocks.NETHER_PORTAL) ? there : null;                  // the way home is known: no search
        if (arrive == null) arrive = to.getPortalForcer().findClosestPortalPosition(there, down, to.getWorldBorder()).filter(p -> p.closerThan(there, down ? 16 : 64)).orElse(null);
        if (arrive == null) arrive = to.getPortalForcer().createPortal(there, m.homeTurn % 2 == 0 ? Direction.Axis.X : Direction.Axis.Z).map(r -> r.minCorner).orElse(null);
        if (arrive == null) return false;
        lastTrip = now;
        if (down) m.netherPortal = arrive.asLong();
        Vec3 at = Vec3.atBottomCenterOf(arrive);
        for (Direction d : Direction.Plane.HORIZONTAL) if (AvatarHands.stand(to, arrive.relative(d))) { at = Vec3.atBottomCenterOf(arrive.relative(d)); break; }
        AvatarPathService.snapshot(c, i);
        i.out = false;
        i.generation++;
        c.discard();
        if (!AvatarPathService.deploy(maker, held.get(), i, to, at)) return false;
        to.playSound(null, arrive, net.minecraft.sounds.SoundEvents.PORTAL_TRAVEL, net.minecraft.sounds.SoundSource.NEUTRAL, 0.2f, 1);
        j.phase = down ? 3 : 5;
        j.age = j.wait = j.stuck = 0;
        j.heading = null;
        j.search = null;
        j.todo.clear();
        if (down) com.newuniverse.nusmp.quests.NusmpEvents.fire(maker, "avatarpath.nether");
        else {
            m.netherPortal = 0;
            m.run(Need.FUN, 80);
            m.xp += 10;
            m.count(AvatarMind.Goal.NETHER);
            AvatarLife.say(maker, i, "nether_back", "I was in the Nether, and I came back.");
            j.goal = null;
        }
        return true;
    }

    private static boolean treasure(BlockState s) {
        return s.is(Tags.Blocks.ORES) || s.is(Blocks.GLOWSTONE) || s.is(Blocks.ANCIENT_DEBRIS) || s.is(Blocks.GILDED_BLACKSTONE) || AvatarLife.ripe(s);
    }

    private static boolean loot(CloneEntity c, ServerLevel level, AvatarMind m, AvatarLife.Job j, ServerPlayer maker) {
        if (j.todo.isEmpty()) {
            if (j.search == null) j.search = new AvatarHands.Search(c.blockPosition(), 1, 1, AvatarNether::treasure);
            if (!j.search.step(level)) return true;
            for (BlockPos p : j.search.found) {
                if (j.bad.contains(p.asLong()) || j.todo.size() >= 10) continue;
                for (Direction d : Direction.values()) if (AvatarHands.stand(level, p.relative(d).below(d == Direction.UP ? 0 : 1)) || AvatarHands.stand(level, p.relative(d))) { j.todo.add(p); break; }
            }
            j.search = null;
            if (j.todo.isEmpty()) { j.wait += 60; AvatarLife.wander(c, level); return true; }
        }
        BlockPos p = j.todo.peek();
        if (!treasure(level.getBlockState(p))) { j.todo.poll(); return true; }
        if (!AvatarLife.go(c, level, j, p, 3.5)) { if (j.stuck > 13) { j.bad.add(p.asLong()); j.todo.poll(); j.stuck = 0; } return true; }
        int r = AvatarLife.mineAt(c, level, j, p, maker);
        if (r != 0) { j.todo.poll(); j.bad.add(p.asLong()); if (r > 0) { j.count++; m.xp += 1.5f; } }
        return true;
    }
}
