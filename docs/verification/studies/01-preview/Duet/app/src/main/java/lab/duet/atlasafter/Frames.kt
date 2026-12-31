package lab.duet.atlasafter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "atlasAfterHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasAfterHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "atlasAfterHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasAfterHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "atlasAfterDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasAfterDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "atlasAfterDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun atlasAfterDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
