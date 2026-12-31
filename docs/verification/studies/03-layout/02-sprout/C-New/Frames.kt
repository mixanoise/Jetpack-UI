package lab.round.sproutb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "sproutBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutBHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "sproutBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutBHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "sproutBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutBDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "sproutBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun sproutBDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
