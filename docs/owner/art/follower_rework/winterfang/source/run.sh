#!/bin/sh
# rebuilds the look and every sheet
cd "$(dirname "$0")/.." || exit 1
P=source/sheet.py; C=../../../../../npc_skin_guide/tools/skin_check.py
python3 -B source/build_look.py && python3 -B source/clip_check.py || exit 1
for v in "" _wolf; do python3 -B $C model/winterfang$v.png --geo model/winterfang${v}_parts.geo.json model/winterfang${v}_parts.png --geo model/winterfang_armour.geo.json model/winterfang_armour.png && python3 -B $P look source/after$v.json renders/look_after$v.png && python3 -B $P close source/after$v.json renders/look_close$v.png || exit 1; done
python3 -B $P look source/before.json renders/look_before.png && python3 -B $P pair renders/look_before.png renders/look_after.png renders/look_before_after.png && python3 -B $P swing source/after.json renders/look_swing_test.png && python3 -B $P shapes renders/look_silhouettes.png source/after.json ../fenrir/source/after.json || exit 1
[ "$1" = look ] || for e in effects/maw_bite.py effects/hoarfrost_leap.py effects/white_hunt.py; do python3 -B $P effect "$e" "renders/effect_$(basename "$e" .py).png" source/after.json || exit 1; done
