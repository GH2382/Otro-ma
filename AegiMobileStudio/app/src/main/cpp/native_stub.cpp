#include <jni.h>
extern "C" JNIEXPORT jstring JNICALL Java_com_aegimobile_studio_NativeBridge_status(JNIEnv* e,jobject){return e->NewStringUTF("libass renderer not integrated");}
