package com.newuniverse.nusmp.arc.nameless;

import com.newuniverse.nusmp.arc.ArcCharacter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Why: the six floor elites as thin entity classes over {@link FloorElite} and {@link EliteMath#SPECS}: one subclass per floor so each has its own entity type. The characters are built once here.
 */
public final class FloorElites {
    private FloorElites() {}

    private static final Map<String, ArcCharacter> CHARACTERS = new LinkedHashMap<>();
    static {
        for (EliteMath.Spec s : EliteMath.SPECS) CHARACTERS.put(s.id(), FloorElite.character(s));
    }

    public static ArcCharacter character(String id) { return CHARACTERS.get(id); }

    public static java.util.Collection<ArcCharacter> all() { return CHARACTERS.values(); }

    public static final class Captain extends FloorElite {
        public Captain(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("zombie_captain"); }
    }

    public static final class Deadtiger extends FloorElite {
        public Deadtiger(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("deadtiger_skeleton"); }
    }

    public static final class Saber extends FloorElite {
        public Saber(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("dragonoid_zombie_saber"); }
    }

    public static final class Naga extends FloorElite {
        public Naga(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("naga_skeleton"); }
    }

    public static final class Orthros extends FloorElite {
        public Orthros(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("orthros_zombie"); }
    }

    public static final class Chimera extends FloorElite {
        public Chimera(EntityType<? extends FloorElite> t, Level l) { super(t, l); }
        @Override EliteMath.Spec spec() { return EliteMath.byId("chimera_skeleton"); }
    }
}
