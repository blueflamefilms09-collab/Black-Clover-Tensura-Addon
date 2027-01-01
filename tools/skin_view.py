"""6.11.1 skin viewer: draws a 64x64 classic (Steve) player skin as a 3D oblique view (base plus outer layer), pixel by pixel, so a skin is judged as it looks on the model. PIL only. Run: python3 tools/skin_view.py skin.png out.png"""
import sys
from PIL import Image, ImageDraw
S, DX, DY = 9, 0.5, 0.36
PARTS = [  # base uv, outer uv, x0,x1,y0,y1,z0,z1
    ((0, 16), (0, 32), -4, 0, 0, 12, -2, 2), ((16, 48), (0, 48), 0, 4, 0, 12, -2, 2),
    ((16, 16), (16, 32), -4, 4, 12, 24, -2, 2),
    ((40, 16), (40, 32), -8, -4, 12, 24, -2, 2), ((32, 48), (48, 48), 4, 8, 12, 24, -2, 2),
    ((0, 0), (32, 0), -4, 4, 24, 32, -4, 4)]

def render(skin_path, out, size=(300, 400)):
    tex = Image.open(skin_path).convert('RGBA')
    im = Image.new('RGBA', size, (26, 22, 46, 255)); d = ImageDraw.Draw(im)
    ox, oy = size[0] // 2 - 10 * S, size[1] - 14

    def pt(x, y, z): return (ox + (x + 8 + z * DX) * S, oy - (y + z * DY) * S)
    def quad(c, p0, p1, p2, p3, shade):
        if c[3] < 8: return
        col = tuple(int(v * shade) for v in c[:3]) + (255,)
        d.polygon([pt(*p0), pt(*p1), pt(*p2), pt(*p3)], fill=col)

    for base, outer, x0, x1, y0, y1, z0, z1 in PARTS:
        for layer, (u, v) in ((0, base), (1, outer)):
            g = 0.0 if layer == 0 else 0.3
            a0, a1, b0, b1, c0, c1 = x0 - g, x1 + g, y0 - g, y1 + g, z0 - g, z1 + g
            w, h, dp = x1 - x0, y1 - y0, z1 - z0
            sx, sy, sz = (a1 - a0) / w, (b1 - b0) / h, (c1 - c0) / dp
            for j in range(dp):        # top face, 1.0 light
                for i in range(w):
                    c = tex.getpixel((u + dp + i, v + j)); zz = c1 - (j + 1) * sz
                    quad(c, (a0 + i * sx, b1, zz), (a0 + (i + 1) * sx, b1, zz), (a0 + (i + 1) * sx, b1, zz + sz), (a0 + i * sx, b1, zz + sz), 1.0)
            for j in range(h):         # side (character's left, viewer's right), 0.72 light
                for i in range(dp):
                    c = tex.getpixel((u + dp + w + i, v + dp + j)); zz = c0 + i * sz; yy = b1 - j * sy
                    quad(c, (a1, yy, zz), (a1, yy, zz + sz), (a1, yy - sy, zz + sz), (a1, yy - sy, zz), 0.72)
            for j in range(h):         # front, 0.9 light
                for i in range(w):
                    c = tex.getpixel((u + dp + i, v + dp + j)); xx = a0 + i * sx; yy = b1 - j * sy
                    quad(c, (xx, yy, c0), (xx + sx, yy, c0), (xx + sx, yy - sy, c0), (xx, yy - sy, c0), 0.9)
    im.save(out)

if __name__ == '__main__':
    render(sys.argv[1], sys.argv[2])
