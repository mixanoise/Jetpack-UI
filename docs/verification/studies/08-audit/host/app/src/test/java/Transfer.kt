package lab.round

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru-rRU-w424dp-h870dp-440dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Transfer {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun order() = runCase("regular")
    @Test fun compact() = runCase("compact",880,1848,1.3f)
    private fun runCase(id: String, w:Int=1166,h:Int=2393,scale:Float=1f) {
        val start = System.nanoTime()
        val out = File("transfer").apply { mkdirs() }


        lateinit var view: ComposeView
        ui.runOnUiThread {
            val activity = ui.activity
            activity.window.setDecorFitsSystemWindows(false)
            val root = FrameLayout(activity)
            view = ComposeView(activity)
            root.addView(view,FrameLayout.LayoutParams(w,h))
            activity.setContentView(root)
            view.setContent {
                CompositionLocalProvider(LocalDensity provides Density(2.75f,scale)) {
                    lab.round.cycle.Product(true,false,false)
                }
            }
        }
        val image = Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).apply { density = 440 }
        fun capture(state: String) {
            ui.waitForIdle()
            ui.runOnIdle {
                check(view.width==w && view.height==h) { "Render area ${view.width}x${view.height}" }
                image.eraseColor(0)
                view.draw(Canvas(image))
            }
            File(out,id+state+".png").outputStream().buffered().use {
                check(image.compress(Bitmap.CompressFormat.PNG,100,it))
            }
            File(out,id+state+".txt").writeText(ui.onRoot(useUnmergedTree=true).printToString())
            println("SNAP $id $state "+(System.nanoTime()-start)/1000000)
        }
        fun tap(name: String) {
            val node = ui.onNodeWithTag(name,useUnmergedTree=true)
            if (id=="compact" && !node.isDisplayed()) node.performScrollTo()
            node.assertIsDisplayed().assertHasClickAction().performClick()
            ui.waitForIdle()
        }
        try {
            capture("Home0")
            check("На обслуживании" in ui.onRoot(useUnmergedTree=true).printToString())
            ui.onNode(SemanticsMatcher.expectValue(androidx.compose.ui.semantics.SemanticsProperties.StateDescription,"На обслуживании"),useUnmergedTree=true).assertExists()
            tap("open")
            capture("Detail0")
            fun detailText(label:String) {
                check(label in ui.onRoot(useUnmergedTree=true).printToString().replace('\u00a0',' ')) { "Missing "+label }
            }
            detailText("19:10")
            val center=ui.onNodeWithTag("action",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot.center
            tap("action")
            capture("Detail1")
            detailText("18:30")
            detailText("19:10")
            val cancel=ui.onNodeWithTag("cancel",useUnmergedTree=true).fetchSemanticsNode().boundsInRoot
            println("EXTRA book="+center+" cancelRect="+cancel+" overlapCenter="+cancel.contains(center))
            check(!cancel.contains(center)) { "Double tap would cancel" }

            tap("back")
            capture("Home1")
            fun expect(text:String) {
                val tree=ui.onRoot(useUnmergedTree=true).printToString()
                check(text in tree.replace('\u00a0',' ')) { "Not found "+text }
            }
            expect("18:30")
            tap("open")
            expect("Повседневная")
            tap("cancel")
            tap("cotton")
            expect("19:40")
            expect("320")
            tap("action")
            expect("18:30")
            expect("Хлопок")
            tap("cancel")
            tap("back")
            println("EXTRA cycle reopen, cancel, reselect, end time and back OK "+id)
            check(File(out,id+"Home0.png").length()>0)
        } finally {
            image.recycle()
        }
    }
}
