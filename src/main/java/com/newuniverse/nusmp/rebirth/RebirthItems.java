package com.newuniverse.nusmp.rebirth;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/** The two sigils (docs/rebirth.md). Their own register, so no shared item list changes; the creative tab reads {@link #creativeItems()}. */
public final class RebirthItems {
    private RebirthItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);

    public static final DeferredItem<SigilItem> SIGIL_OF_REBIRTH = ITEMS.register("sigil_of_rebirth",
            () -> new SigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), RebirthRules.Rite.REBIRTH));
    public static final DeferredItem<SigilItem> SIGIL_OF_THE_SECOND_BOOK = ITEMS.register("sigil_of_the_second_book",
            () -> new SigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), RebirthRules.Rite.SECOND_BOOK));

    /** 5.19.0: frees the user of the Sword of Greed and every sin weapon. */
    public static final DeferredItem<ReleaseSigilItem> SIGIL_OF_RELEASE = ITEMS.register("sigil_of_release",
            () -> new ReleaseSigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    /** 5.19.0: raises the user's grimoire one cover rung. */
    public static final DeferredItem<AscensionSigilItem> SIGIL_OF_ASCENSION = ITEMS.register("sigil_of_ascension",
            () -> new AscensionSigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    public static List<DeferredItem<? extends Item>> creativeItems() { return List.of(SIGIL_OF_REBIRTH, SIGIL_OF_THE_SECOND_BOOK, SIGIL_OF_RELEASE, SIGIL_OF_ASCENSION); }
}
