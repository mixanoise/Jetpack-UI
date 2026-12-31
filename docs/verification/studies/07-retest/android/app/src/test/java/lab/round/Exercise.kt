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
class Exercise {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun cafea() = runCase("cafea")
    @Test fun cafeb() = runCase("cafeb")
    @Test fun washa() = runCase("washa")
    @Test fun washb() = runCase("washb")
    private fun runCase(id: String) {
        val start = System.nanoTime()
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
                        "cafea" -> lab.round.cafea.Product(false,false,false)
                        "cafeb" -> lab.round.cafeb.Product(false,false,false)
                        "washa" -> lab.round.washa.Product(true,false,false)
                        "washb" -> lab.round.washb.Product(true,false,false)
                        else -> error("Unknown app")
                    }
                }
            }
        }

        fun clean(v: String) = v.lowercase().filterNot { it.isWhitespace() }
        fun screen(): String {
            ui.waitForIdle()
            return ui.onAllNodes(hasText("", substring=true),useUnmergedTree=true).fetchSemanticsNodes()
                .flatMap { it.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() } }
                .joinToString(" ") { it.text }
        }
        fun expect(vararg parts: String) {
            val raw=screen()
            val contents=clean(raw)
            for (part in parts) check(clean(part) in contents) { "$id expected '$part' in '$raw'" }
        }
        var taps=0
        fun tap(matcher: SemanticsMatcher) {
            ui.onNode(matcher,useUnmergedTree=true).assertIsDisplayed().performTouchInput { click() }
            taps++
            ui.waitForIdle()
        }
        fun tag(name: String) = tap(hasTestTag(name))
        fun label(name: String) = tap(hasText(name))
        fun desc(name: String) = tap(hasContentDescription(name,substring=true,ignoreCase=true))
        tag("open")
        if (id.startsWith("cafe")) {
            val b=id=="cafeb"
            val before=taps
            if (b) desc("400 мл · овсяное молоко") else {
                label("400 мл")
                label("Овсяное")
            }
            expect("Добавить за 360 ₽")
            println("CHOICE $id taps="+(taps-before))
            tag("action")
            expect("В корзине","360 ₽")
            desc("Увеличить количество")
            tag("back")
            expect("2 напитка","720 ₽")
            if (b) expect("400 мл · овсяное молоко") else label("2 напитка")
            desc("Уменьшить количество")
            expect("1 напиток","360 ₽")
            desc(if (b) "Убрать из корзины" else "Удалить из корзины")
            expect("Корзина пуста")
            if (b) expect("0 ₽")
            tag("open")
            var count=0
            for ((vol,price) in listOf(200 to 210, 300 to 260, 400 to 310)) {
                for ((name,extra) in listOf("Обычное" to 0, "Овсяное" to 50)) {
                    if (b) {
                        val option="$vol мл · "+name.lowercase()+" молоко"
                        desc(option)
                        ui.onNodeWithContentDescription(option,useUnmergedTree=true).assertIsSelected()
                    } else {
                        label("$vol мл")
                        label(name)
                    }
                    expect("Добавить за "+(price+extra)+" ₽")
                    count++
                }
            }
            println("PRICES $id $count")
        } else {
            val b=id=="washb"
            for ((name,price,end) in listOf(Triple("Быстрая",190,"18:45"), Triple("Повседневная",260,"19:10"), Triple("Хлопок",320,"19:40"))) {
                label(name)
                expect(name,"$price ₽",end)
                tag("action")
                expect("Машина забронирована",name,"$price ₽","18:30")
                tag("back")
                expect("18:30")
                tag("open")
                expect("Машина забронирована",name,"$price ₽","18:30")
                label("Отменить бронь")
                expect("Забронировать на 10 минут")
                tag("back")
                check("18:30" !in screen()) { "Hold still present" }
                expect(if (b) "Свободны 2 из 6" else "Свободно 2 из 6")
                tag("open")
                println("CYCLE $id $price $end")
            }
        }
        println("EXTRA $id "+(System.nanoTime()-start)/1000000)
    }
}
