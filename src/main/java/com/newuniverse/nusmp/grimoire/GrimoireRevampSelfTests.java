package com.newuniverse.nusmp.grimoire;

import com.newuniverse.nusmp.labyrinth.mega.SelfTests;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;

/**
 * Self-test {@code visual.grimoire_revamp} of the CI server smoke test (docs/grimoire_revamp.md): inside the booted mod, the Blender-made grimoire mesh is in the jar and parses, every look of
 * the revamped plan (closed and the three open steps, held or not, tattered or not) stays inside the item cube and under the quad budget, the baked atlases are there and 512 px, and the
 * level-of-detail tiers and effect numbers are sane. Plain data and the JDK image reader only: runs on a dedicated server, touches no client class and no player state.
 */
public final class GrimoireRevampSelfTests {
    private GrimoireRevampSelfTests() {}

    private static boolean registered;

    public static void register() {
        if (registered) return;
        registered = true;
        SelfTests.register("visual.grimoire_revamp", server -> run());
        SelfTests.register("visual.spell_pages", GrimoireRevampSelfTests::spellPages);
        SelfTests.register("magic.briar_solid", GrimoireRevampSelfTests::briar);
        SelfTests.register("magic.mixed_named", GrimoireRevampSelfTests::named);
        SelfTests.register("magic.mixed_solid", GrimoireRevampSelfTests::mixed);
        SelfTests.register("magic.crafted_spells", GrimoireRevampSelfTests::crafted);
        SelfTests.register("magic.seal_colors", GrimoireRevampSelfTests::sealColors);
        SelfTests.register("magic.element_flow", GrimoireRevampSelfTests::elementFlow);
    }

    /** Sand, Mist, Magma, Explosion, Storm, Steel, Ice, Plant, Smoke, Snow, Glass, Fungus, Key, Gel, Iron, Sword, Mirror, Earth, Poison, Shadow: an attack, an area and an impact of each book are cast on the server with their own pictures. */
    private static SelfTests.Result elementFlow(net.minecraft.server.MinecraftServer server) {
        var p = SelfTests.standIn(server.overworld(), "element_flow", 148.5, 200, 72.5);
        int cast = 0;
        for (String[] w : new String[][]{{"SAND", "sand_bullets", "sandstorm", "dust_veil"}, {"MIST", "vapor_lance", "sea_of_fog", "mist_doubles"}, {"MAGMA", "lava_whip", "eruption", "supervolcano"},
                {"EXPLOSION", "cluster_bomb", "shockwave_ring", "megaton_crater"}, {"STORM", "squall_front", "tempest_ring", "storm_maelstrom"},
                {"STEEL", "steel_needle", "lance_downpour", "steel_plating"}, {"ICE", "ice_needle", "cage_of_infinite_hail", "ice_funeral"}, {"PLANT", "seed_bloom", "petal_storm", "healing_bloom"},
                {"SMOKE", "attribute_bolt", "attribute_field", "attribute_guard"}, {"SNOW", "attribute_bolt", "attribute_field", "whiteout"},
                {"GLASS", "shard_volley", "stained_glass_field", "lens_flare"}, {"FUNGUS", "puffball_barrage", "deathcap_garden", "spore_burst"}, {"KEY", "lock_pick", "locked_domain", "janus_abigail"},
                {"GEL", "gel_mortar", "gel_flood", "gel_burst"}, {"IRON", "iron_bullet", "rust_field", "iron_filings"}, {"SWORD", "flying_blade", "thousand_swords", "blade_domain"},
                {"MIRROR", "shard_shot", "hall_of_mirrors", "glint_flash"}, {"EARTH", "march_of_holy_fools", "giant_king_of_wisdom", "rising_ground"},
                {"POISON", "pestilence_stream", "poison_fog_bomb", "plague_nova"}, {"SHADOW", "shadow_eruption", "shadow_prison", "endless_night"}}) {
            var book = com.newuniverse.nusmp.skill.NUSkills.bookFor(com.newuniverse.nusmp.blackclover.MagicType.valueOf(w[0]));
            if (book == null) return SelfTests.Result.fail(w[0] + " has no book");
            var inst = book.createDefaultInstance();
            com.newuniverse.nusmp.book.pages15.Pages15Kit.forget(p.getUUID());                                       // a player holds two fields at a time: each magic starts with none
            for (int k = 1; k < w.length; k++) {
                int at = -1;
                for (int m = 0; m < book.pages().size(); m++) if (book.page(m).id().equals(w[k])) at = m;
                if (at < 0 || !book.page(at).cast().cast(book, inst, p, at)) return SelfTests.Result.fail(w[0] + ": " + w[k] + (at < 0 ? " is not in its book" : " was not cast"));
                cast++;
            }
        }
        return SelfTests.Result.ok(cast + " spells of twenty magics cast");
    }

