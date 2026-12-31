package lab.round

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

// There is exactly one drawable-nodpi sheet, shared across all locales and themes.
// Only the pixels survive Activity recreation. A painter owns no cropped bitmap copy.
private object MenuSheet {
    private var pixels: ImageBitmap? = null

    @Synchronized
    fun load(resources: Resources): ImageBitmap = pixels ?: checkNotNull(
        BitmapFactory.decodeResource(resources, R.drawable.cafe_menu)
    ).asImageBitmap().also { pixels = it }
}

@Composable
fun MenuPhoto(index: Int, modifier: Modifier = Modifier) {
    require(index in 0..3)
    val resources = LocalContext.current.resources
    val painter = remember(resources, index) {
        val sheet = MenuSheet.load(resources)
        val w = sheet.width / 2
        val h = sheet.height / 2
        BitmapPainter(sheet, IntOffset(index % 2 * w + 3, index / 2 * h + 3), IntSize(w - 6, h - 6))
    }
    Image(painter, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
}
