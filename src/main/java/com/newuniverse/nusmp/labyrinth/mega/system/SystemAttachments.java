package com.newuniverse.nusmp.labyrinth.mega.system;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.nbt.CompoundTag;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

/**
 * Why: the System's floor quests and stat points were removed in 7.90.0 (owner). What players had saved under {@code anime_multiverse:system_state} is kept in their file as plain
 * data that nothing reads, so old worlds load without a complaint and nothing is lost for good.
 */
public final class SystemAttachments {
    private SystemAttachments() {}

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, NUSMP.MODID);

    public static final DeferredHolder<AttachmentType<?>, AttachmentType<CompoundTag>> STATE = ATTACHMENTS.register("system_state",
            () -> AttachmentType.builder(() -> new CompoundTag()).serialize(CompoundTag.CODEC, t -> !t.isEmpty()).copyOnDeath().build());
}
