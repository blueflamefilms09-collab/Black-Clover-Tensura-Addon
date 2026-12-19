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

    /** 5.27.0: re-forges the user's grimoire into a chosen magic (levels reset). */
    public static final DeferredItem<AffinitySigilItem> SIGIL_OF_AFFINITY = ITEMS.register("sigil_of_affinity",
            () -> new AffinitySigilItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    /** 5.23.0: the five Veldanava skill cards (very hard to get; see UltimateCardItem). */
    public static final DeferredItem<com.newuniverse.nusmp.entity.veldanava.skills.UltimateCardItem> CARD_SANDALPHON = card("sandalphon"), CARD_ISRAFIL = card("israfil"),
            CARD_JIBRIL = card("jibril"), CARD_SOLOMON = card("solomon"), CARD_HERCULES = card("hercules");

    private static DeferredItem<com.newuniverse.nusmp.entity.veldanava.skills.UltimateCardItem> card(String id) {
        return ITEMS.register("card_of_" + id, () -> new com.newuniverse.nusmp.entity.veldanava.skills.UltimateCardItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant(), id));
    }

    public static List<DeferredItem<? extends Item>> creativeItems() { return List.of(SIGIL_OF_REBIRTH, SIGIL_OF_THE_SECOND_BOOK, SIGIL_OF_RELEASE, SIGIL_OF_ASCENSION, CARD_SANDALPHON, CARD_ISRAFIL, CARD_JIBRIL, CARD_SOLOMON, CARD_HERCULES, SIGIL_OF_AFFINITY); }
}
