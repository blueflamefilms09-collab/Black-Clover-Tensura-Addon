#!/bin/sh
# rebuilds the look and every sheet; "run.sh look" leaves the effects out
cd "$(dirname "$0")/.." || exit 1
P=source/sheet.py; C=../../../../../npc_skin_guide/tools/skin_check.py
python3 -B source/build_look.py && python3 -B source/check.py && python3 -B $C model/fenrir.png --geo model/fenrir_parts.geo.json model/fenrir_parts.png --geo model/fenrir_armour.geo.json model/fenrir_armour.png || exit 1
python3 -B $P look source/before.json renders/look_before.png && python3 -B $P look source/after.json renders/look_after.png && python3 -B $P pair renders/look_before.png renders/look_after.png renders/look_before_after.png && python3 -B $P close source/after.json renders/look_close.png && python3 -B $P swing source/after.json renders/look_swing_test.png && python3 -B $P hand source/before.json source/after.json renders/look_hand.png || exit 1
[ "$1" = look ] && exit
E="effects/ragnarok_hunt.py effects/hunt_leap.py effects/spectral_lunge.py"; python3 -B $P budget $E || exit 1
for e in $E; do python3 -B $P effect "$e" "renders/effect_$(basename "$e" .py).png" source/after.json || exit 1; done
