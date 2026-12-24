package com.newuniverse.nusmp.skill.avatarpath;

import io.github.manasmods.manascore.config.ConfigRegistry;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.tensura.config.ReincarnationConfig;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * The races an avatar can be born as: the fifteen painted families, then every other race a player may start as on this server (Tensura's own starting list, where other mods
 * and packs add theirs). A key is a family name ("GOBLIN") or a race id ("somemod:oni"); it is what {@link AvatarRoster.Individual#family} holds.
 */
final class AvatarRaces {
    private AvatarRaces() {}

    /** Most races of other mods on the screen, so its packet stays small. */
    private static final int MOST = 48;

    static AvatarRules.Family builtIn(String key) {
        for (AvatarRules.Family f : AvatarRules.Family.values()) if (f.name().equalsIgnoreCase(key)) return f;
        return null;
    }

    private static ManasRace race(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id);
        return r == null ? null : RaceAPI.getRaceRegistry().get(r);
    }

    static List<String> keys() {
        List<String> out = new ArrayList<>();
        for (AvatarRules.Family f : AvatarRules.Family.values()) out.add(f.name());
        for (String id : starting())
            if (out.size() < AvatarRules.Family.values().length + MOST && !out.contains(id) && race(id) != null
                    && java.util.Arrays.stream(AvatarRules.Family.values()).noneMatch(f -> f.baseRace.equals(id))) out.add(id);
        return out;
    }

    private static List<String> starting() {
        try {
            var races = ConfigRegistry.getConfig(ReincarnationConfig.class).Races;
            return races.startingRaces == null ? List.of() : List.copyOf(races.startingRaces);
        } catch (RuntimeException e) {
            return List.of();
        }
    }

    /** The key as this server knows it, or null when no avatar may be born as it. */
    static String find(String word) {
        return keys().stream().filter(k -> k.equalsIgnoreCase(word)).findFirst().orElse(null);
    }

    static String id(String key) {
        AvatarRules.Family f = builtIn(key);
        return f != null ? f.baseRace : key;
    }

    /** The numbers a race goes by: its own family's, or for another mod's race those of a family as hard as it is. */
    static AvatarRules.Family family(String key) {
        AvatarRules.Family f = builtIn(key);
        if (f != null) return f;
        ManasRace race = race(key);
        if (race == null) return AvatarRules.Family.HUMAN;
        return switch (race.getDifficulty()) {
            case EASY -> AvatarRules.Family.BEASTFOLK;
            case INTERMEDIATE -> AvatarRules.Family.OGRE;
            default -> AvatarRules.Family.DAEMON;
        };
    }

    static String name(String key) {
        AvatarRules.Family f = builtIn(key);
        if (f != null) return f.name().charAt(0) + f.name().substring(1).toLowerCase(Locale.ROOT);
        ManasRace race = race(key);
        return race == null || race.getName() == null ? key : race.getName().getString();
    }
}
