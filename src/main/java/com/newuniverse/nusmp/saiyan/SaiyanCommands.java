package com.newuniverse.nusmp.saiyan;

import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Why: the commands of the Saiyan system (3.63.0), a root command of their own. For everybody: {@code /saiyan status} (your own Battle Power, rank and bonuses in words). For operators (permission 2):
 * {@code race <player> on|off} (make a player a Saiyan, or take the race away), {@code awaken <player>} (skip the meditation), {@code bp <player> set|add <value>} (clamped to the rules), {@code status <player>}.
 * Stage 1 has no other way to become a Saiyan; the questionnaire and the race pool are not touched. 3.65.0 adds, for everybody: {@code forms} (every form, what is unlocked and what is still missing) and
 * {@code form <id>} (choose the form of the toggle key); for operators: {@code unlock <player> <form|all>}, {@code flag <player> <flag>} (the Limit Breaker unlock is the flag {@code limit_breaker}),
 * {@code ultimate <player> goku|none} and {@code zenkai <player>}.
 */
public final class SaiyanCommands {
    private SaiyanCommands() {}

    public static void register(IEventBus bus) { bus.addListener(SaiyanCommands::onRegister); }

    private static final SuggestionProvider<CommandSourceStack> FORM_IDS = (c, b) -> {
        List<String> ids = new ArrayList<>();
        for (SaiyanForms.Form f : SaiyanForms.ALL) ids.add(f.id());
        return SharedSuggestionProvider.suggest(ids, b);
    };

