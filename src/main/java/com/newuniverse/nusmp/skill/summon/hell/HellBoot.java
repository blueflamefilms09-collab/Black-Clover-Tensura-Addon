package com.newuniverse.nusmp.skill.summon.hell;

import com.google.gson.JsonParser;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.SummonerPowerBridge;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.function.Consumer;

/**
 * Why: starts the pieces of pack file 9 that need the mod's event buses: Hell Mode's mastery event, the follower magic table (read from the jar when a server starts), the grimoire-in-hand packet (sent to the
 * owner and their team only) and the clean-up when a player leaves; plus the conversion of a casting follower's Tensura damage into the mod's own number (pack file 9, point 4 of "Connect").
 */
public final class HellBoot {
    private HellBoot() {}

    /** The client's handler of the book-in-hand packet (set by the client; null on a dedicated server). */
    public static volatile Consumer<BookNet.Show> clientShow;

    public static void init(IEventBus modBus) {
        HellMode.register(NUConfig::summonerHellMode);
        modBus.addListener(HellBoot::registerPayloads);
        NeoForge.EVENT_BUS.addListener((ServerStartingEvent e) -> load());
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) { try { BookNet.sync(p, false, false, BookViewers.Who.TEAM); } catch (RuntimeException ignored) { /* the server may be going down */ } BookNet.left(p.getUUID()); }
        });
        NeoForge.EVENT_BUS.addListener(HellBoot::onDamage);
    }

    static void load() {
        try (var in = HellBoot.class.getResourceAsStream("/data/anime_multiverse/summoner/follower_magic.json")) {
            if (in != null) FollowerMagic.load(JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject());
        } catch (Exception e) {
            // no table: every follower keeps the mod's own move
        }
    }

    private static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(BookNet.Show.TYPE, BookNet.Show.STREAM_CODEC, (p, ctx) -> ctx.enqueueWork(() -> { Consumer<BookNet.Show> c = clientShow; if (c != null) c.accept(p); }));
    }

    /** A blow of a casting follower (or one that cast in the last five seconds): the Tensura number is replaced by the mod's number; power 0 = no damage. The mod's own blows are left alone. */
    static void onDamage(LivingIncomingDamageEvent e) {
        if (!NUConfig.summonerTensuraMagic() || e.getEntity().level().isClientSide || SummonerPowerBridge.isStriking()) return;
        var who = e.getSource().getDirectEntity() instanceof net.minecraft.world.entity.LivingEntity l ? l : e.getSource().getEntity() instanceof net.minecraft.world.entity.LivingEntity l2 ? l2 : null;
        if (who == null) return;
        FollowerMagic.Move mv = FollowerMagic.active(who);
        if (mv == null) return;
        if (mv.power() <= 0) { e.setCanceled(true); return; }
        float hit = SummonerPowerBridge.hit(who, e.getEntity(), mv.power());
        if (hit >= 0f) e.setAmount(hit);
    }
}
