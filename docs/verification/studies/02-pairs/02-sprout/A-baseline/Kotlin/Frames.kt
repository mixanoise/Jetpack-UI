package lab.round.sprouta

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "sproutAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutAHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "sproutAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutAHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "sproutADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutADetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "sproutADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutADetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
