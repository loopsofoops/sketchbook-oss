package com.sketchbook.oss

import android.graphics.*
import kotlin.math.*

/** Parameter order is part of the editable document format. Only append new fields. */
internal object MotionControls {
    class Spec(val title:String,val low:Int,val high:Int,val initial:Int=0,val unit:String="%")
    private fun deg(s:String,n:Int=180)=Spec(s,-n,n,0,"°")
    private fun rate(s:String)=Spec(s,-720,720,0,"°/s")
    val specs=listOf(
        deg("Tip angle"),rate("Spin"),deg("Twist per dab"),Spec("Angle scatter",0,180,0,"°"),
        Spec("Follow stroke",-100,100),Spec("Width",5,320,100),Spec("Height",5,320,100),Spec("Skew",-150,150),
        Spec("Travel X",-300,300),Spec("Travel Y",-300,300),Spec("Across stroke",-300,300),Spec("Along stroke",-300,300),
        Spec("Orbit width",-300,300),Spec("Orbit height",-300,300),Spec("Orbit speed",-720,720,180,"°/s"),deg("Orbit step"),
        Spec("Size pulse",0,95),Spec("Fade pulse",0,98),Spec("Pulse rate",1,900,180,"°/s"),deg("Pulse step"),
        Spec("Start taper",0,100),Spec("End taper",0,100),Spec("Size scatter",0,95),Spec("Opacity scatter",0,95),
        Spec("Scatter X",0,250),Spec("Scatter Y",0,250),Spec("Start delay",-3000,3000,0," ms"),Spec("Dab delay",-200,200,0," ms"),
        deg("Hue offset"),rate("Hue cycle"),deg("Hue step"),Spec("Saturation",-100,100),Spec("Lightness",-100,100),
        Spec("Light pulse",0,100),Spec("Hue scatter",0,180,0,"°"),Spec("Reverse time",0,1,0,""),
        Spec("Star size",0,200),Spec("Points",3,16,5,""),Spec("Inner radius",5,100,48),
        Spec("Outline",0,50),deg("Star angle"),rate("Star spin"),Spec("Random seed",0,999,0,"")
    )
    val groups=linkedMapOf("Rotation & shape" to 0..7,"Position & orbit" to 8..15,"Rhythm & taper" to 16..21,
        "Variation" to 22..25,"Timing" to 26..27,"Color movement" to 28..34,"Star detail" to 36..41)
    fun profile(b:SketchBrushItem):FloatArray?{
        if(b.modParams.keys.none{it.startsWith("fx.")})return null
        val data=FloatArray(specs.size){i->
            val spec=specs[i]
            b.modParams["fx.$i"]?.toFloatOrNull()?.takeIf{it.isFinite()}?.coerceIn(spec.low.toFloat(),spec.high.toFloat())?:spec.initial.toFloat()
        }
        return data.takeIf{it.indices.any{i->it[i]!=specs[i].initial.toFloat()}}
    }
    fun add(b:SketchBrushItem,sections:MutableMap<String,List<Dial>>){
        if(MotionPrograms.lookup(b.modParams["code"]?:"")<0)return
        val data=profile(b)
        fun knob(i:Int):Dial {
            val s=specs[i]
            return Dial(s.title,data?.get(i)?:s.initial.toFloat(),s.low.toFloat(),s.high.toFloat(),s.unit){n->
                val name="fx.$i"
                b.modParams=if(n.roundToInt()==s.initial)b.modParams-name else b.modParams+(name to n.roundToInt().toString())
            }
        }
        for((group,indices) in groups){
            val list=indices.filter{i->when(i){
                14,15->data!=null && (data[12]!=0f || data[13]!=0f)
                18,19->data!=null && (data[16]!=0f || data[17]!=0f || data[33]!=0f)
                in 37..41->data!=null && data[36]>0f
                else->true
            }}.mapTo(ArrayList<Dial>()){knob(it)}
            if(group=="Timing")list.add(knob(35))
            if(group=="Variation" && data!=null && listOf(3,22,23,24,25,34).any{data[it]!=0f})list.add(knob(42))
            sections[group]=list
        }
    }
}

internal class MotionPose{
    private val path=Path()
    private val pen=Paint(3)
    private val rad=.01745329252f
    private fun noise(index:Int,salt:Int):Float{
        var n=(index*1103515245+salt*12345)
        n=(n xor (n ushr 16))*0x45d9f3b
        return ((n xor (n ushr 16)) and 65535)/32767.5f-1f
    }
    var pigment=0
    var alpha=1f
    var clock=0f
    fun place(c:Canvas,s:TemporalAnimatedStroke,f:FloatArray,j:Int,time:Float,v:FloatArray){
        val i=f[j+11]
        val k=i.toInt()+v[42].toInt()*119
        val t=(time-(v[26]+i*v[27])*.001f)*(if(v[35]>0)-1f else 1f)
        clock=t
        val progress=(i/max(1,s.nodes.size-1)).coerceIn(0f,1f)
        val taper=min(if(v[20]>0)progress*100/v[20] else 1f,if(v[21]>0)(1-progress)*100/v[21] else 1f).coerceIn(.01f,1f)
        val pulse=sin(rad*(t*v[18]+i*v[19]))
        val a=rad*(t*v[14]+i*v[15])
        val x=f[j];val y=f[j+1];val r=f[j+4];val nx=f[j+2];val ny=f[j+3]
        val dx=r*.01f*(v[8]+v[10]*nx+v[11]*ny+v[12]*cos(a)+v[24]*noise(k,1))
        val dy=r*.01f*(v[9]+v[10]*ny-v[11]*nx+v[13]*sin(a)+v[25]*noise(k,2))
        val rotation=v[0]+v[1]*t+i*v[2]+v[3]*noise(k,3)+v[4]*f[j+9]*.01f
        val scale=taper*(1+pulse*v[16]*.01f)*(1+v[22]*.01f*noise(k,4))
        c.save()
        c.translate(x+dx,y+dy)
        c.rotate(rotation);c.skew(v[7]*.01f,0f);c.scale(scale*v[5]*.01f,scale*v[6]*.01f)
        c.translate(-x,-y)
        alpha=((1f-(pulse+1)*.005f*v[17])*(1-v[23]*.005f*(1+noise(k,5)))).coerceIn(.001f,1f)
        val hue=s.hsl[0]+v[28]+t*v[29]+i*v[30]+noise(k,6)*v[34]
        val sat=(s.hsl[1]+.01f*v[31]).coerceIn(0f,1f)
        val light=(s.hsl[2]+.01f*(v[32]+pulse*v[33])).coerceIn(0f,1f)
        pigment=ColorStudioState.hslToColor((hue%360+360)%360,sat,light) and 0xffffff
        if(v[36]>0){
            val value=r*v[36]*.01f
            val count=v[37].roundToInt()
            path.rewind()
            for(q in 0 until count*2){
                val a0=rad*(v[40]+t*v[41]-90+q*180f/count)
                val radius=if(q%2==0)value else value*v[38]*.01f
                val u=x+cos(a0)*radius;val w=y+sin(a0)*radius
                if(q==0)path.moveTo(u,w) else path.lineTo(u,w)
            }
            path.close()
            pen.style=if(v[39]>0)Paint.Style.STROKE else Paint.Style.FILL
            pen.strokeWidth=max(.5f,value*v[39]*.01f)
            pen.color=pigment or ((f[j+5]*alpha).roundToInt().coerceIn(0,255) shl 24)
            pen.xfermode=if(s.isErase)PorterDuffXfermode(PorterDuff.Mode.DST_OUT) else null
            c.drawPath(path,pen)
        }
    }
}
