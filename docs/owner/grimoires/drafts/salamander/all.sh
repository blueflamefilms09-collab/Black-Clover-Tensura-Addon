cd $(dirname $0); python3 - <<'Q'
s=open('sal_core.py').read(); open('sal.py','w').write(s.replace('#BIG#\n',open('big.py').read()).replace('#SMALL#\n','# ------------------------------------------------------------------ the young one\n'+open('small.py').read()))
Q
./py.sh sal.py out; ./py.sh bake.py out; python3 anim.py out
