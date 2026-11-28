"""Рендер превью воксельного дампа (Dump.java): изометрия + вид сверху. python3 render.py dump.txt out_prefix [scale]"""
import sys
from PIL import Image, ImageDraw

COL = [
    ('bunker_concrete', (128, 128, 132)), ('camo_concrete', (84, 104, 70)), ('steel_hull_plate', (92, 98, 106)),
    ('corrugated', (150, 156, 160)), ('hazard', (230, 190, 30)), ('military_tiles', (112, 116, 120)),
    ('armored_glass', (150, 200, 230)), ('steel_grating', (70, 74, 80)), ('sandbag', (176, 152, 104)),
    ('hesco', (140, 120, 80)), ('camo_net', (60, 90, 50)), ('ammo_crate', (70, 100, 60)), ('supply_crate', (150, 110, 60)),
    ('fuel_drum', (50, 120, 60)), ('watch_post_lamp', (255, 240, 120)), ('tank_trap', (110, 90, 70)),
    ('metal_fence', (170, 170, 175)), ('security_bars', (150, 150, 155)), ('concrete_barrier', (160, 160, 160)),
    ('power_cable', (30, 30, 30)), ('cargo_container_red', (170, 60, 40)), ('cargo_container', (70, 110, 70)),
    ('razor_wire', (200, 200, 210)), ('field_generator', (60, 130, 70)), ('floodlight', (220, 220, 180)),
    ('radio_station', (80, 120, 80)), ('map_table', (140, 100, 60)), ('wooden_chair', (190, 150, 90)),
    ('armory_workbench', (160, 110, 60)), ('metal_locker', (100, 110, 120)), ('field_cot', (90, 120, 80)),
    ('warning_sign', (240, 210, 40)),
    ('gravel', (130, 126, 122)), ('cobblestone', (120, 120, 120)), ('andesite', (140, 140, 140)), ('packed_mud', (130, 100, 80)),
    ('minecraft:stone', (125, 125, 125)), ('dirt', (110, 80, 50)), ('gray_concrete', (60, 62, 64)),
    ('light_gray_concrete', (150, 150, 150)), ('black_concrete', (20, 20, 24)), ('white_concrete', (235, 235, 235)),
    ('yellow_concrete', (240, 190, 20)), ('red_concrete', (170, 40, 40)), ('green_concrete', (70, 100, 40)),
    ('spruce', (110, 80, 50)), ('dark_oak', (70, 50, 30)), ('ladder', (140, 110, 70)), ('door', (160, 160, 170)),
    ('stone_brick', (125, 125, 125)), ('iron_bars', (150, 150, 155)), ('chest', (150, 100, 40)), ('barrel', (120, 90, 50)),
    ('campfire', (255, 120, 20)), ('smoker', (100, 100, 100)), ('moss', (80, 120, 50)), ('tnt', (220, 50, 50)),
    ('wool', (200, 200, 200)), ('carpet', (240, 240, 240)), ('slab', (150, 150, 150)), ('lightning_rod', (190, 120, 80)),
    ('button', (140, 140, 140)), ('cauldron', (60, 60, 65)), ('trapdoor', (160, 160, 170)),
]

def color(name):
    for k, c in COL:
        if k in name:
            return c
    return (255, 0, 255)

def load(path):
    vox = {}
    for line in open(path):
        x, y, z, b = line.split(' ', 3)
        vox[(int(x), int(y), int(z))] = b.strip()
    return vox

def shade(c, f):
    return tuple(max(0, min(255, int(v * f))) for v in c)

def iso(vox, out, s=4, bounds=None):
    pts = list(vox.keys())
    if bounds:
        x0, x1, z0, z1, y0, y1 = bounds
        pts = [p for p in pts if x0 <= p[0] <= x1 and z0 <= p[2] <= z1 and y0 <= p[1] <= y1]
    vis = []
    for (x, y, z) in pts:
        if (x, y + 1, z) not in vox or (x + 1, y, z) not in vox or (x, y, z + 1) not in vox:
            vis.append((x, y, z))
    vis.sort(key=lambda p: (p[0] + p[2], p[1]))
    minx = min(p[0] for p in vis); minz = min(p[2] for p in vis); maxx = max(p[0] for p in vis); maxz = max(p[2] for p in vis)
    miny = min(p[1] for p in vis); maxy = max(p[1] for p in vis)
    H = int(((maxx - minx) + (maxz - minz)) * s / 2 + (maxy - miny + 4) * 0.9 * s + 2 * s)
    W = int((maxx - minx + maxz - minz + 4) * s)
    im = Image.new('RGB', (W, H), (150, 190, 230)); d = ImageDraw.Draw(im)
    ox = (maxz - minz + 2) * s
    h = 0.9 * s
    for (x, y, z) in vis:
        c = color(vox[(x, y, z)])
        sx = ox + ((x - minx) - (z - minz)) * s
        sy = (maxy - miny + 2) * h + ((x - minx) + (z - minz)) * s / 2 - (y - miny) * h
        top = [(sx, sy - h), (sx + s, sy - h + s / 2), (sx, sy - h + s), (sx - s, sy - h + s / 2)]
        left = [(sx - s, sy - h + s / 2), (sx, sy - h + s), (sx, sy + s), (sx - s, sy + s / 2)]
        right = [(sx, sy - h + s), (sx + s, sy - h + s / 2), (sx + s, sy + s / 2), (sx, sy + s)]
        if (x, y + 1, z) not in vox: d.polygon(top, fill=shade(c, 1.15))
        if (x, y, z + 1) not in vox: d.polygon(left, fill=shade(c, 0.8))
        if (x + 1, y, z) not in vox: d.polygon(right, fill=shade(c, 0.6))
    im.save(out)

def top(vox, out, s=8):
    xs = [p[0] for p in vox]; zs = [p[2] for p in vox]
    x0, x1, z0, z1 = min(xs), max(xs), min(zs), max(zs)
    best = {}
    for (x, y, z), b in vox.items():
        if (x, z) not in best or best[(x, z)][0] < y:
            best[(x, z)] = (y, b)
    im = Image.new('RGB', ((x1 - x0 + 1) * s, (z1 - z0 + 1) * s)); d = ImageDraw.Draw(im)
    for (x, z), (y, b) in best.items():
        d.rectangle([(x - x0) * s, (z - z0) * s, (x - x0 + 1) * s - 1, (z - z0 + 1) * s - 1], fill=shade(color(b), 0.7 + 0.012 * (y - 64)))
    im.save(out)

if __name__ == '__main__':
    v = load(sys.argv[1]); pre = sys.argv[2]; sc = int(sys.argv[3]) if len(sys.argv) > 3 else 4
    top(v, pre + '_top.png', max(2, sc * 2))
    iso(v, pre + '_iso.png', sc)
    unk = {b for b in v.values() if color(b) == (255, 0, 255)}
    print('unknown colors:', unk)
