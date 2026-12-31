package lab.duet.pulsebefore

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.Composable

@Preview(name = "pulseBeforeHome0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseBeforeHome0() {
    Product(dark = true, initialDetail = false, initialActive = false)
}

@Preview(name = "pulseBeforeHome1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseBeforeHome1() {
    Product(dark = true, initialDetail = false, initialActive = true)
}

@Preview(name = "pulseBeforeDetail0", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseBeforeDetail0() {
    Product(dark = true, initialDetail = true, initialActive = false)
}

@Preview(name = "pulseBeforeDetail1", widthDp = 424, heightDp = 870, fontScale = 0.9f, locale = "ru", showSystemUi = false)
@Composable
fun pulseBeforeDetail1() {
    Product(dark = true, initialDetail = true, initialActive = true)
}