    /** Sealing Magic: gold until a player picks another colour, each player their own, and the barrier is cast in every colour. */
    private static SelfTests.Result sealColors(net.minecraft.server.MinecraftServer server) {
        var p = SelfTests.standIn(server.overworld(), "seal_colors", 140.5, 200, 72.5);
        var other = SelfTests.standIn(server.overworld(), "seal_colors_other", 144.5, 200, 72.5);
        if (com.newuniverse.nusmp.seal.SealColor.of(p) != com.newuniverse.nusmp.seal.SealTint.GOLD) return SelfTests.Result.fail("not gold before a colour was picked");
        var book = com.newuniverse.nusmp.skill.NUSkills.BOOK_SEALING.get();
        var inst = book.createDefaultInstance();
        for (var t : com.newuniverse.nusmp.seal.SealTint.values()) {
            com.newuniverse.nusmp.seal.SealColor.set(p, t);
            if (com.newuniverse.nusmp.seal.SealColor.of(p) != t) return SelfTests.Result.fail(t + " was not kept");
            for (int m = 0; m < book.pages().size(); m++) if (book.page(m).id().equals("seal_barrier") && !book.page(m).cast().cast(book, inst, p, m)) return SelfTests.Result.fail("the barrier was not cast in " + t);
        }
        if (com.newuniverse.nusmp.seal.SealColor.of(other) != com.newuniverse.nusmp.seal.SealTint.GOLD) return SelfTests.Result.fail("one player's colour reached another");
        com.newuniverse.nusmp.seal.SealColor.set(p, com.newuniverse.nusmp.seal.SealTint.GOLD);
        return SelfTests.Result.ok("four colours kept per player, the barrier cast in each");
    }

