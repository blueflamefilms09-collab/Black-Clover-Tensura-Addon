#!/bin/sh
# look sheet: before above after
cd "$(dirname "$0")"; T=../../_tool/preview.py
python3 -B $T look before.json ../look_before.png && python3 -B $T look after.json ../look_after.png && python3 -B -c "
from PIL import Image
a,b=Image.open('../look_before.png'),Image.open('../look_after.png'); o=Image.new('RGB',(max(a.width,b.width),a.height+b.height)); o.paste(a,(0,0)); o.paste(b,(0,a.height)); o.save('../look_before_after.png')"
