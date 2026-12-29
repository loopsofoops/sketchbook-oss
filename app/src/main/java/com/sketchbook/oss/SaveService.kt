package com.sketchbook.oss

import android.app.*
import android.content.*
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.*
import androidx.core.app.NotificationCompat
import kotlin.math.roundToInt

/** The snapshot belongs to one running export. No worker reads the live bitmap. */
internal fun SketchProjectState.frozenCopy():SketchProjectState {
    val other=SketchProjectState(name,width,height,isDirty,isSavedOnce)
    other.destination=destination;other.reviewOverwrite=reviewOverwrite
    val snapshot=book.snapshot()
    for(layer in snapshot.layers)for(pass in layer.passes){
        val original=pass.pixels
        pass.pixels=if(original==null)Bitmap.createBitmap(width,height,android.graphics.Bitmap.Config.ARGB_8888)
                    else checkNotNull(original.copy(android.graphics.Bitmap.Config.ARGB_8888,false))
        for(index in pass.tracks.indices)pass.tracks[index]=pass.tracks[index].deepCopy()
    }
    other.book=snapshot
    return other
}

class SaveService:Service(){
    private class Job(val title:String,val work:((Float,String)->Unit)->String,val finish:(Result<String>)->Unit)
    companion object{
        private const val CHANNEL="drawing_files"
        private const val ID=4702
        private var pending:Job?=null
        private var active=false
        val busy get()=active || pending!=null
        fun submit(h:SketchWorkspaceView,title:String,work:((Float,String)->Unit)->String,finish:(Result<String>)->Unit){
            if(busy){finish(Result.failure(IllegalStateException("A file is already saving")));return}
            val ctx=h.context
            pending=Job(title,work,finish)
            try{
                val i=Intent(ctx,SaveService::class.java)
                checkNotNull(if(Build.VERSION.SDK_INT>=26)ctx.startForegroundService(i) else ctx.startService(i))
            }catch(e:Exception){pending=null;finish(Result.failure(e));return}
            h.showBanner("Saving $title in background")
            if(Build.VERSION.SDK_INT>=33 && ctx is Activity &&
                ctx.checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS)!=PackageManager.PERMISSION_GRANTED){
                val prefs=ctx.getSharedPreferences("save",0)
                if(!prefs.getBoolean("asked",false)){
                    prefs.edit().putBoolean("asked",true).apply()
                    runCatching{ctx.requestPermissions(arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),3975)}
                }
            }
        }
    }
    override fun onBind(intent:Intent?):IBinder?=null
    private val main=Handler(Looper.getMainLooper())
    private val manager by lazy{getSystemService(NotificationManager::class.java)!!}
    private fun notice(title:String,body:String,percent:Int,finished:Boolean=false):Notification{
        val open=PendingIntent.getActivity(this,0,Intent(this,MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val b=NotificationCompat.Builder(this,CHANNEL)
            .setSmallIcon(R.drawable.ic_save_status).setContentTitle(title).setContentText(body.take(128))
            .setOnlyAlertOnce(true).setOngoing(!finished).setAutoCancel(finished).setContentIntent(open)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
        if(!finished)b.setProgress(100,percent.coerceIn(0,100),percent<0)
        return b.build()
    }
    override fun onStartCommand(intent:Intent?,flags:Int,startId:Int):Int{
        val job=pending
        if(job==null){if(!active)stopSelf(startId);return START_NOT_STICKY}
        pending=null;active=true
        try{
            if(Build.VERSION.SDK_INT>=26)manager.createNotificationChannel(
                NotificationChannel(CHANNEL,"Saves and exports",NotificationManager.IMPORTANCE_LOW))
            startForeground(ID,notice("Saving "+job.title,"Preparing file",-1))
        }catch(e:Exception){
            active=false;stopSelf(startId);job.finish(Result.failure(e));return START_NOT_STICKY
        }
        Thread({
            var tick=0L
            val begun=runCatching{RunLog.begin("Saving "+job.title)}.getOrDefault(SystemClock.elapsedRealtime())
            val result=runCatching{
                job.work{value,status->
                    val time=SystemClock.elapsedRealtime()
                    if(time-tick>600){
                        tick=time
                        runCatching{manager.notify(ID,notice("Saving "+job.title,status,(value*100).roundToInt()))}
                    }
                }
            }
            runCatching{RunLog.end("Saving "+job.title,begun,result.exceptionOrNull())}
            main.post{
                active=false
                stopForeground(STOP_FOREGROUND_REMOVE)
                runCatching{
                    val msg=if(result.isSuccess)"Saved "+job.title else "Could not save "+job.title
                    val text=result.getOrNull()?:result.exceptionOrNull()?.message?:"Check available storage"
                    manager.notify((SystemClock.elapsedRealtime()%10000000).toInt()+10000,notice(msg,text,100,true))
                }
                stopSelf(startId)
                job.finish(result)
            }
        },"Artwork writer").start()
        return START_NOT_STICKY
    }
}
