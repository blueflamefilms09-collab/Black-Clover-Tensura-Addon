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
        });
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
