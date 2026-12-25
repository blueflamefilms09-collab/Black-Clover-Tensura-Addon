package com.newuniverse.nusmp.client.blackcat;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.blackcat.BlackCatLook;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Why: draws the Black Cat ears, tail and (rank 5 and 6) gold eyes on a player, from the data files {@code black_cat/black_cat_RANK.geo.json} (made by tools/fran_race/gen_cat_parts.py), with an ear twitch
 * and a tail sway. Cost: at most 26 cubes (about 160 quads) per player on the line, nothing past 64 blocks, nothing for anyone else; the models are baked once.
 */
@EventBusSubscriber(modid = NUSMP.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BlackCatClient {
    private BlackCatClient() {}

    private static final Map<UUID, Integer> STEPS = new HashMap<>();
    private static final Map<UUID, Sway> SWAYS = new HashMap<>();
    private static float pounce;
    private static boolean theirs;
    private static final Map<Integer, Parts> CACHE = new HashMap<>();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/entity/black_cat_parts.png");

    private record Parts(ModelPart head, ModelPart body, List<ModelPart> ears, List<ModelPart> tail, List<Float> earRest) {}

    @SubscribeEvent
    static void setup(FMLClientSetupEvent e) {
        BlackCatLook.clientSink = m -> {
            if (m.step() == 0) { STEPS.remove(m.player()); SWAYS.remove(m.player()); } else STEPS.put(m.player(), m.step());
            theirs = m.theirs();
            var me = Minecraft.getInstance().player;
            if (me != null && me.getUUID().equals(m.player())) pounce = m.pounce();
        };
        // Pounce: the player's own movement is the client's. 2.2 turns "0.3 further" into the take-off speed that gives it (air drag eats most of a plain boost).
        NeoForge.EVENT_BUS.addListener((LivingEvent.LivingJumpEvent jump) -> {
            if (pounce <= 0 || jump.getEntity() != Minecraft.getInstance().player || !jump.getEntity().isSprinting()) return;
            var v = jump.getEntity().getDeltaMovement();
            double k = 1 + pounce * 2.2;
            jump.getEntity().setDeltaMovement(v.x * k, v.y, v.z * k);
        });
        // Shadow Prowl: vanilla invisibility leaves armour and held items in the air, so a Black Cat nobody may see is not drawn at all (you still see your own faint self)
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre r) -> {
            var me = Minecraft.getInstance().player;
            if (STEPS.getOrDefault(r.getEntity().getUUID(), 0) >= 2 && me != null && r.getEntity() != me && r.getEntity().isInvisibleTo(me)) r.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut out) -> { STEPS.clear(); SWAYS.clear(); pounce = 0; });
    }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers e) {
        CACHE.clear();
        for (var skin : e.getSkins()) if (e.getSkin(skin) instanceof PlayerRenderer r) r.addLayer(new Layer(r));
    }

    private static boolean shown() {
        BlackCatLook.Show s = BlackCatLook.SHOW.get();
        return s == BlackCatLook.Show.ON || s == BlackCatLook.Show.AUTO && !theirs;
    }

    private static Parts parts(int step) {
        return CACHE.computeIfAbsent(step, s -> {
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "black_cat/black_cat_" + s + ".geo.json");
            try (Reader r = Minecraft.getInstance().getResourceManager().getResourceOrThrow(at).openAsReader()) {
                return bake(s, JsonParser.parseReader(r).getAsJsonObject());
            } catch (Exception ex) {
                com.mojang.logging.LogUtils.getLogger().warn("Black Cat parts {} not loaded ({})", at, ex.toString());
                return new Parts(null, null, List.of(), List.of(), List.of());
            }
        });
    }

    /** Ears go on the head, the tail chain on the body; Bedrock y is up from the feet, vanilla y is down. A positive x rotation lifts the far end in both. */
    private static Parts bake(int step, JsonObject root) {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition head = mesh.getRoot().addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition body = mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create(), PartPose.ZERO);
        Map<String, PartDefinition> defs = new HashMap<>();
        Map<String, float[]> pivots = new HashMap<>();
        List<String> names = new ArrayList<>();
        for (JsonElement be : root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")) {
            JsonObject bone = be.getAsJsonObject();
            String name = bone.get("name").getAsString(), parent = bone.has("parent") ? bone.get("parent").getAsString() : null;
            float[] p = vec(bone, "pivot"), pp = parent == null ? new float[]{0, 24, 0} : pivots.get(parent);
            float[] rot = bone.has("rotation") ? vec(bone, "rotation") : new float[3];
            CubeListBuilder cubes = CubeListBuilder.create();
            for (JsonElement ce : bone.getAsJsonArray("cubes")) {
                JsonObject c = ce.getAsJsonObject();
                float[] o = vec(c, "origin"), size = vec(c, "size");
                cubes.texOffs(c.getAsJsonObject("uv").getAsJsonObject("north").getAsJsonArray("uv").get(0).getAsInt(), 0)
                        .addBox(o[0] - p[0], p[1] - o[1] - size[1], o[2] - p[2], size[0], size[1], size[2], CubeDeformation.NONE);
            }
            PartDefinition into = parent != null ? defs.get(parent) : name.startsWith("ear") ? head : body;
            defs.put(name, into.addOrReplaceChild(name, cubes, PartPose.offsetAndRotation(p[0] - pp[0], pp[1] - p[1], p[2] - pp[2], (float) Math.toRadians(rot[0]), 0, 0)));
            pivots.put(name, p);
            names.add(name);
        }
        if (step >= 5) {
            CubeListBuilder eyes = CubeListBuilder.create().texOffs(80, 0).addBox(-3, -4, -4.02F, 2, 2, 0).texOffs(84, 0).addBox(1, -4, -4.02F, 2, 2, 0);
            head.addOrReplaceChild("eyes", eyes, PartPose.ZERO);
        }
        ModelPart baked = LayerDefinition.create(mesh, 128, 16).bakeRoot();
        List<ModelPart> ears = new ArrayList<>(), tail = new ArrayList<>();
        List<Float> earRest = new ArrayList<>();
        ModelPart at = baked.getChild("body");
        for (String n : names) {
            if (n.startsWith("ear")) {
                ears.add(baked.getChild("head").getChild(n));
                earRest.add(n.endsWith("_l") ? 1F : -1F);
            } else {
                at = at.getChild(n);
                tail.add(at);
            }
        }
        return new Parts(baked.getChild("head"), baked.getChild("body"), ears, tail, earRest);
    }

    private static float[] vec(JsonObject o, String key) {
        JsonArray a = o.getAsJsonArray(key);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    /** Springs of one player's tail and ears: each third of the tail chases the one before it, a little late and a little too far, so a turn, a jump or a stop runs through it. */
    private static final class Sway {
        final float[] side = new float[3], lift = new float[3];              // radians, each against the part before
        private final float[] yaw = new float[3], yawSpeed = new float[3], up = new float[3], upSpeed = new float[3];
        float ear;
        private float earSpeed, last = Float.NaN;

        void follow(float age, float bodyYaw, float fall, float run) {
            float dt = age - last;
            if (!(dt >= 0 && dt < 10)) {                                       // first sight, or not drawn for a while: start at rest
                java.util.Arrays.fill(yaw, bodyYaw);
                for (float[] a : new float[][]{yawSpeed, up, upSpeed, side, lift}) java.util.Arrays.fill(a, 0);
                ear = earSpeed = 0;
                last = age;
                return;
            }
            if (dt <= 0) return;                                               // a second picture of the same moment (inventory)
            last = age;
            float liftTo = net.minecraft.util.Mth.clamp(-fall * 1.1F, -0.7F, 0.9F) + run * 0.35F, earTo = net.minecraft.util.Mth.clamp(run * 0.25F + Math.abs(fall) * 0.4F, 0, 0.6F);
            int steps = (int) Math.ceil(dt / 0.5F);
            float h = dt / steps;
            for (int k = 0; k < steps; k++) {
                for (int i = 0; i < 3; i++) {
                    float before = i == 0 ? bodyYaw : yaw[i - 1], stiff = 0.16F - 0.035F * i;
                    yawSpeed[i] = (yawSpeed[i] + net.minecraft.util.Mth.wrapDegrees(before - yaw[i]) * stiff * h) * (1 - 0.22F * h);
                    yaw[i] += yawSpeed[i] * h;
                    upSpeed[i] = (upSpeed[i] + ((i == 0 ? liftTo : up[i - 1]) - up[i]) * stiff * h) * (1 - 0.2F * h);
                    up[i] += upSpeed[i] * h;
                }
                earSpeed = (earSpeed + (earTo - ear) * 0.3F * h) * (1 - 0.3F * h);
                ear += earSpeed * h;
            }
            for (int i = 0; i < 3; i++) {
                side[i] = net.minecraft.util.Mth.clamp(net.minecraft.util.Mth.wrapDegrees(yaw[i] - (i == 0 ? bodyYaw : yaw[i - 1])), -50, 50) * net.minecraft.util.Mth.DEG_TO_RAD;
                lift[i] = net.minecraft.util.Mth.clamp(up[i], -0.8F, 1.1F) * (0.5F + 0.25F * i);
            }
        }
    }

    private static final class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float swingAmount, float partial, float age, float yaw, float pitch) {
            Integer step = STEPS.get(p.getUUID());
            if (step == null || p.isInvisible() || !shown() || Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p.position()) > 64 * 64) return;
            Parts parts = parts(step);
            if (parts.head() == null) return;
            // a short ear twitch every few seconds, out of step between players
            float t = (age + (p.getUUID().hashCode() & 127)) % 110;
            float twitch = t < 8 ? (float) Math.sin(t / 8 * Math.PI) * 0.22F : 0;
            Sway s = SWAYS.computeIfAbsent(p.getUUID(), k -> new Sway());
            s.follow(age, net.minecraft.util.Mth.rotLerp(partial, p.yBodyRotO, p.yBodyRot), (float) p.getDeltaMovement().y, Math.min(1, swingAmount));
            for (int i = 0; i < parts.ears().size(); i++) {
                ModelPart ear = parts.ears().get(i);
                ear.zRot = (twitch + s.ear * 0.5F) * parts.earRest().get(i);
                ear.xRot = -s.ear;                                     // laid back by the wind of a run or a fall, and they spring up again
            }
            float amount = 0.04F + Math.min(1, swingAmount) * 0.06F;
            int n = parts.tail().size();
            for (int i = 0; i < n; i++) {
                int third = Math.min(2, i * 3 / n);
                ModelPart part = parts.tail().get(i);
                part.yRot = s.side[third] * 3 / n + (float) Math.sin(age * 0.08F + swing * 0.5F - i * 0.6F) * amount;
                part.xRot = part.getInitialPose().xRot + s.lift[third] * 3 / n + (float) Math.sin(age * 0.05F - i * 0.4F) * 0.02F;
            }
            VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            int overlay = LivingEntityRenderer.getOverlayCoords(p, 0);
            draw(pose, buf, getParentModel().head, parts.head(), light, overlay);
            draw(pose, buf, getParentModel().body, parts.body(), light, overlay);
        }

        private static void draw(PoseStack pose, VertexConsumer buf, ModelPart follow, ModelPart part, int light, int overlay) {
            pose.pushPose();
            follow.translateAndRotate(pose);
            part.render(pose, buf, light, overlay);
            pose.popPose();
        }
    }
}
