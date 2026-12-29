package com.newuniverse.nusmp.realm;

import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

/** Why (5.33.0): the two Gate Sigils, declared on {@code NUItems.ITEMS} like the Chronicle Sigil, so they must be touched before that register goes to the mod bus ({@link #init}). */
public final class RealmItems {
    private RealmItems() {}

    public static final DeferredItem<GateSigilItem> WITCH_GATE_SIGIL = NUItems.ITEMS.register("witch_gate_sigil",
            () -> new GateSigilItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE), Realm.WITCHES));
    public static final DeferredItem<GateSigilItem> TIDE_GATE_SIGIL = NUItems.ITEMS.register("tide_gate_sigil",
            () -> new GateSigilItem(new Item.Properties().stacksTo(8).rarity(Rarity.RARE), Realm.SEA));

    /** 5.34.0: the Magic Room Key (dropped by the Witch Queen, also craftable). */
    public static final DeferredItem<MagicRoomKeyItem> MAGIC_ROOM_KEY = NUItems.ITEMS.register("magic_room_key",
            () -> new MagicRoomKeyItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));

    public static void init() {}

    public static List<DeferredItem<? extends Item>> creativeItems() { return List.of(WITCH_GATE_SIGIL, TIDE_GATE_SIGIL, MAGIC_ROOM_KEY); }
}
