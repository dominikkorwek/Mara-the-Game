"""
Generator grafiki pixel art dla Mara the Game.

Wszystko powstaje z kodu, z jednej palety (PALETTE), w rozdzielczości 16x16
(gra skaluje x3). Uruchomienie:

    py tools/art/generate_art.py <katalog_wyjsciowy>

Domyślnie zapisuje do src/main/resources/images (nadpisuje pliki o tych samych nazwach).
Każdy obrazek ma stałe ziarno losowości, więc wynik jest zawsze taki sam.
"""
import math
import os
import random
import sys

from PIL import Image

S = 16  # rozmiar kafelka w pikselach (przed skalowaniem w grze)

# ---------------------------------------------------------------- paleta
OUT = (34, 28, 46, 255)          # kontur
CLEAR = (0, 0, 0, 0)
WHITE = (244, 240, 228, 255)


def c(r, g, b):
    return (r, g, b, 255)


GRASS = [c(52, 108, 60), c(74, 140, 70), c(102, 172, 82), c(150, 204, 104)]
DIRT = [c(118, 80, 50), c(158, 112, 70), c(192, 148, 94), c(222, 186, 128)]
WATER = [c(36, 76, 148), c(52, 110, 188), c(86, 150, 220), c(196, 232, 255)]
SAND = [c(196, 168, 112), c(226, 204, 150)]
STONE = [c(68, 70, 86), c(110, 114, 132), c(150, 154, 170), c(194, 198, 210)]
WOOD = [c(78, 44, 30), c(120, 72, 42), c(158, 102, 58), c(198, 142, 84)]
GOLD = [c(146, 92, 22), c(220, 160, 40), c(250, 208, 80), c(255, 244, 182)]
RED = [c(118, 28, 42), c(198, 50, 60), c(238, 96, 96), c(255, 182, 172)]
BLUE = [c(30, 48, 128), c(60, 108, 218), c(110, 170, 255), c(212, 236, 255)]
PINK = [c(128, 48, 98), c(208, 88, 148), c(244, 150, 190), c(255, 216, 232)]
SLIME = [c(28, 92, 78), c(48, 164, 118), c(108, 216, 150), c(214, 255, 222)]
LEAF = [c(36, 86, 52), c(56, 120, 62), c(84, 158, 74), c(132, 196, 96)]
DRYLEAF = [c(110, 70, 30), c(168, 112, 40), c(212, 156, 58), c(240, 204, 110)]
FIRE = [c(150, 40, 20), c(232, 92, 30), c(255, 170, 50), c(255, 240, 160)]
STEEL = [c(70, 76, 94), c(140, 148, 166), c(196, 204, 218), c(240, 244, 250)]


# ---------------------------------------------------------------- narzędzia
def new(fill=CLEAR, w=S, h=S):
    return Image.new("RGBA", (w, h), fill)


def put(img, x, y, col):
    if 0 <= x < img.width and 0 <= y < img.height and col is not None:
        img.putpixel((x, y), col)


def draw_map(img, rows, colors, ox=0, oy=0):
    """Rysuje "obrazek z liter": każdy znak to kolor z `colors`, kropka/spacja = pomiń."""
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch in colors:
                put(img, ox + x, oy + y, colors[ch])


def outline(img, col=OUT):
    """Dorysowuje kontur wokół nieprzezroczystych pikseli (4-sąsiedztwo)."""
    src = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            if src.getpixel((x, y))[3] != 0:
                continue
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                nx, ny = x + dx, y + dy
                if 0 <= nx < img.width and 0 <= ny < img.height and src.getpixel((nx, ny))[3] != 0:
                    img.putpixel((x, y), col)
                    break
    return img


def speckle(img, rnd, colors_probs):
    for y in range(img.height):
        for x in range(img.width):
            r = rnd.random()
            acc = 0
            for col, p in colors_probs:
                acc += p
                if r < acc:
                    img.putpixel((x, y), col)
                    break


# ---------------------------------------------------------------- tekstury podłoża
def grass(seed, flowers=0):
    rnd = random.Random(seed)
    img = new(GRASS[1])
    speckle(img, rnd, [(GRASS[0], 0.03), (GRASS[2], 0.05)])
    for _ in range(3):  # kępki trawy
        x, y = rnd.randrange(1, 15), rnd.randrange(2, 15)
        put(img, x, y, GRASS[0])
        put(img, x - 1, y - 1, GRASS[2])
        put(img, x + 1, y - 1, GRASS[2])
        put(img, x, y - 1, GRASS[3])
    for _ in range(flowers):
        x, y = rnd.randrange(2, 14), rnd.randrange(2, 14)
        petal = rnd.choice([WHITE, PINK[2], GOLD[2]])
        for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
            put(img, x + dx, y + dy, petal)
        put(img, x, y, GOLD[1] if petal != GOLD[2] else RED[2])
    return img


def dirt(seed):
    rnd = random.Random(seed)
    img = new(DIRT[1])
    speckle(img, rnd, [(DIRT[0], 0.05), (DIRT[2], 0.07)])
    for _ in range(2):  # kamyczki
        x, y = rnd.randrange(1, 15), rnd.randrange(1, 14)
        put(img, x, y, DIRT[3])
        put(img, x, y + 1, DIRT[0])
    return img


def water(seed, sparkles=0):
    rnd = random.Random(seed)
    img = new(WATER[1])
    for _ in range(2):  # fale
        x, y = rnd.randrange(0, 13), rnd.randrange(1, 15)
        for i in range(3):
            put(img, x + i, y, WATER[2])
        put(img, x + 1, y - 1, WATER[2])
    for _ in range(sparkles):
        x, y = rnd.randrange(1, 15), rnd.randrange(1, 15)
        put(img, x, y, WATER[3])
        put(img, x + 1, y, WATER[2])
    return img


# ---------------------------------------------------------------- przejścia (brzegi)
W = 5                                                     # szerokość pasa brzegu
JITTER = [0, 0, 0, 1, 1, 0, 0, -1, -1, 0, 0, 1, 0, 0, 0, 0]  # 0 na końcach -> sąsiednie kafelki pasują


def border_mask(edges=(), inner=None):
    """True = materiał brzegu. edges: z 'T','B','L','R'; inner: narożnik wewnętrzny 'TL','TR','BL','BR'."""
    m = [[False] * S for _ in range(S)]
    for y in range(S):
        for x in range(S):
            b = False
            if 'T' in edges and y < W + JITTER[x]:
                b = True
            if 'B' in edges and y > S - 1 - W - JITTER[x]:
                b = True
            if 'L' in edges and x < W + JITTER[y]:
                b = True
            if 'R' in edges and x > S - 1 - W - JITTER[y]:
                b = True
            if inner:
                ix = x if 'L' in inner else S - 1 - x
                iy = y if 'T' in inner else S - 1 - y
                if ix < W and iy < W and ix + iy <= 2 * W - 3:
                    b = True
            m[y][x] = b
    # zaokrąglenie "łokcia" w narożnikach zewnętrznych
    for v, h in (('T', 'L'), ('T', 'R'), ('B', 'L'), ('B', 'R')):
        if v in edges and h in edges:
            x = W if h == 'L' else S - 1 - W
            y = W if v == 'T' else S - 1 - W
            m[y][x] = True
    return m


def transition(center, border, mask, center_edge=None, border_edge=None):
    """Składa kafelek z dwóch tekstur. Piksele na styku dostają kolory krawędzi."""
    img = center.copy()

    def is_b(x, y):
        return mask[min(max(y, 0), S - 1)][min(max(x, 0), S - 1)]

    for y in range(S):
        for x in range(S):
            near_other = any(is_b(x + dx, y + dy) != mask[y][x]
                             for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)))
            if mask[y][x]:
                img.putpixel((x, y), border_edge if (near_other and border_edge) else border.getpixel((x, y)))
            elif near_other and center_edge:
                img.putpixel((x, y), center_edge)
    return img


OUTER = {2: ('T', 'L'), 3: ('T',), 4: ('T', 'R'), 5: ('L',), 6: ('R',), 7: ('B', 'L'), 8: ('B',), 9: ('B', 'R')}


def water_tiles():
    out = {"Tiles/water00": water(100), "Tiles/water01": water(101, sparkles=4)}
    for i, edges in OUTER.items():
        out[f"Tiles/water{i:02d}"] = transition(water(100 + i), grass(200 + i), border_mask(edges),
                                                center_edge=WATER[2], border_edge=SAND[1])
    for i, corner in zip(range(10, 14), ('BR', 'BL', 'TR', 'TL')):
        out[f"Tiles/water{i:02d}"] = transition(water(100 + i), grass(200 + i), border_mask(inner=corner),
                                                center_edge=WATER[2], border_edge=SAND[1])
    return out


def road_tiles():
    out = {"Tiles/road00": dirt(300)}
    for i, edges in OUTER.items():
        out[f"Tiles/road{i - 1:02d}"] = transition(grass(310 + i), dirt(320 + i), border_mask(edges),
                                                   center_edge=GRASS[0])
    for i, corner in zip(range(9, 13), ('BR', 'BL', 'TR', 'TL')):
        out[f"Tiles/road{i:02d}"] = transition(grass(330 + i), dirt(340 + i), border_mask(inner=corner),
                                               center_edge=GRASS[0])
    return out


# ---------------------------------------------------------------- budowle i podłogi
def wall():
    rnd = random.Random(400)
    img = new(STONE[0])
    for row in range(4):
        y0 = row * 4
        off = 0 if row % 2 == 0 else 4
        for bx in range(-1, 3):
            x0 = bx * 8 + off
            shade = rnd.choice([STONE[1], STONE[1], STONE[2]])
            for y in range(y0, y0 + 3):
                for x in range(x0, x0 + 7):
                    put(img, x, y, shade)
            for x in range(x0, x0 + 7):          # górna krawędź jaśniejsza
                put(img, x, y0, STONE[3] if shade == STONE[2] else STONE[2])
    return img


def floor():
    rnd = random.Random(410)
    img = new(WOOD[2])
    for plank in range(4):
        y0 = plank * 4
        for x in range(S):
            put(img, x, y0 + 3, WOOD[1])
            if rnd.random() < 0.12:
                put(img, x, y0 + 1, WOOD[3])
        joint = rnd.randrange(2, 14)
        for y in range(y0, y0 + 3):
            put(img, joint, y, WOOD[1])
    return img


