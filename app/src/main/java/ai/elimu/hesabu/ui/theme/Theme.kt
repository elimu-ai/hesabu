package ai.elimu.hesabu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Colors of the space world in Nya's Space Quest. */
val SpaceNavy = Color(0xFF0B1020)
val GlowCyan = Color(0xFF29E3F0)
val PanelBlue = Color(0xFF5A86C8)
val PanelBlack = Color(0xFF14161C)
val MetalGray = Color(0xFF8A8F99)
val MarsOrange = Color(0xFFE8632B)
val StarYellow = Color(0xFFFFC933)

@Composable
fun HesabuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = GlowCyan,
            secondary = MarsOrange,
            background = SpaceNavy,
            surface = PanelBlack,
        ),
        content = content,
    )
}
