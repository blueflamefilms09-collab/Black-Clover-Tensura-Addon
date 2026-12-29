package com.newuniverse.nusmp.guide;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.realm.RealmConfig;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.List;

/** Why (5.38.0): {@code /multiverse path} (anyone): your road through the mod, with what is done and what to do next. Server-side, reads only the caller's own state, prints a few lines. */
public final class PathCommand {
    private PathCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("path").executes(ctx -> {
            ServerPlayer p = ctx.getSource().getPlayerOrException();
            show(p);
            return 1;
        }).then(Commands.literal("gateway").executes(ctx -> { gateway(ctx.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("tower").executes(ctx -> { tower(ctx.getSource().getPlayerOrException()); return 1; }))
                .then(Commands.literal("coliseum").executes(ctx -> { com.newuniverse.nusmp.exam.ColiseumSite.hint(ctx.getSource().getPlayerOrException()); return 1; }));
    }

    /** Cost bound (rule 11): one structure search per player per 60 s, and at most one per server tick-second overall. The search is the engine's own /locate, radius 64 chunks. */
    private static final int PLAYER_COOLDOWN_TICKS = 1200, GLOBAL_SPACING_TICKS = 20;
    private static final String HINT_AT = "nusmp_gate_hint_at";
    private static int lastSearchTick = Integer.MIN_VALUE / 2;

    /** 7.19.0: /multiverse path gateway: which way and about how far the nearest Gateway is (a soft hint, never exact coordinates). */
    public static void gateway(ServerPlayer p) {
        int now = p.server.getTickCount();
        long at = p.getPersistentData().getLong(HINT_AT);
        if (at > now) at = 0;                                    // the tick counter restarted with the server
        if (now - at < PLAYER_COOLDOWN_TICKS) { p.sendSystemMessage(Component.literal("Give it a minute, then ask again.").withStyle(net.minecraft.ChatFormatting.GRAY)); return; }
        if (now - lastSearchTick < GLOBAL_SPACING_TICKS) { p.sendSystemMessage(Component.literal("The search is busy, try again in a moment.").withStyle(net.minecraft.ChatFormatting.GRAY)); return; }
        net.minecraft.server.level.ServerLevel over = p.server.overworld();
        if (p.level() != over) { p.sendSystemMessage(Component.literal("The Gateway stands in the Overworld. Go back there and ask again.").withStyle(net.minecraft.ChatFormatting.YELLOW)); return; }
        p.getPersistentData().putLong(HINT_AT, now);
        lastSearchTick = now;
        net.minecraft.core.BlockPos gate = com.newuniverse.nusmp.labyrinth.gen.LabyrinthLocate.nearestGate(over, p.blockPosition());
        if (gate == null) { p.sendSystemMessage(Component.literal("No Gateway within about 1000 blocks. Explore further and ask again.").withStyle(net.minecraft.ChatFormatting.YELLOW)); return; }
        p.sendSystemMessage(Component.literal(PathGuide.gatewayHint(gate.getX() - p.getBlockX(), gate.getZ() - p.getBlockZ())).withStyle(net.minecraft.ChatFormatting.YELLOW));
    }

    /** 7.26.0: /multiverse path tower: which way and about how far the great Grimoire Tower is. Its place is looked up once per server start, so this needs no waiting time. */
    public static void tower(ServerPlayer p) {
        net.minecraft.core.BlockPos t = com.newuniverse.nusmp.wizard.tower.TowerSite.find(p.server, p.blockPosition());
        String line = t == null ? "This world has no great Grimoire Tower. Right-click your Grimoire Summons: it leads you to the Tower Wizard."
                : p.level() != p.server.overworld() ? "The Grimoire Tower stands in the Overworld. Go back there and ask again."
                : PathGuide.towerHint(t.getX() - p.getBlockX(), t.getZ() - p.getBlockZ());
        p.sendSystemMessage(Component.literal(line).withStyle(net.minecraft.ChatFormatting.YELLOW));
    }

    /** 7.19.0: on every login after the first, one line naming the next step (setting pathHint). Reads the player's own state only. */
    public static void nudge(ServerPlayer p) {
        try { if (!NUConfig.PATH_HINT.get()) return; } catch (RuntimeException notLoaded) { return; }
        PathGuide.Step next = PathGuide.next(stepsFor(p));
        if (next != null) p.sendSystemMessage(Component.literal("Next step: " + next.title() + ". (/multiverse path shows the whole road.)").withStyle(net.minecraft.ChatFormatting.AQUA));
    }

    public static List<PathGuide.Step> stepsFor(ServerPlayer p) {
        double ep = 0;
        try { ep = TensuraBridge.ep(p); } catch (RuntimeException | LinkageError ignored) {}
        boolean delved = false;
        AdvancementHolder adv = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "dungeon/entered"));
        if (adv != null) delved = p.getAdvancements().getOrStartProgress(adv).isDone();
        double w = 0, s = 0;
        try { if (RealmConfig.get(RealmConfig.EP_GATE)) { w = RealmConfig.get(RealmConfig.WITCHES_EP); s = RealmConfig.get(RealmConfig.SEA_EP); } } catch (RuntimeException ignored) {}
        return PathGuide.steps(ep, GrimoirePages.grimoireOf(p).isPresent(), delved, w, s);
    }

    public static void show(ServerPlayer p) {
        List<PathGuide.Step> steps = stepsFor(p);
        PathGuide.Step next = PathGuide.next(steps);
        p.sendSystemMessage(Component.literal("== Your road through the Multiverse ==").withStyle(net.minecraft.ChatFormatting.GOLD));
        for (PathGuide.Step st : steps) {
            p.sendSystemMessage(Component.literal((st.done() ? "[x] " : "[ ] ") + st.title()).withStyle(st.done() ? net.minecraft.ChatFormatting.GREEN : net.minecraft.ChatFormatting.WHITE));
        }
        for (String line : PathGuide.beyond()) p.sendSystemMessage(Component.literal("- " + line).withStyle(net.minecraft.ChatFormatting.GRAY));
        if (next != null) p.sendSystemMessage(Component.literal("Next: " + next.title() + ". " + next.how()).withStyle(net.minecraft.ChatFormatting.YELLOW));
        else p.sendSystemMessage(Component.literal("You have walked the whole road. Chase the bosses, relics and Ultimates in the Wiki.").withStyle(net.minecraft.ChatFormatting.GREEN));
    }

    /** Once per new player: one line pointing at the road. */
    public static void onFirstLogin(ServerPlayer p) {
        p.sendSystemMessage(Component.literal("Lost? Type /multiverse path (or press F7 and open the Wiki: START HERE) to see what to do next.").withStyle(net.minecraft.ChatFormatting.AQUA));
    }
}
