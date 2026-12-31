package lab.duet.lunabefore

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "lunaBeforeHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaBeforeHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "lunaBeforeHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaBeforeHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "lunaBeforeDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaBeforeDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "lunaBeforeDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun lunaBeforeDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
