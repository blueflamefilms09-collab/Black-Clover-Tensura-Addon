#!/bin/bash
# bash tools/magic_art/pack/setup.sh : unpacks the drawing kit where its scripts expect it (they carry fixed paths)
set -e; R=$(cd "$(dirname "$0")/../../.." && pwd); S=/tmp/claude-0/s/965077976365/scratchpad; mkdir -p $S; tar -C $S -xJf $R/tools/magic_art/pack/kit.tar.xz
[ -e /home/user/Black-Clover-Tensura-Addon ] || ln -s "$R" /home/user/Black-Clover-Tensura-Addon
python3 -c "import PIL, numpy" 2>/dev/null || pip install -q --break-system-packages pillow numpy
command -v ffmpeg >/dev/null || echo "no ffmpeg: stills work, films do not (none are needed)"
command -v javac >/dev/null || echo "NO JAVA: install JDK 21 first"
[ -x $S/bv/bin/python ] || { uv venv -q -p 3.13 $S/bv && uv pip install -q -p $S/bv/bin/python bpy pillow numpy scipy; } || echo "no Blender module: say so in the report"
bash $S/magic/work/hq_blood/new.sh blood_bullet 1,4,8,14 && echo "KIT WORKS: $S/magic/work/hq_blood/n_blood_bullet.png"
