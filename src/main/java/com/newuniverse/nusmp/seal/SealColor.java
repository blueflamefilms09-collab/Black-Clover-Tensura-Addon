package com.newuniverse.nusmp.seal;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.Arrays;

/** The colour each player picked for their Sealing Magic (/sealcolor, for everyone): kept with the player by the server, through death. Looks only. */
public final class SealColor {
    private SealColor() {}

    private static final String KEY = "nusmp_seal_tint", TOLD = "nusmp_seal_tint_told";

    private static CompoundTag data(Player p) {
        CompoundTag pd = p.getPersistentData();
        if (!pd.contains(Player.PERSISTED_NBT_TAG, 10)) pd.put(Player.PERSISTED_NBT_TAG, new CompoundTag());
        return pd.getCompound(Player.PERSISTED_NBT_TAG);
    }

    public static SealTint of(Player p) {
        SealTint t = SealTint.byId(data(p).getString(KEY));
        return t == null ? SealTint.GOLD : t;
    }

    public static void set(Player p, SealTint t) {
        data(p).putString(KEY, t.id);
        data(p).putBoolean(TOLD, true);
    }

    /** The first seal of a player tells them, once, that the colour is theirs to choose. */
    public static void tell(ServerPlayer p) {
        if (data(p).getBoolean(TOLD)) return;
        data(p).putBoolean(TOLD, true);
        p.sendSystemMessage(choices(of(p)));
    }

    /** One line with the four colours, each one to click. */
    private static Component choices(SealTint now) {
        MutableComponent line = Component.literal("Your seals can wear another colour: ").withStyle(ChatFormatting.GRAY);
        for (SealTint t : SealTint.values()) line.append(Component.literal("[" + t.label + (t == now ? ", worn now" : "") + "] ")
                .withStyle(s -> s.withColor(t.argb() & 0xFFFFFF).withClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/sealcolor " + t.id))));
        return line;
    }

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("sealcolor")
                .executes(ctx -> { ServerPlayer p = ctx.getSource().getPlayerOrException(); p.sendSystemMessage(choices(of(p))); return 1; })
                .then(Commands.argument("color", StringArgumentType.word())
                        .suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(SealTint.values()).map(t -> t.id), b))
                        .executes(ctx -> {
                            ServerPlayer p = ctx.getSource().getPlayerOrException();
                            SealTint t = SealTint.byId(StringArgumentType.getString(ctx, "color"));
                            if (t == null) { p.sendSystemMessage(choices(of(p))); return 0; }
                            set(p, t);
                            p.sendSystemMessage(Component.literal("Your seals are now: " + t.label).withStyle(s -> s.withColor(t.argb() & 0xFFFFFF)));
                            return 1;
                        })));
    }
}
