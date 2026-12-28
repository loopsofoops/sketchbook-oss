#include <jni.h>
#include <android/bitmap.h>
#include <tiffio.h>
#include "ink.h"
struct Pixels {
    JNIEnv* env; jobject bitmap;
    AndroidBitmapInfo meta{};
    void *ptr=nullptr;
    Pixels(JNIEnv* e,jobject b):env(e),bitmap(b){
        if(b && AndroidBitmap_getInfo(e,b,&meta)==0 && meta.format==ANDROID_BITMAP_FORMAT_RGBA_8888 &&
            meta.width<=8192 && meta.height<=8192 && meta.stride>=4*meta.width && meta.stride<=65536){
            if(AndroidBitmap_lockPixels(env,b,&ptr)!=0) ptr=nullptr;
        }
    }
    ~Pixels(){if(ptr) AndroidBitmap_unlockPixels(env,bitmap);}
};
extern "C" JNIEXPORT jlong JNICALL Java_com_sketchbook_oss_InkCore_deposit(
    JNIEnv *e,jobject,jobject b,jfloatArray input,jint n,jint color,jint kind,jboolean erase,
    jfloat hard,jfloat grain,jfloat ratio,jfloat angle,jfloat spacing,jint carry){
    if(n<=0||n>256||e->GetArrayLength(input)<5*n||!std::isfinite(hard+grain+ratio+angle+spacing))return -1;
    float d[256*5];e->GetFloatArrayRegion(input,0,n*5,d);
    if(e->ExceptionCheck())return -1;
    for(int i=0;i<n*5;i++) if(!std::isfinite(d[i]))return -1;
    Pixels map(e,b); if(!map.ptr)return -1;
    return uint32_t(ink::paint({static_cast<uint8_t*>(map.ptr),int(map.meta.width),int(map.meta.height),int(map.meta.stride)},
        d,n,color,kind,erase,hard,grain,ratio,angle,spacing,carry));
}
extern "C" JNIEXPORT jlong JNICALL Java_com_sketchbook_oss_InkCore_readTiff(
    JNIEnv *e,jobject,jstring path,jobject target){
    const char *file=e->GetStringUTFChars(path,nullptr); if(!file)return 0;
    TIFFOpenOptions* opts=TIFFOpenOptionsAlloc();
    if(!opts){e->ReleaseStringUTFChars(path,file);return 0;}
    TIFFOpenOptionsSetMaxSingleMemAlloc(opts, 256LL<<20);
    TIFFOpenOptionsSetMaxCumulatedMemAlloc(opts, 300LL<<20);
    TIFF *t=TIFFOpenExt(file,"rm",opts);
    TIFFOpenOptionsFree(opts); e->ReleaseStringUTFChars(path,file);
    if(!t)return 0;
    uint32_t w=0,h=0;uint16_t orientation=0;
    TIFFGetFieldDefaulted(t,TIFFTAG_ORIENTATION,&orientation);
    bool ok=TIFFGetField(t,TIFFTAG_IMAGEWIDTH,&w)&&TIFFGetField(t,TIFFTAG_IMAGELENGTH,&h)
        && w && h && w<=8192 && h<=8192 && orientation<=4;
    if(ok&&target){
        Pixels dst(e,target);
        ok=dst.ptr && dst.meta.width==w && dst.meta.height==h && dst.meta.stride==4*w &&
           TIFFReadRGBAImageOriented(t,w,h,static_cast<uint32_t*>(dst.ptr),ORIENTATION_TOPLEFT,1);
    }
    TIFFClose(t);
    return ok?(jlong(w)<<32)|h:0;
}
