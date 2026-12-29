package com.newuniverse.nusmp.realm.game;

import com.newuniverse.nusmp.arc.ArcSpawner;
import com.newuniverse.nusmp.arc.early.EarlyRoster;
import com.newuniverse.nusmp.item.NUItems;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Why (5.44.0, owner: "build the battle royale"): High Priest Gifso's Temple Battle Royale in the Hidden Sea Temple. {@code /multiverse realm game} (inside the realm) joins the lobby; 30 seconds later the
 * game starts: each player (at most 8) is sealed into one of four maze arenas with a priest to beat (a boosted Drowned with a trident); a player who beats their priest may roam and help. A player who would
 * die is saved at 1 health and put to sleep in the Rest Hall, out of the game. Between 3 and 6 minutes in there is a 30% chance of the Despair Night: Vetto invades and the time limit ends; killing him wins
 * the bigger prize. Win: every priest down (or Vetto down); the players still in get Magic Stones and a feast. Loss: ten minutes pass or nobody is left.
 * Server only, one game at a time, all state keyed by player UUID and dropped on logout, death, leaving the realm and server stop. Worst case per second: up to 8 players checked, 4 priests and Vetto alive;
 * nothing else is spawned, no block changes, no packets beyond chat lines. Off with the server setting {@code realms.templeGame}.
 */
public final class TempleGame {
    private TempleGame() {}

    public static final String FOE_TAG = "nusmp_temple_foe";

    private enum Phase { IDLE, LOBBY, PLAYING }

    private static Phase phase = Phase.IDLE;
    private static final Set<UUID> LOBBY = new LinkedHashSet<>();
    private static final Map<UUID, Integer> ARENA_OF = new LinkedHashMap<>();   // playing, in the game
    private static final Set<UUID> OUT = new LinkedHashSet<>();                 // defeated, asleep in the Rest Hall
    private static final List<UUID> PRIESTS = new ArrayList<>();
    private static UUID vetto;
    private static boolean vettoDespair;
    private static final List<UUID> INVADERS = new ArrayList<>();                  // 5.49.0: Zarick and Zuta of the Despair Night
    private static final Map<UUID, Long> WISHES = new LinkedHashMap<>();             // 5.49.0: winners who may still pick one wish (until this game tick)
    private static long lobbyEnds, startedAt;
    private static int despairAt = -1;
    private static boolean despair;

    public static boolean running() { return phase != Phase.IDLE; }

    /** A player asks to play: opens the lobby or joins it. Returns the line to tell them. */
    public static String join(ServerPlayer p) {
        if (phase == Phase.PLAYING) return "A game is already being played. Wait for it to end.";
        if (LOBBY.size() >= TempleGameRules.MAX_PLAYERS && !LOBBY.contains(p.getUUID())) return "The game is full.";
        if (phase == Phase.IDLE) { phase = Phase.LOBBY; lobbyEnds = p.level().getGameTime() + TempleGameRules.LOBBY_TICKS; }
        LOBBY.add(p.getUUID());
        return "You join Gifso's game. It begins in " + Math.max(1, (lobbyEnds - p.level().getGameTime()) / 20) + " seconds (" + LOBBY.size() + " player(s)).";
    }

