package com.newuniverse.nusmp.spirithold;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.book.SpiritSlots;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.spirithold.SpiritHoldRules.Spirit;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Why (owner): a spirit can also be won by luck: a cleared dungeon may leave a scroll that binds one of the four, not always the one you need. Items, the one drop, admin commands, wiring. */
public final class SpiritScrolls {
    private SpiritScrolls() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);
    private static final Map<Spirit, DeferredItem<SpiritScrollItem>> SCROLLS = new EnumMap<>(Spirit.class);
    static {
        for (Spirit s : Spirit.values()) SCROLLS.put(s, ITEMS.register(s.scrollId(), () -> new SpiritScrollItem(s)));
    }

    public static void init(IEventBus modBus, ModContainer container) {
        ITEMS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, SpiritHoldConfig.SPEC, "anime_multiverse/spirits-server.toml");
        NeoForge.EVENT_BUS.addListener(SpiritHold::onPlayerTick);
        SelfTests.register("spirithold.rules", SpiritHoldSelfTests::pages);
        SelfTests.register("spirithold.gate", SpiritHoldSelfTests::gate);
    }

    public static ItemStack stack(Spirit s) { return new ItemStack(SCROLLS.get(s).get()); }

    /** The creative tab's entries. */
    public static List<ItemStack> creativeStacks() {
        List<ItemStack> l = new ArrayList<>();
        for (Spirit s : Spirit.values()) l.add(stack(s));
        return l;
    }

    // ---------------------------------------------------------------- the drop
    /** A dungeon was cleared here (called once, by the altar that ends the boss fight): one roll for the whole party. Returns what fell, or null. */
    public static Spirit onCleared(ServerLevel sl, BlockPos altar) { return drop(sl, altar, sl.random.nextDouble()); }

    private static Spirit drop(ServerLevel sl, BlockPos at, double roll) {
        Spirit s = SpiritHoldRules.drop(roll, SpiritHoldConfig.chance(), sl.random.nextInt(Spirit.values().length));
        if (s == null) return null;
        ItemEntity e = new ItemEntity(sl, at.getX() + 0.5, at.getY() + 1.6, at.getZ() + 0.5, stack(s));
        e.setGlowingTag(true);
        e.setUnlimitedLifetime();                                        // one per 10 clears: it must not vanish while the party still fights over the rest
        sl.addFreshEntity(e);
        Component line = Component.translatableWithFallback("message.anime_multiverse.spirit_hold.dropped", "Something was left behind in the silence: the %s.", stack(s).getHoverName()).withStyle(ChatFormatting.AQUA);
        for (ServerPlayer p : sl.players()) if (p.blockPosition().closerThan(at, 48)) p.sendSystemMessage(line);
        return s;
    }

    // ---------------------------------------------------------------- admin: /multiverse spirit holders | scroll | take | droproll
    public static void addTo(LiteralArgumentBuilder<CommandSourceStack> spirit) {
        spirit.then(Commands.literal("holders").requires(SpiritScrolls::admin).executes(ctx -> {
            CommandSourceStack src = ctx.getSource();
            for (Spirit s : Spirit.values()) {
                UUID owner = SpiritSlots.get(src.getServer()).owner(s.title);
                String who = owner == null ? "free" : src.getServer().getProfileCache() == null ? owner.toString()
                        : src.getServer().getProfileCache().get(owner).map(g -> g.getName()).orElse(owner.toString());
                StringBuilder open = new StringBuilder();
                for (ServerPlayer p : src.getServer().getPlayerList().getPlayers())
                    if (!p.getUUID().equals(owner) && SpiritHold.held(p, s)) open.append(open.length() == 0 ? "" : ", ").append(p.getGameProfile().getName());
                say(src, s.title + ": " + who + (open.length() == 0 ? "" : " (not claimed, but answers online: " + open + ")"));
            }
            return 1;
        }));
        spirit.then(Commands.literal("scroll").requires(SpiritScrolls::admin).then(Commands.argument("player", EntityArgument.player()).then(type().executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            Spirit s = SpiritHoldRules.byName(StringArgumentType.getString(ctx, "type"));
            if (s == null) return unknown(ctx.getSource());
            ItemStack stack = stack(s);
            if (!p.getInventory().add(stack)) p.drop(stack, false);
            return say(ctx.getSource(), p.getGameProfile().getName() + " received the scroll of " + s.title + ".");
        }))));
        spirit.then(Commands.literal("take").requires(SpiritScrolls::admin).then(Commands.argument("player", EntityArgument.player()).then(type().executes(ctx -> {
            ServerPlayer p = EntityArgument.getPlayer(ctx, "player");
            Spirit s = SpiritHoldRules.byName(StringArgumentType.getString(ctx, "type"));
            if (s == null) return unknown(ctx.getSource());
            return say(ctx.getSource(), p.getGameProfile().getName() + (SpiritHold.take(p, s) ? " lost " + s.title + "; its pages are shut." : " does not hold " + s.title + "."));
        }))));
        spirit.then(Commands.literal("droproll").requires(SpiritScrolls::admin)
                .executes(ctx -> dropRoll(ctx.getSource(), false))
                .then(Commands.literal("force").executes(ctx -> dropRoll(ctx.getSource(), true))));
    }

    private static int dropRoll(CommandSourceStack src, boolean force) {
        ServerLevel sl = src.getLevel();
        Spirit s = drop(sl, BlockPos.containing(src.getPosition()), force ? -1 : sl.random.nextDouble());
        return say(src, "Cleared-dungeon roll (" + Math.round(SpiritHoldConfig.chance() * 100) + "%" + (force ? ", forced" : "") + "): " + (s == null ? "nothing." : "the scroll of " + s.title + "."));
    }

    private static RequiredArgumentBuilder<CommandSourceStack, String> type() {
        return Commands.argument("type", StringArgumentType.word()).suggests((c, b) -> { for (Spirit s : Spirit.values()) b.suggest(s.title.toLowerCase(java.util.Locale.ROOT)); return b.buildFuture(); });
    }

    private static boolean admin(CommandSourceStack s) { return s.hasPermission(2); }

    private static int unknown(CommandSourceStack src) {
        src.sendFailure(Component.literal("Unknown spirit (Salamander, Undine, Sylph or Gnome)."));
        return 0;
    }

    private static int say(CommandSourceStack src, String line) {
        src.sendSuccess(() -> Component.literal(line), true);
        return 1;
    }
}
