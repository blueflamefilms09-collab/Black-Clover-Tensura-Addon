package com.newuniverse.nusmp.flight;

import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.book.ArmourRules;
import com.newuniverse.nusmp.book.ArmourState;
import com.newuniverse.nusmp.blackclover.MagicType;
import com.newuniverse.nusmp.book.ext.AttributeEvents;
import com.newuniverse.nusmp.entity.NUEntities;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.goal.DungeonFlight;
import com.newuniverse.nusmp.quests.NusmpEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Flying (owner, 2026-12-29): the wind spirit forms that have wings fly, fast, and there is a broom to ride. Both obey the dungeon's flight ban. Settings:
 * {@code serverconfig/anime_multiverse/flight-server.toml}. Cost: two small checks a second per player; a broom is one entity that only exists while somebody sits on it.
 */
public final class Flight {
    private Flight() {}

    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NUSMP.MODID);
    public static final DeferredItem<BroomItem> BROOM = ITEMS.register("flying_broom", BroomItem::new);
    public static final DeferredHolder<EntityType<?>, EntityType<BroomEntity>> BROOM_ENTITY = NUEntities.ENTITIES.register("flying_broom",
            () -> EntityType.Builder.<BroomEntity>of(BroomEntity::new, MobCategory.MISC).sized(0.8f, 1.2f).fireImmune().clientTrackingRange(10).updateInterval(1).build("flying_broom"));

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue WINGS, BROOMS;
    private static final ModConfigSpec.DoubleValue BROOM_SPEED;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("flight");
        WINGS = b.comment("The wind spirit forms with wings (Zephyr, Boreas, Saint, the Spirit Dive) fly while they are worn. false = only the jump and the slow fall from before.").define("spiritWings", true);
        BROOMS = b.comment("The Flying Broom can be ridden.").define("brooms", true);
        BROOM_SPEED = b.comment("Top speed of the Flying Broom in blocks per tick (0.7 = 14 blocks a second).").defineInRange("broomSpeed", 0.7, 0.1, 2.0);
        b.pop();
        SPEC = b.build();
    }

    static <T> T read(ModConfigSpec.ConfigValue<T> v) {
        try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); }
    }

    public static boolean brooms() { return read(BROOMS); }
    public static double broomSpeed() { return read(BROOM_SPEED); }

    public static void init(IEventBus modBus, ModContainer container) {
        ITEMS.register(modBus);
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/flight-server.toml");
        AttributeEvents.playerTick(Flight::tick);
        AttributeEvents.logout(Flight::ground);
        SelfTests.register("windflight.wings", Flight::wingTest);
        SelfTests.register("broom.ride", Flight::broomTest);
    }

    // ---------------------------------------------------------------- the wings
    private static final ResourceLocation FLY = ResourceLocation.fromNamespaceAndPath("anime_multiverse", "spirit_wings");

    private static float worn(ServerPlayer p) {
        if (!read(WINGS) || !p.isAlive()) return 0f;
        ArmourRules.Held h = ArmourState.held(p);
        return h == null || !h.magic().equals(MagicType.WIND.name()) ? 0f : FlightRules.wings(h.style(), h.form());
    }

    static void tick(ServerPlayer p) {
        if (p.tickCount % 10 != 0) return;
        float speed = worn(p);
        AttributeInstance fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        if (fly == null) return;
        boolean has = fly.hasModifier(FLY);
        if (speed == 0f) {
            if (has || FlightRules.ours(p.getAbilities().getFlyingSpeed())) ground(p);
            return;
        }
        if (!has) {
            fly.addTransientModifier(new AttributeModifier(FLY, 1.0, AttributeModifier.Operation.ADD_VALUE));
            NusmpEvents.fire(p, "page.unlocked", "spirit_wings");
        }
        float now = p.getAbilities().getFlyingSpeed();
        if (now != speed && (now == FlightRules.NORMAL || FlightRules.ours(now))) {
            p.getAbilities().setFlyingSpeed(speed);
            p.onUpdateAbilities();
        }
    }

    /** The wings are gone: whoever is still in the air floats down, unless something else lets them fly. */
    private static void ground(ServerPlayer p) {
        AttributeInstance fly = p.getAttribute(NeoForgeMod.CREATIVE_FLIGHT);
        boolean had = fly != null && fly.hasModifier(FLY), slow = FlightRules.ours(p.getAbilities().getFlyingSpeed());
        if (!had && !slow) return;
        if (had) fly.removeModifier(FLY);
        if (slow) p.getAbilities().setFlyingSpeed(FlightRules.NORMAL);
        if (had && p.getAbilities().flying && !p.mayFly()) {
            p.getAbilities().flying = false;
            soft(p);
        }
        p.onUpdateAbilities();
    }

    static void soft(ServerPlayer p) {
        p.resetFallDistance();
        p.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 200, 0, true, false, true));
    }

    // ---------------------------------------------------------------- self-tests
    private static SelfTests.Result wingTest(MinecraftServer server) {
        if (!read(WINGS)) return SelfTests.Result.ok("flight.spiritWings is off on this server");
        ServerPlayer p = SelfTests.standIn(server.overworld(), "wings", 0.5, 250, 0.5);
        CompoundTag a = new CompoundTag();
        a.putString("M", MagicType.WIND.name());
        p.tickCount = 10;
        p.getPersistentData().put(ArmourState.KEY, a);
        tick(p);
        boolean flies = p.mayFly() && p.getAbilities().getFlyingSpeed() > FlightRules.NORMAL;
        a.putInt("S", 3);
        tick(p);
        boolean notos = p.mayFly();
        p.getPersistentData().remove(ArmourState.KEY);
        return flies && !notos && p.getAbilities().getFlyingSpeed() == FlightRules.NORMAL ? SelfTests.Result.ok("Zephyr flies, Notos (no wings) does not, nothing stays behind")
                : SelfTests.Result.fail("Zephyr " + flies + ", Notos " + notos + ", speed " + p.getAbilities().getFlyingSpeed());
    }

    private static SelfTests.Result broomTest(MinecraftServer server) {
        ServerLevel level = server.overworld();
        ServerPlayer p = SelfTests.standIn(level, "broom", 0.5, 250, 0.5);
        BroomEntity b = BroomEntity.put(level, p, new ItemStack(BROOM.get()));
        if (b == null) return SelfTests.Result.fail("no broom entity");
        for (int i = 0; i < 40; i++) b.steer(new Vec3(1, 0, 0), 1f, true);
        double v = b.getDeltaMovement().x;
        b.pack();
        boolean back = p.getInventory().contains(new ItemStack(BROOM.get()));
        return v > broomSpeed() * 0.8 && v <= broomSpeed() + 1e-6 && b.isRemoved() && back ? SelfTests.Result.ok("the broom gets up to speed and goes back into the bag")
                : SelfTests.Result.fail("speed " + v + ", removed " + b.isRemoved() + ", back " + back);
    }

    /** Nobody flies in the Mega-Dungeon while its flight ban is on. */
    static boolean forbidden(net.minecraft.world.level.Level level) { return DungeonFlight.forbids(level); }
}
