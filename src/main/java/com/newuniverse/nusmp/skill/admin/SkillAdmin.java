package com.newuniverse.nusmp.skill.admin;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.newuniverse.nusmp.NUGameRules;
import com.newuniverse.nusmp.avatar.TensuraBridge;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Why (6.28.0, owner standing rule): admin tools to test and debug ANY skill, past, present or future, on a dedicated server too. Everything is permission level 2 and server side.
 * Commands: /skilltest list [filter] | grant <player> <id> | grant_all <player> [filter] | revoke <player> <id> | cooldowns <player> | refill <player> | mastery <player> <id> <n|max> | check <player> <id>.
 * Game rule animeMultiverseAdminSkillTest (default false): while on, every online operator gets cooldowns cleared and magicule refilled once a second, so any skill can be tried over and over.
 * Cost: commands run once per use (grant_all is capped at 300); the rule does one pass over an operator's skills (cap 400) once a second per operator; nothing for other players. Works on the registry, so a new skill needs nothing added.
 */
public final class SkillAdmin {
    private SkillAdmin() {}

    public static void register(IEventBus modBus, IEventBus gameBus) {
        gameBus.addListener(SkillAdmin::onRegister);
        gameBus.addListener(SkillAdmin::onTick);
    }

    private static boolean admin(CommandSourceStack s) { return s.hasPermission(2); }

    private static List<String> ids() {
        List<String> out = new ArrayList<>();
        for (ResourceLocation id : SkillAPI.getSkillRegistry().getIds()) out.add(id.toString());
        return out;
    }

    private static int say(CommandContext<CommandSourceStack> c, String m, boolean ok) {
        if (ok) c.getSource().sendSuccess(() -> Component.literal(m).withStyle(ChatFormatting.AQUA), false); else c.getSource().sendFailure(Component.literal(m));
        return ok ? 1 : 0;
    }

    private static void onRegister(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("skilltest").requires(SkillAdmin::admin)
                .then(Commands.literal("list").executes(c -> list(c, "")).then(Commands.argument("filter", StringArgumentType.word()).executes(c -> list(c, StringArgumentType.getString(c, "filter")))))
                .then(Commands.literal("grant").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word())
                        .executes(c -> grant(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"))))))
                .then(Commands.literal("grant_all").then(Commands.argument("player", EntityArgument.player()).executes(c -> grantAll(c, EntityArgument.getPlayer(c, "player"), ""))
                        .then(Commands.argument("filter", StringArgumentType.word()).executes(c -> grantAll(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "filter"))))))
                .then(Commands.literal("revoke").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word())
                        .executes(c -> revoke(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"))))))
                .then(Commands.literal("cooldowns").then(Commands.argument("player", EntityArgument.player()).executes(c -> say(c, "Cooldowns cleared: " + clearCooldowns(EntityArgument.getPlayer(c, "player")) + " skills.", true))))
                .then(Commands.literal("refill").then(Commands.argument("player", EntityArgument.player()).executes(c -> { refill(EntityArgument.getPlayer(c, "player")); return say(c, "Magicule refilled.", true); })))
                .then(Commands.literal("mastery").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word()).then(Commands.argument("value", StringArgumentType.word())
                        .executes(c -> mastery(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"), StringArgumentType.getString(c, "value")))))))
                .then(Commands.literal("forge").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    com.newuniverse.nusmp.skill.SoulForgeEvolution.supply(p);
                    return say(c, "Gave a soul core and the offerings. Mastered Unique Skills: " + com.newuniverse.nusmp.skill.SoulForgeEvolution.waiting(p), true);
                }).then(Commands.literal("open").executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    boolean on = com.newuniverse.nusmp.skill.SoulForgeMenu.open(p, p.blockPosition());
                    return say(c, on ? "Opened the Soul Forge screen. Away from a forge its buttons work only for an admin." : "The Soul Forge screen is off here (evolveAtForge, soulForgeScreen or the skill evolution game rule).", on);
                }))))
                .then(Commands.literal("check").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word())
                        .executes(c -> check(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id")))))));
    }

    private static int list(CommandContext<CommandSourceStack> c, String filter) {
        List<String> l = SkillAdminRules.page(ids(), filter, SkillAdminRules.MAX_LIST);
        return say(c, l.isEmpty() ? "No skill matches." : String.join(", ", l), !l.isEmpty());
    }

    private static ManasSkill skill(String typed) { return SkillAPI.getSkillRegistry().get(ResourceLocation.parse(SkillAdminRules.full(typed))); }

    private static int grant(CommandContext<CommandSourceStack> c, ServerPlayer p, String typed) {
        ManasSkill sk = skill(typed);
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (sk == null || skills == null) return say(c, "Unknown skill: " + typed, false);
        if (skills.getSkill(sk.getRegistryName()).isPresent()) return say(c, p.getName().getString() + " already has " + sk.getRegistryName(), false);
        skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(sk), Component.literal("Granted by an admin test"));
        if (com.newuniverse.nusmp.blackclover.GrimoireGuard.isGrimoireSkill(sk.getRegistryName())) com.newuniverse.nusmp.blackclover.GrimoireGuard.markLegit(p, true);   // else the guard takes a test grimoire back in 5 s
        return say(c, "Granted " + sk.getRegistryName() + " to " + p.getName().getString(), true);
    }

    private static int grantAll(CommandContext<CommandSourceStack> c, ServerPlayer p, String filter) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return say(c, "That player has no skill list.", false);
        int n = 0;
        for (String id : ids()) {
            if (n >= SkillAdminRules.MAX_GRANT_ALL) break;
            if (!SkillAdminRules.matches(id, filter)) continue;
            ManasSkill sk = skill(id);
            if (sk == null || skills.getSkill(sk.getRegistryName()).isPresent()) continue;
            skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(sk), Component.literal("Granted by an admin test")); n++;
            if (com.newuniverse.nusmp.blackclover.GrimoireGuard.isGrimoireSkill(sk.getRegistryName())) com.newuniverse.nusmp.blackclover.GrimoireGuard.markLegit(p, true);
        }
        return say(c, "Granted " + n + " skills (cap " + SkillAdminRules.MAX_GRANT_ALL + ").", true);
    }

