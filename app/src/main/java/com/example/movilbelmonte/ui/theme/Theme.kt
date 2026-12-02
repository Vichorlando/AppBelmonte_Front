package com.example.movilbelmonte.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val EsquemaColorClaroBelmonte = lightColorScheme(
    primary = ColorPrimario,
    onPrimary = ColorTextoSobrePrimario,
    primaryContainer = ColorContenedorPrimario,
    onPrimaryContainer = ColorTextoSobreContenedorPrimario,
    secondary = ColorSecundario,
    onSecondary = ColorTextoSobreSecundario,
    secondaryContainer = ColorContenedorSecundario,
    onSecondaryContainer = ColorTextoSobreContenedorSecundario,
    tertiary = ColorTerciario,
    onTertiary = ColorTextoSobreTerciario,
    tertiaryContainer = ColorContenedorTerciario,
    onTertiaryContainer = ColorTextoSobreContenedorTerciario,
    background = ColorFondoGeneral,
    onBackground = ColorTextoPrincipal,
    surface = ColorSuperficieDialogos,
    onSurface = ColorTextoPrincipal,
    surfaceVariant = ColorTarjetaBase,
    onSurfaceVariant = ColorTextoSecundario,
    surfaceContainerLowest = ColorSuperficieDialogos,
    surfaceContainerLow = ColorTarjetaBase,
    surfaceContainer = ColorSuperficieMenus,
    surfaceContainerHigh = ColorTarjetaDestacada,
    surfaceContainerHighest = ColorContenedorInactivo,
    outline = ColorBordes,
    outlineVariant = ColorBordesSuaves,
    error = ColorErrorPrincipal,
    onError = ColorTextoSobreError,
    errorContainer = ColorContenedorUrgencia,
    onErrorContainer = ColorTextoSobreUrgencia
)

@Composable
fun MovilBelmonteTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EsquemaColorClaroBelmonte,
        typography = Typography,
        content = content
    )
}
