package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DesktopWindows
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WindowsPresetEntity
import com.example.ui.components.CompatibilityBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.ThemeLightDarkComparisonCard
import com.example.ui.components.WallpaperCanvasArtwork
import com.example.ui.theme.parseHexColor
import com.example.viewmodel.AiStudioUiState
import com.example.viewmodel.AiThemeBlueprint

private enum class AiStudioTab(val label: String) {
    CREATE("Create & Photo"),
    REMIX("AI Remixer"),
    MOOD("Daily Mood")
}

private data class DailyMoodOption(
    val id: String,
    val title: String,
    val subtitle: String,
    val hint: String,
    val swatchA: String,
    val swatchB: String
)

private val DailyMoodOptions = listOf(
    DailyMoodOption(
        id = "morning_clarity",
        title = "Morning Clarity",
        subtitle = "Crisp sky glass & fresh focus",
        hint = "Fresh daylight frosted glass with arctic sky blue, crisp white surfaces, and subtle mint energy.",
        swatchA = "#38BDF8",
        swatchB = "#10B981"
    ),
    DailyMoodOption(
        id = "golden_calm",
        title = "Golden Hour Calm",
        subtitle = "Warm champagne & amber velvet",
        hint = "Warm luxury sunset aesthetic with brushed champagne gold, deep espresso dark mode, and warm alabaster light mode.",
        swatchA = "#D4AF37",
        swatchB = "#E07A5F"
    ),
    DailyMoodOption(
        id = "cyber_midnight",
        title = "Cyber Midnight",
        subtitle = "Vaporwave neon on true obsidian",
        hint = "High-contrast 1984 retro synthwave and cyberpunk neon magenta + electric cyan on pitch-black AMOLED canvas.",
        swatchA = "#FF2E93",
        swatchB = "#00E5FF"
    ),
    DailyMoodOption(
        id = "creative_flow",
        title = "Creative Studio Flow",
        subtitle = "Iridescent aurora & violet depth",
        hint = "Liquid glass designer studio palette with luminous cobalt, iridescent violet, and soft seafoam highlights.",
        swatchA = "#6366F1",
        swatchB = "#06D6A0"
    ),
    DailyMoodOption(
        id = "kawaii_pastel",
        title = "Kawaii Pastel",
        subtitle = "Matcha cream, peach & lavender",
        hint = "Adorable soft pastel kawaii aesthetic with strawberry cream pink, matcha sage, buttercup yellow, and dreamy plum dark mode.",
        swatchA = "#FF8FA3",
        swatchB = "#5BB99E"
    ),
    DailyMoodOption(
        id = "surprise_daily",
        title = "Surprise Daily Pick",
        subtitle = "Curated by Gemini for right now",
        hint = "Invent a completely unexpected editorial Material 3 + Windows 11 signature aesthetic suited to the current hour of the day.",
        swatchA = "#A855F7",
        swatchB = "#F59E0B"
    )
)

