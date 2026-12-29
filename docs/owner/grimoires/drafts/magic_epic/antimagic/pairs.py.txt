import sys
from PIL import Image
a=[Image.open(f'st/{p}.png').convert('RGB') for p in sys.argv[2:]]
im=Image.new("RGB",(max(x.width for x in a),sum(x.height+8 for x in a)));q=0
for x in a: im.paste(x,(0,q));q+=x.height+8
im.save(f'st/pair_{sys.argv[1]}.png');print(im.size)
