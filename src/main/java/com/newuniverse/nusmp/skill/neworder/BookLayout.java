package com.newuniverse.nusmp.skill.neworder;

import java.util.ArrayList;
import java.util.List;

/** Where everything stands on the Orders screen, for any window. Pure, so a test can prove that nothing overlaps and nothing leaves its panel (the owner: no clipping, ever). */
public final class BookLayout {
    public record Box(int x, int y, int w, int h) {
        public Box inset(int by) { return new Box(x + by, y + by, w - 2 * by, h - 2 * by); }
        public boolean has(double px, double py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    public static final int COLUMNS = 5;
    public final Box title, flag, mastery, bar, list, page, head, line, words, chips, hint;
    /** Inside the list: the themis label, the height of one row of seals and the size of a seal. */
    public final Box themisLabel;
    public final int rowHeight, seal;

    public BookLayout(int width, int height, int titleWidth, int masteryWidth) {
        title = new Box(4, 3, titleWidth, 34);
        mastery = new Box(width - 4 - masteryWidth, 3, masteryWidth, 34);
        flag = new Box(title.x + title.w + 6, 5, Math.max(0, mastery.x - title.x - title.w - 12), 30);
        bar = new Box(4, height - 30, width - 8, 27);
        list = new Box(4, 40, Math.min(150, width * 44 / 100), bar.y - 3 - 40);
        page = new Box(list.x + list.w + 4, list.y, width - 4 - (list.x + list.w + 4), list.h);
        Box in = list.inset(5);
        rowHeight = (in.h - 9) / 4;
        seal = Math.max(8, Math.min(Math.min(in.w / COLUMNS - 4, rowHeight - 10), 22));
        themisLabel = new Box(in.x, in.y + 3 * rowHeight, in.w, 9);
        Box p = page.inset(5);
        head = new Box(p.x, p.y, p.w, 30);
        line = new Box(p.x, p.y + 31, p.w, 2);
        hint = new Box(p.x, p.y + p.h - 8, p.w, 8);
        chips = new Box(p.x, hint.y - 13, p.w, 11);
        words = new Box(p.x, p.y + 35, p.w, chips.y - 2 - (p.y + 35));
    }

    /** The cell of the seal at {@code i} of the 14 rules of New Order, or of the 4 of Themis. */
    public Box cell(int i, boolean themis) {
        Box in = list.inset(5);
        int w = in.w / COLUMNS;
        return new Box(in.x + (i % COLUMNS) * w, (themis ? themisLabel.y + themisLabel.h : in.y) + (themis ? 0 : i / COLUMNS * rowHeight), w, rowHeight);
    }

    /** The cards of a rule with {@code n} forms, in two columns. {@code tall} 0 = share the whole room; else each row is that high (a small window: names only). */
    public List<Box> cards(int n, int tall) {
        int columns = n > 1 ? 2 : 1, rows = (n + columns - 1) / columns, w = (words.w - 3 * (columns - 1)) / columns, h = tall > 0 ? tall : (words.h - 3 * (rows - 1)) / rows;
        List<Box> out = new ArrayList<>();
        for (int k = 0; k < n; k++) out.add(new Box(words.x + (k % columns) * (w + 3), words.y + (k / columns) * (h + (tall > 0 ? 2 : 3)), w, h));
        return out;
    }

    /** Under the name-only cards: the words of the pointed one. */
    public Box detail(int n, int tall) {
        List<Box> c = cards(n, tall);
        int top = c.get(n - 1).y() + tall + 1;
        return new Box(words.x, top, words.w, words.y + words.h - top);
    }

    /** The four seals of the standing bar, right of its label. */
    public Box standing(int i, int labelWidth) {
        Box in = bar.inset(5);
        int w = (in.w - labelWidth) / 4;
        return new Box(in.x + labelWidth + i * w, in.y, w, in.h);
    }
}