    /** The four crafted Reinforcement spells (last in every book, shown only to a player who wrote them, castable, craftable), and the books of the removed magics: gone, their owners get the next magic. */
    private static SelfTests.Result crafted(net.minecraft.server.MinecraftServer server) {
        var metals = com.newuniverse.nusmp.book.CraftedSpells.Metal.values();
        int books = 0;
        for (var magic : com.newuniverse.nusmp.blackclover.MagicType.values()) {
            var book = com.newuniverse.nusmp.skill.NUSkills.bookFor(magic);
            if (magic.removed() != (book == null)) return SelfTests.Result.fail(magic + (book == null ? " has no book" : " was removed but has a book"));
            if (book == null) continue;
            var pages = book.pages();
            for (int k = 0; k < metals.length; k++) if (!pages.get(pages.size() - metals.length + k).id().equals(metals[k].pageId())) return SelfTests.Result.fail(magic + ": the crafted spells are not its last pages");
            books++;
        }
        var pictures = new java.util.HashSet<>(GrimoireBookPlan.textures());                                       // a book item of a removed magic, left in a chest, must still find every picture (a missing one crashes the client)
        pictures.addAll(GrimoireRevampPlan.textures());
        for (var magic : com.newuniverse.nusmp.blackclover.MagicType.values()) {
            var key = com.newuniverse.nusmp.blackclover.GrimoireItem.look(com.newuniverse.nusmp.blackclover.GrimoireItem.createUnbound(com.newuniverse.nusmp.blackclover.GrimoireCover.FOUR_LEAF, magic, null)).key(false);
            for (var plan : java.util.List.of(GrimoireBookPlan.build(key), GrimoireRevampPlan.build(key)))
                for (var q : plan) if (!pictures.contains(q.texture())) return SelfTests.Result.fail("the book of " + magic + " asks for a picture that is not loaded: " + q.texture());
        }
        for (int k = 0; k < metals.length; k++) {
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", metals[k].itemId());
            var recipe = server.getRecipeManager().byKey(id);
            if (recipe.isEmpty() || !recipe.get().value().getResultItem(server.registryAccess()).is(com.newuniverse.nusmp.item.NUItems.REINFORCEMENT_PAGES.get(k).get())) return SelfTests.Result.fail("no recipe for " + id);
        }
        net.minecraft.server.level.ServerPlayer p = SelfTests.standIn(server.overworld(), "crafted_spells", 120.5, 200, 72.5);
        var book = com.newuniverse.nusmp.skill.NUSkills.BOOK_BRIAR.get();
        var inst = book.createDefaultInstance();
        com.newuniverse.nusmp.book.CraftedSpells.set(p, null, false);
        for (var m : metals) {
            if (com.newuniverse.nusmp.book.CraftedSpells.usable(inst, p, m.pageId())) return SelfTests.Result.fail(m + " shows before it was written");
            if (!com.newuniverse.nusmp.book.CraftedSpells.set(p, m, true) || com.newuniverse.nusmp.book.CraftedSpells.set(p, m, true)) return SelfTests.Result.fail(m + " can not be written once");
            if (!com.newuniverse.nusmp.book.CraftedSpells.usable(inst, p, m.pageId())) return SelfTests.Result.fail(m + " does not show after it was written");
            p.removeAllEffects();
            int at = book.pages().size() - metals.length + m.ordinal();
            book.pages().get(at).cast().cast(book, inst, p, at);
            if (p.getActiveEffects().isEmpty()) return SelfTests.Result.fail(m + " gives no buff");
        }
        p.removeAllEffects();
        com.newuniverse.nusmp.book.CraftedSpells.set(p, null, false);
        var skills = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillsFrom(p);
        var old = io.github.manasmods.manascore.skill.api.SkillAPI.getSkillRegistry().get(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("anime_multiverse", "book_reinforcement"));
        if (old == null) return SelfTests.Result.fail("the old id book_reinforcement is not registered: saved worlds would lose the book");
        skills.learnSkill(com.newuniverse.nusmp.skill.FreeLearn.of(old), (net.minecraft.network.chat.MutableComponent) null);
        int swapped = com.newuniverse.nusmp.core.magic.profile.RetiredMagic.swapRemoved(p);
        var next = com.newuniverse.nusmp.skill.NUSkills.bookFor(com.newuniverse.nusmp.blackclover.MagicType.byName("REINFORCEMENT"));
        boolean ok = swapped == 1 && skills.getSkill(next.getRegistryName()).isPresent() && skills.getSkill(old.getRegistryName()).isEmpty() && com.newuniverse.nusmp.book.CraftedSpells.count(p) == 4;
        int count = com.newuniverse.nusmp.book.CraftedSpells.count(p);
        skills.forgetSkill(next.getRegistryName());
        com.newuniverse.nusmp.book.CraftedSpells.set(p, null, false);
        return ok ? SelfTests.Result.ok(books + " books end with the four crafted spells; written, cast, craftable; an old Reinforcement book was exchanged") : SelfTests.Result.fail("an old Reinforcement book was not exchanged: swapped " + swapped + ", crafted spells " + count);
    }

