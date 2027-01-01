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
    private static int themeShot;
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
        if ("multi".equals(System.getenv("CLIENTSHOT_SCENE"))) { MultiShots.init(); return; }          // several clients on one server: tools/ci/multiplayer.py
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

    static void say(String s) { LOG.info("[clientshot] {}", s); }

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
        if (tailMove != null) tailCamera(mc, p);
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
                closeScreen(mc);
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
                closeScreen(mc);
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
                stage = "cloaks".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2700 : "staffmoves".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2500 : "robes".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2600 : "followerarmour".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2400 : "themes".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2300 : "paint".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2200 : "picker".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2100 : "avatarbase".equals(System.getenv("CLIENTSHOT_SCENE")) ? 100 : "entrance".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2050 : "npcquest".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2800 : "monsters".equals(System.getenv("CLIENTSHOT_SCENE")) || "monsters2".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2030 : "goals".equals(System.getenv("CLIENTSHOT_SCENE")) ? 2000 : "puzzles".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1800 : "djinn".equals(System.getenv("CLIENTSHOT_SCENE")) ? 820 : "hchhfilm".equals(System.getenv("CLIENTSHOT_SCENE")) ? 950 : "ofafilm".equals(System.getenv("CLIENTSHOT_SCENE")) || "ofa".equals(System.getenv("CLIENTSHOT_SCENE")) ? 900 : "flow".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1300 : "trio".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1350 : "stands".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1320 : "looks".equals(System.getenv("CLIENTSHOT_SCENE")) ? 540 : "followers".equals(System.getenv("CLIENTSHOT_SCENE")) ? 12 : "pact".equals(System.getenv("CLIENTSHOT_SCENE")) ? 60 : "newui".equals(System.getenv("CLIENTSHOT_SCENE")) ? 200 : "neworder".equals(System.getenv("CLIENTSHOT_SCENE")) ? 300 : "blackcat".equals(System.getenv("CLIENTSHOT_SCENE")) ? 400 : "tower".equals(System.getenv("CLIENTSHOT_SCENE")) ? 500 : "held".equals(System.getenv("CLIENTSHOT_SCENE")) ? 520 : "cattail".equals(System.getenv("CLIENTSHOT_SCENE")) ? 700 : "blackcatfilm".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatfang".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatstep".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatpounce".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatdomain".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatreflex".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatprowl".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatmark".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatstorm".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatroar".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatbond".equals(System.getenv("CLIENTSHOT_SCENE")) || "blackcatsounds".equals(System.getenv("CLIENTSHOT_SCENE")) ? 750 : "grimoires".equals(System.getenv("CLIENTSHOT_SCENE")) ? 800 : "gacha".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1000 : "forge".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1100 : "veldanava".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1200 : "relics".equals(System.getenv("CLIENTSHOT_SCENE")) || XBOWS || DJINN_ARMS || SHIELDS || BOWS ? 600 : "avatars".equals(System.getenv("CLIENTSHOT_SCENE")) || "avatarfx".equals(System.getenv("CLIENTSHOT_SCENE")) ? 100 : "party".equals(System.getenv("CLIENTSHOT_SCENE")) ? 810 : "dragonball".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1900 : 7;          // the follower scene alone: commit message token [shot-followers];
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
                closeScreen(mc);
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
                closeScreen(mc);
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
            case 540 -> {                                                                    // the follower looks and their move effects (commit token [shot-looks])
                int next = LookShot.next(mc);
                if (next < 0) stage = 16;
                wait = Math.max(0, next);
            }
            case 60 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.setScreen(pactScreen(0, false)); stage = 61; wait = 40; }      // Silver Tongue scroll: every page once (commit token [shot-pact])
            case 61 -> { shot(mc, "pact_0_home"); mc.setScreen(pactScreen(1, false)); stage = 62; wait = 40; }
            case 62 -> { shot(mc, "pact_1_desk"); mc.setScreen(pactScreen(2, false)); stage = 63; wait = 40; }
            case 63 -> { shot(mc, "pact_2_list"); mc.setScreen(pactScreen(3, false)); stage = 64; wait = 40; }
            case 64 -> { shot(mc, "pact_3_voice"); mc.setScreen(pactScreen(0, true)); stage = 65; wait = 40; }
            case 65 -> { shot(mc, "pact_4_home_mephisto"); mc.setScreen(pactScreen(1, true)); stage = 66; wait = 40; }
            case 66 -> { shot(mc, "pact_5_desk_mephisto"); closeScreen(mc); stage = 99; wait = 10; }
            // ---- the big relic redesign (commit token [shot-relics]): every remade item before a dark wall, 28 a page, then a picked few in the hands of armour stands and of the player, bows and crossbows drawn
            case 600 -> {
                keepClear(mc);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                relicIds = XBOWS || DJINN_ARMS || SHIELDS || BOWS || STAFFS ? List.of() : remadeItems(mc);
                for (var it : net.minecraft.core.registries.BuiltInRegistries.ITEM) {                 // an item with a builtin/entity model and nobody to draw it is invisible in the hand
                    var id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(it);
                    if (id.getNamespace().equals("anime_multiverse") && mc.getItemRenderer().getItemModelShaper().getItemModel(it).isCustomRenderer()
                            && net.neoforged.neoforge.client.extensions.common.IClientItemExtensions.of(it).getCustomRenderer().getClass() == net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer.class) say("relics: INVISIBLE " + id.getPath());
                }
                mc.options.fov().set(60);
                relicY = p.getBlockY() + 40;
                relicRun(mc, p, "time set noon", "gamerule doDaylightCycle false", "gamemode spectator @s", "tp @s 0.5 " + relicY + " 0.5 0 0", "fill -16 " + (relicY - 9) + " 12 17 " + (relicY + 12) + " 12 minecraft:gray_concrete");
                stage = 601;
                wait = 80;
            }
            case 601 -> {
                if (relicPage * 28 >= relicIds.size()) {
                    relicRun(mc, p, "kill @e[tag=relicshot]", "fill -8 " + (relicY - 1) + " -4 8 " + (relicY - 1) + " 8 minecraft:gray_concrete", "tp @s 0.5 " + relicY + " 0.5 0 0", "gamemode creative @s");
                    mc.options.fov().set(50);
                    relicPage = 0;
                    stage = 603;
                    wait = 40;
                    break;
                }
                java.util.List<String> run = new java.util.ArrayList<>(List.of("kill @e[tag=relicshot]"));
                for (int k = 0; k < 28 && relicPage * 28 + k < relicIds.size(); k++)
                    run.add(String.format(java.util.Locale.ROOT, "summon minecraft:item_display %.2f %.2f 8.5 {Tags:[\"relicshot\"],brightness:{sky:15,block:15},item_display:\"none\",Rotation:[180f,0f],transformation:{left_rotation:[0f,0f,0f,1f],"
                            + "right_rotation:[0f,0f,0f,1f],translation:[0f,0f,0f],scale:[.8f,.8f,.8f]},item:{id:\"anime_multiverse:%s\",count:1}}", 0.5 + 2.6 * (3 - k % 7), relicY + 1.62 + 2.7 * (1.5 - k / 7), relicIds.get(relicPage * 28 + k)));
                relicRun(mc, p, run.toArray(new String[0]));
                say("relics page " + (relicPage + 1) + ": " + String.join(" ", relicIds.subList(relicPage * 28, Math.min(relicIds.size(), relicPage * 28 + 28))));
                stage = 602;
                wait = 40;
            }
            case 602 -> { if (relicOld) { shot(mc, "relics_old_looks"); stage = 615; wait = 10; break; } shot(mc, String.format(java.util.Locale.ROOT, "relics_page%02d", ++relicPage)); stage = 601; wait = 2; }
            case 603 -> {
                if (relicPage * 5 >= RELIC_HELD.length) { relicRun(mc, p, "kill @e[tag=relicshot]", "clear @s", "gamerule animeMultiverseGodOfOrder false", "item replace entity @s inventory.0 with minecraft:arrow 64"); relicPage = 0; stage = 605; wait = 20; break; }
                java.util.List<String> run = new java.util.ArrayList<>(List.of("kill @e[tag=relicshot]"));
                for (int k = 0; k < 5 && relicPage * 5 + k < RELIC_HELD.length; k++)
                    run.add(String.format(java.util.Locale.ROOT, "summon minecraft:armor_stand %.2f %d 5.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[250f,0f],Tags:[\"relicshot\"],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:%s\",count:1},{}]}",
                            0.5 + 2.1 * (2 - k), relicY, RELIC_HELD[relicPage * 5 + k]));
                relicRun(mc, p, run.toArray(new String[0]));
                stage = 604;
                wait = 40;
            }
            case 604 -> { shot(mc, String.format(java.util.Locale.ROOT, XBOWS ? "relics_xbow_held%02d" : DJINN_ARMS ? "djinn_arms_held%02d" : "relics_held%02d", ++relicPage)); stage = 603; wait = 2; }
            case 605 -> {
                if (DJINN_DARK && relicPage >= RELIC_USED.length) { relicPage = 0; stage = 616; break; }
                if (relicPage >= RELIC_USED.length) { if (XBOWS || DJINN_ARMS || SHIELDS || BOWS || STAFFS) System.exit(0); stage = 611; wait = 10; break; }
                mc.options.keyUse.setDown(false);
                p.stopUsingItem();
                if (SHIELDS) p.setItemInHand(net.minecraft.world.InteractionHand.OFF_HAND, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", RELIC_USED[relicPage]))));      // client only, so no owner rule takes it away
                else if (DJINN_ARMS) p.getInventory().setItem(p.getInventory().selected, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", RELIC_USED[relicPage]))));      // only on the client: the server takes a Djinn's weapon from a player who is not equipped
                else relicRun(mc, p, "item replace entity @s weapon.mainhand with anime_multiverse:" + RELIC_USED[relicPage]);
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.options.hideGui = false;                                                      // the hand is not drawn with the screen hidden
                mc.gui.getChat().clearMessages(false);
                mc.options.fov().set(70);
                stage = 606;
                wait = 30;
            }
            case 606 -> {
                boolean sand = !XBOWS && !DJINN_ARMS && RELIC_USED[relicPage].equals("zogratis_hourglass");
                long at = mc.level.getGameTime() % 264;                                         // its first picture is taken while the glass turns over (240 ticks of sand, 24 to turn)
                if (sand && (at < 249 || at > 253)) { wait = 1; break; }
                mc.getToasts().clear(); mc.gui.getChat().clearMessages(false);
                shot(mc, usedName() + "_1"); if (DJINN_ARMS) { relicPage++; stage = 605; wait = 2; break; } boolean use = !STAFFS && !sand && (XBOWS || BOWS || relicPage >= LEAPS) && (!XBOWS || !RELIC_USED[relicPage].endsWith(LOADED)); mc.options.keyUse.setDown(use); if (SHIELDS) { mc.options.keyUse.setDown(true); p.startUsingItem(net.minecraft.world.InteractionHand.OFF_HAND); } else if (use && mc.gameMode != null) mc.gameMode.useItem(p, net.minecraft.world.InteractionHand.MAIN_HAND); stage = 607; wait = XBOWS ? 6 : 30; }      // the swift engraving loads three of the crossbows fast
            case 607 -> { shot(mc, usedName() + "_2"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); mc.options.fov().set(35); stage = 608; wait = 6; if (hangs()) { mc.options.fov().set(60); swings = 0; stage = 690; wait = 20; } }
            case 608 -> {
                shot(mc, usedName() + "_3");
                if (XBOWS && !RELIC_USED[relicPage].endsWith(LOADED)) { stage = 609; wait = 24; break; }              // hold on until it is loaded
                mc.options.keyUse.setDown(false); relicPage++; stage = 605; wait = 10;
            }
            case 690 -> {                                                                    // the ball that hangs: still, then six pictures through one swing, then settled
                shot(mc, usedName() + "_swing" + swings);
                if (swings == 0) p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
                wait = swings == 6 ? 40 : 2;
                if (++swings > 7) { stage = 608; wait = 2; }
            }
            case 609 -> { mc.options.keyUse.setDown(false); stage = 610; wait = 10; }
            case 610 -> { say("relics: " + RELIC_USED[relicPage] + " loaded after holding the button: " + net.minecraft.world.item.CrossbowItem.isCharged(p.getMainHandItem())); relicPage++; stage = 605; wait = 2; }
            case 611 -> {                                                                    // the katana on the hip: put away, drawn; then page 1 once more with the old looks
                mc.options.keyUse.setDown(false);
                p.stopUsingItem();
                relicRun(mc, p, "clear @s", "item replace entity @s hotbar.0 with minecraft:stick", "item replace entity @s hotbar.1 with anime_multiverse:demon_slasher_katana");
                p.getInventory().selected = 0;
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                mc.options.fov().set(40);
                stage = 612;
                wait = 50;
            }
            case 612 -> { say("relics: on the hip " + com.newuniverse.nusmp.item.SheathSync.WORN.get(p.getId())); shot(mc, "relics_sheath_1_back"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 613; wait = 10; }
            case 613 -> { shot(mc, "relics_sheath_2_front"); p.getInventory().selected = 1; stage = 614; wait = 30; }
            case 614 -> {
                shot(mc, "relics_sheath_3_drawn");
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.options.fov().set(60);
                com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.CLASSIC_KATANAS.set(true);
                relicOld = true;
                relicPage = 0;
                relicRun(mc, p, "gamemode spectator @s", "fill -8 " + (relicY - 1) + " -4 8 " + (relicY - 1) + " 8 minecraft:air", "tp @s 0.5 " + relicY + " 0.5 0 0");
                stage = 601;
                wait = 40;
            }
            case 616 -> {                                                                    // the icons in the bar, nine a picture: 0-3 dark, 4-7 light, 8-15 the same with the old looks
                com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.CLASSIC_KATANAS.set(relicPage >= 8);
                var all = com.newuniverse.nusmp.relics.djinn.Djinn.values();
                for (int k = 0; k < 9; k++) p.getInventory().setItem(k, new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponRules.itemPath(all[relicPage % 4 * 9 + k], relicPage % 8 < 4, false)))));
                p.getInventory().selected = relicPage * 2 % 9;                                 // another weapon in the hand each time
                stage = 617;
                wait = 12;
            }
            case 617 -> {
                shot(mc, String.format(java.util.Locale.ROOT, "djinn_icons_%02d", relicPage));
                if (++relicPage < 16) { stage = 616; wait = 2; break; }
                com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.CLASSIC_KATANAS.set(false);
                System.exit(0);
            }
            case 615 -> { com.newuniverse.nusmp.client.heroweapon.HeroClientConfig.CLASSIC_KATANAS.set(false); System.exit(0); }
            // ---- every remade weapon in the hands of four armour stands: left side, front, back, right side (commit token [shot-stands]); the pictures stay in the run's client-shots artifact
            case 1320 -> {
                keepClear(mc);
                mc.getWindow().setWindowed(1920, 1080);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                relicIds = remadeItems(mc);
                relicIds.addAll(REMADE_EARLIER);
                relicY = p.getBlockY() + 40;
                relicRun(mc, p, "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule animeMultiverseGodOfOrder false", "difficulty peaceful", "gamemode spectator @s", "tp @s 3000.5 " + relicY + " 0.5 0 0");                                      // four of one relic would call the God of Order
                relicPage = 0;
                stage = 1323;
                wait = 200;
            }
            case 1323 -> {
                relicRun(mc, p, "fill 2984 " + (relicY - 9) + " 12 3017 " + (relicY + 12) + " 12 minecraft:white_concrete", "fill 2984 " + (relicY - 1) + " 2 3017 " + (relicY - 1) + " 12 minecraft:light_gray_concrete");
                stage = 1321;
                wait = 60;
            }
            case 1321 -> {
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
                stage = 1322;
                wait = 8;
            }
            case 1322 -> {
                int ready = 0;
                for (var en : mc.level.entitiesForRendering())
                    if (en instanceof net.minecraft.world.entity.decoration.ArmorStand s && net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(s.getMainHandItem().getItem()).getPath().equals(relicIds.get(relicPage))) ready++;
                if (ready != 4 && ++standTries < 20) { wait = 3; break; }
                if (ready != 4) say("stands: " + relicIds.get(relicPage) + " held by " + ready + " of 4");
                shot(mc, "stand_" + relicIds.get(relicPage));
                relicPage++;
                stage = 1321;
                wait = 1;
            }
            case 2200, 2201, 2202, 2203, 2204, 2205, 2206, 2207, 2208, 2209, 2210, 2211, 2212, 2213, 2214, 2215, 2216, 2217, 2218, 2219, 2220, 2221, 2222, 2223, 2224, 2225, 2226, 2227, 2228, 2229, 2230 -> {      // Painting Magic, each spell's own drawing as the game sends it (commit token [shot-paint])
                int n = stage - 2200;
                if (n > 0) shot(mc, "paint_" + n);
                if (n == 0) { mc.options.hideGui = true; mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK); }
                if (n == 11) mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);      // the caster's own view of the two that stay with him
                if (n == 13) mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK);
                if (n == 29) mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
                if (n == 30) { stage = 2100; wait = 10; break; }      // then the spell book
                onServer(mc, p, sp -> paint(sp, n));
                stage++; wait = new int[]{40, 12, 45, 16, 30, 14, 40, 34, 20, 13, 24, 34, 34, 14, 26, 42, 72, 12, 42, 72, 14, 26, 24, 14, 12, 12, 14, 14, 8, 26}[n];      // how long after its start each one is photographed
            }
            case 2100 -> {      // the spell book and the spell wheel, through the real slot and packet (commit token [shot-picker])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set noon", "skilltest grant @s book_fire"}) sp.server.getCommands().performPrefixedCommand(cmd, c);
                    var a = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(sp);
                    a.setAbilitySlot(a.getActivePreset(), 0, com.newuniverse.nusmp.skill.NUSkills.BOOK_FIRE.get(), 0);
                    a.markDirty();
                    io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getSkill(com.newuniverse.nusmp.skill.NUSkills.BOOK_FIRE.get().getRegistryName())
                            .ifPresent(i -> {      // open one more page this grimoire shows, or the pick is refused
                                var book = (com.newuniverse.nusmp.book.GrimoireBook) i.getSkill();
                                for (int m = 1; m < book.familyCount(); m++) if (!com.newuniverse.nusmp.charset.CharacterSets.hidden(i, m)) { com.newuniverse.nusmp.book.GrimoireBook.unlock(i, m); pickPage = m; break; }
                                i.markDirty();
                            });
                });
                stage = 2101; wait = 60;
            }
            case 2101 -> { mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); say("spell book opened: " + com.newuniverse.nusmp.client.grimoire.SpellPickerClient.openForShot(false)); stage = 2102; wait = 25; }
            case 2102 -> { say("screen at the shot: " + mc.screen); shot(mc, "picker_1_book"); closeScreen(mc); com.newuniverse.nusmp.client.grimoire.SpellPickerClient.openForShot(true); stage = 2103; wait = 25; }
            case 2103 -> {
                shot(mc, "picker_2_wheel"); closeScreen(mc);
                net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.newuniverse.nusmp.grimoireone.SpellPick.Pick(0, pickPage));
                stage = 2104; wait = 20;
            }
            case 2104 -> {
                onServer(mc, p, sp -> {      // says why a pick was refused
                    var front = com.newuniverse.nusmp.grimoireone.SpellPick.front(sp, 0);
                    var book = com.newuniverse.nusmp.grimoireone.SpellPick.bookOf(front);
                    say("server: front " + (front == null ? "none" : front.getSkill().getRegistryName()) + (book == null ? ", no book" : ", page " + pickPage + " usable " + ((com.newuniverse.nusmp.book.GrimoireBook) book.getSkill()).usable(book, sp, pickPage)));
                });
                var a = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(p);
                say("slot 1 shows page " + a.getAbilitySlot(a.getActivePreset(), 0).getMode() + " after the pick of page " + pickPage);
                stage = 99; wait = 10;
            }
            case 300 -> {                                                                    // New Order: menus, the game rules page and the orders in the world (commit token [shot-neworder])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "attribute @s tensura:max_magicule base set 100000000", "skilltest grant @s new_order"}) sp.server.getCommands().performPrefixedCommand(cmd, c);
                    var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(sp);
                    if (ex != null) { ex.setMagicule(1.0e8); ex.markDirty(); }
                    for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getLearnedSkills())
                        if (i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill) { i.setMastery(i.getMaxMastery()); i.markDirty(); }
                    var ab = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(sp);
                    if (ab != null) { ab.setAbilitySlot(0, com.newuniverse.nusmp.skill.NUSkills.NEW_ORDER.get(), 0); ab.markDirty(); }
                });
                stage = 320; wait = 60;
            }
            // the menus by the real paths: the wheel key, the first ability, a click on a rule, the corner button
            case 320 -> { mc.setScreen(null); net.minecraft.client.KeyMapping.click(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.getOrCreate(org.lwjgl.glfw.GLFW.GLFW_KEY_SEMICOLON)); stage = 321; wait = 15; }
            case 321 -> { say("neworder menu: the ; key opened " + screenName(mc)); mc.setScreen(null); wheelByAbility(mc, p); stage = 322; wait = 25; }
            case 322 -> {
                say("neworder menu: the first ability opened " + screenName(mc));
                var s = mc.screen;
                if (s != null) { double a = Math.PI * 2 / 13; s.mouseClicked(s.width / 2.0 + s.width * 0.36 * Math.sin(a), s.height * 0.47 - s.height * 0.36 * Math.cos(a), 0); }   // the second seat: Weapon
                stage = 323; wait = 25;
            }
            case 323 -> {
                say("neworder menu: after clicking Weapon the screen is " + screenName(mc));
                onServer(mc, p, sp -> {
                    var ab = io.github.manasmods.tensura.storage.TensuraStorages.getAbilityFrom(sp);
                    if (ab != null) for (var k : ab.getAbilitySlots()) if (k != null && !k.isEmpty()) say("neworder menu: a key holds " + k.getSkill() + " mode " + k.getMode());
                });
                com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(false); stage = 324; wait = 15;
            }
            case 324 -> { if (mc.screen != null) mc.screen.mouseClicked(20, 10, 0); stage = 325; wait = 15; }
            case 325 -> { say("neworder menu: the corner button opened " + screenName(mc)); mc.setScreen(null); stage = 301; wait = 20; }
            case 301 -> { mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(false); stage = 302; wait = 25; }
            case 302 -> { shot(mc, "neworder_1_wheel"); com.newuniverse.nusmp.client.neworder.OrderClient.openForShot(true); stage = 303; wait = 25; }
            case 303 -> { shot(mc, "neworder_2_orders"); mc.setScreen(new net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen(new net.minecraft.world.level.GameRules(), r -> closeScreen(mc))); stage = 304; wait = 25; }
            case 304 -> { shot(mc, "neworder_3_gamerules"); closeScreen(mc); mc.gui.clear(); mc.gui.getChat().clearMessages(false); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(10); speak(mc, p, "WEAPON"); stage = 305; wait = 60; }
            case 305 -> { shot(mc, "neworder_4_swords"); speak(mc, p, "BODY"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 306; wait = 80; }
            case 306 -> { shot(mc, "neworder_5_body_first_person"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 307; wait = 20; }
            case 307 -> {
                shot(mc, "neworder_6_body_third_person");
                for (String drop : new String[]{"BODY", "WEAPON"}) net.neoforged.neoforge.network.PacketDistributor.sendToServer(new com.newuniverse.nusmp.skill.neworder.OrderNet.Pick(com.newuniverse.nusmp.skill.neworder.OrderRules.Rule.valueOf(drop).ordinal(), true));
                stage = 308; wait = 160;                                                  // a dropped seal rests before it can be spoken again
            }
            case 308 -> { speak(mc, p, "GIANT"); stage = 309; wait = 50; }
            case 309 -> { shot(mc, "neworder_7_giant"); stage = 99; wait = 10; }
            case 2500 -> {                                                                   // the staff moves (commit token [shot-staffmoves]): every effect once, then real casts on husks
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set 12800", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "difficulty normal", "kill @e[type=!minecraft:player]", "tp @s ~ ~ ~ 0 12",
                            "summon minecraft:husk ~ ~ ~6 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"shot\"]}", "summon minecraft:husk ~2 ~ ~7 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"shot\"]}", "summon minecraft:husk ~-2 ~ ~7 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"shot\"]}"})
                        sp.server.getCommands().performPrefixedCommand(cmd, c);
                });
                closeScreen(mc);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
                staffFx = 0; stage = 2506; wait = 80;
            }
            case 2506 -> {                                                                   // watch from the side: from behind, the body hides everything that flies forward
                var look = new net.minecraft.world.phys.Vec3(p.getX(), p.getY() + 1.2, p.getZ() + 3.5);
                var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, look.x + 6.5, look.y + 1.8, look.z - 1.5);
                cam.setPos(cam.getX(), cam.getY() - cam.getEyeHeight(), cam.getZ());
                cam.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, look);
                cam.setOldPosAndRot();
                cam.yHeadRotO = cam.yHeadRot = cam.getYRot();
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.setCameraEntity(cam);
                stage = 2501; wait = 20;
            }
            case 2501 -> {
                var kinds = com.newuniverse.nusmp.staffs.StaffFx.Kind.values();
                if (staffFx >= kinds.length) { stage = 2503; wait = 2; break; }
                com.newuniverse.nusmp.vfx.client.VfxManager.get().clear();
                mc.player.connection.sendCommand("multiverse staffs show " + kinds[staffFx].name().toLowerCase(java.util.Locale.ROOT));
                stage = 2502; wait = Math.max(7, Math.min(20, kinds[staffFx].ticks * 3 / 5));
            }
            case 2502 -> {
                var k = com.newuniverse.nusmp.staffs.StaffFx.Kind.values()[staffFx];
                shot(mc, String.format(java.util.Locale.ROOT, "staffmove_%02d_%s", staffFx, k.name().toLowerCase(java.util.Locale.ROOT)));
                staffFx++; stage = 2501; wait = 8;
            }
            case 2503 -> {                                                                   // a real cast of each new move on the husks: their health is logged before and after
                var moves = com.newuniverse.nusmp.staffs.StaffRules.Move.values();
                if (staffFx - com.newuniverse.nusmp.staffs.StaffFx.Kind.values().length >= moves.length) { mc.setCameraEntity(p); stage = 2507; wait = 10; break; }
                var move = moves[staffFx - com.newuniverse.nusmp.staffs.StaffFx.Kind.values().length];
                com.newuniverse.nusmp.vfx.client.VfxManager.get().clear();
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    String item = switch (move) { case WISP_LIGHT -> "wisp_staff"; case ASH_HYMN -> "cantors_cinderstaff"; case EMBER_WAKE -> "emberwake_staff"; case SPECTRE_CALL, GRAVE_CHILL -> "dark_master_staff"; case SOUL_HARVEST -> "nameless_sceptre"; };
                    for (String c : new String[]{"kill @e[tag=shot]", "item replace entity @s weapon.mainhand with anime_multiverse:" + item, "tp @s ~ ~ ~ 0 8", "summon minecraft:husk ~ ~ ~4 {NoAI:1b,Silent:1b,PersistenceRequired:1b,Tags:[\"shot\"]}"})
                        sp.server.getCommands().performPrefixedCommand(cmd, c);
                });
                stage = 2504; wait = 20;
            }
            case 2504 -> {
                var move = com.newuniverse.nusmp.staffs.StaffRules.Move.values()[staffFx - com.newuniverse.nusmp.staffs.StaffFx.Kind.values().length];
                mc.player.connection.sendCommand("multiverse staffs cast @s " + move.id);
                stage = 2505; wait = move == com.newuniverse.nusmp.staffs.StaffRules.Move.SPECTRE_CALL ? 46 : 12;
            }
            case 2505 -> {
                var move = com.newuniverse.nusmp.staffs.StaffRules.Move.values()[staffFx - com.newuniverse.nusmp.staffs.StaffFx.Kind.values().length];
                shot(mc, "staffmove_cast_" + move.id);
                onServer(mc, p, sp -> {
                    for (var h : sp.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, sp.getBoundingBox().inflate(16))) say("staffmoves: " + move.id + " husk health " + h.getHealth() + "/" + h.getMaxHealth() + " effects " + h.getActiveEffects().size() + " fire " + h.getRemainingFireTicks());
                });
                staffFx++; stage = 2503; wait = 30;
            }
            case 2507 -> {                                                                   // the black staff's demon arm: held, cast, seen from the front, behind and first person, then gone again
                onServer(mc, p, sp -> {
                    for (String c : new String[]{"kill @e[tag=shot]", "item replace entity @s weapon.mainhand with anime_multiverse:black_sword_greed_staff", "tp @s ~ ~ ~ 0 5"})
                        sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c);
                });
                com.newuniverse.nusmp.vfx.client.VfxManager.get().clear();
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                stage = 2508; wait = 30;
            }
            case 2508 -> { shot(mc, "staffmonster_0_before"); mc.player.connection.sendCommand("multiverse staffs show twilight"); stage = 2509; wait = 15; }
            case 2509 -> {                                                               // then from the player's right, where the staff is seen along its whole length
                shot(mc, "staffmonster_1_front");
                var look = p.position().add(0, 1.2, 0);
                var f = net.minecraft.world.phys.Vec3.directionFromRotation(0, p.yBodyRot);
                var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, look.x - f.z * 3.2 + f.x, look.y + 0.3, look.z + f.x * 3.2 + f.z);
                cam.setPos(cam.getX(), cam.getY() - cam.getEyeHeight(), cam.getZ());
                cam.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, look.add(f));
                cam.setOldPosAndRot();
                cam.yHeadRotO = cam.yHeadRot = cam.getYRot();
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                mc.setCameraEntity(cam);
                stage = 2513; wait = 6;
            }
            case 2513 -> { shot(mc, "staffmonster_1_side"); mc.setCameraEntity(p); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 2510; wait = 6; }
            case 2510 -> { shot(mc, "staffmonster_2_back"); mc.options.hideGui = false; mc.gui.getChat().clearMessages(true); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 2511; wait = 8; }
            case 2511 -> { shot(mc, "staffmonster_3_first_person"); stage = 2512; wait = 60; }
            case 2512 -> { shot(mc, "staffmonster_4_after"); stage = 99; wait = 10; }
            case 400 -> {                                                                    // the Black Cat race: ears and tail, the black thunder, the dagger and the small Shinso display (commit token [shot-blackcat])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "difficulty normal", "clear @s", "kill @e[type=!minecraft:player]", "tp @s ~ ~ ~ 0 0", "blackcat race @s 1"})
                        sp.server.getCommands().performPrefixedCommand(cmd, c);
                });
                closeScreen(mc);
                mc.options.hideGui = true;
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
                stage = 401; wait = 80;
            }
            case 401 -> { onServer(mc, p, sp -> sp.getInventory().clearContent()); serverResync(mc, p); stage = 442; wait = 20; }      // the kit of the first stage: without the resync the client keeps showing it
            case 442 -> { shot(mc, "blackcat_01_black_cat_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 402; wait = 10; }
            case 402 -> { shot(mc, "blackcat_02_black_cat_back"); say("blackcat: look " + com.newuniverse.nusmp.blackcat.BlackCatLook.SHOW.get()); onServer(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "blackcat race @s 6")); stage = 403; wait = 120; }
            case 403 -> { shot(mc, "blackcat_03_sovereign_back"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 404; wait = 10; }
            case 404 -> { shot(mc, "blackcat_04_sovereign_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); thunder(mc, p, 0); stage = 405; wait = 18; }
            case 405 -> { shot(mc, "blackcat_05_awaken_a"); stage = 406; wait = 18; }
            case 406 -> { shot(mc, "blackcat_06_awaken_b"); stage = 407; wait = 9; }
            case 407 -> { shot(mc, "blackcat_07_awaken_c"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 408; wait = 40; }
            case 408 -> { shot(mc, "blackcat_08_aura_front"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 409; wait = 15; }
            case 409 -> {
                shot(mc, "blackcat_09_aura_first_person");
                onServer(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "summon minecraft:husk ~ ~ ~3 {NoAI:1b,Silent:1b,Rotation:[180f,0f],Tags:[\"shot\"],attributes:[{id:\"minecraft:generic.max_health\",base:500}],Health:500f}"));
                mc.options.hideGui = false;                                          // the hand is part of the first-person picture
                stage = 410; wait = 30;
            }
            case 410 -> { thunder(mc, p, 2); stage = 411; wait = 7; }
            case 411 -> { shot(mc, "blackcat_10_fang_a"); stage = 412; wait = 6; }
            case 412 -> { shot(mc, "blackcat_11_fang_b"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); onServer(mc, p, sp -> com.newuniverse.nusmp.blackcat.BlackCat.readyForShot(sp)); stage = 413; wait = 20; }
            case 413 -> { thunder(mc, p, 2); stage = 414; wait = 8; }
            case 414 -> { shot(mc, "blackcat_12_fang_third_person"); onServer(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "kill @e[tag=shot]")); stage = 415; wait = 40; }
            case 415 -> { thunder(mc, p, 1); stage = 416; wait = 5; }
            case 416 -> {
                shot(mc, "blackcat_13_step");
                p.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, new net.minecraft.world.item.ItemStack(com.newuniverse.nusmp.shishou.ShishouItems.itemFor(com.newuniverse.nusmp.shishou.ShishouForms.DAGGERS)));
                mc.options.hideGui = false;
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                stage = 417; wait = 30;
            }
            case 417 -> { shot(mc, "blackcat_14_dagger_first_person"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 418; wait = 15; }
            case 418 -> { shot(mc, "blackcat_15_dagger_third_person"); mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); shinsoNumbers(true); stage = 419; wait = 10; }
            case 419 -> { shot(mc, "blackcat_16_display_new"); mc.getToasts().clear(); shinsoNumbers(false); stage = 420; wait = 10; }
            case 420 -> { shot(mc, "blackcat_17_display_old"); shinsoNumbers(true); stage = 421; wait = 10; }
            case 421 -> {                                                                    // the race skills: charges, mark, dodge, roar, prowl, domain, and their page in Tensura's skill menu
                onServer(mc, p, sp -> {
                    sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, net.minecraft.world.item.ItemStack.EMPTY);
                    com.newuniverse.nusmp.blackcat.BlackCat.readyForShot(sp);
                });
                stage = 422; wait = 45;
            }
            case 422 -> { shot(mc, "blackcat_18_charges_first_person"); mc.options.hideGui = true; mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 423; wait = 25; }
            case 423 -> { shot(mc, "blackcat_19_charges_third_person"); catShot(mc, p, "foe"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 424; wait = 20; }
            case 424 -> { catShot(mc, p, "mark"); stage = 425; wait = 6; }
            case 425 -> { shot(mc, "blackcat_20_predators_mark"); stage = 426; wait = 25; }
            case 426 -> { catShot(mc, p, "reflex"); stage = 427; wait = 5; }
            case 427 -> { shot(mc, "blackcat_21_reflex_first_person"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 428; wait = 20; }
            case 428 -> { catShot(mc, p, "reflex"); stage = 429; wait = 6; }
            case 429 -> { shot(mc, "blackcat_22_reflex_third_person"); stage = 430; wait = 20; }
            case 430 -> { catShot(mc, p, "roar"); stage = 431; wait = 12; }
            case 431 -> { shot(mc, "blackcat_23_roar_back"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 432; wait = 40; }
            case 432 -> { catShot(mc, p, "roar"); stage = 433; wait = 14; }
            case 433 -> { shot(mc, "blackcat_24_roar_front"); stage = 434; wait = 40; }
            case 434 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 435; wait = 20; }
            case 435 -> { shot(mc, "blackcat_27_domain_a"); stage = 436; wait = 6; }
            case 436 -> { shot(mc, "blackcat_28_domain_b"); stage = 437; wait = 6; }
            case 437 -> { shot(mc, "blackcat_29_domain_c"); catShot(mc, p, "prowl"); stage = 438; wait = 8; }
            case 438 -> { shot(mc, "blackcat_25_prowl_closes"); stage = 439; wait = 50; }
            case 439 -> {
                shot(mc, "blackcat_26_prowl_gone");
                onServer(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "kill @e[tag=shot]"));
                mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.getToasts().clear();
                skillPage(mc, io.github.manasmods.tensura.ability.skill.Skill.SkillType.INTRINSIC, "sovereigns_domain");
                stage = 440; wait = 60;                                                      // Tensura fades its page in over a number of frames
            }
            case 440 -> { shot(mc, "blackcat_30_menu_intrinsic"); skillPage(mc, io.github.manasmods.tensura.ability.skill.Skill.SkillType.EXTRA, "shadow_prowl"); stage = 441; wait = 60; }
            case 441 -> { shot(mc, "blackcat_31_menu_extra"); closeScreen(mc); stage = 99; wait = 10; }
            case 500 -> {      // the people of the great tower and their grimoires (commit token [shot-tower])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); towerCmd(mc, p, "gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "clear @s", "kill @e[type=!minecraft:player]", "fill ~-12 200 ~-12 ~12 200 ~12 minecraft:smooth_stone", "tp @s ~ 201 ~ 0 0"); stage = 501; wait = 60; }
            case 501 -> { towerCmd(mc, p, "multiverse tower mages"); stage = 502; wait = 40; }
            case 502 -> { shot(mc, "tower_01_all"); towerCmd(mc, p, "tp @s ~3.2 ~ ~2.2 0 0"); stage = 503; wait = 20; }
            case 503 -> { shot(mc, "tower_02_a_to_d_front"); towerCmd(mc, p, "tp @s ~-6.4 ~ ~ 0 0"); stage = 504; wait = 20; }
            case 504 -> { shot(mc, "tower_03_e_to_h_front"); towerCmd(mc, p, "tp @s ~ ~ ~5.6 180 0"); stage = 505; wait = 20; }
            case 505 -> { shot(mc, "tower_04_e_to_h_back"); towerCmd(mc, p, "tp @s ~6.4 ~ ~ 180 0"); stage = 506; wait = 20; }
            case 506 -> { shot(mc, "tower_05_a_to_d_back"); towerCmd(mc, p, "tp @s ~4.6 ~ ~-2.8 90 0"); stage = 507; wait = 20; }
            case 507 -> { shot(mc, "tower_06_side"); towerCmd(mc, p, "tp @s ~-7.8 ~ ~-5 0 0", "multiverse tower mages reading"); stage = 508; wait = 60; }
            case 508 -> { shot(mc, "tower_07_reading_all"); towerCmd(mc, p, "tp @s ~3.2 ~ ~2.2 0 0"); stage = 509; wait = 20; }
            case 509 -> { shot(mc, "tower_08_reading_a_to_d"); towerCmd(mc, p, "tp @s ~-6.4 ~ ~ 0 0"); stage = 510; wait = 20; }
            case 510 -> { shot(mc, "tower_09_reading_e_to_h"); towerCmd(mc, p, "tp @s ~3.2 ~ ~5.6 180 0"); stage = 511; wait = 20; }
            case 511 -> { shot(mc, "tower_10_reading_back"); towerCmd(mc, p, "tp @s ~-0.6 ~ ~-4.6 -38 12"); stage = 515; wait = 20; }
            case 515 -> { shot(mc, "tower_14_reading_near"); towerCmd(mc, p, "kill @e[type=!minecraft:player]", "multiverse wizard spawn", "tp @s ~ ~ ~-3 0 0"); stage = 512; wait = 30; }
            case 512 -> { shot(mc, "tower_11_wizard_front"); towerCmd(mc, p, "tp @s ~3 ~ ~3 90 0"); stage = 513; wait = 20; }
            case 513 -> { shot(mc, "tower_12_wizard_side"); towerCmd(mc, p, "tp @s ~-3 ~ ~3 180 0"); stage = 514; wait = 20; }
            case 514 -> { shot(mc, "tower_13_wizard_back"); towerCmd(mc, p, "kill @e[type=!minecraft:player]", "time set midnight", "tp @s ~ ~ ~ 0 -8", "multiverse wizard arrival @s flame four_leaf"); stage = 516; wait = 14; }
            case 516 -> { shot(mc, "tower_15_light_gathers"); stage = 517; wait = 22; }                    // 7.56.0: the grimoire of light
            case 517 -> { shot(mc, "tower_16_light_flies"); stage = 518; wait = 24; }
            case 518 -> { shot(mc, "tower_17_light_opens"); stage = 519; wait = 22; }
            case 519 -> { shot(mc, "tower_18_light_enters"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); towerCmd(mc, p, "multiverse wizard arrival @s water heart"); stage = 1400; wait = 64; }
            case 1400 -> { shot(mc, "tower_19_light_from_behind"); towerCmd(mc, p, "multiverse wizard roads", "multiverse wizard choice @s"); stage = 1500; wait = 40; }
            case 1500 -> { shot(mc, "tower_20_roads_three"); closeScreen(mc); towerCmd(mc, p, "multiverse wizard roads full off", "multiverse wizard choice @s"); stage = 1501; wait = 40; }      // 7.57.0: the roads an admin left open
            case 1501 -> { shot(mc, "tower_21_roads_two"); closeScreen(mc); towerCmd(mc, p, "multiverse wizard roads only chosen", "multiverse wizard choice @s"); stage = 1502; wait = 40; }
            case 1502 -> { shot(mc, "tower_22_roads_one"); closeScreen(mc); towerCmd(mc, p, "multiverse wizard roads all"); stage = 1700; wait = 20; }
            case 2000 -> {      // a real floor: the sign of its rule and a room locked with each goal (commit token [shot-goals])
                closeScreen(mc); mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "gamemode creative @s", "gamerule sendCommandFeedback false", "effect give @s minecraft:night_vision infinite 0 true", "effect give @s minecraft:resistance infinite 255 true", "difficulty normal", "gamerule doMobSpawning false", "clear @s", "multiverse mega expand holy");
                goalTries = 0; stage = 2001; wait = 100;
            }
            case 2001 -> { goalRoom(mc, p, true); stage = goalTries++ < 30 && !p.level().dimension().location().getPath().equals("mega_dungeon") ? 2001 : 2002; wait = 100; }
            case 2002 -> { shot(mc, "goal_01_sign"); towerCmd(mc, p, "gamemode survival @s"); goalRoom(mc, p, false); stage = 2003; wait = 80; }
            case 2003 -> { towerCmd(mc, p, "multiverse mega lockdown goal hold"); stage = 2020; wait = 40; }
            case 2020 -> { goalLook(mc, p); stage = 2004; wait = 30; }
            case 2004 -> { shot(mc, "goal_02_hold"); onServer(mc, p, sp -> { var g = com.newuniverse.nusmp.labyrinth.mega.lockdown.LockdownDirector.goalSpots(sp.serverLevel(), sp.blockPosition()); if (!g.isEmpty()) sp.connection.teleport(g.get(0).getX() + 0.5, g.get(0).getY(), g.get(0).getZ() + 0.5, 0, 45); }); stage = 2005; wait = 60; }
            case 2005 -> { shot(mc, "goal_03_hold_inside"); stage = 2006; wait = 420; }
            case 2006 -> { shot(mc, "goal_04_hold_done"); towerCmd(mc, p, "multiverse mega lockdown release", "effect clear @s minecraft:poison", "kill @e[type=!player,distance=..48]"); goalRoom(mc, p, false); stage = 2007; wait = 60; }
            case 2007 -> { towerCmd(mc, p, "multiverse mega lockdown goal crystals"); stage = 2008; wait = 30; }
            case 2008 -> { goalLook(mc, p); stage = 2009; wait = 30; }
            case 2009 -> { shot(mc, "goal_05_crystals"); towerCmd(mc, p, "multiverse mega lockdown release"); goalRoom(mc, p, false); stage = 2010; wait = 60; }
            case 2010 -> { towerCmd(mc, p, "multiverse mega lockdown goal hunt"); stage = 2011; wait = 60; }
            case 2011 -> { shot(mc, "goal_06_hunt"); goalLook(mc, p); stage = 2012; wait = 30; }
            case 2012 -> { shot(mc, "goal_07_hunt_side"); stage = 99; wait = 20; }
            case 2400 -> {      // the followers' armours on stands, four at a time from the front and from behind, then on the walking player (commit token [shot-followerarmour])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70);
                towerCmd(mc, p, "gamemode creative @s", "time set 5000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "weather clear", "tp @s 6000 100 6004.4 180 4");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });
                themeShot = 0; stage = 2401; wait = 100;
            }
            case 2401 -> { towerCmd(mc, p, "fill 5980 99 5980 6020 99 6020 minecraft:smooth_stone", "tp @s 6000 100 6004.4 180 4"); armourStands(mc, p, themeShot); stage = 2402; wait = 30; }
            case 2402 -> { shot(mc, String.format(java.util.Locale.ROOT, "armour_%02d_front", themeShot)); towerCmd(mc, p, "execute as @e[tag=armourshot] at @s run tp @s ~ ~ ~ 200 0"); stage = 2403; wait = 12; }
            case 2403 -> {
                shot(mc, String.format(java.util.Locale.ROOT, "armour_%02d_back", themeShot));
                int groups = (com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.ALL.size() + 3) / 4;
                themeShot++;
                if (themeShot == groups) com.newuniverse.nusmp.gachaarmour.GachaArmourItems.newLooks = false;      // group 12: the looks of before; 13: small and shiny
                if (themeShot == groups + 1) com.newuniverse.nusmp.gachaarmour.GachaArmourItems.newLooks = true;
                if (themeShot <= groups + 1) armourStands(mc, p, themeShot);
                else { towerCmd(mc, p, "kill @e[tag=armourshot]", "tp @s 6000 100 6015 180 0"); avatarScene(mc, p, sp -> com.newuniverse.nusmp.classarmour.ClassArmourBoot.wear(sp, "fenrir_bindings")); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); mc.options.keyUp.setDown(true); }
                stage = themeShot <= groups + 1 ? 2402 : 2404; wait = 30;
            }
            case 2404 -> { shot(mc, "armour_90_walks"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); towerCmd(mc, p, "tp @s 6000 100 6015 180 0"); avatarScene(mc, p, sp -> com.newuniverse.nusmp.classarmour.ClassArmourBoot.wear(sp, "follower_dawnbreaker")); stage = 2405; wait = 26; }
            case 2405 -> { shot(mc, "armour_91_walks"); mc.options.keyUp.setDown(false); mc.options.keyShift.setDown(true); stage = 2406; wait = 15; }
            case 2406 -> { shot(mc, "armour_92_sneaks"); mc.options.keyShift.setDown(false); mc.options.hideGui = false; mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(p)); stage = 2407; wait = 20; }
            case 2407 -> { shot(mc, "armour_93_inventory"); stage = 99; wait = 10; }
            case 2600 -> {      // the squad robes and every older armour on stands and on the player, plain armour next to them for the size (commit token [shot-robes])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70);
                towerCmd(mc, p, "gamemode creative @s", "time set 5000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "weather clear", "tp @s 6000 100 6004.4 180 4");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });
                themeShot = 0; stage = 2601; wait = 100;
            }
            case 2601 -> { towerCmd(mc, p, "fill 5980 99 5980 6020 99 6020 minecraft:smooth_stone", "tp @s 6000 100 6004.4 180 4"); robeStands(mc, p, themeShot); stage = 2602; wait = 30; }
            case 2602 -> { shot(mc, String.format(java.util.Locale.ROOT, "robe_%02d_front", themeShot)); towerCmd(mc, p, "execute as @e[tag=armourshot] at @s run tp @s ~ ~ ~ 200 0"); stage = 2603; wait = 12; }
            case 2603 -> {
                shot(mc, String.format(java.util.Locale.ROOT, "robe_%02d_back", themeShot));
                if (++themeShot < ROBE_STANDS.length) { robeStands(mc, p, themeShot); stage = 2602; }
                else { towerCmd(mc, p, "kill @e[tag=armourshot]", "tp @s 6000 100 6000 180 0"); themeShot = 0; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 2604; }
                wait = 30;
            }
            case 2604 -> {      // the same sets on the player: the front, then the back
                String set = ROBE_WORN[themeShot]; boolean bare = themeShot == ROBE_WORN.length - 1;          // the last one: the hood down
                onServer(mc, p, sp -> { for (int i = 0; i < 4; i++) sp.setItemSlot(net.minecraft.world.item.ArmorItem.Type.values()[i].getSlot(), bare && i == 0 ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(robePiece(set, i))); });
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 2605; wait = 14;
            }
            case 2605 -> { shot(mc, "robe_p_" + ROBE_WORN[themeShot] + "_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 2606; wait = 6; }
            case 2606 -> { shot(mc, "robe_p_" + ROBE_WORN[themeShot] + "_back"); if (List.of("spade_war_coat", "diamond_mage_coat", "julius_robe", "lucifero").contains(ROBE_WORN[themeShot])) { mc.options.keyUp.setDown(true); stage = 2608; } else if (++themeShot < ROBE_WORN.length) stage = 2604; else { mc.options.hideGui = false; mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(p)); stage = 2607; } wait = 14; }
            case 2608 -> { shot(mc, "robe_p_" + ROBE_WORN[themeShot] + "_walks"); mc.options.keyUp.setDown(false); themeShot++; stage = 2604; wait = 10; }
            case 2607 -> { shot(mc, "robe_z_inventory"); stage = 99; wait = 10; }
            case 2700 -> {      // the players' own cloaks on stands, on the player with and without armour, and the Cloak Table (commit token [shot-cloaks])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(70);
                towerCmd(mc, p, "gamemode creative @s", "time set 5000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "weather clear", "tp @s 6000 100 6005 180 6", "clear @s");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });
                stage = 2701; wait = 100;
            }
            case 2701 -> {
                towerCmd(mc, p, "fill 5980 99 5980 6020 99 6020 minecraft:smooth_stone", "tp @s 6000 100 6005 180 6", "setblock 5998 100 6002 anime_multiverse:cloak_table[facing=south]", "setblock 6002 100 6002 anime_multiverse:cloak_table[facing=west]");
                onServer(mc, p, sp -> {
                    for (int i = 0; i < 7; i++) {
                        var a = new net.minecraft.world.entity.decoration.ArmorStand(sp.serverLevel(), 5995.8 + i * 1.4, 100, 6000); a.setYRot(20); a.addTag("armourshot");
                        a.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, com.newuniverse.nusmp.cloak.CloakBoot.sample(i % 6, java.util.List.of())); if (i == 6) a.getEntityData().set(net.minecraft.world.entity.decoration.ArmorStand.DATA_CLIENT_FLAGS, (byte) 1); sp.serverLevel().addFreshEntity(a);
                    }
                });
                stage = 2702; wait = 40;
            }
            case 2702 -> { shot(mc, "cloak_00_stands_front"); towerCmd(mc, p, "execute as @e[tag=armourshot] at @s run tp @s ~ ~ ~ 200 0"); stage = 2703; wait = 14; }
            case 2703 -> { shot(mc, "cloak_01_stands_back"); towerCmd(mc, p, "kill @e[tag=armourshot]", "tp @s 5998.9 100 6004 165 30"); stage = 2704; wait = 16; }
            case 2704 -> { shot(mc, "cloak_02_table"); towerCmd(mc, p, "tp @s 6000 100 6000 180 0"); themeShot = 0; mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 2705; wait = 10; }
            case 2705 -> {      // 0 to 5: the samples as worn in their Curios place; from 6 on over diamond armour
                int i = themeShot;
                onServer(mc, p, sp -> {
                    for (int k = 0; k < 4; k++) sp.setItemSlot(net.minecraft.world.item.ArmorItem.Type.values()[k].getSlot(), i < 6 || k == 0 ? net.minecraft.world.item.ItemStack.EMPTY : new net.minecraft.world.item.ItemStack(java.util.List.of(net.minecraft.world.item.Items.DIAMOND_HELMET, net.minecraft.world.item.Items.DIAMOND_CHESTPLATE, net.minecraft.world.item.Items.DIAMOND_LEGGINGS, net.minecraft.world.item.Items.DIAMOND_BOOTS).get(k)));
                    var s = com.newuniverse.nusmp.cloak.CloakBoot.sample(i % 6, java.util.List.of("anime_multiverse:devil_core_liebe", "anime_multiverse:spirit_core_fire", "tensura:charybdis_scale")); var d = com.newuniverse.nusmp.cloak.CloakDesign.of(s); if (i == 2) s = new com.newuniverse.nusmp.cloak.CloakDesign(com.newuniverse.nusmp.cloak.CloakRules.with(d.cut(), com.newuniverse.nusmp.cloak.CloakRules.UP, 1), d.badge(), d.cores()).on(s);
                    var h = com.newuniverse.nusmp.item.CuriosLink.slotHandlers(sp).get("cloak");
                    if (h instanceof net.neoforged.neoforge.items.IItemHandlerModifiable m && m.getSlots() > 0) m.setStackInSlot(0, s); else { sp.setItemSlot(net.minecraft.world.entity.EquipmentSlot.CHEST, s); sp.sendSystemMessage(net.minecraft.network.chat.Component.literal("no cloak place in Curios")); }
                });
                mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 2706; wait = 24;
            }
            case 2706 -> { shot(mc, "cloak_1" + themeShot + "_worn_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 2707; wait = 6; }
            case 2707 -> { shot(mc, "cloak_1" + themeShot + "_worn_back"); if (++themeShot < 8) stage = 2705; else { mc.options.keyUp.setDown(true); stage = 2708; } wait = 14; }
            case 2708 -> { shot(mc, "cloak_20_walks"); mc.options.keyUp.setDown(false); mc.options.hideGui = false; towerCmd(mc, p, "gamemode survival @s"); stage = 27081; wait = 20; }
            case 27081 -> { mc.getToasts().clear(); mc.setScreen(new net.minecraft.client.gui.screens.inventory.InventoryScreen(p)); stage = 2709; wait = 20; }
            case 2709 -> {
                shot(mc, "cloak_21_inventory"); closeScreen(mc); towerCmd(mc, p, "gamemode survival @s", "clear @s", "give @s minecraft:red_wool 20", "give @s minecraft:string 9", "give @s minecraft:black_dye", "give @s minecraft:red_dye", "give @s anime_multiverse:spirit_core_fire", "give @s anime_multiverse:devil_core_liebe 2", "give @s tensura:charybdis_scale 3", "tp @s 6000 100 6000 180 0");
                stage = 2710; wait = 30;
            }
            case 2710 -> { mc.getToasts().clear(); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 0); stage = 2711; wait = 20; }
            case 2711 -> { shot(mc, "cloak_30_screen"); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 1); stage = 2712; wait = 15; }
            case 2712 -> { shot(mc, "cloak_31_screen_cores"); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 2); stage = 2713; wait = 15; }
            case 2713 -> { shot(mc, "cloak_32_screen_long"); closeScreen(mc); towerCmd(mc, p, "clear @s", "multiverse cloak @s 2 devil_core_liebe spirit_core_fire"); stage = 2714; wait = 20; }
            case 2714 -> { mc.setScreen(new com.newuniverse.nusmp.client.cloak.CloakScreen(p.blockPosition())); stage = 2715; wait = 20; }
            case 2715 -> { shot(mc, "cloak_33_screen_change"); onServer(mc, p, sp -> { sp.getInventory().clearContent(); for (String id : com.newuniverse.nusmp.cloak.CloakCores.all().keySet()) sp.getInventory().add(new net.minecraft.world.item.ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(net.minecraft.resources.ResourceLocation.parse(id)))); }); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 3); stage = 2716; wait = 20; }
            case 2716 -> { shot(mc, "cloak_34_squad_gear"); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 4); stage = 2717; wait = 20; }
            case 2717 -> { shot(mc, "cloak_35_squad_next"); com.newuniverse.nusmp.client.cloak.CloakScreen.shot(mc, 5); stage = 2718; wait = 15; }
            case 2718 -> { mc.getToasts().clear(); stage = 2719; wait = 4; }
            case 2719 -> { shot(mc, "cloak_36_cores_page_two"); stage = 99; wait = 10; }
            case 2300 -> {      // one dungeon hall of every theme, as the generator builds it (commit token [shot-themes])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.fov().set(90);
                towerCmd(mc, p, "gamemode creative @s", "time set midnight", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "weather clear");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });
                themeShot = 0; stage = 2301; wait = 100;
            }
            case 2301 -> { towerCmd(mc, p, "tp @s " + (4000.5 + themeShot * 64) + " 40 4000.5 180 -14"); stage = 2304; wait = 40; }
            case 2304 -> { String at = (4000 + themeShot * 64) + " 39 4000"; towerCmd(mc, p, "setblock " + at + " minecraft:barrier", "tp @s " + (4000.5 + themeShot * 64) + " 40 4000.5 180 -14"); stage = 2302; wait = 20; }      // something to stand on until the hall stands
            case 2302 -> { towerCmd(mc, p, "multiverse mega look " + com.newuniverse.nusmp.labyrinth.mega.RegionTheme.values()[themeShot].id(), "tp @s " + (4000.5 + themeShot * 64) + " 44 4010.5 180 -14"); stage = 2303; wait = 120; }
            case 2303 -> {
                shot(mc, "theme_" + String.format(java.util.Locale.ROOT, "%02d_", themeShot) + com.newuniverse.nusmp.labyrinth.mega.RegionTheme.values()[themeShot].id());
                stage = ++themeShot < com.newuniverse.nusmp.labyrinth.mega.RegionTheme.values().length ? 2301 : 99; wait = 20;
            }
            case 2050 -> {      // the dungeon's great entrance on a grass floor (commit token [shot-entrance]); the flat world is too low to sink the shaft into its ground
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "gamemode creative @s", "time set 3000", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "weather clear", "tp @s 3000 -20 3000 180 0");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });
                stage = 2051; wait = 200;
            }
            case 2051 -> { towerCmd(mc, p, "fill 2944 -22 2944 3056 -21 3056 minecraft:grass_block", "multiverse entrance place confirm"); stage = 2052; wait = 300; }
            case 2052 -> { entranceView(mc, p, -34, 24, 82, -157.5f, 0); stage = 2053; wait = 160; }
            case 2053 -> { shot(mc, "entrance_01_far"); entranceView(mc, p, -21, 1, 51, -157.5f, -22); stage = 2054; wait = 60; }
            case 2054 -> { shot(mc, "entrance_02_edge"); entranceView(mc, p, 28, 0, 12, 112, -18); stage = 2055; wait = 60; }
            case 2055 -> { shot(mc, "entrance_03_plaza"); entranceView(mc, p, -17, 46, 40, -157, 48); stage = 2056; wait = 60; }
            case 2056 -> { shot(mc, "entrance_04_above"); entranceView(mc, p, 12.5, -8, 3, 111, 42); stage = 2057; wait = 60; }
            case 2057 -> { shot(mc, "entrance_05_stairs"); entranceView(mc, p, -9.5, -34, 0.5, -90, 24); stage = 2058; wait = 60; }
            case 2058 -> { shot(mc, "entrance_06_gate"); entranceView(mc, p, -9.5, -34, 0.5, -90, -58); stage = 2059; wait = 60; }
            case 2059 -> { shot(mc, "entrance_07_up"); entranceView(mc, p, 0.5, 20, 0.5, 0, 90); stage = 2060; wait = 60; }
            case 2060 -> { shot(mc, "entrance_08_down"); towerCmd(mc, p, "time set midnight"); entranceView(mc, p, -21, 6, 51, -157.5f, -12); stage = 2061; wait = 80; }
            case 2061 -> { shot(mc, "entrance_09_night"); stage = 99; wait = 20; }
            case 2800 -> {      // the contract window of 7.91.0 (commit token [shot-npcquest])
                closeScreen(mc); mc.options.hideGui = false; mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "gamemode creative @s", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "kill @e[type=!minecraft:player]", "clear @s", "multiverse npcquest reset asta", "tp @s ~ ~ ~ 0 0");
                stage = 2801; wait = 60;
            }
            case 2801 -> { contractWindow(mc, p); stage = 2802; wait = 40; }
            case 2802 -> { say("screen at the shot: " + mc.screen); shot(mc, "npcquest_01_locked"); closeScreen(mc); towerCmd(mc, p, "give @s anime_multiverse:demon_slayer_sword"); stage = 2803; wait = 30; }
            case 2803 -> { contractWindow(mc, p); stage = 2804; wait = 40; }
            case 2804 -> { shot(mc, "npcquest_02_one_met"); closeScreen(mc); towerCmd(mc, p, "multiverse npcquest complete asta"); stage = 2805; wait = 30; }
            case 2805 -> { contractWindow(mc, p); stage = 2806; wait = 40; }
            case 2806 -> { shot(mc, "npcquest_03_done"); closeScreen(mc); towerCmd(mc, p, "multiverse npcquest reset asta", "kill @e[type=!minecraft:player]"); stage = 99; wait = 20; }
            case 2030 -> {      // the six monsters of floors 1 to 20 on a bare floor (commit token [shot-monsters])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "gamemode creative @s", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "difficulty normal", "execute in anime_multiverse:mega_dungeon run tp @s 6400000 66 6400000 0 90", "effect give @s minecraft:night_vision infinite 0 true", "effect give @s minecraft:resistance infinite 255 true");
                puzzleView(mc, p, 0, 1, 180, 0); stage = 2031; wait = 200;
            }
            case 2031 -> { towerCmd(mc, p, "fill ~-22 62 ~-22 ~22 64 ~22 minecraft:stone_bricks", "fill ~-22 65 ~-22 ~22 80 ~22 minecraft:air", "tp @s 6400000.5 65 6400000.5 180 8"); stage = 2032; wait = 60; }
            case 2032 -> { for (int i = 0; i < 6; i++) monster(mc, p, MONSTERS[i], i * 2.4 - 6, -6.5, 0, true); stage = 2033; wait = 50; }
            case 2033 -> { shot(mc, "monster_01_all"); monsterCam(mc, p, -3.6, -3.2, 180, 14); stage = 2034; wait = 30; }
            case 2034 -> { shot(mc, "monster_02_left"); monsterCam(mc, p, 3.6, -3.2, 180, 14); stage = 2035; wait = 30; }
            case 2035 -> { shot(mc, "monster_03_right"); monsterCam(mc, p, 0, -11.5, 0, 12); stage = 2036; wait = 30; }
            case 2036 -> { shot(mc, "monster_04_back"); goalTries = 0; stage = 2037; wait = 5; }
            case 2037 -> {      // one after another: it comes, it strikes, it falls
                int i = goalTries / 4, step = goalTries % 4;
                if (i >= MONSTERS.length) { stage = DEEP ? 99 : 2038; wait = 10; break; }
                if (step == 0) { towerCmd(mc, p, "kill @e[type=!player,distance=..60]", "gamemode survival @s"); monsterCam(mc, p, 0, 0, 180, 10); monster(mc, p, MONSTERS[i], 0, -9, 0, false); wait = 14; }
                else if (step == 1) { shot(mc, "monster_1" + i + "_" + MONSTERS[i] + "_comes"); wait = 34; }
                else if (step == 2) { shot(mc, "monster_2" + i + "_" + MONSTERS[i] + "_fights"); towerCmd(mc, p, "kill @e[type=anime_multiverse:foundry_mob,distance=..60]"); wait = 9; }
                else { shot(mc, "monster_3" + i + "_" + MONSTERS[i] + "_falls"); wait = 20; }
                goalTries++;
            }
            case 2038 -> { towerCmd(mc, p, "kill @e[type=!player,distance=..60]", "gamemode survival @s"); monsterCam(mc, p, 0, 4, 180, 10); for (int i = -1; i < 2; i++) monster(mc, p, "bonemask_wolf", i * 2, -3, 0, false); stage = 2039; wait = 16; }
            case 2039 -> { shot(mc, "monster_40_pack"); stage = 2040; wait = 14; }
            case 2040 -> { shot(mc, "monster_41_pack_charge"); stage = 99; wait = 20; }
            case 1800 -> {      // the five new puzzles of 7.68.0 on a bare floor in the dungeon's dimension (commit token [shot-puzzles])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "gamemode creative @s", "gamerule doMobSpawning false", "gamerule sendCommandFeedback false", "execute in anime_multiverse:mega_dungeon run tp @s 6400000 66 6400000 0 90", "effect give @s minecraft:night_vision infinite 0 true");
                puzzleView(mc, p, 0, 1, 180, 0);      // the dimension is empty here: without flying the player falls into the void and wakes up in another world
                stage = 1801; wait = 200;
            }
            case 1801 -> { towerCmd(mc, p, "fill ~-22 62 ~-22 ~22 64 ~22 minecraft:stone_bricks", "fill ~-22 65 ~-22 ~22 80 ~22 minecraft:air", "tp @s 6400000.5 65 6400000.5 180 0"); stage = 1802; wait = 60; }
            case 1802 -> { towerCmd(mc, p, "multiverse mega puzzle clear", "multiverse mega puzzle apply ice_path here"); puzzleView(mc, p, 9, 9, 180, 48); stage = 1803; wait = 50; }
            case 1803 -> { shot(mc, "puzzle_01_ice_path"); puzzleView(mc, p, 0, 14, 180, 90); stage = 1804; wait = 30; }
            case 1804 -> { shot(mc, "puzzle_02_ice_path_above"); puzzleView(mc, p, 0, 0, 180, 0); stage = 1805; wait = 20; }
            case 1805 -> { towerCmd(mc, p, "multiverse mega puzzle clear", "multiverse mega puzzle apply boulder_room here"); puzzleView(mc, p, 9, 9, 180, 48); stage = 1806; wait = 50; }
            case 1806 -> { shot(mc, "puzzle_03_boulder_room"); puzzleView(mc, p, 0, 14, 180, 90); stage = 1807; wait = 30; }
            case 1807 -> { shot(mc, "puzzle_04_boulder_room_above"); puzzleView(mc, p, 0, 0, 180, 0); stage = 1808; wait = 20; }
            case 1808 -> { towerCmd(mc, p, "multiverse mega puzzle clear", "multiverse mega puzzle apply portal_maze here"); puzzleView(mc, p, 9, 9, 180, 48); stage = 1809; wait = 50; }
            case 1809 -> { shot(mc, "puzzle_05_portal_maze"); puzzleView(mc, p, 0, 14, 180, 90); stage = 1810; wait = 30; }
            case 1810 -> { shot(mc, "puzzle_06_portal_maze_above"); puzzleView(mc, p, 0, 0, 180, 0); stage = 1811; wait = 20; }
            case 1811 -> { towerCmd(mc, p, "multiverse mega puzzle clear", "multiverse mega puzzle apply water_board here"); puzzleView(mc, p, 9, 9, 180, 48); stage = 1812; wait = 50; }
            case 1812 -> { shot(mc, "puzzle_07_water_board"); puzzleView(mc, p, 0, 14, 180, 90); stage = 1813; wait = 30; }
            case 1813 -> { shot(mc, "puzzle_08_water_board_above"); puzzleView(mc, p, 0, 0, 180, 0); stage = 1814; wait = 20; }
            case 1814 -> { towerCmd(mc, p, "multiverse mega puzzle clear", "multiverse mega puzzle apply three_spirits here"); puzzleView(mc, p, 9, 9, 180, 48); stage = 1815; wait = 50; }
            case 1815 -> { shot(mc, "puzzle_09_three_spirits"); puzzleView(mc, p, 0, 14, 180, 90); stage = 1816; wait = 30; }
            case 1816 -> { shot(mc, "puzzle_10_three_spirits_above"); puzzleView(mc, p, 0, 0, 180, 0); stage = 99; wait = 20; }
            case 1700 -> {      // inside the great tower: dark as it was, then lit; the flying books, half of them light
                mc.options.setCameraType(CameraType.FIRST_PERSON);
                towerCmd(mc, p, "time set midnight", "multiverse tower light off", "tp @s 3000 -40 3000 180 0");
                onServer(mc, p, sp -> { sp.getAbilities().flying = true; sp.onUpdateAbilities(); });        // the flat world is too low to build the tower on its ground
                stage = 1701; wait = 200;
            }
            case 1701 -> { towerCmd(mc, p, "multiverse tower place confirm"); stage = 1702; wait = 400; }
            case 1702 -> { towerView(mc, p, 0.5, 6, 14.5, 180, -8); stage = 1703; wait = 200; }
            case 1703 -> { shot(mc, "tower_30_hall_before"); towerView(mc, p, 0.5, 6, 14.5, 180, -60); stage = 1704; wait = 60; }
            case 1704 -> { shot(mc, "tower_31_up_before"); towerCmd(mc, p, "multiverse tower light on"); stage = 1705; wait = 300; }
            case 1705 -> { shot(mc, "tower_32_up"); towerView(mc, p, 0.5, 6, 14.5, 180, -8); stage = 1706; wait = 60; }
            case 1706 -> { shot(mc, "tower_33_hall"); towerView(mc, p, 0.5, 40, 0.5, 90, 0); stage = 1707; wait = 80; }
            case 1707 -> { shot(mc, "tower_34_books"); towerView(mc, p, 0.5, 60, 0.5, 0, -10); stage = 1708; wait = 60; }
            case 1708 -> { shot(mc, "tower_35_gallery"); towerView(mc, p, 0.5, 125, 0.5, 45, 10); stage = 1709; wait = 80; }
            case 1709 -> { shot(mc, "tower_36_star_room"); stage = 99; wait = 20; }
            case 900 -> {                                                                    // One For All: Full Cowl and the Smash chain (commit token [shot-ofa])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "difficulty easy", "gamerule sendCommandFeedback false", "gamerule announceAdvancements false", "attribute @s tensura:max_magicule base set 100000000", "skilltest grant @s one_for_all"}) sp.server.getCommands().performPrefixedCommand(cmd, c);
                    var ex = io.github.manasmods.tensura.storage.TensuraStorages.getExistenceFrom(sp);
                    if (ex != null) { ex.setMagicule(1.0e8); ex.markDirty(); }
                    var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
                    if (i == null) { say("ofa: the skill was not granted"); return; }
                    i.setMastery(i.getMaxMastery());
                    com.newuniverse.nusmp.skill.OneForAllSkill.setPower(i, sp, 45);
                    i.setToggled(true); ((com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill()).onToggleOn(i, sp); i.markDirty();
                });
                stage = "ofafilm".equals(System.getenv("CLIENTSHOT_SCENE")) ? 950 : 901; wait = 60;
            }
            case 950 -> { if (mc.options.chatVisibility().get() != net.minecraft.world.entity.player.ChatVisiblity.HIDDEN) mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN); if (OfaFilm.tick(mc, p)) stage = 99; }
            case 901 -> { mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN); closeScreen(mc); mc.gui.clear(); mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); p.setXRot(5); stage = 902; wait = 30; }
            case 902 -> { shot(mc, "ofa_1_full_cowl"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(15); stage = 903; wait = 10; }
            case 903 -> { smash(mc, p, 0); stage = 904; wait = 5; }
            case 904 -> { mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); shot(mc, "ofa_2_punch"); stage = 905; wait = 80; }
            case 905 -> { smash(mc, p, 0); stage = 906; wait = 5; }
            case 906 -> { mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); shot(mc, "ofa_3_kick"); stage = 907; wait = 80; }
            case 907 -> { smash(mc, p, 12); stage = 908; wait = 5; }
            case 908 -> { shot(mc, "ofa_4_air_force"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 909; wait = 80; }
            case 909 -> { smash(mc, p, 0); stage = 910; wait = 5; }
            case 910 -> { shot(mc, "ofa_5_first_person"); stage = 911; wait = 90; }                      // the whips too: from behind, the body hides them
            case 911 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(15); whipFoe(mc, p); stage = 912; wait = 40; }                                 // the foe first, so the client has it before the press
            case 912 -> { whip(mc, p, false); stage = 913; wait = 8; }
            case 913 -> { say("ofa: client sees zombies " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, p.getBoundingBox().inflate(48)).size()); shot(mc, "ofa_6_whip_pull"); stage = 914; wait = 260; }
            case 914 -> { whipFoe(mc, p); stage = 915; wait = 40; }
            case 915 -> { whip(mc, p, true); stage = 916; wait = 20; }
            case 916 -> { say("ofa: client sees zombies " + mc.level.getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, p.getBoundingBox().inflate(48)).size()); shot(mc, "ofa_7_whip_hold"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(15); stage = 917; wait = 90; }
            case 917 -> { mc.gui.clear(); mc.gui.getChat().clearMessages(false); mc.getToasts().clear(); shot(mc, "ofa_8_float_back"); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); p.setXRot(5); stage = 918; wait = 30; }
            case 918 -> { shot(mc, "ofa_9_float_front"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(10); stage = 919; wait = 20; }
            case 919 -> { onServer(mc, p, sp -> sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL)); floatPart(mc, p, 0); onServer(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "kill @e[type=zombie]")); stage = 920; wait = 40; }
            case 920 -> { shot(mc, "ofa_10_hover"); floatPart(mc, p, 12); stage = 921; wait = 4; }
            case 921 -> { shot(mc, "ofa_11_dash"); mc.options.setCameraType(CameraType.FIRST_PERSON); sense(mc, p); stage = 922; wait = 22; }
            case 922 -> { hit(mc, p); stage = 923; wait = 4; }
            case 923 -> { shot(mc, "ofa_12_sense_warn"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 924; wait = 4; }
            case 924 -> { shot(mc, "ofa_13_sense_dodge"); smoke(mc, p, 0); stage = 925; wait = 40; }
            case 925 -> { shot(mc, "ofa_14_smoke"); mc.options.setCameraType(CameraType.FIRST_PERSON); stage = 926; wait = 10; }
            case 926 -> { shot(mc, "ofa_15_smoke_inside"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); smoke(mc, p, 12); stage = 927; wait = 40; }
            case 927 -> { shot(mc, "ofa_16_full_blast"); onServer(mc, p, sp -> sp.setGameMode(net.minecraft.world.level.GameType.CREATIVE)); stage = 928; wait = 260; }
            case 928 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); p.setXRot(5); faJin(mc, p); stage = 929; wait = 32; }
            case 929 -> { shot(mc, "ofa_17_fajin"); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); p.setXRot(15); gear(mc, p, 3, 0); mc.options.keyUp.setDown(true); stage = 930; wait = 12; }       // running, so a trailing effect would show
            case 930 -> { shot(mc, "ofa_18_gear"); mc.options.keyUp.setDown(false); gear(mc, p, 0, 12); stage = 931; wait = 6; }
            case 931 -> { shot(mc, "ofa_19_shift"); evolve(mc, p, "drive"); stage = 932; wait = 45; }
            case 932 -> { shot(mc, "ofa_20_overdrive"); evolve(mc, p, "overlay"); stage = 933; wait = 14; }
            case 933 -> { shot(mc, "ofa_21_overlay"); com.newuniverse.nusmp.client.ofa.OfaShot.open(mc); stage = 934; wait = 20; }
            case 934 -> { shot(mc, "ofa_22_screen"); closeScreen(mc); mc.options.setCameraType(CameraType.THIRD_PERSON_BACK); stage = 935; wait = 10; }
            case 935 -> { shot(mc, "ofa_23_display"); stage = 99; wait = 10; }
            case 520 -> {      // items that were invisible in the hand (commit token [shot-held])
                closeScreen(mc); mc.options.hideGui = true; mc.options.setCameraType(CameraType.FIRST_PERSON); towerCmd(mc, p, "gamemode creative @s", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "weather clear", "clear @s", "kill @e[type=!minecraft:player]", "fill ~-12 200 ~-12 ~12 200 ~12 minecraft:smooth_stone", "tp @s ~ 201 ~ 0 0"); stage = 521; wait = 60; }
            case 521 -> { towerCmd(mc, p, "summon minecraft:armor_stand ~4.5 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:dark_master_staff\",count:1},{}]}", "summon minecraft:armor_stand ~2.7 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:death_gaze\",count:1},{}]}", "summon minecraft:armor_stand ~0.9 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:elders_spear\",count:1},{}]}", "summon minecraft:armor_stand ~-0.9 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:nameless_sceptre\",count:1},{}]}", "summon minecraft:armor_stand ~-2.7 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:lokis_scepter\",count:1},{}]}", "summon minecraft:armor_stand ~-4.5 ~ ~4.5 {ShowArms:1b,NoBasePlate:1b,NoGravity:1b,Rotation:[215f,0f],Pose:{RightArm:[-20f,0f,0f]},HandItems:[{id:\"anime_multiverse:black_bull_robe\",count:1},{}]}"); stage = 522; wait = 40; }
            case 522 -> { shot(mc, "held_01_stands"); towerCmd(mc, p, "kill @e[type=!minecraft:player]", "give @s anime_multiverse:dark_master_staff", "give @s anime_multiverse:death_gaze", "give @s anime_multiverse:elders_spear", "give @s anime_multiverse:nameless_sceptre", "give @s anime_multiverse:lokis_scepter", "give @s anime_multiverse:black_bull_robe"); mc.options.hideGui = false; stage = 523; wait = 30; }
            case 523 -> { p.getInventory().selected = 0; stage = 524; wait = 20; }
            case 524 -> { shot(mc, "held_02_dark_master_staff"); stage = 525; wait = 5; }
            case 525 -> { p.getInventory().selected = 1; stage = 526; wait = 20; }
            case 526 -> { shot(mc, "held_03_death_gaze"); stage = 527; wait = 5; }
            case 527 -> { p.getInventory().selected = 2; stage = 528; wait = 20; }
            case 528 -> { shot(mc, "held_04_elders_spear"); stage = 529; wait = 5; }
            case 529 -> { p.getInventory().selected = 3; stage = 530; wait = 20; }
            case 530 -> { shot(mc, "held_05_nameless_sceptre"); stage = 531; wait = 5; }
            case 531 -> { p.getInventory().selected = 4; stage = 532; wait = 20; }
            case 532 -> { shot(mc, "held_06_lokis_scepter"); stage = 533; wait = 5; }
            case 533 -> { p.getInventory().selected = 5; stage = 534; wait = 20; }
            case 534 -> { shot(mc, "held_07_black_bull_robe"); stage = 535; wait = 5; }
            case 535 -> { mc.setScreen(new InventoryScreen(p)); stage = 536; wait = 20; }
            case 536 -> { shot(mc, "held_08_inventory"); stage = 99; wait = 10; }
            case 700 -> {                                                                    // the Black Cat tail in motion, seen from the side, with the display on: Tensura's portrait draws the player a second time (token [shot-cattail])
                onServer(mc, p, sp -> {
                    var cmd = sp.createCommandSourceStack().withPermission(2);
                    for (String c : new String[]{"gamemode survival @s", "time set noon", "gamerule doDaylightCycle false", "gamerule doMobSpawning false", "gamerule fallDamage false", "weather clear", "clear @s", "kill @e[type=!minecraft:player]", "tp @s ~ ~ ~ 0 0", "blackcat race @s 6"})
                        sp.server.getCommands().performPrefixedCommand(cmd, c);
                });
                serverResync(mc, p); closeScreen(mc); mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); mc.options.setCameraType(CameraType.FIRST_PERSON);
                tailMove = "still"; stage = 701; wait = 70;
            }
            case 701 -> { shot(mc, "cattail_01_still"); tailMove = "run"; stage = 702; wait = 25; }
            case 702 -> { shot(mc, "cattail_02_run"); stage = 703; wait = 5; }
            case 703 -> { shot(mc, "cattail_03_run"); tailMove = "still"; stage = 704; wait = 3; }
            case 704 -> { shot(mc, "cattail_04_stop"); tailMove = "still"; stage = 705; wait = 25; }
            case 705 -> { tailMove = "turn"; stage = 706; wait = 8; }
            case 706 -> { shot(mc, "cattail_05_turn"); stage = 707; wait = 10; }
            case 707 -> { shot(mc, "cattail_06_turn"); tailMove = "still"; stage = 708; wait = 30; }
            case 708 -> { p.setDeltaMovement(0, 0.42, 0); stage = 709; wait = 3; }
            case 709 -> { shot(mc, "cattail_07_jump"); stage = 710; wait = 30; }
            case 710 -> { p.setPos(p.getX(), p.getY() + 40, p.getZ()); stage = 711; wait = 22; }
            case 711 -> { shot(mc, "cattail_08_fall"); stage = 712; wait = 50; }
            case 712 -> { p.setYRot(0); p.setYHeadRot(0); p.setYBodyRot(0); tailMove = "sneak"; stage = 713; wait = 15; }
            case 713 -> { shot(mc, "cattail_09_sneak"); tailMove = "back"; stage = 714; wait = 20; }
            case 714 -> { shot(mc, "cattail_10_back"); tailMove = "still"; mc.setCameraEntity(p); onServer(mc, p, sp -> { sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "summon minecraft:horse ~ ~ ~ {NoAI:1b,Tame:1b,Tags:[\"shot\"]}"); sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), "ride @s mount @e[tag=shot,limit=1]"); }); stage = 715; wait = 40; }
            case 715 -> { shot(mc, "cattail_11_ride"); tailCommands(mc, p, "ride @s dismount", "kill @e[tag=shot]", "item replace entity @s armor.chest with minecraft:elytra"); stage = 716; wait = 30; }
            case 716 -> { shot(mc, "cattail_12_elytra_still"); tailMove = "back"; stage = 717; wait = 10; }
            case 717 -> { shot(mc, "cattail_13_elytra_back"); tailCommands(mc, p, "tp @s ~ ~90 ~ 0 0"); tailMove = "still"; stage = 718; wait = 8; }
            case 718 -> { tailMove = "glide"; stage = 719; wait = 30; }
            case 719 -> { shot(mc, "cattail_14_glide"); tailMove = "glideback"; stage = 720; wait = 12; }
            case 720 -> { shot(mc, "cattail_15_glide_back"); tailMove = "dive"; stage = 721; wait = 14; }
            case 721 -> { shot(mc, "cattail_16_dive"); tailMove = "still"; stage = 722; wait = 80; }
            case 722 -> { p.setXRot(0); tailCommands(mc, p, "item replace entity @s armor.chest with air", "effect give @s water_breathing 60 0 true", "fill ~-6 ~ ~-3 ~4 ~7 ~28 minecraft:water", "tp @s ~ ~3 ~ 0 0"); stage = 723; wait = 25; }
            case 723 -> { shot(mc, "cattail_17_float"); tailMove = "swim"; stage = 724; wait = 25; }
            case 724 -> { shot(mc, "cattail_18_swim"); tailMove = "swimback"; stage = 725; wait = 12; }
            case 725 -> { shot(mc, "cattail_19_swim_back"); tailMove = "still"; tailCommands(mc, p, "tp @s ~30 -60 ~ 0 0"); stage = 726; wait = 30; }
            case 726 -> { tailCommands(mc, p, "fill ~-1 ~1 ~-2 ~1 ~1 ~14 minecraft:glass"); stage = 727; wait = 30; }     // a gap one block high: the game itself makes the player crawl
            case 727 -> { shot(mc, "cattail_20_crawl_still"); say("cattail: crawling " + p.isVisuallySwimming() + ", in water " + p.isInWater()); tailMove = "crawl"; stage = 728; wait = 25; }
            case 728 -> { shot(mc, "cattail_21_crawl"); tailMove = "crawlback"; stage = 729; wait = 10; }
            case 729 -> { shot(mc, "cattail_22_crawl_back"); tailMove = null; mc.setCameraEntity(p); stage = 99; wait = 10; }
            case 810 -> { int w = PartyShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }         // Allen's party kits (commit token [shot-party])
            case 750 -> { mc.getToasts().clear(); int w = BlackCatFilm.next(mc, p); if (w >= 0) wait = w; else { stage = 99; wait = 10; } }      // the Black Thunder Awakening tick by tick (commit token [shot-blackcat-film])
            case 820 -> { int w = DjinnShots.next(mc, p); if (w > 0) wait = w - 1; else { stage = 99; wait = 10; } }         // the Djinns (commit token [shot-djinn])
            case 800 -> { int w = GrimoireShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }      // the clover grimoires (commit token [shot-grimoires])
            case 1000 -> { int w = GachaShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }      // the new Gacha menu (commit token [shot-gacha])
            case 1200 -> { int w = HallShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }       // the Veldanava hall (commit token [shot-veldanava])
            case 1350 -> { int w = TrioShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }       // whole magics: attack, area, impact and real casts (commit token [shot-trio])
            case 1300 -> { int w = FlowShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }       // Time and Sealing Magic as flowing magic (commit token [shot-flow])
            case 1100 -> { int w = ForgeShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }      // the Soul Forge screen (commit token [shot-forge])
            case 1900 -> { int w = DragonBallShots.next(mc, p); if (w > 0) wait = w; else { stage = 99; wait = 10; } }      // Goku, the Saiyans, the character skills and the dragons (commit token [shot-dragonball])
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
            case 206 -> { shot(mc, "system_newui_4_settings"); closeScreen(mc); stage = 99; wait = 10; }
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
            case 101 -> { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = true; p.setXRot(8); stage = "avatarfx".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1600 : "avatarbase".equals(System.getenv("CLIENTSHOT_SCENE")) ? 1610 : 102; wait = 20; }
            case 1600 -> {                                                                   // the seven avatar effects from the side, then a free avatar at work (commit token [shot-avatarfx])
                style(mc, p, 0, new int[]{9, 3, 0, 0, 0}, new int[]{4, 9, 0, 0, 0}, new int[]{16, 5, 0, 0, 0}, "HUMAN", "OGRE", "ELF");
                fx = 0;
                stage = 1601;
                wait = 60;
            }
            case 1601 -> {                                                                   // everybody to their places, the camera beside them
                mc.setCameraEntity(p);
                fxPlaces(mc, p, fx);
                fxStep = 0;
                stage = 1602;
                wait = 25;
            }
            case 1602 -> { fxCamera(mc, p, fx); avatarScene(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2).withSuppressedOutput(), "avatarpath admin effect @s " + com.newuniverse.nusmp.skill.avatarpath.AvatarShow.NAMES.get(fx))); stage = 1603; wait = Math.round(com.newuniverse.nusmp.skill.avatarpath.AvatarShow.TICKS[fx] * FX_AT[0]); }
            case 1603 -> {
                shot(mc, "avatarfx_" + fx + com.newuniverse.nusmp.skill.avatarpath.AvatarShow.NAMES.get(fx) + "_" + fxStep);
                int all = com.newuniverse.nusmp.skill.avatarpath.AvatarShow.TICKS[fx];
                if (++fxStep < FX_AT.length) { wait = Math.max(1, Math.round(all * (FX_AT[fxStep] - FX_AT[fxStep - 1]))); break; }
                wait = Math.round(all * (1.1f - FX_AT[FX_AT.length - 1])) + 5;
                stage = ++fx < 7 ? 1601 : 1604;
            }
            case 1604 -> {                                                                   // one of them lives on its own: it carries wood and stone, and the days run fast
                mc.setCameraEntity(p);
                avatarScene(mc, p, sp -> {
                    var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(0));
                    if (body != null) { body.setStatic(false); body.setNoAi(false); }
                    for (String c : new String[]{"avatarpath admin stock @s 1", "avatarpath admin free @s 1", "tp @s ~60 ~ ~60", "gamemode creative @s", "avatarpath admin mind @s 1"}) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4), c);
                });
                fxStep = 0;
                stage = 1605;
                wait = 700;
            }
            case 1605 -> {                                                                   // a look at its house from above, four times while it grows
                avatarScene(mc, p, sp -> {
                    sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4), "avatarpath admin hurry @s 1");
                    String said = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.lifeOf(SHOWN.get(0));
                    say("avatar life: " + said);
                    var home = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.homeOf(SHOWN.get(0));
                    var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(0));
                    var at = home != null ? home.getCenter() : body != null ? body.position() : sp.position();
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                    sp.teleportTo(sp.serverLevel(), at.x + 11, at.y + 8, at.z + 11, 135, 28);
                });
                stage = 1606;
                wait = 30;
            }
            case 1606 -> { shot(mc, "avatarlife_" + fxStep); stage = ++fxStep < 6 ? 1605 : 99; wait = 100; }
            case 1610 -> {                                                                   // "Build me a base": every design, each asked for in other materials (commit token [shot-avatarbase])
                fxStep = 0;
                avatarScene(mc, p, sp -> {
                    sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "gamemode creative @s");
                    BASE_AT[0] = sp.position();
                    askBase(sp, fx);
                });
                stage = 1611;
                wait = fx == 0 ? 500 : 60;                                                    // the first one: 25 seconds of its own work
            }
            case 1611 -> {
                avatarScene(mc, p, sp -> {
                    if (fxStep > 0) for (int n = 0; n < (fxStep == 1 ? 2 : fxStep == 4 ? 0 : 8); n++) { bagAgain(sp, fx); sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(4).withSuppressedOutput(), "avatarpath admin hurry @s 1"); }
                    say("avatar base " + fx + ": " + com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.lifeOf(SHOWN.get(0)));
                    var home = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.homeOf(SHOWN.get(0));
                    if (home == null) return;
                    var d = net.minecraft.core.Direction.fromYRot(BASE_YAW[0]);
                    var side = d.getClockWise();
                    if (fxStep == 4) {                                                        // and inside, by the door
                        sp.teleportTo(sp.serverLevel(), home.getX() + 0.5 + d.getStepX() * 1.1, home.getY() + (fx == com.newuniverse.nusmp.skill.avatarpath.AvatarHouse.STILTS ? 4 : 1), home.getZ() + 0.5 + d.getStepZ() * 1.1, d.toYRot(), 12);
                        return;
                    }
                    boolean low = fxStep == 3;                                                // the last one from the gate, at eye height
                    double back = low ? 11 : 17, up = low ? 3 : 13, out = low ? 0 : 13;
                    sp.getAbilities().flying = true;
                    sp.onUpdateAbilities();
                    sp.teleportTo(sp.serverLevel(), home.getX() + 0.5 - d.getStepX() * back + side.getStepX() * out, home.getY() + up, home.getZ() + 0.5 - d.getStepZ() * back + side.getStepZ() * out, d.toYRot() - (low ? 0 : 35), low ? 5 : 32);
                });
                stage = 1612;
                wait = 110;
            }
            case 1612 -> {
                shot(mc, "avatarbase_" + fx + "_" + fxStep);
                fxStep = fx > 0 && fxStep == 0 ? 2 : fxStep + 1;                             // the first from bare ground on, the others when they stand
                stage = fxStep <= 4 ? 1611 : ++fx < com.newuniverse.nusmp.skill.avatarpath.AvatarHouse.KINDS ? 1610 : 1613;
                wait = 20;
            }
            case 1613 -> { avatarScene(mc, p, sp -> sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack(), "avatarpath web")); stage = 1614; wait = 30; }
            case 1614 -> { if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.MindWebScreen web) web.showTab(1); stage = 1615; wait = 20; }
            case 1615 -> { shot(mc, "avatarbase_menu_0"); if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.MindWebScreen web) web.showBases(); stage = 1616; wait = 20; }
            case 1616 -> { shot(mc, "avatarbase_menu_1"); closeScreen(mc); stage = 99; wait = 10; }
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
            case 150 -> { shot(mc, "system_avatars_43_group4_backs"); style(mc, p, 0, new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, "HUMAN", "HUMAN", "HUMAN"); armour(mc, p, 0, 12, 13, 14); stage = 151; wait = 20; }
            case 151 -> { shot(mc, "system_avatars_44_armour"); armour(mc, p, 0, 15, 16, 17); stage = 152; wait = 20; }
            case 152 -> { shot(mc, "system_avatars_45_armour"); armour(mc, p, 180, 12, 13, 14); stage = 153; wait = 20; }
            case 153 -> { shot(mc, "system_avatars_46_armour_backs"); armour(mc, p, 180, 15, 16, 17); stage = 154; wait = 20; }
            case 154 -> { shot(mc, "system_avatars_47_armour_backs"); worn(mc, p, 15); mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT); stage = 155; wait = 20; }
            case 155 -> { shot(mc, "system_avatars_48_armour_player"); worn(mc, p, 17); stage = 156; wait = 20; }
            case 156 -> { shot(mc, "system_avatars_49_armour_player"); worn(mc, p, -1); mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON); armour(mc, p, 0); style(mc, p, 150, new int[]{0, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, new int[]{12, 11, 3, 0, 1}, "HUMAN", "DAEMON", "HUMAN"); stage = 131; wait = 20; }
            case 131 -> { shot(mc, "system_avatars_24_wings_folded"); wingBeat(mc, p); stage = 132; wait = 9; }
            case 132 -> { shot(mc, "system_avatars_25_wings_beat"); stage = 133; wait = 5; }
            case 133 -> { shot(mc, "system_avatars_26_wings_beat"); style(mc, p, 180, new int[]{9, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, new int[]{16, 0, 0, 0, 0}, "HUMAN", "HARPY", "ELF"); stage = 159; wait = 70; }
            case 159 -> { shot(mc, "system_avatars_52_harpy_folded"); stage = 165; wait = 70; }      // the beat before keeps them open 30 ticks, and it stretches 29 of every 180: one of the two pictures shows them folded
            case 165 -> { shot(mc, "system_avatars_58_harpy_folded"); push(mc, p, .7, .1, 0); wingBeat(mc, p); stage = 160; wait = 6; }
            case 160 -> { shot(mc, "system_avatars_53_hair_moving"); push(mc, p, 0, .45, 0); stage = 161; wait = 4; }
            case 161 -> { shot(mc, "system_avatars_54_in_the_air"); stage = 162; wait = 5; }
            case 162 -> { shot(mc, "system_avatars_55_falling"); style(mc, p, 90, new int[]{9, 0, 0, 0, 0}, new int[]{16, 0, 0, 0, 0}, new int[]{21, 0, 0, 0, 0}, "HUMAN", "HUMAN", "ELF"); push(mc, p, 0, 0, -45); stage = 163; wait = 20; }
            case 163 -> { shot(mc, "system_avatars_56_looking_up"); style(mc, p, 30, new int[]{8, 0, 0, 0, 0}, new int[]{0, 0, 0, 0, 0}, new int[]{15, 0, 0, 0, 0}, "HUMAN", "HARPY", "ELF"); push(mc, p, 0, 0, 0); stage = 164; wait = 20; }
            case 164 -> { shot(mc, "system_avatars_57_fronts"); style(mc, p, 0, new int[5], new int[5], new int[5], "GIANT", "WIGHT", "VAMPIRE"); mc.options.hideGui = false; mc.gui.getChat().clearMessages(false); avatarScene(mc, p, AvatarShots::open); stage = 116; wait = 40; }
            case 116 -> { mc.getToasts().clear(); avatarScene(mc, p, AvatarShots::answer); stage = 103; wait = 15; }
            case 103 -> { shot(mc, "system_avatars_1_web"); avatarScene(mc, p, sp -> AvatarShots.maker(sp)); stage = 109; wait = 30; }
            case 109 -> { if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.ELF, 0); mc.getToasts().clear(); stage = 113; wait = 15; }
            case 113 -> { shot(mc, "system_avatars_11_create"); if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.DAEMON, 3, 14, 11, 4, 0, 1); mc.getToasts().clear(); stage = 134; wait = 15; }
            case 134 -> { shot(mc, "system_avatars_27_create_outfit"); if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.DAEMON, 1); mc.getToasts().clear(); stage = 114; wait = 15; }
            case 114 -> { shot(mc, "system_avatars_12_create_skills"); closeScreen(mc); avatarScene(mc, p, AvatarShots::open); stage = 115; wait = 30; }
            case 115 -> { avatarTab(mc, 2); stage = 104; wait = 15; }
            case 104 -> { shot(mc, "system_avatars_2_skills"); avatarTab(mc, 1); stage = 105; wait = 15; }
            case 105 -> { shot(mc, "system_avatars_3_orders"); skillPage(mc, io.github.manasmods.tensura.ability.skill.Skill.SkillType.UNIQUE, "creator_of_avatars"); stage = 166; wait = 40; }
            case 166 -> { shot(mc, "system_avatars_59_icon_creator"); closeScreen(mc); avatarScene(mc, p, sp -> { com.newuniverse.nusmp.skill.avatarpath.AvatarGod.evolve(sp); AvatarShots.open(sp); }); stage = 106; wait = 40; }
            case 106 -> { shot(mc, "system_avatars_4_god"); skillPage(mc, io.github.manasmods.tensura.ability.skill.Skill.SkillType.ULTIMATE, "god_of_avatars"); stage = 167; wait = 40; }
            case 167 -> { shot(mc, "system_avatars_60_icon_god"); closeScreen(mc); avatarScene(mc, p, AvatarShots::open); stage = 168; wait = 30; }
            case 168 -> { avatarTab(mc, 3); stage = 117; wait = 15; }
            case 117 -> { shot(mc, "system_avatars_13_cloud"); avatarScene(mc, p, AvatarShots::maker); stage = 118; wait = 30; }
            case 118 -> { mc.getToasts().clear(); shot(mc, "system_avatars_14_create_god"); closeScreen(mc); avatarScene(mc, p, AvatarShots::open); stage = 119; wait = 30; }
            case 119 -> { avatarTab(mc, 4); stage = 107; wait = 15; }
            case 107 -> { shot(mc, "system_avatars_5_powers"); avatarTab(mc, 5); stage = 108; wait = 60; }
            case 108 -> { shot(mc, "system_avatars_6_map"); avatarTab(mc, 6); stage = 120; wait = 15; }
            case 120 -> { shot(mc, "system_avatars_15_quests"); closeScreen(mc); avatarScene(mc, p, AvatarShots::possess); stage = 121; wait = 40; }
            case 121 -> { mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 122; wait = 20; }
            case 122 -> { shot(mc, "system_avatars_16_possessed"); mc.options.setCameraType(CameraType.FIRST_PERSON); avatarScene(mc, p, AvatarShots::home); stage = 123; wait = 30; }
            case 123 -> { shot(mc, "system_avatars_17_core"); closeScreen(mc); avatarScene(mc, p, AvatarShots::maker); stage = 124; wait = 30; }
            case 124 -> { if (mc.screen instanceof com.newuniverse.nusmp.client.avatarpath.AvatarCreatorScreen maker) maker.show(com.newuniverse.nusmp.skill.avatarpath.AvatarRules.Family.LIZARDMAN, 2); mc.getToasts().clear(); stage = 125; wait = 15; }
            case 125 -> { shot(mc, "system_avatars_18_essence"); closeScreen(mc); avatarScene(mc, p, AvatarShots::project); mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT); stage = 157; wait = 30; }
            case 157 -> { shot(mc, "system_avatars_50_projected"); avatarScene(mc, p, AvatarShots::project); worn(mc, p, 0); mc.options.hideGui = true; suit = 0; stage = 158; wait = 20; }
            case 158 -> {                                                                    // every class armour on the player, one after the other
                shot(mc, "system_avatars_51_worn_" + (suit < 10 ? "0" : "") + suit);
                boolean more = ++suit < com.newuniverse.nusmp.classarmour.ClassArmourRules.SETS.size();
                worn(mc, p, more ? suit : -1);
                if (!more) { mc.options.setCameraType(CameraType.FIRST_PERSON); mc.options.hideGui = false; }
                stage = more ? 158 : 99;
                wait = 15;
            }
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
                closeScreen(mc);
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

    /**
     * Closes whatever is on the screen the way a player does. Hiding the screen of a menu alone tells the server nothing: both sides keep that menu open, and changes to the worn armour and the
     * bag do not reach the client. Every scene closes screens through this (ClientShotCloseScanTest).
     */
    static void closeScreen(Minecraft mc) {
        if (mc.player != null && mc.player.containerMenu != mc.player.inventoryMenu) mc.player.closeContainer();      // tells the server, and hides the screen
        else mc.setScreen(null);
    }

    /** 3.83.6: closes whatever menu the server holds for the player and sends the whole inventory again. */
    static void serverResync(Minecraft mc, Player p) {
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

    private static int suit;

    /** The moments of an effect that are photographed, as shares of its length. */
    private static final float[] FX_AT = {0.16f, 0.34f, 0.5f, 0.68f, 0.84f};
    private static int fx, fxStep;

    private static void fxPlaces(Minecraft mc, Player p, int kind) {
        avatarScene(mc, p, sp -> {
            sp.teleportTo(sp.serverLevel(), sp.getX(), sp.getY(), sp.getZ(), 0, 0);
            double[][] at = kind == 5 ? new double[][]{{0, 4}, {-3, 2.3}, {3, 2.3}} : kind == 4 ? new double[][]{{0, 5}, {-2.7, 4.2}, {2.7, 4.2}} : new double[][]{{0, 4}, {-9, -9}, {-10, -9}};
            for (int k = 0; k < SHOWN.size(); k++) {
                var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(k));
                if (body == null) continue;
                float yaw = kind != 5 ? 180 : k == 0 ? 0 : k == 1 ? -60 : 60;
                body.moveTo(sp.getX() + at[k][0], sp.getY(), sp.getZ() + at[k][1], yaw, 0);
                body.setYBodyRot(yaw);
                body.setYHeadRot(yaw);
            }
        });
    }

    /** A camera beside the two ends, nearer for the small effects. */
    private static void fxCamera(Minecraft mc, Player p, int kind) {
        double far = kind >= 4 ? kind == 6 ? 9.5 : 7.5 : 5.2, up = kind == 6 ? 3.2 : 2.4;
        var look = new net.minecraft.world.phys.Vec3(p.getX(), p.getY() + (kind == 6 ? 2.6 : 1.1), p.getZ() + (kind == 6 || kind == 2 ? 0 : 2.2));
        var eye = look.add(far * 0.86, up - 1.1, kind == 2 || kind == 6 ? far * 0.7 : kind == 4 ? -far * 0.62 : far * 0.3);
        var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, eye.x, eye.y, eye.z);
        cam.setPos(eye.x, eye.y - cam.getEyeHeight(), eye.z);
        cam.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, look);
        cam.setOldPosAndRot();
        cam.yHeadRotO = cam.yHeadRot = cam.getYRot();
        mc.setCameraEntity(cam);
    }

    private static final class AvatarShots {
        static void maker(net.minecraft.server.level.ServerPlayer sp) {
            com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.held(sp).ifPresent(i -> i.getSkill().onPressed(i, sp, 0, 0));
        }
        /** The answer of a button shows on the screen itself. */
        static void answer(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "evolve", 1, ""); }
        static void project(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "project", 1, ""); }
        static void possess(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "possess", 1, ""); }
        /** Back in your own body, a Genesis Core in the hand. */
        static void home(net.minecraft.server.level.ServerPlayer sp) {
            com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "return", 0, "");
            sp.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, com.newuniverse.nusmp.avatar.item.AvatarItems.coreStack());
        }
        static void open(net.minecraft.server.level.ServerPlayer sp) { com.newuniverse.nusmp.skill.avatarpath.AvatarActions.run(sp, "open", 0, ""); }
    }

    private static final float[] BASE_YAW = {0};
    private static final net.minecraft.world.phys.Vec3[] BASE_AT = {null};

    /** The first avatar beside its maker on fresh ground, asked for a base. */
    private static void askBase(net.minecraft.server.level.ServerPlayer sp, int kind) {
        var cmd = sp.server.getCommands();
        var src = sp.createCommandSourceStack().withPermission(4).withSuppressedOutput();
        cmd.performPrefixedCommand(src, "time set 2000");
        var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(0));
        if (body == null) return;
        body.setStatic(false);
        body.setNoAi(false);
        body.inventory.clearContent();
        baseBag(sp, kind);
        for (int tries = 0; tries < 12; tries++) {                                            // until the ground suits it
            var at = net.minecraft.core.BlockPos.containing(BASE_AT[0].x + 40 * (tries + 1), 0, BASE_AT[0].z + 30 * (tries % 3));
            sp.serverLevel().getChunk(at);
            int y = sp.serverLevel().getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at.getX(), at.getZ());
            sp.teleportTo(sp.serverLevel(), at.getX() + 0.5, y, at.getZ() + 0.5, 0, 25);
            body.teleportTo(at.getX() + 2.5, y, at.getZ() + 0.5);
            BASE_YAW[0] = sp.getDirection().toYRot();
            cmd.performPrefixedCommand(sp.createCommandSourceStack(), "avatarpath do base 1 " + kind);
            if (com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.lifeOf(SHOWN.get(0)).contains("homestead")) { BASE_AT[0] = sp.position(); return; }
        }
        say("avatar base " + kind + ": no ground suits it");
    }

    /** A fresh bag before each two minutes: what is left of the last ones filled every slot, and the hoe and the coal found no room. */
    private static void bagAgain(net.minecraft.server.level.ServerPlayer sp, int kind) {
        var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(0));
        if (body == null) return;
        int free = 0;
        for (int n = 0; n < body.inventory.getContainerSize(); n++) if (body.inventory.getItem(n).isEmpty()) free++;
        say("avatar base " + kind + " bag: " + free + " of " + body.inventory.getContainerSize() + " slots free, hoe " + body.inventory.countItem(net.minecraft.world.item.Items.IRON_HOE) + ", seeds " + body.inventory.countItem(net.minecraft.world.item.Items.WHEAT_SEEDS)
                + ", coal " + body.inventory.countItem(net.minecraft.world.item.Items.COAL));
        body.inventory.clearContent();
        baseBag(sp, kind);
    }

    private static void baseBag(net.minecraft.server.level.ServerPlayer sp, int kind) {
        var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), SHOWN.get(0));
        if (body == null) return;
        var i = new Object() { void put(net.minecraft.world.level.ItemLike w, int n) { if (body.inventory.countItem(w.asItem()) < n) body.inventory.addItem(new net.minecraft.world.item.ItemStack(w, Math.min(64, n))); } };
        net.minecraft.world.item.Item[][] all = {{net.minecraft.world.item.Items.OAK_LOG, net.minecraft.world.item.Items.COBBLESTONE, net.minecraft.world.item.Items.MOSSY_COBBLESTONE},
                {net.minecraft.world.item.Items.SPRUCE_LOG, net.minecraft.world.item.Items.BRICKS, net.minecraft.world.item.Items.WHITE_TERRACOTTA}, {net.minecraft.world.item.Items.DARK_OAK_LOG, net.minecraft.world.item.Items.STONE_BRICKS, net.minecraft.world.item.Items.CALCITE},
                {net.minecraft.world.item.Items.SPRUCE_LOG, net.minecraft.world.item.Items.STONE_BRICKS, net.minecraft.world.item.Items.CRACKED_STONE_BRICKS}, {net.minecraft.world.item.Items.CHERRY_LOG, net.minecraft.world.item.Items.DEEPSLATE_TILES, net.minecraft.world.item.Items.CALCITE},
                {net.minecraft.world.item.Items.CHERRY_LOG, net.minecraft.world.item.Items.DEEPSLATE_TILES, net.minecraft.world.item.Items.WHITE_TERRACOTTA}, {net.minecraft.world.item.Items.OAK_LOG, net.minecraft.world.item.Items.COBBLESTONE, net.minecraft.world.item.Items.CALCITE},
                {net.minecraft.world.item.Items.SPRUCE_LOG, net.minecraft.world.item.Items.DEEPSLATE_BRICKS, net.minecraft.world.item.Items.SPRUCE_PLANKS}, {net.minecraft.world.item.Items.JUNGLE_LOG, net.minecraft.world.item.Items.MUD_BRICKS, net.minecraft.world.item.Items.BAMBOO_PLANKS},
                {net.minecraft.world.item.Items.OAK_LOG, net.minecraft.world.item.Items.MOSSY_COBBLESTONE, net.minecraft.world.item.Items.OAK_PLANKS}, {net.minecraft.world.item.Items.DARK_OAK_LOG, net.minecraft.world.item.Items.BRICKS, net.minecraft.world.item.Items.WHITE_TERRACOTTA}};
        for (int n = 1; n <= 4; n++) for (int k = 0; k < 2; k++) if (body.inventory.countItem(all[kind][k]) < n * 64) i.put(all[kind][k], n * 64);
        i.put(all[kind][2], 64);
        if (kind > 0) i.put(all[kind][2], 128);
        i.put(net.minecraft.world.item.Items.DIRT, 64);
        i.put(net.minecraft.world.item.Items.GLASS, 24);
        i.put(net.minecraft.world.item.Items.COAL, 16);
        i.put(net.minecraft.world.item.Items.WHITE_WOOL, 6);
        i.put(net.minecraft.world.item.Items.WATER_BUCKET, 1);
        i.put(net.minecraft.world.item.Items.IRON_HOE, 1);
        i.put(net.minecraft.world.item.Items.WHEAT, 9);
        i.put(net.minecraft.world.item.Items.WHEAT_SEEDS, 48);
        i.put(net.minecraft.world.item.Items.CARROT, 32);
        i.put(net.minecraft.world.item.Items.BEETROOT_SEEDS, 32);
    }

    /** Four follower armours on stands before the camera; past the last: the seven of before, then two on the young (one with the enchantment shine). */
    /** Four stands a picture: the robes with the hood up and down, then the older armours of other series beside plain diamond armour. */
    private static final String[][] ROBE_STANDS = {{"lucifero", "lucifero!", "spade_war_coat", "julius_robe"}};
    private static final String[] ROBE_WORN = {"lucifero", "spade_war_coat"};

    /** The piece (0 helmet .. 3 boots) whose material has this worn layer, whatever the item is called; air if the set has none. */
    private static net.minecraft.world.item.Item robePiece(String layer, int piece) {
        for (net.minecraft.world.item.Item item : net.minecraft.core.registries.BuiltInRegistries.ITEM)
            if (item instanceof net.minecraft.world.item.ArmorItem a && a.getType().ordinal() == piece && a.getMaterial().value().layers().stream().anyMatch(l -> l.texture(false).getPath().endsWith("/" + layer + "_layer_1.png")
                    || l.texture(false).getPath().endsWith("/class_" + layer + "_layer_1.png"))) return item;
        return net.minecraft.world.item.Items.AIR;
    }

    private static void robeStands(Minecraft mc, Player p, int group) {
        java.util.List<String> run = new java.util.ArrayList<>(java.util.List.of("kill @e[tag=armourshot]", "kill @e[type=item]"));
        for (int k = 0; k < 4; k++) {
            String set = ROBE_STANDS[group][k].replace("!", "");
            StringBuilder worn = new StringBuilder();
            for (int i = 3; i >= 0; i--) worn.append(i < 3 ? "," : "").append(i == 0 && ROBE_STANDS[group][k].endsWith("!") || robePiece(set, i) == net.minecraft.world.item.Items.AIR ? "{}"
                    : "{id:\"" + net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(robePiece(set, i)) + "\",count:1}");
            run.add("summon armor_stand " + (5996.1 + k * 2.6) + " 100 6000 {Tags:[\"armourshot\"],Rotation:[20f,0f],ShowArms:1b,ArmorItems:[" + worn + "]}");
        }
        towerCmd(mc, p, run.toArray(new String[0]));
    }

    private static void armourStands(Minecraft mc, Player p, int group) {
        var all = com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.ALL;
        int groups = (all.size() + 3) / 4;
        java.util.List<String> sets = group < groups ? all.subList(group * 4, Math.min(all.size(), group * 4 + 4)).stream().map(com.newuniverse.nusmp.gachaarmour.FollowerArmourRules.Worn::set).toList()
                : group == groups ? java.util.List.of("cinder_regalia", "frost_hunter", "crimson_king", "fenrir_bindings") : java.util.List.of("follower_stonehide", "follower_dusk_acolyte", "follower_mistwalker", "bastion_plate");
        java.util.List<String> run = new java.util.ArrayList<>(java.util.List.of("kill @e[tag=armourshot]", "kill @e[type=item]"));
        for (int k = 0; k < sets.size(); k++) {
            StringBuilder worn = new StringBuilder();
            for (int i = 3; i >= 0; i--) worn.append(i < 3 ? "," : "").append("{id:\"anime_multiverse:").append(com.newuniverse.nusmp.gachaarmour.GachaArmourItems.pieceId(sets.get(k), i)).append("\",count:1")
                    .append(group > groups && k % 2 == 1 ? ",components:{\"minecraft:enchantment_glint_override\":true}" : "").append("}");
            run.add("summon armor_stand " + (5996.1 + k * 2.6) + " 100 6000 {Tags:[\"armourshot\"],Rotation:[20f,0f],ShowArms:1b,Small:" + (group > groups && k < 2 ? 1 : 0) + "b,ArmorItems:[" + worn + "]}");
        }
        towerCmd(mc, p, run.toArray(new String[0]));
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

    /** One class armour on the player (below 0: taken off again). */
    private static void worn(Minecraft mc, Player p, int set) {
        avatarScene(mc, p, sp -> {
            if (set >= 0) com.newuniverse.nusmp.classarmour.ClassArmourBoot.wear(sp, com.newuniverse.nusmp.classarmour.ClassArmourRules.SETS.get(set));
            else for (var slot : net.minecraft.world.entity.EquipmentSlot.values()) if (slot.isArmor()) sp.setItemSlot(slot, net.minecraft.world.item.ItemStack.EMPTY);
        });
    }

    /** Shoves the three on show along the way they face and up, and tips their heads. */
    private static void push(Minecraft mc, Player p, double along, double up, float pitch) {
        avatarScene(mc, p, sp -> {
            for (var i : SHOWN) {
                var body = com.newuniverse.nusmp.skill.avatarpath.AvatarPathService.body(sp.server, sp.getUUID(), i);
                if (body == null) continue;
                body.setNoAi(pitch != 0);                         // or it looks straight ahead again at once
                body.setXRot(pitch);
                body.setDeltaMovement(net.minecraft.world.phys.Vec3.directionFromRotation(0, body.getYRot()).scale(along).add(0, up, 0));
                body.hurtMarked = true;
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
                && !(mc.screen instanceof net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen) && !mc.screen.getClass().getPackageName().endsWith(".client.neworder") && !mc.screen.getClass().getPackageName().endsWith(".client.cloak") && !mc.screen.getClass().getPackageName().endsWith(".client.npcquest") && !mc.screen.getClass().getPackageName().endsWith(".client.ofa") && !(mc.screen instanceof com.newuniverse.nusmp.client.gacha.menu.GachaMenuScreen) && !(mc.screen instanceof com.newuniverse.nusmp.client.soulforge.ForgeMenuScreen) && !(mc.screen instanceof com.newuniverse.nusmp.client.nameless.hall.HallScreen)
                && !(mc.screen instanceof com.newuniverse.nusmp.client.wizard.TowerChoiceScreen)
                && !mc.screen.getClass().getPackageName().endsWith(".client.grimoire") && !LookShot.keeps(mc.screen) && !DragonBallShots.keepScreen) closeScreen(mc);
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
    private static boolean relicOld;
    /** The commit token [shot-crossbows]: the same scene with only the crossbows, held by stands and by the player, empty and loaded. */
    private static int staffFx;
    private static final boolean XBOWS = "crossbows".equals(System.getenv("CLIENTSHOT_SCENE"));
    private static final String[] XBOW_IDS = {"bianca", "bolt_thrower", "crossbow_of_swift_death", "dawnpiercer_crossbow", "hyperborean_crossbow", "needler", "warlute"};
    /** The commit token [shot-djinnarms]: the same scene with the 36 Djinn weapons, five a picture in the hands of stands, then each in first person. */
    private static final boolean DJINN_DARK = "djinndark".equals(System.getenv("CLIENTSHOT_SCENE"));      // [shot-djinndark]: the dark twins instead, then the icons of both in the inventory, new and old (the old need the add-on Classic Looks)
    private static final boolean DJINN_ARMS = DJINN_DARK || "djinnarms".equals(System.getenv("CLIENTSHOT_SCENE"));
    private static String[] djinnArms() { return java.util.stream.Stream.concat(java.util.Arrays.stream(com.newuniverse.nusmp.relics.djinn.Djinn.values()).map(d -> com.newuniverse.nusmp.relics.djinn.weapon.DjinnWeaponRules.itemPath(d, DJINN_DARK)), java.util.stream.Stream.of("djinn_weapon_belial_scythe" + (DJINN_DARK ? "_dark" : ""))).toArray(String[]::new); }
    private static final boolean SHIELDS = "shields".equals(System.getenv("CLIENTSHOT_SCENE"));          // commit token [shot-shields]: each shield in the off hand, lowered, raised, third person
    private static final boolean BOWS = "bows".equals(System.getenv("CLIENTSHOT_SCENE"));              // commit token [shot-bows]: each remade bow held, drawn, third person
    private static final boolean STAFFS = "staffs".equals(System.getenv("CLIENTSHOT_SCENE"));          // commit token [shot-staffs]: each remade staff held, first and third person
    private static final String LOADED = "[charged_projectiles=[{id:\"minecraft:arrow\"}]]";

    private static String usedName() { return (STAFFS ? "relics_staff_" : BOWS ? "relics_bow_" : SHIELDS ? "relics_shield_" : XBOWS ? "relics_xbow_" : "relics_used_") + RELIC_USED[relicPage].split("\\[")[0] + (XBOWS && RELIC_USED[relicPage].endsWith(LOADED) ? "_loaded" : ""); }

    private static final String[] RELIC_HELD = SHIELDS || BOWS || STAFFS ? new String[0] : DJINN_ARMS ? djinnArms() : XBOWS ? XBOW_IDS : new String[]{"vassal_book", "vassal_fan", "vassal_gauntlet", "viola_of_moonlit_spirits", "wisp_lantern", "written_consent", "zogratis_hourglass", "demon_destroyer_sword", "demon_dweller_sword", "licht_destroyer_sword", "licht_dweller_sword", "elsdocia", "spirit_of_zephyr", "spirit_of_boreas", "spirit_of_euros", "silver_eagles_galewing_bow", "magnas_soul_bat", "crimson_lions_flame_lance", "magic_emperors_black_halberd", "wizard_kings_vow", "apprentices_training_sword", "black_sword_greed", "legendary_sword", "vassal_claw", "vassal_gauntlet", "black_sword_greed_gauntlets", "vassal_book", "giant_jawblade", "noon_cleaver", "minotaur_kings_labrys", "hammer_of_thunderbolts", "mjolnir",
            "valkyrie_drill_lance", "leviathans_crown_trident", "staff_of_moonlight", "nekrathuls_pact_scythe", "efreetis_kusarigama", "thorn_princess_stiletto", "brooch_pin", "genin_academy_kunai", "ackerman_twin_blades", "requiem_stand_arrow",
            "vassal_whip", "rems_morning_star", "starlight_whip", "vassal_chain", "vassal_carriage", "beast_will_core", "core_ss_beast", "trophy_ban", "devil_contract", "windwheel_staff",
            "legendary_shield", "timekeepers_bulwark", "hylian_hero_shield", "aegis_of_the_abyss", "calamity_wave_aegis"};
    private static int swings;

    private static boolean hangs() {
        return !XBOWS && List.of("rems_morning_star", "vassal_chain", "vassal_whip", "starlight_whip", "anheteps_sunscourge").contains(RELIC_USED[relicPage]);      // the hanging ball and the lashes that bend
    }

    /** The first ones of RELIC_USED are only held: their powers would carry the player away. */
    private static final int LEAPS = 28;
    private static final String[] RELIC_USED = STAFFS ? new String[]{"apprentice_birch_wand", "black_sword_greed_staff", "cantors_cinderstaff", "catstaff", "dark_master_staff", "emberwake_staff", "hedge_wizards_oak_staff", "nameless_sceptre", "paradox",
            "staff_of_the_apprentice", "staff_of_the_magi", "stormcaller_staff", "wisp_staff"} : BOWS ? new String[]{"arashs_stella_bow", "black_sword_greed_bow", "divine_mercy", "embrasure", "legendary_bow", "nightfalls_reach", "starforged_aeon_bow", "the_dragons_spirit", "the_reaver", "thornmothers_briar_bow", "veilbow"} : SHIELDS ? new String[]{"aegis_of_the_abyss", "bastion_aegis", "black_sword_greed_shield", "calamity_wave_aegis", "celestial_support", "heros_shield", "hylian_hero_shield", "legendary_shield", "magebane_shield", "monolith_shield", "shishou_shield", "thunder_shield", "timekeepers_bulwark"} : DJINN_ARMS ? djinnArms() : XBOWS ? java.util.stream.Stream.of(XBOW_IDS).flatMap(i -> java.util.stream.Stream.of(i, i + LOADED)).toArray(String[]::new) : new String[]{"junglethorn_whip", "vassal_whip", "viper_whip", "anheteps_sunscourge", "brokenbond", "starlight_whip", "vassal_chain", "white_whip_of_welting", "stick_of_youth", "bone_lance", "deepwatch_harpoon", "direwolf_fang_spear", "elders_spear", "gae_bolg_heartseeker", "gungnir_the_unerring", "legendary_spear", "lizardman_scouts_spear", "rift_breaker", "valkarins_stormlance", "zephyrs_sigh", "rems_morning_star", "willbreaker", "aurora_tonic_tray", "axel_frontier_club", "club_of_rot", "demon_shovel", "lightworkers_scepter", "buster_sword", "vassal_book", "vassal_fan", "vassal_gauntlet", "viola_of_moonlit_spirits", "wisp_lantern", "written_consent", "spirit_of_boreas", "spirit_of_euros", "demon_destroyer_sword", "elsdocia", "silver_eagles_galewing_bow", "starforged_aeon_bow", "legendary_bow", "dawnpiercer_crossbow[charged_projectiles=[{id:\"minecraft:arrow\"}]]", "needler[charged_projectiles=[{id:\"minecraft:arrow\"}]]", "timekeepers_bulwark", "ea_sword_of_rupture", "zogratis_hourglass"};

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

    /** The player in the air inside the great tower that stands near, at a place measured from its anchor. */
    private static void towerView(Minecraft mc, net.minecraft.world.entity.player.Player p, double x, double y, double z, float yaw, float pitch) {
        onServer(mc, p, sp -> {
            var a = com.newuniverse.nusmp.wizard.tower.TowerSite.near(sp.serverLevel(), sp.blockPosition(), 260);
            if (a == null) { say("tower: none stands here"); return; }
            sp.getAbilities().flying = true; sp.onUpdateAbilities();
            sp.connection.teleport(a.getX() + x, a.getY() + y, a.getZ() + z, yaw, pitch);
        });
    }

    private static void entranceView(Minecraft mc, net.minecraft.world.entity.player.Player p, double x, double y, double z, float yaw, float pitch) {
        onServer(mc, p, sp -> {
            var a = com.newuniverse.nusmp.labyrinth.mega.entrance.EntranceSite.near(sp.serverLevel(), sp.blockPosition(), 260);
            if (a == null) { say("entrance: none stands here"); return; }
            sp.getAbilities().flying = true; sp.onUpdateAbilities();
            sp.connection.teleport(a.getX() + x, a.getY() + y, a.getZ() + z, yaw, pitch);
        });
    }

    private static int goalTries;

    private static final boolean DEEP = "monsters2".equals(System.getenv("CLIENTSHOT_SCENE"));
    private static final String[] MONSTERS = DEEP ? new String[]{"warcamp_orc", "marsh_lizardman", "oathless_knight", "censer_cultist", "runestone_golem", "lantern_bat"}
            : new String[]{"goblin_raider", "grave_guard", "swallower_slime", "bonemask_wolf", "stair_cutpurse", "hollow_knight"};

    /** A character two blocks ahead (made once) and their contract window. */
    private static void contractWindow(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        onServer(mc, p, sp -> {
            var level = sp.serverLevel();
            var there = level.getEntitiesOfClass(com.newuniverse.nusmp.arc.ArcNpcEntity.class, sp.getBoundingBox().inflate(8), n -> n.characterId().equals("asta"));
            var npc = there.isEmpty() ? com.newuniverse.nusmp.arc.ArcSpawner.spawnNpc(level, com.newuniverse.nusmp.arc.ArcRoster.byId("asta"), sp.position().add(0, 0, 3), 180) : there.get(0);
            if (npc == null) { say("npcquest: asta did not spawn"); return; }
            com.newuniverse.nusmp.npcquest.NpcContractService.open(sp, npc);
        });
    }

    /** One monster of the foundry on the bare floor, at an offset from its middle; {@code still} = it only stands there. */
    private static void monster(Minecraft mc, net.minecraft.world.entity.player.Player p, String id, double dx, double dz, float yaw, boolean still) {
        onServer(mc, p, sp -> {
            var d = com.newuniverse.nusmp.labyrinth.mega.foundry.FoundryData.roster().byId(id);
            var m = com.newuniverse.nusmp.labyrinth.mega.foundry.FoundryRegistry.MOB.get().create(sp.serverLevel());
            if (d == null || m == null) { say("monsters: no " + id); return; }
            m.moveTo(6400000.5 + dx, 65, 6400000.5 + dz, yaw, 0);
            m.yBodyRot = m.yHeadRot = yaw;
            m.setFoundry(d, 5);
            m.setNoAi(still);
            sp.serverLevel().addFreshEntity(m);
            if (!still) m.setTarget(sp);
        });
    }

    private static void monsterCam(Minecraft mc, net.minecraft.world.entity.player.Player p, double dx, double dz, float yaw, float pitch) {
        onServer(mc, p, sp -> sp.connection.teleport(6400000.5 + dx, 65, 6400000.5 + dz, yaw, pitch));
    }

    /** Scene 2000: the player on the landing of the first finished floor, looking at its sign, or in the middle of its biggest hall. */
    private static void goalRoom(Minecraft mc, net.minecraft.world.entity.player.Player p, boolean landing) {
        onServer(mc, p, sp -> {
            var level = com.newuniverse.nusmp.labyrinth.mega.MegaDungeon.level(sp.server);
            for (var s : com.newuniverse.nusmp.labyrinth.mega.MegaData.get(sp.server).sectors()) {
                if (level == null || !s.isFloor() || !com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator.playable(s)) continue;
                if (landing) {
                    var pad = com.newuniverse.nusmp.labyrinth.mega.gen.SectorGenerator.padOf(s);
                    if (pad == null) continue;
                    sp.teleportTo(level, pad.getX() + 0.5, pad.getY(), pad.getZ() + 0.5, 0, 25);
                    com.newuniverse.nusmp.labyrinth.mega.floors.FloorTracker.check(sp);
                    for (var c : net.minecraft.core.BlockPos.betweenClosed(pad.offset(-4, 0, -4), pad.offset(4, 0, 4))) if (level.getBlockState(c).is(net.minecraft.world.level.block.Blocks.WARPED_SIGN)) goalFace(sp, c);
                    return;
                }
                com.newuniverse.nusmp.labyrinth.mega.Room best = null;
                for (var r : s.rooms) if (r.kind == com.newuniverse.nusmp.labyrinth.mega.RoomKind.HALL && (best == null || goalArea(r) > goalArea(best))) best = r;
                if (best == null) { say("goals: no hall on floor " + s.firstFloor()); return; }
                say("goals: hall " + best.template);
                var c = best.center().atY(best.box.minY() + com.newuniverse.nusmp.labyrinth.mega.MegaGrid.FLOOR_ROW + 1);
                level.getChunk(c);
                net.minecraft.core.BlockPos at = null;
                for (var q : net.minecraft.core.BlockPos.withinManhattan(c, 9, 0, 9)) if (goalStand(level, q)) { at = q.immutable(); break; }
                if (at == null) { say("goals: nowhere to stand"); return; }
                sp.teleportTo(level, at.getX() + 0.5, at.getY(), at.getZ() + 0.5, 0, 25);
                sp.clearFire();
                return;
            }
        });
    }

    private static int goalArea(com.newuniverse.nusmp.labyrinth.mega.Room r) { return (r.box.maxX() - r.box.minX()) * (r.box.maxZ() - r.box.minZ()); }

    private static boolean goalStand(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos q) {
        return level.getBlockState(q).isAir() && level.getBlockState(q.above()).isAir() && level.getBlockState(q.below()).isFaceSturdy(level, q.below(), net.minecraft.core.Direction.UP);
    }

    private static void goalFace(net.minecraft.server.level.ServerPlayer sp, net.minecraft.core.BlockPos at) {
        sp.lookAt(net.minecraft.commands.arguments.EntityAnchorArgument.Anchor.EYES, net.minecraft.world.phys.Vec3.atCenterOf(at));
    }

    /** Six blocks away from the circle or the first crystal, or from where the player stands, looking back at it. */
    private static void goalLook(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        onServer(mc, p, sp -> {
            var level = sp.serverLevel();
            net.minecraft.core.BlockPos at = sp.blockPosition();
            var spots = com.newuniverse.nusmp.labyrinth.mega.lockdown.LockdownDirector.goalSpots(level, at);
            say("goals: spots " + spots);
            if (!spots.isEmpty()) at = spots.get(0);
            for (int[] d : new int[][] {{0, 6}, {0, -6}, {6, 0}, {-6, 0}, {0, 4}, {0, -4}, {4, 0}, {-4, 0}}) {
                var to = at.offset(d[0], 0, d[1]);
                if (!goalStand(level, to)) continue;
                sp.connection.teleport(to.getX() + 0.5, to.getY(), to.getZ() + 0.5, 0, 0);
                break;
            }
            goalFace(sp, at);
        });
    }

    /** The player flying over the puzzle floor of scene 1800, looking at its middle. */
    private static void puzzleView(Minecraft mc, net.minecraft.world.entity.player.Player p, double south, double up, float yaw, float pitch) {
        onServer(mc, p, sp -> {
            sp.getAbilities().flying = up > 0; sp.onUpdateAbilities();
            sp.connection.teleport(6400000.5, 65 + up, 6400000.5 + south, yaw, pitch);
        });
    }

    static void towerCmd(Minecraft mc, net.minecraft.world.entity.player.Player p, String... commands) {
        onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c); });
    }

    /** Scene [shot-paint]: step 0 sets the stage, 1..4 send one spell's effect; the picture of step n is taken when step n+1 starts. */
    private static void paint(net.minecraft.server.level.ServerPlayer sp, int n) {
        var level = sp.serverLevel(); var at = sp.position(); var to = at.add(0, 0, 6); var eye = sp.getEyePosition();
        var cmd = sp.createCommandSourceStack().withPermission(2).withSuppressedOutput();
        switch (n) {
            case 0 -> { for (String c : new String[]{"gamemode creative @s", "time set noon", "weather clear", "tp @s ~ ~ ~ 0 18", "summon armor_stand ~ ~ ~6", "summon armor_stand ~3.5 ~ ~5"}) sp.server.getCommands().performPrefixedCommand(cmd, c); }
            case 1 -> com.newuniverse.nusmp.vfx.VfxSpawn.look(level, com.newuniverse.nusmp.vfx.SpellLooks.BRUSH, com.newuniverse.nusmp.vfx.SpellLooks.CAST, com.newuniverse.nusmp.vfx.VfxShape.PAINT_TRAIL, null, eye, to.add(0, 1, 0), 0x3A7BFF, 40, 0.7f);
            case 2 -> {
                com.newuniverse.nusmp.vfx.VfxSpawn.look(level, com.newuniverse.nusmp.vfx.SpellLooks.SPRING, com.newuniverse.nusmp.vfx.SpellLooks.ZONE, com.newuniverse.nusmp.vfx.VfxShape.PAINT_SPLAT, null, to, to.add(0, 1, 0), 0x6A4AFF, 100, 3f);
                com.newuniverse.nusmp.vfx.VfxSpawn.look(level, com.newuniverse.nusmp.vfx.SpellLooks.BRUSH, com.newuniverse.nusmp.vfx.SpellLooks.ZONE, com.newuniverse.nusmp.vfx.VfxShape.PAINT_SPLAT, null, at.add(-3.5, 0, 5), at.add(-3.5, 1, 5), 0xFF5A3A, 100, 1.6f);
            }
            case 3 -> com.newuniverse.nusmp.vfx.VfxSpawn.look(level, com.newuniverse.nusmp.vfx.SpellLooks.CAMO, com.newuniverse.nusmp.vfx.SpellLooks.BURST, com.newuniverse.nusmp.vfx.VfxShape.PAINT_CAMO, sp, at, at, 0xE8F4FF, 300, 1f);
            case 4 -> com.newuniverse.nusmp.vfx.VfxSpawn.look(level, com.newuniverse.nusmp.vfx.SpellLooks.HEAT_ICE, com.newuniverse.nusmp.vfx.SpellLooks.CAST, com.newuniverse.nusmp.vfx.VfxShape.PAINTING_FX2, null, eye, to.add(0, 1, 0), 0x8AE6FF, 60, 1f);
            case 5 -> { sp.server.getCommands().performPrefixedCommand(cmd, "tp @s ~ ~ ~ 0 0"); art(sp, com.newuniverse.nusmp.vfx.SpellLooks.GIANT_ARM, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(0, 0, 6), at.add(0, 0, 10), 0xB0864A, 32, 1.8f); }
            case 6, 12 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.TEMPESTS, com.newuniverse.nusmp.vfx.SpellLooks.BURST, sp, at, at, 0xFF5A3A, 50, 1f);
            case 7, 11 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.GODS_GAME, com.newuniverse.nusmp.vfx.SpellLooks.BURST, sp, at, at, 0xFFC84A, 45, 1f);
            case 8 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.VALHALLA, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at, at.add(0, 0, 16), 0xFFC84A, 50, 2f);
            case 9, 10 -> {
                art(sp, com.newuniverse.nusmp.vfx.SpellLooks.QUINTET, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(0, 1, 0), at.add(0, 1, 9), 0xFFF6C8, 30, 1f);
                int[] cols = {0xFF5A3A, 0x4AA8FF, 0x7CF0B0, 0xB0864A, 0xFFE65A};
                if (n == 10) for (int k = 0; k < 5; k++) art(sp, com.newuniverse.nusmp.vfx.SpellLooks.QUINTET, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, eye.add(k - 2, -0.4, 0), at.add((k - 2) * 2.5, 1, 9), cols[k], 40, 0.8f);
            }
            // the legends: first as their painter sees them, then (18 on) as others do; 23, 25 and 27 show the one before a little later
            case 13 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.GROUNDSWELL, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at, at.add(0, 0, 13), 0xB0864A, 34, 1f);
            case 14, 29 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.LINDWORM, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at, at.add(0, 0, 14), com.newuniverse.nusmp.vfx.SpellLooks.aim(0, 14), 48, 1f);
            case 15 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.EARTH_GIANT, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(0, 0, 10), at.add(0, 0, 20), 0xB0864A, 80, 1f);
            case 16 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.TWILIGHT, com.newuniverse.nusmp.vfx.SpellLooks.ZONE, null, at, at.add(0, 1, 0), 0xFFC84A, 84, 6f);
            case 17 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.VOUIVRE, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at, at.add(0, 0, 14), com.newuniverse.nusmp.vfx.SpellLooks.aim(0, 30), 48, 1f);
            case 18 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.EARTH_GIANT, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(4, 0, 9), at.add(-6, 0, 9), 0xB0864A, 80, 1f);
            case 19 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.TWILIGHT, com.newuniverse.nusmp.vfx.SpellLooks.ZONE, null, at.add(3, 0, 19), at.add(3, 1, 19), 0xFFC84A, 84, 6f);
            case 20 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.SIRENS, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, eye, eye.add(0, 0, 13), 0x3A7BFF, 34, 1f);
            case 21 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.LINDWORM, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(8, 0, 11), at.add(-6, 0, 11), com.newuniverse.nusmp.vfx.SpellLooks.aim(0, 14), 48, 1f);
            case 22 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.VOUIVRE, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(-5, 0, 20), at.add(-5, 0, 6), com.newuniverse.nusmp.vfx.SpellLooks.aim(0, 30), 48, 1f);
            case 24 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.SIRENS, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, eye.add(7, 0, 9), eye.add(-6, 0, 9), 0x3A7BFF, 34, 1f);
            case 26 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.GROUNDSWELL, com.newuniverse.nusmp.vfx.SpellLooks.CAST, null, at.add(7, 0, 11), at.add(-6, 0, 11), 0xB0864A, 34, 1f);
            case 28 -> art(sp, com.newuniverse.nusmp.vfx.SpellLooks.VOUIVRE, com.newuniverse.nusmp.vfx.SpellLooks.BURST, null, at.add(0, 2, 7), at.add(0, 2, 7), 0xFFC84A, 22, 0.53f);
            default -> { }
        }
    }

    private static void art(net.minecraft.server.level.ServerPlayer sp, int look, int part, net.minecraft.world.entity.Entity follow, net.minecraft.world.phys.Vec3 from, net.minecraft.world.phys.Vec3 to, int color, int ticks, float power) {
        com.newuniverse.nusmp.vfx.VfxSpawn.look(sp.serverLevel(), look, part, com.newuniverse.nusmp.vfx.VfxShape.PAINT_BEAST, follow, from, to, color, ticks, power);
    }

    private static volatile int pickPage = 1;

    static void onServer(Minecraft mc, net.minecraft.world.entity.player.Player p, java.util.function.Consumer<net.minecraft.server.level.ServerPlayer> what) {
        var server = mc.getSingleplayerServer();
        if (server != null) server.execute(() -> { var sp = server.getPlayerList().getPlayer(p.getUUID()); if (sp != null) what.accept(sp); });
    }

    /** What the Black Cat does in the tail scene; null = the scene is off. */
    private static String tailMove;

    private static void tailCommands(Minecraft mc, Player p, String... commands) {
        onServer(mc, p, sp -> { for (String c : commands) sp.server.getCommands().performPrefixedCommand(sp.createCommandSourceStack().withPermission(2), c); });
    }

    /** A camera three blocks beside (or behind) the player, and the movement itself: with another camera the keys do not move the player. */
    private static void tailCamera(Minecraft mc, Player p) {
        if ("run".equals(tailMove)) { p.setSprinting(true); p.setYRot(0); p.setDeltaMovement(0, p.getDeltaMovement().y, 0.28); }
        if ("turn".equals(tailMove)) { p.setYRot(p.getYRot() + 25); p.setYHeadRot(p.getYRot()); p.setYBodyRot(p.getYRot()); }
        if (tailMove.startsWith("swim")) { p.setSprinting(true); p.setSwimming(true); p.setPose(net.minecraft.world.entity.Pose.SWIMMING); p.setDeltaMovement(0, 0, 0.18); }
        if (tailMove.startsWith("crawl")) p.setDeltaMovement(0, p.getDeltaMovement().y, 0.1);
        if (tailMove.startsWith("glide") || "dive".equals(tailMove)) {
            boolean dive = "dive".equals(tailMove);
            if (!p.isFallFlying()) { p.startFallFlying(); onServer(mc, p, sp -> sp.startFallFlying()); }
            p.setXRot(dive ? 60 : 5);
            p.setDeltaMovement(0, dive ? -0.9 : -0.1, dive ? 0.5 : 0.9);
        }
        mc.options.keyShift.setDown("sneak".equals(tailMove));
        boolean back = tailMove.endsWith("back") || "turn".equals(tailMove), flat = p.isFallFlying() || p.isVisuallySwimming();
        var cam = new net.minecraft.world.entity.decoration.ArmorStand(mc.level, p.getX() - (back ? 0 : flat ? 3.6 : 3), p.getY() - (flat ? 1.3 : 0.6), p.getZ() - (back ? 3 : flat ? -0.4 : 0.4));
        cam.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.NIGHT_VISION, 600));                 // to see under water
        mc.gui.getChat().clearMessages(false);
        cam.setYRot(back ? 0 : -90);
        cam.yRotO = cam.getYRot();
        cam.setYHeadRot(cam.getYRot());
        cam.yHeadRotO = cam.yBodyRot = cam.yBodyRotO = cam.getYRot();
        var v = p.getDeltaMovement();
        cam.setDeltaMovement(v);
        cam.xo = cam.xOld = cam.getX() - (p.getX() - p.xo); cam.yo = cam.yOld = cam.getY() - (p.getY() - p.yo); cam.zo = cam.zOld = cam.getZ() - (p.getZ() - p.zo);
        mc.setCameraEntity(cam);
    }

    /** A rule of New Order pressed and held for its full second. */
    private static String screenName(Minecraft mc) { return mc.screen == null ? "nothing" : mc.screen.getClass().getSimpleName(); }

    /** The first ability (mode 0), pressed on the server as the skill key does it. */
    private static void wheelByAbility(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        onServer(mc, p, sp -> {
            for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getLearnedSkills())
                if (i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill skill) skill.onPressed(i, sp, 0, 0);
        });
    }

    private static void speak(Minecraft mc, net.minecraft.world.entity.player.Player p, String rule) {
        onServer(mc, p, sp -> {
            int mode = com.newuniverse.nusmp.skill.neworder.OrderRules.Rule.valueOf(rule).ordinal() + 1;
            for (var i : io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getLearnedSkills())
                if (i.getSkill() instanceof com.newuniverse.nusmp.skill.NewOrderSkill skill) { skill.onPressed(i, sp, 0, mode); skill.onHeld(i, sp, 20, mode); i.markDirty(); say("neworder: spoke " + rule); }
        });
    }

    /** Presses a mode of Black Thunder on the server, by the skill itself. */
    private static void thunder(Minecraft mc, net.minecraft.world.entity.player.Player p, int mode) {
        onServer(mc, p, sp -> {
            var i = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp).getSkill(com.newuniverse.nusmp.skill.BlackCatSkills.BLACK_THUNDER.getId()).orElse(null);
            say("blackcat: mode " + mode + (i == null ? ": the player does NOT have the skill" : " pressed"));
            if (i != null) com.newuniverse.nusmp.blackcat.BlackCatAwakening.press(sp, i, mode);
        });
    }

    /** One moment of the race skills, on the server, by the real skill; only the dodge is shown without its one-in-ten luck. */
    private static void catShot(Minecraft mc, net.minecraft.world.entity.player.Player p, String what) {
        onServer(mc, p, sp -> {
            var cmd = sp.createCommandSourceStack().withPermission(2);
            var foe = sp.serverLevel().getEntitiesOfClass(net.minecraft.world.entity.monster.Husk.class, sp.getBoundingBox().inflate(8)).stream().findFirst().orElse(null);
            var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp);
            var i = skills.getSkill((what.equals("roar") ? com.newuniverse.nusmp.skill.BlackCatSkills.CELESTIAL_ROAR : com.newuniverse.nusmp.skill.BlackCatSkills.SHADOW_PROWL).getId()).orElse(null);
            com.newuniverse.nusmp.blackcat.BlackCat.readyForShot(sp);
            switch (what) {
                case "foe" -> {
                    sp.server.getCommands().performPrefixedCommand(cmd, "kill @e[tag=shot]");
                    sp.server.getCommands().performPrefixedCommand(cmd, "summon minecraft:husk ~ ~ ~2.6 {NoAI:1b,Silent:1b,Rotation:[180f,0f],Tags:[\"shot\"],attributes:[{id:\"minecraft:generic.max_health\",base:1000}],Health:1000f}");
                }
                case "mark" -> {
                    if (foe == null) { say("blackcat: no foe"); return; }
                    for (int n = 0; n < 6; n++) { float hp = foe.getHealth(); foe.invulnerableTime = 0; foe.hurt(sp.damageSources().playerAttack(sp), 10); say("blackcat: hit " + (n + 1) + " of 10 did " + (hp - foe.getHealth())); }
                }
                case "reflex" -> sp.server.getCommands().performPrefixedCommand(cmd, "blackcat reflex @s");
                default -> { say("blackcat: " + what + (i == null ? ": the player does NOT have the skill" : " pressed")); if (i != null) i.getSkill().onPressed(i, sp, 0, 0); }
            }
        });
    }

    /** Tensura's own page of one skill type with a race skill picked. */
    static void skillPage(Minecraft mc, io.github.manasmods.tensura.ability.skill.Skill.SkillType type, String id) {
        var s = new io.github.manasmods.tensura.client.screen.AbilitySelectionScreen(io.github.manasmods.tensura.client.screen.AbilityCategoriesScreen.AbilityType.SKILL, type, null);
        mc.setScreen(s);
        io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(mc.player).getLearnedSkills().stream().filter(a -> a.getSkillId().getPath().equals(id)).findFirst()   // the page fills its own list only when it draws
                .ifPresentOrElse(a -> s.selectedAbility = a, () -> say("blackcat: the client does not know " + id));
    }

    /** The numbers the owner had on screen, in the new small or the old large Shinso display. */
    private static void shinsoNumbers(boolean compact) {
        com.newuniverse.nusmp.client.multiverse.MultiverseClientConfig.COMPACT_SHINSO.set(compact);
        com.newuniverse.nusmp.client.shishou.ShishouClientState.onSync(new com.newuniverse.nusmp.shishou.ShishouNet.Sync(7, 348, 348, 0, 0, 0, 40));
        com.newuniverse.nusmp.shishou.system.SystemNet.clientHud.accept(new com.newuniverse.nusmp.shishou.system.SystemNet.Hud(1, 5, 10000, false, 60, 0, 0));
    }

    /** A zombie that stands still 3 blocks ahead, then the skill key held for {@code held} ticks. */
    private static void smash(Minecraft mc, net.minecraft.world.entity.player.Player p, int held) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var cmd = sp.createCommandSourceStack().withPermission(2);
            sp.server.getCommands().performPrefixedCommand(cmd, "kill @e[type=zombie]");
            sp.server.getCommands().performPrefixedCommand(cmd, "execute at @s rotated ~ 0 run summon zombie ^ ^ ^3 {NoAI:1b,PersistenceRequired:1b}");
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.setCoolDown(0, 0);
            skill.onPressed(i, sp, 0, 0);
            if (held > 0) skill.onHeld(i, sp, held, 0);
            skill.onRelease(i, sp, held, 0, 0);
            i.markDirty();
            say("ofa: smash held " + held);
        });
    }

    /** Float: a tap (held 0, hover) or a hold (dash). */
    private static void floatPart(Minecraft mc, net.minecraft.world.entity.player.Player p, int held) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.setCoolDown(0, 2);
            skill.onPressed(i, sp, 0, 2);
            if (held > 0) skill.onHeld(i, sp, held, 2);
            skill.onRelease(i, sp, held, 0, 2);
            i.markDirty();
            say("ofa: float held " + held + " flying " + sp.getAbilities().flying);
        });
    }

    /** Danger Sense on, then a live zombie 4 blocks ahead. */
    private static void sense(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.getOrCreateTag().putBoolean("OfaSense", true);
            i.markDirty();
            sp.getAbilities().flying = false;
            sp.onUpdateAbilities();
            var cmd = sp.server.getCommands();
            var src = sp.createCommandSourceStack().withPermission(4).withSuppressedOutput();
            sp.setXRot(10);
            cmd.performPrefixedCommand(src, "execute at @s rotated ~ 0 run summon zombie ^4 ^ ^1 {NoAI:1b,ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",count:1}]}");
        });
    }

    /** A real mob attack from that zombie: with Danger Sense on it is dodged and the bolt shows. */
    private static void hit(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        onServer(mc, p, sp -> {
            var near = sp.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, sp.getBoundingBox().inflate(16));
            if (near.isEmpty()) { say("ofa: sense no zombie"); return; }
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            var src = sp.damageSources().mobAttack(near.getFirst());
            say("ofa: sense state on " + (i != null && i.getOrCreateTag().getBoolean("OfaSense")) + " toggled " + (i != null && i.isToggled()) + " inv " + sp.getAbilities().invulnerable + " immune " + sp.isInvulnerableTo(src) + " time " + sp.invulnerableTime + " effects " + sp.getActiveEffects());
            java.util.function.Consumer<net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent> spy = e -> say("ofa: sense event canceled " + e.isCanceled() + " amount " + e.getAmount() + " by " + e.getSource().getEntity());
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(net.neoforged.bus.api.EventPriority.LOWEST, true, net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent.class, spy);
            say("ofa: sense flags entity " + sp.isInvulnerable() + " dimension " + sp.isChangingDimension());
            sp.setInvulnerable(false);                                      // the screenshot player is left immune; a real player is not
            sp.hasChangedDimension();
            say("ofa: sense immune now " + sp.isInvulnerableTo(src));
            sp.invulnerableTime = 0;
            boolean hurt = sp.hurt(sp.damageSources().mobAttack(near.getFirst()), 4);
            net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(spy);
            say("ofa: sense hit hurt " + hurt + " health " + sp.getHealth() + " dodge rest " + sp.getPersistentData().getLong("nusmp_ofa_dodge") + " mode " + sp.gameMode.getGameModeForPlayer());
        });
    }

    /** Smokescreen: a tap (held 0) or Full Blast. */
    private static void smoke(Minecraft mc, net.minecraft.world.entity.player.Player p, int held) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.setCoolDown(0, 4);
            skill.onPressed(i, sp, 0, 4);
            if (held > 0) skill.onHeld(i, sp, held, 4);
            skill.onRelease(i, sp, held, 0, 4);
            i.markDirty();
            var zombies = sp.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, sp.getBoundingBox().inflate(16));
            say("ofa: smoke held " + held + " zombies " + zombies.size() + " blind " + zombies.stream().filter(z -> z.hasEffect(net.minecraft.world.effect.MobEffects.BLINDNESS)).count());
        });
    }

    /** Eight real crouches. */
    private static void faJin(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            for (int n = 0; n < 8; n++) {
                sp.setShiftKeyDown(true);
                com.newuniverse.nusmp.skill.OfaFaJin.tick(sp);
                sp.setShiftKeyDown(false);
                com.newuniverse.nusmp.skill.OfaFaJin.tick(sp);
            }
            say("ofa: fajin charge " + sp.getPersistentData().getInt("nusmp_ofa_fajin"));
        });
    }

    /** Gearshift: {@code taps} gears up, then a hold of {@code held} ticks on a still zombie. */
    private static void gear(Minecraft mc, net.minecraft.world.entity.player.Player p, int taps, int held) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            var cmd = sp.getServer().getCommands();
            var src = sp.createCommandSourceStack().withPermission(4).withSuppressedOutput();
            if (held > 0) {
                cmd.performPrefixedCommand(src, "kill @e[type=zombie]");
                sp.setYRot(0); sp.setXRot(5);
                cmd.performPrefixedCommand(src, "execute at @s rotated ~ 0 run summon zombie ^ ^ ^7 {NoAI:1b,ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",count:1}]}");
            }
            for (int n = 0; n < Math.max(1, taps); n++) {
                i.setCoolDown(0, 6);
                if (held > 0) break;
                skill.onPressed(i, sp, 0, 6);
                skill.onRelease(i, sp, 0, 0, 6);
            }
            if (held > 0) {
                skill.onPressed(i, sp, 0, 6);
                skill.onHeld(i, sp, held, 6);
                skill.onRelease(i, sp, held, 0, 6);
            }
            i.markDirty();
            var z = sp.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, sp.getBoundingBox().inflate(16));
            say("ofa: gear " + sp.getPersistentData().getInt("nusmp_ofa_gear") + " held " + held + " slowed " + z.stream().filter(o -> o.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN)).count());
        });
    }

    /** Evolve, then Overdrive or Deku Overlay. */
    private static void evolve(Minecraft mc, net.minecraft.world.entity.player.Player p, String what) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(sp);
            var cmd = sp.getServer().getCommands();
            var src = sp.createCommandSourceStack().withPermission(4).withSuppressedOutput();
            cmd.performPrefixedCommand(src, "kill @e[type=zombie]");
            sp.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);
            if (skills.getSkill(com.newuniverse.nusmp.skill.NUSkills.ONE_FOR_ALL_PLUS_ULTRA.getId()).isEmpty()) {
                skills.learnSkill(com.newuniverse.nusmp.skill.NUSkills.ONE_FOR_ALL_PLUS_ULTRA.get().createDefaultInstance(), net.minecraft.network.chat.Component.empty());
                skills.forgetSkill(com.newuniverse.nusmp.skill.NUSkills.ONE_FOR_ALL.getId());
            }
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.setCoolDown(0, 1);
            i.setCoolDown(0, 6);
            sp.setShiftKeyDown(true);
            if (what.equals("drive")) {
                for (int n = 0; n < 16; n++) {
                    sp.setShiftKeyDown(true);
                    com.newuniverse.nusmp.skill.OfaFaJin.tick(sp);
                    sp.setShiftKeyDown(false);
                    com.newuniverse.nusmp.skill.OfaFaJin.tick(sp);
                }
                sp.setShiftKeyDown(true);
                skill.onPressed(i, sp, 0, 6);
                skill.onHeld(i, sp, 12, 6);
            } else {
                skill.onPressed(i, sp, 0, 1);
                skill.onHeld(i, sp, 12, 1);
                cmd.performPrefixedCommand(src, "execute at @s rotated ~ 0 run summon zombie ^ ^ ^5 {NoAI:1b,ArmorItems:[{},{},{},{id:\"minecraft:iron_helmet\",count:1}]}");
            }
            sp.setShiftKeyDown(false);
            i.markDirty();
            say("ofa: evolved " + what + " gear " + sp.getPersistentData().getInt("nusmp_ofa_gear") + " overlay " + sp.getPersistentData().contains("nusmp_ofa_overlay") + " drive " + sp.getPersistentData().contains("nusmp_ofa_drive"));
        });
    }

    /** A still zombie 8 blocks ahead. */
    private static void whipFoe(Minecraft mc, net.minecraft.world.entity.player.Player p) {
        p.setXRot(5);
        onServer(mc, p, sp -> {
            var cmd = sp.createCommandSourceStack().withPermission(2);
            sp.server.getCommands().performPrefixedCommand(cmd, "kill @e[type=zombie]");
            sp.setXRot(5);
            sp.server.getCommands().performPrefixedCommand(cmd, "execute at @s rotated ~ 0 run summon zombie ^ ^ ^8 {NoAI:1b,PersistenceRequired:1b}");
        });
    }

    /** Blackwhip: a tap (pull), or sneak and press (hold). */
    private static void whip(Minecraft mc, net.minecraft.world.entity.player.Player p, boolean hold) {
        mc.gui.clear();
        mc.gui.getChat().clearMessages(false);
        mc.getToasts().clear();
        onServer(mc, p, sp -> {
            var i = com.newuniverse.nusmp.skill.OneForAllSkill.of(sp);
            if (i == null) return;
            var skill = (com.newuniverse.nusmp.skill.OneForAllSkill) i.getSkill();
            i.setCoolDown(0, 1);
            sp.setShiftKeyDown(hold);
            skill.onPressed(i, sp, 0, 1);
            if (!hold) skill.onRelease(i, sp, 0, 0, 1);
            sp.setShiftKeyDown(false);
            i.markDirty();
            var seen = new StringBuilder();
            for (var z : sp.level().getEntitiesOfClass(net.minecraft.world.entity.monster.Zombie.class, sp.getBoundingBox().inflate(48)))
                seen.append(String.format(" [dz %.1f %.1f %.1f hp %.0f]", z.getX() - sp.getX(), z.getY() - sp.getY(), z.getZ() - sp.getZ(), z.getHealth()));
            say("ofa: whip " + (hold ? "hold" : "pull") + " yaw " + (int) sp.getYRot() + " pitch " + (int) sp.getXRot() + " held " + sp.getPersistentData().getInt("nusmp_ofa_hold")
                    + " grace " + sp.getPersistentData().contains(com.newuniverse.nusmp.skill.OfaWhip.GRACE) + " zombies" + seen);
        });
    }

    static void shot(Minecraft mc, String name) {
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
