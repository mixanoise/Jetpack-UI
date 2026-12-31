package lab.round.stagea

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "stageAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageAHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "stageAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageAHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "stageADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageADetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "stageADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageADetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
