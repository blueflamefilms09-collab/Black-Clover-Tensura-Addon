package com.newuniverse.nusmp.exam;

import com.newuniverse.nusmp.book.GrimoireCastEvent;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** The exam's one line in the mod constructor (both sides): the entity, the packets, the settings {@code anime_multiverse/exam-server.toml}, the events, the self-tests. */
public final class ExamBoot {
    private ExamBoot() {}

    public static void init(IEventBus modBus, ModContainer container) {
        ExamEntities.init(modBus);
        modBus.addListener(ExamNet::register);
        container.registerConfig(ModConfig.Type.SERVER, ExamConfig.SPEC, "anime_multiverse/exam-server.toml");
        IEventBus bus = NeoForge.EVENT_BUS;
        ExamGuard.register(bus);
        bus.addListener((ServerTickEvent.Post e) -> { ExamDirector.tick(e.getServer()); ColiseumSite.tick(e.getServer()); });
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> ColiseumSite.forget(e.getEntity().getUUID()));
        bus.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) ExamDirector.onJoin(p); });
        bus.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) ExamDirector.onDimension(p); });
        bus.addListener((ServerStoppingEvent e) -> ExamDirector.stopAll());                                       // everybody home before the players are saved
        bus.addListener((ServerStoppedEvent e) -> { ExamDirector.onStopped(); ColiseumSite.onStopped(); });
        bus.addListener((GrimoireCastEvent.Post e) -> ExamDirector.onCast(e.player()));
        ExamSelfTests.register();
    }
}
