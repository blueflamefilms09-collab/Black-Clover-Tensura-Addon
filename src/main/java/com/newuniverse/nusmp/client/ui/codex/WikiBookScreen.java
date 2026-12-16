package com.newuniverse.nusmp.client.ui.codex;

import com.newuniverse.nusmp.core.discovery.DiscoveryCache;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

/**
 * Why: the searchable wiki. Left: a search box and the matching entries (click one). Right: a book (the vanilla book texture) that shows the picked
 * entry as pages you flip with the arrows, the mouse wheel or the left/right keys. Entries come from the Codex data sections (Wiki, Rules, Lore ...)
 * and the magic attributes; an entry the player has not discovered yet is left out, so the search never leaks it. Client only, no packets; cost is
 * one {@link WikiSearch#search} pass over the entries per typed character (at most {@link WikiSearch#MAX_RESULTS} results kept).
 */
public final class WikiBookScreen extends Screen {
    private static final ResourceLocation BOOK = ResourceLocation.withDefaultNamespace("textures/gui/book.png");
    private static final int BOOK_W = 192, BOOK_H = 192, LIST_W = 130, ROW_H = 12, TEXT_W = 114, LINES = 14;
    private final Screen parent;
    private final String startQuery;
    private EditBox box;
    private List<WikiSearch.Entry> all = List.of(), results = List.of();
    private int listScroll, picked = -1, page;
    private List<List<String>> pages = List.of(List.of());
    private String lastQuery = null;

    public WikiBookScreen(Screen parent, String query) {
        super(Component.translatable("anime_multiverse.wiki.title"));
        this.parent = parent;
        this.startQuery = query == null ? "" : query;
    }

    private int left() { return (width - LIST_W - 8 - BOOK_W) / 2; }
    private int bookX() { return left() + LIST_W + 8; }
    private int top() { return Math.max(4, (height - BOOK_H) / 2); }

    @Override
    protected void init() {
        all = collect();
        box = new EditBox(font, left(), top(), LIST_W, 14, Component.translatable("anime_multiverse.wiki.search"));
        box.setMaxLength(60);
        box.setHint(Component.translatable("anime_multiverse.wiki.search.hint"));
        box.setValue(startQuery);
        addRenderableWidget(box);
        setInitialFocus(box);
        refresh();
        if (!results.isEmpty()) pick(0);
    }

    private static List<WikiSearch.Entry> collect() {
        List<WikiSearch.Entry> out = new ArrayList<>();
        for (var sec : CodexData.get().sections().entrySet()) {
            String section = CodexSources.sectionTitle(sec.getKey());
            for (CodexEntryData e : sec.getValue()) {
                if (!CodexData.shown(e.keys(), DiscoveryCache::visibleAny)) continue;
                out.add(new WikiSearch.Entry(section, EntryListPage.tr(e.title()), EntryListPage.tr(e.text())));
            }
        }
        try {
            for (CodexBlock b : CodexSources.magic())
                for (CodexRow r : b.rows())
                    if (CodexData.shown(r.keys(), DiscoveryCache::visibleAny)) out.add(new WikiSearch.Entry("Magic", r.title(), r.text() + (r.note().isEmpty() ? "" : "\n\n" + r.note())));
        } catch (RuntimeException | LinkageError ignored) { /* a registry not ready: the data sections still work */ }
        return out;
    }

    private void refresh() {
        String q = box.getValue();
        if (q.equals(lastQuery)) return;
        lastQuery = q;
        results = WikiSearch.search(all, q);
        listScroll = 0;
        picked = -1;
    }

    private void pick(int i) {
        picked = i;
        page = 0;
        WikiSearch.Entry e = results.get(i);
        List<String> lines = new ArrayList<>(WikiSearch.wrap(e.title(), TEXT_W, font::width));
        lines.add("");
        lines.addAll(WikiSearch.wrap(e.text(), TEXT_W, font::width));
        pages = WikiSearch.pages(lines, LINES);
    }

    private int visibleRows() { return (BOOK_H - 20) / ROW_H; }

