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
class Snap {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun inbox() = runCase("inbox")
    @Test fun wallet() = runCase("wallet")
    @Test fun reserve() = runCase("reserve")
    private fun runCase(id: String) {
        val start = System.nanoTime()
        val out = File("shots").apply { mkdirs() }
        val w = 1166
        val h = 2393
        lateinit var view: ComposeView
        ui.runOnUiThread {
            val activity = ui.activity
            activity.window.setDecorFitsSystemWindows(false)
            val root = FrameLayout(activity)
            view = ComposeView(activity)
            root.addView(view,FrameLayout.LayoutParams(w,h))
            activity.setContentView(root)
            view.setContent {
                CompositionLocalProvider(LocalDensity provides Density(2.75f,1f)) {
                    when (id) {
                        "inbox" -> lab.round.inbox.Product(false,false,false)
                        "wallet" -> lab.round.wallet.Product(true,false,false)
                        "reserve" -> lab.round.reserve.Product(false,false,false)
                    }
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
            ui.onNodeWithTag(name,useUnmergedTree=true).assertIsDisplayed().assertHasClickAction().performClick()
            ui.waitForIdle()
        }
        try {
            capture("Home0")
            tap("open")
            capture("Detail0")
            tap("action")
            capture("Detail1")
            tap("back")
            capture("Home1")
            ui.onNodeWithTag("action",useUnmergedTree=true).assertDoesNotExist()
        } finally {
            image.recycle()
        }
    }
}
