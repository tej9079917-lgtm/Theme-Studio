package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.ThemePackageCodec
import com.example.data.model.FontPairing
import com.example.data.model.IconShape
import com.example.data.model.IconStyle
import com.example.data.model.ThemeCategory
import com.example.data.model.ThemePackageEntity
import com.example.data.model.WindowsPresetEntity
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Calendar
import java.util.UUID

private const val TAG = "AiStudioViewModel"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiThemeBlueprint(
    val themeName: String,
    val description: String,
    val category: String,
    val primaryHex: String,
    val secondaryHex: String,
    val tertiaryHex: String,
    val lightBgHex: String,
    val darkBgHex: String,
    val iconShape: String,
    val iconStyle: String,
    val fontPairing: String,
    val wallpaperConcept: String,
    val widgetLayoutAdvice: String,
    val windowsAccentNote: String,
    val recommendedBackdropKey: String
) {
    fun toThemePackageEntity(): ThemePackageEntity = ThemePackageEntity(
        id = "ai_${UUID.randomUUID().toString().take(8)}",
        name = themeName,
        creator = "Gemini AI Studio",
        description = description,
        category = runCatching { ThemeCategory.valueOf(category).name }.getOrDefault(ThemeCategory.CUSTOM.name),
        platforms = "Android 12+ • Windows 11",
        primaryHex = primaryHex,
        secondaryHex = secondaryHex,
        tertiaryHex = tertiaryHex,
        lightBgHex = lightBgHex,
        darkBgHex = darkBgHex,
        wallpaperKey = recommendedBackdropKey,
        iconShape = runCatching { IconShape.valueOf(iconShape).name }.getOrDefault(IconShape.SQUIRCLE.name),
        iconStyle = runCatching { IconStyle.valueOf(iconStyle).name }.getOrDefault(IconStyle.GLASS.name),
        widgetPresetId = "widget_clock_glass",
        fontPairing = runCatching { FontPairing.valueOf(fontPairing).name }.getOrDefault(FontPairing.STUDIO_DEFAULT.name),
        soundProfile = "AI Curated Chime",
        compatibilityNotes = windowsAccentNote,
        installSteps = "Wallpaper Concept: $wallpaperConcept\nWidgets: $widgetLayoutAdvice",
        rating = 5.0f,
        isDownloaded = true,
        isCustom = true
    )

    fun toWindowsPresetEntity(): WindowsPresetEntity = WindowsPresetEntity(
        id = "win_ai_${UUID.randomUUID().toString().take(8)}",
        name = "$themeName (PC)",
        targetOs = "Windows 11 24H2",
        systemDarkMode = true,
        appDarkMode = true,
        accentHex = primaryHex,
        transparencyMica = true,
        taskbarCenter = true,
        cursorScheme = "Windows Aero Glass",
        soundScheme = "Windows Default (Calm)",
        multiMonitorMode = "Span Across Displays",
        wallpaperTitle = themeName,
        screensaver = "None (Display Sleep)"
    )
}

sealed interface AiStudioUiState {
    data object Idle : AiStudioUiState
    data class Loading(val statusLabel: String) : AiStudioUiState
    data class Success(val blueprint: AiThemeBlueprint) : AiStudioUiState
    data class Error(val message: String) : AiStudioUiState
}

