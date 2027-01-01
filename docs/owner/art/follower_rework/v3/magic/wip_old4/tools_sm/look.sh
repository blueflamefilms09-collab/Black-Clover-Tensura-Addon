# look.sh key card move "times" out [extra] : side view (game's own) + three-quarter + back
W=/tmp/claude-0/s/477939591718/scratchpad/old4; k=$1;c=$2;m=$3;T=$4;o=$5; ac=${6:-16}; cz=${7:-0}; cy=${8:-2}; shift 8 2>/dev/null
F="bash $W/stone/film.sh"; n=$(echo $T | tr ',' '\n' | wc -l)
$F $k $c $m $W/tmp_look/v1.png size=480x270 t=$T cols=$n yaw=-90 pitch=3 across=$ac c=0,$cy,$cz "$@"
$F $k $c $m $W/tmp_look/v2.png size=480x270 t=$T cols=$n yaw=${Y2:--35} pitch=14 across=$ac c=0,$cy,$cz "$@" >/dev/null
$F $k $c $m $W/tmp_look/v3.png size=480x270 t=$T cols=$n yaw=${Y3:-160} pitch=18 across=$ac c=0,$cy,$cz "$@" >/dev/null
python3 -c "
from PIL import Image
i=[Image.open('$W/tmp_look/v%d.png'%k) for k in (1,2,3)]; o=Image.new('RGB',(i[0].width,810)); [o.paste(x,(0,270*k)) for k,x in enumerate(i)]; o.save('$o')"
