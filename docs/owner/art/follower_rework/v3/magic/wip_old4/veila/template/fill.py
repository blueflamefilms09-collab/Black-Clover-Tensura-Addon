"""fills the nock and hand tables @N:move:from:to@ / @L:...@ into VeilAMoves.java.in"""
import re,subprocess,sys
E="/home/user/Black-Clover-Tensura-Addon/docs/owner/art/follower_rework/veil_empress/effects/"; W="/tmp/claude-0/s/477939591718/scratchpad/old4/"
def tab(m):
    k,mv,a,b=m.groups(); o=subprocess.run(["python3","-B",E+"va.py","veil_"+mv,a,b],capture_output=True,text=True).stdout.splitlines(); n={"N":0,"F":1,"L":2}[k]; return o[n].split(" ",1)[1]
s=open(W+"tmp_veila/VeilAMoves.java.in").read(); s=re.sub(r"@([NFL]):(\w+):(\d+):(\d+)@",tab,s); open(W+"veila/follower/magic/VeilAMoves.java","w").write(s)
