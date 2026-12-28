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
                        .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(new String[]{"buy", "cloud", "make", "possess", "skill", "deploy", "dismiss", "focus", "order", "base", "persona", "evolve", "arm", "trait", "quest", "workshop", "vessel", "send", "take", "project"}, sb))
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
                        // the life of an avatar, without the waits
                        .then(Commands.literal("effect").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("effect", StringArgumentType.word())
                                .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(AvatarShow.NAMES, sb)).executes(c -> {
                                    int kind = AvatarShow.NAMES.indexOf(StringArgumentType.getString(c, "effect"));
                                    if (kind < 0) return tell(c, "Effects: " + String.join(", ", AvatarShow.NAMES));
                                    return tell(c, AvatarShow.test(EntityArgument.getPlayer(c, "player"), kind) ? "Playing. Nothing else changes." : "It needs an avatar that is out within 32 blocks.");
                                }))))
                        .then(one("mind", (c, p, i) -> AvatarLife.describe(i)))
                        .then(one("stock", (c, p, i) -> {
                            var body = AvatarPathService.body(p.server, p.getUUID(), i);
                            if (body == null) return "It must be out.";
                            AvatarLife.stock(body);
                            AvatarPathService.snapshot(body, i);
                            return i.name + " carries wood, stone, iron and food for a house.";
                        }))
                        .then(one("hurry", (c, p, i) -> {
                            var body = AvatarPathService.body(p.server, p.getUUID(), i);
                            if (body == null) return "It must be out.";
                            int came = AvatarLife.hurry(body, i, p);
                            AvatarPathService.snapshot(body, i);
                            return i.name + " worked fast: " + came + " parts of its home (" + AvatarLife.describe(i) + ")";
                        }))
                        .then(set("base", 0, AvatarHouse.STYLES, (c, p, i, v) -> { AvatarActions.base(p, i, v - 1); return i.name + ": " + AvatarLife.describe(i); }))
                        .then(one("free", (c, p, i) -> { AvatarPathService.order(p.server, p.getUUID(), i, AvatarRecords.Order.FREE); return i.name + " lives its own life now."; }))
                        .then(one("hunt", (c, p, i) -> { AvatarGrudge.start(p.server, p, i); return i.mind.hunting ? i.name + " hunts " + p.getGameProfile().getName() + "." : "It cannot hunt now (the setting avatarGrudge, its body, or the player)."; }))
                        .then(one("peace", (c, p, i) -> { AvatarGrudge.end(p.server, p, i, null); i.mind.neglect = 0; return i.name + " is at peace."; }))
                        .then(one("summon", (c, p, i) -> {
                            var body = AvatarPathService.body(p.server, p.getUUID(), i);
                            return body != null && AvatarArts.call(body, body.getTarget()) ? i.name + " calls for help." : "It must be out and know a summon (Necromancer, Druid, Sorcerer, Shaman ... from the first evolution).";
                        }))
                        .then(set("bond", -100, 100, (c, p, i, v) -> { i.mind.bond = v; return i.name + ": bond " + v; }))
                        .then(set("neglect", 0, 100000, (c, p, i, v) -> { i.mind.neglect = v * 60; return i.name + " has been alone for " + v + " minutes."; }))
                        .then(set("needs", 0, 100, (c, p, i, v) -> { java.util.Arrays.fill(i.mind.needs, v); return i.name + ": all needs " + v; }))
                        .then(Commands.literal("grudge").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1)).then(Commands.argument("grudge", StringArgumentType.word())
                                .suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(AvatarMind.Grudge.values()).map(v -> v.name().toLowerCase(java.util.Locale.ROOT)), sb)).executes(c -> {
                                    var i = pick(c, EntityArgument.getPlayer(c, "player"));
                                    var g = java.util.Arrays.stream(AvatarMind.Grudge.values()).filter(v -> v.name().equalsIgnoreCase(StringArgumentType.getString(c, "grudge"))).findFirst().orElse(null);
                                    if (i == null || g == null) return tell(c, "No such avatar or grudge.");
                                    i.mind.grudge = g;
                                    AvatarRoster.get(c.getSource().getServer()).setDirty();
                                    return tell(c, i.name + ": " + (g.line.isEmpty() ? "no grudge" : g.line));
                                })))))
                        .then(Commands.literal("weapon").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1))
                                .then(Commands.argument("weapon", StringArgumentType.word()).suggests((c, sb) -> net.minecraft.commands.SharedSuggestionProvider.suggest(java.util.Arrays.stream(AvatarLooks.WEAPONS).map(AvatarPathCommand::word), sb))
                                        .then(Commands.argument("quality", IntegerArgumentType.integer(1, AvatarLooks.QUALITIES.length)).executes(c -> {
                                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                                            var i = pick(c, p);
                                            var body = i == null ? null : AvatarPathService.body(p.server, p.getUUID(), i);
                                            int type = java.util.Arrays.stream(AvatarLooks.WEAPONS).map(AvatarPathCommand::word).toList().indexOf(StringArgumentType.getString(c, "weapon"));
                                            if (body == null || type < 0) return tell(c, "It must be out, and the weapon one of the list.");
                                            i.weapon = AvatarLooks.weapon(type, IntegerArgumentType.getInteger(c, "quality") - 1);
                                            AvatarKit.arm(body, i.family, i.weapon);
                                            AvatarArts.learn(body, i);
                                            AvatarPathService.snapshot(body, i);
                                            AvatarRoster.get(p.server).setDirty();
                                            return tell(c, i.name + ": " + body.getMainHandItem().getHoverName().getString());
                                        }))))))
                        .then(Commands.literal("clear").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            return tell(c, "Removed " + AvatarPathService.clear(p.server, p.getUUID()) + " avatars.");
                        }))));
    }

    private interface One { String run(CommandContext<CommandSourceStack> c, ServerPlayer p, AvatarRoster.Individual i); }
    private interface Set { String run(CommandContext<CommandSourceStack> c, ServerPlayer p, AvatarRoster.Individual i, int value); }

    /** {@code <name> <player> <number>}: does something to one avatar and says what. */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> one(String name, One what) {
        return Commands.literal(name).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1)).executes(c -> {
            ServerPlayer p = EntityArgument.getPlayer(c, "player");
            var i = pick(c, p);
            if (i == null) return tell(c, "No such avatar.");
            String said = what.run(c, p, i);
            AvatarRoster.get(p.server).setDirty();
            return tell(c, said);
        })));
    }

    /** {@code <name> <player> <number> <value>}. */
    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> set(String name, int least, int most, Set what) {
        return Commands.literal(name).then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1)).then(Commands.argument("value", IntegerArgumentType.integer(least, most)).executes(c -> {
            ServerPlayer p = EntityArgument.getPlayer(c, "player");
            var i = pick(c, p);
            if (i == null) return tell(c, "No such avatar.");
            String said = what.run(c, p, i, IntegerArgumentType.getInteger(c, "value"));
            AvatarRoster.get(p.server).setDirty();
            return tell(c, said);
        }))));
    }

    private static String word(String name) { return name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9]+", "_"); }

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
