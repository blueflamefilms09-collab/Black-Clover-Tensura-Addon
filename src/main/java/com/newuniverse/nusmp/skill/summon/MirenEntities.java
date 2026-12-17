package com.newuniverse.nusmp.skill.summon;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Why: the one entity type of Miren, the Cardless (pack file 4, {@code anime_multiverse:miren}), in its own small register like the creatures'. MISC so she never counts toward the monster cap; she is never saved. */
public final class MirenEntities {
    private MirenEntities() {}

    public static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, NUSMP.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<MirenEntity>> MIREN = ENTITIES.register("miren",
            () -> EntityType.Builder.<MirenEntity>of(MirenEntity::new, MobCategory.MISC).sized(0.6f, 1.9f).clientTrackingRange(10).updateInterval(3).build("miren"));

    private static boolean done;

    public static synchronized void init(IEventBus modBus) {
        if (done) return;
        done = true;
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(MIREN.get(), MirenEntity.createAttributes().build()));
    }
}
