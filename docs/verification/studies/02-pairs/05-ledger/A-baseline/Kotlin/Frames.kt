package lab.round.ledgera

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "ledgerAHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerAHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "ledgerAHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerAHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "ledgerADetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerADetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "ledgerADetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerADetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
