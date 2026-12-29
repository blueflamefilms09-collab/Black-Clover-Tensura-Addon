package com.newuniverse.nusmp.client.avatarpath;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.vertex.PoseStack;
import com.newuniverse.nusmp.skill.avatarpath.AvatarLooks;
import com.newuniverse.nusmp.skill.avatarpath.AvatarPathNet;
import io.github.manasmods.manascore.race.api.ManasRace;
import io.github.manasmods.manascore.race.api.RaceAPI;
import io.github.manasmods.manascore.race.impl.RaceStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * A player that exists only for drawing: an avatar (or the player inside one) is shown as a real player of its race, through the game's own player renderer,
 * so whatever another mod draws on a player of that race (horns, ears, a slime coat) is drawn on the avatar too. It is never in the world and never ticks.
 * Cost: one object per avatar in view, one vanilla player draw each; forgotten when the avatar is gone.
 */
final class AvatarPuppet extends RemotePlayer {
    private static final Map<Integer, AvatarPuppet> ALL = new HashMap<>();
    /** Set when another mod could not cope with a puppet: the old way of drawing is used until the next start. */
    private static boolean broken;

    AvatarPathNet.Look look;
    private String race = "";
    private LivingEntity source;
    private int stepped = -1, blows, lastSwing;
    /** This blow is drawn by Better Combat, not by the vanilla swing. */
    private boolean combat;

    private AvatarPuppet(ClientLevel level, String name) {
        super(level, new GameProfile(UUID.randomUUID(), name));
        getEntityData().set(DATA_PLAYER_MODE_CUSTOMISATION, (byte) 0x7F);       // every part of the skin is shown
    }

    int sourceId() { return source == null ? -1 : source.getId(); }

    static boolean usable() { return !broken && AvatarLookConfig.playerLook(); }

    static AvatarPuppet of(LivingEntity src, AvatarPathNet.Look look) {
        ClientLevel level = Minecraft.getInstance().level;
        AvatarPuppet p = ALL.get(src.getId());
        if (p == null || p.level() != level) {
            p = new AvatarPuppet(level, src.getName().getString().isBlank() ? "Avatar" : src.getName().getString().substring(0, Math.min(16, src.getName().getString().length())));
            ALL.put(src.getId(), p);
            AvatarSwings.share(p, src);
        }
        p.look = look;
        p.source = src;
        p.setRace(look.race());
        return p;
    }

    static void forget(boolean all) {
        ClientLevel level = Minecraft.getInstance().level;
        if (all || level == null) ALL.clear();
        else ALL.keySet().removeIf(id -> id >= 0 && level.getEntity(id) == null);
    }

    static void forget(int id) { ALL.remove(id); }

    /** The race other mods ask the player for. Loaded like saved data, so nothing is learned, healed or sent. */
    private void setRace(String id) {
        if (race.equals(id)) return;
        race = id;
        ResourceLocation at = ResourceLocation.tryParse(id);
        ManasRace r = at == null ? null : RaceAPI.getRaceRegistry().get(at);
        if (r == null || !(RaceAPI.getRaceFrom(this) instanceof RaceStorage storage)) return;
        CompoundTag t = new CompoundTag();
        t.put("race_key", r.createDefaultInstance().toNBT());
        storage.load(t);
    }

    AvatarLooks.Body body() { return look == null ? null : AvatarLooks.BODIES.get(look.family()); }

    @Override
    public PlayerSkin getSkin() {
        AvatarLooks.Body body = body();
        if (body != null) return new PlayerSkin(AvatarCloneRenderer.bodyTexture(look), null, null, null, body.slim() ? PlayerSkin.Model.SLIM : PlayerSkin.Model.WIDE, true);
        if (source instanceof AbstractClientPlayer p) return p.getSkin();
        UUID owner = source instanceof TamableAnimal t ? t.getOwnerUUID() : null;
        var net = Minecraft.getInstance().getConnection();
        PlayerInfo info = owner == null || net == null ? null : net.getPlayerInfo(owner);
        return info != null ? info.getSkin() : Minecraft.getInstance().player != null && source != null && source.getId() < 0 ? Minecraft.getInstance().player.getSkin() : super.getSkin();
    }

