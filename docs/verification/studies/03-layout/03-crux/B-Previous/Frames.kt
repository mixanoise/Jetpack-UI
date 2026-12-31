package lab.round.cruxb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "cruxBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxBHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "cruxBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxBHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "cruxBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxBDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "cruxBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxBDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
