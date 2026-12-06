"""
Generuje mapy lochu (src/main/resources/maps/map03.txt i map04.txt)
i wstawia wejście do lochu na głównej mapie.

Numery kafelków 1. piętra: 49/50 podłoga, 51 ściana (od strony pokoju), 52 skała, 53 schody w dół (na trawie),
54 schody w górę, 55 schody w dół (w lochu).
Numery kafelków 2. piętra: 56/57 podłoga, 58 ściana, 59 skała, 54 schody w górę.
Uruchomienie: py -I tools/maps/generate_dungeon.py
"""
import os

ROOT = os.path.join(os.path.dirname(__file__), "..", "..", "src", "main", "resources", "maps")
N = 50
NL = chr(10)
CR = chr(13)

# (x0, y0, x1, y1) włącznie
FLOOR1 = {
    "rooms": {
        "start": (21, 3, 27, 9),
        "hub": (19, 16, 30, 22),
        "west": (5, 13, 11, 24),
        "east": (38, 13, 44, 24),
        "south": (17, 30, 32, 39),
        "key": (3, 34, 12, 43),
        "southeast": (36, 34, 45, 43),
    },
    "corridors": [
        (24, 10, 25, 15),   # start -> hub
        (12, 18, 18, 19),   # hub -> west
        (31, 18, 37, 19),   # hub -> east
        (24, 23, 25, 29),   # hub -> south
        (7, 25, 8, 33),     # west -> key room
        (41, 25, 42, 33),   # east -> southeast
        (33, 36, 35, 37),   # south -> southeast
        (13, 37, 16, 38),   # key room -> south
    ],
    "pillars": [(24, 19), (25, 19), (22, 34), (27, 34), (22, 37), (27, 37), (41, 18), (41, 19), (8, 18), (8, 19),
                (40, 38), (41, 38), (40, 39), (41, 39), (6, 38), (6, 39)],
    "tiles": {"floor": 49, "floor2": 50, "wall": 51, "rock": 52},
    "stairs": {(24, 3): 54, (45, 42): 55},
}

FLOOR2 = {
    "rooms": {
        "start": (4, 3, 10, 8),
        "north": (23, 3, 34, 9),
        "west": (3, 17, 14, 24),
        "center": (23, 14, 34, 27),
        "east": (41, 15, 46, 26),
        "hall": (20, 35, 36, 44),
        "southwest": (3, 37, 15, 44),
        "boss": (39, 29, 47, 44),
    },
    "corridors": [
        (11, 5, 22, 6),     # start -> north
        (8, 9, 9, 16),      # start -> west
        (15, 20, 22, 21),   # west -> center
        (28, 10, 29, 13),   # north -> center
        (35, 20, 40, 21),   # center -> east
        (28, 28, 29, 34),   # center -> hall
        (9, 25, 10, 36),    # west -> southwest
        (16, 40, 19, 41),   # southwest -> hall
        (37, 39, 38, 40),   # hall -> boss
    ],
    "pillars": [(26, 18), (27, 18), (30, 22), (31, 22), (26, 23), (27, 23), (24, 38), (24, 41), (32, 38), (32, 41),
                (28, 38), (29, 38), (28, 42), (29, 42), (6, 20), (7, 20), (6, 41), (11, 40), (44, 20), (44, 21),
                (41, 32), (45, 32), (41, 41), (45, 41)],
    "tiles": {"floor": 56, "floor2": 57, "wall": 58, "rock": 59},
    # wyrwa w ziemi 2x2 w srodku komnaty po wschodniej stronie wielkiej sali - wejscie na 3. pietro (arena bossa)
    "stairs": {(7, 3): 54, (42, 36): 60, (43, 36): 61, (42, 37): 62, (43, 37): 63},
}

# 3. pietro: zamknieta arena bossa (nie ma wyjscia, dopoki boss zyje)
FLOOR3 = {
    "rooms": {"arena": (16, 18, 33, 31)},
    "corridors": [],
    "pillars": [(20, 22), (29, 22), (20, 27), (29, 27)],
    "tiles": {"floor": 56, "floor2": 57, "wall": 58, "rock": 59},
    "stairs": {},
}


def build(spec):
    floor = [[False] * N for _ in range(N)]
    for x0, y0, x1, y1 in list(spec["rooms"].values()) + spec["corridors"]:
        for y in range(y0, y1 + 1):
            for x in range(x0, x1 + 1):
                floor[y][x] = True
    for x, y in spec["pillars"]:
        floor[y][x] = False

    t = spec["tiles"]
    grid = [[t["rock"]] * N for _ in range(N)]
    for y in range(N):
        for x in range(N):
            if floor[y][x]:
                grid[y][x] = t["floor2"] if (x * 7 + y * 13) % 11 == 0 else t["floor"]
            elif y + 1 < N and floor[y + 1][x]:
                grid[y][x] = t["wall"]
    for (x, y), tile in spec["stairs"].items():
        grid[y][x] = tile
    return grid


def write(path, grid, eol=NL, final=True):
    with open(path, "w", newline="") as f:
        f.write(eol.join(" ".join(str(v) for v in row) for row in grid) + (eol if final else ""))


def add_entrance():
    """Schody w dół na południu głównej mapy, po bokach dwa kamienne filary.
    Zmieniamy tylko trzy liczby w jednym wierszu - reszta pliku zostaje bajt w bajt."""
    path = os.path.join(ROOT, "map01.txt")
    lines = open(path, newline="").read().split(NL)
    cells = lines[42].rstrip(CR).split(" ")
    cells[22], cells[23], cells[24] = "40", "53", "40"
    lines[42] = " ".join(cells) + (CR if lines[42].endswith(CR) else "")
    open(path, "w", newline="").write(NL.join(lines))


if __name__ == "__main__":
    write(os.path.join(ROOT, "map03.txt"), build(FLOOR1))
    write(os.path.join(ROOT, "map04.txt"), build(FLOOR2))
    write(os.path.join(ROOT, "map05.txt"), build(FLOOR3))
    add_entrance()
    print("zapisano map03.txt, map04.txt, map05.txt i wejście w map01.txt")
