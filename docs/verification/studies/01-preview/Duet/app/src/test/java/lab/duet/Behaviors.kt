package lab.duet

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru-rRU-w424dp-h870dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class Behaviors {
    @get:Rule val ui = createAndroidComposeRule<MainActivity>()
    private fun target(id:String) = ui.onNodeWithTag(id, useUnmergedTree=true)
    private fun tap(id:String) {
        ui.waitForIdle()
        val node=target(id)
        if(!node.isDisplayed()) node.performScrollTo()
        node.assertIsDisplayed().assertHasClickAction().performTouchInput { click() }
        ui.waitForIdle()
    }
    private fun label(s:String) = ui.onAllNodesWithText(s,ignoreCase=true,useUnmergedTree=true).fetchSemanticsNodes().isNotEmpty()
    private fun checkFlow(id:String,off:String,on:String,mode:Int) {
        ui.runOnIdle { ui.activity.display=id; ui.activity.compact=mode==2 }
        ui.waitForIdle()
        target("open").assertExists()
        check(!label(on)) { "Already active" }
        tap("open")
        check(label(off)) { "Missing initial label" }
        tap("action")
        check(label(on)) { "Missing updated label" }
        if (mode == 1) {
            ui.activityRule.scenario.recreate()
            ui.waitForIdle()
            target("action").assertExists()
            check(label(on)) { "State lost after recreate" }
            ui.runOnIdle { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.waitForIdle()
        } else tap("back")
        target("open").assertExists()
        check(label(on)) { "No confirmation on overview" }
        tap("open")
        check(label(on)) { "State lost after reentry" }
        tap("action")
        check(label(off)) { "Undo failed" }
        tap("back")
        target("open").assertExists()
        check(!label(on)) { "Status still displayed after undo" }
    }
    @Test fun atlasbefore_navigation() = checkFlow("atlasbefore","Сохранить маршрут","Маршрут сохранён",0)
    @Test fun atlasbefore_restore() = checkFlow("atlasbefore","Сохранить маршрут","Маршрут сохранён",1)
    @Test fun atlasbefore_narrow() = checkFlow("atlasbefore","Сохранить маршрут","Маршрут сохранён",2)
    @Test fun atlasafter_navigation() = checkFlow("atlasafter","Сохранить маршрут","Маршрут сохранён",0)
    @Test fun atlasafter_restore() = checkFlow("atlasafter","Сохранить маршрут","Маршрут сохранён",1)
    @Test fun atlasafter_narrow() = checkFlow("atlasafter","Сохранить маршрут","Маршрут сохранён",2)
    @Test fun pulsebefore_navigation() = checkFlow("pulsebefore","Добавить в план","В плане",0)
    @Test fun pulsebefore_restore() = checkFlow("pulsebefore","Добавить в план","В плане",1)
    @Test fun pulsebefore_narrow() = checkFlow("pulsebefore","Добавить в план","В плане",2)
    @Test fun pulseafter_navigation() = checkFlow("pulseafter","Добавить в план","В плане",0)
    @Test fun pulseafter_restore() = checkFlow("pulseafter","Добавить в план","В плане",1)
    @Test fun pulseafter_narrow() = checkFlow("pulseafter","Добавить в план","В плане",2)
    @Test fun bloombefore_navigation() = checkFlow("bloombefore","В избранное","В избранном",0)
    @Test fun bloombefore_restore() = checkFlow("bloombefore","В избранное","В избранном",1)
    @Test fun bloombefore_narrow() = checkFlow("bloombefore","В избранное","В избранном",2)
    @Test fun bloomafter_navigation() = checkFlow("bloomafter","В избранное","В избранном",0)
    @Test fun bloomafter_restore() = checkFlow("bloomafter","В избранное","В избранном",1)
    @Test fun bloomafter_narrow() = checkFlow("bloomafter","В избранное","В избранном",2)
    @Test fun lunabefore_navigation() = checkFlow("lunabefore","Отметить наблюдение","Наблюдение записано",0)
    @Test fun lunabefore_restore() = checkFlow("lunabefore","Отметить наблюдение","Наблюдение записано",1)
    @Test fun lunabefore_narrow() = checkFlow("lunabefore","Отметить наблюдение","Наблюдение записано",2)
    @Test fun lunaafter_navigation() = checkFlow("lunaafter","Отметить наблюдение","Наблюдение записано",0)
    @Test fun lunaafter_restore() = checkFlow("lunaafter","Отметить наблюдение","Наблюдение записано",1)
    @Test fun lunaafter_narrow() = checkFlow("lunaafter","Отметить наблюдение","Наблюдение записано",2)
    @Test fun formabefore_navigation() = checkFlow("formabefore","Добавить в корзину","В корзине",0)
    @Test fun formabefore_restore() = checkFlow("formabefore","Добавить в корзину","В корзине",1)
    @Test fun formabefore_narrow() = checkFlow("formabefore","Добавить в корзину","В корзине",2)
    @Test fun formaafter_navigation() = checkFlow("formaafter","Добавить в корзину","В корзине",0)
    @Test fun formaafter_restore() = checkFlow("formaafter","Добавить в корзину","В корзине",1)
    @Test fun formaafter_narrow() = checkFlow("formaafter","Добавить в корзину","В корзине",2)
}
