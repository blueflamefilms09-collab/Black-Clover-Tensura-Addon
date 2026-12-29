import json,os,subprocess as sp,sys,glob,re
W='/tmp/claude-0/s/477939591718/scratchpad/sssr6/'; A='/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/'
k=sys.argv[1]; F='/usr/share/fonts/truetype/dejavu/DejaVuSans-Bold.ttf'
names=dict(re.findall(r'\ba\("([a-z_]+)", "([^"]+)"',open('/home/user/Black-Clover-Tensura-Addon/src/main/java/com/newuniverse/nusmp/skill/kit/KitRowsSssr2.java').read()))
t=json.load(open(W+k+'/times.json')); ids=[i for i in names if i.startswith(k+'_')]; assert len(ids)==10
inp=[];flt=[];n=0
for i in ids:
    v=W+f'{k}/clips/{i}.mp4'; d=float(sp.check_output(['ffprobe','-v','error','-show_entries','format=duration','-of','csv=p=0',v])); print(i,round(d,2),t[i]['len']/20)
    inp+=['-i',v,'-i',A+f'v3/sounds/ogg_sssr6/{i}.ogg']; D=d+.8
    open(W+f'show/{i}.txt','w').write(names[i])
    flt.append(f"[{2*n}:v]fps=30,tpad=stop_mode=clone:stop_duration=0.8,trim=0:{D},setpts=PTS-STARTPTS,drawtext=fontfile={F}:textfile={W}show/{i}.txt:x=20:y=18:fontsize=30:fontcolor=white:borderw=3:bordercolor=black[v{n}];[{2*n+1}:a]aresample=44100,aformat=channel_layouts=stereo,apad,atrim=0:{D},afade=t=out:st={D-.5}:d=0.5[a{n}]"); n+=1
f=';'.join(flt)+';'+''.join(f'[v{i}][a{i}]' for i in range(n))+f'concat=n={n}:v=1:a=1[v][a]'
sp.check_call(['ffmpeg','-y','-v','error',*inp,'-filter_complex',f,'-map','[v]','-map','[a]','-c:v','libx264','-crf','25','-preset','medium','-pix_fmt','yuv420p','-c:a','aac','-b:a','128k','-movflags','+faststart',W+f'show/{k}.mp4'])
