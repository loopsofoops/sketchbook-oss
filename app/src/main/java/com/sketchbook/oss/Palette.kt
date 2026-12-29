package com.sketchbook.oss

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.*
import android.graphics.drawable.*
import android.view.*
import android.widget.*
import androidx.core.graphics.PathParser
import kotlin.math.*

internal object Marks {
    private val paths=mapOf(
        "select" to "M3 8V3H8 M11 3H14 M17 3H21V8 M21 11V13 M3 11V14 M3 17V21H8 M11 21H13 M12 11L16 22L18 18L22 16Z",
        "move" to "M12 2V22 M2 12H22 M9 5L12 2L15 5 M9 19L12 22L15 19 M5 9L2 12L5 15 M19 9L22 12L19 15",
        "fill" to "M4 4Q12 1 19 4V19Q12 22 4 19Z M4 4Q12 7 19 4 M4 14Q8 11 12 14T19 14 M6 8Q-3 15 7 16",
        "ruler" to "M2 16L16 2L22 8L8 22Z M5 13L8 16 M8 10L10 12 M11 7L14 10 M14 4L16 6",
        "mirror" to "M12 2V22 M9 5Q1 8 6 12Q12 16 4 19 M15 5Q23 8 18 12Q12 16 20 19",
        "shape" to "M3 10H14V21H3Z M9 8A6 6 0 1 1 21 8A6 6 0 1 1 9 8",
        "steady" to "M2 16Q8 22 13 13 M15 10L16 9 M17 5A2.5 2.5 0 1 1 22 5A2.5 2.5 0 1 1 17 5",
        "predict" to "M2 19C15 18 8 5 22 4C10 6 17 20 2 19Z",
        "image" to "M12 4H3V21H21V12 M3 18L9 12L13 16L16 14L21 19 M18 2V10 M14 6H22 M6 8H8",
        "perspective" to "M2 8L12 2L22 8V21L12 17L2 21Z M2 12L12 7L22 12 M2 16L12 12L22 16 M12 2V17 M7 5V19 M17 5V19",
        "text" to "M3 8V4H21V8 M12 4V21 M8 21H16",
        "movie" to "M2 6H15V18H2Z M15 10L22 6V18L15 14 M6 10H7",
        "timer" to "M3 9A6 6 0 1 0 15 9A6 6 0 1 0 3 9 M9 5V9L12 11 M17 6H22V21H4V18 M18 14V17H14",
        "copy" to "M9 8H21V22H9Z M6 16H3V2H15V5",
        "cut" to "M4 3L20 21 M20 3L4 21 M3 18A3 3 0 1 0 9 18A3 3 0 1 0 3 18 M15 18A3 3 0 1 0 21 18A3 3 0 1 0 15 18",
        "paste" to "M8 4H4V22H20V4H16 M8 3H16V7H8Z M8 12H16 M8 16H14",
        "duplicate" to "M8 8H21V21H8Z M5 16H3V3H16V5 M11 14H18 M14.5 10.5V17.5",
        "clear" to "M4 5H13L17 9V12 M4 5V21H18 M9 16H22V8H17 M4 5L8 1H15L20 6",
        "merge" to "M3 6H8L11 9 M21 6H16L13 9 M12 2V15 M8 11L12 15L16 11 M4 17V21H20V17",
        "trash" to "M3 6H21 M9 6V3H15V6 M6 6L7 21H17L18 6 M10 10V17 M14 10V17",
        "hidden" to "M2 12Q12 -2 22 12Q12 26 2 12Z M3 3L21 21",
        "lock" to "M5 10H19V21H5Z M8 10V7A4 4 0 0 1 16 7V10 M12 14V17",
        "alpha" to "M4 12A8 8 0 1 0 20 12A8 8 0 1 0 4 12 M12 4V20 M4 12H20 M7 7L17 17 M17 7L7 17",
        "adjust" to "M2 6H6 M10 6H22 M2 12H14 M18 12H22 M2 18H8 M12 18H22 M6 4H10V8H6Z M14 10H18V14H14Z M8 16H12V20H8Z",
        "clip" to "M5 3V14H20 M14 8L20 14L14 20",
        "group" to "M2 5H10L13 8H22V20H2Z M2 10H22",
        "flip" to "M12 2V22 M8 6H2V18H8Z M16 6H22V18H16Z",
        "pick" to "M4 17L16 5L19 8L7 20L3 21Z M12 5L19 12 M16 5L19 2L22 5L19 8",
        "pen" to "M3 21L5 14L17 2L22 7L10 19Z M5 14L10 19 M14 5L19 10",
        "swap" to "M4 8Q11 -1 20 7 M20 3V8H15 M20 16Q13 25 4 17 M4 21V16H9 M5 12H8 M16 12H19",
        "fit" to "M2 8V3H8 M16 3H22V8 M2 16V21H8 M16 21H22V16 M6 11A5 5 0 1 0 16 11A5 5 0 1 0 6 11 M15 15L19 19",
        "close" to "M5 5L19 19 M19 5L5 19",
        "check" to "M3 12L9 18L21 5",
        "add" to "M12 3V21 M3 12H21",
        "undo" to "M9 5L2 12L9 19V15Q19 15 22 20Q21 9 9 9Z",
        "redo" to "M15 5L22 12L15 19V15Q5 15 2 20Q3 9 15 9Z",
        "back" to "M15 3L6 12L15 21",
        "next" to "M9 3L18 12L9 21",
        "layers" to "M2 8L12 3L22 8L12 13Z M2 12L12 17L22 12 M2 16L12 21L22 16",
        "paper" to "M4 3H20V21H4Z M4 9H20 M4 15H20 M10 3V21 M15 3V21",
        "star" to "M12 2L15 9L22 10L17 15L18 22L12 18L6 22L7 15L2 10L9 9Z",
        "oval" to "M2 12A10 7 0 1 0 22 12A10 7 0 1 0 2 12",
        "line" to "M3 21L21 3",
        "box" to "M3 5H21V19H3Z",
        "circle" to "M3 12A9 9 0 1 0 21 12A9 9 0 1 0 3 12",
        "triangle" to "M12 3L22 21H2Z",
        "hex" to "M2 12L7 3H17L22 12L17 21H7Z",
        "drop" to "M12 2Q5 10 5 15A7 7 0 1 0 19 15Q19 10 12 2Z"
    ).mapValues{PathParser.createPathFromPathData(it.value)}
    private val p=Paint(1).apply{strokeJoin=Paint.Join.MITER;strokeCap=Paint.Cap.BUTT;strokeWidth=1.28f}
    fun draw(c:Canvas,key:String,x:Float,y:Float,size:Float,color:Int){
        c.save();c.translate(x-size*.5f,y-size*.5f);c.scale(size/24f,size/24f)
        p.style=Paint.Style.STROKE;p.color=color
        if(key=="alpha"){
            val r=Path().apply{addCircle(12f,12f,10f,Path.Direction.CW)}
            c.clipPath(r);p.style=Paint.Style.FILL
            for(i in 0..3)for(j in 0..3){
                p.color=if((i+j)%2==0)Color.WHITE else 0xff747982.toInt()
                c.drawRect(2f+5*i,2f+5*j,7f+5*i,7f+5*j,p)
            }
        }else (paths[key]?:paths["circle"])?.let{c.drawPath(it,p)}
        c.restore()
    }
}
internal class Glyph(ctx:Context,val code:String,val tint:Int):View(ctx){
    override fun onDraw(c:Canvas)=Marks.draw(c,code,width*.5f,height*.5f,min(width,height)*.85f,tint)
}
internal class Card(val label:String,val icon:String="circle",val selected:Boolean=false,val enabled:Boolean=true,val action:()->Unit)
internal class Palette(val host:SketchWorkspaceView,title:String,subtitle:String="",private val light:Boolean=false,val up:(()->Unit)?=null){
    val ctx=host.context
    val dialog=Dialog(ctx,android.R.style.Theme_Material_Dialog_NoActionBar)
    val white=if(light)0xff30353b.toInt() else Color.WHITE
    val blue=if(light)0xff1469bd.toInt() else 0xff63b3ff.toInt()
    val dim=if(light)0xff5a636c.toInt() else 0xffb5bac0.toInt()
    private val surface=if(light)0xffeeeeef.toInt() else 0xff303135.toInt()
    private val tile=if(light)Color.WHITE else 0xff303135.toInt()
    fun dp(n:Int)=(n*ctx.resources.displayMetrics.density).roundToInt()
    fun bg(color:Int,r:Int=8)=GradientDrawable().apply{cornerRadius=0f;setColor(color)}
    fun box(horizontal:Boolean=false)=LinearLayout(ctx).apply{
        orientation=if(horizontal)LinearLayout.HORIZONTAL else LinearLayout.VERTICAL
        gravity=Gravity.CENTER_VERTICAL
    }
    fun label(s:String,sz:Int=14,ink:Int=white)=TextView(ctx).apply{
        text=s;textSize=sz.toFloat();setTextColor(ink);gravity=Gravity.CENTER_VERTICAL;includeFontPadding=false
    }
    val root=box()
    val body=box()
    val foot=box(true)
    private val scroller=ScrollView(ctx)
    private val available get()=if(host.height>0)host.height else ctx.resources.displayMetrics.heightPixels
    fun runSafe(op:()->Unit){
        try{op();host.invalidate()}catch(e:OutOfMemoryError){host.showBanner("Not enough memory for this edit")}
        catch(e:Exception){RunLog.error("studio action",e);host.showBanner(e.message?:"Edit unavailable")}
    }
    fun close(){dialog.dismiss()}
    private fun actionView(code:String,action:()->Unit)=Glyph(ctx,code,blue).apply{
        setPadding(dp(6),dp(6),dp(6),dp(6));contentDescription=code
        setOnClickListener{close();runSafe(action)}
    }
    init{
        root.background=bg(surface,16);root.clipToOutline=true
        val head=box(true)
        head.setPadding(dp(12),dp(12),dp(12),dp(10))
        up?.let{head.addView(actionView("back",it),dp(34),dp(36))}
        val titles=box()
        titles.setPadding(dp(6),0,dp(4),0)
        titles.addView(label(title,17).apply{typeface=Typeface.create("sans-serif-medium",0);maxLines=2;ellipsize=android.text.TextUtils.TruncateAt.END})
        if(subtitle.isNotEmpty())titles.addView(label(subtitle,12,dim).apply{setPadding(0,dp(5),0,0)})
        head.addView(titles,LinearLayout.LayoutParams(0,-2,1f))
        head.addView(actionView("close"){},dp(35),dp(35))
        root.addView(head,-1,-2)
        body.setPadding(dp(10),dp(2),dp(10),dp(10))
        scroller.addView(body,-1,-2)
        root.addView(scroller,LinearLayout.LayoutParams(-1,-2,1f))
        root.addView(foot,-1,-2)
        dialog.setContentView(root)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window?.apply{setBackgroundDrawable(ColorDrawable(0));setDimAmount(if(light).12f else .22f)}
    }
    fun show(top:Boolean=false){
        dialog.show()
        val width=min(dp(382),(if(host.width>0)host.width else ctx.resources.displayMetrics.widthPixels)-dp(38)).coerceAtLeast(dp(180))
        val height=max(dp(160),available-(if(top)dp(72) else dp(42)))
        root.measure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(height,View.MeasureSpec.AT_MOST))
        dialog.window?.apply{
            setLayout(width,min(height,root.measuredHeight))
            if(top){setGravity(Gravity.TOP or Gravity.CENTER_HORIZONTAL);attributes=attributes.apply{y=dp(48)}}
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
        }
    }
    fun section(s:String){body.addView(label(s.uppercase(),11,dim).apply{letterSpacing=.12f;setPadding(dp(9),dp(15),0,dp(7))})}
    fun grid(cards:List<Card>,columns:Int=3){
        for(row in cards.chunked(columns)){
            val bar=box(true)
            for(i in 0 until columns){
                val cell=box()
                val card=row.getOrNull(i)
                if(card!=null)with(cell){
                    gravity=Gravity.CENTER
                    val color=if(card.selected)blue else white
                    background=RippleDrawable(ColorStateList.valueOf(0x445597ee),bg(if(card.selected)0x3361abff else tile,7),null)
                    alpha=if(card.enabled)1f else .32f
                    addView(Glyph(ctx,card.icon,color),dp(if(light)27 else 24),dp(if(light)27 else 24))
                    addView(label(card.label,if(columns==4)11 else 12,color).apply{
                        gravity=Gravity.CENTER;maxLines=2;setPadding(dp(1),dp(3),dp(1),0)
                    },-1,dp(34))
                    isEnabled=card.enabled;contentDescription=card.label
                    if(card.enabled)setOnClickListener{close();runSafe(card.action)}
                }
                bar.addView(cell,LinearLayout.LayoutParams(0,dp(if(light)68 else 65),1f).apply{val d=dp(2);setMargins(d,d,d,d)})
            }
            body.addView(bar,-1,-2)
        }
    }
    fun row(s:String,value:String="",code:String="",on:Boolean=false,swatch:Int=0,op:()->Unit){
        val r=box(true)
        r.setPadding(dp(12),0,dp(10),0);r.background=bg(0xff343538.toInt())
        if(code!="")r.addView(Glyph(ctx,code,if(on)blue else white),dp(21),dp(21))
        if(swatch!=0)r.addView(View(ctx).apply{background=bg(swatch,12)},dp(22),dp(22))
        r.addView(label(s,15,if(on)blue else white).apply{setPadding(dp(8),0,dp(4),0);maxLines=2},LinearLayout.LayoutParams(0,-2,1f))
        r.addView(label(value,13,dim))
        r.addView(Glyph(ctx,if(on)"check" else "next",if(on)blue else dim),dp(22),dp(22))
        r.setOnClickListener{close();runSafe(op)}
        body.addView(r,LinearLayout.LayoutParams(-1,dp(45)).apply{setMargins(dp(2),dp(2),dp(2),dp(2))})
    }
    fun slider(s:String,value:Int,lo:Int,hi:Int,suffix:String="",action:(Int)->Unit){
        val bar=box(true);bar.setPadding(dp(10),dp(10),dp(12),0)
        val number=label(value.toString()+suffix,14,blue)
        bar.addView(label(s,14),LinearLayout.LayoutParams(0,-2,1f));bar.addView(number)
        val knob=SeekBar(ctx).apply{
            max=hi-lo;progress=value-lo
            progressTintList=ColorStateList.valueOf(blue);thumbTintList=ColorStateList.valueOf(white)
            contentDescription=s
            setOnSeekBarChangeListener(object:SeekBar.OnSeekBarChangeListener{
                override fun onProgressChanged(b:SeekBar?,v:Int,user:Boolean){
                    number.text=(v+lo).toString()+suffix
                    runSafe{action(v+lo)}
                }
                override fun onStartTrackingTouch(b:SeekBar?){}
                override fun onStopTrackingTouch(b:SeekBar?){}
            })
        }
        number.setOnClickListener{host.showSimpleInputModal("$s ($lo – $hi)",(knob.progress+lo).toString()){text->
            text.trim().toIntOrNull()?.let{knob.progress=it.coerceIn(lo,hi)-lo}
        }}
        body.addView(bar,-1,-2);body.addView(knob,-1,dp(38))
    }
    fun button(s:String,primary:Boolean=true,action:()->Unit){
        val bt=label(s,15,if(primary)blue else dim)
        bt.gravity=Gravity.CENTER;bt.setOnClickListener{close();runSafe(action)}
        foot.addView(bt,LinearLayout.LayoutParams(0,dp(48),1f))
    }
}
