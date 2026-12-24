#!/usr/bin/env python3
"""Reads raw screencaps and says, in words a log can hold, whether there is a picture in them.

look.py a.raw            brightness and contrast of the part of the screen with no controls on it
look.py a.raw b.raw      how much of that part differs between two captures
"""
import struct, sys

def load(path):
    d = open(path, "rb").read()
    w, h, _ = struct.unpack("<3I", d[:12])
    body = d[len(d) - w * h * 4:]
    # clear of the status bar above and the controls and dock below, every fourth pixel
    return [[body[(y * w + x) * 4 + c] for c in range(3)] for y in range(h // 10, h * 6 // 10, 4) for x in range(0, w, 4)]

px = [load(p) for p in sys.argv[1:]]
if len(px) == 1:
    lum = sorted(sum(p) / 3 for p in px[0])
    lo, mid, hi = (lum[int(len(lum) * q)] for q in (0.02, 0.5, 0.98))
    print(f"dark {lo:.0f}  middle {mid:.0f}  light {hi:.0f}")
    if hi - lo < 12: print("FLAT"); sys.exit(1)
else:
    moved = sum(max(abs(a - b) for a, b in zip(p, q)) > 3 for p, q in zip(*px)) / len(px[0])
    print(f"{moved * 100:.1f}% changed")
