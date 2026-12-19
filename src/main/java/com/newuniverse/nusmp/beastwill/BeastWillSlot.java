package com.newuniverse.nusmp.beastwill;

import com.newuniverse.nusmp.item.CuriosLink;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

/**
 * Why (5.60.0): a Curios slot "beast_will" (shown as a Beast Will slot in the relics inventory) that takes a Beast Will Core and gives ONLY that will's small passive bonuses while it sits there. The core is not
 * absorbed, not consumed, has no form, no strain, no cost and no mastery; taking it out removes the bonus. The numbers are the will's own passive list, cut to the same hard caps as everything of the system
 * ({@link BeastWillAttributes#totals}); the modifiers use their own ids ({@code anime_multiverse:bwslot/...}) so they never replace or stack on the bonuses of an absorbed will. A will the player has absorbed and
 * has active is skipped (no double bonus). Server only; one Curios read per player every two seconds (shared through {@link CuriosLink#equippedCached}), at most about twenty modifier writes when it changes.
 */
public final class BeastWillSlot {
    private BeastWillSlot() {}

    public static final String SLOT = "beast_will";

    /** Every second tick pass: the player's slot core, applied when it changed. Per-player state is the modifiers themselves (keyed by the player), nothing is stored here. */
    public static void tick(ServerPlayer p) {
        if (p.tickCount % 40 != 0) return;
        BeastWillDef def = BeastWillConfig.enabled() && BeastWillConfig.slotEnabled() ? slotWill(p) : null;
        BeastWillState s = BeastWillStore.peek(p);
        if (def != null && s != null && def.id().equals(s.active) && s.phase != BeastWillRules.OFF) def = null;      // the active form already gives it
        apply(p, def);
    }

    private static BeastWillDef slotWill(ServerPlayer p) {
        for (ItemStack st : CuriosLink.equippedCached(p, 40)) {
            BeastWillComponents.Core c = BeastWillComponents.of(st);
            if (c == null) continue;
            BeastWillDef d = BeastWillCatalog.get(c.will());
            if (d != null) return d;          // the first core found; a second slot is not offered (size 1)
        }
        return null;
    }

    static void apply(ServerPlayer p, BeastWillDef def) {
        Map<String, Double> totals = def == null ? Map.of() : BeastWillAttributes.totals(def, BeastWillRules.OFF, 1.0);
        for (String attribute : BeastWillRules.ATTR_CAPS.keySet()) {
            Holder<Attribute> h = BuiltInRegistries.ATTRIBUTE.getHolder(ResourceLocation.parse(attribute)).orElse(null);
            AttributeInstance inst = h == null ? null : p.getAttribute(h);
            if (inst == null) continue;
            for (BeastWillDef.Op op : BeastWillDef.Op.values()) {
                ResourceLocation id = id(attribute, op);
                Double v = totals.get(attribute + "|" + op.name());
                if (v == null || !(v > 1.0e-6)) { if (inst.hasModifier(id)) inst.removeModifier(id); continue; }
                AttributeModifier cur = inst.getModifier(id);
                if (cur != null && Math.abs(cur.amount() - v) < 1.0e-9) continue;
                inst.removeModifier(id);
                inst.addTransientModifier(new AttributeModifier(id, v, op == BeastWillDef.Op.ADD ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_BASE));
            }
        }
    }

    static ResourceLocation id(String attribute, BeastWillDef.Op op) {
        String path = attribute.substring(attribute.indexOf(':') + 1).replace('.', '_');
        return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "bwslot/" + path + "/" + (op == BeastWillDef.Op.ADD ? "add" : "mult"));
    }
}
