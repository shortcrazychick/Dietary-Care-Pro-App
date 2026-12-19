package com.example.ui.theme

import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color

private val FlatBlackDietaryColorScheme = darkColorScheme(
    primary = DietaryTealPrimary,
    onPrimary = Color.White,
    primaryContainer = TranslucentTealBlue,
    onPrimaryContainer = DietaryTealOnContainer,
    secondary = DietaryNavySecondary,
    onSecondary = DietaryNavyOnSecondary,
    secondaryContainer = DietaryNavyContainer,
    onSecondaryContainer = DietaryNavyOnContainer,
    tertiary = DietarySalmonPink,
    onTertiary = Color.White,
    tertiaryContainer = DietarySalmonPinkContainer,
    onTertiaryContainer = DietaryOnSalmonPinkContainer,
    background = DietaryFlatBlackBg,
    onBackground = DietaryOnFlatBlack,
    surface = DietaryFlatBlackCard,
    onSurface = DietaryOnFlatBlack,
    surfaceVariant = DietaryFlatBlackElevated,
    onSurfaceVariant = DietaryOnFlatBlackMuted,
    outline = DietaryFlatBlackOutline,
    outlineVariant = CarbonSteelBorder,
    error = ComplianceAlertRed,
    errorContainer = ComplianceAlertRedBg,
    onError = Color.White
)

private val DietarySelectionColors = TextSelectionColors(
    handleColor = DietaryTealAccent,
    backgroundColor = TranslucentTealBlue
)

@Composable
fun DietaryCareTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalTextSelectionColors provides DietarySelectionColors) {
        MaterialTheme(
            colorScheme = FlatBlackDietaryColorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Backward-compatible alias
@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) = DietaryCareTheme(darkTheme = darkTheme, dynamicColor = dynamicColor, content = content)
