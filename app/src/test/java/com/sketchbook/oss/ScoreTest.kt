package com.sketchbook.oss

import android.graphics.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.*
import org.robolectric.annotation.*
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScoreTest {
    @Test fun entireLibraryAndGuides(){
        val tools=ScoreLibrary.sets().flatMap{it.brushes}
        check(tools.size==100 && tools.distinctBy{it.name}.size==100)
        val b=Bitmap.createBitmap(160,160,Bitmap.Config.ARGB_8888)
        val c=Canvas(b)
        val vm=BrushShaderVM()
        val pixels=IntArray(160*160)
        for(tool in tools){
            val code=tool.modParams.getValue("code")
            check(Scores.valid(code))
            check(Scores.knobs(tool).isNotEmpty())
            val st=TemporalAnimatedStroke(Color.BLUE,3.8f,0f,0,0f,code)
            st.nodes.add(TemporalDabNode(80f,80f,0f,1f,50f,255,0f))
            b.eraseColor(0)
            vm.motion.render(c,null,listOf(st),null,.61f)
            b.getPixels(pixels,0,160,0,0,160,160)
            check(pixels.any{it ushr 24!=0}){tool.name}
        }
        for(code in ScoreLibrary.fields.values)Scores.background(c,code,160f,160f,.5f)
        for(guide in Lessons.examples.values)InkScore(guide.second,false)
        check(!Scores.valid(InkScore.HEADER+"unknown 1 2 3"))
        b.recycle()
    }

    @Test fun saveAndRecoverLiveArtwork(){
        val p=SketchProjectState("Live",96,96)
        p.book.paper.score=ScoreLibrary.fields.values.first()
        val mask=Path().apply{addRect(0f,0f,60f,90f,Path.Direction.CW)}
        p.ensureCanvasBitmap().setPixel(4,4,Color.RED)
        val code=ScoreLibrary.sets()[3].brushes.first().modParams.getValue("code")
        p.pass.tracks.add(DiagnosticsTests.sample(code,6))
        p.pass.cut=mask
        p.pushUndoSnapshot()
        p.pass.warps=listOf(LiveWarp(mask,Matrix().apply{setTranslate(8f,0f)},listOf(Pull(24f,18f,6f,1f,25f))))
        check(p.undo() && p.pass.warps.isEmpty())
        check(p.redo() && p.pass.warps.size==1)
        check(p.beginPaint(false,false) && p.active.passes.size==2)
        check(p.pass.warps.isEmpty() && p.pass.cut==null)
        val frozen=p.frozenCopy()
        val b=Bitmap.createBitmap(96,96,Bitmap.Config.ARGB_8888)
        val vm=BrushShaderVM()
        frozen.frame(b,.35f,vm)
        val f=File.createTempFile("live-sketch",".tif",RuntimeEnvironment.getApplication().cacheDir)
        try{
            ProjectReader.saveBook(f,b,frozen,.35f)
            val book=checkNotNull(ProjectReader.decode(f).book)
            check(book.paper.score==p.book.paper.score)
            val pass=book.active.passes.first()
            check(pass.cut!=null && pass.warps.single().pins.single().dx==6f)
            check(pass.tracks.single().vmCode==code)
            ProjectReader.saveBook(f,b,frozen,.35f,journal="{}")
            check(ProjectReader.recover(f,emptySet()).first.book?.tracks()?.size==1)
        }finally{f.delete();b.recycle();frozen.releaseAll();p.releaseAll()}
    }

    @Test fun selectionMovesOnlyInsideAndKeepsAnimating(){
        val p=SketchProjectState("Area",100,100)
        p.book.paper.visible=false
        p.ensureCanvasBitmap().setPixel(92,92,Color.RED)
        val s=TemporalAnimatedStroke(Color.BLUE,3.8f,0f,0,0f,InkScore.HEADER+"oval 0 0 50+32*sin(t) 50 0 0 0 100")
        s.nodes.add(TemporalDabNode(20f,20f,0f,1f,16f,255,0f))
        p.temporalStrokes.add(s)
        val mask=Path().apply{addRect(0f,0f,40f,40f,Path.Direction.CW)}
        p.pass.warps=listOf(LiveWarp(mask,Matrix().apply{setTranslate(45f,0f)},emptyList()))
        val out=Bitmap.createBitmap(100,100,Bitmap.Config.ARGB_8888)
        val vm=BrushShaderVM()
        p.frame(out,0f,vm)
        check(out.getPixel(92,92)==Color.RED && out.getPixel(20,20)==0)
        check(out.getPixel(65,20)==Color.BLUE && out.getPixel(75,20)==0)
        p.frame(out,1.57f,vm)
        check(out.getPixel(75,20)==Color.BLUE && p.temporalStrokes.single()===s)
        out.recycle();p.releaseAll()
    }
}
