package com.newuniverse.nusmp.vfx.client.follower.magic;

import com.newuniverse.nusmp.vfx.client.follower.FollowerFxMesh;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;

/** Which moves have flowing magic over their solid shapes. A move that is not named here is drawn as before. */
public final class MagicMoves {
    private MagicMoves() {}

    private static final java.util.Set<String> ALL = new java.util.TreeSet<>(java.util.Set.of("totality_path_of_totality", "primordial_first_fire_breath", "heavenpiercer_breach_of_heaven", "wtree_the_tree_still_stands", "wtree_the_tree_goes_home", "firstdawn_lotus_of_first_light", 
            "hollow_galaxy_rain", "hollow_hollow_sun_pull", "dawn_judgement_beam", "dawn_eternal_daybreak", "aurora_borealis_blessing", "rift_step",
            "hollow_firmament", "lunar_eclipse", "gleipnir_ragnarok_hunt", "winter_white_hunt", "pyre_of_the_last_library", "meteor_constellation", "sovereign_sword_rain", "veil_palace_garden", "gleipnir_spectral_lunge", "gleipnir_hunt_leap"));
    static { java.util.stream.Stream.of(HearthguardMoves.MOVES, ThornbowMoves.MOVES, DuskAcolyteMoves.MOVES, IronvineMoves.MOVES, SparkwrightMoves.MOVES, MistwalkerMoves.MOVES,
            EmberwingMoves.MOVES, FrostweaverMoves.MOVES, SunpetalMoves.MOVES, RavenshotMoves.MOVES, GraniteMoves.MOVES, FandanceMoves.MOVES, RuneboundMoves.MOVES,
            EmberAMoves.MOVES, FenrirAMoves.MOVES, FenrirBMoves.MOVES, GraceAMoves.MOVES, GraceBMoves.MOVES, ClockAMoves.MOVES,
            HollowAMoves.MOVES, HollowBMoves.MOVES, TreeAMoves.MOVES, TreeBMoves.MOVES, EclipseAMoves.MOVES, EclipseBMoves.MOVES,
            PiercerAMoves.MOVES, PiercerBMoves.MOVES, DragonAMoves.MOVES, DragonBMoves.MOVES, BulwarkAMoves.MOVES, BulwarkBMoves.MOVES,
            HarpoonerMoves.MOVES, StormcallerMoves.MOVES, VestalMoves.MOVES, JuggernautMoves.MOVES, RoninMoves.MOVES, ArtificerMoves.MOVES,
            TemplarMoves.MOVES, ArchonMoves.MOVES, OracleMoves.MOVES, HuntressMoves.MOVES, TitanMoves.MOVES, LancerMoves.MOVES,
            StoneMoves.MOVES, MoonbladeMoves.MOVES, GaleMoves.MOVES, CinderMoves.MOVES, MaidMoves.MOVES, FletcherMoves.MOVES, DollMoves.MOVES, DawnKnightMoves.MOVES, WinterMoves.MOVES, CrimsonAMoves.MOVES, CrimsonBMoves.MOVES, VeilAMoves.MOVES, VeilBMoves.MOVES).forEach(ALL::addAll); }

    public static boolean has(String move) { return ALL.contains(move) || PartyMagic.has(move); }
    public static java.util.Set<String> all() { return ALL; }

    /** Before the solid shapes of this move are played, after {@link #draw} at the same moment: some of them hang where the magic says (the wolf of Ragnarok Hunt turns to the real foes). */
    public static void hang(String move, FollowerFxMesh solid) { if (move.equals("gleipnir_ragnarok_hunt")) RagnarokHunt.hang(solid); }

