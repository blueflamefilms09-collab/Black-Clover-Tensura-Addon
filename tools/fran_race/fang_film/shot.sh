#!/bin/bash
# shot.sh out.png cols "yaw pitch across cx cy cz day [only]" t t t ...   (each moment a process, four at once)
out=$1; cols=$2; read yaw pitch across cx cy cz day only <<<"$3"; shift 3; W=${SZ:-800x500}; w=${W%x*}; h=${W#*x}; d=$(mktemp -d); n=0
unset JAVA_TOOL_OPTIONS
for t in "$@"; do echo "$(printf %03d $n) $t"; n=$((n+1)); done | xargs -P 4 -L 1 bash -c 'java -Dlow=${LOW:-false} -Down=${OWN:-false} -Dcam=${CAM:-false} -cp cls:/home/user/Black-Clover-Tensura-Addon/build/classes/java/main com.newuniverse.nusmp.vfx.client.flow.CatFilm '$d'/$0.rgb '"$w $h $yaw $pitch $across $cx $cy $cz 0 $day"' $1 $1 1 '"$only"' | sed "s/^/$1: /"'
python3 - $d $w $h $cols $out <<'P'
import sys,glob
from PIL import Image
d,w,h,c,o=sys.argv[1:]; w,h,c=int(w),int(h),int(c); f=sorted(glob.glob(d+'/*.rgb')); s=Image.new('RGB',(w*min(c,len(f)),h*-(-len(f)//c)))
for i,x in enumerate(f): s.paste(Image.frombytes('RGB',(w,h),open(x,'rb').read()),(i%c*w,i//c*h))
s.save(o)
P
