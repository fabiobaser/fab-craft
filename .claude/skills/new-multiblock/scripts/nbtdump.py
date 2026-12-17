"""Prints an NBT file (gzip or uncompressed) as an indented tree. Usage: python -I nbtdump.py <file> [max_list_items]"""
import gzip, struct, sys

data = open(sys.argv[1], 'rb').read()
if data[:2] == b'\x1f\x8b':
    data = gzip.decompress(data)
MAXL = int(sys.argv[2]) if len(sys.argv) > 2 else 50
pos = 0


def rd(fmt):
    global pos
    v = struct.unpack_from('>' + fmt, data, pos); pos += struct.calcsize('>' + fmt); return v[0]


def rstr():
    global pos
    n = rd('H'); s = data[pos:pos + n].decode('utf-8', 'replace'); pos += n; return s


def payload(t):
    if t == 1: return rd('b')
    if t == 2: return rd('h')
    if t == 3: return rd('i')
    if t == 4: return rd('q')
    if t == 5: return rd('f')
    if t == 6: return rd('d')
    if t == 7: n = rd('i'); global pos; b = data[pos:pos + n]; pos += n; return f'<bytes {n}>'
    if t == 8: return rstr()
    if t == 9:
        et = rd('b'); n = rd('i'); return [payload(et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            tt = rd('b')
            if tt == 0: return d
            k = rstr(); d[k] = payload(tt)
    if t == 11: n = rd('i'); return [rd('i') for _ in range(n)]
    if t == 12: n = rd('i'); return [rd('q') for _ in range(n)]
    raise ValueError(t)


def show(v, ind=0, key=''):
    p = '  ' * ind + (f'{key}: ' if key != '' else '')
    if isinstance(v, dict):
        print(p + '{'); [show(x, ind + 1, k) for k, x in v.items()]
    elif isinstance(v, list):
        if all(not isinstance(x, (dict, list)) for x in v) and len(str(v)) < 160:
            print(p + str(v))
        else:
            print(p + f'[{len(v)}]')
            for i, x in enumerate(v[:MAXL]): show(x, ind + 1, str(i))
    else:
        print(p + repr(v))


t = rd('b'); name = rstr(); show(payload(t))
