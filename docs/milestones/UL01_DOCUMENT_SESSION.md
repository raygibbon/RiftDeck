# Document session prototype

Status: prototype only. The launcher and UZDoom do not yet use this class.

`DocumentSession` holds each provider descriptor for the lifetime of a session,
creates a private symlink to `/proc/self/fd/<n>` (no content copy), and checks
that the alias can be reopened and independently sought. Providers that return
pipes or cannot support this access are rejected. The original filename is
retained for engine identification. Descriptor lifetime, system-provider
permissions, engine reopening, and cleanup across process termination still need
integration and validation. This approach must not be advertised as working
zero-copy gameplay until those checks pass.

On 2026-12-02 a separately packaged temporary test app was installed on a
Redmi Pad SE 8.7 (24075RP89G). Its private test content provider returned a
four-byte regular file or a pipe. The probe opened a `DocumentSession` alias
twice, performed interleaved seek/read operations and verified the bytes; it
also verified that a pipe was rejected. Logcat reported `PASS reopen,
independent seek/read, reject pipe`. The test app was removed after the test;
the existing application and its data were not removed or replaced. This is
not evidence for the Android system document provider, SD cards, real archives,
UZDoom loading, restart or reboot behavior. Debug APK assembly also passed.
