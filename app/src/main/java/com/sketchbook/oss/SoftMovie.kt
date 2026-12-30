package com.sketchbook.oss

import android.graphics.Bitmap
import android.media.*
import java.io.File
import java.nio.ByteBuffer

internal object SoftMovie {
    private external fun start(web:Boolean,w:Int,h:Int,fps:Int):Long
    private external fun put(id:Long,b:Bitmap,n:Int):ByteArray?
    private external fun close(id:Long)

    // Android MP4 takes Annex B parameter sets and one prefixed AVC slice per sample.
    internal fun slice(bytes:ByteArray, fmt:MediaFormat?):Int {
        fun prefix(i:Int)=bytes[i].toInt()==0 && bytes[i+1].toInt()==0 && bytes[i+2].toInt()==0 && bytes[i+3].toInt()==1
        var pos=1
        while(pos+4<bytes.size){
            require(prefix(pos))
            val type=bytes[pos+4].toInt() and 31
            if(type==1 || type==5)return pos
            var end=pos+5
            while(end+3<bytes.size && !prefix(end)) end++
            if(type in 7..8) fmt?.setByteBuffer("csd-${type-7}",ByteBuffer.wrap(bytes.copyOfRange(pos,end)))
            pos=end
        }
        error("Invalid AVC sample")
    }
    fun encode(file:File,web:Boolean,w:Int,h:Int,count:Int,progress:(Float,String)->Unit,paint:(Bitmap,Int)->Unit){
        check(InkCore.available){"Native video engine unavailable"}
        val id=start(web,w,h,60)
        check(id!=0L){"Unsupported software video size $w × $h"}
        var mux:MediaMuxer?=null
        var bmp:Bitmap?=null
        try {
            val b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).also{bmp=it}
            val format=MediaFormat.createVideoFormat(if(web)MediaFormat.MIMETYPE_VIDEO_VP8 else MediaFormat.MIMETYPE_VIDEO_AVC,w,h)
            format.setInteger(MediaFormat.KEY_FRAME_RATE,60)
            val m=MediaMuxer(file.path,if(web)MediaMuxer.OutputFormat.MUXER_OUTPUT_WEBM else MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4).also{mux=it}
            var track=-1
            val info=MediaCodec.BufferInfo()
            val name=if(web)"VP8" else "OpenH264"
            RunLog.event("software $name ${w}x$h fps=60 frames=$count")
            var sample=ByteBuffer.allocateDirect(0)
            repeat(count){i->
                paint(b,i)
                val p=checkNotNull(put(id,b,i)){"$name stopped on frame ${i+1}"}
                val at=if(web)1 else slice(p,if(i==0)format else null)
                if(i==0){
                    check(p[0].toInt()==1)
                    if(!web)check(format.containsKey("csd-0") && format.containsKey("csd-1"))
                    track=m.addTrack(format)
                    m.start()
                }
                info.set(0,p.size-at,i*1000000L/60,if(p[0].toInt()==1)MediaCodec.BUFFER_FLAG_KEY_FRAME else 0)
                // The muxer consumes the bytes synchronously. Grow only on a new peak.
                if(sample.capacity()<p.size-at)sample=ByteBuffer.allocateDirect(p.size-at)
                sample.clear()
                sample.put(p,at,p.size-at);sample.flip()
                m.writeSampleData(track,sample,info)
                if(i%4==0 || i+1==count)progress((i+1f)/count,"$name • $w × $h • ${i+1}/$count")
            }
            m.stop()
        }finally{
            runCatching{mux?.release()}
            bmp?.recycle()
            close(id)
        }
        VideoTarget.verify(file,w,h,count)
    }
}
