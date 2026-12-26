# python pack.py <pack folder> <out folder>: both zips. Moving pictures go in as small animated webp plus one still sheet each, so the main zip stays under 30 MB.
import sys, os, glob, zipfile, io
from PIL import Image
B, OUT = sys.argv[1:3]; TOP = "One_For_All/"; Z = f"{OUT}/One_For_All_for_Claude.zip"; R = f"{OUT}/One_For_All_refs_study_only.zip"
def webp(p):
    g = Image.open(p); fr = []; du = []
    for i in range(g.n_frames): g.seek(i); fr.append(g.convert("RGB")); du.append(g.info.get("duration", 60))
    b = io.BytesIO(); fr[0].save(b, "WEBP", save_all=True, append_images=fr[1:], duration=du, loop=0, quality=72, method=4)
    w = 480; h = fr[0].height * w // fr[0].width; s = Image.new("RGB", (w * 3, h * 3)); n = len(fr)
    for i in range(9): s.paste(fr[int((i + .5) * n / 9)].resize((w, h), Image.LANCZOS), (i % 3 * w, i // 3 * h))
    j = io.BytesIO(); s.save(j, "JPEG", quality=85); return b.getvalue(), j.getvalue()
with zipfile.ZipFile(Z, "w", zipfile.ZIP_DEFLATED) as z:
    for f in ["READ_ME_FIRST.md", "research_notes.md"] + sorted(os.path.relpath(p, B).replace("\\", "/") for d in ("design", "tools") for p in glob.glob(f"{B}/{d}/*.*")): z.write(f"{B}/{f}", TOP + f)
    for p in sorted(glob.glob(f"{B}/pictures/approved/icons/*.png")): z.write(p, TOP + "pictures/approved/icons/" + os.path.basename(p))
    for p in sorted(glob.glob(f"{B}/pictures/approved/*.gif")):
        n = os.path.basename(p)[:-4]; a, s = webp(p); z.writestr(f"{TOP}pictures/approved/{n}.webp", a); z.writestr(f"{TOP}pictures/approved/stills/{n}.jpg", s)
with zipfile.ZipFile(R, "w", zipfile.ZIP_STORED) as z:
    for p in sorted(glob.glob(f"{B}/refs_study_only/*")): z.write(p, "refs_study_only/" + os.path.basename(p))
for q in (Z, R): assert zipfile.ZipFile(q).testzip() is None; print(q, round(os.path.getsize(q) / 1e6, 1), "MB", len(zipfile.ZipFile(q).namelist()), "files")
assert os.path.getsize(Z) < 30e6, "main zip is over 30 MB"
