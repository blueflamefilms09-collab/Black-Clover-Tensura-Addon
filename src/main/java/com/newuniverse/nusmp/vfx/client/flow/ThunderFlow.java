package com.newuniverse.nusmp.vfx.client.flow;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.newuniverse.nusmp.vfx.SolidSpells;
import com.newuniverse.nusmp.vfx.VfxShape;
import com.newuniverse.nusmp.vfx.client.VfxInstance;
import com.newuniverse.nusmp.vfx.client.VfxManager;
import com.newuniverse.nusmp.vfx.client.VfxRenderContext;
import com.newuniverse.nusmp.vfx.client.VfxVertexBuffer;
import com.newuniverse.nusmp.vfx.client.follower.MagicMesh;
import com.newuniverse.nusmp.vfx.client.layer.FollowerFxLayer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.Map;

import static com.newuniverse.nusmp.vfx.client.follower.MagicMesh.smooth;

/**
 * Puts {@link ThunderAwakening}, {@link ThunderFang}, {@link ThunderStep}, {@link ThunderPounce}, {@link ThunderDomain}, {@link CatReflex}, {@link ShadowProwl}, {@link PredatorMark}, {@link StormCharge} and {@link CelestialRoar} into the world for {@code BlackThunderLayer}: where it stands, how much room it has, the darkened light, the cat's arms and the sound. {@code visual.flowingMagic} off = the layer draws its older look.
 * Cost: at most 2,600 faces for the first awakening of a frame, half the detail for the next two, a fifth for the rest; about 580 for an aura (the first four), then less; both less with the distance. A bite counts like an awakening for its 31 ticks and is about 60 faces after that; a step counts like one for its 26. A pounce is about 430 faces for 14 ticks (the first three of a frame), then less. A domain is about 1,190 faces for the first of a frame, a strike of it about 650 for 20 ticks. A dodge is about 210 faces for 25 ticks. A prowl is about 600 faces for 24 ticks (the first two of a frame), its first blow about 440 for 18; the dark edge of your own view is 240, for yourself alone. Render thread only.
 */
public final class ThunderFlow {
    private ThunderFlow() {}

    /** One awakening: the ground it stands on, which way it looks, how large it can be here, and how far ahead your own eyes see it. */
    private record Stage(VfxInstance inst, Vec3 ground, float yaw, float scale, float ahead) {}
    /** The aura an entity wears: its newest packet, since when, and when it was last drawn. */
    private static final class Worn { VfxInstance inst; float since, seen = -100; }

    /** One bite: where the foe's feet are (its last place if it is gone), which way the cat struck, how large the fangs are for this foe, where the claw was (in the stage's own measure), and when the marks go out. */
    private static final class Bite {
        final VfxInstance inst; final float yaw, scale, tall, deep, raised, clawX, clawY, clawZ;
        Vec3 at; float turn, last;
        Bite(VfxInstance inst, Entity foe) {
            Vec3 eye = inst.payload.from(), mid = inst.payload.to(), way = mid.subtract(eye);
            float high = foe == null ? 1.8f * inst.payload.power() : foe.getBbHeight(), wide = foe == null ? 0.6f : foe.getBbWidth();
            this.inst = inst; at = mid.subtract(0, high / 2, 0); last = inst.duration;
            yaw = (float) Math.atan2(way.x, way.z);
            scale = Math.clamp(Math.max(high / 2, wide / 0.8f), 0.45f, 3f);
            tall = Math.clamp(high / scale, 0.5f, 2f); deep = Math.clamp(wide / 2 / scale, 0.3f, 0.4f);
            raised = Math.max(0, high / 2 - scale);                                                 // a giant is bitten round its middle
            boolean mine = eyes((int) inst.seed);
            float reach = (float) way.horizontalDistance(), side = mine ? 0.62f : 0.34f, down = mine ? 0.67f : 0.37f, out = mine ? 0.75f : 0.5f;
            clawX = -side / scale; clawY = (float) (eye.y - down - at.y - raised) / scale; clawZ = (out - reach) / scale;
        }
        /** The cat's or the foe's own eyes. */
        static boolean own(VfxInstance inst) { return eyes((int) inst.seed) || eyes(inst.payload.followEntity()); }
        private static boolean eyes(int id) {
            Minecraft mc = Minecraft.getInstance();
            return mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() != null && mc.getCameraEntity().getId() == id;
        }
    }

