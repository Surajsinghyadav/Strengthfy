package com.example.strengthify

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Accessible
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.NextPlan
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.strengthfy.data.Exercise
import com.example.strengthfy.data.PhaseTime
import com.example.strengthfy.ui.theme.BackgroundDeep
import com.example.strengthfy.ui.theme.SurfaceCard
import com.example.strengthfy.ui.theme.*
import com.example.strengthfy.viewmodel.StrengthfyViewmodel
import com.example.strengthfy.viewmodel.StrengthifyUiState
import org.koin.androidx.compose.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrengthifyScreen(
    strengthfyViewmodel: StrengthfyViewmodel = koinViewModel()
) {
    val context = LocalContext.current
    val exercises = listOf(
        Exercise("PUSH-UPS", Icons.Filled.SportsGymnastics),
        Exercise("SQUATS", Icons.AutoMirrored.Filled.Accessible),
        Exercise("WRIST", Icons.AutoMirrored.Filled.NextPlan),
        Exercise("BARBELL CURLS", Icons.Filled.FitnessCenter),
        Exercise("PULL-UPS", Icons.Filled.AccessibilityNew),
    )
    val strengthifyUiState by strengthfyViewmodel.strengthifyUiState.collectAsState()
    var selectedExercise by remember { mutableIntStateOf(0) }
    var intensity by remember { mutableFloatStateOf(0.70f) }
    var vibIntensity by remember { mutableFloatStateOf(0.65f) }

    val phases = listOf(
        PhaseTime("INITIAL DELAY", "Delay In Start", strengthifyUiState.initialDelayInStart, PhaseDelayColor),
        PhaseTime("POSITIVE", "UP", strengthifyUiState.positiveDelay, PhaseUpColor),
        PhaseTime("NEGATIVE", "DOWN", strengthifyUiState.negativeDelay, PhaseDownColor),
        PhaseTime("BOTTOM HOLD", "HOLD", strengthifyUiState.bottomHoldDelay, PhaseHoldColor),
    )



    MaterialTheme(
        colorScheme = darkColorScheme(
            background = BackgroundDeep,
            surface = SurfaceCard,
            primary = AccentPrimary,
            secondary = AccentSecondary,
            onBackground = TextPrimary,
            onSurface = TextPrimary,
            onPrimary = BackgroundDeep,
        )
    ) {
        Scaffold(
            containerColor = BackgroundDeep,
            topBar = { StrengthifyTopBar() },
//            bottomBar = { MusicPlayerBar() }, // Uncomment to include music player
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp), // Extra padding at bottom
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Spacer(Modifier.height(4.dp))

                ExerciseList(
                    exercises = exercises,
                    selectedIndex = strengthifyUiState.selectedExercise,
                    onSelectExercise = { strengthfyViewmodel.updateSelectedExercise(it) }
                )

                StatusDashboard(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    strengthifyUiState,
                )
                ActionButtons(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    isServiceRunning = strengthifyUiState.isServiceRunning,
                    onButtonClick = strengthfyViewmodel::handleStartStopButton,
                )

                TimingControls(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    intensity = strengthifyUiState.workoutIntensity,
                    onIntensityChange = { strengthfyViewmodel.updateWorkoutIntensity(it) },
                    phases = phases,
                    onPhaseChange = {  idx, delta ->
                        val p = phases[idx]
                        val newSec = (p.seconds + delta).coerceIn(0.0, 25.0)
                        strengthfyViewmodel.updateWorkoutTimingOptions(idx,newSec)
//                        phases[idx] = p.copy(seconds = newSec)
                    }
                )

//                VibrationSettings(
//                    modifier = Modifier.padding(horizontal = 20.dp),
//                    vibIntensity = vibIntensity,
//                    onVibChange = { vibIntensity = it }
//                )
//                ActionButtons(
//                    modifier = Modifier.padding(horizontal = 20.dp),
//                    isServiceRunning = strengthifyUiState.isServiceRunning,
//                    onButtonClick = strengthfyViewmodel::handleStartStopButton,
//                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrengthifyTopBar() {
    TopAppBar(
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = BackgroundDeep,
            titleContentColor = TextPrimary,
        ),
        title = {
            Text(
                text = "Strengthify",
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = TextPrimary,
                letterSpacing = 0.5.sp
            )
        },
        actions = {
            IconButton(onClick = {}) {
                Icon(
                    imageVector = Icons.Outlined.Settings,
                    contentDescription = "Settings",
                    tint = TextSecondary
                )
            }
//            IconButton(onClick = {}) {
//                Box(
//                    modifier = Modifier
//                        .size(32.dp)
//                        .clip(CircleShape)
//                        .background(SurfaceElevated)
//                        .border(1.dp, DividerColor, CircleShape),
//                    contentAlignment = Alignment.Center
//                ) {
//                    Icon(
//                        imageVector = Icons.Filled.Person,
//                        contentDescription = "Profile",
//                        tint = TextSecondary,
//                        modifier = Modifier.size(18.dp)
//                    )
//                }
//            }
            Spacer(Modifier.width(8.dp))
        }
    )
}

