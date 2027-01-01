package com.newuniverse.nusmp.client.saiyan;

import com.newuniverse.nusmp.client.ui.system.SystemPanel;
import com.newuniverse.nusmp.client.ui.system.UiInk;
import com.newuniverse.nusmp.saiyan.system.SaiyanView;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;

/** The Saiyan System: one pop-up instead of 22 keys. Open in the game: {@code mc.setScreen(new SystemWindow("Saiyan System", panel, UiTheme.motion(), key))}; a new view arrives: {@link #update}. */
public final class SaiyanSystemPanel extends SystemPanel {
    private SaiyanView v;
    private final BiConsumer<Integer, String> ask;
    /** ask: sends SaiyanSystemNet.Req(what, id) to the server. */
    public SaiyanSystemPanel(SaiyanView v, BiConsumer<Integer, String> ask) { super(Skin.SAIYAN); this.v = v; this.ask = ask; }
    public void update(SaiyanView now) { v = now; }

    @Override protected String title() { return "SAIYAN SYSTEM  -  " + (v.awakened() ? v.ultimate() : v.unique().isEmpty() ? "no skill chosen yet" : v.unique()).toUpperCase(Locale.ROOT); }
    @Override protected String[] tabs() { return new String[]{"Status", "Skills", "Forms", "Arts", "Training", "Paths", "Log"}; }
    @Override protected String comment() { return v.comment(); }
    @Override protected String[] boot() { return new String[]{"SAIYAN SYSTEM", "Reading Battle Power ... OK", "Reading blood memory ... OK", "Measuring Ki ... OK", "The scouter holds. For now."}; }

    @Override protected void page(UiInk g, float mx, float my) {
        switch (page) {
            case 0 -> status(g, mx, my);
            case 1 -> { heading(g, v.awakened() ? "Ultimate skill" : "Unique skill", 10, TOP, W - 20); label(g, v.points() + " points. Click a skill to raise it.", 150, TOP, DIM); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 1, rows(v.skills()), r -> ask.accept(SaiyanView.REQ_UPGRADE, r.id())); }
            case 2 -> { heading(g, "Forms", 10, TOP, W - 20); label(g, "Click: choose the form your transform key uses.", 70, TOP, DIM); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 2, rows(v.forms()), r -> ask.accept(SaiyanView.REQ_FORM, r.id())); }
            case 3 -> { heading(g, "Arts", 10, TOP, W - 20); label(g, "Click: put it in the next quick slot.", 70, TOP, DIM); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 2, rows(v.arts()), r -> ask.accept(SaiyanView.REQ_ART, r.id())); }
            case 4 -> { heading(g, "Training", 10, TOP, W - 20); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 1, rows(v.training()), r -> {}); }
            case 5 -> { heading(g, "The twelve paths", 10, TOP, W - 20); label(g, "Unique  >  God ultimate", 130, TOP, DIM); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 1, rows(v.paths()), r -> ask.accept(SaiyanView.REQ_SKILL, r.id())); }
            default -> { heading(g, "Log", 10, TOP, W - 20); list(g, mx, my, 10, TOP + 15, W - 24, BOTTOM, 1, v.log().stream().map(s -> new Row("", s, "", 1, -1, s)).toList(), r -> {}); }
        }
    }

    private void status(UiInk g, float mx, float my) {
        heading(g, v.name(), 10, TOP, 150); label(g, v.rank(), 10, TOP + 16, TEXT);
        bar(g, 10, TOP + 32, 150, (float) (v.bp() / Math.max(1, v.nextBp())), skin.gold(), "Battle Power", num(v.bp()) + " / " + num(v.nextBp()));
        bar(g, 10, TOP + 52, 150, v.ki() / (float) Math.max(1, v.kiMax()), 0x5AD0FF, "Ki", num(v.ki()) + " / " + num(v.kiMax()));
        bar(g, 10, TOP + 72, 150, v.stamina() / (float) Math.max(1, v.staminaMax()), 0x8FE07A, "Stamina", v.stamina() + " / " + v.staminaMax());
        bar(g, 10, TOP + 92, 150, v.mastery(), skin.accent(), "Mastery", Math.round(v.mastery() * 100) + "%");
        label(g, "Form: " + v.form(), 10, TOP + 118, TEXT); label(g, "Zenkai: " + v.zenkai(), 10, TOP + 131, TEXT); label(g, "Points to spend: " + v.points(), 10, TOP + 144, skin.gold());
        heading(g, "In use", 176, TOP, W - 186);
        int y = TOP + 16;
        for (List<SaiyanView.Line> l : List.of(v.skills(), v.arts())) for (SaiyanView.Line x : l) if (x.state() == 2 && y < TOP + 130) { label(g, x.name(), 180, y, TEXT); y += 12; }
        boolean ready = !v.awakened() && v.mastery() >= 1;
        button(g, mx, my, 176, BOTTOM - 22, W - 186, v.awakened() ? "Awakened" : "Awaken the ultimate", ready, v.awakened() ? "Your ultimate is awake." : ready ? "Everything is ready. This starts the trial." : "Master the unique skill first, then pass its trial (see Paths).", () -> ask.accept(SaiyanView.REQ_AWAKEN, ""));
    }
    private static List<Row> rows(List<SaiyanView.Line> l) { return l.stream().map(x -> new Row(x.id(), x.name(), x.right(), x.state(), x.part(), x.tip())).toList(); }
    private static String num(double n) { return n >= 1e9 ? String.format(Locale.ROOT, "%.1fB", n / 1e9) : n >= 1e6 ? String.format(Locale.ROOT, "%.1fM", n / 1e6) : n >= 1e4 ? String.format(Locale.ROOT, "%.1fK", n / 1e3) : String.valueOf((long) n); }
}
