package com.newuniverse.nusmp.client.relics.worn.lib;

import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.client.relics.fx.RelicFxOptions;
import com.newuniverse.nusmp.client.relics.worn.WornExec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmorStandArmorModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * 7.86.0 (owner: "make sure that they actually fit on like armor stands and players"): an armour stand shows the same 3D armour as a player; before, it showed a plain suit in the set's colours.
 * Only stands within 32 blocks and of full size, farther ones and small ones keep the plain suit. The same models, low detail beyond 12 blocks; nothing per tick, no packet. Client only.
 */
public final class ArmorStandWorn extends RenderLayer<ArmorStand, ArmorStandArmorModel> {
    private static final List<WornLibrary.Ensemble> SETS = new ArrayList<>(4);

    private ArmorStandWorn(RenderLayerParent<ArmorStand, ArmorStandArmorModel> parent) { super(parent); }

    static void init(IEventBus modBus) {
        modBus.addListener((EntityRenderersEvent.AddLayers e) -> { if (e.getRenderer(EntityType.ARMOR_STAND) instanceof ArmorStandRenderer r) r.addLayer(new ArmorStandWorn(r)); });
    }

    private static double distSq(ArmorStand s) { return Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(s.position()); }

    /** Is the 3D armour drawn on this stand? The plain suit is left out exactly then ({@link ArmorItems#replaces}). */
    static boolean near(ArmorStand s) { return !s.isSmall() && distSq(s) < 32 * 32; }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, ArmorStand s, float limbSwing, float limbSwingAmount, float partial, float age, float yaw, float pitch) {
        if (!RelicFxOptions.models() || !near(s)) return;
        SETS.clear();
        ArmorItems.armour(s, SETS);
        if (!SETS.isEmpty()) WornExec.draw(SETS, pose, buffers, light, getParentModel(), false, distSq(s), age, 0f, 0f);
        SETS.clear();
    }
}
