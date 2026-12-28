package com.newuniverse.nusmp.blackcat;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.logging.LogUtils;
import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.ManasRaceInstance;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.config.ReincarnationConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the one entry point of the Black Cat line (docs/owner/fran_race/): config, races, deed events, the race menu entry, {@code /blackcat} (operators) and the self-tests.
 */
public final class BlackCat {
    private BlackCat() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final ResourceLocation HUMAN = ResourceLocation.fromNamespaceAndPath("tensura", "human");

    public static void init(IEventBus modBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.CLIENT, BlackCatLook.SPEC, "anime_multiverse/black-cat-client.toml");
        modBus.addListener(BlackCatLook::registerPayloads);
        BlackCatLook.register(NeoForge.EVENT_BUS);
        ConfigRegistry.registerConfig(new BlackCatConfig());          // before the race registry fills: the races read their stats from it
        BlackCatRaces.RACES.register(modBus);
        NeoForge.EVENT_BUS.addListener(BlackCatDeeds::onDamaged);
        NeoForge.EVENT_BUS.addListener(BlackCatDeeds::onDeath);
        BlackCatTraits.register(NeoForge.EVENT_BUS);
        com.newuniverse.nusmp.skill.BlackCatSkills.init();          // before the skill registry opens
        BlackCatAwakening.register(NeoForge.EVENT_BUS);
        BlackCatArts.register(NeoForge.EVENT_BUS);
        NeoForge.EVENT_BUS.addListener(BlackCat::onCommands);
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> syncMenu());
        BlackCatSelfTests.register();
    }

    /** The step whose traits the player has (1 to 3), 0 when not on the line. */
    public static int stepOf(ServerPlayer p) { return BlackCatRules.step(rankOf(p)); }

    /** The player's race of the line, 1 to 6, 0 when not on it. */
    public static int rankOf(net.minecraft.world.entity.LivingEntity p) {
        try {
            return BlackCatRules.rank(RaceAPI.getRaceFrom(p).getRace().map(r -> r.getRaceId().toString()).orElse(null));
        } catch (RuntimeException | LinkageError e) {
            return 0;
        }
    }

    /** The screenshot run ({@code client/debug/ClientShot}): what {@code /blackcat ready} does. */
    /** For the CI recorder: the awakening of the clip before is over. */
    public static void calmForShot(ServerPlayer p) { if (BlackCatAwakening.active(p)) BlackCatAwakening.end(p, false); BlackCatArts.calm(p); }
    public static void readyForShot(ServerPlayer p) { BlackCatAwakening.ready(p); BlackCatArts.ready(p); BlackCatBond.ready(p); }

    /** True when the server forbids this player a grimoire (asked by {@code GrimoireAcceptance}). */
    public static boolean grimoireForbidden(ServerPlayer p) { return !BlackCatConfig.get().allowGrimoire && stepOf(p) > 0; }

    /** For the Beastfolk mixin: adds Black Cat to a Beastfolk's next evolutions while the settings allow it. */
    public static void addEvolution(List<ManasRace> list) {
        BlackCatConfig c = BlackCatConfig.get();
        if (list != null && c.enabled && c.fromBeastfolk && !list.contains(BlackCatRaces.get(1))) list.add(BlackCatRaces.get(1));
    }

    /** Server start: Black Cat is in Tensura's starting-race list while both settings are on, and out of it otherwise. Saved only when it changes. */
    static void syncMenu() {
        try {
            ReincarnationConfig cfg = ConfigRegistry.getConfig(ReincarnationConfig.class);
            if (cfg == null || cfg.Races == null) return;
            String id = BlackCatRaces.id(1).toString();
            boolean want = BlackCatConfig.get().enabled && BlackCatConfig.get().listInRaceMenu;
            if (cfg.Races.startingRaces.contains(id) == want) return;
            List<String> list = new ArrayList<>(cfg.Races.startingRaces);
            if (want) list.add(id); else list.remove(id);
            cfg.Races.startingRaces = list;
            cfg.save();
        } catch (RuntimeException | LinkageError e) {
            LOG.warn("Black Cat: Tensura's race menu list was not changed ({})", e.toString());
        }
    }

    // ---------------------------------------------------------------------------------------------------- commands (operators)
    private static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("blackcat").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").then(Commands.argument("player", EntityArgument.player()).executes(BlackCat::status)))
                .then(Commands.literal("race").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.literal("off").executes(c -> set(c, 0)))
                        .then(Commands.argument("step", IntegerArgumentType.integer(1, BlackCatRules.RANKS)).executes(c -> set(c, IntegerArgumentType.getInteger(c, "step"))))))
                .then(Commands.literal("deed").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("deed", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(List.of("wicked", "kills", "edge"), b))
                                .then(Commands.argument("n", IntegerArgumentType.integer(-1000, 1000)).executes(BlackCat::deed)))))
                .then(Commands.literal("ready").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    BlackCatTraits.ready(EntityArgument.getPlayer(c, "player"));
                    BlackCatAwakening.ready(EntityArgument.getPlayer(c, "player"));
                    BlackCatBond.ready(EntityArgument.getPlayer(c, "player"));
                    BlackCatArts.ready(EntityArgument.getPlayer(c, "player"));
                    return say(c, "Hunter's Nose, Death's Edge, Black Thunder, the race skills and the sword bond are ready again; Storm Charge is full");
                })))
                .then(Commands.literal("reflex").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    var foe = p.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.Mob.class, p.getBoundingBox().inflate(6)).stream().min(java.util.Comparator.comparingDouble(m -> m.distanceToSqr(p)));
                    BlackCatArts.reflexLook(p, foe.map(net.minecraft.world.entity.Entity::position).orElseGet(() -> p.position().add(net.minecraft.world.phys.Vec3.directionFromRotation(0, p.getYRot()).scale(2.2))));
                    return say(c, "The look of a Cat Reflex dodge (no luck, no wait; it protects from nothing)");
                })))
                .then(Commands.literal("bond").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("look", StringArgumentType.word()).suggests((c, b) -> SharedSuggestionProvider.suggest(BOND_LOOKS, b)).executes(c -> {
                            int look = BOND_LOOKS.indexOf(StringArgumentType.getString(c, "look")) + 1;
                            if (look == 0) return no(c, "Use one of " + String.join(", ", BOND_LOOKS));
                            BlackCatBond.show(EntityArgument.getPlayer(c, "player"), look);
                            return say(c, "Only the picture, nothing else happens. Take the Shinso sword in the hand to see it");
                        }))))
                .then(Commands.literal("evolve").then(Commands.argument("player", EntityArgument.player()).executes(BlackCat::evolve))));
    }

    /** The pictures of the sword bond, in the order of {@link BlackCatBond#MEET} and on. */
    private static final List<String> BOND_LOOKS = List.of("take", "twin", "cross", "armour", "blow", "moon", "blade");

    private static int say(CommandContext<CommandSourceStack> c, String s) {
        c.getSource().sendSuccess(() -> Component.literal(s), true);
        return 1;
    }

    private static int no(CommandContext<CommandSourceStack> c, String s) {
        c.getSource().sendFailure(Component.literal(s));
        return 0;
    }

    private static int status(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        ManasRaceInstance r = RaceAPI.getRaceFrom(p).getRace().orElse(null);
        int step = rankOf(p);
        if (step == 0 || r == null) return say(c, p.getGameProfile().getName() + " is not on the Black Cat line");
        var t = r.getOrCreateTag();
        return say(c, p.getGameProfile().getName() + ": " + step + " of " + BlackCatRules.RANKS + (" " + BlackCatRules.IDS[step - 1]) + (BlackCatBond.active(p) ? ", sword bond on" : "") + ", kills " + t.getInt(BlackCatDeeds.KILLS) + ", wicked " + t.getInt(BlackCatDeeds.WICKED) + ", edge " + t.getInt(BlackCatDeeds.EDGE));
    }

    private static int set(CommandContext<CommandSourceStack> c, int step) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        if (step == 0) {
            if (stepOf(p) == 0) return no(c, "Not on the Black Cat line");
            RaceAPI.getRaceFrom(p).setRace(HUMAN, false);
            return say(c, p.getGameProfile().getName() + " is Human now");
        }
        if (!BlackCatConfig.get().enabled) return no(c, "The Black Cat line is turned off (config anime_multiverse/black_cat_race)");
        if (!RaceAPI.getRaceFrom(p).setRace(BlackCatRaces.get(step), false)) return no(c, "Tensura refused the race change");
        return say(c, p.getGameProfile().getName() + " is now " + step + " of " + BlackCatRules.RANKS);
    }

    private static int deed(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        int n = IntegerArgumentType.getInteger(c, "n");
        boolean ok = switch (StringArgumentType.getString(c, "deed")) {
            case "kills" -> BlackCatDeeds.count(p, 1, BlackCatDeeds.KILLS, n, -1L);
            case "wicked" -> BlackCatDeeds.count(p, 1, BlackCatDeeds.WICKED, n, -1L);
            case "edge" -> BlackCatDeeds.count(p, 2, BlackCatDeeds.EDGE, n, -1L);
            default -> false;
        };
        return ok ? say(c, "Counted") : no(c, "Use kills or wicked on a Black or Shadow Cat, edge on a Black or Storm Tiger");
    }

    /** Moves the player one step up, skipping every need. */
    private static int evolve(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        int step = rankOf(EntityArgument.getPlayer(c, "player"));
        if (step == 0 || step == BlackCatRules.RANKS) return no(c, step > 0 ? "Already the last step" : "Not on the Black Cat line");
        return set(c, step + 1);
    }
}
