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
    @Test fun mobilea() = runCase("mobilea")
    @Test fun mobileb() = runCase("mobileb")
    @Test fun homea() = runCase("homea")
    @Test fun homeb() = runCase("homeb")
    @Test fun stocka() = runCase("stocka")
    @Test fun stockb() = runCase("stockb")
    @Test fun runa() = runCase("runa")
    @Test fun runb() = runCase("runb")
    @Test fun cafea() = runCase("cafea")
    @Test fun cafeb() = runCase("cafeb")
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
                        "mobilea" -> lab.round.mobilea.Product(false,false,false)
                        "mobileb" -> lab.round.mobileb.Product(false,false,false)
                        "homea" -> lab.round.homea.Product(true,false,false)
                        "homeb" -> lab.round.homeb.Product(true,false,false)
                        "stocka" -> lab.round.stocka.Product(false,false,false)
                        "stockb" -> lab.round.stockb.Product(false,false,false)
                        "runa" -> lab.round.runa.Product(true,false,false)
                        "runb" -> lab.round.runb.Product(true,false,false)
                        "cafea" -> lab.round.cafea.Product(false,false,false)
                        "cafeb" -> lab.round.cafeb.Product(false,false,false)
                        else -> error("Unknown app")
                    }
                }
            }
        }

        fun clean(v: String) = v.lowercase().filterNot { it.isWhitespace() }.replace("из","/")
        fun visibleText(): String {
            ui.waitForIdle()
            return ui.onAllNodes(hasText("",substring=true),useUnmergedTree=true).fetchSemanticsNodes()
                .flatMap { it.config.getOrElse(androidx.compose.ui.semantics.SemanticsProperties.Text) { emptyList() } }
                .joinToString(" ") { it.text }
        }
        fun expect(vararg expected: String) {
            val raw=visibleText()
            val normalized=clean(raw)
            for (s in expected) check(clean(s) in normalized) { "$id expected '$s' in '$raw'" }
        }
        fun tap(matcher: SemanticsMatcher) {
            ui.onNode(matcher, useUnmergedTree=true).assertIsDisplayed().performTouchInput { click() }
            ui.waitForIdle()
        }
        fun tag(name: String) = tap(hasTestTag(name))
        fun label(name: String) = tap(hasText(name))
        fun desc(name: String) = tap(hasContentDescription(name))
        tag("open")
        when (id.dropLast(1)) {
            "mobile" -> {
                label("10 ГБ")
                expect("Подключить за 240 ₽","12,4 ГБ","600 ₽")
                tag("action")
                expect("Пакет подключён","12,4 ГБ","600 ₽")
                tag("back")
                expect("12,4 ГБ","600 ₽","10 ГБ")
            }
            "home" -> {
                tag("action")
                desc(if (id.endsWith("a")) "Увеличить яркость" else "Яркость, увеличить")
                expect("71 %","3000 К")
                tag("back")
                expect("71 %","2 из 4")
                tag("open")
                tag("action")
                tag("back")
                expect("1 из 4")
            }
            "stock" -> {
                desc(if (id.endsWith("a")) "Уменьшить на одну штуку" else "Убавить единицу")
                expect("Принять 5 шт.","23 из 24")
                tag("action")
                expect("23 из 24","Отменить приёмку 5 шт.")
                label("Отменить приёмку 5 шт.")
                expect("18 из 24")
                tag("back")
                expect("58/64","5/6","18/24")
            }
            "run" -> {
                tag("action")
                expect("Темповая","Отменить отметку")
                tag("back")
                expect("Темповая","18,0","72%")
                tag("open")
                tag("action")
                expect("Отметить как темповую")
                tag("back")
                expect("18,0","72%","25:30")
                check(!visibleText().contains("Темповая", ignoreCase=true)) { "The journal kept the classification" }
            }
            "cafe" -> {
                label("400 мл")
                label("Овсяное")
                expect("Добавить за 360 ₽")
                tag("action")
                expect("В корзине","360 ₽")
                desc("Увеличить количество")
                tag("back")
                expect("2 напитка","720 ₽")
                desc("Уменьшить количество")
                expect("1 напиток","360 ₽")
                desc("Удалить из корзины")
                expect("Корзина пуста","0 ₽")
            }
        }
        println("EXTRA $id "+(System.nanoTime()-start)/1000000)
    }
}
