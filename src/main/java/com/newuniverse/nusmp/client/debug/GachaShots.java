package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.client.gacha.menu.GachaMenuScreen;
import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaData;
import com.newuniverse.nusmp.gacha.GachaNet;
import com.newuniverse.nusmp.gacha.GachaPool;
import com.newuniverse.nusmp.gacha.GachaService;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.SkillAPI;
import io.github.manasmods.tensura.storage.TensuraStorages;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/** The Gacha scene of the CI screenshot run (commit token [shot-gacha]): the new menu's pages at both stages, every step of the show, cards and won weapons, a real ten-roll and small windows. CI only, client only. */
final class GachaShots {
    private GachaShots() {}

    private static int step = -1, shown;
    private static List<GachaNet.Result> prizes;

    private static void server(Minecraft mc, Player p, Consumer<ServerPlayer> c) {
        var s = mc.getSingleplayerServer();
        if (s != null) s.execute(() -> { try { var sp = s.getPlayerList().getPlayer(p.getUUID()); if (sp != null) c.accept(sp); } catch (RuntimeException | LinkageError e) { ClientShot.say("gacha: " + e); } });
    }
    /** Learning costs magicule, except in creative; then back to survival, so the menu shows prices. */
    private static void learn(ServerPlayer sp, io.github.manasmods.manascore.skill.api.ManasSkillInstance skill) {
        var cmd = sp.createCommandSourceStack().withPermission(2); sp.server.getCommands().performPrefixedCommand(cmd, "gamemode creative @s"); sp.server.getCommands().performPrefixedCommand(cmd, "attribute @s tensura:max_magicule base set 1250000");
        var ex = TensuraStorages.getExistenceFrom(sp); if (ex != null) { ex.setMagicule(1.0e6); ex.markDirty(); }
        SkillAPI.getSkillsFrom(sp).learnSkill(skill); sp.server.getCommands().performPrefixedCommand(cmd, "gamemode survival @s"); ClientShot.say("gacha: has the skill " + GachaService.has(sp));
    }
    private static GachaNet.Result card(String id, int got) { int i = GachaCards.index(id); return new GachaNet.Result(GachaCards.ALL.get(i).rarity().ordinal(), i, got, GachaCards.ALL.get(i).name(), ItemStack.EMPTY); }
    private static GachaNet.Result item(int rarity, ItemStack st) { return new GachaNet.Result(rarity, -1, 3, st.getCount() + "x " + st.getHoverName().getString(), st); }

