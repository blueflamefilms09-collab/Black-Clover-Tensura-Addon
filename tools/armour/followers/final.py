import sheet; from plan import ROWS,RANK; from multiprocessing import Pool; from PIL import Image
if __name__=='__main__':
    with Pool(4) as p:
        for r,row in zip(RANK,ROWS):
            t=p.map(sheet.one,[i for i,_ in row],1); w,h=t[0].size; im=Image.new('RGB',(w*3,h*(-(-len(t)//3))),(20,20,26))
            for i,x in enumerate(t): im.paste(x,(i%3*w,i//3*h))
            im.save(f'{sheet.RR}/docs/previews/armour/followers_{r.lower()}.jpg',quality=88)
