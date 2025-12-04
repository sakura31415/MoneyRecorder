package com.sakura.money_recorder.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

@Preview(showBackground = true)
@Composable
private fun MaterialThemePreview() {
    MoneyRecorderTheme {
        Column(
            modifier = Modifier.scrollable(
                rememberScrollState(),
                orientation = Orientation.Vertical
            )
        ) {
            Text(
                text = "displaySmall",
                style = MaterialTheme.typography.displaySmall
            )
            Text(
                text = "displayMedium",
                style = MaterialTheme.typography.displayMedium
            )
            Text(
                text = "displayLarge",
                style = MaterialTheme.typography.displayLarge
            )

            Text(
                text = "headlineSmall",
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = "headlineMedium",
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "headlineLarge",
                style = MaterialTheme.typography.headlineLarge
            )

            Text(
                text = "titleSmall",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = "titleMedium",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = "titleLarge",
                style = MaterialTheme.typography.titleLarge
            )

            Text(
                text = "bodySmall",
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                text = "bodyMedium",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "bodyLarge",
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = "labelSmall",
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = "labelMedium",
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = "labelLarge",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ColorPreview() {
    MoneyRecorderTheme {
        // --- 色のプレビュー ---
        Column {
            Row {
                ColorPreviewWithOn(
                    "primary",
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.onPrimary
                )
                ColorPreviewWithOn(
                    "secondary",
                    MaterialTheme.colorScheme.secondary,
                    MaterialTheme.colorScheme.onSecondary
                )
                ColorPreviewWithOn(
                    "tertiary",
                    MaterialTheme.colorScheme.tertiary,
                    MaterialTheme.colorScheme.onTertiary
                )
            }
            Row {
                ColorPreviewWithOn(
                    "primaryC",
                    MaterialTheme.colorScheme.primaryContainer,
                    MaterialTheme.colorScheme.onPrimaryContainer
                )
                ColorPreviewWithOn(
                    "secondaryC",
                    MaterialTheme.colorScheme.secondaryContainer,
                    MaterialTheme.colorScheme.onSecondaryContainer
                )
                ColorPreviewWithOn(
                    "tertiaryC",
                    MaterialTheme.colorScheme.tertiaryContainer,
                    MaterialTheme.colorScheme.onTertiaryContainer
                )
            }

            Row {
                ColorPreviewWithOn(
                    "error",
                    MaterialTheme.colorScheme.error,
                    MaterialTheme.colorScheme.onError
                )
                ColorPreviewWithOn(
                    "errorC",
                    MaterialTheme.colorScheme.errorContainer,
                    MaterialTheme.colorScheme.onErrorContainer
                )
            }

            Row {
                ColorPreviewWithOn(
                    "surface",
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.onSurface
                )
                ColorPreviewWithOn(
                    "surfaceVariant",
                    MaterialTheme.colorScheme.surfaceVariant,
                    MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row {
                ColorPreviewWithOn(
                    "lowest",
                    MaterialTheme.colorScheme.surfaceContainerLowest,
                    MaterialTheme.colorScheme.onSurface
                )
                ColorPreviewWithOn(
                    "low",
                    MaterialTheme.colorScheme.surfaceContainerLow,
                    MaterialTheme.colorScheme.onSurface
                )
                ColorPreviewWithOn(
                    "surfaceC",
                    MaterialTheme.colorScheme.surfaceContainer,
                    MaterialTheme.colorScheme.onSurface
                )
                ColorPreviewWithOn(
                    "high",
                    MaterialTheme.colorScheme.surfaceContainerHigh,
                    MaterialTheme.colorScheme.onSurface
                )
                ColorPreviewWithOn(
                    "highest",
                    MaterialTheme.colorScheme.surfaceContainerHighest,
                    MaterialTheme.colorScheme.onSurface
                )
            }

            Row {
                ColorPreviewWithOn(
                    "Inverse",
                    MaterialTheme.colorScheme.inverseSurface,
                    MaterialTheme.colorScheme.inverseOnSurface
                )
                ColorPreviewWithOn(
                    "InverseP",
                    MaterialTheme.colorScheme.inverseSurface,
                    MaterialTheme.colorScheme.inversePrimary
                )
            }

            Row {

                ColorPreviewWithOn(
                    "outline",
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.outline
                )

                //HorizontalDividerなど
                ColorPreviewWithOn(
                    "outline",
                    MaterialTheme.colorScheme.surface,
                    MaterialTheme.colorScheme.outlineVariant
                )
            }
        }
    }
}

@Composable
private fun ColorPreviewWithOn(text: String, color: Color, onColor: Color) {
    Column(
        modifier = Modifier
            .background(color)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = text,
            color = onColor
        )
    }
}