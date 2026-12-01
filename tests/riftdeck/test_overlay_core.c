#include "overlay.h"
#include <assert.h>
#include <math.h>
#include <stdio.h>
int main(void) {
    RDOverlayOwner owner = {0};
    assert(rd_overlay_claim(&owner, 10, 3));
    assert(!rd_overlay_claim(&owner, 11, 4));
    assert(!rd_overlay_release(&owner, 11));
    assert(rd_overlay_is_owner(&owner, 10));
    assert(rd_overlay_release(&owner, 10));
    assert(!rd_overlay_is_owner(&owner, 10));
    assert(rd_overlay_surface(0.2f, 0.7f, 1, 0, 0.45f) == RD_SURFACE_STICK);
    assert(rd_overlay_surface(0.2f, 0.7f, 1, 1, 0.45f) == RD_SURFACE_NONE);
    assert(rd_overlay_surface(0.7f, 0.7f, 1, 1, 0.45f) == RD_SURFACE_AIM);
    assert(rd_overlay_surface(0.2f, 0.7f, 0, 0, 0.45f) == RD_SURFACE_NONE);
    RDOverlayState state = {0};
    RDOverlayConfig c = {0.15f, 1, 1, 0.8f, 0.72f, 0, RD_OVERLAY_MOVE|RD_OVERLAY_TURN|RD_OVERLAY_STRAFE|RD_OVERLAY_RUN};
    RDOverlayMovement m = rd_overlay_move(&state, &c, -1, 0, 0);
    assert(m.turn < -0.9f && m.forward == 0 && m.strafe == 0 && !m.running);
    m = rd_overlay_move(&state, &c, 1, 0, 0);
    assert(m.turn > 0.9f && m.forward == 0 && m.strafe == 0 && !m.running);
    m = rd_overlay_move(&state, &c, -0.6f, -0.8f, 0);
    assert(m.turn < 0 && m.forward > 0 && m.running && m.strafe == 0);
    m = rd_overlay_move(&state, &c, 0.6f, -0.75f, 0);
    assert(m.turn > 0 && m.forward > 0 && m.running);
    m = rd_overlay_move(&state, &c, 0, -0.70f, 0);
    assert(!m.running && m.forward > 0);
    m = rd_overlay_move(&state, &c, 0.6f, 0.7f, 0);
    assert(m.turn > 0 && m.forward < 0 && !m.running);
    c.modern = 1; m = rd_overlay_move(&state, &c, 1, 0, 0);
    assert(m.strafe > 0.9f && m.turn == 0);
    c.modern = 0; m = rd_overlay_move(&state, &c, 1, 0, 1);
    assert(m.strafe > 0.9f && m.turn == 0);
    assert(fabsf(rd_overlay_walk_scale(1, 0, 25, 50) - 0.5f) < 0.0001f);
    assert(rd_overlay_walk_scale(1, 1, 25, 50) == 1.0f);
    assert(rd_overlay_walk_scale(0, 0, 25, 50) == 1.0f);
    c.capabilities = RD_OVERLAY_MOVE; m = rd_overlay_move(&state, &c, 1, -1, 0);
    assert(m.turn == 0 && m.strafe == 0 && !m.running && m.forward > 0);
    rd_overlay_reset(&state); m = rd_overlay_move(&state, &c, 0, 0, 0);
    assert(m.forward == 0 && m.turn == 0 && !m.running);
    puts("PASS: portable overlay movement, capability filtering and run hysteresis");
    return 0;
}
