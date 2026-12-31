package lab.round

import androidx.activity.ComponentActivity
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
class BaselineTest {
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
    @Test fun film() {
        val output=File("previous").apply { mkdirs() }
        host { probe.previous.Product(false,false,false) }
        println("EXTRA animatorEnabled="+android.animation.ValueAnimator.areAnimatorsEnabled())
        val records=mutableListOf<String>("index,event,phase,offset_ms,clock_ms,frame,changes")
        var index=0
        var prev:IntArray?=null
        val problems=mutableListOf<String>()
        fun record(name:String,phase:String,t:Int,advance:Int):IntArray {
            val pixels=draw(advance.toLong())
            val key=name+"-"+phase+t.toString().padStart(3,'0')
            save(output,key)
            val delta=prev?.let{changed(it,pixels)}?:0
            records.add(listOf(index++,name,phase,t,ui.mainClock.currentTime,key,delta).joinToString(","))
            prev=pixels
            return pixels
        }
        fun action(key:String,tag:String,hold:Int=64,after:Int=352,top:Int=0,bottom:Int=h) {
            val n=node(tag).assertIsDisplayed().assertHasClickAction()
            n.performTouchInput { down(center) }
            for(t in 32..hold step 32) record(key,"hold",t,32)
            n.performTouchInput { up() }
            val samples=mutableListOf<IntArray>()
            for(t in 32..after step 32) samples.add(record(key,"up",t,32))
            val first=samples.first()
            val mid=samples[2]
            val last=samples.last()
            val early=changed(first,mid,top,bottom)
            val late=changed(mid,last,top,bottom)
            val tail=changed(samples[samples.lastIndex-1],last,top,bottom)
            if(early<=3 || late<=3 || tail>0) problems+=key+" "+early+"/"+late+"/"+tail
            println("EXTRA timeline "+key+" changed px early="+early+" late="+late+" tail="+tail+" cues="+cues.size)
            File(output,"index.csv").writeText(records.joinToString("\n")+"\n")
        }
        try {
            record("home","rest",0,0)
            action("filter","hot",160,320,100,350)
            action("open","open",160,384,20,730)
            node("open").assertDoesNotExist()
            action("milk","oat",160,320,550,970)
            action("volume","size400",160,320,790,1140)
            action("add","action",96,352,1060,h)
            node("action").assertDoesNotExist()
            action("more","plus",64,256,1080,h)
            action("less","minus",64,256,1080,h)
            action("back","back",96,384,0,850)
            node("hot").assertIsSelected()
            action("empty","minus",64,352,990,h)
            check(index==125)
            println("EXTRA prior build, identical event order, count="+index+" immediate or partial="+problems)
        } finally { cleanup() }
    }
}
