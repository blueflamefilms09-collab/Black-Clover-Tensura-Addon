package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.core.magic.profile.SafeCast;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Why (owner, 2026-12-22): each weapon form is its own item (the Greed pattern), so it has its own icon, Better Combat animation and right click. It is still THE sword: the same components, the same record.
 * The shield form blocks like a shield; the others use their own move ({@code shishou/system/ShishouFormArts}).
 */
public final class ShishouFormItem extends ShishouItem {
    public final ShishouForms form;

    public ShishouFormItem(Properties properties, ShishouForms form) { super(properties); this.form = form; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (form == ShishouForms.SHIELD) {
            player.startUsingItem(hand);
            return InteractionResultHolder.consume(stack);
        }
        if (!level.isClientSide && player instanceof ServerPlayer sp) SafeCast.tick("shishou.formart", () -> com.newuniverse.nusmp.shishou.system.ShishouFormArts.use(sp, form, this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override public InteractionResult useOn(UseOnContext ctx) { return InteractionResult.PASS; }

    @Override public UseAnim getUseAnimation(ItemStack stack) { return form == ShishouForms.SHIELD ? UseAnim.BLOCK : UseAnim.NONE; }

    @Override public int getUseDuration(ItemStack stack, LivingEntity user) { return form == ShishouForms.SHIELD ? 72000 : 0; }

    @Override public boolean canPerformAction(ItemStack stack, ItemAbility ability) { return form == ShishouForms.SHIELD && ItemAbilities.DEFAULT_SHIELD_ACTIONS.contains(ability); }
}
