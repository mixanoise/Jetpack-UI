package lab.round.cruxa

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "cruxAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxAHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "cruxAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxAHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "cruxADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxADetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "cruxADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun cruxADetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
