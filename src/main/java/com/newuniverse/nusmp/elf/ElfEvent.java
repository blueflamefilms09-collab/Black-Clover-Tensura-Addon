package com.newuniverse.nusmp.elf;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.arc.ArcRoster;
import com.newuniverse.nusmp.arc.ArcSpawner;
import com.newuniverse.nusmp.realm.RealmConfig;
import com.newuniverse.nusmp.elf.ElfRules.Phase;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Vindicator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Why (5.47.0): the Elf Reincarnation event of the owner's design pack (Black Clover arc 8), the part that runs without two new dimensions. An operator starts it
 * ({@code /multiverse elves start}); everybody gets an invitation with JOIN / DECLINE / WHERE buttons; joiners are taken to a stage (the place the operator stood) and the event
 * runs in phases: the Glow (hidden elf souls wake), the Descent (waves of possessed knights), the three estates (Fana, Vetto and Rhya, the arc bosses that already exist), the
 * Palace climb (Patolli), the finale (Zagred) and the Spirit Light Tree (awakened players choose to bond with their elf or release it). It is lost after 45 minutes, or when no
 * defender is left. Not built here: the Royal Capital and Shadow Palace dimensions, the gate, the monument trigger, Licht and the new elf bosses (see docs/elf_event.md).
 *
 * <p>Server-safe and bounded: one event at a time (static state, all keyed by UUID), at most {@link ElfRules#MAX_PLAYERS} players, at most {@link ElfRules#HOST_CAP} knights alive
 * (one waves' spawn per minute), three bosses at most at once, one second tick that scans only the participants, no block changes; everything is dropped when the event ends,
 * a player logs out or dies, and when the server stops.
 */
public final class ElfEvent {
    private ElfEvent() {}

    private static final Logger LOG = LogUtils.getLogger();
    public static final String HOST_TAG = "nusmp_elf_host", BACK = "nusmp_elf_back";
    private static final ResourceLocation BOND_ID = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "elf_bond");

    private static Phase phase = Phase.IDLE;
    private static int phaseLeft, phaseAge, total, wave;
    private static ResourceKey<Level> stageDim;
    private static Vec3 stage = Vec3.ZERO;
    private static boolean inPalace, patolliOut;   // 5.48.0
    private static final Set<UUID> players = new LinkedHashSet<>();
    private static final Set<UUID> declined = new LinkedHashSet<>();
    private static final List<UUID> hosts = new ArrayList<>(), bosses = new ArrayList<>();
    private static final Map<UUID, Double> meter = new HashMap<>();
    private static final Map<UUID, Long> takeover = new HashMap<>();
    private static ServerBossEvent bar;

    public static void register(IEventBus game) {
        game.addListener(ElfEvent::onTick);
        game.addListener(ElfEvent::onLogin);
        game.addListener(ElfEvent::onLogout);
        game.addListener(net.neoforged.bus.api.EventPriority.HIGH, ElfEvent::onDeath);
        game.addListener(ElfEvent::onDrops);
        game.addListener(ElfEvent::onIncoming);
        game.addListener(ElfEvent::onDamage);
        game.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> reset());
    }

    private static ResourceKey<Level> arenaDim() { return inPalace ? com.newuniverse.nusmp.elf.palace.PalaceService.KEY : stageDim; }

    public static boolean active() { return phase != Phase.IDLE; }

    private static boolean enabled() { return RealmConfig.get(RealmConfig.ELF_EVENT); }

    // ================================================================ start and stop
    /** Starts the event at {@code at} in {@code level}; returns a refusal text, or null when it started. */
    public static String start(MinecraftServer server, ServerLevel level, Vec3 at) {
        if (!enabled()) return "The Elf Reincarnation event is switched off (realms.elfEvent).";
        if (active()) return "The event is already running.";
        reset();
        stageDim = level.dimension();
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) at.x, (int) at.z);
        stage = new Vec3(at.x, Math.max(y, level.getMinBuildHeight() + 1), at.z);
        if (RealmConfig.get(RealmConfig.ELF_PALACE)) com.newuniverse.nusmp.elf.palace.PalaceService.ensureBuilt(server);
        enter(Phase.INVITE);
        bar = new ServerBossEvent(Component.literal("The Elf Reincarnation"), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        MutableComponent line = Component.literal("✦ The magic stones blaze! A base rises over the kingdom, and souls five hundred years old are waking up.  ").withStyle(ChatFormatting.AQUA);
        line.append(button("[DEFEND THE KINGDOM]", "/multiverse elves join", ChatFormatting.GREEN)).append(Component.literal(" "))
                .append(button("[DECLINE]", "/multiverse elves decline", ChatFormatting.RED)).append(Component.literal(" "))
                .append(button("[WHERE?]", "/multiverse elves status", ChatFormatting.YELLOW));
        server.getPlayerList().broadcastSystemMessage(line, false);
        return null;
    }

    public static void stop(MinecraftServer server, String why) {
        if (!active()) return;
        broadcastPlayers(server, Component.literal(why).withStyle(ChatFormatting.GRAY));
        finish(server);
    }

    private static MutableComponent button(String text, String command, ChatFormatting colour) {
        return Component.literal(text).withStyle(s -> s.withColor(colour).withBold(true).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, command)));
    }

    private static void enter(Phase p) {
        phase = p;
        phaseLeft = ElfRules.seconds(p);
        phaseAge = 0;
    }

    private static void reset() {
        phase = Phase.IDLE;
        players.clear();
        declined.clear();
        hosts.clear();
        bosses.clear();
        meter.clear();
        takeover.clear();
        total = 0;
        wave = 0;
        inPalace = false; patolliOut = false;
        if (bar != null) { bar.removeAllPlayers(); bar = null; }
    }

    // ================================================================ joining
    public static String join(ServerPlayer p) {
        if (!active() || !ElfRules.canJoin(phase)) return "There is no event to join right now.";
        if (players.contains(p.getUUID())) return "You are already defending.";
        if (players.size() >= ElfRules.MAX_PLAYERS) return "The defence is full.";
        MinecraftServer server = p.server;
        ServerLevel to = server.getLevel(stageDim);
        if (to == null) return "The stage is gone.";
        CompoundTag back = new CompoundTag();
        back.putString("dim", p.level().dimension().location().toString());
        back.putDouble("x", p.getX());
        back.putDouble("y", p.getY());
        back.putDouble("z", p.getZ());
        back.putFloat("yaw", p.getYRot());
        p.getPersistentData().put(BACK, back);
        players.add(p.getUUID());
        declined.remove(p.getUUID());
        double a = players.size() * 2.399, r = 2 + players.size() * 0.4;
        p.teleportTo(to, stage.x + Math.cos(a) * r, stage.y + 1, stage.z + Math.sin(a) * r, p.getYRot(), 0f);
        return "You stand with the defenders. Hold the line.";
    }

    public static String decline(ServerPlayer p) {
        if (!active()) return "There is no event.";
        declined.add(p.getUUID());
        return "You turn away. If you carry a sleeping soul, it will still wake.";
    }

    private static void returnHome(MinecraftServer server, ServerPlayer p) {
        CompoundTag b = p.getPersistentData().getCompound(BACK);
        p.getPersistentData().remove(BACK);
        if (b.isEmpty()) return;
        ServerLevel to = server.getLevel(ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(b.getString("dim"))));
        if (to == null) {
            to = server.overworld();
            BlockPos sp = to.getSharedSpawnPos();
            p.teleportTo(to, sp.getX() + 0.5, sp.getY(), sp.getZ() + 0.5, 0f, 0f);
        } else {
            p.teleportTo(to, b.getDouble("x"), b.getDouble("y"), b.getDouble("z"), b.getFloat("yaw"), 0f);
        }
    }

    // ================================================================ the second
    static void onTick(ServerTickEvent.Post e) {
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 0) return;
        try {
            if (active()) second(server);
        } catch (RuntimeException ex) {
            LOG.warn("[anime_multiverse] The elf event skipped a second: {}", ex.toString());
        }
    }

    private static List<ServerPlayer> defenders(MinecraftServer server) {
        List<ServerPlayer> out = new ArrayList<>();
        for (UUID id : new ArrayList<>(players)) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null || !p.isAlive() || !p.level().dimension().equals(arenaDim())) { players.remove(id); continue; }
            out.add(p);
        }
        return out;
    }

    private static void second(MinecraftServer server) {
        ServerLevel lvl = server.getLevel(arenaDim());
        if (lvl == null) { finish(server); return; }
        total++;
        phaseAge++;
        phaseLeft--;
        List<ServerPlayer> def = defenders(server);
        if (bar != null) {
            bar.setName(Component.literal("The Elf Reincarnation: " + phase.name().toLowerCase() + " (" + def.size() + " defending)"));
            int len = Math.max(1, ElfRules.seconds(phase));
            bar.setProgress(Math.max(0f, Math.min(1f, phaseLeft / (float) len)));
            for (ServerPlayer p : new ArrayList<>(bar.getPlayers())) if (!players.contains(p.getUUID())) bar.removePlayer(p);
            for (ServerPlayer p : def) bar.addPlayer(p);
        }
        for (ServerPlayer p : def) decay(p);
        hosts.removeIf(id -> !(lvl.getEntity(id) instanceof LivingEntity le) || !le.isAlive());
        if (phase != Phase.INVITE && def.isEmpty()) { lose(server, "No defender is left standing. The elves hold the kingdom."); return; }
        if (total > ElfRules.TOTAL_SECONDS) { lose(server, "The night has run out. The elves hold the kingdom."); return; }
        switch (phase) {
            case INVITE -> {
                if (phaseLeft <= 0) {
                    if (players.isEmpty()) { stop(server, "Nobody answered the call; the stones go dark."); return; }
                    enter(Phase.GLOW);
                    glow(server, lvl);
                }
            }
            case GLOW -> { if (phaseLeft <= 0) enter(Phase.DESCEND); }
            case DESCEND -> {
                if (wave < ElfRules.WAVES && (phaseAge - 1) % ElfRules.WAVE_GAP == 0) { wave++; spawnWave(lvl, def, wave); }
                if ((wave >= ElfRules.WAVES && hosts.isEmpty()) || phaseLeft <= 0) { clearHosts(lvl); advance(server, lvl, def); }
            }
            case CASTLE, PALACE, FINALE -> {
                bosses.removeIf(id -> !(lvl.getEntity(id) instanceof LivingEntity le) || !le.isAlive());
                if (inPalace && phase == Phase.PALACE && !patolliOut) {
                    if (com.newuniverse.nusmp.elf.palace.PalaceService.cleared(lvl) >= com.newuniverse.nusmp.elf.palace.PalaceService.ROOMS_TO_OPEN_DAAT) {
                        com.newuniverse.nusmp.elf.palace.PalaceService.openDaat(server);
                        if (com.newuniverse.nusmp.elf.palace.PalaceService.daatOpen(server)) {
                            patolliOut = true;
                            broadcastPlayers(server, Component.literal("Da'at, the hidden room, opens. Patolli waits there.").withStyle(ChatFormatting.AQUA));
                            summonAt(lvl, def, "patolli", com.newuniverse.nusmp.elf.palace.PalaceService.arrival(com.newuniverse.nusmp.elf.palace.PalacePlan.DAAT));
                        }
                    } else if (phaseLeft <= 0) lose(server, "The elves' leaders were not stopped in time.");
                    return;
                }
                if (bosses.isEmpty()) advance(server, lvl, def);
                else if (phaseLeft <= 0) lose(server, "The elves' leaders were not stopped in time.");
            }
            case TREE -> { if (phaseLeft <= 0) win(server); }
            default -> { }
        }
    }

    private static void advance(MinecraftServer server, ServerLevel lvl, List<ServerPlayer> def) {
        Phase n = ElfRules.next(phase);
        if (n == Phase.IDLE) { win(server); return; }
        enter(n);
        switch (n) {
            case CASTLE -> broadcastPlayers(server, Component.literal("The three estates fall to their elf lords at once! Cut them down.").withStyle(ChatFormatting.AQUA));
            case PALACE -> broadcastPlayers(server, Component.literal("The climb to the top of the base: Patolli waits in the shape of Licht.").withStyle(ChatFormatting.AQUA));
            case FINALE -> broadcastPlayers(server, Component.literal("The black matter takes shape. Zagred is reborn!").withStyle(ChatFormatting.DARK_PURPLE));
            case TREE -> {
                broadcastPlayers(server, Component.literal("Zagred falls. The Spirit Light Tree rises over the kingdom, and every elf is freed.").withStyle(ChatFormatting.GREEN));
                for (ServerPlayer p : def) offerChoice(p);
            }
            default -> { }
        }
        if (n == Phase.PALACE && RealmConfig.get(RealmConfig.ELF_PALACE) && com.newuniverse.nusmp.elf.palace.PalaceService.built(server)) {
            ServerLevel pal = com.newuniverse.nusmp.elf.palace.PalaceService.level(server);
            inPalace = true; patolliOut = false;
            com.newuniverse.nusmp.elf.palace.PalaceService.arm(true, server);
            net.minecraft.world.phys.Vec3 a = com.newuniverse.nusmp.elf.palace.PalaceService.arrival(0);
            for (ServerPlayer p : def) p.teleportTo(pal, a.x + 0.5, a.y, a.z + 0.5, 0f, 0f);
            broadcastPlayers(server, Component.literal("The Shadow Palace: climb the Tree of Life, room by room. Look up a tube to rise, down to sink; sneak flips it.").withStyle(ChatFormatting.DARK_PURPLE));
            return;                                                  // Patolli comes when five rooms are cleared
        }
        if (n == Phase.FINALE && inPalace) {
            ServerLevel pal = com.newuniverse.nusmp.elf.palace.PalaceService.level(server);
            if (pal != null) summonAt(pal, def, "zagred", com.newuniverse.nusmp.elf.palace.PalaceService.arrival(com.newuniverse.nusmp.elf.palace.PalacePlan.KETER));
            return;
        }
        for (String id : ElfRules.bosses(n)) summon(lvl, def, id, bosses.size());
    }

    private static void summonAt(ServerLevel lvl, List<ServerPlayer> def, String id, Vec3 at) {
        var c = ArcRoster.byId(id);
        if (c == null || def.isEmpty()) return;
        var res = ArcSpawner.summon(lvl, c, at, 0f, def, true);
        if (res.boss() != null) bosses.add(res.boss().getUUID());
        else LOG.warn("[anime_multiverse] The elf event could not stand {}: {}", id, res.outcome());
    }

    // ================================================================ the glow, the knights, the bosses
    private static void glow(MinecraftServer server, ServerLevel lvl) {
        ElfData data = ElfData.get(server);
        int woke = 0;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            int s = data.state(p.getUUID());
            if (s == ElfRules.DORMANT) {
                data.set(p.getUUID(), ElfRules.AWAKE);
                p.displayClientMessage(Component.literal("Light floods through you. A voice inside you says: 'Let me out.' (When the event ends you may /multiverse elves bond or release.)").withStyle(ChatFormatting.AQUA), false);
                woke++;
            }
        }
        broadcastPlayers(server, Component.literal("A white light sweeps the land. Elves descend on the kingdom!").withStyle(ChatFormatting.AQUA));
        if (woke > 0) LOG.info("[anime_multiverse] {} elf soul(s) woke.", woke);
    }

    private static void spawnWave(ServerLevel lvl, List<ServerPlayer> def, int wave) {
        if (def.isEmpty()) return;
        int want = ElfRules.waveSize(wave, def.size());
        for (int i = 0; i < want && hosts.size() < ElfRules.HOST_CAP; i++) {
            ServerPlayer near = def.get(lvl.random.nextInt(def.size()));
            double a = lvl.random.nextDouble() * Math.PI * 2, r = 14 + lvl.random.nextDouble() * 8;
            double x = near.getX() + Math.cos(a) * r, z = near.getZ() + Math.sin(a) * r;
            int y = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) x, (int) z);
            Vindicator v = EntityType.VINDICATOR.create(lvl);
            if (v == null) continue;
            v.moveTo(x, y, z, lvl.random.nextFloat() * 360f, 0f);
            v.setCustomName(Component.literal("Possessed Knight").withStyle(ChatFormatting.AQUA));
            v.setPersistenceRequired();
            v.addTag(HOST_TAG);
            AttributeInstance hp = v.getAttribute(Attributes.MAX_HEALTH);
            if (hp != null) { hp.setBaseValue(60); v.setHealth(60f); }
            v.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_AXE));
            v.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.IRON_HELMET));
            for (EquipmentSlot s : EquipmentSlot.values()) v.setDropChance(s, 0f);
            v.setTarget(near);
            if (lvl.addFreshEntity(v)) hosts.add(v.getUUID());
        }
    }

    private static void clearHosts(ServerLevel lvl) {
        for (UUID id : hosts) { Entity en = lvl.getEntity(id); if (en != null) en.discard(); }
        hosts.clear();
    }

    private static void summon(ServerLevel lvl, List<ServerPlayer> def, String id, int index) {
        var c = ArcRoster.byId(id);
        if (c == null || def.isEmpty()) return;
        double a = index * 2.1 + 0.5, r = 14;
        Vec3 at = new Vec3(stage.x + Math.cos(a) * r, stage.y, stage.z + Math.sin(a) * r);
        int y = lvl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, (int) at.x, (int) at.z);
        var res = ArcSpawner.summon(lvl, c, new Vec3(at.x, y, at.z), 0f, def, true);
        if (res.boss() != null) bosses.add(res.boss().getUUID());
        else LOG.warn("[anime_multiverse] The elf event could not stand {}: {}", id, res.outcome());
    }

    // ================================================================ the end
    private static void win(MinecraftServer server) {
        broadcastPlayers(server, Component.literal("The kingdom is saved. The Elf Reincarnation is over.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        finish(server);
    }

    private static void lose(MinecraftServer server, String why) {
        broadcastPlayers(server, Component.literal(why).withStyle(ChatFormatting.RED));
        finish(server);
    }

    private static void finish(MinecraftServer server) {
        if (inPalace) com.newuniverse.nusmp.elf.palace.PalaceService.arm(false, server);
        ServerLevel lvl = server.getLevel(arenaDim());
        if (lvl != null) {
            clearHosts(lvl);
            for (UUID id : bosses) { Entity en = lvl.getEntity(id); if (en != null && en.isAlive()) en.discard(); }
        }
        for (UUID id : new ArrayList<>(players)) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) returnHome(server, p);
        }
        reset();
    }

    private static void broadcastPlayers(MinecraftServer server, Component c) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) if (players.contains(p.getUUID()) || phase == Phase.INVITE) p.displayClientMessage(c, false);
    }

    // ================================================================ the soul
    private static void offerChoice(ServerPlayer p) {
        if (ElfData.get(p.server).state(p.getUUID()) != ElfRules.AWAKE) return;
        MutableComponent m = Component.literal("Your elf asks what comes next:  ").withStyle(ChatFormatting.AQUA);
        m.append(button("[BOND]", "/multiverse elves bond", ChatFormatting.GREEN)).append(Component.literal(" "))
                .append(button("[RELEASE]", "/multiverse elves release", ChatFormatting.YELLOW));
        p.displayClientMessage(m, false);
    }

    public static String bond(ServerPlayer p) {
        ElfData d = ElfData.get(p.server);
        int s = d.state(p.getUUID()), n = ElfRules.bond(s);
        if (n == s) return "Your elf is not awake.";
        d.set(p.getUUID(), n);
        applyBond(p);
        return "You and your elf are one now: lighter on your feet, gentler in a fist.";
    }

    public static String release(ServerPlayer p) {
        ElfData d = ElfData.get(p.server);
        int s = d.state(p.getUUID()), n = ElfRules.release(s);
        if (n == s) return "Your elf is not awake.";
        d.set(p.getUUID(), n);
        p.addItem(new ItemStack(Items.TOTEM_OF_UNDYING));
        return "Your elf slips free, leaving a keepsake behind. Thank you, it says.";
    }

    private static void applyBond(ServerPlayer p) {
        AttributeInstance sp = p.getAttribute(Attributes.MOVEMENT_SPEED), at = p.getAttribute(Attributes.ATTACK_DAMAGE);
        if (sp != null) { sp.removeModifier(BOND_ID); sp.addPermanentModifier(new AttributeModifier(BOND_ID, 0.06, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
        if (at != null) { at.removeModifier(BOND_ID); at.addPermanentModifier(new AttributeModifier(BOND_ID, -0.05, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)); }
    }

    private static void decay(ServerPlayer p) {
        meter.computeIfPresent(p.getUUID(), (k, v) -> Math.max(0, v - ElfRules.DECAY));
        Long end = takeover.get(p.getUUID());
        if (end != null && p.level().getGameTime() >= end) takeover.remove(p.getUUID());
    }

    /** The pressure of a blow fills the awakened defender's meter; at full the elf takes over for a few seconds (stronger and faster, and by default it hits only monsters). */
    static void onDamage(LivingDamageEvent.Post e) {
        if (!active() || !(e.getEntity() instanceof ServerPlayer p) || !players.contains(p.getUUID())) return;
        if (ElfData.get(p.server).state(p.getUUID()) != ElfRules.AWAKE || takeover.containsKey(p.getUUID())) return;
        double m = meter.merge(p.getUUID(), ElfRules.pressure(e.getNewDamage(), p.getMaxHealth()), Double::sum);
        if (m < ElfRules.METER_FULL) return;
        meter.put(p.getUUID(), 0.0);
        int ticks = ElfRules.TAKEOVER_SECONDS * 20;
        takeover.put(p.getUUID(), p.level().getGameTime() + ticks);
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, ticks, 1));
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1));
        p.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, ticks, 0));
        p.displayClientMessage(Component.literal("Your elf takes over! It will not strike your friends.").withStyle(ChatFormatting.AQUA), true);
    }

    static void onIncoming(LivingIncomingDamageEvent e) {
        if (takeover.isEmpty() || !(e.getEntity() instanceof Player)) return;
        if (e.getSource().getEntity() instanceof ServerPlayer who && takeover.containsKey(who.getUUID()) && !RealmConfig.get(RealmConfig.ELF_PVP)) e.setCanceled(true);
    }

    // ================================================================ the rest of the events
    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.level().isClientSide) return;
        ElfData d = ElfData.get(p.server);
        int s = d.state(p.getUUID());
        if (s == ElfRules.UNROLLED) {
            s = ElfRules.roll(RealmConfig.get(RealmConfig.SOUL_CHANCE), p.getRandom().nextDouble());
            d.set(p.getUUID(), s);
        }
        if (s == ElfRules.BONDED) applyBond(p);
        if (p.getPersistentData().contains(BACK) && !players.contains(p.getUUID())) returnHome(p.server, p);
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent e) {
        UUID id = e.getEntity().getUUID();
        players.remove(id);
        declined.remove(id);
        meter.remove(id);
        takeover.remove(id);
    }

    static void onDeath(LivingDeathEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && players.remove(p.getUUID())) {
            p.getPersistentData().remove(BACK);
            meter.remove(p.getUUID());
            takeover.remove(p.getUUID());
        }
    }

    static void onDrops(LivingDropsEvent e) {
        if (e.getEntity().getTags().contains(HOST_TAG)) e.getDrops().clear();
    }

    public static String status() {
        if (!active()) return "No elf event is running.";
        return "Elf Reincarnation: " + phase.name().toLowerCase() + ", " + phaseLeft + " s left in the phase, " + players.size() + " defender(s), " + hosts.size() + " knight(s) standing. Join with /multiverse elves join while it is open.";
    }

    /** Test hook: how many knights and bosses are tracked (never above the caps). */
    static int[] tracked() { return new int[]{hosts.size(), bosses.size(), players.size()}; }
}
