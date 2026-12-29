package com.newuniverse.nusmp.gacha;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Why (rule 23): admin way to test the Unlimited Gacha without waiting for the day or the cooldown. {@code /multiverse gacha status|rolls <player> <n>|shards <player> <n>|cooldown <player>|reset <player>|show <player> <rarity>} (permission 2).
 * {@code rolls} gives back n of today's rolls, {@code shards} adds Fate Shards (negative takes them), {@code cooldown} clears the roll cooldown, {@code reset} gives all of today's rolls, the cooldown and the pity back. {@code card <player> <card>} adds a card and calls its follower
 * (to look at it), {@code health <player> <percent>} hurts their followers and makes every move ready (to see them heal, eat and fall back), {@code effect <move>} plays one of the approved move effects on the nearest follower of the one who asks (or on that player) without a cast: no damage, no cost. No tick work.
 */
public final class GachaCommand {
    private GachaCommand() {}

    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("gacha").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").then(Commands.argument("player", EntityArgument.player()).executes(GachaCommand::status)))
                .then(Commands.literal("rolls").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("n", IntegerArgumentType.integer(1, 1000)).executes(c -> rolls(c, IntegerArgumentType.getInteger(c, "n"))))))
                .then(Commands.literal("shards").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("n", IntegerArgumentType.integer(-1000000, 1000000)).executes(GachaCommand::shards))))
                .then(Commands.literal("cooldown").then(Commands.argument("player", EntityArgument.player()).executes(GachaCommand::cooldown)))
                .then(Commands.literal("density").then(Commands.argument("value", IntegerArgumentType.integer(0, 6)).executes(GachaCommand::density)))
                .then(Commands.literal("card").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("card", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(GachaCards.ALL.stream().map(GachaCards.Card::id), b)).executes(GachaCommand::card))))
                .then(Commands.literal("trust").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("card", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(GachaCards.ALL.stream().map(GachaCards.Card::id), b)).then(Commands.argument("trust", IntegerArgumentType.integer(0, FollowerTrustRules.MAX)).executes(GachaCommand::trust)))))
                .then(Commands.literal("show").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("rarity", IntegerArgumentType.integer(0, 8)).executes(GachaCommand::show))))
                .then(Commands.literal("health").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("percent", IntegerArgumentType.integer(1, 100)).executes(GachaCommand::health))))
                .then(Commands.literal("effect").then(Commands.argument("move", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(FollowerFx.moves().stream().map(FollowerFx.Move::id), b)).executes(GachaCommand::effect)))
                .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(c -> rolls(c, 100000))));
    }

    private static int status(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaState s = GachaService.adminState(p);
        int today = GachaRules.dayOf(System.currentTimeMillis());
        c.getSource().sendSuccess(() -> Component.literal(p.getName().getString() + ": rolls today " + s.rollsToday(today) + ", Fate Shards " + s.shards() + ", pity UR " + s.pityUr() + " / SUR " + s.pitySur() + ", cards " + s.owned()), false);
        return 1;
    }

    /** Sets how much a follower trusts a player and hands over the skills and armour that go with it (each still only once). */
    private static int trust(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        String card = StringArgumentType.getString(c, "card");
        int trust = IntegerArgumentType.getInteger(c, "trust");
        if (GachaCards.index(card) < 0) { c.getSource().sendFailure(Component.literal("No such card.")); return 0; }
        GachaService.adminState(p).setTrust(card, trust);
        FollowerTrust.settle(p, card);
        c.getSource().sendSuccess(() -> Component.literal(card + " now trusts " + p.getName().getString() + " as " + FollowerTrustRules.NAMES[FollowerTrustRules.level(trust)] + " (" + trust + ")."), true);
        return 1;
    }

    private static int rolls(CommandContext<CommandSourceStack> c, int n) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaState s = GachaService.adminState(p);
        s.refundRolls(GachaRules.dayOf(System.currentTimeMillis()), n);
        if (n >= 100000) { s.clearCooldown(); s.setPity(new int[]{0, 0}); }
        c.getSource().sendSuccess(() -> Component.literal("Gave " + p.getName().getString() + (n >= 100000 ? " a full gacha reset." : " " + n + " rolls back today.")), true);
        return 1;
    }

    private static int shards(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        int n = IntegerArgumentType.getInteger(c, "n");
        GachaService.adminState(p).addShards(n);
        c.getSource().sendSuccess(() -> Component.literal("Fate Shards of " + p.getName().getString() + " changed by " + n + "."), true);
        return 1;
    }

    /** 0 = the place decides (default), 1-6 = every density-aware system uses this one. Sets the game rule animeMultiverseDensityOverride. */
    private static int density(CommandContext<CommandSourceStack> c) {
        int v = IntegerArgumentType.getInteger(c, "value");
        var rule = com.newuniverse.nusmp.NUGameRules.DENSITY_OVERRIDE;
        if (rule != null) c.getSource().getServer().getGameRules().getRule(rule).set(v, c.getSource().getServer());
        c.getSource().sendSuccess(() -> Component.literal(v == 0 ? "Mana density follows the place again." : "Mana density is fixed at " + v + " everywhere."), true);
        return 1;
    }

    private static int cooldown(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaService.adminState(p).clearCooldown();
        c.getSource().sendSuccess(() -> Component.literal("Roll cooldown cleared for " + p.getName().getString() + "."), true);
        return 1;
    }

    private static int card(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        int i = GachaCards.index(StringArgumentType.getString(c, "card"));
        if (i < 0) { c.getSource().sendFailure(Component.literal("There is no such card.")); return 0; }
        if (!GachaService.has(p)) { c.getSource().sendFailure(Component.literal(p.getName().getString() + " needs an Unlimited Gacha skill first; without it the follower leaves at once.")); return 0; }
        GachaCards.Card card = GachaCards.ALL.get(i);
        GachaState s = GachaService.adminState(p);
        if (!s.owns(card.id())) s.add(card.id(), card.rarity());
        s.setRecover(card.id(), 0L);
        boolean out = GachaService.summon(p, i, true);
        c.getSource().sendSuccess(() -> Component.literal(p.getName().getString() + " has the card " + card.name() + (out ? " and its follower is here." : "; the follower could not be called now.")), true);
        return 1;
    }

    /** 7.46.0: plays the roll animation and sounds for one prize of that rarity (0 = E ... 8 = EX) in the menu of the player. Nothing is paid or given. */
    private static int show(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        GachaRules.Rarity r = GachaRules.Rarity.of(IntegerArgumentType.getInteger(c, "rarity"));
        GachaService.show(p, r);
        c.getSource().sendSuccess(() -> Component.literal("Showing " + r + " to " + p.getName().getString() + ": only the animation, nothing is given."), false);
        return 1;
    }

    /** Sets the health of the player's followers, makes all their moves ready and lets them eat at once: to see them heal, eat and fall back. Says what each is doing. */
    private static int health(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = EntityArgument.getPlayer(c, "player");
        int n = IntegerArgumentType.getInteger(c, "percent");
        var all = GachaService.followers(p);
        for (GachaFollowerEntity f : all) {
            String was = f.wits().doing();
            f.setHealth(f.getMaxHealth() * n / 100f);
            f.wits().hungry();
            f.readyAll();
            c.getSource().sendSuccess(() -> Component.literal(f.getName().getString() + " has " + n + "% health and every move ready (it was " + was + ")."), false);
        }
        if (all.isEmpty()) c.getSource().sendFailure(Component.literal(p.getName().getString() + " has no follower out."));
        return all.size();
    }

    private static int effect(CommandContext<CommandSourceStack> c) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer p = c.getSource().getPlayerOrException();
        FollowerFx.Move m = FollowerFx.of(StringArgumentType.getString(c, "move"));
        if (m == null) { c.getSource().sendFailure(Component.literal("There is no such move.")); return 0; }
        LivingEntity caster = GachaService.followers(p).stream().filter(f -> f.level() == p.level() && f.distanceToSqr(p) < 48 * 48).min(Comparator.comparingDouble(f -> f.distanceToSqr(p))).map(f -> (LivingEntity) f).orElse(p);
        Vec3 look = caster.getLookAngle(), flat = new Vec3(look.x, 0, look.z).normalize();
        List<LivingEntity> marks = p.serverLevel().getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(12), e -> e != caster && e != p);
        VfxSpawn.send(p.serverLevel(), FollowerFx.payload(m, caster, look, caster.position().add(flat.scale(8)), m.active() == null ? 8 : Math.max(4, m.active().range()), marks, m.active() == null ? 4f : (float) Math.max(2, m.active().radius())));
        FollowerSounds.play(p.serverLevel(), caster.position(), m.id(), 1.6f);
        if (m.id().equals("wtree_the_tree_still_stands")) FollowerTree.grow(p.serverLevel(), caster, 300);
        c.getSource().sendSuccess(() -> Component.literal("Played " + m.id() + " on " + caster.getName().getString() + "."), false);
        return 1;
    }
}
