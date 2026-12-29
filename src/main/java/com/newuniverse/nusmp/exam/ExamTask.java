package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.flight.BroomEntity;
import com.newuniverse.nusmp.flight.Flight;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForgeMod;

/** One player's part of one of the four small tests. The server decides; the client is told three numbers ({@code a, b, c}) when they change and draws from them. */
abstract class ExamTask {
    final ServerLevel level;
    final int copy;
    /** The middle of the player's ring. */
    final Vec3 mid;
    int age, a, b, c;
    boolean done;

    ExamTask(ServerLevel level, int copy, Vec3 mid) { this.level = level; this.copy = copy; this.mid = mid; }

    static ExamTask of(ExamRules.Test t, ServerLevel level, int copy, Vec3 mid, int ring, ServerPlayer p) {
        return switch (t) {
            case FLIGHT -> new Rings(level, copy, mid);
            case POWER -> new Wall(level, copy, mid, p);
            case AIM -> new Marks(level, copy, mid, ring);
            case SEED -> new Growing(level, copy, mid, p);
            case DUEL -> null;
        };
    }

    void start(ServerPlayer p) { }

    /** Only while the player is there. */
    abstract void tick(ServerPlayer p);

    abstract double percent();

    /** Leaves nothing behind; {@code p} may be null. */
    void close(ServerPlayer p) { }

    void ping(ServerPlayer p, SoundEvent s, float pitch) { p.playNotifySound(s, SoundSource.PLAYERS, 0.8f, pitch); }

    // ================================================================ 1: eight rings
    static final class Rings extends ExamTask {
        private static final ResourceLocation FLY = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "exam_flight");
        private double[] was;
        private int outside, broom;

        Rings(ServerLevel level, int copy, Vec3 mid) { super(level, copy, mid); }

        private double[] place(ServerPlayer p) {
            Vec3 m = ExamPlace.at(copy, 0, 0, 0);
            return new double[]{p.getX() - m.x, p.getY() + 0.9 - m.y, p.getZ() - m.z};
        }

        @Override
        void start(ServerPlayer p) {
            ExamDirector.put(p, level, ExamPlace.at(copy, -16, 0, 30), -90f);                     // on the sand before the first ring, looking at it
            lend(p);
        }

        /** A broom for who cannot fly or likes one better; without brooms on this server the air simply holds. */
        private void lend(ServerPlayer p) {
            if (Flight.brooms()) {
                BroomEntity e = BroomEntity.put(level, p, ItemStack.EMPTY);
                if (e != null && !p.startRiding(e)) e.discard();
            } else {
                var fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
                if (fly != null) fly.addOrUpdateTransientModifier(new AttributeModifier(FLY, 1, AttributeModifier.Operation.ADD_VALUE));
            }
        }

        @Override
        void tick(ServerPlayer p) {
            if (!p.isPassenger() && !p.mayFly() && ++broom >= 10) { broom = 0; lend(p); }
            double[] now = place(p);
            if (was != null && ExamRules.through(a, was, now, Math.max(1.6, Flight.broomSpeed() * 1.5))) {
                a++;
                outside = 0;
                ping(p, SoundEvents.NOTE_BLOCK_BELL.value(), 0.8f + a * 0.1f);
                done = a >= ExamRules.RINGS;
            }
            was = now;
            boolean out = Math.hypot(now[0], now[2]) > 41 || now[1] > 34 || now[1] < -2;
            outside = out ? outside + 1 : 0;
            if (outside > 100) {
                outside = 0;
                was = null;
                double[] r = ExamRules.flightRing(Math.max(0, a - 1));
                ExamDirector.put(p, level, ExamPlace.at(copy, r[0], r[1] - 0.9, r[2]), (float) Math.toDegrees(Math.atan2(-r[3], r[4])));
                lend(p);
            }
        }

        @Override double percent() { return 100.0 * a / ExamRules.RINGS; }

