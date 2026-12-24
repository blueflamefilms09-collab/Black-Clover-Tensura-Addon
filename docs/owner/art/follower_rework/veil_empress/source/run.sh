#!/bin/sh
# rebuilds the look and every sheet, one process at a time. "run.sh look" leaves the effects out.
cd "$(dirname "$0")" || exit 1
R=../renders; M=../model; S="python3 -B sheet.py"
python3 -B build_look.py && python3 -B ../../../../../../npc_skin_guide/tools/skin_check.py $M/veil_empress.png --geo $M/veil_empress_parts.geo.json $M/veil_empress_parts.png --geo $M/veil_empress_armour.geo.json $M/veil_empress_armour.png || exit 1
$S look before.json $R/look_before.png && $S look after.json $R/look_after.png && $S pair $R/look_before.png $R/look_after.png $R/look_before_after.png && $S close after.json $R/look_close.png && $S swing after.json $R/look_swing_test.png && $S aim after.json $R/look_drawn.png || exit 1
[ "$1" = look ] || for e in palace_garden veil_step petal_arrow_rain veil_of_light; do $S effect ../effects/$e.py $R/effect_$e.png after.json || exit 1; done
