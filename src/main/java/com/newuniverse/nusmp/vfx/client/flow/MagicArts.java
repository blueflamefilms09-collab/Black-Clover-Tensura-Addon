package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.SpellArts;
import com.newuniverse.nusmp.vfx.SpellLooks;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/** The {@link MagicArt} behind every row of {@link SpellArts}. Render thread only. */
final class MagicArts {
    private MagicArts() {}

    /** The name after the {@code @} in spell_arts.txt; its figures are read when the first of its spells is seen. */
    static final Map<String, Supplier<MagicArt>> ALL = Map.ofEntries(Map.entry("ice", IceSpells::new),
        Map.entry("wind", WindSpells::new),
        Map.entry("light", LightSpells::new),
        Map.entry("lightning", LightningSpells::new),
        Map.entry("fire", FireSpells::new),
        Map.entry("blood", BloodSpells::new),
        Map.entry("sealing", SealingSpells::new),
        Map.entry("slash", SlashSpells::new),
        Map.entry("sword", SwordSpells::new),
        Map.entry("anti_magic", AntiMagicSpells::new),
        Map.entry("mirror", MirrorSpells::new),
        Map.entry("star", StarSpells::new),
        Map.entry("yami", YamiSpells::new),
        Map.entry("ash", AshSpells::new),
        Map.entry("cherry_blossom", CherryBlossomSpells::new),
        Map.entry("briar", BriarSpells::new),
        Map.entry("plant", PlantSpells::new),
        Map.entry("cotton", CottonSpells::new),
        Map.entry("food", FoodSpells::new),
        Map.entry("storm", StormSpells::new),
        Map.entry("explosion", ExplosionSpells::new),
        Map.entry("dark", DarkSpells::new),
        Map.entry("gravity", GravitySpells::new),
        Map.entry("curse", CurseSpells::new),
        Map.entry("mist", MistSpells::new),
        Map.entry("shadow", ShadowSpells::new),
        Map.entry("poison_plant", PoisonPlantSpells::new),
        Map.entry("steel", SteelSpells::new),
        Map.entry("world_tree", WorldTreeSpells::new),
        Map.entry("time", TimeSpells::new),
        Map.entry("bubble", BubbleSpells::new),
        Map.entry("thread", ThreadSpells::new),
        Map.entry("magma", MagmaSpells::new),
        Map.entry("demon_fire", DemonFireSpells::new),
        Map.entry("chain", ChainSpells::new),
        Map.entry("sand", SandSpells::new),
        Map.entry("beast", BeastSpells::new),
        Map.entry("bone", BoneSpells::new),
        Map.entry("transmutation", TransmutationSpells::new),
        Map.entry("recombination", RecombinationSpells::new),
        Map.entry("demon_ice", DemonIceSpells::new),
        Map.entry("glass", GlassSpells::new),
        Map.entry("sound", SoundSpells::new),
        Map.entry("water", WaterSpells::new),
        Map.entry("spatial", SpatialSpells::new),
        Map.entry("mercury", MercurySpells::new),
        Map.entry("iron", IronSpells::new),
        Map.entry("demon_water", DemonWaterSpells::new),
        Map.entry("song", SongSpells::new),
        Map.entry("dream", DreamSpells::new),
        Map.entry("air", AirSpells::new),
        Map.entry("barrier", BarrierSpells::new),
        Map.entry("compass", CompassSpells::new),
        Map.entry("copper", CopperSpells::new),
        Map.entry("demon_beast", DemonBeastSpells::new),
        Map.entry("soul", SoulSpells::new),
        Map.entry("bronze", BronzeSpells::new),
        Map.entry("key", KeySpells::new),
        Map.entry("copy", CopySpells::new),
        Map.entry("corundum", CorundumSpells::new),
        Map.entry("tree", TreeSpells::new),
        Map.entry("creation", CreationSpells::new),
        Map.entry("kotodama", KotodamaSpells::new),
        Map.entry("crystal", CrystalSpells::new),
        Map.entry("mineral", MineralSpells::new),
        Map.entry("stone", StoneSpells::new),
        Map.entry("permeation", PermeationSpells::new),
        Map.entry("switching", SwitchingSpells::new),
        Map.entry("smoke", SmokeSpells::new),
        Map.entry("snow", SnowSpells::new),
        Map.entry("body", BodySpells::new),
        Map.entry("rock", RockSpells::new),
        Map.entry("sandstone", SandstoneSpells::new),
        Map.entry("fungus", FungusSpells::new),
        Map.entry("poison", PoisonSpells::new),
        Map.entry("vine", VineSpells::new),
        Map.entry("scale", ScaleSpells::new),
        Map.entry("wing", WingSpells::new),
        Map.entry("eyeball", EyeballSpells::new),
        Map.entry("red_ochre", RedOchreSpells::new),
        Map.entry("shakudo", ShakudoSpells::new),
        Map.entry("eye", EyeSpells::new),
        Map.entry("game", GameSpells::new),
        Map.entry("dice", DiceSpells::new),
        Map.entry("legion", LegionSpells::new),
        Map.entry("butoh", ButohSpells::new),
        Map.entry("air_ultimate", AirUltimateSpells::new),
        Map.entry("barrier_ultimate", BarrierUltimateSpells::new),
        Map.entry("soul_corpse", SoulCorpseSpells::new),
        Map.entry("gel", GelSpells::new),
        Map.entry("ice_wedge", IceWedgeSpells::new),
        Map.entry("curse_warding", CurseWardingSpells::new),
        Map.entry("spike", SpikeSpells::new),
        Map.entry("mud", MudSpells::new));
    private static final Map<String, MagicArt> READY = new HashMap<>();
    private static final MagicArt[] ART = new MagicArt[SpellArts.ROWS.size()];
    private static final int[] SPELL = new int[ART.length];

