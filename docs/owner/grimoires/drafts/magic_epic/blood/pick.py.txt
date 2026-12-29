import sys; from PIL import Image
# pick.py out page:i,j,k,l ...
rows=sys.argv[2:]; o=Image.new('RGB',(1920,810*len(rows)))
for r,x in enumerate(rows):
    p,c=x.split(':'); im=Image.open(f'n_{p}.png')
    for k,i in enumerate(c.split(',')): i=int(i); o.paste(im.crop((i*480,0,i*480+480,810)),(k*480,r*810))
o.save(sys.argv[1])
