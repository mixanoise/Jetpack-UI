package lab.duet.formabefore

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "formaBeforeHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaBeforeHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "formaBeforeHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaBeforeHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "formaBeforeDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaBeforeDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "formaBeforeDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun formaBeforeDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
