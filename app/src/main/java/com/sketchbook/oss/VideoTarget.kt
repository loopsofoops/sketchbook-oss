package com.sketchbook.oss

import android.media.*
import android.view.Surface
import android.os.Build
import java.io.File
import kotlin.math.*

internal object VideoTarget {
    data class Started(val codec:MediaCodec,val surface:Surface,val fps:Int,val bitrate:Int)
    fun start(webm:Boolean,w:Int,h:Int,attempt:Int=0):Started {
        val formats=if(webm) listOf(MediaFormat.MIMETYPE_VIDEO_VP9,MediaFormat.MIMETYPE_VIDEO_VP8)
            else listOf(MediaFormat.MIMETYPE_VIDEO_AVC)
        val codecs=MediaCodecList(MediaCodecList.REGULAR_CODECS).codecInfos.filter { it.isEncoder }
            .sortedByDescending{ Build.VERSION.SDK_INT>=29 && it.isHardwareAccelerated }
        val rates=if(webm || attempt==0)intArrayOf(60,30,24) else intArrayOf(30,24)
        for(rate in rates)for(mime in formats)for(info in codecs){
            if(!info.supportedTypes.contains(mime))continue
            if(attempt==2 && !(info.name.startsWith("c2.android.") || info.name.startsWith("OMX.google.")))continue
            var enc:MediaCodec?=null;var surface:Surface?=null
            try {
                val caps=info.getCapabilitiesForType(mime)
                val v=caps.videoCapabilities?:continue
                val size=v.isSizeSupported(w,h)
                val acceptsSurface=caps.colorFormats.contains(MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                if(!size || !acceptsSurface){
                    if(rate==60)RunLog.event("codec skip ${info.name} ${w}x$h size=$size surface=$acceptsSurface align=${v.widthAlignment}x${v.heightAlignment}")
                    continue
                }
                if(!v.areSizeAndRateSupported(w,h,rate.toDouble()) && rate!=24)continue
                val bitrate=v.bitrateRange.clamp((w.toLong()*h*rate*.20).toLong().coerceIn(3000000L,90000000L).toInt())
                val fmt=MediaFormat.createVideoFormat(mime,w,h).apply{
                    setInteger(MediaFormat.KEY_COLOR_FORMAT,MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
                    setInteger(MediaFormat.KEY_BIT_RATE,bitrate)
                    setInteger(MediaFormat.KEY_FRAME_RATE,rate)
                    setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,if(webm)1 else if(attempt==2)0 else 2)
                    if(!webm){
                        setInteger(MediaFormat.KEY_PROFILE,MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline)
                        if(Build.VERSION.SDK_INT>=29)setInteger(MediaFormat.KEY_MAX_B_FRAMES,0)
                        setInteger(MediaFormat.KEY_BIT_RATE,v.bitrateRange.clamp(bitrate.coerceAtMost(28000000)))
                    }
                }
                enc=MediaCodec.createByCodecName(info.name)
                enc.configure(fmt,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE)
                surface=enc.createInputSurface();enc.start()
                RunLog.event("codec ${info.name} $mime ${w}x$h fps=$rate bps=$bitrate")
                return Started(enc,surface,rate,bitrate)
            }catch(e:Exception){
                RunLog.error("configure ${info.name} ${w}x$h @$rate",e)
                runCatching { surface?.release() };runCatching { enc?.release() }
            }
        }
        error("No exact ${w}×$h ${if(webm) "WebM" else "MP4"} encoder. Canvas unchanged.")
    }

    fun signature(b:android.graphics.Bitmap):IntArray{
        val reduced=android.graphics.Bitmap.createScaledBitmap(b,32,32,true)
        val row=IntArray(1024)
        reduced.getPixels(row,0,32,0,0,32,32)
        if(reduced!==b)reduced.recycle()
        return row
    }
    fun decodeCheck(file:File,expected:Map<Long,IntArray>){
        val reader=MediaMetadataRetriever()
        try{
            reader.setDataSource(file.absolutePath)
            for((pts,ref)in expected){
                val bmp=checkNotNull(reader.getFrameAtTime(pts,MediaMetadataRetriever.OPTION_CLOSEST)){"Undecodable frame at $pts"}
                val actual=try{signature(bmp)}finally{bmp.recycle()}
                var delta=0L;var bad=0
                for(i in actual.indices){
                    var v=0
                    for(k in 0..16 step 8)v+=abs((actual[i] ushr k and 255)-(ref[i] ushr k and 255))
                    if(v>190)bad++
                    delta+=v
                }
                check(delta<1024L*3*36 && bad<220){"Decoded picture mismatch at $pts"}
            }
        }finally{reader.release()}
    }
    fun verify(file:File,w:Int,h:Int,frames:Int) {
        val ex=MediaExtractor()
        try{
            ex.setDataSource(file.absolutePath)
            val track=(0 until ex.trackCount).first {ex.getTrackFormat(it).getString(MediaFormat.KEY_MIME)?.startsWith("video/")==true}
            val fmt=ex.getTrackFormat(track)
            val rw=fmt.getInteger(MediaFormat.KEY_WIDTH);val rh=fmt.getInteger(MediaFormat.KEY_HEIGHT)
            check(w==rw && h==rh){"Encoder returned ${rw}×$rh instead of ${w}×$h"}
            ex.selectTrack(track)
            var last=-1L;var n=0
            while(ex.sampleTime>=0){
                val t=ex.sampleTime;check(t>last){"Non-monotonic frame"}
                last=t;n++
                if(!ex.advance())break
            }
            RunLog.event("video check ${rw}x$rh frames=$n/$frames lastUs=$last bytes=${file.length()}")
            check(n==frames){"Incomplete video ($n/$frames frames)"}
        }finally{ex.release()}
    }
}
