# Generates assets/maps/*.txt. The .txt files are the source of truth; this script only
# exists to make editing the layouts easier. Run: python3 tools/make_maps.py
import random, os
out = os.path.join(os.path.dirname(__file__), '..', 'assets', 'maps')

class M:
    def __init__(s, w, h, fill):
        s.w, s.h = w, h
        s.g = [[fill] * w for _ in range(h)]
    def rect(s, x, y, w, h, c):
        for yy in range(y, y + h):
            for xx in range(x, x + w):
                s.g[yy][xx] = c
    def put(s, x, y, c): s.g[y][x] = c
    def scatter(s, x, y, w, h, c, n, rnd, only='.'):
        for _ in range(n):
            xx, yy = rnd.randrange(x, x + w), rnd.randrange(y, y + h)
            if s.g[yy][xx] in only: s.g[yy][xx] = c
    def save(s, name):
        with open(os.path.join(out, name + '.txt'), 'w') as f:
            f.write('\n'.join(''.join(r) for r in s.g) + '\n')

# ---------------- FOREST (40x24) ----------------
r = random.Random(7)
f = M(40, 24, 'T')
f.rect(2, 13, 12, 9, '.')            # waking clearing
f.rect(12, 15, 27, 6, '.')           # margin around the road
f.rect(24, 11, 9, 5, '.')            # corridor widening below barrier
f.rect(21, 2, 17, 9, '.')            # ruins clearing
f.rect(25, 3, 9, 6, 'r')             # ruin floor
f.rect(12, 17, 28, 2, 'P')           # main road (rows 17,18)
f.rect(27, 11, 3, 6, 'P')            # north branch
f.scatter(2, 13, 36, 8, 'T', 14, r)  # scattered trees
f.scatter(2, 13, 36, 8, 'B', 10, r)
f.scatter(2, 13, 36, 8, ',', 40, r)
f.scatter(2, 13, 12, 9, 'g', 7, r, only='.,')
f.scatter(21, 2, 17, 9, ',', 18, r)
f.scatter(21, 2, 17, 9, 'g', 6, r, only='.,')
f.scatter(21, 2, 17, 9, 'B', 6, r)
for (x, y) in [(26, 4), (32, 4), (26, 7), (32, 7), (29, 2)]:
    f.put(x, y, 'X')
f.put(29, 4, 'C')                    # supply crate
f.rect(25, 11, 7, 1, 'N')            # magical barrier
f.put(24, 11, 'T'); f.put(32, 11, 'T')  # no walking around the barrier
# keep important tiles clear
f.rect(27, 12, 3, 5, 'P'); f.rect(12, 17, 28, 2, 'P'); f.rect(5, 16, 3, 3, '.')
f.put(16, 16, 'S')                   # signpost beside the road
f.rect(6, 17, 1, 1, '.')
f.rect(29, 5, 1, 1, '.')
f.save('forest')

# ---------------- VILLAGE (40x24) ----------------
v = M(40, 24, '.')
v.rect(0, 0, 40, 2, 'T'); v.rect(0, 22, 40, 2, 'T'); v.rect(39, 0, 1, 24, 'T')
v.rect(0, 0, 1, 12, 'T'); v.rect(0, 14, 1, 10, 'T')
v.rect(0, 12, 1, 2, 'P')
rv = random.Random(11)
v.scatter(1, 2, 38, 20, ',', 70, rv)
v.scatter(1, 2, 38, 20, 'B', 12, rv)
v.scatter(1, 2, 38, 3, 'T', 12, rv)
v.scatter(1, 19, 38, 3, 'T', 14, rv)
v.rect(0, 12, 36, 2, 'P')                    # main road rows 12,13
v.rect(15, 10, 10, 6, 'c')                   # plaza
# Guild (cols 13..22)
v.rect(13, 3, 10, 3, 'R'); v.rect(13, 6, 10, 3, '#')
v.put(14, 7, 'w'); v.put(21, 7, 'w'); v.put(16, 7, 'w'); v.put(19, 7, 'w')
v.rect(17, 8, 2, 1, 'D')
v.rect(17, 9, 2, 1, 'P'); v.rect(17, 10, 2, 2, 'P')
v.put(15, 9, 'L'); v.put(20, 9, 'L')
# Inn (cols 27..35)
v.rect(27, 3, 9, 3, 'R'); v.rect(27, 6, 9, 3, '#')
v.put(28, 7, 'w'); v.put(33, 7, 'w'); v.put(35, 7, 'w'); v.put(32, 7, 'w')
v.put(30, 8, 'I')
v.rect(30, 9, 1, 3, 'P'); v.rect(29, 9, 1, 1, '.')
v.put(32, 9, 'S')
# House (cols 3..8)
v.rect(3, 4, 6, 3, 'R'); v.rect(3, 7, 6, 3, '#')
v.put(4, 8, 'w'); v.put(7, 8, 'w'); v.put(5, 9, 'I')
v.rect(5, 10, 1, 2, 'P')
# pond
v.rect(5, 16, 5, 3, 'W'); v.put(5, 16, 'B'); v.put(9, 18, 'B')
# market
v.rect(26, 15, 4, 1, 'C'); v.put(26, 17, 'B')
# fence
v.rect(13, 19, 12, 1, 'F'); v.put(18, 19, '.'); v.put(19, 19, '.')
# plaza lamps
for (x, y) in [(15, 10), (24, 10), (15, 15), (24, 15)]:
    v.put(x, y, 'L')
v.rect(0, 12, 2, 2, 'P'); v.rect(14, 12, 1, 2, 'P')
v.save('village')

# ---------------- GUILD (16x11) ----------------
g = M(16, 11, 'f')
g.rect(0, 0, 16, 2, '#'); g.rect(0, 0, 1, 11, '#'); g.rect(15, 0, 1, 11, '#'); g.rect(0, 10, 16, 1, '#')
for x in (3, 7, 12): g.put(x, 1, 'w')
g.rect(3, 4, 6, 1, 'k')       # reception counter
g.rect(11, 2, 3, 1, 'b')      # quest board
g.rect(5, 6, 6, 3, 'v')       # rug
g.rect(7, 10, 2, 1, 'D')      # exit
g.save('guild')
print('ok')
