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
    public record Parts(ModelPart head, ModelPart body, ResourceLocation tex) {}

    private static final Parts NONE = new Parts(null, null, null);
    private static final Map<String, Parts> CACHE = new HashMap<>();

    public static Parts get(String id) {
        if (!GachaNpcLook.has(id)) return NONE;
        Parts p = CACHE.get(id);
        if (p == null) { p = load(id); CACHE.put(id, p); }
        return p;
    }

    /** Forget the baked parts (resource reload). */
    public static void clear() { CACHE.clear(); }

    private static Parts load(String id) {
        try {
            ResourceLocation at = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "gacha_parts/" + id + ".geo.json");
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(at);
            if (res.isEmpty()) return NONE;
            try (Reader r = res.get().openAsReader()) { return build(id, JsonParser.parseReader(r).getAsJsonObject()); }
        } catch (Exception e) { return NONE; }
    }

    static Parts build(String id, JsonObject root) {
        JsonObject geo = root.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
        JsonObject desc = geo.getAsJsonObject("description");
        int tw = desc.get("texture_width").getAsInt(), th = desc.get("texture_height").getAsInt();
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        boolean hasHead = false, hasBody = false;
        for (JsonElement be : geo.getAsJsonArray("bones")) {
            JsonObject bone = be.getAsJsonObject();
            String name = bone.get("name").getAsString();
            boolean head = name.equals("x_head");
            if (!head && !name.equals("x_body")) continue;
            if (head) hasHead = true; else hasBody = true;
            PartDefinition group = top.addOrReplaceChild(head ? "head" : "body", CubeListBuilder.create(), PartPose.ZERO);
            int n = 0;
            for (JsonElement ce : bone.getAsJsonArray("cubes")) {
                JsonObject c = ce.getAsJsonObject();
                float[] o = arr(c, "origin"), s = arr(c, "size");
                boolean rot = c.has("rotation") && c.has("pivot");
                float[] pv = rot ? arr(c, "pivot") : new float[]{o[0], o[1] + s[1], o[2]};
                float[] rr = rot ? arr(c, "rotation") : new float[]{0, 0, 0};
                float inf = c.has("inflate") ? c.get("inflate").getAsFloat() : 0f;
                JsonArray uv = c.getAsJsonArray("uv");
                // Bedrock y is up from the feet, vanilla y is down from the neck (the bone pivot is y 24): flip and measure the box from its own pivot
                CubeListBuilder cb = CubeListBuilder.create().texOffs(uv.get(0).getAsInt(), uv.get(1).getAsInt())
                        .addBox(o[0] - pv[0], pv[1] - o[1] - s[1], o[2] - pv[2], s[0], s[1], s[2], new CubeDeformation(inf));
                PartPose pose = PartPose.offsetAndRotation(pv[0], 24f - pv[1], pv[2], (float) Math.toRadians(-rr[0]), (float) Math.toRadians(rr[1]), (float) Math.toRadians(-rr[2]));
                group.addOrReplaceChild("c" + (n++), cb, pose);
            }
        }
        ModelPart baked = LayerDefinition.create(mesh, tw, th).bakeRoot();
        return new Parts(hasHead ? baked.getChild("head") : null, hasBody ? baked.getChild("body") : null,
                ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/gacha/" + id + "_parts.png"));
    }

    private static float[] arr(JsonObject o, String k) {
        JsonArray a = o.getAsJsonArray(k);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }
}
