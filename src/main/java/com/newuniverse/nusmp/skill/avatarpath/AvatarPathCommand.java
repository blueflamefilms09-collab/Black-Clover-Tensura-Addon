package com.newuniverse.nusmp.skill.avatarpath;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/**
 * {@code /avatarpath list} and {@code /avatarpath name <number> <name>} for every player (their own avatars only);
 * admins (level 2): {@code /avatarpath admin grant|list|age|clear <player>}.
 */
final class AvatarPathCommand {
    private AvatarPathCommand() {}

    static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("avatarpath")
                .then(Commands.literal("list").executes(c -> list(c, c.getSource().getPlayerOrException())))
                .then(Commands.literal("name").then(Commands.argument("number", IntegerArgumentType.integer(1))
                        .then(Commands.argument("name", StringArgumentType.greedyString()).executes(AvatarPathCommand::name))))
                .then(Commands.literal("return").executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    AvatarFocus.end(p.server, p.getUUID(), null);
                    AvatarPossession.end(p, false);
                    return 1;
                }))
                .then(Commands.literal("focus").then(Commands.argument("number", IntegerArgumentType.integer(1)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    AvatarRoster.Individual i = pick(c, p);
                    if (i == null || !AvatarPathService.has(p) || !AvatarPathConfig.enabled()) return tell(c, "No such avatar, or the skill is not yours.");
                    AvatarFocus.start(p, i);
                    return 1;
                })))
                .then(Commands.literal("order").then(Commands.argument("number", IntegerArgumentType.integer(1)).then(Commands.argument("order", StringArgumentType.word())
                        .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(AvatarRecords.Order.values()).map(v -> v.name().toLowerCase(java.util.Locale.ROOT)), sb))
                        .executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            AvatarRoster.Individual i = pick(c, p);
                            if (i == null) return tell(c, "No such avatar.");
                            AvatarPathService.order(p.server, p.getUUID(), i, AvatarRecords.Order.of(StringArgumentType.getString(c, "order")));
                            return tell(c, i.name + ": " + i.order.name().toLowerCase(java.util.Locale.ROOT));
                        }))))
                .then(Commands.literal("web").executes(c -> { AvatarActions.run(c.getSource().getPlayerOrException(), "open", 0, ""); return 1; }))
                .then(Commands.literal("do").then(Commands.argument("action", StringArgumentType.word())
                        .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"buy", "cloud", "make", "possess", "skill", "deploy", "dismiss", "focus", "order", "persona", "evolve", "trait", "quest", "workshop", "vessel", "send", "take", "project"}, sb))
                        .executes(c -> act(c, 0, ""))
                        .then(Commands.argument("number", IntegerArgumentType.integer(0)).executes(c -> act(c, IntegerArgumentType.getInteger(c, "number"), ""))
                                .then(Commands.argument("word", StringArgumentType.word()).executes(c -> act(c, IntegerArgumentType.getInteger(c, "number"), StringArgumentType.getString(c, "word")))))))
                .then(Commands.literal("admin").requires(s -> s.hasPermission(2))
                        .then(Commands.literal("grant").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            boolean ok = SkillAPI.getSkillsFrom(p).learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(NUSkills.CREATOR_OF_AVATARS.get()), Component.literal("Creator of Avatars granted."));
                            return tell(c, ok ? "Granted." : "Not granted (already has it?).");
                        })))
                        .then(Commands.literal("list").then(Commands.argument("player", EntityArgument.player()).executes(c -> list(c, EntityArgument.getPlayer(c, "player")))))
                        .then(Commands.literal("age").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("seconds", IntegerArgumentType.integer(1))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    int s = IntegerArgumentType.getInteger(c, "seconds");
                                    AvatarPathService.owner(p).avatars.values().forEach(i -> { if (i.lost()) i.lostUntil = Math.max(1, i.lostUntil - s * 1000L); });
                                    AvatarRoster.get(p.server).setDirty();
                                    return tell(c, "Loss timers moved on by " + s + " s.");
                                }))))
                        .then(Commands.literal("karma").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("points", IntegerArgumentType.integer(0))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    AvatarPathService.owner(p).karma += IntegerArgumentType.getInteger(c, "points");
                                    AvatarRoster.get(p.server).setDirty();
                                    return tell(c, "Karma now " + AvatarPathService.owner(p).karma);
                                }))))
                        .then(Commands.literal("unlock").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("steps", IntegerArgumentType.integer(0, 9))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    var o = AvatarPathService.owner(p);
                                    o.bought.clear();
                                    o.bought.addAll(List.of(AvatarRules.Unlock.values()).subList(0, IntegerArgumentType.getInteger(c, "steps")));
                                    AvatarRoster.get(p.server).setDirty();
                                    return tell(c, "Ladder: " + o.bought);
                                }))))
                        .then(Commands.literal("evolve").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1))
                                .executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    var i = pick(c, p);
                                    if (i == null) return tell(c, "No such avatar.");
                                    AvatarGrowth.evolve(p, i, true);
                                    return 1;
                                }))))
                        .then(Commands.literal("style").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1))
                                .then(Commands.argument("part", StringArgumentType.word()).suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(STYLE_PARTS, sb))
                                        .then(Commands.argument("choice", IntegerArgumentType.integer(0)).executes(c -> {
                                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                            var i = pick(c, p);
                                            String part = StringArgumentType.getString(c, "part");
                                            if (i == null || !STYLE_PARTS.contains(part)) return tell(c, "No such avatar or part.");
                                            AvatarActions.restyle(p, i, part, IntegerArgumentType.getInteger(c, "choice"));
                                            return tell(c, i.name + ": hair " + AvatarLooks.HAIR_NAMES[i.hair] + ", eyes " + AvatarLooks.EYE_NAMES[i.eyes] + ", hairstyle " + AvatarLooks.CUTS[i.style.cut()] + ", outfit "
                                                    + AvatarLooks.OUTFITS[i.style.outfit()] + ", main " + AvatarLooks.CLOTH_NAMES[i.style.main()] + ", trim " + AvatarLooks.CLOTH_NAMES[i.style.trim()] + ", headgear " + AvatarLooks.HAT_NAMES[i.style.hat()]);
                                        }))))))
                        .then(Commands.literal("quest").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1))
                                .then(Commands.literal("complete").executes(c -> {
                                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                    var i = pick(c, p);
                                    var q = i == null ? null : AvatarQuests.of(i.quest);
                                    if (q == null) return tell(c, "No such avatar, or it has no quest.");
                                    AvatarQuests.complete(p, i, AvatarPathService.body(p.server, p.getUUID(), i), q);
                                    return tell(c, "Completed " + q.id());
                                }))
                                .then(Commands.argument("quest", StringArgumentType.word())
                                        .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(AvatarQuests.ALL.stream().map(AvatarQuests.Quest::id), sb)).executes(c -> {
                                    var i = pick(c, EntityArgument.getPlayer(c, "player"));
                                    var q = AvatarQuests.of(StringArgumentType.getString(c, "quest"));
                                    if (i == null || q == null) return tell(c, "No such avatar or quest.");
                                    i.quest = q.id();
                                    AvatarRoster.get(c.getSource().getServer()).setDirty();
                                    return tell(c, i.name + ": " + q.line());
                                })))))
                        .then(Commands.literal("unique").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1)).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            var i = pick(c, p);
                            var body = i == null ? null : AvatarPathService.body(p.server, p.getUUID(), i);
                            return tell(c, body != null && AvatarGrowth.rollUnique(p, body, i, 1) ? "It has a new Unique Skill." : "It must be out, below the limit, and the TRULY_UNIQUE rule off.");
                        }))))
                        .then(Commands.literal("god").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            var o = AvatarPathService.owner(p);
                            o.bought.addAll(List.of(AvatarRules.Unlock.values()));
                            boolean done = AvatarGod.evolve(p);
                            return tell(c, done ? "God of Avatars granted, ladder complete." : "Already a God (or it could not be learned).");
                        })))
                        .then(Commands.literal("ready").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            AvatarPathService.owner(p).projectReadyAt = 0;
                            AvatarRoster.get(p.server).setDirty();
                            return tell(c, "Projection is ready.");
                        })))
                        .then(Commands.literal("clear").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            return tell(c, "Removed " + AvatarPathService.clear(p.server, p.getUUID()) + " avatars.");
                        }))));
    }

    private static final List<String> STYLE_PARTS = List.of("cut", "outfit", "main", "trim", "hat", "hair", "eyes", "height", "build");

    private static int act(CommandContext<CommandSourceStack> c, int number, String word) throws CommandSyntaxException {
        AvatarActions.run(c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "action"), number, word);
        return 1;
    }

    private static AvatarRoster.Individual pick(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        List<AvatarRoster.Individual> l = AvatarRoster.list(AvatarPathService.owner(p));
        int n = IntegerArgumentType.getInteger(c, "number");
        return n > l.size() || l.get(n - 1).lost() ? null : l.get(n - 1);
    }

    private static int tell(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int list(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        List<AvatarRoster.Individual> l = AvatarRoster.list(AvatarPathService.owner(p));
        if (l.isEmpty()) return tell(c, "No avatars.");
        long now = System.currentTimeMillis();
        for (int n = 0; n < l.size(); n++) tell(c, (n + 1) + ". " + l.get(n).name + " (#" + l.get(n).birth + "): " + AvatarPathService.state(l.get(n), now));
        return l.size();
    }

    private static int name(CommandContext<CommandSourceStack> c) throws CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        List<AvatarRoster.Individual> l = AvatarRoster.list(AvatarPathService.owner(p));
        int n = IntegerArgumentType.getInteger(c, "number");
        if (n > l.size() || !AvatarPathService.rename(p, l.get(n - 1), StringArgumentType.getString(c, "name"))) return tell(c, "No such avatar, or an empty name.");
        return tell(c, "Named " + l.get(n - 1).name + ".");
    }
}
