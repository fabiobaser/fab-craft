"""Reads a PNG (8 bit: RGBA, RGB, palette, grey with or without alpha) into rows of RGBA tuples: (w, h, rows)."""
import zlib, struct
def read(path):
    with open(path, 'rb') as f:
        return read_bytes(f.read())


def read_bytes(b):
    p = 8; idat = b''; pal = None
    while p < len(b):
        l, = struct.unpack('>I', b[p:p+4]); t = b[p+4:p+8]; d = b[p+8:p+8+l]; p += 12 + l
        if t == b'IHDR': w, h, bd, ct = struct.unpack('>IIBB', d[:10])
        elif t == b'PLTE': pal = [tuple(d[i:i+3]) for i in range(0, len(d), 3)]
        elif t == b'tRNS': trns = d
        elif t == b'IDAT': idat += d
    raw = zlib.decompress(idat); bpp = {6: 4, 2: 3, 3: 1, 4: 2, 0: 1}[ct]; stride = w * bpp
    rows = []; prev = bytearray(stride); i = 0
    for y in range(h):
        f = raw[i]; line = bytearray(raw[i+1:i+1+stride]); i += 1 + stride
        for x in range(stride):
            a = line[x-bpp] if x >= bpp else 0; c = prev[x-bpp] if x >= bpp else 0; up = prev[x]
            if f == 1: line[x] = (line[x] + a) & 255
            elif f == 2: line[x] = (line[x] + up) & 255
            elif f == 3: line[x] = (line[x] + (a + up) // 2) & 255
            elif f == 4:
                pp = a + up - c; pa, pb, pc = abs(pp-a), abs(pp-up), abs(pp-c)
                line[x] = (line[x] + (a if pa <= pb and pa <= pc else up if pb <= pc else c)) & 255
        rows.append(line); prev = line
    out = []
    for r in rows:
        o = []
        for x in range(w):
            if ct == 6: o.append(tuple(r[x*4:x*4+4]))
            elif ct == 2: o.append((*r[x*3:x*3+3], 255))
            elif ct == 3: o.append((*pal[r[x]], 255))
            elif ct == 4: o.append((r[x*2], r[x*2], r[x*2], r[x*2+1]))
            else: o.append((r[x], r[x], r[x], 255))
        out.append(o)
    return w, h, out
