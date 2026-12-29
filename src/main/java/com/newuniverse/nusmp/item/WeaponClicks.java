package com.newuniverse.nusmp.item;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.blackclover.GrimoireItem;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Why: right click and sneak + right click of the magic weapons went missing or fired twice (docs/owner/grimoires/weapon_clicks.md). Three causes, answered here for every {@link MagicWeaponItem}:
 * the main hand gave its click to an owned grimoire in the off hand, which does nothing with it; the item cooldown of the first technique made the game drop the sneak click before the
 * weapon saw it; and the client passed every click on to the off hand as well. Cooldown lengths are unchanged. Cost: nothing per tick, one small packet per technique (as before).
 */
public final class WeaponClicks {
    private WeaponClicks() {}

    private static final String K_READY = "nusmp_weapon_use_", K_ANSWERED = "nusmp_weapon_answered";
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue FIXED;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("weaponClicks");
        FIXED = b.comment("Right click and sneak + right click of the magic weapons always reach the weapon: also with a grimoire in the off hand, also while the other technique recharges, also right after a swing.",
                "false = the old way.").define("reliable", true);
        b.pop();
        SPEC = b.build();
    }

    public static boolean on() { try { return FIXED.get(); } catch (IllegalStateException notLoaded) { return true; } }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/weapon-clicks-server.toml");
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, WeaponClicks::offHand);
        SelfTests.register("weaponclick.rules", WeaponClicks::selfTest);
    }

    /** Whether the item class has a right click of its own. */
    private static final ClassValue<Boolean> HAS_USE = new ClassValue<>() {
        @Override protected Boolean computeValue(Class<?> c) {
            try { return c.getMethod("use", Level.class, Player.class, InteractionHand.class).getDeclaringClass() != Item.class; } catch (NoSuchMethodException | LinkageError e) { return true; }
        }
    };

    /** Does this off-hand item do anything with a right click? */
    public static boolean answers(ItemStack off) {
        if (off.getItem() instanceof GrimoireItem) return !GrimoireItem.data(off).hasUUID("Owner");
        return off.has(DataComponents.FOOD) || HAS_USE.get(off.getItem().getClass());
    }

    /** Both sides: does the click stop at this weapon? */
    static boolean mainKeeps(Player p, InteractionHand hand, MagicWeaponItem.Kind kind) {
        boolean second = WeaponArts.alt(kind) != null || kind == MagicWeaponItem.Kind.DEMON_SLAYER || kind == MagicWeaponItem.Kind.ELSDOCIA;
        return WeaponClickRules.mainKeeps(on(), hand == InteractionHand.MAIN_HAND, p.isShiftKeyDown(), second, p.getOffhandItem().getItem() instanceof MagicWeaponItem);
    }

    /** Server: the weapon took this click, so the off-hand part of the same key press is dropped (the client still sends it while the item shows its recharge). */
    static void answered(ServerPlayer p, InteractionHand hand, MagicWeaponItem.Kind kind) {
        if (mainKeeps(p, hand, kind)) p.getPersistentData().putLong(K_ANSWERED, p.level().getGameTime());
    }

    private static void offHand(PlayerInteractEvent.RightClickItem e) {
        if (e.getHand() != InteractionHand.OFF_HAND || !(e.getEntity() instanceof ServerPlayer p)) return;
        if (!WeaponClickRules.sameClick(p.level().getGameTime(), p.getPersistentData().getLong(K_ANSWERED))) return;
        e.setCancellationResult(InteractionResult.PASS);
        e.setCanceled(true);
    }

    /** True (with a word to the player) while the first technique recharges. */
    static boolean recharging(ServerPlayer p, MagicWeaponItem.Kind kind) {
        long left = on() ? WeaponClickRules.secondsLeft(p.level().getGameTime(), p.getPersistentData().getLong(K_READY + kind.name())) : 0;
        if (left <= 0) return false;
        p.displayClientMessage(Component.literal(kind.ability + " is gathering again (" + left + "s).").withStyle(net.minecraft.ChatFormatting.RED), true);
        return true;
    }

    /** Starts the recharge of the first technique. The item still shows it, but the server no longer drops clicks because of it. */
    static void recharge(ServerPlayer p, MagicWeaponItem item, int ticks) {
        if (!on()) { p.getCooldowns().addCooldown(item, ticks); return; }
        p.getPersistentData().putLong(K_READY + item.kind.name(), p.level().getGameTime() + ticks);
        p.connection.send(new ClientboundCooldownPacket(item, ticks));
    }

    // ---------------------------------------------------------------- admin
    /** /multiverse weaponclick check | reset <player> */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("weaponclick").requires(s -> s.hasPermission(2))
                .then(Commands.literal("check").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> check(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))))
                .then(Commands.literal("reset").then(Commands.argument("player", EntityArgument.player()).executes(ctx -> reset(ctx.getSource(), EntityArgument.getPlayer(ctx, "player")))));
    }

    private static int check(CommandSourceStack src, ServerPlayer p) {
        ItemStack main = p.getMainHandItem(), off = p.getOffhandItem();
        if (!(main.getItem() instanceof MagicWeaponItem w)) { src.sendFailure(Component.literal("No magic weapon in the main hand.")); return 0; }
        long now = p.level().getGameTime();
        long first = WeaponClickRules.secondsLeft(now, p.getPersistentData().getLong(K_READY + w.kind.name()));
        long second = WeaponClickRules.secondsLeft(now, p.getPersistentData().getLong(w.kind == MagicWeaponItem.Kind.DEMON_SLAYER ? DemonSlayerSwordItem.K_METEOR : WeaponArts.K_ALT + w.kind.name()));
        src.sendSuccess(() -> Component.literal(w.kind.ability + ": " + (first > 0 ? first + "s" : "ready") + "; second technique: " + (second > 0 ? second + "s" : "ready")
                + "; usable by this player: " + MagicWeaponItem.usableBy(main, p) + "; off hand: " + (off.isEmpty() ? "empty" : off.getHoverName().getString() + (answers(off) ? " (has a right click)" : " (no right click)"))
                + "; reliable clicks: " + on()), false);
        return 1;
    }

    private static int reset(CommandSourceStack src, ServerPlayer p) {
        CompoundTag t = p.getPersistentData();
        for (MagicWeaponItem.Kind k : MagicWeaponItem.Kind.values()) { t.remove(K_READY + k.name()); t.remove(WeaponArts.K_ALT + k.name()); }
        t.remove(DemonSlayerSwordItem.K_METEOR);
        for (ItemStack s : p.getInventory().items) if (s.getItem() instanceof MagicWeaponItem) { p.getCooldowns().removeCooldown(s.getItem()); p.connection.send(new ClientboundCooldownPacket(s.getItem(), 0)); }
        src.sendSuccess(() -> Component.literal("Weapon techniques of " + p.getGameProfile().getName() + " are ready."), true);
        return 1;
    }

    // ---------------------------------------------------------------- self-test
    private static Result selfTest(MinecraftServer server) {
        if (!on()) return Result.fail("weaponClicks.reliable does not default to true");
        ServerPlayer p = SelfTests.player(server.overworld(), "weapon_click", 0.5, 100, 0.5);
        MagicWeaponItem katana = (MagicWeaponItem) NUItems.DEMON_SLASHER_KATANA.get();
        ItemStack book = new ItemStack(com.newuniverse.nusmp.blackclover.BlackCloverRegistry.GRIMOIRE.get());
        try {
            if (!answers(book)) return Result.fail("an unbound grimoire has lost its right click");
            CompoundTag owner = new CompoundTag();
            owner.putUUID("Owner", p.getUUID());
            book.set(DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.of(owner));
            if (answers(book)) return Result.fail("an owned grimoire still takes the click");
            if (answers(new ItemStack(net.minecraft.world.item.Items.STICK)) || !answers(new ItemStack(net.minecraft.world.item.Items.BOW))) return Result.fail("the right click of an item class is read wrongly");
            p.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(katana));
            p.setItemInHand(InteractionHand.OFF_HAND, book);
            var plain = net.neoforged.neoforge.common.CommonHooks.onItemRightClick(p, InteractionHand.MAIN_HAND);
            if (plain != null) return Result.fail("with an owned grimoire in the off hand the click does not reach the katana");
            recharge(p, katana, 200);
            if (!recharging(p, katana.kind)) return Result.fail("the first technique does not recharge");
            if (p.getCooldowns().isOnCooldown(katana)) return Result.fail("the item cooldown still blocks the sneak click");
            p.setShiftKeyDown(true);
            if (!mainKeeps(p, InteractionHand.MAIN_HAND, katana.kind)) return Result.fail("the sneak click runs on to the off hand");
            answered(p, InteractionHand.MAIN_HAND, katana.kind);
            if (net.neoforged.neoforge.common.CommonHooks.onItemRightClick(p, InteractionHand.OFF_HAND) == null) return Result.fail("the off hand answers the same click");
            return Result.ok("owned grimoire, recharge, sneak click and off hand");
        } finally {
            p.setShiftKeyDown(false);
            p.getInventory().clearContent();
            p.getPersistentData().remove(K_READY + katana.kind.name());
            p.getPersistentData().remove(K_ANSWERED);
        }
    }
}
