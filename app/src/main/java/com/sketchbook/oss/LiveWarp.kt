package com.sketchbook.oss

import android.graphics.*
import java.io.DataInputStream
import java.io.DataOutputStream
import kotlin.math.*

internal data class Pull(val x:Float,val y:Float,val dx:Float,val dy:Float,val radius:Float)

/** Operations are immutable, attached to the last pass visible when applied. */
internal class LiveWarp(val mask:Path?,val matrix:Matrix,val pins:List<Pull>){
    private var grid:FloatArray?=null
    private var gridW=0
    private var gridH=0
    @Synchronized private fun vertices(w:Int,h:Int):FloatArray{
        grid?.let{if(gridW==w && gridH==h)return it}
        val a=FloatArray(2*(N+1)*(N+1))
        var i=0
        for(y in 0..N)for(x in 0..N){
            a[i++]=x*w.toFloat()/N
            a[i++]=y*h.toFloat()/N
        }
        matrix.mapPoints(a)
        for(j in a.indices step 2)for(pin in pins){
            val dx=a[j]-pin.x;val dy=a[j+1]-pin.y
            val z=1f-(dx*dx+dy*dy)/(pin.radius*pin.radius)
            if(z>0f){
                a[j]+=pin.dx*z*z
                a[j+1]+=pin.dy*z*z
            }
        }
        gridW=w;gridH=h;grid=a;return a
    }
    fun draw(src:Bitmap,dst:Bitmap){
        dst.eraseColor(0)
        val c=Canvas(dst)
        if(mask!=null){
            val rest=Path(mask).apply{toggleInverseFillType()}
            val save=c.save()
            c.clipPath(rest)
            c.drawBitmap(src,0f,0f,null)
            c.restoreToCount(save)
            val cut=Canvas(src)
            cut.clipPath(rest);cut.drawColor(0,PorterDuff.Mode.CLEAR)
        }
        val pen=Paint(3)
        if(pins.isEmpty())c.drawBitmap(src,matrix,pen)
        else c.drawBitmapMesh(src,N,N,vertices(src.width,src.height),0,null,0,pen)
    }
    companion object{
        private const val N=64
        private fun saveMask(out:DataOutputStream,path:Path?,w:Int,h:Int){
            out.writeBoolean(path!=null)
            if(path==null)return
            val region=Region().apply{setPath(path,Region(0,0,w,h))}
            val r=Rect()
            val iter=RegionIterator(region)
            var count=0
            while(iter.next(r)){
                require(++count<=131072){"Selection too complex to save"}
                out.writeInt(r.left);out.writeInt(r.top);out.writeInt(r.right);out.writeInt(r.bottom)
            }
            out.writeInt(-1)
        }
        private fun loadMask(input:DataInputStream,w:Int,h:Int):Path?{
            if(!input.readBoolean())return null
            val region=Region()
            var count=0
            while(true){
                val l=input.readInt()
                if(l == -1)break
                val t=input.readInt();val r=input.readInt();val b=input.readInt()
                require(++count<=131072 && l in 0 until r && r<=w && t in 0 until b && b<=h)
                region.op(l,t,r,b,Region.Op.UNION)
            }
            return region.boundaryPath
        }
        fun save(out:DataOutputStream,pass:Pass,w:Int,h:Int){
            saveMask(out,pass.cut,w,h)
            out.writeInt(pass.warps.size)
            for(warp in pass.warps){
                saveMask(out,warp.mask,w,h)
                val data=FloatArray(9);warp.matrix.getValues(data)
                data.forEach{out.writeFloat(it)}
                out.writeInt(warp.pins.size)
                for(p in warp.pins){
                    out.writeFloat(p.x);out.writeFloat(p.y);out.writeFloat(p.dx);out.writeFloat(p.dy);out.writeFloat(p.radius)
                }
            }
        }
        fun load(input:DataInputStream,pass:Pass,w:Int,h:Int){
            fun value()=input.readFloat().also{require(it.isFinite() && abs(it)<=1e7f)}
            pass.cut=loadMask(input,w,h)
            pass.warps=List(input.readInt().also{require(it in 0..32)}){
                val path=loadMask(input,w,h)
                val m=Matrix().apply{setValues(FloatArray(9){value()})}
                require(m.isAffine && m.mapRadius(1f) in .001f..100f)
                val pins=List(input.readInt().also{require(it in 0..32)}){
                    Pull(value(),value(),value(),value(),value().also{require(it>0f)})
                }
                LiveWarp(path,m,pins)
            }
        }
    }
}

internal class WarpBuffers {
    private var a:Bitmap?=null
    private var b:Bitmap?=null
    fun bytes()=(a?.allocationByteCount?.toLong()?:0L)+(b?.allocationByteCount?.toLong()?:0L)
    fun image(second:Boolean,w:Int,h:Int):Bitmap{
        val prev=if(second)b else a
        if(prev!=null && prev.width==w && prev.height==h)return prev
        return Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).also{if(second)b=it else a=it}
    }
}
