package com.newuniverse.nusmp.saiyan;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.arc.goku.GokuBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Why: the rare way into the Saiyan race: the Saiyan Blood Vial, dropped by the Goku boss (chance {@code vialDropChance} in saiyan_races.toml). */
public final class SaiyanItems {
    private SaiyanItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);

    public static final DeferredItem<SaiyanBloodVialItem> BLOOD_VIAL = ITEMS.register("saiyan_blood_vial",
            () -> new SaiyanBloodVialItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    static void init(IEventBus modBus) {
        ITEMS.register(modBus);
        NeoForge.EVENT_BUS.addListener((LivingDropsEvent e) -> {
            if (!(e.getEntity() instanceof GokuBoss g) || g.getRandom().nextDouble() >= SaiyanTreeConfig.get().vialDropChance) return;
            e.getDrops().add(new ItemEntity(g.level(), g.getX(), g.getY() + 0.5, g.getZ(), new ItemStack(BLOOD_VIAL.get())));
        });
    }
}
