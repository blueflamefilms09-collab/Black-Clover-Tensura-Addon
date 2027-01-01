package com.newuniverse.nusmp.shishou;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Why: the one item of Shishou ({@code anime_multiverse:shishou}) in its own register (attached to the mod bus by {@link ShishouBoot}). */
public final class ShishouItems {
    private ShishouItems() {}

    public static final DeferredRegister.Items REGISTER = DeferredRegister.createItems(NUSMP.MODID);

    public static final DeferredItem<ShishouItem> SHISHOU = REGISTER.register("shishou", () -> new ShishouItem(ShishouItem.props()));

    /** The weapon forms, one item each (the armour is worn over the longsword, so it has no item). */
    public static final Map<ShishouForms, DeferredItem<ShishouItem>> FORMS = new EnumMap<>(ShishouForms.class);
    static {
        for (ShishouForms f : new ShishouForms[]{ShishouForms.KATANA, ShishouForms.SPEAR, ShishouForms.DAGGERS, ShishouForms.GREATSWORD, ShishouForms.SHIELD})
            FORMS.put(f, REGISTER.register("shishou_" + f.id, () -> new ShishouFormItem(ShishouItem.props(), f)));
    }

    /** The item a form is held as. */
    public static ShishouItem itemFor(ShishouForms f) { DeferredItem<ShishouItem> i = FORMS.get(f); return (i == null ? SHISHOU : i).get(); }

    /** For the weapon renderer's list of 3D weapons. */
    public static List<Supplier<? extends Item>> renderables() {
        List<Supplier<? extends Item>> out = new ArrayList<>(List.of(SHISHOU));
        out.addAll(FORMS.values());
        return out;
    }

    /**
     * The creative tab's entry: a bare stack with no token. It becomes the sword only if no Shishou exists (the first tick in an inventory adopts it for that player); otherwise it dissolves with a message,
     * so the entry can never break the one-per-world cap.
     */
    public static ItemStack creativeStack() { return new ItemStack(SHISHOU.get()); }
}
