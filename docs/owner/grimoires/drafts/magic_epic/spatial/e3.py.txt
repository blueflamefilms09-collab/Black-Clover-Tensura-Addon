from fix import edits
edits('plain.txt',[
("bowl(m, 0, 0.012f, 0, wide * 1.02f * blow, full, 620);","sink = 2.1f; bowl(m, 0, 0.012f, 0, wide * 1.02f * blow, full, 620); sink = 1;"),

("(blow * (1.55f + 0.65f * rnd(k, 627))","(blow * (1.85f + 0.60f * rnd(k, 627))"),
("0.7f, 0.5f * blow * (1 - back)); }","0.7f, 0.22f * blow * (1 - back)); }"),
("thrown(m, t - 0.4f, -wide * 0.5f, -wide * 0.4f, wide * 0.5f, wide * 0.4f, 0, 2.6f, 0.21f, 19, m.some(30, 14), 650);","for (int d = -1; d <= 1; d += 2) thrown(m, t - 0.4f, -wide * 0.8f, d * wide * 0.7f, wide * 0.8f, d * wide * 0.7f, 0, 2.9f, 0.19f, 19, m.some(15, 7), 650 + d);"),
("x = len + 0.9f + (at + 5.5f) * (1 - ease((a + 2.2f) / 7.5f)) + 0.25f * i","x = len + 1.9f + (at + 4.5f) * (1 - ease((a + 2.2f) / 7.5f)) + 1.05f * i"),
])
s=open('plain.txt').read(); s=s.replace("for (int k = 0; k < 1; k++) sink","sink"); s=s.replace(" else { for (int j = 0; j < 0; j++) { } m.net(KIT, false, 2); }"," else m.net(KIT, false, 2);").replace("if (o == 0 || push > 0.05f) m.net(KIT, false, 2); else m.net(KIT, false, 2);","m.net(KIT, false, 2);").replace("if (lip > tall) for (int i = 0; i < 1; i++) {","if (lip > tall) {"); open('plain.txt','w').write(s)
p=open('patch22.py').read()
if 'sink' not in p:
    p=p.replace('# --- shootdown','r("torn = 0.20f; private static boolean","torn = 0.20f, sink = 1; private static boolean"); r("d = D * 0.26f *","d = D * sink * 0.26f *")\n# --- shootdown'); open('patch22.py','w').write(p)
edits('SpaceFilm.java',[("set(eye, -2.4f, 3.6f, 6.4f); set(fw, 9.6f, -2.9f, -6.4f);","set(eye, -4.0f, 3.9f, 7.2f); set(fw, 10.6f, -3.1f, -7.0f);"),("set(eye, -3.6f, 5.4f + sy, 5.4f + sx); set(fw, 13.1f, -5.3f, -5.4f);","set(eye, -2.6f, 7.4f + sy, 5.6f + sx); set(fw, 11.6f, -7.0f, -5.4f);")])
