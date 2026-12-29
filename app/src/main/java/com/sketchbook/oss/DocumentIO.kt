package com.sketchbook.oss

import android.content.*
import android.graphics.*
import android.net.Uri
import android.os.*
import android.provider.MediaStore
import java.io.*
import java.util.concurrent.Executors
import org.json.JSONObject

/** An opened TIFF is a document handle. Display names never identify existing files. */
internal object Documents {
    private fun read(ctx:Context,u:Uri)=checkNotNull(ctx.contentResolver.openInputStream(u)){"Cannot read original TIFF"}
    private fun put(ctx:Context,u:Uri,file:File){
        val out=checkNotNull(ctx.contentResolver.openOutputStream(u,"wt")){"Document is read only"}
        out.use { stream -> file.inputStream().use{it.copyTo(stream,131072)} }
    }
    private fun matches(ctx:Context,u:Uri,file:File):Boolean {
        val bytes=ByteArray(65536);val ref=ByteArray(65536)
        return read(ctx,u).buffered().use{src->
            DataInputStream(file.inputStream().buffered()).use{f->
                var equal=true
                while(equal){
                    val n=src.read(bytes)
                    if(n<0)break
                    f.readFully(ref,0,n)
                    for(i in 0 until n)if(ref[i]!=bytes[i]){equal=false;break}
                }
                equal && f.read()==-1
            }
        }
    }
    @Synchronized private fun replace(ctx:Context,u:Uri,file:File) {
        check(u.scheme=="content" || u.scheme=="file" && Build.VERSION.SDK_INT<29)
        val backup=File.createTempFile("original-", ".tif",ctx.noBackupFilesDir)
        var keep=false
        try {
            read(ctx,u).use{src->FileOutputStream(backup).use{dst->
                check(src.copyTo(dst,131072)>0L){"Original TIFF is empty"}
                dst.fd.sync()
            }}
            try{
                put(ctx,u,file)
                check(matches(ctx,u,file)){"Document write could not be verified"}
            }catch(e:Exception){
                val unchanged=runCatching{matches(ctx,u,backup)}.getOrDefault(false)
                if(!unchanged)keep=!runCatching{put(ctx,u,backup);matches(ctx,u,backup)}.getOrDefault(false)
                if(keep)throw IOException("Check original. Recovery TIFF kept in the app. Use Save copy.",e)
                throw IOException("Original unchanged. Reopen with write access or use Save copy.",e)
            }
        }finally{if(!keep)backup.delete()}
    }
    fun save(ctx:Context,doc:SketchProjectState?,file:File,name:String):String {
        val uri=doc?.destination
        if(uri!=null){
            replace(ctx,Uri.parse(uri),file)
            return "Original TIFF updated"
        }
        val cr=ctx.contentResolver
        val out:Uri
        if(Build.VERSION.SDK_INT>=29){
            val meta=ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME,name)
                put(MediaStore.MediaColumns.MIME_TYPE,"image/tiff")
                put(MediaStore.MediaColumns.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS+"/SketchBookOSS")
                put(MediaStore.MediaColumns.IS_PENDING,1)
            }
            out=checkNotNull(cr.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,meta))
            try{
                put(ctx,out,file)
                meta.clear();meta.put(MediaStore.MediaColumns.IS_PENDING,0)
                check(cr.update(out,meta,null,null)>0)
            }catch(t:Throwable){runCatching{cr.delete(out,null,null)};throw t}
        } else {
            val dir=File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),"SketchBookOSS")
            check(dir.isDirectory || dir.mkdirs())
            var f=File(dir,name)
            var num=1
            while(!f.createNewFile())f=File(dir,name.substringBeforeLast('.')+" ("+(num++)+").tif")
            try { file.inputStream().use{src->f.outputStream().use{src.copyTo(it)}} }catch(t:Throwable){f.delete();throw t}
            out=Uri.fromFile(f)
        }
        doc?.destination=out.toString()
        return "Downloads / SketchBookOSS"
    }
}

