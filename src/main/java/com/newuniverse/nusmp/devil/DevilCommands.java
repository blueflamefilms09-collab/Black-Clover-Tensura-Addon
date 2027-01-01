package com.newuniverse.nusmp.devil;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.Locale;

/**
 * Why: the commands of the Devil Contract system (3.48.0), a root command of their own so no shared command class changes. For everybody: {@code /devil status} (your own contract, in words). For operators
 * (permission 2): {@code status <player>}, {@code grant <player> <tier> [attribute]} (a contract with no price), {@code level <player> <0-100>}, {@code sacrifice <player> add|remove <name>},
 * {@code cooldown <player> reset} and {@code clear <player>} (forget the contract). Sacrifices can only be removed here, never by milk, a totem, a heal or a Tensura reset. Nothing here touches anything outside the system.
 */
public final class DevilCommands {
    private DevilCommands() {}

    public static void register(IEventBus bus) { bus.addListener(DevilCommands::onRegister); }

    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> TIERS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(DevilTier.values()).filter(t -> t != DevilTier.NONE).map(DevilTier::key), b);
    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> ATTRS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(DevilAttribute.values()).filter(a -> a != DevilAttribute.NONE).map(DevilAttribute::key), b);
    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SACS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(Sacrifice.values()).map(s -> s.name().toLowerCase(Locale.ROOT)), b);

    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> KINDS = (c, b) ->
            SharedSuggestionProvider.suggest(java.util.stream.Stream.of("submit", "even", "dominate"), b);
    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> WORLDS = (c, b) ->
            SharedSuggestionProvider.suggest(Arrays.stream(DevilWorld.values()).map(DevilWorld::key), b);
    private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> DEVILS = (c, b) -> {
        for (int i = 0; i < WorldDevil.count(); i++) b.suggest(WorldDevil.at(i).id());
        return b.buildFuture();
    };

    private static void onRegister(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("devil")
                .then(com.newuniverse.nusmp.book.AstaUnion.node())                                                                       // Black Asta: /devil union ...
                .then(Commands.literal("status").executes(c -> status(c, c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player()).requires(s -> s.hasPermission(2)).executes(c -> status(c, EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("switch").executes(c -> DevilSwitch.to(c.getSource().getPlayerOrException(), null) ? 1 : 0)                          // 5.65.0: change the active devil among the contracts you hold
                        .then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS).executes(c -> DevilSwitch.to(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "devil")) ? 1 : 0)))
                .then(Commands.literal("worlds").executes(c -> worlds(c)))
                .then(Commands.literal("pack").executes(c -> pack(c, null))                                                              // 5.56.0: the 65-devil pack, read-only
                        .then(Commands.argument("devil", StringArgumentType.word()).executes(c -> pack(c, StringArgumentType.getString(c, "devil")))))
                .then(Commands.literal("world").then(Commands.argument("world", StringArgumentType.word()).suggests(WORLDS).executes(c -> world(c, StringArgumentType.getString(c, "world")))))
                .then(Commands.literal("call").then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS).executes(c -> call(c, StringArgumentType.getString(c, "devil")))))
                .then(Commands.literal("odds").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS)
                        .executes(c -> odds(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "devil"))))))
                .then(Commands.literal("duel").then(Commands.argument("holder", EntityArgument.player())
                        .executes(c -> com.newuniverse.nusmp.devil.dual.DevilOwnership.duel(c.getSource().getPlayerOrException(), EntityArgument.getPlayer(c, "holder")) ? 1 : 0)))
                .then(Commands.literal("holders").executes(c -> holders(c)))
                .then(Commands.literal("release").requires(s -> s.hasPermission(2)).then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS)
                        .executes(c -> handOver(c, StringArgumentType.getString(c, "devil"), null))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> handOver(c, StringArgumentType.getString(c, "devil"), EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("sign").executes(c -> DevilRituals.sign(c.getSource().getPlayerOrException()) ? 1 : 0)
                        .then(Commands.argument("kind", StringArgumentType.word()).suggests(KINDS)                                         // phase 2: submit, even or dominate
                                .executes(c -> DevilRituals.sign(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "kind")) ? 1 : 0)))
                .then(Commands.literal("scroll").executes(c -> scroll(c)))                                                              // 5.7.0: the scroll of the devil again
                .then(Commands.literal("requirements").executes(c -> requirements(c)))                                                  // 5.7.0: what each step of mastery needs
                .then(Commands.literal("terms").executes(c -> { com.newuniverse.nusmp.devil.phase2.Phase2.explain(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("pact")
                        .then(Commands.literal("list").executes(c -> { com.newuniverse.nusmp.devil.phase2.Phase2.list(c.getSource().getPlayerOrException()); return 1; }))
                        .then(Commands.literal("use").then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS)
                                .executes(c -> com.newuniverse.nusmp.devil.phase2.Phase2.use(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "devil")) ? 1 : 0)))
                        .then(Commands.literal("unban").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS)
                                .executes(c -> unban(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "devil")))))))
                .then(Commands.literal("refuse").executes(c -> DevilRituals.refuse(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("offer").executes(c -> DevilOfferHold.open(c.getSource().getPlayerOrException()) ? 1 : 0)                      // 6.36.0: the contract offer a devil left (an hour, reminded every 20 minutes)
                        .then(Commands.literal("decline").executes(c -> DevilOfferHold.decline(c.getSource().getPlayerOrException()) ? 1 : 0))
                        .then(Commands.literal("give").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("devil", StringArgumentType.word()).suggests(DEVILS)   // admin (rule 23): leave an offer for a player now
                                .executes(c -> DevilOfferHold.adminGive(EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "devil"), c.getSource())))))
                        .then(Commands.literal("clear").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player())
                                .executes(c -> { DevilOfferHold.clear(EntityArgument.getPlayer(c, "player")); return 1; })))
                        .then(Commands.literal("age").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("minutes", com.mojang.brigadier.arguments.IntegerArgumentType.integer(0, 1440))
                                .executes(c -> DevilOfferHold.adminAge(EntityArgument.getPlayer(c, "player"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "minutes"), c.getSource()))))))
                .then(Commands.literal("grant").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("tier", StringArgumentType.word()).suggests(TIERS)
                                .executes(c -> grant(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "tier"), null))
                                .then(Commands.argument("attribute", StringArgumentType.word()).suggests(ATTRS)
                                        .executes(c -> grant(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "tier"), StringArgumentType.getString(c, "attribute")))))))
                .then(Commands.literal("level").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("percent", DoubleArgumentType.doubleArg(0, 100))
                                .executes(c -> level(c, EntityArgument.getPlayer(c, "player"), (float) DoubleArgumentType.getDouble(c, "percent"))))))
                .then(Commands.literal("sacrifice").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("add").then(Commands.argument("name", StringArgumentType.word()).suggests(SACS)
                                        .executes(c -> sacrifice(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "name"), true))))
                                .then(Commands.literal("remove").then(Commands.argument("name", StringArgumentType.word()).suggests(SACS)
                                        .executes(c -> sacrifice(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "name"), false))))))
                .then(Commands.literal("cooldown").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.literal("reset").executes(c -> cooldownReset(c, EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("clear").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> clear(c, EntityArgument.getPlayer(c, "player"))))));
    }

    private static int say(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int fail(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendFailure(Component.literal(text));
        return 0;
    }

    private static int status(CommandContext<CommandSourceStack> c, ServerPlayer p) throws CommandSyntaxException {
        DevilContract d = DevilStore.peek(p);
        if (d == null || !d.hasContract()) return say(c, p.getName().getString() + " has no devil contract.");
        long now = DevilContracts.time(p);
        StringBuilder sb = new StringBuilder(p.getName().getString()).append(": ").append(d.devil.isEmpty() || WorldDevil.byId(d.devil) == null ? "" : WorldDevil.byId(d.devil).name() + " (" + WorldDevil.byId(d.devil).world().label + "), ").append(d.tier.key()).append(" devil, ").append(d.attribute.key())
                .append(", assimilation ").append(Math.round(d.assimilation)).append("%").append(d.assimilating ? " (rising)" : "");
        if (d.inUnion()) sb.append(", Devil Union ").append(DevilRules.secondsLeft(d.unionUntil, now)).append(" s left");
        else if (DevilRules.cooling(d.unionReadyAt, now)) sb.append(", union locked for ").append(DevilRules.secondsLeft(d.unionReadyAt, now)).append(" s");
        else sb.append(", union ready");
        WorldDevil wd = WorldDevil.byId(d.devil);
        sb.append(", rank ").append(com.newuniverse.nusmp.devil.dual.DevilRanks.of(wd == null ? "" : wd.id(), d.tier).label()).append(", time origin ").append(com.newuniverse.nusmp.devil.dual.DevilMagic.timeOrigin(p, d).label());
        if (d.corruption > 0f) sb.append(", corruption ").append(com.newuniverse.nusmp.devil.dual.CorruptionRules.percent(d.corruption)).append("%");
        if (!d.sacrifices.isEmpty()) sb.append(", sacrifices ").append(d.sacrifices.toString().toLowerCase(Locale.ROOT));
        if (!DevilConfig.enabled()) sb.append(" [system is off on this server]");
        return say(c, sb.toString());
    }

    private static int grant(CommandContext<CommandSourceStack> c, ServerPlayer p, String tier, String attribute) {
        DevilTier t = DevilTier.byName(tier.toUpperCase(Locale.ROOT));
        if (t == DevilTier.NONE) return fail(c, "Unknown tier '" + tier + "' (low, mid, high, supreme).");
        DevilAttribute a = attribute == null ? DevilAttribute.WORD : DevilAttribute.byName(attribute.toUpperCase(Locale.ROOT));
        if (attribute != null && a == DevilAttribute.NONE) return fail(c, "Unknown attribute '" + attribute + "'.");
        DevilContract d = DevilStore.of(p);
        d.tier = t;
        d.attribute = a;
        d.resetLive();
        DevilContracts.applyStats(p, d);
        DevilContracts.applySacrifices(p, d);
        DevilContracts.syncNow(p, d);
        return say(c, p.getName().getString() + " now holds a " + t.key() + " contract (" + a.key() + ").");
    }

    private static int level(CommandContext<CommandSourceStack> c, ServerPlayer p, float percent) {
        DevilContract d = DevilStore.peek(p);
        if (d == null || !d.hasContract()) return fail(c, p.getName().getString() + " has no devil contract.");
        d.assimilation = DevilRules.clampF(percent, 0f, 100f);
        d.assimilating = false;
        if (d.assimilation < 100f && d.inUnion()) d.unionUntil = 0;
        DevilContracts.applyStats(p, d);
        DevilContracts.syncNow(p, d);
        return say(c, p.getName().getString() + " is at " + Math.round(d.assimilation) + "%.");
    }

    private static int sacrifice(CommandContext<CommandSourceStack> c, ServerPlayer p, String name, boolean add) {
        Sacrifice s = Sacrifice.byName(name.toUpperCase(Locale.ROOT));
        if (s == null) return fail(c, "Unknown sacrifice '" + name + "'.");
        DevilContract d = DevilStore.of(p);
        if (add) d.sacrifices.add(s); else d.sacrifices.remove(s);
        DevilContracts.applySacrifices(p, d);
        DevilContracts.syncNow(p, d);
        return say(c, p.getName().getString() + (add ? " now carries " : " no longer carries ") + s.name().toLowerCase(Locale.ROOT) + ".");
    }

    // ================================================================ 3.76.0: the devils of other worlds
    private static int worlds(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        if (!DevilRituals.on()) return fail(c, DevilRitualRules.Denial.DISABLED.text);
        p.sendSystemMessage(Component.literal("Devils answer from eight worlds. Each is called in its own way:").withStyle(net.minecraft.ChatFormatting.DARK_RED, net.minecraft.ChatFormatting.BOLD));
        for (DevilWorld w : DevilWorld.values()) {
            p.sendSystemMessage(Component.literal(" [" + w.label + "] ").withStyle(s -> s.withColor(w.color | 0x404040)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/devil world " + w.key()))
                            .withHoverEvent(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal(w.need + "\nPrice: " + w.price))))
                    .append(Component.literal(w.ritual + ", " + WorldDevil.countOf(w) + (WorldDevil.countOf(w) == 1 ? " devil" : " devils")).withStyle(net.minecraft.ChatFormatting.GRAY)));
        }
        return 1;
    }

    private static int world(CommandContext<CommandSourceStack> c, String name) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        DevilWorld w = DevilWorld.byName(name);
        if (w == null) return fail(c, "No such world. Try /devil worlds.");
        p.sendSystemMessage(Component.literal(w.label + ": " + w.ritual).withColor(w.color | 0x404040));
        p.sendSystemMessage(Component.literal("  It asks: " + w.need).withStyle(net.minecraft.ChatFormatting.GRAY));
        p.sendSystemMessage(Component.literal("  Price: " + w.price).withStyle(net.minecraft.ChatFormatting.GRAY));
        for (int i = 0; i < WorldDevil.count(); i++) {
            WorldDevil d = WorldDevil.at(i);
            if (d.world() != w) continue;
            DevilRules.Effect fx = DevilRules.effect(d.attribute());
            p.sendSystemMessage(Component.literal("  [Call " + d.name() + "] ").withStyle(s -> s.withColor(d.color() | 0x404040)
                            .withClickEvent(new net.minecraft.network.chat.ClickEvent(net.minecraft.network.chat.ClickEvent.Action.RUN_COMMAND, "/devil call " + d.id()))
                            .withHoverEvent(new net.minecraft.network.chat.HoverEvent(net.minecraft.network.chat.HoverEvent.Action.SHOW_TEXT, Component.literal(fx.blurb()))))
                    .append(Component.literal(d.title() + ": " + d.tier().key() + ", " + d.attribute().key().replace('_', ' ')).withStyle(net.minecraft.ChatFormatting.GRAY)));
        }
        return 1;
    }

    private static int scroll(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        String no = DevilScroll.again(c.getSource().getPlayerOrException());
        return no == null ? 1 : fail(c, no);
    }

    private static int requirements(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        for (String line : DevilScroll.requirements(p)) p.sendSystemMessage(Component.literal(line).withStyle(net.minecraft.ChatFormatting.GRAY));
        return 1;
    }

    private static int call(CommandContext<CommandSourceStack> c, String id) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        WorldDevil d = WorldDevil.byId(id);
        if (d == null) return fail(c, "No devil answers to that name. Try /devil worlds.");
        return DevilRituals.begin(p, d) == DevilRitualRules.Denial.NONE ? 1 : 0;
    }

    private static int odds(CommandContext<CommandSourceStack> c, ServerPlayer p, String id) {
        WorldDevil d = WorldDevil.byId(id);
        return d == null ? fail(c, "No devil answers to that name. Try /devil worlds.") : say(c, DevilRituals.odds(p, d));
    }

    /** Who holds which devil (one line each; the table is at most 256 rows). */
    private static int holders(CommandContext<CommandSourceStack> c) {
        net.minecraft.server.MinecraftServer server = c.getSource().getServer();
        com.newuniverse.nusmp.devil.dual.DevilHolders h = com.newuniverse.nusmp.devil.dual.DevilHolders.get(server);
        int n = 0;
        for (int i = 0; i < WorldDevil.count(); i++) {
            WorldDevil d = WorldDevil.at(i);
            com.newuniverse.nusmp.devil.dual.HolderRules.Slot slot = h.slot(d.id());
            String who = slot == null ? "free" : slot.holder() != null ? name(server, slot.holder()) : "reserved for " + name(server, slot.reservedFor());
            if (slot != null) n++;
            c.getSource().sendSuccess(() -> Component.literal("  " + d.name() + " [" + com.newuniverse.nusmp.devil.dual.DevilRanks.of(d).label() + "]: " + who), false);
        }
        return n;
    }

    private static String name(net.minecraft.server.MinecraftServer server, java.util.UUID id) {
        ServerPlayer online = server.getPlayerList().getPlayer(id);
        if (online != null) return online.getName().getString();
        return server.getProfileCache() == null ? id.toString() : server.getProfileCache().get(id).map(com.mojang.authlib.GameProfile::getName).orElse(id.toString());
    }

    /** An operator frees a devil, or reserves it for a player. */
    private static int handOver(CommandContext<CommandSourceStack> c, String id, ServerPlayer to) {
        WorldDevil d = WorldDevil.byId(id);
        if (d == null || !com.newuniverse.nusmp.devil.dual.DevilOwnership.adminSet(c.getSource().getServer(), d.id(), to)) return fail(c, "No devil answers to that name.");
        return say(c, to == null ? d.name() + " is free." : d.name() + " is reserved for " + to.getName().getString() + ".");
    }

    /** An operator lifts a player's "severed for good" ban on a devil. */
    private static int unban(CommandContext<CommandSourceStack> c, ServerPlayer p, String id) {
        WorldDevil d = WorldDevil.byId(id);
        if (d == null) return fail(c, "No devil answers to that name.");
        if (!com.newuniverse.nusmp.devil.phase2.Phase2.unban(c.getSource().getServer(), p.getUUID(), d.id())) return fail(c, p.getName().getString() + " is not severed from " + d.name() + ".");
        return say(c, p.getName().getString() + " may sign with " + d.name() + " again.");
    }

    private static int cooldownReset(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        DevilContract d = DevilStore.peek(p);
        if (d != null) d.lastRitual = -1;                                                    // the minute between two rituals too
        if (d == null || !d.hasContract()) return say(c, p.getName().getString() + " may call a devil again at once (there is no contract, so no union to reset).");
        d.unionReadyAt = 0;
        DevilContracts.syncNow(p, d);
        return say(c, "The union of " + p.getName().getString() + " is ready again.");
    }

    private static int clear(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        DevilContract d = DevilStore.peek(p);
        if (d == null) return say(c, p.getName().getString() + " had no devil contract.");
        com.newuniverse.nusmp.devil.dual.DevilOwnership.release(p, d.devil);
        com.newuniverse.nusmp.devil.phase2.Phase2.clearAll(p);                                  // phase 2: every contract of the ledger ends (bans stay: only /devil pact unban lifts them)
        d.registered = false;
        d.corruption = 0f;
        d.tier = DevilTier.NONE;
        d.attribute = DevilAttribute.NONE;
        d.devil = "";
        DevilNpcs.discard(p.getServer(), d);
        d.offer = "";
        d.ritual = null;
        d.sacrifices.clear();
        d.resetLive();
        d.unionReadyAt = 0;
        DevilContracts.applyStats(p, d);
        DevilContracts.applySacrifices(p, d);
        DevilContracts.syncNow(p, d);
        return say(c, "The devil contract of " + p.getName().getString() + " was cleared.");
    }

    /** 5.56.0: lists the devil pack by rank, or one devil's arts. Read-only; at most about 80 short lines per call. */
    private static int pack(CommandContext<CommandSourceStack> c, String id) {
        var pack = com.newuniverse.nusmp.devil.pack.DevilPack.get();
        if (id == null) {
            for (String rank : new String[]{"supreme", "high", "mid", "low"}) {
                var names = pack.all().stream().filter(e -> e.rank().equals(rank)).map(e -> e.id()).toList();
                c.getSource().sendSuccess(() -> Component.literal(rank + " (" + names.size() + "): " + String.join(", ", names)), false);
            }
            return pack.size();
        }
        var e = pack.get(id);
        if (e == null) { c.getSource().sendFailure(Component.literal("No such devil in the pack: " + id)); return 0; }
        c.getSource().sendSuccess(() -> Component.literal(e.name() + " (" + e.series() + ", " + e.rank() + ", " + e.capacityPoints() + " pt) - " + e.magicName()
                + (e.buffStat().isEmpty() ? "" : " | own magic +" + Math.round(e.buffPercent() * 100) + "% " + e.buffStat())), false);
        for (var a : e.arts()) c.getSource().sendSuccess(() -> Component.literal(" - " + a.name() + " [" + a.type() + ", " + a.cooldownSeconds() + "s]"), false);
        if (e.ultimate() != null) c.getSource().sendSuccess(() -> Component.literal(" * " + e.ultimate().name() + " [ultimate]"), false);
        return e.arts().size();
    }
}
