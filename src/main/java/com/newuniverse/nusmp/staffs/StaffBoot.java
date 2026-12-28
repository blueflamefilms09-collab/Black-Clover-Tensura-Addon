package com.newuniverse.nusmp.staffs;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;
import java.util.Locale;

/**
 * Why: the one line the mod constructor calls for the staff moves: config, listeners, self-test and the admin command (permission 2):
 * {@code /multiverse staffs reset|souls|cast <player>} and {@code /multiverse staffs show <effect>} (plays one effect in front of you, to look at it).
 */
public final class StaffBoot {
    private StaffBoot() {}

    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, StaffConfig.SPEC, "anime_multiverse/staffs-server.toml");
        StaffMoves.init();
        StaffSelfTests.register();
        NeoForge.EVENT_BUS.addListener(StaffBoot::commands);
    }

    private static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("multiverse").then(Commands.literal("staffs").requires(s -> s.hasPermission(2))
                .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(c -> {
                    ServerPlayer p = EntityArgument.getPlayer(c, "player");
                    StaffMoves.reset(p);
                    p.getInventory().items.forEach(s -> p.getCooldowns().removeCooldown(s.getItem()));
                    return say(c.getSource(), "Staff cooldowns cleared.");
                })))
                .then(Commands.literal("souls").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("count", IntegerArgumentType.integer(0, StaffRules.MAX_SOULS)).executes(c -> {
                    ItemStack s = EntityArgument.getPlayer(c, "player").getMainHandItem();
                    StaffMoves.setSouls(s, IntegerArgumentType.getInteger(c, "count"));
                    return say(c.getSource(), "Souls on the held item: " + StaffMoves.souls(s));
                }))))
                .then(Commands.literal("cast").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("move", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(StaffRules.Move.values()).map(m -> m.id), b)).executes(c -> {
                            ServerPlayer p = EntityArgument.getPlayer(c, "player");
                            StaffRules.Move m = StaffRules.Move.byId(StringArgumentType.getString(c, "move"));
                            if (m == null) return say(c.getSource(), "No such move.");
                            return say(c.getSource(), StaffMoves.cast(p, p.getMainHandItem(), m, true) ? m.label + " cast, free." : m.label + " did nothing.");
                        }))))
                .then(Commands.literal("show").then(Commands.argument("effect", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(StaffFx.Kind.values()).map(k -> k.name().toLowerCase(Locale.ROOT)), b)).executes(c -> {
                            ServerPlayer p = c.getSource().getPlayerOrException();
                            StaffFx.Kind k = Arrays.stream(StaffFx.Kind.values()).filter(v -> v.name().equalsIgnoreCase(StringArgumentType.getString(c, "effect"))).findFirst().orElse(null);
                            if (k == null) return say(c.getSource(), "No such effect.");
                            show(p, k);
                            return 1;
                        })))));
    }

    /** One effect the way its move would send it, 6 blocks ahead. */
    private static void show(ServerPlayer p, StaffFx.Kind k) {
        Vec3 look = p.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 ground = p.position().add(flat.scale(6));
        if (k == StaffFx.Kind.TWILIGHT) com.newuniverse.nusmp.greed.GreedForms.monster(p);      // a held black staff shows its demon arm too
        switch (k) {
            case SPECTRE_RISE, BORG, CAT_FORM, TWILIGHT, PARADOX_SLOW, PARADOX_LOCK, PARADOX_SPEED, PARADOX_STOP, PARADOX_FORK, PARADOX_CLOCK, PARADOX_MISSING ->
                    StaffFx.send(p.serverLevel(), k, ground, ground.add(0, 1.8, 0), 4f);
            case INFIGAR -> StaffFx.send(p.serverLevel(), k, ground, ground.add(0, 1, 0), 2f);        // the move sends the foe's height
            case CHILL, EMBER_BURST, CAT_SPEAK -> StaffFx.send(p.serverLevel(), k, ground, ground.add(0, 1, 0), 4f);
            default -> StaffFx.send(p.serverLevel(), k, StaffFx.hand(p), ground.add(0, 1, 0), k == StaffFx.Kind.EMBER_THROW ? 14f : 1f);
        }
    }

    private static int say(CommandSourceStack s, String text) {
        s.sendSuccess(() -> Component.literal(text), false);
        return 1;
    }
}
