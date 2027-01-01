package com.newuniverse.nusmp.rebirth;

import com.newuniverse.nusmp.greed.GreedData;
import com.newuniverse.nusmp.greed.GreedItem;
import com.newuniverse.nusmp.greed.GreedService;
import com.newuniverse.nusmp.sinweapons.SinRules;
import com.newuniverse.nusmp.sinweapons.SinSkillService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 5.19.0: the Sigil of Release. Frees the player (only the one using it) of the Sword of Greed and of every sin weapon (the Berserk weapons): the skills go,
 * the carried stacks are deleted, and the sword of Greed is set free for the next wielder. Two clicks: right-click warns, sneak + right-click within 15 seconds does it.
 * All on the server; the confirm window is one long in the player's own persistent data (no shared map, nothing to clean up).
 */
public class ReleaseSigilItem extends Item {
    static final String WARN_KEY = "nusmp_release_warn";
    public static final long WINDOW_TICKS = 15 * 20L;

    public ReleaseSigilItem(Properties props) { super(props); }

    /** Pure: a sneaking click inside the window after a warning. */
    public static boolean confirmed(long warnedAt, long now, boolean sneaking) { return sneaking && warnedAt >= 0 && now >= warnedAt && now - warnedAt <= WINDOW_TICKS; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
        long now = p.getServer().overworld().getGameTime();
        long warned = p.getPersistentData().contains(WARN_KEY) ? p.getPersistentData().getLong(WARN_KEY) : -1L;
        if (!confirmed(warned, now, p.isShiftKeyDown())) {
            p.getPersistentData().putLong(WARN_KEY, now);
            p.sendSystemMessage(Component.literal("This frees you of the Sword of Greed and every sin weapon (their skills and the carried weapons). Sneak + right-click again within 15 seconds.").withStyle(ChatFormatting.RED));
            return InteractionResultHolder.success(stack);
        }
        p.getPersistentData().remove(WARN_KEY);
        int items = release(p);
        if (!p.getAbilities().instabuild) stack.shrink(1);
        p.sendSystemMessage(Component.literal("The weight lifts. You are free of the sin weapons (" + items + " weapon(s) removed).").withStyle(ChatFormatting.GOLD));
        return InteractionResultHolder.success(stack);
    }

    /** Releases Greed (if the player holds it), every sin skill, and deletes the carried weapons. Returns how many stacks went. Server only. */
    public static int release(ServerPlayer p) {
        int gone = 0;
        var server = p.getServer();
        if (GreedData.get(server).isOwner(p.getUUID())) GreedService.release(server, p.getUUID(), null, null);
        var inv = p.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++)
            if (inv.getItem(i).getItem() instanceof GreedItem) { inv.setItem(i, ItemStack.EMPTY); gone++; }
        for (SinRules.Kind k : SinRules.Kind.values()) {
            SinSkillService.remove(p, k);
            gone += SinSkillService.purgeItems(p, k);
        }
        return gone;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_release.tip1").withStyle(ChatFormatting.GOLD));
        tip.add(Component.translatable("item.anime_multiverse.sigil_of_release.tip2").withStyle(ChatFormatting.GRAY));
    }
}
