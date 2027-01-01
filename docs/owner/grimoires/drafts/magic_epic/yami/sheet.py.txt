import sys
from PIL import Image
for i in sys.argv[1:]:
    a=Image.open(f'q{i}.png'); w=a.width//6; h=a.height//2; S=Image.new('RGB',(w*3,h*4))
    for r in range(2):
        for c in range(6): S.paste(a.crop((c*w,r*h,c*w+w,r*h+h)),((c%3)*w,(r+2*(c//3))*h))
    S.save(f'ref/n{i}.png')
