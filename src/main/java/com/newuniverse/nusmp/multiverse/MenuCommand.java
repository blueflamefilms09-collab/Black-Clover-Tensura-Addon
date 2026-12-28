package com.newuniverse.nusmp.multiverse;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.arc.nameless.NamelessReward;
import com.newuniverse.nusmp.beastwill.BeastRank;
import com.newuniverse.nusmp.beastwill.BeastWillAcquire;
import com.newuniverse.nusmp.beastwill.BeastWillCatalog;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Consumer;

/**
 * Why (7.51.0, owner): {@code /multiverse menu <name> [player]} opens one of the mod's menus without the fight, item or skill that normally leads to it, so admins can look at it and test it. Permission 2. {@link #SERVER}: menus the
 * server fills with data, through the same door as in play; {@link #CLIENT}: screens the client can open on its own, asked for with one small packet that carries only the name. The menus stay real: what is bought or taken in one counts.
 */
public final class MenuCommand {
    private MenuCommand() {}

    /** Set by the client at start-up (client.ui.MenuDoors); null on a dedicated server. */
    public static volatile Consumer<String> clientOpen;

    /** Opened by client.ui.MenuDoors; MenuCommandTest keeps both lists the same. */
    static final List<String> CLIENT = List.of("hub", "codex", "wiki", "compat", "engravings", "kingdoms", "status", "beasts", "gacha_pool", "summoner", "weapon_book", "order_wheel", "order_book", "system_edit", "system_stats", "gui_size", "gui_move", "cloak_table");
    static final Map<String, Consumer<ServerPlayer>> SERVER = new TreeMap<>(Map.ofEntries(
            Map.entry("veldanava", p -> { NamelessReward.grant(p, 1, 3, true); NamelessReward.offer(p); }),
            Map.entry("hall_miren", p -> { NamelessReward.grant(p, 1, 1, false); NamelessReward.offer(p, 1); }),
            Map.entry("hall_asta", p -> { NamelessReward.grant(p, 1, 2, false); NamelessReward.offer(p, 2); }),
            Map.entry("hall_noelle", p -> { NamelessReward.grant(p, 1, 0, true); NamelessReward.offer(p, 3); }),
            Map.entry("hall_grimoires", p -> com.newuniverse.nusmp.hall.HallServer.openGrimoires(p, com.newuniverse.nusmp.hall.HallServer.next(), true)),
            Map.entry("hall_relics", com.newuniverse.nusmp.hall.HallServer::testRelics),
            Map.entry("hall_paths", p -> com.newuniverse.nusmp.hall.HallServer.paths(p, 25, "wounds", 20, true)),
            Map.entry("hall_modes", p -> com.newuniverse.nusmp.hall.HallServer.modes(p, List.of("here", "open", "step", "step"), true)),
            Map.entry("gacha", p -> com.newuniverse.nusmp.gacha.GachaService.sendView(p, true)),
            Map.entry("soul_forge", p -> com.newuniverse.nusmp.skill.SoulForgeMenu.open(p, p.blockPosition())),
            Map.entry("meditation", com.newuniverse.nusmp.attune.AttuneService::open),
            Map.entry("beast_will", MenuCommand::beastWill),
            Map.entry("pact", p -> com.newuniverse.nusmp.skill.pact.PactNet.open(p, 0, false)),
            Map.entry("quests", com.newuniverse.nusmp.elite.hub.QuestService::sendBoard),
            Map.entry("shop", com.newuniverse.nusmp.elite.hub.ShopService::sendState),
            Map.entry("grimoire", com.newuniverse.nusmp.skill.GrimoireServer::open),
            Map.entry("grimoire_slot", com.newuniverse.nusmp.blackclover.GrimoireSlot::open),
            Map.entry("system", p -> com.newuniverse.nusmp.shishou.system.SystemService.sendView(p, true, 0)),
            Map.entry("weapons", com.newuniverse.nusmp.heroweapon.tracker.WeaponTrackerService::open),
            Map.entry("avatars", p -> com.newuniverse.nusmp.skill.avatarpath.AvatarActions.send(p, true, false)),
            Map.entry("avatar_creator", p -> com.newuniverse.nusmp.skill.avatarpath.AvatarActions.send(p, true, true)),
            Map.entry("avatar_builder", com.newuniverse.nusmp.avatar.menu.AvatarBuilderMenu::open)));

    private static void beastWill(ServerPlayer p) {
        List<String> ids = BeastWillCatalog.ids(); if (ids.isEmpty()) return;
        String id = ids.get(p.getRandom().nextInt(ids.size())); BeastWillAcquire.open(p, id, "Test", BeastRank.S, 0, "menu_test");
    }

    public record Open(String name) implements CustomPacketPayload {
        public static final Type<Open> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "open_menu"));
        public static final StreamCodec<FriendlyByteBuf, Open> STREAM_CODEC = StreamCodec.of((buf, o) -> buf.writeUtf(o.name(), 32), buf -> new Open(buf.readUtf(32)));
        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    public static void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").optional().playToClient(Open.TYPE, Open.STREAM_CODEC, (o, ctx) -> ctx.enqueueWork(() -> { Consumer<String> c = clientOpen; if (c != null) c.accept(o.name()); }));
    }

    static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("menu").requires(s -> s.hasPermission(2)).executes(c -> list(c.getSource()))
                .then(Commands.argument("name", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(names(), b))
                        .executes(c -> open(c.getSource(), c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "name")))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> open(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "name")))));
    }

    static List<String> names() { return java.util.stream.Stream.concat(SERVER.keySet().stream(), CLIENT.stream()).sorted().toList(); }

    private static int list(CommandSourceStack s) {
        MutableComponent m = Component.literal("Menus (click one): ").withStyle(ChatFormatting.GOLD);
        for (String n : names()) m.append(Component.literal("[" + n + "] ").withStyle(st -> st.withColor(ChatFormatting.AQUA).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/multiverse menu " + n))));
        s.sendSuccess(() -> m, false); return names().size();
    }

    private static int open(CommandSourceStack s, ServerPlayer p, String name) {
        Consumer<ServerPlayer> door = SERVER.get(name);
        if (door == null && !CLIENT.contains(name)) { s.sendFailure(Component.literal("There is no menu called " + name + ". /multiverse menu lists them.")); return 0; }
        if (door != null) door.accept(p); else if (p.connection != null) PacketDistributor.sendToPlayer(p, new Open(name));
        s.sendSuccess(() -> Component.literal("Opened " + name + " for " + p.getName().getString() + ". It is the real menu: what is taken or bought in it counts."), false); return 1;
    }
}
