package com.newuniverse.nusmp.floordrops;

import com.newuniverse.nusmp.labyrinth.mega.guard.LabyrinthGuardianEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

import java.util.List;

/**
 * Why (5.34.0): pays a floor guardian the keepsake and drops of its floor type ({@link FloorDropRules}). Runs once per guardian death (the entity is tagged so a revived Mythic guardian is not paid twice),
 * server side, at most {@code 1 + 3} stacks dropped at the guardian's feet. No tick work, no packets. Items that do not exist are skipped.
 */
public final class FloorDrops {
    private FloorDrops() {}

    private static final String PAID = "nusmp_floor_paid";
    private static boolean registered;

    public static void register(IEventBus bus) {
        if (registered) return;
        registered = true;
        bus.addListener(EventPriority.LOWEST, FloorDrops::onDeath);
    }

    private static void onDeath(LivingDeathEvent e) {
        if (e.isCanceled() || !(e.getEntity() instanceof LabyrinthGuardianEntity g) || !(g.level() instanceof ServerLevel sl)) return;
        if (g.getTags().contains(PAID)) return;
        g.addTag(PAID);
        String theme = g.theme() == null ? null : g.theme().name();
        FloorDropRules.Table t = FloorDropRules.forTheme(theme);
        ItemStack keep = stack(t.keepsake().item(), 1);
        if (!keep.isEmpty()) {
            keep.set(DataComponents.CUSTOM_NAME, Component.literal(t.keepsake().name()).withStyle(s -> s.withItalic(false).withColor(0xE8C878)));
            keep.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(t.keepsake().lore()).withStyle(s -> s.withItalic(true).withColor(0xAAAAAA)))));
            keep.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
            drop(sl, g, keep);
        }
        for (FloorDropRules.Drop d : t.drops()) {
            if (g.getRandom().nextDouble() > d.chance()) continue;
            drop(sl, g, stack(d.item(), d.min() + g.getRandom().nextInt(d.max() - d.min() + 1)));
        }
    }

    private static ItemStack stack(String id, int n) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        Item item = rl == null ? null : BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
        return item == null || n <= 0 ? ItemStack.EMPTY : new ItemStack(item, n);
    }

    private static void drop(ServerLevel sl, LabyrinthGuardianEntity g, ItemStack s) {
        if (!s.isEmpty()) sl.addFreshEntity(new ItemEntity(sl, g.getX(), g.getY() + 0.5, g.getZ(), s));
    }
}
