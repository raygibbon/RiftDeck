/* Engine-independent touchscreen movement state. GPL-3.0-or-later. */
#ifndef RIFT_OVERLAY_H
#define RIFT_OVERLAY_H
#include <stdint.h>
#ifdef __cplusplus
extern "C" {
#endif
enum { RD_OVERLAY_MOVE = 1u, RD_OVERLAY_TURN = 2u, RD_OVERLAY_STRAFE = 4u, RD_OVERLAY_RUN = 8u };
typedef struct { float deadzone, move_sensitivity, turn_sensitivity, run_on, run_off; int modern; uint32_t capabilities; } RDOverlayConfig;
typedef struct { float forward, turn, strafe; int running; } RDOverlayMovement;
typedef struct { int running; } RDOverlayState;
void rd_overlay_reset(RDOverlayState *state);
RDOverlayMovement rd_overlay_move(RDOverlayState *state, const RDOverlayConfig *config, float x, float screen_y, int strafe_modifier);
float rd_overlay_walk_scale(int analog_always_run, int running, float walk_speed, float run_speed);
#ifdef __cplusplus
}
#endif
#endif
