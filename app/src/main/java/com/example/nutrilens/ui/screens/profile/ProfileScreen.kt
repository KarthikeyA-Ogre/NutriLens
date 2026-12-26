package com.example.nutrilens.ui.screens.profile

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.CloudUpload
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import com.example.nutrilens.ui.theme.AppearanceConfig
import com.example.nutrilens.ui.theme.GlassPreset
import com.example.nutrilens.ui.theme.SpringFeel
import kotlin.math.roundToInt
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.nutrilens.core.Constants
import com.example.nutrilens.core.PhotoQuality
import com.example.nutrilens.core.UnitConverter
import com.example.nutrilens.core.WeightUnit
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.data.remote.GeminiConnectionTestResult
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriCoral
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.ThemeMode
import dev.chrisbanes.haze.HazeState

@Composable
fun ProfileScreen(
    profile: UserProfileEntity,
    themeMode: ThemeMode,
    appearance: AppearanceConfig,
    weightUnit: WeightUnit,
    customGeminiApiKey: String,
    selectedGeminiModel: String,
    photoQuality: PhotoQuality = PhotoQuality.FAST,
    signedInEmail: String?,
    isSyncingCloud: Boolean,
    syncMessage: String?,
    isTestingGemini: Boolean,
    geminiTestResult: GeminiConnectionTestResult?,
    hazeState: HazeState?,
    onEditProfile: () -> Unit,
    onOpenAuth: () -> Unit,
    onSignOut: () -> Unit,
    onSyncCloud: () -> Unit,
    onRestoreCloud: () -> Unit,
    onThemeChange: (ThemeMode) -> Unit,
    onGlassPresetChange: (GlassPreset) -> Unit,
    onCornerRadiusChange: (Float) -> Unit,
    onGlassOpacityChange: (Float) -> Unit,
    onBlurRadiusChange: (Float) -> Unit,
    onRimWidthChange: (Float) -> Unit,
    onGradientIntensityChange: (Float) -> Unit,
    onSpringFeelChange: (SpringFeel) -> Unit,
    onAnimateBgChange: (Boolean) -> Unit,
    onSpecularRimChange: (Boolean) -> Unit,
    onSoundFeedbackChange: (Boolean) -> Unit,
    onHapticFeedbackChange: (Boolean) -> Unit,
    onResetAppearance: () -> Unit,
    onUnitChange: (WeightUnit) -> Unit,
    onSaveCustomApiKey: (String) -> Unit,
    onSelectGeminiModel: (String) -> Unit,
    onPhotoQualityChange: (PhotoQuality) -> Unit = {},
    onTestGemini: () -> Unit,
    onExportCsv: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onClearAllData: () -> Unit
) {
    val colors = LocalNutriColors.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var showClearDialog by remember { mutableStateOf(false) }
    var showAdvancedAppearance by remember { mutableStateOf(false) }
    var apiKeyDraft by remember(customGeminiApiKey) { mutableStateOf(customGeminiApiKey) }
    var apiKeySavedNotice by remember { mutableStateOf<String?>(null) }
    var modelDraft by remember(selectedGeminiModel) { mutableStateOf(selectedGeminiModel) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding(),
        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 16.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("Profile & Settings", style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
        }

        // Profile Summary
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(profile.name, style = MaterialTheme.typography.headlineMedium, color = colors.textPrimary)
                            Text(
                                "${profile.age} yrs • ${profile.heightCm.toInt()} cm • ${UnitConverter.formatWeight(profile.weightKg, weightUnit)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                        GlassButton(
                            onClick = onEditProfile,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            modifier = Modifier
                        ) {
                            Icon(Icons.Rounded.Edit, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Edit", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary)
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        ProfileStat("Daily Goal", "${profile.dailyCalorieGoal} kcal")
                        ProfileStat("Protein", "${profile.proteinGoalG.toInt()}g")
                        ProfileStat("Carbs", "${profile.carbsGoalG.toInt()}g")
                        ProfileStat("Fat", "${profile.fatGoalG.toInt()}g")
                    }
                }
            }
        }

        // Account & Cloud Sync Card (Firebase)
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (signedInEmail != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudUpload,
                            contentDescription = null,
                            tint = colors.textPrimary
                        )
                        Column {
                            Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                            Text(
                                text = signedInEmail ?: "Not signed in • Local-only mode",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                        }
                    }

                    if (signedInEmail == null) {
                        GlassButton(
                            onClick = onOpenAuth,
                            hazeState = hazeState,
                            tintColor = if (colors.isDark) Color.White else Color(0xFF09090B),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Sign In / Create Account",
                                style = MaterialTheme.typography.labelLarge,
                                color = if (colors.isDark) Color(0xFF09090B) else Color.White
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            GlassButton(
                                onClick = onSyncCloud,
                                enabled = !isSyncingCloud,
                                hazeState = hazeState,
                                tintColor = if (colors.isDark) Color.White else Color(0xFF09090B),
                                contentPadding = PaddingValues(vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CloudUpload, contentDescription = null, tint = if (colors.isDark) Color(0xFF09090B) else Color.White, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Backup", style = MaterialTheme.typography.labelLarge, color = if (colors.isDark) Color(0xFF09090B) else Color.White)
                            }
                            GlassButton(
                                onClick = onRestoreCloud,
                                enabled = !isSyncingCloud,
                                hazeState = hazeState,
                                contentPadding = PaddingValues(vertical = 10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Rounded.CloudDownload, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Restore", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                            }
                        }
                        if (isSyncingCloud) {
                            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = colors.textPrimary)
                        }
                        GlassButton(
                            onClick = onSignOut,
                            hazeState = hazeState,
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.size(6.dp))
                            Text("Sign Out", style = MaterialTheme.typography.labelLarge, color = colors.textSecondary)
                        }
                    }

                    if (!syncMessage.isNullOrBlank()) {
                        Text(syncMessage, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
            }
        }

        // Units Selector
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Units", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        WeightUnit.entries.forEach { unit ->
                            SegmentPill(
                                label = unit.label.uppercase(),
                                selected = weightUnit == unit,
                                onClick = { onUnitChange(unit) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Appearance (simple essentials + expandable fine-tuning)
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Appearance", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)

                    Text("Theme", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeMode.entries.forEach { mode ->
                            SegmentPill(
                                label = mode.label,
                                selected = themeMode == mode,
                                onClick = { onThemeChange(mode) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text("Style", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassPreset.entries.forEach { preset ->
                            SegmentPill(
                                label = preset.label,
                                selected = appearance.glassPreset == preset,
                                onClick = { onGlassPresetChange(preset) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Sound", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                            Switch(
                                checked = appearance.soundFeedback,
                                onCheckedChange = onSoundFeedbackChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (colors.isDark) Color(0xFF09090B) else Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Haptics", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                            Switch(
                                checked = appearance.hapticFeedback,
                                onCheckedChange = onHapticFeedbackChange,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = if (colors.isDark) Color(0xFF09090B) else Color.White,
                                    checkedTrackColor = MaterialTheme.colorScheme.primary
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showAdvancedAppearance = !showAdvancedAppearance }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Advanced options",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary
                        )
                        Icon(
                            imageVector = if (showAdvancedAppearance) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                            contentDescription = if (showAdvancedAppearance) "Hide options" else "Show options",
                            tint = colors.textSecondary
                        )
                    }

                    AnimatedVisibility(visible = showAdvancedAppearance) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Glass Opacity", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                    Text("${(appearance.glassOpacity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Slider(
                                    value = appearance.glassOpacity,
                                    onValueChange = onGlassOpacityChange,
                                    valueRange = 0.06f..0.60f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f)
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Backdrop Blur", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                    Text("${appearance.blurRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Slider(
                                    value = appearance.blurRadiusDp,
                                    onValueChange = onBlurRadiusChange,
                                    valueRange = 4f..48f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f)
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Corner Roundness", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                    Text("${appearance.cornerRadiusDp.roundToInt()} dp", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Slider(
                                    value = appearance.cornerRadiusDp,
                                    onValueChange = onCornerRadiusChange,
                                    valueRange = 14f..38f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f)
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Rim Thickness", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                    Text(String.format(java.util.Locale.US, "%.1f dp", appearance.rimWidthDp), style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Slider(
                                    value = appearance.rimWidthDp,
                                    onValueChange = onRimWidthChange,
                                    valueRange = 0f..2.5f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f)
                                    )
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Gradient Intensity", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                                    Text("${(appearance.gradientIntensity * 100).roundToInt()}%", style = MaterialTheme.typography.labelMedium, color = colors.textPrimary, fontWeight = FontWeight.SemiBold)
                                }
                                Slider(
                                    value = appearance.gradientIntensity,
                                    onValueChange = onGradientIntensityChange,
                                    valueRange = 0f..1f,
                                    colors = SliderDefaults.colors(
                                        thumbColor = MaterialTheme.colorScheme.primary,
                                        activeTrackColor = MaterialTheme.colorScheme.primary,
                                        inactiveTrackColor = colors.textTertiary.copy(alpha = 0.25f)
                                    )
                                )
                            }

                            Text("Motion Feel", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                SpringFeel.entries.forEach { feel ->
                                    SegmentPill(
                                        label = feel.label,
                                        selected = appearance.springFeel == feel,
                                        onClick = { onSpringFeelChange(feel) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Specular Glass Rim", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                                Switch(
                                    checked = appearance.showSpecularRim,
                                    onCheckedChange = onSpecularRimChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = if (colors.isDark) Color(0xFF09090B) else Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Animated Backdrop", style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
                                Switch(
                                    checked = appearance.animateBackground,
                                    onCheckedChange = onAnimateBgChange,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = if (colors.isDark) Color(0xFF09090B) else Color.White,
                                        checkedTrackColor = MaterialTheme.colorScheme.primary
                                    )
                                )
                            }

                            GlassButton(
                                onClick = onResetAppearance,
                                hazeState = hazeState,
                                contentPadding = PaddingValues(vertical = 10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Reset Defaults", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                            }
                        }
                    }
                }
            }
        }

        // Gemini Diagnostics & BYOK API Key Card
        item {
            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Gemini AI Connection", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text(
                        text = if (customGeminiApiKey.isNotBlank()) {
                            "Using your personal API key."
                        } else {
                            "Using the default key. Add your own below."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    // Compact in-app instructions for adding a personal Gemini API key
                    val context = LocalContext.current
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(colors.textPrimary.copy(alpha = if (colors.isDark) 0.08f else 0.05f))
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "How to get your free key:",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "1. Open Google AI Studio below\n2. Sign in & tap \"Create API key\"\n3. Copy the key & paste it here\n4. Tap \"Save Key\", then \"Test\"",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textSecondary
                        )
                        Text(
                            text = "Open aistudio.google.com/apikey ↗",
                            style = MaterialTheme.typography.labelMedium,
                            color = colors.textPrimary,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse("https://aistudio.google.com/apikey"))
                                    )
                                }
                                .padding(top = 4.dp)
                        )
                    }
                    OutlinedTextField(
                        value = apiKeyDraft,
                        onValueChange = {
                            apiKeyDraft = it
                            apiKeySavedNotice = null
                        },
                        label = { Text("Custom Gemini API Key (optional)") },
                        placeholder = { Text("Paste key from Google AI Studio") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                val cleaned = apiKeyDraft.trim()
                                apiKeyDraft = cleaned
                                onSaveCustomApiKey(cleaned)
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                apiKeySavedNotice = if (cleaned.isNotEmpty()) {
                                    "Key saved. Tap Test Gemini connection to verify."
                                } else {
                                    "Cleared — using default key."
                                }
                            }
                        ),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = colors.textPrimary,
                            unfocusedTextColor = colors.textPrimary,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = colors.textTertiary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassButton(
                            onClick = {
                                val cleaned = apiKeyDraft.trim()
                                apiKeyDraft = cleaned
                                onSaveCustomApiKey(cleaned)
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                apiKeySavedNotice = if (cleaned.isNotEmpty()) {
                                    "Key saved. Tap Test Gemini connection to verify."
                                } else {
                                    "Cleared — using default key."
                                }
                            },
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Save Key", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                        }
                        GlassButton(
                            onClick = {
                                apiKeyDraft = ""
                                onSaveCustomApiKey("")
                                focusManager.clearFocus()
                                keyboardController?.hide()
                                apiKeySavedNotice = "Cleared — using default key."
                            },
                            enabled = customGeminiApiKey.isNotBlank() || apiKeyDraft.isNotBlank(),
                            contentPadding = PaddingValues(vertical = 10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Clear", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                        }
                    }
                    if (!apiKeySavedNotice.isNullOrBlank()) {
                        Text(
                            text = apiKeySavedNotice!!,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.textPrimary
                        )
                    }
                    // Gemini Model Selector (Balanced, Flagship, Pro, Fast + Custom ID)
                    Text("AI Model", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Constants.GEMINI_MODEL_OPTIONS.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { option ->
                                    val isSelected = selectedGeminiModel.equals(option.id, ignoreCase = true)
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                                else Color.Transparent
                                            )
                                            .border(
                                                width = 1.dp,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                                else colors.textTertiary.copy(alpha = 0.30f),
                                                shape = RoundedCornerShape(14.dp)
                                            )
                                            .clickable {
                                                modelDraft = option.id
                                                onSelectGeminiModel(option.id)
                                            }
                                            .padding(horizontal = 10.dp, vertical = 9.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = option.label,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = if (isSelected) MaterialTheme.colorScheme.primary else colors.textPrimary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = option.badge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = colors.textTertiary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = modelDraft,
                            onValueChange = { modelDraft = it },
                            label = { Text("Custom model ID") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    onSelectGeminiModel(modelDraft)
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                }
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = colors.textPrimary,
                                unfocusedTextColor = colors.textPrimary,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = colors.textTertiary.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier.weight(1f)
                        )
                        GlassButton(
                            onClick = {
                                onSelectGeminiModel(modelDraft)
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            },
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 15.dp)
                        ) {
                            Text("Use", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                        }
                    }
                    Text(
                        "Active: $selectedGeminiModel (auto-falls back on 429/503). Flash-Lite works best on free keys; Helium, Neon & Carbon may need billing enabled in Google AI Studio.",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    GlassButton(
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onTestGemini()
                        },
                        enabled = !isTestingGemini,
                        tintColor = if (colors.isDark) Color.White else Color(0xFF09090B),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val onBtn = if (colors.isDark) Color(0xFF09090B) else Color.White
                        if (isTestingGemini) {
                            CircularProgressIndicator(color = onBtn, modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(modifier = Modifier.size(10.dp))
                            Text("Testing connection…", style = MaterialTheme.typography.labelLarge, color = onBtn)
                        } else {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = onBtn, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.size(8.dp))
                            Text("Test Gemini connection", style = MaterialTheme.typography.labelLarge, color = onBtn)
                        }
                    }

                    geminiTestResult?.let { result ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    (if (result.success) NutriEmerald else NutriCoral).copy(alpha = 0.16f)
                                )
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (result.success) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = if (result.success) NutriEmerald else NutriCoral
                            )
                            Text(
                                text = result.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        // Meal Photos & Storage card (Photo quality + private storage location + live size + 1-tap clear)
        item {
            val context = LocalContext.current
            var storageVersion by remember { mutableStateOf(0) }
            val photoStats = remember(storageVersion) {
                val dir = java.io.File(context.filesDir, "meal_photos")
                val files = dir.listFiles()?.filter { it.isFile } ?: emptyList()
                val bytes = files.sumOf { it.length() }
                Pair(files.size, bytes)
            }
            val photoCount = photoStats.first
            val sizeLabel = remember(photoStats.second) {
                val mb = photoStats.second / (1024.0 * 1024.0)
                if (mb >= 0.1) String.format(java.util.Locale.US, "%.1f MB", mb)
                else "${(photoStats.second / 1024L).coerceAtLeast(0L)} KB"
            }
            var photoNotice by remember { mutableStateOf<String?>(null) }

            GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Camera & Photo Storage", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                    Text("Photo quality", style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PhotoQuality.entries.forEach { quality ->
                            SegmentPill(
                                label = quality.label,
                                selected = photoQuality == quality,
                                onClick = { onPhotoQualityChange(quality) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    Text(
                        text = photoQuality.subtitle,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                    Text(
                        text = "100% private: meal photos are saved inside NutriLens internal app storage (files/meal_photos/), never shown in your Gallery, and never uploaded.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                    Text(
                        text = if (photoCount == 0) "No meal photos stored" else "$photoCount photo${if (photoCount == 1) "" else "s"} • $sizeLabel",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.SemiBold
                    )
                    GlassButton(
                        onClick = {
                            val dir = java.io.File(context.filesDir, "meal_photos")
                            val deleted = dir.listFiles()?.count { it.isFile && it.delete() } ?: 0
                            storageVersion++
                            photoNotice = if (deleted > 0) "Cleared $deleted photo${if (deleted == 1) "" else "s"}. Meal logs kept." else "No photos to clear."
                        },
                        enabled = photoCount > 0,
                        hazeState = hazeState,
                        contentPadding = PaddingValues(vertical = 10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Clear Meal Photos", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                    }
                    if (!photoNotice.isNullOrBlank()) {
                        Text(photoNotice!!, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                    }
                }
            }
        }

        // Export Diary CSV
        item {
            GlassButton(
                onClick = onExportCsv,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.Share, contentDescription = null, tint = colors.textPrimary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("Export Food Diary (CSV)", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }

        // Replay Onboarding Guide
        item {
            GlassButton(
                onClick = onReplayOnboarding,
                hazeState = hazeState,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Setup Guide", style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
            }
        }

        // Clear Data
        item {
            GlassButton(
                onClick = { showClearDialog = true },
                tintColor = NutriCoral.copy(alpha = 0.25f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Rounded.DeleteForever, contentDescription = null, tint = NutriCoral)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Clear all data", style = MaterialTheme.typography.labelLarge, color = NutriCoral)
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Clear all data?") },
            text = { Text("This will permanently delete all meal logs, water logs, weight history, and your profile.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    }
                ) { Text("Delete Everything", color = NutriCoral) }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileStat(label: String, value: String) {
    val colors = LocalNutriColors.current
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SegmentPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else colors.textTertiary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else colors.textPrimary
        )
    }
}
