package com.newuniverse.nusmp.vfx.client.flow;

import com.newuniverse.nusmp.vfx.ElementFlow;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Time, Sealing and the three mixed spells as flowing magic: within the limit of faces from every side, at every size and length the mod sends, and no broken corner. */
class FlowSpellsTest {
    private static final float[][] EYES = {{6.6f, 4.6f, 11}, {0.4f, 1.6f, -3}, {-9, 14, 2}, {0.1f, 1.6f, 0.1f}};

    /** Length, size, height: what TimeBook, WikiSpells, SealingBook and the bosses send, from the shortest to the longest. */
    private static float[][] sent(FlowSpells s) {
        return switch (s) {
            case STASIS -> new float[][]{{70, 1.42f, 0.98f}, {6, 0.42f, 0.42f}, {200, 3, 3}, {40, 0.84f, 0.84f}};
            case CLOCK -> new float[][]{{80, 12, 12}, {24, 1.2f, 4}, {100, 3.5f, 4}, {300, 4.5f, 6}, {70, 5, 7}, {30, 0.9f, 2.5f}};
            case REWIND -> new float[][]{{40, 1.6f, 0}, {12, 0.6f, 0}, {50, 2.2f, 0}, {24, 6, 0}};
            case ACCEL, ACCEL_LEFT, ACCEL_RIGHT -> new float[][]{{40, 1, 0}, {220, 1, 0}, {10, 1, 0}};
            case CHAINS -> new float[][]{{80, 1, 0}, {20, 0.8f, 0}, {160, 2.4f, 1}, {60, 2.4f, 0}, {100, 4.4f, 0}};
            case TRINITY -> new float[][]{{40, 1.13f, 0}, {40, 4, 0}};
            case SEAL_STAR -> new float[][]{{40, 1.13f, 0}, {40, 1, 0}, {40, 4, 0}};
            case SEAL_WARD -> new float[][]{{160, 2.4f, 0}, {40, 2.4f, 0}};
            case SEAL_ORB, SEAL_BOX -> new float[][]{{100, 1, 0}, {20, 0.8f, 0}, {60, 4.4f, 0}};
            default -> new float[][]{{60, 1, 0}};
        };
    }

    /** The four colours of Sealing Magic: known again from the colour that is sent, the same shape in each, blue seals without a trace of gold and back to gold after them. */
    @Test
    void everySealComesInFourColours() {
        MagicMesh m = new MagicMesh();
        for (FlowSpells s : new FlowSpells[]{FlowSpells.CHAINS, FlowSpells.SEAL_STAR, FlowSpells.SEAL_WARD, FlowSpells.SEAL_ORB, FlowSpells.SEAL_BOX}) {
            int[] faces = new int[4], sums = new int[4];
            for (var tint : com.newuniverse.nusmp.seal.SealTint.values()) {
                int k = tint.ordinal();
                assertEquals(k, com.newuniverse.nusmp.seal.SealTint.of(tint.argb()));
                m.begin(4.6f, 2.6f, 5.6f, 0.77f, 0, -0.63f, 0, 1, 0, 1, 1);
                s.draw(m, 15, s == FlowSpells.SEAL_STAR ? 40 : 100, s == FlowSpells.SEAL_WARD ? 2.4f : 1, 0, k);
                faces[k] = m.quads(); sums[k] = java.util.Arrays.hashCode(java.util.Arrays.copyOf(m.col, m.quads() * 4));
                if (k == 1) for (int i = 0; i < m.quads() * 4; i++) assertTrue((m.col[i] & 255) + 24 >= (m.col[i] >> 16 & 255), s + ": gold in a blue seal, " + Integer.toHexString(m.col[i]));
            }
            for (int k = 1; k < 4; k++) { assertEquals(faces[0], faces[k], s + " in colour " + k); for (int j = 0; j < k; j++) assertTrue(sums[j] != sums[k], s + ": colours " + j + " and " + k + " are the same"); }
        }
        assertEquals(-1, com.newuniverse.nusmp.seal.SealTint.of(0xFFB0BEC5));
    }

