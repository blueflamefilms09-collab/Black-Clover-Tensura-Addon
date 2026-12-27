package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.item.NUItems;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Why: the server half of the win: who is paid ({@link NamelessLoot#qualifies}), the pending picks (saved on the player, so a restart or a death does not lose them), the sceptre roll, and the
 * validated pick that teaches the chosen Tensura skill. Server thread only; per-player state is the saved tag plus one "last ask" tick per UUID (dropped on logout). Cost: one tag read/write and
 * one packet per paid player per kill; nothing per tick.
 */
public final class NamelessReward {
    private NamelessReward() {}

    private static final String KEY = "nm_veldanava_picks";
    /** One entry per pending pick, oldest first: {difficulty, 1 = great fight, then the offered skills once they were drawn}. Saved, so closing the screen or logging in again shows the same skills. */
    private static final String OFFERS = "nm_veldanava_offers";
    private static final Map<UUID, Long> LAST_ASK = new HashMap<>();

    private static CompoundTag data(ServerPlayer p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG)) root.put(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG, new CompoundTag());
        return root.getCompound(net.minecraft.world.entity.player.Player.PERSISTED_NBT_TAG);
    }

    public static int pending(ServerPlayer p) { return data(p).getInt(KEY); }

    static void setPending(ServerPlayer p, int n) { data(p).putInt(KEY, Math.max(0, Math.min(NamelessLoot.MAX_PENDING, n))); }

    /** Bit i = the player owns pool skill i. */
    static long ownedMask(ServerPlayer p) {
        long m = 0L;
        var skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return 0L;
        for (int i = 0; i < NamelessLoot.POOL.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(NamelessLoot.POOL.get(i).id());
            if (id != null && skills.getSkill(id).isPresent()) m |= 1L << i;
        }
        return m;
    }

    /** Bit i = pool skill i exists in this game's skill registry. */
    public static long availableMask() {
        long m = 0L;
        for (int i = 0; i < NamelessLoot.POOL.size(); i++) {
            ResourceLocation id = ResourceLocation.tryParse(NamelessLoot.POOL.get(i).id());
            if (id != null && SkillAPI.getSkillRegistry().get(id) != null) m |= 1L << i;
        }
        return m;
    }

    private static int step(ServerPlayer p) { return com.newuniverse.nusmp.modeladder.ModeLadderConfig.enabled() ? com.newuniverse.nusmp.modeladder.LadderRules.reward(com.newuniverse.nusmp.modeladder.ModeLadder.state(p).step()) : 0; }
    private static ListTag offers(ServerPlayer p) { return data(p).getList(OFFERS, Tag.TAG_INT_ARRAY); }

    /** The offer of the oldest pending pick, drawn once and saved; {step, great, skills...}. A pick from before 7.49.0 has none yet: it gets one of the player's difficulty now. */
    static int[] current(ServerPlayer p) {
        ListTag l = offers(p); int[] o = l.isEmpty() ? new int[]{step(p), 0} : l.getIntArray(0); if (o.length < 2) o = new int[]{step(p), 0};
        long free = availableMask() & ~ownedMask(p); boolean any = false; for (int i = 2; i < o.length; i++) any |= o[i] >= 0 && o[i] < NamelessLoot.POOL.size() && (free >> o[i] & 1L) != 0;
        if (!any) {
            int[] d = NamelessLoot.draw(o[0], o[1] != 0, ownedMask(p), availableMask(), p.getRandom()::nextInt); int[] n = new int[d.length + 2]; n[0] = o[0]; n[1] = o[1]; System.arraycopy(d, 0, n, 2, d.length); o = n;
            if (l.isEmpty()) l.add(new IntArrayTag(o)); else l.set(0, new IntArrayTag(o));
            data(p).put(OFFERS, l);
        }
        return o;
    }
    /** Admin: throws every pending pick and its skills away. */
    static void clear(ServerPlayer p) { data(p).remove(KEY); data(p).remove(OFFERS); }

    /** Sends the menu to the player when they have a pick pending (no-op otherwise). */
    public static void offer(ServerPlayer p) { offer(p, 0); }
    /** The same with another host in the hall. */
    public static void offer(ServerPlayer p, int host) {
        int n = pending(p);
        if (n <= 0) return;
        if (!NamelessConfig.skillsByDifficulty()) { NamelessNet.send(p, new NamelessNet.Offer(n, ownedMask(p), availableMask() & (1L << NamelessLoot.OLD_POOL) - 1, 0, false, new int[0])); return; }
        int[] o = current(p); if (o.length < 3) { p.sendSystemMessage(Component.literal("Veldanava has nothing left to teach you: you already know every skill in his hall.").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE)); NamelessNet.send(p, new NamelessNet.Offer(0, ownedMask(p), availableMask(), 0, false, new int[0])); return; }      // an open hall closes
        NamelessNet.send(p, new NamelessNet.Offer(n, ownedMask(p), availableMask(), o[0], o[1] != 0, java.util.Arrays.copyOfRange(o, 2, o.length), host));
    }

    /** The kill is paid: each qualifying fighter gets the picks and rolls for the sceptre. Returns how many players were paid. */
    public static int pay(java.util.List<ServerPlayer> fighters, java.util.Set<UUID> great, java.util.function.DoubleSupplier rng) {
        int paid = 0;
        for (ServerPlayer p : fighters) {
            if (p.isCreative() || p.isSpectator()) continue;
            grant(p, NamelessConfig.skillPicks(), step(p), great.contains(p.getUUID()));
            p.sendSystemMessage(Component.literal("The King of the Dead is gone. Veldanava opens his hall to you: choose one skill.").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
            if (NamelessLoot.rollSceptre(NamelessConfig.sceptreChance(), rng)) giveSceptre(p);
            offer(p);
            if (great.contains(p.getUUID())) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "nameless.great");
            paid++;
        }
        return paid;
    }

    /** Adds picks with the difficulty they were won on; the skills are drawn when the hall opens for that pick. */
    public static void grant(ServerPlayer p, int picks, int step, boolean great) {
        int had = pending(p), now = NamelessLoot.addPending(had, picks); ListTag l = offers(p); while (l.size() > had) l.remove(l.size() - 1);
        while (l.size() < had) l.add(new IntArrayTag(new int[]{step(p), 0})); for (int i = had; i < now; i++) l.add(new IntArrayTag(new int[]{step, great ? 1 : 0}));
        data(p).put(OFFERS, l); setPending(p, now);
    }

    public static void giveSceptre(ServerPlayer p) {
        ItemStack s = new ItemStack(NUItems.NAMELESS_SCEPTRE.get());
        com.newuniverse.nusmp.item.WeaponEngravings.engrave(s, p.level().registryAccess());
        if (!p.addItem(s.copy())) {
            ItemEntity e = new ItemEntity(p.serverLevel(), p.getX(), p.getY() + 0.5, p.getZ(), s.copy());
            e.setPickUpDelay(0);
            p.serverLevel().addFreshEntity(e);
        }
        p.sendSystemMessage(Component.literal("A hollow sceptre of bone and violet fire lies in your hands: the Hollow Sovereign's Sceptre.").withStyle(net.minecraft.ChatFormatting.LIGHT_PURPLE));
    }

    /** The validated pick: false (and nothing changes) for anything illegal. */
    public static boolean onPick(ServerPlayer p, int index) {
        if (p == null || !p.isAlive() || p.connection == null) return false;
        long now = p.serverLevel().getGameTime();
        Long last = LAST_ASK.get(p.getUUID());
        if (last != null && now - last < NamelessLoot.MIN_GAP_TICKS) return false;
        LAST_ASK.put(p.getUUID(), now);
        int pend = pending(p);
        if (!NamelessLoot.canPick(index, pend, ownedMask(p), availableMask()) || !offered(p, index)) { answer(p); return false; }
        ResourceLocation id = ResourceLocation.tryParse(NamelessLoot.POOL.get(index).id());
        var sk = id == null ? null : SkillAPI.getSkillRegistry().get(id);
        var skills = SkillAPI.getSkillsFrom(p);
        if (sk == null || skills == null) return false;
        skills.learnSkill(sk.createDefaultInstance(), Component.literal("Chosen at the Veldanava menu"));
        if ((ownedMask(p) >> index & 1L) == 0) { answer(p); return false; }      // something refused the skill: the pick is not lost
        setPending(p, pend - 1); ListTag l = offers(p); if (!l.isEmpty()) { l.remove(0); data(p).put(OFFERS, l); }
        p.sendSystemMessage(Component.literal("You learned " + NamelessLoot.POOL.get(index).name() + ".").withStyle(net.minecraft.ChatFormatting.GOLD));
        answer(p);
        return true;
    }

    /** After an ask the screen always hears back: the next offer, or that nothing is left (it closes). */
    private static void answer(ServerPlayer p) { if (pending(p) > 0) offer(p); else NamelessNet.send(p, new NamelessNet.Offer(0, ownedMask(p), availableMask(), 0, false, new int[0])); }
    private static boolean offered(ServerPlayer p, int index) {
        if (!NamelessConfig.skillsByDifficulty()) return index < NamelessLoot.OLD_POOL;
        int[] o = current(p); for (int i = 2; i < o.length; i++) if (o[i] == index) return true;
        return false;
    }

    public static void forget(UUID id) { LAST_ASK.remove(id); }
}
