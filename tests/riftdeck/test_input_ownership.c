#include "rift_input_ownership.h"
#include <assert.h>
#include <stdio.h>
int main(void)
{
    RiftInputOwnership state = {0};
    assert(RiftInputUpdate(&state, -1, 10, 1) == 1);
    assert(RiftInputUpdate(&state, 7, 10, 1) == 0);
    assert(RiftInputUpdate(&state, -1, 10, 0) == 0);
    assert(RiftInputUpdate(&state, 7, 10, 0) == -1);
    assert(RiftInputUpdate(&state, 7, 10, 0) == 0);
    assert(RiftInputUpdate(&state, 7, 11, 1) == 1);
    assert(RiftInputUpdate(&state, 8, 11, 1) == 0);
    assert(RiftInputUpdate(&state, 7, 11, 0) == 0);
    assert(RiftInputUpdate(&state, 8, 11, 0) == -1);
    for (int i = 0; i < RIFT_INPUT_CAPACITY; ++i) assert(RiftInputUpdate(&state, i, 100 + i, 1) == 1);
    assert(RiftInputUpdate(&state, 999, 999, 1) == 0);
    for (int i = 0; i < RIFT_INPUT_CAPACITY; ++i) assert(RiftInputUpdate(&state, i, 100 + i, 0) == -1);
    assert(state.count == 0);
    puts("PASS: touch and controller key ownership");
    return 0;
}
