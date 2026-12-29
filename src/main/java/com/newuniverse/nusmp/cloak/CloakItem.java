package com.newuniverse.nusmp.cloak;

import com.newuniverse.nusmp.classarmour.ClassArmourBonus;
import com.newuniverse.nusmp.item.CuriosLink;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandlerModifiable;

import java.util.List;

/** A cloak a player designed at the {@link CloakTableBlock}. It has no armour points: it is worn over the armour, in its own Curios place (without Curios: the chest place). */
public final class CloakItem extends Item {
    public CloakItem(Properties p) { super(p); }

    /** So it also goes on armour stands. */
    @Override public EquipmentSlot getEquipmentSlot(ItemStack stack) { return EquipmentSlot.CHEST; }

    private static void say(Player p, String key) { p.displayClientMessage(Component.translatable("cloak.anime_multiverse." + key), true); }

    /** Right-click: put it on. Sneaking: the hood up or down. */
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack held = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer p)) return InteractionResultHolder.sidedSuccess(held, true);
        CloakDesign d = CloakDesign.of(held);
        if (p.isShiftKeyDown()) {
            if (!CloakRules.hooded(d.cut())) { say(p, "no_hood"); return InteractionResultHolder.fail(held); }
            int up = 1 - CloakRules.get(d.cut(), CloakRules.UP);
            new CloakDesign(CloakRules.with(d.cut(), CloakRules.UP, up), d.badge(), d.cores()).on(held); say(p, up > 0 ? "hood_up" : "hood_down");
        } else {
            if (CuriosLink.slotHandlers(p).get("cloak") instanceof IItemHandlerModifiable h && h.getSlots() > 0) {
                if (!h.getStackInSlot(0).isEmpty()) { say(p, "slot_full"); return InteractionResultHolder.fail(held); }
                h.setStackInSlot(0, held.copyWithCount(1)); held.shrink(1); CuriosLink.forget(p.getUUID());
            } else if (p.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) p.setItemSlot(EquipmentSlot.CHEST, held.split(1));
            else { say(p, "slot_full"); return InteractionResultHolder.fail(held); }
            say(p, "put_on"); CloakPower.look(p, 0);
        }
        level.playSound(null, p.blockPosition(), SoundEvents.ARMOR_EQUIP_LEATHER.value(), SoundSource.PLAYERS, .8f, 1);
        return InteractionResultHolder.sidedSuccess(p.getItemInHand(hand), false);
    }

    /** What a core does, with the numbers of this server. */
    public static Component words(String id) { CloakCores.Core c = CloakCores.of(id); return ClassArmourBonus.words(c.bonus(), c.percent() / 100.0 * CloakConfig.strength()); }
    public static Item core(String id) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); }

    @Override public void appendHoverText(ItemStack s, TooltipContext c, List<Component> tip, TooltipFlag f) {
        CloakDesign d = CloakDesign.of(s); String[] kind = {"shape", "pattern", "collar", "clasp"}; MutableComponent line = Component.empty();
        for (int i = 0; i < 4; i++) { String n = CloakRules.NAMES[i][CloakRules.get(d.cut(), i)]; if (i > 0 && (n.equals("none") || n.equals("plain"))) continue; if (i > 0) line.append(", "); line.append(Component.translatable("cloak.anime_multiverse." + kind[i] + "." + n)); }
        tip.add(line.withStyle(ChatFormatting.GRAY));
        if (CloakConfig.strength() > 0) for (String id : CloakCores.clean(d.cores(), CloakConfig.cores())) {
            tip.add(Component.empty().append(core(id).getDescription()).withStyle(ChatFormatting.GOLD)); tip.add(Component.literal(" ").append(words(id)).withStyle(ChatFormatting.DARK_AQUA));
        }
        tip.add(Component.translatable("cloak.anime_multiverse.tip").withStyle(ChatFormatting.DARK_GRAY));
    }
}
