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
import net.minecraft.sounds.SoundEvents;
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
    private static final Map<UUID, CatSway> SWAYS = new HashMap<>();
    private static float pounce;
    private static boolean theirs;
    private static final Map<Integer, Parts> CACHE = new HashMap<>();
    private static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "textures/entity/black_cat_parts.png");

    record Parts(ModelPart head, ModelPart body, List<ModelPart> ears, List<ModelPart> tail, List<Float> earRest) {}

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
            if (com.newuniverse.nusmp.vfx.client.flow.ThunderFlow.gone(r.getEntity(), r.getPartialTick())) { r.setCanceled(true); return; }      // Blackbolt Step: three ticks as lightning
            if (com.newuniverse.nusmp.vfx.client.flow.ThunderFlow.sink(r.getEntity(), r.getPoseStack(), r.getPartialTick())) return;      // Shadow Prowl: she sinks into her shadow first
            var me = Minecraft.getInstance().player;
            if (STEPS.getOrDefault(r.getEntity().getUUID(), 0) >= 2 && me != null && r.getEntity() != me && r.getEntity().isInvisibleTo(me)) r.setCanceled(true);
        });
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.RenderPlayerEvent.Post r) -> com.newuniverse.nusmp.vfx.client.flow.ThunderFlow.giveBack());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.ClientTickEvent.Post t) -> tick());
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.client.event.sound.PlaySoundEvent s) -> {
            if (s.getSound() == null || com.newuniverse.nusmp.vfx.SolidSpells.flowing()) return;
            var now = s.getOriginalSound();
            if (now.getLocation().getNamespace().equals(NUSMP.MODID) && now.getLocation().getPath().startsWith("black_cat.")) s.setSound(older(now.getLocation().getPath().substring(10), now.getX(), now.getY(), now.getZ()));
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
    static Parts bake(int step, JsonObject root) {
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

    static float[] vec(JsonObject o, String key) {
        JsonArray a = o.getAsJsonArray(key);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }

    /** The springs of every Black Cat in view, once per game tick. One further away or hidden loses its springs and starts again at rest. */
    /** {@code visual.flowingMagic} off: the sound this skill had before it got its own; null = it had none. */
    private static net.minecraft.client.resources.sounds.SoundInstance older(String name, double x, double y, double z) {
        return switch (name) {
            case "reflex" -> older(SoundEvents.PLAYER_ATTACK_SWEEP, 0.7f, 1.7f, x, y, z);
            case "prowl" -> older(SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.7f, 0.6f, x, y, z);
            case "charge_1" -> older(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, 0.95f, x, y, z);
            case "charge_2" -> older(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, 1.2f, x, y, z);
            case "charge_3" -> older(SoundEvents.AMETHYST_BLOCK_CHIME, 0.6f, 1.45f, x, y, z);
            case "lash_1", "lash_2", "lash_3" -> older(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.4f, 1.7f, x, y, z);
            case "domain" -> older(SoundEvents.LIGHTNING_BOLT_IMPACT, 0.35f, 1.5f, x, y, z);
            case "roar" -> older(SoundEvents.RAVAGER_ROAR, 1.2f, 0.75f, x, y, z);
            default -> null;
        };
    }
    private static net.minecraft.client.resources.sounds.SoundInstance older(net.minecraft.sounds.SoundEvent s, float volume, float pitch, double x, double y, double z) {
        return new net.minecraft.client.resources.sounds.SimpleSoundInstance(s, net.minecraft.sounds.SoundSource.PLAYERS, volume, pitch, net.minecraft.util.RandomSource.create(), x, y, z);
    }

    private static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.isPaused() || STEPS.isEmpty()) return;
        var eye = mc.gameRenderer.getMainCamera().getPosition();
        for (UUID id : STEPS.keySet()) {
            var p = mc.level.getPlayerByUUID(id);
            if (p == null || !shown() || eye.distanceToSqr(p.position()) > 64 * 64) { SWAYS.remove(id); continue; }
            SWAYS.computeIfAbsent(id, k -> new CatSway(p.yBodyRot)).tick(p.yBodyRot, (float) (p.getY() - p.yo), Math.min(1, p.walkAnimation.speed()), p.isPassenger(), p.isVisuallySwimming() || p.isFallFlying());
        }
    }

    static final class Layer extends RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> {
        Layer(RenderLayerParent<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>> parent) { super(parent); }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, AbstractClientPlayer p, float swing, float swingAmount, float partial, float age, float yaw, float pitch) {
            Integer step = STEPS.get(p.getUUID());
            if (step != null) com.newuniverse.nusmp.vfx.client.flow.BondFlow.plates(pose, buffers, light, p, getParentModel(), partial);      // Sword Armour
            if (step != null) { pose.pushPose(); getParentModel().body.translateAndRotate(pose); com.newuniverse.nusmp.vfx.client.flow.ThunderFlow.body(p, pose); pose.popPose(); }      // the tails of Storm Charge hang on it
            if (step == null || p.isInvisible() || !shown() || Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().distanceToSqr(p.position()) > 64 * 64) return;
            Parts parts = parts(step);
            if (parts.head() == null) return;
            // a short ear twitch every few seconds, out of step between players
            float t = (age + (p.getUUID().hashCode() & 127)) % 110;
            float twitch = t < 8 ? (float) Math.sin(t / 8 * Math.PI) * 0.22F : 0;
            CatSway s = SWAYS.get(p.getUUID());
            float lay = s == null ? 0 : s.ear(partial);
            for (int i = 0; i < parts.ears().size(); i++) {
                ModelPart ear = parts.ears().get(i);
                ear.zRot = (twitch + lay * 0.5F) * parts.earRest().get(i);
                ear.xRot = -lay;                                     // laid back by the wind of a run or a fall, and they spring up again
            }
            swing(parts, s, swing, swingAmount, partial, age);
            VertexConsumer buf = buffers.getBuffer(RenderType.entityCutoutNoCull(TEXTURE));
            int overlay = LivingEntityRenderer.getOverlayCoords(p, 0);
            draw(pose, buf, getParentModel().head, parts.head(), light, overlay);
            draw(pose, buf, getParentModel().body, parts.body(), light, overlay);
        }

        /** Sways the tail chain (also the Saiyan tail). */
        static void swing(Parts parts, CatSway s, float swing, float swingAmount, float partial, float age) {
            float amount = 0.04F + Math.min(1, swingAmount) * 0.06F, seat = s == null ? 0 : s.seat(partial), prone = s == null ? 0 : s.prone(partial);
            int n = parts.tail().size();
            for (int i = 0; i < n; i++) {
                int third = Math.min(2, i * 3 / n);
                ModelPart part = parts.tail().get(i);
                part.yRot = (s == null ? 0 : s.side(third, partial)) * 3 / n + (float) Math.sin(age * 0.08F + swing * 0.5F - i * 0.6F) * amount;
                // lying flat: back along the legs, just above them; any higher and the tip goes through the roof of a one block gap
                float rest = net.minecraft.util.Mth.lerp(prone, part.getInitialPose().xRot, i == 0 ? -0.96F : i == 1 ? -0.23F : i < 6 ? 0 : 0.02F);
                part.xRot = rest + (s == null ? 0 : s.lift(third, partial)) * 3 / n + (float) Math.sin(age * 0.05F - i * 0.4F) * 0.02F
                        + seat * (i == 0 ? 0.85F : -0.08F);           // seated: out over the back of the mount, not through it
            }
        }

        static void draw(PoseStack pose, VertexConsumer buf, ModelPart follow, ModelPart part, int light, int overlay) {
            pose.pushPose();
            follow.translateAndRotate(pose);
            part.render(pose, buf, light, overlay);
            pose.popPose();
        }
    }
}
