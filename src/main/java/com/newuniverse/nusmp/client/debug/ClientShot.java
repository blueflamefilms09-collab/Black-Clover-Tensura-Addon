package com.newuniverse.nusmp.client.debug;

import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.client.relics.worn.WornDebugClient;
import com.newuniverse.nusmp.corpse.NamedCorpseDebug;
import com.newuniverse.nusmp.corpse.NamedCorpseEntity;
import com.newuniverse.nusmp.client.relics.worn.WornTrace;
import com.newuniverse.nusmp.client.relics.worn.lib.ArmorSlotClient;
import com.newuniverse.nusmp.client.relics.worn.lib.WornLibrary;
import com.newuniverse.nusmp.relics.RelicDef;
import com.newuniverse.nusmp.relics.Relics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import org.slf4j.Logger;

import java.io.File;
import java.util.List;

/**
 * CI only (3.9.2). Started with {@code -Danime_multiverse.clientshot=1} (gradle {@code -Pclientshot}, see .github/workflows/clientshot.yml): in a real dev client under a software GL driver it makes a flat
 * world, puts the Mask of Mind Melting and the Ruby Boots of Planestriding on the player, takes screenshots of the body (third person front and back, the inventory paper doll),
 * logs what the worn layer found and decided, and quits. It exists so the worn armour relics can be SEEN by the build, not only reasoned about. Without the property nothing is registered.
 * Client only; never touches a server.
 */
public final class ClientShot {
    private ClientShot() {}

    private static final Logger LOG = LogUtils.getLogger();
    private static final boolean ON = System.getProperty("anime_multiverse.clientshot") != null;
    private static final long LIMIT_NANOS = 40L * 60L * 1_000_000_000L;
    private static final String[] ARMOUR = {"armor.head mask_of_mind_melting", "armor.feet ruby_boots_of_planestriding"};
    /** 3.83.1: the 21 hero weapons, held one after the other and photographed in third and first person (the Blender-made models had only been seen in the software preview). */
    private static final String[] HERO = {"legendary_sword", "legendary_shield", "legendary_spear", "legendary_bow", "vassal_hammer", "vassal_claw", "vassal_axe", "vassal_whip", "vassal_staff",
            "vassal_gauntlet", "vassal_projectile", "vassal_katana", "vassal_scythe", "vassal_fan", "vassal_harpoon", "vassal_chain", "vassal_carriage", "vassal_book", "vassal_mirror",
            "vassal_instrument", "vassal_sewing_set"};
    private static int heroI;
    private static boolean heroReady;

    private static long started;
    private static int ticks, stage, wait, joinedTicks;
    private static boolean created;
    private static int undeadI, fxI;
    private static int holdI;
    private static final com.newuniverse.nusmp.shishou.ShishouForms[] HOLD = {com.newuniverse.nusmp.shishou.ShishouForms.LONGSWORD, com.newuniverse.nusmp.shishou.ShishouForms.KATANA, com.newuniverse.nusmp.shishou.ShishouForms.SPEAR,
            com.newuniverse.nusmp.shishou.ShishouForms.DAGGERS, com.newuniverse.nusmp.shishou.ShishouForms.GREATSWORD, com.newuniverse.nusmp.shishou.ShishouForms.SHIELD};