// ─────────────────────────────────────────────
//  2. Exercise Selection Row
// ─────────────────────────────────────────────
@Composable
fun ExerciseList(
    exercises: List<Exercise>,
    selectedIndex: Int,
    onSelectExercise: (Int) -> Unit
) {
    Column {
        Text(
            text = "EXERCISE",
            color = TextSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 20.dp)
        )
        Spacer(Modifier.height(12.dp))
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(exercises) { idx, ex ->
                ExerciseCard(
                    exercise = ex,
                    isSelected = idx == selectedIndex,
                    onClick = { onSelectExercise(idx) }
                )
            }
        }
    }
}

@Composable
fun ExerciseCard(exercise: Exercise, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor = if (isSelected) AccentPrimary else DividerColor
    val bgColor = if (isSelected) AccentPrimary.copy(alpha = 0.05f) else SurfaceCard

    Card(
        onClick = onClick,
        modifier = Modifier
            .width(104.dp)
            .border(
                width = if (isSelected) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp)
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(vertical = 16.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) AccentPrimary.copy(alpha = 0.15f) else SurfaceElevated),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = exercise.icon,
                    contentDescription = exercise.name,
                    tint = if (isSelected) AccentPrimary else TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = exercise.name,
                color = if (isSelected) TextPrimary else TextSecondary,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.5.sp,
                textAlign = TextAlign.Center,
                lineHeight = 14.sp
            )
        }
    }
}

// ─────────────────────────────────────────────
//  3. Live Status Dashboard
// ─────────────────────────────────────────────
@Composable
fun StatusDashboard(modifier: Modifier = Modifier, strengthifyUiState: StrengthifyUiState) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, DividerColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusMetric(label = "CURRENT REPS",
                    value = " ${strengthifyUiState.currentRepsCount} / ${strengthifyUiState.maxRepsCount}",
                    highlight = true)
                VerticalDivider(
                    modifier = Modifier.height(48.dp),
                    color = DividerColor,
                    thickness = 1.dp
                )
                StatusMetric(label = "PHASE", value = strengthifyUiState.exerciseState.name, highlight = false)
            }
        }
    }
}

@Composable
fun StatusMetric(label: String, value: String, highlight: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            letterSpacing = 1.sp
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = value,
            color = if (highlight) AccentPrimary else TextPrimary,
            fontSize = 28.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.sp
        )
    }
}

// ─────────────────────────────────────────────
//  4. Timing & Intensity Controls
// ─────────────────────────────────────────────
@Composable
fun TimingControls(
    modifier: Modifier = Modifier,
    intensity: Float,
    onIntensityChange: (Float) -> Unit,
    phases: List<PhaseTime>,
    onPhaseChange: (Int, Double) -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, DividerColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Intensity Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "WORKOUT INTENSITY",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "${(intensity * 100).toInt()}%",
                    color = AccentPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Slider(
                value = intensity,
                onValueChange = onIntensityChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                colors = SliderDefaults.colors(
                    thumbColor = AccentPrimary,
                    activeTrackColor = AccentPrimary,
                    inactiveTrackColor = SurfaceElevated
                )
            )

            HorizontalDivider(color = DividerColor, thickness = 1.dp)

            // Phases Header
            Text(
                text = "PHASE TIMING",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                phases.forEachIndexed { idx, phase ->
                    PhaseTimingRow(
                        phase = phase,
                        onMinus = { onPhaseChange(idx, -0.5) },
                        onPlus = { onPhaseChange(idx, +0.5) }
                    )
                }
            }

            // Visual timeline bar
            PhaseTimelineBar(phases = phases)
        }
    }
}

@Composable
fun PhaseTimingRow(phase: PhaseTime, onMinus: () -> Unit, onPlus: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(phase.color)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = phase.label,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            SmallControlButton(icon = Icons.Filled.Remove, onClick = onMinus)
            Text(
                text = "${"%.1f".format(phase.seconds)}s",
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(48.dp),
                textAlign = TextAlign.Center
            )
            SmallControlButton(icon = Icons.Filled.Add, onClick = onPlus)
        }
    }
}

