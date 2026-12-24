package com.newuniverse.nusmp.skill.neworder;

import com.newuniverse.nusmp.skill.neworder.BookLayout.Box;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Nothing on the Orders screen overlaps or leaves its panel, down to the smallest window the game allows. */
class BookLayoutTest {
    private static void apart(String where, Box in, List<Box> boxes) {
        for (int i = 0; i < boxes.size(); i++) {
            Box a = boxes.get(i);
            assertTrue(a.w() > 0 && a.h() > 0 && a.x() >= in.x() && a.y() >= in.y() && a.x() + a.w() <= in.x() + in.w() && a.y() + a.h() <= in.y() + in.h(), where + ": " + a + " leaves " + in);
            for (int j = i + 1; j < boxes.size(); j++) {
                Box b = boxes.get(j);
                assertTrue(a.x() + a.w() <= b.x() || b.x() + b.w() <= a.x() || a.y() + a.h() <= b.y() || b.y() + b.h() <= a.y(), where + ": " + a + " overlaps " + b);
            }
        }
    }

    @Test
    void nothingOverlapsAtAnySize() {
        for (int[] s : new int[][]{{320, 240}, {427, 240}, {480, 270}, {640, 360}, {854, 480}, {1920, 1080}}) {
            BookLayout l = new BookLayout(s[0], s[1], 112, 64);
            String at = s[0] + "x" + s[1];
            apart(at, new Box(0, 0, s[0], s[1]), List.of(l.title, l.flag, l.mastery, l.list, l.page, l.bar));
            List<Box> seals = new ArrayList<>(List.of(l.themisLabel));
            for (int i = 0; i < 14; i++) seals.add(l.cell(i, false));
            for (int i = 0; i < 4; i++) seals.add(l.cell(i, true));
            apart(at, l.list.inset(5), seals);
            assertTrue(l.seal + 10 <= l.rowHeight && l.seal <= l.cell(0, false).w(), at + ": a seal and its name do not fit their cell");
            apart(at, l.page.inset(5), List.of(l.head, l.line, l.words, l.chips, l.hint));
            for (int n = 1; n <= 4; n++) {
                apart(at, l.words, l.cards(n, 0));
                List<Box> small = new ArrayList<>(l.cards(n, 15));
                small.add(l.detail(n, 15));
                apart(at, l.words, small);
            }
            List<Box> bar = new ArrayList<>();
            for (int i = 0; i < 4; i++) bar.add(l.standing(i, 40));
            apart(at, l.bar.inset(5), bar);
        }
    }
}
