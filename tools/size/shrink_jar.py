"""Packs the finished release jar tighter: python3 tools/size/shrink_jar.py <jar>   (pip install deflate pyoxipng pillow)
Every file keeps its bytes (stronger zip packing); a picture may be stored tighter, but only when every pixel is the same. The repo's files are not touched."""
import io, os, struct, sys, time, zipfile, zlib
from concurrent.futures import ProcessPoolExecutor
import deflate


def pack(job):
    name, raw = job
    if name.endswith('.png'):
        import oxipng
        from PIL import Image
        try:
            out = oxipng.optimize_from_memory(raw, level=2)
            if len(out) < len(raw):
                a, b = (Image.open(io.BytesIO(x)) for x in (raw, out))
                if a.size == b.size and a.convert('RGBA').tobytes() == b.convert('RGBA').tobytes(): raw = out
        except Exception as e: print('kept', name, e)           # an odd picture stays as it is
    z = bytes(deflate.deflate_compress(raw, 12))
    return (8, z, zlib.crc32(raw), len(raw)) if len(z) < len(raw) else (0, raw, zlib.crc32(raw), len(raw))


def main(path):
    t, before, tmp = time.time(), os.path.getsize(path), path + '.tmp'
    with zipfile.ZipFile(path) as z, open(tmp, 'wb') as o, ProcessPoolExecutor() as pool:
        infos, seen, central = z.infolist(), set(), []
        for s in range(0, len(infos), 2000):                    # part by part, so the jar never lies in memory whole
            part = [i for i in infos[s:s + 2000] if not (i.filename in seen or seen.add(i.filename))]
            for i, (how, data, crc, size) in zip(part, pool.map(pack, [(i.filename, z.read(i)) for i in part], chunksize=8)):
                y = i.date_time; when = struct.pack('<HH', y[3] << 11 | y[4] << 5 | y[5] // 2, (y[0] - 1980) << 9 | y[1] << 5 | y[2])
                n = i.filename.encode(); head = struct.pack('<HHH', 20, 0x800, how) + when + struct.pack('<LLLHH', crc, len(data), size, len(n), 0)
                central.append(b'PK\x01\x02' + struct.pack('<H', 20) + head + struct.pack('<HHHLL', 0, 0, 0, i.external_attr & 0xffffffff, o.tell()) + n)
                o.write(b'PK\x03\x04' + head + n + data)
        start, c = o.tell(), b''.join(central)
        assert len(central) < 65535, 'too many files for a plain zip'
        o.write(c + b'PK\x05\x06' + struct.pack('<HHHHLLH', 0, 0, len(central), len(central), len(c), start, 0))
    with zipfile.ZipFile(path) as a, zipfile.ZipFile(tmp) as b:
        old = {i.filename: i.CRC for i in a.infolist()}; new = {i.filename: i.CRC for i in b.infolist()}
        assert list(old) == list(new) and b.testzip() is None, 'the packed jar is not complete'
        changed = [n for n in old if old[n] != new[n]]
        assert all(n.endswith('.png') for n in changed), 'a file that is no picture changed'
    if os.path.getsize(tmp) < before: os.replace(tmp, path)
    else: os.remove(tmp)
    print(f'{before:,} -> {os.path.getsize(path):,} bytes; {len(old)} files, {len(changed)} pictures tighter; {time.time() - t:.0f} s')


if __name__ == '__main__': main(sys.argv[1])