@Composable
fun SmallControlButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(SurfaceElevated)
            .border(1.dp, DividerColor, RoundedCornerShape(8.dp))
            .clickable(
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = TextPrimary,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
fun PhaseTimelineBar(phases: List<PhaseTime>) {
    val total = phases.sumOf { it.seconds }.coerceAtLeast(0.01)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SurfaceElevated)
        ) {
            phases.forEach { phase ->
                val fraction = (phase.seconds / total).coerceAtLeast(0.00000001).toFloat()
                Box(
                    modifier = Modifier
                        .weight(fraction)
                        .fillMaxHeight()
                        .background(phase.color)
                        .padding(horizontal = 0.5.dp) // creates a tiny visual gap
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            phases.forEach { phase ->
                Text(
                    text = phase.shortLabel,
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

// ─────────────────────────────────────────────
//  5. Vibration Settings
// ─────────────────────────────────────────────
@Composable
fun VibrationSettings(
    modifier: Modifier = Modifier,
    vibIntensity: Float,
    onVibChange: (Float) -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, DividerColor)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "HAPTIC FEEDBACK",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                VibrationPatternCard(
                    modifier = Modifier.weight(1f),
                    label = "UP PHASE",
                    description = "Single Pulse",
                    patternBars = listOf(1f, 0.2f, 0.2f, 0.2f, 1f, 0.2f, 0.2f, 0.2f),
                    accentColor = AccentPrimary
                )
                VibrationPatternCard(
                    modifier = Modifier.weight(1f),
                    label = "DOWN PHASE",
                    description = "Double Buzz",
                    patternBars = listOf(1f, 1f, 0.2f, 1f, 1f, 0.2f, 0.2f, 0.2f),
                    accentColor = AccentSecondary
                )
            }

            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "INTENSITY",
                    color = TextPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = "${(vibIntensity * 100).toInt()}%",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
            Slider(
                value = vibIntensity,
                onValueChange = onVibChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                colors = SliderDefaults.colors(
                    thumbColor = TextPrimary,
                    activeTrackColor = TextPrimary,
                    inactiveTrackColor = SurfaceElevated
                )
            )
        }
    }
}

@Composable
fun VibrationPatternCard(
    modifier: Modifier = Modifier,
    label: String,
    description: String,
    patternBars: List<Float>,
    accentColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceElevated),
        border = BorderStroke(1.dp, DividerColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.GraphicEq,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = label,
                    color = TextPrimary,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.5.sp
                )
            }

            // Minimalist Waveform visualizer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                patternBars.forEach { height ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(height)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (height > 0.5f) accentColor else DividerColor)
                    )
                }
            }
            Text(
                text = description,
                color = TextSecondary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}

// ─────────────────────────────────────────────
//  6. Action Buttons
// ─────────────────────────────────────────────
@Composable
fun ActionButtons(
    modifier: Modifier = Modifier,
    onButtonClick: () -> Unit,
    isServiceRunning: Boolean,
    ) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Button(
            onClick = onButtonClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isServiceRunning) Color(0xFFF87171) else AccentPrimary,
                contentColor = BackgroundDeep
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
        ) {
            Icon(
                imageVector =if (isServiceRunning) Icons.Filled.PauseCircleOutline else Icons.Filled.PlayArrow ,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = if (isServiceRunning)"STOP SESSION" else "START SESSION",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                letterSpacing = 1.sp
            )
        }

//        OutlinedButton(
//            onClick = onButtonClick,
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(56.dp),
//            shape = RoundedCornerShape(16.dp),
//            border = BorderStroke(1.dp, DividerColor),
//            colors = ButtonDefaults.outlinedButtonColors(
//                contentColor = TextPrimary,
//                containerColor = Color.Transparent
//            )
//        ) {
//            Icon(
//                imageVector = Icons.Filled.Tune,
//                contentDescription = null,
//                modifier = Modifier.size(20.dp),
//                tint = TextSecondary
//            )
//            Spacer(Modifier.width(12.dp))
//            Text(
//                text = "CUSTOMIZE WORKOUT",
//                fontWeight = FontWeight.SemiBold,
//                fontSize = 14.sp,
//                letterSpacing = 0.5.sp
//            )
//        }
    }
}

// ─────────────────────────────────────────────
//  7. Bottom Music Player Bar
// ─────────────────────────────────────────────
@Composable
fun MusicPlayerBar() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceCard),
        border = BorderStroke(1.dp, DividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(SurfaceElevated),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.MusicNote,
                        contentDescription = null,
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Column {
                    Text(
                        text = "NOW PLAYING",
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 1.sp
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Spotify or Apple Music",
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Filled.SkipPrevious,
                        contentDescription = "Previous",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(TextPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Pause,
                        contentDescription = "Pause",
                        tint = BackgroundDeep,
                        modifier = Modifier.size(24.dp)
                    )
                }
                IconButton(onClick = {}, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Filled.SkipNext,
                        contentDescription = "Next",
                        tint = TextSecondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}