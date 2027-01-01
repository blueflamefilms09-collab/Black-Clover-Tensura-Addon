#!/bin/bash
cd /tmp/claude-0/s/965077976365/scratchpad/flow; export JAVA_TOOL_OPTIONS= _JAVA_OPTIONS=
r(){ java -Xmx900m -Dbg=film/$1.png -Dpaint=tex/ -cp cls FlowFilm $2 film/$3.rgb $4 $5 $6 $7 0.468 $8 $9 ${10} "${11}" > film/$3.log 2>&1; }
while read k we wl ne nl d; do D="0,0"; [ $k = clock ] && D="0,0;3,2"; e=$((d-1)); h=$((d/2))
 r bg_$k $k ${k}_w 960 540 $we $wl 0 $e 1 "$D" & r bgn_$k $k ${k}_n0 1600 900 $ne $nl 0 $((h-1)).5 .5 "$D" & r bgn_$k $k ${k}_n1 1600 900 $ne $nl $h $e.5 .5 "$D" & wait; echo $k $(cat film/${k}_*.log | grep -o "[0-9]*$"); done <<L
stasis 2.3,1.9,4.0 0,1.0,0 1.9,1.75,3.3 0,0.95,0 70
clock 10,2.2,19 0,8,0 5,1.7,11.5 0,8.4,0 80
rewind 2.4,2.7,3.9 0,1.0,0 1.9,2.2,3.1 0,0.8,0 40
accel 2.4,2.5,4.0 0,1.0,0 1.8,2.0,3.0 0,0.95,0 40
chains 2.5,2.2,4.6 0,1.0,0 1.8,1.8,3.2 0,0.85,0 80
trinity 3.2,2.7,6.2 0,1.3,0 2.6,2.2,5.0 0,1.25,0 40
L
echo DONE
