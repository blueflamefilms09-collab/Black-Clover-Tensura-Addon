package com.newuniverse.nusmp.client.gachaarmour;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.client.relics.worn.lib.ArmorItems;
import com.newuniverse.nusmp.item.RobeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;

/**
 * The Magic Knight robes as the series has them (7.86.0), the same on players, mobs and armour stands. The robes are GeckoLib items, and GeckoLib hands an armour model no buffer, so this one takes
 * its own. Lucifero's armour (an ordinary armour item) is drawn here too. The hood hangs down the back until the set's head piece is worn. At most about 45 cubes for a whole set; one model per piece, kept. Client only.
 */
public final class RobeWorn extends HumanoidModel<LivingEntity> {
    private static final Map<String, RobeWorn> MODELS = new HashMap<>();

    private final RenderType cloth;
    private HumanoidModel<?> posed;
    private boolean shiny, drawn;

    private RobeWorn(ModelPart root, ResourceLocation texture) {
        super(root);
        cloth = RenderType.armorCutoutNoCull(texture);
    }

    /** The model of the piece, ready to be drawn next; one that draws nothing when the files are missing. */
    public static HumanoidModel<?> of(String set, boolean hood, LivingEntity wearer, ItemStack stack, EquipmentSlot slot, HumanoidModel<?> original) {
        if (slot == null) return ArmorItems.emptyModel();
        boolean up = hood && slot == EquipmentSlot.CHEST && wearer != null && wearer.getItemBySlot(EquipmentSlot.HEAD).getItem() instanceof RobeItem r && r.setId.equals(set);
        String which = up ? "chest_up" : GachaArmourClient.which(slot), key = set + "/" + which;
        RobeWorn m = MODELS.get(key);
        if (m == null) {
            ModelPart root = GachaArmourClient.root("class_" + set, which);
            if (root == null) return ArmorItems.emptyModel();
            MODELS.put(key, m = new RobeWorn(root, ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/class_" + set + "_armour.png")));
        }
        m.posed = original;
        m.shiny = stack.hasFoil();
        m.drawn = false;
        return m;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void renderToBuffer(PoseStack pose, VertexConsumer none, int light, int overlay, int colour) {
        if (drawn) return;                                                             // the game asks an ordinary armour item again for its glint and its trim: both are done or do not fit
        drawn = true;
        if (posed != null) ((HumanoidModel<LivingEntity>) posed).copyPropertiesTo(this);
        rightLeg.visible = leftLeg.visible = true;                                     // the lower back of a long robe hangs from the legs, but belongs to the chest piece
        var buffers = Minecraft.getInstance().renderBuffers().bufferSource();
        super.renderToBuffer(pose, buffers.getBuffer(cloth), light, overlay, colour);
        if (shiny) super.renderToBuffer(pose, buffers.getBuffer(RenderType.armorEntityGlint()), light, overlay, colour);
    }
}
