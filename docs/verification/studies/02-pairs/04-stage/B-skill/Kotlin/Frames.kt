package lab.round.stageb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "stageBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageBHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "stageBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageBHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "stageBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageBDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "stageBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun stageBDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
