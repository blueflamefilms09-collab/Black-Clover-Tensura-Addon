package com.newuniverse.nusmp.skillshop;

import com.google.gson.*;
import java.util.*;

/** Which skills the shop may sell. Plain Java. Rules: data/anime_multiverse/skill_shop/rules.json. A skill that a later version registers is in by itself. */
public record SkillPool(Set<String> always, List<String> skipPrefixes, Set<String> skip, Map<String, String> firstForm) {
    public static SkillPool read(JsonObject o) {
        Map<String, String> f = new HashMap<>(); o.getAsJsonObject("first_form").entrySet().forEach(e -> f.put(e.getKey(), e.getValue().getAsString()));
        return new SkillPool(Set.copyOf(list(o, "always")), List.copyOf(list(o, "skip_prefixes")), Set.copyOf(list(o, "skip")), Map.copyOf(f));
    }
    private static List<String> list(JsonObject o, String key) { List<String> l = new ArrayList<>(); for (JsonElement x : o.getAsJsonArray(key)) l.add(x.getAsString()); return l; }
    public boolean allowed(String id) { return always.contains(id) || !skip.contains(id) && skipPrefixes.stream().noneMatch(id::startsWith); }

    /** all = path of every registered skill with the mod's own namespace (SkillAPI.getSkillRegistry().getIds()). Sorted, so the shop's dice give the same shelf for everyone. */
    public List<String> forSale(Collection<String> all) { return all.stream().filter(id -> { String first = firstForm.get(id); return allowed(id) && !(first != null && allowed(first) && all.contains(first)); }).distinct().sorted().toList(); }
    /** Ask again on the server before gold is taken: for sale, and the player has neither it nor its last form. */
    public boolean mayBuy(String id, Collection<String> all, Set<String> owned) { return !owned.contains(id) && forSale(all).contains(id) && firstForm.entrySet().stream().noneMatch(e -> e.getValue().equals(id) && owned.contains(e.getKey())); }
}
