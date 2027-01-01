W=/tmp/claude-0/s/477939591718/scratchpad/old4; A=/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework
# kit.sh card key Class : paint and build
cd $A/$1/kit; python3 -B paint_kit.py $W/$2/paint && bash $W/../slot.sh $W/../bv/bin/python -B make_kit.py $W/$2/follower/magic/$3Models.java $W/$2/paint/magic_kit_$2.png 2>&1 | tail -4; rm -rf __pycache__