@Composable
fun AiStudioScreen(
    aiState: AiStudioUiState,
    themes: List<ThemePackageEntity>,
    onGenerate: (String, String, Uri?) -> Unit,
    onRemixTheme: (ThemePackageEntity, String) -> Unit,
    onGenerateDailyMood: (String, String) -> Unit,
    onSaveAndApplyTheme: (ThemePackageEntity) -> Unit,
    onSaveWindowsPreset: (WindowsPresetEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(AiStudioTab.CREATE) }
    var prompt by remember { mutableStateOf("") }
    var selectedFocus by remember { mutableStateOf("Coordinated Theme") }
    var selectedPhotoUri by remember { mutableStateOf<Uri?>(null) }

    // AI Remixer state
    var remixBaseId by remember(themes.firstOrNull()?.id) { mutableStateOf(themes.firstOrNull()?.id.orEmpty()) }
    var remixDirective by remember { mutableStateOf("Luxury 24K Gold Upgrade") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
        }
    }

    val focusModes = listOf(
        "Coordinated Theme",
        "Color Palette",
        "Photo-to-Theme",
        "Wallpaper Concept",
        "Widget & Layout"
    )
    val inspirationPrompts = listOf(
        "Nordic frosted glass with arctic teal & soft coral accents",
        "1984 retro vaporwave sunset with magenta chrome & electric cyan",
        "24K luxury obsidian gold with architectural champagne highlights",
        "Dreamy pastel kawaii matcha & strawberry cream for phone and PC"
    )
    val remixPresets = listOf(
        "Luxury 24K Gold Upgrade",
        "1984 Retro Vaporwave Shift",
        "Soft Pastel Kawaii Edition",
        "True AMOLED Stealth Dark",
        "Ultra-Minimal Swiss Glass"
    )

    val selectedBaseTheme = themes.find { it.id == remixBaseId } ?: themes.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text("AI Personalization Studio", style = MaterialTheme.typography.headlineSmall)
                }
                Text(
                    "Generate themes from text or photos, remix any existing theme with Gemini, or tap a 1-click Daily Mood.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AiStudioTab.entries.forEach { tab ->
                        val icon = when (tab) {
                            AiStudioTab.CREATE -> Icons.Rounded.AutoAwesome
                            AiStudioTab.REMIX -> Icons.Rounded.AutoFixHigh
                            AiStudioTab.MOOD -> Icons.Rounded.Mood
                        }
                        GlassFilterChip(
                            label = tab.label,
                            selected = activeTab == tab,
                            leadingIcon = icon,
                            onClick = { activeTab = tab },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("ai_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // Active Tab Input Area
        item {
            when (activeTab) {
                AiStudioTab.CREATE -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(focusModes) { mode ->
                                GlassFilterChip(
                                    label = mode,
                                    selected = selectedFocus == mode,
                                    onClick = { selectedFocus = mode }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        OutlinedTextField(
                            value = prompt,
                            onValueChange = { prompt = it.take(280) },
                            label = { Text("Describe your theme vibe, colors, or mood") },
                            placeholder = { Text("e.g., Liquid glass aurora with deep sapphire dark mode...") },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_prompt_input")
                        )

                        Spacer(Modifier.height(10.dp))

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(inspirationPrompts) { sample ->
                                GlassFilterChip(
                                    label = sample.take(28) + "…",
                                    selected = prompt == sample,
                                    onClick = { prompt = sample }
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        if (selectedPhotoUri != null) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLowest
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    AsyncImage(
                                        model = selectedPhotoUri,
                                        contentDescription = "Selected reference image for Photo-to-Theme",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Reference Photo Attached", style = MaterialTheme.typography.titleSmall)
                                        Text(
                                            "Colors & visual style will be extracted into your theme",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { selectedPhotoUri = null }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Remove reference photo")
                                    }
                                }
                            }
                            Spacer(Modifier.height(12.dp))
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    photoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_pick_photo_button")
                            ) {
                                Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (selectedPhotoUri != null) "Change Photo" else "Photo-to-Theme")
                            }

                            Button(
                                onClick = { onGenerate(prompt, selectedFocus, selectedPhotoUri) },
                                enabled = aiState !is AiStudioUiState.Loading,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ai_generate_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Generate")
                            }
                        }
                    }
                }

                AiStudioTab.REMIX -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("1. Choose Base Theme to Transform", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(themes, key = { "ai_remix_${it.id}" }) { theme ->
                                GlassFilterChip(
                                    label = theme.name,
                                    selected = selectedBaseTheme?.id == theme.id,
                                    onClick = { remixBaseId = theme.id }
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text("2. Pick Style Transformation", style = MaterialTheme.typography.labelLarge)
                        Spacer(Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(remixPresets) { preset ->
                                GlassFilterChip(
                                    label = preset,
                                    selected = remixDirective == preset,
                                    onClick = { remixDirective = preset }
                                )
                            }
                        }

                        Spacer(Modifier.height(10.dp))
                        OutlinedTextField(
                            value = remixDirective,
                            onValueChange = { remixDirective = it.take(180) },
                            label = { Text("Custom AI Remix Direction") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                selectedBaseTheme?.let { onRemixTheme(it, remixDirective) }
                            },
                            enabled = selectedBaseTheme != null && aiState !is AiStudioUiState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ai_remix_submit_button")
                        ) {
                            Icon(Icons.Rounded.AutoFixHigh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Remix \"${selectedBaseTheme?.name ?: "Theme"}\" with Gemini")
                        }
                    }
                }

                AiStudioTab.MOOD -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("One-Tap Daily Mood Generator", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Tap any mood card—Gemini adapts the light/dark balance to your current time of day.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            DailyMoodOptions.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { mood ->
                                        Surface(
                                            onClick = {
                                                if (aiState !is AiStudioUiState.Loading) {
                                                    onGenerateDailyMood(mood.title, mood.hint)
                                                }
                                            },
                                            shape = RoundedCornerShape(18.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("ai_mood_${mood.id}")
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Box(Modifier.size(18.dp).clip(CircleShape).background(parseHexColor(mood.swatchA)))
                                                    Box(Modifier.size(18.dp).clip(CircleShape).background(parseHexColor(mood.swatchB)))
                                                }
                                                Text(mood.title, style = MaterialTheme.typography.titleSmall)
                                                Text(
                                                    mood.subtitle,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // AI Result / Loading / Error Section
        item {
            when (aiState) {
                is AiStudioUiState.Idle -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Ready to Personalize", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Enter a prompt, upload a photo, remix a favorite theme, or tap a Daily Mood to build a complete Material 3 + Windows 11 blueprint.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is AiStudioUiState.Loading -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
                            Column {
                                Text(aiState.statusLabel, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Building accessible light & dark color tokens, icon styling, and widget guidance...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                is AiStudioUiState.Error -> {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = "Error",
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text("Generation Could Not Complete", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error)
                                Text(aiState.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                FilledTonalButton(
                                    onClick = {
                                        when (activeTab) {
                                            AiStudioTab.CREATE -> onGenerate(prompt, selectedFocus, selectedPhotoUri)
                                            AiStudioTab.REMIX -> selectedBaseTheme?.let { onRemixTheme(it, remixDirective) }
                                            AiStudioTab.MOOD -> onGenerateDailyMood("Surprise Daily Pick", DailyMoodOptions.last().hint)
                                        }
                                    }
                                ) {
                                    Text("Retry")
                                }
                            }
                        }
                    }
                }
                is AiStudioUiState.Success -> {
                    AiBlueprintResultCard(
                        blueprint = aiState.blueprint,
                        onSaveAndApplyTheme = { onSaveAndApplyTheme(aiState.blueprint.toThemePackageEntity()) },
                        onSaveWindowsPreset = { onSaveWindowsPreset(aiState.blueprint.toWindowsPresetEntity()) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AiBlueprintResultCard(
    blueprint: AiThemeBlueprint,
    onSaveAndApplyTheme: () -> Unit,
    onSaveWindowsPreset: () -> Unit
) {
    val previewEntity = remember(blueprint) { blueprint.toThemePackageEntity() }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_blueprint_result_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .clip(RoundedCornerShape(18.dp))
        ) {
            WallpaperCanvasArtwork(
                assetKey = blueprint.recommendedBackdropKey,
                primaryHex = blueprint.primaryHex,
                secondaryHex = blueprint.secondaryHex,
                contentDescription = "${blueprint.themeName} preview",
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC060912))))
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(14.dp)
            ) {
                CompatibilityBadge(label = "AI Blueprint • ${blueprint.category}", isAi = true)
                Spacer(Modifier.height(6.dp))
                Text(blueprint.themeName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
            }
        }

        Spacer(Modifier.height(12.dp))
        Text(blueprint.description, style = MaterialTheme.typography.bodyMedium)

        Spacer(Modifier.height(12.dp))
        // Generated Color Palette Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "Primary" to blueprint.primaryHex,
                "Secondary" to blueprint.secondaryHex,
                "Accent" to blueprint.tertiaryHex,
                "Light" to blueprint.lightBgHex,
                "Dark" to blueprint.darkBgHex
            ).forEach { (label, hex) ->
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLowest
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(Modifier.size(22.dp).clip(CircleShape).background(parseHexColor(hex)))
                        Text(label, style = MaterialTheme.typography.labelSmall)
                        Text(hex, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        ThemeLightDarkComparisonCard(theme = previewEntity)

        Spacer(Modifier.height(12.dp))
        RecommendationBlock(Icons.Rounded.Wallpaper, "Wallpaper Concept", blueprint.wallpaperConcept)
        Spacer(Modifier.height(8.dp))
        RecommendationBlock(Icons.Rounded.Widgets, "Widgets & Icons (${blueprint.iconShape} • ${blueprint.iconStyle})", blueprint.widgetLayoutAdvice)
        Spacer(Modifier.height(8.dp))
        RecommendationBlock(Icons.Rounded.DesktopWindows, "Windows 11 Continuity", blueprint.windowsAccentNote)

        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onSaveAndApplyTheme,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_apply_blueprint_button")
        ) {
            Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Save & Apply Live Theme")
        }
        Spacer(Modifier.height(8.dp))
        FilledTonalButton(
            onClick = onSaveWindowsPreset,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Rounded.DesktopWindows, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("Save Matching Windows 11 Preset")
        }
    }
}

@Composable
private fun RecommendationBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.7f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(title, style = MaterialTheme.typography.labelLarge)
                Text(body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
