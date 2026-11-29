## Pixel art is stored at native size (320x180 backgrounds, 48x96 sprites)
## and scaled up with nearest-neighbour filtering, so it looks crisp at any
## screen resolution and the image files stay tiny.

transform px_scale:
    nearest True
    zoom (config.screen_width / 320.0)

## Backgrounds
image bg bedroom  = At("art/backgrounds/bedroom_night.png", px_scale)
image bg doorstep = At("art/backgrounds/doorstep_day.png", px_scale)
image bg yard     = At("art/backgrounds/neighbor_yard.png", px_scale)
image bg cafe     = At("art/backgrounds/cafe_day.png", px_scale)

## Sara (one tag, several expressions)
image sara neutral = At("art/characters/sara/sara_neutral.png", px_scale)
image sara smile   = At("art/characters/sara/sara_smile.png", px_scale)
image sara blush   = At("art/characters/sara/sara_blush.png", px_scale)
image sara sad     = At("art/characters/sara/sara_sad.png", px_scale)

## Other characters
image mark   = At("art/characters/npc/mark_worried.png", px_scale)
image leo    = At("art/characters/npc/leo_nervous.png", px_scale)
image daniel = At("art/characters/npc/daniel_smile.png", px_scale)
