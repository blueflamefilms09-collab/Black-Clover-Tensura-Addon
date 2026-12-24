#!/bin/sh
# rebuilds the look and every sheet (the weapons need bpy: build_weapons.py)
cd "$(dirname "$0")/.." || exit 1
P=source/sheet.py; C=../../../../../npc_skin_guide/tools/skin_check.py
python3 -B source/build_look.py && python3 -B $C model/stonehide.png --geo model/stonehide_parts.geo.json model/stonehide_parts.png --geo model/stonehide_armour.geo.json model/stonehide_armour.png || exit 1
python3 -B $P look source/before.json renders/look_before.png && python3 -B $P look source/after.json renders/look_after.png && python3 -B $P pair renders/look_before.png renders/look_after.png renders/look_before_after.png && python3 -B $P look source/after_unarmed.json renders/look_after_unarmed.png && python3 -B $P swing source/after.json renders/look_swing_test.png || exit 1
for e in effects/*.py; do python3 -B $P effect "$e" "renders/$(basename "$e" .py).png" source/after.json || exit 1; done
