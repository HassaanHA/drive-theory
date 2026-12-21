# Python copy of DriveTimeline + the BundledDrivesTest checks, for tuning drive scripts fast (Gradle stays the final check).
# Usage: python3 -I tools/drive_sim.py <cc> [drive-id-part]   (run tools/build_content.py <cc> first)
import json, sys, math, pathlib
root = pathlib.Path(__file__).resolve().parents[1]
DT = 1 / 30; ACCEL = 1.6; BRAKE = 1.9; HARD = 4.5; LOOK = 250; SLACK = 0.25; BLEND = 40; BARRIER = 4
LW = {"town": 3.2, "rural": 3.5, "motorway": 3.6}
SIZE = {"car": (1.8, 4.4), "van": (2.0, 5.2), "bus": (2.55, 12), "truck": (2.5, 10), "tractor": (2.3, 4.2),
        "ambulance": (2.1, 5.8), "bike": (0.65, 1.8), "pedestrian": (0.55, 0.5), "child": (0.45, 0.4),
        "ball": (0.4, 0.4), "moose": (0.9, 3.0), "deer": (0.5, 1.4), "reindeer": (0.6, 1.8), "train": (3, 66),
        "tram": (2.65, 30)}
kmh = lambda v: v / 3.6
smooth = lambda f: f * f * (3 - 2 * f)


def own_lane(r):
    return r["lanes"] * LW[r["kind"]] - LW[r["kind"]] / 2


def half_width(r):
    return r["lanes"] * LW[r["kind"]]


def road_at(d, s):
    road = d["roads"][0]
    for r in d["roads"]:
        if r["s"] <= s: road = r
    return road


def works_edge(wk, at, hw):
    """As RoadWorks.edge in the app: where the closed area starts, measured from the centre line."""
    if at <= wk["s"] or at >= wk["to"]: return hw
    taper = max(1.0, min(wk["taper"], wk["to"] - wk["s"]))
    into = min(1, max(0, (at - wk["s"]) / taper)); out = min(1, max(0, (wk["to"] - at) / (taper / 2)))
    return hw + (0.25 - hw) * min(into, out)


class TL:
    def __init__(self, d):
        self.d = d
        stops = sorted(d["stops"], key=lambda x: x["s"]); marks = sorted(d["speeds"], key=lambda x: x["s"])
        cuts = sorted(d["cuts"], key=lambda x: x["s"])
        s, v = [], []
        pos = 0.0; speed = kmh(marks[0]["kmh"] if marks else 50); ns = 0; waited = 0.0; nc = 0; steps = 0
        while pos < d["length"] and steps < 60000:
            s.append(pos); v.append(speed); steps += 1
            stop = stops[ns] if ns < len(stops) else None
            if stop and stop["s"] - pos <= SLACK:
                speed = 0; waited += DT
                if waited >= stop["seconds"]:
                    ns += 1; waited = 0
                continue
            past = [m for m in marks if m["s"] <= pos]
            target = kmh(past[-1]["kmh"] if past else 50)
            for m in marks:
                if m["s"] <= pos or m["s"] - pos > LOOK: continue
                target = min(target, math.sqrt(kmh(m["kmh"]) ** 2 + 2 * BRAKE * (m["s"] - pos)))
            if stop: target = min(target, math.sqrt(2 * BRAKE * max(0, stop["s"] - pos - SLACK)) + 0.4)
            speed = min(target, speed + ACCEL * DT) if speed < target else max(target, speed - HARD * DT)
            pos += speed * DT
            c = cuts[nc] if nc < len(cuts) else None
            if c and pos >= c["s"]:
                pos = c["to"]; nc += 1
        s.append(pos); v.append(speed)
        self.s, self.v = s, v
        self.duration = (len(s) - 1) * DT
        self.cue_times = [self.time_at(c["s"]) for c in d["cues"]]
        keys = [(r["s"], own_lane(r), BLEND) for r in d["roads"][1:]] + [(st["s"], st["x"], st["length"]) for st in d["steers"]]
        self.keys = sorted(keys, key=lambda k: k[0])
        self.x0 = own_lane(d["roads"][0])

    def time_at(self, s):
        for i, p in enumerate(self.s):
            if p >= s: return i * DT
        return self.duration

    def samp(self, arr, t, is_s=False):
        p = min(max(t / DT, 0), len(arr) - 1); i = int(p)
        if i >= len(arr) - 1: return arr[-1]
        f = p - i
        if is_s and abs(arr[i + 1] - arr[i]) > 5: return arr[i] if f < 0.5 else arr[i + 1]
        return arr[i] + (arr[i + 1] - arr[i]) * f

    def ego_s(self, t): return self.samp(self.s, t, True)
    def ego_kmh(self, t): return self.samp(self.v, t) * 3.6

    def ego_x(self, s):
        x = self.x0
        for ks, kx, kl in self.keys:
            if ks > s: break
            f = 1 if kl <= 0 else min(max((s - ks) / kl, 0), 1)
            x += (kx - x) * smooth(f)
        return x

    def since(self, trig, t): return t - self.time_at(trig)

    def light(self, l, t):
        c = self.since(l["trigger"], t); st = l["phases"][0]["state"]
        for p in l["phases"]:
            if c >= p["at"]: st = p["state"]
        return st

    def barrier(self, r, t):
        c = self.since(r["trigger"], t)
        return min(max((c - r["down"]) / BARRIER, 0), 1) - min(max((c - r["up"]) / BARRIER, 0), 1)

    def pose(self, a, t):
        c = self.since(a["trigger"], t)
        def facing_of(x0, s0, x1, s1):
            dx, ds = x1 - x0, s1 - s0
            if abs(dx) < .01 and abs(ds) < .01: return None
            return ("BACK" if ds > 0 else "FRONT") if abs(ds) >= abs(dx) else ("RIGHT" if dx > 0 else "LEFT")
        def first_facing():
            fx, fs = a["start"]["x"], a["start"]["s"]
            for st in a["steps"]:
                if "x" not in st: continue
                f = facing_of(fx, fs, st["x"], st["s"])
                if f: return a.get("face", "").upper() or f
                fx, fs = st["x"], st["s"]
            return a.get("face", "").upper() or None
        still = a.get("face", "back").upper()
        if c < 0:
            if not a.get("always"): return None
            return (a["start"]["x"], a["start"]["s"], first_facing() or still)
        fx, fs = a["start"]["x"], a["start"]["s"]; el = c; facing = first_facing() or still
        for st in a["steps"]:
            if el <= st["seconds"]:
                if "x" not in st: return (fx, fs, facing)
                raw = 1 if st["seconds"] <= 0 else el / st["seconds"]
                f = smooth(raw) if st.get("ease") else raw
                return (fx + (st["x"] - fx) * f, fs + (st["s"] - fs) * f, facing_of(fx, fs, st["x"], st["s"]) or facing)
            el -= st["seconds"]
            if "x" in st:
                facing = facing_of(fx, fs, st["x"], st["s"]) or facing; fx, fs = st["x"], st["s"]
        if a["kind"] == "train" and el > 0.5: return None
        return (fx, fs, facing)