        @Override
        void close(ServerPlayer p) {
            if (p == null) return;
            var fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
            if (fly != null && fly.removeModifier(FLY) && !p.mayFly()) { p.getAbilities().flying = false; p.onUpdateAbilities(); }
            if (p.getVehicle() instanceof BroomEntity) p.stopRiding();
        }
    }

    // ================================================================ 2: the wall
    /** {@code a} hits used (the practice hit is the first), {@code b} rings broken by the best try, {@code c} rings of the last try. */
    static final class Wall extends ExamTask {
        final ExamRivalEntity wall;
        private double sum, par, best;
        private int window;

        Wall(ServerLevel level, int copy, Vec3 mid, ServerPlayer p) {
            super(level, copy, mid);
            wall = ExamRivalEntity.wall(level, p.getUUID());
            var size = wall.getAttribute(Attributes.SCALE);
            if (size != null) size.setBaseValue(8);                                              // as wide as the rings of the picture, which stands before it
            wall.moveTo(mid.x, mid.y, mid.z - 11.5, 0, 0);
            level.addFreshEntity(wall);
        }

        double par() { return par; }

        double best() { return best; }

        void hit(float damage) {
            if (done || damage <= 0) return;
            if (window == 0) window = ExamRules.HIT_TICKS;
            sum += damage;
        }

        @Override
        void tick(ServerPlayer p) {
            if (window == 0 || --window > 0) return;
            if (a == 0) par = Math.max(sum, ExamRules.leastPar(TensuraBridge.ep(p)));
            else {
                best = Math.max(best, sum);
                b = Math.max(b, c = ExamRules.wallRings(sum, par));
            }
            ping(p, a == 0 ? SoundEvents.ANVIL_LAND : SoundEvents.STONE_BREAK, a == 0 ? 1.4f : 0.6f);
            sum = 0;
            done = ++a > ExamRules.TRIES || b >= 5;
        }

        @Override double percent() { return 20.0 * b; }

        @Override void close(ServerPlayer p) { wall.discard(); }
    }

    // ================================================================ 3: ten marks
    /** {@code a} the marks that are gone (bits), {@code b} the ticks since the start, {@code c} the number of the marks' ways. */
    static final class Marks extends ExamTask {
        private int next;

        Marks(ServerLevel level, int copy, Vec3 mid, int ring) { super(level, copy, mid); c = ring; }

        void shoot(ServerPlayer p) {
            if (done || age < next) return;
            next = age + ExamRules.SHOT_TICKS - 1;                                                 // one tick of grace for the way here
            Vec3 e = p.getEyePosition().subtract(mid), l = p.getLookAngle();
            int late = Math.min(12, 4 + p.connection.latency() / 50);
            int hit = ExamRules.shot(new double[]{e.x, e.y, e.z}, new double[]{l.x, l.y, l.z}, age, late, c, a);
            if (hit < 0) return;
            a |= 1 << hit;
            ping(p, SoundEvents.ARROW_HIT_PLAYER, 1.2f);
            done = Integer.bitCount(a) >= ExamRules.MARKS;
        }

        @Override void tick(ServerPlayer p) { b = age; }

        @Override double percent() { return 100.0 * Integer.bitCount(a) / ExamRules.MARKS; }
    }

    // ================================================================ 4: the seed
    /** {@code a} the step, {@code b} 1 = thirsty, {@code c} 1 = planted. */
    static final class Growing extends ExamTask {
        final BlockPos pot;
        private final ExamRules.Seed seed;
        private int pour;
        /** The empty road: whatever is poured, nothing grows. */
        boolean dry;

        Growing(ServerLevel level, int copy, Vec3 mid, ServerPlayer p) {
            super(level, copy, mid);
            seed = new ExamRules.Seed(p.getRandom()::nextInt);
            pot = BlockPos.containing(mid.x, mid.y, mid.z + 4);
            block(true);
        }

        /** What the hand can click: the pot itself is drawn by the client. */
        private void block(boolean there) { DungeonGuard.internal(() -> level.setBlock(pot, there ? Blocks.BARRIER.defaultBlockState() : Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS)); }

        /** The use button on the pot: first the seed goes in, then mana. The game repeats a held button every four ticks. */
        void use() {
            if (c == 0) c = 1; else pour = 6;
        }

        void spell(ServerPlayer p) { if (c == 1 && p.distanceToSqr(Vec3.atCenterOf(pot)) < 256) seed.spell(); }

        @Override
        void tick(ServerPlayer p) {
            if (c == 0) return;
            boolean pours = pour > 0 && TensuraBridge.magicule(p) > 1;
            if (pour > 0) pour--;
            if (pours) TensuraBridge.drainMagicule(p, 0.02 / 20);
            int was = a;
            if (seed.tick(pours) && !dry) ping(p, seed.step > was ? SoundEvents.BONE_MEAL_USE : seed.step < was ? SoundEvents.CROP_BREAK : SoundEvents.AZALEA_LEAVES_STEP, 1f);
            if (dry) seed.step = 0;
            a = seed.step;
            b = seed.thirsty ? 1 : 0;
            done = a >= ExamRules.STEPS;
        }

        @Override double percent() { return 100.0 * a / ExamRules.STEPS; }

        @Override void close(ServerPlayer p) { block(false); }
    }
}
