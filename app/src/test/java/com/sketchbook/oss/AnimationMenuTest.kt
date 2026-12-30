package com.sketchbook.oss

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.ViewGroup
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk=[34])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AnimationMenuTest {
    @Test fun directSaveTargetsRemainSeparateFromTiffAndShare() {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        val controller = Robolectric.buildActivity(MainActivity::class.java)
        try {
            val activity = controller.setup().get()
            val root = activity.findViewById<ViewGroup>(android.R.id.content)
            val view = (root.getChildAt(0) as ViewGroup).getChildAt(0) as SketchWorkspaceView
            view.project = SketchProjectState("Export", 128, 128)
            view.popupState = TopPopupState.BUTTON1_MAIN
            for (w in listOf(720, 1080)) {
                val h = w * 2
                view.layout(0, 0, w, h)
                val screen = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                try {
                    val scale = w / 1080f
                    val canvas = Canvas(screen)
                    fun action(x: Int, y: Int) = view.findHitZone(x * scale, y * scale)?.id
                    for (duration in listOf(3.5f, 45f)) {
                        view.animExportDurationSec = duration
                        view.draw(canvas)
                        check(action(180, 428) == "MENU_SAVE")
                        check(action(500, 428) == "ACTION_SAVE_COPY")
                        check(action(520, 548) == "EDIT_ANIM_DURATION_BOX")
                        check(action(104, 667) == "ACTION_SAVE_ANIM_MP4")
                        check(action(311, 667) == "ACTION_SAVE_ANIM_WEBM")
                        check(action(518, 667) == "ACTION_SAVE_ANIM_GIF")
                        check(action(280, 786) == "MENU_IMPORT")
                        check(action(280, 1024) == "MENU_SHARE")
                    }
                } finally { screen.recycle() }
            }
        } finally {
            controller.pause().stop().destroy()
            Thread.setDefaultUncaughtExceptionHandler(previous)
        }
    }
}
