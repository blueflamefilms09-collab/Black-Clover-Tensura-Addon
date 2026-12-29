package com.newuniverse.nusmp.client.debug;

import com.newuniverse.nusmp.gacha.GachaCards;
import com.newuniverse.nusmp.gacha.GachaEntities;
import com.newuniverse.nusmp.gacha.GachaFollowerEntity;
import com.newuniverse.nusmp.skill.kit.FollowerFx;
import com.newuniverse.nusmp.skill.kit.KitCatalog;
import com.newuniverse.nusmp.vfx.VfxSpawn;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

/**
 * The scene {@code looks} of the client screenshot run (commit tokens [clientshot] [shot-looks]): every follower with a kit from the front and the back, then every approved move effect at two moments, cast by its own follower at
 * an armour stand. The pictures are in the artifact of the run ({@code look_*}, {@code fx_*}). Only ever started by {@link ClientShot}.
 */
final class LookShot {
    private LookShot() {}

    private static final List<Entity> OUT = new ArrayList<>();      // server thread only
    private static List<String> cards;
    /** The effects that are no move of a kit. */
    private static final java.util.Map<String, String> NO_KIT = new java.util.TreeMap<>(java.util.Map.of("wtree_the_tree_goes_home", "world_tree_guardian"));
    /** The skill icons, the skill window and the ability keys first: seen and approved, so they are left out unless they change (10 minutes). */
    private static final boolean ICONS = false;
    private static final String[] BOWS = {"heavenpiercer", "void_fletcher", "veil_empress", "thornbow", "nightfall_huntress", "mistwalker", "abyss_harpooner", "ravenshot"};
    /** What this run looks at (the newest followers); empty = all of them. All 47 with their 100 moves take most of an hour. */
    private static final java.util.Set<String> ONLY = java.util.Set.of("tempest_archon", "celestial_lancer", "nightfall_huntress", "dragonbane_templar", "stonehide", "moonblade", "gale_lancer", "cinder_sage", "aurora_maid", "void_fletcher", "war_doll", "dawnbreaker", "winterfang", "crimson_sovereign", "veil_empress");
    /** Of the attacks: every one from this number on, and the redrawn ones. */
    private static final int NEW_FROM = 446;
    private static final java.util.Set<String> REDONE = java.util.Set.of("archon_the_lyre_plays_itself", "lancer_first_prize_for_everyone", "huntress_hunters_blind", "templar_every_scale_they_ever_took", "templar_one_barrel_of_dragon_oil");
    private static List<FollowerFx.Move> moves;
    private static int step = -1, part, bow;

