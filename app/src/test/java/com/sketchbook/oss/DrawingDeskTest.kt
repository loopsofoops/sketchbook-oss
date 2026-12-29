package com.sketchbook.oss

import android.graphics.*
import android.view.*
import java.io.File
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DrawingDeskTest {
    @Test fun launchPaintQuickToolsAndUndo(){
        val prev=Thread.getDefaultUncaughtExceptionHandler()
        val ctrl=Robolectric.buildActivity(MainActivity::class.java)
        try{
            val a=ctrl.setup().get()
            check(!a.isFinishing && !a.isDestroyed)
            val content=a.findViewById<ViewGroup>(android.R.id.content)
            val view=(content.getChildAt(0) as ViewGroup).getChildAt(0) as SketchWorkspaceView
            view.project=SketchProjectState("Test",256,256)
            view.layout(0,0,1080,2240)
            val screen=Bitmap.createBitmap(1080,2240,Bitmap.Config.ARGB_8888)
            val canvas=Canvas(screen);view.draw(canvas)
            check((screen.getPixel(540,1120) ushr 24)>0)
            var t=800L
            fun tap(x:Float,y:Float){
                for(a0 in listOf(MotionEvent.ACTION_DOWN,MotionEvent.ACTION_UP)){
                    val e=MotionEvent.obtain(t,t+a0*22L,a0,x,y,0)
                    view.onTouchEvent(e);e.recycle()
                }
                t+=80L;view.draw(canvas)
            }
            check(view.desk.selectBrush("b14"))
            view.desk.brush.size=30f
            view.desk.brush.opacityLightPressure=100f
            view.desk.brush.opacityHeavyPressure=100f
            tap(540f,1185f)
            val b=view.project.ensureCanvasBitmap()
            check(Color.alpha(b.getPixel(128,128))>0)
            tap(540f,2104f);check(view.desk.quick)
            tap(369f,1923f);check(!view.desk.quick && view.desk.color.isColorlessEraser)
            tap(540f,1185f)
            check(Color.alpha(b.getPixel(128,128))==0)
            check(view.project.undo() && Color.alpha(b.getPixel(128,128))>0)
            view.desk.color.setFromColorInt(Color.BLUE,true)
            check(!view.desk.color.isColorlessEraser)
            tap(540f,2104f);tap(200f,800f);check(!view.desk.quick)
            tap(470f,61f);check(view.desk.showingTools)
            tap(738f,209f);check(view.studio.tool==9)
            tap(470f,191f);check(view.desk.fillKind==1)
            tap(185f,191f);check(view.studio.tool==0)
            view.project.isDirty=false
            screen.recycle()
        }finally{
            ctrl.pause().stop().destroy()
            Thread.setDefaultUncaughtExceptionHandler(prev)
        }
    }

    @Test fun layeredDocumentRoundTrip(){
        val p=SketchProjectState("Layers",64,64)
        p.book.paper.visible=false;p.book.paper.gradient=2;p.book.paper.angle=43
        p.book.groups[1]=Folder("Print")
        p.active.folder=1
        val img=p.ensureCanvasBitmap()
        Canvas(img).drawRect(8f,8f,36f,36f,Paint().apply{color=Color.RED})
        check(p.addLayer())
        p.active.clipped=true
        p.ensureCanvasBitmap().eraseColor(Color.BLUE)
        val output=Bitmap.createBitmap(64,64,Bitmap.Config.ARGB_8888)
        p.frame(output,0f,BrushShaderVM())
        check(output.getPixel(20,20)==Color.BLUE && output.getPixel(48,48)==0)
        val temp=File.createTempFile("studio", ".tif",RuntimeEnvironment.getApplication().cacheDir)
        try{
            ProjectReader.saveBook(temp,output,p,3.5f)
            val result=ProjectReader.decode(temp)
            val book=checkNotNull(result.book)
            check(book.active.clipped && book.groups[1]?.name=="Print")
            check(book.paper.gradient==2 && book.paper.angle==43 && result.clock==3.5f)
            check(book.layers.first().passes.first().pixels!!.sameAs(img))
            val privateData=org.json.JSONObject().put("uri","content://studio/exact/42").toString()
            ProjectReader.saveBook(temp,img,p,3.5f,journal=privateData)
            val restored=ProjectReader.recover(temp,emptySet())
            check(restored.second.getString("uri")=="content://studio/exact/42")
            check(restored.first.book?.active?.clipped==true)
            check(temp.inputStream().use{it.read()}==0x53)
        }finally{temp.delete()}
    }

    @Test fun frozenMotionRoundTrip(){
        val doc=SketchProjectState("Motion",128,128)
        val ink=MotionSet.create().brushes[2]
        ink.modParams=ink.modParams+mapOf("fx.1" to "140","fx.36" to "90","fx.37" to "7")
        val profile=checkNotNull(MotionControls.profile(ink))
        doc.ensureCanvasBitmap().setPixel(15,15,Color.GREEN)
        val stroke=TemporalAnimatedStroke(Color.BLUE,3.8f,0f,0,0f,MotionSet.codes[2],motionProfile=profile)
        stroke.nodes.add(TemporalDabNode(64f,64f,0f,1f,32f,255,0f))
        doc.temporalStrokes.add(stroke)
        val snapshot=doc.frozenCopy()
        doc.ensureCanvasBitmap().eraseColor(Color.RED)
        check(snapshot.ensureCanvasBitmap().getPixel(15,15)==Color.GREEN)
        val file=File.createTempFile("motion", ".tif",RuntimeEnvironment.getApplication().cacheDir)
        try{
            val image=Bitmap.createBitmap(128,128,Bitmap.Config.ARGB_8888)
            snapshot.frame(image,.25f,BrushShaderVM())
            ProjectReader.saveBook(file,image,snapshot,.25f)
            val book=checkNotNull(ProjectReader.decode(file).book)
            check(profile.contentEquals(checkNotNull(book.tracks().single().motionProfile)))
        }finally{snapshot.releaseAll();file.delete()}
    }
    @Test fun brushControls(){
        val sets=DefaultBrushCatalog.createDefaultSets()
        val ink=sets.first().brushes.first()
        val motion=sets.last().brushes.first()
        check("Animation" in motion.controls())
        check("Rotation & shape" in motion.controls())
        check("Rotation & shape" !in ink.controls())
        check(motion.controls().values.sumOf{it.size}>=36)
        val spin=motion.controls().getValue("Rotation & shape")[1]
        spin.set(120f)
        val saved=checkNotNull(MotionControls.profile(motion))
        spin.set(0f)
        check(saved[1]==120f && MotionControls.profile(motion)==null)
        check("Variation" in ink.controls())
        val knob=ink.controls().getValue("Tip & spacing").first()
        knob.set(27f);check(ink.spacing==27f)
    }
}
