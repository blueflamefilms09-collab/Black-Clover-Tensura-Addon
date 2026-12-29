package com.newuniverse.nusmp.classarmour;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathService;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** The one entry point of the class armours: items, SERVER config, bonuses, self-tests and {@code /classarmour give <player> <set|all|followers|robes>}, {@code /classarmour avatar <player> <number> <set>} (level 2). */
public final class ClassArmourBoot {
    private ClassArmourBoot() {}

    public static void init(IEventBus modBus, ModContainer container) {
        ClassArmourItems.init(modBus);
        container.registerConfig(ModConfig.Type.SERVER, ClassArmourConfig.SPEC, "anime_multiverse/class-armour-server.toml");
        ClassArmourBonus.register();
        ClassArmourSelfTests.register();
        NeoForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> e.getDispatcher().register(Commands.literal("classarmour").requires(s -> s.hasPermission(2))
                .then(Commands.literal("give").then(Commands.argument("player", EntityArgument.player()).then(sets().executes(c -> {
                    var p = EntityArgument.getPlayer(c, "player");
                    int given = 0;
                    for (ClassArmourRules.Set s : ClassArmourRules.SETS)
                        if (s.id().equals(name(c)) || name(c).equals("all")) for (int k = 0; k < 4; k++, given++) p.getInventory().placeItemBackInInventory(ClassArmourItems.stack(s, k));
                    for (var s : com.newuniverse.nusmp.gachaarmour.GachaArmourItems.SETS)
                        if (s.set().equals(name(c)) || name(c).equals("followers")) for (int k = 0; k < 4; k++, given++) p.getInventory().placeItemBackInInventory(com.newuniverse.nusmp.gachaarmour.GachaArmourItems.stack(s.set(), k));
                    for (String s : robes())
                        if (s.equals(name(c)) || name(c).equals("robes")) for (int k = 0; k < 4; k++, given++) p.getInventory().placeItemBackInInventory(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", com.newuniverse.nusmp.gachaarmour.GachaArmourItems.pieceId(s, k)))));
                    return tell(c, given == 0 ? "No such set." : "Gave " + given + " pieces.");
                }))))
                .then(Commands.literal("avatar").then(Commands.argument("player", EntityArgument.player()).then(Commands.argument("number", IntegerArgumentType.integer(1)).then(sets().executes(c -> {
                    var body = AvatarPathService.body(EntityArgument.getPlayer(c, "player"), IntegerArgumentType.getInteger(c, "number"));
                    if (body == null || names().noneMatch(name(c)::equals)) return tell(c, "No such set, or that avatar is not out in the world.");
                    wear(body, name(c));
                    AvatarPathService.syncGear(body);
                    return tell(c, body.getName().getString() + " wears " + name(c) + " (what it wore before is gone).");
                })))))));
    }

    private static com.mojang.brigadier.builder.RequiredArgumentBuilder<CommandSourceStack, String> sets() {
        return Commands.argument("set", StringArgumentType.word()).suggests((c, sb) -> SharedSuggestionProvider.suggest(java.util.stream.Stream.concat(java.util.stream.Stream.of("all", "followers", "robes"), names()), sb));
    }

    /** The Magic Knight robe sets. */
    private static java.util.List<String> robes() { return com.newuniverse.nusmp.item.NUItems.SETS.stream().map(s -> s.chest().getId().getPath()).toList(); }

    /** The class sets, then the followers' sets, then the robes. */
    private static java.util.stream.Stream<String> names() {
        return java.util.stream.Stream.concat(robes().stream(), java.util.stream.Stream.concat(ClassArmourRules.SETS.stream().map(ClassArmourRules.Set::id), com.newuniverse.nusmp.gachaarmour.GachaArmourItems.SETS.stream().map(com.newuniverse.nusmp.gachaarmour.GachaArmourItems.SetDef::set)));
    }

    private static String name(CommandContext<CommandSourceStack> c) { return StringArgumentType.getString(c, "set"); }

    private static int tell(CommandContext<CommandSourceStack> c, String text) {
        c.getSource().sendSuccess(() -> Component.literal(text), true);
        return 1;
    }

    public static void wear(LivingEntity e, ClassArmourRules.Set s) { wear(e, s.id()); }

    /** All four pieces of a class set or a follower's set. */
    public static void wear(LivingEntity e, String set) {
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        for (int k = 0; k < 4; k++) e.setItemSlot(slots[k], new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", com.newuniverse.nusmp.gachaarmour.GachaArmourItems.pieceId(set, k)))));
    }
}
