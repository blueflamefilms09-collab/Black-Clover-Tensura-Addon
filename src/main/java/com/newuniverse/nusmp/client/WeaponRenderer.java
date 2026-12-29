package com.newuniverse.nusmp.client;

import com.newuniverse.nusmp.mesh.MeshText;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import com.newuniverse.nusmp.visual.grip.GripState;
import com.newuniverse.nusmp.client.relics.item.HandWrap;
import com.newuniverse.nusmp.client.relics.item.ItemStateVariants;
import com.newuniverse.nusmp.client.relics.item.OversizeGuard;
import com.newuniverse.nusmp.client.relics.item.VariantRules;
import com.newuniverse.nusmp.client.relics.item.WeaponClasses;
import com.newuniverse.nusmp.client.relics.item.WeaponNormaliser;
import com.newuniverse.nusmp.client.relics.item.WeaponOrientation;
import com.newuniverse.nusmp.client.greed.GreedHandsClient;
import com.newuniverse.nusmp.greed.GreedHands;
import com.newuniverse.nusmp.item.NUItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.io.BufferedReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 0.50: every Black Clover weapon (and the relics) in 3D, to the Genesis Demon-Slayer's standard ({@link DemonSlayerRenderer}). The inventory
 * keeps each weapon's old icon (anime_multiverse:item/&lt;id&gt;_icon, the old item model unchanged); in hand, on the ground, in frames and
 * on mobs the weapon is a pixel-built model:
 * <ul>
 *   <li><b>Mesh:</b> assets/anime_multiverse/weapon_meshes/&lt;id&gt;.txt from tools/gen_weapon_models.py (beveled blades with a ridge,
 *       extruded pixel guards, boxed grips and pommels), placed on the old sprite's diagonal so the old display transforms fit.</li>
 *   <li><b>Skin:</b> textures/entity/weapon/&lt;id&gt;.png (cutout, with the enchantment glint).</li>
 *   <li><b>Glow:</b> textures/entity/weapon/&lt;id&gt;_glow.png drawn additive and full bright, its tint pulsing (runes, edges,
 *       gems).</li>
 *   <li><b>Void:</b> Asta's demon swords show the crimson dimensional void through their notches and broken patches
 *       ({@link NURenderTypes#demonVoid()}).</li>
 * </ul>
 * <p>
 * 1.29.0, size and orientation: every mesh follows one convention (mesh -x is forward, the tip is up-forward; docs/weapon_scale_orientation.md,
 * {@link WeaponOrientation}). tools/relics/weapon_fixes.json corrects the shipped meshes offline; {@link WeaponNormaliser} is the per-game
 * safety net: when a mesh loads it is checked against its class ({@link WeaponClasses}, assets/anime_multiverse/weapon_classes.json, else a keyword guess of
 * the id) and, if it is far too small, tip-down or has its head toward the player, it is scaled up to the class minimum / turned over / mirrored, with
 * one log line per corrected mesh. 1.34.0 (the owner's screenshot 68: a sword held by its blade): a sword-like mesh with its hilt at the far end is turned over
 * along its length (the directive {@code grip <fraction>} states where the grip is; without it the thin-end geometry decides), and the size table is the
 * larger one of the size rule (greatswords 2.2 to 3 blocks, spears 2.8 to 3.6, items 0.5 to 0.9). A mesh with the directive {@code orient manual} (or a model json with {@code "nusmp_display_preset": "manual"}) is
 * never touched; {@code orient <rotZ degrees> <flipX 0|1>} applies an explicit turn / mirror at load.
 * <p>
 * Preview without the game: python tools/item_preview/preview_weapons.py (sizes and orientation: python tools/relics/audit_weapon_scale.py).
 */
public class WeaponRenderer extends BlockEntityWithoutLevelRenderer {
    /** The weapons and relics drawn this way (each needs a mesh, a skin, and an &lt;id&gt;_icon model). */
    static final List<Supplier<? extends Item>> BASE_WEAPONS = List.of(
            NUItems.DEMON_SLASHER_KATANA, NUItems.MIASMA_KATANA, NUItems.SPELL_FORGED_RAPIER, NUItems.SEVERING_GREATSWORD,
            NUItems.DEMON_DWELLER, NUItems.DEMON_DESTROYER, NUItems.LICHT_DWELLER, NUItems.LICHT_DESTROYER,
            NUItems.RIMEHEART_RUNEBLADE, NUItems.OTHERWORLD_TRIDENT, NUItems.MAGIC_TOOL_SWORD, NUItems.MAGIC_TOOL_SPEAR,
            NUItems.COMMUNICATION_DEVICE, NUItems.RUNE_STONE, NUItems.SPIRIT_CHARM, NUItems.BOND_THREAD, NUItems.FORTUNE_DIE,
            NUItems.GRIMOIRE_CHAIN, NUItems.ANTI_BIRD_CHARM, NUItems.RECOVERY_SALVE, NUItems.WRITTEN_CONSENT, NUItems.DEVIL_CONTRACT,
            NUItems.GAUCHE_MIRROR, NUItems.LAST_WORD, NUItems.ELSDOCIA, NUItems.SHROUD_OF_MARGINS, NUItems.CIRCLET_OF_THOUGHT,
            NUItems.QUICKLINGS_IVY, NUItems.MAGEBANE_LONGSWORD, NUItems.PRISM_BLADE, NUItems.THUNDERCLEAVE, NUItems.BLOODBOUND_KATANA,
            NUItems.PERMAFROST_SABRE, NUItems.CYCLONE_RAPIER, NUItems.BOLT_THROWER, NUItems.CROSSBOW_OF_SWIFT_DEATH,
            NUItems.CLUB_OF_ROT, NUItems.DOOM_HAMMER,
            NUItems.MAGEBANE_SHIELD, NUItems.WEAPON_OF_RESURGENCE, NUItems.BROOCH_PIN, NUItems.HAND_OF_PROVIDENCE, NUItems.BUTCHER_CLEAVER,
            com.newuniverse.nusmp.dungeon.nexus.relic.RelicItems.GLUTTON_CHALICE, com.newuniverse.nusmp.dungeon.nexus.relic.RelicItems.DEVIL_BOUND_SHEATH, com.newuniverse.nusmp.dungeon.nexus.relic.RelicItems.GAMBLERS_GRIMOIRE_PAGE,
            com.newuniverse.nusmp.dungeon.nexus.relic.RelicItems.AMULET_OF_THE_JUGGERNAUTS_BLINDNESS,      // 1.22.0
            com.newuniverse.nusmp.arena.ArenaSystem.HOURGLASS,      // 1.46.0: the Hourglass of the Final Hour
            com.newuniverse.nusmp.labyrinth.mega.guard.GuardRegistry.MANA_CORE,      // 1.54.0: the Mana Core of a Mega-Dungeon sector's Guardian
            com.newuniverse.nusmp.arc.world.ArcWorldItems.CHRONICLE_SIGIL,      // 1.61.0: the Chronicle Sigil
            NUItems.DARK_MASTER_STAFF, NUItems.DEATH_GAZE, NUItems.ELDERS_SPEAR, NUItems.NAMELESS_SCEPTRE,      // the four Nameless dungeon weapons had a mesh but were never in this list: invisible
            NUItems.WAXING_MOONBLADE, NUItems.WANING_MOONBLADE);      // 6.77.0 (owner: the Waxing Moonblade was invisible): 6.21.0 gave them a mesh and a builtin/entity model but never this list

    /** 1.24.0: the old list plus every 3D relic of Relics of Many Worlds. */
    static final List<Supplier<? extends Item>> WEAPONS = java.util.stream.Stream.of(BASE_WEAPONS.stream(), com.newuniverse.nusmp.relics.RelicCatalog.model3dItems().stream(),
            com.newuniverse.nusmp.heroweapon.HeroItems.all().stream(), com.newuniverse.nusmp.labyrinth.loot.LootItems.renderables().stream(), com.newuniverse.nusmp.fairytail.storm.StormBoot.renderables().stream(), com.newuniverse.nusmp.firecast.FireCastBoot.renderables().stream(), com.newuniverse.nusmp.shishou.ShishouItems.renderables().stream(), com.newuniverse.nusmp.greed.GreedItems.renderables().stream(), com.newuniverse.nusmp.spiritblades.SpiritBladesBoot.renderables().stream(), com.newuniverse.nusmp.valkyrielance.ValkyrieLanceBoot.renderables().stream(), com.newuniverse.nusmp.sinweapons.SinWeaponBoot.renderables().stream(), com.newuniverse.nusmp.lords.LordItems.renderables().stream(), com.newuniverse.nusmp.manacore.CoreItems.renderables().stream(), com.newuniverse.nusmp.beastwill.BeastWillItems.renderables().stream(), com.newuniverse.nusmp.bossdrops.BossDropItems.renderables().stream(), java.util.stream.Stream.<Supplier<? extends Item>>of(NUItems.EMBERWAKE_STAFF, NUItems.RIMEFANG_DAGGER, NUItems.STARLESS_ORRERY, NUItems.BASTION_AEGIS, NUItems.SANGUINE_REGALIA, NUItems.VEILBOW, NUItems.BROKENBOND, NUItems.CAIRNBREAKER_MAUL, NUItems.MONOLITH_SHIELD, NUItems.CANTORS_CINDERSTAFF, NUItems.ZEPHYRS_SIGH, NUItems.AURORA_TONIC_TRAY, NUItems.AURORA_LANTERN, NUItems.NIGHTFALLS_REACH, NUItems.SERAPH_WING_HALBERD, NUItems.TIMEKEEPERS_BULWARK, NUItems.SUNBRAND)).flatMap(s -> s).toList();      // 1.62.0: + the 21 hero weapons; 3.51.0: + the 24 rank Mana Cores (manacore/CoreItems.renderables(), meshes from tools/gen_mana_core_models.py); the Beast Will Core (docs/solid_cores.md)

    static final int BODY = 0, VOID = 1, GLOW = 2;

    private static WeaponRenderer instance;
    private static final Map<String, Mesh> MESHES = new HashMap<>();
    /** The class table and the id to class map (assets/anime_multiverse/weapon_classes.json), read once per resource reload. */
    private static WeaponClasses classes;

    public WeaponRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    public static void init(IEventBus modBus) {
        modBus.addListener(WeaponRenderer::registerExtensions);
        modBus.addListener(WeaponRenderer::registerModels);
        com.newuniverse.nusmp.client.motion.SwingRuntime.init();                                            // 4.48.0: the cleanup tick and the logout clear of the whip / flail swing motion
        // docs/solid_cores.md: the flat icon of a Beast Will Core is neutral grey; this tints it with the colour of the core's will (the 3D orb is tinted in renderByItem)
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> e.register((stack, tintIndex) -> tintIndex == 0 ? com.newuniverse.nusmp.beastwill.BeastCoreLook.iconArgb(coreWill(stack)) : 0xFFFFFFFF,
                com.newuniverse.nusmp.beastwill.BeastWillItems.CORE.get()));
        modBus.addListener((ModelEvent.BakingCompleted e) -> { MESHES.clear(); RemadeLooks.clear(); ShieldStrapRenderer.clear(); classes = null; WeaponGrip.clear(); ItemStateVariants.clearCache(); WeaponUpgrade.clear(); });     // a resource reload re-reads the meshes (1.102.0: and the upgraded ones)
        // 1.15.0: the Magebane Shield is a real shield; this is vanilla's own "blocking" predicate, which swaps in the raised-shield model
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(ShieldClient::registerBlocking));      // 1.110.0: the same predicate on every shield-class item (below it stays for the Magebane Shield as before)
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> ItemProperties.register(NUItems.MAGEBANE_SHIELD.get(),
                ResourceLocation.withDefaultNamespace("blocking"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F)));
    }

    static void registerExtensions(RegisterClientExtensionsEvent e) {
        IClientItemExtensions ext = new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (instance == null) instance = new WeaponRenderer();
                return instance;
            }

            /** 1.25.0: a loaded relic crossbow is held at the ready like vanilla's (vanilla checks Items.CROSSBOW; this is the hook it leaves for other items). */
            @Override
            public net.minecraft.client.model.HumanoidModel.ArmPose getArmPose(net.minecraft.world.entity.LivingEntity holder, net.minecraft.world.InteractionHand hand, ItemStack stack) {
                if (stack.getItem() instanceof net.minecraft.world.item.CrossbowItem && !holder.swinging && net.minecraft.world.item.CrossbowItem.isCharged(stack))
                    return net.minecraft.client.model.HumanoidModel.ArmPose.CROSSBOW_HOLD;
                // 1.63.0: a drawn bow of the mod (class bow) is held in vanilla's bow pose whatever its use animation is (a relic bow answers NONE), so the arm is never left mis-posed
                if (holder.isUsingItem() && holder.getUseItem() == stack && "bow".equals(classes().className(BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath())))
                    return net.minecraft.client.model.HumanoidModel.ArmPose.BOW_AND_ARROW;
                return null;
            }
        };
        for (Supplier<? extends Item> item : WEAPONS) com.newuniverse.nusmp.client.ClientExt.register(e, ext, item.get());
    }

    static void registerModels(ModelEvent.RegisterAdditional e) {
        for (Supplier<? extends Item> item : WEAPONS) e.register(icon(BuiltInRegistries.ITEM.getKey(item.get()).getPath()));
    }

    /** The will id of a Beast Will Core stack ("" for a bare core), null for any other item (docs/solid_cores.md). */
    private static String coreWill(ItemStack stack) {
        if (!(stack.getItem() instanceof com.newuniverse.nusmp.beastwill.BeastWillCoreItem)) return null;
        com.newuniverse.nusmp.beastwill.BeastWillComponents.Core c = com.newuniverse.nusmp.beastwill.BeastWillComponents.of(stack);
        return c == null ? "" : c.will();
    }

    static ModelResourceLocation icon(String id) { return ModelResourceLocation.standalone(DemonSlayerRenderer.rl("item/" + id + "_icon")); }

    /** The icon a Djinn weapon had before its remake (registered by DjinnWeaponClient): only in the add-on Classic Looks, shown with the old model (vassalForms.classicKatanas). */
    public static ModelResourceLocation classicIcon(String id) { return ModelResourceLocation.standalone(DemonSlayerRenderer.rl("item/classic_relic/" + id + "_icon")); }

    private static BakedModel iconModel(String id) {
        net.minecraft.client.resources.model.ModelManager models = Minecraft.getInstance().getModelManager();
        if (id.startsWith("djinn_weapon_") && com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicKatanas()) {
            BakedModel old = models.getModel(classicIcon(id));
            if (old != models.getMissingModel()) return old;
        }
        return models.getModel(icon(id));
    }

    /**
     * An item's inventory icon model with its overrides applied. This renderer draws the {@code _icon} model directly, which skips the override lookup,
     * so an item whose icon switches on a property (a state, an angle) must pass the icon through here first. (It lived in the Dungeon Delving Gear's
     * client class until 1.58.0; the lantern and the compass went with the Living Dungeon, the helper stayed.)
     */
    static BakedModel resolveIcon(BakedModel icon, ItemStack stack) {
        Minecraft mc = Minecraft.getInstance();
        BakedModel resolved = icon.getOverrides().resolve(icon, stack, mc.level, mc.player, 0);
        return resolved == null ? icon : resolved;
    }

    /** The mesh id of a stack: Marid's Valor in its liquid state (1.24.0) draws the liquid blade; everything else is just {@code id}. */
    static String meshId(ItemStack stack, String id) {
        if (stack.getItem() instanceof com.newuniverse.nusmp.shishou.ShishouItem) {                      // shinso rework: Form Transformation draws the form's own model
            com.newuniverse.nusmp.shishou.ShishouForms f = com.newuniverse.nusmp.shishou.ShishouComponents.form(stack);
            if (f.mesh != null && com.newuniverse.nusmp.shishou.ShishouConfig.realForms() && mesh(f.mesh) != null) return f.mesh;
        }
        if (id.equals("marids_valor")) {
            net.minecraft.world.item.component.CustomData d = stack.get(net.minecraft.core.component.DataComponents.CUSTOM_DATA);
            if (d != null && d.copyTag().getCompound("nusmp_w1").getLong("state") == 1L) return "marids_valor_liquid";
        }
        // 4.23.0: a hero weapon in a form with a model of its own draws <id>__<form> (heroweapon.formModels; never with the classic models); no such mesh: the curse look / base look below
        if (stack.getItem() instanceof com.newuniverse.nusmp.heroweapon.HeroWeaponItem) {
            String form = com.newuniverse.nusmp.heroweapon.HeroComponents.form(stack);
            if (!"base".equals(form) && com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.formModels() && !com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicModels()) {
                String formMesh = formMeshId(id, form);
                if (mesh(formMesh) != null) return formMesh;
            }
        }
        // 1.62.0: a hero weapon in a curse form (its stack says look=curse) is drawn from its <id>_curse mesh and skins; without that mesh it keeps the base look
        if (stack.getItem() instanceof com.newuniverse.nusmp.heroweapon.HeroWeaponItem && "curse".equals(com.newuniverse.nusmp.heroweapon.HeroComponents.look(stack)) && mesh(id + "_curse") != null)
            return id + "_curse";
        if (id.equals("black_sword_greed_staff")) {                                  // Twilight Healing: the demon arm while the server's mark lasts
            Long until = stack.get(com.newuniverse.nusmp.greed.GreedComponents.MONSTER_UNTIL.get());
            var level = Minecraft.getInstance().level;
            if (until != null && level != null && level.getGameTime() < until && mesh("black_sword_greed_staff_monster") != null) return "black_sword_greed_staff_monster";
        }
        return GodMeleeBRender.meshFor(id);                                        // 1.102.0: the nine upgraded God melee weapons draw their up/<id> mesh while visual.upgrade is on (the old mesh is the fallback)
    }

    private static final java.util.HashMap<String, java.util.HashMap<String, String>> FORM_IDS = new java.util.HashMap<>();

    /** {@code <id>__<form>}, joined once per (weapon, form) so a frame never allocates; bounded (a form id comes from the server). */
    static String formMeshId(String id, String form) {
        java.util.HashMap<String, String> byForm = FORM_IDS.get(id);
        if (byForm == null) {
            if (FORM_IDS.size() > 256) FORM_IDS.clear();
            byForm = new java.util.HashMap<>();
            FORM_IDS.put(id, byForm);
        }
        String joined = byForm.get(form);
        if (joined == null) {
            if (byForm.size() > 64) byForm.clear();
            joined = id + "__" + form;
            byForm.put(form, joined);
        }
        return joined;
    }

    /** True for a Vassal Carriage item in a hand whose owner's carriage stands in the world: nothing is drawn (the item stays in the slot and the inventory). One map read per frame. */
    private static boolean carriageStands(ItemStack stack, ItemDisplayContext ctx, Minecraft mc) {
        if (ctx != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND && ctx != ItemDisplayContext.FIRST_PERSON_LEFT_HAND && ctx != ItemDisplayContext.THIRD_PERSON_RIGHT_HAND && ctx != ItemDisplayContext.THIRD_PERSON_LEFT_HAND) return false;
        if (mc.level == null || !(stack.getItem() instanceof com.newuniverse.nusmp.heroweapon.HeroWeaponItem) || com.newuniverse.nusmp.heroweapon.HeroItems.kindOf(stack) != com.newuniverse.nusmp.heroweapon.HeroKind.CARRIAGE) return false;
        if (!com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.carriageInWorld()) return false;
        String owner = com.newuniverse.nusmp.heroweapon.HeroComponents.owner(stack);
        if (owner.isEmpty()) return false;
        try {
            return com.newuniverse.nusmp.heroweapon.weapon.carriage.CarriageEntity.standingFor(java.util.UUID.fromString(owner), mc.level.getGameTime());
        } catch (IllegalArgumentException badOwner) {
            return false;
        }
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext ctx, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        String id = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
        if (carriageStands(stack, ctx, mc)) return;                                       // 5.0.0: the carriage is in the world, so the item is not in the hand (vassalForms.carriageInWorld)
        if (ctx == ItemDisplayContext.GUI && GodMeleeBRender.gui(id, pose, buffers, light, overlay)) return;                // 1.102.0: visual.guiModel (off by default): the upgraded model in the slot
        // 1.25.0: the draw / load stage of a bow or crossbow and the Genesis / five-leaf variants pick the mesh (client/relics/item)
        ItemStateVariants.Result state = ctx == ItemDisplayContext.GUI ? null
                : ItemStateVariants.resolve(stack, twinMesh(meshId(stack, id), id, ctx), ctx, m -> mesh(m) != null);
        if (state != null && com.newuniverse.nusmp.client.relics.item.vu.VuRenderer.draw(stack, state.meshId(), ctx, pose, buffers, light, overlay)) return;      // 1.102.0 genesis_weapons upgrade: the upgraded mesh of this id (client flag visual.upgrade), else the old mesh below
        if (state == null && com.newuniverse.nusmp.client.relics.item.vu.VuRenderer.drawGui(stack, id, pose, buffers, light, overlay)) return;      // the tilted 3D model in the inventory (client flag visual.guiModel, off by default)
        Mesh mesh = state == null ? null : mesh(state.meshId());
        int upTier = mesh == null ? -1 : GodMeleeBRender.tier(state.meshId(), pose);                                         // 1.102.0: the level of detail of an upgraded weapon (-1 = not one)
        if (upTier >= com.newuniverse.nusmp.client.vupgrade.godb.UpgradeMath.TIER_LOD) mesh = GodMeleeBRender.lod(mesh, state.meshId());
        if (mesh != null && mesh.up != null) mesh = WeaponUpgrade.pick(mesh, pose.last().pose());             // 1.102.0: the low-detail mesh of an upgraded weapon from 12 blocks, without its glow from 24
        if (mesh == null) {                                                        // the inventory (or a missing mesh): the old icon
            BakedModel icon = resolveIcon(iconModel(id), stack);
            pose.pushPose();
            pose.translate(0.5f, 0.5f, 0.5f);                                      // render() translates by -0.5 again
            mc.getItemRenderer().render(stack, ctx, false, pose, buffers, light, overlay, icon);
            pose.popPose();
            return;
        }
        float time = mc.level == null ? 0 : mc.level.getGameTime() + mc.getTimer().getGameTimeDeltaPartialTick(false);
        pose.pushPose();
        int gripCtx = mesh.grip != null && mesh.shield == null ? WeaponGrip.index(ctx) : -1;
        float[] gripShift = gripCtx < 0 ? null : mesh.grip.shift(gripCtx, mesh.ox, mesh.oy, mesh.angle, mesh.scale, mesh.ymin);      // null: the old placement (other contexts, a shield, no grip found, -Danime_multiverse.weaponGrip=off)
        boolean tpHand = ctx == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND || ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND;
        HandWrap.Wrap wrap = tpHand ? HandWrap.of(id) : null;
        boolean glove = state != null && GreedHands.isGloves(id) && GreedHandsClient.twinLook(id) && (tpHand || ctx.firstPerson());          // the Black Sword Greed's gauntlets: a glove on each hand (HandWrap.glove)
        if (glove) wrap = tpHand ? HandWrap.glove(state.meshId()) : HandWrap.GLOVE_FP;
        if (wrap != null) gripShift = null;                                         // 1.111.0: a worn glove has its own origin
        if (glove && wrap != null) {
            gloveFrame(pose, stack, ctx, wrap);
        } else if (wrap != null) {                                                 // 1.71.0: worn on the hand, not held (client/relics/item/HandWrap)
            pose.translate(0.5f, 0.5f, 0.5f);                                      // the hand's own origin; the layer has already moved to the grip point
            pose.translate(0f, -HandWrap.ORIGIN_FORWARD / 16f, (HandWrap.ORIGIN_DOWN_ARM - wrap.mouthPx()) / 16f);
            if (ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND) pose.mulPose(Axis.ZP.rotationDegrees(180f));          // item +x is the inside of the left arm: turn the same glove about the arm
            pose.mulPose(wrap.quaternion());
            pose.scale(wrap.sx(), wrap.sy(), wrap.sz());
        } else if (ctx.firstPerson() && mesh.shield == null) {                     // 1.110.0: a shield is held like vanilla's (its frame below), at vanilla's first-person size; 1.25.0: an oversized weapon never goes through the camera (tools/relics/display_presets.py is the rule)
            float k = OversizeGuard.factor(mesh.length, pose.last().pose().getScale(new Vector3f()).x);
            if (k < 1f) {
                float[] gs = gripShift;                                            // 1.111.0: shrink about the point the hand holds (the grip lands there below), else about the old quarter point
                float px = gs != null ? gs[3] : mesh.gripX, py = gs != null ? gs[4] : mesh.gripY, pz = gs != null ? gs[5] : 0.5f;
                pose.translate(px, py, pz);
                pose.scale(k, k, k);
                pose.translate(-px, -py, -pz);
            }
        }
        float bowK = wrap == null && mesh.shield == null && (tpHand || ctx.firstPerson()) ? bowFactor(mesh, ctx.firstPerson()) : 1f;      // visual.bigBows: a bow of the mod is drawn bigger in the hand, about the point the hand holds (1 = as before)
        if (bowK != 1f) {
            float[] gs = gripShift;
            float px = gs != null ? gs[3] : mesh.gripX, py = gs != null ? gs[4] : mesh.gripY, pz = gs != null ? gs[5] : 0.5f;
            pose.translate(px, py, pz);
            pose.scale(bowK, bowK, bowK);
            pose.translate(-px, -py, -pz);
        }
        if (wrap == null && mesh.shield != null) {                                 // 1.110.0: a shield sits on vanilla's shield frame (visual/shields/ShieldFrame), so vanilla's display values turn it the vanilla way
            float[] sf = ctx.firstPerson() && mesh.shieldFp != null && com.newuniverse.nusmp.visual.shields.ShieldFrame.firstPersonVanillaSize() ? mesh.shieldFp : mesh.shield;      // 4.36.2: in first person a shield is the size of vanilla's, not the 1.3-wide box (it filled the screen)
            if (com.newuniverse.nusmp.visual.shields.ShieldStraps.wornBy(mesh.id, com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicKatanas()))
            ShieldStrapRenderer.draw(pose.last(), buffers, mesh, ctx, sf, stack, light, overlay);       // 4.72.0: the arm straps, on the item frame before the mesh is fitted (visual.shieldStraps; they are not part of the fit)
            pose.translate(sf[1], sf[2], sf[3] + ("shishou_shield".equals(mesh.id) ? 0f : com.newuniverse.nusmp.visual.shields.ShieldFrame.armGap()));       // 4.71.2: a little off the arm; Shishou's thin plate sits on it (owner)
            pose.scale(sf[0], sf[0], sf[0]);
        } else if (wrap == null) {
            if (gripShift != null) pose.translate(gripShift[0], gripShift[1], gripShift[2]);       // 1.111.0 (docs/weapon_grip.md): the mesh's grip point lands on the hand (third person) / on a sword's hilt spot (first person)
            pose.translate(mesh.ox, mesh.oy, 0.5f);
            pose.mulPose(Axis.ZP.rotationDegrees(mesh.angle - 90f));
            pose.scale(mesh.scale, mesh.scale, mesh.scale);
            pose.translate(0f, -mesh.ymin, 0f);
        }
        if (mesh.up != null && mesh.up.sand != null) pose.mulPose(Axis.ZP.rotationDegrees(mesh.up.sand.angle(time)));      // the hourglass turns over about the hand
        PoseStack.Pose p = pose.last();
        if (stack.getItem() instanceof com.newuniverse.nusmp.shishou.ShishouItem && mesh.shield == null && (tpHand || ctx.firstPerson()))      // the sword bond of the Black Cat needs to know where the sword is
            com.newuniverse.nusmp.vfx.client.flow.BondFlow.held(com.newuniverse.nusmp.client.relics.item.HolderTracker.holderFor(ctx), ctx.firstPerson(), p.pose(), mesh.explicitGrip, mesh.ymax);
        com.newuniverse.nusmp.client.upgrade.UpgradeSpec hitSpec = hitSpec(id);
        float hitTone = hitSpec == null ? 0f : com.newuniverse.nusmp.client.upgrade.HellblazeHits.tone(ctx, time, hitSpec.hitTicks);
        String coreWill = coreWill(stack);                                         // a Beast Will Core: its will's colour tints the body and the glow
        float spin = mesh.drillFrom == null ? 0f : drillAngle(ctx, time);                      // Valkyrie Drill Lance: the turn of the `drill*` part (0 and unused on every other mesh)
        // 4.48.0 (docs/vassal_forms_v2.md): a whip / flail / morning star with a swing rig bends and lags behind the swing; false (no rig, no holder, far away, setting off) = drawn rigid as always
        boolean skinned = mesh.rig != null && com.newuniverse.nusmp.client.motion.SwingRuntime.prepare(mesh.rig, ctx, com.newuniverse.nusmp.client.relics.item.HolderTracker.holderFor(ctx), time,
                mc.getTimer().getGameTimeDeltaPartialTick(false), p.pose(), p.normal());
        swingNow = skinned ? mesh.rig : null;
        emitLayer(pose, p, mesh, BODY, ItemRenderer.getFoilBufferDirect(buffers, RenderType.entityCutout(mesh.tex), false, stack.hasFoil()),
                state.tint() ? VariantRules.BODY_TINT_5LEAF : coreWill == null ? 0xFFFFFFFF : com.newuniverse.nusmp.beastwill.BeastCoreLook.bodyArgb(coreWill), light, overlay, spin);
        if (!mesh.layers[VOID].isEmpty()) {
            VertexConsumer vc = buffers.getBuffer(NURenderTypes.demonVoid());
            Matrix4f m = p.pose();
            Vector3f q = SCRATCH_POS;
            for (float[] v : mesh.layers[VOID]) {
                m.transformPosition(v[0], v[1], v[2], q);
                vc.addVertex(q.x, q.y, q.z);
            }
        }
        if (mesh.glowTex != null && !mesh.layers[GLOW].isEmpty() && upTier < com.newuniverse.nusmp.client.vupgrade.godb.UpgradeMath.TIER_FAR) {      // 1.102.0: no additive pass beyond 24 blocks for an upgraded weapon
            float k = VariantRules.pulse(time, mesh.glowSpeed, mesh.glowMin, mesh.glowMax, state.intensify() ? VariantRules.GENESIS_BOOST : 1f) * GodMeleeBRender.flicker(upTier, state.meshId(), time) * WeaponUpgrade.flicker(mesh, time);
            int rgb = state.tint() ? VariantRules.tintGlow(mesh.glowRgb) : mesh.glowRgb;
            if (hitTone > 0f) rgb = com.newuniverse.nusmp.client.upgrade.HellblazeTone.mix(rgb, hitSpec.hitRgb, hitTone);          // Hellblaze: the glow shifts toward purple on a hit and decays back
            if (coreWill != null) rgb = com.newuniverse.nusmp.beastwill.BeastCoreLook.glowRgb(coreWill);
            if (ExSingularityFx.applies(id)) rgb = ExSingularityFx.glowRgb(time);          // EX-Singularity (Shishou): the glow walks through every hue (client/ExSingularityFx)
            int r = VariantRules.channel(rgb >> 16 & 255, k), g = VariantRules.channel(rgb >> 8 & 255, k), b = VariantRules.channel(rgb & 255, k);
            emitLayer(pose, p, mesh, GLOW, buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.additive(ExSingularityFx.glowTex(id, mesh))), 0xFF000000 | r << 16 | g << 8 | b, 0xF000F0, OverlayTexture.NO_OVERLAY, spin);
            if (state.intensify()) {                                               // 1.25.0: a Genesis glow adds a translucent emissive pass on top
                int a = VariantRules.emissiveAlpha(time);
                emitSwing(p, buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.emissive(mesh.glowTex)), mesh, GLOW, a << 24 | (rgb & 0xFFFFFF), 0xF000F0, OverlayTexture.NO_OVERLAY);
            }
        }
        if (mesh.glowTex != null && !mesh.layers[GLOW].isEmpty() && com.newuniverse.nusmp.item.ElsdociaRules.isLegacyException(stack)) {   // 1.97.0: Elsdocia's Genesis halo: a wider, fainter copy of the glow that breathes against the main pulse
            pose.pushPose();
            pose.scale(1.08f, 1f, 1.08f);
            int ha = Math.max(20, VariantRules.emissiveAlpha(time + 15f) / 2);
            emit(pose.last(), buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.emissive(mesh.glowTex)), mesh.layers[GLOW], ha << 24 | (mesh.glowRgb & 0xFFFFFF), 0xF000F0, OverlayTexture.NO_OVERLAY);
            pose.popPose();
        }
        if (state.socketRgb() != 0 && mesh.glowTex != null && !mesh.layers[GLOW].isEmpty())          // 1.30.0: a bound Spirit or Devil Core colours an emissive pass
            emitSwing(p, buffers.getBuffer(com.newuniverse.nusmp.client.SafeAdditive.emissive(mesh.glowTex)), mesh, GLOW, VariantRules.socketArgb(state.socketRgb(), time), 0xF000F0, OverlayTexture.NO_OVERLAY);
        if (ExSingularityFx.applies(id) && mesh.glowTex != null) ExSingularityFx.extras(pose, buffers, mesh, time);          // EX-Singularity: the blade veil and the orbiting shards
        if (SpiritBladesFx.applies(id) && mesh.glowTex != null) SpiritBladesFx.extras(pose, buffers, mesh, time);              // the Wind Spirit blades (Zephyr, Boreas): a few drifting leaves (client/SpiritBladesFx)
        if (upTier >= 0) GodMeleeBRender.extras(stack, state.meshId(), ctx, pose, buffers, mesh, upTier, time, light, overlay);       // 1.102.0: energy veins, halo shell, orbiting pieces, swing ghosts
        if (mesh.up != null) WeaponUpgrade.draw(mesh, pose, buffers, light, overlay, time, hitTone);                // 1.102.0: orbiting parts, flowing veins, halo shell of an upgraded weapon
        swingNow = null;
        pose.popPose();
    }

    /**
     * visual.bigBows (docs/heroweapon/bow_size.md): the multiplier a held bow is drawn with, 1 for every other weapon, and 1 while the setting is off. The factor is worked out once per mesh from the length of the
     * bow's REST mesh (so a draw stage never jumps in size) and stored in the mesh ({@code bowBase}: 0 = not a bow of the table); per frame it is one field read and a multiply.
     */
    private static float bowFactor(Mesh mesh, boolean firstPerson) {
        if (!com.newuniverse.nusmp.visual.sizes.BowSize.enabled()) return 1f;
        if (Float.isNaN(mesh.bowBase)) {
            String rest = mesh.id == null ? "" : com.newuniverse.nusmp.visual.sizes.BowSize.restId(mesh.id);
            mesh.bowBase = 0f;
            if (com.newuniverse.nusmp.visual.sizes.BowSize.tier(rest) != null) {
                Mesh restMesh = rest.equals(mesh.id) ? mesh : mesh(rest);
                mesh.bowLen = extentLength(mesh);
                mesh.bowBase = com.newuniverse.nusmp.visual.sizes.BowSize.baseFactor(rest, restMesh == mesh || restMesh == null ? mesh.bowLen : extentLength(restMesh));
            }
        }
        return com.newuniverse.nusmp.visual.sizes.BowSize.factor(mesh.bowBase, mesh.bowLen, firstPerson);
    }

    /** Tip to tip in blocks: the extent along the mesh's y over its three layers times the place scale (the place line's ymin only says where it sits; a few meshes reach past it). Once per mesh. */
    private static float extentLength(Mesh mesh) {
        float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
        for (List<float[]> layer : mesh.layers) for (float[] v : layer) { lo = Math.min(lo, v[1]); hi = Math.max(hi, v[1]); }
        return hi > lo ? (hi - lo) * mesh.scale : 0f;
    }

    /** The spec of Hellblaze when its katana look is on and it has a hit tone, else null (every other weapon: one string compare). */
    private static com.newuniverse.nusmp.client.upgrade.UpgradeSpec hitSpec(String id) {
        if (!com.newuniverse.nusmp.client.upgrade.HellblazeHits.ID.equals(id)) return null;
        com.newuniverse.nusmp.client.upgrade.UpgradeSpec s = com.newuniverse.nusmp.client.upgrade.UpgradeSpecs.get(id);
        return s != null && s.hitTicks > 0 ? s : null;
    }

    /** The mesh a hand draws: the Black Sword Greed's gauntlets draw their left glove in a left hand (the new two-hand looks; the old one-mesh look when {@code classicHands} is on). */
    private static String twinMesh(String mesh, String id, ItemDisplayContext ctx) {
        if (!mesh.equals(id) || !GreedHandsClient.twinLook(id)) return mesh;
        return GreedHands.meshFor(id, ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND);
    }

    private static final Quaternionf UNDO_Q = new Quaternionf();

    /**
     * Puts the pose at a glove's place on a hand. The item's model json carries display transforms made for a held sword; the glove wants the hand's own frame, so those are taken back out first
     * (read from the model itself, so a change to the json cannot desync). Third person: the vassal gauntlet's arm frame ({@link HandWrap}); first person: the arm frame of a held item, the glove laid along -z with the
     * fist lifted into view.
     */
    private static void gloveFrame(PoseStack pose, ItemStack stack, ItemDisplayContext ctx, HandWrap.Wrap wrap) {
        Minecraft mc = Minecraft.getInstance();
        boolean left = ctx == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || ctx == ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
        pose.translate(0.5f, 0.5f, 0.5f);
        ItemTransform t = mc.getItemRenderer().getModel(stack, mc.level, null, 0).getTransforms().getTransform(ctx);
        if (t != ItemTransform.NO_TRANSFORM) {                                     // the exact inverse of ItemTransform.apply: scale, then turn, then move, back
            float ry = t.rotation.y(), rz = t.rotation.z();
            if (left) { ry = -ry; rz = -rz; }
            pose.scale(1f / t.scale.x(), 1f / t.scale.y(), 1f / t.scale.z());
            pose.mulPose(UNDO_Q.rotationXYZ(t.rotation.x() * ((float) Math.PI / 180f), ry * ((float) Math.PI / 180f), rz * ((float) Math.PI / 180f)).conjugate());
            pose.translate(-(left ? -1f : 1f) * t.translation.x(), -t.translation.y(), -t.translation.z());
        }
        if (ctx.firstPerson()) {
            pose.translate(left ? HandWrap.FP_INWARD : -HandWrap.FP_INWARD, HandWrap.FP_DROP, HandWrap.FP_BACK);
            pose.mulPose(Axis.XP.rotationDegrees(HandWrap.FP_PITCH_DEG));
        } else {
            pose.translate(0f, -HandWrap.ORIGIN_FORWARD / 16f, (HandWrap.ORIGIN_DOWN_ARM - wrap.mouthPx()) / 16f);
        }
        pose.mulPose(wrap.quaternion());
        pose.scale(wrap.sx(), wrap.sy(), wrap.sz());
    }

    /** 1.99.0 (performance pass): render-thread scratch vectors for {@link #emit} and the void pass. */
    private static final Vector3f SCRATCH_POS = new Vector3f(), SCRATCH_NORMAL = new Vector3f();

    static void emit(PoseStack.Pose p, VertexConsumer vc, List<float[]> verts, int argb, int light, int overlay) {      // 1.102.0: package-private (client/GodMeleeBRender draws its extra passes with it)
        emit(p, vc, verts, 0, verts.size(), argb, light, overlay);
    }

    private static final Quaternionf DRILL_Q = new Quaternionf();

    /** 4.48.0: the rig of the mesh being drawn when its swing pose was prepared this frame (set and cleared inside {@link #renderByItem}; render thread only), else null. */
    private static com.newuniverse.nusmp.client.motion.SwingRig swingNow;

    /** A layer drawn in one pass the way the swing pose says (skinned when the mesh is moving, plain when it is rigid); the extra emissive passes use it so they never lag behind the body. */
    private static void emitSwing(PoseStack.Pose p, VertexConsumer vc, Mesh mesh, int layer, int argb, int light, int overlay) {
        if (swingNow != null && swingNow == mesh.rig) com.newuniverse.nusmp.client.motion.SwingRuntime.emit(mesh.rig, layer, mesh.layers[layer], vc, p.pose(), p.normal(), argb, light, overlay);
        else emit(p, vc, mesh.layers[layer], argb, light, overlay);
    }

    /**
     * Valkyrie Drill Lance: a layer drawn in two parts when the mesh has `drill*` parts ({@code part drill} line: every quad from there on is the drill, the quads before it are rigid): the rigid part as it is,
     * the drill after a turn of {@code spinDeg} about the mesh's +y axis (the lance's axis, through x = z = 0). A mesh without a drill part is drawn by the plain {@link #emit} exactly as before.
     */
    private static void emitLayer(PoseStack pose, PoseStack.Pose p, Mesh mesh, int layer, VertexConsumer vc, int argb, int light, int overlay, float spinDeg) {
        List<float[]> verts = mesh.layers[layer];
        if (swingNow != null && swingNow == mesh.rig) {                           // 4.48.0: the rigid head, then the skinned tail with this frame's bone matrices
            com.newuniverse.nusmp.client.motion.SwingRuntime.emit(mesh.rig, layer, verts, vc, p.pose(), p.normal(), argb, light, overlay);
            return;
        }
        if (mesh.drillFrom == null) {
            emit(p, vc, verts, 0, verts.size(), argb, light, overlay);
            return;
        }
        int from = Math.min(mesh.drillFrom[layer], verts.size());
        emit(p, vc, verts, 0, from, argb, light, overlay);
        pose.pushPose();
        pose.mulPose(DRILL_Q.rotationY(spinDeg * ((float) Math.PI / 180f)));
        emit(pose.last(), vc, verts, from, verts.size(), argb, light, overlay);
        pose.popPose();
    }

    /**
     * The turn of a drill part (degrees): the idle turn of the client game time plus what the holder's charge adds ({@link com.newuniverse.nusmp.book.ModeArmorValkyrieSpin#itemAngle}); the holder is the local
     * player in first person and the living entity being drawn in third person ({@link HolderTracker}); an item on the ground or in a frame idles. A pure function of the clock and the holder's use / swing
     * time: no state, no packet.
     */
    private static float drillAngle(ItemDisplayContext ctx, float time) {
        net.minecraft.world.entity.LivingEntity holder = com.newuniverse.nusmp.client.relics.item.HolderTracker.holderFor(ctx);
        float charge = 0f;
        if (holder != null) {
            float partial = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
            if (holder.isUsingItem()) charge = holder.getTicksUsingItem() + partial;
            else if (holder.swinging) charge = holder.swingTime + partial;
        }
        return com.newuniverse.nusmp.book.ModeArmorValkyrieSpin.itemAngle(time, charge);
    }

    static void emit(PoseStack.Pose p, VertexConsumer vc, List<float[]> verts, int from, int to, int argb, int light, int overlay) {
        emitRange(p.pose(), p.normal(), vc, verts, from, to, argb, light, overlay);
    }

    /** {@link #emit} with the two matrices given (4.48.0: the swing rig draws its rigid head with the base pose and its skinned tail with the bone matrices). */
    public static void emitRange(Matrix4f m, Matrix3f nm, VertexConsumer vc, List<float[]> verts, int from, int to, int argb, int light, int overlay) {
        int a = argb >>> 24, r = argb >> 16 & 255, g = argb >> 8 & 255, b = argb & 255;
        Vector3f q = SCRATCH_POS, n = SCRATCH_NORMAL;                              // 1.99.0: two scratch vectors for the whole pass (two new vectors per vertex before); same maths, same order
        for (int i = from; i < to; i++) {
            float[] v = verts.get(i);
            m.transformPosition(v[0], v[1], v[2], q);
            nm.transform(v[5], v[6], v[7], n).normalize();
            vc.addVertex(q.x, q.y, q.z).setColor(r, g, b, a).setUv(v[3] / 128f, v[4] / 128f).setOverlay(overlay).setLight(light).setNormal(n.x, n.y, n.z);
        }
    }

    // ================================================================ mesh files
    /** One weapon's mesh: its placement on the old sprite's diagonal, its glow pulse, and its vertices per layer. */
    static final class Mesh {
        float ox, oy, angle, scale, ymin, glowSpeed, glowMin, glowMax;
        float ymax = -Float.MAX_VALUE, length, gripX, gripY;                     // 1.25.0: for the oversize guard (client/relics/item/OversizeGuard)
        float[] shieldFp;                                                        // 4.36.2: the same fit into vanilla's plate-sized box, used in first person (ShieldFrame.FP_MAX_W); null on every other mesh
        List<float[]>[][] straps;                                                // 4.72.0: the arm straps per hand state, built on first use (client/ShieldStrapRenderer); null on every other mesh
        float[] shield;                                                          // 1.110.0: {scale, tx, ty, tz} of a shield mesh on vanilla's shield frame (ShieldFrame.fit); null on every other mesh
        String id;                                                               // 1.111.0: the mesh id (the model json and the grip table are found by it)
        GripState grip;                                                          // 1.111.0: where the hand holds this mesh and the shifts that put it there (docs/weapon_grip.md); null = placed the old way
        float[] fpGrip;                                                          // `fpgrip x y z`: the point held in first person (GripState.firstPerson)
        float[] explicitGrip;                                                    // 1.111.0: `gripxyz x y z`: the mesh states its grip point itself
        boolean gripFlipped;                                                     // 1.111.0: the runtime turned the mesh over along its length (its `grip` line then counts from the other end)
        boolean manual;                                                          // 1.29.0: `orient manual`: hand-tuned, never normalised
        float orientRot, orientFlip;                                             // 1.29.0: `orient <rotZ> <flipX>`
        float bowLen;                                                            // visual.bigBows: this bow mesh's tip-to-tip length in blocks (set with bowBase)
        float bowBase = Float.NaN;                                              // visual.bigBows: BowSize.baseFactor of this bow's rest mesh (0 = not a bow of the table, NaN = not worked out yet)
        float gripAt = Float.NaN;                                                // 1.34.0: `grip <fraction>`: where the grip's middle lies (share of the length from the low-y end); NaN = not stated
        int glowRgb;
        ResourceLocation tex, glowTex;
        int[] drillFrom;                                                         // Valkyrie Drill Lance: per layer, the index of the first quad vertex of the `drill*` part (the part directive); null = no turning part
        com.newuniverse.nusmp.client.motion.SwingRig rig;                        // 4.48.0: the swing rig of a whip / flail / morning star (`bone` and `skin` lines, client/motion); null = rigid mesh
        WeaponUpgrade.Data up;                                                   // 1.102.0: set on an upgraded mesh: its spec, orbiting groups, low-detail meshes (null on every shipped mesh)
        @SuppressWarnings("unchecked")
        final List<float[]>[] layers = new List[]{new ArrayList<>(), new ArrayList<>(), new ArrayList<>()};
    }

    /**
     * The mesh to draw for an item id. 1.102.0: the upgraded mesh when the option {@code visual.upgrade} is on and the weapon has one ({@link WeaponUpgrade}), else the shipped one
     * ({@link #plainMesh}); the shipped meshes, skins and glows are untouched, so the option falls back to the old look at once.
     */
    static Mesh mesh(String id) {
        Mesh up = WeaponUpgrade.mesh(id);
        return up != null ? up : plainMesh(id);
    }

    /** The parsed mesh for an item id, read once per resource reload; null if it is missing or broken (the icon is used). */
    static Mesh plainMesh(String id) {
        boolean classic = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicModels();
        boolean greedClassic = GreedHandsClient.classic();
        boolean lordClassic = com.newuniverse.nusmp.vfx.client.LordVfxConfig.classicModels();                 // lords.classicModels: the four remade Lord weapons draw their old meshes (weapon_meshes/classic)
        boolean solid = com.newuniverse.nusmp.vfx.HeroSolid.solid();                  // visual.heroSolidParts (docs/heroweapon/flat_parts.md): off = the old flat arrow / spear head meshes
        boolean hold = WeaponGrip.holdEnabled();                                       // 4.45.0: models.holdFit
        boolean classicVassal = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicVassalForms();      // 4.48.0: vassalForms.classic: the axe / book / carriage forms of before the v2 remodel
        boolean classicStyle = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicStyleWave2();      // vassalForms.classicStyleWave2: the 14 weapons restyled in style wave 2 draw the meshes of before (weapon_meshes/classic_style)
        boolean classicStyle3 = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicStyleWave3();      // vassalForms.classicStyleWave3: the weapons restyled in style wave 3 (spears, katanas, carriages, mirror, phoenix sword) draw the meshes of before (weapon_meshes/classic_style3)
        boolean classicFollower = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicFollowerWeapons();      // models.classicFollowerWeapons: the remade follower weapons draw the meshes of before (weapon_meshes/classic_follower)
        boolean classicKatanas = com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.classicKatanas();      // vassalForms.classicKatanas: the katanas before the tools/weaponkit remake
        if (classicFollower != classicFollowerSeen || classicKatanas != classicKatanasSeen || classicStyle3 != classicStyle3Seen || classicStyle != classicStyleSeen || classic != classicSeen || greedClassic != greedClassicSeen || solid != solidSeen || hold != holdSeen || lordClassic != lordClassicSeen || classicVassal != classicVassalSeen) {           // 3.79.0: the setting was switched: read the meshes again (as a resource reload does)
            classicSeen = classic;
            greedClassicSeen = greedClassic;
            lordClassicSeen = lordClassic;
            solidSeen = solid;
            holdSeen = hold;
            classicVassalSeen = classicVassal;
            classicStyleSeen = classicStyle;
            classicStyle3Seen = classicStyle3;
            classicFollowerSeen = classicFollower;
            classicKatanasSeen = classicKatanas;
            MESHES.clear();
            WeaponGrip.clear();
            ItemStateVariants.clearCache();
        }
        if (MESHES.containsKey(id)) return MESHES.get(id);
        Mesh mesh = null;
        if (classic && isClassicLegendary(id) || greedClassic && GreedHands.isTwin(id) || lordClassic && com.newuniverse.nusmp.lords.LordItems.isRemade(id)) {      // the model of before 3.79.0 (the Greed pair / double blade: before the two-hand looks), under the same id (so the class, grip and display tables still apply)
            String skin = "textures/entity/weapon/classic/" + id.replaceAll("_pull[123]$", "");
            mesh = read(id, "weapon_meshes/classic/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && classicVassal && isRemodelledVassalForm(id)) {          // 4.48.0: the v2 remodel's old copies (tools/weaponmotion README, docs/vassal_forms_v2.md); a missing copy falls back to the new mesh
            String skin = "textures/entity/weapon/classic_vassal/" + id;
            mesh = read(id, "weapon_meshes/classic_vassal/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && classicKatanas) {                                    // an id without a copy falls through to its mesh
            String skin = "textures/entity/weapon/classic_katana/" + id;
            mesh = read(id, "weapon_meshes/classic_katana/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && classicKatanas) {                                    // the same switch keeps the old looks of every remade relic (tools/weaponkit)
            mesh = read(id, "weapon_meshes/classic_relic/" + id + ".txt", skin("classic_relic/" + id, ""), skin("classic_relic/" + id, "_glow"));      // Bianca and the Hyperborean Crossbow had a skin per draw state
        }
        if (mesh == null && classicStyle && isStyleWave2(id)) {                  // style wave 2: the old copies; a missing copy falls back to the new mesh
            String skin = "textures/entity/weapon/classic_style/" + id;
            mesh = read(id, "weapon_meshes/classic_style/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && classicStyle3 && isStyleWave3(id)) {                  // style wave 3: the old copies; a missing copy falls back to the new mesh
            String skin = "textures/entity/weapon/classic_style3/" + id;
            mesh = read(id, "weapon_meshes/classic_style3/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && classicFollower && isRemadeFollowerWeapon(id)) {      // the old copies; a missing copy falls back to the new mesh
            String skin = "textures/entity/weapon/classic_follower/" + id;
            mesh = read(id, "weapon_meshes/classic_follower/" + id + ".txt", DemonSlayerRenderer.rl(skin + ".png"), DemonSlayerRenderer.rl(skin + "_glow.png"));
        }
        if (mesh == null && !solid && isClassicLegendary(id)) mesh = readFlatOld(id);       // the hairline arrow / paper-thin spear head of before the flat parts were made solid (null when this id was not changed)
        if (mesh == null) mesh = read(id, "weapon_meshes/" + id + ".txt", null, null);
        MESHES.put(id, mesh);
        return mesh;
    }

    /**
     * 4.55.0: an old flat-part mesh (weapon_meshes/flat_parts_old) drawn with the skin it was laid out for. The Blender rebuild of the solid arrows and spear heads bakes the skin again, so the
     * skin of before is kept in textures/entity/weapon/flat_parts_old; an id without such a copy (its skin did not change) uses the normal skin. Null when this id has no old mesh.
     */
    private static Mesh readFlatOld(String id) {
        String base = id.replaceAll("_pull[123]$", "");
        if (SHARED_STAVE_BOWS.contains(base)) {                            // 4.65.0: the Bow of Pride has its own stave; the look of before (the base bow's stave in violet) is in the shared_stave folders (docs/heroweapon/curse_bow.md)
            net.minecraft.server.packs.resources.ResourceManager rm = Minecraft.getInstance().getResourceManager();
            ResourceLocation skin = DemonSlayerRenderer.rl("textures/entity/weapon/shared_stave/" + base + ".png");
            ResourceLocation glow = DemonSlayerRenderer.rl("textures/entity/weapon/shared_stave/" + base + "_glow.png");
            if (!rm.getResource(skin).isPresent()) return null;
            return read(id, "weapon_meshes/shared_stave/" + id + ".txt", skin, rm.getResource(glow).isPresent() ? glow : null);
        }
        if (RETIRED_OLD_SKINS.contains(base)) return null;                // 4.62.1: the owner dropped the old flat-part skins (6 MB); without them the old meshes would be drawn with the wrong skin, so the new solid mesh stays
        if (THIRD_LOOK_BOWS.contains(base)) return null;                   // 4.59.0: the six bows of the third look (docs/heroweapon/bow_designs.md) have a new rest mesh, so their draw stages must not be the pre-4.55 ones of another design
        net.minecraft.server.packs.resources.ResourceManager rm = Minecraft.getInstance().getResourceManager();
        ResourceLocation skin = DemonSlayerRenderer.rl("textures/entity/weapon/flat_parts_old/" + base + ".png");
        ResourceLocation glow = DemonSlayerRenderer.rl("textures/entity/weapon/flat_parts_old/" + base + "_glow.png");
        boolean own = rm.getResource(skin).isPresent();
        return read(id, "weapon_meshes/flat_parts_old/" + id + ".txt", own ? skin : null, own && rm.getResource(glow).isPresent() ? glow : null);
    }

    private static final java.util.Set<String> RETIRED_OLD_SKINS = java.util.Set.of("legendary_bow", "legendary_bow__arrow_shower", "legendary_bow__bind_arrow", "legendary_bow__bird_hunting", "legendary_bow__eagle_piercer",
            "legendary_bow__frozen_rain", "legendary_bow__hunters_bow", "legendary_bow__meteor_bow", "legendary_bow__sagittarius", "legendary_bow__scouts_bow", "legendary_bow_curse", "legendary_spear",
            "legendary_spear__chaos_spear", "legendary_spear__clockwork_spear", "legendary_spear__dragon_minute_hand", "legendary_spear__filolial_spear", "legendary_spear__hunters_spear",
            "legendary_spear__meteor_spear", "legendary_spear__portal_spear", "legendary_spear__triaina", "legendary_spear_curse", "vassal_harpoon");

    private static final java.util.Set<String> THIRD_LOOK_BOWS = java.util.Set.of("legendary_bow__hunters_bow", "legendary_bow__scouts_bow", "legendary_bow__bird_hunting", "legendary_bow__frozen_rain",
            "legendary_bow__eagle_piercer", "legendary_bow__sagittarius", "legendary_bow_curse");

    /** 4.65.0: the bows whose previous (shared-stave) look is archived in weapon_meshes/shared_stave and shown when visual.heroSolidParts is off. */
    private static final java.util.Set<String> SHARED_STAVE_BOWS = java.util.Set.of("legendary_bow_curse");

    private static boolean classicSeen, greedClassicSeen, lordClassicSeen, solidSeen = true, holdSeen = true, classicVassalSeen, classicStyleSeen, classicStyle3Seen, classicFollowerSeen, classicKatanasSeen;

    /** Style wave 2: the ids whose look was rebuilt (docs/heroweapon/style/wave2.md); their old meshes and skins are in the classic_style folders. */
    private static final java.util.Set<String> STYLE_WAVE2 = java.util.Set.of("vassal_hammer", "vassal_claw", "vassal_axe", "vassal_whip", "vassal_staff", "vassal_gauntlet", "vassal_projectile", "vassal_book",
            "vassal_staff__rune_staff", "vassal_staff__archmage_staff", "vassal_book__pipe_book", "vassal_book__revised_edition", "vassal_book__library_tome", "legendary_shield__light_metal_shield");

    static boolean isStyleWave2(String id) {
        return STYLE_WAVE2.contains(id);
    }

    /** Style wave 3 (docs/heroweapon/style/wave3.md): the ten weapons restyled in the third wave; their 4.80-era meshes and skins are in the classic_style3 folders. */
    private static final java.util.Set<String> STYLE_WAVE3 = java.util.Set.of("legendary_spear__dragon_minute_hand", "legendary_spear", "legendary_spear_curse", "legendary_spear__portal_spear",
            "vassal_katana__siderite_katana", "vassal_katana__white_tiger_katana", "vassal_carriage__war_carriage", "vassal_carriage__queens_chariot", "vassal_mirror__yata_mirror", "legendary_sword__phoenix_sword");

    static boolean isStyleWave3(String id) {
        return STYLE_WAVE3.contains(id);
    }

    /** The gacha followers' weapons remade with the owner's yes (docs/owner/art/follower_rework/weapons); their old meshes and skins are in the classic_follower folders. */
    private static final java.util.Set<String> REMADE_FOLLOWER_WEAPONS = java.util.Set.of("waxing_moonblade", "waning_moonblade");

    static boolean isRemadeFollowerWeapon(String id) {
        return REMADE_FOLLOWER_WEAPONS.contains(id);
    }

    /** 4.48.0: the vassal axe, book and carriage forms remodelled in the v2 pass (their old meshes and skins are in the classic_vassal folders). */
    static boolean isRemodelledVassalForm(String id) {
        return id.startsWith("vassal_axe__") || id.startsWith("vassal_book__") || id.startsWith("vassal_carriage__") || THIN_KATANAS.contains(id);
    }

    /**
     * Katanas v2 (docs/heroweapon/katanas.md): the katanas rebuilt as real, thin katanas. Their old meshes and skins (and the thickened copies the game drew since 1.110.0) are in the same
     * classic_vassal folders, so the vassalForms.classic setting shows the old looks of these too.
     */
    private static final java.util.Set<String> THIN_KATANAS = java.util.Set.of(
            "bloodbound_katana", "demon_slasher_katana", "miasma_infused_katana", "hakurou_school_practice_katana", "selection_hopefuls_bokken", "katana_of_carnage",
            "katana_of_the_crimson_shogun", "shadowsteel_katana", "void_origin_katana", "corpse_eater", "ilmare_gin_the_starlight_silver", "kusanagi_the_grass_cutter",
            "dragon_tooth_blade_red", "wavebreaker", "vassal_katana", "vassal_katana__white_tiger_katana", "vassal_katana__soul_eater_katana", "vassal_katana__siderite_katana",
            "vassal_katana__sakura_stone_katana", "legendary_sword__wind_king_katana");

    /** The looks of the hero weapons, Legendary and Vassal, that have a classic copy: the base looks, and the curse looks of the Legendary Weapons (made in Blender after the base looks; a missing classic file falls back to the new mesh). */
    static boolean isClassicLegendary(String id) {
        return id.startsWith("legendary_") || id.startsWith("vassal_");
    }

    /**
     * Reads one mesh file (placement, glow, quads, normalisation) into a {@link Mesh}; null if it is missing or broken. {@code tex} and {@code glowTex} replace the skin paths the file
     * and the id imply (1.102.0: the upgraded meshes carry their own skins under textures/entity/weapon/up).
     */
    static Mesh read(String id, String file, ResourceLocation tex, ResourceLocation glowTex) {
        Mesh mesh = null;
        try {
            Optional<Resource> res = sizedResource(file);                            // 1.110.0: the thickened copy of a dagger / katana mesh (weapon_meshes_sz*), else the file itself
            if (res.isPresent()) {
                mesh = new Mesh();
                mesh.tex = tex != null ? tex : skin(id, "");
                try (BufferedReader in = MeshText.reader(res.get())) {
                    String line;
                    while ((line = in.readLine()) != null) parse(mesh, id, line.trim().split("\\s+"));
                }
                if (tex != null) mesh.tex = tex;
                if (glowTex != null && mesh.glowTex != null) mesh.glowTex = glowTex;
                float[] probe = mesh.rig == null ? null : probeVertex(mesh);                 // 4.48.0: the rig's pivots are in the file's own coordinates: a mesh the loader turns / mirrors below is drawn rigid
                float[] info = modelInfo(id);                                            // 1.29.0: the third-person display scale and the manual marker of the model json
                if (info[1] > 0f) mesh.manual = true;
                applyOrient(mesh);
                if (com.newuniverse.nusmp.visual.shields.ShieldSet.isShieldMesh(id)) { mesh.shield = shieldFit(mesh, false); mesh.shieldFp = shieldFit(mesh, true); }          // 1.110.0 (4.36.2: and the first-person fit): a shield is framed like vanilla's, not normalised like a weapon on the sprite diagonal
                else if (!mesh.manual && !HandWrap.isWrapped(id)) normalise(id, mesh, info[0]);                 // a wrapped weapon keeps its modelled axes (client/relics/item/HandWrap)
                if (mesh.rig != null) {
                    int[] counts = {mesh.layers[0].size(), mesh.layers[1].size(), mesh.layers[2].size()};
                    if (!mesh.rig.valid(counts) || !java.util.Arrays.equals(probe, probeVertex(mesh))) {
                        LogUtils.getLogger().warn("[anime_multiverse] weapon mesh {}: its swing rig is invalid or the mesh was moved at load; it is drawn rigid", id);
                        mesh.rig = null;
                    }
                }
                mesh.length = Math.max(0f, (mesh.ymax - mesh.ymin) * mesh.scale);
                float along = OversizeGuard.GRIP_FRACTION * mesh.length;
                mesh.gripX = mesh.ox + along * (float) Math.cos(Math.toRadians(mesh.angle));
                mesh.gripY = mesh.oy + along * (float) Math.sin(Math.toRadians(mesh.angle));
                mesh.id = id;
                if (mesh.shield == null && !HandWrap.isWrapped(id)) mesh.grip = WeaponGrip.resolve(id, mesh.layers[BODY].isEmpty() ? mesh.layers[GLOW] : mesh.layers[BODY], classes(), mesh.gripAt, mesh.gripFlipped, mesh.explicitGrip, mesh.scale);      // 1.111.0 (4.45.0: and the scale, for the hold fit)
                if (mesh.grip != null) mesh.grip.firstPerson(mesh.fpGrip);
            }
        } catch (Exception ex) {
            LogUtils.getLogger().error("[anime_multiverse] weapon mesh {} failed to load; its icon is used instead", id, ex);
            mesh = null;
        }
        return mesh;
    }

    /**
     * 1.110.0 (docs/visual_upgrade/weapon_sizes.md): the resource of a mesh file, preferring its thickened copy ({@link com.newuniverse.nusmp.visual.sizes.WeaponSizeRule#szPath}: daggers and katanas
     * whose blade was a sliver); every other mesh, and a pack without the copies, reads the old file as before.
     */
    static Optional<Resource> sizedResource(String file) {
        net.minecraft.server.packs.resources.ResourceManager rm = Minecraft.getInstance().getResourceManager();
        String sz = com.newuniverse.nusmp.visual.sizes.WeaponSizeRule.szPath(file);
        if (sz != null) {
            Optional<Resource> own = rm.getResource(DemonSlayerRenderer.rl(sz));
            if (own.isPresent()) return own;
        }
        return rm.getResource(DemonSlayerRenderer.rl(file));
    }

    /** 1.110.0: the shield frame fit of a mesh: its box over the body, void and glow layers (an orbiting piece of an upgraded mesh is not part of the shield). */
    private static float[] shieldFit(Mesh mesh, boolean firstPerson) {
        float x0 = Float.MAX_VALUE, x1 = -Float.MAX_VALUE, y0 = Float.MAX_VALUE, y1 = -Float.MAX_VALUE, z0 = Float.MAX_VALUE, z1 = -Float.MAX_VALUE;
        for (List<float[]> layer : mesh.layers) {
            for (float[] v : layer) {
                x0 = Math.min(x0, v[0]);
                x1 = Math.max(x1, v[0]);
                y0 = Math.min(y0, v[1]);
                y1 = Math.max(y1, v[1]);
                z0 = Math.min(z0, v[2]);
                z1 = Math.max(z1, v[2]);
            }
        }
        return firstPerson ? com.newuniverse.nusmp.visual.shields.ShieldFrame.fit(x0, x1, y0, y1, z0, z1, com.newuniverse.nusmp.visual.shields.ShieldFrame.FP_MAX_W, com.newuniverse.nusmp.visual.shields.ShieldFrame.FP_MAX_H)
                : com.newuniverse.nusmp.visual.shields.ShieldFrame.fit(x0, x1, y0, y1, z0, z1, com.newuniverse.nusmp.visual.shields.ShieldFrame.maxW(), com.newuniverse.nusmp.visual.shields.ShieldFrame.maxH());
    }

    /** The class table (resource, else the built-in one), read once per reload. */
    static WeaponClasses classes() {
        if (classes != null) return classes;
        Map<String, WeaponClasses.Cls> table = new HashMap<>();
        Map<String, String> weapons = new HashMap<>();
        try {
            Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(DemonSlayerRenderer.rl("weapon_classes.json"));
            if (res.isPresent()) {
                try (BufferedReader in = res.get().openAsReader()) {
                    JsonObject root = JsonParser.parseReader(in).getAsJsonObject();
                    if (root.has("classes")) {
                        for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("classes").entrySet()) {
                            JsonObject c = e.getValue().getAsJsonObject();
                            table.put(e.getKey(), new WeaponClasses.Cls(e.getKey(), c.get("min").getAsFloat(), c.get("max").getAsFloat(),
                                    c.has("head_min") ? c.get("head_min").getAsFloat() : 0f, c.has("grip") ? c.get("grip").getAsFloat() : 0.25f));
                        }
                    }
                    if (root.has("weapons")) {
                        for (Map.Entry<String, JsonElement> e : root.getAsJsonObject("weapons").entrySet()) weapons.put(e.getKey(), e.getValue().getAsString());
                    }
                }
            }
        } catch (Exception ex) {
            LogUtils.getLogger().error("[anime_multiverse] weapon_classes.json failed to load; the built-in class table is used", ex);
            table.clear();
            weapons.clear();
        }
        classes = new WeaponClasses(table, weapons);
        return classes;
    }

    /** {third-person scale (0.85 when the json has none), 1 when the json is marked "nusmp_display_preset": "manual"} of an item's model json (a state mesh reads its base id's). */
    private static float[] modelInfo(String id) {
        float s3p = 0.85f;
        boolean manual = false;
        for (String cand : new String[]{id, WeaponClasses.baseId(id)}) {
            try {
                Optional<Resource> res = Minecraft.getInstance().getResourceManager().getResource(DemonSlayerRenderer.rl("models/item/" + cand + ".json"));
                if (res.isEmpty()) continue;
                try (BufferedReader in = res.get().openAsReader()) {
                    JsonObject o = JsonParser.parseReader(in).getAsJsonObject();
                    JsonElement mk = o.get("nusmp_display_preset");
                    if (mk != null && mk.isJsonPrimitive() && "manual".equals(mk.getAsString())) manual = true;
                    JsonElement disp = o.get("display");
                    if (disp != null && disp.isJsonObject()) {
                        JsonElement t = disp.getAsJsonObject().get("thirdperson_righthand");
                        if (t != null && t.isJsonObject()) {
                            JsonElement sc = t.getAsJsonObject().get("scale");
                            if (sc != null && sc.isJsonArray() && sc.getAsJsonArray().size() > 0) s3p = sc.getAsJsonArray().get(0).getAsFloat();
                        }
                    }
                }
                break;
            } catch (Exception ignored) {
                // an unreadable json: the defaults stand
            }
        }
        return new float[]{s3p, manual ? 1f : 0f};
    }

    /** The explicit {@code orient <rotZ> <flipX>} directive: mirror across x = 0, then turn about the middle of the mesh's length. */
    private static void applyOrient(Mesh mesh) {
        if (mesh.orientFlip == 0f && mesh.orientRot == 0f) return;
        if (mesh.orientFlip != 0f) for (List<float[]> layer : mesh.layers) WeaponOrientation.mirrorX(layer, 0.0);
        if (Math.abs(Math.abs(mesh.orientRot) - 180f) < 1f) mesh.gripFlipped = !mesh.gripFlipped;                  // 1.111.0: a half turn puts the butt at the other end
        if (mesh.orientRot != 0f) {
            float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
            for (List<float[]> layer : mesh.layers) for (float[] v : layer) { lo = Math.min(lo, v[1]); hi = Math.max(hi, v[1]); }
            for (List<float[]> layer : mesh.layers) WeaponOrientation.rotateZ(layer, mesh.orientRot, (lo + hi) / 2.0);
        }
        mesh.ymax = maxY(mesh);
    }

    /** The first vertex of the first non-empty layer (a fingerprint: it changes when the loader mirrors or turns the mesh). */
    private static float[] probeVertex(Mesh mesh) {
        for (List<float[]> layer : mesh.layers) {
            if (!layer.isEmpty()) {
                float[] v = layer.get(0);
                return new float[]{v[0], v[1], v[2]};
            }
        }
        return new float[3];
    }

    private static float maxY(Mesh mesh) {
        float hi = -Float.MAX_VALUE;
        for (List<float[]> layer : mesh.layers) for (float[] v : layer) hi = Math.max(hi, v[1]);
        return hi;
    }

    /** 1.29.0: the per-game safety net (client/relics/item/WeaponNormaliser): scale up / turn over / mirror a mesh that breaks its class; one log line per corrected mesh. */
    private static void normalise(String id, Mesh mesh, float thirdPersonScale) {
        try {
            WeaponClasses c = classes();
            WeaponClasses.Cls cls = c.classOf(id);
            float[] place = {mesh.ox, mesh.oy, mesh.angle, mesh.scale, mesh.ymin};
            float angle0 = mesh.angle;
            WeaponNormaliser.Result r = WeaponNormaliser.normalise(mesh.layers, place, cls.name(), cls, thirdPersonScale, mesh.gripAt);
            if (r.gripFlipped() || (r.rotated() && place[2] == angle0)) mesh.gripFlipped = !mesh.gripFlipped;       // 1.111.0: the vertices were turned end for end (a turned place angle keeps the butt at low y)
            if (!r.changed()) return;
            mesh.ox = place[0];
            mesh.oy = place[1];
            mesh.angle = place[2];
            mesh.scale = place[3];
            mesh.ymax = maxY(mesh);
            LogUtils.getLogger().info("[anime_multiverse] weapon mesh {} ({}) normalised: {}", id, cls.name(), r.log());
        } catch (Exception ex) {
            LogUtils.getLogger().error("[anime_multiverse] weapon mesh {} could not be normalised; it is drawn as it is", id, ex);
        }
    }

    /**
     * The skin of a mesh: its own file when there is one, else the one of the rest mesh (a bow or crossbow state mesh, a Genesis or five-leaf variant
     * shares the skin and the UV layout of the weapon it belongs to).
     */
    private static net.minecraft.resources.ResourceLocation skin(String id, String suffix) {
        net.minecraft.resources.ResourceLocation own = DemonSlayerRenderer.rl("textures/entity/weapon/" + id + suffix + ".png");
        String base = id.replaceAll("_(pull[123]|charged|spent|genesis|5leaf|lod|orbit)$", "");       // 1.102.0: + lod, orbit (the level-of-detail mesh and the orbiting piece of an upgraded weapon share its skins)
        if (base.equals(id)) return own;
        try {
            if (Minecraft.getInstance().getResourceManager().getResource(own).isPresent()) return own;
        } catch (Exception ignored) { }
        return DemonSlayerRenderer.rl("textures/entity/weapon/" + base + suffix + ".png");
    }

    private static void parse(Mesh mesh, String id, String[] v) {
        switch (v[0]) {
            case "place" -> {
                mesh.ox = Float.parseFloat(v[1]);
                mesh.oy = Float.parseFloat(v[2]);
                mesh.angle = Float.parseFloat(v[3]);
                mesh.scale = Float.parseFloat(v[4]);
                mesh.ymin = Float.parseFloat(v[5]);
            }
            case "orient" -> {                                                       // 1.29.0: `orient manual` or `orient <rotZ degrees> <flipX 0|1>`
                if (v.length > 1 && v[1].equals("manual")) mesh.manual = true;
                else if (v.length > 2) {
                    mesh.orientRot = Float.parseFloat(v[1]);
                    mesh.orientFlip = Float.parseFloat(v[2]);
                }
            }
            case "grip" -> {                                                         // 1.34.0: `grip <fraction>`; above 0.5 the mesh has its hilt at the far end (WeaponNormaliser turns it over)
                if (v.length > 1) mesh.gripAt = Float.parseFloat(v[1]);
            }
            case "fpgrip" -> mesh.fpGrip = new float[]{Float.parseFloat(v[1]), Float.parseFloat(v[2]), Float.parseFloat(v[3])};
            case "sand" -> WeaponUpgrade.data(mesh).sand = new HourglassSand(v);        // the Hourglass of the Final Hour: running sand
            case "gripxyz" -> {                                                      // 1.111.0: `gripxyz <x> <y> <z>`: the mesh states its grip point (mesh space); valid for a mesh that is not turned over at load
                if (v.length > 3) mesh.explicitGrip = new float[]{Float.parseFloat(v[1]), Float.parseFloat(v[2]), Float.parseFloat(v[3])};
            }
            case "glow" -> {
                mesh.glowRgb = Integer.parseInt(v[1], 16);
                mesh.glowSpeed = Float.parseFloat(v[2]);
                mesh.glowMin = Float.parseFloat(v[3]);
                mesh.glowMax = Float.parseFloat(v[4]);
                mesh.glowTex = skin(id, "_glow");
            }
            case "q" -> {
                int layer = Integer.parseInt(v[1]);
                List<float[]> dst = layer < mesh.layers.length ? mesh.layers[layer] : WeaponUpgrade.orbitLayer(mesh, layer);       // 1.102.0: layer 3 and up = an orbiting group of an upgraded mesh
                float nx = Float.parseFloat(v[22]), ny = Float.parseFloat(v[23]), nz = Float.parseFloat(v[24]);
                for (int k = 0; k < 4; k++) {
                    int o = 2 + k * 5;
                    dst.add(new float[]{Float.parseFloat(v[o]), Float.parseFloat(v[o + 1]), Float.parseFloat(v[o + 2]),
                            Float.parseFloat(v[o + 3]), Float.parseFloat(v[o + 4]), nx, ny, nz});
                    if (layer < mesh.layers.length) mesh.ymax = Math.max(mesh.ymax, Float.parseFloat(v[o + 1]));
                }
            }
            case "qn" -> {      // 1.24.0: per-vertex smoothed normals (tools/relics/mesh_lib.py, normals="vertex")
                int layer = Integer.parseInt(v[1]);
                List<float[]> dst = layer < mesh.layers.length ? mesh.layers[layer] : WeaponUpgrade.orbitLayer(mesh, layer);
                for (int k = 0; k < 4; k++) {
                    int o = 2 + k * 8;
                    dst.add(new float[]{Float.parseFloat(v[o]), Float.parseFloat(v[o + 1]), Float.parseFloat(v[o + 2]),
                            Float.parseFloat(v[o + 3]), Float.parseFloat(v[o + 4]), Float.parseFloat(v[o + 5]), Float.parseFloat(v[o + 6]), Float.parseFloat(v[o + 7])});
                    if (layer < mesh.layers.length) mesh.ymax = Math.max(mesh.ymax, Float.parseFloat(v[o + 1]));
                }
            }
            case "part" -> {                                                         // Valkyrie Drill Lance: `part drill*` starts the turning part (it must come last: every quad after it turns); other part names are labels
                if (v.length > 1 && v[1].startsWith("drill") && mesh.drillFrom == null) mesh.drillFrom = new int[]{mesh.layers[0].size(), mesh.layers[1].size(), mesh.layers[2].size()};
            }
            case "bone" -> {                                                         // 4.48.0: `bone <i> <parent> <pivot> <axis A> <axis B> <gain> <w> <zeta> <maxDeg>` (tools/weaponmotion/build_swing.py)
                if (mesh.rig == null) mesh.rig = new com.newuniverse.nusmp.client.motion.SwingRig();
                mesh.rig.addBone(v);
            }
            case "skin" -> {                                                         // 4.48.0: `skin <layer> <first vertex> <count> <code>...`: the bone (and blend) of every vertex of the animated tail of a layer
                if (mesh.rig == null) mesh.rig = new com.newuniverse.nusmp.client.motion.SwingRig();
                mesh.rig.addSkin(v);
            }
            case "hang" -> {
                if (mesh.rig == null) mesh.rig = new com.newuniverse.nusmp.client.motion.SwingRig();
                mesh.rig.addHang(v);
            }
            case "orbit" -> WeaponUpgrade.addOrbit(mesh, v);                         // 1.102.0: `orbit <layer> <pivot xyz> <axis xyz> <degrees per tick> <phase> <glow 0|1>`
            default -> { }
        }
    }
}
