"""Render clear bird's-eye instructional driving animations for simulation questions.

These are teaching diagrams (driving-school style), NOT photorealistic footage. Each video shows the
road (right-hand traffic), the learner's car marked YOU, the other road users moving, the hazard
highlighted, and the correct action, with a step caption (situation -> hazard -> correct action ->
safe outcome), a speedometer and brake / signal indicators. Motion comes from speed profiles, so the
speedometer always matches what is shown.

Usage (repo root):
  python -I tools/simulation_40/diagram_video.py SIM-020 SIM-022 ...   render into build/diagram-videos/
  python -I tools/simulation_40/diagram_video.py --list                list scripted SIM ids
  python -I tools/simulation_40/diagram_video.py --emit-kotlin         write model/DiagramDemonstrations.kt
  python -I tools/simulation_40/diagram_video.py --install             copy rendered files into the app

Every render also checks that no two road users overlap in any frame and prints COLLISION lines if they do.

Output per SIM id: SIM-NNN.mp4 (1280x720, 30 fps, H.264) and SIM-NNN_scene.webp (situation frame,
used as the question's scene image; it shows the hazard but not the answer).
"""
import math
import subprocess
import sys
from pathlib import Path

from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
OUT = ROOT / "build" / "diagram-videos"
W, H = 1280, 720
SS = 2                      # supersampling for smooth edges
FPS = 30
PPM = 16.0                  # pixels per metre (at 1x)
LANE = 3.5                  # lane width, metres
FONT = "C:/Windows/Fonts/segoeui.ttf"
FONT_B = "C:/Windows/Fonts/segoeuib.ttf"

C = dict(grass=(92, 128, 72), sidewalk=(196, 192, 182), curb=(150, 146, 138), road=(70, 72, 76),
         white=(240, 240, 236), yellow=(236, 196, 52), you=(30, 110, 230), red=(220, 50, 47),
         green=(46, 170, 90), amber=(245, 170, 30), dark=(22, 24, 28), shadow=(0, 0, 0))


def font(size, bold=False):
    return ImageFont.truetype(FONT_B if bold else FONT, int(size * SS))


# ----------------------------------------------------------------------------- motion helpers
def lerp(a, b, u):
    return a + (b - a) * u


def smooth(u):
    u = max(0.0, min(1.0, u))
    return u * u * (3 - 2 * u)


def keyed(keys, t):
    """Piecewise-smooth interpolation of [(t, value), ...]."""
    if t <= keys[0][0]:
        return keys[0][1]
    for (t0, v0), (t1, v1) in zip(keys, keys[1:]):
        if t <= t1:
            return lerp(v0, v1, smooth((t - t0) / (t1 - t0)))
    return keys[-1][1]


class Profile:
    """Ego motion along +y from a speed profile [(t, km/h)], anchored so y(t_anchor) = y_anchor."""

    def __init__(self, speeds, anchor, duration, x_keys=None):
        self.speeds, self.x_keys = speeds, x_keys or [(0, LANE / 2)]
        dt = 1.0 / (FPS * 4)
        n = int(duration / dt) + 2
        ys, y = [0.0], 0.0
        for i in range(1, n):
            v = keyed(speeds, (i - 0.5) * dt) / 3.6
            y += v * dt
            ys.append(y)
        self.dt, self.ys = dt, ys
        ta, ya = anchor
        self.offset = ya - self._raw(ta)

    def _raw(self, t):
        i = min(len(self.ys) - 1, max(0, int(t / self.dt)))
        return self.ys[i]

    def y(self, t):
        return self._raw(t) + self.offset

    def x(self, t):
        return keyed(self.x_keys, t)

    def kmh(self, t):
        return keyed(self.speeds, t)

    def braking(self, t):
        return keyed(self.speeds, t + 0.15) < keyed(self.speeds, t) - 0.3


class Path:
    """A drivable centre line built from ("line", length), ("arc", radius, degrees; + = right turn) and
    ("shift", metres to the right, length) segments. at(s) -> (x, y, heading) at arc length s."""
    STEP = 0.05

    def __init__(self, start, heading, segs):
        x, y = start
        h, st = heading, self.STEP
        pts = [(x, y, h)]
        for seg in segs:
            if seg[0] == "line":
                for _ in range(int(seg[1] / st)):
                    x += math.sin(h) * st
                    y += math.cos(h) * st
                    pts.append((x, y, h))
            elif seg[0] == "arc":
                r, deg = seg[1], seg[2]
                n = max(1, int(abs(math.radians(deg)) * r / st))
                dh, ds = math.radians(deg) / n, abs(math.radians(deg)) * r / n
                for _ in range(n):
                    h += dh / 2
                    x += math.sin(h) * ds
                    y += math.cos(h) * ds
                    h += dh / 2
                    pts.append((x, y, h))
            else:
                dx, ln = seg[1], seg[2]
                n = max(1, int(ln / st))
                x0, y0, h0 = x, y, h
                for i in range(1, n + 1):
                    u = i / n
                    off = dx * smooth(u)
                    x = x0 + math.sin(h0) * ln * u + math.cos(h0) * off
                    y = y0 + math.cos(h0) * ln * u - math.sin(h0) * off
                    pts.append((x, y, h0 + math.atan(dx * 6 * u * (1 - u) / ln)))
                h = h0
        self.pts = pts

    def at(self, s):
        if s <= 0:
            x, y, h = self.pts[0]
            return x + math.sin(h) * s, y + math.cos(h) * s, h
        i = int(s / self.STEP)
        if i >= len(self.pts) - 1:
            x, y, h = self.pts[-1]
            e = s - (len(self.pts) - 1) * self.STEP
            return x + math.sin(h) * e, y + math.cos(h) * e, h
        return self.pts[i]


class Driver:
    """Speed profile driven along a Path; anchor = (t, arc length s at that time)."""

    def __init__(self, speeds, path, anchor, duration):
        self.prof, self.path = Profile(speeds, anchor, duration), path

    def s(self, t):
        return self.prof.y(t)

    def pos(self, t):
        return self.path.at(self.s(t))

    def kmh(self, t):
        return self.prof.kmh(t)

    def braking(self, t):
        return self.prof.braking(t)


def pose(drv, t):
    """(x, y, heading) of a Driver, or of a Profile (heading from its sideways movement)."""
    if isinstance(drv, Driver):
        return drv.pos(t)
    dx = drv.x(t + 0.06) - drv.x(t - 0.06)
    dy = drv.y(t + 0.06) - drv.y(t - 0.06)
    return drv.x(t), drv.y(t), (math.atan2(dx, dy) if dy > 0.02 else 0.0)


def you(cv, drv, t, kind="car", blink=None, label="YOU"):
    x, y, h = pose(drv, t)
    vehicle(cv, x, y, h, kind, C["you"], braking=drv.braking(t), blink=blink, t=t, label=label)
    return x, y, h


# ----------------------------------------------------------------------------- drawing
class Canvas:
    def __init__(self, cam_x, cam_y, ppm=PPM, ey=0.74, bg=None):
        self.img = Image.new("RGB", (W * SS, H * SS), bg or C["grass"])
        self.d = ImageDraw.Draw(self.img, "RGBA")
        self.cx, self.cy = cam_x, cam_y
        self.ppm, self.ey = ppm, ey
        if bg is None:
            self.grass_texture()

    def grass_texture(self, cell=5.0):
        """Patchy grass fixed to the ground, so the landscape visibly scrolls past while the car moves."""
        import random
        x0, x1 = self.cx - W / 2 / self.ppm - 4, self.cx + W / 2 / self.ppm + 4
        y0, y1 = self.cy - H * (1 - self.ey) / self.ppm - 4, self.cy + H * self.ey / self.ppm + 4
        for i in range(int(math.floor(x0 / cell)), int(math.ceil(x1 / cell)) + 1):
            for j in range(int(math.floor(y0 / cell)), int(math.ceil(y1 / cell)) + 1):
                rnd = random.Random(i * 92821 + j * 68917)
                if rnd.random() < 0.65:
                    shade = rnd.choice([(74, 110, 58), (110, 146, 84), (82, 118, 64), (118, 152, 90)])
                    self.circle((i + rnd.random()) * cell, (j + rnd.random()) * cell, rnd.uniform(1.0, 2.6), shade)

    def p(self, x, y):
        """world metres -> canvas pixels (camera keeps the ego car low in the frame)."""
        return ((W / 2 + (x - self.cx) * self.ppm) * SS, (H * self.ey - (y - self.cy) * self.ppm) * SS)

    def rect(self, x0, y0, x1, y1, fill, outline=None, width=0):
        a, b = self.p(x0, y1), self.p(x1, y0)
        self.d.rectangle([a, b], fill=fill, outline=outline, width=int(width * SS))

    def poly(self, pts, fill, outline=None, width=0):
        self.d.polygon([self.p(*q) for q in pts], fill=fill, outline=outline, width=int(width * SS) if outline else 0)

    def line(self, pts, fill, width):
        self.d.line([self.p(*q) for q in pts], fill=fill, width=max(1, int(width * self.ppm * SS)))

    def circle(self, x, y, r, fill, outline=None, width=0):
        (px, py), rr = self.p(x, y), r * self.ppm * SS
        self.d.ellipse([px - rr, py - rr, px + rr, py + rr], fill=fill, outline=outline, width=int(width * SS))

    def text(self, x, y, s, size, fill, bold=True, anchor="mm"):
        self.d.text(self.p(x, y), s, font=font(size, bold), fill=fill, anchor=anchor)

    def tag(self, x, y, s, color=None, size=17, side="c"):
        """Name label (pill) beside a hazard so a first-time viewer knows what each shape is.
        side="r" puts the label's left edge at (x, y), side="l" its right edge, "c" centres it."""
        color = color or C["red"]
        f = font(size * SS, True)
        px, py = self.p(x, y)
        half = self.d.textlength(s, font=f) / 2 + 7 * SS
        px += {"r": half, "l": -half, "c": 0}[side]
        l, t_, r, b = self.d.textbbox((px, py), s, font=f, anchor="mm")
        pad = 7 * SS
        self.d.rounded_rectangle([l - pad, t_ - pad * 0.7, r + pad, b + pad * 0.7], radius=pad, fill=color + (235,))
        self.d.text((px, py), s, font=f, fill=(255, 255, 255), anchor="mm")


def box(cx, cy, heading, length, width, dx=0.0, dy=0.0, l0=None, l1=None):
    """Corners of a rectangle centred at (cx, cy); heading in radians (0 = +y). Optional sub-box."""
    hl, hw = length / 2, width / 2
    a0 = -hl if l0 is None else l0
    a1 = hl if l1 is None else l1
    pts = [(-hw + dx, a0 + dy), (hw + dx, a0 + dy), (hw + dx, a1 + dy), (-hw + dx, a1 + dy)]
    s, c = math.sin(heading), math.cos(heading)
    return [(cx + px * c + py * s, cy - px * s + py * c) for px, py in pts]


FOOTPRINTS = []          # (label, corners) of every road user drawn in the current frame


def overlaps(a, b):
    """Separating-axis test for two convex polygons."""
    for poly in (a, b):
        for i in range(len(poly)):
            (x1, y1), (x2, y2) = poly[i], poly[(i + 1) % len(poly)]
            nx, ny = y2 - y1, x1 - x2
            pa = [nx * x + ny * y for x, y in a]
            pb = [nx * x + ny * y for x, y in b]
            if max(pa) < min(pb) or max(pb) < min(pa):
                return False
    return True


