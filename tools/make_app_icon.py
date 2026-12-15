#!/usr/bin/env python3
"""Draw the app icon once and write it for both platforms.

  python3 -I tools/make_app_icon.py

The scene: a winding road running to a sunset horizon under a dusk sky. It is described in the 108 x 108
units of an Android adaptive icon (the launcher shows roughly the middle 72 x 72), then written as
  - Android vectors: drawable/ic_launcher_background.xml (sky, sun, hills), drawable/ic_launcher_foreground.xml
    (the road) and drawable/ic_launcher_monochrome.xml (themed icons, Android 13+);
  - iOS: Assets.xcassets/AppIcon.appiconset/AppIcon.png, 1024 x 1024 without alpha, rendered by
    tools/render_icon.swift from the same shapes (cropped to units 12..96 so the scene fills the square).
"""
import json
import pathlib
import subprocess
import tempfile

ROOT = pathlib.Path(__file__).resolve().parent.parent
RES = ROOT / "composeApp" / "src" / "androidMain" / "res"
IOS_SET = ROOT / "iosApp" / "iosApp" / "Assets.xcassets" / "AppIcon.appiconset"
HORIZON = 58.6

# Road centre line and half width, bottom to horizon: (y, centre x, half width).
ROAD = [(112, 46, 30), (100, 53, 21.5), (88, 61, 14), (78, 63, 8.5), (70, 60.5, 5), (64, 56.5, 2.6), (59.0, 53.5, 0.45)]


def sampled_road(steps=24):
    """The key points smoothed (Catmull-Rom on y, centre and width together), sampled bottom to top."""
    pts = [ROAD[0]] + ROAD + [ROAD[-1]]
    out = []
    for i in range(1, len(pts) - 2):
        p0, p1, p2, p3 = pts[i - 1], pts[i], pts[i + 1], pts[i + 2]
        for s in range(steps):
            u = s / steps
            out.append(tuple(0.5 * (2 * b + (-a + c) * u + (2 * a - 5 * b + 4 * c - d) * u * u
                                    + (-a + 3 * b - 3 * c + d) * u ** 3) for a, b, c, d in zip(p0, p1, p2, p3)))
    out.append(ROAD[-1])
    return out


SAMPLES = sampled_road()


def strip(inset):
    """The road between its two edges, scaled to `inset` of the half width (both edges share one centre line)."""
    left = [(cx - hw * inset, y) for y, cx, hw in SAMPLES]
    right = [(cx + hw * inset, y) for y, cx, hw in reversed(SAMPLES)]
    return [["M", *left[0]]] + [["L", *p] for p in left[1:] + right] + [["Z"]]


def at(y):
    """Centre x and half width of the smoothed road at height y."""
    for (y1, c1, w1), (y2, c2, w2) in zip(SAMPLES, SAMPLES[1:]):
        if y2 <= y <= y1:
            t = (y1 - y) / (y1 - y2) if y1 != y2 else 0
            return c1 + (c2 - c1) * t, w1 + (w2 - w1) * t
    raise ValueError(y)


def dashes():
    ops = []
    for top, bottom in [(99, 107), (86.5, 93), (77.5, 82), (71.2, 74.5), (67, 69.2), (64.3, 65.7), (62.5, 63.4), (61.3, 61.9)]:
        (cb, wb), (ct, wt) = at(bottom), at(top)
        wb, wt = wb * 0.085, wt * 0.085
        ops += [["M", cb - wb, bottom], ["L", cb + wb, bottom], ["L", ct + wt, top], ["L", ct - wt, top], ["Z"]]
    return ops


def rect(x1, y1, x2, y2):
    return [["M", x1, y1], ["L", x2, y1], ["L", x2, y2], ["L", x1, y2], ["Z"]]


def circle(cx, cy, r):
    return [["M", cx - r, cy], ["A", r, cx + r, cy], ["A", r, cx - r, cy], ["Z"]]


SKY = {"linear": [54, 0, 54, HORIZON], "stops": [[0, "FF0B1E4A"], [0.38, "FF26409A"], [0.74, "FFB4507E"], [1, "FFFFA552"]]}
GLOW = {"radial": [54, HORIZON, 30], "stops": [[0, "E6FFE08A"], [0.42, "80FFC070"], [1, "00FFA552"]]}
SUN = {"radial": [54, HORIZON - 3, 13], "stops": [[0, "FFFFF3C4"], [0.6, "FFFFD15C"], [1, "FFFFB13D"]]}
HILLS = {"linear": [54, 48, 54, 70], "stops": [[0, "FF4A2F73"], [1, "FF2A2257"]]}
GROUND = {"linear": [54, HORIZON, 54, 108], "stops": [[0, "FF2A2560"], [1, "FF0F1236"]]}

