# clips.sh key card "move|ticks|yaw|pitch|across|c|t1,t2,t3,t4,t5[|extra]" ... : clips 960x540 and rows of sheet.png
W=/tmp/claude-0/s/477939591718/scratchpad/old4; k=$1; c=$2; shift 2; mkdir -p $W/$k/clips $W/$k/rows
for a in "$@"; do IFS='|' read m n y p ac ce ts x <<<"$a"
 bash $W/$k/film.sh $k $c $m $W/$k/clips/$m.mp4 yaw=$y pitch=$p across=$ac c=$ce from=0 to=$n $x
 bash $W/$k/film.sh $k $c $m $W/$k/rows/$m.png size=480x270 cols=5 t=$ts yaw=$y pitch=$p across=$ac c=$ce $x; done
python3 - $W/$k <<'P'
import sys,json; from PIL import Image; S=sys.argv[1]; import os
i=[Image.open(f"{S}/rows/{m}.png") for m in json.load(open(S+"/times.json")) if os.path.exists(f"{S}/rows/{m}.png")]; o=Image.new("RGB",(2400,270*len(i))); [o.paste(x,(0,270*n)) for n,x in enumerate(i)]; o.save(S+"/clips/sheet.png")
P
echo done
