package lab.round

import androidx.activity.ComponentActivity
import androidx.compose.ui.input.key.Key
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
@OptIn(androidx.compose.ui.test.ExperimentalTestApi::class)
class OverlayTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private val w=636
    private val h=1304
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
    private fun focus(key:String) {
        node(key).performSemanticsAction(SemanticsActions.RequestFocus)
        node(key).assertIsFocused()
    }
    private fun enter(key:String) {
        focus(key)
        node(key).performKeyInput { pressKey(Key.Enter) }
        ui.waitForIdle()
    }
    private fun keyboard(detail:Boolean,active:Boolean,cold:Boolean=false) {
        lateinit var input:InputModeManager
        ui.setContent {
            input=LocalInputModeManager.current
            Product(false,detail,active,onCue={cues.add(it)})
        }
        if(cold) tap("cold")
        ui.runOnIdle { check(input.requestInputMode(InputMode.Keyboard)) }
        ui.waitForIdle()
        if(detail) {
            enter("action")
            node("plus").assertIsFocused()
            enter("minus")
            node("action").assertIsFocused()
        } else {
            enter("minus")
            node(if(cold)"cold" else "open").assertIsFocused()
        }
        println("EXTRA keyboard focus transfer after replacement detail="+detail+" cold="+cold)
    }
    @Test fun editorKeyboard() = keyboard(true,false)
    @Test fun menuKeyboard() = keyboard(false,true)
    @Test fun coldMenuKeyboard() = keyboard(false,true,true)

    @Test fun receiptReadsAlone() {
        ui.setContent { Product(false,true,false,onCue={cues.add(it)}) }
        tap("oat")
        tap("size400")
        tap("action")
        fun verify(n:Int,total:Int) {
            val receipt=ui.onNodeWithTag("receipt").fetchSemanticsNode()
            val captions=receipt.config[SemanticsProperties.ContentDescription]
            val line=captions.single().replace('\u00a0',' ').replace('\u202f',' ').lowercase()
            check("$n чаш" in line && "400 мл" in line && "овсян" in line &&
                "$total" in line && ("₽" in line || "руб" in line)) { line }
            check(!receipt.config.contains(SemanticsActions.OnClick))
            check(!receipt.config.contains(SemanticsProperties.Text))
            node("plus").assertHasClickAction()
            node("minus").assertHasClickAction()
            println("EXTRA isolated summary "+line)
        }
        verify(1,360)
        tap("plus")
        verify(2,720)
        tap("back")
        verify(2,720)
    }

    @Test fun returnPhotoLeavesControlsClear() {
        host { Product(false,false,true,onCue={cues.add(it)}) }
        try {
            val out=File("coverage").apply{mkdirs()}
            val cold=node("cold").fetchSemanticsNode().boundsInRoot
            val reference=draw()
            val belowTabs=cold.bottom.toInt()
            save(out,"tabs")
            tap("open")
            draw(368)
            tap("back")
            for(ms in 32..96 step 32) {
                val now=draw(32)
                val delta=changed(now,reference,0,belowTabs)
                println("EXTRA back visible header frame="+ms+" delta="+delta)
                save(out,"back"+ms)
                check(delta==0) { "A still-active tab or heading was obscured, delta="+delta }
            }
            node("cold").assertIsDisplayed()
            check(node("cold").fetchSemanticsNode().boundsInRoot==cold)
            ui.onRoot(useUnmergedTree=true).performTouchInput { click(cold.center) }
            draw(64)
            node("cold").assertIsSelected()
            node("open").assertDoesNotExist()
            check(cues==listOf(ZernoCue.SELECT))
        } finally { cleanup() }
    }

    @Test fun retargetWhileUpdatingVolume() {
        host { Product(false,true,false,onCue={cues.add(it)}) }
        try {
            val folder=File("coverage").apply{mkdirs()}
            val keys=listOf("size300","size400")
            val bounds=keys.map{node(it).fetchSemanticsNode().boundsInRoot}
            fun marks(bitmap:IntArray):List<Int> = bounds.map { box ->
                var n=0
                for(y in (box.center.y.toInt()-22)..(box.center.y.toInt()+22))
                    for(x in (box.right.toInt()-44) until box.right.toInt()) {
                        val c=bitmap[y*w+x]
                        val r=(c shr 16) and 255
                        val g=(c shr 8) and 255
                        val b=c and 255
                        if(g>r+8 && g>b+8 && g<125) n++
                    }
                n
            }
            val baseline=marks(draw())
            check(baseline[0]>100 && baseline[1]<50) { baseline.toString() }
            for((i,key) in listOf("size400","size300","size400").withIndex()) {
                tap(key)
                for(t in listOf(32,64,96)) {
                    val data=draw(32)
                    val counts=marks(data)
                    val target=keys.indexOf(key)
                    node(key).assertIsSelected()
                    node(keys[1-target]).assertIsNotSelected()
                    println("EXTRA volume "+key+" at "+t+" marks="+counts)
                    save(folder,"volume-"+i+"-"+t)
                    check(counts[target]>100 && counts[1-target]<50) { "Bad active marking "+counts+" target "+key }
                }
            }
            check(cues==listOf(ZernoCue.SELECT,ZernoCue.SELECT,ZernoCue.SELECT))
        } finally { cleanup() }
    }
}
