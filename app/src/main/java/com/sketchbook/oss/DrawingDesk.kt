package com.sketchbook.oss

import android.graphics.*
import android.view.*
import android.widget.*
import kotlin.math.*
import org.json.JSONObject

internal class DrawingDesk(val h:SketchWorkspaceView){
    val doc get()=h.project
    val studio get()=h.studio
    val modal get()=h.brushAndColorModal
    val brush get()=modal.selectedBrush()
    val color get()=modal.colorState
    val w get()=doc.width.toFloat()
    val height get()=doc.height.toFloat()
    private val vm by lazy{BrushShaderVM()}
    val lapse by lazy{TimeLapse(h)}
    var quick=false
    var zen=false
    var autoHide=false
    var steady=0
    var predict=0
    var clipboard:Bitmap?=null
    var selection:Path?=null
    var selecting=0
    var selectOp=0
    var fillKind=0
    var tolerance=18
    var allLayers=false
    var contiguous=true
    var reverse=false
    var guide=0
    var perspective=0
    var horizon=.43f
    var magnet=true
    var snap45=false
    var rotation=0
    var radius=.28f
    var ratio=.68f
    var center=PointF(.5f,.5f)
    private var lastBrush="b1"
    fun remember(id:String){lastBrush=id}
    private val prefs=h.context.getSharedPreferences("brush-controls-v3",0)
    private val portraits=BrushPortraits()
    private val white=Color.WHITE
    private val blue=0xff56afff.toInt()
    private val graphite=0xed2c3036.toInt()
    private val ink=Paint(3).apply{textAlign=Paint.Align.CENTER;typeface=Typeface.create("sans-serif-medium",0)}
    private val pen=Paint(1).apply{style=Paint.Style.STROKE;strokeWidth=3f}
    private var active=""
    private var x0=0f;private var y0=0f
    private var initialA=0f;private var initialB=0f
    private var axis=0
    private var message=""
    private var oldColor=0
    private var autoTask=Runnable{if(autoHide && !well && !quick && h.popupState==TopPopupState.NONE && !busy()){zen=true;h.invalidate()}}
    private fun busy()=well || strip!="" || moving!=null || selecting>0 || studio.tool!=0 || h.picking
    private fun idle(){h.removeCallbacks(autoTask);if(autoHide)h.postDelayed(autoTask,3000)}
    fun reset(){
        strip="";well=false;quick=false;zen=false;autoHide=false;selection=null;selecting=0;guide=0;perspective=0;center.set(.5f,.5f)
        cancelTransform();lapse.reset();active="";touchMode="";steady=0;predict=0
    }
    fun back():Boolean{
        when{
            well->well=false
            quick->quick=false
            strip!=""->closeStrip()
            zen->{zen=false;idle()}
            moving!=null->cancelTransform()
            selecting>0->selecting=0
            selection!=null->selection=null
            studio.tool!=0->studio.tool=0
            guide!=0 || perspective!=0->{guide=0;perspective=0}
            else->return false
        }
        h.invalidate();return true
    }
    fun selectBrush(id:String):Boolean{
        modal.brushSets.forEachIndexed{i,set->
            val j=set.brushes.indexOfFirst{it.id==id}
            if(j>=0){
                lastBrush=brush.id;modal.selectedSetIndex=i;modal.selectedBrushIndex=j
                modal.expandedAdvancedSection=-1;modal.advancedScrollY=0f
                return true
            }
        }
        return false
    }
    fun saveBrushes(){
        runCatching{
            val root=JSONObject()
            for(b in modal.brushSets.flatMap{it.brushes})root.put(b.id,org.json.JSONArray(listOf(
                b.size,b.opacity,b.spacing,b.roundness,b.rotation,b.hardness,b.grainStrength,b.sizeJitter,b.opacityJitter,b.scatterJitter,
                b.sizeLightPressure,b.sizeHeavyPressure,b.opacityLightPressure,b.opacityHeavyPressure,b.brushType.ordinal,
                b.modParams["speed"],b.modParams["wave"],b.modParams["reach"],b.modParams["branches"],b.modParams["lobes"],JSONObject(b.modParams.filterKeys{it.startsWith("fx.")}),b.modParams["code"]?.takeIf{Scores.isInk(it)})))
            val edit=prefs.edit().putString("settings",root.toString()).putString("tool",brush.id).putString("last",lastBrush)
            if(!modal.editingPaper)edit.putInt("color",color.currentColor).putInt("old",color.previousColor)
            edit.apply()
        }.onFailure{RunLog.error("save brushes",it)}
    }
    fun loadBrushes(){
        runCatching{
            modal.syncModInjectedBrushes(h.modEngine.getInjectedModBrushes())
            val root=JSONObject(prefs.getString("settings","{}")?:"{}")
            for(b in modal.brushSets.flatMap{it.brushes}){
                val a=root.optJSONArray(b.id)?:continue
                fun v(i:Int)=a.getDouble(i).toFloat().coerceIn(0f,100f)
                b.size=a.getDouble(0).toFloat().coerceIn(1f,300f);b.opacity=v(1);b.spacing=a.getDouble(2).toFloat().coerceIn(2f,160f);b.roundness=v(3)
                b.rotation=a.getDouble(4).toFloat();b.hardness=v(5);b.grainStrength=v(6);b.sizeJitter=v(7);b.opacityJitter=v(8);b.scatterJitter=v(9)
                b.sizeLightPressure=v(10);b.sizeHeavyPressure=v(11);b.opacityLightPressure=v(12);b.opacityHeavyPressure=v(13)
                b.brushType=SketchBrushType.values()[a.getInt(14)]
                if(Scores.isInk(b.defParams["code"]) && Scores.valid(a.optString(21,"")))
                    b.modParams=b.modParams+("code" to a.getString(21))
                a.optJSONObject(20)?.let{obj->for(i in MotionControls.specs.indices){
                    val name="fx.$i"
                    if(obj.has(name))b.modParams=b.modParams+(name to obj.getString(name))
                }}
                listOf("speed","wave","reach","branches","lobes").forEachIndexed{i,k->
                    if(!a.isNull(15+i))b.modParams=b.modParams+(k to a.getString(15+i))
                }
            }
            selectBrush(prefs.getString("tool","b14")?:"b14");lastBrush=prefs.getString("last","b1")?:"b1"
            color.setFromColorInt(prefs.getInt("color",0xff233144.toInt()));color.previousColor=prefs.getInt("old",0xff287fd6.toInt())
        }.onFailure{RunLog.error("restore brushes",it)}
    }
    private class Spot(val id:String,val x:Float,val y:Float,val r:Float)
    private fun spots(bottom:Float)=listOf(
        Spot("clear",92f,102f,64f),Spot("fit",988f,102f,64f),
        Spot("undo",90f,bottom-114,65f),Spot("redo",990f,bottom-114,65f),
        Spot("swapBrush",302f,bottom-136,74f),Spot("alpha",369f,bottom-317,74f),
        Spot("pick",540f,bottom-389,74f),Spot("swap",711f,bottom-317,74f),
        Spot("flip",778f,bottom-136,74f),Spot("close",540f,bottom-136,62f))
    private fun drawText(c:Canvas,s:String,x:Float,y:Float,sz:Float,col:Int){
        ink.color=col;ink.textSize=sz;c.drawText(s,x,y-(ink.ascent()+ink.descent())*.5f,ink)
    }
    private fun puckY(bottom:Float)=min(bottom*.49f,max(385f,bottom-740))
    private fun drawPuck(c:Canvas,bottom:Float){
        c.drawColor(0x460e1219)
        val cy=puckY(bottom)
        ink.color=0x33000000;c.drawRect(407f,cy-238,673f,cy+265,ink)
        ink.color=0xede6e7e9.toInt();c.drawRect(410f,cy-250,670f,cy+250,ink)
        ink.color=white;c.drawCircle(540f,cy-120,111f,ink);c.drawCircle(540f,cy+120,111f,ink)
        ink.color=color.currentColor;c.drawCircle(540f,cy+120,106f,ink)
        drawText(c,String.format(java.util.Locale.ROOT,"%.1f",brush.size),540f,cy-171,40f,graphite)
        val box=RectF(486f,cy-148,594f,cy-40)
        if(!portraits.draw(c,box,brush.id))Marks.draw(c,"pen",540f,cy-95,86f,graphite)
        if(color.isColorlessEraser)Marks.draw(c,"alpha",540f,cy+120,188f,white)
        for(s in spots(bottom)){
            ink.color=when(s.id){"alpha"->if(color.isColorlessEraser)0xff177cd9.toInt() else graphite;"close"->0xff181a1d.toInt();else->graphite}
            if(s.id=="undo" && !doc.canUndo() || s.id=="redo" && !doc.canRedo())ink.alpha=85
            c.drawCircle(s.x,s.y,s.r,ink)
            val k=when(s.id){"swapBrush"->"swap";else->s.id}
            Marks.draw(c,k,s.x,s.y,s.r*1.06f,if(k=="close")blue else white)
            if(s.id=="swap"){
                ink.color=color.previousColor;c.drawCircle(s.x-20,s.y,12f,ink);ink.color=color.currentColor;c.drawCircle(s.x+20,s.y,12f,ink)
            }
            if(s.id=="swapBrush")Marks.draw(c,"pen",s.x,s.y,32f,white)
        }
        if(message!=""){
            ink.color=graphite;c.drawRect(280f,cy-386,800f,cy-285,ink)
            drawText(c,message,540f,cy-336,37f,white)
        }
    }
    private fun barName()=when{
        moving!=null->if(pullMode)"Morph  ·  ${pulls.size}" else "Transform"
        selecting!=0->listOf("","Rectangle","Ellipse","Lasso","Wand")[selecting]
        studio.tool==9->listOf("Solid fill","Linear fill","Radial fill","Sweep fill")[fillKind]
        studio.tool==8->"Place text"
        studio.tool>0->listOf("Freehand","Line","Rectangle","Ellipse","Circle","Triangle","Hexagon","Star","Text","Fill","Page fill","Spiral","Rosette")[studio.tool]
        guide>0->listOf("","Ruler","Arc","Ellipse")[guide]
        perspective>0->"$perspective-point perspective"
        selection!=null->"Selection"
        steady+predict>0->if(steady>0)"Steady  $steady" else "Predict  $predict"
        studio.symmetry>0->"Symmetry × "+studio.copies
        else->""
    }
    fun overlay(c:Canvas,sx:Float){
        if(sx<=0f)return
        val b=h.height/sx
        c.save();c.scale(sx,sx)
        if(well && !quick || strip!="" && !quick && !zen && moving==null)shelf(c,b)
        else if(quick)drawPuck(c,b)
        else if(zen){
            ink.color=graphite;c.drawCircle(1000f,83f,58f,ink);Marks.draw(c,"fit",1000f,83f,62f,white)
        }else{
            val caption=barName()
            if(caption!=""){
                c.save();if(studio.open)c.scale(.8f,.8f,72f,146f)
                ink.color=graphite;c.drawRect(130f,146f,950f,268f,ink)
                Marks.draw(c,"close",197f,207f,55f,white)
                drawText(c,caption,450f,207f,37f,white)
                Marks.draw(c,"adjust",694f,207f,57f,blue)
                Marks.draw(c,if(moving==null && selection!=null)"move" else "check",854f,207f,58f,white);c.restore()
            }
            if(lapse.running){ink.color=0xffef4141.toInt();c.drawCircle(61f,195f,18f,ink)}
            if(color.isColorlessEraser)Marks.draw(c,"alpha",540f,b-136,59f,white)
        }
        c.restore()
    }
    private fun quickAction(id:String){
        when(id){
            "brush"->{modal.brushTopTab=BrushModalTopTab.SETTINGS_SLIDERS;modal.subOverlay=BrushSubOverlay.NONE;h.popupState=TopPopupState.BRUSH_MENU}
            "color"->{modal.subOverlay=BrushSubOverlay.NONE;h.popupState=TopPopupState.COLOR_MENU}
            "swapBrush"->{if(!selectBrush(lastBrush))selectBrush("b1");h.showBanner(brush.name)}
            "alpha"->{color.isColorlessEraser=!color.isColorlessEraser;h.showBanner(if(color.isColorlessEraser)"Erase • "+brush.name else "Paint • "+brush.name)}
            "swap"->{color.setFromColorInt(color.previousColor,true);color.pushToHistory(color.currentColor)}
            "pick"->h.activateOnCanvasEyedropper()
            "flip"->h.mirrorView()
            "clear"->clearScreen()
            "fit"->h.resetCanvasTransform()
            "undo","redo"->h.stepHistory(id=="redo")
        }
    }
    fun touch(e:MotionEvent,sx:Float):Boolean{
        if(sx<=0f)return false
        val x=e.x/sx;val y=e.y/sx;val bottom=h.height/sx
        if(!quick && !zen && (well || strip!="" && moving==null)){
            if(e.actionMasked==MotionEvent.ACTION_DOWN)h.removeCallbacks(autoTask)
            if(shelfTouch(e,x,y))return true
        }
        if(e.actionMasked==MotionEvent.ACTION_DOWN){
            h.removeCallbacks(autoTask);active="";axis=0;message="";x0=x;y0=y
            val cy=puckY(bottom)
            if(quick){
                active=when{
                    hypot(x-540,y-cy+120)<119f->"brush"
                    hypot(x-540,y-cy-120)<119f->"color"
                    else->spots(bottom).firstOrNull{hypot(x-it.x,y-it.y)<it.r+8}?.id?:"outside"
                }
                initialA=if(active=="brush")brush.size else color.saturation
                initialB=if(active=="brush")brush.opacity else color.lightness
                oldColor=color.currentColor
            }else if(hypot(x-540,y-bottom+136)<72)active="dot"
            else if(zen && x>920 && y<170)active="show"
            else if(!zen && (strip=="" || moving!=null) && barName()!=""){
                val u=if(studio.open)(x-72)/.8f+72 else x
                val v=if(studio.open)(y-146)/.8f+146 else y
                if(u in 130f..950f && v in 146f..268f)
                    active=when{ u<266->"dismiss";u<771->"configure";else->"apply"}
            }
        }
        if(e.actionMasked==MotionEvent.ACTION_UP)idle()
        if(active.isEmpty())return false
        if(e.actionMasked==MotionEvent.ACTION_CANCEL){active="";quick=false;h.invalidate();return true}
        val dx=x-x0;val dy=y0-y
        if(quick && (active=="brush" || active=="color") && hypot(dx,dy)>14f){
            if(axis==0)axis=if(abs(dx)>abs(dy))1 else 2
            if(active=="brush"){
                if(axis==1){
                    brush.size=(initialA*exp(dx/190f)).coerceIn(1f,300f)
                    message=String.format(java.util.Locale.ROOT,"Size   %.1f px",brush.size)
                }else{
                    brush.opacity=(initialB+dy/5).coerceIn(1f,100f);message="Opacity   "+brush.opacity.roundToInt()+"%"
                }
            }else{
                color.previousColor=oldColor
                if(axis==1)color.saturation=(initialA+dx/510).coerceIn(0f,1f) else color.lightness=(initialB+dy/530).coerceIn(0f,1f)
                color.syncColorFromHsl()
                message=if(axis==1)"Saturation   "+(color.saturation*100).roundToInt()+"%" else "Lightness   "+(color.lightness*100).roundToInt()+"%"
            }
            h.invalidate()
        }
        if(e.actionMasked==MotionEvent.ACTION_UP){
            val id=active;active=""
            if(quick){
                if(axis==0){quick=false;quickAction(id)}else{quick=false;if(id=="color")color.pushToHistory(color.currentColor)}
            }else when(id){
                "dot"->{cancelTransform();quick=true;h.stopAgents()}
                "show"->zen=false
                "dismiss"->endMode()
                "configure"->configure()
                "apply"->when{
                    moving!=null->applyTransform()
                    selection!=null->transform()
                    else->endMode()
                }
            }
            h.invalidate()
        }
        return true
    }
    private fun endMode(){
        when{
            moving!=null->cancelTransform()
            selecting!=0->{selecting=0;selection=null}
            studio.tool!=0->studio.tool=0
            guide+perspective!=0->{guide=0;perspective=0}
            selection!=null->selection=null
            steady+predict!=0->{steady=0;predict=0}
            else->studio.symmetry=0
        }
    }
    private fun configure(){
        when{
            moving!=null->transformOptions()
            selecting>0->selections()
            studio.tool==9->fills()
            studio.tool>0->styles()
            guide>0->guides()
            perspective>0->vanishing()
            selection!=null->selections()
            steady+predict>0->smoothing(steady>0)
            else->symmetry()
        }
    }
    // Tool well and context strips use the same coordinates for drawing and touch.
    private var well=false
    val showingTools get()=well
    private var strip=""
    private var expanded=false
    private val items=ArrayList<Pair<RectF,(Float)->Unit>>()
    private var press=-1
    private var draggingSlider=false
    private val ranges=HashSet<Int>()
    private val menuInk=Paint(3).apply{textAlign=Paint.Align.CENTER;typeface=Typeface.create("sans-serif",Typeface.NORMAL)}
    private val titles=listOf("Selection","Transform","Fill","Guides","Symmetry","Draw Styles","Steady Stroke","Predictive Stroke","Import Image","Perspective\nGuides","Text","Time-lapse","Auto Hide")
    private val symbols=listOf("select","move","fill","ruler","mirror","shape","steady","predict","image","perspective","text","movie","timer")
    private fun choose(i:Int){
        well=false
        when(i){
            0->selections()
            1->{strip="";transform()}
            2->fills()
            3->guides()
            4->symmetry()
            5->styles()
            6,7->smoothing(i==6)
            8->(h.context as? MainActivity)?.importLayer()
            9->vanishing()
            10->{strip="";use(8);h.showBanner("Tap to place text")}
            11->lapse.menu()
            12->{autoHide=!autoHide;idle();h.showBanner(if(autoHide)"Auto Hide on" else "Auto Hide off")}
        }
    }
    private fun closeStrip(){when(strip){
            "guide"->{guide=0;studio.gridOff()}
            "perspective"->perspective=0
            "symmetry"->studio.symmetry=0
            "steady"->steady=0
            "predict"->predict=0
            "selection"->{selecting=0;selection=null}
            else->studio.tool=0
        };strip=""}
    private fun shelf(c:Canvas,b:Float){
        items.clear();ranges.clear()
        fun rect(x:Float,y:Float,r:Float,d:Float,col:Int){
            menuInk.color=col;c.drawRect(x,y,r,d,menuInk)
        }
        fun caption(label:String,x:Float,y:Float,col:Int,size:Float){
            menuInk.textSize=size;menuInk.color=col
            c.drawText(label,x,y-(menuInk.ascent()+menuInk.descent())/2,menuInk)
        }
        if(well){
            val k=min(1f,(b-145)/956f).coerceAtLeast(.36f)
            val dx=198*k;val dy=188*k;val gap=7*k
            for(i in titles.indices){
                val x=540f-1.5f*dx+(i%3)*dx+gap
                val y=131f+(i/3)*dy
                val box=RectF(x,y,x+dx-2*gap,y+dy-gap*2)
                val cx=box.centerX()
                rect(x,y+4,box.right+2,box.bottom+5,0x26000000)
                val on=when(i){
                    0->selection!=null || selecting>0;1->moving!=null;2->studio.tool in 9..10
                    3->guide>0;4->studio.symmetry>0;5->studio.tool in 1..7 || studio.tool>=11
                    6->steady>0;7->predict>0;9->perspective>0;10->studio.tool==8;11->lapse.running;12->autoHide;else->false
                }
                rect(x,y,box.right,box.bottom,if(press==i)0xffd7eaff.toInt() else 0xfffcfcfc.toInt())
                Marks.draw(c,symbols[i],cx,y+66*k,69*k,if(on)0xff1681d7.toInt() else 0xff535353.toInt())
                val lines=titles[i].split('\n')
                lines.forEachIndexed{j,s->caption(s,cx,y+(if(lines.size==1)142 else 123+j*28)*k,0xff171717.toInt(),24*k)}
                if(on)rect(x,box.bottom-5*k,box.right,box.bottom,blue)
                items.add(box to {_:Float->choose(i)})
            }
            return
        }
        val bg=0xf6383838.toInt()
        val accent=0xff52acfa.toInt()
        val left=if(studio.open)30f else 122f
        val right=if(studio.open)800f else 958f
        var y=131f
        fun row(keys:List<String>,on:Set<Int>,action:(Int)->Unit){
            val n=keys.size;val width=(right-left)/n
            rect(left,y,right,y+126,bg)
            for((i,key) in keys.withIndex()){
                val x=left+i*width;val cx=x+width*.5f
                if(i==1 || i==n-1)rect(x,y+14,x+2,y+112,0x77000000)
                val col=if(i in on)accent else white
                if(key.startsWith("_"))caption(key.drop(1),cx,y+62,col,30f)
                else if(key.startsWith("grad")){
                    val colors=if(reverse)intArrayOf(color.previousColor,color.currentColor) else intArrayOf(color.currentColor,color.previousColor)
                    menuInk.shader=when(key){
                        "grad1"->LinearGradient(cx-30,y,cx+30,y,colors,null,Shader.TileMode.CLAMP)
                        "grad2"->RadialGradient(cx,y+62,31f,colors,null,Shader.TileMode.CLAMP)
                        "grad3"->SweepGradient(cx,y+62,colors[0],colors[1])
                        else->null
                    }
                    rect(cx-30,y+37,cx+30,y+87,colors[0]);menuInk.shader=null
                    menuInk.style=Paint.Style.STROKE;menuInk.strokeWidth=if(i in on)6f else 2f
                    rect(cx-30,y+37,cx+30,y+87,col);menuInk.style=Paint.Style.FILL
                }else Marks.draw(c,key,cx,y+63,62f,col)
                if(i in on)rect(cx-18,y+115,cx+18,y+120,accent)
                items.add(RectF(x,y,x+width,y+126) to {_:Float->action(i)})
            }
            y+=126
        }
        fun slider(label:String,value:Int,low:Int,high:Int,edge:Float=right,change:(Int)->Unit){
            val x=left+40;val r=edge-40
            rect(left,y,edge,y+100,bg)
            caption(label+"   "+value, (x+r)/2,y+25,white,27f)
            val mid=x+(r-x)*(value-low)/(high-low)
            rect(x,y+67,r,y+72,0xffababab.toInt());rect(x,y+67,mid,y+72,accent)
            menuInk.color=white;c.drawCircle(mid,y+69,18f,menuInk)
            ranges.add(items.size);items.add(RectF(left,y,edge,y+100) to {u:Float->change((low+(u-x)/(r-x)*(high-low)).roundToInt().coerceIn(low,high))})
            y+=100
        }
        fun close()=closeStrip()
        when(strip){
            "fill"->{
                row(listOf("close","grad0","grad1","grad2","grad3","check"),setOf(fillKind+1)){i->
                    when(i){0,5->close();else->{fillKind=i-1;use(9)}}}
                val cut=left+(right-left)*.50f
                slider("Tolerance",tolerance,0,255,cut){tolerance=it}
                rect(cut,y-100,right,y,bg)
                val cell=(right-cut)/4
                for(i in 0..3){
                    val x=cut+cell*i
                    val tint=if(when(i){0->allLayers;1->contiguous;2->reverse;else->studio.tool==10})accent else white
                    Marks.draw(c,listOf("layers","select","swap","paper")[i],x+cell/2,y-49,49f,tint)
                    items.add(RectF(x,y-100,x+cell,y) to {_:Float->when(i){
                        0->{allLayers=!allLayers;h.showBanner(if(allLayers)"Sample all layers" else "Sample current layer")}
                        1->{contiguous=!contiguous;h.showBanner(if(contiguous)"Contiguous" else "All matching pixels")}
                        2->reverse=!reverse
                        else->{use(if(studio.tool==10)9 else 10);h.showBanner(if(studio.tool==10)"Whole layer" else "Fill region")}
                    }})
                }
            }
            "guide"->{
                row(listOf("close","ruler","predict","oval","_45°","adjust"),setOf(guide,if(snap45)4 else -1,if(expanded)5 else -1)){i->
                    when(i){0->close();4->snap45=!snap45;5->expanded=!expanded;else->guide=i}}
                if(expanded){
                    slider("Angle",rotation,0,359){rotation=it}
                    if(guide>1)slider("Radius %",(radius*100).roundToInt(),4,95){radius=it*.01f}
                    if(guide==3)slider("Height %",(ratio*100).roundToInt(),10,100){ratio=it*.01f}
                    row(listOf("_Snap","_Grid"),if(magnet)setOf(0) else emptySet()){if(it==0)magnet=!magnet else studio.cycleGrid()}
                }
            }
            "selection"->{
                row(listOf("close","box","oval","select","star","check"),setOf(if(selecting==0)-1 else selecting)){i->
                    when(i){0->close();5->{selecting=0;strip=""};else->selecting=i}}
                row(listOf("_New","_+","_−","swap","move","copy","cut","paste"),setOf(selectOp)){i->
                    when(i){0,1,2->{selectOp=i;if(selecting==0)selecting=1}
                        3->{val a=page();selection?.let{a.op(it,Path.Op.DIFFERENCE)};selection=a;selecting=0}
                        4->{strip="";selecting=0;transform()}
                        5->copy(false);6->copy(true);7->{strip="";selecting=0;paste()}}}
                if(selecting==4){
                    slider("Wand tolerance",tolerance,0,255){tolerance=it}
                    row(listOf("_All layers","_Contiguous"),setOf(if(allLayers)0 else -1,if(contiguous)1 else -1)){if(it==0)allLayers=!allLayers else contiguous=!contiguous}
                }
            }
            "styles"->{
                val ids=listOf(0,1,2,3,4,5,6,7,11,12)
                row(listOf("close","line","box","oval","circle","triangle"),setOf(studio.tool)){if(it==0)close() else use(it)}
                row(listOf("pen","hex","star","predict","shape"),setOf(if(studio.tool==0)0 else if(studio.tool in 1..5)-1 else ids.indexOf(studio.tool)-5)){use(if(it==0)0 else ids[it+5])}
            }
            "symmetry"->row(listOf("close","_↔","_↕","_✛","_6×","_12×"),setOf(studio.symmetry)){if(it==0)close() else studio.symmetry=it}
            "perspective"->{
                row(listOf("close","_1 pt","_2 pt","_3 pt"),setOf(perspective)){if(it==0)close() else perspective=it}
                slider("Horizon %",(horizon*100).roundToInt(),5,95){horizon=it*.01f}
            }
            "steady","predict"->{
                val a=strip=="steady"
                row(listOf("close",if(a)"_Steady Stroke" else "_Predictive Stroke","check"),emptySet()){if(it==0)close() else if(it==2)strip=""}
                slider("Strength",if(a)steady else predict,1,100){if(a)steady=it else predict=it}
            }
        }
    }
    private fun shelfTouch(e:MotionEvent,x:Float,y:Float):Boolean{
        if(e.actionMasked==MotionEvent.ACTION_DOWN){
            press=items.indexOfFirst{it.first.contains(x,y)}
            if(press<0 && well)press=-2
            draggingSlider=press in ranges
        }
        if(press == -1)return false
        val idx=press
        val item=items.getOrNull(idx)
        when(e.actionMasked){
            MotionEvent.ACTION_CANCEL->{press=-1;draggingSlider=false}
            MotionEvent.ACTION_UP->{
                press=-1
                if(idx == -2){well=false;if(y<131 && x !in 405f..540f)h.topShortcut(x)}
                else if(item!=null && (draggingSlider || item.first.contains(x,y)))item.second(x)
                draggingSlider=false;idle()
            }
            else->if(draggingSlider)item?.second?.invoke(x)
        }
        h.invalidate();return true
    }
    fun tools(){well=!well;zen=false;h.stopAgents();h.removeCallbacks(autoTask);h.invalidate()}
    fun use(id:Int){cancelTransform();selecting=0;studio.tool=id;zen=false;if(id!=0){guide=0;perspective=0};h.invalidate()}
    private fun styles(){strip="styles";use(if(studio.tool in 1..7)studio.tool else 1)}
    fun guides(){strip="guide";expanded=false;use(0);perspective=0;guide=max(guide,1)}
    private fun vanishing(){strip="perspective";use(0);guide=0;perspective=max(1,perspective)}
    private fun symmetry(){strip="symmetry";studio.symmetry=max(1,studio.symmetry)}
    private fun smoothing(isSteady:Boolean){
        use(0);strip=if(isSteady)"steady" else "predict"
        steady=if(isSteady)(steady.takeIf{it>0}?:38) else 0
        predict=if(isSteady)0 else if(predict==0)38 else predict
    }
    private fun fills(){strip="fill";use(9)}
    private fun selections(){strip="selection";use(0);selecting=1}

