package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Why: the server side of Form Transformation (shinso rework). The wielder's sword stack in a hand carries the form ({@link ShishouComponents#FORM}); the server changes it, the component syncs to the clients that
 * see the stack (so the model changes for nearby players only, as for any held item), and the attribute event gives the form's numbers. The Armour form absorbs {@link ShishouForms#ARMOUR_ABSORB} of every hit the
 * wielder takes and pays {@link ShishouForms#ARMOUR_MANA_PER_HIT} sword mana for it (no mana, no absorb). Worst case: one component write per change, one mana spend per absorbed hit; nothing ticks.
 */
public final class ShishouFormService {
    private ShishouFormService() {}

    /** The wielder's sword stack in a hand, or EMPTY. */
    public static ItemStack held(ServerPlayer p) {
        for (ItemStack s : new ItemStack[]{p.getMainHandItem(), p.getOffhandItem()}) {
            if (s.getItem() instanceof ShishouItem && ShishouData.bound() && ShishouData.get().cap().isOwner(p.getUUID()) && ShishouData.get().cap().validStack(ShishouComponents.token(s))) return s;
        }
        return ItemStack.EMPTY;
    }

    /** Puts the held sword into {@code form}. False when the wielder holds no sword. */
    public static boolean set(ServerPlayer p, ShishouForms form) {
        ItemStack s = held(p);
        if (s.isEmpty()) return false;
        swap(p, s, form);
        remember(p, form);
        if (p.level() instanceof ServerLevel sl) {
            VfxSpawn.sendFollowing(sl, VfxShape.WEAPON_CONSTRUCTS, p, p.position(), form == ShishouForms.ARMOUR ? 0xFFC0D1DB : 0xFFB6F2FF, 30, 1.0f);
            sl.playSound(null, p.blockPosition(), form == ShishouForms.ARMOUR ? SoundEvents.ARMOR_EQUIP_NETHERITE.value() : SoundEvents.ARMOR_EQUIP_CHAIN.value(), SoundSource.PLAYERS, 0.9f, 1.0f + form.ordinal() * 0.1f);
        }
        p.displayClientMessage(Component.literal("《Form: " + form.english + ".》").withStyle(ChatFormatting.GOLD), true);
        return true;
    }

    /** Changes the held stack into the item of {@code form} (same components); the shield goes to the off hand, a weapon back to the main hand. */
    private static void swap(ServerPlayer p, ItemStack s, ShishouForms form) {
        ItemStack next = s.transmuteCopy(ShishouItems.itemFor(form));
        next.set(ShishouComponents.FORM.get(), form.ordinal());
        InteractionHand has = p.getMainHandItem() == s ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND;
        InteractionHand want = form == ShishouForms.SHIELD ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        p.stopUsingItem();
        if (has == want) p.setItemInHand(has, next);
        else {
            ItemStack other = p.getItemInHand(want);
            p.setItemInHand(want, next);
            p.setItemInHand(has, other);
        }
    }

    /** The form is kept on the player, so a thrown sword comes back as it left. */
    static void remember(ServerPlayer p, ShishouForms form) { p.getPersistentData().putInt("nusmp_shishou_form", form.ordinal()); }

    static ShishouForms remembered(ServerPlayer p) { return ShishouForms.byOrdinal(p.getPersistentData().getInt("nusmp_shishou_form")); }

    /** The next form for a press (wraps). */
    public static ShishouForms cycle(ServerPlayer p) {
        ItemStack s = held(p);
        if (s.isEmpty()) return null;
        ShishouForms f = ShishouForms.next(ShishouComponents.form(s));
        return set(p, f) ? f : null;
    }

    /** The damage the wielder takes now: less in the Armour (40 %) and Shield (25 %) forms while the sword has the mana, else unchanged. */
    public static float armourDamage(ServerPlayer p, float damage) {
        if (!ShishouConfig.realForms() || damage <= 0f) return damage;
        ItemStack s = held(p);
        if (s.isEmpty()) return damage;
        ShishouForms f = ShishouComponents.form(s);
        if (f.absorb <= 0.0) return damage;
        if (!ShishouData.get().record().spend(p.level().getGameTime(), f.manaPerHit)) return damage;
        return ShishouForms.absorbed(damage, f.absorb);
    }
}
