package com.newuniverse.nusmp.ultimate;

import com.newuniverse.nusmp.avatar.cast.AvatarSkillList;
import com.newuniverse.nusmp.book.BookPage;
import com.newuniverse.nusmp.blackclover.Kingdom;
import com.newuniverse.nusmp.book.GrimoireBook;
import com.newuniverse.nusmp.charset.CharacterSets;
import com.newuniverse.nusmp.mana.Heritage;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.skill.NUSkills;
import com.newuniverse.nusmp.ultimate.UltimateRules.Cancel;
import com.newuniverse.nusmp.vfx.VfxShape;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import io.github.manasmods.tensura.storage.TensuraStorages;
import io.github.manasmods.tensura.util.EnergyHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.neoforged.neoforge.common.util.FakePlayer;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Why: nothing here can be played by its author, so the real game proves what can be proved without a person (the CI server smoke test runs these; key prefix {@code magic.ultimate}).
 * <ul>
 *   <li>{@code magic.ultimate.rules}: the table is sound; every Ultimate is the LAST family page of its real book, has a handler, a name, a lang text and real effect shapes and potion effects; the gate is closed for a
 *       fresh player in every way it is asked (the verdict, the page, the grimoire's own cast, the Avatar's list); the bounds hold (worst-case packets, targets, damage, cooldown).</li>
 *   <li>{@code magic.ultimate.cast}: with stand-in players: one tracked entry per caster, the global cap, the movement hold and its removal, every cancel reason (nothing spent, a lockout), the release (the whole magicule is
 *       taken, the cooldown set, at most 24 foes hit, an ally / a creative player / the caster / a far mob untouched, the debuffs applied) and a clean end.</li>
 *   <li>{@code magic.ultimate.anim}: every kingdom animation clip is in the shipped animation file with the shape the client needs; a cast of a stand-in with each kingdom's heritage (and with none, falling back to
 *       the grimoire cover) chooses that kingdom's clips and the grimoire's own follow-up play of the page clip keeps them; the setting off and a caster without a kingdom give the old Mana Zone loop.</li>
 *   <li>{@code magic.ultimate.charbook}: a grimoire bound to a character shows the Ultimate of its own book (setting on), hides the Ultimate of every other book, and the plain / basic / file-less grimoires show all.</li>
 * </ul>
 */
