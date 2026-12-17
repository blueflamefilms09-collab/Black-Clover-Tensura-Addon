package com.newuniverse.nusmp.gacha;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Why (6.11.0): the entity type of a gacha follower ({@code anime_multiverse:gacha_follower}), its own register like the System Lady's. Never saved (the collection remembers who is out). */
public final class GachaEntities {
    private GachaEntities() {}

    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, NUSMP.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<GachaFollowerEntity>> FOLLOWER = TYPES.register("gacha_follower",
            () -> EntityType.Builder.of(GachaFollowerEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).updateInterval(2).noSave().build("gacha_follower"));

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(FOLLOWER.get(), GachaFollowerEntity.attributes().build()));
    }
}