    private fun page()=Path().apply{addRect(0f,0f,w,height,Path.Direction.CW)}
    private fun blank()=Bitmap.createBitmap(doc.width,doc.height,Bitmap.Config.ARGB_8888)
    fun layerImage():Bitmap=blank().also{Layers.layer(Canvas(it),doc,doc.active,h.now(),vm)}
    fun composite():Bitmap=blank().also{doc.frame(it,h.now(),vm,tint=h.modEngine.resolveUiPalette().paperTint)}
    private fun editable()=doc.book.visible(doc.active) && !doc.book.frozen(doc.active)
    private fun allow():Boolean{
        if(!editable()){h.showBanner("Choose an unlocked visible layer");return false}
        return true
    }
    fun <T> compute(title:String,task:()->T,done:(T)->Unit){
        if(h.isSavingInProgress)return
        h.stopAgents();h.isSavingInProgress=true;h.savingModalTitle=title;h.savingModalSubtitle="Working on pixels";h.savingProgressFraction=-1f
        h.invalidate()
        Thread({
            val result=runCatching(task)
            h.post{
                h.isSavingInProgress=false
                result.mapCatching(done).onFailure{RunLog.error("pixel edit",it);h.showBanner(it.message?:"Edit failed")}
                h.invalidate()
            }
        },"PixelEdit").start()
    }
    private fun commit(b:Bitmap){
        doc.active.apply{lettering=null;kind="Paint";passes.clear();passes.add(Pass(b))}
        doc.select(doc.book.index)
    }
    fun replacePixels(b:Bitmap){
        if(!allow())return
        studio.change("pixels"){commit(b)}
    }
    fun clearLayer(){
        if(!allow())return
        if(selection==null)replacePixels(blank()) else if(doc.active.animated() || doc.active.passes.any{it.warps.isNotEmpty()}){
            if(!doc.canAdd() || doc.book.layers.sumOf{it.passes.size}>=1024){h.showBanner("Clear needs room for a mask");return}
            val b=blank()
            Canvas(b).drawPath(checkNotNull(selection),Paint(1).apply{color=Color.BLACK})
            studio.change("clear selection"){
                doc.active.passes.add(Pass(b,op=2))
                doc.select(doc.book.index)
            }
        }else{
            val b=layerImage();Canvas(b).drawPath(selection!!,Paint().apply{xfermode=PorterDuffXfermode(PorterDuff.Mode.CLEAR)})
            replacePixels(b)
        }
    }
    private fun clearScreen(){
        val targets=doc.book.layers.filter{doc.book.visible(it) && !doc.book.frozen(it)}
        if(targets.isEmpty()){h.showBanner("All visible layers locked");return}
        val fresh=targets.map{Pass(blank())}
        studio.change("clear visible"){
            targets.forEachIndexed{i,l->l.passes.clear();l.passes.add(fresh[i]);l.lettering=null;l.kind="Paint"}
            doc.select(doc.book.index)
        }
        h.showBanner("Cleared unlocked layers • Undo to restore")
    }
    private fun selectedImage(src:Bitmap):Bitmap{
        val path=selection?:return src
        return blank().also{val c=Canvas(it);c.clipPath(path);c.drawBitmap(src,0f,0f,null)}
    }
    fun copy(cut:Boolean){
        if(cut && !allow())return
        clipboard=selectedImage(layerImage())
        if(cut)clearLayer()
        h.showBanner(if(cut)"Cut to studio clipboard" else "Copied to studio clipboard")
    }
    fun paste(){
        val source=clipboard?:return
        val b=blank()
        Canvas(b).drawBitmap(source,0f,0f,null)
        selection=null;studio.addPixels(b,"Pasted","Image");transform()
    }
    private val typefaces=listOf("sans-serif","serif","monospace","cursive")
    fun textAt(pt:PointF,edit:Lettering?=null){
        val p=Palette(h,if(edit==null)"Text layer" else "Edit text","The active ink color is used for new text.")
        val field=EditText(h.context)
        var size=edit?.size?:max(32,brush.size.roundToInt())
        var family=edit?.face?:0
        var bold=edit?.bold?:false
        var centered=edit?.centered?:true
        var pigment=edit?.color?:color.currentColor
        field.setText(edit?.text?:"");field.hint="Enter text";field.setHintTextColor(p.dim);field.setTextColor(p.white)
        field.setSingleLine(false);field.minLines=2;field.maxLines=5;field.textSize=21f
        fun face()=Typeface.create(typefaces[family],if(bold)Typeface.BOLD else Typeface.NORMAL)
        field.typeface=face()
        p.body.addView(field,-1,-2)
        val spinner=Spinner(android.view.ContextThemeWrapper(h.context,android.R.style.Theme_Material))
        spinner.adapter=ArrayAdapter(spinner.context,android.R.layout.simple_spinner_dropdown_item,listOf("Sans","Serif","Mono","Script"))
        spinner.setSelection(family)
        spinner.onItemSelectedListener=object:AdapterView.OnItemSelectedListener{
            override fun onItemSelected(parent:AdapterView<*>?,v:View?,i:Int,id:Long){family=i;field.typeface=face()}
            override fun onNothingSelected(parent:AdapterView<*>?){}
        }
        p.body.addView(spinner,-1,p.dp(49))
        p.slider("Size",size,8,1024," px"){size=it}
        fun option(n:String,initial:Boolean,action:(Boolean)->Unit){
            p.body.addView(CheckBox(spinner.context).apply{text=n;isChecked=initial;setTextColor(p.white);setOnCheckedChangeListener{_,v->action(v)}},-1,p.dp(44))
        }
        option("Bold",bold){bold=it;field.typeface=face()}
        option("Center alignment",centered){centered=it}
        if(edit!=null)option("Use current color",false){pigment=if(it)color.currentColor else edit.color}
        p.button("Cancel",false){}
        p.button("Apply"){
            val value=field.text.toString().take(4096);check(value.isNotBlank()){"Type some text first"}
            val data=Lettering(value,edit?.x?:pt.x,edit?.y?:pt.y,size,pigment,family,bold,centered)
            val b=blank();val c=Canvas(b)
            val style=Paint(1).apply{typeface=face();textSize=size.toFloat();color=pigment;textAlign=if(centered)Paint.Align.CENTER else Paint.Align.LEFT}
            value.lines().forEachIndexed{i,line->c.drawText(line,data.x,data.y+i*style.fontSpacing,style)}
            if(edit==null)studio.addPixels(b,value.take(32),"Text",data)
            else studio.change("type"){commit(b);doc.active.kind="Text";doc.active.lettering=data}
            use(0)
        }
        p.show()
    }
    // Clip both paint and eraser dabs. Native writes bypass Canvas.clipPath, so
    // restore exact outside pixels after each batched event while a mask is active.
    private var outside:Bitmap?=null
    private var protectedArea:Path?=null
    private var drawing=false
    fun prepareStroke(animated:Boolean):Boolean{
        if(doc.active.lettering!=null){h.showBanner("Text layer • rasterize or add a paint layer");return false}
        if(selection!=null && animated && selection!==doc.pass.cut && !doc.canAdd()){h.showBanner("Selection needs an additional pass");return false}
        return true
    }
    fun beginStroke(animated:Boolean=false){
        drawing=true
        if(animated)return
        val path=selection?:return
        protectedArea=page().apply{op(path,Path.Op.DIFFERENCE)}
        outside=doc.ensureCanvasBitmap().copy(Bitmap.Config.ARGB_8888,false)
    }
    fun clipEvent(){
        val original=outside?:return
        val c=doc.raster();val save=c.save()
        c.clipPath(protectedArea!!)
        c.drawBitmap(original,0f,0f,Paint().apply{xfermode=PorterDuffXfermode(PorterDuff.Mode.SRC)})
        c.restoreToCount(save)
    }
    fun finishStroke(){
        if(!drawing)return
        drawing=false
        clipEvent()
        outside=null;protectedArea=null
        h.session.changed();lapse.capture()
    }
    private var moving:ArtLayer?=null
    private val matrix=Matrix()
    private val bounds=RectF()
    private var pullMode=false
    private var reach=24
    private val pulls=ArrayList<Pull>()
    private var pendingPull:Pull?=null
    private var lift:Path?=null
    fun transform(){
        if(!allow() || moving!=null)return
        if(doc.pass.warps.size>=32){h.showBanner("Transform stack full on this pass");return}
        if((selection!=null || doc.active.passes.any{it.warps.isNotEmpty()}) && doc.active.buffers==null && !doc.canAdd(2)){
            h.showBanner("Selection needs room for two temporary images");return
        }
        if(doc.active.lettering!=null){
            val p=Palette(h,"Transform lettering","Applying keeps the image but ends text editing.")
            p.button("Cancel",false){};p.button("Continue"){startTransform()};p.show()
        }else startTransform()
    }
    private fun startTransform(){
        h.stopAgents();studio.open=false;selecting=0;studio.tool=0
        lift=selection?.let{Path(it)}
        if(lift!=null)lift!!.computeBounds(bounds,true) else bounds.set(0f,0f,w,height)
        moving=doc.active
        matrix.reset();pullMode=false;pulls.clear();pendingPull=null
        updatePreview()
        h.showBanner("Drag or pinch  •  Tap sliders to morph")
    }
    private fun transformOptions(){
        val p=Palette(h,"Live transform","Move first, then pull details. The checkmark commits one undo step.")
        p.grid(listOf(
            Card("Move","move",!pullMode,pulls.isEmpty()){pullMode=false},
            Card("Morph","predict",pullMode){
                if(doc.active.buffers==null && !doc.canAdd(2))h.showBanner("Morph needs room for two temporary images")
                else{pullMode=true;h.showBanner("Drag the artwork to bend it")}
            },
            Card("Mirror","flip",false,pulls.isEmpty()){matrix.postScale(-1f,1f,bounds.centerX(),bounds.centerY());updatePreview()}
        ))
        p.slider("Pull radius",reach,4,100,"%"){reach=it}
        if(pulls.isNotEmpty())p.row("Undo last pull",pulls.size.toString(),"undo"){pulls.removeAt(pulls.lastIndex);updatePreview()}
        p.row("Reset transform",code="back"){pulls.clear();matrix.reset();pullMode=false;updatePreview()}
        p.button("Done"){};p.show()
    }
    private fun updatePreview(){
        val layer=moving?:return
        layer.draft=LiveWarp(lift,Matrix(matrix),pulls+listOfNotNull(pendingPull))
        h.invalidate()
    }
    fun cancelTransform(){
        moving?.let{l->l.draft=null;if(l.passes.none{it.warps.isNotEmpty()})l.buffers=null}
        moving=null;lift=null;pulls.clear();pendingPull=null;matrix.reset();touchMode="";h.invalidate()
    }
    private fun applyTransform(){
        if(moving!==doc.active || !editable()){cancelTransform();return}
        val warp=moving?.draft?:return
        if(matrix.isIdentity && warp.pins.isEmpty()){cancelTransform();return}
        if(warp.pins.isEmpty())selection=lift?.let{Path(it).apply{transform(matrix)}} else selection=null
        moving?.draft=null;moving=null
        studio.change("live transform"){
            doc.pass.warps+=warp
            doc.active.lettering=null;doc.active.kind="Paint"
        }
        cancelTransform()
    }
    private var touchMode=""
    private var anchor=PointF()
    private var probe=PointF()
    private var contour=Path()
    private var baseMatrix=Matrix()
    private var origin=FloatArray(4)
    private fun fingers(e:MotionEvent):FloatArray{
        val a=h.mapPoint(e.x,e.y)
        val b=if(e.pointerCount>1)h.mapPoint(e.getX(1),e.getY(1)) else a
        return floatArrayOf(a.x,a.y,b.x,b.y)
    }
    fun artTouch(e:MotionEvent,bar:Float):Boolean{
        val action=e.actionMasked
        val point=h.mapPoint(e.x,e.y)
        if(action==MotionEvent.ACTION_DOWN){
            touchMode=""
            if(e.y<bar)return false
            anchor=point;probe=point
            touchMode=when{
                moving!=null->if(pullMode)"pull" else "move"
                selecting!=0->"select"
                guide!=0->guideHandle(point).ifEmpty{return false}
                else->return false
            }
            contour=Path().apply{moveTo(point.x,point.y)}
            baseMatrix.set(matrix);origin=fingers(e)
        }
        if(touchMode=="")return false
        if(action==MotionEvent.ACTION_CANCEL){pendingPull=null;updatePreview();touchMode="";draftEnd=null;h.invalidate();return true}
        probe=point
        when(touchMode){
            "pull"->{
                if(pulls.size>=32){h.showBanner("Apply this set of pulls first");touchMode="";return true}
                val r=max(max(w,height)/32f,min(w,height)*reach*.01f)
                val dx=point.x-anchor.x;val dy=point.y-anchor.y
                val factor=min(1f,r*.58f/max(.001f,hypot(dx,dy)))
                pendingPull=Pull(anchor.x,anchor.y,dx*factor,dy*factor,r)
                if(action==MotionEvent.ACTION_UP){
                    if(hypot(dx,dy)>.1f)pulls.add(checkNotNull(pendingPull))
                    pendingPull=null
                }
                updatePreview()
            }
            "move"->when(action){
                MotionEvent.ACTION_POINTER_DOWN->{baseMatrix.set(matrix);origin=fingers(e)}
                MotionEvent.ACTION_POINTER_UP->{baseMatrix.set(matrix);touchMode="wait"}
                MotionEvent.ACTION_MOVE->{
                    val delta=Matrix()
                    if(delta.setPolyToPoly(origin,0,fingers(e),0,min(2,e.pointerCount))){
                        val m=Matrix();m.setConcat(delta,baseMatrix)
                        if(m.mapRadius(1f) in .015f..64f)matrix.set(m)
                        updatePreview()
                    }
                }
            }
            "radius"->{
                val x=point.x-center.x*w;val y=point.y-center.y*height
                rotation=((atan2(y,x)*57.29578f).roundToInt()+360)%360
                if(guide>1)radius=(hypot(x,y)/min(w,height)).coerceIn(.04f,.95f)
            }
            "aspect"->{
                val x=point.x-center.x*w;val y=point.y-center.y*height
                ratio=((x*sin(angle())-y*cos(angle())-h.width*.065f/h.pixelsPerUnit())/(radius*min(w,height))).coerceIn(.1f,1f)
            }
            "handle"->center.set((point.x/w).coerceIn(0f,1f),(point.y/height).coerceIn(0f,1f))
            "select"->{
                val rect=RectF(anchor.x,anchor.y,point.x,point.y).apply{sort()}
                when(selecting){
                    1->contour=Path().apply{addRect(rect,Path.Direction.CW)}
                    2->contour=Path().apply{addOval(rect,Path.Direction.CW)}
                    3->contour.lineTo(point.x,point.y)
                }
                if(action==MotionEvent.ACTION_UP){
                    if(selecting==4)flood(anchor,anchor,true) else{contour.close();applySelection(contour)}
                }
            }
        }
        if(action==MotionEvent.ACTION_UP)touchMode=""
        h.invalidate();return true
    }
    private fun applySelection(path:Path){
        path.op(page(),Path.Op.INTERSECT)
        val old=selection
        val result=if(old==null || selectOp==0)path else Path(old).apply{
            op(path,if(selectOp==1)Path.Op.UNION else Path.Op.DIFFERENCE)
        }
        selection=if(result.isEmpty)null else result
        selecting=0;selectOp=0;h.invalidate()
    }
    private var axisX=1f;private var axisY=0f;private var locked=false
    private fun vpts():List<PointF>{
        val y=horizon*height
        if(perspective==1)return listOf(PointF(w/2,y))
        val result=mutableListOf(PointF(-w*.26f,y),PointF(w*1.26f,y))
        if(perspective==3)result.add(PointF(w/2,-height*.32f))
        return result
    }
    private fun angle()=(if(snap45)(rotation/45f).roundToInt()*45 else rotation)*PI.toFloat()/180
    fun snap(pt:PointF,first:Boolean):PointF{
        if(studio.tool!=0)return pt
        if(perspective!=0){
            if(first){anchor=pt;locked=false;return pt}
            val dx=pt.x-anchor.x;val dy=pt.y-anchor.y
            if(!locked){
                if(hypot(dx,dy)*h.pixelsPerUnit()<6)return anchor
                val pts=vpts().toMutableList()
                if(perspective<3)pts.add(PointF(anchor.x,anchor.y+100))
                if(perspective==1)pts.add(PointF(anchor.x+100,anchor.y))
                var best=-1f
                for(v in pts){
                    val vx=v.x-anchor.x;val vy=v.y-anchor.y;val len=hypot(vx,vy).coerceAtLeast(.001f)
                    val score=abs(vx*dx+vy*dy)/len
                    if(score>best){best=score;axisX=vx/len;axisY=vy/len}
                }
                locked=true
            }
            val d=dx*axisX+dy*axisY
            return PointF(anchor.x+d*axisX,anchor.y+d*axisY)
        }
        if(guide==0 || !magnet)return pt
        val cx=center.x*w;val cy=center.y*height;val dx=pt.x-cx;val dy=pt.y-cy
        val a=angle();val u=dx*cos(a)+dy*sin(a);val v=-dx*sin(a)+dy*cos(a)
        val r=radius*min(w,height)
        val z=atan2(if(guide==3)v/ratio else min(0f,v),u)
        val px=if(guide==1)u else r*cos(z)
        val py=if(guide==1)0f else r*sin(z)*(if(guide==3)ratio else 1f)
        return PointF(cx+px*cos(a)-py*sin(a),cy+px*sin(a)+py*cos(a))
    }
    fun predictPath(pts:List<PointF>):List<PointF>{
        val a=pts.first();val b=pts.last();val dx=b.x-a.x;val dy=b.y-a.y
        val len=hypot(dx,dy)
        if(len>1 && pts.all{abs((it.x-a.x)*dy-(it.y-a.y)*dx)<len*len*predict*.0012f}){
            return pts.indices.map{val f=it.toFloat()/pts.lastIndex;PointF(a.x+dx*f,a.y+dy*f)}
        }
        var points=pts
        repeat(1+predict/10){
            points=points.mapIndexed{i,p->if(i==0 || i==pts.lastIndex)p else PointF(
                (points[i-1].x+2*p.x+points[i+1].x)*.25f,(points[i-1].y+2*p.y+points[i+1].y)*.25f)}
        }
        return points
    }
    private fun guideHandle(pt:PointF):String{
        val dx=pt.x-center.x*w;val dy=pt.y-center.y*height
        val u=dx*cos(angle())+dy*sin(angle());val v=dy*cos(angle())-dx*sin(angle())
        val r=radius*min(w,height);val px=h.width/h.pixelsPerUnit()
        return when{
            hypot(u,v)<px*.048f->"handle"
            hypot(u-r,v)<px*.044f->"radius"
            guide==3 && hypot(u,v+r*ratio+px*.065f)<px*.045f->"aspect"
            else->""
        }
    }
    fun overArt(c:Canvas){
        val unit=1f/h.pixelsPerUnit()
        pen.strokeWidth=2.5f*unit;pen.color=0xaa2989de.toInt()
        if(guide>0){
            c.save();c.translate(w*center.x,height*center.y);c.rotate(angle()*180f/PI.toFloat())
            val r=radius*min(w,height)
            when(guide){
                1->{c.drawLine(-w-height,0f,w+height,0f,pen)
                    val tick=max(1f,18*unit)
                    for(i in -100..100)c.drawLine(i*tick,0f,i*tick,if(i%5==0)tick else tick*.5f,pen)}
                2->c.drawArc(-r,-r,r,r,180f,180f,false,pen)
                3->c.drawOval(-r,-r*ratio,r,r*ratio,pen)
            }
            fun handle(x:Float,y:Float,s:String){
                ink.color=0xeaffffff.toInt();c.drawCircle(x,y,h.width*.032f*unit,ink)
                Marks.draw(c,s,x,y,h.width*.039f*unit,0xff414549.toInt())
            }
            handle(0f,0f,"move");handle(r,0f,"swap")
            if(guide==3)handle(0f,-r*ratio-h.width*.065f*unit,"move")
            c.restore()
        }
        if(perspective>0){
            c.drawLine(0f,horizon*height,w,horizon*height,pen)
            pen.color=0x59327dce
            for(v in vpts())for(i in 0 until 48){
                val a=i*PI.toFloat()/24
                c.drawLine(v.x,v.y,v.x+cos(a)*(w+height)*2,v.y+sin(a)*(w+height)*2,pen)
            }
        }
        fun ants(path:Path){
            pen.color=Color.BLACK;pen.strokeWidth=3*unit;c.drawPath(path,pen)
            pen.pathEffect=DashPathEffect(floatArrayOf(9*unit,9*unit),0f);pen.color=white;c.drawPath(path,pen);pen.pathEffect=null
        }
        if(touchMode=="select")ants(contour)
        if(moving!=null){
            if(pulls.isEmpty() && pendingPull==null){val path=Path(selection?:page());path.transform(matrix);ants(path)}
            pendingPull?.let{pin->pen.color=blue;pen.strokeWidth=2f/h.pixelsPerUnit();c.drawCircle(pin.x,pin.y,pin.radius,pen)}
        }
        else selection?.let{ants(it)}
        if(studio.tool==9 && draftEnd!=null){
            val b=draftEnd!!;pen.color=blue;c.drawLine(draftStart.x,draftStart.y,b.x,b.y,pen)
            ink.color=color.currentColor;c.drawCircle(draftStart.x,draftStart.y,12*unit,ink)
            ink.color=color.previousColor;c.drawCircle(b.x,b.y,12*unit,ink)
        }
    }
    var draftStart=PointF()
    var draftEnd:PointF?=null
    fun place(a:PointF,b:PointF){
        draftEnd=null
        if(studio.tool==8)textAt(b) else flood(a,b,false)
    }
    private fun flood(a:PointF,b:PointF,wand:Boolean){
        val width=doc.width;val rows=doc.height
        if(a.x !in 0f..w || a.y !in 0f..height)return
        val x=a.x.toInt().coerceIn(0,width-1);val y=a.y.toInt().coerceIn(0,rows-1)
        val all=studio.tool==10 && !wand
        val from=if(reverse && fillKind!=0)color.previousColor else color.currentColor
        val to=if(reverse)color.currentColor else color.previousColor
        val alpha=(brush.opacity*2.55f).roundToInt().coerceIn(0,255)
        val time=h.now();val tint=h.modEngine.resolveUiPalette().paperTint
        val erase=color.isColorlessEraser || brush.brushType==SketchBrushType.ERASER
        if(!wand && doc.active.lettering!=null){h.showBanner("Add a paint layer to fill");return}
        compute(if(wand)"Selecting pixels" else "Filling pixels",{
            check(width.toLong()*rows*10<Runtime.getRuntime().maxMemory()/2){"Canvas too large for fill"}
            val seen=BooleanArray(width*rows){all}
            if(!all){
                val bmp=blank()
                if(allLayers)doc.frame(bmp,time,BrushShaderVM(),tint=tint)
                else Layers.layer(Canvas(bmp),doc,doc.active,time,BrushShaderVM())
                val data=IntArray(width*rows);bmp.getPixels(data,0,width,0,0,width,rows);bmp.recycle()
                val seed=y*width+x;val ref=data[seed]
                fun similar(col:Int):Boolean{
                    for(shift in 0..24 step 8)if(abs((col ushr shift and 255)-(ref ushr shift and 255))>tolerance)return false
                    return true
                }
                if(!contiguous){for(i in seen.indices)seen[i]=similar(data[i])}
                else{
                    val stack=IntArray(seen.size);var n=0
                    fun add(i:Int){if(!seen[i] && similar(data[i])){stack[n++]=i;seen[i]=true}}
                    add(seed)
                    while(n>0){
                        val k=stack[--n]
                        if(k>=width)add(k-width)
                        if(k<data.size-width)add(k+width)
                        if(k%width!=0)add(k-1)
                        if(k%width!=width-1)add(k+1)
                    }
                }
            }
            if(wand){
                val region=Region()
                var runs=0
                for(j in 0 until rows){
                    var i=0
                    while(i<width){
                        if(!seen[j*width+i]){i++;continue}
                        val left=i
                        while(i<width && seen[j*width+i])i++
                        check(++runs<=150000){"Use a lower wand tolerance"}
                        region.union(Rect(left,j,i,j+1))
                    }
                }
                Pair<Path?,Bitmap?>(region.boundaryPath,null)
            }else{
                val result=blank();val scan=IntArray(width)
                for(j in 0 until rows){
                    for(i in 0 until width)scan[i]=if(seen[j*width+i])white else 0
                    result.setPixels(scan,0,width,0,j,width,1)
                }
                val dist=hypot(b.x-a.x,b.y-a.y);val r=if(dist<2f)min(w,height)*.4f else dist
                val shader=when(fillKind){
                    1->LinearGradient(a.x,a.y,if(dist<2)a.x+r else b.x,if(dist<2)a.y else b.y,from,to,Shader.TileMode.CLAMP)
                    2->RadialGradient(a.x,a.y,r,from,to,Shader.TileMode.CLAMP)
                    3->SweepGradient(a.x,a.y,intArrayOf(from,to,from),null).apply{setLocalMatrix(Matrix().apply{setRotate(atan2(b.y-a.y,b.x-a.x)*180f/PI.toFloat(),a.x,a.y)})}
                    else->null
                }
                val style=Paint(5).apply{color=from;this.shader=shader;xfermode=PorterDuffXfermode(PorterDuff.Mode.SRC_IN)}
                Canvas(result).drawRect(0f,0f,w,height,style)
                Pair<Path?,Bitmap?>(null,result)
            }
        }){pair->
            val path=pair.first
            if(path!=null)applySelection(path)
            else if(doc.beginPaint(false,erase)){
                doc.history.touch(0f,0f,w,height)
                val c=doc.raster();val save=c.save()
                selection?.let{c.clipPath(it)}
                val paint=Paint().apply{this.alpha=alpha;if(erase && doc.pass.op!=2)xfermode=PorterDuffXfermode(PorterDuff.Mode.DST_OUT)}
                c.drawBitmap(checkNotNull(pair.second),0f,0f,paint)
                c.restoreToCount(save);studio.invalidateThumbs();h.session.changed();lapse.capture()
            }else h.showBanner("Check alpha lock and available memory")
        }
    }
}
