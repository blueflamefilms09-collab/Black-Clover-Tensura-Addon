W=/tmp/claude-0/s/477939591718/scratchpad/old4; T="bash $W/tools_sm/tips.sh moonblade moonblade"; J=$W/moonblade/follower/magic/MoonbladeMoves.java
for m in crescent_rend waxing_flourish; do bash $W/tools_sm/bake.sh moonblade $m >/dev/null; done
$T crescent_rend 1 weapon .06 .60 -.05 .06 .66 -1.05 > $W/tmp_look/r.txt; python3 $W/tools_sm/table.py $J crescent_rend $W/tmp_look/r.txt
$T waxing_flourish 0 weapon -.06 .60 -.05 -.06 .69 -1.18 > $W/tmp_look/r.txt; python3 $W/tools_sm/table.py $J waxing_flourish $W/tmp_look/r.txt; sed -n '1,22p' $W/tmp_look/r.txt