public final class UltimateSelfTests {
    private UltimateSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("magic.ultimate.rules", UltimateSelfTests::rules);
        SelfTests.register("magic.ultimate.cast", UltimateSelfTests::cast);
        SelfTests.register("magic.ultimate.anim", UltimateSelfTests::anim);
        SelfTests.register("magic.ultimate.sealcrush", UltimateSelfTests::sealCrush);
        SelfTests.register("magic.ultimate.charbook", UltimateSelfTests::charBook);
        SelfTests.register("magic.ultimate.art", UltimateSelfTests::art);
    }

    private static GrimoireBook book(String path) {
        for (var h : NUSkills.BOOKS) if (h.getId().getPath().equals(path)) return h.get();
        return null;
    }

    private static Set<String> langKeys() {
        Set<String> keys = new HashSet<>();
        try (InputStream in = UltimateSelfTests.class.getResourceAsStream("/assets/anime_multiverse/lang/en_us.json")) {
            if (in != null) {
                var o = com.google.gson.JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
                for (var e : o.entrySet()) keys.add(e.getKey());
            }
        } catch (Exception ignored) {
            // an unreadable lang file shows up below as a missing key
        }
        return keys;
    }

    private static Result rules(MinecraftServer server) {
        List<String> problems = UltimateRegistry.problems();
        if (!problems.isEmpty()) return Result.fail("the table: " + problems.get(0));
        if (!UltimateConfig.enabled()) return Result.fail("ultimate.enabled does not default to true");
        if (UltimateRegistry.all().size() < 8) return Result.fail("only " + UltimateRegistry.all().size() + " Ultimates are registered");
        Set<String> lang = langKeys();
        ServerLevel level = server.overworld();
        FakePlayer p = SelfTests.player(level, "ultimate_rules", 8.5, 120, 8.5);
        int packets = 0;
        for (UltimateDef d : UltimateRegistry.all()) {
            GrimoireBook b = book(d.bookPath());
            if (b == null) return Result.fail(d.id() + ": " + d.bookPath() + " is not a registered book");
            List<BookPage> pages = b.pages();
            int fam = b.familyCount();
            BookPage last = b.page(fam - 1);
            if (last == null || !last.id().equals(d.id())) return Result.fail(d.bookPath() + ": the last family page is " + (last == null ? "none" : last.id()) + ", not " + d.id());
            if (UltimatePages.extraCount(d.bookPath()) != 1) return Result.fail(d.bookPath() + ": extraCount is not 1");
            if (last.cast() == null) return Result.fail(d.id() + " has no handler");
            if (last.costPercent() != 0 || last.cooldown() != 0) return Result.fail(d.id() + ": the page must cost nothing in the grimoire flow (the manager charges the whole mana at the release)");
            for (BookPage pg : pages.subList(0, fam - 1)) if (pg.id().equals(d.id())) return Result.fail(d.id() + " appears twice in " + d.bookPath());
            if (fam > 64) return Result.fail(d.bookPath() + " has " + fam + " family pages, over the 64 the unlock mask holds");
            if (!lang.contains(d.langKey())) return Result.fail("no lang text " + d.langKey() + " (merge tools/lang/ultimate.json)");
            for (String sh : new String[]{d.chargeShape(), d.burstShape(), d.echoShape()}) {
                try { VfxShape.valueOf(sh); } catch (IllegalArgumentException x) { return Result.fail(d.id() + ": missing VfxShape " + sh); }
                if (sh.startsWith("TIME_")) return Result.fail(d.id() + ": the Time Magic effects are not to be reused");
            }
            for (UltimateDef.Debuff db : d.debuffs())
                if (BuiltInRegistries.MOB_EFFECT.getOptional(ResourceLocation.parse(db.effect())).isEmpty()) return Result.fail(d.id() + ": unknown potion effect " + db.effect());
            // closed for a fresh player in every way it can be asked
            ManasSkillInstance inst = b.createDefaultInstance();
            if (UltimateManager.verdict(p, b, inst).open()) return Result.fail("a fresh player passes the gate of " + d.id());
            if (UltimatePages.block(b, last, p, inst) == null) return Result.fail(d.id() + ": the page is not blocked for a fresh player");
            if (b.usable(inst, p, fam - 1)) return Result.fail(d.id() + " is usable for a fresh player");
            if (UltimateManager.begin(b, inst, p, fam - 1, d)) return Result.fail(d.id() + " began a wind-up for a fresh player");
            if (UltimateManager.casting(p) || UltimateManager.activeCount() != 0) return Result.fail("a refused cast left an entry");
            if (AvatarSkillList.allowedPage(d.id(), 0.0)) return Result.fail("the Avatar's cast list allows " + d.id());
            packets = Math.max(packets, UltimateRules.packetsFor(UltimateRules.windupTicks(d.windupTicks(), 1.0)));
            if (UltimateRules.pulseRaw(d.damage(), 2.0, 0, 0.0, d.radius()) > UltimateRules.MAX_RAW) return Result.fail(d.id() + ": a pulse can go over the raw damage clamp");
        }
        if (packets > UltimateRules.MAX_EFFECT_PACKETS) return Result.fail("a cast can send " + packets + " effect packets, over " + UltimateRules.MAX_EFFECT_PACKETS);
        if (UltimateGate.passes(1.0, UltimateGate.Progress.NONE)) return Result.fail("a player with nothing passes the gate");
        if (!UltimateGate.passes(1.0, new UltimateGate.Progress(1.0, 14, 1_000_000, false))) return Result.fail("a player at the top of the ladder is refused");
        if (UltimateRules.cooldownTicks(1) < UltimateRules.MIN_COOLDOWN_TICKS) return Result.fail("the cooldown can be configured under its floor");
        return Result.ok(UltimateRegistry.all().size() + " Ultimates, each the last family page of its book, with handler, lang text, shapes and potion effects; closed for a fresh player in 6 ways; worst case "
                + packets + " effect packets per cast, " + UltimateRules.MAX_TARGETS + " targets x " + UltimateRules.PULSES + " pulses");
    }

    private static Result anim(MinecraftServer server) {
        if (!UltimateConfig.kingdomAnimations()) return Result.fail("ultimate.kingdomAnimations does not default to true");
        // the clips of every kingdom are in the shipped animation file with the shape the client needs
        com.google.gson.JsonObject all;
        try (InputStream in = UltimateSelfTests.class.getResourceAsStream("/assets/anime_multiverse/animations/player/cast.animation.json")) {
            if (in == null) return Result.fail("cast.animation.json is not in the jar");
            all = com.google.gson.JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("animations");
        } catch (Exception e) {
            return Result.fail("cast.animation.json is unreadable: " + e);
        }
        Set<String> bones = Set.of("body", "head", "left_arm", "right_arm", "left_leg", "right_leg");
        for (Kingdom k : Kingdom.values()) {
            UltimateAnim.Clips c = UltimateAnim.forKingdom(k);
            if (c == UltimateAnim.DEFAULT) return Result.fail(k + " has no kingdom animation");
            if (UltimateAnim.choose(false, k) != UltimateAnim.DEFAULT) return Result.fail("the setting off does not restore the old loop for " + k);
            for (String id : new String[]{c.start(), c.loop(), c.release()}) {
                if (!all.has(id)) return Result.fail("clip " + id + " is not in the animation file");
                com.google.gson.JsonObject clip = all.getAsJsonObject(id);
                if (!clip.has("animation_length") || clip.get("animation_length").getAsDouble() <= 0.4) return Result.fail(id + " has no sane length");
                for (var b : clip.getAsJsonObject("bones").entrySet()) if (!bones.contains(b.getKey())) return Result.fail(id + " drives the unknown bone " + b.getKey());
            }
            if (!all.getAsJsonObject(c.start()).get("loop").getAsBoolean() || !all.getAsJsonObject(c.loop()).get("loop").getAsBoolean() || all.getAsJsonObject(c.release()).get("loop").getAsBoolean())
                return Result.fail(k + ": the loop flags are wrong (start and loop loop, the release does not)");
        }
        for (String old : new String[]{"cast_mana_zone", "cast_signature", "cast_fail"}) if (!all.has(old)) return Result.fail("the old clip " + old + " is gone");

        // a cast of a stand-in chooses the clips of ITS kingdom, and the grimoire's own follow-up play of the page clip keeps them
        ServerLevel level = server.overworld();
        UltimateManager.clearAll();
        UltimateDef def = UltimateRegistry.byId("ultimate_fire");
        GrimoireBook fire = book(def.bookPath());
        ManasSkillInstance inst = fire.createDefaultInstance();
        FakePlayer p = SelfTests.standIn(level, "ultimate_anim", 8.5, 120, 104.5);
        try {
            for (Kingdom k : Kingdom.values()) {
                Heritage.set(p, k, null);
                if (!UltimateManager.startForTest(p, def, fire, inst, 100)) return Result.fail("the test cast did not start for " + k);
                UltimateAnim.Clips c = UltimateManager.clipsOf(p);
                if (c == null || !c.equals(UltimateAnim.forKingdom(k))) return Result.fail(k + ": the cast chose " + c);
                if (!UltimateManager.pageClip(p, def.id(), "cast_mana_zone").equals(c.start())) return Result.fail(k + ": the page's own clip replaced the wind-up pose");
                if (!UltimateManager.pageClip(p, "mana_strike", "cast_thrust").equals("cast_thrust")) return Result.fail("another page's clip was changed");
                UltimateManager.cancel(p, Cancel.ADMIN);
                if (UltimateManager.clipsOf(p) != null) return Result.fail("the entry outlived the cancel");
                if (!UltimateManager.pageClip(p, def.id(), "cast_mana_zone").equals("cast_mana_zone")) return Result.fail("a clip was replaced without a cast");
            }
            // no heritage: the kingdom of the grimoire cover, else the old loop
            Heritage.set(p, null, null);
            Kingdom viaCover = UltimateAnim.resolveKingdom(null, GrimoireBook.cover(inst) == null ? null : GrimoireBook.cover(inst).kingdom);
            if (!UltimateManager.startForTest(p, def, fire, inst, 100)) return Result.fail("the test cast did not start without a kingdom");
            if (!UltimateManager.clipsOf(p).equals(UltimateAnim.forKingdom(viaCover))) return Result.fail("without a heritage the cast did not follow the cover (" + viaCover + "): " + UltimateManager.clipsOf(p));
            UltimateManager.cancel(p, Cancel.ADMIN);
            if (UltimateManager.startForTest(p, def, fire, null, 100) && !UltimateManager.clipsOf(p).equals(UltimateAnim.DEFAULT)) return Result.fail("a caster with no kingdom and no grimoire did not get the old loop");
            return Result.ok(Kingdom.values().length + " kingdoms x 3 clips in the file with real bones and loop flags, each cast chooses its kingdom's clips (heritage, then cover, then the old loop), the page's own play keeps them, setting off = old loop");
        } finally {
            Heritage.set(p, null, null);
            UltimateManager.clearAll();
            UltimatePlayer.setLockUntil(p, 0);
        }
    }

    private static Result charBook(MinecraftServer server) {
        if (!CharacterSets.enabled()) return Result.ok("character spell sets are off on this server: nothing to check");
        if (!UltimateConfig.showInCharacterGrimoires()) return Result.ok("ultimate.showInCharacterGrimoires is off on this server: the old rule applies, nothing to check");
        int own = 0, other = 0;
        for (UltimateDef d : UltimateRegistry.all()) {
            GrimoireBook b = book(d.bookPath());
            if (b == null) return Result.fail(d.id() + ": " + d.bookPath() + " is not a registered book");
            int m = b.familyCount() - 1;
            if (!b.page(m).id().equals(d.id())) return Result.fail(d.id() + " is not the last family page of " + d.bookPath());
            ManasSkillInstance inst = b.createDefaultInstance();
            for (String canon : new String[]{"", "floga"}) {
                inst.getOrCreateTag().putString("Canon", canon);
                if (CharacterSets.hidden(inst, m)) return Result.fail(d.id() + " is hidden for the grimoire of '" + canon + "' (the plain grimoire and a character without a file show it)");
            }
            for (var set : CharacterSets.registry().all()) {
                inst.getOrCreateTag().putString("Canon", set.canon());
                boolean owns = CharacterSets.registry().ownsBook(set.canon(), d.bookPath());
                if (CharacterSets.hidden(inst, m) == owns) return Result.fail(set.canon() + ": " + d.id() + (owns ? " is hidden in the grimoire of its own attribute" : " is shown in a grimoire of another attribute"));
                if (owns) own++; else other++;
                if (CharacterSets.hidden(inst, 0)) return Result.fail("mode 0 was hidden");
            }
        }
        return Result.ok(own + " own-attribute checks shown, " + other + " other-attribute checks hidden, over " + UltimateRegistry.all().size() + " Ultimates and " + CharacterSets.registry().all().size() + " character grimoires; plain and file-less grimoires show all");
    }

    /** The crushing Grand Seal of Ages: it locks on the foe in front, hurts and shrinks what is near that foe (not near the caster), ends a nearly dead one, spares a boss, and gives every size back. */
    /** The pages send their effects tagged for their own drawings (spell_arts.txt): one ordinary page, one Ultimate with its lead and its end when it breaks off, and one without a line, which must go on as ever. */
    private static Result art(MinecraftServer server) {
        ServerLevel level = server.overworld();
        UltimateManager.clearAll();
        FakePlayer p = SelfTests.standIn(level, "ultimate_art", 8.5, 120, 168.5);
        List<com.newuniverse.nusmp.vfx.VfxPayload> heard = new ArrayList<>();
        com.newuniverse.nusmp.vfx.VfxSpawn.heard = heard::add;
        try {
            GrimoireBook ice = book("book_ice"), fire = book("book_fire");
            for (int m = 0; m < ice.pages().size(); m++)
                if (ice.page(m).id().equals("blizzard_crown")) ice.page(m).cast().cast(ice, ice.createDefaultInstance(), p, m);
            if (heard.stream().noneMatch(v -> tagged(v, "blizzard_crown"))) return Result.fail("Blizzard Crown sent " + heard.size() + " effects and none is tagged with its line");

            UltimateDef coffin = UltimateRegistry.byId("ultimate_ice");
            var row = com.newuniverse.nusmp.vfx.SpellArts.ROWS.stream().filter(r -> r.page().equals("ultimate_ice")).findFirst().orElse(null);
            if (row == null) return Result.fail("Ultimate Ice has no line in spell_arts.txt");
            heard.clear();
            if (!UltimateManager.startForTest(p, coffin, ice, ice.createDefaultInstance(), 100)) return Result.fail("the test cast did not start");
            UltimateManager.forceRelease(p);
            if (heard.stream().noneMatch(v -> v.shapeType() == com.newuniverse.nusmp.vfx.VfxShape.ICE_FX3) || heard.stream().anyMatch(v -> row.uses()[v.shape()] != null && !tagged(v, "ultimate_ice"))) return Result.fail("the release of Ultimate Ice is not tagged");
            if (heard.stream().filter(v -> tagged(v, "ultimate_ice") && v.shapeType() == com.newuniverse.nusmp.vfx.VfxShape.PAINT_TRAIL).count() != row.more().size()) return Result.fail("the drawing of Ultimate Ice was not sent once");
            heard.clear();
            UltimateManager.clearAll();
            if (heard.size() != 1 || !com.newuniverse.nusmp.vfx.SpellArts.stops(heard.get(0).seed())) return Result.fail("a cast that broke off did not end its drawing: " + heard.size() + " effects");

            heard.clear();
            UltimateManager.startForTest(p, UltimateRegistry.byId("ultimate_fire"), fire, fire.createDefaultInstance(), 100);
            UltimateManager.forceRelease(p);
            UltimateManager.forcePulses(p);
            boolean lined = com.newuniverse.nusmp.vfx.SpellArts.of("book_fire", "ultimate_fire", 0) != null;
            if (heard.size() < 5 || !lined && heard.stream().anyMatch(v -> com.newuniverse.nusmp.vfx.SpellArts.row(v.seed()) != null)) return Result.fail("Ultimate Fire, which has no line, sent " + heard.size() + " effects or tagged ones");
            heard.clear();
            for (String page : new String[]{"seal", "grand_seal"}) com.newuniverse.nusmp.vfx.SpellArts.during(com.newuniverse.nusmp.vfx.SpellArts.of("book_sealing", page, 0), () -> { com.newuniverse.nusmp.vfx.VfxSpawn.body(p, 0xFFE8C26A, 100); return true; });
            if (heard.size() != 1 || heard.get(0).followEntity() != p.getId() || heard.get(0).duration() != 100 || com.newuniverse.nusmp.vfx.SpellLooks.part(heard.get(0).seed()) != com.newuniverse.nusmp.vfx.SpellLooks.MARK_BODY) return Result.fail("Seal must mark its target once and Grand Seal nobody: " + heard);
            heard.clear();
            com.newuniverse.nusmp.vfx.SpellArts.during(com.newuniverse.nusmp.vfx.SpellArts.of("book_spike", "spike_jab", 0), () -> {
                com.newuniverse.nusmp.vfx.VfxSpawn.sendFollowing(level, com.newuniverse.nusmp.vfx.VfxShape.SPIKE_FX1, p, p.getEyePosition(), 0, 22, 1);
                com.newuniverse.nusmp.vfx.VfxSpawn.send(level, com.newuniverse.nusmp.vfx.VfxShape.SPIKE_FX1, p.getEyePosition(), p.getEyePosition().add(9, 0, 0), 0, 14, 1);
                return true;
            });
            if (heard.size() != 2 || com.newuniverse.nusmp.vfx.SpellLooks.part(heard.get(0).seed()) != com.newuniverse.nusmp.vfx.SpellLooks.HIDE || com.newuniverse.nusmp.vfx.SpellLooks.part(heard.get(1).seed()) != com.newuniverse.nusmp.vfx.SpellLooks.CAST)
                return Result.fail("Spike Jab must hide its cast circle and draw its thrust: " + heard);
            return Result.ok("a page and an Ultimate send their effects tagged, the drawing goes out once and ends with a broken cast, a page without a line sends what it always did");
        } finally {
            com.newuniverse.nusmp.vfx.VfxSpawn.heard = null;
            UltimateManager.clearAll();
            UltimatePlayer.setCooldownUntil(p, 0);
            UltimatePlayer.setLockUntil(p, 0);
        }
    }

    private static boolean tagged(com.newuniverse.nusmp.vfx.VfxPayload v, String page) {
        var row = com.newuniverse.nusmp.vfx.SpellArts.row(v.seed());
        return row != null && row.page().equals(page);
    }

    private static Result sealCrush(MinecraftServer server) {
        if (!UltimateConfig.sealingCrush()) return Result.fail("ultimate.sealingCrush does not default to true");
        ServerLevel level = server.overworld();
        UltimateManager.clearAll();
        UltimateDef def = UltimateRegistry.byId(SealCrushRules.PAGE);
        GrimoireBook sealing = book(def.bookPath());
        FakePlayer p = SelfTests.standIn(level, "ultimate_seal", 8.5, 120, 136.5);
        p.setYRot(-90f);        // looks along +x
        p.setYHeadRot(-90f);
        p.setXRot(0f);
        double x = p.getX(), y = p.getY(), z = p.getZ();
        // the foe in front, one beside it, one nearly dead beside it, a boss-sized one beside it, one next to the caster
        double[][] at = {{x + 10, 0, 100}, {x + 10, 2, 100}, {x + 10, -2, 100}, {x + 12, 0, 2000}, {x, 3, 100}};
        List<Pig> pigs = new ArrayList<>();
        try {
            for (double[] a : at) {
                Pig g = EntityType.PIG.create(level);
                if (g == null) return Result.fail("could not create a test pig");
                g.getAttribute(Attributes.MAX_HEALTH).setBaseValue(a[2]);
                g.setHealth((float) a[2]);
                g.setNoAi(true);
                g.setNoGravity(true);
                g.moveTo(a[0], y + 0.8, z + a[1]);
                level.addFreshEntity(g);
                pigs.add(g);
            }
            pigs.get(2).setHealth(5f);
            pigs.get(3).setHealth(300f);
            if (!UltimateManager.startForTest(p, def, sealing, sealing.createDefaultInstance(), 100)) return Result.fail("the test cast did not start");
            var s = UltimateManager.session(p);
            if (s.crush == null || s.crush.target != pigs.get(0)) return Result.fail("the seal did not lock on the foe in front: " + (s.crush == null ? "no crush" : s.crush.target));
            UltimateManager.forceRelease(p);
            List<net.minecraft.world.entity.LivingEntity> held = s.crush.held(p, s.radius);
            if (held.size() != 4 || held.contains(pigs.get(4))) return Result.fail("the cube caught " + held.size() + " foes, not the 4 near the target");
            s.crush.press(p, pigs.get(1), 0);
            double small = pigs.get(1).getAttributeValue(Attributes.SCALE);
            if (Math.abs(small - 0.8) > 1e-6) return Result.fail("after the first crush the size is " + small);
            UltimateManager.forcePulses(p);
            if (pigs.get(0).getHealth() >= 100f || pigs.get(1).getHealth() >= 100f) return Result.fail("a caught foe was not hurt");
            if (pigs.get(2).isAlive()) return Result.fail("a foe under 20 percent health survived the last crush");
            if (!pigs.get(3).isAlive()) return Result.fail("the finish killed a boss");
            if (pigs.get(4).getHealth() < 100f) return Result.fail("a foe beside the caster was hurt: the seal must close round the target");
            for (Pig g : pigs) if (g.isAlive() && Math.abs(g.getAttributeValue(Attributes.SCALE) - 1.0) > 1e-6) return Result.fail("a foe kept the size " + g.getAttributeValue(Attributes.SCALE));
            return Result.ok("locks on the foe in front, 4 caught, shrunk and hurt, the nearly dead one ended, the boss spared, the one beside the caster untouched, every size given back");
        } finally {
            for (Pig g : pigs) g.discard();
            UltimateManager.clearAll();
            UltimatePlayer.setCooldownUntil(p, 0);
            UltimatePlayer.setLockUntil(p, 0);
        }
    }

    private static Result cast(MinecraftServer server) {
        ServerLevel level = server.overworld();
        UltimateManager.clearAll();
        UltimateDef def = UltimateRegistry.byId("ultimate_fire");
        GrimoireBook fire = book(def.bookPath());
        ManasSkillInstance inst = fire.createDefaultInstance();
        FakePlayer a = SelfTests.standIn(level, "ultimate_a", 8.5, 120, 8.5), b = SelfTests.standIn(level, "ultimate_b", 8.5, 120, 40.5), c = SelfTests.standIn(level, "ultimate_c", 8.5, 120, 72.5);
        int before = UltimateManager.activeCount(), canceled = 0;

        // one tracked entry per caster, the global cap, the movement hold
        long cd0 = UltimatePlayer.cooldownUntil(a);
        if (!UltimateManager.startForTest(a, def, fire, inst, 100)) return Result.fail("the test cast did not start");
        if (UltimateManager.startForTest(a, def, fire, inst, 100)) return Result.fail("a second cast started for the same caster");
        int cap = UltimateConfig.maxSimultaneous();
        int started = 1;
        FakePlayer[] others = {b, c};
        for (FakePlayer o : others) if (UltimateManager.startForTest(o, def, fire, inst, 100)) started++;
        if (UltimateManager.activeCount() != before + Math.min(cap, started)) return Result.fail("the global cap " + cap + " did not hold: " + UltimateManager.activeCount() + " casts for " + started + " starts");
        if (started > cap) return Result.fail(started + " casts started with a cap of " + cap);
        var speed = a.getAttribute(Attributes.MOVEMENT_SPEED);
        if (!speed.hasModifier(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ultimate_lock_speed"))) return Result.fail("the caster is not held in place during the wind-up");

        // every cancel reason: the hold is taken off, the entry is gone, a lockout is set (not for a server stop)
        for (Cancel why : new Cancel[]{Cancel.DEATH, Cancel.DIMENSION, Cancel.DAMAGE, Cancel.SEALED, Cancel.SNEAK, Cancel.LOW_MANA, Cancel.LOGOUT}) {
            if (!UltimateManager.casting(a) && !UltimateManager.startForTest(a, def, fire, inst, 100)) return Result.fail("could not restart a cast for " + why);
            UltimateManager.cancel(a, why);
            canceled++;
            if (UltimateManager.casting(a)) return Result.fail("the entry outlived the cancel " + why);
            if (speed.hasModifier(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ultimate_lock_speed"))) return Result.fail("the movement hold outlived the cancel " + why);
            if (a.getAttribute(Attributes.JUMP_STRENGTH).hasModifier(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ultimate_lock_jump"))) return Result.fail("the jump hold outlived the cancel " + why);
            if (UltimatePlayer.lockUntil(a) <= level.getGameTime()) return Result.fail("no lockout after " + why);
            if (UltimatePlayer.cooldownUntil(a) != cd0) return Result.fail("a cancelled cast started the long cooldown (" + why + ")");
        }
        UltimateManager.cancel(b, Cancel.ADMIN);
        UltimateManager.cancel(c, Cancel.ADMIN);
        if (UltimateManager.activeCount() != before) return Result.fail("entries left over: " + (UltimateManager.activeCount() - before));
        UltimatePlayer.setLockUntil(a, 0);

        // the release: the whole magicule, the cooldown, the foes hit and the others not
        var ex = TensuraStorages.getExistenceFrom(a);
        boolean mana = ex != null;
        if (mana) {
            ex.setMagicule(EnergyHelper.getMaxMagicule(a));
            ex.markDirty();
        }
        double cx = a.getX(), cy = a.getY(), cz = a.getZ();
        List<Pig> pigs = new ArrayList<>();
        Pig near = null, far = null;
        int crowd = UltimateRules.MAX_TARGETS + 8;
        for (int i = 0; i < crowd + 2; i++) {
            Pig z = EntityType.PIG.create(level);
            if (z == null) return Result.fail("could not create a test pig");
            z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(2000.0);
            z.setHealth(2000f);
            z.setNoAi(true);
            z.setRemainingFireTicks(0);
            z.moveTo(cx + 2 + (i % 5) * 0.4, cy, cz + (i / 5) * 0.3);
            level.addFreshEntity(z);
            pigs.add(z);
        }
        near = pigs.get(0);
        far = pigs.get(pigs.size() - 1);
        far.moveTo(cx + 80, cy, cz);        // far outside any radius
        FakePlayer creative = SelfTests.standIn(level, "ultimate_creative", cx - 2, cy, cz);
        creative.setGameMode(net.minecraft.world.level.GameType.CREATIVE);
        float creativeHealth = creative.getHealth();
        try {
            if (!UltimateManager.startForTest(a, def, fire, inst, 100)) return Result.fail("the release test cast did not start");
            UltimateManager.forceRelease(a);
            var s = UltimateManager.session(a);
            if (s == null || !s.released) return Result.fail("the release did not happen");
            if (mana && ex.getMagicule() > 1e-6 && !a.isCreative()) return Result.fail("the release left " + ex.getMagicule() + " magicule: it must take ALL of it");
            if (UltimatePlayer.cooldownUntil(a) < a.level().getGameTime() + UltimateRules.MIN_COOLDOWN_TICKS) return Result.fail("the cooldown after a release is under the minimum");
            float selfHealth = a.getHealth();      // after the mana law's blackout (the price of burning it all), before the pulses
            UltimateManager.forcePulses(a);
            int hit = 0, burning = 0, slowed = 0;
            for (Pig z : pigs) {
                if (z == far) continue;
                if (z.getHealth() < 2000f) hit++;
                if (z.getRemainingFireTicks() > 0) burning++;
                if (z.hasEffect(MobEffects.MOVEMENT_SLOWDOWN)) slowed++;
            }
            if (hit == 0) return Result.fail("no foe was hurt by the release");
            if (hit > UltimateRules.MAX_TARGETS) return Result.fail(hit + " foes were hurt, over the " + UltimateRules.MAX_TARGETS + " target cap");
            if (burning == 0 || slowed == 0) return Result.fail("the debuffs did not reach the foes (burning " + burning + ", slowed " + slowed + ")");
            if (far.getHealth() < 2000f) return Result.fail("a mob far outside the radius was hurt");
            if (creative.getHealth() < creativeHealth) return Result.fail("a creative player was hurt");
            if (a.getHealth() < selfHealth) return Result.fail("the caster was hurt by their own Ultimate");
            if (UltimateManager.casting(a) || UltimateManager.activeCount() != before) return Result.fail("the entry outlived the last pulse");
            if (speed.hasModifier(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "ultimate_lock_speed"))) return Result.fail("the movement hold outlived the release");
            // the cooldown refuses a second cast at once (the gate refuses it first for a stand-in: both are a refusal with nothing started)
            if (UltimateManager.begin(fire, inst, a, 0, def) || UltimateManager.casting(a)) return Result.fail("a second Ultimate began during the cooldown");
            return Result.ok("one entry per caster, cap " + cap + ", hold on and off, " + canceled + " cancel reasons clean, release took all magicule" + (mana ? "" : " (stand-in has no magicule data: that check skipped)")
                    + ", " + hit + " of " + (crowd + 1) + " near mobs hit (cap " + UltimateRules.MAX_TARGETS + "), burning " + burning + ", slowed " + slowed + ", far mob / creative player / caster untouched");
        } finally {
            for (Pig z : pigs) z.discard();
            UltimateManager.clearAll();
            UltimatePlayer.setCooldownUntil(a, 0);
            UltimatePlayer.setLockUntil(a, 0);
        }
    }
}
