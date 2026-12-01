/*
** rift_touch_logic.h
**
** Pure, engine-free math for the RiftDeck touchscreen overlay. Kept header
** only (C and C++) so it can be unit-tested without a renderer, SDL or a
** running game, and reused independently. GPL-3.0-or-later.
*/

#ifndef RIFTDECK_TOUCH_LOGIC_H
#define RIFTDECK_TOUCH_LOGIC_H

#include <math.h>
#include <stdint.h>

#ifdef __cplusplus
extern "C" {
#endif

#define RIFT_TOUCH_TURN_SEPARATION 0.5625f /* Wolf3D Revive: 75% summed radii */
#define RIFT_TOUCH_AIM_REFERENCE   960.0f  /* reference width, resolution-free */
#define RIFT_TOUCH_SETTLE_MS       300     /* synthetic-mouse settle window */

typedef struct { float fx, fy, radius, scale; } RiftTouchLayout;

typedef struct { float x, y, r; } RiftTouchCircle;

typedef struct { float fwd, side, mag; int digital; } RiftTouchStick;

/* A GUI mouse press has exactly one touch owner. */
typedef struct { int active; int64_t id; } RiftTouchMenuOwner;
static int RiftTouchMenuBegin(RiftTouchMenuOwner *owner, int64_t id)
{
    if (owner->active) return 0;
    owner->active = 1; owner->id = id; return 1;
}
static int RiftTouchMenuEnd(RiftTouchMenuOwner *owner, int64_t id)
{
    if (!owner->active || owner->id != id) return 0;
    owner->active = 0; return 1;
}
static int RiftTouchMenuCancel(RiftTouchMenuOwner *owner)
{
    int held = owner->active; owner->active = 0; return held;
}

static float RiftTouchClampf(float v, float lo, float hi)
{
    return v < lo ? lo : v > hi ? hi : v;
}

/* Screen-Y-down stick input -> forward-positive cleaned output.
   Radial deadzone + live-range rescale (Wolf3D Revive StickTurnRate model).
   `digital` set when cleaned magnitude reaches `digitalThreshold`. */
static RiftTouchStick RiftTouchStickClean(float rawX, float rawYScreenDown,
                                          float deadzone, float digitalThreshold)
{
    RiftTouchStick out;
    float fwd = RiftTouchClampf(-rawYScreenDown, -1.0f, 1.0f);
    float side = RiftTouchClampf(rawX, -1.0f, 1.0f);
    float len = sqrtf(side * side + fwd * fwd);
    float dz = RiftTouchClampf(deadzone, 0.0f, 0.85f);
    if (len <= dz || len <= 1e-6f) { fwd = 0.0f; side = 0.0f; }
    else {
        float inv = 1.0f / len;
        float mag = (len - dz) / (1.0f - dz); if (mag > 1.0f) mag = 1.0f;
        fwd *= inv * mag; side *= inv * mag;
    }
    out.fwd = fwd; out.side = side;
    out.mag = sqrtf(side * side + fwd * fwd);
    out.digital = out.mag >= digitalThreshold;
    return out;
}

/* One geometry function: fraction-of-safe-area centre + fraction-of-shortest-
   side radius, clamped inside the safe rect, scaled by `unit`. Pure. */
static RiftTouchCircle RiftTouchCentre(RiftTouchLayout layout,
                                       float safeX, float safeY,
                                       float safeW, float safeH, float unit)
{
    RiftTouchCircle c;
    float sw = safeW > 0.0f ? safeW : 1.0f;
    float sh = safeH > 0.0f ? safeH : 1.0f;
    float r = unit * layout.radius * layout.scale;
    float maximum = (sw < sh ? sw : sh) * 0.5f;
    if (r > maximum) r = maximum;
    float px = safeX + layout.fx * sw;
    float py = safeY + layout.fy * sh;
    c.x = RiftTouchClampf(px, safeX + r, safeX + sw - r);
    c.y = RiftTouchClampf(py, safeY + r, safeY + sh - r);
    c.r = r;
    return c;
}

/* Non-overlap contract. `n` controls, `circles` already computed. */
static int RiftTouchLayoutValid(const RiftTouchCircle *circles, int n)
{
    int i, j;
    for (i = 0; i < n; ++i)
        for (j = i + 1; j < n; ++j) {
            float dx = circles[i].x - circles[j].x;
            float dy = circles[i].y - circles[j].y;
            float sum = circles[i].r + circles[j].r;
            if (dx * dx + dy * dy < sum * sum * RIFT_TOUCH_TURN_SEPARATION) return 0;
        }
    return 1;
}

#ifdef __cplusplus
}
#endif

#endif /* RIFTDECK_TOUCH_LOGIC_H */
