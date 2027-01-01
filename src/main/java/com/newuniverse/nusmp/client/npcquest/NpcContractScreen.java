package com.newuniverse.nusmp.client.npcquest;

import com.newuniverse.nusmp.npcquest.NpcContractNet;
import com.newuniverse.nusmp.npcquest.NpcContracts;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/** The contract window: a notice pinned on a board, the character's portrait, what is needed (met or missing), the reward and a wax seal to press. It only draws and asks; the server decides. */
public final class NpcContractScreen extends Screen {
    private static final int W = 320, H = 220;
    private static final ResourceLocation BOARD = tex("board"), SEAL = tex("seal"), LOCKED = tex("seal_locked");
    private NpcContractNet.View view;
    private float s = 1, ox, oy;

    private NpcContractScreen(NpcContractNet.View view) {
        super(Component.literal(view.title()));
        this.view = view;
    }

    private static ResourceLocation tex(String n) { return ResourceLocation.fromNamespaceAndPath("anime_multiverse", "textures/gui/npc_quest/" + n + ".png"); }

    public static void show(NpcContractNet.View v) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof NpcContractScreen open && open.view.id().equals(v.id())) open.view = v;
        else {
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 1f, 1f));
            mc.setScreen(new NpcContractScreen(v));
        }
    }

    @Override protected void init() {
        s = Math.min(1.6f, Math.min((width - 8f) / W, (height - 8f) / H));
        ox = (width - W * s) / 2;
        oy = (height - H * s) / 2;
    }

    @Override public boolean isPauseScreen() { return false; }

    private static ItemStack stack(String id) {
        ResourceLocation r = ResourceLocation.tryParse(id);
        return r == null ? ItemStack.EMPTY : new ItemStack(BuiltInRegistries.ITEM.get(r));
    }

    private void text(GuiGraphics g, String t, int x, int y, int w, int colour) {
        String cut = font.width(t) <= w ? t : font.plainSubstrByWidth(t, w - font.width("...")) + "...";
        g.drawString(font, cut, x, y, colour, false);
    }

    private int wrap(GuiGraphics g, String t, int x, int y, int w, int lines, int colour) {
        var split = font.split(Component.literal(t), w);
        for (int i = 0; i < Math.min(lines, split.size()); i++, y += 10) g.drawString(font, split.get(i), x, y, colour, false);
        return y;
    }

    private boolean pressable() { return view.state() == NpcContracts.OFFER || view.state() == NpcContracts.READY; }

    @Override public void render(GuiGraphics g, int mx, int my, float partial) {
        renderTransparentBackground(g);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(ox, oy, 0);
        pose.scale(s, s, 1);
        g.blit(BOARD, 0, 0, W, H, 0, 0, 640, 440, 640, 440);
        // portrait: the character itself in a gold frame
        g.fill(18, 18, 92, 106, 0xFF8A5F1D);
        g.fill(21, 21, 89, 103, 0xFF261E2C);
        pose.popPose();
        if (minecraft.level != null && minecraft.level.getEntity(view.entity()) instanceof LivingEntity who) {
            com.newuniverse.nusmp.client.arc.ArcNpcRenderer.portrait = true;
            InventoryScreen.renderEntityInInventoryFollowsMouse(g, (int) (ox + 21 * s), (int) (oy + 21 * s), (int) (ox + 89 * s), (int) (oy + 103 * s), (int) (40 * s), 0.35f, mx, my, who);
            com.newuniverse.nusmp.client.arc.ArcNpcRenderer.portrait = false;
        }
        pose.pushPose();
        pose.translate(ox, oy, 400);
        pose.scale(s, s, 1);
        g.fill(14, 101, 96, 114, 0xFF1C2E23);
        String name = font.plainSubstrByWidth(view.name(), 78);
        g.drawString(font, name, 55 - font.width(name) / 2, 104, 0xFFF3DC9A, false);
        text(g, "Reward", 18, 120, 76, 0xFF8C2F1F);
        int y = 131;
        for (var r : view.rewards()) {
            if (y > 185) break;
            ItemStack it = stack(r.item());
            g.renderItem(it, 16, y - 2);
            text(g, r.count() + "x " + it.getHoverName().getString(), 34, y + 2, 66, 0xFF3A2716);
            y += 17;
        }
        if (view.xp() > 0) text(g, view.xp() + " XP", 34, y + 2, 66, 0xFF33682F);
        // right side
        text(g, view.title(), 106, 18, 198, 0xFF2A1A0E);
        int top = wrap(g, "\"" + view.quote() + "\"", 106, 31, 198, 3, 0xFF5C4022) + 2;
        g.fill(106, top, 304, top + 1, 0xFFA47C47);
        top += 5;
        text(g, "You need", 106, top, 198, 0xFF8C2F1F);
        top += 11;
        for (var n : view.needs()) {
            g.fill(106, top, 304, top + 20, n.ok() ? 0x38FFF3D2 : 0x28A5301E);
            g.fill(106, top, 108, top + 20, n.ok() ? 0xFF3F7A3A : 0xFFA5301E);
            g.renderItem(stack(n.icon()), 112, top + 2);
            text(g, n.name(), 133, top + 2, 170, 0xFF2A1A0E);
            text(g, (n.ok() ? "\u2714 " : "\u2716 ") + n.note(), 133, top + 11, 170, n.ok() ? 0xFF33682F : 0xFFA5301E);
            top += 22;
        }
        String count = view.state() == NpcContracts.ACTIVE || view.state() == NpcContracts.READY ? " (" + view.progress() + "/" + view.target() + ")" : "";
        wrap(g, "Goal: " + view.task() + count, 106, top + 2, 150, 3, 0xFF2A1A0E);
        String foot = switch (view.state()) {
            case NpcContracts.LOCKED -> "You cannot start this yet.";
            case NpcContracts.OFFER -> "Press the seal to take it.";
            case NpcContracts.ACTIVE -> "Come back when it is done.";
            case NpcContracts.READY -> "Done! Press the seal.";
            default -> "Contract complete.";
        };
        text(g, foot, 18, 200, 180, view.state() == NpcContracts.LOCKED ? 0xFFA5301E : 0xFF33682F);
        g.blit(pressable() || view.state() == NpcContracts.DONE ? SEAL : LOCKED, 260, 160, 42, 42, 0, 0, 96, 96, 96, 96);
        String word = switch (view.state()) {
            case NpcContracts.OFFER -> "Accept";
            case NpcContracts.READY -> "Claim";
            case NpcContracts.ACTIVE -> "Taken";
            case NpcContracts.DONE -> "Done";
            default -> "Locked";
        };
        g.drawString(font, word, 281 - font.width(word) / 2, 204, pressable() ? 0xFF8C1A10 : 0xFF5C5145, false);
        g.fill(214, 194, 250, 208, 0x66FFF3D2);
        g.renderOutline(214, 194, 36, 14, 0xFF8A6535);
        g.drawString(font, "Close", 232 - font.width("Close") / 2, 197, 0xFF5C4022, false);
        pose.popPose();
    }

    @Override public void renderBackground(GuiGraphics g, int mx, int my, float partial) { }

    @Override public boolean mouseClicked(double x, double y, int button) {
        double gx = (x - ox) / s, gy = (y - oy) / s;
        if (button == 0 && pressable() && gx >= 258 && gx <= 304 && gy >= 158 && gy <= 214) {
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VILLAGER_WORK_CARTOGRAPHER, 1f, 1f));
            PacketDistributor.sendToServer(new NpcContractNet.Press(view.entity(), view.id()));
            return true;
        }
        if (button == 0 && gx >= 214 && gx <= 250 && gy >= 194 && gy <= 208) {
            onClose();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }
}
