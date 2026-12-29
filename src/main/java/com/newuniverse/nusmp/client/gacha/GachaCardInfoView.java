package com.newuniverse.nusmp.client.gacha;

import com.newuniverse.nusmp.gacha.GachaCardInfo;
import net.minecraft.client.gui.Font;

import java.util.ArrayList;
import java.util.List;

/** Why (6.51.0): wraps the pure ability-sheet lines to a pixel width with the game's font. Client only; built when the sheet opens or redraws (a few dozen short strings). */
final class GachaCardInfoView {
    private GachaCardInfoView() {}

    static List<GachaCardInfo.Line> wrap(Font font, List<GachaCardInfo.Line> in, int width) {
        List<GachaCardInfo.Line> out = new ArrayList<>();
        for (var l : in) {
            String[] words = l.text().split(" ");
            StringBuilder cur = new StringBuilder();
            for (String w : words) {
                String t = cur.length() == 0 ? w : cur + " " + w;
                if (font.width(t) > width && cur.length() > 0) { out.add(new GachaCardInfo.Line(l.kind(), cur.toString())); cur = new StringBuilder(w); } else { cur = new StringBuilder(t); }
            }
            if (cur.length() > 0) out.add(new GachaCardInfo.Line(l.kind(), cur.toString()));
        }
        return out;
    }
}
