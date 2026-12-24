#!/usr/bin/env python3
"""Builds hyle-worlds.html: the wallpaper's worlds in a browser, from the wallpaper's own shader files.

    python3 field/hyle-worlds.build.py

Needs WebGL 2. The shaders, the join and the pacing are the app's; only the page around them is new.
"""
import base64, json, pathlib, re
HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parent
SRC = ROOT / "wallpaper/src/main/assets/worlds"
KT = ROOT / "wallpaper/src/main/java/com/asystemofcells/hyle/worlds"
TOK = (ROOT / "hyle/src/main/java/com/asystemofcells/hyle/tokens/HyleTokens.kt").read_text()

def token(n): return re.search(rf"val {n}: Argb = 0x[0-9A-F]{{2}}([0-9A-F]{{6}})L", TOK).group(1)
def mix(a, b, k): return "".join("%02X" % round(int(a[i:i+2], 16) * (1 - k) + int(b[i:i+2], 16) * k) for i in (0, 2, 4))

worlds = [dict(id=i, title=t, line=l, home=h) for i, t, l, h in
          re.findall(r'^    [A-Z]+\("(\w+)", "([^"]+)", "([^"]+)", "(\w+)"\),', (KT / "World.kt").read_text(), re.M)]
stone, violet = token("colorPaletteMaterialStone"), token("colorPaletteAccentViolet")
def accent(i, t, a, haze=.5): return dict(id=i, title=t, stone=mix(stone, a, .18), smog=mix("000000", mix(a, "808080", .08), .56), light=mix(a, "FFFFFF", .5), glow=1, haze=haze)
def lit(i, t, s, m, l, glow=1, haze=.5): return dict(id=i, title=t, stone=s, smog=m, light=l, glow=glow, haze=haze)
palettes = [  # mirrors Palette.kt
    lit("ember", "Ember", stone, mix(token("colorPaletteMaterialSmog"), "B0552F", .25), token("colorPaletteMaterialLight")),
    lit("dust", "Dust", "8F8578", "D98A4E", "FFD9AE", .9, .62),
    accent("violet", "Violet", violet), accent("radium", "Radium", token("colorPaletteProvenanceNative"), .4),
    accent("alien", "Alien", token("colorPaletteProvenanceCloud")),
    lit("dusk", "Dusk", "C9BFD0", "8C9CC4", "FFE9EE", 1, .62), lit("bone", "Bone", "A8A49C", "6E6A66", "FFF3E2", 1, .45),
    lit("nocturne", "Nocturne", "4A4A50", "232A44", "E8E2D4", 1, .45),
]
src = {p.stem: p.read_text() for p in SRC.glob("*.glsl")}
assert len(worlds) == 14 and all(w["id"] in src for w in worlds)
face = lambda p: base64.b64encode((ROOT / "fonts" / p).read_bytes()).decode()
html = (HERE / "hyle-worlds.template.html").read_text()
for k, v in dict(
    WORLDS=json.dumps(worlds), PALETTES=json.dumps(palettes), GROUND=token("colorPaletteFieldNear"), VIOLET=violet,
    INK=token("colorPaletteInkPure"), SHADERS=json.dumps(src).replace("</", "<\\/"), DECO=face("HyleDeco/fonts/ttf/HyleDeco-Regular.ttf"),
    PRINT=face("HylePrint/fonts/ttf/HylePrint-Regular.ttf"),
).items(): html = html.replace("{{%s}}" % k, v)
assert "{{" not in html.split("<script>")[0]
(HERE / "hyle-worlds.html").write_text(html)
print("hyle-worlds.html", len(html) // 1024, "KB")
