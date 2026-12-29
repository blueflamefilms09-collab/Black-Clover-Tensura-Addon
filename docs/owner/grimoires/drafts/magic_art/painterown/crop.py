import sys
from PIL import Image
im=Image.open('sheet.jpg'); W,H=im.size; rh=H/13
rows=[int(a) for a in sys.argv[1].split(',')]
out=Image.new('RGB',(W*4//5, int(rh*len(rows)*0.8)))
for n,r in enumerate(rows):
    out.paste(im.crop((0,int(r*rh),W,int((r+1)*rh))).resize((W*4//5,int(rh*0.8))),(0,int(n*rh*0.8)))
out.save('z.jpg')