/** Only private journals carry a destination URI. A shared TIFF cannot redirect a future save. */
internal class Session(private val host:SketchWorkspaceView) {
    private val app=host.context.applicationContext
    private val folder=File(app.noBackupFilesDir,"drawing-session")
    private val main=Handler(Looper.getMainLooper())
    private var revision=0L
    val currentRevision get()=revision
    private var saved=-1L
    private var queued=false
    private var restoring=false
    private var penDown=false
    private val later=Runnable{checkpoint()}
    companion object {
        private val worker=Executors.newSingleThreadExecutor()
        @Volatile private var writing=false
    }

    fun input(down:Boolean){penDown=down}
    fun changed(){
        if(restoring)return
        revision++
        main.removeCallbacks(later)
        main.postDelayed(later,950)
    }
    fun checkpoint(force:Boolean=false){
        main.removeCallbacks(later)
        if(restoring || saved==revision || !force && queued)return
        if(!force && (penDown || host.isSavingInProgress)){main.postDelayed(later,700);return}
        val p=host.project
        if(!p.isDirty && p.destination==null && revision==0L)return
        val ver=revision
        val t=host.now()
        val tint=host.modEngine.resolveUiPalette().paperTint
        // Freeze on the UI thread. The writer never reads a mutable drawing in progress.
        val frozen=try{
            p.frozenCopy()
        }catch(e:Throwable){RunLog.error("freeze",e);host.showBanner("Recovery low on memory • Save now");return}
        queued=true;saved=ver;writing=true
        worker.execute {
            val ok=runCatching{
                check(folder.isDirectory || folder.mkdirs())
                val slot=File(folder,"slot")
                val target=if(slot.exists() && slot.readText()=="a")"b" else "a"
                val meta=JSONObject().put("name",frozen.name.take(256)).put("dirty",frozen.isDirty).put("review",frozen.reviewOverwrite)
                    .put("saved",frozen.isSavedOnce).put("uri",frozen.destination?:"")
                // One atomic rename binds metadata to its matching pixels.
                ProjectReader.saveBook(File(folder,target+".oss"),frozen.ensureCanvasBitmap(),frozen,t,tint,meta.toString())
                val next=File(folder,"slot.next")
                FileOutputStream(next).use{out->out.write(target.toByteArray());out.fd.sync()}
                check(next.renameTo(slot))
            }.onFailure{RunLog.error("checkpoint",it)}.isSuccess
            frozen.releaseAll();writing=false
            main.post{
                queued=false
                if(!ok){if(saved==ver)saved=-1;host.showBanner("Recovery write failed • Save manually")}
                if(revision!=ver && saved!=revision)main.postDelayed(later,600)
            }
        }
    }
    fun restore(){
        if(!folder.exists() && !writing)return
        restoring=true
        host.isSavingInProgress=true;host.savingModalTitle="Restoring sketch";host.savingModalSubtitle="Opening layers"
        val known=host.modEngine.getInjectedModBrushes().mapNotNull{it.modParams["code"]}.toSet()
        worker.execute{
            val result=runCatching{
                val current=runCatching{File(folder,"slot").readText()}.getOrDefault("a")
                val keys=if(current=="a")listOf("a","b") else listOf("b","a")
                keys.firstNotNullOfOrNull{key->runCatching{
                    ProjectReader.recover(File(folder,key+".oss"),known)
                }.getOrNull()}?:error("Recovery unavailable")
            }
            main.post{
                host.isSavingInProgress=false
                result.onSuccess{(loaded,data)->
                    host.installImported(loaded,data.optString("name","Recovered"),data.optString("uri").ifEmpty{null})
                    host.project.isDirty=data.optBoolean("dirty",true)
                    host.project.isSavedOnce=data.optBoolean("saved")
                    host.project.reviewOverwrite=data.optBoolean("review")
                    saved=revision
                    host.showBanner("Restored • "+host.project.name)
                }.onFailure{host.showBanner("Could not restore last sketch");RunLog.error("restore",it)}
                restoring=false;host.invalidate()
            }
        }
    }
}
