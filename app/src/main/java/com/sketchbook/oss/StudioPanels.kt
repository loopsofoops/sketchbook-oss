package com.sketchbook.oss

import android.app.AlertDialog
import android.content.Context
import android.graphics.*
import android.view.*
import android.widget.*
import kotlin.math.*

internal class StudioPanels(private val host:SketchWorkspaceView){
    private val ctx get()=host.context
    private val doc get()=host.project
    private val book get()=doc.book
    private val prefs=ctx.getSharedPreferences("studio",Context.MODE_PRIVATE)
    var names=prefs.getBoolean("names",false)
    var open=false
    private var pinned=false
    var tool=0
    var symmetry=0
    val copies get()=when(symmetry){0->1;1,2->2;3->4;4->6;else->12}
    private var guide=0
    private val ink=Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val icon=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE;strokeCap=Paint.Cap.ROUND;strokeJoin=Paint.Join.ROUND;strokeWidth=4.5f}
    private val blue=0xff1677db.toInt()
    private val dark=0xff374150.toInt()
    private val labels="e63854 ff7143 f4a522 f7d436 99c231 20aa68 04a99e 00bde7 2277ea 4344ac 8d52df c934ae ed77a0 956047 8d97a7 283449".split(" ").map{Color.parseColor("#$it")}
    private var start=0f
    private var down=0f
    private var scroll=0f
    private var last=0f
    private var captured=false
    private val thumbs=java.util.IdentityHashMap<ArtLayer,Bitmap>()
    private val vm by lazy{BrushShaderVM()}
    private val row get()=if(names)266f else 224f
    private val height get()=(host.height*1080f/max(1,host.width)-355f).coerceAtLeast(310f)
    private val gap get()=max(0f,height-110f-row*book.layers.size-283f)
    private fun clamp() {scroll=scroll.coerceIn(0f,max(0f,110f+row*book.layers.size+283f-height))}
    fun invalidateThumbs(){thumbs.clear();clamp();host.invalidate()}
    fun reset(){open=false;pinned=false;scroll=0f;captured=false;tool=0;symmetry=0;guide=0;host.brushAndColorModal.editingPaper=false;invalidateThumbs()}
    fun toggle(){open=!open;captured=false;invalidateThumbs()}
    fun toggleNames(){names=!names;prefs.edit().putBoolean("names",names).apply();host.showBanner("Layer names "+if(names)"on" else "off");invalidateThumbs()}

    // Isolate one layer, excluding the paper and guides. Clamp the square to the page.
    private fun thumb(l:ArtLayer,t:Float):Bitmap=thumbs[l]?:run{
        val ratio=min(1f,448f/max(doc.width,doc.height))
        val w=max(1,(doc.width*ratio).roundToInt());val h=max(1,(doc.height*ratio).roundToInt())
        val b=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        val c=Canvas(b);c.scale(w.toFloat()/doc.width,h.toFloat()/doc.height)
        Layers.layer(c,doc,l,t,vm)
        val row=IntArray(w);var x0=w;var y0=h;var x1=-1;var y1=-1
        for(y in 0 until h){
            b.getPixels(row,0,w,0,y,w,1)
            for(x in row.indices)if(row[x] ushr 24>0){
                x0=min(x0,x);y0=min(y0,y);x1=max(x1,x);y1=y
            }
        }
        val result=Bitmap.createBitmap(196,196,Bitmap.Config.ARGB_8888)
        if(x1>=0){
            val side=ceil(max(x1-x0+1,y1-y0+1)*1.12).toInt().coerceAtLeast(4)
            val rw=min(w,side);val rh=min(h,side)
            val x=((x0+x1-rw+1)/2).coerceIn(0,w-rw);val y=((y0+y1-rh+1)/2).coerceIn(0,h-rh)
            val k=98f/side
            Canvas(result).drawBitmap(b,Rect(x,y,x+rw,y+rh),RectF(98-rw*k,98-rh*k,98+rw*k,98+rh*k),Paint(Paint.FILTER_BITMAP_FLAG))
        }
        b.recycle()
        if(thumbs.size>24)thumbs.clear()
        thumbs[l]=result;result
    }

    private fun eye(c:Canvas,x:Float,y:Float,on:Boolean){
        ink.color=0xf5ffffff.toInt();c.drawCircle(x,y,33f,ink)
        icon.color=if(on)dark else Color.GRAY
        c.drawPath(Path().apply{moveTo(x-21,y);quadTo(x,y-28,x+21,y);quadTo(x,y+28,x-21,y)},icon)
        ink.color=icon.color;c.drawCircle(x,y,7f,ink)
        if(!on)c.drawLine(x-19,y-19,x+19,y+19,icon)
    }
    private fun alpha(c:Canvas,x:Float,y:Float,on:Boolean){
        ink.color=if(on)blue else Color.WHITE;c.drawCircle(x,y,33f,ink)
        if(on){
            ink.color=Color.WHITE;icon.color=Color.WHITE
            c.drawRect(x-15,y-2,x+15,y+19,ink)
            c.drawRect(x-10,y-17,x+10,y+7,icon)
            ink.color=blue;c.drawCircle(x,y+8,3.5f,ink)
        }else for(j in 0..3)for(i in 0..3){
            ink.color=if((i+j)%2==0)dark else 0xffdce1e7.toInt()
            val a=x-18+9*i;val b=y-18+9*j;c.drawRect(a,b,a+9,b+9,ink)
        }
    }
    fun draw(c:Canvas,sx:Float,t:Float){
        if(!open)return
        clamp()
        c.save();c.scale(sx,sx);c.translate(815f,147f)
        ink.color=0x26000000;c.drawRect(-5f,4f,254f,height+10f,ink)
        ink.color=0xfff5f6f8.toInt();c.drawRect(0f,0f,249f,height,ink)
        ink.color=if(pinned)blue else 0xffe4e9ef.toInt();c.drawCircle(54f,52f,37f,ink)
        icon.color=if(pinned)Color.WHITE else dark
        c.save();c.rotate(if(pinned)0f else 35f,54f,52f)
        c.drawPath(Path().apply{moveTo(39f,34f);lineTo(69f,34f);moveTo(44f,34f);lineTo(44f,49f);lineTo(36f,57f);lineTo(72f,57f);lineTo(64f,49f);lineTo(64f,34f);moveTo(54f,57f);lineTo(54f,75f)},icon)
        c.restore()
        icon.color=dark;c.drawLine(172f,52f,216f,52f,icon);c.drawLine(194f,30f,194f,74f,icon)
        Marks.draw(c,"layers",121f,52f,51f,dark)
        c.save();c.clipRect(0f,105f,249f,height-283f)
        var y=110f+gap-scroll
        ink.textAlign=Paint.Align.LEFT;ink.textSize=30f;ink.typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        for(i in book.layers.indices.reversed()){
            if(y+row>105f && y<height){
                val l=book.layers[i]
                if(i==book.index){ink.color=0xffcfe5ff.toInt();c.drawRect(7f,y,242f,y+row-4,ink)}
                ink.textSize=30f
                if(names){
                    ink.color=dark
                    val label=l.name.take(ink.breakText(l.name,true,201f,null))
                    c.drawText(label,22f,y+35f,ink)
                }
                val top=y+12+(if(names)42 else 0)
                val r=RectF(25f,top,224f,top+199f)
                c.drawRect(r,Papers.checker)
                ink.color=Color.WHITE;ink.alpha=if(l.shown)255 else 85
                c.drawBitmap(thumb(l,t),null,r,ink);ink.alpha=255
                icon.color=if(l.label>0)labels[l.label-1] else if(i==book.index)blue else 0xffc8cdd5.toInt()
                icon.strokeWidth=if(l.label>0)8f else 4f;c.drawRect(r,icon);icon.strokeWidth=4.5f
                eye(c,56f,top+32,book.visible(l))
                alpha(c,191f,top+166,l.preserve)
                if(book.frozen(l))alpha(c,191f,top+32,true)
                if(l.folder!=0){ink.color=labels[(l.folder-1)%labels.size];c.drawRect(10f,y,18f,y+row-4,ink)}
                if(l.opacity!=100){
                    ink.color=0xd4293038.toInt();c.drawRect(87f,top+6,158f,top+46,ink)
                    ink.color=Color.WHITE;ink.textSize=23f;c.drawText(l.opacity.toString()+"%",98f,top+34,ink)
                }
                if(l.clipped)Marks.draw(c,"clip",55f,top+100f,48f,blue)
                if(l.lettering!=null)Marks.draw(c,"text",55f,top+166f,42f,dark)
                val grip=if(i==book.index || drag==i)blue else 0xe6414850.toInt()
                ink.color=grip;c.drawRect(68f,top+148,162f,top+204,ink)
                ink.color=Color.WHITE;ink.textSize=23f;ink.textAlign=Paint.Align.CENTER
                c.drawText("DRAG",115f,top+193,ink)
                for(j in 0..1)c.drawRect(91f,top+156+j*7,139f,top+159+j*7,ink)
                ink.textAlign=Paint.Align.LEFT
                if(drag>=0 && i==target){icon.color=blue;icon.strokeWidth=8f;c.drawRect(8f,y+4,241f,y+row-8,icon);icon.strokeWidth=4.5f}
                if(l.animated()){ink.color=blue;c.drawCircle(55f,top+167,18f,ink);ink.color=Color.WHITE;c.drawPath(Path().apply{
                    moveTo(50f,top+159);lineTo(63f,top+167);lineTo(50f,top+175);close()},ink)}
            }
            y+=row
        }
        c.restore()
        c.save()
        y=height-283f
        ink.color=0xffdedede.toInt();c.drawRect(0f,y,249f,y+2,ink)
        val rect=RectF(25f,y+12f,224f,y+137f)
        c.drawRect(rect,Papers.checker)
        c.save();c.translate(rect.left,rect.top);c.clipRect(0f,0f,199f,125f)
        Papers.draw(c,book.paper,199f,125f,host.modEngine.resolveUiPalette().paperTint);c.restore()
        icon.color=0xffc8ccd3.toInt();c.drawRect(rect,icon)
        eye(c,56f,y+44,book.paper.visible)
        ink.color=0xc632363c.toInt();c.drawRect(33f,y+81f,216f,y+130f,ink)
        ink.color=Color.WHITE;ink.textSize=26f;c.drawText("Background",48f,y+115f,ink)
        SketchIcons.drawTopIcon6ColorWheel(c,72f,y+209f,124f)
        Marks.draw(c,"adjust",184f,y+209f,63f,dark)
        ink.color=0xffd5d5d5.toInt();c.drawRect(126f,y+166,128f,y+252,ink)
        c.restore()
        if(drag in book.layers.indices){
            ink.textSize=27f;ink.color=0xf02a2a2a.toInt()
            c.drawRect(-460f,0f,0f,105f,ink)
            ink.color=Color.WHITE;c.drawText("Drag up or down to move",-439f,42f,ink)
            c.drawText("Slide left to swap",-439f,81f,ink)
            val a=dragY.coerceIn(120f,height-70)
            ink.color=0xee23272c.toInt();c.drawRect(-290f,a-72,-6f,a+72,ink)
            val r=RectF(-275f,a-52,-171f,a+52)
            c.drawRect(r,Papers.checker);c.drawBitmap(thumb(book.layers[drag],t),null,r,ink)
            ink.color=Color.WHITE;ink.textSize=36f;c.drawText(if(swap)"Swap" else "Move",-145f,a+12f,ink)
        }
        c.restore()
    }
    private var held=-1
    private var drag=-1
    private var target=-1
    private var swap=false
    private var dragY=0f
    private val lift=Runnable{
        if(captured && held in book.layers.indices){
            drag=held;target=held
            host.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            host.invalidate()
        }
    }
    private fun slot(y:Float)=book.layers.lastIndex-floor((y+scroll-110-gap)/row).toInt()
    fun touch(e:MotionEvent,sx:Float):Boolean{
        val x=e.x/sx-815;val y=e.y/sx-147
        if(e.actionMasked==MotionEvent.ACTION_DOWN){
            captured=open && x in 0f..249f && y in 0f..height
            if(!captured && open && !pinned && !(e.y/sx<131 && e.x/sx in 810f..945f)){
                open=false;host.invalidate()
            }
            start=y;down=x;last=scroll;drag=-1;swap=false;held=-1
            if(captured && y>=110 && y<height-283 && slot(y) in book.layers.indices){
                held=slot(y);dragY=y
                if(x in 60f..163f && (y+scroll-110-gap)%row>row-90)lift.run()
                else host.postDelayed(lift,320)
            }
        }
        if(!captured)return false
        if(e.pointerCount>1 || e.actionMasked==MotionEvent.ACTION_CANCEL){
            host.removeCallbacks(lift);drag=-1;held=-1
            if(e.actionMasked==MotionEvent.ACTION_CANCEL)captured=false
            host.invalidate();return true
        }
        if(e.actionMasked==MotionEvent.ACTION_MOVE && start>105f && start<height-283f){
            if(abs(y-start)>20 || abs(x-down)>20)host.removeCallbacks(lift)
            if(drag>=0){
                if(y<172)scroll-=28 else if(y>height-325)scroll+=28
                clamp();dragY=y;swap=x<0
                target=slot(y).coerceIn(book.layers.indices)
            }else{scroll=last+start-y;clamp()}
            host.invalidate()
        }
        if(e.actionMasked==MotionEvent.ACTION_UP){
            host.removeCallbacks(lift);captured=false
            if(drag>=0){
                val from=drag;drag=-1
                if(target!=from)reorder(from,target,swap)
                host.invalidate();return true
            }
            if(abs(y-start)>28f || abs(x-down)>32f)return true
            host.stopAgents()
            if(y<=105f)when{
                x<87f->pinned=!pinned
                x<158f->addMenu()
                else->safe{addPixels(blank(),"Layer "+(book.layers.size+1))}
            }else if(y>=height-283f){
                val local=y-height+283
                when{
                    local<92f && x<92f->change("paper visibility"){book.paper.visible=!book.paper.visible}
                    local>147 && x>126->background()
                    else->host.brushAndColorModal.paperMenu()
                }
            }else{
                val pos=y+scroll-110-gap
                val idx=slot(y)
                if(idx in book.layers.indices){
                    val l=book.layers[idx];val local=pos%row-(if(names)42 else 0)
                    when{
                        x<95 && local in 0f..92f->change("visibility"){l.shown=!l.shown}
                        x>145 && local>130 && !book.frozen(l)->change("preserve"){l.preserve=!l.preserve}
                        idx==book.index->settings()
                        else->{doc.select(idx);host.session.changed()}
                    }
                }
            }
            host.invalidate()
        }
        return true
    }
    private fun reorder(from:Int,to:Int,exchange:Boolean){
        val layers=book.layers
        if(from !in layers.indices || to !in layers.indices || from==to)return
        if(book.frozen(layers[from]) || book.frozen(layers[to])){host.showBanner("Unlock layers to move them");return}
        change("reorder"){
            val f=layers[from].folder;val g=layers[to].folder
            if(exchange){
                java.util.Collections.swap(layers,from,to)
                layers[from].folder=f;layers[to].folder=g
            }else{
                val item=layers.removeAt(from)
                item.folder=g;layers.add(to,item)
            }
            doc.select(to)
        }
    }
    private fun safe(job:()->Unit){
        try{job()}catch(e:OutOfMemoryError){RunLog.error("layer memory",e);host.showBanner("Not enough memory")}
    }
    fun change(action:String,op:()->Unit){
        if(host.isSavingInProgress)return
        host.stopAgents();doc.pushUndoSnapshot();op();book.tidy();doc.isDirty=true
        invalidateThumbs();host.session.changed();host.desk.lapse.capture();RunLog.event("layer $action index=${book.index} count=${book.layers.size}")
    }
    private fun ask(title:String,go:()->Unit){
        val p=Palette(host,title,"Undo is available after this edit.")
        p.button("Cancel",false){};p.button("Continue",true,go);p.show()
    }
    fun addPixels(b:Bitmap,name:String,kind:String="Paint",lettering:Lettering?=null){
        check(doc.canAdd() && book.layers.size<128){"Layer memory limit"}
        val l=ArtLayer(name.take(96),passes=mutableListOf(Pass(b)),folder=doc.active.folder,kind=kind,lettering=lettering)
        change("add"){book.layers.add(book.index+1,l);doc.select(book.index+1)}
        scroll=max(0f,(book.layers.lastIndex-book.index)*row);clamp()
    }
    private fun addMenu(){
        val p=Palette(host,"Add layer","Inserted above the active layer")
        fun fresh(name:String,kind:String="Paint",mode:Int=0,clip:Boolean=false){
            addPixels(blank(),name,kind);doc.active.blend=mode;doc.active.clipped=clip
        }
        p.grid(listOf(
            Card("Paint","pen"){fresh("Layer "+(book.layers.size+1))},
            Card("Image","image"){(ctx as? MainActivity)?.importLayer()},
            Card("Text","text"){host.desk.textAt(PointF(doc.width*.5f,doc.height*.5f))},
            Card("Clipping mask","clip"){fresh("Clipped paint",clip=true)},
            Card("Alpha mask","alpha"){fresh("Alpha mask","Mask",1)},
            Card("Inverse mask","hidden"){fresh("Inverse mask","Mask",2)},
            Card("Group","group"){groupMenu()},
            Card("Solid color","fill"){addPixels(blank().apply{eraseColor(host.brushAndColorModal.colorState.currentColor)},"Color fill")},
            Card("Visible copy","layers"){addPixels(host.desk.composite(),"Visible copy","Image")}
        ))
        p.show()
    }
    fun settings(){
        val l=doc.active;val at=book.index
        val d=host.desk;val unlocked=!book.frozen(l)
        val f=book.groups[l.folder]
        val p=Palette(host,l.name,"${at+1} / ${book.layers.size}    •    "+(if(l.animated())"Motion" else l.kind)+(f?.let{"    /    "+it.name}?:""))
        val lower=book.layers.getOrNull(at-1)
        val canMerge=unlocked && lower!=null && !book.frozen(lower) && lower.folder==l.folder && lower.shown && l.shown
        val hidden=book.layers.filter{!it.shown && !book.frozen(it)}
        p.grid(listOf(
            Card("Copy","copy"){d.copy(false)},
            Card("Cut","cut",enabled=unlocked){d.copy(true)},
            Card("Paste","paste",enabled=d.clipboard!=null){d.paste()},
            Card("Duplicate","duplicate"){
                check(doc.canAdd(l.passes.size) && book.layers.size<128){"Layer memory limit"}
                val clone=l.copy(name=l.name.take(89)+" copy",locked=false,passes=l.passes.mapTo(ArrayList()){pass->
                    Pass(pass.pixels?.copy(Bitmap.Config.ARGB_8888,true),pass.tracks.mapTo(ArrayList()){it.deepCopy()},pass.op).inherit(pass)})
                change("duplicate"){book.layers.add(at+1,clone);doc.select(at+1)}
            },
            Card("Clear","clear",enabled=unlocked){ask("Clear this layer?"){d.clearLayer()}},
            Card("Merge down","merge",enabled=canMerge){merge()},
            Card("Delete hidden","hidden",enabled=hidden.isNotEmpty() && hidden.size<book.layers.size){
                ask("Delete "+hidden.size+" hidden layers?"){change("delete hidden"){
                    book.layers.removeAll{!it.shown && !book.frozen(it)}
                    doc.select(max(0,book.layers.indexOfFirst{it===l}))
                }}
            },
            Card("Delete","trash",enabled=unlocked && book.layers.size>1){ask("Delete "+l.name+"?"){
                change("delete"){book.layers.removeAt(at);doc.select(min(at,book.layers.lastIndex))}
            }},
            Card(if(l.locked)"Unlock" else "Lock layer","lock",l.locked){change("lock"){l.locked=!l.locked}},
            Card("Lock alpha","alpha",l.preserve,unlocked){change("preserve"){l.preserve=!l.preserve}},
            Card("Adjust","adjust",enabled=unlocked){Effects.menu(host)},
            Card("Clip to base","clip",l.clipped,unlocked && lower!=null && lower.folder==l.folder){change("clip"){l.clipped=!l.clipped}},
            Card(if(f==null)"Make group" else "Group","group",f!=null){groupMenu()},
            Card("Rename","text"){host.showSimpleInputModal("Layer name",l.name){name->if(name.isNotBlank())change("name"){l.name=name.take(96)}}},
            Card("Transform","move",enabled=unlocked){d.transform()},
            Card(if(l.shown)"Hide" else "Show","hidden",!l.shown){change("visible"){l.shown=!l.shown}}
        ),4)
        var first=true
        p.slider("Opacity",l.opacity,0,100,"%"){v->
            if(first){change("opacity"){l.opacity=v};first=false}else{l.opacity=v;host.session.changed()}
        }
        p.row("Blending",Layers.names[l.blend],"shape"){blend(l.blend){l.blend=it}}
        p.row("Color label",if(l.label==0)"None" else "",swatch=labels.getOrNull(l.label-1)?:Color.WHITE){label(l)}
        if(l.lettering!=null && unlocked)p.row("Edit type",code="text"){d.textAt(PointF(),l.lettering)}
        p.section("Layer options")
        p.grid(listOf(
            Card("Solo / all","hidden"){change("solo"){val all=l.shown && book.layers.count{it.shown}==1;book.layers.forEach{it.shown=all || it===l}}},
            Card("Rasterize","image",enabled=unlocked){ask("Keep only the current frame?"){d.replacePixels(d.layerImage())}},
            Card("Flip across","flip",enabled=unlocked){flip(l,true)},
            Card("Flip down","swap",enabled=unlocked){flip(l,false)},
            Card("Layer names","text",names){toggleNames()},
            Card("Add type","add"){addMenu()}
        ))
        p.show()
    }
    private fun blend(current:Int,set:(Int)->Unit){
        val p=Palette(host,"Blend mode",up={settings()})
        Layers.names.forEachIndexed{i,n->
            when(i){0->p.section("Composite");3->p.section("Darken");7->p.section("Lighten");13->p.section("Contrast");16->p.section("Color");20->p.section("Difference")}
            p.row(n,on=i==current){change("blend"){set(i)}}
        }
        p.show()
    }
    private fun merge(){
        val at=book.index;val top=doc.active;val bottom=book.layers[at-1]
        if(top.blend==0 && bottom.blend==0 && top.opacity==100 && bottom.opacity==100 &&
            !top.clipped && !bottom.clipped && top.passes.none{it.warps.isNotEmpty() || it.op!=0 || it.tracks.any{st->st.isErase}}){
            change("merge"){bottom.passes.addAll(top.passes);bottom.lettering=null;bottom.kind="Paint";book.layers.removeAt(at);doc.select(at-1)}
        }else ask("Merge as pixels at the current frame?"){
            val b=blank()
            val temp=SketchProjectState("Merge",doc.width,doc.height)
            temp.book=Book(mutableListOf(bottom.copy(folder=0,clipped=false),top.copy(folder=0)),paper=Paper(visible=false))
            temp.frame(b,host.now(),vm)
            change("merge"){
                book.layers[at-1]=ArtLayer(bottom.name,folder=bottom.folder,passes=mutableListOf(Pass(b)),clipped=bottom.clipped)
                book.layers.removeAt(at);doc.select(at-1)
            }
        }
    }
    private fun groupMenu(){
        val l=doc.active;val at=book.index;val id=l.folder;val g=book.groups[id]
        val p=Palette(host,g?.name?:"Layer group","Grouped layers blend together before compositing.",up={settings()})
        val members=book.layers.indices.filter{book.layers[it].folder==id}
        if(g==null){
            fun make(below:Boolean){
                change("group"){
                    val key=(book.groups.keys.maxOrNull()?:0)+1
                    book.groups[key]=Folder("Group $key");l.folder=key
                    if(below)book.layers[at-1].folder=key
                }
            }
            p.row("Group this layer",code="group"){make(false)}
            if(at>0 && book.layers[at-1].folder==0)p.row("Group with layer below",code="layers"){make(true)}
            for(key in listOfNotNull(book.layers.getOrNull(at-1)?.folder,book.layers.getOrNull(at+1)?.folder).distinct()){
                book.groups[key]?.let{other->p.row("Join "+other.name,code="add"){change("join"){l.folder=key}}}
            }
        }else{
            p.slider("Group opacity",g.opacity,0,100,"%"){v->
                if(g.opacity!=v){if(!groupSlide){change("group opacity"){g.opacity=v};groupSlide=true}else{g.opacity=v;host.session.changed()}}
            }
            groupSlide=false
            p.row("Blending",Layers.names[g.blend]){blend(g.blend){g.blend=it}}
            p.row("Rename",code="text"){host.showSimpleInputModal("Group name",g.name){v->if(v.isNotBlank())change("rename"){g.name=v.take(96)}}}
            p.row("Visible",code="hidden",on=g.shown){change("group"){g.shown=!g.shown}}
            p.row("Locked",code="lock",on=g.locked){change("group"){g.locked=!g.locked}}
            for(index in listOf(members.first()-1,members.last()+1)){
                book.layers.getOrNull(index)?.takeIf{it.folder==0}?.let{other->p.row("Include "+other.name,code="add"){change("join"){other.folder=id}}}
            }
            p.row("Remove active layer",code="move"){change("leave"){
                l.folder=0;book.layers.removeAt(at);book.layers.add(members.last(),l);doc.select(members.last())
            }}
            p.row("Ungroup",code="layers"){change("ungroup"){members.forEach{book.layers[it].folder=0}}}
        }
        p.show()
    }
    private var groupSlide=false
    private fun label(l:ArtLayer){
        val p=Palette(host,"Color label",up={settings()})
        p.row("None",on=l.label==0){change("label"){l.label=0}}
        labels.forEachIndexed{i,color->
            p.row(book.labels[i],swatch=color,on=l.label==i+1){change("label"){l.label=i+1}}
        }
        if(l.label!=0)p.button("Rename selected label"){
            host.showSimpleInputModal("Label",book.labels[l.label-1]){v->if(v.isNotBlank())change("label"){book.labels[l.label-1]=v.take(64)}}
        }
        p.show()
    }
    fun background(){
        val paper=book.paper;val color=host.brushAndColorModal.colorState
        val p=Palette(host,"Background","Paper, gradients and texture")
        var sliding=false
        fun edit(op:()->Unit){if(!sliding){change("paper",op);sliding=true}else{op();host.session.changed()}}
        p.row("Paper color",swatch=if(paper.custom)paper.color else host.modEngine.resolveUiPalette().paperTint){host.brushAndColorModal.paperMenu()}
        p.row("Live shader",if(paper.score.isEmpty())"Create" else "Edit",code="star"){ScoreEditor(host,true).show()}
        p.row("Transparent background",code="alpha",on=!paper.visible){change("paper"){paper.visible=!paper.visible}}
        p.grid(listOf("Solid","Linear","Radial").mapIndexed{i,n->Card(n,listOf("box","line","circle")[i],paper.gradient==i){
            change("gradient"){paper.gradient=i;paper.visible=true};background()
        }})
        if(paper.gradient!=0){
            p.row("End color","Use ink",swatch=paper.second){change("color"){paper.second=color.currentColor};background()}
            p.row("Reverse colors",code="swap"){change("gradient"){
                val old=if(paper.custom)paper.color else host.modEngine.resolveUiPalette().paperTint
                paper.color=paper.second;paper.custom=true;paper.second=old
            };background()}
            if(paper.gradient==1)p.slider("Direction",paper.angle,0,360,"°"){edit{paper.angle=it}}
        }
        p.section("Texture")
        p.grid(Papers.names.mapIndexed{i,n->Card(n,listOf("box","paper","alpha","line","perspective","layers","star","add","paper","ruler")[i],paper.pattern==i){
            change("texture"){paper.pattern=i;paper.visible=true};background()
        }})
        if(paper.pattern!=0){p.slider("Spacing",paper.pitch,8,256," px"){edit{paper.pitch=it}}
        p.slider("Strength",paper.strength,0,100,"%"){edit{paper.strength=it}}
        p.row("Rule color",if(paper.rule==0)"Use ink" else "Auto",swatch=paper.rule){change("rule"){paper.rule=if(paper.rule==0)color.currentColor else 0}}
        }
        p.button("Reset paper",false){change("paper"){doc.book=book.copy(paper=Paper())}}
        p.button("Done"){};p.show()
    }

    private fun dp(n:Int)=(n*ctx.resources.displayMetrics.density).roundToInt()
    private fun blank()=Bitmap.createBitmap(doc.width,doc.height,Bitmap.Config.ARGB_8888)
    private fun flip(l:ArtLayer,x:Boolean){
        if(!doc.canAdd(l.passes.size)){host.showBanner("Layer memory limit");return}
        val m=Matrix().apply{setScale(if(x)-1f else 1f,if(x)1f else -1f,doc.width/2f,doc.height/2f)}
        if(l.passes.any{it.cut!=null || it.warps.isNotEmpty()}){
            check(l.passes.last().warps.size<32)
            change("mirror"){l.passes.last().warps+=LiveWarp(null,m,emptyList());l.lettering=null;l.kind="Paint"}
            return
        }
        val result=l.passes.map{p->
            val b=blank();Canvas(b).drawBitmap(p.pixels!!,m,null)
            val tracks=p.tracks.mapTo(ArrayList()){st->
                val nodes=MotionNodes()
                for(i in 0 until st.nodes.size){
                    val n=st.nodes[i]
                    nodes.add(if(x)n.copy(x=doc.width-n.x,nx=-n.nx,tx=-n.tx,tangentDeg=180f-n.tangentDeg)
                        else n.copy(y=doc.height-n.y,ny=-n.ny,ty=-n.ty,tangentDeg=-n.tangentDeg))
                }
                st.copy(nodes=nodes)
            }
            Pass(b,tracks,p.op)
        }
        change("mirror"){l.lettering=null;l.kind="Paint";l.passes.clear();l.passes.addAll(result);doc.select(book.index)}
    }
    private val grids=listOf("Off","Thirds","Center","Golden ratio","Diagonals","Safe area")
    fun insertImage(data:ImportResult,name:String)=safe{
        host.stopAgents()
        if(LayerEdits.insert(doc,name,data)){
            scroll=0f;open=true;invalidateThumbs();host.session.changed()
            RunLog.event("layer image ${data.bitmap.width}x${data.bitmap.height}")
            if(data.book!=null || data.strokes.isNotEmpty())host.showBanner("Inserted current frame as an image")
        }else host.showBanner("Layer memory limit")
    }
    fun tools()=host.desk.tools()
    fun gridOff(){guide=0;host.invalidate()}
    fun cycleGrid(){guide=(guide+1)%grids.size;host.showBanner(grids[guide]);host.invalidate()}
    fun guides(c:Canvas,r:RectF,scale:Float){
        if(guide==0 && symmetry==0)return
        val w=r.width();val h=r.height()
        icon.strokeWidth=1.6f/max(.001f,scale)
        icon.color=0x904e91d5.toInt()
        when(guide){
            1,2,3->{
                val f=when(guide){1->1f/3;2->.5f;else->.382f}
                for(p in floatArrayOf(f,1-f)){c.drawLine(w*p,0f,w*p,h,icon);c.drawLine(0f,h*p,w,h*p,icon)}
            }
            4->{c.drawLine(0f,0f,w,h,icon);c.drawLine(0f,h,w,0f,icon)}
            5->{c.drawRect(.05f*w,.05f*h,.95f*w,.95f*h,icon);c.drawRect(.1f*w,.1f*h,.9f*w,.9f*h,icon)}
        }
        icon.color=0xa8fa6352.toInt()
        if(symmetry==1 || symmetry==3)c.drawLine(w/2,0f,w/2,h,icon)
        if(symmetry==2 || symmetry==3)c.drawLine(0f,h/2,w,h/2,icon)
        if(symmetry>=4)repeat(copies){val a=6.2831853f*it/copies;c.drawLine(w/2,h/2,w/2+cos(a)*(w+h),h/2+sin(a)*(w+h),icon)}
        icon.strokeWidth=4.5f
    }
    fun points(first:PointF,end:PointF):List<PointF>{
        val dx=end.x-first.x;val dy=end.y-first.y
        if(tool==11 || tool==12)return (1..240).map{i->
            val t=i/240f;val a=t*6.2831853f*(if(tool==11)3 else 1)
            val r=if(tool==11)t else abs(sin(4*a))
            PointF(first.x+r*(dx*cos(a)-dy*sin(a)),first.y+r*(dy*cos(a)+dx*sin(a)))
        }
        if(tool !in 2..7)return listOf(end)
        val result=ArrayList<PointF>()
        fun vertex(p:PointF){result.add(p);result.add(p)}
        vertex(first)
        if(tool==2){
            vertex(PointF(end.x,first.y));vertex(end);vertex(PointF(first.x,end.y))
        }else{
            val n=when(tool){5->3;6->6;7->10;else->96}
            for(i in 1 until n){
                val a=i*6.2831853f/n
                val f=if(tool==7 && i%2==1).44f else 1f
                val pt=if(tool==3)PointF(first.x+dx*(1-cos(a)),first.y+dy*sin(a))
                    else PointF(end.x-(dx*cos(a)-dy*sin(a))*f,end.y-(dy*cos(a)+dx*sin(a))*f)
                if(n<96)vertex(pt)else result.add(pt)
            }
        }
        vertex(first);return result
    }
}