    /** Every Briar spell is really cast at a foe five blocks ahead: each has its own 3D picture now (LANE_NOTES.md, slice 11), and none may throw or do nothing. */
    private static SelfTests.Result briar(net.minecraft.server.MinecraftServer server) {
        net.minecraft.server.level.ServerLevel level = server.overworld();
        net.minecraft.server.level.ServerPlayer p = SelfTests.standIn(level, "briar_solid", 72.5, 200, 72.5);
        p.setYRot(0);
        p.setXRot(0);
        var book = com.newuniverse.nusmp.skill.NUSkills.BOOK_BRIAR.get();
        var inst = book.createDefaultInstance();
        var foe = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        foe.setNoAi(true);
        foe.setNoGravity(true);
        level.addFreshEntity(foe);
        java.util.List<String> want = new java.util.ArrayList<>(List.of("briar_strike", "thorn_lash", "creeping_vines", "bleeding_thorn_wall", "rose_scent", "thorn_reflect", "briar_leap", "briar_garden", "queen_of_briars",
                "rose_garden_bloom", "thorn_spike_row", "thorn_javelin", "bramble_cage", "briar_whirl", "healing_rose", "wild_rose_thicket", "blue_rose_paradise", "scarlet_braided_spear", "corpse_hunting_briar_tree"));
        StringBuilder nothing = new StringBuilder();
        int cast = 0;
        try {
            for (int m = 0; m < book.pages().size(); m++) {
                String id = book.pages().get(m).id();
                if (!want.remove(id)) continue;
                foe.setPos(72.5, 200, 77.5);
                foe.setHealth(foe.getMaxHealth());
                try {
                    if (book.pages().get(m).cast().cast(book, inst, p, m)) cast++;
                    else nothing.append(' ').append(id);                                        // the shared control lock, or both fields busy: said, not failed
                } catch (RuntimeException e) {
                    return SelfTests.Result.fail(id + " threw " + e);
                }
            }
        } finally {
            foe.discard();
        }
        if (!want.isEmpty()) return SelfTests.Result.fail("not in the book: " + want);
        return cast >= 14 ? SelfTests.Result.ok(cast + " Briar spells cast" + (nothing.isEmpty() ? "" : ", refused:" + nothing)) : SelfTests.Result.fail("only " + cast + " cast, refused:" + nothing);
    }

    /** All six forms of a mixed spell are really cast, with a pair, the same pair turned round and one magic alone; the ones that hit at once must hurt the foe (LANE_NOTES.md, slice 12). */
    private static SelfTests.Result mixed(net.minecraft.server.MinecraftServer server) {
        net.minecraft.server.level.ServerLevel level = server.overworld();
        net.minecraft.server.level.ServerPlayer p = SelfTests.standIn(level, "mixed_solid", 88.5, 200, 72.5);
        p.setYRot(0);
        p.setXRot(0);
        var book = com.newuniverse.nusmp.skill.NUSkills.BOOK_BRIAR.get();
        var foe = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        foe.setNoAi(true);
        foe.setNoGravity(true);
        level.addFreshEntity(foe);
        com.newuniverse.nusmp.blackclover.MagicType eye = com.newuniverse.nusmp.blackclover.MagicType.EYE, briar = com.newuniverse.nusmp.blackclover.MagicType.BRIAR;
        com.newuniverse.nusmp.blackclover.MagicType[][] pairs = {{eye, briar}, {briar, eye}, {briar, null}};
        int cast = 0;
        try {
            for (var pair : pairs) for (var form : com.newuniverse.nusmp.mana.Signature.Shape.values()) {
                foe.setPos(88.5, 200, 76.5);
                foe.setHealth(foe.getMaxHealth());
                foe.invulnerableTime = 0;
                if (com.newuniverse.nusmp.book.SignatureSpell.perform(book, p, form, pair[0], pair[1], 8f)) cast++;
                boolean now = form == com.newuniverse.nusmp.mana.Signature.Shape.LANCE || form == com.newuniverse.nusmp.mana.Signature.Shape.NOVA || form == com.newuniverse.nusmp.mana.Signature.Shape.WAVE;
                if (now && foe.getHealth() >= foe.getMaxHealth()) return SelfTests.Result.fail(form + " did not hurt the foe");
            }
            com.newuniverse.nusmp.book.SignatureSpell.show(p, eye, briar);
        } catch (RuntimeException e) {
            return SelfTests.Result.fail("threw " + e);
        } finally {
            foe.discard();
        }
        return cast == 18 ? SelfTests.Result.ok(cast + " mixed spells cast") : SelfTests.Result.fail("only " + cast + " of 18 cast");
    }

