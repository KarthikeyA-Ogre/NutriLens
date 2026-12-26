package com.example.nutrilens.ui.screens.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.nutrilens.R
import com.example.nutrilens.core.Constants
import com.example.nutrilens.data.local.UserProfileEntity
import com.example.nutrilens.domain.ActivityLevel
import com.example.nutrilens.domain.Gender
import com.example.nutrilens.domain.GoalCalculator
import com.example.nutrilens.domain.GoalType
import com.example.nutrilens.ui.components.GlassButton
import com.example.nutrilens.ui.components.GlassCard
import com.example.nutrilens.ui.theme.LocalNutriColors
import com.example.nutrilens.ui.theme.NutriEmerald
import com.example.nutrilens.ui.theme.NutriTeal
import dev.chrisbanes.haze.HazeState
import kotlinx.coroutines.launch

private data class OnboardingSlide(
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val accent: Color
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun OnboardingScreen(
    hazeState: HazeState?,
    onFinished: () -> Unit,
    onSignInClick: () -> Unit = {}
) {
    val colors = LocalNutriColors.current
    val scope = rememberCoroutineScope()
    val slides = remember {
        listOf(
            OnboardingSlide(
                title = "Snap Any Meal",
                subtitle = "Point at Indian or international dishes, tap once, and relax — the photo freezes instantly while AI breaks down every item.",
                icon = Icons.Rounded.CameraAlt,
                accent = Color.White
            ),
            OnboardingSlide(
                title = "Tune & Track Offline",
                subtitle = "Slide portions from 0.5x to 3x live. Manual food search, Quick Add, water, exercise net kcal, and charts all work offline.",
                icon = Icons.Rounded.Tune,
                accent = Color(0xFFD4D4D8)
            ),
            OnboardingSlide(
                title = "Liquid Glass & Cloud Sync",
                subtitle = "Hold & drag the bottom pill to scrub tabs. Sign in with your email to back up & restore your profile and logs on any device.",
                icon = Icons.Rounded.AutoAwesome,
                accent = Color(0xFFE4E4E7)
            ),
            OnboardingSlide(
                title = "Use Your Own API Key",
                subtitle = "1. Visit aistudio.google.com/apikey\n2. Sign in & tap Create API key\n3. Copy your free key\n4. Paste it in Profile → Gemini AI Connection",
                icon = Icons.Rounded.Key,
                accent = Color.White
            )
        )
    }

    val pagerState = rememberPagerState(pageCount = { slides.size })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Brand Header with monochrome mark
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_nutrilens_mark),
                contentDescription = "NutriLens logo",
                tint = colors.textPrimary,
                modifier = Modifier.size(34.dp)
            )
            Spacer(modifier = Modifier.size(10.dp))
            Text(
                text = "NutriLens",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.weight(0.6f))

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxWidth()
        ) { page ->
            val slide = slides[page]
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp),
                hazeState = hazeState,
                contentPadding = PaddingValues(28.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(colors.textPrimary.copy(alpha = 0.14f))
                            .border(1.dp, colors.textPrimary.copy(alpha = 0.35f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = slide.icon,
                            contentDescription = null,
                            tint = colors.textPrimary,
                            modifier = Modifier.size(40.dp)
                        )
                    }
                    Text(
                        text = slide.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = slide.subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Page indicator
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(slides.size) { index ->
                val isSelected = pagerState.currentPage == index
                val indicatorColor by animateColorAsState(
                    targetValue = if (isSelected) MaterialTheme.colorScheme.primary else colors.textTertiary.copy(alpha = 0.35f),
                    label = "pager_dot"
                )
                Box(
                    modifier = Modifier
                        .height(8.dp)
                        .size(width = if (isSelected) 28.dp else 8.dp, height = 8.dp)
                        .clip(CircleShape)
                        .background(indicatorColor)
                )
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        GlassButton(
            onClick = {
                if (pagerState.currentPage < slides.lastIndex) {
                    scope.launch { pagerState.animateScrollToPage(pagerState.currentPage + 1) }
                } else {
                    onFinished()
                }
            },
            hazeState = hazeState,
            tintColor = if (colors.isDark) Color.White else Color(0xFF09090B),
            modifier = Modifier.fillMaxWidth()
        ) {
            val onBtn = if (colors.isDark) Color(0xFF09090B) else Color.White
            Text(
                text = if (pagerState.currentPage < slides.lastIndex) "Continue" else "Set Up My Goal",
                style = MaterialTheme.typography.labelLarge,
                color = onBtn
            )
            Spacer(modifier = Modifier.size(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                tint = onBtn,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Already have an account? Sign in to sync",
            style = MaterialTheme.typography.labelLarge,
            color = colors.textSecondary,
            modifier = Modifier
                .clickable(onClick = onSignInClick)
                .padding(vertical = 6.dp, horizontal = 12.dp)
        )
    }
}

@Composable
fun ProfileSetupScreen(
    hazeState: HazeState?,
    initialProfile: UserProfileEntity? = null,
    onSave: (UserProfileEntity) -> Unit
) {
    val colors = LocalNutriColors.current
    var name by remember(initialProfile) { mutableStateOf(initialProfile?.name ?: "") }
    var ageText by remember(initialProfile) { mutableStateOf((initialProfile?.age ?: 25).toString()) }
    var heightText by remember(initialProfile) { mutableStateOf((initialProfile?.heightCm?.toInt() ?: 172).toString()) }
    var weightText by remember(initialProfile) { mutableStateOf((initialProfile?.weightKg?.toInt() ?: 70).toString()) }
    var gender by remember(initialProfile) {
        mutableStateOf(
            runCatching { Gender.valueOf(initialProfile?.gender ?: Gender.MALE.name) }
                .getOrDefault(Gender.MALE)
        )
    }
    var activity by remember(initialProfile) {
        mutableStateOf(
            runCatching { ActivityLevel.valueOf(initialProfile?.activityLevel ?: ActivityLevel.MODERATE.name) }
                .getOrDefault(ActivityLevel.MODERATE)
        )
    }
    var goalType by remember(initialProfile) {
        mutableStateOf(
            runCatching { GoalType.valueOf(initialProfile?.goalType ?: GoalType.MAINTAIN.name) }
                .getOrDefault(GoalType.MAINTAIN)
        )
    }

    val age = ageText.toIntOrNull()?.coerceIn(10, 120) ?: 25
    val heightCm = heightText.toDoubleOrNull()?.coerceIn(100.0, 260.0) ?: 172.0
    val weightKg = weightText.toDoubleOrNull()?.coerceIn(25.0, 350.0) ?: 70.0

    val breakdown = remember(age, gender, heightCm, weightKg, activity, goalType) {
        GoalCalculator.calculate(age, gender, heightCm, weightKg, activity, goalType)
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = colors.textPrimary,
        unfocusedTextColor = colors.textPrimary,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = colors.textTertiary.copy(alpha = 0.4f),
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = colors.textSecondary
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Personalize Your Target",
            style = MaterialTheme.typography.headlineLarge,
            color = colors.textPrimary
        )
        Text(
            text = "Calculated using the Mifflin-St Jeor equation.",
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary
        )

        // Live preview card
        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "DAILY CALORIE GOAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textSecondary
                    )
                    Text(
                        text = "${breakdown.targetCalories} kcal",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "P: ${breakdown.proteinGoalG.toInt()}g  C: ${breakdown.carbsGoalG.toInt()}g",
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = "F: ${breakdown.fatGoalG.toInt()}g  •  BMR: ${breakdown.bmr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textTertiary
                    )
                }
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("First Name") },
                    singleLine = true,
                    colors = textFieldColors,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Gender.entries.forEach { option ->
                        SelectableChip(
                            label = option.label,
                            selected = gender == option,
                            onClick = { gender = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = ageText,
                        onValueChange = { if (it.length <= 3) ageText = it.filter(Char::isDigit) },
                        label = { Text("Age") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = heightText,
                        onValueChange = { if (it.length <= 3) heightText = it.filter(Char::isDigit) },
                        label = { Text("Height (cm)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { if (it.length <= 5) weightText = it.filter { c -> c.isDigit() || c == '.' } },
                        label = { Text("Weight (kg)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = textFieldColors,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(16.dp)
                    )
                }
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Activity Level",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                ActivityLevel.entries.forEach { level ->
                    val selected = activity == level
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)
                                else Color.Transparent
                            )
                            .border(
                                width = 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary
                                else colors.textTertiary.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { activity = level }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(level.label, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                            Text(level.description, style = MaterialTheme.typography.labelSmall, color = colors.textSecondary)
                        }
                        Text(
                            text = "×${level.multiplier}",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) MaterialTheme.colorScheme.primary else colors.textTertiary
                        )
                    }
                }
            }
        }

        GlassCard(hazeState = hazeState, modifier = Modifier.fillMaxWidth()) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Goal",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalType.entries.forEach { option ->
                        SelectableChip(
                            label = option.label.replace(" Weight", ""),
                            selected = goalType == option,
                            onClick = { goalType = option },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        GlassButton(
            onClick = {
                onSave(
                    UserProfileEntity(
                        id = 1,
                        name = name.trim().ifBlank { "Friend" },
                        age = age,
                        gender = gender.name,
                        heightCm = heightCm,
                        weightKg = weightKg,
                        activityLevel = activity.name,
                        goalType = goalType.name,
                        dailyCalorieGoal = breakdown.targetCalories,
                        proteinGoalG = breakdown.proteinGoalG,
                        carbsGoalG = breakdown.carbsGoalG,
                        fatGoalG = breakdown.fatGoalG,
                        waterGoalMl = initialProfile?.waterGoalMl ?: Constants.DEFAULT_WATER_GOAL_ML
                    )
                )
            },
            hazeState = hazeState,
            tintColor = NutriEmerald.copy(alpha = if (colors.isDark) 0.5f else 0.9f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Save & Start Tracking",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun SelectableChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalNutriColors.current
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.24f)
                else Color.Transparent
            )
            .border(
                width = 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary
                else colors.textTertiary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.primary else colors.textPrimary
        )
    }
}
