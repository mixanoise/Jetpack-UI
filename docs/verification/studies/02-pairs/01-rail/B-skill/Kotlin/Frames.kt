package lab.round.railb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "railBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railBHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "railBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railBHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "railBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railBDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "railBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railBDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
