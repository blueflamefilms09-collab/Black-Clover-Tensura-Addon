package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.item.NUItems;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.nbt.CompoundTag;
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

    /** Sends the menu to the player when they have a pick pending (no-op otherwise). */
    public static void offer(ServerPlayer p) {
        int n = pending(p);
        if (n > 0) NamelessNet.send(p, new NamelessNet.Offer(n, ownedMask(p), availableMask()));
    }

    /** The kill is paid: each qualifying fighter gets the picks and rolls for the sceptre. Returns how many players were paid. */
    public static int pay(java.util.List<ServerPlayer> fighters, java.util.function.DoubleSupplier rng) {
        int paid = 0;
        for (ServerPlayer p : fighters) {
            if (p.isCreative() || p.isSpectator()) continue;
            setPending(p, NamelessLoot.addPending(pending(p), NamelessConfig.skillPicks()));
            p.sendSystemMessage(Component.literal("The King of the Dead is gone. The Veldanava menu opens for you: choose one skill.").withStyle(net.minecraft.ChatFormatting.DARK_PURPLE));
            if (NamelessLoot.rollSceptre(NamelessConfig.sceptreChance(), rng)) giveSceptre(p);
            offer(p);
            paid++;
        }
        return paid;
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
        if (!NamelessLoot.canPick(index, pend, ownedMask(p), availableMask())) { offer(p); return false; }
        ResourceLocation id = ResourceLocation.tryParse(NamelessLoot.POOL.get(index).id());
        var sk = id == null ? null : SkillAPI.getSkillRegistry().get(id);
        var skills = SkillAPI.getSkillsFrom(p);
        if (sk == null || skills == null) return false;
        skills.learnSkill(sk.createDefaultInstance(), Component.literal("Chosen at the Veldanava menu"));
        setPending(p, pend - 1);
        p.sendSystemMessage(Component.literal("You learned " + NamelessLoot.POOL.get(index).name() + ".").withStyle(net.minecraft.ChatFormatting.GOLD));
        offer(p);
        return true;
    }

    public static void forget(UUID id) { LAST_ASK.remove(id); }
}
