package lab.round.tideb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "tideBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideBHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "tideBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideBHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "tideBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideBDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "tideBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun tideBDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