    /** One Blackbolt Step: from the feet to the feet, the ground under every print (looked for once), the room for the slashes, and whom the bolt went through. */
    private static final class Step {
        final VfxInstance inst; final Vec3 from; final float yaw, far, rise, room, tilt; final boolean landed, own;
        final float[] floor = new float[5], when = new float[4], size = new float[4]; final Entity[] foes = new Entity[4]; final Vec3[] at = new Vec3[4]; int hits;
        Step(ClientLevel level, VfxInstance inst) {
            this.inst = inst; from = inst.payload.from().subtract(0, 0.9, 0);
            Vec3 to = inst.payload.to().subtract(0, 0.9, 0), way = to.subtract(from);
            Entity cat = level.getEntity((int) inst.seed);
            own = Bite.eyes((int) inst.seed);
            far = (float) way.horizontalDistance(); rise = (float) way.y;
            yaw = far > 0.05f || cat == null ? (float) Math.atan2(way.x, way.z) : -(float) Math.toRadians(cat.getYRot());
            int n = ThunderStep.count((float) way.length());
            for (int i = 0; i < n; i++) {
                Vec3 p = from.add(way.scale((i + 0.75) / (n + 0.2)));
                double down = free(level, p.add(0, 1.05, 0), new Vec3(0, -1, 0), 2.35, -1);
                floor[i] = down < 0 ? Float.NaN : (float) (p.y + 1.05 - down - from.y);
            }
            landed = free(level, to.add(0, 0.5, 0), new Vec3(0, -1, 0), 0.8, -1) >= 0;
            tilt = own ? -(float) Math.toRadians(Math.clamp(cat.getXRot(), -80f, 80f)) : 0;
            Vec3 look = new Vec3(Math.sin(yaw) * Math.cos(tilt), Math.sin(tilt), Math.cos(yaw) * Math.cos(tilt));
            float ahead = own ? 3.2f : 1.25f;
            room = Math.max(0.5f, (float) free(level, to.add(0, own ? 1.62 : 1.15, 0), look, ahead + 0.3, ahead + 0.3) - 0.3f);
            for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, new AABB(from, to).inflate(1.5), e -> e != cat && e.hurtTime > 0)) {      // the blow was told to the client right before the step
                Vec3 mid = e.getBoundingBox().getCenter();
                double f = Math.clamp(mid.subtract(from).dot(way) / Math.max(0.01, way.lengthSqr()), 0, 1);
                if (hits == 4 || mid.distanceTo(from.add(way.scale(f)).add(0, 0.9, 0)) > 2.5 + e.getBbWidth()) continue;
                when[hits] = ThunderStep.LAND * (float) f; size[hits] = Math.clamp(e.getBbHeight() / 1.8f, 0.5f, 2f); at[hits] = mid; foes[hits++] = e;
            }
        }
    }

    /** The hunting ground of a cat: its newest packet, since when, which way it was opened, and the ground under the ring, looked for a few places a tick and followed softly. It glides after the cat and stays down when the cat jumps. */
    private static final class Land {
        VfxInstance inst; float since, seen = -100, yaw; Vec3 at; long looked; int next;
        final double[] found = new double[ThunderDomain.FLOOR.length], shown = new double[found.length];
        void look(ClientLevel level, float reach, double feet, int places) {
            for (int k = 0; k < places; k++, next = (next + 1) % found.length) {
                double a = Math.PI * 2 * next / found.length + yaw, x = at.x + Math.sin(a) * reach, z = at.z + Math.cos(a) * reach;
                found[next] = height(level, x, feet, z);
            }
        }
    }
    private static double height(ClientLevel level, double x, double feet, double z) {
        double down = free(level, new Vec3(x, feet + 1.2, z), new Vec3(0, -1, 0), 5.7, -1), up = 1.2;
        if (down >= 0 && down < 0.01) { down = free(level, new Vec3(x, feet + 3.6, z), new Vec3(0, -1, 0), 2.5, -1); up = 3.6; }       // inside a hill: on top of it
        return down < 0.01 ? feet : feet + up - down;                                               // inside a wall, or over an abyss: as high as the cat stands
    }
    /** One strike of a domain: the ground under the foe, how high the cloud can hang, how large the foe is. */
    private static final class Strike {
        final VfxInstance inst; final Vec3 at; final float yaw, sky, foe; final boolean landed;
        Strike(ClientLevel level, VfxInstance inst) {
            this.inst = inst;
            Vec3 feet = inst.payload.from(), way = feet.subtract(inst.payload.to());
            Entity e = level.getEntity(inst.payload.followEntity());
            float tall = e == null ? 1.8f : e.getBbHeight();
            double down = free(level, feet.add(0, 0.3, 0), new Vec3(0, -1, 0), 3.3, -1);
            landed = down >= 0;
            at = landed ? feet.add(0, 0.3 - down, 0) : feet;
            float head = (float) (feet.y - at.y) + tall, want = Math.max(6.5f, head + 3.5f);
            sky = Math.max(head + 0.4f, head - 0.2f + (float) free(level, feet.add(0, tall - 0.2, 0), new Vec3(0, 1, 0), want - head + 0.8, want - head + 0.8) - 0.6f);
            foe = Math.clamp(tall / 1.8f, 0.5f, 2.5f);
            yaw = (float) Math.atan2(way.x, way.z);                                                 // its eyes look towards the cat
        }
    }

    /** One dodge: where she stood, the foe's way, which side has room for the shadow, the ground under the small cat, and the ground under her now. */
    private static final class Dodge {
        final VfxInstance inst; final Vec3 at; final float yaw, side, foe, size, room; final double floor; final boolean own, landed;
        Vec3 home;
        Dodge(ClientLevel level, VfxInstance inst) {
            this.inst = inst; at = home = inst.payload.from();
            Vec3 way = inst.payload.to().subtract(at);
            Entity cat = level.getEntity(inst.payload.followEntity());
            own = Bite.eyes(inst.payload.followEntity());
            yaw = way.horizontalDistance() > 0.05 || cat == null ? (float) Math.atan2(way.x, way.z) : -(float) Math.toRadians(cat.getYRot());
            size = cat instanceof LivingEntity e ? Math.clamp(e.getScale(), 0.4f, 3f) : 1;
            foe = Math.max(0.8f, (float) way.horizontalDistance() / size);
            float first = (inst.seed & 1) == 0 ? 1 : -1, here = room(level, first), there = here < 0.95f ? room(level, -first) : 0;
            side = there > here ? -first : first; room = Math.max(here, there);
            place();
            Vec3 land = spot(CatReflex.cx, 0.6f, CatReflex.cz);
            double down = free(level, land, new Vec3(0, -1, 0), 0.6 * size + 3, -1);
            landed = down >= 0; floor = landed ? land.y - down - at.y : 0;
        }
        private Vec3 spot(float x, float y, float z) { double s = Math.sin(yaw), c = Math.cos(yaw); return at.add((x * c + z * s) * size, y * size, (z * c - x * s) * size); }
        /** How much of the way to the shadow and to the small cat is free on that side, 0.25..1. */
        private float room(ClientLevel level, float to) {
            CatReflex.side = to; CatReflex.foe = foe; CatReflex.stand(own, 1);
            return Math.max(0.25f, Math.min(clear(level, 1, CatReflex.sx, CatReflex.sz), clear(level, 0.6f, CatReflex.cx, CatReflex.cz)));
        }
        private float clear(ClientLevel level, float high, float x, float z) {
            Vec3 from = spot(0, high, 0), to = spot(x, high, z).subtract(from);
            double far = to.length(), edge = 0.35 * size;
            return (float) Math.clamp((free(level, from, to.scale(1 / far), far + edge, far + edge) - edge) / far, 0, 1);
        }
        void place() { CatReflex.side = side; CatReflex.foe = foe; CatReflex.stand(own, room); }
    }

    /** She goes into her shadow: it stays under her until she is gone, then it stays behind (it must not give her away). */
    private static final class Prowl {
        final VfxInstance inst; final float size; Vec3 at; boolean left;
        Prowl(ClientLevel level, VfxInstance inst) {
            this.inst = inst;
            Vec3 p = inst.payload.from();
            at = p.add(0, 0.3 - free(level, p.add(0, 0.3, 0), new Vec3(0, -1, 0), 3.3, 0.3), 0);
            size = level.getEntity(inst.payload.followEntity()) instanceof LivingEntity e ? Math.clamp(e.getScale(), 0.4f, 3f) : 1;
        }
    }
    /** Her first blow out of the shadow: the foe, its size, and how much room there is behind and above it for the great cat. */
    private static final class Ambush {
        final VfxInstance inst; final float yaw, foe, wide, big, back; Vec3 at;
        Ambush(ClientLevel level, VfxInstance inst) {
            this.inst = inst;
            Vec3 feet = inst.payload.from(), way = feet.subtract(inst.payload.to());
            Entity e = level.getEntity(inst.payload.followEntity());
            foe = Math.clamp(e == null ? 1 : e.getBbHeight() / 1.8f, 0.5f, 2.5f); wide = Math.clamp(e == null ? 0.3f : e.getBbWidth() / 2, 0.2f, 1.5f);
            yaw = (float) Math.atan2(way.x, way.z);
            at = feet.add(0, 0.3 - free(level, feet.add(0, 0.3, 0), new Vec3(0, -1, 0), 3.3, 0.3), 0);
            float want = Math.max(1.1f * ShadowProwl.size(foe), wide + 0.6f);
            back = Math.max(wide + 0.3f, Math.min(want, (float) free(level, at.add(0, 1, 0), new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), want + 0.2, want + 0.2) - 0.2f));
            big = Math.max(0.5f, Math.min(ShadowProwl.size(foe), (float) free(level, at.add(0, 0.5, 0), new Vec3(0, 1, 0), 7, 7) / 2.9f + 0.17f));
        }
    }

    /** The tails of a cat: how many, since when the last one, how much she runs and lies (followed softly), and where her body was drawn in this frame. */
    private static final class Tails { VfxInstance inst; int n; float since, seen, run, lie; boolean posed; final Matrix4f body = new Matrix4f(); }
    /** The tails let go: the foe, where its middle was last, its half width and its size. */
    private static final class Lash {
        final VfxInstance inst; final int n; final float wide, foe; Vec3 at;
        Lash(ClientLevel level, VfxInstance inst) {
            this.inst = inst; n = Math.clamp(Math.round(-inst.payload.power()), 1, 9); at = inst.payload.to();
            Entity e = level.getEntity((int) inst.seed);
            wide = Math.clamp(e == null ? 0.3f : e.getBbWidth() / 2, 0.15f, 1.5f); foe = Math.clamp(e == null ? 1 : e.getBbHeight() / 1.8f, 0.5f, 2f);
        }
    }
    /** The mark on a foe: how many pieces, whether the last one is new, its size, where her hand was, and since when it is lost (-1 = it holds). */
    private static final class Mark {
        final VfxInstance inst; final int pieces; final boolean fresh; final float yaw, foe, wide, handX, handY, handZ; Vec3 at; float lost = -1;
        Mark(ClientLevel level, VfxInstance inst, Mark old) {
            this.inst = inst; at = inst.payload.from();
            int id = inst.payload.followEntity(), cat = (int) inst.seed;
            Entity e = level.getEntity(id), c = level.getEntity(cat);
            pieces = Math.clamp((int) inst.payload.power(), 1, 5);
            fresh = pieces < 5 || old == null || old.pieces < 5 || old.lost >= 0 || old.inst.payload.followEntity() != id;
            float tall = e == null ? 10 * (inst.payload.power() - (int) inst.payload.power()) : e.getBbHeight();
            foe = Math.clamp(tall / 1.8f, 0.3f, 2.5f); wide = Math.clamp(e == null ? 0.3f : e.getBbWidth() / 2, 0.15f, 1.5f);
            Vec3 way = c == null ? new Vec3(0, 0, 1.9) : at.subtract(c.position());
            yaw = (float) Math.atan2(way.x, way.z);
            boolean mine = Bite.eyes(cat);
            handX = mine ? -0.62f : -0.34f; handY = (float) -way.y + (mine ? 0.95f : 1.2f); handZ = (mine ? 0.75f : 0.5f) - (float) way.horizontalDistance();
        }
    }

    /** One roar: the ground she calls on (and round her, looked for once), and where the head of stars has room: over her, or in front of her own eyes the way she looks, nearer and smaller before a wall. */
    private static final class Shout {
        final VfxInstance inst; final Vec3 at; final float yaw, reach, size, bow, x, y, z; final boolean own; final float[] level = new float[CelestialRoar.LEVEL.length];
        Shout(ClientLevel world, VfxInstance inst) {
            this.inst = inst;
            Vec3 feet = inst.payload.from(), way = inst.payload.to().subtract(feet), down = new Vec3(0, -1, 0), up = new Vec3(0, 1, 0);
            Entity cat = world.getEntity((int) inst.seed);
            own = cat != null && Bite.eyes((int) inst.seed);
            yaw = (float) Math.atan2(way.x, way.z); reach = 8 * inst.payload.power();
            at = feet.add(0, 0.1 - free(world, feet.add(0, 0.1, 0), down, 3, 0.1), 0);
            for (int i = 0; i < CelestialRoar.WAYS; i++) for (int j = 0; j < 3; j++) {
                double a = Math.PI * 2 * i / CelestialRoar.WAYS + yaw, d = reach * (j + 1) / 3;
                level[i * 3 + j] = (float) (height(world, at.x + Math.sin(a) * d, at.y, at.z + Math.cos(a) * d) - at.y);
            }
            float rise = (float) (feet.y - at.y);
            if (own) {
                float tilt = 0.31f - (float) Math.toRadians(Math.clamp(cat.getXRot(), -45f, 50f)), big = 1.95f, far = 7.5f;
                Vec3 eye = feet.add(0, cat.getEyeHeight(), 0), ahead = new Vec3(Math.sin(yaw) * Math.cos(tilt), Math.sin(tilt), Math.cos(yaw) * Math.cos(tilt)), side = new Vec3(Math.cos(yaw), 0, -Math.sin(yaw)), high = ahead.cross(side);
                float room = 1;
                for (int i = 0; i < 5; i++) {                                                       // its middle, chin, crown and both cheeks
                    Vec3 to = ahead.scale(far).add(high.scale(i == 1 ? -1.3 * big : i == 2 ? 1.3 * big : 0)).add(side.scale(i == 3 ? -1.2 * big : i == 4 ? 1.2 * big : 0));
                    double l = to.length();
                    room = Math.min(room, (float) ((free(world, eye, to.scale(1 / l), l + 0.5, l + 0.5) - 0.5) / l));
                }
                room = Math.max(0.28f, room);
                size = big * room; bow = tilt - 0.19f; x = 0.2f * room; y = rise + cat.getEyeHeight() + (float) Math.sin(tilt) * far * room; z = (float) Math.cos(tilt) * far * room;
            } else {
                float tall = cat == null ? 1.8f : cat.getBbHeight(), roof = tall - 0.6f + (float) free(world, feet.add(0, tall - 0.6, 0), up, 6.5, 6.5) - 0.2f;
                size = Math.clamp((roof - tall - 0.2f) / 2.5f, 0.5f, 1.75f); bow = 0.28f; x = 0;
                float over = Math.min(tall + 2.9f, roof - 1.25f * size), want = 0.3f + 1.1f * (1.75f - size);      // under a low roof it hangs before her, not in her
                y = rise + over; z = Math.max(0, Math.min(want, (float) free(world, feet.add(0, over, 0), new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), want + size, want + size) - 0.7f * size));
            }
        }
        Vec3 head() { double s = Math.sin(yaw), c = Math.cos(yaw); return at.add(x * c + z * s, y, z * c - x * s); }
    }
    /** The chain of stars on one foe: where the foe is, how large, where its star comes from, when the voice reaches it, and since when it is not needed any more (-1 = it holds). */
    private static final class Chain {
        final VfxInstance inst; final float wide, high, born; final Vec3 from; Vec3 at; float lost = -1;
        Chain(ClientLevel level, VfxInstance inst) {
            this.inst = inst; at = inst.payload.from();
            Entity e = level.getEntity(inst.payload.followEntity());
            wide = Math.clamp(e == null ? 0.3f : e.getBbWidth() / 2, 0.15f, 1.5f); high = Math.clamp(e == null ? 1.8f : e.getBbHeight(), 0.5f, 4f);
            Shout s = SHOUTS.get((int) inst.seed);
            from = s == null || s.inst.age() > 5 ? inst.payload.to().add(0, 4, 0) : s.head().subtract(0, 0.35 * s.size, 0);
            CelestialRoar.reach = -8 * inst.payload.power();
            born = CelestialRoar.when((float) at.subtract(inst.payload.to()).horizontalDistance());
        }
    }

    private static final Map<Integer, Stage> STAGES = new HashMap<>();
    private static final Map<Integer, Worn> WORN = new HashMap<>();
    /** By the cat that bites (the payload's seed is its id): it has one bite at a time. */
    private static final Map<Integer, Bite> BITES = new HashMap<>();
    /** By the cat that steps, the same way. */
    private static final Map<Integer, Step> STEPS = new HashMap<>();
    /** By the cat whose domain it is. */
    private static final Map<Integer, Land> LANDS = new HashMap<>();
    /** By the seed of the packet: one a second for each cat. */
    private static final Map<Long, Strike> STRIKES = new HashMap<>();
    /** By the cat that dodged. */
    private static final Map<Integer, Dodge> DODGES = new HashMap<>();
    /** By the cat that goes into the shadow. */
    private static final Map<Integer, Prowl> PROWLS = new HashMap<>();
    /** By the cat that struck out of it (the payload's seed is its id). */
    private static final Map<Integer, Ambush> AMBUSHES = new HashMap<>();
    /** By the cat whose prey it is (the payload's seed is its id): it has one prey at a time. */
    private static final Map<Integer, Mark> MARKS = new HashMap<>();
    /** By the cat that holds charges, and by the cat that lets them go. */
    private static final Map<Integer, Tails> TAILS = new HashMap<>();
    private static final Map<Integer, Lash> LASHES = new HashMap<>();
    /** By the cat that roars, and by the foe that is held. */
    private static final Map<Integer, Shout> SHOUTS = new HashMap<>();
    private static final Map<Integer, Chain> CHAINS = new HashMap<>();
    private static final SoundEvent SOUND = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_cat.awaken")), FANG = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_cat.fang")), DASH = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("anime_multiverse", "black_cat.step"));
    private static final Matrix4f AT = new Matrix4f(), BACK = new Matrix4f(), FLAT = new Matrix4f();
    private static final Vector3f CAT = new Vector3f();
    private static final float OWN_TURN = 2.45f, OWN_BOW = 0.45f, OWN_LOOK = (float) Math.PI - 0.42f, DARK = 0.52f, BITE_DARK = 0.30f;
    private static int frame, stages, auras, bites, steps, pounces, lands, strikes, dodges, prowls, marks, storms, shouts, chains;

    public static boolean takes(VfxShape s) { return (s == VfxShape.BLACK_THUNDER_BURST || s == VfxShape.BLACK_THUNDER_AURA || s == VfxShape.BLACK_THUNDER_FANG || s == VfxShape.BLACK_THUNDER_STEP || s == VfxShape.BLACK_THUNDER_ARC || s == VfxShape.CAT_SOVEREIGN_DOMAIN || s == VfxShape.CAT_SOVEREIGN_STRIKE || s == VfxShape.CAT_REFLEX || s == VfxShape.CAT_SHADOW_PROWL || s == VfxShape.CAT_PREDATOR_MARK || s == VfxShape.CAT_STORM_CHARGE || s == VfxShape.CAT_CELESTIAL_ROAR || s == VfxShape.CAT_SWORD_BOND) && SolidSpells.flowing(); }
    public static void clear() { STAGES.clear(); WORN.clear(); BITES.clear(); STEPS.clear(); LANDS.clear(); STRIKES.clear(); DODGES.clear(); PROWLS.clear(); AMBUSHES.clear(); MARKS.clear(); TAILS.clear(); LASHES.clear(); SHOUTS.clear(); CHAINS.clear(); BondFlow.clear(); hiddenTill = 0; veil = 0; }
    public static int planCost(VfxInstance inst, double distance) { return inst.shape == VfxShape.CAT_SWORD_BOND ? BondFlow.planCost(inst, distance) : inst.shape == VfxShape.CAT_CELESTIAL_ROAR && inst.payload.power() < 0 ? distance > 32 ? 400 : inst.age() < 30 ? 780 : 600 : inst.shape == VfxShape.BLACK_THUNDER_ARC ? distance > 32 ? 900 : 1800 : inst.shape == VfxShape.CAT_SOVEREIGN_STRIKE ? distance > 32 ? 1400 : 2700 : inst.shape == VfxShape.CAT_REFLEX ? 1000 : inst.shape == VfxShape.CAT_SHADOW_PROWL ? 2600 : inst.shape == VfxShape.CAT_PREDATOR_MARK ? inst.age() < 12 ? 2800 : 2000 : inst.shape == VfxShape.CAT_STORM_CHARGE ? (int) (inst.payload.power() < 0 ? 1200 - 440 * inst.payload.power() : 500 + 320 * inst.payload.power()) : inst.shape == VfxShape.BLACK_THUNDER_FANG && inst.age() > ThunderFang.GONE ? 400 : inst.shape != VfxShape.BLACK_THUNDER_AURA ? FlowDraw.planCost(distance) : distance > 48 ? 700 : 2400; }

    public static void spawn(VfxInstance inst) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null || !takes(inst.shape)) return;
        if (inst.shape == VfxShape.CAT_SWORD_BOND) { BondFlow.spawn(inst); return; }
        if (inst.shape == VfxShape.BLACK_THUNDER_ARC) {                                             // a pounce keeps nothing: several run at once, and one of them is heard; the one of the Storm Charge (1.6) has the lash
            Vec3 to = inst.payload.to();
            if (inst.payload.power() < 1.5f && heard != level.getGameTime() && to.distanceToSqr(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) < 256) { heard = level.getGameTime(); sound(level, to, "pounce", 0.8f, 1); }
            return;
        }
        int id = inst.payload.followEntity();
        if (inst.shape == VfxShape.BLACK_THUNDER_AURA) {
            WORN.values().removeIf(w -> w.inst.done());
            WORN.computeIfAbsent(id, k -> new Worn()).inst = inst;
            return;
        }
        if (inst.shape == VfxShape.CAT_SOVEREIGN_DOMAIN) {
            LANDS.values().removeIf(w -> w.inst.done());
            LANDS.computeIfAbsent(id, k -> new Land()).inst = inst;
            return;
        }
        if (inst.shape == VfxShape.CAT_SOVEREIGN_STRIKE) {
            STRIKES.values().removeIf(s -> s.inst.done());
            STRIKES.put(inst.seed, new Strike(level, inst));
            return;
        }
        if (inst.shape == VfxShape.CAT_REFLEX) {
            DODGES.values().removeIf(d -> d.inst.done());
            DODGES.put(id, new Dodge(level, inst));
            return;
        }
        if (inst.shape == VfxShape.CAT_SHADOW_PROWL) {
            Entity me = Minecraft.getInstance().player;
            if (inst.payload.power() > 0) {                                                         // the seconds she stays unseen
                PROWLS.values().removeIf(p -> p.inst.done());
                PROWLS.put(id, new Prowl(level, inst));
                if (me != null && me.getId() == id) { hiddenFrom = level.getGameTime(); hiddenTill = hiddenFrom + (long) (inst.payload.power() * 20); }
                return;
            }
            AMBUSHES.values().removeIf(a -> a.inst.done());
            AMBUSHES.put((int) inst.seed, new Ambush(level, inst));
            Prowl p = PROWLS.get((int) inst.seed);
            if (p != null) p.left = true;
            if (me != null && me.getId() == (int) inst.seed) hiddenTill = 0;
            return;
        }
        if (inst.shape == VfxShape.CAT_STORM_CHARGE) {
            TAILS.values().removeIf(w -> w.inst.done());
            LASHES.values().removeIf(l -> l.inst.done());
            if (inst.payload.power() < 0) {
                Tails w = TAILS.remove(id);
                if (w != null) w.inst.expire();
                LASHES.put(id, new Lash(level, inst));
                return;
            }
            Tails w = TAILS.computeIfAbsent(id, k -> new Tails());
            int n = Math.clamp(Math.round(inst.payload.power()), 1, 9);
            if (n > w.n) w.since = level.getGameTime() % 24000;
            w.n = n;
            if (w.inst != null) w.inst.expire();                                                    // only the newest is drawn
            w.inst = inst;
            return;
        }
        if (inst.shape == VfxShape.CAT_CELESTIAL_ROAR) {
            SHOUTS.values().removeIf(s -> s.inst.done());
            CHAINS.values().removeIf(c -> c.inst.done());
            if (inst.payload.power() > 0) { SHOUTS.put((int) inst.seed, new Shout(level, inst)); return; }
            Chain old = CHAINS.put(id, new Chain(level, inst));
            if (old != null) old.inst.expire();                                                     // two cats, one foe: one chain
            return;
        }
        if (inst.shape == VfxShape.CAT_PREDATOR_MARK) {
            MARKS.values().removeIf(k -> k.inst.done());
            Mark old = MARKS.get((int) inst.seed);
            if (inst.payload.power() == 0) { if (old != null && old.lost < 0) old.lost = old.inst.age(); return; }
            if (old != null) old.inst.expire();                                                     // one running effect for each cat, however fast she strikes
            Mark k = new Mark(level, inst, old);
            MARKS.put((int) inst.seed, k);
            if (k.fresh) sound(level, k.at, k.pieces < 5 ? "mark" : "mark_full", k.pieces < 5 ? 0.6f : 0.9f, k.pieces < 5 ? (float) Math.pow(2, (k.pieces - 1) / 6f) : 1);      // two half tones up with every piece
            return;
        }
        if (inst.shape == VfxShape.BLACK_THUNDER_FANG) {
            BITES.values().removeIf(b -> b.inst.done());
            Bite b = new Bite(inst, level.getEntity(id));
            BITES.put((int) inst.seed, b);
            level.playLocalSound(b.at.x, b.at.y + 1, b.at.z, FANG, SoundSource.PLAYERS, 1.4f, 1f, false);
            return;
        }
        if (inst.shape == VfxShape.BLACK_THUNDER_STEP) {
            STEPS.values().removeIf(s -> s.inst.done());
            STEPS.put((int) inst.seed, new Step(level, inst));
            Vec3 at = inst.payload.to();
            level.playLocalSound(at.x, at.y, at.z, DASH, SoundSource.PLAYERS, 1.2f, 1f, false);
            return;
        }
        STAGES.values().removeIf(s -> s.inst.done());
        Stage s = stage(level, inst);
        STAGES.put(id, s);
        level.playLocalSound(s.ground.x, s.ground.y + 2, s.ground.z, SOUND, SoundSource.PLAYERS, 2f, 1f, false);
    }

    private static long heard;
    static void sound(ClientLevel level, Vec3 at, String name, float volume, float pitch) { level.playLocalSound(at.x, at.y + 1, at.z, com.newuniverse.nusmp.sound.NUSounds.BLACK_CAT.get(name).value(), SoundSource.PLAYERS, volume, pitch, false); }

    /** Four short looks round the place, once for each awakening: the ground under it, the ceiling (a low one makes all of it smaller) and the wall ahead. */
    private static Stage stage(ClientLevel level, VfxInstance inst) {
        Vec3 at = inst.payload.from(), way = inst.payload.to().subtract(at);
        float yaw = (float) Math.atan2(way.x, way.z);
        Vec3 ground = new Vec3(at.x, at.y + 0.1 - free(level, at.add(0, 0.1, 0), new Vec3(0, -1, 0), 3, 0.1), at.z);
        float scale = Math.clamp((float) free(level, ground.add(0, 0.5, 0), new Vec3(0, 1, 0), 6.5, 6.5) / 6f, 0.4f, 1f);
        float ahead = Math.clamp((float) free(level, ground.add(0, 1.6 * scale, 0), new Vec3(Math.sin(yaw), 0, Math.cos(yaw)), 9, 9) - 2.2f * scale, 1.5f, 6.6f * scale);
        return new Stage(inst, ground, yaw, scale, ahead);
    }
    private static double free(ClientLevel level, Vec3 from, Vec3 way, double far, double none) {
        HitResult hit = level.clip(new ClipContext(from, from.add(way.scale(far)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS ? none : hit.getLocation().distanceTo(from);
    }

    /** Draws the effect and says so, or false = the layer draws its older look. */
    public static boolean render(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        if (!takes(inst.shape)) return false;
        if (frame != VfxManager.frame()) { frame = VfxManager.frame(); stages = auras = bites = steps = pounces = lands = strikes = dodges = prowls = marks = storms = shouts = chains = 0; }
        if (inst.shape == VfxShape.BLACK_THUNDER_FANG) { bite(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.BLACK_THUNDER_STEP) { step(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.BLACK_THUNDER_ARC) { pounce(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_SOVEREIGN_DOMAIN) { domain(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_SOVEREIGN_STRIKE) { strike(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_REFLEX) { dodge(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_SHADOW_PROWL) { if (inst.payload.power() > 0) prowl(inst, ctx, buf); else ambush(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_STORM_CHARGE) { if (inst.payload.power() < 0) lash(inst, ctx, buf); else tails(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_CELESTIAL_ROAR) { if (inst.payload.power() < 0) chain(inst, ctx, buf); else shout(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_PREDATOR_MARK) { mark(inst, ctx, buf); return true; }
        if (inst.shape == VfxShape.CAT_SWORD_BOND) { BondFlow.render(inst, ctx, buf); return true; }
        int id = inst.payload.followEntity();
        Stage s = STAGES.get(id);
        boolean own = FollowerFxLayer.ownEyes(inst);
        if (inst.shape == VfxShape.BLACK_THUNDER_AURA) { aura(inst, ctx, buf, WORN.get(id), s, own); return true; }
        if (s == null || s.inst != inst) return true;                                              // called again before it was over: the newer one is drawn
        float t = inst.ageTicks(ctx.partialTick);
        AT.translation((float) (s.ground.x - ctx.camPos.x), (float) (s.ground.y - ctx.camPos.y), (float) (s.ground.z - ctx.camPos.z)).rotateY(s.yaw);
        if (own) AT.translate(0, 0, s.ahead).rotateY(OWN_TURN);                                     // over your own head you would see none of it
        AT.scale(s.scale);
        Vec3 now = inst.from(ctx);
        CAT.set(0);
        if (now.distanceToSqr(s.ground) < 32 * 32) AT.invertAffine(BACK).transformPosition((float) (now.x - ctx.camPos.x), (float) (now.y - ctx.camPos.y), (float) (now.z - ctx.camPos.z), CAT);
        int nth = stages++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(s.ground.distanceTo(ctx.camPos)));
        ThunderAwakening.bow = own ? OWN_BOW : 0;
        ThunderAwakening.draw(FlowDraw.MESH, t, CAT.x, CAT.y, CAT.z);
        FlowDraw.put(AT, buf);
        return true;
    }
    /** It goes where the foe goes; the marks turn with its body, and go out when it dies or leaves. */
    private static void bite(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Bite b = BITES.get((int) inst.seed);
        if (b == null || b.inst != inst) return;
        float t = inst.ageTicks(ctx.partialTick);
        Entity foe = ctx.level.getEntity(inst.payload.followEntity());
        if (foe != null) b.at = foe.getPosition(ctx.partialTick);
        if (foe instanceof LivingEntity e) b.turn = -(float) Math.toRadians(Mth.rotLerp(ctx.partialTick, e.yBodyRotO, e.yBodyRot)) - b.yaw;
        if (foe == null || !foe.isAlive() || foe.isInvisible()) b.last = Math.min(b.last, Math.max(t, ThunderFang.RIP) + 10);
        AT.translation((float) (b.at.x - ctx.camPos.x), (float) (b.at.y + b.raised - ctx.camPos.y), (float) (b.at.z - ctx.camPos.z)).rotateY(b.yaw).scale(b.scale);
        int nth = t > ThunderFang.GONE ? 0 : bites++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(b.at.distanceTo(ctx.camPos)));
        ThunderFang.tall = b.tall; ThunderFang.deep = b.deep; ThunderFang.turn = b.turn; ThunderFang.clawX = b.clawX; ThunderFang.clawY = b.clawY; ThunderFang.clawZ = b.clawZ; ThunderFang.claw = 1 / b.scale;
        ThunderFang.draw(FlowDraw.MESH, t, b.last, Bite.own(inst));
        FlowDraw.put(AT, buf);
    }
    /** The way stays where it was run; only the claw marks go with those who were hit. */
    private static void step(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Step s = STEPS.get((int) inst.seed);
        if (s == null || s.inst != inst) return;                                                    // stepped again: the newer one is drawn
        double sin = Math.sin(s.yaw), cos = Math.cos(s.yaw);
        for (int i = 0; i < s.hits; i++) {
            Entity e = s.foes[i];
            if (!e.isRemoved()) s.at[i] = e.getPosition(ctx.partialTick).add(0, e.getBbHeight() / 2, 0);
            Vec3 d = s.at[i].subtract(s.from);
            ThunderStep.HIT[i * 5] = (float) (d.x * cos - d.z * sin); ThunderStep.HIT[i * 5 + 1] = (float) d.y; ThunderStep.HIT[i * 5 + 2] = (float) (d.x * sin + d.z * cos);
            ThunderStep.HIT[i * 5 + 3] = s.size[i]; ThunderStep.HIT[i * 5 + 4] = s.when[i];
        }
        ThunderStep.hits = s.hits; ThunderStep.far = s.far; ThunderStep.rise = s.rise; ThunderStep.room = s.room; ThunderStep.tilt = s.tilt; ThunderStep.landed = s.landed;
        ThunderStep.steps = ThunderStep.count((float) Math.hypot(s.far, s.rise));
        System.arraycopy(s.floor, 0, ThunderStep.FLOOR, 0, 5);
        AT.translation((float) (s.from.x - ctx.camPos.x), (float) (s.from.y - ctx.camPos.y), (float) (s.from.z - ctx.camPos.z)).rotateY(s.yaw);
        int nth = steps++;
        double d = Math.min(s.from.distanceTo(ctx.camPos), inst.payload.to().distanceTo(ctx.camPos));
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(d));
        ThunderStep.draw(FlowDraw.MESH, inst.ageTicks(ctx.partialTick), s.own && Bite.eyes((int) inst.seed));
        FlowDraw.put(AT, buf);
    }
    /** From the place of the blow to the foe it jumps to, wherever that one is thrown. Out of your own body (Storm Charge) it starts ahead of your eyes, low on the right. */
    private static void pounce(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Vec3 from = inst.payload.from(), to = inst.payload.to();
        Entity foe = ctx.level.getEntity(inst.payload.followEntity());
        if (foe != null) to = foe.getPosition(ctx.partialTick).add(0, foe.getBbHeight() / 2, 0);
        ThunderPounce.mine = Minecraft.getInstance().options.getCameraType().isFirstPerson() && from.distanceToSqr(ctx.camPos) < 1.5;
        if (ThunderPounce.mine) {
            Vec3 way = to.subtract(from), right = new Vec3(-way.z, 0, way.x).normalize();
            from = from.add(way.scale(Math.min(0.5, 0.9 / Math.max(0.1, way.length())))).add(right.scale(0.45)).add(0, -0.25, 0);
        }
        Vec3 way = to.subtract(from);
        float far = (float) way.horizontalDistance();
        ThunderPounce.far = far; ThunderPounce.rise = (float) way.y; ThunderPounce.which = (int) (inst.seed & 7);
        ThunderPounce.size = Math.min(1.35f * (float) Math.sqrt(inst.payload.power()), 0.45f + 0.45f * (float) way.length());
        ThunderPounce.foe = foe == null ? 1 : Math.clamp(foe.getBbHeight() / 1.8f, 0.5f, 2f);
        AT.translation((float) (from.x - ctx.camPos.x), (float) (from.y - ctx.camPos.y), (float) (from.z - ctx.camPos.z)).rotateY((float) Math.atan2(way.x, way.z));
        int nth = pounces++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 3 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(to.distanceTo(ctx.camPos)));
        ThunderPounce.draw(FlowDraw.MESH, inst.ageTicks(ctx.partialTick));
        FlowDraw.put(AT, buf);
    }
    /** One packet a second; the newest is drawn and the clock of the world joins them, like the aura. It opens when the tiger has come down. */
    private static void domain(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int id = inst.payload.followEntity();
        Land w = LANDS.get(id);
        if (w == null || w.inst != inst) return;
        Stage s = STAGES.get(id);
        if (s != null && !s.inst.done() && s.inst.ageTicks(ctx.partialTick) < ThunderAwakening.AURA) return;
        float now = ctx.level.getGameTime() % 24000 + ctx.partialTick, reach = Math.clamp(inst.payload.power() * 10, 2f, 24f), gone = now - w.seen;
        Vec3 cat = inst.from(ctx);
        int nth = lands++;
        double d = Math.max(0, cat.distanceTo(ctx.camPos) - reach);
        if (Math.abs(gone) > 10 || w.at.distanceToSqr(cat) > 24 * 24) {
            w.since = now; w.at = cat; gone = 0;
            w.yaw = ctx.level.getEntity(id) instanceof Entity e ? -(float) Math.toRadians(e.getYRot()) : 0;
            w.look(ctx.level, reach, cat.y, w.found.length);
            System.arraycopy(w.found, 0, w.shown, 0, w.found.length);
        } else if (w.looked != ctx.level.getGameTime()) w.look(ctx.level, reach, cat.y, nth < 3 && d < 48 ? 6 : 1);
        w.looked = ctx.level.getGameTime();
        w.seen = now;
        w.at = w.at.lerp(cat, 1 - Math.exp(-0.5 * Math.max(0, gone)));
        double near = 1 - Math.exp(-0.35 * Math.max(0, gone));
        for (int i = 0; i < w.shown.length; i++) { w.shown[i] += (w.found[i] - w.shown[i]) * near; ThunderDomain.FLOOR[i] = (float) (w.shown[i] - w.at.y); }
        ThunderDomain.reach = reach;
        AT.translation((float) (w.at.x - ctx.camPos.x), (float) (w.at.y - ctx.camPos.y), (float) (w.at.z - ctx.camPos.z)).rotateY(w.yaw);
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(d));
        ThunderDomain.draw(FlowDraw.MESH, now, now - w.since, Math.clamp((inst.duration - inst.ageTicks(ctx.partialTick)) / 4, 0f, 1f));
        FlowDraw.put(AT, buf);
    }
    /** Where the foe stood when it was struck. */
    private static void strike(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Strike s = STRIKES.get(inst.seed);
        if (s == null || s.inst != inst) return;
        ThunderDomain.sky = s.sky; ThunderDomain.foe = s.foe; ThunderDomain.landed = s.landed; ThunderDomain.which = (int) (inst.seed & 15);
        AT.translation((float) (s.at.x - ctx.camPos.x), (float) (s.at.y - ctx.camPos.y), (float) (s.at.z - ctx.camPos.z)).rotateY(s.yaw);
        int nth = strikes++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 2 ? 1f : nth < 6 ? 0.5f : 0.2f) * far(s.at.distanceTo(ctx.camPos)));
        ThunderDomain.strike(FlowDraw.MESH, inst.ageTicks(ctx.partialTick));
        FlowDraw.put(AT, buf);
    }
    /** The shadow stays where the blow fell; the small cat runs to where she stands by then (at most six blocks, the last ground she touched). */
    private static void dodge(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Dodge d = DODGES.get(inst.payload.followEntity());
        if (d == null || d.inst != inst) return;                                                    // dodged again: the newer one is drawn
        if (ctx.level.getEntity(inst.payload.followEntity()) instanceof Entity e) { Vec3 p = e.getPosition(ctx.partialTick); d.home = new Vec3(p.x, e.onGround() ? p.y : Math.min(d.home.y, p.y), p.z); }
        Vec3 way = d.home.subtract(d.at);
        if (way.length() > 6) way = way.normalize().scale(6);
        double sin = Math.sin(d.yaw), cos = Math.cos(d.yaw);
        d.place();
        CatReflex.homeX = (float) (way.x * cos - way.z * sin) / d.size; CatReflex.homeY = (float) way.y / d.size; CatReflex.homeZ = (float) (way.x * sin + way.z * cos) / d.size;
        CatReflex.floor = (float) d.floor / d.size; CatReflex.landed = d.landed;
        AT.translation((float) (d.at.x - ctx.camPos.x), (float) (d.at.y - ctx.camPos.y), (float) (d.at.z - ctx.camPos.z)).rotateY(d.yaw).scale(d.size);
        int nth = dodges++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 3 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(d.at.distanceTo(ctx.camPos)));
        CatReflex.draw(FlowDraw.MESH, inst.ageTicks(ctx.partialTick));
        FlowDraw.put(AT, buf);
    }
    private static void prowl(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Prowl p = PROWLS.get(inst.payload.followEntity());
        if (p == null || p.inst != inst) return;
        float t = inst.ageTicks(ctx.partialTick);
        p.left |= t >= ShadowProwl.GONE;
        if (!p.left && ctx.level.getEntity(inst.payload.followEntity()) instanceof Entity e) { Vec3 at = e.getPosition(ctx.partialTick); p.at = new Vec3(at.x, e.onGround() ? at.y : Math.min(p.at.y, at.y), at.z); }
        AT.translation((float) (p.at.x - ctx.camPos.x), (float) (p.at.y - ctx.camPos.y), (float) (p.at.z - ctx.camPos.z)).scale(p.size);
        int nth = prowls++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 2 ? 1f : nth < 6 ? 0.5f : 0.2f) * far(p.at.distanceTo(ctx.camPos)));
        ShadowProwl.vanish(FlowDraw.MESH, t, Bite.eyes(inst.payload.followEntity()));
        FlowDraw.put(AT, buf);
    }
    /** It is the foe's own shadow: it goes where the foe goes. */
    private static void ambush(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Ambush a = AMBUSHES.get((int) inst.seed);
        if (a == null || a.inst != inst) return;
        Entity foe = ctx.level.getEntity(inst.payload.followEntity());
        if (foe != null) {
            if (foe.isInvisible()) return;                                                          // it must not give somebody else away
            Vec3 p = foe.getPosition(ctx.partialTick); a.at = new Vec3(p.x, foe.onGround() ? p.y : Math.min(a.at.y, p.y), p.z);
        }
        ShadowProwl.foe = a.foe; ShadowProwl.wide = a.wide; ShadowProwl.big = a.big; ShadowProwl.back = a.back; ShadowProwl.mine = Bite.eyes(inst.payload.followEntity());
        AT.translation((float) (a.at.x - ctx.camPos.x), (float) (a.at.y - ctx.camPos.y), (float) (a.at.z - ctx.camPos.z)).rotateY(a.yaw);
        int nth = prowls++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 2 ? 1f : nth < 6 ? 0.5f : 0.2f) * far(a.at.distanceTo(ctx.camPos)));
        ShadowProwl.strike(FlowDraw.MESH, inst.ageTicks(ctx.partialTick));
        FlowDraw.put(AT, buf);
    }

    /** The paw on the prey. It looks at whoever looks at it, in front of the foe's arms but never past a wall, and falls to ash when the mark is lost or the foe dies. */
    private static void mark(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Mark k = MARKS.get((int) inst.seed);
        if (k == null || k.inst != inst) return;
        int id = inst.payload.followEntity();
        Entity foe = ctx.level.getEntity(id);
        float t = inst.ageTicks(ctx.partialTick), end = inst.duration - PredatorMark.ASH;
        if (k.lost < 0 && (t >= end || foe == null || foe instanceof LivingEntity e && e.isDeadOrDying())) k.lost = Math.min(t, end);
        if (k.lost >= 0 && t - k.lost >= PredatorMark.ASH) { inst.expire(); return; }
        if (foe != null) {
            if (foe.isInvisible() || Bite.eyes(id)) return;                                         // it must not give somebody away, nor stand in the prey's own view
            k.at = foe.getPosition(ctx.partialTick);
        }
        Entity me = Minecraft.getInstance().player;
        int mine = me == null ? -1 : me.getId();
        if ((int) inst.seed != mine) for (Mark o : MARKS.values())                                  // two cats, one prey: your own mark, else the newest
            if (o != k && o.lost < 0 && !o.inst.done() && o.inst.payload.followEntity() == id && ((int) o.inst.seed == mine || o.inst.age() < inst.age())) return;
        Vec3 mid = k.at.add(0, PredatorMark.MIDDLE * k.foe, 0), way = ctx.camPos.subtract(mid);
        float far = (float) way.length(), want = Math.min(1.4f * k.wide + 0.3f, far - 0.9f);
        if (far < 0.7f) return;
        float deep = Math.max(0.05f, Math.min(want, (float) free(ctx.level, mid, way.scale(1 / far), want + 0.15, want + 0.15) - 0.12f));
        PredatorMark.foe = k.foe; PredatorMark.deep = deep;
        PredatorMark.s = Math.min(PredatorMark.size(k.foe, k.wide) * Math.clamp((far - deep) / Math.max(0.1f, far - k.wide - 0.16f), 0.4f, 1.2f), 0.5f * (far - deep));      // nearer to you, but not larger; close up it leaves you your view
        PredatorMark.handX = k.handX; PredatorMark.handY = k.handY; PredatorMark.handZ = k.handZ;
        AT.translation((float) (k.at.x - ctx.camPos.x), (float) (k.at.y - ctx.camPos.y), (float) (k.at.z - ctx.camPos.z)).rotateY(k.yaw);
        int nth = marks++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 2 ? 1f : nth < 6 ? 0.5f : 0.2f) * far(far));
        PredatorMark.draw(FlowDraw.MESH, k.pieces, k.fresh, t, k.lost < 0 ? -1 : t - k.lost, ctx.level.getGameTime() % 24000 + ctx.partialTick);
        FlowDraw.put(AT, buf, 6);
    }

    /** The head and the voice stay where she called. */
    private static void shout(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        Shout s = SHOUTS.get((int) inst.seed);
        if (s == null || s.inst != inst) return;
        CelestialRoar.hx = s.x; CelestialRoar.hy = s.y; CelestialRoar.hz = s.z; CelestialRoar.size = s.size; CelestialRoar.bow = s.bow; CelestialRoar.turn = s.own ? OWN_LOOK : 0; CelestialRoar.reach = s.reach;
        System.arraycopy(s.level, 0, CelestialRoar.LEVEL, 0, s.level.length);
        AT.translation((float) (s.at.x - ctx.camPos.x), (float) (s.at.y - ctx.camPos.y), (float) (s.at.z - ctx.camPos.z)).rotateY(s.yaw);
        int nth = shouts++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth == 0 ? 1f : nth < 3 ? 0.5f : 0.2f) * far(s.at.distanceTo(ctx.camPos)));
        CelestialRoar.draw(FlowDraw.MESH, inst.ageTicks(ctx.partialTick), s.own);
        FlowDraw.put(AT, buf);
    }
    /** It goes where the foe goes, and goes out with it. */
    private static void chain(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int id = inst.payload.followEntity();
        Chain c = CHAINS.get(id);
        if (c == null || c.inst != inst) return;
        Entity foe = ctx.level.getEntity(id);
        float t = inst.ageTicks(ctx.partialTick);
        if (c.lost < 0 && (foe == null || foe instanceof LivingEntity e && e.isDeadOrDying())) c.lost = t;
        if (c.lost >= 0 && t - c.lost >= CelestialRoar.FADE) { inst.expire(); return; }
        if (foe != null) {
            if (foe.isInvisible()) return;                                                          // it must not give somebody away
            c.at = foe.getPosition(ctx.partialTick);
        }
        AT.translation((float) (c.at.x - ctx.camPos.x), (float) (c.at.y - ctx.camPos.y), (float) (c.at.z - ctx.camPos.z));
        int nth = chains++;
        FlowDraw.begin(AT, ctx, c.lost < 0 ? 1f : 1 - (t - c.lost) / CelestialRoar.FADE, ctx.detail * (nth < 6 ? 1f : nth < 16 ? 0.5f : 0.2f) * far(c.at.distanceTo(ctx.camPos)));
        CelestialRoar.chain(FlowDraw.MESH, t, c.born, inst.duration - CelestialRoar.FADE, c.wide, c.high, (float) (c.from.x - c.at.x), (float) (c.from.y - c.at.y), (float) (c.from.z - c.at.z), id & 15);
        FlowDraw.put(AT, buf, 6);
    }

    /** The cat's body as it is drawn right now, neck at 0: the tails hang on it, so they go with every pose. */
    public static void body(Entity e, com.mojang.blaze3d.vertex.PoseStack pose) {
        Tails w = TAILS.isEmpty() ? null : TAILS.get(e.getId());
        if (w == null || RenderSystem.getProjectionMatrix().m23() == 0) return;                      // the figure in the inventory is not the one in the world
        w.body.set(pose.last().pose()).translate(0, 1.5f, 0).rotateX((float) Math.PI);              // a model stands on its head and looks back
        w.posed = true;
    }
    /** One packet a second; the clock of the world joins them. When none comes any more the tails fade. */
    private static void tails(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int id = inst.payload.followEntity();
        Tails w = TAILS.get(id);
        if (w == null || w.inst != inst) return;
        Entity cat = ctx.level.getEntity(id);
        boolean posed = w.posed, own = Bite.eyes(id);
        w.posed = false;
        if (cat == null || cat.isInvisible() || !own && (!posed || gone(cat, ctx.partialTick))) return;
        float now = ctx.level.getGameTime() % 24000 + ctx.partialTick, soft = 1 - (float) Math.exp(-0.25 * Math.clamp(now - w.seen, 0f, 20f)), speed = (float) Math.hypot(cat.getX() - cat.xo, cat.getZ() - cat.zo);
        w.seen = now;
        w.run += (smooth(speed / 0.26f) - w.run) * soft;
        w.lie += ((cat instanceof LivingEntity e && (e.isVisuallySwimming() || e.isFallFlying()) ? 1 : 0) - w.lie) * soft;
        if (own) {
            Matrix4f view = RenderSystem.getProjectionMatrix();
            StormCharge.viewX = 1 / Math.max(0.2f, Math.abs(view.m00())); StormCharge.viewY = 1 / Math.max(0.2f, Math.abs(view.m11()));
            CAT.set(ctx.camRight).negate().cross(ctx.camUp);
            AT.set(-ctx.camRight.x, -ctx.camRight.y, -ctx.camRight.z, 0, ctx.camUp.x, ctx.camUp.y, ctx.camUp.z, 0, CAT.x, CAT.y, CAT.z, 0, 0, 0, 0, 1);
        } else AT.set(w.body);
        StormCharge.lie = w.lie;
        int nth = storms++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 3 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(cat.position().distanceTo(ctx.camPos)));
        StormCharge.draw(FlowDraw.MESH, w.n, now - w.since < 0 ? 100 : now - w.since, w.run, inst.ageTicks(ctx.partialTick) - (inst.duration - StormCharge.FADE - 1), now, own);
        FlowDraw.put(AT, buf, 6);
    }
    /** Out of her back, over her shoulders, into the foe, wherever both go. */
    private static void lash(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf) {
        int id = inst.payload.followEntity();
        Lash l = LASHES.get(id);
        if (l == null || l.inst != inst) return;
        Entity cat = ctx.level.getEntity(id), foe = ctx.level.getEntity((int) inst.seed);
        if (foe != null) l.at = foe.getPosition(ctx.partialTick).add(0, foe.getBbHeight() / 2, 0);
        boolean own = Bite.eyes(id);
        float size = cat instanceof LivingEntity e ? Math.clamp(e.getScale(), 0.4f, 3f) : 1;
        Vec3 at = own ? ctx.camPos.subtract(0, 1.62 * size, 0) : cat == null ? inst.payload.from() : cat.getPosition(ctx.partialTick), way = l.at.subtract(at);
        StormCharge.foeZ = Math.max(0.3f, (float) way.horizontalDistance() / size); StormCharge.foeY = (float) way.y / size; StormCharge.foe = l.foe / size; StormCharge.front = Math.min(l.wide / size, StormCharge.foeZ - 0.2f);
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z)).rotateY((float) Math.atan2(way.x, way.z)).scale(size);
        int nth = storms++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 3 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(at.distanceTo(ctx.camPos)));
        StormCharge.lash(FlowDraw.MESH, l.n, inst.ageTicks(ctx.partialTick), ctx.level.getGameTime() % 24000 + ctx.partialTick, own);
        FlowDraw.put(AT, buf, 2);
    }

    private static Entity lent;
    private static long hiddenFrom, hiddenTill;
    private static float veil, veilAt;
    /** The game makes her invisible at once; while her shadow swallows her (13 ticks) her body is still drawn, lower and lower. Looks only: nobody but this renderer sees the borrowed flag, and {@link #giveBack} returns it. */
    public static boolean sink(Entity e, com.mojang.blaze3d.vertex.PoseStack pose, float partial) {
        Prowl p = PROWLS.isEmpty() ? null : PROWLS.get(e.getId());
        if (p == null || p.left || p.inst.done() || !SolidSpells.flowing() || !e.isInvisible()) return false;
        float t = p.inst.ageTicks(partial);
        if (t >= ShadowProwl.GONE) return false;
        giveBack();
        e.setInvisible(false); lent = e;
        pose.translate(0, -2.25f * p.size * ShadowProwl.sunk(t), 0);
        return true;
    }
    public static void giveBack() { if (lent != null) { lent.setInvisible(true); lent = null; } }

    /** While nobody sees you, the dark stands round your own view; it goes with your first blow, or when the invisibility ends in any other way. */
    public static void edge(float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (hiddenTill == 0 && veil == 0 || mc.level == null || mc.player == null) return;
        long tick = mc.level.getGameTime();
        float now = tick % 24000 + partial, want = tick < hiddenTill && mc.player.hasEffect(net.minecraft.world.effect.MobEffects.INVISIBILITY) ? smooth((tick - hiddenFrom + partial - 6) / 5) : 0, step = 0.3f * Math.clamp(now - veilAt, 0f, 4f);
        veilAt = now;
        veil += Math.clamp(want - veil, -step, step);
        if (tick >= hiddenTill && veil == 0) hiddenTill = 0;
        if (veil < 0.01f || !SolidSpells.flowing() || !Bite.eyes(mc.player.getId())) return;
        MagicMesh m = FlowDraw.MESH.begin(0, 0, 1, 1, 0, 0, 0, 1, 0, 1, 1);
        ShadowProwl.edge(m, 0, 0, 0, 1, 1, now, veil);
        if (m.quads() == 0) return;
        var b = sheet();
        for (int i = 0; i < m.quads() * 4; i++) b.addVertex(m.pos[i * 3], m.pos[i * 3 + 1], 0).setColor(m.col[i]);
        sheetDone(b);
    }

    /** For its three ticks as lightning the cat has no body (BlackCatClient). */
    public static boolean gone(Entity e, float partial) {
        Step s = STEPS.isEmpty() ? null : STEPS.get(e.getId());
        return s != null && SolidSpells.flowing() && s.inst.ageTicks(partial) < ThunderStep.LAND - 0.3f;
    }
    static boolean eyes(int id) { return Bite.eyes(id); }
    /** The tiger of the awakening has not come down yet: what the cat wears waits for it. */
    static boolean storming(int id, float partial) { Stage s = STAGES.get(id); return s != null && !s.inst.done() && s.inst.ageTicks(partial) < ThunderAwakening.AURA; }
    static float far(double d) { return d < 32 ? 1f : d < 56 ? 0.5f : 0.25f; }

    /** One a second is sent; the clock of the world joins them without a jump, and only the newest is drawn. */
    private static void aura(VfxInstance inst, VfxRenderContext ctx, VfxVertexBuffer buf, Worn w, Stage s, boolean own) {
        if (w == null || w.inst != inst) return;
        if (s != null && !s.inst.done() && s.inst.ageTicks(ctx.partialTick) < ThunderAwakening.AURA) return;      // the tiger has not come down yet
        if (ctx.level.getEntity(inst.payload.followEntity()) instanceof Entity e && gone(e, ctx.partialTick)) return;
        float now = ctx.level.getGameTime() % 24000 + ctx.partialTick;
        if (Math.abs(now - w.seen) > 10) w.since = now;
        w.seen = now;
        float on = Math.min(smooth((now - w.since) / 8), Math.clamp((inst.duration - inst.ageTicks(ctx.partialTick)) / 4, 0f, 1f));
        Vec3 at = inst.from(ctx);
        AT.translation((float) (at.x - ctx.camPos.x), (float) (at.y - ctx.camPos.y), (float) (at.z - ctx.camPos.z));
        if (own) AT.rotateY((float) Math.atan2(ctx.camRight.z, -ctx.camRight.x));                  // the way you look
        if (ctx.level.getEntity(inst.payload.followEntity()) instanceof LivingEntity e) AT.scale(e.getScale());
        int nth = auras++;
        FlowDraw.begin(AT, ctx, 1f, ctx.detail * (nth < 4 ? 1f : nth < 8 ? 0.5f : 0.2f) * far(at.distanceTo(ctx.camPos)));
        ThunderAwakening.aura(FlowDraw.MESH, now, on, own);
        FlowDraw.put(AT, buf);
    }

    /** How much of the light is gone for somebody at {@code cam}, 0..{@link #DARK}. A bite takes a little of it, only close by. */
    private static float dark(Vec3 cam, float partial) {
        ClientLevel level = Minecraft.getInstance().level;
        if (STAGES.isEmpty() && BITES.isEmpty() || level == null || !SolidSpells.flowing()) return 0;
        float dark = 0;
        for (Stage s : STAGES.values()) if (!s.inst.done()) dark = Math.max(dark, ThunderAwakening.gloom(s.inst.ageTicks(partial)) * Math.clamp((float) (56 - s.ground.distanceTo(cam)) / 24, 0f, 1f));
        dark *= DARK;
        for (Bite b : BITES.values()) if (b.inst.age() < 32) dark = Math.max(dark, BITE_DARK * MagicMesh.span(b.inst.ageTicks(partial), 1, 6, 20, 32) * Math.clamp((float) (16 - b.at.distanceTo(cam)) / 8, 0f, 1f));
        return dark * (0.5f + 0.5f * Math.clamp((level.getSkyDarken(1f) - 0.2f) / 0.6f, 0f, 1f));
    }
    /** The clouds of the game are drawn after the dark sheet: they take their share here (StormCloudMixin). */
    public static Vec3 clouds(Vec3 color, float partial) {
        float dark = STAGES.isEmpty() && BITES.isEmpty() ? 0 : dark(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), partial);
        return dark < 0.01f ? color : color.scale(1 - dark);
    }

    /** The light goes while the storm gathers: one dark sheet over the world, drawn before the effects so that they keep their light. Less at night, and only near it. */
    public static void darken(Vec3 cam, float partial) {
        float dark = dark(cam, partial);
        if (dark < 0.01f) return;
        int c = (int) (dark * 255) << 24 | 0x05030B;
        var b = sheet();
        b.addVertex(-1, -1, 0).setColor(c); b.addVertex(1, -1, 0).setColor(c); b.addVertex(1, 1, 0).setColor(c); b.addVertex(-1, 1, 0).setColor(c);
        sheetDone(b);
        fog(dark);
    }
    /** One see-through dark sheet over the world, for MagicScreen. */
    static void veil(float dark) {
        int c = (int) (dark * 255) << 24 | 0x05030B;
        var b = sheet();
        b.addVertex(-1, -1, 0).setColor(c); b.addVertex(1, -1, 0).setColor(c); b.addVertex(1, 1, 0).setColor(c); b.addVertex(-1, 1, 0).setColor(c);
        sheetDone(b);
    }
    /** Coloured faces straight on the screen, -1..1 each way, over all that is drawn so far. */
    private static com.mojang.blaze3d.vertex.BufferBuilder sheet() {
        RenderSystem.backupProjectionMatrix();
        RenderSystem.setProjectionMatrix(FLAT, VertexSorting.ORTHOGRAPHIC_Z);
        var view = RenderSystem.getModelViewStack();
        view.pushMatrix(); view.identity(); RenderSystem.applyModelViewMatrix();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        RenderSystem.enableBlend(); RenderSystem.defaultBlendFunc(); RenderSystem.disableDepthTest(); RenderSystem.depthMask(false); RenderSystem.disableCull();
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
    }
    private static void sheetDone(com.mojang.blaze3d.vertex.BufferBuilder b) {
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull(); RenderSystem.depthMask(true); RenderSystem.enableDepthTest(); RenderSystem.disableBlend();
        RenderSystem.getModelViewStack().popMatrix(); RenderSystem.applyModelViewMatrix();
        RenderSystem.restoreProjectionMatrix();
    }
    /** The game sets the fog colour anew every frame, and once more right before the clouds (StormFogMixin): what it draws after the sheet, far clouds and rain, fades into the dark as well. */
    public static void cloudFog(float partial) {
        float dark = dark(Minecraft.getInstance().gameRenderer.getMainCamera().getPosition(), partial);
        if (dark >= 0.01f) fog(dark);
    }
    private static void fog(float dark) {
        float[] fog = RenderSystem.getShaderFogColor();
        RenderSystem.setShaderFogColor(fog[0] * (1 - dark) + 0.02f * dark, fog[1] * (1 - dark) + 0.01f * dark, fog[2] * (1 - dark) + 0.04f * dark);
    }

    /** After every other animation: the cat draws its arms in while the storm gathers and throws them open at the roar. A blow in progress keeps its own swing. */
    public static void pose(PlayerModel<?> m, Entity e) {
        arms(m, e);
        sway(m, e);                                                                                 // last: it bends whatever the others made of her
    }
    private static PlayerModel<?> bent;
    private static final float[] SET = new float[4], WAS = new float[4];
    /** She sways out of the blow's way, bent at the hips, her legs stay. The game never sets the sideways place and tilt of head and body anew, so they are put back before the next pose of that model, unless somebody else has set them since. */
    private static void sway(PlayerModel<?> m, Entity e) {
        if (bent != null) {
            if (bent.head.x == SET[0]) bent.head.x = WAS[0];
            if (bent.head.zRot == SET[1]) bent.head.zRot = WAS[1];
            if (bent.body.x == SET[2]) bent.body.x = WAS[2];
            if (bent.body.zRot == SET[3]) bent.body.zRot = WAS[3];
            bent = null;
        }
        Dodge d = DODGES.isEmpty() ? null : DODGES.get(e.getId());
        Minecraft mc = Minecraft.getInstance();
        if (d == null || d.inst.done() || !SolidSpells.flowing() || Bite.eyes(e.getId())) return;
        float partial = mc.getTimer().getGameTimeDeltaPartialTick(false), k = CatReflex.sway(d.inst.ageTicks(partial));
        if (k <= 0) return;
        float facing = e instanceof LivingEntity l ? (float) Math.cos(-Math.toRadians(Mth.rotLerp(partial, l.yBodyRotO, l.yBodyRot)) - d.yaw) : 1;
        float a = -d.side * 0.62f * k * (facing < 0 ? Math.min(facing, -0.5f) : Math.max(facing, 0.5f)), sin = (float) Math.sin(a), cos = (float) Math.cos(a);
        WAS[0] = m.head.x; WAS[1] = m.head.zRot; WAS[2] = m.body.x; WAS[3] = m.body.zRot;
        bend(m.head, sin, cos, a, k); bend(m.body, sin, cos, a, k); bend(m.rightArm, sin, cos, a, k); bend(m.leftArm, sin, cos, a, k);
        SET[0] = m.head.x; SET[1] = m.head.zRot; SET[2] = m.body.x; SET[3] = m.body.zRot; bent = m;
        m.hat.copyFrom(m.head); m.jacket.copyFrom(m.body); m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm);
    }
    private static void bend(net.minecraft.client.model.geom.ModelPart p, float sin, float cos, float a, float k) {
        float x = p.x, y = p.y - 12;
        p.x = x * cos - y * sin; p.y = 12 + 1.5f * k + y * cos + x * sin; p.zRot += a;
    }
    private static void arms(PlayerModel<?> m, Entity e) {
        if (STAGES.isEmpty() && BITES.isEmpty() && STEPS.isEmpty() || m.attackTime > 0) return;
        claw(m, e);
        slash(m, e);
        Stage s = STAGES.get(e.getId());
        Minecraft mc = Minecraft.getInstance();
        if (s == null || s.inst.done() || !SolidSpells.flowing() || e == mc.player && mc.options.getCameraType().isFirstPerson()) return;      // the own-view hand borrows this model
        float t = s.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false));
        float gather = smooth(t / 12) * (1 - smooth((t - 41) / 4)), burst = smooth((t - 42) / 3.5f) * (1 - smooth((t - 62) / 12)), k = Math.min(1, gather + burst);
        float shiver = gather * smooth((t - 18) / 14) * 0.025f * (float) Math.sin(t * 4), arm = -(0.55f * gather + 0.35f * burst + shiver), out = 0.20f + 0.30f * gather + 1.05f * burst + shiver;
        m.rightArm.xRot += (arm - m.rightArm.xRot) * k; m.rightArm.yRot *= 1 - k; m.rightArm.zRot += (out - m.rightArm.zRot) * k;
        m.leftArm.xRot += (arm - m.leftArm.xRot) * k; m.leftArm.yRot *= 1 - k; m.leftArm.zRot += (-out - m.leftArm.zRot) * k;
        m.head.xRot += 0.32f * gather - 0.55f * burst;
        m.hat.copyFrom(m.head); m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm);
    }

    /** The right claw is thrown at the foe, jerks as the jaws shut, and sinks again. */
    private static void claw(PlayerModel<?> m, Entity e) {
        Bite b = BITES.get(e.getId());
        Minecraft mc = Minecraft.getInstance();
        if (b == null || b.inst.age() > 30 || !SolidSpells.flowing() || e == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        float t = b.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false)), k = smooth(t / 2) * (1 - smooth((t - 22) / 8));
        m.rightArm.xRot += (-1.55f - 0.25f * MagicMesh.span(t, 5, 6.5f, 6.6f, 7.5f) + m.head.xRot - m.rightArm.xRot) * k; m.rightArm.yRot += (m.head.yRot - m.rightArm.yRot) * k; m.rightArm.zRot *= 1 - k;
        m.rightSleeve.copyFrom(m.rightArm);
    }

    /** It lands low, the right claw through its slash, and stands up again. Every number here is set anew by the game each frame. */
    private static void slash(PlayerModel<?> m, Entity e) {
        Step s = STEPS.get(e.getId());
        Minecraft mc = Minecraft.getInstance();
        if (s == null || s.inst.done() || !SolidSpells.flowing() || e == mc.player && mc.options.getCameraType().isFirstPerson()) return;
        float t = s.inst.ageTicks(mc.getTimer().getGameTimeDeltaPartialTick(false)), k = smooth((t - 2.2f) / 0.8f) * (1 - smooth((t - 9) / 9)), low = s.landed ? k : 0;
        m.rightArm.xRot += (-1.7f - m.rightArm.xRot) * k; m.rightArm.yRot *= 1 - k; m.rightArm.zRot *= 1 - k;
        m.leftArm.xRot += (0.5f - m.leftArm.xRot) * k; m.leftArm.zRot += (-0.45f - m.leftArm.zRot) * k;
        m.body.xRot += (0.5f - m.body.xRot) * low; m.body.y += (3.2f - m.body.y) * low; m.head.y += (4.2f - m.head.y) * low;
        m.rightArm.y += (5.2f - m.rightArm.y) * low; m.leftArm.y += (5.2f - m.leftArm.y) * low;
        m.rightLeg.z += (4 - m.rightLeg.z) * low; m.leftLeg.z += (4 - m.leftLeg.z) * low; m.rightLeg.y += (12.2f - m.rightLeg.y) * low; m.leftLeg.y += (12.2f - m.leftLeg.y) * low;
        m.hat.copyFrom(m.head); m.jacket.copyFrom(m.body); m.rightSleeve.copyFrom(m.rightArm); m.leftSleeve.copyFrom(m.leftArm); m.rightPants.copyFrom(m.rightLeg); m.leftPants.copyFrom(m.leftLeg);
    }
}
