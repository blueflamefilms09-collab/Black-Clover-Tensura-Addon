package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.avatar.AvatarEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** The exam's one kind of entity: a person who fights, sits on the balcony or stands behind the wall ({@link ExamRivalEntity}). */
public final class ExamEntities {
    private ExamEntities() {}

    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(Registries.ENTITY_TYPE, "anime_multiverse");
    public static final DeferredHolder<EntityType<?>, EntityType<ExamRivalEntity>> PERSON = ENTITIES.register("exam_person",
            () -> EntityType.Builder.<ExamRivalEntity>of(ExamRivalEntity::new, MobCategory.MISC).sized(0.6f, 1.8f).clientTrackingRange(8).noSave().noSummon().build("exam_person"));

    static void init(IEventBus modBus) {
        ENTITIES.register(modBus);
        modBus.addListener((EntityAttributeCreationEvent e) -> e.put(PERSON.get(), AvatarEntity.createAttributes().build()));
    }
}