    private static void onRegister(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("saiyan")
                .then(Commands.literal("status").executes(c -> status(c, c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player()).requires(s -> s.hasPermission(2)).executes(c -> status(c, EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("forms").executes(c -> forms(c, c.getSource().getPlayerOrException())))
                .then(Commands.literal("form").then(Commands.argument("id", StringArgumentType.word()).suggests(FORM_IDS)
                        .executes(c -> select(c, c.getSource().getPlayerOrException(), StringArgumentType.getString(c, "id")))))
                .then(Commands.literal("unlock").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word()).suggests(FORM_IDS)
                                .executes(c -> unlock(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"))))))
                .then(Commands.literal("transform").requires(s -> s.hasPermission(2))          // admin: into a form at once (or "base"), without its conditions and wait
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("id", StringArgumentType.word()).suggests(FORM_IDS)
                                .executes(c -> transform(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"))))))
                .then(Commands.literal("flag").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("flag", StringArgumentType.word())
                                .executes(c -> flag(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "flag"))))))
                .then(Commands.literal("ultimate").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("goku").executes(c -> ultimate(c, EntityArgument.getPlayer(c, "player"), true)))
                                .then(Commands.literal("none").executes(c -> ultimate(c, EntityArgument.getPlayer(c, "player"), false)))))
                .then(Commands.literal("zenkai").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> zenkai(c, EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("race").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("on").executes(c -> race(c, EntityArgument.getPlayer(c, "player"), true)))
                                .then(Commands.literal("off").executes(c -> race(c, EntityArgument.getPlayer(c, "player"), false)))))
                .then(Commands.literal("enter").requires(s -> s.hasPermission(2))          // admin: the same way in as the vial and the wish
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> enter(c, EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("tree").requires(s -> s.hasPermission(2))          // admin: put a player on any step of the race tree, or fill the current step's deeds
                        .then(Commands.literal("set").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("step", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(SaiyanTree.ALL.stream().map(SaiyanTree.Node::id), b))
                                .executes(c -> treeSet(c, EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "step"))))))
                        .then(Commands.literal("fill").then(Commands.argument("player", EntityArgument.player()).executes(c -> treeFill(c, EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("ritual").executes(c -> ritual(c, c.getSource().getPlayerOrException())))
                .then(Commands.literal("stage").executes(c -> stage(c, c.getSource().getPlayerOrException()))
                        .then(Commands.argument("player", EntityArgument.player()).requires(s -> s.hasPermission(2))
                                .then(Commands.argument("stage", com.mojang.brigadier.arguments.IntegerArgumentType.integer(SaiyanRaceRules.SAIYAN, SaiyanRaceRules.AUTONOMOUS))
                                        .executes(c -> setStage(c, EntityArgument.getPlayer(c, "player"), com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(c, "stage"))))))
                .then(Commands.literal("prodigy").executes(c -> prodigy(c, c.getSource().getPlayerOrException()))          // the Saiyan Prodigy hub (docs/saiyan_prodigy.md)
                        .then(Commands.literal("grant").requires(s -> s.hasPermission(2))
                                .then(Commands.argument("player", EntityArgument.player()).executes(c -> prodigyGrant(c, EntityArgument.getPlayer(c, "player"))))))
                .then(Commands.literal("blood").executes(c -> blood(c, c.getSource().getPlayerOrException())))             // progress of the Human to Saiyan evolution
                .then(Commands.literal("awaken").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player()).executes(c -> awaken(c, EntityArgument.getPlayer(c, "player")))))
                .then(Commands.literal("bp").requires(s -> s.hasPermission(2))
                        .then(Commands.argument("player", EntityArgument.player())
                                .then(Commands.literal("set").then(Commands.argument("value", DoubleArgumentType.doubleArg(SaiyanRules.START_BP, SaiyanRules.BP_HARD_CAP))
                                        .executes(c -> bp(c, EntityArgument.getPlayer(c, "player"), DoubleArgumentType.getDouble(c, "value"), false))))
                                .then(Commands.literal("add").then(Commands.argument("value", DoubleArgumentType.doubleArg(-SaiyanRules.BP_HARD_CAP, SaiyanRules.BP_HARD_CAP))
                                        .executes(c -> bp(c, EntityArgument.getPlayer(c, "player"), DoubleArgumentType.getDouble(c, "value"), true)))))));
    }

    // ---- Dragon Ball rework: the Super Saiyan God ritual and the race stage
    private static int ritual(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return no(c, "You are not a Saiyan.");
        return SaiyanRitual.start(p, s, SaiyanManager.runOf(p), p.level().getGameTime()) ? say(c, "The ritual begins: " + SaiyanPhaseConfig.ritualHelpers() + " other players must stand in a ring 3 to 7 blocks away and sneak.") : 0;
    }

    private static int stage(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return no(c, "You are not a Saiyan.");
        int st = Math.max(SaiyanRaceRules.SAIYAN, s.raceStage);
        StringBuilder out = new StringBuilder("Race stage " + st + ": " + SaiyanRaceRules.name(st) + (SaiyanPhaseConfig.realRace() ? "" : " (the stages are off on this server: phase.race.realRace)"));
        List<String> missing = SaiyanRaceRules.missing(st, SaiyanPhaseConfig.raceNeed(), new SaiyanRaceRules.Progress(s.battlePower, s.zenkai, s.unlocked, s.flags));
        if (!missing.isEmpty()) out.append(". Next stage needs: ").append(String.join(", ", missing));
        return say(c, out.toString());
    }

    private static int setStage(CommandContext<CommandSourceStack> c, ServerPlayer p, int stage) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return no(c, p.getGameProfile().getName() + " is not a Saiyan.");
        SaiyanRace.set(p, s, stage);
        return say(c, p.getGameProfile().getName() + " is now at race stage " + stage + " (" + SaiyanRaceRules.name(stage) + ").");
    }

    private static int enter(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanTree.Entry e = SaiyanEntry.become(p);
        String text = p.getGameProfile().getName() + ": " + e;
        return e == SaiyanTree.Entry.OK ? say(c, text) : no(c, text);
    }

    private static int treeSet(CommandContext<CommandSourceStack> c, ServerPlayer p, String step) {
        if (SaiyanTree.of(step) == null) return no(c, "No such step: " + step);
        if (!io.github.manasmods.manascore.race.api.RaceAPI.getRaceFrom(p).setRace(SaiyanRaces.get(step), false)) return no(c, "The race could not be set.");          // the race link sets the Saiyan flag
        SaiyanEntry.leaveOldBranch(p, step);
        return say(c, p.getGameProfile().getName() + " is now: " + SaiyanTree.of(step).name());
    }

