#!/bin/sh
# rebuilds the look and every sheet, one process at a time.  run.sh check = model, skin check, overlap test, colour shares, quad counts only
cd "$(dirname "$0")/.." || exit 1
P=source/sheet.py; C=../../../../../npc_skin_guide/tools/skin_check.py; U=source/after_unarmed.json
set -e
python3 -B source/build_look.py
python3 -B $C model/last_bulwark.png --geo model/last_bulwark_parts.geo.json model/last_bulwark_parts.png --geo model/last_bulwark_armour.geo.json model/last_bulwark_armour.png
python3 -B $P check $U; python3 -B $P gold source/before.json; python3 -B $P gold $U
for e in effects/*.py; do case $e in *bulwark_fx*) ;; *) python3 -B source/measure.py "$e";; esac; done
[ "$1" = check ] && exit
python3 -B $P look source/before.json renders/look_before.png
python3 -B $P look source/after.json renders/look_after.png
python3 -B $P pair renders/look_before.png renders/look_after.png renders/look_before_after.png
python3 -B $P look source/after_block.json renders/look_after_block.png
python3 -B $P look $U renders/look_after_unarmed.png
python3 -B $P close $U renders/look_closeups.png source/after.json
python3 -B $P swing $U renders/look_swing_test.png
python3 -B $P heads $U renders/look_head_turns.png
python3 -B $P outline source/after.json renders/look_outline.png
for e in effects/*.py; do case $e in *bulwark_fx*) ;; *) python3 -B $P effect "$e" "renders/$(basename "$e" .py).png" source/after_block.json;; esac; done
