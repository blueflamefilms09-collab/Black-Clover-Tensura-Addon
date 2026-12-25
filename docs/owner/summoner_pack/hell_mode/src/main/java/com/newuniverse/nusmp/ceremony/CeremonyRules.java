package com.newuniverse.nusmp.ceremony;

import com.google.gson.JsonObject;
import java.util.*;
import java.util.random.RandomGenerator;

/** The Appraisal Ceremony without Minecraft: which skills can come, and the three lights. Rules: data/anime_multiverse/ceremony/rules.json. */
public record CeremonyRules(Set<String> always, List<String> skipPrefixes, Set<String> skip, Map<String, String> firstForm) {
    /** After so many ceremonies the player picks freely from everything that is left. */
    public static final int FREE_CHOICE = 10;
    /** One skill in the pool. weight: higher = comes more often. */
    public record Entry(String id, int weight) {}

    public static CeremonyRules read(JsonObject o) {
        Set<String> y = new HashSet<>(); o.getAsJsonArray("always").forEach(x -> y.add(x.getAsString())); List<String> p = new ArrayList<>(); o.getAsJsonArray("skip_prefixes").forEach(x -> p.add(x.getAsString())); Set<String> s = new HashSet<>(); o.getAsJsonArray("skip").forEach(x -> s.add(x.getAsString()));
        Map<String, String> f = new HashMap<>(); o.getAsJsonObject("first_form").entrySet().forEach(e -> f.put(e.getKey(), e.getValue().getAsString())); return new CeremonyRules(Set.copyOf(y), List.copyOf(p), Set.copyOf(s), Map.copyOf(f));
    }
    public boolean allowed(String id) { return always.contains(id) || !skip.contains(id) && skipPrefixes.stream().noneMatch(id::startsWith); }

    /** all = path of every registered skill of the mod and its weight. owned = what the player has. A last form is never offered while its first form can be. */
    public List<Entry> pool(Map<String, Integer> all, Set<String> owned) {
        Map<String, Integer> out = new TreeMap<>();
        all.forEach((id, w) -> {
            if (!allowed(id) || owned.contains(id)) return; String first = firstForm.get(id);
            if (first != null && allowed(first) && all.containsKey(first)) return;                                         // it is reached by growing the first form
            if (firstForm.entrySet().stream().anyMatch(e -> e.getValue().equals(id) && owned.contains(e.getKey()))) return;      // has the last form already
            out.put(id, Math.max(1, w));
        });
        return out.entrySet().stream().map(e -> new Entry(e.getKey(), e.getValue())).toList();
    }
    /** n different skills. */
    public static List<String> lights(List<Entry> pool, int n, RandomGenerator r) {
        List<Entry> left = new ArrayList<>(pool); List<String> out = new ArrayList<>();
        while (out.size() < n && !left.isEmpty()) { int x = r.nextInt(left.stream().mapToInt(Entry::weight).sum()), i = 0; while ((x -= left.get(i).weight()) >= 0) i++; out.add(left.remove(i).id()); }
        return out;
    }
}
