# Android runtime performance investigation

Status: instrumentation incomplete; no gameplay benchmark or bottleneck has been established.

UZDoom already provides `stat fps` (frame duration and FPS), `stat think`
(thinker time/count and action time), `stat rendertimes` (opt-in hardware
renderer CPU timings), `stat gpu`, `stat sound`, `stat ACS`, and the
`profilethinkers` and `profilecsthinkers` commands. These are primarily
on-screen or console diagnostics; they are not currently exported as a
continuous machine-readable Android time series. Enabling profiling can change
its own overhead. `stat gpu` support depends on renderer and driver. The
existing `collect-android-metrics.py` stores bounded raw Android dumps and does
not establish native frame pacing.

`tools/riftdeck/capture-android-performance.py` is a read-only prototype that
collects CPU frequencies, engine-process PSS, Android thermal status, accessible
GPU sysfs values and filtered logcat. It writes CSV, JSON, HTML, raw gfxinfo and
logcat without overwriting existing output. Missing values remain null or empty.
Gfxinfo may describe Android UI rather than the SDL native rendering surface;
it must not be interpreted as engine FPS. The HTML explicitly lists measurements
that the prototype cannot capture, including engine frames, FPS lows, renderer,
thinker, ZScript, GC, shader, texture and audio timings. It cannot yet provide
the requested frame-time plots or support attribution of the reported slowdown.

For a system-only capture, connect one authorised device and run:

```sh
python3 tools/riftdeck/capture-android-performance.py --output /tmp/unbound-perf-session --duration 300
```

Start before launching the application; type phase labels such as `cold start`,
`level load`, `initial`, `stationary`, `combat`, `improved`, and `restart`,
pressing Enter after each. Ctrl-C stops and generates the report. Select a device
with `--serial SERIAL` if several are connected. The output directory must not
already exist. The command neither installs nor modifies app data. Logcat uses
Android epoch time; sample and marker timestamps use host UTC and monotonic
elapsed time, so clock differences must be considered when correlating them.

A complete capture requires a low-overhead, explicitly enabled engine frame and
subsystem event stream, frame percentile and graph generation, and regression and
real-device validation. Do not diagnose caching or change runtime behaviour
until those measurements and the requested gameplay phases have been collected.
