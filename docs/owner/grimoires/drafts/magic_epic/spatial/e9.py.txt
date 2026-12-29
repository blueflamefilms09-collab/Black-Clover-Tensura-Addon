from fix import edits
edits('SpaceFilm.java',[('for (float t = -6 * f(s[2]) - 2; t < last + 4 * f(s[2]); t += st1)','for (float t = s.length > 4 ? f(s[4]) : -6 * f(s[2]) - 2; t < (s.length > 5 ? f(s[5]) : last + 4 * f(s[2])); t += st1)')])
edits('film.sh',[('else $J "0:3:1:%  -  third person;','else $J "${SHOTS:-0:3:1:%  -  third person;'),(';0:3:0.4:%  -  slow motion")" |',';0:3:0.4:%  -  slow motion")}" |')])
