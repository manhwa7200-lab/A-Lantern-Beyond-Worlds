# Chapter 1 route map (prototype)

```
ch01_intro (bedroom, night)
  -> ch01_morning (doorstep)
       -> ch01_choose
            |- Mark (neighbor)  -> sub-choice (flirt / honest)  -> FAIL, Mark + Elena  -> back to choose
            |- Leo (postman)    -> sub-choice (pretend / fix)   -> FAIL, Leo + Mia     -> back to choose
            '- Daniel (past)    (unlocks after Mark AND Leo)
                 |- "This is a mistake"  -> ch01_end_loyal
                 '- "Take his hand"      -> cheated = True -> ch01_end_cheat
```

## Adding a new route
1. Create `game/chapters/ch01/ch01_route_<name>.rpy` with a `label ch01_<name>:`.
2. Add `default tried_<name> = False` to `game/core/flags.rpy`.
3. Add a menu entry in `ch01_choose` (in `ch01_intro.rpy`).
4. End the route with `$ fails += 1` and `jump ch01_morning_return`.

## Folder rules
- `game/core/`        engine setup (images, flags)
- `game/characters/`  character definitions
- `game/chapters/chNN/`  story, one file per route
- `game/art/{backgrounds,characters/<name>,ui}/`  pictures
- `game/audio/{music,sfx}/`  sound
- `tools/art/`        placeholder art generator
- `tools/ci/`         build scripts
