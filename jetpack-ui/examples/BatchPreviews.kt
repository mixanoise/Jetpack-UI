package lab.round

import android.graphics.Bitmap
import android.graphics.Canvas
import android.os.Looper
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru-rRU-w424dp-h870dp-440dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
// Adapt the sample calls below to the real composables in your test host.
// Keep application data and screen state injectable. Configure ComponentActivity in the host.
class BatchPreviews {
    @Test fun render() {
        val start = System.nanoTime()
        val host = Robolectric.buildActivity(ComponentActivity::class.java).setup()
        val activity = host.get()
        val root = File("shots").apply { mkdirs() }
        val out = java.nio.file.Files.createTempDirectory(root.toPath(), "preview-").toFile()
        println("PREVIEW_DIR " + out.path)
        val w = 1166
        val h = 2393
        val screen = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).apply { density = 440 }
        val spec = View.MeasureSpec.EXACTLY
        val queue = shadowOf(Looper.getMainLooper())
        fun elapsed(t:Long) = (System.nanoTime()-t)/1_000_000
        try {
            for (cycle in listOf("example")) {
                val batch = System.nanoTime()
                for (detail in listOf(false,true)) for (active in listOf(false,true)) {
                    val ts = System.nanoTime()
                    val name = (if(detail) "Detail" else "Home") + (if(active) "1" else "0")
                    val view = ComposeView(activity)
                    activity.setContentView(view)
                    view.setContent {
                        CompositionLocalProvider(LocalDensity provides Density(2.75f,1f)) {
                            // Replace this sample with the real UI for the selected case.
                            androidx.compose.foundation.text.BasicText("$cycle  detail=$detail  active=$active")
                        }
                    }
                    queue.idle()
                    view.measure(View.MeasureSpec.makeMeasureSpec(w,spec), View.MeasureSpec.makeMeasureSpec(h,spec))
                    view.layout(0,0,w,h)
                    screen.eraseColor(android.graphics.Color.WHITE)
                    view.draw(Canvas(screen))
                    val draw = elapsed(ts)
                    val target = File(out, cycle + name + ".png")
                    val partial = File(out, cycle + name + ".partial")
                    partial.outputStream().buffered().use {
                        check(screen.compress(Bitmap.CompressFormat.PNG, 100, it))
                    }
                    check(!target.exists() && partial.renameTo(target))
                    println("SNAP "+cycle+" "+name+" draw_ms="+draw+" total_ms="+elapsed(ts))
                    view.disposeComposition()
                }
                println("BATCH "+cycle+" duration_ms="+elapsed(batch)+" overall_ms="+elapsed(start))
            }
        } finally {
            screen.recycle()
            host.pause().stop().destroy()
        }
    }
}
