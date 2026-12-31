package lab.duet.bloomafter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "bloomAfterHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomAfterHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "bloomAfterHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomAfterHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "bloomAfterDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomAfterDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "bloomAfterDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomAfterDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
