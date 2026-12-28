package com.newuniverse.nusmp.hall;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.arc.nameless.NamelessReward;
import com.newuniverse.nusmp.blackclover.GrimoireAcceptance;
import com.newuniverse.nusmp.blackclover.GrimoireCover;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.crucible.CrucibleHook;
import com.newuniverse.nusmp.labyrinth.mega.path.DungeonPaths;
import com.newuniverse.nusmp.modeladder.LadderRules;
import com.newuniverse.nusmp.modeladder.ModeLadder;
import com.newuniverse.nusmp.relics.Grade;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.RelicLoot;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why (7.52.0, owner): the Veldanava hall also hands out relics and grimoires, and other people than the dragon wait in it. The dungeon's relic vault shows its relics there: touching a pedestal, or the line in chat, opens the
 * hall, and the choice goes through the vault's own rules ({@link CrucibleHook#fromHall}): one relic per vault, the first choice counts, the player must still stand in the vault. Whoever of the team was still looking gets the
 * hall closed. Grimoires: only an admin opens that hall. Server thread; one small entry per player who has a hall open, gone with the choice or the logout. Cost: one packet per opening and per choice, nothing per tick.
 */
public final class HallServer {
    private HallServer() {}

    /** {@code sector}: the vault, -1 = none; {@code test}: nothing is given. */
    private record Open(int kind, int host, List<String> ids, List<String> sides, long sector, boolean test) { }
    private static final Map<UUID, Open> OPEN = new HashMap<>();
    private static final Map<UUID, Long> LAST = new HashMap<>();
    private static int turn;

    public static void forget(UUID id) { OPEN.remove(id); LAST.remove(id); }
    public static void clear() { OPEN.clear(); LAST.clear(); }

    private static void show(ServerPlayer p, Open o) { OPEN.put(p.getUUID(), o); HallNet.send(p, new HallNet.Offer(o.kind, o.host, HallRules.LOOK, o.ids, o.sides)); }
    private static void answer(ServerPlayer p, Open o, int answer) { if (answer != HallRules.NO) OPEN.remove(p.getUUID()); HallNet.send(p, new HallNet.Offer(o.kind, o.host, answer, List.of(), List.of())); }

    // ---------------------------------------------------------------- the relic vault
    /** Opens the hall with the relics of this vault. False: this player cannot see it (no mod on that side, a machine), so the pedestal itself has to answer. */
    public static boolean vault(ServerPlayer p, Sector s) {
        if (!HallNet.reaches(p)) return false;
        List<String> ids = new ArrayList<>(), sides = new ArrayList<>(); for (String id : s.crucible.offered) if (id != null && !id.isEmpty() && ids.size() < HallRules.MAX) { ids.add(id); sides.add(CrucibleHook.road(id)); }
        if (ids.isEmpty()) return false;
        show(p, new Open(HallRules.RELICS, host(s.seed), ids, sides, s.id, false)); return true;
    }
    /** The line in chat when a vault shows its relics. */
    public static void prompt(ServerPlayer p) {
        p.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.hall.prompt", "Open the hall to choose your relic").withStyle(st -> st.withColor(ChatFormatting.AQUA).withUnderlined(true)
                .withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/anime_multiverse_hall")).withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatableWithFallback("message.anime_multiverse.hall.hover", "Click here, or touch a pedestal")))), false);
    }
    /** The vault is decided: the others who still look at its relics get their hall closed. */
    private static void others(ServerPlayer chooser, long sector) {
        for (ServerPlayer p : chooser.getServer().getPlayerList().getPlayers()) { Open o = OPEN.get(p.getUUID()); if (p != chooser && o != null && o.sector == sector) answer(p, o, HallRules.CLOSED); }
    }

