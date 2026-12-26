package com.newuniverse.nusmp.wizard;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.wizard.TowerChoice.Gift;
import com.newuniverse.nusmp.wizard.TowerChoice.Road;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

/**
 * 7.25.0: the admin tests of the three roads, under {@code /multiverse wizard} (operators only). They skip the summons and the EP gate.
 * {@code choice <player>} shows the screen; {@code choice <player> full|chosen|fate [magic] [3|4]} walks a road at once; {@code fate <player> [small|medium|big|clear]} shows, gives or forgets a gift.
 */
public final class TowerCommands {
    private TowerCommands() {}

    public static LiteralArgumentBuilder<CommandSourceStack> choice() {
        var player = Commands.argument("player", EntityArgument.player()).executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            if (WizardSystem.alreadyChosen(p)) return tell(ctx, p, "already has a grimoire (/multiverse ceremony reset <player> takes it away)", false);
            WizardSystem.openRoads(p, p.position());
            return tell(ctx, p, "sees the three roads", true);
        });
        player.then(Commands.literal("full").executes(ctx -> walk(ctx, Road.FULL, null, 0)));
        player.then(Commands.literal("fate").executes(ctx -> walk(ctx, Road.FATE, null, 0)));
        player.then(Commands.literal("chosen").then(Commands.argument("magic", StringArgumentType.word())
                .suggests((ctx, b) -> SharedSuggestionProvider.suggest(MagicFlavors.pool().stream().map(m -> m.name().toLowerCase(java.util.Locale.ROOT)), b))
                .executes(ctx -> walk(ctx, Road.CHOSEN, StringArgumentType.getString(ctx, "magic"), 0))
                .then(Commands.argument("leaves", IntegerArgumentType.integer(3, 4))
                        .executes(ctx -> walk(ctx, Road.CHOSEN, StringArgumentType.getString(ctx, "magic"), IntegerArgumentType.getInteger(ctx, "leaves"))))));
        return Commands.literal("choice").then(player);
    }

    public static LiteralArgumentBuilder<CommandSourceStack> fate() {
        var player = Commands.argument("player", EntityArgument.player()).executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            return tell(ctx, p, "has " + TowerGift.status(p), true);
        });
        for (Gift g : Gift.values()) player.then(Commands.literal(g.id()).executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            var book = GrimoirePages.grimoireOf(p);
            if (book.isEmpty()) return tell(ctx, p, "has no grimoire", false);
            TowerGift.give(p, g, GrimoirePages.magicOf(book.get()));
            return tell(ctx, p, "got the " + g.id() + " gift and now has " + TowerGift.status(p), true);
        }));
        player.then(Commands.literal("clear").executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            TowerGift.clear(p);
            return tell(ctx, p, "has no gift of Fate any more", true);
        }));
        return Commands.literal("fate").then(player);
    }

    /** {@code /multiverse wizard arrival <player> [magic] [cover]}: only the picture of the grimoire coming from the shelf; nothing is given. */
    public static LiteralArgumentBuilder<CommandSourceStack> arrival() {
        return Commands.literal("arrival").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> show(ctx, "FIRE", "FOUR_LEAF"))
                .then(Commands.argument("magic", StringArgumentType.word()).executes(ctx -> show(ctx, StringArgumentType.getString(ctx, "magic"), "FOUR_LEAF"))
                        .then(Commands.argument("cover", StringArgumentType.word())
                                .suggests((c, b) -> { for (var v : com.newuniverse.nusmp.blackclover.GrimoireCover.values()) b.suggest(v.name().toLowerCase(java.util.Locale.ROOT)); return b.buildFuture(); })
                                .executes(ctx -> show(ctx, StringArgumentType.getString(ctx, "magic"), StringArgumentType.getString(ctx, "cover"))))));
    }

    private static int show(CommandContext<CommandSourceStack> ctx, String magic, String cover) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
        MagicType m = MagicType.lookup(magic);
        if (m == null) return tell(ctx, p, "cannot be shown \"" + magic + "\": there is no such magic", false);
        var look = net.minecraft.world.phys.Vec3.directionFromRotation(0, p.getYRot());
        WizardSystem.light(p, p.position().add(look.scale(11)).add(look.z * 4, 7, -look.x * 4), com.newuniverse.nusmp.blackclover.GrimoireCover.byName(cover.toUpperCase(java.util.Locale.ROOT), 3), m);
        return tell(ctx, p, "sees a grimoire of light come (nothing is given)", true);
    }

    private static int walk(CommandContext<CommandSourceStack> ctx, Road road, String magic, int leaves) throws CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
        MagicType wish = magic == null ? null : MagicType.lookup(magic);
        String wrong = magic != null && wish == null ? "cannot be given \"" + magic + "\": there is no such magic" : WizardSystem.force(p, road, wish, leaves);
        return tell(ctx, p, wrong != null ? wrong : "takes the road \"" + road.id() + "\"", wrong == null);
    }

    private static int tell(CommandContext<CommandSourceStack> ctx, ServerPlayer p, String what, boolean ok) {
        Component line = Component.literal(p.getName().getString() + " " + what + ".");
        if (ok) ctx.getSource().sendSuccess(() -> line, true); else ctx.getSource().sendFailure(line);
        return ok ? 1 : 0;
    }
}