    static MagicArt art(String name) { return READY.computeIfAbsent(name, n -> ALL.get(n).get()); }

    /** The tick of the spell's blow ({@link MagicArt#blow}), or -1. */
    static float blow(int row, float dur) { ready(row); return SPELL[row] < 0 ? -1 : ART[row].blow(SPELL[row], dur); }

    /** {@link MagicArt#colours} of a row. */
    static ScreenColours colours(int row, float dur) { ready(row); return SPELL[row] < 0 ? null : ART[row].colours(SPELL[row], dur); }

    /** {@link MagicArt#lift} of a row. */
    static float lift(int row) { ready(row); return SPELL[row] < 0 ? 1 : ART[row].lift(SPELL[row]); }

    /** {@link MagicArt#seek}, {@link MagicArt#caster} and {@link MagicArt#turns} of a row. */
    static float seek(int row, int part, float size) { ready(row); return SPELL[row] < 0 ? 0 : ART[row].seek(SPELL[row], part, size); }
    static boolean caster(int row) { ready(row); return SPELL[row] >= 0 && ART[row].caster(SPELL[row]); }
    static boolean turns(int row) { ready(row); return SPELL[row] >= 0 && ART[row].turns(SPELL[row]); }

    static final int DARK_TICKS = 8;
    /** How dark the screen is, 0 to a quarter, {@code t} ticks after it began ({@link MagicScreen}). */
    static float dark(float t, float strength) { return t <= 0 || t >= DARK_TICKS ? 0 : 0.25f * strength * (float) Math.sin(Math.PI * t / DARK_TICKS); }

    private static MagicArt ready(int row) {
        MagicArt a = ART[row];
        if (a == null) {
            SpellArts.Row r = SpellArts.ROWS.get(row);
            a = ART[row] = art(r.art());
            SPELL[row] = Arrays.asList(a.pages()).indexOf(r.page());
        }
        return a;
    }

    static void draw(MagicMesh m, int row, int part, float t, float dur, float len, float size, int tint) {
        MagicArt a = ready(row);
        int s = SPELL[row];
        if (s < 0) return;
        a.tint = tint;
        int from = m.quads();
        if (part == SpellLooks.CAST) a.cast(m, s, t, dur, len, size); else if (part == SpellLooks.ZONE) a.zone(m, s, t, dur, size); else a.burst(m, s, t, dur, size);
        SpellArts.Row r = SpellArts.ROWS.get(row);
        InView.fit(m, from, r.art(), r.page(), part, t, dur, len);
    }
}
