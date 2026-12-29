package com.newuniverse.nusmp.book;

import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/** Spells that did not do what their page says (docs/owner/grimoires/fault_numbers.md): one SERVER switch, {@code serverconfig/anime_multiverse/spell-fixes-server.toml}. */
public final class SpellFixes {
    private SpellFixes() {}

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ON;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("magic");
        ON = b.comment("Repaired spells: dashes stop at walls, Switching pulls, Feral Claws hits what is in front, Voodoo Kingdom's rain passes over creative players, a 1 ends Gambler's Fallacy,",
                "rows of stone run along the ground, Hawk Strike reaches its foe, the point of the Wedge Wall looks at the enemy. false = as before.").define("spellFixes", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean on() {
        try { return ON.get(); } catch (IllegalStateException notLoaded) { return true; }
    }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/spell-fixes-server.toml");
        SelfTests.register("spellfix.dash", SpellFixes::dashTest);
        SelfTests.register("spellfix.pull", SpellFixes::pullTest);
    }

    /** Where a dash along {@code dir} ends (null: less than {@code min} blocks of room). Every dash of the grimoires asks here. */
    static Vec3 dashEnd(ServerPlayer p, Vec3 dir, double dist, double min) {
        AABB box = p.getBoundingBox();
        DashRules.Free free = (d, lift) -> p.level().noCollision(p, box.move(dir.x * d, dir.y * d + lift, dir.z * d));
        double[] r = on() ? DashRules.reach(dist, min, free) : DashRules.landing(dist, min, free);
        return r == null ? null : p.position().add(dir.scale(r[0])).add(0, r[1], 0);
    }

    /** A dash of 9 blocks at a wall 4 blocks away ends before it, a single block in the way does not end it, and with free air it goes the whole way. */
    private static SelfTests.Result dashTest(MinecraftServer server) {
        ServerLevel level = server.overworld();
        ServerPlayer p = SelfTests.standIn(level, "spellfix_dash", 0.5, 250, 0.5);
        Vec3 dir = new Vec3(0, 0, 1);
        BlockPos low = new BlockPos(0, 250, 4);
        try {
            Vec3 open = dashEnd(p, dir, 9, 1);
            level.setBlockAndUpdate(low, Blocks.STONE.defaultBlockState());
            Vec3 over = dashEnd(p, dir, 9, 1);
            level.setBlockAndUpdate(low.above(), Blocks.STONE.defaultBlockState());
            level.setBlockAndUpdate(low.above(2), Blocks.STONE.defaultBlockState());
            Vec3 wall = dashEnd(p, dir, 9, 1);
            if (!on()) return SelfTests.Result.ok("magic.spellFixes is off on this server");
            if (open == null || Math.abs(open.z - 9.5) > 1e-6) return SelfTests.Result.fail("in free air the dash ends at " + open);
            if (over == null || Math.abs(over.z - 9.5) > 1e-6) return SelfTests.Result.fail("a single block ends the dash at " + over);
            if (wall == null || wall.z > 3.8) return SelfTests.Result.fail("a wall at z 4 does not stop the dash: " + wall);
            return SelfTests.Result.ok("a dash runs 9 blocks, over one block, and stops at a wall (" + wall.z + ")");
        } finally {
            for (int y = 0; y < 3; y++) level.setBlockAndUpdate(low.above(y), Blocks.AIR.defaultBlockState());
        }
    }

    /** Switching and a hook (a push below 0) pull a foe to the caster, a pushing magic pushes it away. */
    private static SelfTests.Result pullTest(MinecraftServer server) {
        ServerPlayer p = SelfTests.standIn(server.overworld(), "spellfix_pull", 0.5, 250, 0.5);
        double[] z = new double[3];
        for (int k = 0; k < 3; k++) {
            Pig pig = EntityType.PIG.create(server.overworld());
            if (pig == null) return SelfTests.Result.fail("no pig");
            pig.setPos(0.5, 250, 4.5);
            (k == 2 ? ElementBook.knock(-0.9) : WikiBooks.rider(k == 0 ? MagicType.SWITCHING : MagicType.WATER)).apply(pig, p);
            z[k] = pig.getDeltaMovement().z;
        }
        if (z[1] <= 0) return SelfTests.Result.fail("push moves the foe " + z[1]);
        if (on() != z[2] < 0) return SelfTests.Result.fail("a hook moves the foe " + z[2]);
        return on() == z[0] < 0 ? SelfTests.Result.ok("Switching moves the foe " + z[0] + ", a push " + z[1]) : SelfTests.Result.fail("Switching moves the foe " + z[0]);
    }
}
