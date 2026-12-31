package lab.duet.bloombefore

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "bloomBeforeHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomBeforeHome0() {
    Product(dark = false, initialDetail = false, initialActive = false)
}

@Preview(name = "bloomBeforeHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomBeforeHome1() {
    Product(dark = false, initialDetail = false, initialActive = true)
}

@Preview(name = "bloomBeforeDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomBeforeDetail0() {
    Product(dark = false, initialDetail = true, initialActive = false)
}

@Preview(name = "bloomBeforeDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun bloomBeforeDetail1() {
    Product(dark = false, initialDetail = true, initialActive = true)
}
