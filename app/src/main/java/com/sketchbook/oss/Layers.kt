package com.sketchbook.oss

import android.graphics.*
import android.os.Build
import kotlin.math.*

internal class Pass(var pixels:Bitmap?=null, val tracks:MutableList<TemporalAnimatedStroke> = ArrayList(),val op:Int=0) {
    var cut:Path?=null
    var warps:List<LiveWarp> = emptyList()
    fun inherit(p:Pass)=apply{cut=p.cut;warps=p.warps}
    fun snapshot()=Pass(pixels,ArrayList(tracks),op).inherit(this)
}
internal data class Folder(var name:String,var shown:Boolean=true,var locked:Boolean=false,var opacity:Int=100,var blend:Int=0)
internal data class Lettering(val text:String,val x:Float,val y:Float,val size:Int,val color:Int,val face:Int,val bold:Boolean,val centered:Boolean)
internal data class ArtLayer(var name:String="Layer 1",var shown:Boolean=true,var locked:Boolean=false,
    var preserve:Boolean=false,var opacity:Int=100,var blend:Int=0,var label:Int=0,
    val passes:MutableList<Pass> = mutableListOf(Pass()),var folder:Int=0,var clipped:Boolean=false,
    var lettering:Lettering?=null,var kind:String="Paint") {
    var draft:LiveWarp?=null
    var buffers:WarpBuffers?=null
    fun snapshot()=copy(passes=passes.mapTo(ArrayList()){it.snapshot()})
    fun animated()=passes.any{it.tracks.isNotEmpty()}
}
internal data class Paper(var visible:Boolean=true,var color:Int=Color.WHITE,var pattern:Int=0,
    var pitch:Int=64,var strength:Int=20,var custom:Boolean=false,
    var gradient:Int=0,var second:Int=0xffd7e5fa.toInt(),var angle:Int=90,var rule:Int=0,var score:String="")
internal data class Book(val layers:MutableList<ArtLayer> = mutableListOf(ArtLayer()),var index:Int=0,
    val paper:Paper=Paper(),val labels:MutableList<String> = MutableList(16){"Label ${it+1}"},val groups:MutableMap<Int,Folder> = linkedMapOf()) {
    val active get()=layers[index]
    fun visible(l:ArtLayer)=l.shown && groups[l.folder]?.shown!=false
    fun frozen(l:ArtLayer)=l.locked || groups[l.folder]?.locked==true
    fun tidy(){
        groups.keys.retainAll(layers.map{it.folder}.toSet())
        for(i in layers.indices)if(i==0 || layers[i-1].folder!=layers[i].folder)layers[i].clipped=false
    }
    fun snapshot()=Book(layers.mapTo(ArrayList()){it.snapshot()},index,paper.copy(),ArrayList(labels),groups.mapValuesTo(linkedMapOf()){it.value.copy()})
    fun bytes()=layers.sumOf{l->(l.buffers?.bytes()?:0L)+l.passes.sumOf{it.pixels?.allocationByteCount?.toLong()?:0L}}
    fun tracks()=layers.flatMap{l->l.passes.flatMap{it.tracks}}
}
internal object Papers {
    val names=arrayOf("Solid","Graph","Dots","Ruled","Isometric","Linen","Grain","Crosses","Blueprint","Diagonal")
    private val cache=object:ThreadLocal<Pair<Paper,Paint>>(){}
    private fun tile(p:Paper):Paint {
        cache.get()?.let{if(it.first==p)return it.second}
        val size=p.pitch
        val w=if(p.pattern==4)(size*1.732f).roundToInt() else size
        val b=Bitmap.createBitmap(w,size,Bitmap.Config.ARGB_8888)
        val c=Canvas(b)
        val ink=Paint(Paint.ANTI_ALIAS_FLAG).apply{
            color=if(p.rule!=0)p.rule else if(Color.red(p.color)*3+Color.green(p.color)*6+Color.blue(p.color)<1300)Color.WHITE else Color.BLACK
            alpha=p.strength*255/100
            strokeWidth=max(1f,size*.018f)
            strokeCap=Paint.Cap.ROUND
        }
        val s=size.toFloat()
        fun line(a:Float,d:Float,e:Float,f:Float)=c.drawLine(a,d,e,f,ink)
        val m=w*.5f
        when(p.pattern){
            1,8->{line(1f,0f,1f,s);line(0f,1f,s,1f)
                if(p.pattern==8){ink.alpha/=3;for(i in 1..3){val t=i*s/4;line(t,0f,t,s);line(0f,t,s,t)}}}
            2->c.drawCircle(m,m,max(1.6f,s*.04f),ink)
            3->line(0f,m,s,m)
            4->{line(0f,0f,2*m,s);line(0f,s,2*m,0f);line(m,0f,m,s);line(0f,0f,0f,s);line(2*m,0f,2*m,s)}
            5->{ink.strokeWidth=1f;for(i in 0 until size step 4){val t=i.toFloat();line(0f,t,s,t);line(t,0f,t,s)}}
            6->{val rng=java.util.Random(43);repeat(size*size/3){ink.alpha=rng.nextInt(2*p.strength+1);c.drawPoint(s*rng.nextFloat(),s*rng.nextFloat(),ink)}}
            7->{line(.7f*m,m,1.3f*m,m);line(m,.7f*m,m,1.3f*m)}
            9->line(0f,s,s,0f)
        }
        return Paint(Paint.FILTER_BITMAP_FLAG).apply{
            shader=BitmapShader(b,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT)
            cache.set(p.copy() to this)
        }
    }
    val checker by lazy{
        val b=Bitmap.createBitmap(32,32,Bitmap.Config.ARGB_8888)
        b.eraseColor(0xffeeeeee.toInt())
        val p=Paint().apply{color=0xffcccccc.toInt()}
        Canvas(b).run{drawRect(0f,0f,16f,16f,p);drawRect(16f,16f,32f,32f,p)}
        Paint().apply{shader=BitmapShader(b,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT)}
    }
    fun draw(c:Canvas,p:Paper,w:Float,h:Float,tint:Int=Color.WHITE,time:Float=0f) {
        if(!p.visible)return
        val base=if(p.custom)p.color else tint
        val fill=Paint(Paint.DITHER_FLAG).apply{color=base}
        if(p.gradient!=0){
            val a=p.angle*PI.toFloat()/180
            val r=(abs(w*cos(a))+abs(h*sin(a)))*.5f
            val dx=r*cos(a);val dy=r*sin(a)
            fill.shader=if(p.gradient==1)LinearGradient(w/2-dx,h/2-dy,w/2+dx,h/2+dy,base,p.second,Shader.TileMode.CLAMP)
                else RadialGradient(w/2,h/2,hypot(w,h)/2,base,p.second,Shader.TileMode.CLAMP)
        }
        c.drawRect(0f,0f,w,h,fill)
        Scores.background(c,p.score,w,h,time)
        if(p.pattern!=0)c.drawRect(0f,0f,w,h,tile(p))
    }
}

