package com.newuniverse.nusmp.wizard;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.newuniverse.nusmp.blackclover.MagicType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/** 7.25.0: which bookmark of the Chosen Path's book each magic stands under ({@code data/anime_multiverse/tower/magic_tabs.json}). A magic the file does not name goes by its soul, so none is ever missing. Pure. */
public final class MagicShelves {
    private MagicShelves() {}

    /** One heading of one bookmark; {@code group} is empty when the bookmark has no headings. */
    public record Shelf(String tab, String group, List<MagicType> magics) {}

    public static final List<String> TABS = List.of("fire", "water", "wind", "earth", "light", "dark", "misc");

    private static volatile List<Shelf> loaded = List.of();

    static void install(List<Shelf> shelves) { loaded = shelves; }

    /** Reads the file; throws on an unknown bookmark, an unknown magic or a magic named twice. */
    static List<Shelf> parse(String json) {
        List<Shelf> out = new ArrayList<>();
        Set<MagicType> seen = EnumSet.noneOf(MagicType.class);
        for (JsonElement e : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("shelves")) {
            JsonObject o = e.getAsJsonObject();
            String tab = o.get("tab").getAsString();
            if (!TABS.contains(tab)) throw new IllegalArgumentException("unknown bookmark " + tab);
            List<MagicType> magics = new ArrayList<>();
            for (JsonElement m : o.getAsJsonArray("magics")) {
                MagicType t = MagicType.valueOf(m.getAsString());
                if (!seen.add(t)) throw new IllegalArgumentException(t + " stands on two shelves");
                magics.add(t);
            }
            out.add(new Shelf(tab, o.has("group") ? o.get("group").getAsString() : "", List.copyOf(magics)));
        }
        return List.copyOf(out);
    }

    /** The pool on its shelves, in the order of the bookmarks; empty shelves are left out. */
    static List<Shelf> of(List<MagicType> pool) {
        List<MagicType> left = new ArrayList<>(pool);
        for (Shelf s : loaded) left.removeAll(s.magics());
        List<Shelf> out = new ArrayList<>();
        for (String tab : TABS) {
            for (Shelf s : loaded) if (s.tab().equals(tab)) add(out, tab, s.group(), s.magics().stream().filter(pool::contains).toList());
            add(out, tab, "", left.stream().filter(m -> tab.equals(bySoul(m))).toList());
        }
        return out;
    }

    private static void add(List<Shelf> out, String tab, String group, List<MagicType> magics) { if (!magics.isEmpty()) out.add(new Shelf(tab, group, magics)); }

    private static String bySoul(MagicType m) {
        return switch (m.soulType) {
            case "FLAME" -> "fire";
            case "WATER" -> "water";
            case "WIND" -> "wind";
            case "EARTH" -> "earth";
            case "LIGHT" -> "light";
            case "DARKNESS" -> "dark";
            default -> "misc";
        };
    }

    /** What the screen is told: the shelves with the magics' names (about 1.5 KB with every magic). */
    static CompoundTag toTag(List<MagicType> pool, boolean gift, boolean longTrial, int roads) {
        ListTag list = new ListTag();
        for (Shelf s : of(pool)) {
            CompoundTag t = new CompoundTag();
            t.putString("t", s.tab());
            t.putString("g", s.group());
            t.putString("m", String.join(",", s.magics().stream().map(Enum::name).toList()));
            list.add(t);
        }
        CompoundTag out = new CompoundTag();
        out.put("S", list);
        out.putBoolean("G", gift);
        out.putBoolean("L", longTrial);
        out.putInt("R", roads);
        return out;
    }
}
