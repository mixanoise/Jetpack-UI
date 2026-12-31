package lab.round

import androidx.activity.ComponentActivity
import android.view.View
import android.view.HapticFeedbackConstants
import androidx.compose.ui.platform.LocalView
import probe.shift.Shift
import androidx.compose.ui.platform.testTag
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
class TransferTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private val w=540
    private val h=1080
    private lateinit var view:ComposeView
    private lateinit var image:Bitmap
    private var reduced by mutableStateOf(false)
    private val cues=mutableListOf<ZernoCue>()
    private fun node(k:String)=ui.onNodeWithTag(k,useUnmergedTree=true)
    private fun host(content:@Composable ()->Unit) {
        ui.runOnUiThread {
            val activity=ui.activity
            activity.window.setDecorFitsSystemWindows(false)
            val parent=FrameLayout(activity)
            view=ComposeView(activity)
            parent.addView(view,FrameLayout.LayoutParams(w,h))
            activity.setContentView(parent)
            view.setContent { CompositionLocalProvider(LocalDensity provides Density(1.5f,1f)) { content() } }
        }
        ui.waitForIdle()
        image=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888).apply { density=240 }
        ui.mainClock.autoAdvance=false
    }
    private fun cleanup() {
        ui.mainClock.autoAdvance=true
        image.recycle()
    }
    private fun draw(ms:Long=0L):IntArray {
        if(ms>0) ui.mainClock.advanceTimeBy(ms)
        ui.waitForIdle()
        ui.runOnIdle {
            check(view.width==w && view.height==h) { "Wrong viewport" }
            image.eraseColor(0)
            view.draw(Canvas(image))
        }
        return IntArray(w*h).also { image.getPixels(it,0,w,0,0,w,h) }
    }
    private fun changed(a:IntArray,b:IntArray,top:Int=0,bottom:Int=h):Int {
        var n=0
        for(i in top*w until bottom*w) if(a[i]!=b[i]) n++
        return n
    }
    private fun save(dir:File,key:String) {
        File(dir,key+".png").outputStream().buffered().use {
            check(image.compress(Bitmap.CompressFormat.PNG,100,it))
        }
    }
    private fun tap(key:String) { node(key).performTouchInput { click() } }
    @Test fun shiftRealSequence() {
        val events=mutableListOf<Boolean>()
        val out=File("transfer").apply{ mkdirs() }
        host { Shift(reducedMotion=reduced,onFeedback={events.add(it)}) }
        try {
            val row=node("item1").assertIsOff().assertHeightIsAtLeast(48.dp)
            val area=row.fetchSemanticsNode().boundsInRoot
            val start=draw()
            save(out,"shift-start")
            row.performTouchInput { down(center) }
            val contact=draw(176)
            save(out,"shift-contact")
            row.performTouchInput { cancel() }
            val idle=draw(160)
            check(changed(start,idle)==0 && changed(start,contact)>500)
            check(events.isEmpty())
            row.performTouchInput{down(center);up()}
            val mid=draw(80)
            save(out,"shift-middle")
            val end=draw(272)
            save(out,"shift-final")
            val changedRow=changed(mid,end,area.top.toInt(),area.bottom.toInt())
            val changedStatus=changed(mid,end,0,area.top.toInt())
            check(changedRow>10 && changedStatus>10) { "row="+changedRow+" progress="+changedStatus }
            row.assertIsOn()
            ui.onNodeWithText("Готово 1 из 3").assertIsDisplayed()
            for(k in listOf("item2","item3","item2","item2")) {
                tap(k)
                draw(48)
            }
            draw(240)
            ui.onNodeWithText("Готово 3 из 3").assertIsDisplayed()
            save(out,"shift-done")
            ui.runOnIdle {reduced=true; Snapshot.sendApplyNotifications()}
            draw(48)
            tap("item2")
            draw(16)
            val quick=draw(32)
            val later=draw(336)
            check(changed(quick,later)==0) { "Movement after reduce" }
            node("item2").assertIsOff()
            check(events==listOf(true,true,true,false,true,false)) {events.toString()}
            println("EXTRA fresh Shift brief: rowPx="+changedRow+" progressPx="+changedStatus+
                " no cancelled cue, request values="+events)
        } finally { cleanup() }
    }

    @Test fun shiftCompactAndSilent() {
        val events=mutableListOf<Boolean>()
        val restore=StateRestorationTester(ui)
        restore.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2.75f,1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.size(320.dp,672.dp)) { Shift(hapticsEnabled=false,onFeedback={events.add(it)}) }
            }
        }
        for(key in listOf("item3","item1","item2")) {
            val row=node(key)
            if(!row.isDisplayed()) row.performScrollTo()
            row.assertIsOff().assertHasClickAction().assertHeightIsAtLeast(48.dp).performClick()
            row.assertIsOn()
        }
        restore.emulateSavedInstanceStateRestore()
        node("item3").assertIsOn()
        ui.onNodeWithText("Готово 3 из 3").assertExists()
        check(events.isEmpty())
        val nodes=ui.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),useUnmergedTree=true)
        val size=nodes.fetchSemanticsNodes().size
        check(size>=4)
        for(i in 0 until size) {
            val result=mutableListOf<TextLayoutResult>()
            nodes[i].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(result) }
            for (r in result) {
                check(!r.multiParagraph.didExceedMaxLines && r.multiParagraph.height-r.size.height<=0.5f)
                for(j in 0 until r.lineCount) {
                    check(!r.isLineEllipsized(j))
                    check(kotlin.math.abs(r.getLineRight(j)-r.getLineLeft(j))-r.size.width<=0.5f) { r.layoutInput.text.text }
                }
            }
        }
        println("EXTRA Shift compact RTL, restoration, muted, layouts="+size)
    }

    @Test fun platformRequests() {
        val sent=mutableListOf<Int>()
        lateinit var emit:(ZernoCue)->Unit
        lateinit var sample:AppFeedback
        lateinit var spy:View
        ui.setContent {
            spy=remember { object:View(ui.activity) {
                override fun performHapticFeedback(feedbackConstant:Int):Boolean {
                    sent.add(feedbackConstant)
                    return true
                }
            }.apply{isHapticFeedbackEnabled=true} }
            CompositionLocalProvider(LocalView provides spy) {
                emit=rememberZernoCue(null)
                sample=rememberAppFeedback()
            }
        }
        ui.runOnIdle {
            ZernoCue.values().forEach(emit)
            check(sample.request(AppCue.Selection))
            check(sample.request(AppCue.Confirmation))
            spy.isHapticFeedbackEnabled=false
            ZernoCue.values().forEach(emit)
            check(!sample.request(AppCue.Selection))
        }
        check(sent==listOf(HapticFeedbackConstants.SEGMENT_TICK,HapticFeedbackConstants.CONFIRM,
            HapticFeedbackConstants.SEGMENT_TICK,HapticFeedbackConstants.SEGMENT_TICK,
            HapticFeedbackConstants.SEGMENT_TICK,HapticFeedbackConstants.CONFIRM)) { sent.toString() }
        println("EXTRA Android view request spy API35, type sequence="+sent)
    }

    @Test fun zeroDurationInSandbox() {
        // This is the isolated Robolectric JVM only. No adb or device setting is involved.
        val cls=android.animation.ValueAnimator::class.java
        val setter=cls.getDeclaredMethod("setDurationScale",java.lang.Float.TYPE).apply { isAccessible=true }
        val saved=android.animation.ValueAnimator.getDurationScale()
        try {
            setter.invoke(null,0f)
            check(!android.animation.ValueAnimator.areAnimatorsEnabled())
            host { Product(false,true,false,onCue={cues.add(it)}) }
            val before=draw()
            tap("action")
            val sequence=(1..8).map{draw(16)}
            val final=draw(352)
            val first=sequence.indexOfFirst{!it.contentEquals(before)}
            check(first in 0..2)
            check(sequence.drop(first).all{it.contentEquals(final)})
            node("plus").assertExists()
            check(cues==listOf(ZernoCue.ADD))
            println("EXTRA Robolectric system animator scale=0, first changed frame="+(first+1)+" identical through rest")
        } finally {
            setter.invoke(null,saved)
            if(::image.isInitialized) cleanup()
        }
    }
}