    /** One step; returns the ticks to wait before the next, or -1 when the scene is over. */
    static int next(Minecraft mc) {
        if (cards == null) {
            cards = KitCatalog.ALL.stream().map(k -> k.card()).filter(c -> GachaCards.index(c) >= 0).collect(java.util.stream.Collectors.toCollection(ArrayList::new));
            for (var c : GachaCards.ALL) if (!cards.contains(c.id()) && com.newuniverse.nusmp.client.gacha.FollowerLook.has(c.id())) cards.add(c.id());       // looks whose cards are still locked
            if (!ONLY.isEmpty()) cards.retainAll(ONLY);
            moves = FollowerFx.moves().stream().filter(m -> ONLY.isEmpty() || m.index() >= NEW_FROM || REDONE.contains(m.id())).toList();
            if (!ICONS) { icons = 6; menuStep = -1; }
            mc.options.setCameraType(CameraType.FIRST_PERSON);
            mc.options.hideGui = true;
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingHealEvent e) -> told(e.getEntity(), "healed " + e.getAmount()));
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent e) -> told(e.getEntity(), "hurt " + e.getAmount() + " by " + e.getSource()));
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.tick.EntityTickEvent.Post e) -> { if (e.getEntity() instanceof GachaFollowerEntity f) watch(f); });
            server(mc, sp -> {
                var src = sp.createCommandSourceStack().withPermission(2).withSuppressedOutput();
                for (String c : new String[]{"time set 3000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamemode creative @s", "clear @s", "kill @e[type=!player]"}) sp.server.getCommands().performPrefixedCommand(src, c);
                sp.teleportTo(sp.serverLevel(), 0.5, sp.getY(), 0.5, 0f, 6f);
            });
            return 60;
        }
        mc.getToasts().clear();
        if (icons <= 5) return icons(mc);
        if (bow < BOWS.length * 3) return bow(mc);
        int menu = menuStep < 0 ? -1 : menu(mc);
        if (menu >= 0) return menu;
        if (part == 0) {
            if (++step >= cards.size() + moves.size()) return -1;
            if (step < cards.size()) {
                String card = cards.get(step);
                server(mc, sp -> { sp.teleportTo(sp.serverLevel(), 0.5, sp.getY(), 0.5, 0f, 10f); clear(); boolean big = card.equals("fenrir") || card.equals("primordial_dragon"); place(sp, card, big ? 3 : 1.5, big ? 7 : 3.4, 150f); place(sp, card, big ? -3 : -1.5, big ? 7 : 3.4, big ? 60f : -30f); });
                part = 1;
                return 16;
            }
            FollowerFx.Move m = moves.get(step - cards.size());
            server(mc, sp -> {
                clear();
                boolean tree = m.id().startsWith("wtree_the_tree");
                sp.teleportTo(sp.serverLevel(), 0.5, sp.getY(), !tree && m.ticks() >= 50 ? -11.5 : 0.5, 0f, !tree && m.ticks() >= 50 ? -8f : 10f);      // the great moves need room
                GachaFollowerEntity f = place(sp, owner(m), tree ? 0 : 4, tree ? 15 : 8.5, 90f);
                LivingEntity foe = EntityType.ARMOR_STAND.create(sp.serverLevel());
                if (f == null || foe == null) return;
                foe.moveTo(tree ? -6 : -2.5, sp.getY(), tree ? 15 : 9, -90f, 0f);
                sp.serverLevel().addFreshEntity(foe);
                OUT.add(foe);
            });
            part = 2;
            return 14;
        }
        if (part == 1) {
            ClientShot.shot(mc, "look_" + cards.get(step));
            part = 0;
            return 1;
        }
        FollowerFx.Move m = moves.get(step - cards.size());
        if (part == 2) {
            server(mc, sp -> {
                if (OUT.size() < 2 || !(OUT.get(0) instanceof GachaFollowerEntity f) || !(OUT.get(1) instanceof LivingEntity foe)) return;
                if (m.id().equals("wtree_the_tree_still_stands")) com.mojang.logging.LogUtils.getLogger().info("[clientshot] tree grown: {}", com.newuniverse.nusmp.gacha.FollowerTree.grow(sp.serverLevel(), f, 100));
                Vec3 look = foe.position().subtract(f.position()).normalize();
                VfxSpawn.send(sp.serverLevel(), FollowerFx.payload(m, f, look, foe.position(), 7, List.of(foe), m.active() == null ? 4f : (float) Math.max(2, m.active().radius())));
            });
            part = 3;
            return Math.round(m.ticks() * 0.4f);
        }
        ClientShot.shot(mc, "fx_" + m.id() + (part == 3 ? "_1" : "_2"));
        part = part == 3 ? 4 : 0;
        return part == 4 ? Math.round(m.ticks() * 0.3f) : 1;
    }

    /** An archer raises the bow, stands at full draw, and the moment after the arrow has left (entity events 78 and 77 of the follower). */
    private static int bow(Minecraft mc) {
        int at = bow++ % 3;
        String card = BOWS[(bow - 1) / 3];
        if (!ONLY.isEmpty() && !ONLY.contains(card)) return 1;
        if (at == 0) { server(mc, sp -> { sp.teleportTo(sp.serverLevel(), 0.5, sp.getY(), 0.5, 0f, 8f); clear(); place(sp, card, 1.6, 3.6, 90f); place(sp, card, -1.4, 3.6, 150f); }); return 14; }
        if (at == 1) { server(mc, sp -> OUT.forEach(e -> sp.serverLevel().broadcastEntityEvent(e, (byte) 78))); return 19; }
        ClientShot.shot(mc, "bow_" + card);
        return 2;
    }

    private static int icons;
    /** Every follower skill icon, drawn by its path like the skill lists do: two moments of the new ones, then the old ones behind the setting. */
    private static int icons(Minecraft mc) {
        var setting = com.newuniverse.nusmp.client.skillicons.SkillIconOptions.NEW_FOLLOWER_ICONS;
        switch (icons++) {
            case 0 -> { mc.setScreen(new IconSheet()); return 40; }
            case 1 -> { ClientShot.shot(mc, "icons_new_1"); return 20; }
            case 2 -> { ClientShot.shot(mc, "icons_new_2"); setting.set(false); return 40; }
            case 3 -> { ClientShot.shot(mc, "icons_old"); setting.set(true); return 40; }
            case 4 -> { ClientShot.shot(mc, "icons_new_again"); return 1; }
            default -> { ClientShot.closeScreen(mc); return 10; }
        }
    }

    /** The screens of this scene; the run closes every other one. */
    static boolean keeps(net.minecraft.client.gui.screens.Screen s) {
        return s instanceof IconSheet || s instanceof io.github.manasmods.tensura.client.screen.AbilitySelectionScreen;
    }

    private static List<io.github.manasmods.tensura.ability.skill.Skill> held;
    private static int menuStep;
    private static boolean shown;

    /** The follower skills where a player meets their icons: selected in Tensura's skill window one by one, then three at a time on the ability keys of the HUD. -1 = over. */
    private static int menu(Minecraft mc) {
        List<String> ids = new ArrayList<>(List.of("wave_lash", "pearl_ward", "tidecallers_dominion"));
        for (var r : KitCatalog.rows()) ids.add(r.id());
        if (menuStep == 0) {
            menuStep = 1;
            server(mc, sp -> { for (String id : ids) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "skilltest grant @s " + id); });
            return 60;
        }
        if (held == null) {
            held = new ArrayList<>();
            var mine = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(mc.player);
            for (String id : ids) mine.getSkill(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", id)).ifPresentOrElse(
                    i -> { if (i.getSkill() instanceof io.github.manasmods.tensura.ability.skill.Skill s) held.add(s); }, () -> ClientShot.say("menu: the player does not hold " + id));
            ClientShot.say("menu: " + held.size() + " of " + ids.size() + " skills held");
        }
        int at = menuStep - 1, keys = (held.size() + 2) / 3;
        if (at < held.size()) {
            var skill = held.get(at);
            if (!shown) {
                var screen = new io.github.manasmods.tensura.client.screen.AbilitySelectionScreen(io.github.manasmods.tensura.client.screen.AbilityCategoriesScreen.AbilityType.SKILL, skill.getType(), null);
                mc.setScreen(screen);
                screen.selectedAbility = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(mc.player).getSkill(skill.getRegistryName()).orElse(null);
                shown = true;
                return 3;
            }
            ClientShot.shot(mc, String.format("menu_%02d_%s", at, skill.getRegistryName().getPath()));
        } else if (at - held.size() < keys) {
            int k = at - held.size();
            if (!shown) {
                ClientShot.closeScreen(mc);
                mc.options.hideGui = false;
                mc.gui.getChat().clearMessages(false);
                server(mc, sp -> {
                    var ability = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(sp);
                    for (int i = 0; i < 3 && k * 3 + i < held.size(); i++) ability.setAbilitySlot(i, held.get(k * 3 + i), 0);
                    ability.markDirty();
                });
                shown = true;
                return 12;
            }
            ClientShot.shot(mc, String.format("keys_%02d", k));
        } else if (at - held.size() - keys < 28) {                                        // the chosen attack on the key: Dawnbreaker, the Archmage of Embers and Winterfang, mode by mode
            int mode = (at - held.size() - keys) / 4;
            var next = (Object) io.github.manasmods.tensura.client.TensuraKeybinds.NEXT_ABILITY_MODE;
            if (next instanceof net.minecraft.client.KeyMapping key) key.setDown(!shown);       // while it is held the HUD writes the attack's name
            if (!shown) {
                server(mc, sp -> {
                    var ability = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(sp);
                    int i = 0;
                    for (var s : held) if (Set.of("dawn_oath_of_first_light", "ember_phoenix_covenant", "winter_pack_alpha").contains(s.getRegistryName().getPath())) ability.setAbilitySlot(i++, s, mode);
                    ability.markDirty();
                });
                shown = true;
                return 12;
            }
            ClientShot.shot(mc, "attack_" + mode + "_" + (at - held.size() - keys) % 4);           // four moments of each, so the movement shows
        } else {
            mc.options.hideGui = true;
            return -1;
        }
        shown = false;
        menuStep++;
        return 1;
    }

    static final class IconSheet extends net.minecraft.client.gui.screens.Screen {
        private final List<net.minecraft.resources.ResourceLocation> at = new ArrayList<>();
        IconSheet() {
            super(net.minecraft.network.chat.Component.empty());
            for (String n : new String[]{"wave_lash", "pearl_ward", "tidecallers_dominion"}) add(n);
            for (var k : KitCatalog.ALL) for (var r : k.rows()) { add(r.id()); for (var a : r.actives()) add(a.id()); }
        }
        private void add(String id) {
            var p = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/skill/" + id + ".png");
            if (!at.contains(p) && Minecraft.getInstance().getResourceManager().getResource(p).isPresent()) at.add(p);
        }
        @Override public boolean isPauseScreen() { return false; }
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float pt) {
            g.fill(0, 0, width, height, 0xFF14161E);
            int s = 32;
            while (s > 8 && (width / (s + 2)) * (height / (s + 2)) < at.size()) s--;
            int cols = Math.max(1, width / (s + 2));
            for (int i = 0; i < at.size(); i++) g.blit(at.get(i), 1 + i % cols * (s + 2), 1 + i / cols * (s + 2), s, s, 0f, 0f, 32, 32, 32, 32);
        }
    }

    private static String owner(FollowerFx.Move m) {
        if (m.active() != null) for (var k : KitCatalog.ALL) for (var r : k.rows()) if (r.actives().contains(m.active())) return k.card();
        return NO_KIT.getOrDefault(m.id(), cards.get(0));
    }

    private static int seen;
    private static int soulOf = -1;                                  // server thread only
    private static double soul;
    /** Tensura's spiritual damage and healing fire no damage or heal event: log the red flash on the client and every change of the spiritual health on the server. */
    private static void watch(GachaFollowerEntity f) {
        String what = null;
        if (f.level().isClientSide) {
            if (f.hurtTime == 9 || f.deathTime == 1) what = "turns red, hurtTime " + f.hurtTime + " deathTime " + f.deathTime;
        } else if (!OUT.isEmpty() && OUT.get(0) == f) {
            var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(f);
            if (ex == null) return;
            double now = ex.getSpiritualHealth();
            if (soulOf == f.getId() && now != soul) what = "spiritual health " + soul + " -> " + now + ", last damage " + f.getLastDamageSource() + ", effects " + f.getActiveEffects();
            soulOf = f.getId();
            soul = now;
        }
        if (what != null && ++seen <= 400) com.mojang.logging.LogUtils.getLogger().info("[clientshot] watch {} tick {} {}", f.cardInfo().id(), f.tickCount, "max health " + f.getMaxHealth() + ", " + what);
    }

    private static int told;
    /** Who heals or hurts a follower that only stands there: the first cases with the code that did it. */
    private static void told(LivingEntity who, String what) {
        if (!(who instanceof GachaFollowerEntity f) || f.level().isClientSide) return;
        StackTraceElement[] st = new Throwable().getStackTrace();
        for (StackTraceElement x : st) if (x.getMethodName().equals("syncEnergy")) return;            // Tensura raises the health with the EP right after the call: known
        if (++told > 60) return;
        StringBuilder sb = new StringBuilder(f.cardInfo().id()).append(" tick ").append(f.tickCount).append(" health ").append(f.getHealth()).append('/').append(f.getMaxHealth()).append(' ').append(what);
        for (int i = 2, n = 0; i < st.length && n < 9; i++) if (!st[i].getClassName().contains("neoforged")) { sb.append(" < ").append(st[i].getClassName().replaceAll(".*\\.", "")).append('.').append(st[i].getMethodName()); n++; }
        com.mojang.logging.LogUtils.getLogger().info("[clientshot] {}", sb);
    }

    private static void clear() {
        OUT.forEach(Entity::discard);
        OUT.clear();
    }

    private static GachaFollowerEntity place(ServerPlayer sp, String card, double x, double z, float yaw) {
        ServerLevel level = sp.serverLevel();
        GachaFollowerEntity f = GachaEntities.FOLLOWER.get().create(level);
        if (f == null) return null;
        f.setup(sp.getUUID(), GachaCards.index(card), 0, 100000);
        f.setNoAi(true);
        f.moveTo(x, sp.getY(), z, yaw, 0f);
        f.setYBodyRot(yaw);
        f.setYHeadRot(yaw);
        f.setCustomName(null);
        level.addFreshEntity(f);
        OUT.add(f);
        return f;
    }

    private static void server(Minecraft mc, Consumer<ServerPlayer> run) {
        var server = mc.getSingleplayerServer();
        if (server == null || mc.player == null) return;
        var id = mc.player.getUUID();
        server.execute(() -> {
            ServerPlayer sp = server.getPlayerList().getPlayer(id);
            try {
                if (sp != null) run.accept(sp);
            } catch (RuntimeException | LinkageError ex) {
                com.mojang.logging.LogUtils.getLogger().error("[clientshot] the look scene threw", ex);
            }
        });
    }
}
