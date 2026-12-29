package com.newuniverse.nusmp.arc.kakashi;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.network.Filterable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.world.item.component.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

/**
 * 5.85.0 (owner): the manga Kakashi reads while he fights his students drops from him as three readable books: plain written books (the vanilla reading screen) whose cover is its own picture
 * (custom model data 1..3 on the written book; models and textures under {@code manga/}, drawn by tools/gen_kakashi_manga.py, a hand-coded Pillow script, not an art app). The stories are an original, family-friendly
 * parody of a wandering writer's romance-adventure novels ("Paradise of the Leaf"): they are written for this mod, not copied from anything. Server side only drops them; reading is vanilla.
 * Cost: building a stack on a kill (a handful of strings), nothing per tick.
 */
public final class KakashiManga {
    private KakashiManga() {}

    public static final int VOLUMES = 3;
    public static final String AUTHOR = "Jiraiya of the Leaf";
    public static final String[] TITLES = {"Paradise of the Leaf I: The Wandering Writer", "Paradise of the Leaf II: The Spring Mix-Up", "Paradise of the Leaf III: The Promise Under the Maple"};

    private static final String[][] PAGES = {
            {"PARADISE OF THE LEAF\nVolume I\nThe Wandering Writer\n\nA novel of travel, tea and trouble.",
                    "Haruto was a writer with no money and a very good hat. Each spring he walked from the Leaf Village toward the sea, selling stories for soup.",
                    "At the mountain inn he met Sakiko, who kept the books and the keys. \"A writer?\" she said. \"Then tell me a story or sleep in the barn.\"",
                    "He told her about a fox who stole the moon to light a dark road. She laughed, then stopped, because the lamp in the hall had gone out.",
                    "In the dark, someone was moving through the inn. Haruto lit a match. It was only the cook, hunting for the last dumpling.",
                    "\"Your stories are dangerous,\" Sakiko said, smiling. \"They make the night feel small.\" She gave him the room by the window.",
                    "In the morning his hat was gone. On the table lay a note: 'Finish the story and you may have it back.' He sat down and began to write."},
            {"PARADISE OF THE LEAF\nVolume II\nThe Spring Mix-Up\n\nWherein two travellers take the wrong bath.",
                    "The village of Yuzumi was famous for its hot springs and its very small signs. Haruto read none of them.",
                    "He followed the steam, the steam led to a door, and the door opened on Sakiko's aunt, who was holding a bucket and a long wooden spoon.",
                    "\"Wrong side!\" she cried. Haruto fled with his towel, his notebook and his dignity, in that order, and ran straight into the mayor.",
                    "The mayor was delighted. \"A writer! Tonight is the Lantern Festival. We need a speech, and the man who was meant to give it has lost his voice.\"",
                    "Haruto spoke about steam, hats and wrong doors. The village laughed so hard the lanterns shook. Sakiko clapped loudest.",
                    "Afterward she found him by the water. \"You made them forget the rain,\" she said. \"Write that one down.\" He did, and blushed all the way home."},
            {"PARADISE OF THE LEAF\nVolume III\nThe Promise Under the Maple\n\nThe last volume of the road.",
                    "Autumn came, and with it the day Haruto had put off: the road to the sea ended, and he had to choose where his story ended too.",
                    "Sakiko waited under the old maple at the crossroads, where the leaves fall red and the wind keeps secrets. She had packed two bags.",
                    "\"You said the inn was too small for a storyteller,\" she said. \"So I sold the inn. Somebody has to keep your books.\"",
                    "They walked the last mile in silence, as people do when they are happy and afraid of saying so. The sea was grey and enormous.",
                    "Haruto opened his notebook and found, on the first page, his stolen hat's note: 'Finish the story and you may have it back.'",
                    "He wrote: 'And they lived on the shore, argued about dinner, and never ran out of tales.' The hat was on the doorstep that night. The End."}};

    /** The vanilla written-book title is limited to 32 characters (a longer one crashes the client on the drop, 5.93.0); the full name stays on the cover page. */
    static String shortTitle(String t) {
        int c = t.indexOf(':');
        String s = c > 0 ? t.substring(0, c) : t;
        return s.length() <= 32 ? s : s.substring(0, 32);
    }

    /** The pages of a volume (1..3), each short enough to fit a book page. */
    public static List<String> pages(int volume) {
        String[] p = PAGES[Math.floorMod(volume - 1, VOLUMES)];
        List<String> l = new ArrayList<>(p.length);
        for (String s : p) l.add(s);
        return l;
    }

    /** A readable copy of a volume (1..3) with its own cover. */
    public static ItemStack stack(int volume) {
        int v = Math.floorMod(volume - 1, VOLUMES) + 1;
        List<Filterable<Component>> pages = new ArrayList<>();
        for (String s : pages(v)) pages.add(Filterable.passThrough(Component.literal(s)));
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        book.set(DataComponents.WRITTEN_BOOK_CONTENT, new WrittenBookContent(Filterable.passThrough(shortTitle(TITLES[v - 1])), AUTHOR, 0, pages, true));
        book.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(v));
        return book;
    }
}
