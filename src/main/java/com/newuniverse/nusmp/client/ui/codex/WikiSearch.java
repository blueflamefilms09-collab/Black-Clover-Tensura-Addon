package com.newuniverse.nusmp.client.ui.codex;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/**
 * Why: the pure part of the wiki search and book reader (no Minecraft classes, so it is unit tested): ranking entries for a typed query and cutting
 * an entry's text into book pages. Client side only; cost per keystroke is one pass over about 100 short entries, capped at {@link #MAX_RESULTS}.
 */
public final class WikiSearch {
    private WikiSearch() {}

    public static final int MAX_RESULTS = 60;

    public record Entry(String section, String title, String text) {}

    /** Every word of the query must appear; title hits rank before text-only hits, then earlier hits, then shorter titles. An empty query lists everything in order. */
    public static List<Entry> search(List<Entry> all, String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.ROOT);
        if (q.isEmpty()) return new ArrayList<>(all.subList(0, Math.min(all.size(), MAX_RESULTS)));
        String[] words = q.split("\\s+");
        record Hit(Entry e, int score) {}
        List<Hit> hits = new ArrayList<>();
        for (Entry e : all) {
            String t = e.title().toLowerCase(Locale.ROOT), x = e.text().toLowerCase(Locale.ROOT);
            int score = 0;
            boolean all2 = true;
            for (String w : words) {
                int ti = t.indexOf(w), xi = x.indexOf(w);
                if (ti >= 0) score += ti == 0 ? 0 : 1; else if (xi >= 0) score += 100 + Math.min(xi, 99); else { all2 = false; break; }
            }
            if (all2) hits.add(new Hit(e, score));
        }
        hits.sort(Comparator.<Hit>comparingInt(Hit::score).thenComparingInt(h -> h.e().title().length()));
        List<Entry> out = new ArrayList<>();
        for (int i = 0; i < hits.size() && i < MAX_RESULTS; i++) out.add(hits.get(i).e());
        return out;
    }

    /** Greedy word wrap using the caller's width measure. */
    public static List<String> wrap(String text, int width, java.util.function.ToIntFunction<String> measure) {
        List<String> lines = new ArrayList<>();
        for (String para : (text == null ? "" : text).split("\n", -1)) {
            StringBuilder cur = new StringBuilder();
            for (String word : para.split(" ")) {
                String next = cur.length() == 0 ? word : cur + " " + word;
                if (cur.length() > 0 && measure.applyAsInt(next) > width) { lines.add(cur.toString()); cur = new StringBuilder(word); }
                else cur = new StringBuilder(next);
            }
            lines.add(cur.toString());
        }
        return lines;
    }

    /** Cuts wrapped lines into pages of {@code perPage} lines; always at least one page. */
    public static List<List<String>> pages(List<String> lines, int perPage) {
        int n = Math.max(1, perPage);
        List<List<String>> out = new ArrayList<>();
        for (int i = 0; i < lines.size(); i += n) out.add(new ArrayList<>(lines.subList(i, Math.min(lines.size(), i + n))));
        if (out.isEmpty()) out.add(new ArrayList<>());
        return out;
    }
}
