package lab.round.tidea

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "tideAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideAHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "tideAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideAHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "tideADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideADetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "tideADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideADetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
