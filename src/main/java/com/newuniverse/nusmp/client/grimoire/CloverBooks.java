package com.newuniverse.nusmp.client.grimoire;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.mojang.logging.LogUtils;
import com.newuniverse.nusmp.client.SafeAdditive;
import com.newuniverse.nusmp.client.ExSingularityFx;
import com.newuniverse.nusmp.grimoire.BookLook;
import com.newuniverse.nusmp.grimoire.BookMake;
import com.newuniverse.nusmp.grimoire.BookPalette;
import com.newuniverse.nusmp.grimoire.CloverDesign;
import com.newuniverse.nusmp.grimoire.CloverDraw;
import com.newuniverse.nusmp.grimoire.CloverLeaves;
import com.newuniverse.nusmp.grimoire.CloverMesh;
import com.newuniverse.nusmp.grimoire.CloverPainter;
import com.newuniverse.nusmp.grimoire.CloverPose;
import com.newuniverse.nusmp.grimoire.GrimoireRevampConfig;
import com.newuniverse.nusmp.grimoire.SpellPage;
import com.newuniverse.nusmp.grimoire.SpellSign;
import com.newuniverse.nusmp.perf.PerfEpoch;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.state.BlockState;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL14;
import org.slf4j.Logger;

import javax.annotation.Nullable;
import java.io.InputStream;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * The clover grimoires on screen ({@code visual.cloverGrimoires}): paints one picture per look ({@link CloverPainter}), keeps it as a texture, and hands out the closed item model and the moving open book.
 * Bounded: at most four new pictures at a time, painted on background threads (about 40 ms each; the render thread only uploads them, one a call), at most {@link #CAPACITY} pictures: the first {@link #FINE} of 512 x 1216 (3.3 MB each with their smaller sizes), the rest of 256 x 608 (0.8 MB), 139 MB at the very most; a look nobody has seen for {@link #KEEP_MS} ms makes room for a new one. While a
 * picture is not there yet, or there is no room, the caller draws the look of before. Render thread only.
 */
final class CloverBooks {
    private CloverBooks() {}

    static final int CAPACITY = 96, FINE = 24;
    static final long KEEP_MS = 5000;
    /** Pictures of open spells at most (768 x 512, 2 MB each with their smaller sizes); further open books show the common pages of their magic. */
    static final int SPELLS = 16;
    /** The soft cloud every glow and every puff of dark is drawn with (tools/blender/grimoire_designs.py). */
    private static final ResourceLocation AURA = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/entity/grimoire_aura.png");
    private static final Logger LOG = LogUtils.getLogger();
    private static final LinkedHashMap<Key, Book> BOOKS = new LinkedHashMap<>(32, .75f, true);
    private static final ArrayDeque<ResourceLocation> FREE = new ArrayDeque<>();      // names are used again, so the render types made from them stay few
    private static final CloverDraw DRAW = new CloverDraw();
    private static final Pen PEN = new Pen();
    private static final org.joml.Matrix4f BACK = new org.joml.Matrix4f();
    private static final org.joml.Vector3f EYE = new org.joml.Vector3f();
    private static int names, epoch = -1;
    private static final java.util.List<Job> JOBS = new java.util.ArrayList<>();
    private static final int PAINTERS = 4;
    private static boolean waiting;

    /** A picture that is being painted. */
    private record Job(Key key, CompletableFuture<NativeImage[]> image) {}

    /** The two pages of one spell in one book. {@code texture} null: there is no picture of this spell, the book shows its common pages. */
    private static final class Spell {
        @Nullable ResourceLocation texture;
        @Nullable RenderType type;
        long seen;
    }

    private record SpellKey(Key book, String page) {}

    private record SpellJob(SpellKey key, CompletableFuture<NativeImage[]> image) {}

    private static final LinkedHashMap<SpellKey, Spell> SPELL_PAGES = new LinkedHashMap<>(32, .75f, true);
    private static int spellPictures;
    @Nullable private static SpellJob spellJob;
    /** The handwriting, read by the first page that is painted (background thread). */
    @Nullable private static volatile SpellPage.Letters letters;
    @Nullable private static SpellSign.Index signs;

    /** What a picture depends on: the look and how this owner's book was made and treated. */
    private record Key(BookLook look, BookMake make) {}

    /** One look, ready to draw. */
    static final class Book {
        final Key key;
        final CloverDraw.Front front;
        final CloverMesh.Body body;
        final int glow, rank;
        final int[] stars;
        @Nullable final ResourceLocation texture;                // null: this look has no design or its sheet is broken, never asked for again
        final RenderType solid, light;
        private final View[] views = new View[9];
        final boolean sigil;
        private long seen;

        Book(Key key, @Nullable CloverDraw.Front front, @Nullable CloverMesh.Body body, @Nullable ResourceLocation texture) {
            BookLook look = key.look;
            this.key = key; this.front = front; this.body = body; this.glow = look.glowColor(); stars = new int[]{look.glowColor(), BookPalette.mix(look.glowColor(), 0xFFFFFF, .5f), BookPalette.mix(look.glowColor(), look.trimColor(), .5f)}; rank = BookMake.rank(look.emblem()); sigil = CloverDesign.sigil(look); this.texture = texture;
            solid = texture == null ? null : RenderType.entityCutoutNoCull(texture);
            light = texture == null ? null : SafeAdditive.emissive(texture);
        }

        View view(int open, boolean held, boolean slot, ItemTransforms transforms, TextureAtlasSprite particle) {
            int i = slot ? 8 : open * 2 + (held ? 1 : 0);
            View v = views[i];
            if (v == null || v.transforms != transforms) views[i] = v = new View(this, open, held, slot, transforms, particle);
            return v;
        }
    }

    /** The book of this look, or null if it is not ready (or there is none): draw the look of before. */
    @Nullable
    static Book get(BookLook look, BookMake make) {
        if (!RenderSystem.isOnRenderThread()) return null;
        if (epoch != PerfEpoch.get()) { clear(); epoch = PerfEpoch.get(); }
        int c = look.coverColor() & 0xF8F8F8 | 0x040404;           // the owners' shades in steps, so a full server shares pictures
        Key key = new Key(new BookLook(look.emblem(), look.motif(), look.tattered(), c, look.trimColor(), look.emblemColor(), look.glowColor(), look.canon(), look.magic(), look.fusion()), make);
        long now = System.currentTimeMillis();
        waiting = false;
        for (int i = 0; i < JOBS.size(); i++) {
            Job done = JOBS.get(i);
            if (!done.image.isDone()) continue;
            JOBS.remove(i);
            if (BOOKS.size() < CAPACITY || makeRoom(now)) BOOKS.put(done.key, finish(done.key, done.image.join(), now));
            else drop(done);
            break;                                                      // one upload a call
        }
        Book b = BOOKS.get(key);
        if (b == null) {
            int coming = BOOKS.size() + JOBS.size();
            boolean fine = BookPalette.fitted && coming < FINE, room = coming < CAPACITY || roomFor(now), painting = JOBS.stream().anyMatch(j -> j.key.equals(key));
            if (!painting && room && JOBS.size() < PAINTERS) JOBS.add(new Job(key, CompletableFuture.supplyAsync(() -> paint(key, fine), Util.backgroundExecutor())));
            waiting = (painting || room) && CloverDesign.of(key.look) != null;
            return null;
        }
        b.seen = now;
        return b.texture == null ? null : b;
    }

    /** After a {@link #get} or {@link #model} that gave null: true when the book's picture is only not painted yet, so nothing should be drawn in its place. Render thread. */
    static boolean waiting() { return waiting; }

    private static boolean roomFor(long now) { return now - BOOKS.values().iterator().next().seen >= KEEP_MS; }

    private static boolean makeRoom(long now) {
        if (!roomFor(now)) return false;
        release(BOOKS.pollFirstEntry().getValue());
        return true;
    }

    private static void release(Book b) {
        if (b.texture == null) return;
        Minecraft.getInstance().getTextureManager().release(b.texture);
        FREE.add(b.texture);
    }

    /** Resource reload, logout. */
    static void clear() {
        BOOKS.values().forEach(CloverBooks::release);
        BOOKS.clear();
        JOBS.forEach(CloverBooks::drop);
        JOBS.clear();
        clearSpells();
    }

    private static void drop(Job old) { old.image.thenAccept(sizes -> { if (sizes != null) for (NativeImage img : sizes) img.close(); }); }

    /** Render thread: the painted picture becomes a texture. */
    private static Book finish(Key key, @Nullable NativeImage[] sizes, long now) {
        CloverDesign d = CloverDesign.of(key.look);
        String shape = d == null ? null : key.make.body(d);
        ResourceLocation name = sizes == null ? null : register(sizes);
        Book b = new Book(key, d == null ? null : d.front(shape, key.look.emblem()), d == null ? null : CloverMesh.get().body(shape), name);
        b.seen = now;
        return b;
    }

    private static ResourceLocation register(NativeImage[] sizes) {
        ResourceLocation name = FREE.poll();
        if (name == null) name = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "grimoire_clover/s" + names++);
        Minecraft.getInstance().getTextureManager().register(name, new Picture(sizes));
        return name;
    }

    // ---------------------------------------------------------------- the pages of a spell (visual.spellPages)
    /** What to draw the pages of this spell with, or the book's own picture: no spell, no picture of it, not painted yet, or too many books open at once. */
    private static RenderType page(Book b, String id) {
        if (id.isEmpty() || !GrimoireRevampConfig.spellPages()) return b.solid;
        long now = System.currentTimeMillis();
        if (spellJob != null && spellJob.image.isDone()) {
            NativeImage[] sizes = spellJob.image.join();
            Spell done = SPELL_PAGES.get(spellJob.key);
            if (sizes != null && done != null) { done.texture = register(sizes); done.type = RenderType.entityCutoutNoCull(done.texture); }
            else if (sizes != null) { for (NativeImage img : sizes) img.close(); spellPictures--; }
            else spellPictures--;
            spellJob = null;
        }
        SpellKey key = new SpellKey(b.key, id);
        Spell s = SPELL_PAGES.get(key);
        if (s == null) {
            String magic = b.key.look.magic().toLowerCase(java.util.Locale.ROOT);
            boolean drawn = !magic.isEmpty() && ResourceLocation.isValidPath(id) && there("blank/" + magic);
            SpellSign.Plan plan = drawn ? SpellSign.plan(signs(), b.key.look, id, CloverBooks::there) : null;
            drawn = plan != null && there(plan.file());
            if (drawn && (spellJob != null || spellPictures >= SPELLS && !spellRoom(now))) return b.solid;
            if (SPELL_PAGES.size() > 512) clearSpells();                                 // spells without a picture cost one entry each
            SPELL_PAGES.put(key, s = new Spell());
            if (drawn) {
                String title = title(b.key.look.magic(), id);
                spellPictures++;
                spellJob = new SpellJob(key, CompletableFuture.supplyAsync(() -> paint(key, magic, title, plan), Util.backgroundExecutor()));
            }
        }
        s.seen = now;
        return s.type == null ? b.solid : s.type;
    }

    /** Gives back the picture nobody has looked at for the longest time, if that is over a second. */
    private static boolean spellRoom(long now) {
        for (var it = SPELL_PAGES.values().iterator(); it.hasNext(); ) {
            Spell s = it.next();
            if (s.texture == null) continue;
            if (now - s.seen < 1000) return false;
            it.remove();
            free(s);
            return true;
        }
        return false;
    }

    private static void free(Spell s) {
        if (s.texture == null) return;
        Minecraft.getInstance().getTextureManager().release(s.texture);
        FREE.add(s.texture);
        spellPictures--;
    }

    private static void clearSpells() {
        SPELL_PAGES.values().forEach(CloverBooks::free);
        SPELL_PAGES.clear();
        if (spellJob != null) spellJob.image.thenAccept(sizes -> { if (sizes != null) for (NativeImage img : sizes) img.close(); });
        spellJob = null;
        spellPictures = 0;
        letters = null;
        signs = null;
    }

    private static ResourceLocation file(String name) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/grimoire_pages/" + name); }

    private static boolean there(String name) { return Minecraft.getInstance().getResourceManager().getResource(file(name + ".png")).isPresent(); }

    /** Which spell has which shape (pages.txt); read once until the pictures are thrown away. */
    private static SpellSign.Index signs() {
        if (signs != null) return signs;
        try (var in = Minecraft.getInstance().getResourceManager().openAsReader(file("pages.txt"))) { return signs = new SpellSign.Index(in.lines().toList()); }
        catch (java.io.IOException | RuntimeException ex) {
            LOG.error("[anime_multiverse] grimoire_pages/pages.txt is broken: only the spells with a picture of their own have one", ex);
            return signs = new SpellSign.Index(java.util.List.of());
        }
    }

    /** The name of a spell as its book calls it. */
    private static String title(String magic, String id) {
        var book = com.newuniverse.nusmp.skill.NUSkills.bookFor(com.newuniverse.nusmp.blackclover.MagicType.byName(magic));
        if (book != null) for (var p : book.pages()) if (p.id().equals(id)) return p.name();
        return id.replace('_', ' ');
    }

    /** Background thread: both pages of a spell in every size, big first, or null if a file is broken. */
    @Nullable
    private static NativeImage[] paint(SpellKey key, String magic, String title, SpellSign.Plan plan) {
        BookLook look = key.book.look;
        try {
            SpellPage.Letters hand = letters;
            if (hand == null) {
                try (InputStream in = Minecraft.getInstance().getResourceManager().open(file("letters.txt")); NativeImage img = read("letters")) {
                    byte[] grey = new byte[img.getWidth() * img.getHeight()];
                    for (int i = 0; i < grey.length; i++) grey[i] = (byte) img.getPixelRGBA(i % img.getWidth(), i / img.getWidth());
                    letters = hand = new SpellPage.Letters(grey, img.getWidth(), new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8).lines().toList());
                }
            }
            byte[] sheet = SpellPage.compose(levels("blank/" + magic), SpellSign.picture(plan, levels(plan.file()), key.page), hand, title, BookMake.rank(look.emblem()) == 5);
            return sizes(CloverPainter.pages(sheet, look, CloverDesign.of(look), key.book.make), SpellPage.W, 5);
        } catch (Exception | LinkageError ex) {
            LOG.error("[anime_multiverse] could not paint the page of {} {}", look.magic(), key.page, ex);
            return null;
        }
    }

    private static NativeImage read(String name) throws java.io.IOException {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(file(name + ".png"))) { return NativeImage.read(in); }
    }

    private static byte[] levels(String name) throws java.io.IOException {
        try (NativeImage img = read(name)) {
            byte[] out = new byte[img.getWidth() * img.getHeight()];
            for (int i = 0; i < out.length; i++) out[i] = SpellPage.level(img.getPixelRGBA(i % img.getWidth(), i / img.getWidth()) & 255);
            return out;
        }
    }

    /**
     * A book's picture with its smaller sizes (every one half of the one before), so a book in a slot, at the hip or across the street is a small clean picture and not every fourth dot of a big one.
     * The render types ask for the hard filter of before each time they bind it; this texture keeps its own: between the sizes when it is small, hard dots when it is near.
     */
    private static final class Picture extends AbstractTexture {
        @Nullable private NativeImage[] sizes;

        Picture(NativeImage[] sizes) { this.sizes = sizes; }

        @Override
        public void load(ResourceManager unused) {
            if (sizes == null) return;                              // on the card already
            TextureUtil.prepareImage(getId(), sizes.length - 1, sizes[0].getWidth(), sizes[0].getHeight());
            for (int i = 0; i < sizes.length; i++) sizes[i].upload(i, 0, 0, 0, 0, sizes[i].getWidth(), sizes[i].getHeight(), true, true);
            sizes = null;
            setFilter(false, true);
        }

        @Override
        public void setFilter(boolean blur, boolean mipmap) {
            bind();
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL12.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
            GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL14.GL_TEXTURE_LOD_BIAS, -.5f);      // a touch sharper than the plain mean
        }

        @Override
        public void close() {
            if (sizes != null) for (NativeImage img : sizes) img.close();
            sizes = null;
        }
    }

    /** Background thread: the picture of a look in every size, big first, or null if it has no design or its sheet is broken. */
    @Nullable
    private static NativeImage[] paint(Key key, boolean fine) {
        BookLook look = key.look;
        try {
            CloverDesign d = CloverDesign.of(look), second = CloverDesign.second(look);
            if (d == null || CloverMesh.get().body(key.make.body(d)) == null) return null;
            byte[] a = sheet(d.sheet(), fine), b = second == null ? null : sheet(second.sheet(), fine);
            if (a == null) return null;
            int[] px = CloverPainter.paint(a, b, look, d, b == null ? null : second, key.make);
            int w = CloverPainter.W * CloverPainter.scale(a);
            return sizes(px, w, w > CloverPainter.W ? 5 : 4);              // the smallest region stays 3 dots wide and starts on a whole dot, so no colour runs into the next one
        } catch (Exception | LinkageError ex) {
            LOG.error("[anime_multiverse] could not paint the grimoire of {}", look.magic(), ex);
            return null;
        }
    }

    private static NativeImage[] sizes(int[] px, int w, int count) {
        NativeImage[] sizes = new NativeImage[count];
        for (int l = 0; l < count; l++) {
            if (l > 0) { px = CloverPainter.smaller(px, w); w /= 2; }
            NativeImage img = sizes[l] = new NativeImage(w, px.length / w, false);
            for (int i = 0; i < px.length; i++) {
                int p = px[i];
                img.setPixelRGBA(i % w, i / w, p & 0xFF00FF00 | p >> 16 & 255 | (p & 255) << 16);      // ARGB -> the image's ABGR
            }
        }
        return sizes;
    }

    /** A design sheet as levels ({@link CloverPainter#level}), or null if it is missing or has another size; {@code fine} false = never bigger than {@link CloverPainter#W} x {@link CloverPainter#H}. */
    @Nullable
    private static byte[] sheet(String name, boolean fine) throws java.io.IOException {
        var res = Minecraft.getInstance().getResourceManager().getResource(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/grimoire_clover/" + name + ".png"));
        if (res.isEmpty()) return null;
        try (InputStream in = res.get().open(); NativeImage img = NativeImage.read(in)) {
            int w = img.getWidth();
            byte[] out = new byte[w * img.getHeight()];
            int s = CloverPainter.scale(out);
            if (s == 0 || w != CloverPainter.W * s) return null;
            for (int i = 0; i < out.length; i++) out[i] = CloverPainter.level(img.getPixelRGBA(i % w, i / w) & 255);
            return s == 2 && !fine ? CloverPainter.half(out) : out;
        }
    }

    // ---------------------------------------------------------------- the item
    /** The baked model of a stack with this look, or null (not ready). {@code open} 0 closed .. 3 the full V. */
    @Nullable
    static BakedModel model(BookLook look, BookMake make, int open, ItemTransforms transforms, TextureAtlasSprite particle) {
        Book b = get(look, make);
        return b == null ? null : b.view(Math.max(0, Math.min(3, open)), false, false, transforms, particle);
    }

    private static final class View implements BakedModel {
        private final Book book;
        private final int open;
        private final ItemTransforms transforms;
        private final TextureAtlasSprite particle;
        private final List<BakedQuad> quads;
        private final List<RenderType> types;

        View(Book book, int open, boolean held, boolean slot, ItemTransforms transforms, TextureAtlasSprite particle) {
            this.book = book; this.open = open; this.transforms = transforms; this.particle = particle;
            types = List.of(book.solid);
            List<BakedQuad> out = new ArrayList<>(320);
            int[][] cur = new int[1][];
            int[] at = {0};
            CloverDraw.Sink sink = (layer, x, y, z, u, v, nx, ny, nz, alpha) -> {
                if (at[0] % 32 == 0) { cur[0] = new int[32]; at[0] = 0; }
                int o = at[0];
                int[] q = cur[0];
                q[o] = Float.floatToRawIntBits(x / 16f); q[o + 1] = Float.floatToRawIntBits(y / 16f); q[o + 2] = Float.floatToRawIntBits(z / 16f); q[o + 3] = -1;
                q[o + 4] = Float.floatToRawIntBits(u); q[o + 5] = Float.floatToRawIntBits(v); q[o + 6] = held && CloverPainter.glows(u, v) ? LightTexture.FULL_BRIGHT : 0;
                q[o + 7] = (int) (nx * 127) & 255 | ((int) (ny * 127) & 255) << 8 | ((int) (nz * 127) & 255) << 16;
                if ((at[0] = o + 8) == 32) out.add(new BakedQuad(q, -1, Direction.getNearest(nx, ny, nz), particle, true, false));
            };
            if (open == 0) CloverDraw.closed(sink, CloverMesh.get(), slot ? book.front.slot() : book.front);
            else DRAW.book(sink, CloverMesh.get(), book.front, open / 3f);
            quads = List.copyOf(out);
        }

        @Override
        public BakedModel applyTransform(ItemDisplayContext type, PoseStack pose, boolean leftHand) {
            transforms.getTransform(type).apply(leftHand, pose);
            boolean slot = type == ItemDisplayContext.GUI && open == 0;
            if (slot) { pose.mulPose(Axis.YP.rotationDegrees(-15)); pose.scale(1.14f, 1.14f, 1.14f); }                // fills its slot and looks at you
            boolean inHand = type.firstPerson() || type == ItemDisplayContext.THIRD_PERSON_LEFT_HAND || type == ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
            return book.view(open, inHand, slot, transforms, particle);
        }
        @Override public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand) { return side == null ? quads : List.of(); }
        @Override public boolean useAmbientOcclusion() { return false; }
        @Override public boolean isGui3d() { return true; }
        @Override public boolean usesBlockLight() { return true; }
        @Override public boolean isCustomRenderer() { return false; }
        @Override public TextureAtlasSprite getParticleIcon() { return particle; }
        @Override public ItemTransforms getTransforms() { return transforms; }
        @Override public ItemOverrides getOverrides() { return ItemOverrides.EMPTY; }
        @Override public List<RenderType> getRenderTypes(ItemStack stack, boolean fabulous) { return types; }
    }

    // ---------------------------------------------------------------- the summoned book
    /** Writes the vertices of a {@link CloverDraw} into one buffer at a time. */
    private static final class Pen implements CloverDraw.Sink {
        private VertexConsumer out;
        private PoseStack.Pose pose;
        private int r = 255, g = 255, b = 255, light;
        /** Which parts of a book go out: 1 all but its two pages, 2 the left page, 4 the right one; {@link #own}: with the picture of a spell, not the book's. */
        private int parts = 7;
        private boolean own;

        Pen to(VertexConsumer out, PoseStack.Pose pose, int rgb, int light) {
            parts = 7; own = false;
            this.out = out; this.pose = pose; this.light = light; r = rgb >> 16 & 255; g = rgb >> 8 & 255; b = rgb & 255;
            return this;
        }

        @Override
        public void vertex(CloverDraw.Layer layer, float x, float y, float z, float u, float v, float nx, float ny, float nz, float alpha) {
            if (parts != 7 && (parts >> CloverPainter.side(u, v) & 1) == 0) return;
            if (own) { u = CloverPainter.pageU(u); v = CloverPainter.pageV(v); }
            out.addVertex(pose, x, y, z).setColor(r, g, b, Math.max(0, Math.min(255, (int) (alpha * 255)))).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }

    /** The closed book at the hip or on its way, {@code pose} in model units. */
    static void closed(Book b, PoseStack.Pose pose, MultiBufferSource buffers, int light) {
        CloverDraw.closed(PEN.to(buffers.getBuffer(b.solid), pose, 0xFFFFFF, light), CloverMesh.get(), b.front);
    }

    /** The pictures one open book is drawn with on this frame: its own first, then those of the spells on its pages. */
    private static final RenderType[] SHEETS = new RenderType[2 + 2 * CloverPose.MAX_LEAVES + 1];
    private static final RenderType[] FRONTS = new RenderType[CloverPose.MAX_LEAVES], REARS = new RenderType[CloverPose.MAX_LEAVES];
    private static int sheets;

    private static RenderType sheet(Book b, String id) {
        RenderType t = page(b, id);
        for (int i = 0; i < sheets; i++) if (SHEETS[i] == t) return t;
        return SHEETS[sheets++] = t;
    }

    /** The open book and the pages in the air, once for each picture on it (mostly two: the book's and the spell's). {@code pose} is in model units. */
    static void book(Book b, PoseStack.Pose pose, MultiBufferSource buffers, float open, CloverLeaves leaves, int light) {
        SHEETS[0] = b.solid; sheets = 1;
        RenderType left = sheet(b, leaves.left), right = sheet(b, leaves.right);
        for (int k = 0; k < CloverPose.MAX_LEAVES; k++) { FRONTS[k] = sheet(b, leaves.front[k]); REARS[k] = sheet(b, leaves.rear[k]); }
        for (int i = 0; i < sheets; i++) {
            RenderType now = SHEETS[i];
            Pen pen = PEN.to(buffers.getBuffer(now), pose, 0xFFFFFF, light);
            pen.own = i > 0;
            pen.parts = (i == 0 ? 1 : 0) | (left == now ? 2 : 0) | (right == now ? 4 : 0);
            if (pen.parts != 0) DRAW.book(pen, CloverMesh.get(), b.front, open);
            for (int k = 0; k < CloverPose.MAX_LEAVES; k++) {
                float t = leaves.age[k] / CloverPose.LEAF;
                pen.parts = (REARS[k] == now ? 2 : 0) | (FRONTS[k] == now ? 4 : 0);
                if (pen.parts != 0) DRAW.leaf(pen, b.body, open, leaves.back[k] ? 1 - t : t);
            }
        }
        PEN.parts = 7; PEN.own = false;
    }

    /**
     * The magic round the open book: the light on its outline (the round halo with the old covers), the air of its rank; for a sigil magic also its spell circle and the flash of it on a cast.
     * @param gather how far the magic has gathered (0..1), {@code flare} the flash of a cast (0..1), {@code self} your own book in first person: smaller and fainter, the view stays clear
     */
    static void magic(Book b, PoseStack.Pose pose, MultiBufferSource buffers, float open, float gather, float flare, float now, int id, boolean self) {
        if (gather <= .01f) return;
        int full = LightTexture.FULL_BRIGHT;
        float r = self ? CloverDraw.RADIUS_SELF : CloverDraw.RADIUS, dim = self ? .55f : 1;
        if (!BookPalette.fitted) DRAW.circle(PEN.to(buffers.getBuffer(SafeAdditive.emissive(AURA)), pose, b.glow, full), CloverDraw.Layer.HALO, b.body, open, r * CloverDraw.HALO + 2 * flare, .02f, 0, dim * gather * (b.rank == 3 ? .6f : 1) * (.34f + .05f * (float) Math.sin(now * .12f) + .3f * flare));
        Pen pen = PEN.to(buffers.getBuffer(b.light), pose, 0xFFFFFF, full);
        if (b.sigil) {
            DRAW.circle(pen, CloverDraw.Layer.LIGHT, b.body, open, r * (gather + .12f * (float) Math.sin(Math.PI * gather)) + 1.6f * flare, .62f, now * 1.2f + 40 * flare, dim * gather * (.72f + .28f * flare));
            DRAW.flash(pen, 4 + 5 * (1 - flare), -now * 2, dim * .85f * flare);
        }
        aura(b, pose, buffers, open, now, id, 1, flare, gather * (self ? BookPalette.fitted && b.rank != 5 ? .9f : .7f : 1));
    }

    /**
     * The air round a book by its rank: a few faint stars for three leaves (open only), circling stars for four, creeping dark for five. Stars wear the magic's own colour in three tones.
     * {@code k} 1 = the open book, less = the closed one at the hip; {@code flare} the flash of a cast on the outline.
     */
    static void aura(Book b, PoseStack.Pose pose, MultiBufferSource buffers, float open, float now, int id, float k, float flare, float alpha) {
        int full = LightTexture.FULL_BRIGHT, half = k < 1 ? 2 : 1;
        if (BookPalette.fitted) {                                                             // the magic shines softly on the outline of its book, as the viewer (the origin) sees it
            org.joml.Vector3f eye = pose.pose().invertAffine(BACK).getTranslation(EYE);
            DRAW.glow(PEN.to(buffers.getBuffer(SafeAdditive.emissive(AURA)), pose, b.glow, full), CloverMesh.get(), b.front.body(), open, eye.x, eye.y, eye.z, (half == 2 ? 1.6f : 2.2f) + .2f * (float) Math.sin(now * .07f + id) + 1.4f * flare, (.5f + .3f * flare) * alpha);
        }
        if (b.rank == 5) {
            VertexConsumer dark = buffers.getBuffer(SafeAdditive.emissive(AURA));
            DRAW.smoke(PEN.to(dark, pose, 0x08040C, full), b.body, open, CloverDraw.PUFFS / half, id, now, k, alpha, false);
            DRAW.smoke(PEN.to(dark, pose, b.glow, full), b.body, open, CloverDraw.PUFFS / half, id, now, k, alpha, true);
        } else if (b.rank == 4 || half == 1) {
            int count = b.rank == 4 ? CloverDraw.STARS / half : CloverDraw.FAINT_STARS;
            if (BookPalette.fitted) {
                for (int layer = 0; layer < 3; layer++) {
                    VertexConsumer to = buffers.getBuffer(SafeAdditive.emissive(layer == 0 ? AURA : ExSingularityFx.STAR));
                    for (int tone = 0; tone < CloverDraw.TONES; tone++)
                        DRAW.brightStars(PEN.to(to, pose, layer == 2 ? 0xFFFFFF : b.stars[tone], full), layer, count, tone, id, now, k, alpha * (b.rank == 4 ? 1 : .7f));
                }
                return;
            }
            VertexConsumer light = buffers.getBuffer(SafeAdditive.emissive(ExSingularityFx.STAR));
            for (int tone = 0; tone < CloverDraw.TONES; tone++) DRAW.stars(PEN.to(light, pose, b.stars[tone], full), count, tone, id, now, k, alpha * (b.rank == 4 ? 1 : .45f));
        }
    }
}