BACKGROUND = [
    (rect(0, 0, 108, 108), SKY),
    (circle(54, HORIZON, 30), GLOW),
    *[(circle(x, y, r), {"solid": "B3FFFFFF"}) for x, y, r in
      [(31, 27, 0.8), (77, 23, 0.65), (65, 31, 0.5), (41, 35, 0.45), (84, 37, 0.5), (24, 40, 0.4), (55, 21, 0.45)]],
    (circle(54, HORIZON, 12.5), SUN),
    ([["M", 0, 57], ["C", 10, 49.5, 23, 49.5, 35, HORIZON], ["L", 73, HORIZON],
      ["C", 84, 48.5, 98, 47.5, 108, 54], ["L", 108, 108], ["L", 0, 108], ["Z"]], HILLS),
    ([["M", 0, 62.5], ["C", 22, 58.8, 40, HORIZON, 54, HORIZON], ["C", 70, HORIZON, 88, 59, 108, 63],
      ["L", 108, 108], ["L", 0, 108], ["Z"]], GROUND),
]
FOREGROUND = [
    (strip(1.0), {"solid": "FFF5F1E8"}),
    (strip(0.86), {"linear": [54, 108, 54, HORIZON], "stops": [[0, "FF343847"], [1, "FF23263A"]]}),
    (dashes(), {"solid": "FFFFC83D"}),
]
MONOCHROME = [(strip(1.0) + circle(54, HORIZON - 6, 9), {"solid": "FFFFFFFF"})]


def path_data(ops):
    out = []
    for op in ops:
        if op[0] == "A":  # half circle: radius, end point
            r, x, y = op[1:]
            out.append(f"A{r:g},{r:g} 0 1 1 {x:.2f},{y:.2f}")
        else:
            out.append(op[0] + ",".join(f"{v:.2f}" for v in op[1:]))
    return " ".join(out)


def android_fill(fill):
    if "solid" in fill:
        return f' android:fillColor="#{fill["solid"]}"', ""
    stops = "".join(f'\n                    <item android:color="#{c}" android:offset="{o}" />' for o, c in fill["stops"])
    if "linear" in fill:
        x1, y1, x2, y2 = fill["linear"]
        attrs = (f'android:type="linear" android:startX="{x1}" android:startY="{y1}" '
                 f'android:endX="{x2}" android:endY="{y2}"')
    else:
        cx, cy, r = fill["radial"]
        attrs = f'android:type="radial" android:centerX="{cx}" android:centerY="{cy}" android:gradientRadius="{r}"'
    body = (f'\n        <aapt:attr name="android:fillColor">\n            <gradient {attrs}>{stops}\n'
            f'            </gradient>\n        </aapt:attr>\n    ')
    return "", body


def android_vector(shapes, comment):
    parts = []
    for ops, fill in shapes:
        attr, body = android_fill(fill)
        if body:
            parts.append(f'    <path android:pathData="{path_data(ops)}">{body}</path>')
        else:
            parts.append(f'    <path{attr}\n        android:pathData="{path_data(ops)}" />')
    return ('<?xml version="1.0" encoding="utf-8"?>\n'
            f"<!-- {comment} Generated by tools/make_app_icon.py: edit that script, not this file. -->\n"
            '<vector xmlns:android="http://schemas.android.com/apk/res/android"\n'
            '    xmlns:aapt="http://schemas.android.com/aapt"\n'
            '    android:width="108dp"\n    android:height="108dp"\n'
            '    android:viewportWidth="108"\n    android:viewportHeight="108">\n'
            + "\n".join(parts) + "\n</vector>\n")


def main():
    drawable = RES / "drawable"
    (drawable / "ic_launcher_background.xml").write_text(
        android_vector(BACKGROUND, "Dusk sky, stars, setting sun and hills."), encoding="utf-8")
    (drawable / "ic_launcher_foreground.xml").write_text(
        android_vector(FOREGROUND, "A winding road running to the horizon."), encoding="utf-8")
    (drawable / "ic_launcher_monochrome.xml").write_text(
        android_vector(MONOCHROME, "Themed-icon silhouette: road and sun."), encoding="utf-8")
    adaptive = ('<?xml version="1.0" encoding="utf-8"?>\n'
                '<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">\n'
                '    <background android:drawable="@drawable/ic_launcher_background" />\n'
                '    <foreground android:drawable="@drawable/ic_launcher_foreground" />\n'
                '    <monochrome android:drawable="@drawable/ic_launcher_monochrome" />\n'
                '</adaptive-icon>\n')
    (RES / "mipmap-anydpi-v26" / "ic_launcher.xml").write_text(adaptive, encoding="utf-8")

    scene = {"crop": [12, 96], "size": 1024, "shapes": [{"ops": o, "fill": f} for o, f in BACKGROUND + FOREGROUND]}
    with tempfile.TemporaryDirectory() as tmp:
        scene_file = pathlib.Path(tmp) / "scene.json"
        scene_file.write_text(json.dumps(scene), encoding="utf-8")
        png = IOS_SET / "AppIcon.png"
        subprocess.run(["xcrun", "swift", str(ROOT / "tools" / "render_icon.swift"), str(scene_file), str(png)], check=True)
    contents = {"images": [{"filename": "AppIcon.png", "idiom": "universal", "platform": "ios", "size": "1024x1024"}],
                "info": {"author": "xcode", "version": 1}}
    (IOS_SET / "Contents.json").write_text(json.dumps(contents, indent=2) + "\n", encoding="utf-8")
    print("Android adaptive icon + iOS AppIcon.png written")


if __name__ == "__main__":
    main()
