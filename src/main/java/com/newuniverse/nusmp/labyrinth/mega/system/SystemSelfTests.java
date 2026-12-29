package com.newuniverse.nusmp.labyrinth.mega.system;

import com.newuniverse.nusmp.labyrinth.mega.MegaData;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: what is left of the System is tested in the real game by the CI server smoke test ({@code /multiverse mega selftest}). {@code system.extract} remembers a slain zombie in sector 0, uses a
 * core, and checks that a shadow exists with the servant tag, the owner and scaled health, that bosses, named creatures and non-player kills are refused, that the charge was spent and that one
 * shadow too many releases the first. {@code system.sync} round-trips the pop-up line and checks that no trace of the removed points acts on a player. Each test cleans up whatever happens.
 */
public final class SystemSelfTests {
    private SystemSelfTests() {}

    private static SelfTests.Result ok(String detail) { return SelfTests.Result.ok(detail); }

    private static SelfTests.Result fail(String detail) { return SelfTests.Result.fail(detail); }

    /** Registers the tests; called once from {@code SystemRegistry.init}. */
    public static void register() {
        SelfTests.register("system.sync", SystemSelfTests::sync);
        SelfTests.register("system.extract", SystemSelfTests::extract);
    }

    private static void reset(FakePlayer p) { p.getInventory().clearContent(); }

    private static SelfTests.Result sync(MinecraftServer server) {
        SystemNet.Toast t = SystemNet.Toast.of(ToastKind.REWARD, SystemText.TOAST_EXTRACTED, "x".repeat(200));
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        SystemNet.Toast.CODEC.encode(buf, t);
        SystemNet.Toast back = SystemNet.Toast.CODEC.decode(buf);
        if (!t.key().equals(back.key()) || ToastKind.fromCode(back.kind()) != ToastKind.REWARD) return fail("the pop-up changed in a round trip: " + t + " became " + back);
        if (back.args().get(0).length() != 96) return fail("an argument over the wire limit was not cut (it would kick the player)");
        CompoundTag old = new CompoundTag();
        old.putIntArray("points", new int[]{30, 30, 30, 30, 30});
        FakePlayer p = SelfTests.player(server.overworld(), "system_tester_old", 0, 100, 0);
        double health = p.getMaxHealth();
        p.setData(SystemAttachments.STATE, old);
        boolean kept = p.getData(SystemAttachments.STATE).getIntArray("points").length == 5;
        p.removeData(SystemAttachments.STATE);
        return kept && p.getMaxHealth() == health ? ok("the pop-up round-trips; saved points of an old world are kept and do nothing") : fail("the saved points of an old world were lost or still act");
    }

