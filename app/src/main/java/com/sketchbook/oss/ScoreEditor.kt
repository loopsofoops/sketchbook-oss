package com.sketchbook.oss

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.*
import android.text.*
import android.text.style.ForegroundColorSpan
import android.view.*
import android.view.inputmethod.InputMethodManager
import android.widget.*
import org.json.JSONObject
import kotlin.math.*

internal object ScoreShelf {
    private fun prefs(ctx:Context)=ctx.getSharedPreferences("ink-shelf-1",0)
    fun load(ctx:Context):SketchBrushSet?{
        val set=SketchBrushSet("inkShelf","My motion brushes")
        prefs(ctx).all.toSortedMap().forEach{(key,v)->
            if(key.startsWith("userInk"))runCatching{
                val obj=JSONObject(v as String)
                val code=obj.getString("body")
                Scores.read(InkScore.HEADER+code)
                set.brushes.add(ScoreLibrary.brush(key,obj.getString("name"),code))
            }
        }
        return set.takeIf{it.brushes.isNotEmpty()}
    }
    fun save(h:SketchWorkspaceView,title:String,body:String,existing:SketchBrushItem?,size:Float,gap:Float,speed:String){
        val sets=h.brushAndColorModal.brushSets
        val shelf=sets.firstOrNull{it.id=="inkShelf"}?:SketchBrushSet("inkShelf","My motion brushes").also{sets.add(it)}
        val b=existing?:ScoreLibrary.brush("userInk"+System.currentTimeMillis(),title,body,size,gap).also{shelf.brushes.add(it)}
        b.name=title;b.size=size;b.spacing=gap
        b.modParams=b.modParams+mapOf("code" to InkScore.HEADER+body,"speed" to speed)
        h.brushAndColorModal.colorState.isColorlessEraser=false
        prefs(h.context).edit().putString(b.id,JSONObject().put("name",title).put("body",body).toString()).apply()
        h.desk.selectBrush(b.id);h.desk.saveBrushes()
    }
}

