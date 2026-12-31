package lab.round.raila

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "railAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railAHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "railAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railAHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "railADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railADetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "railADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun railADetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
