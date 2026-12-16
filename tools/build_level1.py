"""Builds assets/levels/level1.properties (Old Town) from simple placement helpers.

Codes follow map/LevelCodes.java. Coordinates: x right, y up, (0,0) bottom-left.
Run: python3 tools/build_level1.py [--preview]
"""
import arena

import sys

W, H = 112, 18
WALL, BORDER, ENTRY, EXIT, TRAP, PATROL, KEY = 0, 1, 2, 3, 4, 5, 6
ESCAPE, CANISTER, ATTACK, JUMP, DRONE = 7, 8, 9, 10, 11
MED, CELL, BOOTS, SHIELD = 12, 13, 14, 15
BARRICADE, GATE, CRATE, PLATE, RAIL = 16, 17, 18, 19, 20
CHIMNEY, BARREL, LAMP, GRATE, STEAM, FENCE = 21, 22, 23, 24, 25, 26

g = {}


def put(x, y, code):
    g[(x, y)] = code


def ground(x0, x1, top):
    """Solid rooftop from the bottom to row `top` for columns x0..x1."""
    for x in range(x0, x1 + 1):
        for y in range(0, top + 1):
            put(x, y, WALL)


def column(x, y0, y1, code):
    for y in range(y0, y1 + 1):
        put(x, y, code)


def ledge(x0, x1, y):
    for x in range(x0, x1 + 1):
        put(x, y, ESCAPE)


def block(x0, x1, y0, y1):
    for x in range(x0, x1 + 1):
        for y in range(y0, y1 + 1):
            put(x, y, WALL)


# ---------------------------------------------------------------- Learn
ground(1, 25, 2)
put(2, 3, ENTRY)
put(7, 3, CHIMNEY)                       # blocks the alley: drain it (HOLD E)
column(7, 7, 10, WALL)
column(13, 3, 5, GRATE)                  # smoke-dash through
column(13, 6, 10, WALL)
put(16, 3, MED)
put(18, 3, BARREL)
column(21, 3, 5, BARRICADE)              # burn with a fireball
column(21, 6, 10, WALL)
put(23, 3, SHIELD)
# ---------------------------------------------------------------- Practise
ground(28, 44, 2)                        # gap x26..27
put(31, 3, LAMP)
put(35, 3, PATROL)
ground(45, 50, 3)
put(47, 4, TRAP)
ledge(44, 48, 5)
put(46, 6, MED)
ground(53, 66, 2)                        # gap x51..52
put(56, 3, ATTACK)
put(60, 3, JUMP)
put(64, 3, CELL)
# ---------------------------------------------------------------- Twist
ground(69, 74, 2)                        # gap x67..68
block(72, 72, 6, 10)
put(72, 3, CHIMNEY)                      # blocks the alley until drained
put(70, 3, PATROL)
ground(75, 90, 2)
put(76, 3, BARREL)
put(78, 3, FENCE)                        # smoke-dash through
ledge(80, 84, 5)
put(82, 6, CANISTER)                     # free or drain
put(83, 7, DRONE)
put(85, 3, LAMP)
put(87, 3, FENCE)
put(89, 3, STEAM)
ground(93, 95, 3)                        # gap x91..92
put(94, 4, BOOTS)
ground(96, 98, 5)
put(97, 6, PATROL)
ground(99, 102, 7)
put(101, 8, KEY)
ledge(103, 105, 5)
ground(106, 111, 2)
put(107, 3, FENCE)
put(104, 6, MED)
put(103, 6, BARREL)
put(109, 3, TRAP)
put(110, 3, EXIT)

# border
# Boss arena: Blackout, in the dark (see tools/arena.py).
W = arena.build(g, 106, 3, H, arena.BLACKOUT, arena.BLACKOUT_ARENA) + 1

for y in range(H):
    put(0, y, BORDER)
    put(W - 1, y, BORDER)
for x in range(W):
    put(x, H - 1, BORDER)


def write(path):
    with open(path, "w") as f:
        f.write("# Siphon level 1: Old Town. key x,y (0,0 bottom-left) = object code\n")
        for (x, y), c in sorted(g.items()):
            f.write("%d,%d=%d\n" % (x, y, c))


def preview():
    sym = {WALL: "R", BORDER: "B", ENTRY: "h", EXIT: "e", TRAP: "t", PATROL: "p", KEY: "k", ESCAPE: "=", CANISTER: "c",
           ATTACK: "w", JUMP: "j", DRONE: "d", MED: "+", CELL: "o", BOOTS: "b", SHIELD: "s", BARRICADE: "X", GATE: "|",
           CRATE: "#", PLATE: "_", RAIL: "r", CHIMNEY: "1", BARREL: "2", LAMP: "3", GRATE: "G", STEAM: "v", FENCE: "f"}
    for y in range(H - 1, -1, -1):
        print("".join(sym.get(g.get((x, y)), ".") for x in range(W)))


if __name__ == "__main__":
    write("/home/user/siphon/assets/levels/level1.properties")
    if "--preview" in sys.argv:
        preview()
