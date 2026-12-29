# bake.sh key move : body pose into fx
W=/tmp/claude-0/s/477939591718/scratchpad/old4; cd /home/user/Black-Clover-Tensura-Addon; bash $W/../slot.sh python3 -B tools/followers/film/pose.py $2 $W/$1/fx 2>&1 | tail -3
