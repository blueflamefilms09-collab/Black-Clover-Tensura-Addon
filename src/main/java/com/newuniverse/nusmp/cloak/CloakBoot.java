package com.newuniverse.nusmp.cloak;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

/** The one entry point of the players' own cloaks. */
public final class CloakBoot {
    private CloakBoot() {}

    public static void init(IEventBus modBus, ModContainer container) {
        CloakTable.BLOCKS.register(modBus); CloakDesign.COMPONENTS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, CloakConfig.SPEC, "anime_multiverse/cloak-server.toml");
        modBus.addListener(CloakTable::payloads);
        NeoForge.EVENT_BUS.addListener((PlayerTickEvent.Post e) -> { if (e.getEntity().tickCount % 20 == 10 && e.getEntity() instanceof ServerPlayer p) CloakPower.look(p, 20); });
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> CloakPower.forget(e.getEntity().getUUID()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerRespawnEvent e) -> CloakPower.forget(e.getEntity().getUUID()));       // the new body has no attributes yet: they are put on at the next look
        CloakSelfTests.register();
    }

    static void award(ServerPlayer p, String name) {
        var a = p.server.getAdvancements().get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "squads/" + name));
        if (a != null) for (String c : p.getAdvancements().getOrStartProgress(a).getRemainingCriteria()) p.getAdvancements().award(a, c);
    }

    public static ItemStack sample(int i, List<String> cores) { return new CloakDesign(CloakRules.sampleCut(i), CloakRules.sampleBadge(i), cores).on(new ItemStack(CloakTable.CLOAK.get())); }

    /** For the creative tab: the table and the six samples. */
    public static void addTo(Consumer<ItemStack> tab) { tab.accept(new ItemStack(CloakTable.TABLE_ITEM.get())); for (int i = 0; i < CloakRules.SAMPLE_COUNT; i++) tab.accept(sample(i, List.of())); }

    /** {@code /multiverse cloak <players> [1-6] [cores]}: a sample with up to three cores in it, for tests. */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        return Commands.literal("cloak").requires(s -> s.hasPermission(2)).then(Commands.argument("players", EntityArgument.players()).executes(c -> give(c, 1, ""))
                .then(Commands.argument("sample", IntegerArgumentType.integer(1, CloakRules.SAMPLE_COUNT)).executes(c -> give(c, IntegerArgumentType.getInteger(c, "sample"), ""))
                        .then(Commands.argument("cores", StringArgumentType.greedyString()).suggests((c, sb) -> SharedSuggestionProvider.suggest(CloakCores.all().keySet(), sb))
                                .executes(c -> give(c, IntegerArgumentType.getInteger(c, "sample"), StringArgumentType.getString(c, "cores"))))));
    }

    private static int give(CommandContext<CommandSourceStack> c, int sample, String cores) throws CommandSyntaxException {
        ItemStack s = sample(sample - 1, Arrays.stream(cores.trim().split("\\s+")).filter(id -> !id.isEmpty()).map(id -> id.contains(":") ? id : "anime_multiverse:" + id).toList());
        var to = EntityArgument.getPlayers(c, "players");
        for (ServerPlayer p : to) p.getInventory().placeItemBackInInventory(s.copy());
        c.getSource().sendSuccess(() -> Component.literal("Gave cloak " + sample + " with cores " + CloakDesign.of(s).cores() + " to " + to.size() + " player(s)."), true);
        return to.size();
    }
}
