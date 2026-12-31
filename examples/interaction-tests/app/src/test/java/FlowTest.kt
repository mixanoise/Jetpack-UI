package lab.round

import androidx.activity.ComponentActivity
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
class FlowTest {
    @get:Rule val ui=createAndroidComposeRule<ComponentActivity>()
    private fun tag(key:String)=ui.onNodeWithTag(key,useUnmergedTree=true)
    private fun tap(key:String) {
        val node=tag(key)
        if(!node.isDisplayed()) node.performScrollTo()
        node.assertIsDisplayed().assertHasClickAction().assertHeightIsAtLeast(48.dp).assertWidthIsAtLeast(48.dp)
            .performTouchInput { click() }
        ui.waitForIdle()
    }
    private fun text(fragment:String) {
        val current=ui.onRoot(useUnmergedTree=true).printToString().replace('\u00a0',' ').replace('\u202f',' ')
        check(fragment in current) { "Missing in semantics "+fragment }
    }
    private fun textLayout(name:String) {
        val entries=ui.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.GetTextLayoutResult),useUnmergedTree=true)
        val n=entries.fetchSemanticsNodes().size
        check(n>0)
        var count=0
        val overflow=mutableListOf<String>()
        for(i in 0 until n) {
            val res=mutableListOf<TextLayoutResult>()
            entries[i].performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(res) }
            for(r in res) {
                count++
                // Semantics can expose the paragraph's maximum constraint (including
                // infinity). Inspect occupied line extents against the actual text size.
                val dx=(0 until r.lineCount).maxOfOrNull { k ->
                    kotlin.math.abs(r.getLineRight(k)-r.getLineLeft(k))
                }?.minus(r.size.width)?:0f
                val dy=r.multiParagraph.height-r.size.height
                if(dx>0.5f || dy>0.5f || r.multiParagraph.didExceedMaxLines) {
                    println("EXTRA layout "+name+" "+r.layoutInput.text.text+" size="+r.size+" widthExcessPx="+dx+" heightExcessPx="+dy+" maxLines="+r.multiParagraph.didExceedMaxLines)
                }
                if(dx>0.5f || dy>0.5f || r.multiParagraph.didExceedMaxLines ||
                    (0 until r.lineCount).any { r.isLineEllipsized(it) }) overflow+=r.layoutInput.text.text
            }
        }
        check(count>0)
        println("EXTRA "+name+" layoutsChecked="+count)
        check(overflow.isEmpty()) { "Text overflow in "+name+" "+overflow }
    }
    @Test fun hotOatAndReturn() {
        ui.setContent { Product(false,false,false) }
        tap("hot")
        tag("hot").assertIsSelected()
        tap("open")
        tag("size300").assertIsSelected()
        tap("oat")
        tag("oat").assertIsSelected()
        text("310 ₽")
        tap("size400")
        text("Добавить за 360 ₽")
        tap("action")
        text("В корзине")
        tap("plus")
        text("720 ₽")
        tap("size200")
        text("520 ₽")
        tap("size400")
        text("720 ₽")
        textLayout("two-oat")
        ui.runOnUiThread { ui.activity.onBackPressedDispatcher.onBackPressed() }
        ui.waitForIdle()
        tag("hot").assertIsSelected()
        text("400 мл")
        text("720 ₽")
        tap("minus")
        text("360 ₽")
        tap("minus")
        text("Корзина пуста")
        text("от 210 ₽")
        tap("cold")
        tag("cold").assertIsSelected()
        tag("open").assertDoesNotExist()
        text("Айс-латте")
        tap("all")
        tap("open")
        text("Добавить за 260 ₽")
        println("EXTRA real-touch filter/oat/size/reprice/double/back/remove/reset OK")
    }
    @Test fun directEntry() {
        ui.setContent { Product(false,true,true) }
        text("В корзине")
        text("260 ₽")
        tap("back")
        tap("minus")
        text("Корзина пуста")
        println("EXTRA direct-entry active detail and return OK")
    }
    @Test fun largeTypeAndRtl() {
        ui.setContent {
            CompositionLocalProvider(LocalDensity provides Density(2.75f,1.3f),
                LocalLayoutDirection provides LayoutDirection.Rtl) {
                Box(Modifier.size(320.dp,672.dp)) { Product(false,false,false) }
            }
        }
        textLayout("RTL-home")
        tap("open")
        textLayout("RTL-editor")
        tap("oat")
        tap("size400")
        tap("action")
        tap("plus")
        text("720 ₽")
        textLayout("RTL-added")
        tap("back")
        textLayout("RTL-return")
        text("720 ₽")
        println("EXTRA RTL compact interaction OK")
    }
    @Test fun keyboardFocus() {
        lateinit var input:InputModeManager
        ui.setContent {
            input=LocalInputModeManager.current
            Product(false,true,false)
        }
        ui.runOnIdle { check(input.requestInputMode(InputMode.Keyboard)) }
        ui.waitForIdle()
        val n=tag("size300")
        n.assertIsSelected().performSemanticsAction(SemanticsActions.RequestFocus)
        n.assertIsFocused()
        tag("size400").performSemanticsAction(SemanticsActions.RequestFocus)
        tag("size400").assertIsFocused()
        tag("size300").assertIsNotFocused().assertIsSelected()
        println("EXTRA Semantics focus independent of selection OK")
    }
}