    @Override
    public void tick() { refresh(); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        renderBackground(g, mx, my, pt);
        refresh();
        int lx = left(), ty = top(), bx = bookX();
        // result list
        int rows = visibleRows();
        if (results.isEmpty()) g.drawString(font, Component.translatable("anime_multiverse.wiki.none"), lx + 2, ty + 20, 0xFFAAAAAA, false);
        for (int r = 0; r < rows; r++) {
            int i = listScroll + r;
            if (i >= results.size()) break;
            int ry = ty + 18 + r * ROW_H;
            boolean hover = mx >= lx && mx < lx + LIST_W && my >= ry && my < ry + ROW_H;
            if (i == picked) g.fill(lx, ry, lx + LIST_W, ry + ROW_H, 0x66FFD966);
            else if (hover) g.fill(lx, ry, lx + LIST_W, ry + ROW_H, 0x33FFFFFF);
            g.drawString(font, font.plainSubstrByWidth(results.get(i).title(), LIST_W - 4), lx + 2, ry + 2, hover || i == picked ? 0xFFFFE9A0 : 0xFFFFFFFF, false);
        }
        g.drawString(font, results.size() + " / " + all.size(), lx + 2, ty + BOOK_H - 8, 0xFF888888, false);
        // the book
        g.blit(BOOK, bx, ty, 0, 0, BOOK_W, BOOK_H);
        List<String> lines = pages.get(Mth.clamp(page, 0, pages.size() - 1));
        for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), bx + 36, ty + 16 + i * 9, i == 0 && page == 0 && picked >= 0 ? 0xFF7A4A00 : 0xFF000000, false);
        String num = (page + 1) + " / " + pages.size();
        g.drawString(font, num, bx + BOOK_W - 44 - font.width(num), ty + 5, 0xFF000000, false);
        if (page > 0) g.drawString(font, "<", bx + 36, ty + BOOK_H - 20, hoverBtn(mx, my, bx + 30, ty + BOOK_H - 24) ? 0xFFB07000 : 0xFF000000, false);
        if (page < pages.size() - 1) g.drawString(font, ">", bx + 146, ty + BOOK_H - 20, hoverBtn(mx, my, bx + 140, ty + BOOK_H - 24) ? 0xFFB07000 : 0xFF000000, false);
        super.render(g, mx, my, pt);                                                   // the search box on top
    }

    private static boolean hoverBtn(int mx, int my, int x, int y) { return mx >= x && mx < x + 18 && my >= y && my < y + 16; }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (super.mouseClicked(mx, my, button)) return true;
        int lx = left(), ty = top(), bx = bookX();
        if (button == 0) {
            if (mx >= lx && mx < lx + LIST_W && my >= ty + 18 && my < ty + 18 + visibleRows() * ROW_H) {
                int i = listScroll + (int) ((my - ty - 18) / ROW_H);
                if (i < results.size()) { pick(i); return true; }
            }
            if (page > 0 && hoverBtn((int) mx, (int) my, bx + 30, ty + BOOK_H - 24)) { page--; return true; }
            if (page < pages.size() - 1 && hoverBtn((int) mx, (int) my, bx + 140, ty + BOOK_H - 24)) { page++; return true; }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (mx >= bookX()) { page = Mth.clamp(page + (sy < 0 ? 1 : -1), 0, pages.size() - 1); return true; }
        listScroll = Mth.clamp(listScroll + (sy < 0 ? 1 : -1), 0, Math.max(0, results.size() - visibleRows()));
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (!box.isFocused()) {
            if (key == 262 || key == 267) { page = Math.min(pages.size() - 1, page + 1); return true; }   // right / page down
            if (key == 263 || key == 266) { page = Math.max(0, page - 1); return true; }                 // left / page up
        }
        if (key == 257 && !results.isEmpty()) { pick(Math.max(0, picked)); return true; }               // enter: open the first (or the marked) result
        if (key == 264 && picked + 1 < results.size()) { pick(picked + 1); return true; }                // down / up walk the results
        if (key == 265 && picked > 0) { pick(picked - 1); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override public void onClose() { minecraft.setScreen(parent); }
}
