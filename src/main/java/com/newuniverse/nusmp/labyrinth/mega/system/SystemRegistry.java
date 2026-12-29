package com.newuniverse.nusmp.labyrinth.mega.system;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;

/**
 * Why: the registration entry point of what is left of the System (docs/labyrinth/mega_system.md): the Shadow Core and its shadows, and the pop-up lines the dungeon's other
 * parts send ({@code anime_multiverse:system_toast}). The window, the floor quests and the stat points were removed in 7.90.0. {@code init} runs before {@code NUItems.ITEMS.register}
 * so the core can go on the shared item register. The client half is {@code client/mega/system/SystemClient}.
 */
public final class SystemRegistry {
    private SystemRegistry() {}

    /** {@code anime_multiverse:shadow_core}, for the creative tab list and the held-model registration of {@code WeaponRenderer}. */
    public static final DeferredItem<ShadowCoreItem> SHADOW_CORE = ShadowItems.SHADOW_CORE;

    public static void init(IEventBus modBus) {
        ShadowItems.init();
        ShadowItems.COMPONENTS.register(modBus);
        SystemAttachments.ATTACHMENTS.register(modBus);
        modBus.addListener(SystemNet::register);
        SystemSelfTests.register();
    }

    public static void register(IEventBus gameBus) {
        SystemEvents.register(gameBus);
    }

    /** The {@code system} admin node ({@code floor | core | minions}); the lead attaches it under {@code /multiverse mega}. */
    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return SystemCommand.command();
    }
}
