package com.newuniverse.nusmp.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;

import java.util.function.Consumer;

/**
 * 0.48: this mod's core shaders for items and entities (assets/anime_multiverse/shaders/core). A shader that fails to compile on someone's
 * driver is logged and left null; {@link NURenderTypes} then falls back to a vanilla render type, so the game never breaks
 * over a shader.
 * <ul>
 *   <li>{@code rendertype_demon_void}: the Genesis Demon-Slayer's void (crimson end-portal parallax), format POSITION.</li>
 *   <li>{@code rendertype_zagred_aura}: Zagred's pulsing fresnel rim (purple to crimson), format NEW_ENTITY, additive.</li>
 *   <li>{@code rendertype_dimension_slash}: Yami's Dimension Slash fracture (black core, jagged violet aura, stars), format POSITION_TEX_COLOR,
 *       drawn by {@link NURenderTypes#drawDimensionSlash} for the Dark Slash VFX layer.</li>
 *   <li>{@code spatial_portal} (1.43.0): the 3D portal's refracting event horizon and the faint full-screen warp pulse, format POSITION_TEX_COLOR.</li>
 * </ul>
 */
public final class NUShaders {
    private NUShaders() {}

    private static ShaderInstance demonVoid, zagredAura, dimensionSlash, spatialPortal, gachaInk, colourSwitch;

    public static ShaderInstance demonVoid() { return demonVoid; }
    public static ShaderInstance zagredAura() { return zagredAura; }
    public static ShaderInstance dimensionSlash() { return dimensionSlash; }
    /** 1.43.0: the spatial portal's event horizon / warp pulse (null when it could not be built: the plain translucent gate is used). */
    public static ShaderInstance spatialPortal() { return spatialPortal; }

    /** 7.46.0: the Gacha menu's glass and light: colour times alpha, nothing cut away (null = the vanilla shader is used). */
    public static ShaderInstance gachaInk() { return gachaInk; }

    /** The screen in two colours, {@link com.newuniverse.nusmp.vfx.client.flow.ColourSwitch} (null = it does not play). */
    public static ShaderInstance colourSwitch() { return colourSwitch; }

    public static void register(RegisterShadersEvent e) {
        load(e, "rendertype_demon_void", DefaultVertexFormat.POSITION, s -> demonVoid = s);
        load(e, "rendertype_zagred_aura", DefaultVertexFormat.NEW_ENTITY, s -> zagredAura = s);
        load(e, "rendertype_dimension_slash", DefaultVertexFormat.POSITION_TEX_COLOR, s -> dimensionSlash = s);
        load(e, "spatial_portal", DefaultVertexFormat.POSITION_TEX_COLOR, s -> spatialPortal = s);
        load(e, "gacha_ink", DefaultVertexFormat.POSITION_TEX_COLOR, s -> gachaInk = s);
        load(e, "colour_switch", DefaultVertexFormat.POSITION_TEX, s -> colourSwitch = s);
        com.newuniverse.nusmp.vfx.client.portal.PortalClient.install();                                  // 1.43.0: sounds, Rukh and the shader draw for the 3D gate
        com.newuniverse.nusmp.vfx.client.layer.DarkSlashShaderPass.drawer = NURenderTypes::drawDimensionSlash;      // the Dark Slash layer draws its tear through it
    }

    /** Registers one shader; if it can't be built it is logged and set to null (the vanilla fallback is used). */
    private static void load(RegisterShadersEvent e, String name, VertexFormat format, Consumer<ShaderInstance> loaded) {
        try {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), ResourceLocation.fromNamespaceAndPath("anime_multiverse", name), format), loaded);
        } catch (Exception ex) {
            loaded.accept(null);
            LogUtils.getLogger().error("[anime_multiverse] shader {} failed to load; a vanilla look is used instead", name, ex);
        }
    }
}
