package com.newuniverse.nusmp.skillshop;

import com.newuniverse.nusmp.avatar.TensuraBridge;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

/**
 * The magic items the plant creatures of the Summoner make for their owner (pack file 2: Grass cards heal, restore magicules, clear bad effects and give status effects; in the anime Allen's plants make his potions).
 * Four items, one use each, decided on the server: Verdant Herb (heals 20 % of the maximum health), Mana Fruit (restores 10 % of the maximum magicules), Cleansing Leaf (clears every bad effect), Vigor Seed (strength and speed for a minute).
 */
public final class GrassItem extends Item {
    public enum Kind { HERB, FRUIT, LEAF, SEED }
    private final Kind kind;
    public GrassItem(Properties p, Kind kind) { super(p); this.kind = kind; }
    public Kind kind() { return kind; }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide || !(player instanceof ServerPlayer p)) return InteractionResultHolder.pass(stack);
        switch (kind) {
            case HERB -> { if (p.getHealth() >= p.getMaxHealth()) return InteractionResultHolder.fail(stack); p.heal(p.getMaxHealth() * 0.2f); }
            case FRUIT -> TensuraBridge.refundMagicule(p, io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(p) * 0.1);
            case LEAF -> { List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> bad = new ArrayList<>(); for (MobEffectInstance e : p.getActiveEffects()) if (!e.getEffect().value().isBeneficial()) bad.add(e.getEffect()); if (bad.isEmpty()) return InteractionResultHolder.fail(stack); for (var h : bad) p.removeEffect(h); }
            case SEED -> { p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 1200, 0)); p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 1200, 0)); }
        }
        stack.shrink(1);
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("anime_multiverse.grass_item." + kind.name().toLowerCase()).withStyle(ChatFormatting.GREEN));
        tip.add(Component.translatable("anime_multiverse.grass_item.made").withStyle(ChatFormatting.DARK_GRAY));
    }
}
