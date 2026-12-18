package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemePackageEntity
import com.example.ui.theme.buildStudioColorScheme

@Composable
fun ThemeLightDarkComparisonCard(
    theme: ThemePackageEntity,
    modifier: Modifier = Modifier
) {
    var compareAmoled by remember { mutableStateOf(false) }

    val lightScheme = remember(theme) {
        buildStudioColorScheme(theme = theme, darkTheme = false, amoledBlack = false)
    }
    val darkScheme = remember(theme, compareAmoled) {
        buildStudioColorScheme(theme = theme, darkTheme = true, amoledBlack = compareAmoled)
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("theme_light_dark_comparison"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Light vs. ${if (compareAmoled) "AMOLED" else "Dark"} Preview",
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    text = "Side-by-side Material 3 token contrast check",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            GlassFilterChip(
                label = if (compareAmoled) "AMOLED" else "Dark",
                selected = compareAmoled,
                leadingIcon = if (compareAmoled) Icons.Rounded.NightlightRound else Icons.Rounded.DarkMode,
                onClick = { compareAmoled = !compareAmoled }
            )
        }

        Spacer(Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MiniThemeModePane(
                modeLabel = "Light Mode",
                icon = Icons.Rounded.LightMode,
                scheme = lightScheme,
                themeName = theme.name,
                modifier = Modifier.weight(1f)
            )
            MiniThemeModePane(
                modeLabel = if (compareAmoled) "AMOLED Black" else "Dark Mode",
                icon = if (compareAmoled) Icons.Rounded.NightlightRound else Icons.Rounded.DarkMode,
                scheme = darkScheme,
                themeName = theme.name,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MiniThemeModePane(
    modeLabel: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    scheme: androidx.compose.material3.ColorScheme,
    themeName: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = scheme.background,
        border = BorderStroke(1.dp, scheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(icon, contentDescription = null, tint = scheme.primary, modifier = Modifier.size(14.dp))
                Text(
                    text = modeLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onBackground,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            // Mini Glass Card inside mode
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = scheme.surfaceContainerHigh,
                border = BorderStroke(0.8.dp, scheme.outlineVariant.copy(alpha = 0.7f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = themeName,
                        style = MaterialTheme.typography.labelMedium,
                        color = scheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Box(Modifier.size(12.dp).clip(CircleShape).background(scheme.primary))
                        Box(Modifier.size(12.dp).clip(CircleShape).background(scheme.secondary))
                        Box(Modifier.size(12.dp).clip(CircleShape).background(scheme.tertiary))
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = scheme.primary
                    ) {
                        Text(
                            text = "Apply",
                            style = MaterialTheme.typography.labelSmall,
                            color = scheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            // Secondary tonal pill
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = scheme.primaryContainer
            ) {
                Text(
                    text = "Dynamic Accent",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onPrimaryContainer,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                )
            }
        }
    }
}
