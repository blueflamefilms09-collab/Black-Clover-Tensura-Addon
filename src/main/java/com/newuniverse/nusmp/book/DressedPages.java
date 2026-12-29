package com.newuniverse.nusmp.book;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.aura.Aura;
import com.newuniverse.nusmp.aura.PlayerAuras;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.shadow.ShadowConfig;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: a few guard pages are worn like armour in the story (Ideal Closer, Rhinoceros Armor, Mars's Nemean Armor, Unite Canis x Equus) but only flashed. Their suit
 * ({@code look_pages} of armour_policy.json) now shows for exactly as long as the page's own protection lasts. A look only: no stats, no upkeep, no longer time.
 * A real spell armour ({@link ArmourState}) that is worn stays the one that shows.
 */
final class DressedPages {
    private DressedPages() {}

    /** Persistent data {A layer, S style, U game time it ends}: a relog or a new dimension shows it again for what is left. */
    private static final String KEY = "nusmp_dressed";

    static void wear(ServerPlayer p, ArmourPolicy.Look look, int ticks) {
        if (look == null || ticks <= 0 || !ArmourTimes.dress()) return;
        if (!look.overlay().isEmpty() && ShadowConfig.overlays()) {
            try { ModeArmor.start(p, ModeArmor.Mode.valueOf(look.overlay()), ticks); } catch (NullPointerException noConnection) { /* a stand-in player: the table is already written */ }
        }
        if (look.aura().isEmpty() || ArmourState.held(p) != null) return;
        clear(p);
        CompoundTag t = new CompoundTag();
        t.putString("A", look.aura());
        t.putInt("S", look.style());
        t.putLong("U", p.level().getGameTime() + ticks);
        p.getPersistentData().put(KEY, t);
        sync(p);
    }

    /** Shows what is left of the suit to everyone who sees the player; forgets it when its time is over. */
    static void sync(ServerPlayer p) {
        if (!p.getPersistentData().contains(KEY, 10)) return;
        CompoundTag t = p.getPersistentData().getCompound(KEY);
        long left = t.getLong("U") - p.level().getGameTime();
        if (left > 0) ArmourState.auraSet(p, Aura.valueOf(t.getString("A")), (int) left, t.getInt("S"));
        else p.getPersistentData().remove(KEY);
    }

    static void clear(ServerPlayer p) {
        if (!p.getPersistentData().contains(KEY, 10)) return;
        ArmourState.auraClear(p, Aura.valueOf(p.getPersistentData().getCompound(KEY).getString("A")));
        p.getPersistentData().remove(KEY);
    }

    // ---------------------------------------------------------------- admin: /multiverse armour dress <player> <page> <seconds>
    private static List<String> pages() {
        List<String> l = new ArrayList<>();
        for (ArmourPolicy.Entry e : ArmourPolicy.get().entries().values())
            for (var k : e.lookPages().entrySet()) if (!k.getValue().aura().isEmpty() || !k.getValue().overlay().isEmpty()) l.add(k.getKey());
        return l;
    }

    static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("dress").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("page", StringArgumentType.word())
                .suggests((c, b) -> SharedSuggestionProvider.suggest(pages(), b)).then(Commands.argument("seconds", IntegerArgumentType.integer(1, 600)).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    String page = StringArgumentType.getString(ctx, "page");
                    for (ArmourPolicy.Entry e : ArmourPolicy.get().entries().values())
                        if (e.armourPages().containsKey(page)) {
                            ArmourState.preview(p, e, e.armourPages().get(page), IntegerArgumentType.getInteger(ctx, "seconds") * 20);
                            ctx.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " shows the armour of " + page + " (look only)."), true);
                            return 1;
                        }
                    if (!pages().contains(page)) { ctx.getSource().sendFailure(Component.literal(page + " shows no suit.")); return 0; }
                    for (ArmourPolicy.Entry e : ArmourPolicy.get().entries().values())
                        if (e.lookPages().containsKey(page)) wear(p, e.lookPages().get(page), IntegerArgumentType.getInteger(ctx, "seconds") * 20);
                    ctx.getSource().sendSuccess(() -> Component.literal(p.getGameProfile().getName() + " shows the suit of " + page + " (nothing if a spell armour is worn or dressCanonPages is off)."), true);
                    return 1;
                }))));
    }

    // ---------------------------------------------------------------- self-test
    static Result selfTest(MinecraftServer server) {
        ServerPlayer fp = SelfTests.player(server.overworld(), "dressed_pages", 0.5, 100, 0.5);
        GrimoireBook book = NUSkills.bookFor(MagicType.CORUNDUM);
        ManasSkillInstance i = book.createDefaultInstance();
        long now = server.overworld().getGameTime();
        try {
            for (ArmourPolicy.Entry e : ArmourPolicy.get().entries().values())
                for (ArmourPolicy.Look l : e.lookPages().values()) {                       // a wrong name in the data would throw here, not in a player's cast
                    if (!l.aura().isEmpty()) Aura.valueOf(l.aura());
                    if (!l.overlay().isEmpty()) ModeArmor.Mode.valueOf(l.overlay());
                }
            ArmourState.takeOff(fp);
            clear(fp);
            i.getOrCreateTag().putLong("EmpowerUntil", now + 400);
            ArmourCast.afterCast(fp, book, i, "gem_armour", 1);
            if (fp.getPersistentData().contains(KEY)) return Result.fail("a page that is not worn in the story put a suit on");
            ArmourCast.afterCast(fp, book, i, "ideal_closer", 1);
            if (fp.getPersistentData().getCompound(KEY).getLong("U") != now + 400) return Result.fail("the suit of Ideal Closer does not end with its protection");
            if (ArmourState.held(fp) != null) return Result.fail("the suit of a guard page counts as a spell armour (stats and upkeep)");
            ArmourState.putOn(fp, ArmourPolicy.get().entry("FLAME"), 0, false, 1f);
            if (fp.getPersistentData().contains(KEY)) return Result.fail("two suits are drawn over one another");
            ArmourCast.afterCast(fp, book, i, "ideal_closer", 1);
            if (fp.getPersistentData().contains(KEY)) return Result.fail("a guard page replaced the worn Flame Armour");
        } finally {
            ArmourState.end(fp, ArmourRules.Drop.DEATH);
            clear(fp);
        }
        return Result.ok("Ideal Closer shows its suit for its own 20 seconds and gives way to a worn armour");
    }
}
