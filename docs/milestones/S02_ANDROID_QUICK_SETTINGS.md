# S02: In-game quick settings

Status: **in progress; not accepted**.

An opt-in `menu_unbound_quick` entry uses a separately named, protected
engine menu and the existing UZDoom menu responder and pause handling. Its
first version links resume, save/load, graphics, audio, touch, controller,
console, the original menu and return to launcher. It is not bound to any
existing touch control or physical-controller button, so existing user
bindings are not changed. Engine menu controls operate existing cvars and do
not change them simply by opening the menu.

This is an initial entry point, not the completed requested overlay. It still
needs an accessible touch and controller gesture that preserves existing
bindings, Unbound-specific visual treatment, verified settings persistence,
full touch/controller configuration, Android software-keyboard support, and
device tests of pause and input ownership. The existing engine console is
linked but its Android text-entry work belongs to S03.

Validation so far: the optimized Android debug build and host regression
suite passed. After installing the candidate with `adb install -r` and using
the normal launcher to prepare its engine assets, issuing
`menu_unbound_quick` through the native console opened the new menu on the
device. This establishes that the menu definition is packaged and can be
loaded, but does not establish that it is ready for normal use. The text was
too small on the test device. In particular, the touch sliders are currently
overridden by launcher-provided options on a later launch; they must not be
considered persistent until this is resolved. No existing control binding is
changed by the prototype.

The build initially exposed a stale incremental engine archive. The separate
resource dependency fix was verified by the host regression suite and by
checking that the installed archive contains this menu definition. Full
interaction, pause, persistence, styling and gameplay acceptance remain open.
