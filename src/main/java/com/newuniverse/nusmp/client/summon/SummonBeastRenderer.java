package com.newuniverse.nusmp.client.summon;

import com.newuniverse.nusmp.skill.rules.SummonSpecies;
import com.newuniverse.nusmp.skill.summon.SummonBeast;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.util.Color;

/**
 * Why: draws the Hell Mode summons (docs/summoner_creatures.md): the species of the entity picks the GeckoLib model, the painted sheet and the animation file ({@code summon_<id>}), and the auto-glow layer
 * lights the glow mask (eyes, gems, the Dragon's mouth, the halo). The model files come from {@code tools/blockbench/summoner/gen_summons.py}.
 *
 * <p>Cost (rule 11): client draw only. At most the owner's cap of creatures (default 64 hard) plus one performer; each is 90 to 410 quads and one glow pass; nothing beyond 64 blocks is drawn; the resource
 * locations are built once per species (a table), no allocation per frame. Not seen in a running game by its author.
 */
public final class SummonBeastRenderer extends GeoEntityRenderer<SummonBeast> {
    private static final double CULL = 64.0;
    private static final ResourceLocation[] MODEL = new ResourceLocation[SummonSpecies.values().length], TEXTURE = new ResourceLocation[MODEL.length], ANIM = new ResourceLocation[MODEL.length];
    private static final ResourceLocation[] OLD_MODEL = new ResourceLocation[MODEL.length], OLD_TEXTURE = new ResourceLocation[MODEL.length], OLD_ANIM = new ResourceLocation[MODEL.length];
    /** The first twelve species have an old model; every later one only has the new one. */
    /** 7.x: redone in vanilla-mob style on the owner's yes; the model each replaced stays as summon_<id> and is drawn with newModels off. */
    private static final java.util.Set<String> REDONE = java.util.Set.of("mousey", "denka", "hopper", "amaebi", "chappy", "jack");
    private static final int OLD_COUNT = 12;

    static {
        for (SummonSpecies s : SummonSpecies.values()) {
            int i = s.ordinal();
            OLD_MODEL[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "geo/entity/summon_" + s.id + ".geo.json");
            OLD_TEXTURE[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summon_" + s.id + ".png");
            OLD_ANIM[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "animations/entity/summon_" + s.id + ".animation.json");
            MODEL[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "geo/entity/summon_" + s.id + "_new.geo.json");               // 6.76.0: the new model set (the glow mask is summon_<id>_new_glowmask.png)
            TEXTURE[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/summon_" + s.id + "_new.png");
            ANIM[i] = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "animations/entity/summon_" + s.id + "_new.animation.json");
        }
    }

    /** The card skins of Miren's shop as tints (index 0 = none, white), made once. */
    private static final Color[] SKIN_TINT = new Color[com.newuniverse.nusmp.skill.rules.MirenRules.skinCount() + 1];

    static {
        SKIN_TINT[0] = new Color(0xFFFFFFFF);
        for (int i = 1; i < SKIN_TINT.length; i++) SKIN_TINT[i] = new Color(0xFF000000 | com.newuniverse.nusmp.skill.rules.MirenRules.skin(i).rgb());
    }

    @Override
    public Color getRenderColor(SummonBeast e, float partialTick, int packedLight) {
        int s = e.skin();
        return s > 0 && s < SKIN_TINT.length ? SKIN_TINT[s] : SKIN_TINT[0];
    }

    public SummonBeastRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            private boolean old(SummonBeast e) { return (e.species().ordinal() < OLD_COUNT || REDONE.contains(e.species().id)) && !SummonModelOptions.newModels(); }
            @Override public ResourceLocation getModelResource(SummonBeast e) { return (old(e) ? OLD_MODEL : MODEL)[e.species().ordinal()]; }
            @Override public ResourceLocation getTextureResource(SummonBeast e) { return (old(e) ? OLD_TEXTURE : TEXTURE)[e.species().ordinal()]; }
            @Override public ResourceLocation getAnimationResource(SummonBeast e) { return (old(e) ? OLD_ANIM : ANIM)[e.species().ordinal()]; }
        });
        this.shadowRadius = 0.6f;
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }

    /** Far creatures are skipped; the models can be taller than their box (wings, halo). */
    @Override
    public boolean shouldRender(SummonBeast e, Frustum frustum, double x, double y, double z) { return e.distanceToSqr(x, y, z) < CULL * CULL; }
}
