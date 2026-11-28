#!/usr/bin/env python3
"""v5: ассеты и датапак для новых блоков/предметов/структур. Запуск из корня репозитория: python3 tools/gen_v5.py"""
import json, math, os, random
from PIL import Image

ROOT = os.path.join('src', 'main', 'resources')
A = os.path.join(ROOT, 'assets', 'frontiermilitary')
D = os.path.join(ROOT, 'data', 'frontiermilitary')
M = 'frontiermilitary'


def wj(path, obj):
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w', encoding='utf-8') as f:
        json.dump(obj, f, ensure_ascii=False, indent=2)
        f.write('\n')


# ---------------------------------------------------------------- текстуры
rnd = random.Random(5)


def clamp(v):
    return max(0, min(255, int(v)))


def tint(c, k):
    return tuple(clamp(v * k) for v in c)


def noisy(c, amt=10):
    d = rnd.randint(-amt, amt)
    return tuple(clamp(v + d) for v in c)


def save(name, im, kind='block'):
    p = os.path.join(A, 'textures', kind, name + '.png')
    os.makedirs(os.path.dirname(p), exist_ok=True)
    im.save(p)


def img(fn):
    im = Image.new('RGBA', (16, 16))
    px = im.load()
    for x in range(16):
        for y in range(16):
            px[x, y] = tuple(fn(x, y)) + ((255,) if len(fn(x, y)) == 3 else ())
    return im


def corrugated():
    base = (138, 146, 152)
    shades = [0.72, 0.95, 1.15, 0.95]
    def f(x, y):
        c = tint(base, shades[x % 4])
        if (x % 8 in (1, 6)) and y in (1, 14):
            c = (60, 62, 66)
        if y in (0, 15):
            c = tint(base, 0.6)
        return noisy(c, 5)
    return img(f)


