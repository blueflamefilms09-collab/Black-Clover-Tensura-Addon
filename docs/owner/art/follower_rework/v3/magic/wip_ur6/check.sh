#!/bin/bash
# bash check.sh <key> [move id part|all] : compiles this follower's classes and prints per attack: length, peak quads, first/last tick, broken numbers, allocation per frame
W=/tmp/claude-0/s/477939591718/scratchpad/ur6; k=$1; J=$W/$k/jc; rm -rf $J; mkdir -p $J
bash $W/../slot.sh javac --release 21 -sourcepath /home/user/Black-Clover-Tensura-Addon/src/main/java -XDignore.symbol.file -proc:none -nowarn -d $J $(find $W/$k/follower -name '*.java') 2>&1 | grep -v Picked
bash $W/../slot.sh javac -cp $J -d $J $W/Check.java 2>&1 | grep -v Picked
bash $W/../slot.sh java -cp $J Check $W ${2:-all} $k 2>&1 | grep -v Picked