    private static void holdForm(Minecraft mc) {
        boolean shield = HOLD[holdI] == com.newuniverse.nusmp.shishou.ShishouForms.SHIELD;
        if (shield) mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
        net.minecraft.world.InteractionHand hand = shield ? net.minecraft.world.InteractionHand.OFF_HAND : net.minecraft.world.InteractionHand.MAIN_HAND;
        mc.player.setItemInHand(hand, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.itemFor(HOLD[holdI])));
        mc.options.keyUse.setDown(shield);                                                                   // the client drops a block the moment the use key is up
        if (shield) mc.player.startUsingItem(hand);
    }

    private static final String[] SHINSO_FX = {"inferno_burst", "convergence", "quick_zone", "heavenly_eye", "slow_shield", "finishing_flash", "dimension_sword", "skill_taker", "parallel_thought", "high_speed_thought"};
    private static volatile String summonResult = "";

    public static void init() {
        if (!ON) return;
        started = System.nanoTime();
        NeoForge.EVENT_BUS.addListener(ClientShot::tick);
        NeoForge.EVENT_BUS.addListener(ClientShot::equipmentChanged);
        LOG.info("[clientshot] driver on");
    }

    /** Every change of a player's head or feet piece, on the integrated server and the client: when a slot is emptied, the stack of the code that did it is written to the log. */
    private static void equipmentChanged(LivingEquipmentChangeEvent e) {
        EquipmentSlot slot = e.getSlot();
        if (!(e.getEntity() instanceof Player) || (slot != EquipmentSlot.HEAD && slot != EquipmentSlot.FEET)) return;
        String side = e.getEntity().level().isClientSide ? "client" : "server";
        say(side + " " + slot + ": " + e.getFrom().getItem() + " -> " + e.getTo().getItem());
        if (e.getTo().isEmpty() && !e.getFrom().isEmpty()) {
            StringBuilder sb = new StringBuilder("   emptied by:");
            StackTraceElement[] st = new Throwable().getStackTrace();
            for (int i = 0; i < Math.min(st.length, 30); i++) sb.append("\n      ").append(st[i]);
            say(sb.toString());
        }
    }

    private static void say(String s) { LOG.info("[clientshot] {}", s); }

    private static void tick(ClientTickEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        ticks++;
        if (System.nanoTime() - started > LIMIT_NANOS) {
            say("TIMEOUT at stage " + stage);
            System.exit(3);
        }
        if (mc.level == null || mc.player == null) {
            if (!created && mc.screen instanceof TitleScreen && ticks > 60) {
                created = true;
                say("creating the world");
                try {
                    mc.createWorldOpenFlows().createFreshLevel("clientshot",
                            new LevelSettings("clientshot", GameType.SURVIVAL, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT),
                            new WorldOptions(20261025L, false, false),
                            reg -> reg.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions(),
                            mc.screen);
                } catch (RuntimeException | LinkageError ex) {
                    LOG.error("[clientshot] the world could not be created", ex);
                    System.exit(4);
                }
            } else if (ticks % 400 == 0) {
                say("waiting: screen " + (mc.screen == null ? "none" : mc.screen.getClass().getName()) + ", level " + (mc.level != null));
            }
            return;
        }
        joinedTicks++;
        Player p = mc.player;
        if (wait > 0) {
            wait--;
            keepClear(mc);
            return;
        }
        switch (stage) {
            case 0 -> {                                                                      // let the world settle
                keepClear(mc);
                if (joinedTicks > 240) stage = 1;
            }
            case 1 -> {                                                                      // dress the player, as the owner's screenshots show
                serverResync(mc, p);
                for (String a : ARMOUR) {
                    String[] x = a.split(" ");
                    mc.player.connection.sendCommand("item replace entity @s " + x[0] + " with anime_multiverse:" + x[1]);
                }
                mc.player.connection.sendCommand("time set day");
                say("equipment commands sent");
                stage = 2;
                wait = 80;
            }
            case 2 -> {
                for (EquipmentSlot s : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.FEET}) report(p, s);
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.setScreen(null);
                stage = 3;
                wait = 60;
            }
            case 3 -> {
                shot(mc, "third_front");
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                stage = 4;
                wait = 40;
            }
            case 4 -> {
                shot(mc, "third_back");
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.setScreen(new InventoryScreen(p));
                stage = 5;
                wait = 50;
            }
            case 5 -> {
                shot(mc, "inventory");
                mc.setScreen(null);
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                stage = 6;
                wait = 20;
            }
            case 6 -> {
                try {
                    WornDebugClient.report(p.getUUID(), List.of());
                } catch (RuntimeException ex) {
                    LOG.error("[clientshot] the debug report threw", ex);
                }
                WornTrace.Seen seen = WornTrace.of(p.getUUID());
                say("trace: " + (seen == null ? "LAYER NEVER REACHED" : "frames " + seen.frames + ", found " + seen.found + ", planned " + seen.planned + ", drawn " + seen.drawn + ", ensembles " + seen.ensembles));
                stage = "followers".equals(System.getenv("CLIENTSHOT_SCENE")) ? 12 : "pact".equals(System.getenv("CLIENTSHOT_SCENE")) ? 60 : "newui".equals(System.getenv("CLIENTSHOT_SCENE")) ? 200 : "avatars".equals(System.getenv("CLIENTSHOT_SCENE")) ? 100 : "neworder".equals(System.getenv("CLIENTSHOT_SCENE")) ? 300 : "relics".equals(System.getenv("CLIENTSHOT_SCENE")) || XBOWS ? 400 : "stands".equals(System.getenv("CLIENTSHOT_SCENE")) ? 420 : 7;          // the follower scene alone: commit message token [shot-followers]
                wait = 20;
            }
            case 7 -> {                                                                      // the numbered undead: cast on the integrated server, asked about on the real client
                String[] ids = NamedCorpseDebug.ids();
                if (undeadI >= ids.length) {
                    stage = 20;                                                              // 7.x: the Shinso System screen first, then the hero weapons (stage 9)
                    break;
                }
                var server = mc.getSingleplayerServer();
                if (server == null) {
                    say("undead: no integrated server");
                    stage = 20;                                                              // 7.x: the Shinso System screen first, then the hero weapons (stage 9)
                    break;
                }
                String id = ids[undeadI];
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                summonResult = "(pending)";
                server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(p.getUUID());
                    summonResult = sp == null ? "no server player" : NamedCorpseDebug.summon(sp, id);
                });
                stage = 8;
                wait = 60;
            }
            case 8 -> {
                String id = NamedCorpseDebug.ids()[undeadI];
                int seen = 0;
                for (Entity en : mc.level.entitiesForRendering()) {
                    if (!(en instanceof NamedCorpseEntity n) || !n.kind().id.equals(id)) continue;
                    seen++;
                    String r = mc.getEntityRenderDispatcher().getRenderer(en).getClass().getName();
                    say("undead " + id + ": server says " + summonResult + "; client sees entity " + en.getId() + " alive " + en.isAlive() + " invisible " + en.isInvisible() + " dist "
                            + Math.round(en.distanceTo(p) * 10) / 10.0 + " renderer " + r + " onFire " + en.isOnFire());
                }
                if (seen == 0) say("undead " + id + ": server says " + summonResult + "; the CLIENT SEES NOTHING");
                shot(mc, "undead_" + id);
                undeadI++;
                stage = 7;
                wait = 10;
            }
            case 9 -> {                                                                      // 3.83.1: the hero weapons in the main hand
                if (!heroReady) {                                                            // 3.83.3: survival (the bond needs it), and nothing standing before the camera
                    heroReady = true;
                    serverResync(mc, p);
                    mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);      // 3.83.7: the command replies covered the player in the third-person pictures
                    mc.player.connection.sendCommand("gamemode survival");
                    mc.player.connection.sendCommand("kill @e[type=!minecraft:player]");
                    mc.player.connection.sendCommand("time set noon");
                    // 3.83.4: an armour stand and an item display beside the view hold the same weapon: the hero rules only act on players, so the model is seen in a hand whatever the bond does
                    mc.player.connection.sendCommand("tp @s ~ ~ ~ 0 0");
                    mc.player.connection.sendCommand("summon minecraft:armor_stand ~-1.7 ~ ~3 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[180f,0f],Tags:[\"shot\"]}");
                    mc.player.connection.sendCommand("summon minecraft:item_display ~1.6 ~1.5 ~3.6 {Tags:[\"shot\"],item_display:\"thirdperson_righthand\",Rotation:[180f,0f],transformation:{left_rotation:[0f,0f,0f,1f],right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[2f,2f,2f]},item:{id:\"minecraft:stick\",count:1}}");
                    wait = 60;
                    break;
                }
                mc.gui.getChat().clearMessages(false);
                if (heroI >= HERO.length) {
                    mc.player.connection.sendCommand("multiverse hero release @s");
                    stage = 12;
                    break;
                }
                // 3.83.3: a hero weapon given as a plain item is wiped from an unbound player (HeroLoan), so the run bonds the player to each weapon in turn and summons it
                mc.player.connection.sendCommand("multiverse hero release @s");
                mc.player.connection.sendCommand("multiverse hero bind @s " + HERO[heroI]);
                mc.player.connection.sendCommand("multiverse hero summon");
                mc.player.connection.sendCommand("item replace entity @e[type=minecraft:armor_stand,tag=shot,limit=1] weapon.mainhand with anime_multiverse:" + HERO[heroI]);
                mc.player.connection.sendCommand("data merge entity @e[type=minecraft:item_display,tag=shot,limit=1] {item:{id:\"anime_multiverse:" + HERO[heroI] + "\",count:1}}");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.setScreen(null);
                stage = 10;
                wait = 40;
            }
            case 10 -> {
                say("hero " + HERO[heroI] + ": main hand holds " + p.getMainHandItem().getItem());
                StringBuilder own = new StringBuilder();                                   // 3.83.5: the CLIENT's copy of the inventory, to compare with the server's
                var cinv = p.getInventory();
                for (int i = 0; i < cinv.getContainerSize(); i++) {
                    var st = cinv.getItem(i);
                    if (!st.isEmpty()) own.append(i).append('=').append(st.getItem()).append(' ');
                }
                say("hero " + HERO[heroI] + " client: selected " + cinv.selected + ", menu " + p.containerMenu.getClass().getSimpleName() + ", stacks [" + own.toString().trim() + "]");
                heroServerState(mc, p, HERO[heroI]);
                shot(mc, "hero3_" + HERO[heroI]);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                stage = 11;
                wait = 20;
            }
            case 11 -> {
                shot(mc, "hero1_" + HERO[heroI]);
                heroI++;
                stage = 9;
                wait = 4;
            }
            case 12 -> {                                                                     // lane KIT-A: the followers, their kits and a cast (docs/gacha/follower_kits.md)
                serverResync(mc, p);
                mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN);
                mc.player.connection.sendCommand("time set noon");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                mc.setScreen(null);
                followersSetup(mc, p);
                stage = 13;
                wait = 120;
            }
            case 13 -> {
                mc.gui.getChat().clearMessages(false);
                shot(mc, "followers_line");
                followersCast(mc, p);
                stage = 14;
                wait = 8;
            }
            case 14 -> {
                shot(mc, "followers_cast1");
                stage = 15;
                wait = 12;
            }
            case 15 -> {
                shot(mc, "followers_cast2");
                stage = 16;
                wait = 4;
            }
            case 60 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.setScreen(pactScreen(0, false)); stage = 61; wait = 40; }      // Silver Tongue scroll: every page once (commit token [shot-pact])
            case 61 -> { shot(mc, "pact_0_home"); mc.setScreen(pactScreen(1, false)); stage = 62; wait = 40; }
            case 62 -> { shot(mc, "pact_1_desk"); mc.setScreen(pactScreen(2, false)); stage = 63; wait = 40; }
            case 63 -> { shot(mc, "pact_2_list"); mc.setScreen(pactScreen(3, false)); stage = 64; wait = 40; }
            case 64 -> { shot(mc, "pact_3_voice"); mc.setScreen(pactScreen(0, true)); stage = 65; wait = 40; }
            case 65 -> { shot(mc, "pact_4_home_mephisto"); mc.setScreen(pactScreen(1, true)); stage = 66; wait = 40; }
            case 66 -> { shot(mc, "pact_5_desk_mephisto"); mc.setScreen(null); stage = 99; wait = 10; }
            // ---- the big relic redesign (commit token [shot-relics]): every remade item before a dark wall, 28 a page, then a picked few in the hands of armour stands and of the player, bows and crossbows drawn
            case 400 -> {
                keepClear(mc);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                relicIds = XBOWS ? List.of() : remadeItems(mc);
                for (var it : net.minecraft.core.registries.BuiltInRegistries.ITEM) {                 // an item with a builtin/entity model and nobody to draw it is invisible in the hand
                    var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it);
                    if (id.getNamespace().equals("anime_multiverse") && mc.getItemRenderer().getItemModelShaper().getItemModel(it).isCustomRenderer()
                            && net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(it).getCustomRenderer().getClass() == net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer.class) say("relics: INVISIBLE " + id.getPath());
                }
                mc.options.fov().set(60);
                relicY = p.getBlockY() + 40;
                relicRun(mc, p, "time set noon", "gamerule doDaylightCycle false", "gamemode spectator @s", "tp @s 0.5 " + relicY + " 0.5 0 0", "fill -16 " + (relicY - 9) + " 12 17 " + (relicY + 12) + " 12 minecraft:gray_concrete");
                stage = 401;
                wait = 80;
            }
            case 401 -> {
                if (relicPage * 28 >= relicIds.size()) {
                    relicRun(mc, p, "kill @e[tag=relicshot]", "fill -8 " + (relicY - 1) + " -4 8 " + (relicY - 1) + " 8 minecraft:gray_concrete", "tp @s 0.5 " + relicY + " 0.5 0 0", "gamemode creative @s");
                    mc.options.fov().set(50);
                    relicPage = 0;
                    stage = 403;
                    wait = 40;
                    break;
                }
                java.util.List<String> run = new java.util.ArrayList<>(List.of("kill @e[tag=relicshot]"));
                for (int k = 0; k < 28 && relicPage * 28 + k < relicIds.size(); k++)
                    run.add(String.format(java.util.Locale.ROOT, "summon minecraft:item_display %.2f %.2f 8.5 {Tags:[\"relicshot\"],brightness:{sky:15,block:15},item_display:\"none\",Rotation:[180f,0f],transformation:{left_rotation:[0f,0f,0f,1f],"
                            + "right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[.8f,.8f,.8f]},item:{id:\"anime_multiverse:%s\",count:1}}", 0.5 + 2.6 * (3 - k % 7), relicY + 1.62 + 2.7 * (1.5 - k / 7), relicIds.get(relicPage * 28 + k)));
                relicRun(mc, p, run.toArray(new String[0]));
                say("relics page " + (relicPage + 1) + ": " + String.join(" ", relicIds.subList(relicPage * 28, Math.min(relicIds.size(), relicPage * 28 + 28))));
                stage = 402;
                wait = 40;
            }
            case 402 -> { shot(mc, String.format(java.util.Locale.ROOT, "relics_page%02d", ++relicPage)); stage = 401; wait = 2; }
            case 403 -> {
                if (relicPage * 5 >= RELIC_HELD.length) { relicRun(mc, p, "kill @e[tag=relicshot]", "clear @s", "gamerule nusmpGodOfOrder false", "item replace entity @s inventory.0 with minecraft:arrow 64"); relicPage = 0; stage = 405; wait = 20; break; }
                java.util.List<String> run = new java.util.ArrayList<>(List.of("kill @e[tag=relicshot]"));
                for (int k = 0; k < 5 && relicPage * 5 + k < RELIC_HELD.length; k++)
                    run.add(String.format(java.util.Locale.ROOT, "summon minecraft:armor_stand %.2f %d 5.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[250f,0f],Tags:[\"relicshot\"],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:%s\",count:1},{}]}",
                            0.5 + 2.1 * (2 - k), relicY, RELIC_HELD[relicPage * 5 + k]));
                relicRun(mc, p, run.toArray(new String[0]));
                stage = 404;
                wait = 40;
            }
            case 404 -> { shot(mc, String.format(java.util.Locale.ROOT, XBOWS ? "relics_xbow_held%02d" : "relics_held%02d", ++relicPage)); stage = 403; wait = 2; }
            case 405 -> {
                if (relicPage >= RELIC_USED.length) { mc.options.hideGui = false; stage = 6; wait = 10; System.exit(0); }
                mc.options.keyUse.setDown(false);
                p.stopUsingItem();
                relicRun(mc, p, "item replace entity @s weapon.mainhand with anime_multiverse:" + RELIC_USED[relicPage]);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.options.hideGui = false;                                                      // the hand is not drawn with the screen hidden
                mc.gui.getChat().clearMessages(false);
                mc.options.fov().set(70);
                stage = 406;
                wait = 30;
            }
            case 406 -> {
                boolean sand = !XBOWS && RELIC_USED[relicPage].equals("zogratis_hourglass");
                long at = mc.level.getGameTime() % 264;                                         // its first picture is taken while the glass turns over (240 ticks of sand, 24 to turn)
                if (sand && (at < 249 || at > 253)) { wait = 1; break; }
                shot(mc, usedName() + "_1"); boolean use = !sand && (!XBOWS || !RELIC_USED[relicPage].endsWith(LOADED)); mc.options.keyUse.setDown(use); if (use && mc.gameMode != null) mc.gameMode.useItem(p, net.minecraft.world.InteractionHand.MAIN_HAND); stage = 407; wait = XBOWS ? 6 : 30; }      // the swift engraving loads three of the crossbows fast
            case 407 -> { shot(mc, usedName() + "_2"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); mc.options.fov().set(35); stage = 408; wait = 6; }
            case 408 -> {
                shot(mc, usedName() + "_3");
                if (XBOWS && !RELIC_USED[relicPage].endsWith(LOADED)) { stage = 409; wait = 24; break; }              // hold on until it is loaded
                mc.options.keyUse.setDown(false); relicPage++; stage = 405; wait = 10;
            }
            case 409 -> { mc.options.keyUse.setDown(false); stage = 410; wait = 10; }
            case 410 -> { say("relics: " + RELIC_USED[relicPage] + " loaded after holding the button: " + net.minecraft.world.item.CrossbowItem.isCharged(p.getMainHandItem())); relicPage++; stage = 405; wait = 2; }
            // ---- every remade weapon in the hands of four armour stands: left side, front, back, right side (commit token [shot-stands]); the pictures stay in the run's client-shots artifact
            case 420 -> {
                keepClear(mc);
                mc.getWindow().setWindowed(1920, 1080);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                relicIds = remadeItems(mc);
                relicIds.addAll(REMADE_EARLIER);
                relicY = p.getBlockY() + 40;
                relicRun(mc, p, "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule nusmpGodOfOrder false", "difficulty peaceful", "gamemode spectator @s", "tp @s 3000.5 " + relicY + " 0.5 0 0");                                      // four of one relic would call the God of Order
                relicPage = 0;
                stage = 423;
                wait = 200;
            }
            case 423 -> {
                relicRun(mc, p, "fill 2984 " + (relicY - 9) + " 12 3017 " + (relicY + 12) + " 12 minecraft:white_concrete", "fill 2984 " + (relicY - 1) + " 2 3017 " + (relicY - 1) + " 12 minecraft:light_gray_concrete");
                stage = 421;
                wait = 60;
            }
            case 421 -> {
                if (relicPage >= relicIds.size()) System.exit(0);
                String id = relicIds.get(relicPage);
                boolean small = SMALL_CLASSES.contains(weaponClass(mc, id));                            // a dagger is looked at from closer than a greatsword
                mc.options.fov().set(small ? 32 : 46);
                java.util.List<String> run = new java.util.ArrayList<>(List.of("kill @e[type=!minecraft:player]"));                // bosses walk in and shoot
                for (int k = 0; k < 4; k++)
                    run.add(String.format(java.util.Locale.ROOT, "summon minecraft:armor_stand %.2f %d 7.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Invulnerable:1b,Rotation:[%df,0f],Tags:[\"relicshot\"],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:%s\",count:1},{}]}",
                            3000.5 + (small ? new double[]{2.2, .75, -.75, -2.2} : new double[]{3.3, 1.0, -1.0, -3.3})[k], relicY, new int[]{270, 210, 30, 90}[k], id));
                run.add(String.format(java.util.Locale.ROOT, "summon minecraft:item_display 3000.5 %.2f 7.5 {Tags:[\"relicshot\"],brightness:{sky:15,block:15},item_display:\"none\",Rotation:[180f,0f],transformation:{left_rotation:[0f,0f,%s],"
                        + "right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[%.1ff,%.1ff,%.1ff]},item:{id:\"anime_multiverse:%s\",count:1}}", relicY + (small ? 2.75 : 3.1),
                        small && !"dagger".equals(weaponClass(mc, id)) && !"crossbow".equals(weaponClass(mc, id)) ? "0f,1f" : small || "bow".equals(weaponClass(mc, id)) ? "-0.3827f,0.9239f" : "-0.9239f,0.3827f", small ? 1.1 : 1.8, small ? 1.1 : 1.8, small ? 1.1 : 1.8, id));      // the weapon itself, large; long ones lie level so they fit
                relicRun(mc, p, run.toArray(new String[0]));
                standTries = 0;
                stage = 422;
                wait = 8;
            }
            case 422 -> {
                int ready = 0;
                for (var en : mc.level.entitiesForRendering())
                    if (en instanceof net.minecraft.world.entity.decoration.ArmorStand s && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getMainHandItem().getItem()).getPath().equals(relicIds.get(relicPage))) ready++;
                if (ready != 4 && ++standTries < 20) { wait = 3; break; }
                if (ready != 4) say("stands: " + relicIds.get(relicPage) + " held by " + ready + " of 4");
                shot(mc, "stand_" + relicIds.get(relicPage));
                relicPage++;
                stage = 421;
                wait = 1;
            }
            case 300 -> {                                                                    // New Order: menus, the game rules page and the orders in the world (commit token [shot-neworder])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "attribute @s tensura:max_magicule base set 100000000", "skilltest grant @s new_order"}) sp.server.getCommands().performPrefixedCommand(cmd, c);
                    var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(sp);
                    if (ex != null) { ex.setMagicule(1.0e8); ex.markDirty(); }
                    for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getLearnedSkills())
                        if (i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill) { i.setMastery(i.getMaxMastery()); i.markDirty(); }
                });
                stage = 301; wait = 60;
            }
            case 301 -> { mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(false); stage = 302; wait = 25; }
            case 302 -> { shot(mc, "neworder_1_wheel"); com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(true); stage = 303; wait = 25; }
            case 303 -> { shot(mc, "neworder_2_orders"); mc.setScreen(new net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen(new net.minecraft.world.level.GameRules(), r -> mc.setScreen(null))); stage = 304; wait = 25; }
            case 304 -> { shot(mc, "neworder_3_gamerules"); mc.setScreen(null); mc.gui.clear(); mc.gui.getChat().clearMessages(false); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(10); speak(mc, p, "WEAPON"); stage = 305; wait = 60; }
            case 305 -> { shot(mc, "neworder_4_swords"); speak(mc, p, "BODY"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 306; wait = 80; }
            case 306 -> { shot(mc, "neworder_5_body_first_person"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 307; wait = 20; }
            case 307 -> {
                shot(mc, "neworder_6_body_third_person");
                for (String drop : new String[]{"BODY", "WEAPON"}) net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.newuniverse.nusmp.skill.neworder.OrderNet.Pick(com.newuniverse.nusmp.skill.neworder.OrderRules.Rule.valueOf(drop).ordinal(), true));
                stage = 308; wait = 160;                                                  // a dropped seal rests before it can be spoken again
            }
            case 308 -> { speak(mc, p, "GIANT"); stage = 309; wait = 50; }
            case 309 -> { shot(mc, "neworder_7_giant"); stage = 99; wait = 10; }
            case 200 -> {                                                                    // the new F7 menu (commit token [shot-newui]): give a few skills, so the Skills page has groups
                var srv = mc.getSingleplayerServer();
                if (srv != null) srv.execute(() -> {                                              // learning costs magicule: fill up first
                    var sp = srv.getPlayerList().getPlayer(p.getUUID());
                    var ex = sp == null ? null : io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(sp);
                    if (ex == null) return;
                    ex.setMagicule(1.0e9);
                    ex.markDirty();
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    sp.server.getCommands().performPrefixedCommand(cmd, "gamemode creative @s");
                    sp.server.getCommands().performPrefixedCommand(cmd, "attribute @s tensura:max_magicule base set 100000000");
                    ex.setMagicule(1.0e8);
                    ex.markDirty();
                    for (String s : new String[]{"firebolt", "ki", "summoner", "book_time"}) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "skilltest grant @s " + s);
                });
                stage = 201;
                wait = 60;
            }
            case 201 -> { mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.setScreen(new com.newuniverse.nusmp.client.hub.MultiverseHubScreen(null)); stage = 202; wait = 24; }
            case 202 -> { shot(mc, "system_newui_0_boot"); stage = 203; wait = 80; }
            case 203 -> {
                shot(mc, "system_newui_1_status");
                var st = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(mc.player);
                say("newui skills on the client: " + (st == null ? "no storage" : st.getLearnedSkills().stream().map(i -> String.valueOf(i.getSkill().getRegistryName())).filter(n -> n.startsWith("anime_multiverse")).toList().toString()));
                var srv = mc.getSingleplayerServer();
                if (srv != null) srv.execute(() -> {
                    var sp = srv.getPlayerList().getPlayer(p.getUUID());
                    var ss = sp == null ? null : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp);
                    say("newui skills on the server: " + (ss == null ? "no storage" : ss.getLearnedSkills().stream().map(i -> String.valueOf(i.getSkill().getRegistryName())).filter(n -> n.startsWith("anime_multiverse")).toList().toString()));
                });
                var server = mc.getSingleplayerServer();                                          // the grimoire guard strips a test grimoire after seconds: grant it again
                if (server != null) server.execute(() -> {
                    var sp = server.getPlayerList().getPlayer(p.getUUID());
                    if (sp != null) server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "skilltest grant @s book_time");
                });
                hubTab(mc, com.newuniverse.nusmp.client.hub.HubNodes.Tab.SKILLS); stage = 204; wait = 30; }
            case 204 -> { mc.getToasts().clear(); shot(mc, "system_newui_2_skills"); hubTab(mc, com.newuniverse.nusmp.client.hub.HubNodes.Tab.CODEX); stage = 205; wait = 30; }
            case 205 -> { shot(mc, "system_newui_3_wiki"); hubTab(mc, com.newuniverse.nusmp.client.hub.HubNodes.Tab.SETTINGS); stage = 206; wait = 30; }
            case 206 -> { shot(mc, "system_newui_4_settings"); mc.setScreen(null); stage = 99; wait = 10; }
            case 100 -> {                                                                    // Creator of Avatars: three avatars, then the Mind Web (commit token [shot-avatars])
                avatarScene(mc, p, sp -> {
                    var creator = com.newuniverse.nusmp.skill.NUSkills.CREATOR_OF_AVATARS.get().createDefaultInstance();
                    creator.getOrCreateTag().putBoolean("NoMagiculeCost", true);
                    io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).learnSkill(creator);
                    var roster = com.newuniverse.nusmp.skill.avatarpath.AvatarRoster.get(sp.server);
                    roster.owner(sp.getUUID(), System.currentTimeMillis()).bought.addAll(java.util.EnumSet.allOf(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Unlock.class));
                    roster.owner(sp.getUUID(), System.currentTimeMillis()).cloud.setItem(0, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND_SWORD));
                    roster.owner(sp.getUUID(), System.currentTimeMillis()).cloud.setItem(2, new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLDEN_APPLE, 12));
                    var held = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.held(sp).orElseThrow();
                    var look = sp.getLookAngle().multiply(1, 0, 1).normalize();
                    var side = new net.minecraft.world.phys.Vec3(-look.z, 0, look.x);
                    var server = sp.server;
                    String[] races = {"HUMAN", "GOBLIN", "MERFOLK"};            // only three can be out at once
                    SHOWN.clear();
                    for (int k = 0; k < races.length; k++) {                // one of each painted race, in a row, facing us
                        var at = sp.position().add(look.scale(4.5)).add(side.scale((k - 1) * 1.3));
                        var i = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.make(sp, held, at, 1000);
                        i.family = races[k];
                        SHOWN.add(i);
                        var c = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(server, sp.getUUID(), i);
                        if (c == null) continue;
                        c.setStatic(true);
                        c.moveTo(at.x, at.y, at.z, sp.getYRot() + 180, 0);
                        c.setYBodyRot(sp.getYRot() + 180);
                        c.setYHeadRot(sp.getYRot() + 180);
                        com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.dress(c, i);
                    }
                });
                stage = 101;
                wait = 60;
            }
            case 101 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = true; p.setXRot(8); stage = 102; wait = 20; }
            case 102 -> { shot(mc, "system_avatars_0_world"); redress(mc, p, "HARPY", "SLIME", "DWARF"); stage = 110; wait = 20; }
            case 110 -> { shot(mc, "system_avatars_8_world"); redress(mc, p, "BEASTFOLK", "DAEMON", "LIZARDMAN"); stage = 111; wait = 20; }
            case 111 -> { shot(mc, "system_avatars_9_world"); redress(mc, p, "GIANT", "WIGHT", "VAMPIRE"); stage = 112; wait = 20; }
            case 112 -> { shot(mc, "system_avatars_10_world"); style(mc, p, 0, new int[]{0, 7, 0, 0, 0}, new int[]{0, 8, 0, 0, 0}, new int[]{0, 9, 0, 0, 0}, "HUMAN", "ELF", "ORC"); stage = 126; wait = 20; }
            case 126 -> { shot(mc, "system_avatars_19_outfits"); style(mc, p, 0, new int[]{0, 10, 0, 0, 0}, new int[]{0, 11, 0, 0, 0}, new int[]{0, 12, 0, 0, 0}, "MERFOLK", "HUMAN", "BEASTFOLK"); stage = 127; wait = 20; }
            case 127 -> { shot(mc, "system_avatars_20_outfits"); style(mc, p, 0, new int[]{11, 1, 0, 0, 0}, new int[]{12, 2, 4, 0, 0}, new int[]{13, 3, 0, 0, 0}, "HUMAN", "HARPY", "GOBLIN"); stage = 128; wait = 20; }
            case 128 -> { shot(mc, "system_avatars_21_outfits"); style(mc, p, 0, new int[]{14, 4, 9, 0, 0}, new int[]{15, 5, 0, 0, 0}, new int[]{16, 6, 0, 0, 0}, "VAMPIRE", "ELF", "HUMAN"); stage = 129; wait = 20; }
            case 129 -> { shot(mc, "system_avatars_22_outfits"); style(mc, p, 180, new int[]{6, 7, 4, 0, 0}, new int[]{7, 12, 0, 0, 0}, new int[]{9, 8, 0, 0, 1}, "WIGHT", "SLIME", "DWARF"); stage = 130; wait = 20; }
            case 130 -> { shot(mc, "system_avatars_23_backs"); style(mc, p, 0, new int[]{17, 13, 0, 0, 0}, new int[]{21, 14, 0, 0, 0}, new int[]{18, 15, 0, 0, 0}, "HUMAN", "ELF", "ORC"); stage = 135; wait = 20; }
            case 135 -> { shot(mc, "system_avatars_28_outfits"); style(mc, p, 0, new int[]{22, 16, 0, 0, 0}, new int[]{0, 17, 0, 0, 0}, new int[]{20, 18, 0, 0, 0}, "HUMAN", "DAEMON", "BEASTFOLK"); stage = 136; wait = 20; }
            case 136 -> { shot(mc, "system_avatars_29_outfits"); style(mc, p, 0, new int[]{21, 11, 8, 0, 8}, new int[]{17, 0, 0, 0, 9}, new int[]{19, 16, 0, 0, 2}, "HUMAN", "OGRE", "MERFOLK"); stage = 137; wait = 20; }
            case 137 -> { shot(mc, "system_avatars_30_hats_mixed"); style(mc, p, 90, new int[]{21, 0, 0, 0, 5}, new int[]{9, 13, 0, 0, 0}, new int[]{17, 12, 0, 0, 13}, "HUMAN", "ELF", "HUMAN"); stage = 138; wait = 20; }
            case 138 -> { shot(mc, "system_avatars_31_hats_side"); style(mc, p, 0, new int[]{4, 19, 0, 0, 0}, new int[]{5, 20, 0, 0, 0}, new int[]{6, 21, 0, 0, 0}, "HUMAN", "ELF", "HUMAN"); stage = 139; wait = 20; }
            case 139 -> { shot(mc, "system_avatars_32_sorcerers"); style(mc, p, 0, new int[]{4, 22, 0, 0, 0}, new int[]{9, 23, 0, 0, 0}, new int[]{2, 24, 0, 0, 0}, "HUMAN", "ELF", "VAMPIRE"); stage = 140; wait = 20; }
            case 140 -> { shot(mc, "system_avatars_33_sorcerers"); armour(mc, p, 0, 0, 1, 2); stage = 141; wait = 20; }
            case 141 -> { shot(mc, "system_avatars_34_armour"); armour(mc, p, 0, 3, 4, 5); stage = 142; wait = 20; }
            case 142 -> { shot(mc, "system_avatars_35_armour"); armour(mc, p, 0, 6, 7, 8); stage = 143; wait = 20; }
            case 143 -> { shot(mc, "system_avatars_36_armour"); armour(mc, p, 0, 9, 10, 11); stage = 144; wait = 20; }
            case 144 -> { shot(mc, "system_avatars_37_armour"); armour(mc, p, 180, 0, 4, 8); stage = 145; wait = 20; }
            case 145 -> { shot(mc, "system_avatars_38_armour_backs"); armour(mc, p, 0); style(mc, p, 0, new int[]{4, 25, 0, 0, 0}, new int[]{21, 26, 0, 0, 0}, new int[]{9, 27, 0, 0, 0}, "HUMAN", "ELF", "HUMAN"); stage = 146; wait = 20; }
            case 146 -> { shot(mc, "system_avatars_39_group3"); style(mc, p, 0, new int[]{2, 28, 0, 0, 0}, new int[]{9, 13, 0, 0, 14}, new int[]{17, 12, 0, 0, 15}, "HUMAN", "ELF", "HUMAN"); stage = 147; wait = 20; }
            case 147 -> { shot(mc, "system_avatars_40_group3_hats"); style(mc, p, 180, new int[]{9, 25, 0, 0, 0}, new int[]{4, 27, 0, 0, 0}, new int[]{2, 28, 0, 0, 0}, "HUMAN", "HUMAN", "ELF"); stage = 148; wait = 20; }
            case 148 -> { shot(mc, "system_avatars_41_group3_backs"); style(mc, p, 0, new int[]{4, 29, 0, 0, 0}, new int[]{9, 30, 0, 0, 0}, new int[]{2, 13, 0, 0, 19}, "HUMAN", "HUMAN", "ELF"); stage = 149; wait = 20; }
            case 149 -> { shot(mc, "system_avatars_42_group4"); style(mc, p, 180, new int[]{4, 29, 0, 0, 0}, new int[]{9, 30, 0, 0, 0}, new int[]{17, 7, 0, 0, 18}, "HUMAN", "HUMAN", "HUMAN"); stage = 150; wait = 20; }
            case 150 -> { shot(mc, "system_avatars_43_group4_backs"); style(mc, p, 150, new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, new int[]{12, 11, 3, 0, 1}, "HUMAN", "DAEMON", "HUMAN"); stage = 131; wait = 20; }
            case 131 -> { shot(mc, "system_avatars_24_wings_folded"); wingBeat(mc, p); stage = 132; wait = 9; }
            case 132 -> { shot(mc, "system_avatars_25_wings_beat"); stage = 133; wait = 5; }
            case 133 -> { shot(mc, "system_avatars_26_wings_beat"); style(mc, p, 0, new int[5], new int[5], new int[5], "GIANT", "WIGHT", "VAMPIRE"); mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); avatarScene(mc, p, AvatarShots::open); stage = 116; wait = 40; }
            case 116 -> { mc.getToasts().clear(); avatarScene(mc, p, AvatarShots::answer); stage = 103; wait = 15; }
            case 103 -> { shot(mc, "system_avatars_1_web"); avatarScene(mc, p, sp -> AvatarShots.maker(sp)); stage = 109; wait = 30; }
            case 109 -> { if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.ELF, 0); mc.getToasts().clear(); stage = 113; wait = 15; }
            case 113 -> { shot(mc, "system_avatars_11_create"); if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.DAEMON, 3, 14, 11, 4, 0, 1); mc.getToasts().clear(); stage = 134; wait = 15; }
            case 134 -> { shot(mc, "system_avatars_27_create_outfit"); if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.DAEMON, 1); mc.getToasts().clear(); stage = 114; wait = 15; }
            case 114 -> { shot(mc, "system_avatars_12_create_skills"); mc.setScreen(null); avatarScene(mc, p, AvatarShots::open); stage = 115; wait = 30; }
            case 115 -> { avatarTab(mc, 2); stage = 104; wait = 15; }
            case 104 -> { shot(mc, "system_avatars_2_skills"); avatarTab(mc, 1); stage = 105; wait = 15; }
            case 105 -> { shot(mc, "system_avatars_3_orders"); mc.setScreen(null); avatarScene(mc, p, sp -> { com.newuniverse.nusmp.skill.avatarpath.AvatarGod.evolve(sp); AvatarShots.open(sp); }); stage = 106; wait = 40; }
            case 106 -> { shot(mc, "system_avatars_4_god"); avatarTab(mc, 3); stage = 117; wait = 15; }
            case 117 -> { shot(mc, "system_avatars_13_cloud"); avatarScene(mc, p, AvatarShots::maker); stage = 118; wait = 30; }
            case 118 -> { mc.getToasts().clear(); shot(mc, "system_avatars_14_create_god"); mc.setScreen(null); avatarScene(mc, p, AvatarShots::open); stage = 119; wait = 30; }
            case 119 -> { avatarTab(mc, 4); stage = 107; wait = 15; }
            case 107 -> { shot(mc, "system_avatars_5_powers"); avatarTab(mc, 5); stage = 108; wait = 60; }
            case 108 -> { shot(mc, "system_avatars_6_map"); avatarTab(mc, 6); stage = 120; wait = 15; }
            case 120 -> { shot(mc, "system_avatars_15_quests"); mc.setScreen(null); avatarScene(mc, p, AvatarShots::possess); stage = 121; wait = 40; }
            case 121 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 122; wait = 20; }
            case 122 -> { shot(mc, "system_avatars_16_possessed"); mc.options.setCameraType(CameraType.FIRST_PERSON); avatarScene(mc, p, AvatarShots::home); stage = 123; wait = 30; }
            case 123 -> { shot(mc, "system_avatars_17_core"); mc.setScreen(null); avatarScene(mc, p, AvatarShots::maker); stage = 124; wait = 30; }
            case 124 -> { if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.LIZARDMAN, 2); mc.getToasts().clear(); stage = 125; wait = 15; }
            case 125 -> { shot(mc, "system_avatars_18_essence"); mc.setScreen(null); stage = 99; wait = 10; }
            case 20 -> {                                                                     // 7.x: the Shinso System screen with a made-up card, every page once
                heroReady = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.setScreen(sysScreen(0));
                stage = 31;
                wait = 38;
            }
            case 31 -> { shot(mc, "system_0_boot"); stage = 21; wait = 40; }
            case 21 -> { shot(mc, "system_1_status"); mc.setScreen(sysScreen(2)); stage = 22; wait = 25; }
            case 22 -> { shot(mc, "system_2_evolution"); mc.setScreen(sysScreen(1)); stage = 23; wait = 25; }
            case 23 -> { shot(mc, "system_3_skills"); mc.setScreen(sysScreen(8)); stage = 24; wait = 25; }
            case 24 -> { shot(mc, "system_4_casts"); if (mc.screen instanceof com.newuniverse.nusmp.client.shishou.system.ForgeSystemScreen f) f.scrollCasts(9); stage = 32; wait = 8; }
            case 32 -> { shot(mc, "system_4b_switches"); mc.setScreen(sysScreen(6)); stage = 25; wait = 25; }
            case 25 -> { shot(mc, "system_5_stats"); mc.setScreen(sysScreen(3)); stage = 26; wait = 25; }
            case 26 -> { shot(mc, "system_6_merge"); mc.setScreen(sysScreen(4)); stage = 27; wait = 25; }
            case 27 -> { shot(mc, "system_7_library"); mc.setScreen(sysScreen(5)); stage = 28; wait = 25; }
            case 28 -> { shot(mc, "system_8_log"); mc.setScreen(sysScreen(7)); stage = 29; wait = 25; }
            case 29 -> {
                shot(mc, "system_9_sword");
                mc.setScreen(null);
                var feed = com.newuniverse.nusmp.shishou.system.SystemNet.clientHud;               // the on-screen System bar with made-up numbers
                if (feed != null) feed.accept(new com.newuniverse.nusmp.shishou.system.SystemNet.Hud(2, 12, 62000, false, 80, 0, 0));
                com.newuniverse.nusmp.client.shishou.ShishouClientState.onSync(new com.newuniverse.nusmp.shishou.ShishouNet.Sync(5, 204, 320, com.newuniverse.nusmp.shishou.ShishouSkill.TELEKINETIC_GRASP.ordinal(), 40, 0, 60));      // the sword block of the same panel
                stage = 30;
                wait = 20;
            }
            case 30 -> {
                shot(mc, "system_10_hud");
                stage = 40;
                wait = 10;
            }
            // ---- the Shinso world scene (owner, 2026-12-19: "test to see what it looks like"): the worn Armour form from the front and the back, then every reworked cast, each shot a few ticks after it fired
            case 40 -> {
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                for (String c : new String[]{"item replace entity @s armor.head with minecraft:air", "item replace entity @s armor.feet with minecraft:air", "kill @e[type=!minecraft:player]", "tp @s 150 -60 150 0 0", "time set day"}) mc.player.connection.sendCommand(c);
                net.minecraft.world.item.ItemStack sw = new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.SHISHOU.get());
                sw.set(com.newuniverse.nusmp.shishou.ShishouComponents.FORM.get(), com.newuniverse.nusmp.shishou.ShishouForms.ARMOUR.ordinal());
                mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, sw);
                fxI = 0;
                stage = 41;
                wait = 80;
            }
            case 41 -> { mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, armourSword()); shot(mc, "system_shinso_armour_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 42; wait = 20; }
            case 42 -> { mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, armourSword()); shot(mc, "system_shinso_armour_back"); stage = 43; wait = 5; }
            case 43 -> {
                if (fxI >= SHINSO_FX.length) {
                    var feed = com.newuniverse.nusmp.shishou.system.SystemNet.clientHud;                       // the takeover banner, with made-up numbers
                    if (feed != null) feed.accept(new com.newuniverse.nusmp.shishou.system.SystemNet.Hud(2, 12, 62000, false, 80, 0, 24));
                    mc.options.setCameraType(CameraType.FIRST_PERSON);
                    stage = 45;
                    wait = 25;
                } else {                                                                                       // a clean field and one fresh target for every cast
                    mc.player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, armourSword());
                    mc.player.connection.sendCommand("kill @e[type=!minecraft:player]");
                    mc.player.connection.sendCommand("summon minecraft:iron_golem 150 -60 155 {NoAI:1b,Silent:1b,PersistenceRequired:1b}");
                    stage = 47;
                    wait = 8;
                }
            }
            case 47 -> {
                com.newuniverse.nusmp.client.shishou.system.SystemSightOverlay.clear();                          // the previous cast's screen look must not leak into this picture
                mc.player.connection.sendCommand("multiverse shishou system cast " + SHINSO_FX[fxI]);
                boolean flash = "finishing_flash".equals(SHINSO_FX[fxI]);
                stage = flash ? 80 : 44;                                                                          // the flash gets its own view turn (stage 80); stage 48 was never reached
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                wait = flash ? 4 : "dimension_sword".equals(SHINSO_FX[fxI]) ? 6 : 16;                                          // the flash is short and the wielder dashes away from it: shoot it at once
            }
            case 48 -> { mc.player.connection.sendCommand("tp @s ~ ~ ~ 80 0"); stage = 44; wait = 9; }                    // the line runs ahead of him: turn the view 80 degrees so the line is seen from the side
            case 80 -> {                                                                                       // Finishing Flash: turn the local player 90 degrees client-side, the cut then lies across the view
                float yaw = mc.player.getYRot() + 90f;
                mc.player.setYRot(yaw); mc.player.yRotO = yaw; mc.player.setYHeadRot(yaw); mc.player.yHeadRotO = yaw; mc.player.yBodyRot = yaw; mc.player.yBodyRotO = yaw;
                stage = 44; wait = 3;
            }
            case 81 -> {                                                                                       // Dimension Sword again mid-flight, from 60 degrees round so the blades are not end-on
                float yaw = mc.player.getYRot() + 45f;
                mc.player.setYRot(yaw); mc.player.yRotO = yaw; mc.player.setYHeadRot(yaw); mc.player.yHeadRotO = yaw; mc.player.yBodyRot = yaw; mc.player.yBodyRotO = yaw;
                stage = 82; wait = 19;
            }
            case 82 -> { shot(mc, "system_shinso_fx_dimension_sword_flying"); fxI++; stage = 43; wait = 45; }
            case 44 -> { shot(mc, "system_shinso_fx_" + SHINSO_FX[fxI]); if ("dimension_sword".equals(SHINSO_FX[fxI])) { stage = 81; wait = 1; } else { fxI++; stage = 43; wait = 45; } }
            case 45 -> { shot(mc, "system_shinso_takeover"); holdI = 0; stage = 83; wait = 10; }
            case 83 -> {                                                                                         // each weapon form in the hand: close up from the front, then first person (stages 83-86)
                mc.options.hideGui = true;
                mc.options.fov().set(55);                                                   // wide enough for the whole body and the blade
                mc.gui.getChat().clearMessages(false);
                mc.options.hideGui = true;
                mc.player.connection.sendCommand("kill @e[type=!player]");
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                holdForm(mc); stage = 84; wait = 25;
            }
            case 84 -> { shot(mc, "system_hold_" + HOLD[holdI].id); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70); mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); stage = 85; wait = 20; }      // hideGui also hides the first-person hand
            case 85 -> { shot(mc, "system_hold_" + HOLD[holdI].id + "_fp"); holdI++; if (holdI < HOLD.length) { stage = 83; wait = 5; } else { mc.options.keyUse.setDown(false); mc.options.hideGui = false; stage = 9; wait = 10; } }
            default -> {
                say("done");
                mc.stop();
                new Thread(() -> {
                    try {
                        Thread.sleep(20_000L);
                    } catch (InterruptedException ignored) {
                        // leaving anyway
                    }
                    System.exit(0);
                }, "clientshot-exit").start();
                stage = 99;
                wait = 1_000_000;
            }
        }
    }

    /** Lane KIT-A: gives the player the unbound Gift and three cards (Stonehide, Cinder Sage, War-Doll) and summons them, on the integrated server. */
    private static void followersSetup(Minecraft mc, Player p) {
        var server = mc.getSingleplayerServer();
        if (server == null) {
            say("followers: no integrated server");
            return;
        }
        server.execute(() -> {
            try {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp == null) {
                    say("followers: no server player");
                    return;
                }
                io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).learnSkill(com.newuniverse.nusmp.skill.NUSkills.UNLIMITED_GACHA_ULTIMATE.get().createDefaultInstance());
                var st = com.newuniverse.nusmp.gacha.GachaData.get(server).of(sp.getUUID());
                for (String id : new String[]{"stonehide", "cinder_sage", "war_doll"}) {
                    int idx = com.newuniverse.nusmp.gacha.GachaCards.index(id);
                    st.add(id, com.newuniverse.nusmp.gacha.GachaCards.ALL.get(idx).rarity());
                    say("followers: summon " + id + " -> " + com.newuniverse.nusmp.gacha.GachaService.summon(sp, idx, false));
                }
            } catch (RuntimeException | LinkageError ex) {
                LOG.error("[clientshot] the follower setup threw", ex);
            }
        });
    }

    /** Lane KIT-A: logs which kit skills each follower really holds (and whether the passives are toggled on), then makes each cast the first ward / ring / blast of its unique. */
    private static void followersCast(Minecraft mc, Player p) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        server.execute(() -> {
            try {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp == null) return;
                for (var f : com.newuniverse.nusmp.gacha.GachaService.followers(sp)) {
                    var kit = com.newuniverse.nusmp.skill.kit.KitCatalog.of(f.cardInfo().id());
                    if (kit == null) {
                        say("follower " + f.cardInfo().id() + ": no kit");
                        continue;
                    }
                    var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(f);
                    StringBuilder sb = new StringBuilder();
                    for (var r : kit.rows()) {
                        var inst = skills == null ? java.util.Optional.<io.github.manasmods.manascore.skill.api.ManasSkillInstance>empty() : skills.getSkill(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", r.id()));
                        sb.append(r.id()).append(inst.isEmpty() ? "(MISSING) " : inst.get().isToggled() ? "(toggled on) " : " ");
                    }
                    say("follower " + f.cardInfo().id() + " holds: " + sb.toString().trim());
                    var row = kit.unique();
                    for (var a : row.actives()) {
                        var arch = a.arch();
                        if (arch != com.newuniverse.nusmp.skill.kit.KitSpec.Arch.NOVA && arch != com.newuniverse.nusmp.skill.kit.KitSpec.Arch.BURST && arch != com.newuniverse.nusmp.skill.kit.KitSpec.Arch.GUARD) continue;
                        boolean did = com.newuniverse.nusmp.skill.KitEngine.cast(a, f, sp, null, 9.0, com.newuniverse.nusmp.skill.kit.KitRules.rankMult(kit, row), 0.0, null, false, kit.rgb());
                        say("follower " + f.cardInfo().id() + " casts " + a.name() + " -> " + did);
                        break;
                    }
                }
            } catch (RuntimeException | LinkageError ex) {
                LOG.error("[clientshot] the follower cast threw", ex);
            }
        });
    }

    /**
     * 3.83.6: the run closes any screen the mod opens with {@code setScreen(null)}, which tells the server nothing. If that screen was a menu, the server went on believing it open and sent
     * the player's inventory changes for that menu only, so the client's own inventory stayed empty (the armour relics and the hero weapons were on the server and never in the pictures).
     * This closes whatever menu the server holds for the player and sends the whole inventory again.
     */
    private static net.minecraft.client.gui.screens.Screen pactScreen(int page, boolean ultimate) {
        return new com.newuniverse.nusmp.client.pact.PactScreen(page, ultimate, true, 0, 0, 100, false);
    }

    private static net.minecraft.client.gui.screens.Screen sysScreen(int page) {
        var v = sysView(page);
        return com.newuniverse.nusmp.client.shishou.system.ForgeSystemScreen.available() ? new com.newuniverse.nusmp.client.shishou.system.ForgeSystemScreen(v) : new com.newuniverse.nusmp.client.shishou.system.SystemScreen(v);
    }

    /** 7.x: a made-up System card for the screenshots of the screen (no server needed): rank 12, six nodes, her comment, 14 log lines and a Stats page. */
    private static com.newuniverse.nusmp.shishou.system.SystemNet.View sysView(int page) {
        java.util.List<String> log = new java.util.ArrayList<>();
        for (int i = 0; i < 14; i++) log.add("《Announcement " + (14 - i) + ": a skill was acquired.》");
        java.util.List<String> stats = java.util.List.of("Race: slime", "Existence points (EP): 42.0M", "Magicule: 1.2M / 3.5M", "Aura: 800.0K / 2.0M", "Spiritual health: 90.0K", "Health: 20 / 20",
                "Armour: 18   Attack: 9", "Shinso System mastery: 100%", "Mobs killed: 1204   Deaths: 3", "Time played: 31 h   Walked: 88 km", "Damage dealt: 52.1K");
        return new com.newuniverse.nusmp.shishou.system.SystemNet.View(false, page, 2, 12, 8000L, 8800L, 40, 0x7FL, false, 2500, 2800, 3000, 5000, 30, 0, 0, 62000, false, log,
                100, "《Good morning, Master.》", stats, 0b00100L, 0x3FFFFFFFFFL, 0b0101L, 0, 0, libShotXp());
    }

    private static int[] libShotXp() { int[] x = new int[com.newuniverse.nusmp.shishou.system.SystemLibraryRules.SKILLS]; x[0] = 30; x[2] = 10; return x; }

    private static net.minecraft.world.item.ItemStack armourSword() {
        net.minecraft.world.item.ItemStack sw = new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.SHISHOU.get());
        sw.set(com.newuniverse.nusmp.shishou.ShishouComponents.FORM.get(), com.newuniverse.nusmp.shishou.ShishouForms.ARMOUR.ordinal());
        return sw;
    }

    private static void serverResync(Minecraft mc, Player p) {
        var server = mc.getSingleplayerServer();
        if (server == null) return;
        server.execute(() -> {
            try {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp == null) return;
                String was = sp.containerMenu.getClass().getSimpleName();
                if (sp.containerMenu != sp.inventoryMenu) sp.closeContainer();
                sp.inventoryMenu.sendAllDataToRemote();
                say("server menu was " + was + ", now " + sp.containerMenu.getClass().getSimpleName() + "; inventory sent again");
            } catch (RuntimeException ex) {
                LOG.error("[clientshot] the inventory resync threw", ex);
            }
        });
    }

    /** 3.83.4: what the integrated server holds for the player after the summon (mode, bond, selected slot, every stack), so an empty hand can be explained from the log. */
    private static void heroServerState(Minecraft mc, Player p, String id) {
        var server = mc.getSingleplayerServer();
        if (server == null) {
            say("hero " + id + " server: no integrated server");
            return;
        }
        server.execute(() -> {
            try {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp == null) {
                    say("hero " + id + " server: no server player");
                    return;
                }
                var b = com.newuniverse.nusmp.heroweapon.bond.HeroBonds.of(sp);
                var inv = sp.getInventory();
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < inv.getContainerSize(); i++) {
                    var st = inv.getItem(i);
                    if (!st.isEmpty()) sb.append(i).append('=').append(st.getItem()).append(' ');
                }
                say("hero " + id + " server: menu " + sp.containerMenu.getClass().getSimpleName() + ", mode " + sp.gameMode.getGameModeForPlayer() + ", bound " + b.isBound() + ", kind " + b.kind() + ", summoned " + b.summoned() + ", selected " + inv.selected
                        + ", stacks [" + sb.toString().trim() + "]");
            } catch (RuntimeException ex) {
                LOG.error("[clientshot] hero {} server state threw", id, ex);
            }
        });
    }

    private static final class AvatarShots {
        static void maker(net.minecraft.server.level.ServerPlayer sp) {
            com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.held(sp).ifPresent(i -> i.getSkill().onPressed(i, sp, 0, 0));
        }
        /** The answer of a button shows on the screen itself. */
        static void answer(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "evolve", 1, ""); }
        static void possess(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "possess", 1, ""); }
        /** Back in your own body, a Genesis Core in the hand. */
        static void home(net.minecraft.server.level.ServerPlayer sp) {
            com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "return", 0, "");
            sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, com.newuniverse.nusmp.avatar.item.AvatarItems.coreStack());
        }
        static void open(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "open", 0, ""); }
    }

    private static void avatarScene(Minecraft mc, Player p, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> run) {
        var server = mc.getSingleplayerServer();
        if (server != null) server.execute(() -> {
            try {
                var sp = server.getPlayerList().getPlayer(p.getUUID());
                if (sp != null) run.accept(sp);
            } catch (RuntimeException ex) {
                LOG.error("[clientshot] the avatar scene threw", ex);
            }
        });
    }

    private static final java.util.List<com.newuniverse.nusmp.skill.avatarpath.AvatarRoster.Individual> SHOWN = new java.util.ArrayList<>();

    private static void redress(Minecraft mc, Player p, String... races) {
        avatarScene(mc, p, sp -> {
            for (int k = 0; k < SHOWN.size(); k++) {
                var i = SHOWN.get(k);
                i.family = races[k];
                var c = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), i);
                if (c != null) com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.dress(c, i);
            }
        });
    }

    /** Hairstyle, outfit and cloth colours for the three on show, turned by {@code turn} degrees from facing us. */
    private static void style(Minecraft mc, Player p, float turn, int[] a, int[] b, int[] c, String... races) {
        int[][] styles = {a, b, c};
        avatarScene(mc, p, sp -> {
            for (int k = 0; k < SHOWN.size(); k++) {
                SHOWN.get(k).style = com.newuniverse.nusmp.skill.avatarpath.AvatarLooks.Style.of(styles[k]);
                var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(k));
                if (body == null) continue;
                body.moveTo(body.getX(), body.getY(), body.getZ(), sp.getYRot() + 180 + turn, 0);
                body.setYBodyRot(sp.getYRot() + 180 + turn);
                body.setYHeadRot(sp.getYRot() + 180 + turn);
            }
        });
        redress(mc, p, races);
    }

    /** Class armours on the three on show (none: they undress), turned by {@code turn} degrees from facing us. */
    private static void armour(Minecraft mc, Player p, float turn, int... sets) {
        avatarScene(mc, p, sp -> {
            for (int k = 0; k < SHOWN.size(); k++) {
                var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(k));
                if (body == null) continue;
                if (sets.length > k) com.newuniverse.nusmp.classarmour.ClassArmourBoot.wear(body, com.newuniverse.nusmp.classarmour.ClassArmourRules.SETS.get(sets[k]));
                else for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.isArmor()) body.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
                body.moveTo(body.getX(), body.getY(), body.getZ(), sp.getYRot() + 180 + turn, 0);
                body.setYBodyRot(sp.getYRot() + 180 + turn);
                body.setYHeadRot(sp.getYRot() + 180 + turn);
            }
        });
    }

    /** The daemon beats its wings while it swings. */
    private static void wingBeat(Minecraft mc, Player p) {
        avatarScene(mc, p, sp -> {
            var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(1));
            if (body != null) body.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        });
    }

    private static void avatarTab(Minecraft mc, int tab) {
        if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.MindWebScreen web) web.showTab(tab);
        else say("avatars: the Mind Web is not open");
    }

    /** Any screen the mod opens on joining (a questionnaire, a notice) is closed so the camera can see the body. */
    private static void keepClear(Minecraft mc) {
        if (mc.screen != null && !(mc.screen instanceof InventoryScreen) && !(mc.screen instanceof com.newuniverse.nusmp.client.shishou.system.SystemScreen)
                && !(mc.screen instanceof com.newuniverse.nusmp.client.hub.MultiverseHubScreen)
                && !(mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.MindWebScreen) && !(mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen)
                && !(mc.screen instanceof net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen) && !mc.screen.getClass().getPackageName().endsWith(".client.neworder")) mc.setScreen(null);
    }

    private static void report(Player p, EquipmentSlot slot) {
        ItemStack s = p.getItemBySlot(slot);
        if (s.isEmpty()) {
            say(slot + ": empty");
            return;
        }
        RelicDef d = Relics.defOf(s);
        say(slot + ": " + s.getItem() + ", def " + (d == null ? "NONE" : d.id() + " slot " + d.slot()));
        if (d != null) {
            WornLibrary.Ensemble en = WornLibrary.of(d);
            say("   library: " + (en == null ? "NO MODEL" : en.pieces.size() + " pieces, " + en.baseVerts + " vertices"));
            say("   verdict: " + ArmorSlotClient.verdict(p, s, slot));
        }
        for (Relics.Located l : Relics.locatedList(p)) say("   located: " + l.def().id() + " in " + l.where());
    }

    private static List<String> relicIds = List.of();
    private static int relicPage, relicY, standTries;
    private static final List<String> SMALL_CLASSES = List.of("dagger", "handitem", "wand", "handaxe", "shield", "crossbow");
    private static com.google.gson.JsonObject weaponClasses;

    private static String weaponClass(Minecraft mc, String id) {
        if (weaponClasses == null)
            try (var in = mc.getResourceManager().openAsReader(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "weapon_classes.json"))) {
                weaponClasses = com.google.gson.JsonParser.parseReader(in).getAsJsonObject().getAsJsonObject("weapons");
            } catch (java.io.IOException ex) { weaponClasses = new com.google.gson.JsonObject(); say("stands: no weapon classes, " + ex); }
        return weaponClasses.has(id) ? weaponClasses.get(id).getAsString() : "";
    }

    /** Remade before the big batch, so not in remade_weapons.txt. */
    private static final List<String> REMADE_EARLIER = List.of("bloodbound_katana", "corpse_eater", "demon_slasher_katana", "dragon_tooth_blade_red", "hakurou_school_practice_katana", "hellblaze_the_demon_sin",
            "ilmare_gin_the_starlight_silver", "katana_of_carnage", "katana_of_the_crimson_shogun", "kusanagi_the_grass_cutter", "miasma_infused_katana", "selection_hopefuls_bokken", "shadowsteel_katana", "wavebreaker",
            "dagger_of_betrayal", "disintegration_dagger", "goblin_fang_dagger", "rimefang_dagger", "the_dagger_of_many_daggers", "unicorn_dagger", "doom_hammer", "hammer_of_thunderbolts", "ignareths_forge_hammer",
            "starsplitter_hammer", "vanguard_hammer");
    /** The commit token [shot-crossbows]: the same scene with only the crossbows, held by stands and by the player, empty and loaded. */
    private static final boolean XBOWS = "crossbows".equals(System.getenv("CLIENTSHOT_SCENE"));
    private static final String[] XBOW_IDS = {"bianca", "bolt_thrower", "crossbow_of_swift_death", "dawnpiercer_crossbow", "hyperborean_crossbow", "needler", "warlute"};
    private static final String LOADED = "[charged_projectiles=[{id:\"minecraft:arrow\"}]]";

    private static String usedName() { return (XBOWS ? "relics_xbow_" : "relics_used_") + RELIC_USED[relicPage].split("\\[")[0] + (XBOWS && RELIC_USED[relicPage].endsWith(LOADED) ? "_loaded" : ""); }

    private static final String[] RELIC_HELD = XBOWS ? XBOW_IDS : new String[]{"vassal_book", "vassal_fan", "vassal_gauntlet", "viola_of_moonlit_spirits", "wisp_lantern", "written_consent", "zogratis_hourglass", "demon_destroyer_sword", "demon_dweller_sword", "licht_destroyer_sword", "licht_dweller_sword", "elsdocia", "spirit_of_zephyr", "spirit_of_boreas", "silver_eagles_galewing_bow", "magnas_soul_bat", "crimson_lions_flame_lance", "magic_emperors_black_halberd", "wizard_kings_vow", "apprentices_training_sword", "black_sword_greed", "legendary_sword", "vassal_claw", "vassal_gauntlet", "black_sword_greed_gauntlets", "vassal_book", "giant_jawblade", "noon_cleaver", "minotaur_kings_labrys", "hammer_of_thunderbolts", "mjolnir",
            "valkyrie_drill_lance", "leviathans_crown_trident", "staff_of_moonlight", "nekrathuls_pact_scythe", "efreetis_kusarigama", "thorn_princess_stiletto", "brooch_pin", "genin_academy_kunai", "ackerman_twin_blades", "requiem_stand_arrow",
            "vassal_whip", "rems_morning_star", "starlight_whip", "vassal_chain", "vassal_carriage", "beast_will_core", "core_ss_beast", "trophy_ban", "devil_contract", "windwheel_staff",
            "legendary_shield", "timekeepers_bulwark", "hylian_hero_shield", "aegis_of_the_abyss", "calamity_wave_aegis"};
    private static final String[] RELIC_USED = XBOWS ? java.util.stream.Stream.of(XBOW_IDS).flatMap(i -> java.util.stream.Stream.of(i, i + LOADED)).toArray(String[]::new) : new String[]{"vassal_book", "vassal_fan", "vassal_gauntlet", "viola_of_moonlit_spirits", "wisp_lantern", "written_consent", "demon_destroyer_sword", "elsdocia", "silver_eagles_galewing_bow", "starforged_aeon_bow", "legendary_bow", "dawnpiercer_crossbow[charged_projectiles=[{id:\"minecraft:arrow\"}]]", "needler[charged_projectiles=[{id:\"minecraft:arrow\"}]]", "timekeepers_bulwark", "ea_sword_of_rupture", "zogratis_hourglass"};

    /** The remade ids that are items (some are only the mesh of a weapon form). */
    private static List<String> remadeItems(Minecraft mc) {
        List<String> out = new java.util.ArrayList<>();
        try (var in = mc.getResourceManager().openAsReader(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "remade_weapons.txt"))) {
            for (String l; (l = in.readLine()) != null; ) {
                if (l.isBlank() || l.startsWith("#")) continue;
                if (net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", l.trim()))) out.add(l.trim());
                else say("relics: " + l + " is not an item (a form mesh)");
            }
        } catch (java.io.IOException ex) { say("relics: no list, " + ex); }
        say("relics: " + out.size() + " items");
        return out;
    }

    private static void relicRun(Minecraft mc, Player p, String... commands) {
        onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), c); });
    }

    private static void hubTab(Minecraft mc, com.newuniverse.nusmp.client.hub.HubNodes.Tab t) {
        if (mc.screen instanceof com.newuniverse.nusmp.client.hub.MultiverseHubScreen h) h.showTab(t);
    }

    private static void onServer(Minecraft mc, net.minecraft.world.entity.player.Player p, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> what) {
        var server = mc.getSingleplayerServer();
        if (server != null) server.execute(() -> { var sp = server.getPlayerList().getPlayer(p.getUUID()); if (sp != null) what.accept(sp); });
    }

    /** A rule of New Order pressed and held for its full second. */
    private static void speak(Minecraft mc, net.minecraft.world.entity.player.Player p, String rule) {
        onServer(mc, p, sp -> {
            int mode = com.newuniverse.nusmp.skill.neworder.OrderRules.Rule.valueOf(rule).ordinal() + 1;
            for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getLearnedSkills())
                if (i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill skill) { skill.onPressed(i, sp, 0, mode); skill.onHeld(i, sp, 20, mode); i.markDirty(); say("neworder: spoke " + rule); }
        });
    }

    private static void shot(Minecraft mc, String name) {
        try {
            File dir = new File(mc.gameDirectory, "clientshot");
            dir.mkdirs();
            var image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
            File f = new File(dir, name + ".png");
            image.writeToFile(f);
            image.close();
            say("saved " + f.getName());
        } catch (Exception ex) {
            LOG.error("[clientshot] screenshot {} failed", name, ex);
        }
    }
}
