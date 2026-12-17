"""Minimal uncompressed NBT reader/writer that keeps tag types. Values: Tag(type, value).
Compound value: dict (insertion order kept); list value: (elemtype, [Tag...])."""
import struct


class Tag:
    __slots__ = ('t', 'v')

    def __init__(self, t, v):
        self.t, self.v = t, v

    def __getitem__(self, k):
        return self.v[k] if self.t == 10 else self.v[1][k]

    def __setitem__(self, k, val):
        if self.t == 10:
            self.v[k] = val
        else:
            self.v[1][k] = val

    def __contains__(self, k):
        return k in self.v

    def __repr__(self):
        return f'Tag({self.t}, {self.v!r})'


def _rs(b, p):
    n, = struct.unpack('>H', b[p:p + 2])
    return b[p + 2:p + 2 + n].decode('utf-8'), p + 2 + n


def _rp(b, p, t):
    if t == 1: return struct.unpack('>b', b[p:p + 1])[0], p + 1
    if t == 2: return struct.unpack('>h', b[p:p + 2])[0], p + 2
    if t == 3: return struct.unpack('>i', b[p:p + 4])[0], p + 4
    if t == 4: return struct.unpack('>q', b[p:p + 8])[0], p + 8
    if t == 5: return struct.unpack('>f', b[p:p + 4])[0], p + 4
    if t == 6: return struct.unpack('>d', b[p:p + 8])[0], p + 8
    if t == 7:
        n, = struct.unpack('>i', b[p:p + 4]); return bytes(b[p + 4:p + 4 + n]), p + 4 + n
    if t == 8: return _rs(b, p)
    if t == 9:
        et = b[p]; n, = struct.unpack('>i', b[p + 1:p + 5]); p += 5; out = []
        for _ in range(n):
            v, p = _rp(b, p, et); out.append(Tag(et, v))
        return (et, out), p
    if t == 10:
        d = {}
        while True:
            tt = b[p]; p += 1
            if tt == 0: return d, p
            k, p = _rs(b, p); v, p = _rp(b, p, tt); d[k] = Tag(tt, v)
    if t == 11:
        n, = struct.unpack('>i', b[p:p + 4]); return list(struct.unpack(f'>{n}i', b[p + 4:p + 4 + 4 * n])), p + 4 + 4 * n
    if t == 12:
        n, = struct.unpack('>i', b[p:p + 4]); return list(struct.unpack(f'>{n}q', b[p + 4:p + 4 + 8 * n])), p + 4 + 8 * n
    raise ValueError(t)


def _ws(s):
    e = s.encode('utf-8'); return struct.pack('>H', len(e)) + e


def _wp(t, v):
    if t == 1: return struct.pack('>b', v)
    if t == 2: return struct.pack('>h', v)
    if t == 3: return struct.pack('>i', v)
    if t == 4: return struct.pack('>q', v)
    if t == 5: return struct.pack('>f', v)
    if t == 6: return struct.pack('>d', v)
    if t == 7: return struct.pack('>i', len(v)) + v
    if t == 8: return _ws(v)
    if t == 9:
        et, items = v
        if not items: et = et or 0
        return bytes([et]) + struct.pack('>i', len(items)) + b''.join(_wp(et, x.v) for x in items)
    if t == 10:
        return b''.join(bytes([x.t]) + _ws(k) + _wp(x.t, x.v) for k, x in v.items()) + b'\x00'
    if t == 11: return struct.pack('>i', len(v)) + struct.pack(f'>{len(v)}i', *v)
    if t == 12: return struct.pack('>i', len(v)) + struct.pack(f'>{len(v)}q', *v)
    raise ValueError(t)


def load(path):
    b = open(path, 'rb').read()
    assert b[0] == 10, 'expected uncompressed compound'
    name, p = _rs(b, 1)
    v, p = _rp(b, p, 10)
    return Tag(10, v)


def save(path, tag):
    open(path, 'wb').write(b'\x0a' + _ws('') + _wp(10, tag.v))


def deep(tag):
    """Deep copy."""
    if tag.t == 10: return Tag(10, {k: deep(x) for k, x in tag.v.items()})
    if tag.t == 9: return Tag(9, (tag.v[0], [deep(x) for x in tag.v[1]]))
    if tag.t in (11, 12): return Tag(tag.t, list(tag.v))
    return Tag(tag.t, tag.v)


S = lambda s: Tag(8, s)
I = lambda i: Tag(3, i)
B = lambda b: Tag(1, 1 if b else 0)


def C(**kw):
    return Tag(10, dict(kw))
