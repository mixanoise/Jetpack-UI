package lab.duet.lunaafter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "lunaAfterHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaAfterHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "lunaAfterHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaAfterHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "lunaAfterDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaAfterDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "lunaAfterDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaAfterDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
