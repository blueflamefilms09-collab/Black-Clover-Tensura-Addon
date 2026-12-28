#!/bin/bash
# film.sh: three views, each cut in four parts drawn at the same time
unset JAVA_TOOL_OPTIONS; W=1280; H=720
clip() { name=$1; cam=$2; shift 2; # yaw pitch across cx cy cz day
 for p in "0 27" "27.5 41" "41.5 58" "58.5 109.5"; do set -- "$@"; read a b <<<"$p"; echo "$name $cam $a $b $*"; done; }
{ clip dusk true -34 8 13.5 0 2.9 0 0; clip day true 38 6 13.5 0 2.9 0 1; clip behind true 152 9 13.5 0 2.7 0 0; } | xargs -P 4 -L 1 bash -c 'java -Dcam=$1 -cp cls com.newuniverse.nusmp.vfx.client.flow.CatFilm part_$0_$(printf %05.1f $2).rgb '"$W $H"' $4 $5 $6 $7 $8 $9 0 ${10} $2 $3 0.5 2>/dev/null | sed "s/^/$0 $2: /"'
for n in dusk day behind; do cat part_${n}_*.rgb | ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgb24 -s ${W}x$H -r 40 -i - -c:v libx264 -crf 16 -pix_fmt yuv420p $n.mp4; done
