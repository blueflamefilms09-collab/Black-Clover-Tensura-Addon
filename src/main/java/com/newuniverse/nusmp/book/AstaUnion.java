package com.newuniverse.nusmp.book;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.newuniverse.nusmp.NUSMP;
import com.newuniverse.nusmp.antimagic.AntiMagic;
import com.newuniverse.nusmp.arc.ArcNpcEntity;
import com.newuniverse.nusmp.arc.npc.BlackBullsNpcs;
import com.newuniverse.nusmp.arc.story.ArcStory;
import com.newuniverse.nusmp.blackclover.ModeArmor;
import com.newuniverse.nusmp.book.AstaUnionRules.Stage;
import com.newuniverse.nusmp.devil.DevilEntities;
import com.newuniverse.nusmp.devil.phase2.DevilTrialEntity;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests;
import com.newuniverse.nusmp.labyrinth.mega.SelfTests.Result;
import com.newuniverse.nusmp.labyrinth.mega.hub.HubKeys;
import com.newuniverse.nusmp.quests.NusmpEvents;
import com.newuniverse.nusmp.skill.NUSkills;
import io.github.manasmods.manascore.skill.api.ManasSkillInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BiConsumer;

/**
 * Black Asta, half and full (the owner's rule, {@link AstaUnionRules}): which step a player has reached (saved with the player), Nacht Faust's quest for the full Devil Union, and the right hand that
 * stays black and red. The form itself, its price, its limit and its rest stay in {@link AntiMagicBook} and {@link DevilFormLimit}.
 *
 * <p>Cost: one tag read a second for an Anti-Magic holder; one packet of 17 bytes when the hand changes, at login and when a player comes into view; at most {@value #MAX_FIGHTS} quest fights on the server,
 * one per player, one mob each, which ends itself (time, distance, death, logout, another dimension) and is never saved.
 */
public final class AstaUnion {
    private AstaUnion() {}

    /** The two fights, by the step they belong to. */
    public static final int LIEBE = AstaUnionRules.BINDING, NACHT = AstaUnionRules.TRAINING;
    private static final int MAX_FIGHTS = 4;
    private static final double MAX_DISTANCE = 48;
    private static final String KEY = "nusmp_asta_union", SEEN = "Seen", HALF = "Half", FULL = "Full", STEP = "Step", HAND = "Hand", MIRROR = "Union";

    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue ON;
    private static final ModConfigSpec.DoubleValue FULL_DAMAGE;
    private static final ModConfigSpec.IntValue LIEBE_SECONDS, TRAINING_SECONDS;
    static {
        ModConfigSpec.Builder b = new ModConfigSpec.Builder();
        b.push("astaUnion");
        ON = b.comment("Black Asta in two steps: the half Devil Union from 50% Anti-Magic mastery on, the full one after Nacht Faust's quest at 100%. A player who already had the form keeps it.",
                "false = the old way: the page works as soon as it is open, there is no quest and no black and red hand.").define("enabled", true);
        FULL_DAMAGE = b.comment("Multiplies the attack bonus of the full Devil Union (1 = the +25% the form always had).").defineInRange("fullFormDamage", 1.0, 0.0, 10.0);
        LIEBE_SECONDS = b.comment("Nacht's quest, the devil-binding: how long the fight against Liebe may last.").defineInRange("bindingSeconds", 300, 30, 1200);
        TRAINING_SECONDS = b.comment("Nacht's quest, the training: how long to stay standing against his Unite Mode in the half form.").defineInRange("trainingSeconds", 60, 5, 240);
        b.pop();
        SPEC = b.build();
    }

    private static <T> T read(ModConfigSpec.ConfigValue<T> v) { try { return v.get(); } catch (IllegalStateException notLoaded) { return v.getDefault(); } }

    public static boolean on() { return read(ON); }

    public static void init(ModContainer container) {
        container.registerConfig(ModConfig.Type.SERVER, SPEC, "anime_multiverse/asta-union-server.toml");
        SelfTests.register("astaunion.steps", AstaUnion::selfTest);
        SelfTests.register("astaunion.fights", AstaUnion::fightTest);
    }

