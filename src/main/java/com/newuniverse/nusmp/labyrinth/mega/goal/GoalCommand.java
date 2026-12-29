package com.newuniverse.nusmp.labyrinth.mega.goal;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.labyrinth.mega.MegaDungeon;
import com.newuniverse.nusmp.labyrinth.mega.Room;
import com.newuniverse.nusmp.labyrinth.mega.Sector;
import com.newuniverse.nusmp.labyrinth.mega.enc.FloorElite;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.GuaranteedSquads;
import com.newuniverse.nusmp.labyrinth.mega.lockdown.SquadRooms;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;

import java.util.List;

/** Why: an admin can look at, finish and restart the goal of the floor they stand on, and call a squad or an elite (permission 2). {@code /multiverse mega goal status | done | reset | key | answers | squad | elite}. */
public final class GoalCommand {
    private GoalCommand() {}

    @FunctionalInterface
    private interface Act { String run(ServerLevel level, ServerPlayer p, Sector s); }

    public static LiteralArgumentBuilder<CommandSourceStack> command() {
        return Commands.literal("goal").requires(s -> s.hasPermission(2))
                .then(leaf("status", GoalCommand::status))
                .then(leaf("done", (l, p, s) -> {
                    DungeonGoals.finish(l, s);
                    return "Every goal of this floor counts as done; the stairs open in a second.";
                }))
                .then(leaf("reset", (l, p, s) -> {
                    DungeonGoals.restart(l, s);
                    return "The goal of this floor starts again (time 0). Beaten squads stay beaten: /multiverse mega lockdown forget brings them back.";
                }))
                .then(leaf("key", (l, p, s) -> {
                    if (DungeonGoals.keyPlaces(s).isEmpty()) return "This floor has no place for a key.";
                    DungeonGoals.moveKey(l, s);
                    return "The Floor Key is at " + DungeonGoals.keyAt(l, s).toShortString() + " now (" + DungeonGoals.keyPlaces(s).size() + " places).";
                }))
                .then(leaf("answers", (l, p, s) -> {
                    List<net.minecraft.core.BlockPos> at = com.newuniverse.nusmp.labyrinth.trap.HiddenAnswers.near(l, p.blockPosition());
                    return at == null ? "No puzzle stone within 12 blocks." : at.isEmpty() ? "The stone itself tells the answer." : "Answer stones: " + String.join("; ", at.stream().map(net.minecraft.core.BlockPos::toShortString).toList());
                }))
                .then(leaf("squad", (l, p, s) -> {
                    Room r = s.roomAt(p.blockPosition());
                    return r == null ? "You are in no room." : GuaranteedSquads.wake(l, s, r, List.of(p), l.getGameTime()) + " monsters stand in this room (doors open).";
                }))
                .then(leaf("elite", (l, p, s) -> {
                    Mob m = FloorElite.promote(l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(16.0)), -1);
                    return m == null ? "No ordinary dungeon monster within 16 blocks." : m.getName().getString() + " is an elite now.";
                }));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> leaf(String name, Act act) {
        return Commands.literal(name).executes(ctx -> {
            ServerPlayer p = ctx.getSource().getPlayerOrException();
            Sector s = MegaDungeon.in(p.level()) ? MegaDungeon.sectorAt(p.level(), p.blockPosition()) : null;
            if (s == null) {
                ctx.getSource().sendFailure(Component.literal("Stand on a floor of the Mega-Dungeon."));
                return 0;
            }
            String out = act.run(p.serverLevel(), p, s);
            ctx.getSource().sendSuccess(() -> Component.literal(out).withStyle(ChatFormatting.AQUA), false);
            return 1;
        });
    }

    private static String status(ServerLevel level, ServerPlayer p, Sector s) {
        GoalData.Floor f = GoalData.get(level.getServer()).of(s.id);
        StringBuilder b = new StringBuilder("Floor ").append(s.firstFloor()).append(": stairs ").append(DungeonGoals.sealed(level, s) ? "SEALED" : "open (" + (DungeonGoals.on(level) ? f.seal : "rule off") + ")")
                .append(", goals ").append(DungeonGoals.plan(level, s)).append(", done bits ").append(f.done).append(", ").append(f.seconds).append(" s here, held ").append(f.hold).append(" s, key ").append(DungeonGoals.keyAt(level, s));
        if (DungeonGoals.sealed(level, s)) b.append("\n").append(DungeonGoals.hint(level, s, p.blockPosition()).getString());
        b.append("\nSquads ").append(GuaranteedSquads.on() ? "on" : "off").append(", the first ").append(SquadRooms.elites(s.firstFloor())).append(" with an elite:");
        for (Room r : GuaranteedSquads.rooms(s)) b.append("\n  room ").append(r.id).append(" at ").append(r.center().toShortString()).append(GuaranteedSquads.cleared(level.getServer(), s, r) ? " beaten" : " waiting");
        return b.append("\nFlying ").append(DungeonFlight.on(level) ? "forbidden" : "allowed").append(", you are ").append(DungeonFlight.held(p) ? "held down" : "free").toString();
    }
}
