import sys
from PIL import Image
I=[Image.open('st/%s.png'%p) for p in sys.argv[2:]];W=1920
I=[i.resize((W,int(W*i.height/i.width))) for i in I];a=Image.new('RGB',(W,sum(i.height for i in I)));y=0
for i in I:a.paste(i,(0,y));y+=i.height
a.save(sys.argv[1])
