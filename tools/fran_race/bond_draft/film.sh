cd /tmp/claude-0/s/730590474661/scratchpad/bond; unset JAVA_TOOL_OPTIONS; W=1280; H=720; rm -f part_* list.txt
job() { local n=$1 own=$2 from=$3 to=$4 cam=$5 sc=$6; for ((i=from;i<to;i+=14)); do e=$((i+13)); [ $e -ge $to ] && e=$((to-1)); echo "$n $own $(printf %03d $((i+10))) $cam $i $e.5 $sc"; done; }
E="180 0 2 0 1.62 2.5 0 1"
{ job meet false 0 30 "30 4 3.6 -0.2 1.25 0.3 0 1" meet; job twin false 0 48 "-118 9 5.2 0 1.25 0.9 0 1" twin; job otwin true 0 48 "$E" twin; job arm false 0 72 "-48 6 4.0 0 1.1 0.55 0 1" armour; job oarm true 0 72 "$E" armour; job blade false 0 46 "150 8 5.2 0 1.35 0.9 0 1" blade; job oblade true 0 46 "$E" blade; job night false 24 48 "-140 8 5.2 0 1.25 0.9 0 0" twin; } | xargs -P 4 -L 1 bash -c 'java -Down=$1 -Dscene=${13} -cp cls:m com.newuniverse.nusmp.vfx.client.flow.CatFilm part_$0_$2.rgb '"$W $H"' $3 $4 $5 $6 $7 $8 $9 ${10} ${11} ${12} 0.5 2>/dev/null'
F=/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf
mk() { cat part_${1}_*.rgb | ffmpeg -y -loglevel error -f rawvideo -pix_fmt rgb24 -s ${W}x$H -r 40 -i - -vf "${5:-null},setpts=$3*(PTS-STARTPTS),drawtext=fontfile=$F:text='$2':fontsize=28:fontcolor=white:box=1:boxcolor=black@0.55:boxborderw=10:x=(w-tw)/2:y=h-60" -r 40 -c:v libx264 -crf 18 -pix_fmt yuv420p c_$1$4.mp4; echo "file c_$1$4.mp4" >> list.txt; }
mk meet "1. She takes the sword, half speed" 2 s
mk twin "2. Twin Cast, the sword leaves its double, half speed" 2 s; mk otwin "Twin Cast, your own eyes, full speed" 1 f; mk otwin "The cross, slow" 4 z "select='between(n,54,84)'"
mk arm "3. Sword Armour, half speed" 2 s; mk oarm "Sword Armour, your own eyes, full speed" 1 f
mk blade "4. Black Thunder Blade, while awakened, half speed" 2 s; mk oblade "Black Thunder Blade, your own eyes, full speed" 1 f; mk night "The cross at night, half speed" 2 s
rm -f part_*; ffmpeg -y -loglevel error -f concat -safe 0 -i list.txt -c copy -movflags +faststart bond_film.mp4; ffprobe -v error -show_entries format=duration,size -of csv=p=0 bond_film.mp4; ffmpeg -y -loglevel error -i bond_film.mp4 -vf "fps=1.1,scale=480:-1,tile=6x6" -frames:v 1 sheet.png; echo FILM DONE
