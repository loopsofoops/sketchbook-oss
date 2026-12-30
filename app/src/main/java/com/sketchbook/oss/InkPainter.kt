package com.sketchbook.oss

import android.graphics.*
import kotlin.math.*

internal object Scores {
    private val cache=android.util.LruCache<String,InkScore>(144)
    fun isInk(s:String?)=s?.startsWith(InkScore.HEADER)==true
    fun read(s:String,paper:Boolean=false):InkScore{
        val key=if(paper)"paper\n"+s else s
        return cache.get(key)?:InkScore(if(paper)s else s.removePrefix(InkScore.HEADER),paper).also{cache.put(key,it)}
    }
    fun valid(s:String)=isInk(s) && runCatching{read(s)}.isSuccess
    fun replace(text:String,k:InkScore.Knob,value:Float):String{
        val rows=text.lines().toMutableList()
        val n=(value*100).roundToInt()/100f
        rows[k.row]="knob ${k.name} ${n.coerceIn(k.low,k.high)} ${k.low} ${k.high}"
        return rows.joinToString("\n").takeIf{it.length<=4096}?:text
    }
    fun knobs(b:SketchBrushItem):List<Dial>{
        val code=b.modParams["code"]?:return emptyList()
        if(!isInk(code))return emptyList()
        return read(code).knobs.map{k->
            val unit=when(k.name.substringAfterLast('_')){
                "tilt"->"°"
                "count"->""
                else->"%"
            }
            Dial(k.name.replace('_',' '),k.value,k.low,k.high,unit){v->
                val old=b.modParams.getValue("code").removePrefix(InkScore.HEADER)
                b.modParams=b.modParams+("code" to InkScore.HEADER+replace(old,k,if(unit=="")round(v) else v))
            }
        }
    }
    private val field=ThreadLocal<InkPainter>()
    fun background(c:Canvas,s:String,w:Float,h:Float,time:Float){
        if(s.isEmpty())return
        val painter=field.get()?:InkPainter().also{field.set(it)}
        painter.paper(c,read(s,true),w,h,time)
    }
}

