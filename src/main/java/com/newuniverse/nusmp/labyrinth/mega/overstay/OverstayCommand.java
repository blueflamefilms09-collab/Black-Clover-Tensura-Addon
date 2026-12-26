package com.newuniverse.nusmp.labyrinth.mega.overstay;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Why: an admin can look at the overstay timer of the floor they stand on, move it, call the Juggernaut and send it away (permission 2). {@code /multiverse mega overstay status | set <minutes> | summon | clear}. */
public final class OverstayCommand {
    private OverstayCommand() {}

    @FunctionalInterface
    private interface Act { String run(ServerLevel level, ServerPlayer p, Sector s, OverstayData.Floor f); }

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("overstay").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(c -> run(c, (l, p, s, f) -> status(l, s, f))))
                .then(Commands.literal("set").then(Commands.argument("minutes", IntegerArgumentType.integer(0, 1000)).executes(c -> {
                    int seconds = IntegerArgumentType.getInteger(c, "minutes") * 60;
                    return run(c, (l, p, s, f) -> {
                        OverstayDirector.withdraw(s.id);
                        f.restart();
                        f.beaten = false;
                        f.clock.seconds = Math.max(0, seconds - 1);
                        f.stage = OverstayRules.stage(f.clock.seconds, Math.max(1, OverstayDirector.minutes(l)), s.firstFloor());
                        if (f.stage == 3) f.stage = 2;
                        return status(l, s, f);
                    });
                })))
                .then(Commands.literal("summon").executes(c -> run(c, (l, p, s, f) -> {
                    if (OverstayDirector.minutes(l) == 0) return status(l, s, f);
                    OverstayDirector.withdraw(s.id);
                    f.restart();
                    f.beaten = false;
                    return OverstayDirector.send(l, s, f, List.of(p)) == null ? "No place for it is loaded near you. Walk on and try again." : "It is here" + (p.isCreative() ? ", but it only hunts players in survival." : ".");
                })))
                .then(Commands.literal("clear").executes(c -> run(c, (l, p, s, f) -> {
                    OverstayDirector.withdraw(s.id);
                    OverstayData.get(l.getServer()).forget(s.id);
                    return "The Juggernaut is gone and the time on this floor starts at 0.";
                })));
    }

    private static int run(CommandContext<CommandSourceStack> ctx, Act act) throws CommandSyntaxException {
        ServerPlayer p = ctx.getSource().getPlayerOrException();
        Sector s = MegaDungeon.in(p.level()) ? MegaDungeon.sectorAt(p.level(), p.blockPosition()) : null;
        if (s == null) {
            ctx.getSource().sendFailure(Component.literal("Stand on a floor of the Mega-Dungeon."));
            return 0;
        }
        OverstayData data = OverstayData.get(p.server);
        String out = act.run(p.serverLevel(), p, s, data.of(s.id));
        data.setDirty();
        ctx.getSource().sendSuccess(() -> Component.literal(out).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    private static String status(ServerLevel level, Sector s, OverstayData.Floor f) {
        int m = OverstayDirector.minutes(level), floor = s.firstFloor();
        if (m == 0) return "The Overstay Boss is off (setting overstayBoss, game rule animeMultiverseOverstayMinutes 0, or peaceful).";
        if (!OverstayRules.applies(floor)) return "Floor " + floor + " has no Overstay Boss (only floors 1 to " + OverstayRules.LAST_FLOOR + ").";
        JuggernautBoss b = OverstayDirector.live(s.id);
        return "Floor " + floor + ": " + f.clock.seconds + " s here, rested " + f.clock.safe + " of " + OverstayRules.SAFE_BUDGET + " s; warnings at " + OverstayRules.at(1, m, floor) + " and " + OverstayRules.at(2, m, floor)
                + " s, it comes at " + OverstayRules.at(3, m, floor) + " s. " + (f.beaten ? "It was killed here: no timer any more." : f.hunt < 0 ? "Not here yet." : "Hunting for " + f.hunt + " of " + OverstayRules.HUNT_SECONDS + " s, "
                + Math.round(f.share * 100) + "% health" + (b == null ? ", waiting in the walls." : ", at " + b.blockPosition().toShortString() + "."));
    }
}
