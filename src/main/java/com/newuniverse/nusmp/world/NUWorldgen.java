package com.newuniverse.nusmp.world;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceStructure;
import com.newuniverse.nusmp.wizard.tower.TowerStructure;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.NoneFeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/** Worldgen features. Placement/rarity live in data/anime_multiverse/worldgen + neoforge/biome_modifier JSON. */
public final class NUWorldgen {
    private NUWorldgen() {}
    public static final DeferredRegister<Feature<?>> FEATURES = DeferredRegister.create(Registries.FEATURE, NUSMP.MODID);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> GRIMOIRE_TOWER = FEATURES.register("grimoire_tower", GrimoireTowerFeature::new);
    public static final DeferredHolder<Feature<?>, Feature<NoneFeatureConfiguration>> LIBRARY_RUINS = FEATURES.register("library_ruins", LibraryRuinsFeature::new);

    /** 7.26.0: the one great Grimoire Tower of a world. */
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, NUSMP.MODID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES = DeferredRegister.create(Registries.STRUCTURE_PIECE, NUSMP.MODID);
    public static final DeferredHolder<StructureType<?>, StructureType<TowerStructure>> GREAT_TOWER = STRUCTURE_TYPES.register("great_tower", () -> () -> TowerStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> GREAT_TOWER_PIECE = STRUCTURE_PIECES.register("great_tower", () -> (StructurePieceType.ContextlessType) TowerStructure.Piece::new);

    /** 7.73.0: the way into the dungeon (its id stays anime_multiverse:mega_gateway). */
    public static final DeferredHolder<StructureType<?>, StructureType<EntranceStructure>> ENTRANCE = STRUCTURE_TYPES.register("dungeon_entrance", () -> () -> EntranceStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> ENTRANCE_PIECE = STRUCTURE_PIECES.register("dungeon_entrance", () -> (StructurePieceType.ContextlessType) EntranceStructure.Piece::new);

    /** The coliseum of the Magic Knights Entrance Exam. */
    public static final DeferredHolder<StructureType<?>, StructureType<com.newuniverse.nusmp.exam.ColiseumStructure>> COLISEUM = STRUCTURE_TYPES.register("exam_coliseum", () -> () -> com.newuniverse.nusmp.exam.ColiseumStructure.CODEC);
    public static final DeferredHolder<StructurePieceType, StructurePieceType> COLISEUM_PIECE = STRUCTURE_PIECES.register("exam_coliseum", () -> (StructurePieceType.ContextlessType) com.newuniverse.nusmp.exam.ColiseumStructure.Piece::new);
}
