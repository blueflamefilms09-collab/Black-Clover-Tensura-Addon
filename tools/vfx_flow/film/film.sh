#!/bin/bash
# film.sh spell tag eye at w h step : raw frames, 0..58 ticks
F=/tmp/claude-0/s/965077976365/scratchpad/flow; cd $F; java -Xmx1200m -Dpaint=tex/ -cp cls FlowFilm $1 film/$1_$2.rgb $5 $6 $3 $4 0.468 0 58 ${7:-.5} "0.7,0.5;-1.6,-1.2" > film/$1_$2.log 2>&1; tail -1 film/$1_$2.log
