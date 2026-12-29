package com.newuniverse.nusmp.exam;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.newuniverse.nusmp.exam.ExamRules.Test;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

/** {@code /multiverse exam}: everybody asks for the exam with it, is ready, leaves, takes a hand; operators start, skip, score, pass and reset it. */
public final class ExamCommands {
    private ExamCommands() {}

    private static final SuggestionProvider<CommandSourceStack> SQUADS = (c, b) -> SharedSuggestionProvider.suggest(ExamRules.CAPTAINS.stream().map(ExamRules.Captain::squad), b);

    private static LiteralArgumentBuilder<CommandSourceStack> op(String name) { return Commands.literal(name).requires(s -> s.hasPermission(2)); }

    private static ServerPlayer who(CommandContext<CommandSourceStack> c) throws CommandSyntaxException { return EntityArgument.getPlayer(c, "player"); }

    private static int squad(CommandContext<CommandSourceStack> c) {
        String id = StringArgumentType.getString(c, "squad");
        for (int i = 0; i < ExamRules.CAPTAINS.size(); i++) if (ExamRules.CAPTAINS.get(i).squad().equals(id)) return i;
        return -1;
    }

    private static int say(CommandContext<CommandSourceStack> c, String line) { c.getSource().sendSuccess(() -> Component.literal(line), true); return 1; }

    private static int fail(CommandContext<CommandSourceStack> c, String line) { c.getSource().sendFailure(Component.literal(line)); return 0; }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        var score = Commands.argument("duel", DoubleArgumentType.doubleArg(0, 100)).executes(c -> {
            double[] v = Arrays.stream(Test.values()).mapToDouble(t -> DoubleArgumentType.getDouble(c, t.id())).toArray();
            int hands = ExamRules.hands(v);
            return say(c, ExamRules.points(v) + " points, " + Integer.bitCount(hands) + " hands: " + String.join(", ", ExamRules.raised(hands).stream().map(ExamRules.Captain::name).toList()) + ". Stars: " + ExamRules.stars(hands) + ".");
        });
        for (String t : List.of("seed", "aim", "power", "flight")) { var inner = score; score = Commands.argument(t, DoubleArgumentType.doubleArg(0, 100)).then(inner); }
        return Commands.literal("exam").executes(c -> ExamDirector.ask(c.getSource().getPlayerOrException()) ? 1 : 0)
                .then(Commands.literal("ready").executes(c -> { ExamDirector.ready(c.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("leave").executes(c -> ExamDirector.leave(c.getSource().getPlayerOrException()) ? 1 : 0))
                .then(Commands.literal("choose").then(Commands.argument("squad", StringArgumentType.word()).suggests(SQUADS).executes(c -> ExamDirector.choose(c.getSource().getPlayerOrException(), squad(c)) ? 1 : 0)))
                .then(op("start").then(Commands.argument("player", EntityArgument.player()).executes(c -> start(c, ExamDirector.ALL))
                        .then(Commands.argument("test", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(ExamDirector.ALL.stream().map(Test::id), b))
                                .executes(c -> { Test t = Test.byId(StringArgumentType.getString(c, "test")); return t == null || !ExamDirector.ALL.contains(t) ? fail(c, "No such test.") : start(c, List.of(t)); }))))
                .then(op("skip").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ExamSession s = ExamDirector.sessionOf(who(c).getUUID());
                    if (s == null) return fail(c, "They are in no exam.");
                    s.skip();
                    return say(c, "Skipped to: " + s.phase.name().toLowerCase(java.util.Locale.ROOT) + (s.test() == null ? "" : " " + s.test().id()) + ".");
                })))
                .then(op("score").then(score))
                .then(op("pass").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("squad", StringArgumentType.word()).suggests(SQUADS).executes(c -> squad(c) < 0 ? fail(c, "No such squad.") : pass(c)))))
                .then(op("squad").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("squad", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Stream.concat(Stream.of("none"), ExamRules.CAPTAINS.stream().map(ExamRules.Captain::squad)), b)).executes(ExamCommands::pass))))
                .then(op("reset").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ExamBook.write(who(c), t -> { for (String k : List.copyOf(t.getAllKeys())) t.remove(k); t.putBoolean("known", true); });
                    return say(c, who(c).getName().getString() + " is an applicant again, without a wait.");
                })))
                .then(op("rival").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("rival", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(ExamRules.RIVALS.stream().map(ExamRules.Rival::id), b)).executes(c -> {
                            String r = StringArgumentType.getString(c, "rival");
                            if (ExamRules.rival(r) == null) return fail(c, "No such rival.");
                            ExamDirector.force(who(c), r);
                            return say(c, "The next duel is against " + ExamRules.rival(r).name() + ".");
                        }))))
                .then(op("par").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = who(c);
                    double least = ExamRules.leastPar(com.newuniverse.nusmp.avatar.TensuraBridge.ep(p));
                    return say(c, String.format(java.util.Locale.ROOT, "A practice hit of %s counts for at least %.1f damage.", p.getName().getString(), least)
                            + (ExamDirector.task(p.getUUID()) instanceof ExamTask.Wall w ? String.format(java.util.Locale.ROOT, " This one: %.1f; best try: %.1f, %d rings.", w.par(), w.best(), w.b) : ""));
                })))
                .then(Commands.literal("emptyroad")
                        .then(Commands.literal("yes").executes(c -> EmptyRoad.answer(c.getSource().getPlayerOrException(), true) ? 1 : 0))
                        .then(Commands.literal("no").executes(c -> EmptyRoad.answer(c.getSource().getPlayerOrException(), false) ? 1 : 0))
                        .then(road("give", EmptyRoad.TAKEN)).then(road("offer", EmptyRoad.DRY)).then(road("clear", "")))
                .then(op("stopall").executes(c -> { ExamDirector.stopAll(); return say(c, "Every exam is ended, everybody is home."); }))
                .then(op("coliseum").then(Commands.literal("rebuild").then(Commands.argument("copy", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1, ExamPlace.COPIES)).executes(c -> {
                    int n = com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "copy") - 1;
                    if (ExamDirector.at(n) != null) return fail(c, "An exam runs in it.");
                    ExamPlace.rebuild(n);
                    return say(c, "Copy " + (n + 1) + " is built again before its next exam.");
                }))));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> road(String word, String road) {
        return op(word).then(Commands.argument("player", EntityArgument.player()).executes(c -> {
            EmptyRoad.set(who(c), road);
            EmptyRoad.ask(who(c));
            return say(c, "The empty road of " + who(c).getName().getString() + ": " + (road.isEmpty() ? "not rolled yet" : road) + ".");
        }));
    }

    private static int start(CommandContext<CommandSourceStack> c, List<Test> tests) throws CommandSyntaxException {
        ServerPlayer p = who(c);
        if (ExamDirector.sessionOf(p.getUUID()) != null) return fail(c, "They are in an exam already.");
        return ExamDirector.open(p, tests, true, false) == null ? fail(c, "All places are taken.") : say(c, "The exam of " + p.getName().getString() + " begins.");
    }

    private static int pass(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        int s = squad(c);
        ExamBook.write(who(c), t -> { t.putBoolean("known", true); t.putBoolean("passed", true); t.putString("squad", s < 0 ? "" : ExamRules.CAPTAINS.get(s).squad()); });
        return say(c, who(c).getName().getString() + ": passed, squad " + (s < 0 ? "none" : ExamDirector.squadName(s)) + ".");
    }
}
