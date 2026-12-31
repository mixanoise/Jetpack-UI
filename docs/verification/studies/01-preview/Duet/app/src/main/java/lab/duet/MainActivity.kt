package lab.duet

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp

class MainActivity: ComponentActivity() {
    var display by mutableStateOf("")
    var compact by mutableStateOf(false)
    override fun onSaveInstanceState(out: Bundle) {
        out.putString("display",display)
        super.onSaveInstanceState(out)
    }
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        display=state?.getString("display") ?: intent.getStringExtra("product") ?: "atlasbefore"
        setContent {
            val d = LocalDensity.current
            Box(if (compact) Modifier.size(360.dp,740.dp) else Modifier.fillMaxSize()) {
                CompositionLocalProvider(LocalDensity provides Density(d.density, if (compact) 1.35f else 0.9f)) {
                    key(display) {
                        when(display) {
                            "atlasbefore" -> lab.duet.atlasbefore.Product(dark = false)
                            "atlasafter" -> lab.duet.atlasafter.Product(dark = false)
                            "pulsebefore" -> lab.duet.pulsebefore.Product(dark = true)
                            "pulseafter" -> lab.duet.pulseafter.Product(dark = true)
                            "bloombefore" -> lab.duet.bloombefore.Product(dark = false)
                            "bloomafter" -> lab.duet.bloomafter.Product(dark = false)
                            "lunabefore" -> lab.duet.lunabefore.Product(dark = true)
                            "lunaafter" -> lab.duet.lunaafter.Product(dark = true)
                            "formabefore" -> lab.duet.formabefore.Product(dark = false)
                            "formaafter" -> lab.duet.formaafter.Product(dark = false)

                        }
                    }
                }
            }
        }
    }
}
