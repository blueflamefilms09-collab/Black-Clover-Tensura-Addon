package com.newuniverse.nusmp.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.screens.worldselection.EditGameRulesScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Puts every game rule of this mod under its own heading at the top of the Edit Game Rules screen. The game keeps the headings in a fixed list, so the finished rows are moved after the screen is built.
 * If a game update renames anything, the screen simply stays as the game made it.
 */
public final class GameRuleSection {
    private GameRuleSection() {}

    public static void register() { NeoForge.EVENT_BUS.addListener(GameRuleSection::arrange); }

    @SuppressWarnings("unchecked")
    private static void arrange(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof EditGameRulesScreen screen)) return;
        try {
            Set<String> ours = new HashSet<>(), series = new HashSet<>();
            GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
                @Override public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                    if (key.getId().startsWith(com.newuniverse.nusmp.migrate.OldNames.RULE)) (key.getId().startsWith("animeMultiverseSkills") ? series : ours).add(Component.translatable(key.getDescriptionId()).getString().replace(" ", ""));
                }
            });
            for (var child : screen.children()) {
                if (!(child instanceof ContainerObjectSelectionList<?> list)) continue;
                List<Object> rows = (List<Object>) (List<?>) list.children();
                List<Object> mine = new ArrayList<>();
                for (Object row : rows) if (ours.contains(label(row))) mine.add(row);
                if (mine.isEmpty()) return;
                List<Object> skills = new ArrayList<>();
                for (Object row : rows) if (series.contains(label(row))) skills.add(row);
                rows.removeAll(mine);
                rows.removeAll(skills);
                mine.add(0, heading(screen, Component.literal("Multiverse of Anime").withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW)));
                skills.add(0, heading(screen, Component.literal("Multiverse of Anime: skills by series").withStyle(ChatFormatting.BOLD, ChatFormatting.YELLOW)));
                mine.addAll(skills);
                rows.addAll(0, mine);
            }
        } catch (ReflectiveOperationException | RuntimeException failed) {
            com.mojang.logging.LogUtils.getLogger().warn("[anime_multiverse] the game rule heading could not be added: {}", failed.toString());
        }
    }

    /** The row's rule name without spaces, or "" for a heading. */
    private static String label(Object row) throws ReflectiveOperationException {
        for (Class<?> c = row.getClass(); c != null; c = c.getSuperclass()) {
            for (Field f : c.getDeclaredFields()) {
                if (!f.getName().equals("label")) continue;
                f.setAccessible(true);
                if (!(f.get(row) instanceof List<?> lines)) return "";
                StringBuilder s = new StringBuilder();
                for (Object line : lines) if (line instanceof FormattedCharSequence seq) seq.accept((i, style, cp) -> { if (cp != ' ') s.appendCodePoint(cp); return true; });
                return s.toString();
            }
        }
        return "";
    }

    private static Object heading(EditGameRulesScreen screen, Component title) throws ReflectiveOperationException {
        for (Class<?> c : EditGameRulesScreen.class.getDeclaredClasses()) {
            if (!c.getSimpleName().equals("CategoryRuleEntry")) continue;
            Constructor<?> make = c.getDeclaredConstructors()[0];
            make.setAccessible(true);
            return make.getParameterCount() == 2 ? make.newInstance(screen, title) : make.newInstance(title);
        }
        throw new NoSuchMethodException("CategoryRuleEntry");
    }
}
