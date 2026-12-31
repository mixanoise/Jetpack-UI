package lab.round

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.runtime.snapshots.Snapshot
import io.github.mixanoise.jetpackui.designsystem.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.*
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.semantics.SemanticsActions
import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.FrameLayout
import androidx.compose.ui.platform.ComposeView
import java.io.File
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "ru-rRU-w424dp-h870dp-440dpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BehaviorTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private val cues=mutableListOf<ZernoCue>()
    private fun node(k:String)=ui.onNodeWithTag(k,useUnmergedTree=true)
    private fun tap(k:String) { node(k).assertHasClickAction().performTouchInput { click() } }
    private fun center(k:String)=node(k).fetchSemanticsNode().boundsInRoot.center
    private fun has(vararg items:String) {
        val tree=ui.onRoot(useUnmergedTree=true).printToString().replace('\u00a0',' ').replace('\u202f',' ')
        for (item in items) check(item in tree) { "Missing "+item }
    }
    private fun setup(detail:Boolean=true,active:Boolean=false) {
        ui.setContent { Product(false,detail,active,onCue={cues.add(it)}) }
        ui.waitForIdle()
        check(cues.isEmpty())
    }

    @Test fun cancellationAndOnlyAcceptedEffects() {
        setup(false)
        tap("all")
        node("hot").performTouchInput { down(center) }
        ui.mainClock.advanceTimeBy(220)
        node("hot").performTouchInput { cancel() }
        node("all").assertIsSelected()
        check(cues.isEmpty())
        tap("hot")
        tap("hot")
        tap("open")
        tap("regular")
        tap("size300")
        node("action").performTouchInput { down(center); moveTo(Offset(center.x,-220f)); up() }
        node("action").assertExists()
        node("action").performTouchInput { down(center); cancel() }
        check(cues==listOf(ZernoCue.SELECT)) { "Unexpected action or duplicate "+cues }
        tap("oat")
        tap("oat")
        tap("size400")
        tap("size400")
        tap("action")
        tap("plus")
        has("720 ₽")
        tap("back")
        tap("minus")
        tap("minus")
        has("Корзина пуста")
        check(cues==listOf(ZernoCue.SELECT,ZernoCue.SELECT,ZernoCue.SELECT,ZernoCue.ADD,
            ZernoCue.STEP,ZernoCue.STEP,ZernoCue.REMOVE)) { cues.toString() }
        println("EXTRA accepted cues "+cues+" | no duplicates, cancel or outside effect")
    }

    @Test fun draftSavedAndRestoredWithoutReplayingEffect() {
        val restore=StateRestorationTester(ui)
        restore.setContent { Product(false,false,false,onCue={cues.add(it)}) }
        tap("hot")
        tap("open")
        tap("oat")
        tap("size400")
        tap("back")
        node("hot").assertIsSelected()
        tap("open")
        has("Добавить за 360 ₽")
        tap("action")
        tap("plus")
        val prior=cues.toList()
        restore.emulateSavedInstanceStateRestore()
        ui.waitForIdle()
        node("size400").assertIsSelected()
        node("oat").assertIsSelected()
        has("720 ₽")
        check(prior==cues)
        tap("back")
        node("hot").assertIsSelected()
        tap("cold")
        node("open").assertDoesNotExist()
        has("720 ₽")
        println("EXTRA draft and saved instance restore | no replay")
    }

    private fun repeatAt(which:String) {
        setup()
        val box=node("action").fetchSemanticsNode().boundsInRoot
        val p=when(which) {
            "minus" -> Offset(box.right-150*2.75f,box.center.y)
            "plus" -> Offset(box.right-26*2.75f,box.center.y)
            else -> box.center
        }
        val root=ui.onRoot(useUnmergedTree=true)
        ui.mainClock.autoAdvance=false
        try {
            root.performTouchInput { click(p) }
            ui.mainClock.advanceTimeBy(96)
            node("action").assertDoesNotExist()
            node("minus").assertExists()
            node("plus").assertExists()
            if (which!="center") {
                val actual=center(which)
                check((actual-p).getDistance()<8f) { "Expected overlap "+p+" actual "+actual }
            }
            root.performTouchInput { click(p) }
            ui.mainClock.advanceTimeBy(48)
            check(cues==listOf(ZernoCue.ADD)) { "Replacement fired "+which+" "+cues }
            has("260 ₽")
            ui.mainClock.advanceTimeBy(360)
            tap("plus")
            ui.mainClock.advanceTimeBy(32)
            tap("plus")
            ui.mainClock.advanceTimeBy(48)
            has("780 ₽")
            check(cues==listOf(ZernoCue.ADD,ZernoCue.STEP,ZernoCue.STEP)) { cues.toString() }
            println("EXTRA second tap "+which+" overlap protected and two intentional steps accepted")
        } finally { ui.mainClock.autoAdvance=true }
    }

    @Test fun sameCenter()=repeatAt("center")
    @Test fun sameMinus()=repeatAt("minus")
    @Test fun samePlus()=repeatAt("plus")

    @Test fun stableStepCentersAndPricing() {
        setup(true,true)
        tap("size400")
        val minus=center("minus")
        val plus=center("plus")
        ui.mainClock.autoAdvance=false
        try {
            for (n in 2..101) {
                node("plus").performClick()
                ui.mainClock.advanceTimeBy(32)
                if(n==12) {
                    has("3720 ₽")
                    tap("oat")
                    ui.mainClock.advanceTimeBy(32)
                    has("4320 ₽")
                    tap("regular")
                    ui.mainClock.advanceTimeBy(32)
                    has("3720 ₽")
                }
                if(n in listOf(9,10,12,99,100,101)) {
                    check(center("minus")==minus && center("plus")==plus) { "Moving targets at "+n }
                    has((n*310).toString()+" ₽")
                }
            }
            check(cues.count{it==ZernoCue.STEP}==100)
            println("EXTRA stepper 1..101 stable centers, 3720 to 4320 to 3720, one effect each")
        } finally { ui.mainClock.autoAdvance=true }
    }

    @Test fun interruptedNavigationAndSelection() {
        setup(false)
        ui.mainClock.autoAdvance=false
        try {
            tap("open")
            ui.mainClock.advanceTimeBy(80)
            node("open").assertDoesNotExist()
            ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
            ui.mainClock.advanceTimeBy(64)
            node("action").assertDoesNotExist()
            node("back").assertDoesNotExist()
            tap("open")
            ui.mainClock.advanceTimeBy(352)
            for(key in listOf("oat","regular","oat","size400","size200","size400")) {
                tap(key)
                ui.mainClock.advanceTimeBy(48)
                node(key).assertIsSelected()
            }
            node("regular").assertIsNotSelected()
            node("size200").assertIsNotSelected()
            has("Добавить за 360 ₽")
            ui.mainClock.advanceTimeBy(400)
            has("Добавить за 360 ₽")
            check(cues.size==6)
            println("EXTRA reversal and rapid choices, only current actions and price")
        } finally { ui.mainClock.autoAdvance=true }
    }

    @Test fun disabledFeedbackAndSingleReducer() {
        var accepted=0
        val fake=AppFeedback { accepted++; false }
        var state=1
        fun apply(n:Int):Boolean {
            if(state==n || n<0) return false
            state=n
            return true
        }
        check(!selectWithFeedback(1,fake,::apply))
        check(!selectWithFeedback(-1,fake,::apply))
        check(selectWithFeedback(2,fake,::apply))
        check(!selectWithFeedback(2,fake,::apply))
        check(state==2 && accepted==1)
        lateinit var silent:AppFeedback
        ui.setContent { silent=rememberAppFeedback(enabled=false) }
        ui.runOnIdle { for(cue in AppCue.values()) check(!silent.request(cue)) }
        println("EXTRA sample sink requested once for actual change, disabled sink silent")
    }
}
