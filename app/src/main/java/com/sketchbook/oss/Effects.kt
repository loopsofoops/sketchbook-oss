package com.sketchbook.oss

import android.graphics.*
import kotlin.math.*

internal object Effects {
    val names=listOf("Hue & saturation","Color balance","Brightness & contrast","Grayscale","Invert","Blur","Sharpen","Posterize","Duotone")
    val knobs=listOf(
        listOf("Hue","Saturation","Lightness"),listOf("Cyan  /  Red","Magenta  /  Green","Yellow  /  Blue"),
        listOf("Brightness","Contrast"),listOf("Amount"),listOf("Amount"),listOf("Radius"),listOf("Strength"),
        listOf("Levels"),listOf("Amount"))
    fun edit(img:Bitmap,mode:Int,v:IntArray,lo:Int,hi:Int,ratio:Float=1f){
        val w=img.width;val h=img.height
        val src=IntArray(w*h)
        img.getPixels(src,0,w,0,0,w,h)
        if(mode==5 || mode==6){
            val dst=IntArray(w*h)
            val r=if(mode==5)max(1,(v[0]*ratio).roundToInt()) else 1
            fun blur(from:IntArray,to:IntArray,n:Int,m:Int,step:Int,line:Int){
                for(y in 0 until m){
                    var a=0;var b=0;var g=0;var red=0
                    fun add(i:Int,k:Int){
                        val col=from[y*line+i.coerceIn(0,n-1)*step]
                        val f=(col ushr 24)*k;a+=f
                        red+=Color.red(col)*f;g+=Color.green(col)*f;b+=Color.blue(col)*f
                    }
                    for(i in -r..r)add(i,1)
                    for(x in 0 until n){
                        to[y*line+x*step]=if(a==0)0 else Color.argb(a/(r*2+1),red/a,g/a,b/a)
                        add(x-r,-1);add(x+r+1,1)
                    }
                }
            }
            repeat(if(mode==5)2 else 1){
                blur(src,dst,w,h,1,w);blur(dst,src,h,w,w,1)
            }
            if(mode==6){
                img.getPixels(dst,0,w,0,0,w,h)
                for(i in src.indices){
                    fun sharp(shift:Int):Int{
                        val a=dst[i] ushr shift and 255;val b=src[i] ushr shift and 255
                        return (a+(a-b)*v[0]/50).coerceIn(0,255)
                    }
                    src[i]=Color.argb(dst[i] ushr 24,sharp(16),sharp(8),sharp(0))
                }
            }
        }else{
            val hsl=FloatArray(3)
            for(i in src.indices){
                val c=src[i];val a=c ushr 24
                if(a==0)continue
                val y=(54*Color.red(c)+183*Color.green(c)+19*Color.blue(c)) shr 8
                if(mode==0){
                    ColorStudioState.colorToHslOut(c,hsl)
                    val color=ColorStudioState.hslToColor((hsl[0]+v[0]+360)%360f,(hsl[1]+v[1]*.01f).coerceIn(0f,1f),(hsl[2]+v[2]*.01f).coerceIn(0f,1f))
                    src[i]=(a shl 24) or (color and 0xffffff)
                }else{
                    fun channel(k:Int):Int{
                        val sh=16-8*k;val u=c ushr sh and 255
                        val value=when(mode){
                            1->u+v[k]
                            2->((u-127)*(1f+v[1]/100f).pow(2)+127+2.55f*v[0]).roundToInt()
                            3->u+(y-u)*v[0]/100
                            4->u+(255-2*u)*v[0]/100
                            7->(u*(v[0]-1)/255f).roundToInt()*255/(v[0]-1)
                            else->{
                                val dark=lo ushr sh and 255;val bright=hi ushr sh and 255
                                u+(dark+(bright-dark)*y/255-u)*v[0]/100
                            }
                        }
                        return value.coerceIn(0,255)
                    }
                    src[i]=Color.argb(a,channel(0),channel(1),channel(2))
                }
            }
        }
        img.setPixels(src,0,w,0,0,w,h)
    }
    fun menu(h:SketchWorkspaceView){
        val p=Palette(h,"Adjust layer","Preview the current frame",up={h.studio.settings()})
        names.forEachIndexed{i,n->p.row(n,code=listOf("alpha","shape","adjust","circle","swap","drop","triangle","layers","fill")[i]){panel(h,i)}}
        p.show()
    }
    private fun panel(h:SketchWorkspaceView,i:Int){
        val desk=h.desk
        val src=desk.layerImage()
        val scale=min(1f,390f/max(src.width,src.height))
        val small=Bitmap.createScaledBitmap(src,max(1,(src.width*scale).roundToInt()),max(1,(src.height*scale).roundToInt()),true)
        val p=Palette(h,names[i],if(h.project.active.animated() || h.project.active.lettering!=null)"Apply converts this layer to pixels" else "Hold the preview to compare",up={menu(h)})
        val preview=android.widget.ImageView(h.context)
        preview.setBackgroundColor(0xffdedede.toInt())
        p.body.addView(preview,-1,p.dp(162))
        val values=IntArray(3)
        val color=h.brushAndColorModal.colorState
        val dst=checkNotNull(small.copy(Bitmap.Config.ARGB_8888,true))
        fun refresh(){
            Canvas(dst).drawBitmap(small,0f,0f,Paint().apply{xfermode=PorterDuffXfermode(PorterDuff.Mode.SRC)})
            edit(dst,i,values,color.previousColor,color.currentColor,scale)
            preview.setImageBitmap(dst);preview.invalidate()
        }
        preview.setOnTouchListener{_,e->preview.setImageBitmap(if(e.actionMasked==android.view.MotionEvent.ACTION_DOWN)small else dst);true}
        knobs[i].forEachIndexed{j,n->
            val lo=when(i){0->if(j==0)-180 else -100;1,2->-100;5->1;7->2;else->0}
            val hi=when(i){0->if(j==0)180 else 100;5->48;6->200;7->32;else->100}
            values[j]=when(i){3,4,8->100;5,7->5;6->60;else->0}
            p.slider(n,values[j],lo,hi){values[j]=it;refresh()}
        }
        refresh()
        p.button("Cancel",false){}
        p.button("Apply"){
            val v=values.copyOf()
            val prev=color.previousColor;val cur=color.currentColor
            val path=desk.selection?.let{Path(it)}
            desk.compute("Adjusting layer",{
                val target=if(path==null)src else checkNotNull(src.copy(Bitmap.Config.ARGB_8888,true))
                edit(target,i,v,prev,cur)
                if(path!=null){
                    val c=Canvas(src);c.clipPath(path)
                    c.drawBitmap(target,0f,0f,Paint().apply{xfermode=PorterDuffXfermode(PorterDuff.Mode.SRC)})
                }
                src
            }){desk.replacePixels(it)}
        }
        p.show()
    }
}
