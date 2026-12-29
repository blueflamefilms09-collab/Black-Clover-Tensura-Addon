from fix import edits
edits('plain.txt',[
("for (int o = 0; o < 2; o++) { for (int j = 0; j <= rows; j++) { float y = 0.03f + (h - 0.03f) * j / rows, q = o == 0 ? 0.30f : gap * 0.75f * (1 - 0.55f * j / rows);","for (int o = 0; o < 4; o++) { if (o > 0 && push < 0.05f) break; for (int j = 0; j <= rows; j++) { float y = 0.03f + (h - 0.03f) * j / rows, q = o == 0 ? 0.30f : gap * (0.95f - 0.29f * o) * (1 - 0.55f * j / rows) * (0.8f + 0.4f * rnd(j, 454));"),
("soil(ROCK, 0.42f) : 0xFF8A80B0","soil(ROCK, 0.62f) : 0xFF8A80B0"),
])
s=open('plain.txt').read(); a="o == 0 ? VOID : blend(BLOOD, PINK, push * 0.7f)"; assert s.count(a)==2; s=s.replace(a,"o == 0 ? VOID : o == 1 ? GARNET : o == 2 ? BLOOD : PINK"); open('plain.txt','w').write(s)
p=open('patch22.py').read(); a='r("d = D * 0.26f *","d = D * sink * 0.26f *")'; assert a in p
p=p.replace(a,'r("d = D * 0.26f * (part == 0 ? k + o : k + 1)","d = sink > 1 ? D * sink * (float) Math.pow((part == 0 ? k + o : k + 1) / 4f, 1.9f) : D * 0.26f * (part == 0 ? k + o : k + 1)"); r("if (k == 0 && part == 0 && o == 0) col","if (sink > 1) col = bright(col, 1 - 0.22f * k); if (k == 0 && part == 0 && o == 0) col")'); open('patch22.py','w').write(p)
edits('SpaceFilm.java',[("set(eye, -2.6f, 7.4f + sy, 5.6f + sx); set(fw, 11.6f, -7.0f, -5.4f);","set(eye, -5.0f, 6.6f + sy, 5.8f + sx); set(fw, 13.0f, -5.9f, -5.2f);")])
