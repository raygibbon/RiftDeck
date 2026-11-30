#include <fluidsynth.h>
int main(void) {
    fluid_settings_t *settings = new_fluid_settings();
    if (!settings) return 1;
    if (fluid_settings_setnum(settings, "synth.sample-rate", 44100.0) != 1) return 2;
    fluid_synth_t *synth = new_fluid_synth(settings);
    if (!synth) return 3;
    float left[64], right[64];
    if (fluid_synth_write_float(synth, 64, left, 0, 1, right, 0, 1) != FLUID_OK) return 4;
    delete_fluid_synth(synth);
    delete_fluid_settings(settings);
    return 0;
}
