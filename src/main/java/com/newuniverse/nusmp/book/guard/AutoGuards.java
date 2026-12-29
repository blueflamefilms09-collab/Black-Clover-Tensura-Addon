package com.newuniverse.nusmp.book.guard;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.blackclover.GrimoirePages;
import com.newuniverse.nusmp.book.ArmourPolicy;
import com.newuniverse.nusmp.book.ArmourState;
import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

import java.util.Map;
import java.util.Optional;

/**
 * Why (owner): a mastered guard spell has an even chance to go up by itself, also when it is not in the slot; before that it works only when it is cast. Asked from the damage event of a player with a
 * grimoire, never per tick: one roll per attack, then a pause ({@link AutoGuardRules}). A guard that goes up is a normal cast (mana, cooldown, mastery, looks), so the cooldown keeps it from chaining.
 */
public final class AutoGuards {
    private AutoGuards() {}

    /** Persistent data: the game time of the next possible roll; and "an admin forces the next one". */
    private static final String NEXT = "nusmp_autoguard_next", FORCE = "nusmp_autoguard_force";

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;
    private static final ModConfigSpec.DoubleValue CHANCE, THRESHOLD;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("autoGuard");
        ENABLED = b.comment("A mastered guard spell can go up by itself when a hit is about to land. false = the old way: a guard works only when it is cast.").define("enabled", true);
        CHANCE = b.comment("The chance per attack that it does.").defineInRange("chance", AutoGuardRules.CHANCE, 0.0, 1.0);
        THRESHOLD = b.comment("The share of the grimoire's mastery from which on it can.").defineInRange("masteryNeeded", AutoGuardRules.THRESHOLD, 0.0, 1.0);
        b.pop();
        SPEC = b.build();
    }

    private static boolean enabled() { try { return ENABLED.get(); } catch (IllegalStateException notLoaded) { return true; } }
    private static double chance() { try { return CHANCE.get(); } catch (IllegalStateException notLoaded) { return AutoGuardRules.CHANCE; } }
    private static double threshold() { try { return THRESHOLD.get(); } catch (IllegalStateException notLoaded) { return AutoGuardRules.THRESHOLD; } }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/autoguard-server.toml");
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, AutoGuards::onIncoming);      // before the guards' own damage hooks, so the guard already counts for this blow
        SelfTests.register("autoguard.list", AutoGuards::selfTest);
    }

    // ---------------------------------------------------------------- the roll
    private static void onIncoming(LivingIncomingDamageEvent e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || e.getAmount() <= 0f || !enabled()) return;
        DamageSource source = e.getSource();
        if (!(source.getEntity() instanceof LivingEntity foe) || foe == p || foe.isAlliedTo(p) || p.isCreative() || p.isSpectator() || p.invulnerableTime > 10) return;
        boolean forced = p.getPersistentData().getBoolean(FORCE);
        long now = p.level().getGameTime();
        if (!forced && !AutoGuardRules.mayRoll(now, p.getPersistentData().getLong(NEXT))) return;
        boolean shot = source.getDirectEntity() instanceof Projectile;
        Pick pick = ready(p, shot);
        if (pick == null) return;
        p.getPersistentData().putLong(NEXT, now + AutoGuardRules.PAUSE_TICKS);      // before the cast: what the guard itself sets off can not roll again
        p.getPersistentData().remove(FORCE);
        if (!forced && p.getRandom().nextDouble() >= chance()) return;
        if (raise(p, pick) && shot && pick.kind == AutoGuardRules.Kind.SHOTS) e.setCanceled(true);
    }

    private record Pick(ManasSkillInstance instance, GrimoireBook book, int mode, AutoGuardRules.Kind kind) {}

    /** The guard this player could cast now, or null: the page is theirs and open, the grimoire is mastered and out, not silenced or sealed, no cooldown, enough magicule. */
    private static Pick ready(ServerPlayer p, boolean shot) {
        Optional<ManasSkillInstance> held = GrimoirePages.grimoireOf(p);
        if (held.isEmpty() || !(held.get().getSkill() instanceof GrimoireBook book)) return null;
        ManasSkillInstance i = held.get();
        Map<String, AutoGuardRules.Kind> guards = AutoGuardRules.of(book.getRegistryName().getPath());
        if (guards.isEmpty() || !AutoGuardRules.mastered(book.masteryFrac(i), threshold()) || silenced(p)) return null;
        var energy = TensuraStorages.getExistenceFrom(p);
        if (energy == null) return null;
        Pick best = null;
        for (int m = 0; m < book.familyCount(); m++) {
            BookPage page = book.page(m);
            AutoGuardRules.Kind kind = page == null ? null : guards.get(page.id());
            if (kind == null || !AutoGuardRules.better(kind, best == null ? null : best.kind, shot)) continue;
            if (!book.chargeReady(i, p, m) || energy.getMagicule() < book.getMagiculeCost(p, i, m)) continue;
            if (ArmourPolicy.get().forCast(book.magicNow().name(), page.id()) == ArmourPolicy.Instruction.ARMOUR && ArmourState.held(p) != null) continue;      // casting a worn armour's page would take it off
            best = new Pick(i, book, m, kind);
        }
        return best;
    }

    private static boolean silenced(ServerPlayer p) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(ResourceLocation.fromNamespaceAndPath("tensura", "silence")).map(p::hasEffect).orElse(false);
    }

    /** Casts the guard the normal way. True when it really went up (its cooldown runs). */
    private static boolean raise(ServerPlayer p, Pick pick) {
        pick.book.castFromStyle(pick.instance, p, pick.mode);
        if (!pick.instance.onCoolDown(pick.mode)) return false;
        p.displayClientMessage(Component.translatableWithFallback("message.anime_multiverse.autoguard.up", "%s goes up by itself!", pick.book.page(pick.mode).name()).withStyle(ChatFormatting.AQUA), true);
        return true;
    }

    // ---------------------------------------------------------------- the description
    /** The page's text, and for a guard page the line that says what mastery changes, with this player's own mastery. The one builder for every screen and message (server and client). */
    public static Component describe(Player p, String key) {
        MutableComponent text = Component.translatable(key);
        Component shut = com.newuniverse.nusmp.spirithold.SpiritHold.line(p, key);
        if (shut != null) return shut.copy().append(" ").append(text);      // a spirit's page without the spirit: first how to get it
        Component blade = com.newuniverse.nusmp.book.BladeNeeds.line(p, key);
        if (blade != null) text = Component.empty().append(blade).append(" ").append(text);
        Component worn = com.newuniverse.nusmp.book.ArmourTimes.line(p, key);
        if (worn != null) text.append(" ").append(worn);
        Component works = com.newuniverse.nusmp.book.MagicWork.line(key);
        if (works != null) text.append(" ").append(works);
        Component union = com.newuniverse.nusmp.book.AstaUnion.line(p, key);
        if (union != null) text.append(" ").append(union);
        String path = AutoGuardRules.bookOfKey(key);
        if (path == null || p == null || !enabled()) return text;
        ManasSkillInstance i = SkillAPI.getSkillsFrom(p).getSkill(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, path)).orElse(null);
        double mastery = i != null && i.getSkill() instanceof GrimoireBook book ? book.masteryFrac(i) : 0;
        return text.append(" ").append(Component.translatableWithFallback("anime_multiverse.autoguard.line",
                "Your mastery: %3$s%%. From %1$s%% on this guard has a %2$s%% chance to go up by itself when a blow or a hostile spell is about to land on you, even out of your slot, for its normal mana and recharge. Below that it works only when you cast it.",
                percent(threshold()), percent(chance()), percent(mastery)));
    }

    private static int percent(double share) { return (int) Math.floor(share * 100 + 1e-6); }

    // ---------------------------------------------------------------- admin
    /** {@code /multiverse autoguard force|test <player>} (permission 2). */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("autoguard").requires(s -> s.hasPermission(2))
                .then(Commands.literal("force").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    p.getPersistentData().putBoolean(FORCE, true);
                    return say(ctx.getSource(), p, "the next hit from a foe raises a ready guard for sure.");
                })))
                .then(Commands.literal("test").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> {
                    ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
                    Pick pick = ready(p, true);
                    if (pick == null) return say(ctx.getSource(), p, "no guard can go up now (needs: a mastered grimoire that is summoned, an open guard page off cooldown, enough mana, no silence or seal).");
                    String name = pick.book.page(pick.mode).name();
                    return say(ctx.getSource(), p, name + (raise(p, pick) ? " went up." : " could not be cast."));
                })));
    }

    private static int say(CommandSourceStack s, ServerPlayer p, String line) {
        s.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": " + line), true);
        return 1;
    }

    // ---------------------------------------------------------------- self-test
    /** Every page of the list exists in its book, costs mana and has a cooldown (without one it could go up again and again). */
    private static Result selfTest(MinecraftServer server) {
        int n = 0;
        for (var e : AutoGuardRules.all().entrySet()) {
            GrimoireBook book = null;
            for (var id : NUSkills.allGrimoireSkillIds())
                if (id.getPath().equals(e.getKey()) && SkillAPI.getSkillRegistry().get(id) instanceof GrimoireBook b) book = b;
            if (book == null) return Result.fail("no book " + e.getKey());
            for (String id : e.getValue().keySet()) {
                BookPage page = null;
                for (int m = 0; m < book.familyCount(); m++) if (book.page(m).id().equals(id)) page = book.page(m);
                if (page == null) return Result.fail(e.getKey() + " has no page " + id);
                if (page.cooldown() <= 0 || page.costPercent() <= 0) return Result.fail(id + " is free or has no cooldown");
                n++;
            }
        }
        return n == 0 ? Result.fail("the list is empty") : Result.ok(n + " guard pages");
    }
}