    private static int revoke(CommandContext<CommandSourceStack> c, ServerPlayer p, String typed) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return say(c, "That player has no skill list.", false);
        skills.forgetSkill(ResourceLocation.parse(SkillAdminRules.full(typed)));
        return say(c, "Revoked " + SkillAdminRules.full(typed) + " from " + p.getName().getString(), true);
    }

    private static int mastery(CommandContext<CommandSourceStack> c, ServerPlayer p, String typed, String value) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        ManasSkill sk = skill(typed);
        if (skills == null || sk == null) return say(c, "Unknown skill or no skill list.", false);
        var inst = skills.getSkill(sk.getRegistryName());
        if (inst.isEmpty()) return say(c, "The player does not have " + typed + " (use grant first).", false);
        int v = SkillAdminRules.mastery(value, sk.getMaxMastery());
        inst.get().setMastery(v); inst.get().markDirty();
        return say(c, "Mastery of " + sk.getRegistryName() + " set to " + v + " (max " + sk.getMaxMastery() + ").", true);
    }

    private static int check(CommandContext<CommandSourceStack> c, ServerPlayer p, String typed) {
        ManasSkill sk = skill(typed);
        if (sk == null) return say(c, "Unknown skill: " + typed, false);
        Skills skills = SkillAPI.getSkillsFrom(p);
        var inst = skills == null ? java.util.Optional.<ManasSkillInstance>empty() : skills.getSkill(sk.getRegistryName());
        String s = sk.getRegistryName() + ": registered; owned=" + inst.isPresent() + (inst.isPresent() ? "; modes=" + inst.get().getModes() + "; mastery=" + inst.get().getMastery() + "/" + sk.getMaxMastery() : "; maxMastery=" + sk.getMaxMastery());
        return say(c, s, true);
    }

    /** Clears every cooldown of the player's skills; returns how many skills were touched. */
    public static int clearCooldowns(ServerPlayer p) {
        var saiyan = com.newuniverse.nusmp.saiyan.SaiyanStore.peek(p);          // the Saiyan moves keep their own waits
        if (saiyan != null) saiyan.clearCooldowns();
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return 0;
        int n = 0;
        for (ManasSkillInstance i : new ArrayList<>(skills.getLearnedSkills())) {
            if (n >= SkillAdminRules.MAX_SKILLS_PER_TICK) break;
            for (int m = 0; m < Math.max(1, i.getModes()); m++) if (i.getCoolDown(m) > 0) { i.setCoolDown(0, m); i.markDirty(); }
            n++;
        }
        return n;
    }

    public static void refill(ServerPlayer p) {
        double max = TensuraBridge.maxMagicule(p), cur = TensuraBridge.magicule(p);
        if (max > cur) TensuraBridge.refundMagicule(p, max - cur);
        var saiyan = com.newuniverse.nusmp.saiyan.SaiyanStore.peek(p);
        if (saiyan != null) saiyan.stamina = com.newuniverse.nusmp.saiyan.SaiyanManager.staminaMax(saiyan);
    }

    private static void onTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.hasPermissions(2) || !SkillAdminRules.due(p.tickCount)) return;
        if (NUGameRules.ADMIN_SKILL_TEST == null || !p.serverLevel().getGameRules().getBoolean(NUGameRules.ADMIN_SKILL_TEST)) return;
        clearCooldowns(p);
        refill(p);
    }
}
