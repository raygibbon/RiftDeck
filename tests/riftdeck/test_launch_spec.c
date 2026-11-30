#include "launch_spec.h"
#include <assert.h>
#include <stdlib.h>
#include <string.h>

int main(void)
{
    const char *mods[] = {"mods/first file.pk3", "mods/second.wad"};
    const char *error = NULL;
    RdLaunchSpec spec = {"5.0.3", "games/doom2.wad", mods, 2,
                         "packs/my pack/config.ini", "packs/my pack/saves"};
    char **argv = rd_launch_argv(&spec, "uzdoom", &error);
    assert(argv && !error);
    assert(!strcmp(argv[1], "-iwad") && !strcmp(argv[2], spec.iwad));
    assert(!strcmp(argv[7], "-file"));
    assert(!strcmp(argv[8], mods[0]) && !strcmp(argv[9], mods[1]));
    assert(!argv[10]);
    free(argv);
    spec.engine_version = "other";
    assert(!rd_launch_argv(&spec, "uzdoom", &error) && error);
    spec.engine_version = "5.0.3";
    spec.mods = NULL;
    assert(rd_launch_validate(&spec, &error) != 0);
    spec.mod_count = 0;
    argv = rd_launch_argv(&spec, "uzdoom", &error);
    assert(argv && !argv[7]);
    free(argv);
    return 0;
}
