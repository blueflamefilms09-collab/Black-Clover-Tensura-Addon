package com.newuniverse.nusmp.client.gacha;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Why (wiring phase 2): the 3D body parts of the gacha followers (wolf ears and tails, buns, braid, ruff) from docs/owner/art/npc_skins/ID/body_parts.geo.json
 * (Bedrock-style cubes on bones x_head / x_body). Each file is read and baked once on first use (client only), then drawn through the follower's own head and body
 * transforms, so the parts follow the walk and the head turn. Worst case per follower: 19 cubes (about 114 quads), only for followers in view.
 */
public final class GachaBodyParts {
    private GachaBodyParts() {}

    /** The baked parts of one follower: head group, body group and the 128x128 texture. */
    public record Parts(ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm, ModelPart rightLeg, ModelPart leftLeg, ResourceLocation tex) {}

    private static final Parts NONE = new Parts(null, null, null, null, null, null, null);
    private static final Map<String, Parts> CACHE = new HashMap<>(), ARMOUR = new HashMap<>(), PIECES = new HashMap<>();

    /** Approved armour of a follower (assets gacha_armour/ID.geo.json + textures/entity/gacha/ID_armour.png), same baking and cost as the parts: at most 18 cubes per follower. */
    public static Parts armourPiece(String id, String slot) {
        if (!id.startsWith("class_") && !GachaNpcLook.has(id)) return NONE;             // class_: the class armours (classarmour)
        String key = id + "/" + slot;
        Parts p = PIECES.get(key);
        if (p == null) {
            java.util.function.Predicate<String> f = switch (slot) {
                case "head" -> b -> b.equals("armorHead");
                case "chest" -> b -> b.equals("armorBody") || b.equals("armorHoodDown") || b.equals("armorRightArm") || b.equals("armorLeftArm") || b.endsWith("Tail");
                case "chest_up" -> b -> b.equals("armorBody") || b.equals("armorRightArm") || b.equals("armorLeftArm") || b.endsWith("Tail");
                case "legs" -> b -> b.equals("armorRightLeg") || b.equals("armorLeftLeg");
                default -> b -> b.equals("armorRightBoot") || b.equals("armorLeftBoot");
            };
            p = load(id, "gacha_armour/", "_armour", f);
            PIECES.put(key, p);
        }
        return p;
    }

    public static Parts armour(String id) {
        if (!GachaNpcLook.has(id)) return NONE;
        Parts p = ARMOUR.get(id);
        if (p == null) { p = load(id, "gacha_armour/", "_armour", null); ARMOUR.put(id, p); }
        return p;
    }

    public static Parts get(String id) {
        if (!GachaNpcLook.has(id)) return NONE;
        Parts p = CACHE.get(id);
        if (p == null) { p = load(id, "gacha_parts/", "_parts", null); CACHE.put(id, p); }
        return p;
    }

    /** Forget the baked parts (resource reload). */
    public static void clear() { CACHE.clear(); ARMOUR.clear(); PIECES.clear(); }

    private static Parts load(String id, String dir, String suffix, java.util.function.Predicate<String> bones) {
        try {
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", dir + id + ".geo.json");
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(at);
            if (res.isEmpty()) return NONE;
            try (Reader r = res.get().openAsReader()) { return build(id, suffix, bones, JsonParser.parseReader(r).getAsJsonObject()); }
        } catch (Exception e) { return NONE; }
    }

    public static Parts build(String id, String suffix, java.util.function.Predicate<String> bones, JsonObject root) {
        JsonObject geo = root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject desc = geo.getAsJsonObject("description");
        int tw = desc.get("texture_width").getAsInt(), th = desc.get("texture_height").getAsInt();
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        Map<String, PartDefinition> groups = new HashMap<>();
        for (JsonElement be : geo.getAsJsonArray("bones")) {
            JsonObject bone = be.getAsJsonObject();
            if (bones != null && !bones.test(bone.get("name").getAsString())) continue;
            String key = key(bone.get("name").getAsString());
            if (key == null || !bone.has("cubes") || bone.getAsJsonArray("cubes").isEmpty()) continue;
            PartDefinition group = groups.computeIfAbsent(key, k -> top.addOrReplaceChild(k, CubeListBuilder.create(), PartPose.ZERO));
            float[] bp = bone.has("pivot") ? arr(bone, "pivot") : new float[]{0, 24, 0};
            int n = 0;
            for (JsonElement ce : bone.getAsJsonArray("cubes")) {
                JsonObject c = ce.getAsJsonObject();
                float[] o = arr(c, "origin"), s = arr(c, "size");
                boolean rot = c.has("rotation") && c.has("pivot");
                float[] pv = rot ? arr(c, "pivot") : new float[]{o[0], o[1] + s[1], o[2]};
                float[] rr = rot ? arr(c, "rotation") : new float[]{0, 0, 0};
                float inf = c.has("inflate") ? c.get("inflate").getAsFloat() : 0f;
                JsonArray uv = c.getAsJsonArray("uv");
                // Bedrock y is up from the feet, vanilla y is down: flip and measure the box from its own pivot; the group sits on the vanilla part, so offsets are taken from the bone pivot
                CubeListBuilder cb = CubeListBuilder.create().texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt()).mirror(c.has("mirror") && c.get("mirror").getAsBoolean())
                        .addBox(o[0] - pv[0], pv[1] - o[1] - s[1], o[2] - pv[2], s[0], s[1], s[2], new CubeDeformation(inf));
                PartPose pose = PartPose.offsetAndRotation(pv[0] - bp[0], bp[1] - pv[1], pv[2] - bp[2], (float) Math.toRadians(-rr[0]), (float) Math.toRadians(rr[1]), (float) Math.toRadians(-rr[2]));
                group.addOrReplaceChild("c" + key + "_" + bone.get("name").getAsString() + "_" + (n++), cb, pose);
            }
        }
        ModelPart baked = LayerDefinition.create(mesh, tw, th).bakeRoot();
        return new Parts(child(baked, "head"), child(baked, "body"), child(baked, "rightArm"), child(baked, "leftArm"), child(baked, "rightLeg"), child(baked, "leftLeg"),
                ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + id + suffix + ".png"));
    }

    private static ModelPart child(ModelPart root, String k) { return root.hasChild(k) ? root.getChild(k) : null; }

    private static String key(String bone) {
        return switch (bone) {
            case "x_head", "armorHead" -> "head";
            case "x_body", "armorBody", "armorHoodDown" -> "body";
            case "armorRightArm" -> "rightArm";
            case "armorLeftArm" -> "leftArm";
            case "armorRightLeg", "armorRightBoot", "armorRightTail" -> "rightLeg";
            case "armorLeftLeg", "armorLeftBoot", "armorLeftTail" -> "leftLeg";
            default -> null;
        };
    }

    private static float[] arr(JsonObject o, String k) {
        JsonArray a = o.getAsJsonArray(k);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }
}
