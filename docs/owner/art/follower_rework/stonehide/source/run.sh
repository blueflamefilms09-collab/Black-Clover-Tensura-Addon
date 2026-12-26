#!/bin/sh
# rebuilds the look and every sheet, about 5 minutes (the weapons need a Python with bpy: build_weapons.py)
cd "$(dirname "$0")/.." || exit 1
P="python3 -B source/sheet.py"; C=../../../../../npc_skin_guide/tools/skin_check.py; A=source/after.json
python3 -B source/build_look.py && python3 -B $C model/stonehide.png --geo model/stonehide_parts.geo.json model/stonehide_parts.png --geo model/stonehide_armour.geo.json model/stonehide_armour.png || exit 1
$P check $A && $P look source/before.json renders/look_before.png && $P look $A renders/look_after.png && $P look source/after_unarmed.json renders/look_after_unarmed.png && $P pair source/before.json source/after_unarmed.json renders/look_before_after.png || exit 1
$P swing $A renders/look_swing_test.png && $P proof $A renders/look_closeups.png && $P orbit $A renders/look_stones_arc.png && $P field $A source/before.json ../last_bulwark/source/after_unarmed.json renders/look_distance_and_outline.png && $P choice $A source/after_maul.json renders/choice_club_or_maul.png || exit 1
python3 -B source/peak.py || exit 1
for e in effects/*.py; do $P effect "$e" "renders/$(basename "$e" .py).png" $A || exit 1; done
