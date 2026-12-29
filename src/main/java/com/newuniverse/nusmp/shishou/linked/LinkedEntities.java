package com.newuniverse.nusmp.shishou.linked;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Why: the entity type of the Lich ({@code anime_multiverse:dungeon_lich}), own register on the mod bus, called from {@code SystemBoot}. */
public final class LinkedEntities {
    private LinkedEntities() {}

    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, NUSMP.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<LichBossEntity>> LICH = TYPES.register("dungeon_lich",
            () -> EntityType.Builder.of(LichBossEntity::new, MobCategory.MONSTER).sized(0.9f, 2.9f).clientTrackingRange(10).fireImmune().noSave().build("dungeon_lich"));

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(LICH.get(), LichBossEntity.attributes().build()));
    }
}