    // ---------------------------------------------------------------- the saved marks
    private static CompoundTag data(Player p) {
        CompoundTag root = p.getPersistentData();
        if (!root.contains(Player.PERSISTED_NBT_TAG)) root.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        CompoundTag kept = root.getCompound(Player.PERSISTED_NBT_TAG);
        if (!kept.contains(KEY)) kept.put(KEY, new CompoundTag());
        return kept.getCompound(KEY);
    }

    static Stage stage(ServerPlayer p, ManasSkillInstance i) {
        CompoundTag d = data(p);
        return AstaUnionRules.stage(on(), ((GrimoireBook) i.getSkill()).masteryFrac(i), AntiMagicBook.isLord(i), d.getBoolean(HALF), d.getBoolean(FULL));
    }

    /** False, with the reason, while the form is not open to this player yet. */
    static boolean refuse(ServerPlayer p, ManasSkillInstance i) {
        if (stage(p, i) != Stage.LOCKED) return false;
        GrimoireBook.fail(p, "The devil in the book does not lend you its body yet: the half Devil Union needs 50% Anti-Magic mastery (yours: " + percent(i) + "%).");
        return true;
    }

    private static int percent(ManasSkillInstance i) { return (int) Math.floor(((GrimoireBook) i.getSkill()).masteryFrac(i) * 100 + 1e-6); }

    static double damage(ServerPlayer p, ManasSkillInstance i) { return stage(p, i) == Stage.FULL ? read(FULL_DAMAGE) : 1; }

    // ---------------------------------------------------------------- the look
    static ModeArmor.Mode look(ServerPlayer p, ManasSkillInstance i) {
        return switch (stage(p, i)) {
            case CLASSIC -> ModeArmor.Mode.DEMON;
            case FULL -> ModeArmor.Mode.DEMON_FULL;
            default -> ModeArmor.Mode.DEMON_HALF;
        };
    }

    static boolean isLook(ModeArmor.Mode m) { return m == ModeArmor.Mode.DEMON || m == ModeArmor.Mode.DEMON_HALF || m == ModeArmor.Mode.DEMON_FULL; }

    static void stopLook(ServerPlayer p) {
        ModeArmor.Mode m = ModeArmor.active(p);
        if (isLook(m)) ModeArmor.stop(p, m);
    }

