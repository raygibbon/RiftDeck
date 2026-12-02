#!/bin/sh

riftdeck_cmake_configure() {
    if [ "$#" -ge 4 ] && [ "$1" = '-S' ] && [ "$3" = '-B' ]; then
        source_dir=$2
        build_dir=$4
        cache="$build_dir/CMakeCache.txt"
        if [ -f "$cache" ]; then
            cached_source=$(sed -n 's/^CMAKE_HOME_DIRECTORY:INTERNAL=//p' "$cache")
            if [ -n "$cached_source" ] && [ "$cached_source" != "$source_dir" ]; then
                index=1
                archive="$build_dir.previous-relocated-$index"
                while [ -e "$archive" ]; do
                    index=$((index + 1))
                    archive="$build_dir.previous-relocated-$index"
                done
                mv "$build_dir" "$archive"
                mkdir -p "$build_dir"
                printf '[CACHE] CMake source moved; preserving stale build tree at %s.\n' "$archive"
            fi
        fi
    fi
    log=$(mktemp "${TMPDIR:-/tmp}/riftdeck-cmake-configure.XXXXXX") || {
        echo 'Cannot create temporary CMake configure log.' >&2
        return 1
    }
    if cmake "$@" >"$log" 2>&1; then
        cat "$log"
        rm -f "$log"
        return 0
    else
        status=$?
    fi
    cat "$log"
    if grep -Fq 'The current CMakeCache.txt directory' "$log" &&
        grep -Fq 'is different than the directory' "$log"; then
        rm -f "$log"
        printf '%s\n' '[CACHE] CMake detected a relocated build tree; retrying after its cache-path refresh.'
        cmake "$@"
        return $?
    fi
    rm -f "$log"
    return "$status"
}
