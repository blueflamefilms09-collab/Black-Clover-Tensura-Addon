package com.newuniverse.nusmp.labyrinth.mega.twist;

import com.newuniverse.nusmp.dungeon.DungeonGuard;
import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SignBlockEntity;

/** Why: on a real floor: the sign is written and its words change, a fallen monster angers the one beside it, a blow heals, and a rule only holds where it should. */
public final class TwistSelfTests {
    private TwistSelfTests() {}

    public static void register() { SelfTests.register("dungeon.twist", TwistSelfTests::twist); }

    private static SelfTests.Result fail(String d) { return SelfTests.Result.fail(d); }

    private static SelfTests.Result twist(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        if (!FloorTwists.on()) return SelfTests.Result.ok("floor twists are switched off");
        for (Sector s : MegaData.get(server).sectors()) {
            BlockPos pad = s.isFloor() && SectorGenerator.playable(s) ? SectorGenerator.padOf(s) : null;
            if (pad == null) continue;
            FloorTwist was = FloorTwists.force(FloorTwist.VENGEFUL);
            Mob a = null, b = null;
            BlockPos at = null;
            boolean mine = false;
            try {
                level.getChunk(pad);
                int floor = s.firstFloor();
                if (!FloorTwists.is(FloorTwist.VENGEFUL, floor) || FloorTwists.is(FloorTwist.SEALED, floor) || FloorTwists.is(FloorTwist.VENGEFUL, 0)) return fail("the rule holds in the wrong place");
                a = mob(level, pad);
                b = mob(level, pad.offset(1, 0, 0));
                if (a == null || b == null) return fail("no monster could be placed");
                if (FloorTwists.anger(level, a) < 1 || !b.hasEffect(MobEffects.DAMAGE_BOOST) || a.hasEffect(MobEffects.DAMAGE_BOOST)) return fail("a fallen monster did not anger the one beside it");
                b.setHealth(1f);
                FloorTwists.drink(b, 10f);
                if (Math.abs(b.getHealth() - 4f) > 0.01f) return fail("a blow of 10 healed to " + b.getHealth() + " and not to 4");
                boolean stood = BlockPos.betweenClosedStream(pad.offset(-4, 0, -4), pad.offset(4, 0, 4)).anyMatch(c -> level.getBlockState(c).is(Blocks.WARPED_SIGN));
                at = FloorTwists.sign(level, s, FloorTwist.VENGEFUL, 1);
                mine = !stood;
                if (at == null) return SelfTests.Result.ok("the rules hold; the landing of floor " + floor + " has no free cell for a sign");
                if (!at.equals(FloorTwists.sign(level, s, FloorTwist.CROWNED, 1))) return fail("a second sign was put up beside the first");
                String second = level.getBlockEntity(at) instanceof SignBlockEntity x ? x.getFrontText().getMessage(1, false).getString() : "nothing";
                if (!second.equals(FloorTwist.CROWNED.title)) return fail("the sign says " + second);
                return SelfTests.Result.ok("sign, anger and healing hold on floor " + floor);
            } finally {
                FloorTwists.force(was);
                if (a != null) a.discard();
                if (b != null) b.discard();
                BlockPos sign = at;
                if (mine && sign != null) DungeonGuard.internal(() -> level.removeBlock(sign, false));
            }
        }
        return SelfTests.Result.ok("no finished floor to read a sign on");
    }

    private static Mob mob(ServerLevel level, BlockPos at) {
        Mob m = EntityType.HUSK.create(level);
        if (m == null) return null;
        m.setNoAi(true);
        m.moveTo(at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0f, 0f);
        return level.addFreshEntity(m) ? m : null;
    }
}
