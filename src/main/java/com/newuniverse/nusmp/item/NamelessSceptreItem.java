package com.newuniverse.nusmp.item;

import com.newuniverse.nusmp.arc.nameless.NamelessReward;
import io.github.manasmods.tensura.registry.attribute.TensuraAttributes;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Why: the Hollow Sovereign's Sceptre, the rare (3%) drop of Nameless, King of the Dead: a bone-and-violet-flame staff (3D mesh built in Blender, tools/blender/nameless_sceptre.py). While it is in
 * the main hand it gives passive Tensura buffs as ordinary item attribute modifiers (the game applies and removes them, so there is no per-tick work): +25% maximum magicules, +50% magicule
 * regeneration, +15% darkness-element power, +10% skill mastery gain. Right-click reopens the Veldanava menu when the holder has a pick pending (server side, one small packet). Engravings in
 * WeaponEngravings, Better Combat file in weapon_attributes.
 */
public class NamelessSceptreItem extends SwordItem {
    private static ResourceLocation id(String s) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "nameless_sceptre_" + s); }

    private static ItemAttributeModifiers attributes() {
        ItemAttributeModifiers base = SwordItem.createAttributes(Tiers.IRON, (float) (com.newuniverse.nusmp.relics.WeaponGrades.damageOr("nameless_sceptre", 11.0) - 3.0), -2.8f);
        return base
                .withModifierAdded(TensuraAttributes.MAX_MAGICULE, new AttributeModifier(id("max_magicule"), 0.25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(TensuraAttributes.MAGICULE_REGENERATION_MULTIPLIER, new AttributeModifier(id("magicule_regen"), 0.50, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(TensuraAttributes.DARKNESS_BOOST, new AttributeModifier(id("darkness"), 0.15, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND)
                .withModifierAdded(TensuraAttributes.ABILITY_MASTERY_GAIN, new AttributeModifier(id("mastery"), 0.10, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL), EquipmentSlotGroup.MAINHAND);
    }

    public NamelessSceptreItem() {
        super(Tiers.IRON, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC).attributes(attributes()));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        var r = com.newuniverse.nusmp.staffs.StaffMoves.use(level, player, hand, "nameless_sceptre");   // null while a Veldanava pick waits: the menu comes first
        if (r != null) return r;
        if (!level.isClientSide && player instanceof ServerPlayer sp) NamelessReward.offer(sp);
        return super.use(level, player, hand);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext ctx, List<Component> tip, TooltipFlag flag) {
        tip.add(Component.translatable("item.anime_multiverse.nameless_sceptre.desc").withStyle(ChatFormatting.LIGHT_PURPLE));
        tip.add(Component.translatable("item.anime_multiverse.nameless_sceptre.buffs").withStyle(ChatFormatting.DARK_PURPLE));
        com.newuniverse.nusmp.staffs.StaffMoves.tooltip("nameless_sceptre", stack, tip);
    }
}