    /** Two of every modded prize group and a few named weapons: long, short, a bow, a shield. */
    private static List<GachaNet.Result> prizes() {
        List<GachaNet.Result> l = new ArrayList<>();
        for (String id : new String[]{"anime_multiverse:sorrows_edge", "anime_multiverse:soul_shatter_blade", "anime_multiverse:aegis_of_the_abyss", "anime_multiverse:magebane_longsword"}) { var it = BuiltInRegistries.ITEM.get(ResourceLocation.parse(id)); if (it != net.minecraft.world.item.Items.AIR) l.add(item(4, new ItemStack(it))); }
        for (String g : new String[]{"Hero weapons", "Tensura", "Mod items", "Passive cores"}) { var of = GachaPool.all().stream().filter(e -> e.group().equals(g)).toList(); for (int i = 1; i < 3 && !of.isEmpty(); i++) l.add(item(5, of.get(of.size() * i / 3).stack().copy())); }
        for (String id : new String[]{"shard_of_the_witch_factor", "sukunas_finger", "delvers_lantern", "band_of_the_hawk_banner"}) { var it = BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)); if (it != net.minecraft.world.item.Items.AIR) l.add(item(5, new ItemStack(it))); }
        for (var slot : com.newuniverse.nusmp.relics.RelicSlot.values()) GachaPool.all().stream().filter(e -> e.group().equals("Relics") && e.stack().getItem() instanceof com.newuniverse.nusmp.relics.RelicBearer b && b.relic().slot() == slot).skip(3).findFirst().ifPresent(e -> l.add(item(6, e.stack().copy())));
        return l;
    }

    /** One step; returns the ticks to wait before the next one, 0 when the scene is done. */
    static int next(Minecraft mc, Player p) {
        int s = step++;
        mc.getToasts().clear();      // the skills learned for the test cover the corner of the menu
        GachaMenuScreen m = mc.screen instanceof GachaMenuScreen x ? x : null;
        if (s >= 1 && m == null) ClientShot.say("gacha: the menu is not open at step " + s);
        GachaNet.Reveal ten = new GachaNet.Reveal(6, List.of(card("moonblade", 2), card("aurora_maid", 0), item(3, new ItemStack(net.minecraft.world.item.Items.IRON_BLOCK, 3)), card("void_fletcher", 0), card("dawnbreaker", 1), card("eclipse_queen", 0)));
        switch (s) {
            case -1 -> {
                for (String c : new String[]{"clear @s", "kill @e[type=!minecraft:player]", "time set noon"}) mc.player.connection.sendCommand(c);
                server(mc, p, sp -> {
                    learn(sp, NUSkills.UNLIMITED_GACHA.get().createDefaultInstance()); var st = GachaData.get(sp.getServer()).of(sp.getUUID());
                    for (int i = 0; i < GachaCards.ALL.size(); i++) if (i % 4 != 1) for (int k = 0; k <= i % 3; k++) st.add(GachaCards.ALL.get(i).id(), GachaCards.ALL.get(i).rarity());
                });
                return 40;
            }
            case 0 -> { server(mc, p, sp -> GachaService.press(sp, 2)); return 60; }
            case 1 -> { ClientShot.shot(mc, "gacha_01_gate_unique"); server(mc, p, sp -> { learn(sp, NUSkills.UNLIMITED_GACHA_ULTIMATE.get().createDefaultInstance()); GachaService.press(sp, 2); }); return 60; }
            default -> { }
        }
        if (m == null) return 0;
        switch (s) {
            case 2 -> { ClientShot.shot(mc, "gacha_02_gate_ultimate"); m.page(1, -1); return 60; }
            case 3 -> { ClientShot.shot(mc, "gacha_03_followers"); m.mouseScrolled(0, 0, 0, -9); return 60; }
            case 4 -> { ClientShot.shot(mc, "gacha_04_followers_scrolled"); m.page(1, 3); return 20; }
            case 5 -> { ClientShot.shot(mc, "gacha_05_abilities"); m.page(2, -1); return 20; }
            case 6 -> { ClientShot.shot(mc, "gacha_06_prizes"); m.jump(ten, 0, .75); return 8; }
            case 7 -> { ClientShot.shot(mc, "gacha_07_spin"); m.jump(ten, 1, 2.4); return 8; }
            case 8 -> { ClientShot.shot(mc, "gacha_08_fall"); m.jump(ten, 2, .5); return 8; }
            case 9 -> { ClientShot.shot(mc, "gacha_09_card_back"); m.jump(ten, 5, 2.6); return 8; }
            case 10 -> { ClientShot.shot(mc, "gacha_10_card"); m.jump(ten, 6, 2.6); return 8; }
            case 11 -> { ClientShot.shot(mc, "gacha_11_card_new"); m.jump(ten, 99, 3); return 8; }
            case 12 -> { ClientShot.shot(mc, "gacha_12_all_results"); prizes = prizes(); return 1; }
            default -> { }
        }
        if (shown <= prizes.size()) {      // every prize on its own, then the first ten together
            if (shown > 0) ClientShot.shot(mc, "gacha_2" + String.format("%02d", shown) + "_prize");
            if (shown < prizes.size()) m.jump(new GachaNet.Reveal(6, List.of(prizes.get(shown))), 2, 2.8); else m.jump(new GachaNet.Reveal(6, prizes.subList(0, 10)), 99, 3);
            shown++; return 8;
        }
        switch (shown++ - prizes.size()) {
            case 1 -> { ClientShot.shot(mc, "gacha_30_prizes_together"); m.page(0, -1); server(mc, p, sp -> { GachaService.onReq(sp, GachaNet.ROLL10, 0); }); return 120; }
            case 2 -> { ClientShot.shot(mc, "gacha_31_real_roll"); m.keyPressed(256, 0, 0); return 60; }
            case 3 -> { ClientShot.shot(mc, "gacha_32_real_roll_results"); mc.getWindow().setWindowed(854, 480); m.keyPressed(256, 0, 0); return 40; }
            case 4 -> { ClientShot.shot(mc, "gacha_33_small_window"); mc.getWindow().setWindowed(1280, 900); return 40; }
            case 5 -> { ClientShot.shot(mc, "gacha_34_tall_window"); mc.getWindow().setWindowed(1280, 720); ClientShot.closeScreen(mc); return 10; }
            default -> { return 0; }
        }
    }
}