    /** Adds the magic of a move at a moment (ticks). False = this move has none. */
    public static boolean draw(String move, MagicMesh m, float t) {
        if (PartyMagic.has(move)) { PartyMagic.draw(move, m, t); return true; }
        switch (move) {
            case "totality_path_of_totality" -> PathOfTotality.draw(m, t);
            case "primordial_first_fire_breath" -> FirstFire.draw(m, t);
            case "heavenpiercer_breach_of_heaven" -> BreachOfHeaven.draw(m, t);
            case "wtree_the_tree_still_stands" -> TreeStillStands.draw(m, t);
            case "wtree_the_tree_goes_home" -> TreeStillStands.drawFall(m, t);
            case "firstdawn_lotus_of_first_light" -> LotusOfFirstLight.draw(m, t);
            case "hollow_galaxy_rain" -> GalaxyRain.draw(m, t);
            case "hollow_hollow_sun_pull" -> HollowSun.draw(m, t);
            case "dawn_judgement_beam" -> JudgementBeam.draw(m, t);
            case "dawn_eternal_daybreak" -> EternalDaybreak.draw(m, t);
            case "aurora_borealis_blessing" -> BorealisBlessing.draw(m, t);
            case "rift_step" -> RiftStep.draw(m, t);
            case "hollow_firmament" -> HollowFirmament.draw(m, t);
            case "lunar_eclipse" -> LunarEclipse.draw(m, t);
            case "gleipnir_ragnarok_hunt" -> RagnarokHunt.draw(m, t);
            case "gleipnir_spectral_lunge" -> GreatWolf.lunge(m, t);
            case "gleipnir_hunt_leap" -> HuntLeap.draw(m, t);
            case "winter_white_hunt" -> WhiteHunt.draw(m, t);
            case "pyre_of_the_last_library" -> PyreOfTheLastLibrary.draw(m, t);
            case "meteor_constellation" -> MeteorConstellation.draw(m, t);
            case "sovereign_sword_rain" -> SwordRain.draw(m, t);
            case "veil_palace_garden" -> PalaceGarden.draw(m, t);
            default -> { return HearthguardMoves.draw(move, m, t) || ThornbowMoves.draw(move, m, t) || DuskAcolyteMoves.draw(move, m, t) || IronvineMoves.draw(move, m, t) || SparkwrightMoves.draw(move, m, t) || MistwalkerMoves.draw(move, m, t)
                    || EmberwingMoves.draw(move, m, t) || FrostweaverMoves.draw(move, m, t) || SunpetalMoves.draw(move, m, t) || RavenshotMoves.draw(move, m, t) || GraniteMoves.draw(move, m, t) || FandanceMoves.draw(move, m, t) || RuneboundMoves.draw(move, m, t)
                    || EmberAMoves.draw(move, m, t) || FenrirAMoves.draw(move, m, t) || FenrirBMoves.draw(move, m, t) || GraceAMoves.draw(move, m, t) || GraceBMoves.draw(move, m, t) || ClockAMoves.draw(move, m, t)
                    || HollowAMoves.draw(move, m, t) || HollowBMoves.draw(move, m, t) || TreeAMoves.draw(move, m, t) || TreeBMoves.draw(move, m, t) || EclipseAMoves.draw(move, m, t) || EclipseBMoves.draw(move, m, t)
                    || PiercerAMoves.draw(move, m, t) || PiercerBMoves.draw(move, m, t) || DragonAMoves.draw(move, m, t) || DragonBMoves.draw(move, m, t) || BulwarkAMoves.draw(move, m, t) || BulwarkBMoves.draw(move, m, t)
                    || HarpoonerMoves.draw(move, m, t) || StormcallerMoves.draw(move, m, t) || VestalMoves.draw(move, m, t) || JuggernautMoves.draw(move, m, t) || RoninMoves.draw(move, m, t) || ArtificerMoves.draw(move, m, t)
                    || TemplarMoves.draw(move, m, t) || ArchonMoves.draw(move, m, t) || OracleMoves.draw(move, m, t) || HuntressMoves.draw(move, m, t) || TitanMoves.draw(move, m, t) || LancerMoves.draw(move, m, t)
                    || StoneMoves.draw(move, m, t) || MoonbladeMoves.draw(move, m, t) || GaleMoves.draw(move, m, t) || CinderMoves.draw(move, m, t) || MaidMoves.draw(move, m, t) || FletcherMoves.draw(move, m, t) || DollMoves.draw(move, m, t) || DawnKnightMoves.draw(move, m, t) || WinterMoves.draw(move, m, t) || CrimsonAMoves.draw(move, m, t) || CrimsonBMoves.draw(move, m, t) || VeilAMoves.draw(move, m, t) || VeilBMoves.draw(move, m, t); }
        }
        return true;
    }
}
