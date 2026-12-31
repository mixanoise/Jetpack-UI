package probe.previous
import lab.round.R

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext

// Shared fixture. The four images are quadrants of one packaged, unscaled asset.
@Composable
fun MenuPhoto(index: Int, modifier: Modifier = Modifier) {
    require(index in 0..3)
    val res = LocalContext.current.resources
    val image = remember(res, index) {
        val source = checkNotNull(BitmapFactory.decodeResource(res, R.drawable.cafe_menu))
        val width = source.width / 2
        val height = source.height / 2
        val photo = Bitmap.createBitmap(source, (index % 2) * width + 3, (index / 2) * height + 3, width - 6, height - 6)
        source.recycle()
        photo.asImageBitmap()
    }
    Image(bitmap = image, contentDescription = null, modifier = modifier, contentScale = ContentScale.Crop)
}