def vehicle(cv, x, y, heading, kind="car", color=(200, 200, 200), braking=False, blink=None, t=0.0, label=None):
    spec = {"car": (4.4, 1.8), "suv": (4.8, 1.9), "jeepney": (6.6, 2.0), "truck": (8.0, 2.4),
            "pickup": (5.2, 1.9), "ambulance": (5.4, 2.0)}[kind]
    L, Wd = spec
    FOOTPRINTS.append((label or kind, box(x, y, heading, L, Wd)))
    cv.poly(box(x + 0.25, y - 0.25, heading, L, Wd), (0, 0, 0, 70))                      # shadow
    cv.poly(box(x, y, heading, L, Wd), color, outline=(30, 30, 30), width=1.5)
    if kind == "jeepney":
        cv.poly(box(x, y, heading, L, Wd * 0.86, l0=-L / 2 + 0.6, l1=L / 2 - 1.2), (245, 245, 240))  # roof
        for k in range(4):
            cv.poly(box(x, y, heading, L, Wd * 0.86, l0=-L / 2 + 0.9 + k * 1.15, l1=-L / 2 + 1.3 + k * 1.15), (220, 60, 60))
        cv.poly(box(x, y, heading, L, Wd * 0.8, l0=L / 2 - 1.15, l1=L / 2 - 0.75), (120, 170, 210))  # windshield
    elif kind in ("truck", "pickup"):
        cab = 2.2 if kind == "truck" else 2.0
        cv.poly(box(x, y, heading, L, Wd * 0.9, l0=L / 2 - cab, l1=L / 2 - 0.3), tuple(min(255, v + 30) for v in color))
        cv.poly(box(x, y, heading, L, Wd * 0.8, l0=L / 2 - 0.75, l1=L / 2 - 0.35), (120, 170, 210))
        if kind == "pickup":
            cv.poly(box(x, y, heading, L, Wd * 0.8, l0=-L / 2 + 0.3, l1=L / 2 - cab - 0.2), (60, 55, 50))  # bed
    else:
        cv.poly(box(x, y, heading, L, Wd * 0.82, l0=L * 0.05, l1=L * 0.28), (120, 170, 210))   # windshield
        cv.poly(box(x, y, heading, L, Wd * 0.82, l0=-L * 0.42, l1=-L * 0.30), (120, 170, 210))  # rear window
        if kind == "ambulance":
            cv.poly(box(x, y, heading, L, Wd * 0.3, l0=-0.2, l1=0.6), C["red"])
    # lights
    head = (255, 250, 210)
    for side in (-1, 1):
        cv.poly(box(x, y, heading, L, 0.35, dx=side * (Wd / 2 - 0.3), l0=L / 2 - 0.15, l1=L / 2), head)
        tail = (255, 40, 40) if braking else (140, 20, 20)
        cv.poly(box(x, y, heading, L, 0.35, dx=side * (Wd / 2 - 0.3), l0=-L / 2, l1=-L / 2 + 0.15), tail)
    if braking:
        for side in (-1, 1):
            cx, cy = box(x, y, heading, L, 0.35, dx=side * (Wd / 2 - 0.3), l0=-L / 2, l1=-L / 2 + 0.15)[0]
            cv.circle(cx, cy, 0.55, (255, 40, 40, 90))
    if blink and int(t * 3) % 2 == 0:
        for side in {"left": (-1,), "right": (1,), "both": (-1, 1)}[blink]:
            for end in (L / 2 - 0.1, -L / 2 + 0.1):
                q = box(x, y, heading, L, 0.3, dx=side * (Wd / 2), l0=end - 0.15, l1=end + 0.15)
                cv.poly(q, C["amber"])
    if label:
        cv.text(x, y, label, 15, (255, 255, 255))


def motorcycle(cv, x, y, heading, color=(40, 40, 40), rider=(200, 60, 60)):
    FOOTPRINTS.append(("motorcycle", box(x, y, heading, 2.0, 0.55)))
    cv.poly(box(x + 0.15, y - 0.15, heading, 2.0, 0.7), (0, 0, 0, 70))
    cv.poly(box(x, y, heading, 2.0, 0.55), color)
    cv.circle(x, y, 0.38, rider, outline=(20, 20, 20), width=1)


def tricycle(cv, x, y, heading, color=(60, 120, 200)):
    cv.poly(box(x + 0.2, y - 0.2, heading, 2.6, 1.7), (0, 0, 0, 70))
    cv.poly(box(x, y, heading, 2.6, 1.6, dx=0.45), color, outline=(30, 30, 30), width=1)   # sidecar cab
    # rider's motorcycle sits on the left of the sidecar (offset perpendicular to the heading)
    motorcycle(cv, x - 0.55 * math.cos(heading), y + 0.55 * math.sin(heading), heading)


def person(cv, x, y, color=(230, 120, 40), umbrella=False):
    if umbrella:
        cv.circle(x, y, 0.75, (40, 60, 150), outline=(20, 30, 80), width=1)
    else:
        cv.circle(x + 0.08, y - 0.08, 0.42, (0, 0, 0, 70))
        cv.circle(x, y, 0.38, color, outline=(30, 30, 30), width=1)
        cv.circle(x, y, 0.18, (90, 60, 40))


def ring(cv, x, y, r, t, color=C["red"]):
    pulse = 0.5 + 0.5 * math.sin(t * 6)
    cv.circle(x, y, r + 0.4 * pulse, None, outline=color + (230,), width=4)


# ----------------------------------------------------------------------------- road pieces
def straight_road(cv, y0, y1, lanes_each=1, sidewalk=2.5, center="dashed", t=0.0, wet=False):
    half = LANE * lanes_each
    cv.rect(-half - sidewalk, y0, half + sidewalk, y1, C["sidewalk"])
    cv.rect(-half - 0.2, y0, half + 0.2, y1, C["curb"])
    cv.rect(-half, y0, half, y1, C["road"])
    if wet:
        cv.rect(-half, y0, half, y1, (120, 140, 170, 40))
    if center == "double":
        cv.rect(-0.25, y0, -0.1, y1, C["yellow"])
        cv.rect(0.1, y0, 0.25, y1, C["yellow"])
    elif center == "dashed":
        yy = math.floor(y0 / 6) * 6
        while yy < y1:
            cv.rect(-0.08, yy, 0.08, yy + 3, C["white"])
            yy += 6
    for side in (-1, 1):
        cv.rect(side * (half - 0.25) - 0.06, y0, side * (half - 0.25) + 0.06, y1, C["white"])


def scenery(cv, y0, y1, edge=LANE + 2.5, skip=()):
    """Trees and house roofs beside the road; fixed positions, so they scroll past as the car moves."""
    import random
    k0, k1 = int(math.floor(y0 / 9)), int(math.ceil(y1 / 9))
    for k in range(k0, k1):
        rnd = random.Random(k * 7919)
        for side in (-1, 1):
            yy = k * 9 + rnd.uniform(0, 5)
            if any(a <= yy <= b for a, b in skip):
                continue
            if rnd.random() < 0.45:
                xx = side * (edge + 3.5 + rnd.uniform(0, 3))
                roof = rnd.choice([(170, 80, 60), (120, 120, 130), (90, 110, 150), (180, 150, 90)])
                cv.rect(xx - 2.6, yy - 2.2, xx + 2.6, yy + 2.2, (0, 0, 0, 60))
                cv.rect(xx - 2.4, yy - 2.0, xx + 2.4, yy + 2.0, roof, outline=(60, 50, 40), width=1)
                cv.line([(xx - 2.4, yy), (xx + 2.4, yy)], (0, 0, 0, 50), 0.15)
            else:
                xx = side * (edge + 1.6 + rnd.uniform(0, 4))
                r = rnd.uniform(1.1, 1.8)
                cv.circle(xx + 0.4, yy - 0.4, r, (0, 0, 0, 60))
                cv.circle(xx, yy, r, (54, 104, 52), outline=(40, 80, 40), width=1)


def cross_road(cv, yc, width=2 * LANE, x0=-80, x1=80, sidewalk=2.5):
    cv.rect(x0, yc - width / 2 - sidewalk, x1, yc + width / 2 + sidewalk, C["sidewalk"])
    cv.rect(x0, yc - width / 2, x1, yc + width / 2, C["road"])


def zebra(cv, yc, half=LANE, depth=3.0):
    x = -half + 0.3
    while x < half - 0.3:
        cv.rect(x, yc - depth / 2, x + 0.5, yc + depth / 2, C["white"])
        x += 1.0


def stop_line(cv, y, x0=0.1, x1=LANE - 0.1):
    cv.rect(x0, y - 0.2, x1, y + 0.2, C["white"])


def lane_dashes(cv, x, y0, y1, color=None):
    yy = math.floor(y0 / 6) * 6
    while yy < y1:
        cv.rect(x - 0.08, yy, x + 0.08, yy + 3, color or C["white"])
        yy += 6


def panel(cv, x, y, lines, bg=(255, 255, 255), fg=(20, 20, 20), border=None, size=15):
    """A road sign / paddle drawn at screen size so its words stay readable."""
    f = font(size, True)
    px, py = cv.p(x, y)
    lh = (size + 4) * SS
    w = max(cv.d.textlength(s_, font=f) for s_ in lines) + 18 * SS
    h = lh * len(lines) + 10 * SS
    cv.d.rounded_rectangle([px - w / 2, py - h / 2, px + w / 2, py + h / 2], radius=6 * SS, fill=bg,
                           outline=border or (30, 30, 30), width=3 * SS)
    for i, s_ in enumerate(lines):
        cv.d.text((px, py - h / 2 + 5 * SS + lh * (i + 0.5)), s_, font=f, fill=fg, anchor="mm")


