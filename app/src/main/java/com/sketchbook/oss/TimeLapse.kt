package com.sketchbook.oss

import android.graphics.*
import java.io.File
import java.util.concurrent.Executors
import kotlin.math.*

/** Capture the artwork after edits. Menus and touches never enter the frames. */
internal class TimeLapse(private val h:SketchWorkspaceView){
    private val folder=File(h.context.noBackupFilesDir,"timelapse")
    private val writer=Executors.newSingleThreadExecutor()
    private val vm by lazy{BrushShaderVM()}
    private fun files()=folder.listFiles()?.filter{it.extension=="jpg"}?.sortedBy{it.name}.orEmpty()
    var running=false
    private var every=1
    private var step=0
    private var rate=12
    private var count=files().size
    private var pending=0
    fun reset(){running=false;step=0}
    fun capture(){
        if(!running || step++%every!=0 || pending>=4)return
        if(count>=2400 || h.context.noBackupFilesDir.usableSpace<100L*1024*1024){
            running=false;h.showBanner("Time-lapse paused • export to free space");return
        }
        runCatching{
            val doc=h.project
            val k=min(1f,1280f/max(doc.width,doc.height))
            fun edge(n:Int)=max(16,(n*k).roundToInt() and -2)
            val b=Bitmap.createBitmap(edge(doc.width),edge(doc.height),Bitmap.Config.ARGB_8888)
            doc.frame(b,h.now(),vm,true,h.modEngine.resolveUiPalette().paperTint)
            val id=System.currentTimeMillis().toString()+"-"+(count++).toString().padStart(5,'0')
            pending++
            writer.execute{
                val ok=runCatching{
                    check(folder.isDirectory || folder.mkdirs())
                    val tmp=File(folder,"pending")
                    tmp.outputStream().use{check(b.compress(Bitmap.CompressFormat.JPEG,94,it))}
                    check(tmp.renameTo(File(folder,"$id.jpg")))
                }.isSuccess
                b.recycle()
                h.post{pending--;if(!ok){running=false;h.showBanner("Time-lapse storage unavailable")}}
            }
        }.onFailure{running=false;h.showBanner("Time-lapse paused • memory low")}
    }
    fun menu(){
        if(SaveService.busy){h.showBanner("A file is already saving");return}
        val p=Palette(h,"Time-lapse","$count frames   •   "+(if(running)"Recording" else "Paused")+"   •   1280 px maximum")
        p.slider("Capture every",every,1,20," edits"){every=it}
        p.slider("Playback",rate,1,30," fps"){rate=it}
        p.row(if(running)"Pause" else if(count>0)"Resume recording" else "Start recording",code="movie",on=running){
            running=!running
            if(running){step=0;capture()}
        }
        if(count>0){
            p.row("Save MP4",code="movie"){export()}
            p.row("Discard recorded frames",code="trash"){
                val confirm=Palette(h,"Discard time-lapse?","This permanently removes the recorded frames.")
                confirm.button("Cancel",false){}
                confirm.button("Discard"){
                    reset();count=0;writer.execute{files().forEach{it.delete()}}
                }
                confirm.show()
            }
        }
        p.show()
    }
    private fun export(){
        running=false
        val ctx=h.context.applicationContext
        val fps=rate
        SaveService.submit(h,"Time-lapse · MP4",{progress->
            writer.submit(java.lang.Runnable{}).get()
            val frames=files();check(frames.isNotEmpty())
            val bounds=BitmapFactory.Options().apply{inJustDecodeBounds=true}
            BitmapFactory.decodeFile(frames.first().path,bounds)
            val w=bounds.outWidth;val ht=bounds.outHeight
            var idx=-1;var image:Bitmap?=null
            try{
                ProjectStorageManager.movie(ctx,"TimeLapse-"+System.currentTimeMillis(),w,ht,
                    max(.5f,frames.size.toFloat()/fps),false,progress){target,time->
                    val i=(time*fps+.0001f).toInt().coerceIn(frames.indices)
                    if(i!=idx){image?.recycle();image=checkNotNull(BitmapFactory.decodeFile(frames[i].path));idx=i}
                    val src=checkNotNull(image)
                    val scale=min(target.width.toFloat()/src.width,target.height.toFloat()/src.height)
                    val dx=(target.width-src.width*scale)/2;val dy=(target.height-src.height*scale)/2
                    Canvas(target).drawBitmap(src,null,RectF(dx,dy,target.width-dx,target.height-dy),Paint(3))
                }
            }finally{image?.recycle()}
        }){result->h.showBanner(result.getOrElse{it.message?:"Time-lapse export failed"})}
    }
}
