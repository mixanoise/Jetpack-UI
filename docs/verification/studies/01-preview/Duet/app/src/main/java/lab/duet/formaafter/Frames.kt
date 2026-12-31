package lab.duet.formaafter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "formaAfterHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaAfterHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "formaAfterHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaAfterHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "formaAfterDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaAfterDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "formaAfterDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaAfterDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
