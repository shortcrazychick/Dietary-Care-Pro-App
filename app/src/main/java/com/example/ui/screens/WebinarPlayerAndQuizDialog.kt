package com.example.ui.screens

import android.speech.tts.TextToSpeech
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.WebinarTraining
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.ComplianceSafeGreenBg
import com.example.ui.theme.ComplianceWarningOrange
import com.example.ui.theme.ComplianceWarningOrangeBg
import com.example.ui.theme.DietaryFlatBlackCard
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryFlatBlackSurface
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import kotlinx.coroutines.delay
import java.util.Locale

private enum class WebinarDialogMode { WATCH, QUIZ, RESULTS }

@Composable
fun WebinarPlayerAndQuizDialog(
    webinar: WebinarTraining,
    startInQuiz: Boolean = false,
    onDismiss: () -> Unit,
    onMarkWatched: (String) -> Unit,
    onQuizCompleted: (webinarId: String, scorePercent: Int, passed: Boolean) -> Unit
) {
    val context = LocalContext.current
    val slides = webinar.slides
    val questions = webinar.quizQuestions
    val hasSlides = slides.isNotEmpty()
    val hasQuiz = questions.isNotEmpty()

    var mode by remember(webinar.id, startInQuiz) {
        mutableStateOf(
            when {
                startInQuiz && (webinar.isWatched || webinar.isCompleted || !hasSlides) && hasQuiz -> WebinarDialogMode.QUIZ
                hasSlides -> WebinarDialogMode.WATCH
                hasQuiz -> WebinarDialogMode.QUIZ
                else -> WebinarDialogMode.WATCH
            }
        )
    }

    // Player state
    var slideIndex by remember(webinar.id) { mutableIntStateOf(0) }
    var visitedSlides by remember(webinar.id) {
        mutableStateOf(if (webinar.isWatched || webinar.isCompleted) slides.indices.toSet() else setOf(0))
    }
    var isPlaying by remember(webinar.id) { mutableStateOf(false) }
    var elapsedOnSlide by remember(webinar.id) { mutableFloatStateOf(0f) }
    var playbackSpeed by remember(webinar.id) { mutableFloatStateOf(1f) }
    var voiceEnabled by remember(webinar.id) { mutableStateOf(false) }
    var ttsReady by remember { mutableStateOf(false) }
    var hasTriggeredWatchedCallback by remember(webinar.id) {
        mutableStateOf(webinar.isWatched || webinar.isCompleted)
    }

    val allSlidesViewed = webinar.isWatched || webinar.isCompleted || (hasSlides && visitedSlides.size >= slides.size)

    // Quiz state
    val selectedAnswers = remember(webinar.id) { mutableStateMapOf<Int, Int>() }
    var lastScorePercent by remember(webinar.id) { mutableIntStateOf(webinar.quizScorePercent ?: 0) }
    var lastCorrectCount by remember(webinar.id) { mutableIntStateOf(0) }
    var lastPassed by remember(webinar.id) { mutableStateOf(webinar.quizPassed) }

    // Optional on-device Text-to-Speech narration (no permissions or internet needed)
    var ttsEngine by remember { mutableStateOf<TextToSpeech?>(null) }
    DisposableEffect(context) {
        var engine: TextToSpeech? = null
        engine = TextToSpeech(context) { status ->
            if (status == TextToSpeech.SUCCESS) {
                engine?.language = Locale.US
                ttsReady = true
            } else {
                ttsReady = false
            }
        }
        ttsEngine = engine
        onDispose {
            try {
                engine?.stop()
                engine?.shutdown()
            } catch (_: Exception) {
            }
            ttsEngine = null
        }
    }

    LaunchedEffect(allSlidesViewed) {
        if (allSlidesViewed && !hasTriggeredWatchedCallback) {
            hasTriggeredWatchedCallback = true
            onMarkWatched(webinar.id)
        }
    }

    LaunchedEffect(voiceEnabled, isPlaying, slideIndex, mode, ttsReady) {
        val currentText = slides.getOrNull(slideIndex)?.narration
        if (mode == WebinarDialogMode.WATCH && voiceEnabled && isPlaying && ttsReady && !currentText.isNullOrBlank()) {
            try {
                ttsEngine?.setSpeechRate(playbackSpeed)
                ttsEngine?.speak(currentText, TextToSpeech.QUEUE_FLUSH, null, "slide_$slideIndex")
            } catch (_: Exception) {
            }
        } else {
            try {
                ttsEngine?.stop()
            } catch (_: Exception) {
            }
        }
    }

    LaunchedEffect(isPlaying, slideIndex, playbackSpeed, mode) {
        if (mode != WebinarDialogMode.WATCH || !isPlaying || slides.isEmpty()) return@LaunchedEffect
        val slideDuration = slides[slideIndex].durationSeconds.coerceAtLeast(3).toFloat()
        while (isPlaying && elapsedOnSlide < slideDuration) {
            delay(100L)
            elapsedOnSlide = (elapsedOnSlide + 0.1f * playbackSpeed).coerceAtMost(slideDuration)
        }
        if (isPlaying && elapsedOnSlide >= slideDuration) {
            if (slideIndex < slides.lastIndex) {
                val nextIndex = slideIndex + 1
                slideIndex = nextIndex
                visitedSlides = visitedSlides + nextIndex
                elapsedOnSlide = 0f
            } else {
                visitedSlides = slides.indices.toSet()
                isPlaying = false
                if (!hasTriggeredWatchedCallback) {
                    hasTriggeredWatchedCallback = true
                    onMarkWatched(webinar.id)
                }
            }
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 680.dp)
                .heightIn(max = 760.dp)
                .border(1.dp, CarbonSteelBorder, RoundedCornerShape(20.dp))
                .testTag("webinar_player_dialog"),
            shape = RoundedCornerShape(20.dp),
            color = DietaryFlatBlackSurface
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DietaryFlatBlackCard)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(DietaryTealPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (mode == WebinarDialogMode.WATCH) Icons.Default.School else Icons.Default.Quiz,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = webinar.category.uppercase(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietaryTealAccent
                        )
                        Text(
                            text = webinar.title,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 2
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("webinar_dialog_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close webinar",
                            tint = Color.White
                        )
                    }
                }

                // Scrollable body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (mode) {
                        WebinarDialogMode.WATCH -> {
                            val currentSlide = slides.getOrNull(slideIndex)
                            if (currentSlide == null) {
                                Text(
                                    text = webinar.description,
                                    fontSize = 13.sp,
                                    color = Color.White
                                )
                            } else {
                                val overallProgress = ((slideIndex + (elapsedOnSlide / currentSlide.durationSeconds.coerceAtLeast(1))) / slides.size.toFloat())
                                    .coerceIn(0f, 1f)

                                // Simulated video stage presentation frame
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = DietaryFlatBlackCard),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, DietaryTealAccent.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        DietaryTealPrimary.copy(alpha = 0.35f),
                                                        DietaryFlatBlackCard
                                                    )
                                                )
                                            )
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .background(DietaryTealPrimary, RoundedCornerShape(6.dp))
                                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                                            ) {
                                                Text(
                                                    text = "SLIDE ${slideIndex + 1} OF ${slides.size}",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color.White
                                                )
                                            }
                                            Text(
                                                text = if (allSlidesViewed) "✓ Viewed" else "${visitedSlides.size}/${slides.size} viewed",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (allSlidesViewed) ComplianceSafeGreen else DietaryTealAccent
                                            )
                                        }

                                        AnimatedContent(
                                            targetState = slideIndex,
                                            label = "webinar_slide"
                                        ) { idx ->
                                            val s = slides[idx]
                                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Text(
                                                    text = s.title,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DietarySalmonPink
                                                )
                                                s.keyPoints.forEach { pt ->
                                                    Row(
                                                        verticalAlignment = Alignment.Top,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .padding(top = 6.dp)
                                                                .size(6.dp)
                                                                .clip(CircleShape)
                                                                .background(DietaryTealAccent)
                                                        )
                                                        Text(
                                                            text = pt,
                                                            fontSize = 13.sp,
                                                            color = Color.White,
                                                            lineHeight = 18.sp
                                                        )
                                                    }
                                                }
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        LinearProgressIndicator(
                                            progress = { overallProgress },
                                            color = DietaryTealAccent,
                                            trackColor = Color.White.copy(alpha = 0.2f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                        )

                                        // Playback controls
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            IconButton(
                                                onClick = {
                                                    if (slideIndex > 0) {
                                                        slideIndex -= 1
                                                        visitedSlides = visitedSlides + slideIndex
                                                        elapsedOnSlide = 0f
                                                    }
                                                },
                                                enabled = slideIndex > 0,
                                                modifier = Modifier.testTag("webinar_prev_slide_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = "Previous slide",
                                                    tint = if (slideIndex > 0) Color.White else Color.Gray
                                                )
                                            }

                                            Button(
                                                onClick = {
                                                    if (!isPlaying && slideIndex == slides.lastIndex && elapsedOnSlide >= currentSlide.durationSeconds) {
                                                        slideIndex = 0
                                                        elapsedOnSlide = 0f
                                                    }
                                                    isPlaying = !isPlaying
                                                },
                                                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                                                shape = RoundedCornerShape(24.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("webinar_play_pause_btn")
                                            ) {
                                                Icon(
                                                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                    contentDescription = if (isPlaying) "Pause webinar" else "Play webinar",
                                                    tint = Color.White
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isPlaying) "Pause" else if (slideIndex == 0 && elapsedOnSlide == 0f) "Watch" else "Resume",
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            IconButton(
                                                onClick = {
                                                    if (slideIndex < slides.lastIndex) {
                                                        slideIndex += 1
                                                        visitedSlides = visitedSlides + slideIndex
                                                        elapsedOnSlide = 0f
                                                    } else {
                                                        visitedSlides = slides.indices.toSet()
                                                        isPlaying = false
                                                    }
                                                },
                                                modifier = Modifier.testTag("webinar_next_slide_btn")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                                    contentDescription = "Next slide",
                                                    tint = Color.White
                                                )
                                            }
                                        }

                                        // Secondary controls: Speed & Voice Narration
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            TextButton(
                                                onClick = {
                                                    playbackSpeed = when (playbackSpeed) {
                                                        1f -> 1.5f
                                                        1.5f -> 2f
                                                        else -> 1f
                                                    }
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text(
                                                    text = "Speed: ${if (playbackSpeed == 1.5f) "1.5x" else "${playbackSpeed.toInt()}x"}",
                                                    color = DietaryTealAccent,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            TextButton(
                                                onClick = { voiceEnabled = !voiceEnabled },
                                                enabled = ttsReady,
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("webinar_voice_toggle_btn")
                                            ) {
                                                Icon(
                                                    imageVector = if (voiceEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeOff,
                                                    contentDescription = if (voiceEnabled) "Mute narration" else "Read narration aloud",
                                                    tint = if (voiceEnabled) DietaryTealAccent else DietaryOnFlatBlackMuted,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (voiceEnabled) "Audio On" else "Audio Off",
                                                    color = if (voiceEnabled) DietaryTealAccent else DietaryOnFlatBlackMuted,
                                                    fontSize = 12.sp
                                                )
                                            }
                                        }
                                    }
                                }

                                // Closed-caption narration box
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DietaryFlatBlackElevated),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Text(
                                            text = "Presenter Narration (Closed Captions)",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = DietaryTealAccent
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = currentSlide.narration,
                                            fontSize = 12.sp,
                                            color = Color.White,
                                            lineHeight = 18.sp
                                        )
                                    }
                                }

                                // Key tip box
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(ComplianceWarningOrangeBg.copy(alpha = 0.2f), RoundedCornerShape(10.dp))
                                        .border(1.dp, ComplianceWarningOrange.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lightbulb,
                                        contentDescription = null,
                                        tint = ComplianceWarningOrange,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = currentSlide.calloutTip,
                                        fontSize = 12.sp,
                                        color = Color.White,
                                        lineHeight = 16.sp
                                    )
                                }

                                // Chapter quick jump indicators
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    slides.indices.forEach { idx ->
                                        val isCurrent = idx == slideIndex
                                        val isSeen = idx in visitedSlides || webinar.isWatched || webinar.isCompleted
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(
                                                    when {
                                                        isCurrent -> DietarySalmonPink
                                                        isSeen -> ComplianceSafeGreen
                                                        else -> Color.White.copy(alpha = 0.25f)
                                                    }
                                                )
                                                .clickable {
                                                    slideIndex = idx
                                                    visitedSlides = visitedSlides + idx
                                                    elapsedOnSlide = 0f
                                                }
                                        )
                                    }
                                }

                                // Certificate notice if already completed
                                if (webinar.isCompleted && webinar.certificateNumber != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(ComplianceSafeGreenBg, RoundedCornerShape(10.dp))
                                            .padding(10.dp)
                                    ) {
                                        Text(
                                            text = "Completed${webinar.quizScorePercent?.let { " • Quiz Score: $it%" } ?: ""} • Cert #${webinar.certificateNumber}",
                                            fontSize = 11.sp,
                                            color = ComplianceSafeGreen,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }

                        WebinarDialogMode.QUIZ -> {
                            Text(
                                text = "Knowledge Check Quiz (${questions.size} Questions)",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = DietarySalmonPink
                            )
                            Text(
                                text = "Select the best answer for each question. Score 70% or higher to earn your completion certificate and ${webinar.ceuCredits} CEU credits.",
                                fontSize = 12.sp,
                                color = DietaryOnFlatBlackMuted
                            )

                            questions.forEachIndexed { qIdx, q ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DietaryFlatBlackCard),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, CarbonSteelBorder.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${qIdx + 1}. ${q.question}",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            lineHeight = 18.sp
                                        )
                                        q.options.forEachIndexed { optIdx, optionText ->
                                            val isSelected = selectedAnswers[qIdx] == optIdx
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .heightIn(min = 48.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(
                                                        if (isSelected) DietaryTealPrimary.copy(alpha = 0.35f)
                                                        else DietaryFlatBlackElevated
                                                    )
                                                    .border(
                                                        width = if (isSelected) 1.5.dp else 0.5.dp,
                                                        color = if (isSelected) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.4f),
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable { selectedAnswers[qIdx] = optIdx }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .testTag("quiz_q${qIdx}_opt${optIdx}"),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                RadioButton(
                                                    selected = isSelected,
                                                    onClick = { selectedAnswers[qIdx] = optIdx }
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = optionText,
                                                    fontSize = 12.sp,
                                                    color = Color.White,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        WebinarDialogMode.RESULTS -> {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (lastPassed) ComplianceSafeGreenBg else ComplianceAlertRedBg
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (lastPassed) Icons.Default.Verified else Icons.Default.Replay,
                                        contentDescription = null,
                                        tint = if (lastPassed) ComplianceSafeGreen else ComplianceAlertRed,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Text(
                                        text = if (lastPassed) "Quiz Passed! ($lastScorePercent%)" else "Review & Retake ($lastScorePercent%)",
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (lastPassed) ComplianceSafeGreen else ComplianceAlertRed
                                    )
                                    Text(
                                        text = "You answered $lastCorrectCount of ${questions.size} correctly." +
                                            if (lastPassed) " Your webinar is now marked complete with ${webinar.ceuCredits} CEUs."
                                            else " Review the explanations below and score at least 70% to pass.",
                                        fontSize = 12.sp,
                                        color = if (lastPassed) ComplianceSafeGreen else ComplianceAlertRed
                                    )
                                }
                            }

                            questions.forEachIndexed { qIdx, q ->
                                val picked = selectedAnswers[qIdx]
                                val correct = picked == q.correctIndex
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = DietaryFlatBlackCard),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(
                                            1.dp,
                                            if (correct) ComplianceSafeGreen.copy(alpha = 0.6f) else ComplianceAlertRed.copy(alpha = 0.6f),
                                            RoundedCornerShape(10.dp)
                                        )
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = "${if (correct) "✓" else "✗"} ${qIdx + 1}. ${q.question}",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (correct) ComplianceSafeGreen else ComplianceAlertRed
                                        )
                                        Text(
                                            text = "Correct Answer: ${q.options[q.correctIndex]}",
                                            fontSize = 11.sp,
                                            color = DietaryTealAccent,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = q.explanation,
                                            fontSize = 11.sp,
                                            color = DietaryOnFlatBlackMuted,
                                            lineHeight = 15.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = CarbonSteelBorder.copy(alpha = 0.5f))

                // Footer action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DietaryFlatBlackCard)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    when (mode) {
                        WebinarDialogMode.WATCH -> {
                            OutlinedButton(
                                onClick = onDismiss,
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Close", color = Color.White)
                            }
                            if (hasQuiz) {
                                Button(
                                    onClick = {
                                        isPlaying = false
                                        mode = WebinarDialogMode.QUIZ
                                    },
                                    enabled = allSlidesViewed,
                                    colors = ButtonDefaults.buttonColors(containerColor = DietarySalmonPink),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("webinar_take_quiz_btn")
                                ) {
                                    Icon(
                                        imageVector = if (allSlidesViewed) Icons.Default.Quiz else Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (allSlidesViewed) "Take Quiz (${questions.size} Qs)" else "Finish Slides to Unlock Quiz",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        WebinarDialogMode.QUIZ -> {
                            OutlinedButton(
                                onClick = { mode = WebinarDialogMode.WATCH },
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text("Back to Slides", color = Color.White)
                            }
                            val allAnswered = questions.indices.all { selectedAnswers.containsKey(it) }
                            Button(
                                onClick = {
                                    val correct = questions.indices.count { selectedAnswers[it] == questions[it].correctIndex }
                                    val percent = if (questions.isNotEmpty()) (correct * 100) / questions.size else 0
                                    val passed = percent >= 70
                                    lastCorrectCount = correct
                                    lastScorePercent = percent
                                    lastPassed = passed
                                    onQuizCompleted(webinar.id, percent, passed)
                                    mode = WebinarDialogMode.RESULTS
                                },
                                enabled = allAnswered,
                                colors = ButtonDefaults.buttonColors(containerColor = ComplianceSafeGreen),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("webinar_submit_quiz_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (allAnswered) "Submit Quiz" else "Answer ${questions.size - selectedAnswers.size} More",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        WebinarDialogMode.RESULTS -> {
                            OutlinedButton(
                                onClick = {
                                    selectedAnswers.clear()
                                    mode = WebinarDialogMode.QUIZ
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("webinar_retake_quiz_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Retake", color = Color.White)
                            }
                            Button(
                                onClick = {
                                    if (lastPassed) {
                                        onDismiss()
                                    } else {
                                        slideIndex = 0
                                        elapsedOnSlide = 0f
                                        mode = WebinarDialogMode.WATCH
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (lastPassed) ComplianceSafeGreen else DietaryTealPrimary
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("webinar_results_done_btn")
                            ) {
                                Text(
                                    text = if (lastPassed) "Done & View Certificate" else "Rewatch Webinar",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