class AiStudioViewModel(application: Application) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow<AiStudioUiState>(AiStudioUiState.Idle)
    val uiState: StateFlow<AiStudioUiState> = _uiState.asStateFlow()

    private val blueprintSchema = Schema.obj(
        properties = mapOf(
            "themeName" to Schema.string(description = "Creative short theme name (2-4 words)"),
            "description" to Schema.string(description = "Concise 1-2 sentence visual aesthetic summary"),
            "category" to Schema.enumeration(
                values = listOf(
                    "GLASSMORPHISM", "AMOLED", "MATERIAL_YOU", "IOS_INSPIRED",
                    "WINDOWS_11", "VAPORWAVE", "LUXURY_GOLD", "PASTEL_KAWAII",
                    "GAMING", "ANIME", "MINIMALIST", "NATURE",
                    "CYBERPUNK", "THREE_D", "COMPLETE", "CUSTOM"
                ),
                description = "Best matching theme category"
            ),
            "primaryHex" to Schema.string(description = "Vibrant primary accent hex e.g. #3B82F6"),
            "secondaryHex" to Schema.string(description = "Coordinated secondary accent hex e.g. #7C5CFF"),
            "tertiaryHex" to Schema.string(description = "Highlight tertiary accent hex e.g. #06D6A0"),
            "lightBgHex" to Schema.string(description = "Soft tinted light mode background hex e.g. #F4F7FC"),
            "darkBgHex" to Schema.string(description = "Deep dark mode background hex e.g. #0A0E1A"),
            "iconShape" to Schema.enumeration(
                values = listOf(
                    "SQUIRCLE", "TEARDROP", "CYLINDER", "LEAF",
                    "PEBBLE", "HEXAGON", "ROUNDED", "CIRCLE", "SQUARE"
                ),
                description = "Recommended adaptive icon mask shape"
            ),
            "iconStyle" to Schema.enumeration(
                values = listOf("GLASS", "NEON", "THREE_D", "MINIMALIST", "TRANSPARENT"),
                description = "Recommended icon surface finish"
            ),
            "fontPairing" to Schema.enumeration(
                values = listOf("STUDIO_DEFAULT", "EDITORIAL", "TECH_MONO"),
                description = "Best matching typography pairing"
            ),
            "wallpaperConcept" to Schema.string(description = "Detailed artistic wallpaper concept prompt matching this theme"),
            "widgetLayoutAdvice" to Schema.string(description = "Specific home-screen widget arrangement and glass transparency advice"),
            "windowsAccentNote" to Schema.string(description = "Matching Windows 11 Mica/taskbar/cursor recommendation"),
            "recommendedBackdropKey" to Schema.enumeration(
                values = listOf(
                    "draw:liquid_aurora", "draw:cyber_neon", "draw:alpine_dawn",
                    "draw:amoled_prism", "proc:fluent_bloom", "proc:sakura_dusk",
                    "proc:nebula_pulse", "proc:kinetic_spheres",
                    "proc:vapor_grid", "proc:luxury_gold",
                    "proc:pastel_matcha", "proc:pastel_lavender"
                ),
                description = "Closest bundled studio backdrop asset key"
            )
        )
    )

    private fun createStructuredModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = content {
                text(
                    "You are a world-class UI/UX theme architect for Universal Theme Studio (Android Material Design 3 + Windows 11). " +
                        "Return cohesive, high-contrast, accessible hex palettes (strict #RRGGBB format) and actionable customization recommendations."
                )
            },
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = blueprintSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryModel by lazy {
        createStructuredModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createStructuredModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    fun generateTheme(promptText: String, modeFocus: String, referencePhotoUri: Uri?) {
        val cleanPrompt = promptText.trim()
        if (cleanPrompt.isBlank() && referencePhotoUri == null) {
            _uiState.value = AiStudioUiState.Error("Enter a style prompt or pick a reference photo first.")
            return
        }

        viewModelScope.launch {
            _uiState.value = AiStudioUiState.Loading(
                if (referencePhotoUri != null) "Analyzing photo palette with Gemini..." else "Crafting coordinated theme with Gemini..."
            )
            try {
                val bitmap = referencePhotoUri?.let { loadScaledBitmap(it) }
                val inputContent = content {
                    if (bitmap != null) {
                        image(bitmap)
                    }
                    text(
                        buildString {
                            append("Design a complete Universal Theme Studio theme blueprint. ")
                            append("Focus mode: $modeFocus. ")
                            if (bitmap != null) {
                                append("Extract the signature colors, atmosphere, and lighting from the attached reference photo and harmonize them for both Material 3 light/dark modes and Windows 11. ")
                            }
                            if (cleanPrompt.isNotBlank()) {
                                append("User preferences & vibe: $cleanPrompt")
                            }
                        }
                    )
                }

                val rawJson = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(inputContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                bitmap?.recycle()

                if (rawJson.isBlank()) {
                    _uiState.value = AiStudioUiState.Error("Gemini returned an empty response. Please try again.")
                    return@launch
                }

                val blueprint = parseBlueprintJson(rawJson)
                _uiState.value = AiStudioUiState.Success(blueprint)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI theme generation timed out after fallback attempt", e)
                _uiState.value = AiStudioUiState.Error("Generation timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI theme generation failed", e)
                _uiState.value = AiStudioUiState.Error(
                    e.localizedMessage ?: "AI theme generation failed. Please try again."
                )
            }
        }
    }

    fun remixExistingTheme(baseTheme: ThemePackageEntity, remixDirective: String) {
        val directive = remixDirective.trim().ifBlank { "Elevate with fresh harmonized accents and modern liquid glass depth" }
        viewModelScope.launch {
            _uiState.value = AiStudioUiState.Loading("Remixing \"${baseTheme.name}\" with Gemini...")
            try {
                val inputContent = content {
                    text(
                        "Remix and evolve an existing Universal Theme Studio theme into a fresh new edition. " +
                            "Base theme: \"${baseTheme.name}\" (${baseTheme.category}), " +
                            "palette Primary=${baseTheme.primaryHex}, Secondary=${baseTheme.secondaryHex}, Tertiary=${baseTheme.tertiaryHex}, " +
                            "LightBG=${baseTheme.lightBgHex}, DarkBG=${baseTheme.darkBgHex}, " +
                            "Icons=${baseTheme.iconShape}/${baseTheme.iconStyle}, Font=${baseTheme.fontPairing}. " +
                            "Transformation directive: $directive. " +
                            "Invent a new distinct theme name, refreshed accessible light and dark palettes, and matching Android + Windows 11 styling."
                    )
                }
                val rawJson = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(inputContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (rawJson.isBlank()) {
                    _uiState.value = AiStudioUiState.Error("Gemini returned an empty remix. Please try again.")
                    return@launch
                }
                _uiState.value = AiStudioUiState.Success(parseBlueprintJson(rawJson))
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI theme remix timed out", e)
                _uiState.value = AiStudioUiState.Error("Remix timed out. Please check your connection and try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI theme remix failed", e)
                _uiState.value = AiStudioUiState.Error(e.localizedMessage ?: "AI remix failed. Please try again.")
            }
        }
    }

    fun generateDailyMoodTheme(moodTitle: String, moodHint: String) {
        viewModelScope.launch {
            _uiState.value = AiStudioUiState.Loading("Generating $moodTitle theme with Gemini...")
            try {
                val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                val timeOfDay = when (hour) {
                    in 5..11 -> "morning daylight"
                    in 12..16 -> "bright afternoon"
                    in 17..20 -> "golden sunset evening"
                    else -> "late-night low-light"
                }
                val inputContent = content {
                    text(
                        "Create a one-tap Daily Mood theme for Universal Theme Studio tailored for $timeOfDay (local hour $hour:00). " +
                            "Selected mood: $moodTitle. Visual direction: $moodHint. " +
                            "Deliver high-contrast light and dark tokens, cohesive Material 3 accents, and Windows 11 Mica styling."
                    )
                }
                val rawJson = runWithFallback { model ->
                    val buffer = StringBuilder()
                    model.generateContentStream(inputContent).collect { chunk ->
                        val delta = chunk.text
                        if (!delta.isNullOrEmpty()) {
                            buffer.append(delta)
                        }
                    }
                    buffer.toString()
                }
                if (rawJson.isBlank()) {
                    _uiState.value = AiStudioUiState.Error("Gemini returned an empty mood theme. Please try again.")
                    return@launch
                }
                _uiState.value = AiStudioUiState.Success(parseBlueprintJson(rawJson))
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Daily mood generation timed out", e)
                _uiState.value = AiStudioUiState.Error("Mood generation timed out. Please try again.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Daily mood generation failed", e)
                _uiState.value = AiStudioUiState.Error(e.localizedMessage ?: "Mood generation failed. Please try again.")
            }
        }
    }

    fun clearState() {
        _uiState.value = AiStudioUiState.Idle
    }

    private fun parseBlueprintJson(rawJson: String): AiThemeBlueprint {
        val obj = JSONObject(rawJson)
        return AiThemeBlueprint(
            themeName = obj.optString("themeName", "Gemini Studio Theme").take(42),
            description = obj.optString("description", "Coordinated AI-generated Material 3 + Liquid Glass theme."),
            category = obj.optString("category", "GLASSMORPHISM"),
            primaryHex = ThemePackageCodec.sanitizeHex(obj.optString("primaryHex"), "#3B82F6"),
            secondaryHex = ThemePackageCodec.sanitizeHex(obj.optString("secondaryHex"), "#7C5CFF"),
            tertiaryHex = ThemePackageCodec.sanitizeHex(obj.optString("tertiaryHex"), "#06D6A0"),
            lightBgHex = ThemePackageCodec.sanitizeHex(obj.optString("lightBgHex"), "#F4F7FC"),
            darkBgHex = ThemePackageCodec.sanitizeHex(obj.optString("darkBgHex"), "#0A0E1A"),
            iconShape = obj.optString("iconShape", "SQUIRCLE"),
            iconStyle = obj.optString("iconStyle", "GLASS"),
            fontPairing = obj.optString("fontPairing", "STUDIO_DEFAULT"),
            wallpaperConcept = obj.optString("wallpaperConcept", "Soft iridescent frosted ribbons over deep obsidian."),
            widgetLayoutAdvice = obj.optString("widgetLayoutAdvice", "Pair a 4x2 Frosted Clock at top with a 2x2 Battery Ring below."),
            windowsAccentNote = obj.optString("windowsAccentNote", "Enable Windows 11 Dark Mode with Mica transparency and matching accent."),
            recommendedBackdropKey = obj.optString("recommendedBackdropKey", "draw:liquid_aurora")
        )
    }

    private suspend fun loadScaledBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val resolver = getApplication<Application>().contentResolver
        val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } ?: return@withContext null
        val maxDim = 960
        val width = original.width
        val height = original.height
        if (width <= maxDim && height <= maxDim) {
            return@withContext original
        }
        val scale = minOf(maxDim.toFloat() / width, maxDim.toFloat() / height)
        val scaled = Bitmap.createScaledBitmap(
            original,
            (width * scale).toInt().coerceAtLeast(1),
            (height * scale).toInt().coerceAtLeast(1),
            true
        )
        original.recycle()
        scaled
    }
}
