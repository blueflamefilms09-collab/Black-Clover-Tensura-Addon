package com.newuniverse.nusmp.skill.pact;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * {@code /pact} (permission 2, the owner's rules 21 and 23): everything an admin needs to test the deal skills and to reproduce a bug without waiting. {@code log <player>}, {@code undo <deal>}, {@code end <deal>}, {@code list [player]},
 * {@code grant <player> [silver|mephisto]}, {@code fault <deal>} (a fault of the partner: warning, then broken), {@code age <deal> <hours>} (moves the start back, so a time limit runs out now), {@code clear <player>}
 * (forgets that player's debts and settings), {@code power <player>} (the number from deals), and for every player {@code offers on|off} and {@code block <player>}.
 */
public final class PactCommand {
    private PactCommand() {}

    private static int msg(CommandSourceStack s, String text) { s.sendSuccess(() -> Component.literal(text), false); return 1; }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("pact")
                .then(Commands.literal("offers").then(Commands.literal("off").executes(c -> offers(c.getSource(), true))).then(Commands.literal("on").executes(c -> offers(c.getSource(), false))))
                .then(Commands.literal("wager").then(Commands.argument("game", StringArgumentType.word())
                        .suggests((c, b) -> { b.suggest("coin"); b.suggest("dice"); b.suggest("high"); return b.buildFuture(); })
                        .then(Commands.argument("stake", DoubleArgumentType.doubleArg(1000, 1e12)).executes(c -> wager(c.getSource(), StringArgumentType.getString(c, "game"), DoubleArgumentType.getDouble(c, "stake"))))))
                .then(Commands.literal("block").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer me = c.getSource().getPlayerOrException(), other = EntityArgument.getPlayer(c, "player");
                    PactStore st = PactStore.get(me.getServer());
                    st.player(me.getUUID()).blocked.add(other.getUUID()); st.setDirty();
                    return msg(c.getSource(), "Blocked " + other.getGameProfile().getName() + ": his books cannot be pressed on you or signed by you.");
                })))
                .then(Commands.literal("log").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    PactStore st = PactStore.get(c.getSource().getServer());
                    int n = 0;
                    for (PactStore.LogLine l : st.log) {
                        PactDeal d = st.deals.get(l.deal());
                        if (d != null && d.party(p.getUUID())) { msg(c.getSource(), new java.util.Date(l.at()).toString() + " #" + d.number() + " " + l.text()); if (++n >= 30) break; }
                    }
                    return msg(c.getSource(), n + " log line(s) of " + p.getGameProfile().getName());
                })))
                .then(Commands.literal("list").requires(s -> s.hasPermission(2)).executes(c -> list(c.getSource(), null)).then(Commands.argument("player", EntityArgument.player()).executes(c -> list(c.getSource(), EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("end").requires(s -> s.hasPermission(2)).then(Commands.argument("deal", StringArgumentType.word()).executes(c -> admin(c.getSource(), StringArgumentType.getString(c, "deal"), false))))
                .then(Commands.literal("undo").requires(s -> s.hasPermission(2)).then(Commands.argument("deal", StringArgumentType.word()).executes(c -> admin(c.getSource(), StringArgumentType.getString(c, "deal"), true))))
                .then(Commands.literal("fault").requires(s -> s.hasPermission(2)).then(Commands.argument("deal", StringArgumentType.word()).executes(c -> {
                    PactStore st = PactStore.get(c.getSource().getServer());
                    PactDeal d = PactService.find(st, StringArgumentType.getString(c, "deal"));
                    if (d == null || !d.running()) return msg(c.getSource(), "No running deal with that number.");
                    PactService.fault(c.getSource().getServer(), st, d);
                    return msg(c.getSource(), "Fault noted: faults=" + d.faults + ", status=" + d.status);
                })))
                .then(Commands.literal("age").requires(s -> s.hasPermission(2)).then(Commands.argument("deal", StringArgumentType.word()).then(Commands.argument("hours", DoubleArgumentType.doubleArg(0, 100000)).executes(c -> {
                    PactStore st = PactStore.get(c.getSource().getServer());
                    PactDeal d = PactService.find(st, StringArgumentType.getString(c, "deal"));
                    if (d == null || !d.running()) return msg(c.getSource(), "No running deal with that number.");
                    long ms = (long) (DoubleArgumentType.getDouble(c, "hours") * 3600_000L);
                    d.signedAt -= ms; if (d.faultAt > 0) d.faultAt -= ms;
                    st.setDirty();
                    PactService.sweep(c.getSource().getServer());
                    return msg(c.getSource(), "Deal " + d.number() + " aged by " + DoubleArgumentType.getDouble(c, "hours") + " hour(s); the sweep ran: status=" + d.status);
                }))))
                .then(Commands.literal("grant").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player())
                        .executes(c -> grant(c.getSource(), EntityArgument.getPlayer(c, "player"), false))
                        .then(Commands.literal("silver").executes(c -> grant(c.getSource(), EntityArgument.getPlayer(c, "player"), false)))
                        .then(Commands.literal("mephisto").executes(c -> grant(c.getSource(), EntityArgument.getPlayer(c, "player"), true)))))
                .then(Commands.literal("oldstorage").requires(s -> s.hasPermission(2)).executes(c -> {      // the Storage button is the vault wheel now; this opens the old item storage (and the goods in it) so nothing is ever lost
                    ServerPlayer me = c.getSource().getPlayerOrException();
                    PactStorage.open(me);
                    return msg(c.getSource(), "Opened the old item storage.");
                }))
                .then(Commands.literal("clear").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    PactStore st = PactStore.get(c.getSource().getServer());
                    st.players.remove(p.getUUID()); st.setDirty();
                    PactDebts.forget(p.getUUID());
                    return msg(c.getSource(), "Cleared the debts, settings and counters of " + p.getGameProfile().getName());
                })))
                .then(Commands.literal("power").requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    PactStore st = PactStore.get(c.getSource().getServer());
                    return msg(c.getSource(), p.getGameProfile().getName() + ": power from deals " + Math.round(PactService.dealPower(st, p.getUUID())) + " %, kept " + st.player(p.getUUID()).kept + ", broken " + st.player(p.getUUID()).broken
                            + ", debt " + Math.round(PactDebts.owed(st, p.getUUID())) + " points");
                })));
    }

    /** The Wager Table of Mephisto: stake magicule against the house. The server rolls, the chance and pay are written in {@link PactRules}. At most pactWagerDaily bets a day, a stake of at most a tenth of the maximum. */
    private static int wager(CommandSourceStack s, String game, double stake) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = s.getPlayerOrException();
        if (!PactConfig.wager() || !PactService.isUltimate(p)) return msg(s, "Only Mephisto may use the Wager Table, and only while pactWager is on.");
        PactRules.Game g = switch (game) { case "coin" -> PactRules.COIN; case "dice" -> PactRules.DICE; case "high" -> PactRules.HIGH; default -> null; };
        if (g == null) return msg(s, "Games: coin (50 %, pays 1.95), dice (16.7 %, pays 5.8), high = two dice over seven (41.7 %, pays 2.3).");
        var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(p);
        double max = io.github.manasmods.tensura.util.EnergyHelper.getMaxMagicule(p);
        if (ex == null || stake > max * 0.1 || stake > ex.getMagicule()) return msg(s, "Your stake is more than a tenth of your maximum or more than you have.");
        PactStore st = PactStore.get(s.getServer());
        PactStore.Player d = st.player(p.getUUID());
        long day = System.currentTimeMillis() / 86_400_000L;
        if (d.wagerDay != day) { d.wagerDay = day; d.wagerCount = 0; }
        if (d.wagerCount >= PactConfig.wagerDaily()) return msg(s, "That is the daily limit of bets.");
        d.wagerCount++; st.setDirty();
        int roll = p.getRandom().nextInt(g.outcomes());                                          // the server rolls, never the client
        double back = PactRules.pay(g, roll, stake);
        ex.setMagicule(Math.max(0.0, Math.min(max, ex.getMagicule() - stake + back)));
        PactVoice.say(p, back > 0 ? "win" : "lose");
        return msg(s, (back > 0 ? "You win " + Math.round(back - stake) + " magicule." : "You lose " + Math.round(stake) + " magicule.") + " (" + d.wagerCount + "/" + PactConfig.wagerDaily() + " today)");
    }

    private static int offers(CommandSourceStack s, boolean off) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer me = s.getPlayerOrException();
        PactStore st = PactStore.get(me.getServer());
        st.player(me.getUUID()).offersOff = off; st.setDirty();
        return msg(s, off ? "Nobody can press a book on you now." : "Books can be pressed on you again.");
    }

    private static int list(CommandSourceStack s, ServerPlayer who) {
        PactStore st = PactStore.get(s.getServer());
        List<PactDeal> ds = new ArrayList<>();
        for (PactDeal d : st.deals.values()) if (who == null || d.party(who.getUUID())) ds.add(d);
        int n = 0;
        for (PactDeal d : ds) { if (n++ >= 40) break; msg(s, "#" + d.number() + " " + d.status + " " + d.makerName + " -> " + (d.targetName.isEmpty() ? "anybody" : d.targetName) + ": " + d.title); }
        return msg(s, ds.size() + " deal(s)");
    }

    private static int admin(CommandSourceStack s, String number, boolean undo) {
        PactStore st = PactStore.get(s.getServer());
        PactDeal d = PactService.find(st, number);
        if (d == null) return msg(s, "No deal with that number.");
        return msg(s, "#" + d.number() + ": " + PactService.adminEnd(s.getServer(), d, undo));
    }

    private static int grant(CommandSourceStack s, ServerPlayer p, boolean mephisto) {
        var holder = mephisto ? NUSkills.MEPHISTO : NUSkills.SILVER_TONGUE;
        boolean ok = SkillAPI.getSkillsFrom(p).learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(holder.get()), Component.literal("The Silver Tongue is yours."));
        UUID id = p.getUUID();
        return msg(s, (ok ? "Granted " : "Could not grant ") + (mephisto ? "Mephisto" : "Silver Tongue") + " to " + p.getGameProfile().getName() + " (" + id + ")");
    }
}