    // ---------------------------------------------------------------- grimoires and the test halls
    /** Three different grimoires. A quarter of them have the rare cover of their kingdom, never a forbidden one. */
    static List<String> grimoires(ServerPlayer p) {
        List<MagicType> pool = new ArrayList<>(GrimoireAcceptance.starterPool(null)); java.util.Collections.shuffle(pool, new java.util.Random(p.getRandom().nextLong())); List<String> out = new ArrayList<>();
        for (int i = 0; i < Math.min(3, pool.size()); i++) out.add(GrimoireAcceptance.rollKingdom(p.getRandom()).coverFor(p.getRandom().nextInt(4) == 0 ? 4 : 3).name() + ":" + pool.get(i).name());
        return out;
    }
    public static void openGrimoires(ServerPlayer p, int host, boolean test) {
        List<String> ids = grimoires(p); show(p, new Open(HallRules.GRIMOIRES, host, ids, ids.stream().map(s -> cover(s).kingdom.displayName).toList(), -1, test));
    }
    /** Relics to look at; nothing is given and none leaves the world's pool. */
    public static void testRelics(ServerPlayer p) {
        List<RelicDef> l = RelicLoot.peekUnissued(p.serverLevel(), p.getRandom(), Grade.UNIQUE, Grade.GENESIS, 3, d -> !d.hasPair()); if (l.isEmpty()) { p.sendSystemMessage(Component.literal("No free relic is left in this world to show.")); return; }
        show(p, new Open(HallRules.RELICS, next(), l.stream().map(RelicDef::id).toList(), l.stream().map(d -> CrucibleHook.road(d.id())).toList(), -1, true));
    }
    /** The owner's word (2026-12-27): the dragon waits in every hall, only what he offers differs. The setting hallGuests lets Miren, Asta and Noelle take turns with him as in 7.52.0. */
    private static int host(long seed) { return com.newuniverse.nusmp.labyrinth.mega.theme.ThemeConfig.get(com.newuniverse.nusmp.labyrinth.mega.theme.ThemeConfig.HALL_GUESTS) ? HallRules.host(seed) : HallRules.DRAGON; }
    /** The host of a test hall. */
    public static int next() { return host(++turn * 7919L); }

    static GrimoireCover cover(String id) { return GrimoireCover.byName(id.substring(0, Math.max(0, id.indexOf(':'))), 3); }
    static MagicType magic(String id) { try { return MagicType.valueOf(id.substring(id.indexOf(':') + 1)); } catch (IllegalArgumentException e) { return null; } }

    // ---------------------------------------------------------------- paths and difficulties
    public static boolean busy(ServerPlayer p) { return OPEN.containsKey(p.getUUID()); }
    /** The paths down (7.67.0): {@code weaker} per cent less healing on the hard one, {@code curse} on the cursed one (null: not offered), until {@code floor} is behind the player. False: this player cannot see the hall. */
    public static boolean paths(ServerPlayer p, int weaker, String curse, int floor, boolean test) {
        if (!HallNet.reaches(p)) return false;
        List<String> ids = new ArrayList<>(List.of("safe:", "hard:" + weaker)); if (curse != null) ids.add("cursed:" + curse);
        show(p, new Open(HallRules.PATHS, HallRules.DRAGON, ids, ids.stream().map(i -> String.valueOf(floor)).toList(), -1, test)); return true;
    }
    /** The four difficulties; {@code doors}: for each of {@link LadderRules#DOORS} what LadderRules.door says. */
    public static boolean modes(ServerPlayer p, List<String> doors, boolean test) {
        if (!HallNet.reaches(p)) return false;
        List<String> ids = new ArrayList<>(), sides = new ArrayList<>();
        for (int i = 0; i < LadderRules.DOORS.length; i++) { int d = LadderRules.DOORS[i]; ids.add(LadderRules.name(d).toLowerCase(java.util.Locale.ROOT) + ":" + doors.get(i)); sides.add(String.valueOf(Math.round(100 * LadderRules.dropChance(d)))); }
        show(p, new Open(HallRules.MODES, HallRules.DRAGON, ids, sides, -1, test)); return true;
    }
    private static String before(String id) { return id.substring(0, Math.max(0, id.indexOf(':'))); }