def hazard():
    def f(x, y):
        yellow = (232, 186, 24); black = (28, 28, 30)
        c = yellow if ((x + y) // 4) % 2 == 0 else black
        if x in (0, 15) or y in (0, 15):
            c = tint(c, 0.7)
        return noisy(c, 6)
    return img(f)


def tiles():
    def f(x, y):
        c = (104, 108, 112)
        if x % 8 == 0 or y % 8 == 0:
            c = (62, 64, 68)
        elif x % 8 == 1 or y % 8 == 1:
            c = (128, 132, 136)
        return noisy(c, 6)
    return img(f)


def container_side(col):
    def f(x, y):
        c = tint(col, (0.8, 1.0, 1.15, 1.0)[x % 4])
        if y in (0, 1, 14, 15):
            c = tint(col, 0.55)
        if x in (7, 8) and 1 < y < 14:
            c = tint(col, 0.45)       # шов дверей
        if x in (5, 10) and 5 < y < 10:
            c = (190, 190, 195)       # запоры
        return noisy(c, 4)
    return img(f)


def container_end(col):
    def f(x, y):
        c = tint(col, 0.9)
        if x in (0, 1, 14, 15) or y in (0, 1, 14, 15):
            c = tint(col, 0.55)
        if abs(x - y) <= 1 or abs(x + y - 15) <= 1:
            c = tint(col, 0.7)
        return noisy(c, 4)
    return img(f)


def locker_front():
    def f(x, y):
        c = (112, 122, 128)
        if x in (0, 15) or y in (0, 15):
            c = (70, 76, 82)
        if x == 8 and 0 < y < 15:
            c = (70, 76, 82)
        if 2 <= y <= 5 and x in (2, 3, 4, 5, 10, 11, 12, 13) and y % 2 == 0:
            c = (50, 54, 58)
        if y in (8, 9) and x in (6, 10):
            c = (210, 210, 215)
        return noisy(c, 4)
    return img(f)


def locker_side():
    def f(x, y):
        c = (100, 108, 114)
        if x in (0, 15) or y in (0, 15):
            c = (66, 72, 78)
        return noisy(c, 4)
    return img(f)


def cot_canvas():
    def f(x, y):
        c = (92, 108, 70)
        if (x + y) % 2 == 0:
            c = tint(c, 0.92)
        return noisy(c, 4)
    return img(f)


def cot_frame():
    return img(lambda x, y: noisy((70, 58, 46), 6))


def wb_top():
    def f(x, y):
        c = (150, 108, 62)
        if y % 4 == 0:
            c = tint(c, 0.75)
        if 2 <= x <= 5 and 2 <= y <= 13:
            c = (88, 92, 98)             # стальная плита
            if x in (2, 5) and y in (2, 13):
                c = (190, 190, 195)
        if x in (0, 15) or y in (0, 15):
            c = tint(c, 0.7)
        return noisy(c, 5)
    return img(f)


def wb_side():
    def f(x, y):
        c = (112, 80, 46)
        if y % 5 == 0:
            c = tint(c, 0.75)
        if y < 3:
            c = (70, 74, 80)
        return noisy(c, 5)
    return img(f)


def coil():
    def f(x, y):
        c = (150, 156, 164)
        if (x + y) % 5 == 0:
            c = (205, 210, 218)
        if (x * 3 + y) % 7 == 0:
            c = (96, 100, 108)
        return noisy(c, 6)
    return img(f)


def flask(full):
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    px = im.load()
    body = (96, 112, 70)
    for y in range(4, 15):
        for x in range(4, 12):
            edge = x in (4, 11) or y in (4, 14)
            px[x, y] = tint(body, 0.7 if edge else (1.1 if x < 6 else 1.0)) + (255,)
    for x in range(6, 10):
        for y in range(1, 4):
            px[x, y] = (150, 150, 158, 255)
    px[6, 0] = px[9, 0] = (110, 110, 118, 255)
    for x in range(6, 10):
        px[x, 0] = (110, 110, 118, 255)
    for x in range(5, 11):
        px[x, 7] = (60, 70, 45, 255)
    if full:
        for y in range(9, 14):
            for x in range(5, 11):
                px[x, y] = (60, 120, 220, 255) if (x + y) % 5 else (110, 165, 245, 255)
    else:
        for y in range(9, 14):
            for x in range(5, 11):
                px[x, y] = (40, 48, 34, 255)
    return im


save('corrugated_metal', corrugated())
save('hazard_stripes', hazard())
save('military_tiles', tiles())
save('cargo_container_side', container_side((66, 104, 72)))
save('cargo_container_end', container_end((66, 104, 72)))
save('cargo_container_red_side', container_side((160, 62, 44)))
save('cargo_container_red_end', container_end((160, 62, 44)))
save('metal_locker_front', locker_front())
save('metal_locker_side', locker_side())
save('field_cot_canvas', cot_canvas())
save('field_cot_frame', cot_frame())
save('armory_workbench_top', wb_top())
save('armory_workbench_side', wb_side())
save('razor_coil', coil())
save('empty_flask', flask(False), 'item')
save('water_flask', flask(True), 'item')

# ---------------------------------------------------------------- модели
def uvs(frm, to):
    x1, y1, z1 = frm; x2, y2, z2 = to
    return {'north': [x1, 16 - y2, x2, 16 - y1], 'south': [x1, 16 - y2, x2, 16 - y1],
            'east': [z1, 16 - y2, z2, 16 - y1], 'west': [z1, 16 - y2, z2, 16 - y1],
            'up': [x1, z1, x2, z2], 'down': [x1, z1, x2, z2]}


def box(frm, to, tex, rot=None):
    """tex — строка (одна текстура на все грани) или словарь грань->текстура. UV задаются явно (как у ванили по умолчанию)."""
    u = uvs(frm, to)
    texes = tex if isinstance(tex, dict) else {f: tex for f in u}
    e = {'from': frm, 'to': to, 'faces': {f: {'uv': [round(v, 3) for v in u[f]], 'texture': texes[f]} for f in u}}
    if rot:
        e['rotation'] = rot
    return e


def facing_state(name):
    return {'variants': {'facing=north': {'model': f'{M}:block/{name}'},
                         'facing=east': {'model': f'{M}:block/{name}', 'y': 90},
                         'facing=south': {'model': f'{M}:block/{name}', 'y': 180},
                         'facing=west': {'model': f'{M}:block/{name}', 'y': 270}}}


def block_item(name):
    wj(f'{A}/models/item/{name}.json', {'parent': f'{M}:block/{name}'})


def single_state(name):
    wj(f'{A}/blockstates/{name}.json', {'variants': {'': {'model': f'{M}:block/{name}'}}})


# --- простые кубы
for n in ('corrugated_metal', 'hazard_stripes', 'military_tiles'):
    wj(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': f'{M}:block/{n}'}})
    single_state(n); block_item(n)
for n in ('cargo_container', 'cargo_container_red'):
    wj(f'{A}/models/block/{n}.json', {'parent': 'minecraft:block/cube_column',
                                       'textures': {'end': f'{M}:block/{n}_end', 'side': f'{M}:block/{n}_side'}})
    single_state(n); block_item(n)

# --- стул (обычное дерево — ванильная текстура)
t = '#t'
wj(f'{A}/models/block/wooden_chair.json', {
    'parent': 'minecraft:block/block',
    'textures': {'t': 'minecraft:block/oak_planks', 'particle': 'minecraft:block/oak_planks'},
    'elements': [
        box([3, 0, 3], [5, 7, 5], t), box([11, 0, 3], [13, 7, 5], t),
        box([3, 0, 11], [5, 7, 13], t), box([11, 0, 11], [13, 7, 13], t),
        box([3, 7, 3], [13, 9, 13], t),
        box([3, 9, 11], [5, 16, 13], t), box([11, 9, 11], [13, 16, 13], t),
        box([5, 11, 11], [11, 15, 12.5], t),
        box([5, 9.5, 3.5], [11, 10, 4.5], t) if False else box([5, 12, 11.2], [11, 13, 12.8], t),
    ]})
wj(f'{A}/blockstates/wooden_chair.json', facing_state('wooden_chair'))
block_item('wooden_chair')

# --- верстак
wj(f'{A}/models/block/armory_workbench.json', {
    'parent': 'minecraft:block/block',
    'textures': {'top': f'{M}:block/armory_workbench_top', 'side': f'{M}:block/armory_workbench_side',
                 'particle': f'{M}:block/armory_workbench_side'},
    'elements': [
        box([0, 13, 0], [16, 16, 16], {'up': '#top', 'down': '#side', 'north': '#side', 'south': '#side', 'east': '#side', 'west': '#side'}),
        box([1, 0, 1], [4, 13, 4], '#side'), box([12, 0, 1], [15, 13, 4], '#side'),
        box([1, 0, 12], [4, 13, 15], '#side'), box([12, 0, 12], [15, 13, 15], '#side'),
        box([4, 5, 2], [12, 7, 3.5], '#side'), box([4, 5, 12.5], [12, 7, 14], '#side'),
        box([4, 9, 2], [12, 11, 3], '#side') if False else box([2, 9, 6], [3, 13, 10], '#top'),
    ]})
wj(f'{A}/blockstates/armory_workbench.json', facing_state('armory_workbench'))
block_item('armory_workbench')

# --- шкафчик
wj(f'{A}/models/block/metal_locker.json', {
    'parent': 'minecraft:block/block',
    'textures': {'front': f'{M}:block/metal_locker_front', 'side': f'{M}:block/metal_locker_side', 'particle': f'{M}:block/metal_locker_side'},
    'elements': [box([2, 0, 2], [14, 16, 14], {'north': '#front', 'south': '#side', 'east': '#side', 'west': '#side', 'up': '#side', 'down': '#side'})]})
wj(f'{A}/blockstates/metal_locker.json', facing_state('metal_locker'))
block_item('metal_locker')

# --- раскладушка
wj(f'{A}/models/block/field_cot.json', {
    'parent': 'minecraft:block/block',
    'textures': {'c': f'{M}:block/field_cot_canvas', 'f': f'{M}:block/field_cot_frame', 'p': 'minecraft:block/white_wool',
                 'particle': f'{M}:block/field_cot_canvas'},
    'elements': [
        box([3, 5, 0], [13, 6, 16], '#c'),
        box([2, 4, 0], [3, 6, 16], '#f'), box([13, 4, 0], [14, 6, 16], '#f'),
        box([2, 0, 1], [3, 4, 2], '#f'), box([13, 0, 1], [14, 4, 2], '#f'),
        box([2, 0, 14], [3, 4, 15], '#f'), box([13, 0, 14], [14, 4, 15], '#f'),
        box([3, 2, 7], [13, 3, 8], '#f'),
        box([4, 6, 1], [12, 7.5, 5], '#p'),
    ]})
wj(f'{A}/blockstates/field_cot.json', facing_state('field_cot'))
block_item('field_cot')

# --- объёмная колючая проволока (концертина вдоль Z)
T = '#t'
els = []
R = 5.08
cy = 5.5
for z in (1.0, 4.0, 7.0, 10.0, 13.0, 15.0):
    th = 0.8
    els.append(box([5.9, cy + R - th / 2 - 0.0, z - 0.4], [10.1, cy + R + th / 2, z + 0.4], T))      # верх
    els.append(box([5.9, cy - R - th / 2, z - 0.4], [10.1, cy - R + th / 2, z + 0.4], T))            # низ
    els.append(box([8 - R - th / 2, cy - 2.1, z - 0.4], [8 - R + th / 2, cy + 2.1, z + 0.4], T))     # лево
    els.append(box([8 + R - th / 2, cy - 2.1, z - 0.4], [8 + R + th / 2, cy + 2.1, z + 0.4], T))     # право
    dx = R * math.cos(math.radians(45)); dy = R * math.sin(math.radians(45))
    for (sx, sy, ang) in ((1, 1, -45), (-1, 1, 45), (-1, -1, -45), (1, -1, 45)):
        cx_ = 8 + sx * dx; cy_ = cy + sy * dy
        els.append(box([cx_ - 2.1, cy_ - 0.4, z - 0.4], [cx_ + 2.1, cy_ + 0.4, z + 0.4], T,
                       {'origin': [cx_, cy_, z], 'axis': 'z', 'angle': ang}))
    # шипы
    els.append(box([7.6, cy + R + 0.4, z - 0.25], [8.4, cy + R + 1.8, z + 0.25], T))
    els.append(box([8 - R - 1.8, cy - 0.4, z - 0.25], [8 - R - 0.4, cy + 0.4, z + 0.25], T))
    els.append(box([8 + R + 0.4, cy - 0.4, z - 0.25], [8 + R + 1.8, cy + 0.4, z + 0.25], T))
for (x, y) in ((8, cy + R), (8, cy - R), (8 - R, cy), (8 + R, cy)):
    els.append(box([x - 0.3, y - 0.3, 0], [x + 0.3, y + 0.3, 16], T))
wj(f'{A}/models/block/razor_wire.json', {
    'parent': 'minecraft:block/block', 'render_type': 'minecraft:cutout',
    'textures': {'t': f'{M}:block/razor_coil', 'particle': f'{M}:block/razor_coil'}, 'elements': els})
wj(f'{A}/blockstates/razor_wire.json', {'variants': {
    'axis=z': {'model': f'{M}:block/razor_wire'},
    'axis=x': {'model': f'{M}:block/razor_wire', 'y': 90}}})
wj(f'{A}/models/item/razor_wire.json', {'parent': f'{M}:block/razor_wire'})

# --- предметы-фляги
for n in ('empty_flask', 'water_flask'):
    wj(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': f'{M}:item/{n}'}})

# ---------------------------------------------------------------- лут-таблицы блоков
new_blocks = ['armory_workbench', 'wooden_chair', 'corrugated_metal', 'hazard_stripes', 'military_tiles',
              'cargo_container', 'cargo_container_red', 'metal_locker', 'field_cot']
for n in new_blocks:
    wj(f'{D}/loot_tables/blocks/{n}.json', {'type': 'minecraft:block', 'pools': [{
        'rolls': 1.0, 'bonus_rolls': 0.0,
        'entries': [{'type': 'minecraft:item', 'name': f'{M}:{n}'}],
        'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})

# ---------------------------------------------------------------- лут-таблицы сундуков
def entry(item, w, lo=1, hi=1):
    e = {'type': 'minecraft:item', 'name': item, 'weight': w}
    if hi > 1:
        e['functions'] = [{'function': 'minecraft:set_count', 'count': {'min': lo, 'max': hi}}]
    return e


def chest(name, rolls, entries):
    wj(f'{D}/loot_tables/chests/{name}.json', {'type': 'minecraft:chest', 'pools': [
        {'rolls': {'min': rolls[0], 'max': rolls[1]}, 'entries': entries}]})


f = lambda s: f'{M}:{s}'
chest('armory', (4, 7), [
    entry(f('pistol_ammo'), 14, 4, 16), entry(f('rifle_ammo'), 12, 4, 14), entry(f('shotgun_shells'), 8, 2, 8),
    entry(f('sniper_ammo'), 6, 2, 6), entry(f('pulse_sidearm'), 4), entry(f('ak74'), 3), entry(f('shotgun'), 3),
    entry(f('sniper'), 2), entry(f('combat_helmet'), 4), entry(f('plate_carrier'), 3), entry(f('combat_trousers'), 4),
    entry(f('combat_boots'), 4), entry(f('medkit'), 8, 1, 2), entry('minecraft:iron_nugget', 10, 4, 12),
    entry('minecraft:gunpowder', 10, 2, 8), entry(f('fuel_canister'), 3)])
chest('supply', (4, 7), [
    entry(f('field_ration'), 14, 2, 6), entry(f('water_flask'), 8), entry(f('empty_flask'), 6),
    entry(f('reinforced_fiber'), 8, 1, 4), entry(f('medkit'), 6), entry(f('fuel_canister'), 6),
    entry(f('empty_canister'), 6), entry('minecraft:iron_nugget', 10, 3, 10), entry('minecraft:gunpowder', 8, 1, 5),
    entry('minecraft:string', 8, 2, 6), entry('minecraft:paper', 6, 2, 6), entry('minecraft:bread', 8, 1, 4),
    entry('minecraft:cooked_beef', 6, 1, 3), entry('minecraft:copper_ingot', 5, 1, 4), entry('minecraft:iron_ingot', 5, 1, 3)])
chest('medical', (3, 6), [
    entry(f('medkit'), 20, 1, 3), entry(f('reinforced_fiber'), 8, 1, 3), entry(f('water_flask'), 6),
    entry('minecraft:paper', 8, 2, 6), entry('minecraft:string', 8, 2, 6), entry(f('field_ration'), 5, 1, 3),
    entry('minecraft:glistering_melon_slice', 5, 1, 3), entry('minecraft:golden_apple', 1)])
chest('barracks', (2, 5), [
    entry(f('field_ration'), 12, 1, 4), entry(f('water_flask'), 8), entry(f('pistol_ammo'), 8, 2, 10),
    entry(f('combat_boots'), 3), entry(f('combat_helmet'), 3), entry(f('plate_carrier'), 2),
    entry('minecraft:bread', 8, 1, 3), entry('minecraft:white_wool', 5, 1, 3), entry(f('medkit'), 3),
    entry(f('ghillie_hood'), 1), entry('minecraft:iron_nugget', 6, 2, 8)])

# ---------------------------------------------------------------- рецепты
def shaped(name, pattern, key, result, count=1, cat='misc'):
    wj(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': cat, 'pattern': pattern,
                                     'key': key, 'result': {'item': result, 'count': count}})


def shapeless(name, ings, result, count=1, cat='misc'):
    wj(f'{D}/recipes/{name}.json', {'type': 'minecraft:crafting_shapeless', 'category': cat,
                                     'ingredients': ings, 'result': {'item': result, 'count': count}})


def workbench(name, ings, result, count=1):
    """ings: список (предмет, количество)"""
    lst = []
    for it, n in ings:
        lst += [{'item': it}] * n
    wj(f'{D}/recipes/{name}.json', {'type': f'{M}:workbench', 'category': 'misc', 'ingredients': lst,
                                     'result': {'item': result, 'count': count}})


I = lambda s: {'item': s}
shaped('armory_workbench', ['III', 'PTP', 'P P'], {'I': I('minecraft:iron_ingot'), 'P': {'tag': 'minecraft:planks'},
                                                    'T': I('minecraft:crafting_table')}, f('armory_workbench'))
shaped('wooden_chair', ['S  ', 'SPP', 'S S'], {'S': I('minecraft:stick'), 'P': {'tag': 'minecraft:planks'}}, f('wooden_chair'), 2)
shaped('corrugated_metal', ['II', 'II'], {'I': I('minecraft:iron_ingot')}, f('corrugated_metal'), 6)
shapeless('hazard_stripes', [I(f('corrugated_metal'))] * 4 + [I('minecraft:yellow_dye'), I('minecraft:black_dye')], f('hazard_stripes'), 4)
shaped('military_tiles', ['SS', 'SS'], {'S': I('minecraft:polished_andesite')}, f('military_tiles'), 4)
shaped('cargo_container', ['CCC', 'CDC', 'CCC'], {'C': I(f('corrugated_metal')), 'D': I('minecraft:green_dye')}, f('cargo_container'), 2)
shaped('cargo_container_red', ['CCC', 'CDC', 'CCC'], {'C': I(f('corrugated_metal')), 'D': I('minecraft:red_dye')}, f('cargo_container_red'), 2)
shaped('metal_locker', ['III', 'I I', 'III'], {'I': I('minecraft:iron_ingot')}, f('metal_locker'))
shaped('field_cot', ['WWW', 'S S'], {'W': {'tag': 'minecraft:wool'}, 'S': I('minecraft:stick')}, f('field_cot'))

# верстак оружейника
workbench('pistol_ammo', [('minecraft:iron_nugget', 2), ('minecraft:gunpowder', 1)], f('pistol_ammo'), 8)
workbench('rifle_ammo', [('minecraft:iron_nugget', 3), ('minecraft:gunpowder', 2), ('minecraft:copper_ingot', 1)], f('rifle_ammo'), 8)
workbench('sniper_ammo', [('minecraft:iron_ingot', 1), ('minecraft:gunpowder', 2), ('minecraft:gold_nugget', 1)], f('sniper_ammo'), 4)
workbench('shotgun_shells', [('minecraft:iron_nugget', 3), ('minecraft:gunpowder', 2), ('minecraft:paper', 1)], f('shotgun_shells'), 6)
workbench('medkit', [('minecraft:string', 3), ('minecraft:paper', 2), ('minecraft:white_wool', 1), (f('water_flask'), 1)], f('medkit'), 1)
workbench('empty_flask', [('minecraft:iron_ingot', 1), ('minecraft:leather', 1)], f('empty_flask'), 1)
workbench('field_ration', [('minecraft:bread', 2), ('minecraft:cooked_beef', 1), ('minecraft:paper', 1)], f('field_ration'), 3)
workbench('reinforced_fiber_bench', [('minecraft:string', 4), ('minecraft:iron_nugget', 1)], f('reinforced_fiber'), 3)

# ---------------------------------------------------------------- теги
def add_tag(path, values):
    cur = {'replace': False, 'values': []}
    if os.path.exists(path):
        cur = json.load(open(path, encoding='utf-8'))
    for v in values:
        if v not in cur['values']:
            cur['values'].append(v)
    wj(path, cur)


add_tag(f'{ROOT}/data/minecraft/tags/blocks/mineable/pickaxe.json',
        [f(n) for n in ('corrugated_metal', 'hazard_stripes', 'military_tiles', 'cargo_container', 'cargo_container_red', 'metal_locker')])
add_tag(f'{ROOT}/data/minecraft/tags/blocks/mineable/axe.json', [f(n) for n in ('armory_workbench', 'wooden_chair', 'field_cot')])

# ---------------------------------------------------------------- генерация структур
BIOMES = ['#minecraft:is_forest', '#minecraft:is_taiga', '#minecraft:is_hill', '#minecraft:is_badlands', '#minecraft:is_savanna',
          'minecraft:plains', 'minecraft:sunflower_plains', 'minecraft:snowy_plains', 'minecraft:desert', 'minecraft:meadow',
          'minecraft:swamp', 'minecraft:snowy_taiga', 'minecraft:windswept_savanna', 'minecraft:grove']
wj(f'{D}/tags/worldgen/biome/has_military.json', {'replace': False, 'values': BIOMES})
wj(f'{D}/tags/worldgen/biome/has_military_base.json', {'replace': False, 'values': [b for b in BIOMES if 'is_hill' not in b and 'swamp' not in b]})


def structure(name, kind, tag):
    wj(f'{D}/worldgen/structure/{name}.json', {
        'type': f'{M}:fm_structure', 'biomes': f'#{M}:{tag}', 'step': 'surface_structures',
        'terrain_adaptation': 'none', 'spawn_overrides': {}, 'kind': kind})


structure('small_base', 0, 'has_military')
structure('bunker', 1, 'has_military')
structure('military_base', 2, 'has_military_base')


def sset(name, struct, spacing, sep, salt, excl=None):
    pl = {'type': 'minecraft:random_spread', 'spacing': spacing, 'separation': sep, 'salt': salt}
    if excl:
        pl['exclusion_zone'] = {'other_set': f'{M}:{excl[0]}', 'chunk_count': excl[1]}
    wj(f'{D}/worldgen/structure_set/{name}.json', {'structures': [{'structure': f'{M}:{struct}', 'weight': 1}], 'placement': pl})


sset('military_bases', 'military_base', 42, 14, 1340915571)
sset('small_bases', 'small_base', 26, 9, 1340915572, ('military_bases', 6))
sset('bunkers', 'bunker', 22, 8, 1340915573, ('military_bases', 6))
print('ok')
