package com.newuniverse.nusmp.rebirth;

import com.newuniverse.nusmp.blackclover.GrimoireAcceptance;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.GrimoireSlot;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.wizard.MagicFlavors;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 5.27.0: the Sigil of Affinity. A player who wants a certain magic (Time, Spatial, ...) picks it with this item and re-forges their grimoire into it: the cover stays,
 * the magic changes, and the grimoire starts again (levels, pages and mastery reset, as for a fresh grimoire). Click to cycle through the magics the tower can give;
 * sneak-click binds the chosen one. All on the server; the pick is kept on the item; nothing runs per tick. Used up only when the grimoire really changed.
 */
public class AffinitySigilItem extends Item {
    public AffinitySigilItem(Properties props) { super(props); }

    static final String KEY = "AffinityPick";

    /** Every magic the sigil can bind (the same list the tower draws from). */
    public static List<MagicType> choices() { return MagicFlavors.pool(); }

    /** The next index of the cycle (wraps; a bad index starts at 0). */
    public static int next(int index, int size) { return size <= 0 ? 0 : (index < 0 || index + 1 >= size ? 0 : index + 1); }

    static int pick(ItemStack s) {
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        return d != null && d.copyTag().contains(KEY) ? d.copyTag().getInt(KEY) : -1;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
        var opt = GrimoirePages.grimoireOf(p);
        if (opt.isEmpty()) {
            p.displayClientMessage(Component.literal("You carry no grimoire to re-forge.").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        List<MagicType> pool = choices();
        if (pool.isEmpty()) return InteractionResultHolder.fail(stack);
        int cur = pick(stack);
        if (RebirthConfig.affinityMenu() && (!p.isShiftKeyDown() || cur < 0 || cur >= pool.size())) {
            showMenu(p, pool, cur);
            return InteractionResultHolder.success(stack);
        }
        if (!p.isShiftKeyDown() || cur < 0 || cur >= pool.size()) {
            int n = next(cur, pool.size());
            CompoundTag t = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            t.putInt(KEY, n);
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
            p.displayClientMessage(Component.literal("Affinity: " + pool.get(n).displayName + "  (click: next, sneak-click: bind; levels reset)").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return InteractionResultHolder.success(stack);
        }
        MagicType to = pool.get(cur);
        var inst = opt.get();
        if (GrimoirePages.magicOf(inst) == to) {
            p.displayClientMessage(Component.literal("Your grimoire already holds " + to.displayName + ".").withStyle(ChatFormatting.GRAY), true);
            return InteractionResultHolder.fail(stack);
        }
        var cover = GrimoirePages.coverOf(inst);
        com.newuniverse.nusmp.blackclover.Devil devil = null;
        String dv = inst.getOrCreateTag().getString("Devil");
        if (!dv.isEmpty()) { try { devil = com.newuniverse.nusmp.blackclover.Devil.valueOf(dv); } catch (IllegalArgumentException ignored) { } }
        if (!GrimoireAcceptance.grantExactChecked(p, cover, to, devil)) return InteractionResultHolder.fail(stack);   // 5.52.0: a unique-skill rule refused it: nothing is lost, the sigil is kept
        var inv = p.getInventory();                                                                              // the old book(s) of another magic go only now that the new one is in
        for (int s = 0; s < inv.getContainerSize(); s++) {
            ItemStack st = inv.getItem(s);
            if (GrimoireItem.isOwnedBy(st, p.getUUID()) && !to.name().equals(GrimoireItem.data(st).getString("Magic"))) inv.setItem(s, ItemStack.EMPTY);
        }
        GrimoireSlot.replaceOwned(p, old -> to.name().equals(GrimoireItem.data(old).getString("Magic")) ? old : ItemStack.EMPTY);
        if (!p.getAbilities().instabuild) stack.shrink(1);
        p.sendSystemMessage(Component.literal("Your grimoire is re-forged into " + to.displayName + ". Its levels start again.").withStyle(ChatFormatting.GOLD));
        return InteractionResultHolder.success(stack);
    }

    /** 5.52.0: the clickable list: every magic is a button that runs /multiverse affinity <magic> (the choice is kept on the sigil). */
    private static void showMenu(ServerPlayer p, List<MagicType> pool, int cur) {
        net.minecraft.network.chat.MutableComponent line = Component.literal("Affinity: choose your magic (click one), then sneak + right-click the sigil to bind it. Levels reset.\n").withStyle(ChatFormatting.LIGHT_PURPLE);
        for (int i = 0; i < pool.size(); i++) {
            MagicType t = pool.get(i);
            line.append(Component.literal((i == cur ? "[>" : "[") + t.displayName + (i == cur ? "<] " : "] "))
                    .withStyle(net.minecraft.network.chat.Style.EMPTY.withColor(i == cur ? ChatFormatting.GOLD : ChatFormatting.AQUA)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/multiverse affinity " + t.name()))));
        }
        p.sendSystemMessage(line);
    }

    /** 5.52.0: the command's end: keeps the chosen magic on the sigil in either hand. Server only; the name is checked against the pool. */
    public static boolean setPick(ServerPlayer p, String name) {
        MagicType t = MagicType.byName(name);
        List<MagicType> pool = choices();
        int idx = t == null ? -1 : pool.indexOf(t);
        if (idx < 0) return false;
        for (InteractionHand h : InteractionHand.values()) {
            ItemStack st = p.getItemInHand(h);
            if (!(st.getItem() instanceof AffinitySigilItem)) continue;
            CompoundTag tag = st.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
            tag.putInt(KEY, idx);
            st.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
            p.displayClientMessage(Component.literal("Affinity chosen: " + t.displayName + ". Sneak + right-click to bind.").withStyle(ChatFormatting.LIGHT_PURPLE), true);
            return true;
        }
        return false;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.literal("Re-forge your grimoire into a magic you choose.").withStyle(ChatFormatting.GOLD));
        tip.add(Component.literal("Click: next magic. Sneak-click: bind it. The cover stays; levels and pages start again.").withStyle(ChatFormatting.GRAY));
        List<MagicType> pool = choices();
        int c = pick(stack);
        if (c >= 0 && c < pool.size()) tip.add(Component.literal("Chosen: " + pool.get(c).displayName).withStyle(ChatFormatting.LIGHT_PURPLE));
    }
}