def conflicts(d, tl):
    out = []; t = 0; prev = tl.ego_s(0)
    while t <= tl.duration:
        s = tl.ego_s(t); x = tl.ego_x(s)
        for a in d["actors"]:
            if a["kind"] == "train": continue
            p = tl.pose(a, t)
            if not p: continue
            w, ln = SIZE[a["kind"]]; side = p[2] in ("LEFT", "RIGHT")
            hx = (ln if side else w) / 2; hs = (w if side else ln) / 2
            cs = p[1] if side else (p[1] + hs if p[2] == "BACK" else p[1] - hs)
            if abs(p[0] - x) < hx + 0.9 and cs + hs > s - 2.2 and cs - hs < s + 2.3:
                out.append(f"HIT {a['kind']}@{a['trigger']} at s={s:.1f} t={t:.1f}"); break
        for l in d["lights"]:
            if prev + 2.3 < l["s"] <= s + 2.3 and tl.light(l, t) in ("red", "red_amber"):
                out.append(f"RED light@{l['s']} t={t:.1f}")
        for r in d["rails"]:
            if abs(s - r["s"]) < 4 and tl.barrier(r, t) > .02 and r["barriers"]:
                out.append(f"BARRIER rail@{r['s']} t={t:.1f}")
        for wk in d.get("works", []):
            for end in (s - 2.2, s + 2.3):
                if not wk["s"] < end < wk["to"]: continue
                edge = works_edge(wk, end, half_width(road_at(d, end))) - 0.25
                if (x + 0.9 > edge) if wk["side"] == "right" else (x - 0.9 < -edge):
                    out.append(f"WORKS@{wk['s']} at s={end:.1f} t={t:.1f}")
        prev = s; t += 0.05
    seen = []
    for o in out:
        if o not in seen: seen.append(o)
    return seen[:8]


def report(d, tl, near=200):
    print(f"== {d['id']}  {tl.duration:.1f} s, {d['length']} m")
    for i, c in enumerate(d["cues"]):
        t = tl.cue_times[i]
        print(f"  stop {i+1} @{c['s']} t={t:.1f} {tl.ego_kmh(t):.0f} km/h x={tl.ego_x(tl.ego_s(t)):.1f} {', '.join(q.split('-',1)[1] for q in c['questions'])}")
        for a in d["actors"]:
            p = tl.pose(a, t)
            if not p: continue
            z = p[1] - tl.ego_s(t)
            if -5 < z < near: print(f"      {a['kind']}@{a['trigger']}: x={p[0]:.1f} s={p[1]:.1f} (z={z:.1f}) {p[2]}")
        for l in d["lights"]:
            if abs(l["s"] - c["s"]) < 120: print(f"      light@{l['s']}: {tl.light(l, t)}")
        for r in d["rails"]:
            if abs(r["s"] - c["s"]) < 120: print(f"      rail@{r['s']}: barrier {tl.barrier(r, t):.2f}")


if __name__ == "__main__":
    cc = sys.argv[1]; flt = sys.argv[2] if len(sys.argv) > 2 else ""
    bank = json.loads((root / f"composeApp/src/commonMain/composeResources/files/{cc}/bank.json").read_text())
    bad = 0
    for d in bank["drives"]:
        if flt not in d["id"]: continue
        tl = TL(d)
        report(d, tl)
        cf = conflicts(d, tl)
        for c in cf: print("  !!", c)
        bad += len(cf)
        for i, t in enumerate(tl.cue_times):
            if t >= tl.duration: print(f"  !! stop {i+1} never reached"); bad += 1
    sys.exit(1 if bad else 0)
