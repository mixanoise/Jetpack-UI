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
class Review {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun cafePrice() = runCase("cafeb")
    private fun runCase(id: String) {
        val start = System.nanoTime()
        val out = File("post-review").apply { mkdirs() }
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
                    lab.round.review.Product(false,false,false)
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
        fun visible(text: String) = ui.onAllNodesWithText(text, useUnmergedTree = true)
            .onFirst().assertIsDisplayed()
        fun choose(name: String) {
            ui.onNodeWithContentDescription(name, useUnmergedTree=true)
                .assertIsDisplayed().performTouchInput { click() }
            ui.waitForIdle()
        }
        fun absent(text: String) = ui.onAllNodesWithText(text, useUnmergedTree = true).assertCountEquals(0)
        try {
            capture("Home0")
            tap("open")
            capture("Detail0")
            tap("action")
            capture("Detail1")
            tap("back")
            capture("Home1")
            absent("от 210 ₽")
            ui.onAllNodesWithText("260 ₽", useUnmergedTree=true).assertCountEquals(2)
            choose("Увеличить количество, Капучино, 300 мл · обычное молоко")
            visible("2 × 260 ₽")
            visible("520 ₽")
            tap("open")
            choose("400 мл · овсяное молоко")
            tap("action")
            tap("back")
            visible("880 ₽ в корзине")
            visible("880 ₽")
            choose("Убрать из корзины, Капучино, 400 мл · овсяное молоко")
            visible("2 × 260 ₽")
            choose("Уменьшить количество, Капучино, 300 мл · обычное молоко")
            choose("Убрать из корзины, Капучино, 300 мл · обычное молоко")
            visible("от 210 ₽")
            visible("Корзина пуста")
            visible("0 ₽")
        } finally {
            image.recycle()
        }
    }
}
