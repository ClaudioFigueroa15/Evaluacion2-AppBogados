package comcl.duoc.appbogados.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = Capuchino,
    onPrimary = CafeTexto,
    primaryContainer = CapuchinoOscuro,
    onPrimaryContainer = Color.White,
    secondary = Capuchino,
    onSecondary = CafeTexto,
    tertiary = CapuchinoOscuro,
    background = Color(0xFF121212),
    onBackground = Color(0xFFEDEDED),
    surface = Color(0xFF1E1E1E),
    onSurface = Color(0xFFEDEDED),
    surfaceVariant = Color(0xFF2A2A2A),
    onSurfaceVariant = Color(0xFFBDBDBD)
)

private val LightColorScheme = lightColorScheme(
    primary = Capuchino,
    onPrimary = CafeTexto,
    primaryContainer = CapuchinoClaro,
    onPrimaryContainer = CafeTexto,
    secondary = CapuchinoOscuro,
    onSecondary = Color.White,
    tertiary = CapuchinoOscuro,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color.White,
    onSurface = Color.Black,
    surfaceVariant = Color.White,
    onSurfaceVariant = Color(0xFF555555)
)

@Composable
fun AppBogadosTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme,
        typography = Typography,
        content = content
    )
}
