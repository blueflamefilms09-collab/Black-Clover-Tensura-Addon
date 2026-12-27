package com.newuniverse.nusmp.skill.avatarpath;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** The one entry point of Creator of Avatars: its SERVER config, the body events, the command and the self-tests. */
public final class AvatarPathBoot {
    private AvatarPathBoot() {}

    private static boolean done;

    public static synchronized void init(ModContainer container) {
        if (done) return;
        done = true;
        container.registerConfig(ModConfig.Type.SERVER, AvatarPathConfig.SPEC, "anime_multiverse/avatars-server.toml");
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onJoin);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onTrack);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onLeave);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onEat);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onFeed);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, AvatarPathEvents::onDeath);
        NeoForge.EVENT_BUS.addListener(AvatarCombat::incoming);
        NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOW, AvatarCombat::limit);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) -> {
            if (e.getServer().getTickCount() % 10 == 0) { AvatarLanding.tick(e.getServer()); AvatarGrudge.tick(e.getServer()); }
            if (e.getServer().getTickCount() % 100 == 0 && AvatarPathConfig.enabled()) {
                AvatarLanding.awake(e.getServer());
                AvatarPossession.look(e.getServer());
            }
            if (e.getServer().getTickCount() % 20 != 0) return;
            AvatarCombat.second();
            if (!AvatarPathConfig.enabled()) return;
            AvatarExtras.second(e.getServer());
            AvatarGod.second(e.getServer());
        });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> AvatarExtras.drop(e.getEntity()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (!e.isEndConquered()) AvatarExtras.drop(e.getEntity()); });
        NeoForge.EVENT_BUS.addListener(AvatarCombat::aim);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.OnDatapackSyncEvent e) -> { if (e.getPlayer() == null) AvatarBook.forget(); });
        AvatarGrudge.register();
        AvatarGod.register();
        AvatarPossession.register();                                     // also before onStopping: everyone is home before bodies are saved
        AvatarFocus.register();                                          // before onStopping: focus ends, then the bodies are saved
        container.getEventBus().addListener(AvatarPathNet::register);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onStopping);
        NeoForge.EVENT_BUS.addListener(AvatarPathEvents::onPortal);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> com.newuniverse.nusmp.skill.CreatorOfAvatarsSkill.forget(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(AvatarPathCommand.node()));
        AvatarPathSelfTests.register();
    }
}