    /** The second: called by the realm service for the Hidden Sea Temple while somebody is in it. */
    public static void second(MinecraftServer server, ServerLevel lvl, int ox, int oy, int oz) {
        if (phase == Phase.IDLE) return;
        long now = lvl.getGameTime();
        if (phase == Phase.LOBBY) {
            LOBBY.removeIf(id -> { ServerPlayer p = server.getPlayerList().getPlayer(id); return p == null || !p.isAlive() || p.level() != lvl; });
            if (LOBBY.isEmpty()) { reset(lvl, false); return; }
            if (now >= lobbyEnds) start(server, lvl, ox, oy, oz, now);
            return;
        }
        // playing
        List<ServerPlayer> in = new ArrayList<>();
        for (UUID id : new ArrayList<>(ARENA_OF.keySet())) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null || !p.isAlive() || p.level() != lvl) { ARENA_OF.remove(id); OUT.remove(id); continue; }
            in.add(p);
        }
        if (ARENA_OF.isEmpty()) { reset(lvl, false); return; }
        List<ServerPlayer> alive = new ArrayList<>();
        for (ServerPlayer p : in) if (!OUT.contains(p.getUUID())) alive.add(p);
        if (alive.isEmpty()) { tell(in, "Everyone has fallen asleep. Gifso wins this round.", ChatFormatting.GRAY); reset(lvl, false); return; }
        for (ServerPlayer p : alive) {                                         // the seal: you cannot leave your arena until your priest is beaten
            TempleGameRules.Arena a = TempleGameRules.ARENAS[ARENA_OF.get(p.getUUID())];
            if (priestDown(lvl, ARENA_OF.get(p.getUUID()))) continue;
            if (TempleGameRules.outside(a, p.getX() - (ox + a.x()), p.getZ() - (oz + a.z()))) {
                p.teleportTo(lvl, ox + a.x() + 0.5, oy + a.y(), oz + a.z() + 0.5, p.getYRot(), 0f);
                p.displayClientMessage(Component.literal("You cannot leave the arena until the game is done.").withStyle(ChatFormatting.AQUA), true);
            }
        }
        if (despair) {
            var v = vetto == null ? null : lvl.getEntity(vetto);
            if (vetto != null && (v == null || !v.isAlive())) win(lvl, alive, true);
            else if (v instanceof LivingEntity vl && com.newuniverse.nusmp.realm.RealmConfig.get(com.newuniverse.nusmp.realm.RealmConfig.VETTO_PHASES) && TempleGameRules.despairForm(vettoDespair, vl.getHealth(), vl.getMaxHealth())) despairForm(vl, alive);
            return;
        }
        if (allPriestsDown(lvl)) { win(lvl, alive, false); return; }
        long played = now - startedAt;
        if (despairAt >= 0 && played >= despairAt) { startDespair(lvl, ox, oy, oz, alive); return; }
        if (played >= TempleGameRules.GAME_TICKS) { tell(alive, "Time is up. The priests win, and the game ends.", ChatFormatting.GRAY); reset(lvl, false); }
    }

    private static void start(MinecraftServer server, ServerLevel lvl, int ox, int oy, int oz, long now) {
        List<ServerPlayer> players = new ArrayList<>();
        for (UUID id : LOBBY) { ServerPlayer p = server.getPlayerList().getPlayer(id); if (p != null && players.size() < TempleGameRules.MAX_PLAYERS) players.add(p); }
        LOBBY.clear();
        phase = Phase.PLAYING; startedAt = now; despair = false; vetto = null; OUT.clear(); ARENA_OF.clear(); PRIESTS.clear();
        despairAt = TempleGameRules.despairAt(lvl.random.nextDouble(), lvl.random.nextDouble());
        int[] count = new int[TempleGameRules.ARENAS.length];
        for (int i = 0; i < players.size(); i++) { int a = i % TempleGameRules.ARENAS.length; count[a]++; ARENA_OF.put(players.get(i).getUUID(), a); }
        for (int a = 0; a < count.length; a++) if (count[a] > 0) spawnPriest(lvl, ox, oy, oz, a, count[a]);
        for (ServerPlayer p : players) {
            TempleGameRules.Arena a = TempleGameRules.ARENAS[ARENA_OF.get(p.getUUID())];
            p.teleportTo(lvl, ox + a.x() + 3.5, oy + a.y(), oz + a.z() + 0.5, p.getYRot(), 0f);
            p.displayClientMessage(Component.literal("Gifso: Temple Shuffle! Beat the priest in the " + a.name() + " and the game is yours. Nobody leaves before it is done!").withStyle(ChatFormatting.AQUA), false);
        }
    }

    private static void spawnPriest(ServerLevel lvl, int ox, int oy, int oz, int arena, int players) {
        TempleGameRules.Arena a = TempleGameRules.ARENAS[arena];
        Drowned d = EntityType.DROWNED.create(lvl);
        if (d == null) return;
        d.moveTo(ox + a.x() - 3.5, oy + a.y(), oz + a.z() + 0.5, 0f, 0f);
        d.setCustomName(Component.literal(a.priest()));
        d.setCustomNameVisible(true);
        d.getAttribute(Attributes.MAX_HEALTH).setBaseValue(TempleGameRules.priestHealth(players));
        d.setHealth(TempleGameRules.priestHealth(players));
        d.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(7.0);
        d.getAttribute(Attributes.ARMOR).setBaseValue(8.0);
        d.getAttribute(Attributes.FOLLOW_RANGE).setBaseValue(40.0);
        d.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.TRIDENT));
        d.setPersistenceRequired();
        d.addTag(FOE_TAG);
        if (lvl.addFreshEntity(d)) PRIESTS.add(d.getUUID());
    }

    private static boolean priestDown(ServerLevel lvl, int arena) {
        String name = TempleGameRules.ARENAS[arena].priest();
        for (UUID id : PRIESTS) { var e = lvl.getEntity(id); if (e != null && e.isAlive() && e.getCustomName() != null && name.equals(e.getCustomName().getString())) return false; }
        return true;
    }

    /** 5.51.0: the second phase: one roar, a weakness on the players near him, and Vetto himself stronger and faster for the rest of the fight. */
    private static void despairForm(LivingEntity v, List<ServerPlayer> alive) {
        vettoDespair = true;
        v.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, Integer.MAX_VALUE, 1, false, false));
        v.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, Integer.MAX_VALUE, 1, false, false));
        v.level().playSound(null, v.blockPosition(), net.minecraft.sounds.SoundEvents.WITHER_SPAWN, net.minecraft.sounds.SoundSource.HOSTILE, 3f, 0.6f);
        for (ServerPlayer p : alive)
            if (p.distanceToSqr(v) <= TempleGameRules.ROAR_RADIUS * TempleGameRules.ROAR_RADIUS) p.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, TempleGameRules.ROAR_TICKS, 0));
        tell(alive, "Vetto: Beast Magic is only my beginning... DESPAIR!", ChatFormatting.DARK_RED);
    }

    private static boolean allPriestsDown(ServerLevel lvl) {
        for (UUID id : PRIESTS) { var e = lvl.getEntity(id); if (e != null && e.isAlive()) return false; }
        return true;
    }

    private static void startDespair(ServerLevel lvl, int ox, int oy, int oz, List<ServerPlayer> alive) {
        despair = true; vettoDespair = false;
        var made = ArcSpawner.summon(lvl, EarlyRoster.VETTO, new Vec3(ox + TempleGameRules.INVASION[0] + 0.5, oy + TempleGameRules.INVASION[1], oz + TempleGameRules.INVASION[2] + 0.5), 0f, alive, true);
        if (made.boss() != null) { vetto = made.boss().getUUID(); made.boss().addTag(FOE_TAG); }
        if (made.boss() != null) {                                                  // 5.49.0: Zarick (chains) and Zuta (vines) come with him; Vetto alone decides the win
            for (var c : List.of(com.newuniverse.nusmp.arc.seabed.SeabedTable.ZARICK, com.newuniverse.nusmp.arc.seabed.SeabedTable.ZUTA)) {
                var extra = ArcSpawner.summon(lvl, c, new Vec3(ox + TempleGameRules.INVASION[0] + (INVADERS.size() == 0 ? -6 : 6) + 0.5, oy + TempleGameRules.INVASION[1], oz + TempleGameRules.INVASION[2] + 0.5), 0f, alive, true);
                if (extra.boss() != null) { extra.boss().addTag(FOE_TAG); INVADERS.add(extra.boss().getUUID()); }
            }
        }
        tell(alive, "Gifso: Despair Night! I am changing the rules: no time limit. Defeat the invader and I will grant your wish!", ChatFormatting.DARK_RED);
        if (vetto == null) { win(lvl, alive, true); return; }                    // Vetto is switched off on this server: the despair is won by waiting it out
        for (UUID id : new ArrayList<>(PRIESTS)) { var e = lvl.getEntity(id); if (e != null) e.discard(); }
        PRIESTS.clear();
        for (ServerPlayer p : alive) ARENA_OF.put(p.getUUID(), 0);
    }

    private static void win(ServerLevel lvl, List<ServerPlayer> winners, boolean wasDespair) {
        for (ServerPlayer p : winners) {
            p.getInventory().add(new ItemStack(NUItems.MAGIC_STONE.get(), TempleGameRules.stones(wasDespair)));
            p.getInventory().add(new ItemStack(Items.COOKED_COD, 16));
            p.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 600, 1));
            p.addEffect(new MobEffectInstance(MobEffects.LUCK, 72000, 0));
            p.setHealth(p.getMaxHealth());
            p.displayClientMessage(Component.literal("Gifso: You win! A feast and a wish within my power. Come and play again!").withStyle(ChatFormatting.GOLD), false);
            NusmpEvents.fire(p, "temple.game", wasDespair ? "despair" : "win");
            offerWish(lvl, p, wasDespair);
        }
        reset(lvl, true);
    }

    /** 5.49.0: the winner may pick one wish within five minutes (clickable chat buttons); the fixed prize above is kept. Off with {@code realms.templeWish}. */
    private static void offerWish(ServerLevel lvl, ServerPlayer p, boolean despair) {
        if (!com.newuniverse.nusmp.realm.RealmConfig.get(com.newuniverse.nusmp.realm.RealmConfig.TEMPLE_WISH)) return;
        if (WISHES.size() >= 16) WISHES.remove(WISHES.keySet().iterator().next());
        WISHES.put(p.getUUID(), lvl.getGameTime() + TempleGameRules.WISH_TICKS);
        var line = Component.literal("Gifso: One wish within my power. Choose: ").withStyle(ChatFormatting.GOLD);
        String[][] labels = {{"stones", "[Magic Stones]"}, {"gear", "[Sea Treasure]"}, {"vitality", "[Vitality]"}, {"sigil", "[Tide Sigil]"}};
        for (String[] l : labels) line.append(Component.literal(l[1] + " ").withStyle(st -> st.withColor(ChatFormatting.AQUA).withBold(true)
                .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/multiverse realm wish " + l[0]))));
        p.displayClientMessage(line, false);
    }

    /** One wish, once, only within the window after a win. Returns the line to tell the player. */
    public static String wish(ServerPlayer p, String id) {
        Long until = WISHES.get(p.getUUID());
        if (until == null || p.level().getGameTime() > until) { WISHES.remove(p.getUUID()); return "You have no wish to make."; }
        if (!TempleGameRules.validWish(id)) return "Gifso does not know that wish.";
        WISHES.remove(p.getUUID());
        switch (id) {
            case "stones" -> p.getInventory().add(new ItemStack(NUItems.MAGIC_STONE.get(), 16));
            case "gear" -> { p.getInventory().add(new ItemStack(Items.HEART_OF_THE_SEA)); p.getInventory().add(new ItemStack(Items.NAUTILUS_SHELL, 4)); p.getInventory().add(new ItemStack(Items.TRIDENT)); }
            case "vitality" -> { p.addEffect(new MobEffectInstance(MobEffects.HEALTH_BOOST, 36000, 2)); p.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 12000, 3)); }
            default -> p.getInventory().add(new ItemStack(com.newuniverse.nusmp.realm.RealmItems.TIDE_GATE_SIGIL.get()));
        }
        return "Gifso grants your wish.";
    }

    private static void tell(List<ServerPlayer> to, String text, ChatFormatting c) { for (ServerPlayer p : to) p.displayClientMessage(Component.literal(text).withStyle(c), false); }

    /** Ends the game and removes every foe it made. */
    private static void reset(ServerLevel lvl, boolean won) {
        for (UUID id : new ArrayList<>(PRIESTS)) { var e = lvl.getEntity(id); if (e != null) e.discard(); }
        if (vetto != null) { var e = lvl.getEntity(vetto); if (e != null) e.discard(); }
        for (UUID id : INVADERS) { var e = lvl.getEntity(id); if (e != null) e.discard(); }
        INVADERS.clear();
        PRIESTS.clear(); LOBBY.clear(); ARENA_OF.clear(); OUT.clear();
        vetto = null; vettoDespair = false; despair = false; despairAt = -1; phase = Phase.IDLE;
    }

    /** Server stopping, or the realm is unloaded: forget everything. */
    public static void clear() { INVADERS.clear(); WISHES.clear(); PRIESTS.clear(); LOBBY.clear(); ARENA_OF.clear(); OUT.clear(); vetto = null; vettoDespair = false; despair = false; despairAt = -1; phase = Phase.IDLE; }

    public static void onLogout(UUID id) { WISHES.remove(id); LOBBY.remove(id); if (ARENA_OF.remove(id) != null) OUT.remove(id); }

    /** A player who would die in the game is saved at 1 health, put to sleep in the Rest Hall, and is out. */
    public static void onDeath(LivingDeathEvent e) {
        if (phase != Phase.PLAYING || !(e.getEntity() instanceof ServerPlayer p) || !ARENA_OF.containsKey(p.getUUID()) || OUT.contains(p.getUUID())) return;
        if (!(p.level() instanceof ServerLevel lvl)) return;
        e.setCanceled(true);
        OUT.add(p.getUUID());
        p.setHealth(1f);
        p.removeAllEffects();
        p.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 4));
        var s = com.newuniverse.nusmp.realm.RealmData.get(lvl.getServer()).state("sea_temple");
        p.teleportTo(lvl, s.ox + TempleGameRules.REST[0] + 0.5, s.oy + TempleGameRules.REST[1], s.oz + TempleGameRules.REST[2] + 0.5, p.getYRot(), 0f);
        p.displayClientMessage(Component.literal("You fall asleep in the Rest Hall. You are out of the game, but safe.").withStyle(ChatFormatting.GRAY), false);
    }

    /** The priests drop nothing: the prize is the game's. */
    public static void onDrops(LivingDropsEvent e) {
        LivingEntity v = e.getEntity();
        if (v.getTags().contains(FOE_TAG)) e.setCanceled(true);
    }
}