internal class InkPainter:InkScore.Target {
    private val frame=InkScore.Frame()
    private val path=Path()
    private val clip=Rect()
    private val pen=Paint(3).apply{strokeJoin=Paint.Join.ROUND;strokeCap=Paint.Cap.ROUND}
    private val erase=PorterDuffXfermode(PorterDuff.Mode.DST_OUT)
    private var canvas:Canvas?=null
    private var alpha=255f
    private var hsl=floatArrayOf(0f,1f,.5f)
    private var field=false
    fun paper(c:Canvas,score:InkScore,w:Float,h:Float,time:Float){
        canvas=c;field=true;pen.xfermode=null;alpha=255f
        val n=c.save()
        try{
            c.clipRect(0f,0f,w,h);c.translate(w/2,h/2);c.scale(w/200,h/200)
            score.play(frame,time,0f,1f,0f,this)
        }finally{c.restoreToCount(n);canvas=null}
    }
    fun stroke(c:Canvas,ts:TemporalAnimatedStroke,time:Float){
        val score=Scores.read(ts.vmCode)
        canvas=c;field=false;hsl=ts.hsl;pen.xfermode=if(ts.isErase)erase else null
        val clock=time*ts.speed/3.8f
        val count=max(1,ts.nodes.size-1)
        if(!c.getClipBounds(clip)){canvas=null;return}
        try{
            for(block in ts.nodes.blocks){
                val f=block.f
                for(index in 0 until block.count){
                    val j=index*12
                    // Conservative bound for the full language including rotated
                    // offsets, stroked joins and cubic control points.
                    val pad=f[j+4]*62f+4f
                    if(f[j]+pad<clip.left || f[j]-pad>clip.right || f[j+1]+pad<clip.top || f[j+1]-pad>clip.bottom)continue
                    val n=c.save()
                    try{
                        c.translate(f[j],f[j+1]);c.rotate(f[j+9])
                        val r=f[j+4]*.01f;c.scale(r,r);alpha=f[j+5]
                        score.play(frame,clock,f[j+11],f[j+10],f[j+11]/count,this)
                    }finally{c.restoreToCount(n)}
                }
            }
        }finally{canvas=null}
    }
    override fun draw(shape:String,a:FloatArray){
        val c=canvas?:return
        val x=a[0].coerceIn(-2000f,2000f);val y=a[1].coerceIn(-2000f,2000f)
        val w=abs(a[2]).coerceIn(.01f,600f);val h=abs(a[3]).coerceIn(.01f,600f)
        val weight=a[5].coerceIn(0f,200f)
        val hue=(((if(field)0f else hsl[0])+a[6])%360+360)%360
        val sat=if(field).84f else if(a[6]==0f)hsl[1] else max(hsl[1],.74f)
        val light=((if(field).5f else hsl[2])+a[9]*.01f).coerceIn(0f,1f)
        val rgb=ColorStudioState.hslToColor(hue,sat,light)
        val opacity=(alpha*.01f*a[7]).roundToInt().coerceIn(0,255)
        if(opacity==0)return
        pen.shader=null;pen.color=rgb;pen.alpha=opacity
        pen.strokeWidth=max(.35f,weight);pen.style=if(weight>0f)Paint.Style.STROKE else Paint.Style.FILL
        val sc=c.save()
        try{
            c.translate(x,y);c.rotate(a[4]%360f)
            when(shape){
                "linear","radial","sweep"->{
                    val end=ColorStudioState.hslToColor((hue+a[5]%360+360)%360,sat,light)
                    pen.style=Paint.Style.FILL
                    pen.shader=when(shape){
                        "linear"->LinearGradient(-w,0f,w,0f,rgb,end,Shader.TileMode.MIRROR)
                        "sweep"->SweepGradient(0f,0f,intArrayOf(rgb,end,rgb),null)
                        else->RadialGradient(0f,0f,w,intArrayOf(rgb,end,end and 0xffffff),floatArrayOf(0f,.55f,1f),Shader.TileMode.CLAMP)
                    }
                    c.drawRect(-4000f,-4000f,4000f,4000f,pen);return
                }
                "line"->{c.drawLine(-w,0f,w,0f,pen);return}
                "oval","dot"->{c.drawOval(-w,-h,w,h,pen);return}
                "box"->{c.drawRect(-w,-h,w,h,pen);return}
                "arc"->{c.drawArc(-w,-h,w,h,-150f,240f,false,pen);return}
            }
            path.rewind()
            with(path){
                when(shape){
                    "tri"->{moveTo(-w,h);lineTo(w,0f);lineTo(-w,-h);close()}
                    "sail"->{moveTo(-w,h);lineTo(w,-h);lineTo(-w*.5f,-h*.25f);close()}
                    "shard"->{moveTo(-w,h);lineTo(w,-h);lineTo(0f,h*.25f);lineTo(-w*.2f,h);close()}
                    "leaf"->{moveTo(-w,0f);quadTo(0f,-2*h,w,0f);quadTo(0f,2*h,-w,0f);close()}
                    "wave"->{moveTo(-w,0f);cubicTo(-w*.4f,-3*h,w*.4f,3*h,w,0f)}
                    "coil"->{moveTo(-w,0f);cubicTo(w,-3*h,-w,3*h,w,0f)}
                    "star","spark","hex"->{
                        val n=if(shape=="star")10 else if(shape=="hex")6 else 8
                        for(j in 0 until n){
                            val angle=6.283185f*j/n
                            val r=if(j%2==0 || n==6)1f else if(n==8).19f else .46f
                            val xx=w*r*cos(angle);val yy=h*r*sin(angle)
                            if(j==0)moveTo(xx,yy)else lineTo(xx,yy)
                        };close()
                    }
                    "crescent"->{moveTo(-w,0f);quadTo(0f,-2*h,w,0f);quadTo(0f,-h*.65f,-w,0f);close()}
                    "chevron"->{moveTo(-w,-h);lineTo(w,0f);lineTo(-w,h)}
                    "diamond"->{moveTo(-w,0f);lineTo(0f,-h);lineTo(w,0f);lineTo(0f,h);close()}
                    "fan"->{moveTo(-w,0f);lineTo(w,-h);quadTo(w*1.4f,0f,w,h);close()}
                    "rail"->{moveTo(-w,-h);lineTo(w,-h);moveTo(-w,h);lineTo(w,h)}
                    "arch"->{moveTo(-w,h);cubicTo(-w,-h*1.6f,w,-h*1.6f,w,h)}
                    "droplet"->{moveTo(w,0f);cubicTo(-w*1.6f,-2*h,-w*1.6f,2*h,w,0f);close()}
                    "lightning"->{moveTo(-w,h);lineTo(w*.18f,-h*.26f);lineTo(-w*.18f,h*.26f);lineTo(w,-h)}
                    "hook"->{moveTo(-w,h);cubicTo(w*1.6f,h,w,-h*2,0f,-h*.65f)}
                    "hatch"->{for(j in -2..2){moveTo(-w,h*(j*.4f+.2f));lineTo(w,h*(j*.4f-.2f))}}
                    "link"->{moveTo(-w,0f);cubicTo(-w,-h*3,w,h*3,w,0f);cubicTo(w,-h*3,-w,h*3,-w,0f)}
                }
            }
            c.drawPath(path,pen)
        }finally{c.restoreToCount(sc)}
    }
}