internal class ScoreEditor(private val host:SketchWorkspaceView,private val paper:Boolean){
    private val ctx=host.context
    private val dialog=Dialog(ctx,android.R.style.Theme_Material_Dialog_NoActionBar)
    private val blue=0xff78bdff.toInt()
    private val muted=0xffa9bacb.toInt()
    private val slate=0xff252e3a.toInt()
    private val night=0xff10161f.toInt()
    private val white=0xfff1f6fd.toInt()
    private val modal=host.brushAndColorModal
    private val current=modal.selectedBrush()
    private val first=current.modParams["code"]?.takeIf{Scores.isInk(it)}?.removePrefix(InkScore.HEADER)
    private var size=if(first!=null)current.size else 80f
    private var gap=if(first!=null)current.spacing else 76f
    private var speed=if(first!=null)current.modParams["speed"]?:"3.8" else "3.8"
    private var timeline:SeekBar?=null
    private val initial=if(paper)host.project.book.paper.score.ifEmpty{ScoreLibrary.fields.values.first()}
        else first?:"knob spread 36 6 78\ntri 0 0 86 spread 9*sin(t+i) 5 0 100\ntri -18 0 41 spread/2 0 0 0 72"
    private var source=initial
    private var program:InkScore?=null
    private var stroke:TemporalAnimatedStroke?=null
    private val brushPainter=InkPainter()
    private val root=box()
    private val tabs=box(true)
    private val content=box()
    private val scroll=ScrollView(ctx)
    private val state=label("",12,muted)
    private val name=EditText(ctx)
    private var running=true
    private var position=0f
    private var last=System.nanoTime()
    private var dark=paper || ColorStudioState.colorToHsl(modal.colorState.currentColor)[2]>.45f
    private var single=false
    private val history=ArrayDeque<String>()
    private var editor:EditText?=null
    private fun dp(n:Int)=(ctx.resources.displayMetrics.density*n).roundToInt()
    private fun box(horizontal:Boolean=false)=LinearLayout(ctx).apply{
        orientation=if(horizontal)LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        gravity=Gravity.CENTER_VERTICAL
    }
    private fun bg(color:Int,rad:Int=12)=GradientDrawable().apply{setColor(color);cornerRadius=dp(rad).toFloat()}
    private fun label(value:String,sz:Int=14,tint:Int=white)=TextView(ctx).apply{
        text=value;textSize=sz.toFloat();setTextColor(tint);gravity=Gravity.CENTER_VERTICAL
        setLineSpacing(dp(2).toFloat(),1f);setPadding(dp(8),dp(6),dp(8),dp(6))
    }
    private fun chip(value:String,selected:Boolean=false,action:()->Unit)=label(value,13,if(selected)night else blue).apply{
        gravity=Gravity.CENTER;typeface=Typeface.create("sans-serif-medium",0)
        background=bg(if(selected)blue else slate,10)
        isClickable=true;setOnClickListener{action()}
    }
    private fun LinearLayout.slot(v:View,weight:Float=1f,h:Int=43){
        addView(v,LinearLayout.LayoutParams(0,dp(h),weight).apply{setMargins(dp(2),dp(3),dp(2),dp(3))})
    }
    private fun status(msg:String,ok:Boolean){
        state.text=msg;state.setTextColor(if(ok)0xff82d9c0.toInt() else 0xffffad95.toInt())
    }
    private val preview=object:View(ctx){
        override fun onDraw(c:Canvas){
            val now=System.nanoTime()
            if(running){
                position+=(now-last).coerceIn(0L,100000000L)*1e-9f
                timeline?.progress=((position%12f)*100).toInt()
            }
            last=now
            c.drawColor(if(dark)0xff0a1019.toInt() else 0xffedf1f5.toInt())
            val score=program
            if(score!=null){
                if(paper)brushPainter.paper(c,score,width.toFloat(),height.toFloat(),position)
                else stroke?.let{
                    val n=c.save()
                    c.translate(width*.5f,height*.5f)
                    val scale=min(width/700f,height/270f)
                    c.scale(scale,scale)
                    brushPainter.stroke(c,it,position)
                    c.restoreToCount(n)
                }
            }
            if(running && isShown)postInvalidateOnAnimation()
        }
    }
    private fun refresh(){
        try{
            val score=InkScore(source,paper)
            if(!paper){
                val chosen=modal.colorState.currentColor
                val st=TemporalAnimatedStroke(chosen,speed.toFloatOrNull()?:3.8f,0f,0,0f,InkScore.HEADER+source)
                val n=if(single)1 else (540f/(size*gap*.01f)).roundToInt().coerceIn(3,48)
                for(j in 0 until n){
                    val f=if(n==1).5f else j.toFloat()/(n-1)
                    val a=if(single)0f else atan2(292f*cos(f*6.283f),540f)
                    val r=if(single)86f else min(62f,size*.55f)*(.45f+.55f*sin(f*3.14159f))
                    st.nodes.add(TemporalDabNode(540*(f-.5f),46*sin(6.283f*f),-sin(a),cos(a),r,255,0f,
                        cos(a),sin(a),a*57.29578f,.5f+.5f*sin(f*3.14159f),j))
                }
                stroke=st
            }
            program=score
            status("●  Live    ·    ${source.lines().size} lines    ·    ${score.knobs.size} controls",true)
        }catch(e:IllegalArgumentException){status(e.message?:"Check this line",false)}
        preview.invalidate()
    }
    private fun remember(){
        if(history.lastOrNull()!=source)history.addLast(source)
        while(history.size>30)history.removeFirst()
    }
    private fun load(title:String,code:String){
        remember();source=code
        if(!paper)name.setText(title)
        refresh();showTab(0)
    }
    private fun heading(s:String){content.addView(label(s.uppercase(),11,blue).apply{letterSpacing=.1f;setPadding(dp(8),dp(14),0,dp(6))})}
    private fun detail(s:String){content.addView(label(s,14,muted))}
    private fun item(title:String,subtitle:String,action:()->Unit){
        val row=box().apply{background=bg(slate);setPadding(dp(7),dp(6),dp(7),dp(6))}
        row.addView(label(title+"    ›",15))
        row.addView(label(subtitle,12,muted))
        row.setOnClickListener{action()}
        content.addView(row,LinearLayout.LayoutParams(-1,-2).apply{setMargins(0,dp(3),0,dp(3))})
    }
    private fun compileNow(){
        val e=editor?.text
        if(e!=null){
            e.getSpans(0,e.length,ForegroundColorSpan::class.java).forEach{e.removeSpan(it)}
            Regex("(?m)^([a-z]+)|\\b(sin|cos|frac|floor|abs|rand)\\b|#[^\\n]*").findAll(e).forEach{match->
                val color=if(match.value.startsWith("#"))muted else if(match.groupValues[1].isEmpty())0xffedad79.toInt() else blue
                e.setSpan(ForegroundColorSpan(color),match.range.first,match.range.last+1,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
        }
        refresh()
    }
    private val delayed=Runnable{compileNow()}
    private fun codePage(){
        val row=box(true)
        row.slot(chip("Undo"){
            if(history.isNotEmpty()){source=history.removeLast();showTab(0);refresh()}
        })
        row.slot(chip("Original"){remember();source=initial;showTab(0);refresh()})
        row.slot(chip("+ Shape"){
            val e=editor?:return@chip
            e.append("\noval 0 0 42 20 30*t 4 0 90")
            e.setSelection(e.length())
        })
        content.addView(row)
        val input=EditText(ctx).apply{
            inputType=InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            setTextColor(white);textSize=13f;typeface=Typeface.MONOSPACE;gravity=Gravity.TOP
            background=bg(0xff0e141d.toInt());setPadding(dp(12),dp(14),dp(12),dp(14))
            setText(source);minLines=9;setHorizontallyScrolling(false)
            setLineSpacing(dp(4).toFloat(),1f)
            addTextChangedListener(object:TextWatcher{
                override fun beforeTextChanged(s:CharSequence?,a:Int,b:Int,d:Int){}
                override fun onTextChanged(s:CharSequence?,a:Int,b:Int,d:Int){}
                override fun afterTextChanged(s:Editable?){
                    remember();source=s.toString()
                    preview.removeCallbacks(delayed);preview.postDelayed(delayed,160)
                }
            })
            filters=arrayOf(InputFilter.LengthFilter(4096))
        }
        editor=input
        content.addView(input,-1,-2)
        detail("shape   x   y   halfWidth   halfHeight   angle   weight   hue   alpha   [copies]   [light]")
        if(!paper && first==null)detail("This brush uses the original engine. You're editing a new motion brush from a starter sketch.")
        compileNow()
    }
    private fun controls(){
        refresh()
        val plan=runCatching{InkScore(source,paper)}.getOrNull()
        if(plan==null){detail("Fix the code before adjusting controls.");return}
        if(plan.knobs.isEmpty())detail("Declare a knob in Code or try a lesson in Learn.")
        var group=""
        for(k in plan.knobs){
            val part=k.name.substringBefore('_',"")
            if(part!=group){heading(part.replace(Regex("([0-9]+)$")){" "+it.value});group=part}
            val bar=box(true)
            val value=label(k.value.toString(),13,blue)
            bar.addView(label(k.name.substringAfter('_').replace('_',' ')),LinearLayout.LayoutParams(0,-2,1f));bar.addView(value)
            content.addView(bar)
            val seek=SeekBar(ctx).apply{
                max=1000;progress=((k.value-k.low)/(k.high-k.low)*1000).roundToInt()
                progressTintList=ColorStateList.valueOf(blue);thumbTintList=ColorStateList.valueOf(white)
                contentDescription=k.name
                setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                    override fun onStartTrackingTouch(bar:SeekBar?){remember()}
                    override fun onStopTrackingTouch(bar:SeekBar?){}
                    override fun onProgressChanged(bar:SeekBar?,v:Int,user:Boolean){
                        if(!user)return
                        val raw=k.low+(k.high-k.low)*v/1000f
                        val x=if(k.name.endsWith("_count"))round(raw) else round(raw*100)/100f
                        value.text=x.toString()
                        source=Scores.replace(source,k,x)
                        refresh()
                    }
                })
            }
            content.addView(seek,-1,dp(40))
        }
    }
    private fun presets(){
        if(paper){
            heading("Live backgrounds")
            for((title,code) in ScoreLibrary.fields)item(title,code.lines().last().substringBefore(" ")+"   ·   Load shader"){load(title,code)}
            item("Remove shader","Keep paper, gradient and texture"){applyPaper("")}
        }else{
            heading("Choose a starting point")
            for(set in modal.brushSets){
                val choices=set.brushes.filter{Scores.isInk(it.modParams["code"])}
                if(choices.isEmpty())continue
                item(set.name,"${choices.size} programs    ·    "+choices.take(2).joinToString("   /   "){it.name}){
                    content.removeAllViews();scroll.scrollTo(0,0)
                    item("‹  All sets",set.name){showTab(2)}
                    for(b in choices)item(b.name,"Size ${b.size.roundToInt()}   ·   Spacing ${b.spacing.roundToInt()}%"){
                        size=b.size;gap=b.spacing;speed=b.modParams["speed"]?:"3.8";load(b.name+" copy",b.modParams.getValue("code").removePrefix(InkScore.HEADER))
                    }
                }
            }
        }
    }
    private fun learn(){
        heading("Tap a lesson to try it")
        detail("Each example opens in Code. Tap Undo to return. Pause and scrub to study the motion.")
        for((title,lesson) in Lessons.examples)item(title,lesson.first){load(title,lesson.second)}
        if(paper){
            heading("Shader layers")
            detail("Paper spans −100 to 100 on both axes. Hue is absolute. Use linear, sweep or radial with the same columns as a mark. Width sets the gradient radius. Weight becomes the second hue offset. Layers paint from top to bottom in the code.")
            item("Moving dawn","Slide two radial lights across a mirrored gradient."){load("Dawn",ScoreLibrary.fields.values.first())}
        }
        for((title,body) in Lessons.notes){heading(title);detail(body)}
        heading("Shape names")
        detail(InkScore.SHAPES)
    }
    private fun showTab(index:Int){
        editor?.let{(ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(it.windowToken,0)}
        preview.removeCallbacks(delayed);editor=null
        content.removeAllViews();tabs.removeAllViews()
        listOf("Code","Controls","Presets","Learn").forEachIndexed{i,title->tabs.slot(chip(title,i==index){showTab(i)})}
        when(index){0->codePage();1->controls();2->presets();else->learn()}
        scroll.post{scroll.scrollTo(0,0)}
    }
    private fun applyPaper(code:String){
        host.studio.change("paper shader"){
            host.project.book.paper.apply{score=code;visible=true}
        }
        modal.editingPaper=false
        host.popupState=TopPopupState.NONE;dialog.dismiss();host.invalidate()
    }
    private fun save(copy:Boolean){
        val problem=runCatching{InkScore(source,paper)}.exceptionOrNull()
        if(problem!=null){status(problem.message?:"Check code",false);return}
        if(paper){applyPaper(source);return}
        val title=name.text.toString().trim().take(48).ifEmpty{"My motion brush"}
        val replace=if(!copy && current.id.startsWith("userInk"))current else null
        ScoreShelf.save(host,title,source,replace,size,gap,speed)
        modal.subOverlay=BrushSubOverlay.NONE
        modal.brushTopTab=BrushModalTopTab.SETTINGS_SLIDERS
        host.popupState=TopPopupState.NONE
        dialog.dismiss();host.showBanner("Selected  ·  "+title);host.invalidate()
    }
    fun show(){
        dialog.setCanceledOnTouchOutside(false)
        root.background=bg(0xff181f29.toInt(),20);root.setPadding(dp(10),dp(8),dp(10),dp(8))
        val head=box(true)
        head.addView(label(if(paper)"Live paper" else "Motion studio",18).apply{typeface=Typeface.DEFAULT_BOLD},LinearLayout.LayoutParams(0,-2,1f))
        head.addView(chip("Close"){dialog.dismiss()},dp(62),dp(40))
        root.addView(head,-1,dp(48))
        if(!paper){
            name.setSingleLine();name.setTextColor(white);name.textSize=15f
            name.setText(if(first==null)"New motion brush" else current.name+if(current.id.startsWith("userInk"))"" else " copy")
            name.hint="Brush name";name.setHintTextColor(muted);name.background=bg(slate);name.setPadding(dp(12),0,dp(12),0)
            root.addView(name,-1,dp(42))
        }
        preview.background=bg(night);preview.clipToOutline=true
        root.addView(preview,-1,dp(142))
        root.addOnLayoutChangeListener{_,_,_,_,b,_,_,_,_->
            val compact=b<dp(540)
            val ph=dp(if(compact)72 else if(b<dp(650))108 else 142)
            if(preview.layoutParams.height!=ph)preview.layoutParams=preview.layoutParams.apply{height=ph}
            if(!paper)name.visibility=if(compact && !name.hasFocus())View.GONE else View.VISIBLE
        }
        val transport=box(true)
        val play=chip("Pause"){ }
        play.setOnClickListener{running=!running;play.text=if(running)"Pause" else "Play";last=System.nanoTime();preview.invalidate()}
        transport.slot(play)
        transport.slot(SeekBar(ctx).apply{
            timeline=this
            max=1200;progressTintList=ColorStateList.valueOf(blue);contentDescription="Scrub twelve seconds"
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                override fun onStartTrackingTouch(bar:SeekBar?){running=false;play.text="Play"}
                override fun onStopTrackingTouch(bar:SeekBar?){}
                override fun onProgressChanged(bar:SeekBar?,v:Int,user:Boolean){if(user){position=v*.01f;preview.invalidate()}}
            })
        },2f)
        if(!paper){
            val flip=chip("Stamp"){}
            flip.setOnClickListener{single=!single;flip.text=if(single)"Stroke" else "Stamp";refresh()}
            transport.slot(flip)
            transport.slot(chip("Paper"){dark=!dark;preview.invalidate()})
        }
        root.addView(transport)
        state.maxLines=2;root.addView(state)
        root.addView(tabs)
        scroll.addView(content,-1,-2)
        root.addView(scroll,LinearLayout.LayoutParams(-1,0,1f))
        val foot=box(true)
        if(!paper && current.id.startsWith("userInk"))foot.slot(chip("Save copy"){save(true)})
        foot.slot(chip(if(paper)"Apply shader" else "Save & use",true){save(false)},1.6f,48)
        root.addView(foot)
        root.isFocusableInTouchMode=true;root.requestFocus()
        dialog.setContentView(root)
        dialog.window?.apply{
            setBackgroundDrawable(ColorDrawable(0));setDimAmount(.52f)
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE or WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN)
        }
        dialog.setOnDismissListener{preview.removeCallbacks(delayed);running=false}
        dialog.show()
        dialog.window?.setLayout(min(dp(540),host.width-dp(12)),WindowManager.LayoutParams.MATCH_PARENT)
        showTab(0);refresh()
    }
}
