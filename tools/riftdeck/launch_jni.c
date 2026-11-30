#include <jni.h>
#include <stdlib.h>
#include "launch_spec.h"

JNIEXPORT jobjectArray JNICALL Java_org_riftdeck_app_NativeLaunch_buildArgs(
    JNIEnv *env, jclass cls, jstring iwad, jobjectArray mods, jstring config, jstring saves)
{
    (void)cls;
    jsize count = mods ? (*env)->GetArrayLength(env, mods) : 0;
    const char **paths = calloc((size_t)count + 1, sizeof(*paths));
    jstring *strings = calloc((size_t)count + 1, sizeof(*strings));
    const char *iw = NULL, *cfg = NULL, *sav = NULL, *error = NULL;
    char **argv = NULL; jobjectArray result = NULL;
    if (!paths || !strings || !iwad || !config || !saves) goto done;
    iw = (*env)->GetStringUTFChars(env, iwad, NULL);
    cfg = (*env)->GetStringUTFChars(env, config, NULL);
    sav = (*env)->GetStringUTFChars(env, saves, NULL);
    if (!iw || !cfg || !sav) goto done;
    for (jsize i = 0; i < count; ++i) {
        strings[i] = (*env)->GetObjectArrayElement(env, mods, i);
        if (!strings[i] || !(paths[i] = (*env)->GetStringUTFChars(env, strings[i], NULL))) goto done;
    }
    RdLaunchSpec spec = {"5.0.3", iw, paths, (size_t)count, cfg, sav};
    argv = rd_launch_argv(&spec, "uzdoom", &error);
    if (!argv) goto done;
    jsize length = 0; while (argv[length + 1]) ++length;
    jclass stringClass = (*env)->FindClass(env, "java/lang/String");
    if (!stringClass) goto done;
    result = (*env)->NewObjectArray(env, length, stringClass, NULL);
    for (jsize i = 0; result && i < length; ++i) {
        jstring value = (*env)->NewStringUTF(env, argv[i + 1]);
        if (!value) { result = NULL; break; }
        (*env)->SetObjectArrayElement(env, result, i, value);
        (*env)->DeleteLocalRef(env, value);
    }
done:
    if (paths && strings) for (jsize i = 0; i < count; ++i) {
        if (paths[i]) (*env)->ReleaseStringUTFChars(env, strings[i], paths[i]);
        if (strings[i]) (*env)->DeleteLocalRef(env, strings[i]);
    }
    if (iw) (*env)->ReleaseStringUTFChars(env, iwad, iw);
    if (cfg) (*env)->ReleaseStringUTFChars(env, config, cfg);
    if (sav) (*env)->ReleaseStringUTFChars(env, saves, sav);
    free(argv); free(paths); free(strings);
    if (!result && !(*env)->ExceptionCheck(env)) {
        jclass ex = (*env)->FindClass(env, "java/lang/IllegalArgumentException");
        if (ex) (*env)->ThrowNew(env, ex, error ? error : "Cannot build launch arguments");
    }
    return result;
}