    private static int treeFill(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        return SaiyanDeeds.fill(p) ? say(c, "Filled the deeds of " + p.getGameProfile().getName() + " (EP and True Hero / Demon Lord are not deeds).") : no(c, "Only a Human or a Saiyan has these deeds.");
    }

    // ---- the Saiyan Prodigy and the Saiyan-blooded evolution
    private static int prodigy(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        if (!SaiyanProdigyHub.enabled()) return no(c, "The Saiyan Prodigy hub is off on this server (prodigy.prodigyHub = false): the old Saiyan keys work as before.");
        boolean has = SaiyanProdigyHub.ownsProdigy(p);
        return say(c, "Saiyan Prodigy: " + (has ? "you have it. Slot it, press its key for the mode, and the mode key to change the mode." : "you do not have it yet (a Saiyan gets it with the blood: /saiyan blood shows the evolution from Human).")
                + " Modes: " + SaiyanProdigyModes.BUNDLE.size() + ".");
    }

    private static int prodigyGrant(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        return SaiyanProdigyHub.grant(p) ? say(c, "Gave the Saiyan Prodigy to " + p.getGameProfile().getName() + ".") : no(c, p.getGameProfile().getName() + " has it already, or it could not be given.");
    }

    private static int blood(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        if (!SaiyanProdigyConfig.bloodEvolution()) return no(c, "The Saiyan-blooded evolution is off on this server (blood.bloodEvolution = false).");
        if (SaiyanStore.isSaiyan(p)) return say(c, "You already have the Saiyan blood.");
        double pr = SaiyanBlood.progress(p);
        if (pr < 0) return no(c, "Only a Human can evolve into a Saiyan-blooded.");
        int[] n = SaiyanBlood.counters(p);
        return say(c, "Saiyan-blooded evolution: " + Math.round(pr) + "% (worthy foes " + n[0] + "/" + SaiyanProdigyConfig.bloodKills() + ", edge-of-death survivals " + n[1] + "/" + SaiyanProdigyConfig.bloodNearDeath()
                + ", existence points " + (int) SaiyanProdigyConfig.bloodEp() + "). At 100% evolve in Tensura's evolution screen.");
    }

    private static int say(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendSuccess(() -> Component.literal(text), false);
        return 1;
    }

    private static int no(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendFailure(Component.literal(text));
        return 0;
    }

    private static int race(CommandContext<CommandSourceStack> c, ServerPlayer p, boolean on) {
        SaiyanState s = SaiyanStore.peek(p);
        if (on == (s != null && s.saiyan)) return no(c, p.getName().getString() + (on ? " is already a Saiyan" : " is not a Saiyan"));
        SaiyanManager.setSaiyan(p, on);
        return say(c, p.getName().getString() + (on ? " is now a Saiyan" : " is no longer a Saiyan (Battle Power is kept)"));
    }

    private static int awaken(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return no(c, p.getName().getString() + " is not a Saiyan");
        if (s.awakened) return no(c, p.getName().getString() + " is already awakened");
        SaiyanManager.awaken(p, s, SaiyanManager.runOf(p));
        return say(c, "Awakened the Ki of " + p.getName().getString());
    }

