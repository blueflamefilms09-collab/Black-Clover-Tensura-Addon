import sys
from PIL import Image
im = Image.open(sys.argv[1] if len(sys.argv) > 2 else 'sheet.jpg'); rows = [int(a) for a in sys.argv[-1].split(',')]
out = Image.new('RGB', (2000, 225 * len(rows)))
for i, r in enumerate(rows): out.paste(im.crop((0, 225 * r, 2000, 225 * (r + 1))), (0, 225 * i))
out.save('look/crop.jpg', quality=92)
