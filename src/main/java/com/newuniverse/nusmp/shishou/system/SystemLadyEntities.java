package com.newuniverse.nusmp.shishou.system;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Why: the entity type of the System Lady's body ({@code anime_multiverse:system_lady}), in its own register (the pattern of the Hub NPCs), attached to the mod bus by {@link SystemBoot}. */
public final class SystemLadyEntities {
    private SystemLadyEntities() {}

    public static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, NUSMP.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<SystemLadyEntity>> SYSTEM_LADY = TYPES.register("system_lady",
            () -> EntityType.Builder.of(SystemLadyEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).updateInterval(1).fireImmune().noSave().build("system_lady"));

    public static void init(IEventBus modBus) {
        TYPES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(SYSTEM_LADY.get(), SystemLadyEntity.attributes().build()));
    }
}
