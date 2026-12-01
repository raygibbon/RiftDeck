#include "overlay.h"
#include <math.h>

static float bound(float x, float lo, float hi) { return x < lo ? lo : x > hi ? hi : x; }
void rd_overlay_reset(RDOverlayState *state) { state->running = 0; }
float rd_overlay_walk_scale(int analog_always_run, int running, float walk_speed, float run_speed)
{
    if (!analog_always_run || running || run_speed <= 0.0f) return 1.0f;
    return bound(walk_speed / run_speed, 0.0f, 1.0f);
}
RDOverlayMovement rd_overlay_move(RDOverlayState *state, const RDOverlayConfig *c, float x, float y, int modifier)
{
    RDOverlayMovement out = {0};
    float length, live, factor, forward, horizontal, on, off;
    if (!isfinite(x) || !isfinite(y)) { rd_overlay_reset(state); return out; }
    length = sqrtf(x*x + y*y);
    if (length <= bound(c->deadzone, 0.0f, 0.85f) || length <= 0.000001f) { rd_overlay_reset(state); return out; }
    forward = bound(-y, -1.0f, 1.0f);
    on = bound(c->run_on, 0.01f, 1.0f);
    off = bound(c->run_off, 0.0f, on);
    if (!(c->capabilities & RD_OVERLAY_RUN) || forward <= 0.0f) state->running = 0;
    else if (state->running) { if (forward < off) state->running = 0; }
    else if (forward >= on) state->running = 1;
    live = bound((length - bound(c->deadzone, 0.0f, 0.85f)) / (1.0f - bound(c->deadzone, 0.0f, 0.85f)), 0.0f, 1.0f);
    factor = live / length;
    horizontal = x * factor;
    if (c->capabilities & RD_OVERLAY_MOVE) out.forward = bound(-y * factor * c->move_sensitivity, -1.0f, 1.0f);
    if ((c->modern || modifier) && (c->capabilities & RD_OVERLAY_STRAFE)) out.strafe = bound(horizontal * c->move_sensitivity, -1.0f, 1.0f);
    else if (!(c->modern || modifier) && (c->capabilities & RD_OVERLAY_TURN)) out.turn = bound(horizontal * c->turn_sensitivity, -1.0f, 1.0f);
    out.running = state->running;
    return out;
}
