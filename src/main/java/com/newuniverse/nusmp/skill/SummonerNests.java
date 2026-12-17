package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.skill.rules.SummonerSpecials;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Why: Tsubame's Nest Building (pack file 2): up to ten nests; the owner may fly to one after a 2 s cast, not in combat, 20 s apart. Its awakened Homing flies the whole team within 32 blocks to the nearest
 * nest at once, even in combat. Nests are saved in the player's own data (a list of at most ten dimension and position entries). Same dimension only. Server side; the command and later the grimoire only ask.
 * Cost (rule 11): a nest is one list entry; a pending flight is one int check every 10 ticks for its owner; Homing teleports at most 24 players.
 */
public final class SummonerNests {
    private SummonerNests() {}

    private static final String K_LIST = "nusmp_nests", K_NEXT = "nusmp_nest_next", K_AT = "nusmp_nest_at", K_IDX = "nusmp_nest_idx";

    private static ListTag list(ServerPlayer p) {
        var d = p.getPersistentData();
        if (!d.contains(K_LIST, Tag.TAG_LIST)) d.put(K_LIST, new ListTag());
        return d.getList(K_LIST, Tag.TAG_COMPOUND);
    }

    /** A nest where the owner stands; the eleventh replaces the oldest. */
    static void place(ServerPlayer p) {
        ListTag l = list(p);
        CompoundTag n = new CompoundTag();
        n.putString("d", p.level().dimension().location().toString());
        n.putDouble("x", p.getX()); n.putDouble("y", p.getY()); n.putDouble("z", p.getZ());
        l.add(n);
        while (l.size() > SummonerSpecials.MAX_NESTS) l.remove(0);
        SkillFx.burst(p.serverLevel(), p.position().add(0, 0.5, 0), false, 6, 0.4);
    }

    public static int count(ServerPlayer p) { return list(p).size(); }

    private static CompoundTag nearest(ServerPlayer p) {
        String dim = p.level().dimension().location().toString();
        CompoundTag best = null;
        double bestD = Double.MAX_VALUE;
        ListTag l = list(p);
        for (int i = 0; i < l.size(); i++) {
            CompoundTag n = l.getCompound(i);
            if (!dim.equals(n.getString("d"))) continue;
            double d = p.distanceToSqr(n.getDouble("x"), n.getDouble("y"), n.getDouble("z"));
            if (d < bestD) { bestD = d; best = n; }
        }
        return best;
    }

    /** {@code /multiverse summoner nest go <n>}: the cast starts (2 s), refused in combat or during the wait. */
    static Component go(ServerPlayer p, int oneBased) {
        if (SummonerSkill.holder(p) == null) return Component.literal("Only a Summoner has nests.");
        ListTag l = list(p);
        if (oneBased < 1 || oneBased > l.size()) return Component.literal("You have " + l.size() + " nest(s); choose 1 to " + Math.max(1, l.size()) + ".");
        if (!p.level().dimension().location().toString().equals(l.getCompound(oneBased - 1).getString("d"))) return Component.literal("That nest is in another dimension.");
        long now = p.level().getGameTime();
        if (now < p.getPersistentData().getLong(K_NEXT) && p.getPersistentData().getLong(K_NEXT) - now < 40_000L) return Component.literal("The nest flight is still waiting: " + (p.getPersistentData().getLong(K_NEXT) - now) / 20 + " s.");
        if (p.tickCount - p.getLastHurtByMobTimestamp() < 200) return Component.literal("You cannot fly to a nest in combat.");
        p.getPersistentData().putLong(K_AT, now + SummonerSpecials.NEST_CAST_TICKS);
        p.getPersistentData().putInt(K_IDX, oneBased - 1);
        return Component.literal("Flying to nest " + oneBased + " in 2 seconds. Do not get hit.");
    }

    /** Every 10 ticks: finishes a flight whose cast is over (it breaks when the player is hit during the cast). */
    static void tick(ServerPlayer p) {
        var d = p.getPersistentData();
        long at = d.getLong(K_AT);
        if (at <= 0 || p.level().getGameTime() < at) return;
        d.putLong(K_AT, 0L);
        if (p.tickCount - p.getLastHurtByMobTimestamp() < SummonerSpecials.NEST_CAST_TICKS) { p.displayClientMessage(Component.literal("The flight broke: you were hit."), true); return; }
        ListTag l = list(p);
        int i = d.getInt(K_IDX);
        if (i < 0 || i >= l.size()) return;
        CompoundTag n = l.getCompound(i);
        if (!p.level().dimension().location().toString().equals(n.getString("d"))) return;
        p.teleportTo(n.getDouble("x"), n.getDouble("y"), n.getDouble("z"));
        d.putLong(K_NEXT, p.level().getGameTime() + SummonerSpecials.NEST_GO_WAIT_TICKS);
    }

    /** Homing (Tsubame's awakened move): every player within 32 blocks, the owner first, flies to the owner's nearest nest at once. Returns how many. */
    static int homing(ServerPlayer owner) {
        CompoundTag n = nearest(owner);
        if (n == null) return 0;
        int c = 0;
        for (ServerPlayer q : SkillTargets.playersAround(owner, owner.position(), SummonerSpecials.HOMING_RADIUS)) {
            if (c >= 24) break;
            if (q != owner && !q.isAlliedTo(owner)) continue;   // the team: the owner and their allies
            q.teleportTo(n.getDouble("x"), n.getDouble("y"), n.getDouble("z"));
            c++;
        }
        return c;
    }
}
