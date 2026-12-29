package com.newuniverse.nusmp.client.aura;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Why: the CLIENT config of the Saiyan form looks ({@code config/anime_multiverse/saiyan-look-client.toml}, 3.69.0): {@code saiyan.looks} (default true) draws the eyes, flame aura, armour and charge-up of a
 * transformed Saiyan; false restores the old look (only the server's motes). {@code saiyan.armour}, {@code saiyan.chargeUp} and {@code saiyan.fullDetail} switch single parts off for slow computers.
 * {@code saiyan.hair} (default true) draws the form's own Blender hair on the head; false is the old no-hair look. {@code saiyan.tail3d} (default true) draws the Blender tail on the Super Saiyan 4 forms; false draws
 * the old camera-facing ribbon (3.x look).
 * Looks only: nothing on the server depends on any of them. The values are copied into volatile fields when the config loads or reloads.
 */
public final class SaiyanLookClientConfig {
    private SaiyanLookClientConfig() {}

    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.BooleanValue LOOKS, ARMOUR, CHARGE_UP, FULL_DETAIL, CHARGE_ANIM, HAIR, TAIL3D, MONKEY_TAIL, TAIL_WRAP, TAIL_ALL_FORMS, STRAND_HAIR, GOKU_NPC_LOOK, SAIYAN_SPIKES, FLOWING_HAIR, AURA_SHELL;
    private static volatile boolean looks = true, armour = true, chargeUp = true, full = true, chargeAnim = true, hair = true, tail3d = true, monkeyTail = true, tailWrap = false, tailAllForms = false, strandHair = true, auraShell = true, gokuNpcLook = true;
    /** saiyan.classicVfx (default false): mirrored into the pure switch {@code KiVfx.classic()} the Ki layer reads. */
    public static final ModConfigSpec.BooleanValue CLASSIC_VFX, KI_BLAST2, SOLID_KI;
    /** saiyan.autoArmour (default false): a form draws the cosmetic battle armour by itself (the old look). false: the armour is the craftable Saiyan alloy set, worn from the inventory. */
    public static final ModConfigSpec.BooleanValue AUTO_ARMOUR;
    private static volatile boolean autoArmour = false;

    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("saiyan");
        LOOKS = b.comment("true: a transformed Saiyan is drawn with its form's glowing eyes, flame aura and power-up. false: only the plain particles of 3.65.0. Looks only.")
                .define("looks", true);
        ARMOUR = b.comment("true: a transformed Saiyan wears the Saiyan battle armour (forged on when the form starts, shattered when it ends). Looks only.")
                .define("armour", true);
        CHARGE_UP = b.comment("true: a form starts with the charge-up (rocks lift, energy streams in, the ground cracks, a column of light and shockwave rings). Looks only.")
                .define("chargeUp", true);
        FULL_DETAIL = b.comment("true: nearby Saiyans also get fur, a tail, lightning and rock chips in the forms that have them. false: the light version everywhere (about a fifth of the quads). Looks only.")
                .define("fullDetail", true);
        CHARGE_ANIM = b.comment("true: the body of a Saiyan powering up is animated (crouch, trembling flex, the snap open at the burst). false: the body keeps its normal pose. Looks only (3.71.0).")
                .define("chargeAnimation", true);
        HAIR = b.comment("true: a transformed Saiyan wears the form's own hair (Blender meshes: gold spikes, the long Super Saiyan 3 mane, the black Super Saiyan 4 mane, red, blue, silver and white hair). false: the old look with no hair. Looks only.")
                .define("hair", true);
        TAIL3D = b.comment("true: the Super Saiyan 4 forms wear the Blender tail (tapered, furred, swaying in three parts). false: the old camera-facing ribbon tail. Looks only.")
                .define("tail3d", true);
        MONKEY_TAIL = b.comment("true (default): the 3D tail is the furry brown monkey tail (gentle curve, slight taper, fur strands and a tuft). false: the older red tapered tail of 4.x. Needs saiyan.tail3d. Looks only (docs/body_parts_pass.md).")
                .define("monkeyTail", true);
        TAIL_WRAP = b.comment("true: the monkey tail is wrapped around the waist (the classic Saiyan pose) instead of hanging behind. Default false. Looks only.")
                .define("tailWrap", false);
        TAIL_ALL_FORMS = b.comment("true: every transformed Saiyan form wears the monkey tail, not only the Super Saiyan 4 forms. Default false. Looks only.")
                .define("tailAllForms", false);
        GOKU_NPC_LOOK = b.comment("true (default): the Goku boss wears the remade Goku NPC look in every one of his 14 forms (npc_skin_guide skin, approved Saiyan hair as 3D wedges). false: the older looks. Looks only.")
                .define("gokuNpcLook", true);
        STRAND_HAIR = b.comment("true (default, 5.9.0): the Saiyan hair is built from strands, each a chain of tapered cubes that bend and sway one after the other (the head part carries it). false: the older fixed Blender mesh hair. Needs saiyan.hair. Looks only.")
                .define("strandHair", true);
        SAIYAN_SPIKES = b.comment("true (default, 6.43.0): the Saiyan hair is the approved wedge shape (a few wide overlapping spikes). false: the 5.9.0 thin strands. Looks only.")
                .define("saiyanSpikes", true);
        FLOWING_HAIR = b.comment("true (default, 6.43.0): the hair moves with ki, speed, turning and falling, and pops when a form starts. false: the old gentle sway. Looks only.")
                .define("flowingHair", true);
        AURA_SHELL = b.comment("true (default, 5.11.0): a transformed Saiyan is wrapped in the animated flame silhouette of the anime (two layers, eight frames). false: the older soft column of light. Looks only.")
                .define("auraShell", true);
        KI_BLAST2 = b.comment("true (default, 5.12.0): Ki Blast, Rapid Barrage and the Flight Trail are drawn in the redone layered look (muzzle flash and ring, pulsing orb with swirl, streak and ghosts, shock ring and sparks; a ribbon with speed lines behind a flying Saiyan). false: the older Ki Blast look and no trail. Looks only.")
                .define("kiBlast2", true);
        SOLID_KI = b.comment("true (default): the ki of Goku and the Saiyans (aura, Kamehameha, Spirit Bomb, Dragon Fist, discs, blasts, God Bind) is drawn as real 3D models. false: the older flat ki look. Looks only (docs/owner/handoff/dragonball.md).")
                .define("solidKi", true);
        CLASSIC_VFX = b.comment("true: the Saiyan techniques (Ki Blast, Kamehameha, Spirit Bomb, Instant Transmission, Dragon Fist, ...) show only their old particles. false: the anime Ki effects are drawn too (beams, orbs, shock rings, the golden dragon). Looks only.")
                .define("classicVfx", false);
        AUTO_ARMOUR = b.comment("true: a transformed Saiyan is drawn in the cosmetic battle armour by itself (the look of 3.69.0 to 4.1.0, needs saiyan.armour too). false (default): a form hands out no armour; wear the craftable Saiyan alloy set instead. A worn alloy set always replaces the cosmetic one. Looks only.")
                .define("autoArmour", false);
        b.pop();
        SPEC = b.build();
    }

    public static boolean looks() { return looks; }
    public static boolean armour() { return armour; }
    public static boolean autoArmour() { return autoArmour; }
    public static boolean chargeUp() { return chargeUp; }
    public static boolean fullDetail() { return full; }
    public static boolean chargeAnimation() { return chargeAnim; }
    public static boolean hair() { return hair; }
    public static boolean tail3d() { return tail3d; }
    public static boolean monkeyTail() { return monkeyTail; }
    public static boolean tailWrap() { return tailWrap; }
    public static boolean tailAllForms() { return tailAllForms; }
    public static boolean strandHair() { return strandHair; }

    public static boolean gokuNpcLook() { return gokuNpcLook; }
    public static boolean flowingHair() { return flowingHair; }
    private static volatile boolean flowingHair = true;
    public static boolean auraShell() { return auraShell; }

    /** Registers the file and the reload hook (client only; called from NUSMP in the client block). */
    public static void init(IEventBus modBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, SPEC, "anime_multiverse/saiyan-look-client.toml");
        modBus.addListener((ModConfigEvent.Loading e) -> { if (e.getConfig().getSpec() == SPEC) apply(); });
        modBus.addListener((ModConfigEvent.Reloading e) -> { if (e.getConfig().getSpec() == SPEC) apply(); });
        SaiyanHairDraw.init(modBus);
        HairFlowTracker.init();
    }

    private static void apply() {
        try {
            looks = LOOKS.get(); armour = ARMOUR.get(); chargeUp = CHARGE_UP.get(); full = FULL_DETAIL.get(); chargeAnim = CHARGE_ANIM.get(); hair = HAIR.get(); tail3d = TAIL3D.get();
            monkeyTail = MONKEY_TAIL.get(); tailWrap = TAIL_WRAP.get(); tailAllForms = TAIL_ALL_FORMS.get(); strandHair = STRAND_HAIR.get(); gokuNpcLook = GOKU_NPC_LOOK.get(); auraShell = AURA_SHELL.get();
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setClassic(CLASSIC_VFX.get());
            autoArmour = AUTO_ARMOUR.get();
            flowingHair = FLOWING_HAIR.get();
            if (SAIYAN_SPIKES.get() != com.newuniverse.nusmp.saiyan.StrandHair.spikes()) { com.newuniverse.nusmp.saiyan.StrandHair.setSpikes(SAIYAN_SPIKES.get()); StrandHairModel.reset(); }
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setBlast2(KI_BLAST2.get());
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setSolid(SOLID_KI.get());
        } catch (IllegalStateException unloaded) {
            looks = true; armour = true; chargeUp = true; full = true; chargeAnim = true; hair = true; tail3d = true; monkeyTail = true; tailWrap = false; tailAllForms = false; strandHair = true; auraShell = true;
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setClassic(false);
            autoArmour = false;
            flowingHair = true;
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setBlast2(true);
            com.newuniverse.nusmp.vfx.client.layer.KiVfx.setSolid(true);
        }
    }
}