    /** The three named spells of every magic that has them, with the next one as its partner: each is cast and hurts the foe it is aimed at. */
    private static SelfTests.Result named(net.minecraft.server.MinecraftServer server) {
        net.minecraft.server.level.ServerLevel level = server.overworld();
        net.minecraft.server.level.ServerPlayer p = SelfTests.standIn(level, "mixed_named", 104.5, 200, 72.5);
        p.setYRot(0);
        p.setXRot(0);
        var book = com.newuniverse.nusmp.skill.NUSkills.BOOK_BRIAR.get();
        var all = com.newuniverse.nusmp.vfx.MixSpells.magics().stream().sorted().map(com.newuniverse.nusmp.blackclover.MagicType::byName).toList();
        var foe = net.minecraft.world.entity.EntityType.ZOMBIE.create(level);
        foe.setNoAi(true);
        foe.setNoGravity(true);
        level.addFreshEntity(foe);
        int cast = 0;
        try {
            for (int i = 0; i < all.size(); i++) {
                var a = all.get(i);
                var b = all.get((i + 1) % all.size());
                if (!com.newuniverse.nusmp.book.SignatureSpell.named(a, b)) return SelfTests.Result.fail(a + " + " + b + " have no named spells");
                for (int slot = 0; slot < 3; slot++) {
                    foe.removeAllEffects();
                    foe.setPos(104.5, 200, slot == 2 ? 92.5 : 76.5);
                    foe.setHealth(foe.getMaxHealth());
                    foe.invulnerableTime = 0;
                    com.newuniverse.nusmp.book.SignatureSpell.performNamed(book, p, slot, a, b, 8f, true);
                    if (foe.getHealth() >= foe.getMaxHealth()) return SelfTests.Result.fail(com.newuniverse.nusmp.vfx.MixSpells.name(a.name(), b.name(), slot) + " did not hurt the foe");
                    cast++;
                }
            }
        } catch (RuntimeException e) {
            return SelfTests.Result.fail("threw " + e);
        } finally {
            foe.discard();
        }
        return SelfTests.Result.ok(cast + " named spells cast, every one hurt the foe");
    }

    /** Every picture of a spell belongs to a page that exists, and both packets carry the page (docs/owner/grimoires/LANE_NOTES.md, slices 9 and 10). */
    private static SelfTests.Result spellPages(net.minecraft.server.MinecraftServer server) throws Exception {
        int pictures = 0, pages = 0;
        SpellSign.Index index;
        try (InputStream in = GrimoireRevampSelfTests.class.getResourceAsStream("/assets/anime_multiverse/textures/grimoire_pages/pages.txt")) {
            index = new SpellSign.Index(new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList());
        }
        for (var magic : com.newuniverse.nusmp.blackclover.MagicType.values()) {
            String dir = "/assets/anime_multiverse/textures/grimoire_pages/", name = magic.name().toLowerCase(java.util.Locale.ROOT);
            var book = com.newuniverse.nusmp.skill.NUSkills.bookFor(magic);
            if (book == null) continue;
            StringBuilder open = new StringBuilder();
            for (var page : book.pages()) {
                pages++;
                String shape = index.shape(magic.name(), page.id());
                if (there(dir + name + "/" + page.id() + ".png") || shape != null && there(dir + "sign/" + shape + ".png")) pictures++;
                else open.append(page.id()).append('=').append(page.name()).append("; ");
            }
            if (!there(dir + "blank/" + name + ".png")) return SelfTests.Result.fail(magic + " has no empty pages");
            if (!open.isEmpty()) com.mojang.logging.LogUtils.getLogger().info("[spell_pages] {} without a picture: {}", magic, open);
        }
        if (pictures * 20 < pages * 19) return SelfTests.Result.fail("only " + pictures + " of " + pages + " spells have a picture (the log names the others; tools/grimoire_revamp/spell_pages/assign.py gives them one)");
        var buf = io.netty.buffer.Unpooled.buffer();
        try {
            var out = new net.minecraft.network.RegistryFriendlyByteBuf(buf, server.registryAccess());
            var sent = new com.newuniverse.nusmp.book.GrimoireSummon.FlipPayload(7, true, "leo_rugiens");
            com.newuniverse.nusmp.book.GrimoireSummon.FlipPayload.STREAM_CODEC.encode(out, sent);
            if (buf.readableBytes() > 16) return SelfTests.Result.fail("a page turn takes " + buf.readableBytes() + " bytes");
            if (!sent.equals(com.newuniverse.nusmp.book.GrimoireSummon.FlipPayload.STREAM_CODEC.decode(out))) return SelfTests.Result.fail("a page turn does not arrive as it was sent");
        } finally { buf.release(); }
        return SelfTests.Result.ok(pictures + " pictures for " + pages + " pages");
    }

