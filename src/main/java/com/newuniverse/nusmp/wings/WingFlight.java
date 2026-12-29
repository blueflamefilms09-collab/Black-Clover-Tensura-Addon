package com.newuniverse.nusmp.wings;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.serialization.Codec;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.entity.zogratis.LuciusBossEventHandler;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.wings.WingRules.Air;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: a chest piece with wings (the item tag {@code anime_multiverse:winged_armour}) lets its wearer fly: slowly and for a few seconds at first, faster and longer with each step bought at an anvil
 * (docs/owner/wing_flight.md, numbers in {@link WingRules}). The flight is NeoForge's flight attribute as a transient modifier, never the player's own flight ability: it cannot be saved, cannot outlive the
 * armour, and steps aside while any other power gives flight, so a flying race, a Saiyan or a Djinn keeps its own better one. The Mega-Dungeon (DungeonFlight) and the arena of Lucius still forbid it.
 * Cost: four looks a second per player at the chest slot, a packet only when something changes. No entities.
 */
public final class WingFlight {
    private WingFlight() {}

    public static final TagKey<Item> WINGED = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "winged_armour"));
    private static final DeferredRegister.DataComponents COMPONENTS = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, NUSMP.MODID);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> LEVEL =
            COMPONENTS.registerComponentType("wing_level", b -> b.persistent(Codec.INT).networkSynchronized(ByteBufCodecs.VAR_INT));

    static final ResourceLocation WINGS = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "armour_wings");
    /** The flying speed the wings set on this player (saved, because the game saves the speed itself). */
    private static final String SPEED = "nusmp_wing_speed", K = "anime_multiverse.wings.";
    private static final int EVERY = 5;
    private static final Map<UUID, Air> AIR = new HashMap<>();

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ENABLED;
    private static final ModConfigSpec.DoubleValue SPEED_SCALE;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("wings");
        ENABLED = b.comment("Armour with wings (item tag anime_multiverse:winged_armour) lets its wearer fly slowly; an anvil makes the wings better. false = the wings are only a look, as before.").define("enabled", true);
        SPEED_SCALE = b.comment("The flying speed of all wings, times this.").defineInRange("speedScale", 1.0, 0.1, 3.0);
        b.pop();
        SPEC = b.build();
    }

    public static void init(IEventBus modBus, ModContainer container) {
        COMPONENTS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/wing-flight-server.toml");
        IEventBus bus = NeoForge.EVENT_BUS;
        bus.addListener(WingFlight::onTick);
        bus.addListener(WingFlight::onFall);
        bus.addListener(WingFlight::onAnvil);
        bus.addListener(WingFlight::onTooltip);
        bus.addListener(WingFlight::onCommands);
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> AIR.remove(e.getEntity().getUUID()));
        WingSelfTests.register();
    }

    private static boolean enabled() { return !SPEC.isLoaded() || ENABLED.get(); }

    private static float speed(int level) { return (float) (WingRules.speed(level) * (SPEC.isLoaded() ? SPEED_SCALE.get() : 1.0)); }

    static int level(ItemStack s) { return WingRules.level(s.getOrDefault(LEVEL.get(), 0)); }

    // ------------------------------------------------------------------ the flight
    private static void onTick(PlayerTickEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && p.tickCount % EVERY == 3) tick(p);
    }

    static void tick(ServerPlayer p) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        boolean worn = enabled() && chest.is(WINGED);
        AttributeInstance fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (fly == null || !worn && !fly.hasModifier(WINGS) && !p.getPersistentData().contains(SPEED)) return;
        Abilities ab = p.getAbilities();
        int level = level(chest);
        Air was = AIR.getOrDefault(p.getUUID(), Air.FRESH);
        boolean mine = fly.hasModifier(WINGS), flying = mine && ab.flying;
        Air air = worn ? was.step(flying, p.onGround() || p.isInWater() || p.isPassenger(), EVERY, level) : was;
        if (air.equals(Air.FRESH)) AIR.remove(p.getUUID());
        else AIR.put(p.getUUID(), air);
        if (worn && !ab.mayfly && !air.out() && !another(fly) && !LuciusBossEventHandler.noFlight(p)) {
            if (!mine) fly.addTransientModifier(new AttributeModifier(WINGS, 1.0, AttributeModifier.Operation.ADD_VALUE));
            float v = speed(level);
            if (ab.getFlyingSpeed() != v) {
                ab.setFlyingSpeed(v);
                p.getPersistentData().putFloat(SPEED, v);
                p.onUpdateAbilities();
            }
            if (!flying) return;
            if (p.tickCount % 20 == EVERY + 3) NusmpEvents.fireOnce(p, "wings.fly", String.valueOf(level));
            int left = air.left(level);
            if (WingRules.seconds(level) > 0 && left <= 5 && left != was.left(level)) p.displayClientMessage(Component.translatable(K + "left", left).withStyle(ChatFormatting.GOLD), true);
            return;
        }
        if (air.out() && !was.out()) p.displayClientMessage(Component.translatable(K + "tired").withStyle(ChatFormatting.RED), true);
        fold(p, fly, ab);
    }

    /** Takes back exactly what the wings gave: the attribute, and the speed if nobody has set another one since. */
    private static void fold(ServerPlayer p, AttributeInstance fly, Abilities ab) {
        CompoundTag d = p.getPersistentData();
        boolean changed = false;
        if (fly.hasModifier(WINGS)) {
            fly.removeModifier(WINGS);
            if (ab.flying && !ab.mayfly && fly.getValue() <= 0.0) {
                ab.flying = false;
                changed = true;
            }
        }
        if (d.contains(SPEED)) {
            if (ab.getFlyingSpeed() == d.getFloat(SPEED)) {
                ab.setFlyingSpeed(0.05f);
                changed = true;
            }
            d.remove(SPEED);
        }
        if (changed) p.onUpdateAbilities();
    }

    /** Does another power give flight through the attribute? */
    private static boolean another(AttributeInstance fly) {
        for (AttributeModifier m : fly.getModifiers()) if (m.amount() > 0.0 && !m.id().equals(WINGS)) return true;
        return false;
    }

    /** Wings that give way in the air never kill their wearer: no fall damage until they have rested. */
    private static void onFall(LivingFallEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && AIR.containsKey(p.getUUID()) && p.getItemBySlot(EquipmentSlot.CHEST).is(WINGED)) e.setDamageMultiplier(0f);
    }

    // ------------------------------------------------------------------ the upgrade
    private static Item material(int level) { return BuiltInRegistries.ITEM.get(ResourceLocation.parse(WingRules.item(level))); }

    private static void onAnvil(AnvilUpdateEvent e) {
        ItemStack left = e.getLeft(), right = e.getRight();
        if (!left.is(WINGED) || !enabled()) return;
        int level = level(left);
        if (level == WingRules.MAX_LEVEL || !right.is(material(level)) || right.getCount() < WingRules.count(level)) return;
        ItemStack out = left.copy();
        out.set(LEVEL.get(), level + 1);
        e.setOutput(out);
        e.setCost((long) WingRules.xp(level));
        e.setMaterialCost(WingRules.count(level));
    }

    private static void onTooltip(ItemTooltipEvent e) {
        ItemStack s = e.getItemStack();
        if (!s.is(WINGED) || !enabled()) return;
        int level = level(s), seconds = WingRules.seconds(level);
        List<Component> lines = e.getToolTip();
        int percent = Math.round(100f * speed(level) / 0.05f);
        lines.add((seconds == 0 ? Component.translatable(K + "tip.free", level, WingRules.MAX_LEVEL, percent) : Component.translatable(K + "tip", level, WingRules.MAX_LEVEL, percent, seconds)).withStyle(ChatFormatting.AQUA));
        if (level < WingRules.MAX_LEVEL) lines.add(Component.translatable(K + "tip.next", WingRules.count(level), material(level).getDescription(), WingRules.xp(level)).withStyle(ChatFormatting.GRAY));
    }

    // ------------------------------------------------------------------ admin
    /** {@code /multiverse wings status | level <0-3> | rest} (permission 2): for the winged chest piece the admin wears. */
    private static void onCommands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("multiverse").then(Commands.literal("wings").requires(s -> s.hasPermission(2))
                .then(Commands.literal("status").executes(c -> say(c.getSource(), c.getSource().getPlayerOrException())))
                .then(Commands.literal("rest").executes(c -> {
                    AIR.remove(c.getSource().getPlayerOrException().getUUID());
                    return say(c.getSource(), c.getSource().getPlayerOrException());
                }))
                .then(Commands.literal("level").then(Commands.argument("level", IntegerArgumentType.integer(0, WingRules.MAX_LEVEL)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
                    if (chest.is(WINGED)) chest.set(LEVEL.get(), IntegerArgumentType.getInteger(c, "level"));
                    return say(c.getSource(), p);
                })))));
    }

    private static int say(CommandSourceStack src, ServerPlayer p) {
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);
        if (!chest.is(WINGED)) {
            src.sendFailure(Component.literal("Wear a chest piece with wings first (item tag anime_multiverse:winged_armour)."));
            return 0;
        }
        Air a = AIR.getOrDefault(p.getUUID(), Air.FRESH);
        int level = level(chest);
        src.sendSuccess(() -> Component.literal("Wings level " + level + " of " + WingRules.MAX_LEVEL + ", speed " + speed(level) + ", " + (WingRules.seconds(level) == 0 ? "never tire" : a.left(level) + " s of air left")
                + (a.out() ? ", tired" : "") + (enabled() ? "" : " (switched off)")).withStyle(ChatFormatting.AQUA), false);
        return 1;
    }

    /** Test hook: the item of a set with wings, or empty. */
    static ItemStack sample() {
        for (var h : BuiltInRegistries.ITEM.getTagOrEmpty(WINGED)) return new ItemStack(h);
        return ItemStack.EMPTY;
    }

    static void forget(ServerPlayer p) { AIR.remove(p.getUUID()); }
}
