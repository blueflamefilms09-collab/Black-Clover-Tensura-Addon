package com.newuniverse.nusmp.client.summon.hell;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.skill.summon.hell.BookNet;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.client.event.RenderHandEvent;

/** The open grimoire floats next to the left hand, in first and in third person. It only knows the players that the server told it about. CLIENT ONLY. */
public final class BookInHand {
    private BookInHand() {}
    private record Open(boolean ultimate, float since) {}
    private static final Map<UUID, Open> OPEN = new HashMap<>();
    private static BookModel model;
    private static float now() { return Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() % 100_000; }

    public static void receive(BookNet.Show p) { if (p.open()) OPEN.putIfAbsent(p.owner(), new Open(p.ultimate(), now())); else OPEN.remove(p.owner()); }
    /** On logout and when the world changes. */
    public static void clear() { OPEN.clear(); }

    private static void draw(Open o, PoseStack pose, MultiBufferSource buf, int light, float pt) {
        if (model == null) model = new BookModel(Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.BOOK));
        float t = now() + pt, age = Math.max(0, t - o.since), open = Mth.clamp(age / 8, 0, 1), turn = Mth.frac(t / 60) * 4;              // opens in 8 ticks, one page turns every 3 s
        pose.mulPose(Axis.YP.rotationDegrees(-90)); model.setupAnim(t, Mth.clamp(turn, 0, 1), Mth.clamp(turn - .15F, 0, 1), open);
        ResourceLocation tex = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summoner/grimoire_" + (o.ultimate ? "ultimate" : "unique") + ".png");
        model.renderToBuffer(pose, buf.getBuffer(model.renderType(tex)), light, OverlayTexture.NO_OVERLAY, -1);
    }

    /** Add in EntityRenderersEvent.AddLayers to the player renderer of every skin (wide and slim). */
    public static final class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        public Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> r) { super(r); }
        @Override public void render(PoseStack pose, MultiBufferSource buf, int light, AbstractClientPlayer p, float swing, float amount, float pt, float age, float yaw, float pitch) {
            Open o = OPEN.get(p.getUUID()); if (o == null || p.isInvisible() || p.isSpectator()) return;
            pose.pushPose(); getParentModel().body.translateAndRotate(pose); pose.translate(.42, .35 + Mth.sin(age * .08F) * .02, -.55); pose.mulPose(Axis.XP.rotationDegrees(35)); pose.scale(.8F, .8F, .8F); draw(o, pose, buf, light, pt); pose.popPose();
        }
    }
    /** NeoForge event RenderHandEvent. The off hand keeps its item: then the book stays out of the way. */
    public static void firstPerson(RenderHandEvent e) {
        var p = Minecraft.getInstance().player; Open o = p == null ? null : OPEN.get(p.getUUID()); if (o == null || e.getHand() != InteractionHand.OFF_HAND || !e.getItemStack().isEmpty()) return;
        PoseStack pose = e.getPoseStack(); pose.pushPose(); pose.translate(-.48, -.42 + Mth.sin((now() + e.getPartialTick()) * .08F) * .01, -.95); pose.mulPose(Axis.YP.rotationDegrees(18)); pose.mulPose(Axis.XP.rotationDegrees(-35)); pose.mulPose(Axis.ZP.rotationDegrees(180)); pose.scale(.7F, .7F, .7F);
        draw(o, pose, e.getMultiBufferSource(), e.getPackedLight(), e.getPartialTick()); pose.popPose();
    }
}