    // ---------------------------------------------------------------- once a second, login, loss
    /** From the grimoire's own once-a-second tick. */
    static void tick(ServerPlayer p, ManasSkillInstance i) {
        if (!on()) return;
        CompoundTag d = data(p);
        if (!d.getBoolean(HAND) && AstaUnionRules.hand(false, ((GrimoireBook) i.getSkill()).masteryFrac(i), AntiMagicBook.isLord(i))) {
            d.putBoolean(HAND, true);
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new HandPayload(p.getUUID(), true));
            p.sendSystemMessage(tr("hand", "Your right hand turns black and red, and it stays so. The half Devil Union answers you now.").withStyle(ChatFormatting.DARK_RED));
            NusmpEvents.fire(p, "asta.union.half");
        }
        int bits = AstaUnionRules.pack(d.getBoolean(HALF), d.getBoolean(FULL), d.getInt(STEP));
        if (i.getOrCreateTag().getInt(MIRROR) != bits) { i.getOrCreateTag().putInt(MIRROR, bits); i.markDirty(); }      // for the page's text on the client
    }

    public static void onLogin(ServerPlayer p) {
        CompoundTag d = data(p);
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        if (!d.getBoolean(SEEN)) {                                                      // the first login with this rule: who has the form keeps it
            d.putBoolean(SEEN, true);
            if (AntiMagic.lord(p).isPresent()) keepFull(p);
            else if (i != null && formOpen(i)) d.putBoolean(HALF, true);
        }
        if (d.getBoolean(HAND) && i == null) d.putBoolean(HAND, false);
        if (hand(p)) PacketDistributor.sendToPlayer(p, new HandPayload(p.getUUID(), true));
    }

    private static boolean formOpen(ManasSkillInstance i) {
        GrimoireBook b = (GrimoireBook) i.getSkill();
        for (int m = 1; m < b.familyCount(); m++) if (b.page(m).id().equals("black_form")) return PageBits.has(i.getOrCreateTag(), PageBits.UNLOCKED, m);
        return false;
    }

    /** A Lord from before the rule: the whole form, no quest. */
    public static void keepFull(ServerPlayer p) {
        data(p).putBoolean(FULL, true);
        data(p).putInt(STEP, AstaUnionRules.DONE);
    }

    /** The grimoire is gone: so is the hand. The learned union stays with the player for the day the book comes back. */
    static void onForget(ServerPlayer p) {
        CompoundTag d = data(p);
        if (!d.getBoolean(HAND)) return;
        d.putBoolean(HAND, false);
        PacketDistributor.sendToAllPlayers(new HandPayload(p.getUUID(), false));       // also to those who saw it earlier and are out of range now
    }

    private static boolean hand(ServerPlayer p) { return on() && data(p).getBoolean(HAND); }

    public static void onStartTracking(ServerPlayer watcher, ServerPlayer target) {
        if (hand(target)) PacketDistributor.sendToPlayer(watcher, new HandPayload(target.getUUID(), true));
    }

    // ---------------------------------------------------------------- the packet
    /** Is this player's right hand black and red? */
    public record HandPayload(UUID player, boolean on) implements CustomPacketPayload {
        public static final Type<HandPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(NUSMP.MODID, "asta_hand"));
        public static final StreamCodec<RegistryFriendlyByteBuf, HandPayload> STREAM_CODEC = StreamCodec.composite(
                UUIDUtil.STREAM_CODEC, HandPayload::player, ByteBufCodecs.BOOL, HandPayload::on, HandPayload::new);

        @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    }

    /** Set by the client class; this common file names none. */
    public static volatile BiConsumer<UUID, Boolean> clientHand;

    public static void registerPayload(PayloadRegistrar r) {
        r.playToClient(HandPayload.TYPE, HandPayload.STREAM_CODEC, (payload, ctx) -> ctx.enqueueWork(() -> {
            BiConsumer<UUID, Boolean> c = clientHand;
            if (c != null) c.accept(payload.player(), payload.on());
        }));
    }

    // ---------------------------------------------------------------- the page's text
    /** The line the Black Asta page ends with, or null for any other page. Both sides. */
    public static Component line(Player p, String key) {
        if (p == null || !on() || !key.endsWith(".book_anti_magic.black_form")) return null;
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        if (i == null) return null;
        int bits = i.getOrCreateTag().getInt(MIRROR);
        boolean lord = AntiMagicBook.isLord(i);
        return switch (AstaUnionRules.stage(true, ((GrimoireBook) i.getSkill()).masteryFrac(i), lord, AstaUnionRules.packedHalf(bits), AstaUnionRules.packedFull(bits))) {
            case LOCKED -> tr("line.locked", "Not yet: the half Devil Union needs 50%% Anti-Magic mastery (yours: %s%%).", percent(i)).withStyle(ChatFormatting.RED);
            case FULL -> tr("line.full", "You hold the full Devil Union.").withStyle(ChatFormatting.DARK_RED);
            default -> !lord ? tr("line.half", "This is the half Devil Union. At 100%% mastery (yours: %s%%) Nacht Faust in the Hub can teach you the full one.", percent(i)).withStyle(ChatFormatting.GOLD)
                    : (switch (AstaUnionRules.packedStep(bits)) {
                        case AstaUnionRules.BINDING -> tr("line.binding", "The full Devil Union: beat Liebe in the devil-binding (sneak and right click Nacht Faust in the Hub).");
                        case AstaUnionRules.TRAINING -> tr("line.training", "The full Devil Union: stay standing for %s seconds against Nacht's Unite Mode while in this form (sneak and right click Nacht Faust).", read(TRAINING_SECONDS));
                        default -> tr("line.talk", "This is the half Devil Union. You are ready for the full one: talk to Nacht Faust in the Hub.");
                    }).withStyle(ChatFormatting.GOLD);
        };
    }

    private static MutableComponent tr(String key, String text, Object... args) { return Component.translatableWithFallback("anime_multiverse.asta_union." + key, text, args); }

    // ---------------------------------------------------------------- Nacht
    private static void nacht(ServerPlayer p, String key, String text, Object... args) {
        p.sendSystemMessage(Component.literal(BlackBullsNpcs.NACHT.name()).withStyle(s -> s.withColor(BlackBullsNpcs.NACHT.color() & 0xFFFFFF).withBold(true))
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY)).append(tr("nacht." + key, text, args).withStyle(ChatFormatting.WHITE)));
    }

    /** A right click on Nacht. True when it was about the union; every other talk with him stays as it is. */
    public static boolean tryTalk(ServerPlayer p, ArcNpcEntity npc) {
        if (!BlackBullsNpcs.NACHT.id().equals(npc.characterId()) || !on()) return false;
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        if (i == null || !AstaUnionRules.nachtHelps(stage(p, i), AntiMagicBook.isLord(i))) return false;
        CompoundTag d = data(p);
        if (d.getInt(STEP) == AstaUnionRules.NONE) {
            if (!ArcStory.hasMet(p, npc.characterId())) return false;                    // first he says who he is
            d.putInt(STEP, AstaUnionRules.BINDING);
            npc.beginTalk(p);
            nacht(p, "offer", "Half a devil on your arm, and you call that a union? The other half belongs to Liebe, and he does not give, he gets beaten. The devil-binding: you against him, alone. Crouch and speak to me when you are ready.");
            return true;
        }
        if (!p.isShiftKeyDown()) return false;
        npc.beginTalk(p);
        begin(p, i, d.getInt(STEP));
        return true;
    }

    // ---------------------------------------------------------------- the two fights
    /** player -> the mob of the last quest fight. */
    private static final Map<UUID, UUID> FIGHTS = new ConcurrentHashMap<>();

    /** Drops the fights whose mob left the world, however it did (won, lost, unloaded, another server), and says whether this player still has one. */
    private static boolean fighting(ServerPlayer p) {
        FIGHTS.values().removeIf(id -> {
            for (ServerLevel sl : p.server.getAllLevels()) if (sl.getEntity(id) != null) return false;
            return true;
        });
        return FIGHTS.containsKey(p.getUUID());
    }

    private static boolean begin(ServerPlayer p, ManasSkillInstance i, int fight) {
        if (fighting(p)) return false;
        if (fight == NACHT && !AntiMagicBook.inBlackForm(i)) {
            nacht(p, "form", "Black Form first. I am not here to hit a human. And come with your aura full: it has to last %s seconds.", read(TRAINING_SECONDS));
            return false;
        }
        DevilTrialEntity e = FIGHTS.size() >= MAX_FIGHTS ? null : spawn(p, fight);
        if (e == null) {
            nacht(p, "room", "Not here, not now. Find me some room, or wait until the others are done.");
            return false;
        }
        FIGHTS.put(p.getUUID(), e.getUUID());
        if (fight == LIEBE) nacht(p, "binding", "Then face him. Beat him, and he is yours. Lose, and do not cry about it.");
        else nacht(p, "training", "Unite Mode: Canis. %s seconds. Stay on your feet and do not let go of the form.", read(TRAINING_SECONDS));
        return true;
    }

    private static DevilTrialEntity spawn(ServerPlayer p, int fight) {
        ServerLevel sl = p.serverLevel();
        Vec3 look = Vec3.directionFromRotation(0, p.getYRot());
        for (int k = 0; k < 8; k++) {                                                   // in front of the player first, then round them
            Vec3 at = p.position().add(look.yRot((float) (Math.PI / 4 * (k % 2 == 0 ? k / 2 : -(k + 1) / 2))).scale(4));
            if (!sl.noCollision(new AABB(at.x - 0.4, at.y + 0.05, at.z - 0.4, at.x + 0.4, at.y + 2, at.z + 0.4))) continue;
            DevilTrialEntity e = (fight == NACHT ? DevilEntities.NACHT_UNITE : DevilEntities.TRIAL).get().create(sl);
            if (e == null) return null;
            e.moveTo(at.x, at.y, at.z, p.getYRot() + 180, 0);
            e.initQuest(p, fight);
            e.getPersistentData().putBoolean(HubKeys.ALLOWED, true);                    // Nacht stands in the Hub, whose sweep takes hostile mobs away
            return sl.addFreshEntity(e) ? e : null;
        }
        return null;
    }

    /** Once a second from the mob: is there still a fight, and is the training over? */
    public static void check(DevilTrialEntity e) {
        ServerPlayer p = e.getServer() == null || e.challenger() == null ? null : e.getServer().getPlayerList().getPlayer(e.challenger());
        ManasSkillInstance i = p == null ? null : AntiMagic.book(p).orElse(null);
        if (i == null || !p.isAlive() || p.serverLevel() != e.level() || p.distanceToSqr(e) > MAX_DISTANCE * MAX_DISTANCE || !e.getUUID().equals(FIGHTS.get(p.getUUID()))) {
            if (p != null) nacht(p, "lost", "That was it already? Losing is your own fault. Crouch and speak to me when you want to try again.");
            e.discard();
        } else if (e.quest() == NACHT) {
            e.outOfForm = AntiMagicBook.inBlackForm(i) ? 0 : e.outOfForm + 20;
            switch (AstaUnionRules.training(e.tickCount, read(TRAINING_SECONDS) * 20, e.outOfForm)) {
                case WON -> { e.discard(); won(p, NACHT); }
                case LET_GO -> { e.discard(); nacht(p, "let_go", "You let go of the form. Again, from the start, when you can hold it."); }
                default -> { }
            }
        } else if (e.tickCount > read(LIEBE_SECONDS) * 20) {
            e.discard();
            nacht(p, "slow", "Too slow. He got bored and left. Crouch and speak to me when you want to try again.");
        }
    }

    /** Liebe fell. */
    public static void beaten(DevilTrialEntity e) {
        ServerPlayer p = e.getServer() == null || e.challenger() == null ? null : e.getServer().getPlayerList().getPlayer(e.challenger());
        if (p != null) won(p, e.quest());
    }

    private static void won(ServerPlayer p, int fight) {
        CompoundTag d = data(p);
        int step = AstaUnionRules.won(d.getInt(STEP), fight);
        if (step == d.getInt(STEP)) return;
        d.putInt(STEP, step);
        if (step == AstaUnionRules.TRAINING) {
            nacht(p, "bound", "He kneels. Good. Now learn to carry him: take the Black Form, crouch and speak to me, and stay standing for %s seconds against my Unite Mode.", read(TRAINING_SECONDS));
        } else {
            d.putBoolean(FULL, true);
            nacht(p, "done", "You two are one now. Five minutes, then your body breaks. Do not lose, both of you.");
            p.sendSystemMessage(tr("full", "Black Asta is now the full Devil Union.").withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
            NusmpEvents.fire(p, "asta.union.full");
        }
    }

    // ---------------------------------------------------------------- admin
    /** /devil union status [player] | half|full|reset|binding|training <player>: the last two start a fight at once, whatever the step is. */
    public static LiteralArgumentBuilder<CommandSourceStack> node() {
        LiteralArgumentBuilder<CommandSourceStack> n = Commands.literal("union").then(Commands.literal("status").executes(c -> status(c.getSource(), c.getSource().getPlayerOrException()))
                .then(Commands.argument("player", EntityArgument.player()).requires(s -> s.hasPermission(2)).executes(c -> status(c.getSource(), EntityArgument.getPlayer(c, "player")))));
        for (String what : new String[]{"half", "full", "reset", "binding", "training"})
            n.then(Commands.literal(what).requires(s -> s.hasPermission(2)).then(Commands.argument("player", EntityArgument.player()).executes(c -> admin(c.getSource(), EntityArgument.getPlayer(c, "player"), what))));
        return n;
    }

    private static int status(CommandSourceStack s, ServerPlayer p) {
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        CompoundTag d = data(p);
        s.sendSuccess(() -> Component.literal(p.getGameProfile().getName() + ": " + (i == null ? "no Anti-Magic grimoire" : "Anti-Magic mastery " + percent(i) + "%, Devil Union " + stage(p, i).name().toLowerCase(java.util.Locale.ROOT))
                + ", Nacht's quest step " + d.getInt(STEP) + " of 3, black and red hand " + (hand(p) ? "yes" : "no") + (fighting(p) ? ", fighting" : "")), false);
        return 1;
    }

    private static int admin(CommandSourceStack s, ServerPlayer p, String what) {
        ManasSkillInstance i = AntiMagic.book(p).orElse(null);
        if (i == null) { s.sendFailure(Component.literal(p.getGameProfile().getName() + " has no Anti-Magic grimoire.")); return 0; }
        CompoundTag d = data(p);
        switch (what) {
            case "half" -> { d.putBoolean(HALF, true); d.putBoolean(FULL, false); d.putInt(STEP, AstaUnionRules.NONE); }
            case "full" -> { AntiMagic.awaken(p); keepFull(p); NusmpEvents.fire(p, "asta.union.full"); }
            case "reset" -> { d.putBoolean(HALF, false); d.putBoolean(FULL, false); d.putInt(STEP, AstaUnionRules.NONE); onForget(p); }
            default -> {
                int fight = what.equals("binding") ? LIEBE : NACHT;
                if (!begin(p, i, fight)) { s.sendFailure(Component.literal("The fight did not start; the player was told why (or fights already).")); return 0; }
                d.putBoolean(FULL, false);
                d.putInt(STEP, fight);
            }
        }
        return status(s, p);
    }

    // ---------------------------------------------------------------- self-tests
    private static Result selfTest(MinecraftServer server) {
        if (!on() || read(FULL_DAMAGE) != 1 || read(TRAINING_SECONDS) != 60) return Result.fail("the shipped settings are not: rule on, damage 1, 60 seconds");
        ServerPlayer p = SelfTests.player(server.overworld(), "asta_union", 0.5, 100, 0.5);
        ManasSkillInstance i = NUSkills.BOOK_ANTI_MAGIC.get().createDefaultInstance();
        GrimoireBook b = NUSkills.BOOK_ANTI_MAGIC.get();
        CompoundTag d = data(p);
        try {
            for (String k : new String[]{SEEN, HALF, FULL, STEP, HAND}) d.remove(k);
            i.setMastery(0);
            if (stage(p, i) != Stage.LOCKED) return Result.fail("the form is open at 0% mastery");
            i.setMastery(b.getMaxMastery() / 2 + 1);
            if (stage(p, i) != Stage.HALF || look(p, i) != ModeArmor.Mode.DEMON_HALF) return Result.fail("no half form at 50% mastery");
            tick(p, i);
            if (!hand(p)) return Result.fail("the hand did not turn at 50% mastery");
            i.setMastery(0);
            tick(p, i);
            if (!hand(p)) return Result.fail("the hand did not stay");
            i.getOrCreateTag().putBoolean(AntiMagicBook.K_LORD, true);
            if (stage(p, i) != Stage.HALF) return Result.fail("full mastery alone gives the full form");
            won(p, NACHT);
            if (d.getInt(STEP) != AstaUnionRules.NONE) return Result.fail("a training that was not due counted");
            d.putInt(STEP, AstaUnionRules.BINDING);
            won(p, LIEBE);
            won(p, NACHT);
            if (stage(p, i) != Stage.FULL || look(p, i) != ModeArmor.Mode.DEMON_FULL) return Result.fail("the quest did not end in the full form");
            onForget(p);
            if (hand(p)) return Result.fail("the hand outlives the grimoire");
            return Result.ok("locked, half, hand, quest and full form in order");
        } finally {
            for (String k : new String[]{SEEN, HALF, FULL, STEP, HAND}) d.remove(k);
        }
    }

    private static Result fightTest(MinecraftServer server) {
        ServerPlayer p = SelfTests.player(server.overworld(), "asta_union_fight", 0.5, 200, 0.5);
        for (int fight : new int[]{LIEBE, NACHT}) {
            DevilTrialEntity e = spawn(p, fight);
            if (e == null) return Result.fail("no mob for fight " + fight);
            try {
                if (e.quest() != fight || !p.getUUID().equals(e.challenger())) return Result.fail("the mob does not know its fight");
                if (e.getMaxHealth() < 100) return Result.fail("the mob of fight " + fight + " is weak: " + e.getMaxHealth());
                if (e.hurt(e.damageSources().generic(), 5)) return Result.fail("somebody else can hurt it");
            } finally {
                e.discard();
            }
        }
        return fighting(p) ? Result.fail("a fight is left over") : Result.ok("both fights start and leave nothing behind");
    }
}