def table():
    img = floor()
    for y in range(3, 13):
        for x in range(1, 15):
            put(img, x, y, WOOD[2] if y > 3 else WOOD[3])
    for x in range(1, 15):
        put(img, x, 12, WOOD[0])
        put(img, x, 2, OUT)
        put(img, x, 13, OUT)
    for y in range(2, 14):
        put(img, 0, y, OUT)
        put(img, 15, y, OUT)
    for y in range(13, 16):                    # nogi
        put(img, 2, y, WOOD[0])
        put(img, 13, y, WOOD[0])
    put(img, 5, 6, WOOD[3]), put(img, 6, 6, WOOD[3]), put(img, 10, 9, WOOD[1])
    return img


def tree_sprite(leaf, seed, bg=None):
    rnd = random.Random(seed)
    img = new()
    # pień
    for y in range(11, 16):
        for x in range(6, 10):
            put(img, x, y, WOOD[1] if x < 9 else WOOD[0])
    put(img, 7, 12, WOOD[2])
    # korona - trzy nakładające się koła
    for cx, cy, r in ((8, 6, 6.2), (4.5, 8.5, 3.6), (11.5, 8.5, 3.6)):
        for y in range(S):
            for x in range(S):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    put(img, x, y, leaf[1])
    # cieniowanie: dół ciemniej, góra-lewo jaśniej
    for y in range(S):
        for x in range(S):
            if img.getpixel((x, y)) == leaf[1]:
                if y >= 10 or (x > 11 and y > 6):
                    put(img, x, y, leaf[0])
                elif (x - 6) ** 2 + (y - 4) ** 2 < 9:
                    put(img, x, y, leaf[2])
                elif rnd.random() < 0.12:
                    put(img, x, y, leaf[2])
    for x, y in ((5, 3), (6, 3), (5, 4)):
        put(img, x, y, leaf[3])
    outline(img)
    if bg is not None:
        base = bg.copy()
        base.alpha_composite(img)
        return base
    return img


def stump():
    img = new()
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        "................",
        ".....aaaaaa.....",
        "....abccccba....",
        "....abcbbcba....",
        "....abccccba....",
        "....addddddda...",
        "...addddddddd...",
        "................",
    ]
    draw_map(img, rows, {'a': WOOD[1], 'b': WOOD[2], 'c': WOOD[3], 'd': WOOD[0]})
    outline(img)
    return img


def hut():
    img = new()
    # dach
    for y in range(1, 8):
        half = y + 1
        for x in range(8 - half, 8 + half):
            put(img, x, y, RED[1] if (x + y) % 3 else RED[0])
        put(img, 8 - half, y, RED[2])
    # ściany
    for y in range(8, 15):
        for x in range(2, 14):
            put(img, x, y, WOOD[2] if (y % 2 == 0) else WOOD[1])
    # drzwi i okno
    for y in range(10, 15):
        for x in range(7, 10):
            put(img, x, y, WOOD[0])
    put(img, 9, 12, GOLD[2])
    for y in range(9, 12):
        for x in range(3, 6):
            put(img, x, y, BLUE[2] if (x, y) != (3, 9) else BLUE[3])
    for x in range(1, 15):
        put(img, x, 8, RED[0])
    outline(img)
    return img