    private static int bp(CommandContext<CommandSourceStack> c, ServerPlayer p, double v, boolean add) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return no(c, p.getName().getString() + " is not a Saiyan");
        s.setBattlePower(Math.min(SaiyanConfig.maxBp(), add ? s.battlePower + v : v));
        SaiyanManager.markDirty(p);
        return say(c, p.getName().getString() + " now has " + Math.round(s.battlePower) + " Battle Power (" + s.rank().name().toLowerCase(Locale.ROOT) + ")");
    }

    private static int status(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) return say(c, p.getName().getString() + " is not a Saiyan.");
        SaiyanRules.Table t = SaiyanConfig.bonuses(s.battlePower);
        long now = p.level().getGameTime();
        StringBuilder sb = new StringBuilder(p.getName().getString() + ": " + s.rank().name().toLowerCase(Locale.ROOT) + ", Battle Power " + Math.round(s.battlePower)
                + (s.awakened ? ", Ki awakened" : ", Ki not awakened (sneak still)"));
        sb.append("\n Ki ").append(Math.round(SaiyanKi.current(p))).append(" / ").append(Math.round(SaiyanKi.max(p)))
                .append(", stamina ").append(Math.round(Math.max(0.0, s.stamina < 0.0 ? SaiyanManager.staminaMax(s) : s.stamina))).append(" / ").append(Math.round(SaiyanManager.staminaMax(s)));
        sb.append("\n strength +").append(pct(t.strength())).append("%, durability +").append(pct(t.durability())).append("%, speed +").append(pct(t.speed())).append("%, attack speed +").append(pct(t.attackSpeed()))
                .append("%, jump +").append(pct(t.jump())).append("%, knockback resistance ").append(pct(t.knockback())).append("%, combat experience +").append(pct(t.combatXp())).append("%");
        double room = s.roomToday(now, SaiyanConfig.dailyFraction(), SaiyanConfig.dailyFloor());     // also rolls the day over
        sb.append("\n gained today ").append(Math.round(s.bpToday)).append(" of ").append(Math.round(s.bpToday + room));
        sb.append("\n Ki Flight ").append(SaiyanFlight.tier(s).name().toLowerCase(Locale.ROOT)).append(" (").append(s.uses("flight")).append(" s flown), senses ").append(SaiyanSenses.tier(s).name().toLowerCase(Locale.ROOT))
                .append(" (").append(s.uses("sense")).append(" scans), techniques mastered ").append(s.mastered()).append(" / ").append(SaiyanTraining.UNIVERSAL.size());
        sb.append("\n Ultimate: ").append(s.ultimate.isEmpty() ? "none" : s.ultimate).append(", Zenkai ").append(s.zenkai).append(", challenging martial victories ").append(s.hardMartialKills)
                .append(", trial victories ").append(s.trialKills);
        sb.append("\n training: physical ").append(Math.round(s.trained(SaiyanTraining.Cat.PHYSICAL))).append(", Ki ").append(Math.round(s.trained(SaiyanTraining.Cat.KI))).append(", martial ")
                .append(Math.round(s.trained(SaiyanTraining.Cat.MARTIAL))).append(", divine ").append(Math.round(s.trained(SaiyanTraining.Cat.DIVINE)));
        if (s.ultimate.isEmpty() && s.awakened) {
            List<String> need = SaiyanUltimates.missing(SaiyanConfig.gokuNeed(), GokuAbilities.progress(s));
            if (!need.isEmpty()) sb.append("\n Son Goku awakening still needs: ").append(String.join("; ", need));
        }
        return say(c, sb.toString());
    }

    private static SaiyanState saiyanOrSay(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = SaiyanStore.peek(p);
        if (s == null || !s.saiyan) {
            no(c, p.getName().getString() + " is not a Saiyan");
            return null;
        }
        return s;
    }

    private static int forms(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        SaiyanForms.Progress pr = s.progress();
        SaiyanManager.Run r = SaiyanManager.runOf(p);
        StringBuilder sb = new StringBuilder("Forms (Base is always yours; active: " + (r.form.isEmpty() ? "Base" : r.form) + ", selected: " + (s.selectedForm.isEmpty() ? "none" : s.selectedForm) + ")");
        java.util.Set<String> branch = SaiyanRaceLink.branchForms(p);
        for (SaiyanForms.Form f : SaiyanForms.ALL) {
            sb.append("\n ").append(f.id()).append(" - ");
            if (s.unlocked.contains(f.id())) sb.append("unlocked, mastery ").append(pct(s.mastery(f.id()))).append("%");
            else if (!SaiyanTree.unlocks(branch, f.id(), GokuAbilities.isGoku(s), true)) sb.append("locked: not on your branch of the Saiyan tree");
            else if (branch.contains(f.id())) sb.append("yours in a moment");
            else sb.append("locked: ").append(String.join(", ", SaiyanForms.missing(f, SaiyanConfig.formMinBp(f), pr)));
        }
        return say(c, sb.toString());
    }

    private static int select(CommandContext<CommandSourceStack> c, ServerPlayer p, String id) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        SaiyanForms.Form f = SaiyanForms.byId(SaiyanForms.norm(id));
        if (f == null) return no(c, "No such form: " + id);
        if (!s.unlocked.contains(f.id())) return no(c, f.id() + " is not unlocked yet (see /saiyan forms)");
        s.selectedForm = f.id();
        SaiyanManager.markDirty(p);
        return say(c, "Selected " + f.id() + " for the form key");
    }

    private static int transform(CommandContext<CommandSourceStack> c, ServerPlayer p, String id) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        SaiyanManager.Run r = SaiyanManager.runOf(p);
        long now = p.level().getGameTime();
        SaiyanForms.Form f = SaiyanForms.byId(SaiyanForms.norm(id));
        if (f == null && !id.equals("base")) return no(c, "No such form: " + id);
        if (SaiyanFormEngine.active(r) != null) SaiyanFormEngine.deactivate(p, s, r, now, "form_off");
        if (f == null) return say(c, p.getName().getString() + " is in base form");
        s.unlock(f.id());
        s.selectedForm = f.id();
        SaiyanKi.give(p, SaiyanKi.max(p));
        s.stamina = SaiyanManager.staminaMax(s);
        if (!SaiyanFormEngine.activate(p, s, r, f, now, false)) return no(c, p.getName().getString() + " can not take " + f.id() + " (their screen says why)");
        return say(c, p.getName().getString() + " is now " + f.id());
    }

    private static int unlock(CommandContext<CommandSourceStack> c, ServerPlayer p, String id) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        String n = SaiyanForms.norm(id);
        int count = 0;
        if (n.equals("all")) {
            for (SaiyanForms.Form f : SaiyanForms.ALL) if (s.unlock(f.id())) count++;
        } else {
            SaiyanForms.Form f = SaiyanForms.byId(n);
            if (f == null) return no(c, "No such form: " + id);
            if (s.unlock(f.id())) count++;
        }
        SaiyanManager.markDirty(p);
        return say(c, "Unlocked " + count + " form(s) for " + p.getName().getString());
    }

    private static int flag(CommandContext<CommandSourceStack> c, ServerPlayer p, String flag) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        String f = SaiyanForms.norm(flag);
        if (f.isEmpty() || f.length() > 40) return no(c, "A flag is a short word");
        if (!s.grantFlag(f)) return no(c, "Could not add the flag (already there, or the list is full)");
        SaiyanManager.markDirty(p);
        return say(c, "Granted the flag " + f + " to " + p.getName().getString());
    }

    private static int ultimate(CommandContext<CommandSourceStack> c, ServerPlayer p, boolean give) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        if (!give) {
            s.ultimate = "";
            SaiyanManager.markDirty(p);
            return say(c, p.getName().getString() + " holds no Ultimate Skill now");
        }
        if (!SaiyanUltimates.mayTake(s.ultimate)) return no(c, p.getName().getString() + " already holds the Ultimate " + s.ultimate);
        GokuAbilities.awaken(p, s, SaiyanManager.runOf(p), SaiyanUltimates.byId(SaiyanUltimates.GOKU));
        return say(c, "Awakened Son Goku for " + p.getName().getString());
    }

    private static int zenkai(CommandContext<CommandSourceStack> c, ServerPlayer p) {
        SaiyanState s = saiyanOrSay(c, p);
        if (s == null) return 0;
        double gain = SaiyanCombat.grantZenkai(p, s, SaiyanManager.runOf(p), p.level().getGameTime());
        return say(c, "Zenkai for " + p.getName().getString() + ": +" + Math.round(gain) + " Battle Power (" + s.zenkai + " so far)");
    }

    private static long pct(double v) { return Math.round(v * 100.0); }
}
