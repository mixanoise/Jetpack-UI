package lab.duet.atlasbefore

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "atlasBeforeHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasBeforeHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "atlasBeforeHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasBeforeHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "atlasBeforeDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasBeforeDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "atlasBeforeDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasBeforeDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