internal object Layers {
    val names=arrayOf("Normal","Alpha Mask","Inverse Alpha Mask","Darken","Multiply","Color Burn","Linear Burn","Lighten",
        "Screen","Color Dodge","Linear Dodge (Add)","Glow","Soft Glow","Overlay","Soft Light","Hard Light",
        "Hue","Saturation","Color","Luminosity","Difference","Exclusion")
    private fun paint(l:ArtLayer):Paint=Paint().apply{
        alpha=(l.opacity*255+50)/100
        if(Build.VERSION.SDK_INT>=29)blendMode=when(l.blend){
            1->BlendMode.DST_IN;2->BlendMode.DST_OUT;3->BlendMode.DARKEN;4->BlendMode.MULTIPLY
            5->BlendMode.COLOR_BURN;7->BlendMode.LIGHTEN;8->BlendMode.SCREEN;9->BlendMode.COLOR_DODGE
            10->BlendMode.PLUS;13->BlendMode.OVERLAY;14->BlendMode.SOFT_LIGHT;15->BlendMode.HARD_LIGHT
            16->BlendMode.HUE;17->BlendMode.SATURATION;18->BlendMode.COLOR;19->BlendMode.LUMINOSITY
            20->BlendMode.DIFFERENCE;21->BlendMode.EXCLUSION;else->BlendMode.SRC_OVER
        }else xfermode=PorterDuffXfermode(when(l.blend){
            1->PorterDuff.Mode.DST_IN;2->PorterDuff.Mode.DST_OUT;3,5,6->PorterDuff.Mode.DARKEN
            4->PorterDuff.Mode.MULTIPLY;7->PorterDuff.Mode.LIGHTEN;8,9,12->PorterDuff.Mode.SCREEN
            10,11->PorterDuff.Mode.ADD;13->PorterDuff.Mode.OVERLAY;else->PorterDuff.Mode.SRC_OVER
        })
    }
    fun layer(c:Canvas,p:SketchProjectState,l:ArtLayer,t:Float,vm:BrushShaderVM,
              mesh:MotionMesh?=null,scale:Float=1f,draw:((Bitmap)->Unit)?=null) {
        val w=p.width.toFloat();val h=p.height.toFloat()
        if(l.draft!=null || l.passes.any{it.warps.isNotEmpty()}){
            // Preserve the original mesh path for whole-layer affine changes.
            val whole=l.draft?:l.passes.last().warps.singleOrNull()
            if(whole!=null && whole.mask==null && whole.pins.isEmpty() &&
                l.passes.sumOf{it.warps.size}==(if(l.draft==null)1 else 0)){
                val save=c.save()
                try{
                    c.concat(whole.matrix)
                    c.clipRect(0f,0f,w,h)
                    val zoom=scale*whole.matrix.mapRadius(1f)
                    for(pass in l.passes)renderPass(c,p,pass,t,vm,mesh,zoom,null)
                }finally{c.restoreToCount(save)}
                return
            }
            val pool=l.buffers?:WarpBuffers().also{l.buffers=it}
            var side=false
            var image=pool.image(side,p.width,p.height)
            image.eraseColor(0)
            fun deform(warp:LiveWarp){
                side=!side
                val next=pool.image(side,p.width,p.height)
                warp.draw(image,next)
                image=next
            }
            for(pass in l.passes){
                renderPass(Canvas(image),p,pass,t,vm,null,1f,null)
                for(warp in pass.warps)deform(warp)
            }
            l.draft?.let{deform(it)}
            c.drawBitmap(image,0f,0f,Paint(3))
            return
        }
        for(pass in l.passes)renderPass(c,p,pass,t,vm,mesh,scale,draw)
    }
    private fun renderPass(c:Canvas,p:SketchProjectState,pass:Pass,t:Float,vm:BrushShaderVM,mesh:MotionMesh?,scale:Float,draw:((Bitmap)->Unit)?){
            val w=p.width.toFloat();val h=p.height.toFloat()
            val clip=pass.cut?.let{path->c.save().also{c.clipPath(path)}}
            val save=if(pass.op==0)0 else c.saveLayer(0f,0f,w,h,Paint().apply{
                xfermode=PorterDuffXfermode(if(pass.op==1)PorterDuff.Mode.SRC_ATOP else PorterDuff.Mode.DST_OUT)})
            pass.pixels?.let{if(draw!=null)draw(it) else c.drawBitmap(it,0f,0f,null)}
            if(pass.tracks.isNotEmpty()){
                if(Build.VERSION.SDK_INT>=34 && mesh!=null)
                    mesh.render(c,pass.tracks,pass.pixels?:p.ensureCanvasBitmap(),t,scale,true)
                else vm.motion.render(c,null,pass.tracks,pass.pixels,t)
            }
            if(save!=0)c.restoreToCount(save)
            if(clip!=null)c.restoreToCount(clip)
    }
    fun compose(c:Canvas,p:SketchProjectState,t:Float,vm:BrushShaderVM,tint:Int=Color.WHITE,mesh:MotionMesh?=null,
                scale:Float=1f,draw:((Bitmap)->Unit)?=null,output:Bitmap?=null) {
        val w=p.width.toFloat();val h=p.height.toFloat()
        val nested=p.book.layers.any{it.folder!=0 || it.clipped}
        val special=p.book.groups.values.any{needsPixels(it.blend)} ||
            p.book.layers.any{it.shown && (needsPixels(it.blend) || it.clipped && it.blend!=0)}
        if(special && output==null){
            val image=p.compositeBuffer()
            image.eraseColor(0)
            compose(Canvas(image),p,t,vm,tint,output=image)
            if(draw!=null)draw(image) else c.drawBitmap(image,0f,0f,null)
            return
        }
        val isolate=output==null && (p.book.groups.values.any{it.blend!=0} || p.book.layers.any{it.shown && it.blend!=0})
        val stack=if(isolate)c.saveLayer(0f,0f,w,h,null) else 0
        Papers.draw(c,p.book.paper,w,h,tint,t)
        if(nested && !special){
            // Keep ordinary groups and clipping chains on the GPU. Save the
            // base's alpha before applying the group or base blend to its parent.
            val layers=p.book.layers
            var i=0
            while(i<layers.size){
                val folder=layers[i].folder
                val g=p.book.groups[folder]
                var end=i+1
                while(end<layers.size && layers[end].folder==folder)end++
                if(g!=null && (!g.shown || g.opacity==0)){i=end;continue}
                val groupSave=if(g!=null)c.saveLayer(0f,0f,w,h,paint(ArtLayer(opacity=g.opacity,blend=g.blend))) else 0
                while(i<end){
                    val base=layers[i++]
                    var next=i
                    while(next<end && layers[next].clipped)next++
                    if(base.shown && base.opacity>0){
                        val solo=next>i || base.blend!=0 || base.opacity<100 ||
                            base.passes.any{it.op!=0 || it.tracks.any{st->st.isErase}}
                        val baseSave=if(solo)c.saveLayer(0f,0f,w,h,paint(base)) else 0
                        layer(c,p,base,t,vm,mesh,scale,draw)
                        for(j in i until next){
                            val clip=layers[j]
                            if(!clip.shown || clip.opacity==0)continue
                            val clipSave=c.saveLayer(0f,0f,w,h,Paint().apply{
                                alpha=(clip.opacity*255+50)/100
                                xfermode=PorterDuffXfermode(PorterDuff.Mode.SRC_ATOP)
                            })
                            layer(c,p,clip,t,vm,mesh,scale,draw)
                            c.restoreToCount(clipSave)
                        }
                        if(solo)c.restoreToCount(baseSave)
                    }
                    i=next
                }
                if(g!=null)c.restoreToCount(groupSave)
                i=end
            }
            if(isolate)c.restoreToCount(stack)
            return
        }
        if(nested && output!=null){
            stacked(output,p,t,vm)
            return
        }
        for(l in p.book.layers){
            if(!l.shown || l.opacity==0)continue
            if(output!=null && needsPixels(l.blend)){
                val src=effectBuffer(output)
                src.eraseColor(0)
                val sc=Canvas(src)
                sc.scale(output.width/w,output.height/h)
                layer(sc,p,l,t,vm)
                combine(output,src,l.blend,l.opacity)
                continue
            }
            val solo=l.opacity!=100 || l.blend!=0 || l.passes.any{it.op!=0 || it.tracks.any{st->st.isErase}}
            val save=if(solo)c.saveLayer(0f,0f,w,h,paint(l)) else 0
            layer(c,p,l,t,vm,mesh,scale,draw)
            if(solo)c.restoreToCount(save)
        }
        if(isolate)c.restoreToCount(stack)
    }
    private fun needsPixels(m:Int)=m in specials || Build.VERSION.SDK_INT<29 && (m==4 || m==5 || m==9 || m>=14)
    private fun nonsep(d:Int,s:Int,m:Int,k:Int):Float{
        fun col(c:Int)=floatArrayOf(Color.red(c)/255f,Color.green(c)/255f,Color.blue(c)/255f)
        fun lum(c:FloatArray)=.3f*c[0]+.59f*c[1]+.11f*c[2]
        val a=col(d);val b=col(s)
        val r=if(m==16 || m==18)b else a
        val l=lum(if(m==19)b else a)
        if(m<=17){
            val other=if(m==16)a else b
            val sat=other.maxOrNull()!!-other.minOrNull()!!
            val lo=r.minOrNull()!!;val range=r.maxOrNull()!!-lo
            for(i in r.indices)r[i]=(r[i]-lo)*sat/max(.00001f,range)
        }
        val offset=l-lum(r)
        val lo=r.minOrNull()!!+offset;val hi=r.maxOrNull()!!+offset
        var v=r[2-k/8]+offset
        if(lo<0)v=l+(v-l)*l/(l-lo)
        if(hi>1)v=l+(v-l)*(1-l)/(hi-l)
        return v.coerceIn(0f,1f)
    }
    // A group has its own isolated buffer. A chain of clipped layers inherits the
    // base coverage once, including on partially transparent edges.
    private fun stacked(out:Bitmap,p:SketchProjectState,t:Float,vm:BrushShaderVM){
        val stack=p.book.layers
        fun blank()=Bitmap.createBitmap(out.width,out.height,Bitmap.Config.ARGB_8888)
        fun render(b:Bitmap,l:ArtLayer){
            val c=Canvas(b);c.scale(b.width.toFloat()/p.width,b.height.toFloat()/p.height)
            layer(c,p,l,t,vm)
        }
        fun lay(dst:Bitmap,b:Bitmap,l:ArtLayer){
            if(l.opacity==0)return
            if(needsPixels(l.blend))combine(dst,b,l.blend,l.opacity)
            else Canvas(dst).drawBitmap(b,0f,0f,paint(l))
        }
        fun range(dst:Bitmap,start:Int,end:Int){
            var i=start
            val src=blank()
            while(i<end){
                val base=stack[i++]
                var next=i
                while(next<end && stack[next].clipped)next++
                if(base.shown && base.opacity>0){
                    src.eraseColor(0);render(src,base)
                    if(next>i){
                        val mask=src.extractAlpha()
                        val tmp=blank()
                        val row=IntArray(src.width)
                        for(y in 0 until src.height){
                            src.getPixels(row,0,row.size,0,y,row.size,1)
                            for(x in row.indices)row[x]=row[x] or -16777216
                            src.setPixels(row,0,row.size,0,y,row.size,1)
                        }
                        for(j in i until next){
                            val item=stack[j]
                            if(item.shown){tmp.eraseColor(0);render(tmp,item);lay(src,tmp,item)}
                        }
                        Canvas(src).drawBitmap(mask,0f,0f,Paint().apply{xfermode=PorterDuffXfermode(PorterDuff.Mode.DST_IN)})
                        tmp.recycle();mask.recycle()
                    }
                    lay(dst,src,base)
                }
                i=next
            }
            src.recycle()
        }
        var i=0
        while(i<stack.size){
            val id=stack[i].folder
            var end=i+1
            while(end<stack.size && stack[end].folder==id)end++
            val g=p.book.groups[id]
            if(g==null)range(out,i,end)
            else if(g.shown && g.opacity>0){
                val group=blank()
                range(group,i,end)
                lay(out,group,ArtLayer(opacity=g.opacity,blend=g.blend))
                group.recycle()
            }
            i=end
        }
    }
    private val specials=intArrayOf(6,11,12)
    private val scratch=ThreadLocal<java.lang.ref.WeakReference<Bitmap>>()
    private fun effectBuffer(dest:Bitmap):Bitmap{
        scratch.get()?.get()?.let{if(it.width==dest.width && it.height==dest.height && !it.isRecycled)return it}
        return Bitmap.createBitmap(dest.width,dest.height,Bitmap.Config.ARGB_8888).also{scratch.set(java.lang.ref.WeakReference(it))}
    }
    fun combine(dst:Bitmap,src:Bitmap,mode:Int,opacity:Int){
        if(mode in specials && InkCore.available){InkCore.blend(dst,src,mode,opacity);return}
        val a=IntArray(dst.width);val b=IntArray(dst.width)
        for(y in 0 until dst.height){
            dst.getPixels(a,0,a.size,0,y,a.size,1);src.getPixels(b,0,b.size,0,y,b.size,1)
            for(x in a.indices){
                val f=(b[x] ushr 24)*opacity/25500f
                if(f==0f)continue
                val d=(a[x] ushr 24)/255f;val alpha=f+d*(1-f)
                fun ch(shift:Int):Int{
                    val v=((a[x] ushr shift) and 255)/255f;val u=((b[x] ushr shift) and 255)/255f
                    val glow=min(1f,u*u/max(.001f,1-v))
                    val mix=when(mode){
                        4->u*v
                        5->if(v>=1f)1f else 1f-min(1f,(1-v)/max(.00001f,u))
                        6->max(0f,u+v-1)
                        9->if(v<=0f)0f else min(1f,v/max(.00001f,1-u))
                        11->glow
                        12->(glow+v+u-u*v)*.5f
                        14->if(u<=.5f)v-(1-2*u)*v*(1-v) else v+(2*u-1)*((if(v<=.25f)((16*v-12)*v+4)*v else sqrt(v))-v)
                        15->if(u<=.5f)2*u*v else 1-2*(1-u)*(1-v)
                        in 16..19->nonsep(a[x],b[x],mode,shift)
                        20->abs(v-u)
                        else->u+v-2*u*v
                    }
                    return (((1-f)*d*v+(1-d)*f*u+d*f*mix)*255/alpha).roundToInt().coerceIn(0,255) shl shift
                }
                a[x]=((alpha*255).roundToInt() shl 24) or ch(16) or ch(8) or ch(0)
            }
            dst.setPixels(a,0,a.size,0,y,a.size,1)
        }
    }
}

internal fun SketchProjectState.frame(b:Bitmap,t:Float,vm:BrushShaderVM,opaque:Boolean=false,tint:Int=Color.WHITE){
    b.eraseColor(0)
    val c=Canvas(b)
    c.scale(b.width.toFloat()/width,b.height.toFloat()/height)
    Layers.compose(c,this,t,vm,tint,output=b)
    if(opaque)c.drawColor(Color.WHITE,PorterDuff.Mode.DST_OVER)
}