    private static int most(FlowSpells s, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] w : sent(s)) for (float[] e : EYES) {
            int here = 0;
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]);
            for (float t = 0; t < w[0]; t += 0.75f) {
                m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
                s.draw(m, t, w[0], w[1], w[2]);
                here = Math.max(here, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError(s + " at " + t + ": " + m.pos[i]);
            }
            assertTrue(here > 20, s + " shows something in " + w[0] + " ticks");
            most = Math.max(most, here);
        }
        return most;
    }

    /** A drawing that no layer calls is never seen: the manager itself hands every whole-magic shape to {@link FlowDraw}. */
    @Test
    void theRedrawnAreDrawnByTheManager() throws Exception {
        String s = java.nio.file.Files.readString(java.nio.file.Path.of("src/main/java/com/newuniverse/nusmp/vfx/client/VfxManager.java"));
        org.junit.jupiter.api.Assertions.assertTrue(s.contains("!redrawn || !FlowDraw.render(inst, ctx, buffer)") && s.contains("boolean redrawn = FlowDraw.redrawn(inst);"));
    }

    @Test
    void facesStayUnderTheLimit() {
        StringBuilder all = new StringBuilder();
        for (FlowSpells s : FlowSpells.values()) {
            int first = most(s, 1), third = most(s, 0.5f), crowd = most(s, 0.2f);
            all.append(s).append(' ').append(first).append(' ').append(third).append(' ').append(crowd).append('\n');
            assertTrue(first < MagicMesh.MAX_QUADS, all.toString());                      // at the limit the mesh would drop pieces
            assertTrue(crowd <= 1600, all.toString());
        }
        System.out.print(all);
        assertTrue(most(FlowSpells.STASIS, 0.2f) <= 420, "sixteen balls at once (Grigora)");
    }

    /** Ticks, power, length: what the books, their fifteen new pages and the bosses send, from the smallest to the largest. */
    private static final float[][] CASTS = {{8, 0.9f, 3.6f}, {6, 1.6f, 9}, {14, 0.6f, 20}, {12, 1.6f, 6.5f}, {24, 0.9f, 38}, {60, 1, 12}, {160, 1, 16}, {14, 2, 22}, {8, 0.6f, 0.4f}};
    private static final float[][] ZONES = {{24, 2.2f, 0}, {60, 5, 0}, {100, 8, 0}, {400, 0.7f, 0}, {76, 12, 0}};
    private static final float[][] BURSTS = {{10, 0.2f, 0}, {20, 0.8f, 0}, {30, 2, 0}, {24, 1.3f, 0}, {400, 1, 0}, {40, 3, 0}};

    private static int mostTrio(int id, float detail) {
        MagicMesh m = new MagicMesh();
        int most = 0;
        for (float[] w : id % 3 == 0 ? CASTS : id % 3 == 1 ? ZONES : BURSTS) for (int kind = 0; kind < (id == 0 ? 4 : id / 3 == 10 ? 3 : id == 41 || id == 44 || id == 47 || id == 50 || id / 3 > FlowTrios.STEEL && id % 3 != 0 ? 2 : 1); kind++) for (float[] e : EYES) {
            int here = 0;
            float l = (float) Math.sqrt(e[0] * e[0] + e[2] * e[2]), size = FlowTrios.size(id, w[1], w[0], w[2]);
            if (kind == 1 && id > 99) size = id % 3 == 1 ? Math.min(2.5f, size) : Math.max(0.9f, size * 0.5f);      // as FlowDraw asks for a worn one
            for (float t = 0; t < w[0]; t += w[0] > 100 ? 3.1f : 0.6f) {
                m.begin(e[0], e[1], e[2], e[2] / l, 0, -e[0] / l, 0, 1, 0, 1, detail);
                FlowTrios.draw(m, id, t, w[0], w[2], size, kind == 1 && id > 40 ? FlowTrios.WORN : kind);
                here = Math.max(here, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError(id + " at " + t + ": " + m.pos[i]);
            }
            assertTrue(here > 10, id + " shows something in " + w[0] + " ticks");
            most = Math.max(most, here);
        }
        return most;
    }

    @Test
    void wholeMagicsStayUnderTheLimit() {
        StringBuilder all = new StringBuilder();
        for (int id = 0; id < FlowTrios.COUNT; id++) {
            int first = mostTrio(id, 1), next = mostTrio(id, 0.5f), crowd = mostTrio(id, 0.2f);
            all.append(id).append(' ').append(first).append(' ').append(next).append(' ').append(crowd).append('\n');
            assertTrue(first < MagicMesh.MAX_QUADS, all.toString());
            assertTrue(crowd <= 1000, all.toString());
        }
        System.out.print(all);
    }

    @Test
    void aWholeMagicKeepsToItsOwnColours() {
        int[] books = {0xFFC0C8E0, 0xFF5B3A8A, 0xFFFFE14A, 0xFFC8E8FF, 0xFFA0E0FF, 0xFFBCA8FF, 0xFF72D9CC, 0xFF6C7899, 0xFFFFB4E8, 0xFF70C8F0, 0xFF7AF0D8, 0xFFFF9B58, 0xFF8A593D, 0xFFC7B9A6, 0xFF6E4946, 0xFF63BDB5, 0xFF9BA8B9, 0xFF7A3CC8, 0xFF48FF7A, 0xFFB088FF, 0xFFB01020, 0xFF9FE8FF, 0xFF40E0A0, 0xFF8AFF4A, 0xFFA0D8FF, 0xFFFF9A4A, 0xFF3A7BFF,
                0, 0, 0, 0, 0, 0, 0xFF9FE6FF, 0xFF6CFF7A, 0xFF82788F, 0xFFE7F7FF,
                0xFFE0FFFF, 0xFFC0A04A, 0xFFFFD04A, 0xFF7AFFD8, 0xFFB0B8C8, 0, 0xFFDDEEFF, 0xFFB08850, 0xFF8BD13C, 0xFF3A3A55,
                0xFFFFF2A8, 0, 0, 0, 0, 0xFFE8E0C8, 0xFF6AD0FF, 0, 0, 0, 0, 0, 0};                      // the thirteen; Light, Bone and Barrier only in their book's colour
        assertEquals(FlowTrios.COUNT, books.length * 3);
        for (int id = FlowTrios.ELEMENTS * 3; id < FlowTrios.STEEL * 3 + 3; id++) assertTrue(FlowTrios.takes(id, 0xFFD94A8C, false), "a shape of its own comes in the colour of any book: " + id);
        assertTrue(FlowTrios.takes(FlowTrios.SWORD * 3, 0xFFD94A8C, false), "the same for Sword");
        for (int id = 0; id < FlowTrios.COUNT; id++) {
            if (books[id / 3] == 0) continue;
            boolean light = books[id / 3] == 0xFFFFF2A8;                                              // LIGHT_BLADE and LIGHT_FLARE are shared by many: no colour is not the Light book
            assertTrue(FlowTrios.takes(id, 0, false) != light && FlowTrios.takes(id, books[id / 3], false), "its book: " + id);
            assertEquals(id % 3 != FlowTrios.CAST || FlowTrios.puff(id), FlowTrios.takes(id, books[id / 3], true), "worn: " + id);
            assertTrue(!FlowTrios.takes(id, 0xFFD94A8C, false), "a pink chain keeps its look: " + id);
        }
        assertEquals(TransmutationFlow.FLOWERS, FlowTrios.kind(32, 0xFFFF9AD0, 77, false));
        assertEquals(TransmutationFlow.SAND, FlowTrios.kind(31, 0xFFE0C080, 77, false));
        assertEquals(FlowTrios.WORN, FlowTrios.kind(41, 0xFFC7B9A6, 77, true));
        assertEquals(FlowTrios.WORN, FlowTrios.kind(106, 0xFF82788F, 77, true), "smoke round the feet at a cast");
        assertEquals(0, FlowTrios.kind(97, 0xFFB8C2CC, 77, true), "the castle wall is never small");
        assertEquals(FlowTrios.WORN, FlowTrios.kind(50, 0xFF9BA8B9, 77, true));
        assertEquals(FlowTrios.COUNT - 3, java.util.Arrays.stream(com.newuniverse.nusmp.vfx.VfxShape.values()).mapToInt(FlowTrios::of).filter(i -> i >= 0).distinct().count(), "all but the fruit, the arms and the cage: Poison and Shadow send one shape for several things (theirPictureIsReadFromTheWay)");
    }

    /** Sand, Mist, Magma, Explosion, Storm and Steel: which picture a page gets, and the older one kept in the seed. */
    @Test
    void fiveElementsPickTheirPicture() {
        for (String magic : new String[]{"SAND", "MIST", "MAGMA", "EXPLOSION", "STORM", "STEEL", "SWORD"}) {
            for (int part = 0; part < 3; part++) {
                VfxShape own = ElementFlow.of(magic, part);
                assertEquals(magic + "_FX" + (part + 1), own.name());
                assertEquals(part, ElementFlow.part(magic, own, part > 0, false));
                assertEquals(part == ElementFlow.AREA, com.newuniverse.nusmp.vfx.SolidSpells.stands(own));
                assertEquals(VfxShape.FIRE_PILLAR, ElementFlow.before(own, ElementFlow.seed(VfxShape.FIRE_PILLAR, 20)));
                int old = FlowTrios.of(ElementFlow.before(own, 77));
                assertTrue((old < 0 || !FlowTrios.takes(old, 0xFFB8C2CC, false)) && ElementFlow.every(77) == 0, "a seed that says nothing: " + own);
            }
            assertEquals(ElementFlow.ATTACK, ElementFlow.part(magic, magic.equals("STEEL") ? VfxShape.THREAD_LINE : magic.equals("SWORD") ? VfxShape.WIND_SLASH : VfxShape.FLAME_TRAIL, false, false));
            assertEquals(-1, ElementFlow.part(magic, VfxShape.MAGIC_CIRCLE, true, true));
            assertEquals(-1, ElementFlow.part(magic, VfxShape.STORM_BOLT, false, false));
        }
        assertEquals(20, ElementFlow.every(ElementFlow.seed(VfxShape.WIND_RING, 20)));
        assertEquals(ElementFlow.AREA, ElementFlow.part("SAND", VfxShape.SAND_MAGIC, true, true), "Dust Veil");
        assertEquals(ElementFlow.IMPACT, ElementFlow.part("SAND", VfxShape.EARTH_SPIKES, true, false), "Desert Coffin");
        assertEquals(ElementFlow.AREA, ElementFlow.part("SAND", VfxShape.EARTH_SPIKES, false, false), "Sand Wall");
        assertEquals(ElementFlow.AREA, ElementFlow.part("MIST", VfxShape.MIRROR_PANE, false, false), "Mist Doubles");
        assertEquals(ElementFlow.IMPACT, ElementFlow.part("MAGMA", VfxShape.EARTH_SPIKES, false, true), "Eruption");
        assertEquals(ElementFlow.IMPACT, ElementFlow.part("STORM", VfxShape.STORM_CLOUD, true, false), "Storm Maelstrom");
        assertEquals(ElementFlow.IMPACT, ElementFlow.part("STEEL", VfxShape.EARTHFAM_BURST, true, false), "a steel blow");
        assertEquals(ElementFlow.AREA, ElementFlow.part("STEEL", VfxShape.WEAPON_CONSTRUCTS, true, true), "Steel Castle's wall");
        assertEquals(-1, ElementFlow.part("STEEL", VfxShape.WIND_GALE, false, false), "the drill of Klaus's spiral lance keeps its wind");
        assertEquals(-1, ElementFlow.part("SAND", VfxShape.THREAD_LINE, false, false), "only Steel borrowed the thread");
        assertEquals(ElementFlow.AREA, ElementFlow.part("SWORD", VfxShape.WEAPON_CONSTRUCTS, true, true), "Sword Storm");
        assertEquals(ElementFlow.IMPACT, ElementFlow.part("SWORD", VfxShape.KOTO_SWORDS, true, false), "Skyfall Blades");
        assertEquals(-1, ElementFlow.part("SWORD", VfxShape.LIGHT_BLADE, false, false), "a blade of light stays one");
        assertNull(ElementFlow.of("FLAME", 0));
        assertEquals(-1, ElementFlow.part("FLAME", VfxShape.FLAME_TRAIL, false, false), "Flame keeps its look");
    }

    /** Mirror, Earth, Poison and Shadow send a few shapes for everything: what each becomes. */
    @Test
    void theirPictureIsReadFromTheWay() {
        int mirror = FlowTrios.MIRROR * 3, earth = FlowTrios.EARTH * 3, poison = FlowTrios.POISON * 3, shadow = FlowTrios.SHADOW * 3;
        assertEquals(mirror, FlowTrios.sent(VfxShape.MIRROR_FX1, false, 9, 1, 12));
        assertEquals(mirror + 2, FlowTrios.sent(VfxShape.MIRROR_FX1, false, 0, 1.3f, 24), "a flash round the caster");
        assertEquals(-1, FlowTrios.sent(VfxShape.MIRROR_ARRAY, true, 0, 4, 800), "worn: its number says how many mirrors are left");
        assertEquals(mirror + 1, FlowTrios.sent(VfxShape.MIRROR_ARRAY, false, 0, 5, 40), "Mirrors Brigade");
        assertEquals(earth, FlowTrios.sent(VfxShape.EARTH_CLAWS, false, 8, 2.2f, 36));
        assertEquals(-1, FlowTrios.sent(VfxShape.EARTH_CLAWS, false, 0, 4, 36), "the boar's claws keep their look");
        assertEquals(-1, FlowTrios.sent(VfxShape.STONE_SPIKES, false, 2, 1.3f, 20), "Goliath's too");
        assertEquals(earth + 1, FlowTrios.sent(VfxShape.STONE_SPIKES, false, 8, 1, 40));
        assertEquals(FlowTrios.SMALL, FlowTrios.look(VfxShape.EARTHFAM_BURST, earth + 1, 1), "a blow is no Mother Earth");
        assertEquals(0, FlowTrios.look(VfxShape.EARTH_RAMPAGE, earth + 2, 18));
        assertEquals(poison, FlowTrios.sent(VfxShape.POISON_BREATH, false, 20, 1, 16));
        assertEquals(poison + 2, FlowTrios.sent(VfxShape.POISON_BREATH, false, 0, 1.2f, 22));
        assertEquals(-1, FlowTrios.sent(VfxShape.POISON_CURTAIN, false, 7, 3.2f, 160), "a wall of poison");
        assertEquals(shadow, FlowTrios.sent(VfxShape.SHADOW_POOL, false, 8, 1, 12));
        assertEquals(shadow + 1, FlowTrios.sent(VfxShape.SHADOW_POOL, false, 0, 1.4f, 30));
        assertEquals(shadow + 2, FlowTrios.sent(VfxShape.SHADOW_POOL, false, 0, 1.5f, 60), "hands that hold somebody");
        assertEquals(-1, FlowTrios.sent(VfxShape.SHADOW_POOL, false, 0, 0.8f, 22));
        assertEquals(FlowTrios.OTHER, FlowTrios.look(VfxShape.KEY_FX2, 118, 0.5));
        assertEquals(0, FlowTrios.look(VfxShape.KEY_FX2, 118, 1));
        assertTrue(!FlowTrios.takes(earth + 1, 0xFFFFB45A, false), "Goliath's cracks");
    }

    /** The single door and the ground that breaks up along a line: within the limit, whole, and gone at the end. */
    @Test
    void theOtherLooksStayUnderTheLimit() {
        MagicMesh m = new MagicMesh();
        float[][] key = {{70, 0, 3.2f, 0}, {36, 0, 0.8f, 0}}, earth = {{40, 8, 1, EarthFlow.SPIKES}, {40, 12, 1, EarthFlow.SPLIT}, {40, 18, 1.2f, EarthFlow.WAVE}, {64, 30, 1.2f, EarthFlow.WAVE}, {40, 4, 1, EarthFlow.SPIKES}, {60, 26, 1, EarthFlow.SPLIT}};
        for (int g = 0; g < 2; g++) for (float[] w : g == 0 ? key : earth) for (float detail : new float[]{1, 0.5f, 0.2f}) {
            int most = 0;
            for (float[] e : EYES) for (float t = 0; t < w[0]; t += 0.6f) {
                m.begin(e[0], e[1], e[2], 1, 0, 0, 0, 1, 0, 1, detail);
                FlowTrios.draw(m, g == 0 ? 118 : 133, t, w[0], w[1], w[2], FlowTrios.OTHER + (int) w[3]);
                most = Math.max(most, m.quads());
                for (int i = 0; i < m.quads() * 12; i++) if (!(Math.abs(m.pos[i]) < 200)) throw new AssertionError(g + " at " + t + ": " + m.pos[i]);
            }
            System.out.println((g == 0 ? "door " : "ground ") + w[3] + " " + w[1] + " at " + detail + ": " + most);
            assertTrue(most > 20 && most < (w[3] == EarthFlow.WAVE ? detail == 1 ? 1300 : detail == 0.5f ? 900 : 540 : detail < 0.5f ? 1000 : 2600), "faces: " + most);           // Mother Earth and her wave are drawn together
        }
    }

    /** A chain that holds somebody for eight seconds flies at once and is still there at the end. */
    /** What leaves the hand must not fill the view: faces close to the eye go, a long one as well whose corners are far away. */
    @Test
    void nothingRightBeforeTheEye() {
        assertEquals(0, FlowTrios.near(new float[] {-3, -0.1f, 0.4f, 3, -0.1f, 0.4f, 3, 0.1f, 0.4f, -3, 0.1f, 0.4f}));
        assertEquals(0.5f, FlowTrios.near(new float[] {0, 0, 1.2f, 0, 0, 1.2f, 0, 0, 1.2f, 0, 0, 1.2f}), 0.01f);
        assertEquals(1, FlowTrios.near(new float[] {-1, -1, 2, 1, -1, 2, 1, 1, 2, -1, 1, 2}));
        assertEquals(1, FlowTrios.near(new float[] {9, 0, 0, 9, 1, 0, 9, 1, 1, 9, 0, 1}));
        for (int id = 0; id < FlowTrios.COUNT; id++) assertTrue(!FlowTrios.ringed(id) || FlowTrios.puff(id), "ring: " + id);
    }

    @Test
    void whatHoldsStays() {
        MagicMesh m = new MagicMesh();
        for (float t : new float[]{30, 80, 150}) { m.begin(6, 4, 11, 1, 0, 0, 0, 1, 0, 1, 1); FlowTrios.draw(m, 0, t, 160, 12, 1, 0); assertTrue(m.quads() > 300, "the chain at " + t); }
        for (float t : new float[]{40, 200, 390}) { m.begin(6, 4, 11, 1, 0, 0, 0, 1, 0, 1, 1); FlowTrios.draw(m, 2, t, 400, 0, 1, 0); assertTrue(m.quads() > 300, "the chain coat at " + t); }
    }

    @Test
    void onlyTheThreeApprovedPairs() {
        assertEquals(FlowSpells.STARFALL, FlowSpells.mixed("STAR", "FLAME"));
        assertEquals(FlowSpells.GARDEN, FlowSpells.mixed("EYE", "BRIAR"));
        assertEquals(FlowSpells.FRONT, FlowSpells.mixed("STORM", "GRAVITY"));
        assertNull(FlowSpells.mixed("FLAME", "WATER"));
        assertNull(FlowSpells.mixed("STORM", "STORM"));
    }

    @Test
    void picturesAndSwitch() throws Exception {
        for (int i = MagicMesh.SIGIL_STAR; i <= MagicMesh.RUNES_SEAL; i++) assertTrue(Files.exists(Path.of("src/main/resources/assets/anime_multiverse/textures/particle/" + MagicMesh.NAMES[i] + ".png")), MagicMesh.NAMES[i]);
        String layers = "src/main/java/com/newuniverse/nusmp/vfx/client/layer/";
        for (String l : new String[]{"TimeMagicLayer", "ArcaneSpellLayer", "BornMagicLayer", "ChainLayer", "DarkFxLayer", "LightningFxLayer", "MercuryLayer", "CrystalLayer",
                "MemoryFxLayer", "SoulFxLayer", "SoulCorpseFxLayer", "SongFxLayer", "SoundFxLayer", "TransmutationLayer", "ModificationLayer", "MudLayer", "NailLayer", "ShakudoLayer",
                "ScaleLayer", "SpikeLayer", "GravityLayer", "SlashRipFxLayer", "SpatialFxLayer",
                "BloodLayer", "AirLayer", "BlackOilLayer", "BriarLayer", "BubbleLayer", "CopperLayer", "PaintingLayer", "ElementFlowLayer", "IceLayer", "PlantLayer", "SmokeLayer", "SnowLayer",
                "GlassLayer", "FungusLayer", "KeyLayer", "GelLayer", "IronLayer", "MirrorFxLayer", "MirrorLayer", "EarthSpellLayer", "EarthFamilyLayer", "ArcaneSpellLayer2"}) assertTrue(Files.readString(Path.of(layers + l + ".java")).contains("if (FlowDraw.render(inst, ctx, buf)) return;"), l + " asks visual.flowingMagic first and keeps its older look");
        assertTrue(Files.readString(Path.of("src/main/java/com/newuniverse/nusmp/grimoire/GrimoireRevampConfig.java")).contains("define(\"flowingMagic\", true)"));
    }

    /** The second layer of a skin stands a quarter pixel off the limb (2.25 / 16 from its middle, 0.25 / 16 under the shoe): gloves and boots lie outside it on every side, and the sole under it. */
    @Test
    void noClothShowsThroughGlovesAndBoots() {
        for (MagicWear w : new MagicWear[]{MagicWear.GLOVE, MagicWear.BOOT}) {
            w.read();
            for (int side = 0; side < 4; side++) for (float y = 0.03f; y < 0.42f; y += 0.013f) for (float a = -0.135f; a <= 0.136f; a += 0.03f)
                assertTrue(out(w, side % 2 * 2, 1, side < 2 ? 1 : -1, a, y) > 0.1407f, (w == MagicWear.BOOT ? "boot" : "glove") + " side " + side + " at " + a + ", " + y + ": " + out(w, side % 2 * 2, 1, side < 2 ? 1 : -1, a, y));
        }
        for (float x = -0.13f; x <= 0.13f; x += 0.02f) for (float z = -0.13f; z <= 0.13f; z += 0.02f) assertTrue(out(MagicWear.BOOT, 1, 2, -1, x, z) > 0.0157f, "sole at " + x + ", " + z + ": " + out(MagicWear.BOOT, 1, 2, -1, x, z));
    }

    /** How far out along {@code sign * axis} the outermost face over the point (a, b) lies; b runs along axis {@code up}, a along the one left. */
    private static float out(MagicWear w, int axis, int up, int sign, float a, float b) {
        int across = 3 - axis - up; float far = -9;
        for (int i = 0; i < w.kind.length; i++) for (int h = 0; h < 2 && w.kind[i] == 'L'; h++) {
            int p = i * 12, q = p + 3 + h * 3, r = q + 3;
            float ax = w.at[p + across], ay = w.at[p + up], bx = w.at[q + across] - ax, by = w.at[q + up] - ay, cx = w.at[r + across] - ax, cy = w.at[r + up] - ay, d = bx * cy - by * cx;
            if (Math.abs(d) < 1e-9f) continue;
            float u = ((a - ax) * cy - (b - ay) * cx) / d, v = (bx * (b - ay) - by * (a - ax)) / d;
            if (u >= -1e-3f && v >= -1e-3f && u + v <= 1.001f) far = Math.max(far, sign * (w.at[p + axis] * (1 - u - v) + w.at[q + axis] * u + w.at[r + axis] * v));
        }
        return far;
    }

    /** Mist and smoke end on the ground instead of being cut by it: no corner lies under the floor, and without a floor nothing changes. */
    @Test void aPuffRestsOnTheGround() {
        com.newuniverse.nusmp.vfx.client.follower.MagicMesh m = new com.newuniverse.nusmp.vfx.client.follower.MagicMesh();
        float[] low = new float[2];
        for (int k = 0; k < 2; k++) {
            FlowSoft.floor = k == 0 ? 0 : FlowSoft.AIR; low[k] = 9;
            m.begin(0, 2, 9, 1, 0, 0, 0, 1, 0, 1, 1);
            for (int i = 0; i < 9; i++) FlowSoft.puff(m, 0, 0.2f * i, 0, 1, 0xFF808080, 0xFFFFFFFF, 0.8f, i, 3 * i);
            for (int i = 0; i < m.quads() * 4; i++) low[k] = Math.min(low[k], m.pos[i * 3 + 1]);
        }
        FlowSoft.floor = FlowSoft.AIR;
        assertTrue(low[0] > -0.05f && low[1] < -0.5f, low[0] + " on the ground, " + low[1] + " in the air");
    }

    /** The avatar and party effects lie between Storm and Steel in the list: this magic must not take them. */
    @Test void othersShapesStayOthers() {
        for (VfxShape s : new VfxShape[]{VfxShape.AVATAR_FX, VfxShape.PARTY_FX}) assertEquals(-1, FlowTrios.of(s), s.name());
        for (int p = 0; p < 3; p++) assertEquals(FlowTrios.STEEL * 3 + p, FlowTrios.of(ElementFlow.of("STEEL", p)));
    }

    /** A puff the eye stands in has no hard edge: it is not drawn at all; from two and a half of its sizes on it is all there. */
    @Test void aPuffAroundTheEyeIsNotDrawn() {
        com.newuniverse.nusmp.vfx.client.follower.MagicMesh m = new com.newuniverse.nusmp.vfx.client.follower.MagicMesh();
        int[] faces = new int[2], most = new int[2];
        for (int k = 0; k < 2; k++) {
            m.begin(0, 0, k == 0 ? 2.3f : 5f, 1, 0, 0, 0, 1, 0, 1, 1);
            FlowSoft.puff(m, 0, 0, 0, 2, 0xFF808080, 0xFFFFFFFF, 0.8f, 1, 0);
            faces[k] = m.quads();
            for (int i = 0; i < faces[k] * 4; i++) most[k] = Math.max(most[k], m.col[i] >>> 24);
        }
        assertEquals(0, faces[0]);
        assertTrue(faces[1] > 0 && most[1] >= 200, faces[1] + " faces, " + most[1]);
    }
}
