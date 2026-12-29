package com.newuniverse.nusmp.client.gacha;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.resources.ResourceLocation;

import java.io.Reader;
import java.util.Map;
import java.util.Optional;

/**
 * Why (6.12.0): builds a humanoid model from an approved Blockbench character (assets/anime_multiverse/gacha_models/NAME.json, written by tools/blockbench/export_game_model.py). Every cube is attached to one of the seven
 * humanoid bones, so the walk, the arm swing and the head turn come from vanilla; Blockbench coordinates (y up, feet at 0) become vanilla ones (y down) here. Built once per resource reload, nothing per frame; the model has
 * about 27 cubes (a few more than a player), drawn only for followers in view (at most 4 per player).
 */
public final class CubeModelLoader {
    private CubeModelLoader() {}

    /** Bone pivots of the vanilla humanoid in vanilla coordinates. */
    private static final Map<String, float[]> PIVOT = Map.of("head", new float[]{0, 0, 0}, "body", new float[]{0, 0, 0}, "right_arm", new float[]{-5, 2, 0}, "left_arm", new float[]{5, 2, 0},
            "right_leg", new float[]{-1.9f, 12, 0}, "left_leg", new float[]{1.9f, 12, 0});

    public static HumanoidModel<?> load(ResourceManager rm, ResourceLocation at) {
        try {
            Optional<Resource> res = rm.getResource(at);
            if (res.isEmpty()) return null;
            try (Reader r = res.get().openAsReader()) { return build(JsonParser.parseReader(r).getAsJsonObject()); }
        } catch (Exception e) { return null; }
    }

    static HumanoidModel<?> build(JsonObject root) {
        JsonArray size = root.getAsJsonArray("texture_size");
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition top = mesh.getRoot();
        top.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        Map<String, PartDefinition> bones = new java.util.HashMap<>();
        for (var en : PIVOT.entrySet()) {
            float[] p = en.getValue();
            bones.put(en.getKey(), top.addOrReplaceChild(en.getKey(), CubeListBuilder.create(), PartPose.offset(p[0], p[1], p[2])));
        }
        int n = 0;
        for (JsonElement el : root.getAsJsonArray("cubes")) {
            JsonObject c = el.getAsJsonObject();
            PartDefinition bone = bones.get(c.get("bone").getAsString());
            float[] pv = PIVOT.get(c.get("bone").getAsString());
            float[] f = arr(c, "from"), t = arr(c, "to");
            boolean rot = c.has("rotation") && !c.get("rotation").isJsonNull();
            float[] o = rot ? arr(c, "origin") : new float[]{f[0], 0, f[2]};
            float ox = o[0], oy = rot ? o[1] : t[1], oz = o[2];
            float[] rr = rot ? arr(c, "rotation") : new float[]{0, 0, 0};
            // the pivot in vanilla space is (ox, 24 - oy, oz); the box is measured from it (y flips, so the top of the box is the smaller y)
            CubeListBuilder cb = CubeListBuilder.create().texOffs(c.getAsJsonArray("uv").get(0).getAsInt(), c.getAsJsonArray("uv").get(1).getAsInt())
                    .addBox(f[0] - ox, oy - t[1], f[2] - oz, t[0] - f[0], t[1] - f[1], t[2] - f[2], new CubeDeformation(c.get("inflate").getAsFloat()));
            PartPose pose = PartPose.offsetAndRotation(ox - pv[0], (24f - oy) - pv[1], oz - pv[2], (float) Math.toRadians(-rr[0]), (float) Math.toRadians(rr[1]), (float) Math.toRadians(-rr[2]));
            bone.addOrReplaceChild("c" + (n++), cb, pose);
        }
        ModelPart baked = LayerDefinition.create(mesh, size.get(0).getAsInt(), size.get(1).getAsInt()).bakeRoot();
        return new HumanoidModel<>(baked);
    }

    private static float[] arr(JsonObject o, String k) {
        JsonArray a = o.getAsJsonArray(k);
        return new float[]{a.get(0).getAsFloat(), a.get(1).getAsFloat(), a.get(2).getAsFloat()};
    }
}