    /** Takes the pose of the body it stands for. */
    private void follow() {
        LivingEntity s = source;
        setPos(s.getX(), s.getY(), s.getZ());
        xo = s.xo; yo = s.yo; zo = s.zo;
        xOld = s.xOld; yOld = s.yOld; zOld = s.zOld;
        setYRot(s.getYRot()); yRotO = s.yRotO;
        setXRot(s.getXRot()); xRotO = s.xRotO;
        yBodyRot = s.yBodyRot; yBodyRotO = s.yBodyRotO;
        yHeadRot = s.yHeadRot; yHeadRotO = s.yHeadRotO;
        tickCount = s.tickCount;
        attackAnim = s.attackAnim; oAttackAnim = s.oAttackAnim;
        swinging = s.swinging; swingingArm = s.swingingArm; swingTime = s.swingTime;
        hurtTime = s.hurtTime; hurtDuration = s.hurtDuration; deathTime = s.deathTime;
        setOnGround(s.onGround());
        setDeltaMovement(s.getDeltaMovement());
        setPose(s.getPose());
        setShiftKeyDown(s.isShiftKeyDown());
        setSprinting(s.isSprinting());
        setSwimming(s.isSwimming());
        setInvisible(s.isInvisible());
        if (stepped != s.tickCount) {
            stepped = s.tickCount;
            walkAnimation.update(s.walkAnimation.speed(), 1);
            int now = s.swinging ? Math.max(0, s.swingTime) + 1 : 0;               // 0 = no blow
            boolean starts = now > 0 && (lastSwing == 0 || now < lastSwing);
            lastSwing = now;
            boolean theirs = AvatarSwings.step(this, s, starts, starts ? blows++ : blows);
            if (starts || !theirs) combat = theirs;
        }
        if (combat) { attackAnim = oAttackAnim = 0; swinging = false; }
        boolean painted = body() != null;
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            if (slot == EquipmentSlot.BODY) continue;
            ItemStack worn = s.getItemBySlot(slot);
            // the plain leather every avatar is born in would hide the painted outfit
            if (painted && (worn.is(Items.LEATHER_CHESTPLATE) || worn.is(Items.LEATHER_LEGGINGS) || worn.is(Items.LEATHER_BOOTS))) worn = ItemStack.EMPTY;
            if (getItemBySlot(slot) != worn) setItemSlot(slot, worn);
        }
        useItem = s.getUseItem();
        useItemRemaining = s.getUseItemRemainingTicks();
        setLivingEntityFlag(LIVING_ENTITY_FLAG_IS_USING, s.isUsingItem());
        setLivingEntityFlag(LIVING_ENTITY_FLAG_OFF_HAND, s.isUsingItem() && s.getUsedItemHand() == net.minecraft.world.InteractionHand.OFF_HAND);
    }

    /** Draws it in its source's place; false when it could not be, and the caller draws the old way. */
    boolean draw(float height, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        PoseStack own = new PoseStack();                                        // a renderer that throws half way must not leave the game's own stack bent
        own.last().pose().set(pose.last().pose());
        own.last().normal().set(pose.last().normal());
        try {
            follow();
            own.scale(height, height, height);
            renderer().render(this, yaw, partial, own, buffers, light);
            return true;
        } catch (RuntimeException | LinkageError e) {
            broken = true;
            LoggerFactory.getLogger(AvatarPuppet.class).error("An avatar could not be drawn as a player; avatars are drawn the plain way until the next start", e);
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    EntityRenderer<AbstractClientPlayer> renderer() {
        return (EntityRenderer<AbstractClientPlayer>) (EntityRenderer<?>) Minecraft.getInstance().getEntityRenderDispatcher().getRenderer(this);
    }
}
