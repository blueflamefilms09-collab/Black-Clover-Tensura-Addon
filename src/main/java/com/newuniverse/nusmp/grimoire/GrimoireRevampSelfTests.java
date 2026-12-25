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
