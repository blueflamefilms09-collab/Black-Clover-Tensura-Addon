package com.newuniverse.nusmp.skill;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUConfig;
import com.newuniverse.nusmp.skill.rules.DbRules;
import com.newuniverse.nusmp.skill.rules.DbRules.Spec;
import io.github.manasmods.manascore.skill.api.ManasSkill;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.manascore.skill.api.Skills;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.storage.ep.IExistence;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 3.56.0: the 15 Dragon Ball skill pairs (a Unique that evolves into an Ultimate, {@link DbSkill}): registration, the evolution check and the admin command. The evolution is the same rule as
 * {@link SkillEvolution} (a MASTERED Unique plus the server's minimum EP), run from the same 5-second player check; the table is kept apart so the older evolution table stays exactly as it was.
 * Obtain: {@code /multiverse dragonball give <player> <id> [unique|ultimate]} (permission 2), or {@code /tensura edit <player> ability grant anime_multiverse:<id>_unique}.
 */
public final class DbSkills {
    private DbSkills() {}

    public static final Map<String, DeferredHolder<ManasSkill, DbSkill>> UNIQUE = new LinkedHashMap<>();
    public static final Map<String, DeferredHolder<ManasSkill, DbSkill>> ULTIMATE = new LinkedHashMap<>();

    /** Registers the 30 skills; called once from {@link NUSkills}. Returns how many. */
    static int registerAll(DeferredRegister<ManasSkill> reg) {
        for (Spec s : DbRules.SPECS) {
            UNIQUE.put(s.id(), reg.register(s.uniqueId(), () -> new DbSkill(s, false)));
            ULTIMATE.put(s.id(), reg.register(s.id(), () -> new DbSkill(s, true)));
        }
        return UNIQUE.size() + ULTIMATE.size();
    }

    /** The 30 holders (Uniques first, then Ultimates), for the Saiyan Prodigy's migration and arts (a copy, read only). */
    public static List<DeferredHolder<ManasSkill, DbSkill>> allHolders() {
        List<DeferredHolder<ManasSkill, DbSkill>> all = new java.util.ArrayList<>(UNIQUE.values());
        all.addAll(ULTIMATE.values());
        return all;
    }

    /** Dragon Ball rework phase 1: the old skills are removed unless the server sets {@code dragonBallLegacySkills = true}. Removed = not offered, not evolved, not usable, taken from players at login. */
    public static boolean legacy() { return NUConfig.DB_LEGACY_SKILLS.get() || NUConfig.DB_CHARACTER_SKILLS.get(); }

    /** The old skills may be used: not removed ({@link #legacy()}) and not switched off ({@code dragonBallEnabled}). */
    public static boolean active() { return NUConfig.DB_ENABLED.get() && legacy(); }

    /** Login, once per player: while the skills are removed, any of the 30 ids the player still owns is forgotten (30 map lookups, no tick work, nothing sent unless something was taken). */
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || legacy()) return;
        if (com.newuniverse.nusmp.saiyan.SaiyanProdigyHub.enabled()) return;      // the Saiyan Prodigy hub keeps what a player owns (rule 2): the old ids stay owned, inert, and feed the Prodigy's arts
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return;
        int taken = 0;
        for (Map<String, DeferredHolder<ManasSkill, DbSkill>> table : List.of(UNIQUE, ULTIMATE))
            for (DeferredHolder<ManasSkill, DbSkill> h : table.values()) {
                try {
                    if (skills.getSkill(h.getId()).isEmpty()) continue;
                    skills.forgetSkill(h.getId());
                    taken++;
                } catch (RuntimeException ignored) { /* a skill that cannot be forgotten now is refused by active() anyway */ }
            }
        if (taken > 0) p.displayClientMessage(Component.literal("The old Dragon Ball skills were removed (" + taken + ").").withStyle(ChatFormatting.GRAY), false);
    }

    /** The evolution check of one player (the caller runs it every 5 seconds); at most one evolution per call. */
    static boolean evolve(ServerPlayer player, Skills skills) {
        if (!active()) return false;
        for (Spec s : DbRules.SPECS) {
            ManasSkill base = UNIQUE.get(s.id()).get(), ult = ULTIMATE.get(s.id()).get();
            Optional<ManasSkillInstance> owned = skills.getSkill(base.getRegistryName());
            if (owned.isEmpty() || !owned.get().isMastered(player) || skills.getSkill(ult.getRegistryName()).isPresent()) continue;
            double need = NUConfig.EVOLUTION_MIN_EP.get();
            IExistence ex = TensuraStorages.getExistenceFrom(player);
            if (need > 0 && (ex == null || ex.getEP() < need)) continue;
            if (SkillEvolution.evolve(player, skills, owned.get(), ult)) return true;
        }
        return false;
    }

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("dragonball").requires(c -> c.hasPermission(2) && legacy())   // hidden while removed; read lazily, the server config is not loaded when commands are built
                .then(Commands.literal("give").then(Commands.argument("player", EntityArgument.player())
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(DbRules.SPECS.stream().map(Spec::id), b))
                                .executes(c -> give(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"), false))
                                .then(Commands.literal("unique").executes(c -> give(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"), false)))
                                .then(Commands.literal("ultimate").executes(c -> give(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"), true))))))
                .then(Commands.literal("drop").then(Commands.argument("player", EntityArgument.player())
                        .executes(c -> adminDrop(c.getSource(), EntityArgument.getPlayer(c, "player"), null))
                        .then(Commands.argument("id", StringArgumentType.word())
                                .suggests((c, b) -> SharedSuggestionProvider.suggest(DbRules.SPECS.stream().map(Spec::id), b))
                                .executes(c -> adminDrop(c.getSource(), EntityArgument.getPlayer(c, "player"), StringArgumentType.getString(c, "id"))))))
                .then(Commands.literal("list").executes(c -> {
                    c.getSource().sendSuccess(() -> Component.literal(String.join(", ", DbRules.SPECS.stream().map(Spec::id).toList())), false);
                    return DbRules.SPECS.size();
                }));
    }


    // ---------------------------------------------------------------- CC Goku drops (server side, bounded: 1 roll per player per kill, at most 16 players)
    /** The players who get a roll when a boss dies at {@code pos}: alive, within 80 blocks, at most {@link #MAX_DROP_PLAYERS}. */
    public static final int MAX_DROP_PLAYERS = 16;

    /** One roll for one player: {@code percent} chance to learn the Unique form of one random character skill the player does not own yet. Returns the skill id given, or null. */
    public static String rollDrop(ServerPlayer p, int percent, net.minecraft.util.RandomSource rng) {
        if (!active() || percent <= 0 || rng.nextInt(100) >= Math.min(100, percent)) return null;
        return dropRandom(p, rng);
    }

    /** Gives a random unowned character skill (Unique form) without rolling; used by the roll and by the admin command. Null when the player owns all 15 (or cannot learn). */
    public static String dropRandom(ServerPlayer p, net.minecraft.util.RandomSource rng) {
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills == null) return null;
        List<Spec> free = new java.util.ArrayList<>();
        for (Spec s : DbRules.SPECS) if (skills.getSkill(UNIQUE.get(s.id()).getId()).isEmpty() && skills.getSkill(ULTIMATE.get(s.id()).getId()).isEmpty()) free.add(s);
        if (free.isEmpty()) return null;
        Spec s = free.get(rng.nextInt(free.size()));
        return grantUnique(p, skills, s) ? s.id() : null;
    }

    private static boolean grantUnique(ServerPlayer p, Skills skills, Spec s) {
        DeferredHolder<ManasSkill, DbSkill> h = UNIQUE.get(s.id());
        boolean ok = skills.learnSkill(h.get().createDefaultInstance(), Component.literal("The Saiyan's battle has taught you: " + h.get().getName().getString() + ".").withStyle(ChatFormatting.GOLD));
        if (ok) com.newuniverse.nusmp.quests.NusmpEvents.fire(p, "db.skill", s.id());                // the Dragon Ball tab advancements
        return ok;
    }

    /** CC Goku died at {@code pos}: one roll for every nearby player. Returns how many learned a skill. */
    public static int onGokuBeaten(net.minecraft.server.level.ServerLevel level, net.minecraft.world.phys.Vec3 pos) {
        int percent = level.getGameRules().getInt(com.newuniverse.nusmp.NUGameRules.GOKU_SKILL_DROP_PERCENT);
        int given = 0, seen = 0;
        for (ServerPlayer p : level.players()) {
            if (!p.isAlive() || p.isSpectator() || p.distanceToSqr(pos) > 80.0 * 80.0) continue;
            if (++seen > MAX_DROP_PLAYERS) break;
            if (rollDrop(p, percent, p.getRandom()) != null) given++;
        }
        return given;
    }

    private static int adminDrop(CommandSourceStack src, ServerPlayer p, String id) {
        if (!legacy()) { src.sendFailure(Component.literal("The Dragon Ball character skills are off on this server (dragonBallCharacterSkills).")); return 0; }
        String got;
        if (id == null) got = dropRandom(p, p.getRandom());
        else {
            Spec s = DbRules.spec(id);
            Skills skills = SkillAPI.getSkillsFrom(p);
            if (s == null || !UNIQUE.containsKey(s.id()) || skills == null) { src.sendFailure(Component.literal("Unknown Dragon Ball skill '" + id + "'.")); return 0; }
            got = skills.getSkill(UNIQUE.get(s.id()).getId()).isPresent() ? null : (grantUnique(p, skills, s) ? s.id() : null);
        }
        if (got == null) { src.sendFailure(Component.literal("Nothing dropped (already owned or not allowed).")); return 0; }
        String name = got;
        src.sendSuccess(() -> Component.literal("Dropped " + name + " to " + p.getName().getString() + "."), true);
        return 1;
    }

    private static int give(CommandSourceStack src, ServerPlayer p, String id, boolean ultimate) {
        if (!legacy()) { src.sendFailure(Component.literal("The old Dragon Ball skills are removed on this server (dragonBallLegacySkills = false).")); return 0; }
        Spec s = DbRules.spec(id);
        if (s == null || !UNIQUE.containsKey(s.id())) { src.sendFailure(Component.literal("Unknown Dragon Ball skill '" + id + "'. Use /multiverse dragonball list.")); return 0; }
        DeferredHolder<ManasSkill, DbSkill> h = (ultimate ? ULTIMATE : UNIQUE).get(s.id());
        Skills skills = SkillAPI.getSkillsFrom(p);
        if (skills.getSkill(h.getId()).isPresent()) { src.sendFailure(Component.literal(p.getName().getString() + " already has it.")); return 0; }
        boolean ok = skills.learnSkill(h.get().createDefaultInstance(), Component.literal("You are granted " + h.get().getName().getString() + ".").withStyle(ChatFormatting.GOLD));
        if (!ok) { src.sendFailure(Component.literal("Could not give it.")); return 0; }
        src.sendSuccess(() -> Component.literal("Gave " + h.get().getName().getString() + " to " + p.getName().getString() + "."), true);
        return 1;
    }
}