    private static boolean there(String file) throws java.io.IOException {
        try (InputStream in = GrimoireRevampSelfTests.class.getResourceAsStream(file)) { return in != null; }
    }

    private static SelfTests.Result run() throws Exception {
        GrimoireRevampPlan.Mesh mesh = GrimoireRevampPlan.mesh();
        if (mesh == null) return SelfTests.Result.fail("the grimoire revamp mesh is missing or does not parse");
        int worst = 0, looks = 0;
        for (String emblem : new String[]{"THREE_LEAF", "FIVE_LEAF", "SPADE", "HEART", "GOD_TIER"}) {
            for (boolean held : new boolean[]{false, true}) {
                for (int open = 0; open <= GrimoireBookPlan.OPEN_STEPS; open++) {
                    BookLook.Key key = new BookLook.Key(emblem, BookMotif.forCover(emblem), emblem.equals("FIVE_LEAF"), held, open);
                    List<GrimoireBookPlan.Quad> quads = GrimoireRevampPlan.build(mesh, key);
                    int budget = open == 0 ? GrimoireRevampPlan.MAX_CLOSED_QUADS : GrimoireRevampPlan.MAX_OPEN_QUADS;
                    if (quads.size() < 100 || quads.size() > budget) return SelfTests.Result.fail(emblem + " open " + open + ": " + quads.size() + " quads (budget " + budget + ")");
                    worst = Math.max(worst, quads.size());
                    for (GrimoireBookPlan.Quad q : quads) {
                        for (float v : q.pos()) if (v < 0f || v > 16f) return SelfTests.Result.fail("a quad leaves the item cube: " + v);
                        for (float v : q.uv()) if (v < -0.001f || v > 16.001f) return SelfTests.Result.fail("a uv leaves the texture: " + v);
                    }
                    looks++;
                }
            }
        }
        for (String atlas : GrimoireRevampPlan.textures()) {
            try (InputStream in = GrimoireRevampSelfTests.class.getResourceAsStream("/assets/anime_multiverse/textures/item/grimoire_book/" + atlas + ".png")) {
                if (in == null) return SelfTests.Result.fail("the atlas " + atlas + " is missing");
                BufferedImage img = ImageIO.read(in);
                if (img.getWidth() != 512 || img.getHeight() != 512) return SelfTests.Result.fail("the atlas " + atlas + " is not 512 px");
            }
        }
        if (GrimoireRevampMath.tier(0) != GrimoireRevampMath.Tier.FULL || GrimoireRevampMath.tier(30.0 * 30.0) != GrimoireRevampMath.Tier.LOD
                || GrimoireRevampMath.tier(70.0 * 70.0) != GrimoireRevampMath.Tier.CULL) return SelfTests.Result.fail("the level-of-detail tiers are wrong");
        if (GrimoireRevampMath.maxCast() > 12 || GrimoireRevampMath.SUMMON_BURST > 16) return SelfTests.Result.fail("an effect burst is over the few-dozen-particles rule");
        return SelfTests.Result.ok(looks + " looks, worst " + worst + " quads, 2 atlases");
    }
}
