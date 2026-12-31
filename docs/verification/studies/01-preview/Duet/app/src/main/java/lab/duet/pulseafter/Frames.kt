package lab.duet.pulseafter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "pulseAfterHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseAfterHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "pulseAfterHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseAfterHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "pulseAfterDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseAfterDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "pulseAfterDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseAfterDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
