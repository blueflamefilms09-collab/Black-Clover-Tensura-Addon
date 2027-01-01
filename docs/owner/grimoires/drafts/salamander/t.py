from q import *
run([dict(out=f'{O}/shots/t{i}.png',size=[520,520],samples=10,day=d,cam=[[0,-22,8.2],[0,0,6.0],44],models=[model('dragon',50,'breathe',1.0,k=1/21,at=[-2.8,1,2.9],face='roaring'),model('salamander',50,'breathe',.8,k=1/9,at=[4.5,-3,1.5],face='roaring')]) for i,d in enumerate((0,1))],'t'); grid([f'{O}/shots/t{i}.png' for i in range(2)],2,O+'/SHEET_BREATH_2.png')
