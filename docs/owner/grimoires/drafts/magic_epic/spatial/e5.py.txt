from fix import edits
edits('plain.txt',[("d > 0 ? 1.06f : 0.92f, 541","(d > 0 ? 1.02f : 0.84f) * (part == 0 ? 0.74f : 1.04f), 541"),("0.55f, 0.35f * open); line(0, d","0.55f, 0.16f * open); line(0, d")])