def traffic_light(cv, x, y, state):
    px, py = cv.p(x, y)
    s_ = SS
    cv.d.rounded_rectangle([px - 12 * s_, py - 32 * s_, px + 12 * s_, py + 32 * s_], radius=6 * s_,
                           fill=(25, 25, 25), outline=(0, 0, 0), width=2 * s_)
    for i, (nm, col) in enumerate([("red", (240, 50, 40)), ("amber", (245, 170, 30)), ("green", (40, 210, 90))]):
        cy = py + (-19 + 19 * i) * s_
        on = nm == state
        if on:
            cv.d.ellipse([px - 13 * s_, cy - 13 * s_, px + 13 * s_, cy + 13 * s_], fill=col + (90,))
        cv.d.ellipse([px - 8 * s_, cy - 8 * s_, px + 8 * s_, cy + 8 * s_], fill=col if on else tuple(v // 4 for v in col))


def cone(cv, x, y):
    cv.circle(x + 0.06, y - 0.06, 0.33, (0, 0, 0, 70))
    cv.circle(x, y, 0.3, (245, 120, 20), outline=(255, 255, 255), width=2)


def dust(cv, x, y, h, t, n=7):
    """Dust cloud trailing behind a vehicle at (x, y) with heading h (loose surfaces)."""
    for k in range(1, n + 1):
        d_ = 2.6 + k * 1.4
        j = 0.35 * math.sin(t * 7 + k * 1.7)
        cv.circle(x - math.sin(h) * d_ + j, y - math.cos(h) * d_, 0.7 + 0.28 * k, (214, 196, 160, max(10, 110 - 13 * k)))


def blink_overlay(img, a):
    if a > 0:
        ImageDraw.Draw(img, "RGBA").rectangle([0, 0, W * SS, H * SS], fill=(0, 0, 0, int(255 * min(1, a))))


# ----------------------------------------------------------------------------- HUD
STEPS = ["Situation", "Hazard", "Correct action", "Safe outcome"]


LAST_HUD = {}           # what the most recent frame's HUD showed (read by --emit-kotlin)


def hud(img, sim, title, t, phases, captions, kmh, braking, signal, night=False):
    LAST_HUD.update(sim=sim, title=title, phases=phases, captions=captions)
    d = ImageDraw.Draw(img, "RGBA")
    step = max(i for i, (ts, _) in enumerate(phases) if t >= ts)
    # top bar
    d.rectangle([0, 0, W * SS, 64 * SS], fill=(10, 14, 22, 215))
    d.text((24 * SS, 32 * SS), f"{sim}  |  {title}", font=font(24, True), fill=(255, 255, 255), anchor="lm")
    x = W * SS - 24 * SS
    for i in reversed(range(4)):
        label = f"{i + 1} {STEPS[i]}"
        w = d.textlength(label, font=font(16, True)) + 26 * SS
        on = i == step
        d.rounded_rectangle([x - w, 16 * SS, x, 48 * SS], radius=14 * SS,
                            fill=(C["green"] if i == 3 else C["amber"] if i == 2 else (230, 80, 70) if i == 1 else (90, 120, 170)) + ((255,) if on else (70,)))
        d.text((x - w / 2, 32 * SS), label, font=font(16, True), fill=(255, 255, 255, 255 if on else 150), anchor="mm")
        x -= w + 8 * SS
    # caption
    cap = captions[step]
    d.rectangle([0, (H - 118) * SS, W * SS, H * SS], fill=(10, 14, 22, 220))
    d.text((24 * SS, (H - 96) * SS), f"STEP {step + 1}  |  {STEPS[step].upper()}", font=font(17, True),
           fill=(C["green"] if step == 3 else C["amber"] if step == 2 else (255, 120, 110) if step == 1 else (150, 190, 255)), anchor="lm")
    lines = wrap(d, cap, font(25, True), (W - 330) * SS)
    for k, ln in enumerate(lines[:2]):
        d.text((24 * SS, (H - 60 + k * 32) * SS - (16 * SS if len(lines) > 1 else 0)), ln, font=font(25, True), fill=(255, 255, 255), anchor="lm")
    # speedometer
    cx, cy = (W - 150) * SS, (H - 60) * SS
    d.rounded_rectangle([cx - 120 * SS, cy - 46 * SS, cx + 126 * SS, cy + 46 * SS], radius=16 * SS, fill=(30, 36, 48, 255))
    d.text((cx - 60 * SS, cy - 4 * SS), f"{kmh:3.0f}", font=font(44, True), fill=(255, 255, 255), anchor="mm")
    d.text((cx - 60 * SS, cy + 30 * SS), "km/h", font=font(14), fill=(190, 200, 215), anchor="mm")
    d.rounded_rectangle([cx + 10 * SS, cy - 34 * SS, cx + 116 * SS, cy - 4 * SS], radius=8 * SS,
                        fill=(C["red"] + (255,)) if braking else (60, 66, 80, 255))
    d.text((cx + 63 * SS, cy - 19 * SS), "BRAKE", font=font(15, True), fill=(255, 255, 255, 255 if braking else 110), anchor="mm")
    sig_on = signal and int(t * 3) % 2 == 0
    d.rounded_rectangle([cx + 10 * SS, cy + 4 * SS, cx + 116 * SS, cy + 34 * SS], radius=8 * SS,
                        fill=(C["amber"] + (255,)) if sig_on else (60, 66, 80, 255))
    d.text((cx + 63 * SS, cy + 19 * SS), {"left": "< SIGNAL", "right": "SIGNAL >"}.get(signal, "SIGNAL"),
           font=font(15, True), fill=(255, 255, 255, 255 if sig_on else 110), anchor="mm")


def wrap(d, s, f, maxw):
    words, lines, cur = s.split(), [], ""
    for w_ in words:
        trial = (cur + " " + w_).strip()
        if d.textlength(trial, font=f) <= maxw:
            cur = trial
        else:
            lines.append(cur)
            cur = w_
    lines.append(cur)
    return lines


def rain_and_dusk(img, t, dusk=True, rain=True):
    d = ImageDraw.Draw(img, "RGBA")
    if dusk:
        d.rectangle([0, 0, W * SS, H * SS], fill=(20, 30, 70, 95))
    if rain:
        import random
        rnd = random.Random(int(t * FPS))
        for _ in range(260):
            x, y = rnd.uniform(0, W * SS), rnd.uniform(0, H * SS)
            d.line([(x, y), (x - 6 * SS, y + 22 * SS)], fill=(200, 210, 230, 110), width=SS)


# ----------------------------------------------------------------------------- scenes
SCENES = {}


def scene(sim_id):
    def reg(fn):
        SCENES[sim_id] = fn
        return fn
    return reg


@scene("SIM-020")
def sim020():
    dur = 16.0
    yc = 62.0                      # intersection centre
    ego = Profile([(0, 30), (2.5, 28), (6.0, 10), (7.6, 0), (11.8, 0), (13.2, 12), (16, 15)],
                  anchor=(7.6, yc - LANE - 6.0), duration=dur, x_keys=[(0, LANE / 2), (3.5, LANE / 2), (5.5, 1.35), (9, 1.35), (11, LANE / 2)])
    jeep_y = yc + LANE + 9.0          # stopped at the right curb just past the junction, in view the whole time
    phases = [(0, 0), (2.8, 1), (6.2, 2), (12.2, 3)]
    caps = ["Dusk and heavy rain. You approach a busy intersection that has no traffic lights.",
            "Hazards: a jeepney unloading passengers on the right, motorcycles from the left, a pedestrian crossing.",
            "Reduce speed early, keep a wide margin from the jeepney, yield to the pedestrian and watch the motorcycles.",
            "Move off slowly only when the pedestrian is across and the road is clear."]

    def frame(t, show_hud=True):
        cv = Canvas(0, ego.y(t))
        straight_road(cv, -200, yc - LANE - 2.5, center="dashed", wet=True)
        straight_road(cv, yc + LANE + 2.5, 400, center="dashed", wet=True)
        cross_road(cv, yc)
        cv.rect(-LANE, yc - LANE - 2.5, LANE, yc + LANE + 2.5, C["road"])
        zebra(cv, yc - LANE - 1.5)
        stop_line(cv, yc - LANE - 3.4)
        # jeepney stopped at the right curb, passengers stepping down to the sidewalk
        vehicle(cv, LANE - 0.2, jeep_y, 0, "jeepney", (40, 140, 200), braking=True)
        for k, (t0, dy) in enumerate([(1.0, -2.6), (3.0, -2.2), (5.0, -2.9)]):
            u = smooth((t - t0) / 3.0)
            person(cv, lerp(LANE + 1.0, LANE + 3.2, u), jeep_y + dy + k * 0.3, color=(230, 120 + 30 * k, 60))
        # pedestrian with umbrella crossing on the zebra, right to left
        pu = smooth((t - 4.0) / 7.0)
        person(cv, lerp(LANE + 2.0, -LANE - 2.0, pu), yc - LANE - 1.5, umbrella=True)
        # two motorcycles from the left on the cross road (eastbound lane is the south half)
        for k, t0 in enumerate([5.0, 6.4]):
            mx = lerp(-60, 60, (t - t0) / 6.0)
            motorcycle(cv, mx, yc - LANE / 2, math.pi / 2, rider=(230, 200, 40) if k else (200, 60, 60))  # heading east
        # oncoming car waiting on the far side
        vehicle(cv, -LANE / 2, yc + LANE + 7, math.pi, "car", (180, 180, 190))
        vehicle(cv, ego.x(t), ego.y(t), 0, "car", C["you"], braking=ego.braking(t), t=t, label="YOU")
        if 2.8 <= t < 6.2:
            ring(cv, LANE - 0.2, jeep_y, 4.0, t)
            ring(cv, lerp(LANE + 2.0, -LANE - 2.0, pu), yc - LANE - 1.5, 1.6, t)
            cv.tag(LANE + 12.5, jeep_y, "JEEPNEY UNLOADING")
            cv.tag(lerp(LANE + 2.0, -LANE - 2.0, pu) - 5.5, yc - LANE - 4.2, "PEDESTRIAN")
            if t > 5.0:
                mx0 = lerp(-60, 60, (t - 5.0) / 6.0)
                ring(cv, mx0, yc - LANE / 2, 1.8, t)
                cv.tag(mx0, yc + 2.4, "MOTORCYCLES")
        img = cv.img
        rain_and_dusk(img, t)
        if show_hud: hud(img, "SIM-020", "Busy intersection at dusk in heavy rain", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 4.5


@scene("SIM-022")
def sim022():
    dur = 16.0
    yr = 60.0                      # railway centre line
    stop_y = yr - 6.5               # stop line
    ego = Profile([(0, 40), (1.6, 40), (4.3, 7), (5.1, 0), (12.9, 0), (14.3, 14), (16, 20)],
                  anchor=(5.1, stop_y - 3.4), duration=dur)    # front bumper ~1.2 m behind the line
    phases = [(0, 0), (2.2, 1), (5.0, 2), (13.0, 3)]
    caps = ["You approach a railway level crossing.",
            "Warning lights are flashing, the barrier is coming down and a train is approaching.",
            "Stop before the stop line and wait. Never drive around the barrier or race the train.",
            "Move off only after the train has passed and the barrier is fully up."]

    def barrier_angle(t):                 # 0 = up (open), 1 = down (closed)
        return keyed([(0, 0), (2.4, 0), (4.0, 1), (11.6, 1), (12.8, 0)], t)

    def frame(t, show_hud=True):
        cv = Canvas(0, ego.y(t))
        straight_road(cv, -200, 400, center="double")
        scenery(cv, ego.y(t) - 40, ego.y(t) + 60, skip=((yr - 6, yr + 6),))
        # track bed and rails across the road
        cv.rect(-80, yr - 2.2, 80, yr + 2.2, (120, 108, 96))
        for k in range(-40, 40):
            cv.rect(k * 2 - 0.25, yr - 1.6, k * 2 + 0.25, yr + 1.6, (90, 70, 50))
        for ry in (-0.72, 0.72):
            cv.rect(-80, yr + ry - 0.08, 80, yr + ry + 0.08, (200, 200, 205))
        stop_line(cv, stop_y)
        # crossing lights + barrier arms (near side right, far side left)
        flash = barrier_angle(t) > 0 or 1.8 < t < 12.8
        for side, by, hinge in ((1, yr - 3.6, LANE + 1.0), (-1, yr + 3.6, -LANE - 1.0)):
            cv.circle(hinge, by, 0.7, (40, 40, 40))
            on = flash and int(t * 4) % 2 == (0 if side > 0 else 1)
            cv.circle(hinge, by, 0.45, C["red"] if on else (90, 30, 30))
            a = barrier_angle(t)
            length = LANE * 2 + 0.6
            ex = hinge - side * length * a
            ey = by + side * length * (1 - a) * 0.12
            cv.line([(hinge, by), (ex, ey if a > 0.02 else by + side * 0.3)], (250, 250, 250), 0.35)
            for k in range(1, 6):
                u = k / 6
                cv.line([(lerp(hinge, ex, u - 0.04), by), (lerp(hinge, ex, u), by)], C["red"], 0.36)
        # train from the right to the left
        front = 14.0 * (5.6 - t)          # train front, 14 m/s (~50 km/h), reaches the road at t = 5.6 s
        tx = front + 8.3
        for k in range(4):
            cx = tx + k * 17.5
            cv.rect(cx - 8.3, yr - 1.6, cx + 8.3, yr + 1.6, (200, 70, 50) if k == 0 else (60, 90, 140), outline=(20, 20, 20), width=1.5)
            cv.rect(cx - 7.5, yr - 1.0, cx + 7.5, yr + 1.0, (230, 230, 230) if k else (250, 220, 120))
        vehicle(cv, ego.x(t), ego.y(t), 0, "car", C["you"], braking=ego.braking(t), t=t, label="YOU")
        if 2.2 <= t < 5.0:
            ring(cv, LANE + 1.0, yr - 3.6, 1.6, t)
            ring(cv, min(front + 5, 26), yr, 3.2, t)
            cv.tag(min(front + 5, 26) - 1.0, yr + 4.6, "TRAIN COMING")
            cv.tag(LANE + 7.5, yr - 3.6, "BARRIER CLOSING")
        img = cv.img
        if show_hud: hud(img, "SIM-022", "Approaching a railway level crossing", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 3.4


@scene("SIM-034")
def sim034():
    dur = 15.0
    door_y = 48.0
    ego = Profile([(0, 35), (3.4, 35), (5.4, 8), (6.0, 0), (7.6, 0), (9.0, 10), (10.8, 12), (15, 30)],
                  anchor=(6.0, door_y - 7.0), duration=dur,
                  x_keys=[(0, LANE / 2), (8.4, LANE / 2), (9.4, 1.3), (11.4, 1.3), (12.4, LANE / 2)])
    phases = [(0, 0), (3.6, 1), (5.0, 2), (8.6, 3)]
    caps = ["You are driving past a row of parked cars on the right.",
            "A passenger suddenly opens a car door into your lane.",
            "Brake in a controlled way, keep safe clearance and avoid the opening door. No blind swerving.",
            "When the door is closed and the passenger is clear, pass slowly with a wide gap."]

    def frame(t, show_hud=True):
        cv = Canvas(0, ego.y(t))
        straight_road(cv, -200, 400, center="dashed")
        scenery(cv, ego.y(t) - 40, ego.y(t) + 60, edge=LANE + 3.2)
        # parking lane on the right
        cv.rect(LANE, -200, LANE + 2.4, 400, (88, 90, 94))
        cols = [(200, 60, 60), (230, 230, 230), (70, 70, 80), (160, 140, 110), (60, 130, 90), (210, 190, 60)]
        for k in range(-4, 14):
            py = 6 + k * 7.0
            if abs(py - door_y) < 0.5:
                continue
            vehicle(cv, LANE + 1.2, py, 0, "car", cols[k % len(cols)])
        # the car whose door opens (left-side door faces the traffic lane)
        vehicle(cv, LANE + 1.2, door_y, 0, "car", (240, 140, 40))
        a = keyed([(0, 0), (3.6, 0), (4.4, 1), (6.8, 1), (7.5, 0)], t)
        hx, hy = LANE + 1.2 - 0.9, door_y + 0.9
        ang = a * math.radians(62)
        dx, dy = -math.sin(ang) * 1.3, -math.cos(ang) * 1.3
        if a > 0.02:
            cv.line([(hx, hy), (hx + dx, hy + dy)], (255, 255, 255), 0.55)
            cv.line([(hx, hy), (hx + dx, hy + dy)], (255, 196, 0), 0.38)
        if 4.8 < t < 9.6:               # passenger steps out, walks round the back to the verge
            u = smooth((t - 6.6) / 2.6)
            px = lerp(hx - 0.5, LANE + 3.0, u)
            py = lerp(hy - 0.6, door_y - 3.0, smooth((t - 6.6) / 1.0)) if t < 7.6 else door_y - 3.0
            person(cv, px, py, color=(60, 160, 220))
        # oncoming traffic keeps the other lane occupied at times
        # oncoming traffic: the reason a blind swerve to the left is dangerous
        for k, (t0, kind, col) in enumerate([(1.0, "car", (150, 160, 175)), (3.2, "jeepney", (200, 80, 60)),
                                             (5.4, "car", (90, 110, 160)), (7.0, "suv", (220, 220, 225)), (9.5, "car", (150, 160, 175))]):
            oy = lerp(130, -40, (t - t0) / 9.0)
            vehicle(cv, -LANE / 2, oy, math.pi, kind, col)
        if 5.0 <= t < 8.6:
            cv.tag(-LANE / 2 - 9.0, ego.y(t) + 19.0, "ONCOMING TRAFFIC", color=(200, 120, 20))
        vehicle(cv, ego.x(t), ego.y(t), 0, "car", C["you"], braking=ego.braking(t), t=t, label="YOU")
        if 3.6 <= t < 8.6:
            ring(cv, hx + dx * 0.6, hy + dy * 0.6, 1.8, t)
            cv.tag(hx - 9.8, hy + 0.5, "DOOR OPENS")
        img = cv.img
        if show_hud: hud(img, "SIM-034", "Passenger suddenly opens a vehicle door", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 4.2


# ----------------------------------------------------------------------------- render
@scene("SIM-006")
def sim006():
    dur = 17.0
    ty = 60.0                                   # stalled truck centre (truck is 8 m long)
    ego = Profile([(0, 35), (2.0, 35), (5.0, 5), (5.8, 0), (10.0, 0), (11.0, 12), (13.0, 18), (17, 22)],
                  anchor=(5.8, ty - 4.0 - 2.2 - 8.0), duration=dur,
                  x_keys=[(0, LANE / 2), (10.4, LANE / 2), (11.4, -1.3), (15.0, -1.3), (16.2, LANE / 2)])
    phases = [(0, 0), (2.5, 1), (5.0, 2), (13.0, 3)]
    caps = ["A stalled delivery truck and scattered debris partly block your lane.",
            "Hazard: vehicles are coming from the opposite direction. There is no room to pass now.",
            "Slow down, stop at a safe position and yield to the opposing traffic.",
            "Pass carefully only when there is enough clear space, then return to your lane."]
    passes = [6.0, 7.8, 9.6]                    # times the oncoming cars pass the waiting car
    v_on = 30 / 3.6
    y_wait = ty - 14.2

    def frame(t, show_hud=True):
        cv = Canvas(0, ego.y(t))
        straight_road(cv, -200, 400, center="dashed")
        scenery(cv, ego.y(t) - 40, ego.y(t) + 60)
        tri_y = ty - 9.0                        # warning triangle behind the truck
        cv.poly([(LANE / 2 - 0.55, tri_y - 0.45), (LANE / 2 + 0.55, tri_y - 0.45), (LANE / 2, tri_y + 0.55)],
                C["red"], outline=(255, 255, 255), width=1.5)
        for dx_, dy_, r in [(-1.3, -3.2, 0.35), (-0.9, -1.5, 0.25), (-1.4, 0.8, 0.3), (-1.0, 2.6, 0.4),
                            (0.2, -5.0, 0.25), (-0.4, -4.2, 0.3), (0.9, -5.6, 0.3)]:
            cv.poly(box(LANE / 2 + dx_, ty + dy_, 0.6, r * 2.2, r * 1.4), (150, 120, 80), outline=(80, 60, 40), width=1)
        vehicle(cv, LANE / 2 + 0.2, ty, 0, "truck", (235, 235, 225), blink="both", t=t)
        for k, tp in enumerate(passes):
            oy = y_wait - v_on * (t - tp)
            vehicle(cv, -LANE / 2, oy, math.pi, "car", [(150, 160, 175), (200, 80, 60), (90, 110, 160)][k])
        sig = "left" if 9.8 <= t < 11.6 else "right" if 14.6 <= t < 16.2 else None
        you(cv, ego, t, blink=sig)
        if 2.5 <= t < 10.0:
            ring(cv, LANE / 2 + 0.2, ty - 1.0, 5.2, t)
            cv.tag(LANE / 2 + 5.8, ty, "STALLED TRUCK + DEBRIS", side="r")
            cv.tag(-LANE - 0.8, ego.y(t) + 17.0, "ONCOMING TRAFFIC", color=(200, 120, 20), side="l")
        if 10.0 <= t < 12.5:
            cv.tag(-LANE - 0.8, ego.y(t) + 17.0, "ROAD CLEAR", color=C["green"], side="l")
        img = cv.img
        if show_hud: hud(img, "SIM-006", "Road obstruction", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 3.0


@scene("SIM-014")
def sim014():
    dur = 16.0
    ego = Profile([(0, 60), (5.5, 60), (8, 35), (11, 18), (13, 8), (14.2, 0), (16, 0)], anchor=(0, 0), duration=dur,
                  x_keys=[(0, LANE / 2), (2.2, LANE / 2), (3.6, 2.95), (4.3, 2.95), (5.2, LANE / 2),
                          (9.0, LANE / 2), (13.0, LANE + 8.0)])
    lot0 = ego.y(9.0) - 6.0
    bay = ego.y(16.0)
    sign_y = ego.y(6.0) + 22.0
    phases = [(0, 0), (1.8, 1), (5.6, 2), (13.8, 3)]
    caps = ["You have been driving for several hours without a break.",
            "Hazard: you are yawning, your eyes are strained and the car drifts onto the rumble strip.",
            "Signal, leave the road safely and go to a proper rest area.",
            "Park in the rest area, stop the journey and rest before continuing."]
    v_on = 70 / 3.6

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(1.5, ey)
        straight_road(cv, -200, 600, center="dashed")
        for side in (-1, 1):                    # paved shoulders with rumble strips instead of sidewalks
            cv.rect(min(side * LANE, side * (LANE + 2.5)), -200, max(side * LANE, side * (LANE + 2.5)), 600, (104, 106, 110))
            yy = math.floor((ey - 40) / 0.9) * 0.9
            while yy < ey + 50:
                xa = side * (LANE + 0.15)
                cv.rect(min(xa, xa + side * 0.6), yy, max(xa, xa + side * 0.6), yy + 0.35, (150, 150, 156))
                yy += 0.9
        cv.rect(LANE, lot0, LANE + 20.0, lot0 + 70.0, (92, 94, 98))           # rest-area car park
        for k in range(5):
            xx = LANE + 6.0 + 4.0 * k
            for by in (bay, bay + 9.0):
                cv.rect(xx - 0.07, by - 3.0, xx + 0.07, by + 3.0, C["white"])
        for xx, by, col in [(LANE + 12.0, bay, (200, 200, 205)), (LANE + 16.0, bay + 9.0, (180, 60, 60)),
                            (LANE + 8.0, bay + 9.0, (70, 70, 80))]:
            vehicle(cv, xx, by, 0, "car", col)
        scenery(cv, ey - 40, ey + 60, edge=LANE + 3.2, skip=((lot0 - 6, lot0 + 76),))
        panel(cv, LANE + 6.0, sign_y, ["REST AREA", "→"], bg=(30, 120, 60), fg=(255, 255, 255), border=(255, 255, 255))
        for tp in (2.0, 8.5):
            vehicle(cv, -LANE / 2, ego.y(tp) - v_on * (t - tp), math.pi, "car", (150, 160, 175))
        sig = "right" if 7.0 <= t < 12.6 else None
        x, y, h = you(cv, ego, t, blink=sig)
        if 1.2 <= t < 5.4:
            bob = 0.4 * math.sin(t * 3)
            cv.text(x + 2.4, y + 2.2 + bob, "z", 20, (255, 255, 255))
            cv.text(x + 3.3, y + 3.2 - bob, "z", 15, (255, 255, 255))
        if 1.8 <= t < 3.4:
            cv.tag(x - 1.4, y + 4.0, "YAWNING, EYES STRAINED", color=(200, 120, 20), side="l")
        if 3.4 <= t < 5.6:
            ring(cv, LANE + 0.4, y, 2.6, t)
            cv.tag(x - 1.4, y + 4.0, "DRIFTING ONTO RUMBLE STRIP", side="l")
        if t >= 14.4:
            cv.tag(x - 1.4, y, "RESTING", color=C["green"], side="l")
        img = cv.img
        blink_overlay(img, 0.85 * max(0.0, 1 - abs(t - 2.8) / 0.12) + 0.85 * max(0.0, 1 - abs(t - 4.0) / 0.12))
        if show_hud: hud(img, "SIM-014", "Fatigued driving", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 3.7


@scene("SIM-015")
def sim015():
    dur = 16.0
    yc, R = 80.0, 7.0
    x0 = LANE * 1.5                             # rightmost lane of a two-lane approach
    ys = yc - LANE / 2 - R
    path = Path((x0, ys - 150.0), 0.0, [("line", 150.0), ("arc", R, 90.0), ("line", 80.0)])
    ego = Driver([(0, 40), (3, 40), (5.5, 10), (6.4, 0), (10.9, 0), (11.7, 6), (13, 14), (16, 22)],
                 path, anchor=(6.4, 150.0 - ((ys) - (yc - 9.1))), duration=dur)
    phases = [(0, 0), (2.2, 1), (5.0, 2), (11.0, 3)]
    caps = ["You are in the rightmost lane and intend to turn right.",
            "The signal is red, and a sign says NO RIGHT TURN ON RED SIGNAL.",
            "Stop before the stop line and wait. Do not turn while the signal is red.",
            "Turn right only when the signal permits the movement."]
    v = 35 / 3.6

    def frame(t, show_hud=True):
        ex, ey, eh = ego.pos(t)
        cv = Canvas(ex - 3.0, ey, ppm=12)
        cross_road(cv, yc, x0=-120, x1=120)
        lane_dashes_x = [(-120, -2 * LANE - 2.5), (2 * LANE + 2.5, 120)]
        for a, b in lane_dashes_x:
            xx = a
            while xx < b:
                cv.rect(xx, yc - 0.08, xx + 3, yc + 0.08, C["white"])
                xx += 6
        straight_road(cv, -300, yc - LANE - 2.5, lanes_each=2, center="double")
        straight_road(cv, yc + LANE + 2.5, 400, lanes_each=2, center="double")
        for xx in (-LANE, LANE):
            lane_dashes(cv, xx, -300, yc - LANE - 6.6)
            lane_dashes(cv, xx, yc + LANE + 2.5, 400)
        cv.rect(-2 * LANE, yc - LANE - 2.5, 2 * LANE, yc + LANE + 2.5, C["road"])
        stop_line(cv, yc - 6.5, x0=0.1, x1=2 * LANE - 0.1)
        red = t < 10.6
        traffic_light(cv, 2 * LANE + 1.8, yc - LANE - 3.2, "red" if red else "green")
        panel(cv, 2 * LANE + 6.5, yc - 11.5, ["NO RIGHT TURN", "ON RED SIGNAL"], border=C["red"])
        for tp, cy_, d_ in [(6.5, yc - LANE / 2, 1), (8.6, yc - LANE / 2, 1), (7.4, yc + LANE / 2, -1), (9.3, yc + LANE / 2, -1)]:
            cx_ = d_ * v * (t - tp)
            vehicle(cv, cx_, cy_, d_ * math.pi / 2, "car", (150, 160, 175) if d_ > 0 else (200, 190, 80))
        sig = "right" if 0.6 <= t < 13.6 else None
        vehicle(cv, ex, ey, eh, "car", C["you"], braking=ego.braking(t), blink=sig, t=t, label="YOU")
        if 2.2 <= t < 5.0:
            ring(cv, 2 * LANE + 1.8, yc - LANE - 3.2, 2.6, t)
            cv.tag(2 * LANE + 4.8, yc - LANE - 3.2, "RED SIGNAL", side="r")
        if 5.0 <= t < 10.0:
            cv.tag(-2 * LANE - 3.0, yc - LANE - 4.6, "CROSS TRAFFIC HAS GREEN", color=(200, 120, 20), side="l")
        if 10.6 <= t < 12.5:
            cv.tag(2 * LANE + 3.4, yc - LANE - 3.2, "GREEN: TURN PERMITTED", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-015", "No right turn on red signal", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 3.6


@scene("SIM-021")
def sim021():
    dur = 15.0
    F0 = 90.0                                   # where the flood water starts
    ego = Profile([(0, 40), (3, 40), (6.5, 10), (7.6, 0), (15, 0)], anchor=(7.6, F0 - 14.0), duration=dur)
    phases = [(0, 0), (3.2, 1), (5.8, 2), (10.5, 3)]
    caps = ["After heavy rain, you approach a flooded provincial road.",
            "Hazard: the water's depth, current and the road under it are unknown.",
            "Stop at a safe location well before the water. Do not drive in.",
            "Do not enter. Floodwater can hide hazards and can move vehicles."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=11)
        straight_road(cv, -200, 400, center="dashed", wet=True)
        scenery(cv, ey - 50, ey + 70, skip=((F0 - 4, 400),))
        edge = [(x_, F0 + 0.7 * math.sin(x_ * 0.6 + t * 1.8)) for x_ in [i * 1.0 - 70 for i in range(141)]]
        cv.poly(edge + [(70, F0 + 200), (-70, F0 + 200)], (128, 104, 70, 230))
        for i in range(-12, 13):               # ripples drifting with the current (left to right)
            for j in range(1, 14):
                bx = ((i * 6.0 + j * 2.3 + 1.6 * t) % 150) - 75
                by = F0 + j * 3.2 + 0.4 * math.sin(i + j)
                cv.line([(bx, by), (bx + 1.6, by + 0.25)], (196, 172, 128, 170), 0.12)
        for k in range(-3, 4):                  # submerged road-edge posts
            for side in (-1, 1):
                cv.circle(side * (LANE + 0.8), F0 + 4 + k * 8 + 24, 0.22, (235, 235, 235))
        lx = -30 + 3.2 * t                      # floating log carried by the current
        cv.poly(box(lx, F0 + 11.0, 1.35 + 0.1 * t, 3.0, 0.5), (100, 70, 40), outline=(60, 40, 20), width=1)
        for k in range(3):
            ax = ((k * 22 + 2.0 * t) % 66) - 33
            cv.line([(ax, F0 + 17), (ax + 3.0, F0 + 17)], (240, 230, 200, 200), 0.18)
            cv.poly([(ax + 3.6, F0 + 17), (ax + 2.6, F0 + 17.7), (ax + 2.6, F0 + 16.3)], (240, 230, 200, 200))
        you(cv, ego, t, blink="both" if t >= 7.6 else None)
        if 3.2 <= t < 10.5:
            ring(cv, 0, F0 + 4.0, 5.0, t)
            cv.tag(0, F0 + 12.5, "FLOOD: DEPTH AND CURRENT UNKNOWN")
        if t >= 7.6:
            cv.tag(LANE + 1.0, ey, "STOPPED WELL BEFORE THE WATER", color=C["green"], side="r")
        img = cv.img
        rain_and_dusk(img, t, dusk=False, rain=True)
        if show_hud: hud(img, "SIM-021", "Driving through a flooded road", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 5.0


@scene("SIM-024")
def sim024():
    dur = 15.0
    speeds = [(0, 40), (3, 55), (6, 62), (8.5, 72), (11, 80), (15, 80)]
    prof = Profile(speeds, anchor=(0, 0), duration=dur)
    s9, s106 = prof.y(9.0), prof.y(10.6)
    path = Path((LANE * 2.5, 0.0), 0.0, [("line", s9), ("shift", -LANE, s106 - s9), ("line", 400.0)])
    ego = Driver(speeds, path, anchor=(0, 0), duration=dur)
    v_main = 80 / 3.6
    yA0 = prof.y(5.5)
    lane_end = s106 + 15.0
    phases = [(0, 0), (2.5, 1), (5.0, 2), (10.8, 3)]
    caps = ["You are entering a national highway using the acceleration lane.",
            "Hazard: vehicles in the main lane are travelling faster than you.",
            "Adjust speed, signal, check mirrors and blind spot, and wait for a safe gap.",
            "Merge smoothly into the gap. Never force others into an emergency move."]

    def main_cars(t):
        yA = yA0 + v_main * (t - 5.5)
        out = [(LANE * 1.5, yA + d_, col) for d_, col in [(0, (200, 80, 60)), (40, (150, 160, 175)), (-40, (90, 110, 160)),
                                                          (-80, (220, 220, 225)), (80, (60, 140, 90))]]
        yL = -30 + 26.4 * t
        out += [(LANE / 2, yL + d_, (170, 170, 180)) for d_ in (0, -70, 60)]
        return out, yA

    def frame(t, show_hud=True):
        ex, ey, eh = ego.pos(t)
        cv = Canvas(5.0, ey, ppm=14, ey=0.62)
        cv.rect(-1.2, -300, 2 * LANE, 700, C["road"])                        # two main lanes + inner shoulder
        cv.rect(2 * LANE, -300, 3 * LANE, lane_end, C["road"])              # acceleration lane
        cv.poly([(2 * LANE, lane_end), (3 * LANE, lane_end), (2 * LANE, lane_end + 45)], C["road"])
        cv.rect(-1.5, -300, -1.3, 700, (200, 200, 205))                     # guard rail
        cv.rect(-0.2, -300, -0.05, 700, C["white"])
        lane_dashes(cv, LANE, ey - 80, ey + 120)
        lane_dashes(cv, 2 * LANE, ey - 80, lane_end + 40)
        yy = math.floor((ey - 80) / 9) * 9
        cv.rect(3 * LANE - 0.15, -300, 3 * LANE, lane_end, C["white"])
        scenery(cv, ey - 60, ey + 90, edge=3 * LANE + 2)
        cars, yA = main_cars(t)
        for cx_, cy_, col in cars:
            vehicle(cv, cx_, cy_, 0, "car", col)
        sig = "left" if 6.4 <= t < 10.6 else None
        if 6.0 <= t < 8.8:                      # blind-spot zone to the left rear
            cv.poly([(ex - 0.9, ey + 0.6), (ex - 5.0, ey - 0.5), (ex - 5.0, ey - 11.0), (ex - 0.9, ey - 3.0)], (255, 210, 60, 80))
            cv.tag(-1.9, ey - 4.0, "CHECK MIRROR + BLIND SPOT", color=(200, 120, 20), side="l")
        vehicle(cv, ex, ey, eh, "car", C["you"], braking=ego.braking(t), blink=sig, t=t, label="YOU")
        if 2.5 <= t < 5.5:
            ring(cv, LANE * 1.5, yA, 3.4, t)
            cv.tag(-1.9, yA, "FASTER MAIN-LANE TRAFFIC", side="l")
        if 8.6 <= t < 10.8:
            cv.tag(-1.9, ey, "SAFE GAP", color=C["green"], side="l")
        if t < 2.5:
            cv.tag(3 * LANE + 1.0, ey + 5.0, "ACCELERATION LANE", color=(40, 90, 170), side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-024", "Merging into a busy highway", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 4.0


@scene("SIM-026")
def sim026():
    dur = 18.0
    half, lc = 2.9, 1.45
    ego = Profile([(0, 30), (2.5, 18), (4, 15), (9.5, 15), (10.5, 28), (16, 30), (18, 25)], anchor=(0, 0), duration=dur,
                  x_keys=[(0, lc), (9.8, lc), (11.0, -1.7), (14.5, -1.7), (16.0, lc)])
    v_tri = 15 / 3.6
    T0 = ego.y(4.0) + 10.0 - v_tri * 4.0
    meet, v_on = 6.0, 20 / 3.6
    Lp = ego.y(9.6) + 3.0                       # centre line becomes broken (passing permitted) here
    phases = [(0, 0), (2.5, 1), (4.5, 2), (10.0, 3)]
    caps = ["You are behind a slow tricycle on a narrow barangay road.",
            "Hazard: an oncoming vehicle leaves no room to overtake.",
            "Reduce speed, keep your distance behind the tricycle and wait.",
            "Overtake only when the road is clear and passing is permitted, with a wide gap."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=12)
        cv.rect(-half - 1.3, -200, half + 1.3, 400, (156, 136, 104))
        cv.rect(-half, -200, half, 400, (74, 76, 80))
        cv.rect(-0.07, -200, 0.07, Lp, C["white"])
        lane_dashes(cv, 0, Lp, 400)
        scenery(cv, ey - 50, ey + 70, edge=half + 0.6)
        ty = T0 + v_tri * t
        tricycle(cv, 1.55, ty, 0, color=(60, 120, 200))
        oy = ego.y(meet) - v_on * (t - meet)
        vehicle(cv, -lc, oy, math.pi, "car", (200, 80, 60))
        sig = "left" if 9.4 <= t < 11.0 else "right" if 14.2 <= t < 16.0 else None
        you(cv, ego, t, blink=sig)
        if 1.5 <= t < 10.0:
            cv.tag(half + 0.8, ty, "SLOW TRICYCLE", color=(200, 120, 20), side="r")
        if 2.5 <= t < 6.6:
            ring(cv, -lc, oy, 3.2, t)
            cv.tag(-lc - 3.8, oy, "ONCOMING VEHICLE", side="l")
        if 9.4 <= t < 12.0:
            cv.tag(-half - 0.8, Lp + 4, "CLEAR + PASSING ALLOWED", color=C["green"], side="l")
        img = cv.img
        if show_hud: hud(img, "SIM-026", "Sharing a narrow road with a tricycle", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 3.5


@scene("SIM-027")
def sim027():
    dur = 17.0
    S = 50.0                                    # where the car waits
    W0, W1 = S + 11.2, S + 33.2                 # closed section of your lane
    ego = Profile([(0, 35), (2.5, 30), (5, 6), (5.8, 0), (10.5, 0), (11.5, 8), (13.5, 15), (17, 18)],
                  anchor=(5.8, S), duration=dur, x_keys=[(0, LANE / 2), (11.6, LANE / 2), (13.4, -LANE / 2)])
    fy = S + 4.5                                # flag person
    passes = [6.0, 7.8, 9.6]
    v_on = 25 / 3.6
    phases = [(0, 0), (2.5, 1), (5.2, 2), (10.4, 3)]
    caps = ["You approach road construction. Cones narrow the road to one lane.",
            "A flag person signals STOP while opposite traffic passes.",
            "Slow down and stop. Obey the flag person and the temporary traffic controls.",
            "Proceed slowly only when the flag person directs you and it is safe."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey)
        straight_road(cv, -200, 400, center="dashed")
        scenery(cv, ey - 40, ey + 60)
        cv.rect(0.6, W0 + 2.5, LANE - 0.4, W1 - 2.5, (120, 96, 70))           # dug-up work area
        for k in range(9):                                                    # taper
            u = k / 8
            cone(cv, lerp(LANE - 0.3, 0.2, u), lerp(W0 - 8.0, W0, u))
        yy = W0
        while yy <= W1:
            cone(cv, 0.2, yy)
            yy += 2.2
        for k in range(5):
            cone(cv, lerp(0.2, LANE - 0.3, k / 4), W1 + k * 1.6)
        for wx, wy, ph in [(1.6, W0 + 6.0, 0.0), (2.4, W0 + 14.0, 1.7)]:
            person(cv, wx + 0.4 * math.sin(t * 1.3 + ph), wy + 0.3 * math.cos(t + ph), color=(255, 140, 0))
        person(cv, LANE + 1.0, fy, color=(255, 140, 0))
        if t < 10.2:
            panel(cv, LANE + 4.6, fy + 1.0, ["STOP"], bg=C["red"], fg=(255, 255, 255), border=(255, 255, 255), size=17)
        else:
            panel(cv, LANE + 4.6, fy + 1.0, ["SLOW"], bg=(245, 170, 30), fg=(20, 20, 20), border=(255, 255, 255), size=17)
        for k, tp in enumerate(passes):
            vehicle(cv, -LANE / 2, S - v_on * (t - tp), math.pi, "car", [(150, 160, 175), (200, 190, 80), (90, 110, 160)][k])
        sig = "left" if 11.0 <= t < 13.4 else None
        you(cv, ego, t, blink=sig)
        if 2.5 <= t < 5.2:
            ring(cv, LANE + 1.0, fy, 1.6, t)
            cv.tag(LANE + 2.8, fy - 2.0, "FLAG PERSON: STOP", side="r")
            cv.tag(LANE + 1.0, W0 + 10.0, "WORKERS", color=(200, 120, 20), side="r")
        if 5.2 <= t < 9.9:
            cv.tag(-LANE - 0.8, ey + 12.0, "OPPOSITE TRAFFIC PASSING", color=(200, 120, 20), side="l")
        if 10.2 <= t < 12.5:
            cv.tag(LANE + 2.8, fy - 2.0, "DIRECTED TO PROCEED", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-027", "Road construction with a flag person", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 3.8


@scene("SIM-028")
def sim028():
    dur = 17.0
    Bs, Be, bw = 80.0, 104.0, 2.2               # bridge start / end, half deck width
    ego = Profile([(0, 35), (3, 30), (5.5, 8), (6.4, 0), (11.6, 0), (12.6, 10), (14.5, 15), (17, 15)],
                  anchor=(6.4, Bs - 14.0), duration=dur, x_keys=[(0, LANE / 2), (12.0, LANE / 2), (13.6, 0.0)])
    tr = Path((0.0, Bs + 20.0), math.pi, [("line", 20.0), ("shift", 1.75, 6.0), ("line", 300.0)])
    v_tr = 3.5
    phases = [(0, 0), (3.0, 1), (5.6, 2), (11.6, 3)]
    caps = ["You approach a narrow two-way bridge.",
            "Hazard: an opposing vehicle is already on the bridge. There is no room for both.",
            "Stop at a safe waiting position before the bridge and let it come off.",
            "Cross only after the bridge is clear."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=11)
        straight_road(cv, -200, Bs - 10, center="dashed")
        straight_road(cv, Be + 10, 400, center="dashed")
        cv.rect(-80, Bs - 2, 80, Be + 2, (64, 112, 160))                       # river
        for k in range(40):
            rx = ((k * 7.3 + 1.2 * t) % 120) - 60
            ry = Bs + (k * 3.7) % 26 - 1
            cv.line([(rx, ry), (rx + 2.0, ry)], (150, 190, 225, 160), 0.12)
        for y0_, y1_, a, b in [(Bs - 10, Bs, LANE, bw), (Be, Be + 10, bw, LANE)]:
            cv.poly([(-a, y0_), (a, y0_), (b, y1_), (-b, y1_)], C["road"])
        cv.rect(-bw, Bs - 0.5, bw, Be + 0.5, (112, 112, 116))
        for side in (-1, 1):
            cv.rect(side * (bw + 0.05) - 0.18, Bs - 0.5, side * (bw + 0.05) + 0.18, Be + 0.5, (215, 215, 220))
        scenery(cv, ey - 50, ey + 70, skip=((Bs - 6, Be + 6),))
        panel(cv, LANE + 6.0, Bs - 24.0, ["NARROW", "BRIDGE"], bg=(245, 200, 40), border=(20, 20, 20))
        tx, ty, th = tr.at(v_tr * t)
        vehicle(cv, tx, ty, th, "truck", (210, 110, 50))
        you(cv, ego, t)
        if 3.0 <= t < 7.4:
            ring(cv, tx, ty, 5.4, t)
            cv.tag(tx + 5.8, ty, "OPPOSING VEHICLE ON BRIDGE", side="r")
        if 7.4 <= t < 11.6:
            cv.tag(LANE + 0.8, ey, "WAITING", color=(200, 120, 20), side="r")
        if 11.6 <= t < 14.0:
            cv.tag(bw + 1.0, Bs + 10.0, "BRIDGE CLEAR", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-028", "Passing through a narrow bridge", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 3.5


@scene("SIM-031")
def sim031():
    dur = 16.0
    yc, R = 70.0, 8.0
    x0 = LANE / 2
    ys = yc + LANE / 2 - R                      # arc ends in the westbound lane of the cross road
    stop_c = yc - 9.0
    path = Path((x0, ys - 150.0), 0.0, [("line", 150.0), ("arc", R, -90.0), ("line", 120.0)])
    ego = Driver([(0, 35), (2.5, 30), (5, 6), (5.8, 0), (10.6, 0), (11.6, 8), (13.5, 15), (16, 22)],
                 path, anchor=(5.8, 150.0 - (ys - stop_c)), duration=dur)
    opp = [(6.2, 35, "car", (150, 160, 175)), (7.8, 35, "moto", None), (9.4, 35, "jeepney", (200, 80, 60)), (18.5, 35, "car", (90, 110, 160))]
    phases = [(0, 0), (3.6, 1), (5.4, 2), (10.8, 3)]
    caps = ["You want to turn left at an intersection without a protected green arrow.",
            "Hazard: opposing vehicles and a motorcycle are coming straight through.",
            "Wait behind the line, check the road and yield to the oncoming traffic.",
            "Turn left only when a safe gap appears and the path is clear."]

    def frame(t, show_hud=True):
        ex, ey, eh = ego.pos(t)
        cv = Canvas(ex - LANE / 2, ey, ppm=11)
        cross_road(cv, yc, x0=-140, x1=140)
        for a, b in [(-140, -LANE - 2.5), (LANE + 2.5, 140)]:
            xx = a
            while xx < b:
                cv.rect(xx, yc - 0.08, xx + 3, yc + 0.08, C["white"])
                xx += 6
        straight_road(cv, -300, yc - LANE - 2.5, center="double")
        straight_road(cv, yc + LANE + 2.5, 400, center="double")
        cv.rect(-LANE, yc - LANE - 2.5, LANE, yc + LANE + 2.5, C["road"])
        stop_line(cv, yc - 6.5)
        stop_line(cv, yc + 6.5, x0=-LANE + 0.1, x1=-0.1)
        traffic_light(cv, LANE + 2.0, yc + LANE + 3.5, "green")
        for tp, kmh, kind, col in opp:
            oy = yc - kmh / 3.6 * (t - tp)
            if kind == "moto":
                motorcycle(cv, -LANE / 2 + 0.5, oy, math.pi, rider=(230, 200, 40))
            else:
                vehicle(cv, -LANE / 2, oy, math.pi, kind, col)
        sig = "left" if 0.5 <= t < 13.4 else None
        vehicle(cv, ex, ey, eh, "car", C["you"], braking=ego.braking(t), blink=sig, t=t, label="YOU")
        if t < 5.4:
            cv.tag(LANE + 3.6, yc + LANE + 3.5, "GREEN LIGHT, NO ARROW", color=(200, 120, 20), side="r")
        if 3.6 <= t < 8.3:
            my = yc - 35 / 3.6 * (t - 7.8)
            ring(cv, -LANE / 2 + 0.5, my, 1.8, t)
            cv.tag(-LANE - 0.5, my, "MOTORCYCLE", side="l")
        if 3.6 <= t < 6.4:
            cv.tag(-LANE - 0.5, yc - 35 / 3.6 * (t - 6.2), "OPPOSING CAR", side="l")
        if 10.2 <= t < 12.0:
            cv.tag(-LANE - 0.5, yc + 12.0, "SAFE GAP", color=C["green"], side="l")
        img = cv.img
        if show_hud: hud(img, "SIM-031", "Unprotected left turn at an intersection", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 4.0


@scene("SIM-035")
def sim035():
    dur = 17.0
    ego = Profile([(0, 60), (3, 60), (5, 55), (11, 0), (14.5, 0), (16, 10), (17, 15)], anchor=(0, 0), duration=dur,
                  x_keys=[(0, LANE / 2), (7.6, LANE / 2), (10.2, LANE + 1.6)])
    fol = Profile([(0, 60), (3, 60), (5.2, 55), (8, 30), (10, 32), (13, 50), (17, 55)], anchor=(0, ego.y(0) - 24.0), duration=dur)
    phases = [(0, 0), (3.0, 1), (5.0, 2), (11.2, 3)]
    caps = ["You are driving a pickup truck carrying cargo.",
            "Hazard: the load suddenly shifts and the vehicle starts to feel unstable.",
            "Keep the steering controlled and reduce speed gradually. No sharp turns.",
            "Stop in a safe place and secure the cargo before driving on."]

    def shift(t):
        return keyed([(0, 0), (3.0, 0), (3.5, 0.42), (12.6, 0.42), (13.6, 0)], t)

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(1.5, ey)
        straight_road(cv, -200, 600, center="dashed")
        cv.rect(LANE + 0.2, -200, LANE + 3.4, 600, (100, 102, 106))           # paved shoulder
        cv.rect(LANE + 3.2, -200, LANE + 3.32, 600, C["white"])
        scenery(cv, ey - 40, ey + 60, edge=LANE + 3.6)
        for tp in (4.0, 12.0):
            vehicle(cv, -LANE / 2, ego.y(tp) - 15.0 * (t - tp), math.pi, "car", (150, 160, 175))
        vehicle(cv, LANE / 2, fol.y(t), 0, "car", (200, 190, 80), braking=fol.braking(t))
        x, y, h = pose(ego, t)
        if 3.0 <= t < 7.0:
            h += 0.07 * math.sin(10 * (t - 3.0)) * math.exp(-(t - 3.0) / 0.9)
        sig = "right" if 7.2 <= t < 10.2 else None
        vehicle(cv, x, y, h, "pickup", C["you"], braking=ego.braking(t), blink=sig, t=t)
        sh = shift(t)
        for (l0, l1), f in zip([(-2.15, -1.45), (-1.35, -0.65), (-0.55, 0.2)], (1.0, 0.8, 1.15)):
            cv.poly(box(x, y, h + 0.12 * sh * f, 5.2, 1.2, dx=sh * f, l0=l0, l1=l1), (196, 154, 92), outline=(90, 60, 30), width=1)
        if t >= 13.6:
            for l_ in (-1.8, -0.2):
                cv.poly(box(x, y, h, 5.2, 1.9, l0=l_ - 0.06, l1=l_ + 0.06), (250, 210, 40))
        cv.text(x + math.sin(h) * 1.6, y + math.cos(h) * 1.6, "YOU", 14, (255, 255, 255))
        if 11.4 <= t < 14.3:                    # driver checks and straps the load
            u = smooth((t - 11.4) / 0.8) - smooth((t - 13.6) / 0.6)
            person(cv, x + 1.6, y + lerp(0.8, -1.2, u), color=(60, 160, 220))
        if 3.0 <= t < 6.5:
            ring(cv, x + 0.3, y - 1.0, 2.4, t)
            cv.tag(x + 3.0, y - 1.0, "LOAD SHIFTED", side="r")
        if t >= 13.6:
            cv.tag(x + 2.0, y - 1.0, "CARGO SECURED", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-035", "Unsecured cargo shifts while driving", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 4.0


@scene("SIM-037")
def sim037():
    dur = 18.0
    Pb = 300.0                                  # toll booth line
    lanes = [LANE * (k + 0.5) for k in range(5)]
    ego = Profile([(0, 70), (4, 70), (8, 45), (12, 20), (15, 8), (16.5, 0), (18, 0)], anchor=(16.5, Pb - 9.9), duration=dur,
                  x_keys=[(0, lanes[1]), (2.8, lanes[1]), (5.0, lanes[2])])
    lead = Profile([(0, 65), (4, 60), (8, 40), (11, 18), (13.5, 0), (18, 0)], anchor=(13.5, Pb - 2.5), duration=dur)
    rfid = Profile([(0, 60), (8, 30), (18, 22)], anchor=(0, ego.y(0) + 12.0), duration=dur)
    l2 = Profile([(0, 66), (9, 35), (14, 10), (15.5, 0), (18, 0)], anchor=(15.5, Pb - 2.5), duration=dur)
    G1, G2 = Pb - 140.0, Pb - 36.0
    phases = [(0, 0), (1.4, 1), (3.0, 2), (12.0, 3)]
    caps = ["You approach an expressway toll plaza. You will pay cash.",
            "Hazard: traffic is slowing and each lane has different payment instructions.",
            "Slow down early, read the signs and move to the correct lane in advance.",
            "Keep a safe distance in your lane while approaching the booth."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(lanes[2], ey, ppm=14)
        cv.rect(-0.6, -300, 3 * LANE + 0.6, 700, C["road"])
        cv.poly([(3 * LANE, Pb - 80), (3 * LANE, Pb - 40), (5 * LANE, Pb - 40)], C["road"])
        cv.rect(3 * LANE, Pb - 40, 5 * LANE + 0.6, Pb + 30, C["road"])
        for k in (1, 2):
            lane_dashes(cv, LANE * k, ey - 80, Pb - 5)
        for k in (3, 4):
            lane_dashes(cv, LANE * k, Pb - 40, Pb - 5)
        cv.rect(-0.3, -300, -0.15, 700, C["white"])
        scenery(cv, ey - 60, ey + 80, edge=5 * LANE + 2)
        for k in range(6):                      # booth islands
            ix = LANE * k
            cv.rect(ix - 0.7, Pb - 5.0, ix + 0.7, Pb + 5.0, (200, 196, 186))
            if 0 < k < 5 or k == 0:
                cv.rect(ix - 0.55, Pb - 1.2, ix + 0.55, Pb + 1.2, (60, 110, 160))
        for k, lx in enumerate(lanes):          # barrier arms
            cv.rect(lx - LANE / 2 + 0.7, Pb + 1.6, lx + LANE / 2 - 0.7, Pb + 1.85, (230, 60, 50))
        for gy, n in ((G1, 3), (G2, 5)):
            cv.rect(-1.0, gy - 0.4, LANE * n + 1.0, gy + 0.4, (90, 90, 96))
            for k in range(n):
                txt = ["RFID"] if k < 2 else ["CASH"]
                panel(cv, lanes[k], gy, txt, bg=(30, 110, 60) if k >= 2 else (40, 80, 160), fg=(255, 255, 255),
                      border=(255, 255, 255), size=12)
        for k, by in ((3, Pb - 2.5), (3, Pb - 9.6), (4, Pb - 2.5)):
            vehicle(cv, lanes[k], by, 0, "car", (150, 160, 175))
        vehicle(cv, lanes[0], rfid.y(t), 0, "car", (200, 190, 80), braking=rfid.braking(t))
        vehicle(cv, lanes[1], l2.y(t), 0, "suv", (220, 220, 225), braking=l2.braking(t))
        vehicle(cv, lanes[2], lead.y(t), 0, "car", (200, 80, 60), braking=lead.braking(t))
        sig = "right" if 2.0 <= t < 5.0 else None
        you(cv, ego, t, blink=sig)
        if 1.4 <= t < 4.0:
            cv.tag(3 * LANE + 1.5, G1 - 3.0, "READ THE LANE SIGNS", side="r")
        if t >= 12.0:
            cv.tag(5 * LANE + 1.0, (ey + lead.y(t)) / 2, "SAFE GAP", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-037", "Approaching a toll plaza", t, phases, caps, ego.kmh(t), ego.braking(t), sig)
        return img
    return frame, dur, 1.8


@scene("SIM-038")
def sim038():
    dur = 19.0
    R0 = 60.0                                   # foot of the loading ramp
    ego = Profile([(0, 15), (2, 12), (4.2, 0), (7.5, 0), (8.5, 10), (16, 10), (17.5, 0), (19, 0)],
                  anchor=(17.5, R0 + 16.0), duration=dur)
    lead = Profile([(0, 8), (9, 8), (10, 0), (19, 0)], anchor=(10, R0 + 30.0), duration=dur)
    behind = Profile([(0, 15), (3, 12), (6, 0), (19, 0)], anchor=(6, ego.y(5.0) - 9.0), duration=dur)
    phases = [(0, 0), (2.5, 1), (4.6, 2), (14.0, 3)]
    caps = ["You approach a ferry terminal to load your vehicle.",
            "Hazard: the loading ramp is narrow and wet. Personnel are directing vehicles.",
            "Follow the personnel's directions, move slowly and keep full control.",
            "Drive slowly onto the ferry and keep a safe distance from other vehicles."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=13, bg=(52, 98, 140))
        for k in range(60):                      # water ripples
            rx = ((k * 9.1 + 0.8 * t) % 90) - 45
            ry = R0 + (k * 5.3) % 70
            cv.line([(rx, ry), (rx + 2.2, ry)], (130, 175, 215, 150), 0.12)
        cv.rect(-40, -200, 40, R0 + 1.0, (172, 170, 164))                       # terminal apron
        for side in (-1, 1):
            cv.rect(side * 2.4 - 0.08, R0 - 40, side * 2.4 + 0.08, R0, C["yellow"])
        hull = [(-9.5, R0 + 10), (9.5, R0 + 10), (9.5, R0 + 70), (0, R0 + 82), (-9.5, R0 + 70)]
        cv.poly(hull, (236, 236, 232), outline=(40, 60, 90), width=3)
        cv.poly([(-8.3, R0 + 11), (8.3, R0 + 11), (8.3, R0 + 66), (-8.3, R0 + 66)], (140, 142, 146))
        for side in (-1, 1):
            cv.rect(side * 2.4 - 0.08, R0 + 12, side * 2.4 + 0.08, R0 + 64, C["yellow"])
        cv.rect(-2.1, R0, 2.1, R0 + 12.0, (118, 124, 130))                     # ramp
        yy = R0 + 0.3
        while yy < R0 + 12:
            cv.rect(-2.1, yy, 2.1, yy + 0.12, (90, 94, 100))
            yy += 0.6
        cv.rect(-2.1, R0, 2.1, R0 + 12.0, (120, 170, 230, 60))                 # wet sheen
        for side in (-1, 1):
            cv.rect(side * 2.1 - 0.15 * (side > 0), R0, side * 2.1 + 0.15 * (side < 0), R0 + 12.0, (230, 230, 235))
        vehicle(cv, 0, lead.y(t), 0, "car", (200, 80, 60), braking=lead.braking(t))
        vehicle(cv, 0, behind.y(t), 0, "car", (150, 160, 175), braking=behind.braking(t))
        for px_, py_, ph in ((3.6, R0 - 2.0, 0.0), (-4.0, R0 + 22.0, 1.3)):
            person(cv, px_, py_, color=(255, 140, 0))
            a = 0.9 * math.sin(t * 4 + ph)
            cv.line([(px_, py_), (px_ + 1.2 * math.cos(a), py_ + 1.2 * math.sin(a))], (255, 230, 60), 0.15)
        if t < 7.3:
            panel(cv, 7.6, R0 - 1.0, ["WAIT"], bg=C["red"], fg=(255, 255, 255), border=(255, 255, 255), size=16)
        else:
            panel(cv, 8.6, R0 - 1.0, ["PROCEED SLOWLY"], bg=C["green"], fg=(255, 255, 255), border=(255, 255, 255), size=14)
        you(cv, ego, t)
        if 2.5 <= t < 7.3:
            ring(cv, 3.6, R0 - 2.0, 1.6, t)
            cv.tag(-2.6, R0 + 6.0, "WET, NARROW RAMP", side="l")
            cv.tag(4.8, R0 - 4.5, "LOADING PERSONNEL", color=(200, 120, 20), side="r")
        if t >= 16.0:
            cv.tag(2.8, (ey + lead.y(t)) / 2, "SAFE DISTANCE", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-038", "Entering a ferry loading ramp", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 3.0


@scene("SIM-039")
def sim039():
    dur = 16.0
    ego = Profile([(0, 60), (2, 60), (6.5, 28), (14, 28), (16, 32)], anchor=(0, 0), duration=dur)
    lead = Profile([(0, 60), (3, 60), (5.5, 34), (16, 34)], anchor=(0, 22.0), duration=dur)
    G0 = ego.y(6.5) + 2.0
    v_on, meet = 35 / 3.6, 10.0
    phases = [(0, 0), (3.0, 1), (5.0, 2), (10.5, 3)]
    caps = ["You are on a provincial road. The asphalt ahead changes to loose gravel.",
            "Hazard: loose gravel reduces tyre grip, and a vehicle is approaching.",
            "Slow down gradually, steer smoothly and leave a bigger gap. No sudden braking.",
            "Pass the oncoming vehicle smoothly at a steady, lower speed."]
    import random as _r
    rnd = _r.Random(39)
    stones = [(rnd.uniform(-LANE - 1.2, LANE + 1.2), rnd.uniform(0, 300), rnd.uniform(0.05, 0.13)) for _ in range(2200)]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=10)
        straight_road(cv, -200, G0, center="dashed")
        edge = [(x_, G0 + 0.6 * math.sin(x_ * 1.7)) for x_ in [i * 0.5 - 5.5 for i in range(23)]]
        cv.poly(edge + [(5.5, G0 + 400), (-5.5, G0 + 400)], (178, 152, 112))
        for sx, sy, r in stones:
            yy = G0 + sy
            if ey - 30 < yy < ey + 60:
                cv.circle(sx, yy, r, (128, 108, 80))
        scenery(cv, ey - 40, ey + 70, edge=LANE + 3.0)
        ly = lead.y(t)
        if ly > G0:
            dust(cv, LANE / 2, ly, 0, t)
        vehicle(cv, LANE / 2, ly, 0, "pickup", (200, 190, 80))
        oy = ego.y(meet) - v_on * (t - meet)
        if oy > G0:
            dust(cv, -LANE / 2, oy, math.pi, t)
        vehicle(cv, -LANE / 2, oy, math.pi, "car", (150, 160, 175))
        x, y, h = pose(ego, t)
        if y > G0:
            dust(cv, x, y, 0, t, n=4)
        you(cv, ego, t)
        if 3.0 <= t < 6.6:
            ring(cv, 0, G0 + 1.0, 4.6, t)
            cv.tag(5.0, G0 + 2.0, "LOOSE GRAVEL: LESS GRIP", side="r")
        if 3.0 <= t < 9.5:
            cv.tag(-LANE - 1.0, oy, "ONCOMING VEHICLE", color=(200, 120, 20), side="l")
        if 6.6 <= t < 11.0:
            cv.line([(LANE + 1.6, y + 2.4), (LANE + 1.6, ly - 2.6)], (60, 200, 110), 0.2)
            cv.tag(LANE + 2.0, (y + ly) / 2, "BIGGER GAP", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-039", "Road with loose gravel", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 3.8


@scene("SIM-040")
def sim040():
    dur = 17.0
    yc = 70.0
    yz = yc - LANE - 1.5                        # zebra on your side of the junction
    ego = Profile([(0, 35), (2.5, 30), (5.5, 8), (6.8, 0), (11.4, 0), (12.4, 8), (14, 15), (17, 20)],
                  anchor=(6.8, yc - 22.1), duration=dur)
    jeep = Profile([(0, 28), (2.5, 25), (5.0, 0), (10.5, 0), (12.5, 15), (17, 25)], anchor=(5.0, yc - 10.6), duration=dur,
                   x_keys=[(0, LANE / 2), (3.5, LANE - 1.1), (10.6, LANE - 1.1), (12.2, LANE / 2)])
    phases = [(0, 0), (2.5, 1), (5.0, 2), (11.4, 3)]
    caps = ["You approach a busy barangay intersection with no traffic lights.",
            "Hazards: a jeepney stopping ahead, a motorcycle from the right, pedestrians about to cross.",
            "Reduce speed, keep back from the jeepney, watch every hazard and yield.",
            "Proceed only when the path is clear and it is safe."]

    def frame(t, show_hud=True):
        ey = ego.y(t)
        cv = Canvas(0, ey, ppm=12)
        cross_road(cv, yc, x0=-120, x1=120)
        for a, b in [(-120, -LANE - 2.5), (LANE + 2.5, 120)]:
            xx = a
            while xx < b:
                cv.rect(xx, yc - 0.08, xx + 3, yc + 0.08, C["white"])
                xx += 6
        straight_road(cv, -300, yc - LANE - 2.5, center="dashed")
        straight_road(cv, yc + LANE + 2.5, 400, center="dashed")
        cv.rect(-LANE, yc - LANE - 2.5, LANE, yc + LANE + 2.5, C["road"])
        zebra(cv, yz)
        scenery(cv, ey - 50, ey + 70, skip=((yc - 12, yc + 12),))
        jx, jy, jh = pose(jeep, t)
        vehicle(cv, jx, jy, jh, "jeepney", (40, 140, 200), braking=jeep.braking(t), blink="right" if 1.0 <= t < 5.0 else None, t=t)
        if 5.4 <= t < 9.0:                      # passenger steps down to the sidewalk
            u = smooth((t - 5.4) / 2.5)
            person(cv, lerp(jx + 1.3, LANE + 1.6, u), jy - 2.0, color=(230, 150, 60))
        for k in range(3):                      # pedestrians wait, then cross right to left
            u = smooth((t - 5.5 - 0.3 * k) / 4.3)
            person(cv, lerp(LANE + 1.4 + 0.6 * k, -LANE - 1.6, u), yz + (k - 1) * 0.8, color=[(230, 120, 40), (90, 170, 90), (180, 90, 160)][k])
        mx = 11.0 * (6.5 - t)                   # motorcycle from the right (westbound)
        motorcycle(cv, mx, yc + LANE / 2, -math.pi / 2, rider=(230, 200, 40))
        vehicle(cv, 9.7 * (t - 9.0), yc - LANE / 2, math.pi / 2, "car", (150, 160, 175))
        you(cv, ego, t)
        if 2.5 <= t < 6.0:
            ring(cv, jx, jy, 4.2, t)
            cv.tag(jx + 4.5, jy - 2.0, "JEEPNEY STOPPING", side="r")
        if 2.5 <= t < 7.0:
            cv.tag(max(-30.0, min(30.0, mx)), yc + LANE + 4.0, "MOTORCYCLE")
        if 2.5 <= t < 9.5:
            cv.tag(LANE + 3.4, yz + 0.5, "PEDESTRIANS", color=(200, 120, 20), side="r")
        if 11.4 <= t < 13.5:
            cv.tag(LANE + 1.0, ey + 8.0, "PATH CLEAR", color=C["green"], side="r")
        img = cv.img
        if show_hud: hud(img, "SIM-040", "Multiple hazards at a barangay intersection", t, phases, caps, ego.kmh(t), ego.braking(t), None)
        return img
    return frame, dur, 3.6


def render(sim_id):
    frame, dur, scene_t = SCENES[sim_id]()
    OUT.mkdir(parents=True, exist_ok=True)
    mp4 = OUT / f"{sim_id}.mp4"
    cmd = ["ffmpeg", "-hide_banner", "-v", "error", "-y", "-f", "rawvideo", "-pix_fmt", "rgb24",
           "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-", "-c:v", "libx264", "-preset", "slow", "-crf", "20",
           "-pix_fmt", "yuv420p", "-movflags", "+faststart", str(mp4)]
    proc = subprocess.Popen(cmd, stdin=subprocess.PIPE)
    n = int(dur * FPS)
    hits = {}
    for i in range(n):
        FOOTPRINTS.clear()
        img = frame(i / FPS).resize((W, H), Image.LANCZOS)
        fp = list(FOOTPRINTS)
        for a in range(len(fp)):
            for b in range(a + 1, len(fp)):
                if overlaps(fp[a][1], fp[b][1]):
                    hits.setdefault((fp[a][0], fp[b][0]), []).append(round(i / FPS, 2))
        proc.stdin.write(img.tobytes())
        if abs(i / FPS - scene_t) < 0.5 / FPS:
            frame(i / FPS, show_hud=False).resize((W, H), Image.LANCZOS).save(OUT / f"{sim_id}_scene.webp", quality=90)
    proc.stdin.close()
    if proc.wait() != 0:
        raise SystemExit(f"ffmpeg failed for {sim_id}")
    print(f"{sim_id}: {mp4.relative_to(ROOT)} ({n} frames)")
    for (a, b), ts in hits.items():
        print(f"    COLLISION {a} x {b}: t={ts[0]}..{ts[-1]} ({len(ts)} frames)")
    return not hits


KOTLIN = ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model/DiagramDemonstrations.kt"


def kstr(s_):
    return '"' + s_.replace("\\", "\\\\").replace('"', '\\"').replace("$", "\\$") + '"'


def emit_kotlin():
    """Write DiagramDemonstrations.kt: per scenario, the video's own step captions and timings."""
    import re
    src = (ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model/Sim40Scenarios.kt").read_text(encoding="utf-8")
    num = {sid: int(n) for n, sid in re.findall(r'scenarioNumber = (\d+),\s*simId = "(SIM-\d{3})"', src)}
    entries = []
    for sid in sorted(SCENES, key=lambda k: num.get(k, 999)):
        if sid not in num:
            raise SystemExit(f"{sid} is not a scenario in Sim40Scenarios.kt")
        frame, dur, _ = SCENES[sid]()
        frame(0.0)
        info = dict(LAST_HUD)
        starts = [ts for ts, _ in info["phases"]]
        ends = starts[1:] + [dur]
        steps = ",\n".join(
            f"                Step({i + 1}, {kstr(STEPS[i])}, {kstr(info['captions'][i])}, {int(a * 1000)}L, {int(b * 1000)}L)"
            for i, (a, b) in enumerate(zip(starts, ends)))
        entries.append(f"        Entry(\n            scenarioNumber = {num[sid]},\n            simId = {kstr(sid)},\n"
                       f"            title = {kstr(info['title'])},\n            durationMs = {int(dur * 1000)}L,\n"
                       f"            steps = listOf(\n{steps}\n            )\n        )")
    body = ",\n".join(entries)
    KOTLIN.write_text(f"""package com.example.gamifiedroadsafetyawareness.model

// GENERATED by tools/simulation_40/diagram_video.py --emit-kotlin. Do not edit by hand: change the scene
// script and re-run, so these captions and timings always match the rendered videos.

/**
 * Bird's-eye instructional animations (teaching diagrams, not photorealistic footage) for simulation
 * questions that have no recorded demonstration. Each video is demonstrations/scenario_NN.mp4 in the
 * demo_videos asset pack and its scene image is scenarios/scenario_NN.webp. Steps are the video's own
 * on-screen steps (Situation, Hazard, Correct action, Safe outcome) with their start and end times.
 */
object DiagramDemonstrations {{
    data class Step(val number: Int, val titleEn: String, val captionEn: String, val startMs: Long, val endMs: Long)

    data class Entry(val scenarioNumber: Int, val simId: String, val title: String, val durationMs: Long, val steps: List<Step>)

    val all: Map<Int, Entry> = listOf(
{body}
    ).associateBy {{ it.scenarioNumber }}
}}
""", encoding="utf-8")
    print(f"wrote {KOTLIN.relative_to(ROOT)} ({len(entries)} scenarios)")


def install():
    """Copy rendered videos and scene images into the app under each scenario's own number."""
    import re
    import shutil
    src = (ROOT / "app/src/main/java/com/example/gamifiedroadsafetyawareness/model/Sim40Scenarios.kt").read_text(encoding="utf-8")
    num = {sid: int(n) for n, sid in re.findall(r'scenarioNumber = (\d+),\s*simId = "(SIM-\d{3})"', src)}
    for sid in sorted(SCENES):
        n = num[sid]
        shutil.copyfile(OUT / f"{sid}.mp4", ROOT / f"demo_videos/src/main/assets/demonstrations/scenario_{n:02d}.mp4")
        shutil.copyfile(OUT / f"{sid}_scene.webp", ROOT / f"app/src/main/assets/scenarios/scenario_{n:02d}.webp")
        print(f"{sid} -> scenario_{n:02d}")


if __name__ == "__main__":
    if "--list" in sys.argv:
        print(" ".join(sorted(SCENES)))
    elif "--emit-kotlin" in sys.argv:
        emit_kotlin()
    elif "--install" in sys.argv:
        install()
    else:
        for s in sys.argv[1:]:
            render(s)
