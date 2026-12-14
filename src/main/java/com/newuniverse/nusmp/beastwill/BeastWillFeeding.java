package com.newuniverse.nusmp.beastwill;

import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * 5.86.0 (owner): assimilation could stay at 1% for a long time (it only grew by holding a form or by meditating still, and the first form needs 10-20%). Now the active will can also be FED, by hand:
 * sneak + use a Tensura magic crystal (low 0.5%, medium 1.5%, high 4% of the whole assimilation, one crystal at a time), or sneak + use a Beast Will Core (10% for a core of the active will, 5% for a core of another
 * will, normal or passive; the core is consumed). Feeding ignores the daily cap (every point costs an item) but never goes above 100%. Server only; one state read and one stack shrink per use; no tick work.
 */
public final class BeastWillFeeding {
    private BeastWillFeeding() {}

    public static double crystalValue(ResourceLocation id) {
        if (id == null || !"tensura".equals(id.getNamespace())) return 0.0;
        return switch (id.getPath()) {
            case "low_quality_magic_crystal" -> 0.005;
            case "medium_quality_magic_crystal" -> 0.015;
            case "high_quality_magic_crystal" -> 0.04;
            default -> 0.0;
        };
    }

    /** Adds {@code fraction} to the assimilation of the player's active will; returns what was added (0 = no active will or already full). */
    public static double feed(ServerPlayer p, double fraction) {
        BeastWillState s = BeastWillStore.of(p);
        BeastWillState.Progress prog = s == null ? null : s.activeProgress();
        if (prog == null || !BeastWillConfig.enabled()) return 0.0;
        double give = s.gainAssimilation(prog, fraction, 1.0, p.level().getGameTime());
        if (give > 0) BeastWillManager.markDirty(p);
        return give;
    }

    private static void say(ServerPlayer p, String text) { p.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.GOLD), true); }

    /** A core used while sneaking feeds the active will (true = handled). */
    static boolean feedCore(ServerPlayer p, ItemStack stack) {
        BeastWillState s = BeastWillStore.peek(p);
        if (s == null || s.active.isEmpty()) return false;
        BeastWillComponents.Core c = BeastWillComponents.of(stack);
        double want = c != null && s.active.equals(c.will()) ? 0.10 : 0.05;
        double give = feed(p, want);
        if (give <= 0) { say(p, "Your will is fully assimilated."); return true; }
        stack.shrink(1);
        say(p, "The core feeds your will: +" + Math.round(give * 1000) / 10.0 + "% assimilation.");
        return true;
    }

    public static void onRightClick(PlayerInteractEvent.RightClickItem e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !p.isShiftKeyDown()) return;
        ItemStack st = e.getItemStack();
        double v = crystalValue(BuiltInRegistries.ITEM.getKey(st.getItem()));
        if (v <= 0) return;
        double give = feed(p, v);
        e.setCancellationResult(InteractionResult.SUCCESS);
        e.setCanceled(true);
        if (give <= 0) { say(p, BeastWillStore.peek(p) == null || BeastWillStore.peek(p).active.isEmpty() ? "Bind a Beast Will first." : "Your will is fully assimilated."); return; }
        st.shrink(1);
        say(p, "The crystal feeds your will: +" + Math.round(give * 1000) / 10.0 + "% assimilation.");
    }
}
