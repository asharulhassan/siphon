"""Shared builder for the boss arenas at the end of each district (used by tools/build_level*.py).

An arena is 24 tiles wide between two arena doors and 9 tiles high under a solid roof:

  x0          left door: open until the fight starts, then shut behind Wren
  x0+1..x0+24 the arena floor; the boss stands at x0+16
  x0+25       right door: opens when the boss is beaten
  x0+26..     a short corridor, with the exit at x0+29 for the last arena of a level

Codes: map/LevelCodes.java.
"""
WALL, EXIT, ARENA_DOOR = 0, 3, 40
BLACKOUT, OVERLOAD, UNDERTOW, ANCHOR, CONDUCTOR = 41, 42, 43, 44, 45
LAMP_POST, BIG_SCREEN = 46, 47
ESCAPE, CRATE, STEEL = 7, 18, 27
BARREL, TRANSFORMER, PIPE, RACK = 22, 30, 33, 37
WIDTH = 24
HEIGHT = 9


def build(g, x0, s, h, boss, extras, with_exit=True):
    """Writes one arena into the grid g.

    g: dict (x, y) -> code; x0: column of the left door; s: row Wren stands on (floor rows are 0..s-1);
    h: level height; boss: boss code; extras: list of (dx, dy, code) relative to (x0, s);
    with_exit: put the level exit in the corridor after the arena.
    Returns the first column after the corridor.
    """
    x1 = x0 + WIDTH + 1
    end = x1 + (7 if with_exit else 6)
    for x in range(x0, end + 1):
        for y in range(0, h - 1):
            g.pop((x, y), None)
        for y in range(0, s):
            g[(x, y)] = WALL
    for x in range(x0, x1 + 1):
        for y in range(s + HEIGHT, h - 1):
            g[(x, y)] = WALL
    for door in (x0, x1):
        for y in range(s, s + 7):
            g[(door, y)] = ARENA_DOOR
        for y in range(s + 7, h - 1):
            g[(door, y)] = WALL
    g[(x0 + 16, s)] = boss
    for dx, dy, code in extras:
        g[(x0 + dx, s + dy)] = code
    if with_exit:
        g[(x1 + 4, s)] = EXIT
    return end + 1


def ledge(dx0, dx1, dy, code=ESCAPE):
    """Returns extras for a row of tiles from dx0 to dx1 at height dy."""
    return [(dx, dy, code) for dx in range(dx0, dx1 + 1)]


def column(dx, dy0, dy1, code=WALL):
    """Returns extras for a column of tiles from dy0 to dy1."""
    return [(dx, dy, code) for dy in range(dy0, dy1 + 1)]


# The arena of each boss.
BLACKOUT_ARENA = ([(6, 0, LAMP_POST), (13, 0, LAMP_POST), (20, 0, LAMP_POST), (2, 0, BARREL), (23, 0, BARREL)]
                  + ledge(9, 11, 3) + ledge(16, 18, 3))
OVERLOAD_ARENA = (column(1, 2, 8, STEEL) + column(24, 2, 8, STEEL) + ledge(4, 9, 4, STEEL) + ledge(15, 20, 4, STEEL)
                  + [(6, 0, CRATE), (21, 0, CRATE), (12, 0, TRANSFORMER)])
UNDERTOW_ARENA = (column(1, 0, 2) + column(2, 0, 2) + column(23, 0, 2) + column(24, 0, 2)
                  + ledge(8, 10, 3) + ledge(15, 17, 3) + [(5, 0, PIPE), (20, 0, PIPE), (12, 0, BARREL)])
ANCHOR_ARENA = ([(3, 0, BIG_SCREEN), (22, 0, BIG_SCREEN), (8, 4, BIG_SCREEN), (17, 4, BIG_SCREEN), (12, 0, RACK)]
                + ledge(6, 10, 3) + ledge(15, 19, 3))
CONDUCTOR_ARENA = ([(6, 0, CRATE), (2, 0, BARREL), (4, 0, PIPE), (21, 0, RACK), (23, 0, TRANSFORMER)]
                   + ledge(9, 11, 3) + ledge(14, 16, 3))
