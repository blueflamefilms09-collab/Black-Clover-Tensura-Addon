package com.newuniverse.nusmp.skill.pact;

import com.newuniverse.nusmp.NUSMP;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;
import java.util.function.Supplier;

/**
 * Why: Silver Tongue and Mephisto (docs/owner/silver_tongue_pack/SILVER_TONGUE.md) are one self-contained feature, so they have one entry point: the single line the mod constructor calls. It registers the SERVER
 * config {@code anime_multiverse/pact-server.toml} ({@link PactConfig}), the four contract books, the login / logout / respawn hooks, the one server sweep every 5 seconds, the no-violence rule, the {@code /pact} admin
 * command and the self-tests. The skills themselves are in NUSkills. Safe to call twice.
 */
public final class PactBoot {
    private PactBoot() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);
    /** The contract book: open and signed, for Silver Tongue (leather) and for Mephisto (black). Textures: item/pact_contract_open[_mephisto], item/pact_contract_signed[_mephisto]. */
    public static final DeferredItem<PactBookItem> OPEN = ITEMS.register("pact_contract", () -> new PactBookItem(new Item.Properties(), false, false));
    public static final DeferredItem<PactBookItem> OPEN_MEPHISTO = ITEMS.register("pact_contract_mephisto", () -> new PactBookItem(new Item.Properties(), false, true));
    public static final DeferredItem<PactBookItem> SIGNED = ITEMS.register("pact_contract_signed", () -> new PactBookItem(new Item.Properties(), true, false));
    public static final DeferredItem<PactBookItem> SIGNED_MEPHISTO = ITEMS.register("pact_contract_signed_mephisto", () -> new PactBookItem(new Item.Properties(), true, true));

    private static boolean done;

    public static synchronized void init(IEventBus modBus, ModContainer container) {
        if (done) return;
        done = true;
        container.registerConfig(ModConfig.Type.SERVER, PactConfig.SPEC, "anime_multiverse/pact-server.toml");
        ITEMS.register(modBus);
        PactSounds.SOUNDS.register(modBus);
        modBus.addListener(PactNet::registerPayloads);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) PactService.onLogin(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) PactService.onLogin(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerChangedDimensionEvent e) -> { if (e.getEntity() instanceof ServerPlayer p) PactService.onLogin(p); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> { PactVoice.forget(e.getEntity().getUUID()); PactDebts.forget(e.getEntity().getUUID()); if (e.getEntity() instanceof ServerPlayer sp) com.newuniverse.nusmp.skill.PactFight.forget(sp); });
        NeoForge.EVENT_BUS.addListener(PactBoot::onServerTick);
        NeoForge.EVENT_BUS.addListener(PactBoot::onDamage);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingDeathEvent e) -> { if (e.getSource().getEntity() instanceof ServerPlayer k) PactService.onKill(k, e.getEntity()); });
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(PactCommand.node()));
        PactSelfTests.register();
    }

    /** The items drawn as 3D models in hand: none (the books are flat 16 x 16 pictures, as the owner asked). */
    public static List<Supplier<? extends Item>> renderables() { return List.of(); }

    /** Every 100 ticks, once for the whole server: time limits, the grace time of a fault, modifiers, debts. Reads only OPEN and RUNNING deals. */
    private static void onServerTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        com.newuniverse.nusmp.skill.PactFight.fast(server);
        if (server.getTickCount() % 10 == 3) com.newuniverse.nusmp.skill.PactFight.tick(server);
        if (server.getTickCount() % 100 != 7) return;
        try { PactService.sweep(server); } catch (RuntimeException ex) { /* one bad deal must never stop the server tick */ }
    }

    /** No violence in a deal: the two partners cannot hurt each other at all while a running deal says so. Looked at only for a blow from one player to another. */
    private static void onDamage(LivingIncomingDamageEvent e) {
        com.newuniverse.nusmp.skill.PactFight.onIncoming(e);
        if (e.isCanceled()) return;
        if (!(e.getEntity() instanceof ServerPlayer victim) || !(e.getSource().getEntity() instanceof ServerPlayer attacker) || victim == attacker) return;
        MinecraftServer server = victim.getServer();
        if (server == null || !PactConfig.enabled()) return;
        PactStore st = PactStore.get(server);
        for (java.util.UUID id : st.active) {
            PactDeal d = st.deals.get(id);
            if (d != null && d.running() && d.noViolence && d.party(victim.getUUID()) && d.party(attacker.getUUID())) { e.setCanceled(true); return; }
        }
    }
}