def healing_fish():
    """Leczący kafelek: sama rybka na przezroczystym tle - pasuje na dowolne podłoże."""
    img = new()
    rows = [
        "................",
        "................",
        "................",
        "................",
        "......ddd.......",
        "....aaaaaa......",
        "..aabbbbbba..d..",
        "..abwebbbbbaddd.",
        "..abeebbbbbbadd.",
        "..acccccccbaddd.",
        "..aaccccccba.d..",
        "....aaaaaa......",
        ".......dd.......",
        "................",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': BLUE[1], 'b': BLUE[2], 'c': BLUE[3], 'd': PINK[1], 'w': WHITE, 'e': OUT})
    outline(img)
    return img


def trap():
    img = new()
    rows = [
        "................",
        "................",
        "................",
        "................",
        "................",
        "...a..a..a..a...",
        "..aba.aba.aba...",
        "..aba.aba.aba...",
        ".abbbabbbabbba..",
        ".cccccccccccccc.",
        ".cddddddddddddc.",
        ".cdeddeddeddedc.",
        ".cccccccccccccc.",
        "................",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': STEEL[3], 'b': STEEL[1], 'c': OUT, 'd': WOOD[1], 'e': WOOD[3]})
    return img


# ---------------------------------------------------------------- warianty drzew
PINE = [c(24, 66, 60), c(38, 98, 78), c(60, 132, 92), c(112, 176, 118)]
BLOSSOM = [c(150, 70, 110), c(212, 116, 156), c(244, 164, 192), c(255, 222, 232)]
LIME = [c(70, 108, 40), c(110, 152, 48), c(156, 192, 62), c(206, 226, 108)]


def on_grass(sprite):
    base = grass(1)  # ta sama trawa co grass00, więc kafelek nie odcina się od łąki
    base.alpha_composite(sprite)
    return base


def pine():
    """Świerk: trzy piętra gałęzi."""
    img = new()
    for y in range(12, 16):
        put(img, 7, y, WOOD[1]), put(img, 8, y, WOOD[0])
    for top, height, max_half in ((1, 5, 4), (4, 5, 5), (7, 6, 7)):
        for i in range(height):
            half = max(1, round(max_half * (i + 1) / height))
            for x in range(8 - half, 8 + half):
                col = PINE[1]
                if i == height - 1:
                    col = PINE[0]
                elif x < 7 and i >= 1:
                    col = PINE[2]
                put(img, x, top + i, col)
        put(img, 7, top + 1, PINE[3])
    outline(img)
    return img


def crown_tree(circles, leaf, trunk, seed):
    rnd = random.Random(seed)
    img = new()
    for y in range(9, 16):
        put(img, 6, y, trunk[0]), put(img, 7, y, trunk[0]), put(img, 8, y, trunk[0]), put(img, 9, y, trunk[1])
    for cx, cy, r in circles:
        for y in range(S):
            for x in range(S):
                if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                    put(img, x, y, leaf[1])
    for y in range(S):
        for x in range(S):
            if img.getpixel((x, y)) == leaf[1]:
                below = img.getpixel((x, min(y + 2, S - 1)))
                above = img.getpixel((x, max(y - 2, 0)))
                if below != leaf[1] or (x > 10 and rnd.random() < 0.4):
                    put(img, x, y, leaf[0])
                elif above[3] == 0 or rnd.random() < 0.14:
                    put(img, x, y, leaf[2])
    for x, y in ((5, 3), (6, 3), (5, 4)):
        if img.getpixel((x, y))[3]:
            put(img, x, y, leaf[3])
    outline(img)
    return img


def birch():
    """Brzoza: jasny pień z czarnymi prążkami i wysoka jasna korona."""
    img = crown_tree(((8, 5, 5.0), (6, 7.5, 4.2), (10, 7.5, 4.2)), LIME, (c(232, 232, 220), c(178, 180, 172)), 21)
    for x, y in ((6, 12), (7, 12), (8, 14), (9, 14)):
        put(img, x, y, OUT)
    return img


def apple_tree():
    img = crown_tree(((8, 6, 6.0), (4.5, 7.5, 3.8), (11.5, 7.5, 3.8)), LEAF, (WOOD[1], WOOD[0]), 31)
    for x, y in ((4, 7), (10, 4), (11, 9), (7, 9)):
        put(img, x, y, RED[1]), put(img, x + 1, y, RED[0]), put(img, x, y - 1, RED[2])
    return img


def blossom_tree():
    img = crown_tree(((8, 5.5, 5.4), (4.2, 7.8, 3.6), (11.8, 7.8, 3.6)), BLOSSOM, (WOOD[1], WOOD[0]), 41)
    for x, y in ((6, 7), (10, 5), (12, 8)):
        put(img, x, y, WHITE)
    return img


# ---------------------------------------------------------------- przedmioty
def coin():
    img = new()
    rows = [
        "................",
        "................",
        "................",
        "......aaaa......",
        ".....abbbba.....",
        "....abcbbbba....",
        "....abcbdbba....",
        "....abbbdbba....",
        "....abbbdbba....",
        "....abbbdbba....",
        "....abbbbbba....",
        ".....abbbba.....",
        "......aaaa......",
        "................",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': GOLD[0], 'b': GOLD[2], 'c': GOLD[3], 'd': GOLD[1]})
    outline(img)
    return img


def key():
    img = new()
    rows = [
        "................",
        "................",
        "...aaa..........",
        "..abbba.........",
        "..ab.ba.........",
        "..abbbaaaaaaaa..",
        "...aaabbbbbbbba.",
        "......aaaaaabaa.",
        "...........ab...",
        "...........aba..",
        "............a...",
        "................",
        "................",
        "................",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': GOLD[0], 'b': GOLD[2]})
    put(img, 4, 3, GOLD[3]), put(img, 7, 6, GOLD[3])
    outline(img)
    return img


HEART = [
    "................",
    "................",
    "................",
    "...aaa...aaa....",
    "..abbba.abbba...",
    "..abcbbabbbba...",
    "..abbbbbbbbba...",
    "..abbbbbbbbba...",
    "...abbbbbbba....",
    "....abbbbba.....",
    ".....abbba......",
    "......aba.......",
    ".......a........",
    "................",
    "................",
    "................",
]


def heart(half=False):
    img = new()
    draw_map(img, HEART, {'a': RED[0], 'b': RED[1], 'c': RED[3]})
    if half:  # prawa połowa pusta (szara)
        for y in range(S):
            for x in range(8, S):
                if img.getpixel((x, y))[3]:
                    put(img, x, y, STONE[0] if img.getpixel((x, y)) == RED[0] else STONE[1])
    else:
        put(img, 4, 6, RED[2])
    outline(img)
    return img


def mana():
    img = new()
    rows = [
        "................",
        "................",
        ".......a........",
        "......aba.......",
        ".....abcca......",
        ".....abcca......",
        "....abbccda.....",
        "....abbccda.....",
        "....abbcdda.....",
        "....abbcdda.....",
        ".....abdda......",
        ".....abdda......",
        "......ada.......",
        ".......a........",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': BLUE[0], 'b': BLUE[3], 'c': BLUE[2], 'd': BLUE[1]})
    outline(img)
    return img


def treat_item():
    """Kocie smaczki: okragle chrupki z odciskiem lapki."""
    img = new()
    CK = [c(122, 70, 34), c(176, 110, 52), c(220, 160, 84), c(246, 206, 130)]
    cx, cy = 7.5, 8.0
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - cx, y - cy)
            if d <= 6.2:
                put(img, x, y, CK[3] if d < 2.5 and x < cx else CK[2] if d < 5 else CK[1])
                if d > 5.3:
                    put(img, x, y, CK[0])
    for x, y in ((7, 8), (8, 8), (6, 9), (9, 9), (7, 9), (8, 9), (7, 10), (8, 10)):
        put(img, x, y, CK[0])                              # poduszka lapki
    for x, y in ((5, 6), (7, 5), (9, 5), (11, 6)):
        put(img, x, y, CK[0])                              # palce
    put(img, 5, 5, CK[3]); put(img, 4, 7, CK[3])
    outline(img)
    return img


def socks():
    img = new()
    rows = [
        "................",
        "..aaaa..........",
        "..bbbb...aaaa...",
        "..aaaa...bbbb...",
        "..bbbb...aaaa...",
        "..aaaa...bbbb...",
        "..aaaa...aaaa...",
        "..aaaa...aaaa...",
        "..aaaaa..aaaa...",
        "..aaaaaaaaaaaa..",
        "..caaaaaacaaaaa.",
        "...cccc..ccccc..",
        "................",
        "................",
        "................",
        "................",
    ]
    draw_map(img, rows, {'a': PINK[2], 'b': WHITE, 'c': PINK[1]})
    for y in range(1, 9):
        put(img, 2, y, PINK[3])
    outline(img)
    return img


def chest(opened=False):
    img = new()
    rows_closed = [
        "................",
        "................",
        "................",
        "...aaaaaaaaaa...",
        "..abbbbbbbbbba..",
        "..abccccccccba..",
        "..abbbbbbbbbba..",
        "..aaaaaddaaaaa..",
        "..abbbbdebbbba..",
        "..abccccccccba..",
        "..abccccccccba..",
        "..abccccccccba..",
        "..abbbbbbbbbba..",
        "..aaaaaaaaaaaa..",
        "................",
        "................",
    ]
    rows_open = [
        "................",
        "...aaaaaaaaaa...",
        "..abbbbbbbbbba..",
        "..abccccccccba..",
        "..afffffffffa...",
        "..afgfffgfffa...",
        "..agggggggggga..",
        "..aaaaaddaaaaa..",
        "..abbbbdebbbba..",
        "..abccccccccba..",
        "..abccccccccba..",
        "..abccccccccba..",
        "..abbbbbbbbbba..",
        "..aaaaaaaaaaaa..",
        "................",
        "................",
    ]
    draw_map(img, rows_open if opened else rows_closed,
             {'a': WOOD[0], 'b': GOLD[1], 'c': WOOD[2], 'd': GOLD[0], 'e': GOLD[3],
              'f': c(40, 24, 20), 'g': GOLD[2]})
    outline(img)
    return img


def door():
    img = new()
    for y in range(1, 16):
        for x in range(2, 14):
            put(img, x, y, WOOD[2] if x % 4 else WOOD[1])
    for x in range(2, 14):
        put(img, x, 1, WOOD[3])
        put(img, x, 5, STEEL[1])
        put(img, x, 11, STEEL[1])
    put(img, 11, 8, GOLD[2]), put(img, 11, 9, GOLD[0])
    for y in range(0, 16):  # futryna
        put(img, 1, y, STONE[1])
        put(img, 14, y, STONE[1])
        put(img, 0, y, OUT)
        put(img, 15, y, OUT)
    for x in range(0, 16):
        put(img, x, 0, OUT)
    return img


def sword_icon():
    img = new()
    for i in range(9):                       # ostrze po skosie
        put(img, 5 + i, 10 - i, STEEL[2])
        put(img, 6 + i, 10 - i, STEEL[3])
        put(img, 5 + i, 11 - i, STEEL[1])
    for x, y in ((3, 10), (4, 11), (6, 13), (7, 12)):  # jelec
        put(img, x, y, GOLD[1])
    put(img, 5, 12, GOLD[2])
    for x, y in ((3, 13), (2, 14)):         # rękojeść
        put(img, x, y, WOOD[1])
        put(img, x + 1, y, WOOD[0])
    put(img, 1, 15, GOLD[2])
    outline(img)
    return img


def axe_icon():
    img = new()
    for i in range(11):                      # trzonek
        put(img, 3 + i, 14 - i, WOOD[2])
        put(img, 4 + i, 14 - i, WOOD[1])
    rows = [
        "...aab..",
        "..aaabb.",
        ".aaaabbb",
        ".aaaabbb",
        "..aaabb.",
        "...aab..",
    ]
    draw_map(img, rows, {'a': STEEL[2], 'b': STEEL[1]}, 7, 1)
    put(img, 9, 2, STEEL[3]), put(img, 8, 3, STEEL[3])
    outline(img)
    return img


def paw_icon():
    """Kocia łapka: ciemne futro, cztery opuszki palców i duża poduszka."""
    img = new()
    fur, fur_light = c(72, 62, 90), c(104, 92, 126)

    def ellipse(cx, cy, rx, ry, col):
        for y in range(S):
            for x in range(S):
                if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
                    put(img, x, y, col)

    ellipse(7.5, 9.0, 6.6, 6.0, fur)                    # łapa
    for cx, cy in ((2.8, 6.0), (5.7, 3.2), (9.3, 3.2), (12.2, 6.0)):
        ellipse(cx, cy, 2.3, 2.5, fur)                  # palce
    outline(img)
    for x, y in ((2, 5), (5, 2), (9, 2), (12, 5)):      # opuszki 2x2
        for dx, dy in ((0, 0), (1, 0), (0, 1), (1, 1)):
            put(img, x + dx, y + dy, PINK[2])
        put(img, x, y, PINK[3])
    draw_map(img, [
        "..aaaa..",
        ".abaaaa.",
        "aaaaaaaa",
        "aaaaaaaa",
        ".aa..aa.",
    ], {'a': PINK[2], 'b': PINK[3]}, 4, 8)
    put(img, 3, 11, fur_light), put(img, 3, 12, fur_light)
    return img


def sword_up():
    """Miecz w ręce, ostrzem do góry (rękojeść przy dolnej krawędzi - tam stoi gracz)."""
    img = new()
    for y in range(1, 11):                   # ostrze
        put(img, 7, y, STEEL[3])
        put(img, 8, y, STEEL[2])
    put(img, 7, 0, STEEL[2]), put(img, 8, 0, STEEL[1])
    for x in range(4, 12):                   # jelec
        put(img, x, 11, GOLD[1])
    put(img, 4, 11, GOLD[2]), put(img, 11, 11, GOLD[0])
    for y in range(12, 15):                  # rękojeść
        put(img, 7, y, WOOD[2])
        put(img, 8, y, WOOD[1])
    put(img, 7, 15, GOLD[2]), put(img, 8, 15, GOLD[1])
    outline(img)
    return img


def axe_up():
    """Topór w ręce, ostrzem do góry."""
    img = new()
    for y in range(2, 16):                   # trzonek
        put(img, 7, y, WOOD[2])
        put(img, 8, y, WOOD[1])
    rows = [
        ".aaab...",
        "aaaabb..",
        "aaaabb..",
        "aaaabb..",
        ".aaab...",
    ]
    draw_map(img, rows, {'a': STEEL[2], 'b': STEEL[1]}, 3, 1)
    put(img, 4, 2, STEEL[3]), put(img, 3, 3, STEEL[3])
    # zamach idzie zgodnie z ruchem wskazówek zegara, więc krawędź tnąca musi być po prawej stronie trzonka
    img = img.transpose(Image.Transpose.FLIP_LEFT_RIGHT)
    outline(img)
    return img


def weapon_swing(up_img, direction):
    """Obrót o wielokrotność 90° nie psuje pikseli (w przeciwieństwie do skosu)."""
    t = {'Up': None, 'Right': Image.Transpose.ROTATE_270,
         'Down': Image.Transpose.ROTATE_180, 'Left': Image.Transpose.ROTATE_90}[direction]
    return up_img.copy() if t is None else up_img.transpose(t)


# ---------------------------------------------------------------- slime
def slime_frame(squash=0, eyes=True, flat=0, color=SLIME):
    """squash: 0 normalny, 1 rozpłaszczony (do animacji skakania); flat: 1-2 = umiera."""
    img = new()
    top = 5 + squash + flat * 3
    width = 6 + squash + flat
    cx = 7.5
    for y in range(top, 15):
        t = (y - top) / max(1, 14 - top)
        half = width * math.sqrt(min(1.0, 0.25 + t * 1.2))
        for x in range(S):
            if abs(x - cx) <= half:
                put(img, x, y, color[1])
    # cień spodu
    for x in range(S):
        if img.getpixel((x, 14))[3]:
            put(img, x, 14, color[0])
        if img.getpixel((x, 13))[3] and abs(x - cx) > width - 2:
            put(img, x, 13, color[0])
    # połysk
    put(img, 5, top + 1, color[3])
    put(img, 4, top + 2, color[2])
    put(img, 5, top + 2, color[2])
    if eyes and flat == 0:
        ey = top + 4
        for ex in (5, 10):
            put(img, ex, ey, OUT)
            put(img, ex, ey + 1, OUT)
            put(img, ex, ey - 1 if squash == 0 else ey, WHITE)
        put(img, 7, ey + 2, color[0]), put(img, 8, ey + 2, color[0])
    elif flat:
        ey = top + 2
        for ex in (5, 10):          # oczy "x"
            put(img, ex - 1, ey, OUT), put(img, ex + 1, ey + 1, OUT)
            put(img, ex + 1, ey, OUT), put(img, ex - 1, ey + 1, OUT)
    outline(img)
    return img


# ---------------------------------------------------------------- fireball
def fireball_frame(phase):
    img = new()
    cx, cy = 7.5, 9.5
    for y in range(S):
        for x in range(S):
            # kula z "ogonem" do góry (potem obracamy pod kierunek lotu)
            d = math.hypot(x - cx, (y - cy) * 1.0)
            tail = (y < cy) and abs(x - cx) < (y - 1 + phase) * 0.55
            if d < 4.2 or tail:
                col = FIRE[1]
                if d < 3.0:
                    col = FIRE[2]
                if d < 1.6:
                    col = FIRE[3]
                if tail and d >= 4.2:
                    col = FIRE[0] if (x + y + phase) % 3 == 0 else FIRE[1]
                put(img, x, y, col)
    outline(img, c(90, 20, 10))
    return img


def fireball_gif(direction):
    # rysunek domyślnie leci w dół (ogon u góry)
    rot = {'Down': 0, 'Up': 180, 'Left': -90, 'Right': 90}[direction]
    frames = [fireball_frame(p).rotate(rot, resample=Image.NEAREST) for p in (0, 2)]
    return frames


# ---------------------------------------------------------------- NPC
SKIN, SKIN_DARK = c(240, 190, 150), c(204, 146, 112)
NPC_COLORS = {
    'h': LEAF[0], 'H': LEAF[2], 'r': LEAF[1], 'R': LEAF[0], 's': SKIN, 'S': SKIN_DARK, 'e': OUT,
    'b': WHITE, 'B': c(196, 196, 204), 'g': GOLD[1], 'G': GOLD[2], 'w': WOOD[2], 'f': WOOD[1],
    'l': c(150, 240, 220), 'p': c(104, 62, 140), 'P': c(142, 92, 180), 't': RED[1], 'T': RED[2],
    'm': c(70, 44, 34),
}

DRUID = {  # druid: zielony kaptur, biała broda, kostur z kryształem (bez nóg - te zależą od klatki)
    'Down': [
        "................",
        ".....HHHH....l..",
        "....HrrrrH..lll.",
        "...HrhhhhrH..l..",
        "...HssssssH..w..",
        "...HsesseSH..w..",
        "...hbbSSbbh..w..",
        "..rrbbbbbbrr.w..",
        "..rrrbbbbrrrsw..",
        "..rrrrbbrrrr.w..",
        "..Rrgggggggr.w..",
        "...rrrGrrrr..w..",
        "...rrrrrrrR..w..",
        "..RrrrrrrrRR.w..",
    ],
    'Up': [
        "................",
        "..l..HHHH.......",
        ".lll.HrrrrH.....",
        "..l.HrrrrrrH....",
        "..w.HrrrrrrH....",
        "..w.HrrhhrrH....",
        "..w.hrrhhrrh....",
        "..w.rrrhhrrrr...",
        "..wsrrrrrrrrr...",
        "..w.rrrrrrrrr...",
        "..w.rgggggggr...",
        "..w..rrrrrrr....",
        "..w..rrrrrrR....",
        "..w.RrrrrrrRR...",
    ],
    'Left': [
        "................",
        "..l...HHHH......",
        ".lll.HrrrrH.....",
        "..l.HhhrrrrH....",
        "..w.ssshrrrH....",
        "..w.sesshrrH....",
        "..w.bbSshrh.....",
        "..wbbbbbrrrr....",
        "..wsbbbrrrrr....",
        "..w.bbrrrrrr....",
        "..w.rggggggr....",
        "..w..rrrrrr.....",
        "..w..rrrrrR.....",
        "..w.RrrrrrRR....",
    ],
}

MERCHANT = [  # kupiec: czerwony turban z klejnotem, wąsy, fioletowa szata i złoty pas
    "................",
    ".....tTTt.......",
    "...ttTGGTtt.....",
    "..tTTTllTTTt....",
    "..ttttttttttt...",
    "...ssssssss.....",
    "...sessssesS....",
    "...smmSSmms.....",
    "..pmmssssmmp....",
    ".PppppmmppppP...",
    ".PpsppppppspP...",
    ".ggggGGGggggg...",
    "..ppppGppppp....",
    ".pppppppppppp...",
]


def npc_frame(rows, step):
    """step: 0 stoi, 1 i 2 - kroki (raz jedna, raz druga stopa podniesiona)."""
    img = new()
    assert all(len(r) == S for r in rows)
    draw_map(img, rows, NPC_COLORS, 0, 0)
    for x0, lifted in ((4, step == 1), (9, step == 2)):
        for dx in range(3):
            put(img, x0 + dx, 14, None if lifted else NPC_COLORS['f'])
    outline(img)
    return img


def npc_art():
    pngs, gifs = {}, {}
    views = dict(DRUID)
    views['Right'] = None
    for name, rows in views.items():
        if rows is None:  # prawo = lustrzane odbicie lewego
            still = npc_frame(DRUID['Left'], 0).transpose(Image.Transpose.FLIP_LEFT_RIGHT)
            walk = [npc_frame(DRUID['Left'], i).transpose(Image.Transpose.FLIP_LEFT_RIGHT) for i in (1, 2)]
        else:
            still = npc_frame(rows, 0)
            walk = [npc_frame(rows, i) for i in (1, 2)]
        pngs[f"NPC/oldman_{name.lower()}"] = still
        gifs[f"NPC/oldman_{name.lower()}"] = (walk, 200)

    # kupiec stoi w miejscu i lekko "oddycha"
    breathe = ["................"] + MERCHANT[:9] + MERCHANT[10:]
    gifs["NPC/merchant_down"] = ([npc_frame(MERCHANT, 0), npc_frame(breathe, 0)], 500)
    return pngs, gifs


# ---------------------------------------------------------------- Mara (główna bohaterka)
# kotka brytyjska "blue-cream": szaro-kremowe łaty, okrągła głowa, bursztynowe oczy. Rozmiar 24x24 (w grze x2).
M = 24
FUR, FUR_D, FUR_L = c(126, 118, 122), c(96, 88, 100), c(154, 146, 146)
CREAM, CREAM_L = c(174, 142, 118), c(208, 180, 152)
AMBER, AMBER_L = c(232, 160, 36), c(252, 208, 76)
NOSE, EAR_IN = c(92, 62, 74), c(156, 112, 122)


def ell(img, cx, cy, rx, ry, col):
    for y in range(img.height):
        for x in range(img.width):
            if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0:
                put(img, x, y, col)


def patches(img, spots):
    """Łaty: kolorujemy tylko tam, gdzie już jest futro."""
    for x, y, col in spots:
        if 0 <= x < img.width and 0 <= y < img.height and img.getpixel((x, y)) in (FUR, FUR_D, FUR_L):
            put(img, x, y, col)


def ear(img, tip_x, left):
    d = 1 if left else -1
    for row, width in enumerate((1, 2, 3, 4)):
        for i in range(width + 1):
            put(img, tip_x + d * i, 1 + row, FUR_D if i == 0 or row == 0 else FUR)
    put(img, tip_x + d, 3, EAR_IN), put(img, tip_x + d, 4, EAR_IN), put(img, tip_x + 2 * d, 4, EAR_IN)


def eye(img, x, y):
    """Duże, okrągłe bursztynowe oko 4x4."""
    for dx in range(4):
        for dy in range(4):
            corner = dx in (0, 3) and dy in (0, 3)
            put(img, x + dx, y + dy, FUR_D if corner else AMBER)
    for dy in (1, 2):
        put(img, x + 1, y + dy, OUT), put(img, x + 2, y + dy, OUT)   # duża źrenica
    put(img, x + 1, y + 1, WHITE)                                    # błysk
    put(img, x + 1, y + 3, AMBER_L), put(img, x + 2, y + 3, AMBER_L)


def blob(img, cx, cy, rx, ry, col):
    """Większa, poszarpana łata - tylko na futrze."""
    patches(img, [(x, y, col) for y in range(M) for x in range(M)
                  if ((x - cx) / rx) ** 2 + ((y - cy) / ry) ** 2 <= 1.0 and (x * 7 + y * 5) % 9 != 0])


def paw(img, x, y, lifted=False):
    y -= 1 if lifted else 0
    for dx in range(3):
        put(img, x + dx, y, FUR_L)
        put(img, x + dx, y + 1, FUR)
    put(img, x + 1, y + 1, FUR_D)


def soften_chin(img, body, head, dy):
    """Tam, gdzie obrys głowy leży na tułowiu, zamiast czarnej kreski dajemy cień futra."""
    for y in range(13, M):
        for x in range(M):
            if y - dy < 0 or head.getpixel((x, y - dy)) != OUT or body.getpixel((x, y)) in (OUT, (0, 0, 0, 0)):
                continue
            put(img, x, y, FUR_D)


def mara_front(step=0, back=False):
    """step: 0 stoi, 1..4 klatki chodu."""
    bob = 1 if step in (1, 3) else 0
    body = new(w=M, h=M)
    # ogon (z boku, a od tyłu - na wierzchu)
    sway = 1 if step in (2, 3) else 0
    if not back:
        ell(body, 18.5 + sway * 0.5, 18.5, 3.2, 2.4, FUR_D)
        ell(body, 20 + sway, 16.5, 1.8, 2.6, FUR_D)
    ell(body, 11.5, 16.5, 6.8, 5.4, FUR)
    paw(body, 7, 21, lifted=step in (1, 2))
    paw(body, 14, 21, lifted=step in (3, 4))

    head = new(w=M, h=M)
    ear(head, 4, True)
    ear(head, 19, False)
    ell(head, 11.5, 9.0, 8.2, 6.4, FUR)
    ell(head, 8.0, 11.2, 5.0, 4.0, FUR)    # pucołowate policzki
    ell(head, 15.0, 11.2, 5.0, 4.0, FUR)

    if back:
        blob(head, 7.0, 7.0, 3.0, 2.2, CREAM)
        blob(head, 16.0, 11.5, 2.8, 2.4, CREAM)
        blob(head, 12.0, 5.5, 2.2, 2.4, FUR_D)
        blob(body, 8.0, 16.0, 2.8, 2.0, CREAM)
        blob(body, 14.0, 15.0, 2.4, 2.2, FUR_D)
        patches(head, [(x, y, CREAM) for x, y in ((7, 6), (8, 6), (8, 7), (14, 10), (15, 10), (15, 11), (10, 12))])
        patches(head, [(x, y, FUR_D) for x, y in ((11, 4), (12, 4), (11, 5), (12, 6), (11, 7), (5, 9), (18, 8))])
        patches(body, [(x, y, CREAM) for x, y in ((7, 15), (8, 15), (8, 16), (9, 16), (14, 18), (15, 18), (15, 19), (16, 14))])
        patches(body, [(x, y, FUR_D) for x, y in ((11, 14), (12, 15), (11, 16), (12, 17), (11, 18), (6, 18), (16, 17))])
    else:
        # kremowa strzałka od czoła po nos - znak rozpoznawczy
        patches(head, [(x, y, CREAM) for x, y in
                       ((12, 3), (13, 3), (11, 4), (12, 4), (13, 4), (12, 5), (13, 5), (11, 6), (12, 6),
                        (11, 7), (12, 7), (11, 8), (12, 8), (11, 9), (12, 9), (11, 10), (12, 10),
                        (15, 6), (16, 6), (17, 6), (15, 7), (16, 7), (18, 7),
                        (5, 12), (6, 12), (6, 13), (16, 13), (17, 12), (17, 13))])
        patches(head, [(x, y, CREAM_L) for x, y in ((12, 4), (12, 5), (11, 7), (11, 8), (16, 6))])
        patches(head, [(x, y, FUR_D) for x, y in
                       ((8, 4), (9, 4), (8, 5), (9, 5), (10, 5), (7, 6), (8, 6), (5, 7), (4, 10), (4, 11), (5, 11),
                        (14, 4), (15, 4), (18, 10), (19, 11), (18, 11))])
        eye(head, 5, 7)
        eye(head, 15, 7)
        ell(head, 11.5, 12.6, 2.8, 1.8, FUR_L)                      # pyszczek
        patches(head, [(x, y, CREAM_L) for x, y in ((10, 14), (11, 14), (12, 14), (13, 13))])
        put(head, 11, 11, NOSE), put(head, 12, 11, NOSE)
        put(head, 11, 12, FUR_D), put(head, 12, 12, FUR_D)
        put(head, 10, 13, FUR_D), put(head, 13, 13, FUR_D)
        # klatka piersiowa i łapy
        patches(body, [(x, y, CREAM) for x, y in ((10, 17), (11, 17), (12, 17), (11, 18), (12, 18), (11, 19), (15, 16), (16, 16), (16, 17), (7, 19), (8, 19))])
        patches(body, [(x, y, FUR_L) for x, y in ((9, 16), (10, 16), (13, 16), (13, 18), (10, 18))])
        patches(body, [(x, y, FUR_D) for x, y in ((11, 21), (12, 21), (7, 16), (6, 17), (6, 18))])

    outline(body)
    outline(head)
    if back:                                                         # gruby ogon wygięty w bok
        tail = new(w=M, h=M)
        for cx, cy, r in ((11.5, 19.5, 1.9), (13.5, 19.8, 1.9), (15.5, 19.3, 1.8), (17.3, 18.0, 1.7),
                          (18.6 + sway * 0.5, 16.2, 1.6), (19.0 + sway, 14.2, 1.5)):
            ell(tail, cx, cy, r, r, FUR_D)
        patches(tail, [(13, 19, CREAM), (14, 19, CREAM), (17, 17, CREAM), (18, 17, CREAM),
                       (12, 18, FUR), (16, 18, FUR), (19, 14, FUR_L), (19, 13, FUR_L)])
        outline(tail)
        body.alpha_composite(tail)

    img = new(w=M, h=M)
    img.alpha_composite(body)
    img.alpha_composite(head, (0, bob))
    soften_chin(img, body, head, bob)
    return img


def mara_side(step=0):
    """Widok z boku, pyszczkiem w lewo."""
    bob = 1 if step in (1, 3) else 0
    body = new(w=M, h=M)
    # gruby ogon uniesiony do góry
    sway = 1 if step in (2, 3) else 0
    ell(body, 20.0, 13.5, 2.0, 3.6, FUR_D)
    ell(body, 20.0 + sway, 9.8, 1.8, 2.4, FUR_D)
    # nogi: dalsze ciemniejsze, bliższe jaśniejsze
    swing = {0: 0, 1: 1, 2: 0, 3: -1, 4: 0}[step]
    for x, near in ((9, False), (17, False), (7, True), (15, True)):
        dx = swing if near else -swing
        for y in range(18, 23):
            put(body, x + dx, y, FUR if near else FUR_D)
            put(body, x + dx + 1, y, FUR if near else FUR_D)
        put(body, x + dx - 1, 22, FUR_L if near else FUR_D)
    ell(body, 13.5, 16.0, 7.6, 4.6, FUR)

    head = new(w=M, h=M)
    ear(head, 3, True)
    ear(head, 14, False)
    ell(head, 8.5, 9.5, 6.8, 6.0, FUR)
    ell(head, 7.5, 11.4, 5.8, 4.0, FUR)
    patches(head, [(x, y, CREAM) for x, y in ((6, 4), (6, 5), (5, 5), (4, 8), (4, 9), (10, 6), (11, 6), (12, 12), (11, 12))])
    patches(head, [(x, y, FUR_D) for x, y in ((9, 4), (9, 5), (13, 9), (14, 10), (11, 10), (12, 10))])
    blob(head, 12.0, 7.0, 2.6, 2.2, CREAM)
    blob(head, 6.5, 5.0, 1.6, 2.2, CREAM)
    blob(head, 12.5, 11.5, 2.0, 1.8, FUR_D)
    eye(head, 3, 7)
    ell(head, 4.0, 12.6, 2.6, 1.7, FUR_L)
    put(head, 2, 11, NOSE), put(head, 3, 11, NOSE), put(head, 3, 13, FUR_D)

    blob(body, 17.0, 14.0, 2.8, 2.2, CREAM)
    blob(body, 11.0, 18.5, 2.6, 1.6, CREAM)
    blob(body, 14.0, 15.0, 2.0, 2.2, FUR_D)
    patches(body, [(x, y, CREAM) for x, y in ((12, 13), (13, 13), (13, 14), (14, 14), (17, 17), (18, 17), (18, 16), (9, 18), (10, 18))])
    patches(body, [(x, y, FUR_D) for x, y in ((16, 12), (16, 13), (17, 14), (11, 16), (11, 17), (15, 18))])
    patches(body, [(x, y, FUR_L) for x, y in ((14, 19), (13, 19), (12, 19), (19, 14))])

    outline(body)
    outline(head)
    img = new(w=M, h=M)
    img.alpha_composite(body)
    img.alpha_composite(head, (0, bob))
    soften_chin(img, body, head, bob)
    return img


def mara_art():
    views = {
        "down": lambda s: mara_front(s),
        "up": lambda s: mara_front(s, back=True),
        "left": mara_side,
        "right": lambda s: mara_side(s).transpose(Image.Transpose.FLIP_LEFT_RIGHT),
    }
    pngs, gifs = {}, {}
    for name, draw in views.items():
        pngs[f"Player/{name}"] = draw(0)
        gifs[f"Player/{name}"] = ([draw(i) for i in (1, 2, 3, 4)], 120)
    return pngs, gifs


# ---------------------------------------------------------------- HUD (w stylu Hollow Knight)
# rysowany w grze x3: kółko-zbiornik many z kocimi uszami, ogon pod życiami, kocie maski
BONE, BONE_D, BONE_L = c(214, 208, 196), c(150, 142, 150), c(250, 247, 238)


def hud_dot(img, cx, cy, r, col):
    for y in range(img.height):
        for x in range(img.width):
            if (x - cx) ** 2 + (y - cy) ** 2 <= r * r:
                put(img, x, y, col)


def yarn_ball(size, empty=False):
    """Kłębek włóczki: okrągły, owinięty krzyżującymi się pasmami, z luźnym końcem nitki w prawym dolnym rogu."""
    img = new(w=size, h=size)
    c0 = (size - 1) / 2.0
    r = size / 2.0 - 1.0
    for y in range(size):
        for x in range(size):
            dx, dy = x - c0, y - c0
            if dx * dx + dy * dy > r * r:
                continue
            # trzy "warstwy" nawinięcia pod różnymi kątami
            if dx * dy > r * r * 0.12:
                t = dx * 0.85 - dy * 0.55
            elif dx * dy < -r * r * 0.12:
                t = dx * 0.55 + dy * 0.85
            else:
                t = dx * 0.1 + dy * 1.0
            band = (t + 40) % 3.6
            light = (-dx * 0.6 - dy * 0.8) / r              # światło z lewej góry
            if band < 0.9:
                col = BLUE[0]
            elif light > 0.35 and band < 1.9:
                col = BLUE[3] if light > 0.62 else BLUE[2]
            elif light < -0.45:
                col = BLUE[0] if band < 2.5 else BLUE[1]
            else:
                col = BLUE[1] if band > 1.9 else BLUE[2]
            put(img, x, y, col)
    if empty:
        for y in range(size):
            for x in range(size):
                px = img.getpixel((x, y))
                if px[3]:
                    g = (px[0] + px[1] + px[2]) // 3
                    put(img, x, y, (18 + g // 5, 20 + g // 5, 34 + g // 4, 255))
    outline(img)
    return img


def yarn_thread():
    """Nitka biegnąca spod kłębka pod życiami i zwijająca się w pętelkę - ozdoba w stylu Hollow Knight."""
    img = new(w=80, h=34)
    pts = [(21, 24), (26, 27), (32, 28), (39, 27), (46, 25), (53, 25), (60, 27), (66, 28), (72, 27),
           (75, 24.5), (73.5, 22), (70.5, 23), (70, 25.5)]
    for (x0, y0), (x1, y1) in zip(pts, pts[1:]):
        for k in range(15):
            t = k / 14
            hud_dot(img, x0 + (x1 - x0) * t, y0 + (y1 - y0) * t, 1.35, BLUE[1])
    for y in range(img.height):
        for x in range(img.width):
            if img.getpixel((x, y)) != BLUE[1]:
                continue
            above = img.getpixel((x, y - 1)) if y > 0 else CLEAR
            below = img.getpixel((x, y + 1)) if y + 1 < img.height else CLEAR
            if below == CLEAR:
                put(img, x, y, BLUE[0])
            elif above == CLEAR:
                put(img, x, y, BLUE[2])
    for x in range(26, 70, 5):                         # prążki skrętu nitki
        for y in range(img.height):
            if img.getpixel((x, y)) == BLUE[1]:
                put(img, x, y, BLUE[0])
    outline(img)
    return img


def hud_frame():
    """Nitka + pusty (ciemny) kłębek; pełny, kolorowy leży w HUD/soul i jest odsłaniany od dołu."""
    img = yarn_thread()
    img.alpha_composite(yarn_ball(26, empty=True), (2, 4))
    return img


def hud_soul():
    return yarn_ball(26)


def yarn_item():
    """Ikona przedmiotu: mały kłębek na przezroczystym tle."""
    img = new()
    ball = yarn_ball(14)
    img.alpha_composite(ball, (1, 1))
    for x, y, col in ((12, 13, BLUE[1]), (13, 14, BLUE[1]), (14, 14, BLUE[0]), (14, 13, BLUE[0])):
        put(img, x, y, col)
    outline(img)
    return img


def laser_item():
    """Kocia wskaźnik laserowy: skośna obudowa z przyciskiem i czerwona kropka z promyczkami."""
    img = new()
    for i in range(9):                                   # korpus od lewego dołu do prawego góry
        x, y = 2 + i, 13 - i
        put(img, x, y, STEEL[2])
        put(img, x + 1, y, STEEL[1])
        put(img, x, y - 1, STEEL[3] if i % 2 == 0 else STEEL[2])
    put(img, 3, 12, BLUE[2]); put(img, 4, 11, BLUE[2])    # pasek z logo
    put(img, 5, 10, RED[2]); put(img, 6, 9, RED[1])       # przycisk
    put(img, 11, 4, STEEL[0]); put(img, 12, 3, STEEL[0])  # soczewka
    for dx, dy in ((13, 2), (14, 1)):
        put(img, dx, dy, RED[3])
    put(img, 14, 1, RED[2]); put(img, 15, 0, RED[1])
    for dx, dy in ((13, 0), (15, 2), (14, 3), (12, 1)):   # promyczki
        put(img, dx, dy, RED[2])
    outline(img)
    return img


def carrier_boss():
    """Boss: transporter dla kota 32x32 - z demonicznym blaskiem w drzwiczkach, rogami i klami."""
    img = new(w=32, h=32)
    SHELL = [c(34, 30, 52), c(58, 52, 88), c(86, 78, 122), c(124, 114, 160)]
    DARK = c(10, 6, 16)
    GLOW = [c(120, 10, 30), c(220, 40, 50), c(255, 120, 90), c(255, 220, 190)]
    for y in range(10, 29):                              # korpus
        for x in range(3, 29):
            put(img, x, y, SHELL[2] if y < 12 else SHELL[1])
    for x in range(3, 29):
        put(img, x, 10, SHELL[3]); put(img, x, 28, SHELL[0]); put(img, x, 27, SHELL[0])
    for y in range(10, 29):
        put(img, 3, y, SHELL[3] if y < 14 else SHELL[2]); put(img, 28, y, SHELL[0]); put(img, 27, y, SHELL[0])
    for x in range(10, 22):                              # uchwyt
        put(img, x, 5, SHELL[2]); put(img, x, 6, SHELL[0])
    for y in range(5, 10):
        put(img, 10, y, SHELL[2]); put(img, 11, y, SHELL[0]); put(img, 20, y, SHELL[2]); put(img, 21, y, SHELL[0])
    for x in range(7, 25):                               # drzwiczki: ciemne wnetrze
        for y in range(13, 26):
            put(img, x, y, DARK)
    for y in range(13, 26):                              # prety
        for x in (9, 12, 15, 18, 21, 23):
            put(img, x, y, SHELL[3] if x % 2 else SHELL[2])
    for x in range(7, 25):
        put(img, x, 13, SHELL[3]); put(img, x, 25, SHELL[2])
    for (ex, ey) in ((10, 17), (19, 17)):                # oczy lsnia miedzy pretami
        for dx in range(3):
            for dy in range(2):
                put(img, ex + dx, ey + dy, GLOW[1])
        put(img, ex + 1, ey, GLOW[3]); put(img, ex, ey + 2, GLOW[0]); put(img, ex + 2, ey + 2, GLOW[0])
    for fx in (13, 17):                                  # kly
        put(img, fx, 22, c(236, 232, 224)); put(img, fx, 23, c(236, 232, 224))
    for hx, dirx in ((4, 1), (27, -1)):                  # rogi
        for i in range(4):
            put(img, hx + dirx * i // 2, 9 - i, GLOW[1] if i < 3 else GLOW[2])
            put(img, hx + dirx * i // 2 + dirx, 9 - i, GLOW[0])
    for fx in (6, 23):                                   # nozki
        for y in (29, 30):
            for x in range(fx, fx + 4):
                put(img, x, y, SHELL[0])
    for x, y in ((5, 20), (5, 21), (6, 22), (26, 14), (25, 15), (25, 16)):   # pekniecia z zarem
        put(img, x, y, GLOW[1])
    outline(img)
    return img


def demon_sword_up():
    """Demoniczny miecz w reku, ostrzem do gory: czarne ostrze z czerwona zylka, rogowy jelec."""
    img = new()
    BLADE = [c(16, 10, 24), c(52, 20, 70), c(96, 40, 120)]
    RED_ = [c(150, 14, 40), c(236, 50, 60), c(255, 150, 120)]
    for y in range(1, 11):
        put(img, 7, y, BLADE[2]); put(img, 8, y, BLADE[0])
        put(img, 6, y, BLADE[1] if y % 3 else None)           # ząbkowane
        if y % 3 == 0:
            put(img, 9, y, BLADE[1])
    for y in range(2, 10):
        put(img, 7, y, RED_[1] if y % 2 == 0 else RED_[0])    # zylka
    put(img, 7, 0, BLADE[2]); put(img, 8, 0, BLADE[0])
    for x in range(3, 13):                                    # jelec jak rogi
        put(img, x, 11, RED_[0])
    put(img, 3, 10, RED_[1]); put(img, 12, 10, RED_[1]); put(img, 2, 9, RED_[2]); put(img, 13, 9, RED_[2])
    put(img, 7, 11, RED_[2]); put(img, 8, 11, RED_[1])
    for y in range(12, 15):
        put(img, 7, y, c(40, 24, 48)); put(img, 8, y, c(22, 12, 30))
    put(img, 7, 15, RED_[2]); put(img, 8, 15, RED_[1])
    outline(img)
    return img


def demon_spear_up():
    """Dzida, grotem do gory: waski liściasty grot z czerwona zylka i bardzo dlugi cienki drzewiec."""
    img = new()
    BLADE = [c(96, 80, 130), c(140, 120, 175), c(205, 190, 230)]
    RED_ = [c(150, 14, 40), c(236, 50, 60), c(255, 150, 120)]
    SHAFT = [c(92, 58, 40), c(60, 36, 26)]
    put(img, 7, 0, BLADE[2]); put(img, 8, 0, BLADE[0])         # ostrze liscia
    for y, w in ((1, 1), (2, 2), (3, 2), (4, 1)):
        for x in range(8 - w, 8 + w):
            put(img, x, y, BLADE[2] if x < 8 else BLADE[0])
        put(img, 7, y, RED_[1])
    put(img, 7, 5, RED_[0]); put(img, 8, 5, RED_[0])           # waska tulejka
    for y in range(6, 16):                                     # drzewiec
        put(img, 7, y, SHAFT[0]); put(img, 8, y, SHAFT[1])
    put(img, 7, 7, RED_[0]); put(img, 8, 7, RED_[0])           # czerwone wiazanie
    put(img, 6, 8, RED_[1]); put(img, 9, 8, RED_[1])           # frędzle
    put(img, 6, 9, RED_[0]); put(img, 9, 9, RED_[0])
    put(img, 7, 15, BLADE[1]); put(img, 8, 15, BLADE[0])
    outline(img)
    return img


def chasm_tiles():
    """Wyrwa w ziemi 2x2 kafelki (32x32 px) na podlodze 2. pietra: czern ze zarem na dnie, kruszace sie brzegi."""
    big = new(w=32, h=32)
    for i, (tx, ty) in enumerate(((0, 0), (16, 0), (0, 16), (16, 16))):
        big.alpha_composite(hell_tint(dungeon_floor(500 + i * 10)), (tx, ty))
    rnd = random.Random(777)
    cxm, cym = 15.5, 15.5
    for y in range(32):
        for x in range(32):
            dx, dy = (x - cxm) / 12.5, (y - cym) / 11.0
            wob = 0.10 * math.sin(x * 0.9) + 0.08 * math.cos(y * 1.3) + rnd.uniform(-0.04, 0.04)
            d = math.hypot(dx, dy) + wob
            if d < 1.0:
                depth = 1.0 - d
                if d > 0.88:
                    col = c(52, 30, 36)                    # krawedz
                elif d > 0.78:
                    col = c(24, 12, 20)
                else:
                    k = max(0.0, depth - 0.3)               # na dnie zar
                    col = c(int(10 + 150 * k * k), int(4 + 20 * k), int(10 + 14 * k))
                big.putpixel((x, y), col)
            elif d < 1.12:
                big.putpixel((x, y), c(40, 26, 32))        # odlamki wokol
    for x, y in ((3, 6), (28, 9), (5, 26), (27, 25), (1, 14)):
        put(big, x, y, c(70, 44, 50))
    out = {}
    for i, (tx, ty) in enumerate(((0, 0), (16, 0), (0, 16), (16, 16))):
        out[f"Tiles/hell_hole{i}"] = big.crop((tx, ty, tx + 16, ty + 16))
    return out


def torch_frames():
    """Poochodnia na scianie: drewniany uchwyt, metalowa miseczka i tanczacy plomien (4 klatki)."""
    frames = []
    flames = [
        ["..a..", ".abb.", ".bcb.", "abccb", ".bcb."],
        [".a...", ".abb.", "abccb", ".bcb.", ".bcb."],
        ["...a.", ".bba.", ".bcb.", "bccba", ".bcb."],
        ["..a..", "..ab.", ".bcb.", "abccb", ".bcb."],
    ]
    for rows in flames:
        img = new()
        for y in range(8, 15):                          # uchwyt
            put(img, 7, y, WOOD[2]); put(img, 8, y, WOOD[1])
        for x in range(5, 11):                          # miseczka
            put(img, x, 8, STEEL[1])
        put(img, 5, 7, STEEL[1]); put(img, 10, 7, STEEL[1])
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                col = {"a": FIRE[1], "b": FIRE[2], "c": FIRE[3]}.get(ch)
                if col:
                    put(img, 5 + x, 2 + y, col)
        outline(img)
        frames.append(img)
    return frames


def arena_art():
    return ({**chasm_tiles()}, {"Objects/torch": (torch_frames(), 120)})


def boss_damaged(level):
    """Uszkodzony boss (poziom 1-3): pekniecia, wyłamane pręty, zepsuty uchwyt i rogi, iskry, przygasłe oczy."""
    img = carrier_boss()
    rnd = random.Random(900 + level)
    dark = c(14, 8, 20)
    # pęknięcia: łamane linie przez korpus
    for _ in range(2 + 2 * level):
        x, y = rnd.randint(5, 26), rnd.randint(10, 24)
        for _ in range(rnd.randint(5, 8 + 2 * level)):
            put(img, x, y, dark)
            x += rnd.choice([-1, 0, 1]); y += rnd.choice([0, 1, 1])
    # wyłamane pręty drzwiczek
    for bx in rnd.sample((9, 12, 15, 18, 21, 23), min(6, 1 + level * 2)):
        for y in range(13, 26):
            if rnd.random() < 0.8:
                put(img, bx, y, DG[0] if False else c(10, 6, 16))
    if level >= 2:                                         # uchwyt złamany
        for x in range(13, 19):
            for y in range(4, 8):
                put(img, x, y, CLEAR)
    if level >= 3:                                         # roga nie ma, kawał obudowy odpadł
        for x in range(24, 32):
            for y in range(6, 15):
                put(img, x, y, CLEAR)
        for x in range(0, 9):
            for y in range(6, 12):
                put(img, x, y, CLEAR)
        for x in range(2, 15):
            for y in range(26, 32):
                if rnd.random() < 0.6:
                    put(img, x, y, CLEAR)
    # oczy przygasają
    glow_cols = {c(220, 40, 50): c(140, 26, 40), c(255, 120, 90): c(190, 70, 70), c(255, 220, 190): c(210, 150, 140)}
    if level >= 2:
        for y in range(32):
            for x in range(32):
                px = img.getpixel((x, y))
                if px in glow_cols:
                    img.putpixel((x, y), glow_cols[px])
    # sadza i iskry
    for _ in range(14 * level):
        x, y = rnd.randint(3, 28), rnd.randint(8, 29)
        if img.getpixel((x, y))[3]:
            put(img, x, y, c(26, 20, 34))
    for _ in range(3 * level):
        x, y = rnd.randint(4, 27), rnd.randint(6, 28)
        put(img, x, y, FIRE[2] if rnd.random() < 0.6 else FIRE[3])
    outline(img)
    return img


def kitten(body, belly, eye, stripes=None):
    """Uratowany kotek siedzący przodem, 16x16."""
    img = new()
    rows = ["..aa........aa..",
            "..aaa......aaa..",
            "..aaaaaaaaaaaa..",
            ".aaaaaaaaaaaaaa.",
            ".aaeeaaaaaaeeaa.",
            ".aaeeaaaaaaeeaa.",
            ".aaaaaaannaaaaa.",
            "..aaaabbbbaaaa..",
            "...aaabbbbaaa...",
            "..aaaabbbbaaaa..",
            ".aaaabbbbbbaaaa.",
            ".aaaabbbbbbaaaa.",
            ".aaaabbbbbbaaaa.",
            "..aaaaaaaaaaaa..",
            "..aaa......aaa..",
            "..bbb......bbb.."]
    draw_map(img, rows, {"a": body, "b": belly, "e": eye, "n": c(240, 140, 160)})
    if stripes:
        for x, y in ((3, 3), (12, 3), (2, 10), (13, 10), (2, 12), (13, 12), (4, 13), (11, 13)):
            put(img, x, y, stripes)
    outline(img)
    return img


def hud_mask(full=True):
    """Życie jako kocia maska 13x13."""
    shape = ["#...........#",
             "##.........##",
             "###.......###",
             "####.....####",
             "#############",
             "#############",
             "#############",
             "#############",
             "#############",
             "#############",
             ".###########.",
             "..#########..",
             "....#####...."]
    img = new(w=15, h=15)
    draw_map(img, shape, {"#": BONE_L if full else (30, 28, 48, 200)}, 1, 1)
    if full:
        for y in range(15):
            for x in range(15):
                if img.getpixel((x, y)) == BONE_L and (y >= 12 or x >= 12 and y >= 8):
                    put(img, x, y, BONE)
        for x, y in ((2, 3), (2, 4), (3, 4), (12, 3), (12, 4), (11, 4)):
            put(img, x, y, c(214, 150, 160))                      # wnętrze uszu
        for ex in (3, 9):                                         # oczy
            for x, y in ((0, 0), (1, 0), (2, 0), (0, 1), (1, 1), (2, 1), (1, 2), (2, 2)):
                put(img, ex + (x if ex < 7 else 2 - x), 7 + y, OUT)
        put(img, 7, 11, OUT)
    outline(img)
    if not full:
        for y in range(15):
            for x in range(15):
                if img.getpixel((x, y)) == OUT:
                    put(img, x, y, BONE_D)
    return img


def hud_art():
    full, empty = hud_mask(True), hud_mask(False)
    half = empty.copy()
    half.paste(full.crop((0, 0, 8, 15)), (0, 0))
    return {"HUD/frame": hud_frame(), "HUD/soul": hud_soul(), "HUD/mask": full,
            "HUD/mask_half": half, "HUD/mask_empty": empty}, {}


# ---------------------------------------------------------------- loch
DG = [c(24, 22, 36), c(44, 40, 62), c(66, 62, 90), c(96, 92, 124), c(132, 128, 160)]


def dungeon_floor(seed, cracked=False):
    rnd = random.Random(seed)
    img = new(DG[1])
    for x in range(S):                       # płyty 8x8 z fugą
        for y in range(S):
            if x % 8 == 0 or y % 8 == 0:
                put(img, x, y, DG[0])
    for _ in range(14):
        put(img, rnd.randrange(S), rnd.randrange(S), rnd.choice([DG[2], DG[2], DG[0]]))
    for bx in (1, 9):
        for by in (1, 9):
            for x in range(bx, bx + 3):
                put(img, x, by, DG[2])       # jaśniejsza krawędź płyty
    if cracked:
        x, y = 3, 2
        for _ in range(11):
            put(img, x, y, DG[0])
            x += rnd.choice([0, 1, 1])
            y += rnd.choice([1, 1, 0])
        for x, y in ((11, 11), (12, 11), (12, 12)):
            put(img, x, y, c(58, 92, 74))    # kępka mchu
    return img


def dungeon_wall():
    """Ściana od strony pokoju: cegły i ciemny cień u dołu."""
    rnd = random.Random(520)
    img = new(DG[0])
    for row in range(4):
        y0 = row * 4
        off = 0 if row % 2 == 0 else 4
        for bx in range(-1, 3):
            x0 = bx * 8 + off
            shade = rnd.choice([DG[2], DG[2], DG[3]])
            for y in range(y0, y0 + 3):
                for x in range(x0, x0 + 7):
                    put(img, x, y, shade)
            for x in range(x0, x0 + 7):
                put(img, x, y0, DG[4] if shade == DG[3] else DG[3])
    for x in range(S):
        put(img, x, 15, DG[0])
    return img


def dungeon_rock():
    rnd = random.Random(530)
    img = new(c(18, 16, 28))
    for _ in range(18):
        put(img, rnd.randrange(S), rnd.randrange(S), rnd.choice([c(26, 24, 40), c(30, 28, 46)]))
    return img


def dungeon_stairs(up, on_floor=False):
    """Schody w dół (na trawie) albo w górę (w lochu): ramka z kamienia i stopnie."""
    img = grass(1) if not (up or on_floor) else dungeon_floor(540)
    for x in range(1, 15):
        for y in range(0 if up else 1, 16):
            put(img, x, y, STONE[1] if x in (1, 14) else STONE[0])
    for x in range(1, 15):
        put(img, x, 0 if up else 1, STONE[3])
    for y in range(0 if up else 1, 16):
        put(img, 1, y, STONE[3]), put(img, 14, y, STONE[0])
    for i, y in enumerate(range(2, 15, 3)):       # stopnie: dalej = ciemniej (w dół) / jaśniej (w górę)
        shade = [c(54, 50, 78), c(42, 38, 62), c(30, 28, 46), c(20, 18, 32), c(12, 10, 22)]
        col = shade[i] if not up else shade[4 - i]
        for yy in range(y, y + 3):
            for x in range(3, 13):
                put(img, x, yy, col)
        for x in range(3, 13):
            put(img, x, y, STONE[2] if not up else STONE[3])
    return img


def hell_tint(img):
    """Ten sam loch, ale rozżarzony: więcej czerwieni, mniej niebieskiego."""
    out = img.copy()
    for y in range(img.height):
        for x in range(img.width):
            r, g, b, a = img.getpixel((x, y))
            out.putpixel((x, y), (min(255, int(r * 1.35 + 14)), int(g * 0.72), int(b * 0.72), a))
    return out


def dungeon_art():
    return {
        "Tiles/dungeon_floor": dungeon_floor(500),
        "Tiles/dungeon_floor2": dungeon_floor(510, cracked=True),
        "Tiles/dungeon_wall": dungeon_wall(),
        "Tiles/dungeon_rock": dungeon_rock(),
        "Tiles/stairs_down": dungeon_stairs(False),
        "Tiles/stairs_up": dungeon_stairs(True),
        "Tiles/dungeon_stairs_down": dungeon_stairs(False, on_floor=True),
        "Tiles/hell_floor": hell_tint(dungeon_floor(500)),
        "Tiles/hell_floor2": hell_tint(dungeon_floor(510, cracked=True)),
        "Tiles/hell_wall": hell_tint(dungeon_wall()),
        "Tiles/hell_rock": hell_tint(dungeon_rock()),
    }, {}


# ---------------------------------------------------------------- ekran tytułowy
def title_art():
    """Tło ekranu tytułowego 320x192 (w grze x3 = 960x576): zmierzch, księżyc, las i Mara patrząca w dal."""
    W, H = 320, 192
    img = Image.new("RGBA", (W, H))
    rnd = random.Random(777)

    # niebo: pasy koloru z rastrem między nimi
    sky = [(0, c(18, 14, 44)), (30, c(32, 22, 72)), (62, c(66, 38, 104)), (90, c(120, 58, 112)),
           (108, c(196, 92, 104)), (124, c(244, 150, 92)), (200, c(244, 150, 92))]
    bayer = [[0.125, 0.625], [0.875, 0.375]]
    for y in range(H):
        for i in range(len(sky) - 1):
            if sky[i][0] <= y < sky[i + 1][0]:
                frac = (y - sky[i][0]) / (sky[i + 1][0] - sky[i][0])
                for x in range(W):
                    put(img, x, y, sky[i + 1][1] if frac > bayer[x % 2][y % 2] else sky[i][1])

    # gwiazdy
    for _ in range(110):
        x, y = rnd.randrange(W), rnd.randrange(88)
        col = rnd.choice([WHITE, WHITE, c(255, 236, 170), c(180, 190, 255)])
        put(img, x, y, col)
        if rnd.random() < 0.12:
            for dx, dy in ((1, 0), (-1, 0), (0, 1), (0, -1)):
                put(img, x + dx, y + dy, c(150, 140, 200))

    # księżyc z poświatą
    mx, my = 270, 40
    for y in range(H):
        for x in range(W):
            d = math.hypot(x - mx, y - my)
            if 15 < d < 30:
                glow = int((30 - d) / 15 * 3)
                if glow and (x + y) % 2 == 0:
                    base = img.getpixel((x, y))
                    put(img, x, y, tuple(min(255, base[k] + glow * 9) for k in range(3)) + (255,))
    for y in range(H):
        for x in range(W):
            if math.hypot(x - mx, y - my) <= 15:
                put(img, x, y, c(255, 240, 204))
    for cx, cy, r in ((265, 36, 3), (276, 46, 2), (272, 32, 1.6), (262, 47, 1.6)):
        for y in range(H):
            for x in range(W):
                if math.hypot(x - cx, y - cy) <= r:
                    put(img, x, y, c(232, 214, 172))

    # góry w oddali
    def ridge(base, amp, phase, col):
        for x in range(W):
            top = int(base + amp * math.sin(x * 0.031 + phase) + amp * 0.55 * math.sin(x * 0.083 + phase * 2.1))
            for y in range(top, H):
                put(img, x, y, col)

    ridge(118, 9, 0.5, c(84, 52, 118))
    ridge(128, 7, 2.0, c(52, 36, 92))

    def pine(x, base, h, col):
        for i in range(h):
            half = 1 + (i * 5) // h + (1 if i % 5 == 4 else 0)
            for dx in range(-half, half + 1):
                put(img, x + dx, base - h + i, col)
        for y in range(base - 2, base + 4):
            put(img, x, y, col)

    # las: dalszy rząd ciemnofioletowy, bliższy prawie czarny
    for x in range(-4, W + 4, 6):
        pine(x + rnd.randrange(-1, 2), 146, rnd.randrange(14, 22), c(34, 28, 74))
    for x in range(0, W + 4, 9):
        pine(x + rnd.randrange(-2, 3), 160, rnd.randrange(20, 34), c(20, 18, 46))

    # pierwszy plan: pagórek, na którym siedzi Mara
    def ground(x):
        return 158 - 17 * math.exp(-((x - 58) / 52.0) ** 2)

    for x in range(W):
        top = int(ground(x))
        for y in range(top, H):
            depth = y - top
            col = c(66, 104, 92) if depth == 0 else c(42, 74, 74) if depth < 3 else c(24, 42, 56) if depth < 14 else c(16, 30, 44)
            put(img, x, y, col)
        if rnd.random() < 0.4:                                   # źdźbła trawy
            h = rnd.randrange(1, 4)
            for k in range(h):
                put(img, x, top - 1 - k, c(66, 104, 92) if k == h - 1 else c(42, 74, 74))

    # Mara od tyłu, trochę przyciemniona, żeby pasowała do zmierzchu
    mara = mara_front(0, back=True).resize((48, 48), Image.NEAREST)
    for y in range(48):
        for x in range(48):
            r, g, b, a = mara.getpixel((x, y))
            if a:
                mara.putpixel((x, y), (int(r * 0.78 + 26), int(g * 0.72 + 18), int(b * 0.86 + 34), a))
    img.alpha_composite(mara, (36, int(ground(58)) - 42))

    # ciemniejsze brzegi (winieta)
    for y in range(H):
        for x in range(W):
            edge = min(x, W - 1 - x, y * 1.6, (H - 1 - y) * 1.6)
            if edge < 22:
                r, g, b, a = img.getpixel((x, y))
                k = 0.45 + 0.55 * edge / 22
                img.putpixel((x, y), (int(r * k), int(g * k), int(b * k), 255))
    return img


# ---------------------------------------------------------------- zapis
def save_png(root, name, img):
    path = os.path.join(root, name + ".png")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    img.save(path)


def save_gif(root, name, frames, duration=180):
    path = os.path.join(root, name + ".gif")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    # GIF ma tylko 1-bitową przezroczystość: indeks 255 = przezroczysty
    conv = []
    for f in frames:
        p = f.convert("RGB").quantize(colors=255, method=Image.Quantize.MEDIANCUT, dither=Image.Dither.NONE)
        p.putpalette(p.getpalette()[:255 * 3] + [0, 0, 0])
        alpha = f.getchannel("A")
        for y in range(f.height):
            for x in range(f.width):
                if alpha.getpixel((x, y)) < 128:
                    p.putpixel((x, y), 255)
        conv.append(p)
    conv[0].save(path, save_all=True, append_images=conv[1:], loop=0, duration=duration,
                 transparency=255, disposal=2)


def build():
    pngs = {}
    pngs.update(water_tiles())
    pngs.update(road_tiles())
    pngs["Tiles/grass00"] = grass(1)
    pngs["Tiles/grass01"] = grass(2, flowers=2)
    pngs["Tiles/earth"] = dirt(3)
    pngs["Tiles/wall"] = wall()
    pngs["Tiles/floor01"] = floor()
    pngs["Tiles/table01"] = table()
    pngs["Tiles/tree"] = tree_sprite(LEAF, 7, bg=grass(1))
    pngs["Tiles/tree2"] = on_grass(pine())
    pngs["Tiles/tree3"] = on_grass(birch())
    pngs["Tiles/tree4"] = on_grass(apple_tree())
    pngs["Tiles/tree5"] = on_grass(blossom_tree())
    # te same drzewa bez trawy - rysowane na postaciach, które stoją za nimi
    for name, sprite in (("tree", tree_sprite(LEAF, 7)), ("tree2", pine()), ("tree3", birch()),
                         ("tree4", apple_tree()), ("tree5", blossom_tree())):
        pngs[f"Tiles/{name}_top"] = sprite
    pngs["Tiles/drytree"] = tree_sprite(DRYLEAF, 9)    # drzewo do ścięcia - jesienne, żeby się wyróżniało
    pngs["Tiles/choptree"] = stump()
    pngs["Tiles/hut"] = hut()
    pngs["Tiles/healingCenter"] = healing_fish()
    pngs["Tiles/trap"] = trap()

    pngs["Other/title"] = title_art()
    pngs["objects/coin"] = coin()
    pngs["objects/key"] = key()
    pngs["objects/health"] = heart()
    pngs["objects/half_health"] = heart(half=True)
    pngs["objects/mana"] = yarn_item()
    pngs["objects/laser"] = laser_item()
    pngs["objects/treat"] = treat_item()
    pngs["Monsters/CarrierBoss"] = carrier_boss()
    for lv in (1, 2, 3):
        pngs[f"Monsters/CarrierBoss_d{lv}"] = boss_damaged(lv)
    pngs["Monsters/Kitten0"] = kitten(c(224, 140, 60), c(250, 222, 176), c(120, 220, 90), c(160, 90, 30))
    pngs["Monsters/Kitten1"] = kitten(c(228, 228, 236), c(255, 255, 255), c(90, 170, 240))
    pngs["Monsters/Kitten2"] = kitten(c(56, 52, 70), c(98, 94, 116), c(250, 220, 70))
    pngs["Weapons/DemonSwordUp"] = demon_sword_up()
    pngs["Weapons/DemonSpearUp"] = demon_spear_up()
    pngs["objects/socks"] = socks()
    pngs["objects/chest"] = chest()
    pngs["objects/chest_opened"] = chest(opened=True)
    pngs["objects/door"] = door()
    sword, axe = sword_icon(), axe_icon()
    pngs["objects/SwordInv"] = sword
    pngs["objects/axe"] = axe
    pngs["Weapons/PawInv"] = paw_icon()
    s_up, a_up = sword_up(), axe_up()
    for d in ("Up", "Down", "Left", "Right"):
        pngs[f"Weapons/Sword{d}"] = weapon_swing(s_up, d)
        pngs[f"Weapons/Axe{d}"] = weapon_swing(a_up, d)

    pngs["Monsters/Slime_down"] = slime_frame()
    pngs["Monsters/Slime_Up"] = slime_frame()
    pngs["Monsters/Slime_dying1"] = slime_frame(flat=1)
    pngs["Monsters/Slime_dying2"] = slime_frame(flat=2)
    pngs["Monsters/RedSlime_down"] = slime_frame(color=RED)
    pngs["Monsters/RedSlime_dying1"] = slime_frame(flat=1, color=RED)
    pngs["Monsters/RedSlime_dying2"] = slime_frame(flat=2, color=RED)

    gifs = {
        "Monsters/Slime": ([slime_frame(0), slime_frame(1), slime_frame(0), slime_frame(-1)], 140),
        "Monsters/RedSlime": ([slime_frame(0, color=RED), slime_frame(1, color=RED),
                               slime_frame(0, color=RED), slime_frame(-1, color=RED)], 100),
    }
    for d in ("Up", "Down", "Left", "Right"):
        gifs[f"Projectives/Fireball{d}"] = (fireball_gif(d), 90)
    for extra_pngs, extra_gifs in (mara_art(), hud_art(), dungeon_art(), arena_art()):
        pngs.update(extra_pngs)
        gifs.update(extra_gifs)
    npc_pngs, npc_gifs = npc_art()
    pngs.update(npc_pngs)
    gifs.update(npc_gifs)
    return pngs, gifs


def main():
    root = sys.argv[1] if len(sys.argv) > 1 else os.path.join(
        os.path.dirname(__file__), "..", "..", "src", "main", "resources", "images")
    pngs, gifs = build()
    for name, img in pngs.items():
        save_png(root, name, img)
    for name, (frames, dur) in gifs.items():
        save_gif(root, name, frames, dur)
    print(f"zapisano {len(pngs)} PNG i {len(gifs)} GIF do {os.path.abspath(root)}")


if __name__ == "__main__":
    main()
