# floating_castle_arc pack: start here

This is for the mod-building Claude session. Read the files in this order:

1. `FLOATING_CASTLE_ARC_MASTER.md`: the whole arc. It covers what already exists, the floating dungeon, who is where, Zagred's arc mode act by act, allies, designs, drops and build order.
2. `ZAGRED_GRIMOIRES.md`: the Basic grimoire (6 Words, ×1) and the Genesis Five-Leaf grimoire (18 Words, ×5→×10, one per world).
3. `drops/DROP_SPEC.md`, then `drops/<boss>.md` / `.json` for every boss. The indexes list every new item id.
4. `CANON_LOOKS_AND_MAGIC.md`: canon text for every character (Fandom wiki, CC BY-SA).
5. `code/`: pure, tested rule classes (`ZagredArcRules`, `ZagredGrimoires`) under `com.newuniverse.nusmp.arc.zagred`.
6. `IMAGE_PROMPTS.md`, `floating_castle_layout.png` and `refs/`: art direction. The reference images are for reference only and must not ship in the jar.

Ground rule: build on the existing `arc/zagred`, `elf_event` and `shadow_palace` code. Do not duplicate it.
