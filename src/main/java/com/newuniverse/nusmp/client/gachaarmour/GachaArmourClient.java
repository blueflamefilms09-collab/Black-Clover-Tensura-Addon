package com.newuniverse.nusmp.client.gachaarmour;

import com.newuniverse.nusmp.client.gacha.GachaBodyParts;
import com.newuniverse.nusmp.gachaarmour.GachaArmourItems;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Why (ART-2 wiring phase 5): a player wearing a piece of the follower armour sees the same approved 3D armour as the follower (the cubes of docs/owner/art/npc_armour, baked by
 * {@link GachaBodyParts}), put on the vanilla humanoid armour model so it follows the walk, the swing and the sneak. One model per set and slot, built on first use and kept (client only,
 * about 40 cubes at most per piece); mobs and armour stands wearing it get the same model. One call from the client block of the mod class.
 */
public final class GachaArmourClient {
    private GachaArmourClient() {}

    private static final Map<String, HumanoidModel<?>> MODELS = new HashMap<>();

    public static void init(IEventBus modBus) { modBus.addListener(GachaArmourClient::register); }

    static void register(RegisterClientExtensionsEvent e) {
        IClientItemExtensions ext = new IClientItemExtensions() {
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
                if (!(stack.getItem() instanceof GachaArmourItems.GearItem g)) return original;
                if (g.followerLook()) return com.newuniverse.nusmp.client.gacha.FollowerArmourModel.of(g.set().npc(), slot, wearer);
                HumanoidModel<?> m = model(g.set().npc(), slot);
                return m == null ? original : m;
            }
        };
        List<net.minecraft.world.item.Item> items = new java.util.ArrayList<>();
        for (var ids : List.of(GachaArmourItems.ids(), com.newuniverse.nusmp.classarmour.ClassArmourItems.ids())) for (String id : ids) items.add(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)));
        com.newuniverse.nusmp.client.ClientExt.register(e, ext, items.toArray(new net.minecraft.world.item.Item[0]));      // 6.72.4: never crash the client start over an item somebody else already claimed
    }

    /** The bones of a humanoid with the pieces of one slot on them; null when the set has no files. */
    static ModelPart root(String npc, String which) {
        GachaBodyParts.Parts p = GachaBodyParts.armourPiece(npc, which);
        return p.tex() == null ? null : root(p);
    }

    /** The bones of a humanoid with these pieces on them (also the players' own cloaks). */
    public static ModelPart root(GachaBodyParts.Parts p) {
        Map<String, ModelPart> root = new HashMap<>();
        root.put("head", holder(p.head(), 0f, 0f, 0f));
        root.put("hat", holder(null, 0f, 0f, 0f));
        root.put("body", holder(p.body(), 0f, 0f, 0f));
        root.put("right_arm", holder(p.rightArm(), -5f, 2f, 0f));
        root.put("left_arm", holder(p.leftArm(), 5f, 2f, 0f));
        root.put("right_leg", holder(p.rightLeg(), -1.9f, 12f, 0f));
        root.put("left_leg", holder(p.leftLeg(), 1.9f, 12f, 0f));
        return new ModelPart(List.of(), root);
    }

    static String which(EquipmentSlot slot) { return switch (slot) { case HEAD -> "head"; case CHEST -> "chest"; case LEGS -> "legs"; default -> "feet"; }; }

    static HumanoidModel<?> model(String npc, EquipmentSlot slot) {
        String key = npc + "/" + slot;
        HumanoidModel<?> m = MODELS.get(key);
        if (m != null) return m;
        ModelPart root = root(npc, which(slot));
        if (root == null) return null;
        m = new HumanoidModel<>(root);
        MODELS.put(key, m);
        return m;
    }

    /** A humanoid bone at the vanilla pivot holding the baked group (whose cubes are measured from the same pivot). */
    private static ModelPart holder(ModelPart group, float x, float y, float z) {
        ModelPart h = new ModelPart(List.of(), group == null ? Map.of() : Map.of("g", group));
        h.setPos(x, y, z);
        return h;
    }
}