    // ---------------------------------------------------------------- the choice
    /** What the player asked for; true when it was given. Everything is judged here: an open hall, a real stand, at most two asks a second, then the rules of the vault or of the grimoires. */
    public static boolean pick(ServerPlayer p, int index) {
        Open o = OPEN.get(p.getUUID()); if (o == null || !p.isAlive() || p.isSpectator()) return false;
        if (index == HallRules.LEFT) { OPEN.remove(p.getUUID()); if (o.kind == HallRules.PATHS && !o.test) DungeonPaths.left(p); return false; }
        long now = p.getServer().getTickCount(); Long last = LAST.put(p.getUUID(), now); if (last != null && now - last >= 0 && now - last < 10) return false;
        if (index < 0 || index >= o.ids.size()) { answer(p, o, HallRules.NO); return false; }
        boolean given;
        if (o.test) { given = true; p.sendSystemMessage(Component.literal("This was a test hall: nothing was given.").withStyle(ChatFormatting.GRAY)); }
        else if (o.kind == HallRules.RELICS) {
            CrucibleHook.HallPick r = CrucibleHook.fromHall(p, o.sector, o.ids, index); if (r != CrucibleHook.HallPick.NO) others(p, o.sector); if (r == CrucibleHook.HallPick.OVER) { answer(p, o, HallRules.CLOSED); return false; }
            given = r == CrucibleHook.HallPick.GIVEN; if (given) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "hall.relic");
        } else given = o.kind == HallRules.PATHS ? DungeonPaths.fromHall(p, before(o.ids.get(index))) : o.kind == HallRules.MODES ? ModeLadder.fromHall(p, before(o.ids.get(index))) : grimoire(p, o.ids.get(index));
        answer(p, o, given ? index : HallRules.NO); return given;
    }
    /** The first grimoire of a player binds as in the tower; whoever has one gets a second book and keeps the first. */
    private static boolean grimoire(ServerPlayer p, String id) {
        MagicType m = magic(id); if (m == null) return false; GrimoireCover c = cover(id);
        return com.newuniverse.nusmp.rebirth.GrimoireErasure.owned(p).isEmpty() ? GrimoireAcceptance.grantExactChecked(p, c, m, null) : GrimoireAcceptance.grantExtraChecked(p, c, m);
    }

    // ---------------------------------------------------------------- commands
    /** What the line in chat runs, open to every player: the relics of the vault they stand in, else a skill that still waits. */
    public static LiteralArgumentBuilder<CommandSourceStack> player() {
        return Commands.literal("anime_multiverse_hall").requires(s -> s.getEntity() instanceof ServerPlayer).executes(c -> {
            ServerPlayer p = c.getSource().getPlayerOrException(); if (CrucibleHook.openHall(p)) return 1;
            if (NamelessReward.pending(p) > 0) { NamelessReward.offer(p); return 1; }
            p.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.hall.nothing", "Nothing waits for you in the hall right now."), true); return 0;
        });
    }
    private static final List<String> NAMES = List.of("veldanava", "miren", "asta", "noelle");
    /** /multiverse hall_grimoires (players) [host]: opens the hall with three grimoires; the chosen one is really given. */
    public static LiteralArgumentBuilder<CommandSourceStack> admin() {
        return Commands.literal("hall_grimoires").requires(s -> s.hasPermission(2)).then(Commands.argument("players", EntityArgument.players()).executes(c -> give(c.getSource(), EntityArgument.getPlayers(c, "players"), "veldanava"))
                .then(Commands.argument("host", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(NAMES, b)).executes(c -> give(c.getSource(), EntityArgument.getPlayers(c, "players"), StringArgumentType.getString(c, "host")))));
    }
    private static int give(CommandSourceStack s, java.util.Collection<ServerPlayer> players, String host) {
        int h = NAMES.indexOf(host); if (h < 0) { s.sendFailure(Component.literal("Hosts: " + String.join(", ", NAMES))); return 0; }
        for (ServerPlayer p : players) openGrimoires(p, h, false); s.sendSuccess(() -> Component.literal("Opened the hall with three grimoires for " + players.size() + " player(s). The chosen one is given; closing it ends the offer."), true); return players.size();
    }

    // ---------------------------------------------------------------- start-up
    public static void init(net.neoforged.bus.api.IEventBus mod, net.neoforged.bus.api.IEventBus game) {
        mod.addListener(HallNet::registerPayloads);
        game.addListener((net.neoforged.neoforge.event.RegisterCommandsEvent e) -> e.getDispatcher().register(player()));
        game.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent e) -> forget(e.getEntity().getUUID()));
        game.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> clear());
        HallSelfTests.register();
    }
}
