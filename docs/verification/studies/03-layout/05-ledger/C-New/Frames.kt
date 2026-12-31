package lab.round.ledgerb

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview

@Preview(name = "ledgerBHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerBHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "ledgerBHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerBHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "ledgerBDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerBDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "ledgerBDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun ledgerBDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
