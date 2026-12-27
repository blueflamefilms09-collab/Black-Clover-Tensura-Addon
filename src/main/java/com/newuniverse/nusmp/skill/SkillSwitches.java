package com.newuniverse.nusmp.skill;

import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.NUSMP;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Stream;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.skill.neworder.OrderNet;
import com.newuniverse.nusmp.skill.neworder.OrderRules;
import dev.architectury.event.EventResult;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.SkillEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

import java.util.ArrayList;

/**
 * One game rule a series (animeMultiverseSkills..., {@link SkillSeries}) and one list of single skills or series (setting skillSwitches.disabledSkills, /multiverse skills): off = it cannot be pressed, released or toggled, and a toggled one is turned off within a second. Nobody loses the skill. Grimoires have no series; they can be put on the list by id.
 * Cost: once a second twelve rule reads, and the learned skills of each player only while at least one rule is off.
 */
public final class SkillSwitches {
    private SkillSwitches() {}

    public static void register() {
        SkillEvents.ACTIVATE_SKILL.register((skill, user, key, mode) -> check(skill.get(), user));
        SkillEvents.RELEASE_SKILL.register((skill, user, key, mode, held) -> check(skill.get(), user));
        SkillEvents.TOGGLE_SKILL.register((skill, user) -> check(skill.get(), user));
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> { if (e.getServer().getTickCount() % 20 == 0) second(e.getServer()); });
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> {                       // a skill that had its own rule switched off before 7.62.0 stays off
            if (NUGameRules.OLD_OFF.isEmpty()) return;
            TreeSet<String> off = new TreeSet<>(NUConfig.DISABLED_SKILLS.get());
            off.addAll(NUGameRules.OLD_OFF);
            write(off);
            NUGameRules.OLD_OFF.clear();
        });
        NeoForge.EVENT_BUS.addListener(SkillSwitches::commands);
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer p) OrderNet.toClient(p, new OrderNet.Looks(NUGameRules.ownRings(p.level())));
        });
    }

    private static void write(TreeSet<String> off) {
        NUConfig.DISABLED_SKILLS.set(List.copyOf(off));
        NUConfig.DISABLED_SKILLS.save();
    }

    private static void commands(RegisterCommandsEvent e) {
        var skills = Commands.literal("skills").requires(s -> s.hasPermission(2)).executes(c -> {
            for (SkillSeries series : SkillSeries.values()) {
                var off = series.skills.stream().filter(k -> SkillSeries.listed(NUConfig.DISABLED_SKILLS.get(), k)).toList();
                boolean on = NUGameRules.seriesOn(c.getSource().getLevel(), series) && off.size() < series.skills.size();
                c.getSource().sendSuccess(() -> Component.literal(series.title + " (" + series.id() + ", " + series.skills.size() + " skills): ").append(Component.literal(!on ? "OFF" : off.isEmpty() ? "on" : "on, except " + String.join(", ", off))
                        .withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED)), false);
            }
            c.getSource().sendSuccess(() -> Component.literal("/multiverse skills off|on <skill or series>"), false);
            return 1;
        });
        for (boolean on : new boolean[]{false, true}) skills.then(Commands.literal(on ? "on" : "off").then(Commands.argument("what", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(on ? NUConfig.DISABLED_SKILLS.get().stream().map(s -> (String) s) : Stream.concat(Arrays.stream(SkillSeries.values()).map(SkillSeries::id),
                        Arrays.stream(SkillSeries.values()).flatMap(s -> s.skills.stream())), b))
                .executes(c -> {
                    String what = StringArgumentType.getString(c, "what");
                    boolean series = Arrays.stream(SkillSeries.values()).anyMatch(s -> s.id().equals(what));
                    if (!series && SkillAPI.getSkillRegistry().get(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, what.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9_]", ""))) == null) {
                        c.getSource().sendFailure(Component.literal("No skill or series is called " + what + "."));
                        return 0;
                    }
                    TreeSet<String> off = new TreeSet<>(NUConfig.DISABLED_SKILLS.get());
                    if (on) off.remove(what); else off.add(what);
                    write(off);
                    c.getSource().sendSuccess(() -> Component.literal(what + (on ? " is allowed again." : " is switched off on this server. Nobody loses it.")), true);
                    return 1;
                })));
        e.getDispatcher().register(Commands.literal("multiverse").then(skills));
    }

    private static boolean off(ManasSkillInstance i, LivingEntity user) {
        return i != null && user != null && i.getSkill().getRegistryName() != null && !NUGameRules.skillOn(user.level(), i.getSkill().getRegistryName());
    }

    private static EventResult check(ManasSkillInstance i, LivingEntity user) {
        if (!off(i, user)) return EventResult.pass();
        // a toggle that is on may still be switched off
        if (i.isToggled()) { i.setToggled(false); i.onToggleOff(user); i.markDirty(); }
        if (user instanceof ServerPlayer p) p.displayClientMessage(net.minecraft.network.chat.Component.translatableWithFallback("anime_multiverse.skill_off", "%s is switched off on this server.", i.getSkill().getName()).withStyle(ChatFormatting.RED), true);
        return EventResult.interruptFalse();
    }

    private static Boolean sentRings;

    private static void second(MinecraftServer server) {
        boolean rings = NUGameRules.ownRings(server.overworld());
        if (sentRings == null || sentRings != rings) {
            sentRings = rings;
            for (ServerPlayer p : server.getPlayerList().getPlayers()) OrderNet.toClient(p, new OrderNet.Looks(rings));
        }
        if (!NUGameRules.anySkillOff(server.overworld())) return;
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            var on = new ArrayList<ManasSkillInstance>();
            for (ManasSkillInstance i : SkillAPI.getSkillsFrom(p).getLearnedSkills()) if (i.isToggled() && off(i, p)) on.add(i);
            for (ManasSkillInstance i : on) { i.setToggled(false); i.onToggleOff(p); i.markDirty(); }
        }
    }
}
