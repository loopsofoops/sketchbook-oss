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
    private val height get()=min(host.height*1080f/max(1,host.width)-172f,110f+row*book.layers.size+163f).coerceAtLeast(310f)
    private fun clamp() {scroll=scroll.coerceIn(0f,max(0f,110f+row*book.layers.size+163f-height))}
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
            c.drawRoundRect(x-15,y-2,x+15,y+19,4f,4f,ink)
            c.drawRoundRect(x-10,y-17,x+10,y+7,9f,9f,icon)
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
        ink.color=0x26000000;c.drawRoundRect(-5f,4f,254f,height+10f,24f,24f,ink)
        ink.color=0xfff5f6f8.toInt();c.drawRoundRect(0f,0f,249f,height,20f,20f,ink)
        ink.color=if(pinned)blue else 0xffe4e9ef.toInt();c.drawCircle(54f,52f,37f,ink)
        icon.color=if(pinned)Color.WHITE else dark
        c.save();c.rotate(if(pinned)0f else 35f,54f,52f)
        c.drawPath(Path().apply{moveTo(39f,34f);lineTo(69f,34f);moveTo(44f,34f);lineTo(44f,49f);lineTo(36f,57f);lineTo(72f,57f);lineTo(64f,49f);lineTo(64f,34f);moveTo(54f,57f);lineTo(54f,75f)},icon)
        c.restore()
        icon.color=dark;c.drawLine(172f,52f,216f,52f,icon);c.drawLine(194f,30f,194f,74f,icon)
        ink.color=dark;for(i in 0..2)c.drawCircle(111f+i*13,52f,3.6f,ink)
        c.save();c.clipRect(0f,105f,249f,height-8f)
        var y=110f-scroll
        ink.textAlign=Paint.Align.LEFT;ink.textSize=30f;ink.typeface=Typeface.create("sans-serif-medium",Typeface.NORMAL)
        for(i in book.layers.indices.reversed()){
            if(y+row>105f && y<height){
                val l=book.layers[i]
                if(i==book.index){ink.color=0xffcfe5ff.toInt();c.drawRoundRect(7f,y,242f,y+row-4,15f,15f,ink)}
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
                icon.strokeWidth=if(l.label>0)8f else 4f;c.drawRoundRect(r,5f,5f,icon);icon.strokeWidth=4.5f
                eye(c,56f,top+32,l.shown)
                alpha(c,191f,top+166,l.preserve)
                if(l.locked)alpha(c,191f,top+32,true)
                if(l.animated()){ink.color=blue;c.drawCircle(55f,top+167,18f,ink);ink.color=Color.WHITE;c.drawPath(Path().apply{
                    moveTo(50f,top+159);lineTo(63f,top+167);lineTo(50f,top+175);close()},ink)}
            }
            y+=row
        }
        val rect=RectF(25f,y+12f,224f,y+137f)
        c.drawRect(rect,Papers.checker)
        c.save();c.translate(rect.left,rect.top);c.clipRect(0f,0f,199f,125f)
        Papers.draw(c,book.paper,199f,125f,host.modEngine.resolveUiPalette().paperTint);c.restore()
        icon.color=0xffc8ccd3.toInt();c.drawRect(rect,icon)
        eye(c,56f,y+44,book.paper.visible)
        c.restore();c.restore()
    }
    fun touch(e:MotionEvent,sx:Float):Boolean{
        val x=e.x/sx-815;val y=e.y/sx-147
        if(e.actionMasked==MotionEvent.ACTION_DOWN){
            captured=open && x in 0f..249f && y in 0f..height
            if(!captured && open && !pinned && !(e.y/sx<131 && e.x/sx in 810f..945f)){
                open=false;host.invalidate()
            }
            start=y;down=x;last=scroll
        }
        if(!captured)return false
        if(e.actionMasked==MotionEvent.ACTION_MOVE && start>105f){
            scroll=last+start-y;clamp();host.invalidate()
        }
        if(e.actionMasked==MotionEvent.ACTION_CANCEL)captured=false
        if(e.actionMasked==MotionEvent.ACTION_UP){
            captured=false
            if(abs(y-start)>28f || abs(x-down)>32f)return true
            host.stopAgents()
            if(y<=105f)when{
                x<92f->pinned=!pinned
                x<157f->settings()
                else->safe{if(doc.addLayer()){scroll=0f;RunLog.event("layer add")}else host.showBanner("Layer memory limit")}
            }else{
                val pos=y+scroll-110
                val idx=book.layers.lastIndex-floor(pos/row).toInt()
                if(idx in book.layers.indices){
                    val l=book.layers[idx];val local=pos%row-(if(names)42 else 0)
                    when{
                        x<102 && local in 0f..92f->change("visibility"){l.shown=!l.shown}
                        x>145 && local>130->change("preserve"){l.preserve=!l.preserve}
                        else->{doc.select(idx);settings()}
                    }
                }else if(idx<0 && x<102 && pos-book.layers.size*row<97)change("paper visibility"){book.paper.visible=!book.paper.visible}
                else if(idx<0)host.brushAndColorModal.paperMenu()
            }
            host.invalidate()
        }
        return true
    }
    private fun safe(job:()->Unit){
        try{job()}catch(e:OutOfMemoryError){RunLog.error("layer memory",e);host.showBanner("Not enough memory")}
    }
    private fun change(action:String,op:()->Unit){
        if(host.isSavingInProgress)return
        host.stopAgents();doc.pushUndoSnapshot();op();doc.isDirty=true
        invalidateThumbs();RunLog.event("layer $action index=${book.index} count=${book.layers.size}")
    }
    private fun menu(title:String,options:List<String>,choose:(Int)->Unit){
        AlertDialog.Builder(ctx).setTitle(title).setItems(options.toTypedArray()){_,i->safe{choose(i)}}.show()
    }
    private fun ask(title:String,go:()->Unit){
        AlertDialog.Builder(ctx).setMessage(title).setNegativeButton("Cancel",null).setPositiveButton("Continue"){_,_->safe(go)}.show()
    }
    private fun settings(){
        val l=doc.active
        val list=mutableListOf("Rename","Opacity    ${l.opacity}%","Blend    ${Layers.names[l.blend]}","Label    "+(book.labels.getOrNull(l.label-1)?:"None"),
            if(l.locked)"Unlock layer" else "Lock layer",if(l.preserve)"Free transparency" else "Lock transparency",
            if(l.shown)"Hide" else "Show","Duplicate","Move up","Move down","Move to top","Move to bottom","Solo / show all")
        if(!l.locked)list.addAll(listOf("Flip horizontal","Flip vertical","Clear layer","Delete layer","Merge down","Bake current frame","Adjust color"))
        menu(l.name,list){i->
            val at=book.index
            when(i){
                0->host.showSimpleInputModal("Layer name",l.name){n->if(n.isNotBlank())change("rename"){l.name=n.trim().take(96)}}
                1->{
                    val slider=SeekBar(ctx).apply{max=100;progress=l.opacity}
                    val d=AlertDialog.Builder(ctx).setTitle("Opacity   ${l.opacity}%").setView(slider).setPositiveButton("Done",null).show()
                    var first=true
                    slider.setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                        override fun onProgressChanged(bar:SeekBar?,value:Int,user:Boolean){
                            if(!user)return
                            if(first){first=false;change("opacity"){l.opacity=value}}else l.opacity=value
                            d.setTitle("Opacity   $value%");host.invalidate()
                        }
                        override fun onStartTrackingTouch(b:SeekBar?){}
                        override fun onStopTrackingTouch(b:SeekBar?){}
                    })
                }
                2->AlertDialog.Builder(ctx).setTitle("Blend mode").setSingleChoiceItems(Layers.names,l.blend){d,m->
                    change("blend $m"){l.blend=m};d.dismiss()}.show()
                3->label(l)
                4->change("lock"){l.locked=!l.locked}
                5->change("preserve"){l.preserve=!l.preserve}
                6->change("visibility"){l.shown=!l.shown}
                7->{
                    if(!doc.canAdd(l.passes.size) || book.layers.size>=128){host.showBanner("Layer memory limit");return@menu}
                    val copy=l.copy(name=(l.name.take(90)+" copy"),passes=l.passes.mapTo(ArrayList()){p->
                        Pass(p.pixels!!.copy(Bitmap.Config.ARGB_8888,true),p.tracks.mapTo(ArrayList()){it.deepCopy()},p.op)})
                    change("duplicate"){book.layers.add(at+1,copy);doc.select(at+1)}
                }
                in 8..11->{
                    val dest=when(i){8->at+1;9->at-1;10->book.layers.lastIndex;else->0}
                    if(dest in book.layers.indices && dest!=at)change("reorder"){book.layers.removeAt(at);book.layers.add(dest,l);doc.select(dest)}
                }
                12->change("solo"){val all=l.shown && book.layers.count{it.shown}==1;book.layers.forEach{it.shown=all || it===l}}
                13,14->flip(l,i==13)
                15->ask("Clear this layer?"){val fresh=blank();change("clear"){l.passes.clear();l.passes.add(Pass(fresh));doc.select(at)}}
                16->if(book.layers.size==1)host.showBanner("Keep one layer") else ask("Delete this layer?"){
                    change("delete"){book.layers.removeAt(at);doc.select(min(at,book.layers.lastIndex))}}
                17->{
                    val lower=book.layers.getOrNull(at-1)
                    if(lower==null || lower.locked || !lower.shown || !l.shown || lower.blend!=0 || l.blend!=0 ||
                        l.opacity!=100 || lower.opacity!=100 || l.passes.any{it.op!=0 || it.tracks.any{st->st.isErase}})
                        host.showBanner("Merge needs two visible, unlocked normal layers at 100% without upper masks")
                    else change("merge"){lower.passes.addAll(l.passes);book.layers.removeAt(at);doc.select(at-1)}
                }
                19->adjust()
                18->ask("Replace this layer’s animation with the current frame?"){
                    val b=blank();Layers.layer(Canvas(b),doc,l,host.now(),vm)
                    change("bake"){l.passes.clear();l.passes.add(Pass(b));doc.select(at)}}
            }
        }
    }
    private fun label(l:ArtLayer){
        val box=LinearLayout(ctx).apply{orientation=LinearLayout.VERTICAL}
        val d=AlertDialog.Builder(ctx).setTitle("Layer label").setView(ScrollView(ctx).apply{addView(box)})
            .setNegativeButton("None"){_,_->change("label"){l.label=0}}.create()
        for(i in labels.indices){
            val line=LinearLayout(ctx).apply{gravity=Gravity.CENTER_VERTICAL;setPadding(dp(20),0,dp(12),0)}
            line.addView(View(ctx).apply{background=android.graphics.drawable.GradientDrawable().apply{setColor(labels[i]);cornerRadius=dp(4).toFloat()}},dp(20),dp(20))
            val name=TextView(ctx).apply{text=book.labels[i];textSize=16f;setTextColor(if(l.label==i+1)blue else dark);setPadding(dp(14),0,0,0)}
            line.addView(name,LinearLayout.LayoutParams(0,-2,1f))
            line.setOnClickListener{change("label"){l.label=i+1};d.dismiss()}
            line.addView(TextView(ctx).apply{text="Rename";setTextColor(blue);gravity=Gravity.CENTER
                setOnClickListener{host.showSimpleInputModal("Label name",book.labels[i]){v->if(v.isNotBlank())change("label rename"){book.labels[i]=v.trim().take(64);name.text=book.labels[i]}}}},dp(76),dp(48))
            box.addView(line)
        }
        d.show()
    }
    private fun dp(n:Int)=(n*ctx.resources.displayMetrics.density).roundToInt()
    private fun blank()=Bitmap.createBitmap(doc.width,doc.height,Bitmap.Config.ARGB_8888)
    private fun flip(l:ArtLayer,x:Boolean){
        if(!doc.canAdd(l.passes.size)){host.showBanner("Layer memory limit");return}
        val m=Matrix().apply{setScale(if(x)-1f else 1f,if(x)1f else -1f,doc.width/2f,doc.height/2f)}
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
        change("mirror"){l.passes.clear();l.passes.addAll(result);doc.select(book.index)}
    }
    private val forms=listOf("Freehand","Line","Rectangle","Ellipse","Circle","Triangle","Hexagon","Star","Text","Flood fill","Fill layer")
    private val mirrors=listOf("Off","Vertical axis","Horizontal axis","Four quadrants","Radial × 6","Radial × 12")
    private val grids=listOf("Off","Thirds","Center","Golden ratio","Diagonals","Safe area")
    fun insertImage(data:ImportResult,name:String)=safe{
        host.stopAgents()
        if(LayerEdits.insert(doc,name,data)){
            scroll=0f;open=true;invalidateThumbs()
            RunLog.event("layer image ${data.bitmap.width}x${data.bitmap.height}")
            if(data.book!=null || data.strokes.isNotEmpty())host.showBanner("Inserted current frame as an image")
        }else host.showBanner("Layer memory limit")
    }
    private fun adjust(){
        if(doc.active.locked || !doc.active.shown){host.showBanner("Choose an unlocked visible layer");return}
        if(!doc.canAdd(doc.active.passes.size)){host.showBanner("Layer memory limit");return}
        menu("Adjust layer",LayerEdits.filters){i->
            host.stopAgents()
            LayerEdits.adjust(doc,i,host.brushAndColorModal.colorState.currentColor)
            invalidateThumbs();RunLog.event("layer adjustment $i")
        }
    }
    fun tools(){
        val panel=LinearLayout(ctx).apply{orientation=LinearLayout.VERTICAL;setPadding(dp(12),dp(8),dp(12),dp(16))}
        val d=AlertDialog.Builder(ctx).setView(ScrollView(ctx).apply{addView(panel)}).create()
        fun section(s:String){
            panel.addView(TextView(ctx).apply{text=s;textSize=13f;setTextColor(0xff677384.toInt());setPadding(dp(10),dp(12),0,dp(6));letterSpacing=.08f})
        }
        fun grid(items:List<String>,selected:Int=-1,click:(Int)->Unit){
            val grid=GridLayout(ctx).apply{columnCount=2}
            for((i,item)in items.withIndex()){
                val label=TextView(ctx).apply{
                    text=item;gravity=Gravity.CENTER;textSize=15f
                    setTextColor(if(i==selected)Color.WHITE else dark)
                    background=android.graphics.drawable.GradientDrawable().apply{cornerRadius=dp(10).toFloat();setColor(if(i==selected)blue else 0xffedf1f6.toInt())}
                    setOnClickListener{d.dismiss();click(i);host.invalidate()}
                }
                grid.addView(label,GridLayout.LayoutParams().apply{columnSpec=GridLayout.spec(i%2,1f);rowSpec=GridLayout.spec(i/2)
                    width=0;height=dp(49);val m=dp(3);setMargins(m,m,m,m)})
            }
            panel.addView(grid,LinearLayout.LayoutParams(-1,-2))
        }
        section("DRAW")
        grid(forms,tool){tool=it;host.showBanner(forms[it])}
        section("ASSIST")
        grid(listOf("Symmetry","Guides","Pick color","Fit canvas","Background","Layers")){
            when(it){
                0->menu("Symmetry",mirrors){symmetry=it;host.invalidate()}
                1->menu("Guides",grids){guide=it;host.invalidate()}
                2->host.activateOnCanvasEyedropper()
                3->host.resetCanvasTransform()
                4->host.brushAndColorModal.paperMenu()
                5->{open=true;invalidateThumbs()}
            }
        }
        section("LAYER")
        grid(listOf("Insert image","Adjust color")){
            if(it==0)(ctx as? MainActivity)?.importLayer() else adjust()
        }
        d.show()
    }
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
    fun place(pt:PointF){
        val color=host.brushAndColorModal.colorState.currentColor
        val brush=host.brushAndColorModal.selectedBrush()
        val paint=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;alpha=(brush.opacity*2.55f).roundToInt().coerceIn(0,255)}
        fun draw(mark:(Canvas)->Unit)=safe{
            host.stopAgents()
            if(doc.beginPaint(false,false)){
                doc.history.touch(0f,0f,doc.width.toFloat(),doc.height.toFloat())
                mark(doc.raster());invalidateThumbs()
            }else host.showBanner("Layer unavailable")
        }
        when(tool){
            8->host.showSimpleInputModal("Text",""){value->
                if(value.isNotBlank())draw{paint.textSize=brush.size.coerceAtLeast(12f);it.drawText(value,pt.x,pt.y,paint)}
            }
            9->safe{
                if(doc.width*doc.height>10000000){host.showBanner("Fill limit • 10 MP");return@safe}
                val w=doc.width;val h=doc.height
                val x=pt.x.toInt();val y=pt.y.toInt()
                if(x !in 0 until w || y !in 0 until h)return@safe
                val sample=blank()
                Layers.layer(Canvas(sample),doc,doc.active,host.now(),vm)
                val data=IntArray(w*h)
                sample.getPixels(data,0,w,0,0,w,h);sample.recycle()
                val target=data[y*w+x];val seen=BooleanArray(w*h)
                val todo=IntArray(w*h);var n=0
                fun add(i:Int){if(!seen[i] && data[i]==target){seen[i]=true;todo[n++]=i}}
                add(y*w+x)
                while(n>0){
                    val i=todo[--n]
                    if(i%w!=0)add(i-1)
                    if(i%w<w-1)add(i+1)
                    if(i>=w)add(i-w)
                    if(i<data.size-w)add(i+w)
                }
                for(i in data.indices)data[i]=if(seen[i])paint.color else 0
                val fill=blank();fill.setPixels(data,0,w,0,0,w,h)
                draw{it.drawBitmap(fill,0f,0f,null)};fill.recycle()
            }
            10->draw{it.drawColor(paint.color)}
        }
    }
}