    // ------------------------------------------------------------------------------------------------ extraction
    private static SelfTests.Result extract(MinecraftServer server) {
        ServerLevel level = SelfTests.mega(server);
        if (level == null) return fail("no mega dimension");
        Sector s0 = MegaData.get(server).sector(0);
        if (s0 == null || s0.rooms.isEmpty()) return fail("sector 0 does not exist: run /multiverse mega expand first");
        if (!SystemConfig.enabled() || SystemConfig.get(SystemConfig.MAX_MINIONS) < 1) return ok("skipped: Shadow Cores are off or maxMinions is 0 in the config");
        Room room = s0.rooms.get(0);
        BlockPos at = room.center();
        level.getChunk(at.getX() >> 4, at.getZ() >> 4);
        FakePlayer p = SelfTests.player(level, "system_tester_extract", at.getX() + 0.5, at.getY(), at.getZ() + 0.5);
        reset(p);
        ShadowExtraction.clear();
        ShadowMinions.dismissAll(server, p.getUUID());
        List<Mob> toClean = new ArrayList<>();
        try {
            DamageSource byPlayer = level.damageSources().playerAttack(p);
            Zombie z = zombie(level, at, 3.5);
            if (!ShadowExtraction.record(z, byPlayer)) return fail("a zombie slain by the player in sector 0 was not remembered: " + ShadowExtraction.refusal(z, true));
            Zombie named = zombie(level, at, 3.5);
            named.setCustomName(net.minecraft.network.chat.Component.literal("Somebody"));
            Zombie persistent = zombie(level, at, 3.5);
            persistent.setPersistenceRequired();
            Zombie servant = zombie(level, at, 3.5);
            servant.addTag(ShadowMinions.TAG);
            Zombie tagged = zombie(level, at, 3.5);
            tagged.addTag("nusmp_wanderer");
            int before = ShadowExtraction.remembered();
            if (ShadowExtraction.record(named, byPlayer) || ShadowExtraction.record(persistent, byPlayer) || ShadowExtraction.record(servant, byPlayer)
                    || ShadowExtraction.record(tagged, byPlayer)) return fail("a named, persistent, servant or wandering-boss zombie was remembered");
            if (ShadowExtraction.record(zombie(level, at, 3.5), level.damageSources().generic())) return fail("a death no player caused was remembered");
            if (ShadowExtraction.remembered() != before) return fail("refused creatures were written into the ledger");
            if (ShadowExtraction.pending(p) == null) return fail("the zombie that fell 3.5 blocks away is not pending for the player");

            ItemStack core = ShadowCoreItem.create();
            p.setItemInHand(InteractionHand.MAIN_HAND, core);
            if (ShadowCoreItem.charges(core) != CoreCharges.START) return fail("a new core has " + ShadowCoreItem.charges(core) + " charges");
            ShadowExtraction.Result r = ShadowExtraction.use(p, core);
            if (r != ShadowExtraction.Result.RAISED) return fail("using the core next to a fresh kill gave " + r);
            List<Mob> shadows = ShadowMinions.of(server, p.getUUID());
            toClean.addAll(shadows);
            if (shadows.size() != 1) return fail("expected one shadow, found " + shadows.size());
            Mob shadow = shadows.get(0);
            if (!shadow.getTags().contains("nusmp_servant")) return fail("the shadow lacks the entity tag nusmp_servant");
            if (!p.getUUID().equals(ShadowMinions.ownerOf(shadow)) || !p.getUUID().equals(ShadowMinions.principal(shadow))) return fail("the shadow's owner is not the player");
            if (shadow.getType() != EntityType.ZOMBIE) return fail("the shadow is a " + shadow.getType() + ", not a zombie");
            double want = z.getMaxHealth() * SystemConfig.get(SystemConfig.MINION_STRENGTH);
            if (Math.abs(shadow.getMaxHealth() - want) > 0.01) return fail("the shadow has " + shadow.getMaxHealth() + " health, expected " + want);
            if (!ShadowMinions.isServant(shadow)) return fail("the faction rules would not recognise the shadow as a servant");
            if (ShadowCoreItem.charges(core) != CoreCharges.START - 1) return fail("the core has " + ShadowCoreItem.charges(core) + " charges after one extraction");
            if (ShadowExtraction.use(p, core) != ShadowExtraction.Result.NOTHING) return fail("using the core with nothing fallen did not report NOTHING");
            if (ShadowCoreItem.charges(core) != CoreCharges.START - 1) return fail("a failed use spent a charge");

            // the cap: a second and third shadow, then a fourth releases the first
            int cap = SystemConfig.get(SystemConfig.MAX_MINIONS);
            ItemStack spare = ShadowCoreItem.create();
            p.setItemInHand(InteractionHand.MAIN_HAND, spare);
            int raised = 1;
            for (int i = 0; i < cap; i++) {
                ShadowExtraction.record(zombie(level, at, 2.0 + i * 0.1), byPlayer);
                if (ShadowExtraction.use(p, spare) == ShadowExtraction.Result.RAISED) raised++;
            }
            List<Mob> now = ShadowMinions.of(server, p.getUUID());
            toClean.addAll(now);
            if (now.size() != Math.min(raised, cap)) return fail("after " + raised + " extractions the cap " + cap + " allows " + Math.min(raised, cap) + " shadows but " + now.size() + " exist");
            if (raised > cap && now.contains(shadow)) return fail("the oldest shadow was not released when the cap was passed");

            // a spent core is gone
            ItemStack last = ShadowCoreItem.create(1);
            p.setItemInHand(InteractionHand.MAIN_HAND, last);
            ShadowExtraction.record(zombie(level, at, 2.0), byPlayer);
            ShadowExtraction.use(p, last);
            toClean.addAll(ShadowMinions.of(server, p.getUUID()));
            if (!last.isEmpty()) return fail("a core with one charge left was not used up by its last extraction");
            return ok("a zombie slain by the player became a shadow (tag nusmp_servant, health " + shadow.getMaxHealth() + " of " + z.getMaxHealth() + "); named, persistent, servant, wandering-boss and non-player kills were refused; the charge was spent; the cap " + cap + " held; the last charge used the core up");
        } finally {
            for (Mob m : toClean) ShadowMinions.dismiss(m, false);
            ShadowMinions.dismissAll(server, p.getUUID());
            ShadowExtraction.clear();
            reset(p);
        }
    }

    private static Zombie zombie(ServerLevel level, BlockPos at, double dx) {
        Zombie z = EntityType.ZOMBIE.create(level);
        if (z == null) throw new IllegalStateException("a test zombie could not be created");
        z.moveTo(at.getX() + dx, at.getY(), at.getZ() + 0.5, 0f, 0f);
        return z;
    }
}
