package com.newuniverse.nusmp.realm;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.realm.RealmRules.Realm;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * Why (5.33.0): {@code /multiverse realm ...}. {@code status} (anyone) says whether each realm stands and how many tears are open; {@code enter <realm>}, {@code home},
 * {@code tear <realm>} (a tear at your feet) and {@code boss <realm>} (stand the boss again now) are for operators, for testing and for a server that wants to send players in by hand.
 */
public final class RealmCommand {
    private RealmCommand() {}

    private static boolean admin(CommandSourceStack s) { return s.hasPermission(2); }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("realm")
                .then(Commands.literal("status").executes(ctx -> {
                    RealmData d = RealmData.get(ctx.getSource().getServer());
                    StringBuilder sb = new StringBuilder();
                    for (Realm r : Realm.values()) {
                        RealmData.State s = d.state(r.id());
                        sb.append(r.title()).append(": ").append(s.built ? "built at " + s.ox + " " + s.oy + " " + s.oz : "not built yet").append(". ");
                    }
                    sb.append(d.tears.size()).append(" tear(s) open.");
                    String text = sb.toString();
                    ctx.getSource().sendSuccess(() -> Component.literal(text), false);
                    return 1;
                }))
                .then(Commands.literal("wish").then(Commands.argument("choice", StringArgumentType.word()).executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    String line = com.newuniverse.nusmp.realm.game.TempleGame.wish(p, StringArgumentType.getString(ctx, "choice"));
                    ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                    return 1;
                })))
                .then(Commands.literal("game").executes(ctx -> {
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    if (RealmService.realmOf(p.level()) != Realm.SEA || !RealmConfig.get(RealmConfig.TEMPLE_GAME)) return fail(ctx.getSource(), "Gifso's game is played inside the Hidden Sea Temple.");
                    String line = com.newuniverse.nusmp.realm.game.TempleGame.join(p);
                    ctx.getSource().sendSuccess(() -> Component.literal(line), false);
                    return 1;
                }))
                .then(Commands.literal("enter").requires(RealmCommand::admin).then(Commands.argument("realm", StringArgumentType.word()).executes(ctx -> {
                    Realm r = Realm.byId(StringArgumentType.getString(ctx, "realm"));
                    if (r == null) return fail(ctx.getSource(), "Unknown realm. Use witches or sea.");
                    return RealmService.enter(ctx.getSource().getPlayerOrException(), r, true) ? 1 : 0;
                })))
                .then(Commands.literal("home").requires(RealmCommand::admin).executes(ctx -> {
                    RealmService.leave(ctx.getSource().getPlayerOrException());
                    return 1;
                }))
                .then(Commands.literal("tear").requires(RealmCommand::admin).then(Commands.argument("realm", StringArgumentType.word()).executes(ctx -> {
                    Realm r = Realm.byId(StringArgumentType.getString(ctx, "realm"));
                    if (r == null) return fail(ctx.getSource(), "Unknown realm. Use witches or sea.");
                    ServerPlayer p = ctx.getSource().getPlayerOrException();
                    var ow = p.server.overworld();
                    boolean ok = RealmService.open(ow, RealmData.get(p.server), r, p.getX(), p.getY() + 0.2, p.getZ(), ow.getGameTime(), true);
                    ctx.getSource().sendSuccess(() -> Component.literal(ok ? "A gate to " + r.title() + " is open here." : "Too many tears are open."), false);
                    return ok ? 1 : 0;
                })))
                .then(Commands.literal("boss").requires(RealmCommand::admin).then(Commands.argument("realm", StringArgumentType.word()).executes(ctx -> {
                    Realm r = Realm.byId(StringArgumentType.getString(ctx, "realm"));
                    if (r == null) return fail(ctx.getSource(), "Unknown realm. Use witches or sea.");
                    RealmData d = RealmData.get(ctx.getSource().getServer());
                    d.state(r.id()).bossFellAt = -1;
                    d.setDirty();
                    var lvl = ctx.getSource().getServer().getLevel(RealmService.key(r));
                    if (lvl != null) RealmService.ensureBoss(lvl, r, d, true);
                    ctx.getSource().sendSuccess(() -> Component.literal("The boss of " + r.title() + " will stand again if the realm has players in it."), false);
                    return 1;
                })));
    }

    private static int fail(CommandSourceStack s, String msg) {
        s.sendFailure(Component.literal(msg));
        return 0;
    }
}
