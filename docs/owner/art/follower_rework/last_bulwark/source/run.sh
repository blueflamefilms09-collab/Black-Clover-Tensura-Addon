#!/bin/sh
# rebuilds the look and every sheet, one process at a time
cd "$(dirname "$0")/.." || exit 1
P=source/sheet.py; C=../../../../../npc_skin_guide/tools/skin_check.py
python3 -B source/build_look.py && python3 -B $C model/last_bulwark.png --geo model/last_bulwark_parts.geo.json model/last_bulwark_parts.png --geo model/last_bulwark_armour.geo.json model/last_bulwark_armour.png || exit 1
[ "$1" = check ] && exit
python3 -B $P look source/before.json renders/look_before.png && python3 -B $P look source/after.json renders/look_after.png && python3 -B $P pair renders/look_before.png renders/look_after.png renders/look_before_after.png && python3 -B $P look source/after_block.json renders/look_after_block.png && python3 -B $P look source/after_unarmed.json renders/look_after_unarmed.png && python3 -B $P swing source/after.json renders/look_swing_test.png || exit 1
for e in effects/*.py; do case $e in *bulwark_fx*) ;; *) python3 -B $P effect "$e" "renders/$(basename "$e" .py).png" source/after_block.json || exit 1;; esac; done
