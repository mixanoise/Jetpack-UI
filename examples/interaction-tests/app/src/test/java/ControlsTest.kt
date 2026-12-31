package lab.round

import android.graphics.Bitmap
import android.graphics.Canvas
import android.widget.FrameLayout
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.unit.dp
import io.github.mixanoise.jetpackui.designsystem.*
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
class ControlsTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()
    @Test fun light() = exercise(false)
    @Test fun dark() = exercise(true)
    private fun exercise(dark:Boolean) {
        val prefix=if(dark)"dark" else "light"
        val out=File("controls").apply { mkdirs() }
        val w=1166
        val h=2090
        var count=0
        var selected by mutableStateOf(false)
        var checked by mutableStateOf(false)
        var reduced by mutableStateOf(false)
        var visible by mutableStateOf(true)
        var active by mutableStateOf(true)
        lateinit var view:ComposeView
        ui.runOnUiThread {
            val host=ui.activity
            host.window.setDecorFitsSystemWindows(false)
            val parent=FrameLayout(host)
            view=ComposeView(host)
            parent.addView(view,FrameLayout.LayoutParams(w,h))
            host.setContentView(parent)
            view.setContent {
                AppTheme(darkTheme=dark) {
                    Column(Modifier.fillMaxSize().background(AppTokens.colors.surface).padding(24.dp),
                           verticalArrangement=Arrangement.spacedBy(10.dp)) {
                        AppButton("Primary", { count++ }, Modifier.fillMaxWidth().testTag("primary"))
                        AppButton("Secondary", { count++ }, Modifier.fillMaxWidth().testTag("secondary"),secondary=true)
                        AppChoice("Unselected",selected,{ selected=true },Modifier.fillMaxWidth().testTag("choice"))
                        AppChoice("Selected",!selected,{ selected=false },Modifier.fillMaxWidth().testTag("chosen"))
                        AppToggleRow("Notifications",checked,{ checked=it },Modifier.fillMaxWidth().testTag("toggle"))
                        AppButton("Unavailable",{ error("Disabled invoked") },Modifier.fillMaxWidth().testTag("disabled"),enabled=false)
                        AppMotionButton("Confirm", { count++ },reduced,Modifier.testTag("motion"),enabled=active)
                        AppField("Missing digit",{},"Number",errorText="Check the last digit")
                        AppDecorativeReveal(visible,reduced) { AppText("Decor",Modifier.testTag("reveal")) }
                    }
                }
            }
        }
        fun node(key:String)=ui.onNodeWithTag(key,useUnmergedTree=true)
        val image=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888)
        fun shot(name:String):IntArray {
            ui.waitForIdle()
            val data=IntArray(w*h)
            ui.runOnIdle {
                check(view.width==w && view.height==h)
                image.eraseColor(0)
                view.draw(Canvas(image))
                image.getPixels(data,0,w,0,0,w,h)
            }
            File(out,prefix+name+".png").outputStream().buffered().use { image.compress(Bitmap.CompressFormat.PNG,100,it) }
            return data
        }
        try {
            node("disabled").assertIsNotEnabled()
            node("choice").assertIsNotSelected()
            node("chosen").assertIsSelected()
            node("toggle").assertIsOff()
            for (key in listOf("secondary","choice","chosen","primary","toggle","motion")) {
                val target=node(key).assertIsDisplayed().assertHasClickAction().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
                val before=shot(key+"Idle")
                target.performTouchInput { down(center) }
                ui.mainClock.advanceTimeBy(180)
                val after=shot(key+"Down")
                val bounds=target.fetchSemanticsNode().boundsInRoot
                var delta=0
                for(y in bounds.top.toInt() until bounds.bottom.toInt()) for(x in bounds.left.toInt() until bounds.right.toInt()) {
                    if(before[y*w+x]!=after[y*w+x]) delta++
                }
                println("EXTRA "+prefix+"/"+key+" changedPx="+delta)
                check(delta>50) { "No visible pressed state for "+key }
                target.performTouchInput { cancel() }
                ui.waitForIdle()
                check(count==0 && !selected && !checked)
            }
            node("secondary").performTouchInput { click() }
            node("choice").performClick().assertIsSelected()
            node("toggle").performClick().assertIsOn()
            ui.waitForIdle()
            check(count==1)
            ui.mainClock.autoAdvance=false
            node("motion").performTouchInput { down(center) }
            ui.mainClock.advanceTimeBy(72)
            ui.runOnIdle {
                reduced=true
                visible=false
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            ui.mainClock.advanceTimeBy(36)
            node("reveal").assertDoesNotExist()
            node("motion").performTouchInput { up() }
            ui.mainClock.advanceTimeBy(48)
            check(count==2)
            ui.runOnIdle {
                visible=true
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            ui.mainClock.advanceTimeBy(64)
            ui.mainClock.autoAdvance=true
            ui.waitForIdle()
            node("reveal").assertIsDisplayed()
            node("motion").performTouchInput { down(center) }
            ui.mainClock.advanceTimeBy(48)
            ui.runOnIdle {
                active=false
                androidx.compose.runtime.snapshots.Snapshot.sendApplyNotifications()
            }
            ui.mainClock.advanceTimeBy(48)
            node("motion").assertIsNotEnabled()
            node("motion").performTouchInput { up() }
            ui.mainClock.autoAdvance=true
            ui.waitForIdle()
            node("motion").assertIsNotEnabled()
            check(count==2) { "Disabled while pressed count="+count }
            println("EXTRA cancelled, selected, reduced motion, disabled during touch OK "+prefix)
            shot("Final")
        } finally {
            ui.mainClock.autoAdvance=true
            image.recycle()
        }
    }
}
