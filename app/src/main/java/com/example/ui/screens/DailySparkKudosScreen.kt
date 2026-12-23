package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyFunFact
import com.example.data.model.DailyFunFactRepository
import com.example.data.model.DailyInspirationRepository
import com.example.data.model.DailyQuote
import com.example.data.model.KudoBadgeType
import com.example.data.model.ModernPattern
import com.example.data.model.TeamKudo
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.DietaryFoodThemeBanner
import com.example.ui.components.DietarySectionTitle
import com.example.ui.components.TealHighlightPill
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.ComplianceSafeGreen
import com.example.ui.theme.DietaryFlatBlackBg
import com.example.ui.theme.DietaryFlatBlackElevated
import com.example.ui.theme.DietaryNavySecondary
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietarySalmonPinkContainer
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.DietaryTealPrimary
import com.example.ui.theme.TranslucentTealBlue
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.sin

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailySparkKudosScreen(
    currentUser: UserAccount?,
    allUsers: List<UserAccount>,
    kudosList: List<TeamKudo>,
    selectedPattern: ModernPattern = ModernPattern.PLAID,
    onSelectPattern: (ModernPattern) -> Unit = {},
    onAddKudo: (recipientId: String?, recipientName: String, badge: KudoBadgeType, message: String, isPinned: Boolean) -> Unit,
    onReactKudo: (Long, String) -> Unit,
    onTogglePinKudo: (Long) -> Unit,
    onDeleteKudo: (Long) -> Unit = {},
    onShowFeedback: (String) -> Unit
) {
    // Current daily quote & fun fact — rotate automatically each calendar day
    val todayDayKey = remember {
        val cal = Calendar.getInstance()
        cal.get(Calendar.YEAR) * 400 + cal.get(Calendar.DAY_OF_YEAR)
    }
    var quoteIndex by remember(todayDayKey) {
        mutableIntStateOf(DailyInspirationRepository.getTodayQuoteIndex())
    }
    val quotes = DailyInspirationRepository.quotes
    val currentQuote = quotes[quoteIndex % quotes.size]

    var funFactIndex by remember(todayDayKey) {
        mutableIntStateOf(DailyFunFactRepository.getTodayFunFactIndex())
    }
    val funFacts = DailyFunFactRepository.funFacts
    val currentFunFact = funFacts[funFactIndex % funFacts.size]

    var selectedFilter by remember { mutableStateOf("All") }
    var showAddKudoDialog by remember { mutableStateOf(false) }
    var kudoPendingDelete by remember { mutableStateOf<TeamKudo?>(null) }

    val isManager = currentUser?.role == UserRole.MANAGER

    val filteredKudos = when (selectedFilter) {
        "Spotlights" -> kudosList.filter { it.isPinnedByManager }
        "Top Loved" -> kudosList.sortedByDescending { it.reactionHearts + it.reactionClaps + it.reactionFires }
        else -> kudosList
    }

    Box(modifier = Modifier.fillMaxSize().testTag("daily_spark_kudos_screen")) {
        // Modern Patterned Background Canvas
        ModernPatternCanvas(
            pattern = selectedPattern,
            modifier = Modifier.fillMaxSize()
        )

        // Main Scrollable Content
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Background Changer Bar
            item {
                PatternSelectorRow(
                    selectedPattern = selectedPattern,
                    onSelectPattern = onSelectPattern
                )
            }

            // Therapeutic Nutrition & Culinary Theme Showcase Image
            item {
                DietaryFoodThemeBanner(
                    imageRes = R.drawable.img_dietary_puree_bowl,
                    imageDescription = "Pureed butternut squash soup and berry yogurt parfait for IDDSI therapeutic diets",
                    eyebrow = "MINDFUL NOURISHMENT • IDDSI CRAFT",
                    title = "Celebrating Culinary Care",
                    subtitle = "Every tray serves comfort, dignity, and clinical recovery to our residents.",
                    heightDp = 112
                )
            }

            // Daily Inspirational Strong Quote Card
            item {
                DailyInspirationalQuoteCard(
                    quote = currentQuote,
                    onNextQuote = {
                        quoteIndex = (quoteIndex + 1) % quotes.size
                        onShowFeedback("Refreshed with another inspiration quote! ✨")
                    },
                    onShareQuote = {
                        onShowFeedback("Quote copied! Share this inspiration with your dietary crew.")
                    }
                )
            }

            // Daily Fun Fact Card
            item {
                DailyFunFactCard(
                    funFact = currentFunFact,
                    onNextFact = {
                        funFactIndex = (funFactIndex + 1) % funFacts.size
                        onShowFeedback("Loaded another daily fun fact!")
                    },
                    onShareFact = {
                        onShowFeedback("Fun fact copied! Share it with your team on break.")
                    }
                )
            }

            // Kudos Section Header & Controls
            item {
                KudosHeaderSection(
                    kudosCount = kudosList.size,
                    selectedFilter = selectedFilter,
                    onSelectFilter = { selectedFilter = it },
                    onOpenAddDialog = { showAddKudoDialog = true }
                )
            }

            // Kudos List
            if (filteredKudos.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(if (selectedFilter == "Spotlights") "📌" else "🎉", fontSize = 36.sp)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                if (selectedFilter == "Spotlights") "No manager spotlight comments yet" else "No comments yet",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                if (selectedFilter == "Spotlights") {
                                    "Managers can pin kudos shout-outs to highlight them in Spotlights."
                                } else {
                                    "Tap the + circle button to post a kudos shout-out for a teammate or shift topic."
                                },
                                fontSize = 12.sp,
                                color = Color.Gray,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(filteredKudos, key = { it.id }) { kudo ->
                    KudoItemCard(
                        kudo = kudo,
                        isManager = isManager,
                        onReact = { type -> onReactKudo(kudo.id, type) },
                        onTogglePin = { onTogglePinKudo(kudo.id) },
                        onDelete = { kudoPendingDelete = kudo }
                    )
                }
            }
        }

        // Circular Plus Floating Action Button to Add Kudos Comment
        FloatingActionButton(
            onClick = { showAddKudoDialog = true },
            shape = CircleShape,
            containerColor = DietaryTealPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 16.dp, bottom = 16.dp)
                .size(56.dp)
                .testTag("give_kudos_fab")
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add Kudos Comment",
                modifier = Modifier.size(28.dp)
            )
        }
    }

    // Give Shout-out / Kudos Dialog
    if (showAddKudoDialog) {
        GiveKudoDialog(
            currentUser = currentUser,
            allUsers = allUsers,
            isManager = isManager,
            onDismiss = { showAddKudoDialog = false },
            onSubmit = { recipientId, recipientName, badge, message, isPinned ->
                onAddKudo(recipientId, recipientName, badge, message, isPinned)
                showAddKudoDialog = false
            }
        )
    }

    kudoPendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { kudoPendingDelete = null },
            title = { Text("Remove Kudo Comment?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Remove shout-out from ${target.senderName} to ${target.recipientName}?\n\n\"${target.messageText}\"",
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKudo(target.id)
                        kudoPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    modifier = Modifier.testTag("confirm_delete_kudo_btn")
                ) {
                    Text("Remove Comment", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { kudoPendingDelete = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}

// ---------------------------------------------------------------------------
// Modern Pattern Canvas Backgrounds (Plaid, Gingham, Confetti, etc.)
// ---------------------------------------------------------------------------

@Composable
fun ModernPatternCanvas(
    pattern: ModernPattern,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        when (pattern) {
            ModernPattern.PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFF1DBAD3),
                accentWarp = Color(0xFF28D2E8),
                primaryWeft = Color(0xFFFF7588),
                accentWeft = Color(0xFFFF9AA8),
                sparkleColor = Color(0xFF1DBAD3)
            )
            ModernPattern.CRIMSON_PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFFDC2626),
                accentWarp = Color(0xFFFCA5A5),
                primaryWeft = Color(0xFF64748B),
                accentWeft = Color(0xFFF8FAFC),
                sparkleColor = Color(0xFFEF4444)
            )
            ModernPattern.FOREST_PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFF059669),
                accentWarp = Color(0xFFFBBF24),
                primaryWeft = Color(0xFF1E3A8A),
                accentWeft = Color(0xFF34D399),
                sparkleColor = Color(0xFFFBBF24)
            )
            ModernPattern.NAVY_PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFF2563EB),
                accentWarp = Color(0xFF93C5FD),
                primaryWeft = Color(0xFF475569),
                accentWeft = Color(0xFFE2E8F0),
                sparkleColor = Color(0xFF60A5FA)
            )
            ModernPattern.SUNSET_PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFFEA580C),
                accentWarp = Color(0xFFFCD34D),
                primaryWeft = Color(0xFFBE185D),
                accentWeft = Color(0xFFFDA4AF),
                sparkleColor = Color(0xFFF59E0B)
            )
            ModernPattern.LAVENDER_PLAID -> drawTartanPlaidPattern(
                primaryWarp = Color(0xFF7C3AED),
                accentWarp = Color(0xFFD8B4FE),
                primaryWeft = Color(0xFF475569),
                accentWeft = Color(0xFFF472B6),
                sparkleColor = Color(0xFFC084FC)
            )
            ModernPattern.GINGHAM -> drawGinghamPattern()
            ModernPattern.CONFETTI -> drawConfettiPattern()
            ModernPattern.HONEYCOMB -> drawHoneycombPattern()
            ModernPattern.WAVES -> drawWavesPattern()
            ModernPattern.CHEVRONS -> drawChevronsPattern()
            ModernPattern.TERRAZZO -> drawTerrazzoPattern()
        }
    }
}

private fun DrawScope.drawTartanPlaidPattern(
    primaryWarp: Color,
    accentWarp: Color,
    primaryWeft: Color,
    accentWeft: Color,
    sparkleColor: Color
) {
    // Soft White-Blended Gray-Teal Base with Tartan Plaid Weave
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))

    val step = 72.dp.toPx()
    val bandWidth = 28.dp.toPx()
    val secondaryOffset = 46.dp.toPx()
    val secondaryBand = 10.dp.toPx()
    val thinLine = 2.5.dp.toPx()

    // 1. Vertical Warp Bands + Center Pin-stripe + Overcheck Strip
    var x = 0f
    while (x < size.width + step) {
        drawRect(
            color = primaryWarp.copy(alpha = 0.16f),
            topLeft = Offset(x, 0f),
            size = Size(bandWidth, size.height)
        )
        drawRect(
            color = accentWarp.copy(alpha = 0.30f),
            topLeft = Offset(x + (bandWidth - thinLine) / 2f, 0f),
            size = Size(thinLine, size.height)
        )
        drawRect(
            color = primaryWeft.copy(alpha = 0.08f),
            topLeft = Offset(x + secondaryOffset, 0f),
            size = Size(secondaryBand, size.height)
        )
        x += step
    }

    // 2. Horizontal Weft Bands + Center Pin-stripe + Overcheck Strip
    var y = 0f
    while (y < size.height + step) {
        drawRect(
            color = primaryWeft.copy(alpha = 0.14f),
            topLeft = Offset(0f, y),
            size = Size(size.width, bandWidth)
        )
        drawRect(
            color = accentWeft.copy(alpha = 0.28f),
            topLeft = Offset(0f, y + (bandWidth - thinLine) / 2f),
            size = Size(size.width, thinLine)
        )
        drawRect(
            color = primaryWarp.copy(alpha = 0.08f),
            topLeft = Offset(0f, y + secondaryOffset),
            size = Size(size.width, secondaryBand)
        )
        y += step
    }

    // 3. Woven Intersection Squares & Center Pin Sparkles
    x = 0f
    while (x < size.width + step) {
        y = 0f
        while (y < size.height + step) {
            drawRect(
                color = sparkleColor.copy(alpha = 0.10f),
                topLeft = Offset(x, y),
                size = Size(bandWidth, bandWidth)
            )
            drawCircle(
                color = accentWarp.copy(alpha = 0.26f),
                radius = 3.5.dp.toPx(),
                center = Offset(x + bandWidth / 2f, y + bandWidth / 2f)
            )
            y += step
        }
        x += step
    }
}

private fun DrawScope.drawGinghamPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val checkSize = 36.dp.toPx()
    var col = 0
    var x = 0f
    while (x < size.width) {
        var row = 0
        var y = 0f
        while (y < size.height) {
            val alpha = when {
                col % 2 == 0 && row % 2 == 0 -> 0.18f
                col % 2 == 0 || row % 2 == 0 -> 0.09f
                else -> 0.02f
            }
            drawRect(
                color = Color(0xFF1DBAD3).copy(alpha = alpha),
                topLeft = Offset(x, y),
                size = Size(checkSize, checkSize)
            )
            y += checkSize
            row++
        }
        x += checkSize
        col++
    }
}

private fun DrawScope.drawConfettiPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val colors = listOf(
        Color(0xFFFBBF24).copy(alpha = 0.28f), // gold
        Color(0xFF1DBAD3).copy(alpha = 0.28f), // teal blue
        Color(0xFFFF7588).copy(alpha = 0.28f), // salmon pink
        Color(0xFF34D399).copy(alpha = 0.24f)  // mint
    )
    val spacing = 50.dp.toPx()
    var x = 20f
    var i = 0
    while (x < size.width) {
        var y = 20f
        while (y < size.height) {
            val color = colors[i % colors.size]
            if (i % 3 == 0) {
                drawCircle(color = color, radius = 6.dp.toPx(), center = Offset(x, y))
            } else if (i % 3 == 1) {
                val d = 6.dp.toPx()
                val path = Path().apply {
                    moveTo(x, y - d)
                    lineTo(x + d, y)
                    lineTo(x, y + d)
                    lineTo(x - d, y)
                    close()
                }
                drawPath(path, color = color)
            } else {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x - 8.dp.toPx(), y - 3.dp.toPx()),
                    size = Size(16.dp.toPx(), 6.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
            }
            y += spacing + (if (i % 2 == 0) 10f else -10f)
            i++
        }
        x += spacing
    }
}

private fun DrawScope.drawHoneycombPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val r = 26.dp.toPx()
    val dx = r * 1.5f
    val dy = r * 1.732f
    var x = 0f
    var col = 0
    while (x < size.width + r) {
        var y = if (col % 2 == 0) 0f else dy / 2
        while (y < size.height + r) {
            val path = Path()
            for (k in 0..5) {
                val angle = Math.toRadians((60 * k).toDouble())
                val px = x + (r * Math.cos(angle)).toFloat()
                val py = y + (r * Math.sin(angle)).toFloat()
                if (k == 0) path.moveTo(px, py) else path.lineTo(px, py)
            }
            path.close()
            drawPath(
                path = path,
                color = Color(0xFF1DBAD3).copy(alpha = 0.16f),
                style = Stroke(width = 1.8.dp.toPx())
            )
            y += dy
        }
        x += dx
        col++
    }
}

private fun DrawScope.drawWavesPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val waveSpacing = 36.dp.toPx()
    var y = 20f
    var waveIdx = 0
    while (y < size.height) {
        val path = Path()
        path.moveTo(0f, y)
        var px = 0f
        while (px <= size.width) {
            val py = y + sin((px / 40.dp.toPx()) + waveIdx).toFloat() * 10.dp.toPx()
            path.lineTo(px, py)
            px += 10f
        }
        drawPath(
            path = path,
            color = if (waveIdx % 2 == 0) Color(0xFF1DBAD3).copy(alpha = 0.22f) else Color(0xFFFF7588).copy(alpha = 0.14f),
            style = Stroke(width = 2.5.dp.toPx())
        )
        y += waveSpacing
        waveIdx++
    }
}

private fun DrawScope.drawChevronsPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val w = 48.dp.toPx()
    val h = 18.dp.toPx()
    var y = 0f
    var row = 0
    while (y < size.height + h) {
        var x = 0f
        while (x < size.width + w) {
            val path = Path().apply {
                moveTo(x, y + h)
                lineTo(x + w / 2, y)
                lineTo(x + w, y + h)
            }
            drawPath(
                path = path,
                color = if (row % 2 == 0) Color(0xFFFF7588).copy(alpha = 0.18f) else Color(0xFF1DBAD3).copy(alpha = 0.14f),
                style = Stroke(width = 2.dp.toPx())
            )
            x += w
        }
        y += h * 1.5f
        row++
    }
}

private fun DrawScope.drawTerrazzoPattern() {
    drawRect(color = DietaryFlatBlackBg)
    drawRect(color = Color.White.copy(alpha = 0.14f))
    val colors = listOf(
        Color(0xFFFF7588).copy(alpha = 0.24f), // salmon pink
        Color(0xFF334155).copy(alpha = 0.35f), // steel
        Color(0xFF1DBAD3).copy(alpha = 0.24f), // teal blue
        Color(0xFFFBBF24).copy(alpha = 0.22f)  // warm gold
    )
    var x = 16f
    var i = 0
    while (x < size.width) {
        var y = 16f
        while (y < size.height) {
            val color = colors[i % colors.size]
            drawRoundRect(
                color = color,
                topLeft = Offset(x, y),
                size = Size(18.dp.toPx(), 8.dp.toPx()),
                cornerRadius = CornerRadius(4.dp.toPx())
            )
            y += 44.dp.toPx() + (if (i % 2 == 0) 8f else -8f)
            i++
        }
        x += 44.dp.toPx()
    }
}

// ---------------------------------------------------------------------------
// Pattern Selector Chips Row
// ---------------------------------------------------------------------------

@Composable
fun PatternSelectorRow(
    selectedPattern: ModernPattern,
    onSelectPattern: (ModernPattern) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth().testTag("pattern_selector_card")
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(selectedPattern.emoji, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Background Changer",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = selectedPattern.displayName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Choose any plaid or pattern background for your account.",
                fontSize = 11.sp,
                color = DietaryOnFlatBlackMuted
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ModernPattern.values()) { pattern ->
                    val isSelected = pattern == selectedPattern
                    TealHighlightPill(
                        label = "${pattern.emoji} " + pattern.displayName
                            .replace("Kitchen ", "")
                            .replace("Teamwork ", ""),
                        isSelected = isSelected,
                        onClick = { onSelectPattern(pattern) },
                        modifier = Modifier.testTag("pattern_chip_${pattern.name.lowercase()}")
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Daily Inspirational Strong Quote Card
// ---------------------------------------------------------------------------

@Composable
fun DailyInspirationalQuoteCard(
    quote: DailyQuote,
    onNextQuote: () -> Unit,
    onShareQuote: () -> Unit
) {
    val todayDateStr = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DietarySalmonPink.copy(alpha = 0.35f), RoundedCornerShape(20.dp))
            .testTag("daily_inspirational_quote_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            // Top Badge & Shuffle Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(DietarySalmonPinkContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = DietarySalmonPink,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        DietarySectionTitle(
                            text = "TODAY'S DAILY SPARK",
                            fontSize = 13.sp
                        )
                        Text(
                            text = todayDateStr,
                            fontSize = 11.sp,
                            color = DietaryOnFlatBlackMuted
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onNextQuote,
                        modifier = Modifier.testTag("next_quote_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Next Inspirational Quote",
                            tint = DietaryTealPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareQuote,
                        modifier = Modifier.testTag("share_quote_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Quote",
                            tint = Color.Gray,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Quote Box
            Row(verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.FormatQuote,
                    contentDescription = null,
                    tint = DietaryNavySecondary.copy(alpha = 0.4f),
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "\"${quote.quoteText}\"",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontStyle = FontStyle.Italic,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "— ${quote.author}",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietaryTealPrimary
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "• ${quote.roleOrContext}",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Daily Affirmation Footer Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = DietaryNavySecondary.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("💡", fontSize = 14.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = quote.dailyAffirmation,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Daily Fun Fact Card Component
// ---------------------------------------------------------------------------

@Composable
fun DailyFunFactCard(
    funFact: DailyFunFact,
    onNextFact: () -> Unit,
    onShareFact: () -> Unit
) {
    val todayDateStr = remember {
        SimpleDateFormat("MMM d", Locale.getDefault()).format(Date())
    }

    ElevatedCard(
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, DietaryTealAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
            .testTag("daily_fun_fact_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(TranslucentTealBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(funFact.emoji, fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        DietarySectionTitle(
                            text = "DAILY FUN FACT",
                            fontSize = 13.sp
                        )
                        Text(
                            text = "${funFact.category} • $todayDateStr",
                            fontSize = 11.sp,
                            color = DietaryTealAccent
                        )
                    }
                }

                Row {
                    IconButton(
                        onClick = onNextFact,
                        modifier = Modifier.testTag("next_fun_fact_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Next Daily Fun Fact",
                            tint = DietaryTealAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(
                        onClick = onShareFact,
                        modifier = Modifier.testTag("share_fun_fact_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share Daily Fun Fact",
                            tint = Color.Gray,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = TranslucentTealBlue.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Text(
                    text = funFact.factText,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Kudos Header Section & Filters
// ---------------------------------------------------------------------------

@Composable
fun KudosHeaderSection(
    kudosCount: Int,
    selectedFilter: String,
    onSelectFilter: (String) -> Unit,
    onOpenAddDialog: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth().testTag("kudos_header_card")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("👏", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        DietarySectionTitle(
                            text = "Team Shout-Outs & Kudos",
                            fontSize = 16.sp
                        )
                    }
                    Text(
                        "$kudosCount peer appreciations & shift celebrations",
                        fontSize = 11.sp,
                        color = DietaryOnFlatBlackMuted
                    )
                }

                Surface(
                    onClick = onOpenAddDialog,
                    shape = CircleShape,
                    color = DietaryTealPrimary,
                    contentColor = Color.White,
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("give_shoutout_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Add Kudos Comment",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filter Tabs (All, Spotlights, Top Loved)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Spotlights", "Top Loved").forEach { filter ->
                    val isSelected = filter == selectedFilter
                    TealHighlightPill(
                        label = when (filter) {
                            "Spotlights" -> "📌 Spotlights"
                            "Top Loved" -> "🔥 Top Loved"
                            else -> "All Kudos"
                        },
                        isSelected = isSelected,
                        onClick = { onSelectFilter(filter) },
                        modifier = Modifier.testTag("filter_${filter.lowercase().replace(" ", "_")}")
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Kudo Card Component
// ---------------------------------------------------------------------------

@Composable
fun KudoItemCard(
    kudo: TeamKudo,
    isManager: Boolean,
    onReact: (String) -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit = {}
) {
    val badge = kudo.badgeType
    val timeAgoStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(kudo.timestamp))

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f)
        ),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("kudo_card_${kudo.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Manager Spotlight Banner if pinned
            if (kudo.isPinnedByManager) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DietarySalmonPinkContainer, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("📌", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "MANAGER SPOTLIGHT OF THE WEEK",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = DietarySalmonPink
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
            }

            // Sender and Recipient Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(Color(badge.hexColor).copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(badge.emoji, fontSize = 18.sp)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = kudo.senderName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "(${kudo.senderRole})",
                                fontSize = 10.sp,
                                color = Color.Gray
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("to ", fontSize = 11.sp, color = Color.Gray)
                            Text(
                                text = kudo.recipientName,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DietaryTealPrimary
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(timeAgoStr, fontSize = 10.sp, color = Color.Gray)
                    if (isManager) {
                        IconButton(
                            onClick = onTogglePin,
                            modifier = Modifier.testTag("pin_kudo_${kudo.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PushPin,
                                contentDescription = "Pin Spotlight",
                                tint = if (kudo.isPinnedByManager) Color(0xFFD97706) else Color.LightGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.testTag("delete_kudo_${kudo.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Remove Kudo Comment",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // Badge Pill
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .background(
                        color = Color(badge.hexColor).copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(badge.emoji, fontSize = 10.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = badge.title,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(badge.hexColor)
                    )
                }
            }

            // Message text
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = kudo.messageText,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            // Reactions Bar
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReactionChip(
                    emoji = "❤️",
                    count = kudo.reactionHearts,
                    onClick = { onReact("heart") },
                    testTag = "react_heart_${kudo.id}"
                )
                ReactionChip(
                    emoji = "👏",
                    count = kudo.reactionClaps,
                    onClick = { onReact("clap") },
                    testTag = "react_clap_${kudo.id}"
                )
                ReactionChip(
                    emoji = "🔥",
                    count = kudo.reactionFires,
                    onClick = { onReact("fire") },
                    testTag = "react_fire_${kudo.id}"
                )
                ReactionChip(
                    emoji = "⭐",
                    count = kudo.reactionStars,
                    onClick = { onReact("star") },
                    testTag = "react_star_${kudo.id}"
                )
            }
        }
    }
}

@Composable
fun ReactionChip(
    emoji: String,
    count: Int,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = Modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(emoji, fontSize = 12.sp)
            if (count > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = count.toString(),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Give Kudo Dialog
// ---------------------------------------------------------------------------

@Composable
fun GiveKudoDialog(
    currentUser: UserAccount?,
    allUsers: List<UserAccount>,
    isManager: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (recipientId: String?, recipientName: String, badge: KudoBadgeType, message: String, isPinned: Boolean) -> Unit
) {
    var topicOrEmployeeInput by remember { mutableStateOf("") }
    var selectedBadge by remember { mutableStateOf(KudoBadgeType.ROCKSTAR_SERVICE) }
    var messageText by remember { mutableStateOf("") }
    var isPinned by remember { mutableStateOf(false) }

    val maxChars = 350

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(DietaryTealPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Kudos Shout-Out", fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // BOX 1: Instructions & Text Example for a Kudos Shout-Out
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(DietaryFlatBlackElevated)
                        .border(1.dp, DietaryTealPrimary.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("kudo_instructions_example_box")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Kudos Shout-Out Instructions",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietaryTealAccent
                        )
                        Text(
                            text = "Enter a topic or coworker's name in the first box below, then write an encouraging shout-out comment (up to 350 characters).",
                            fontSize = 11.sp,
                            lineHeight = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(TranslucentTealBlue.copy(alpha = 0.25f))
                                .padding(8.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "Text Example:",
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = DietarySalmonPink
                                )
                                Text(
                                    text = "Topic/Employee: Employee 1 — Hot Line Prep",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White
                                )
                                Text(
                                    text = "\"Thank you for keeping every lunch entree above 165°F and helping plate pureed trays ahead of schedule!\"",
                                    fontSize = 11.sp,
                                    fontStyle = FontStyle.Italic,
                                    color = DietaryOnFlatBlackMuted,
                                    lineHeight = 15.sp
                                )
                            }
                        }
                    }
                }

                // BOX 2: Topic or Name of employee input box
                OutlinedTextField(
                    value = topicOrEmployeeInput,
                    onValueChange = { topicOrEmployeeInput = it.take(100) },
                    placeholder = {
                        Text(
                            text = "[Topic or Name of employee you want to give a shout out to]",
                            fontSize = 12.sp
                        )
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("kudo_topic_or_name_input")
                )

                // BOX 3: Comments box with 350-character limit
                Column(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { updated ->
                            messageText = updated.take(maxChars)
                        },
                        placeholder = {
                            Text(
                                text = "[Insert comments here]",
                                fontSize = 12.sp
                            )
                        },
                        minLines = 4,
                        maxLines = 6,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("kudo_message_input")
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = "${messageText.length} / $maxChars characters",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (messageText.length >= maxChars) DietarySalmonPink else DietaryOnFlatBlackMuted
                        )
                    }
                }

                // Badge Category Selector
                Text("Select Badge:", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = DietaryOnFlatBlackMuted)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(KudoBadgeType.values()) { badge ->
                        val isSelected = badge == selectedBadge
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (isSelected) Color(badge.hexColor) else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { selectedBadge = badge }
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Text(
                                "${badge.emoji} ${badge.title}",
                                fontSize = 10.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                if (isManager) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = isPinned,
                            onCheckedChange = { isPinned = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            "Pin as Manager Spotlight of the Week 📌",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFB45309)
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanTopic = topicOrEmployeeInput.trim().ifBlank { "Entire Dietary Team" }
                    val matchedUser = allUsers.firstOrNull {
                        it.name.equals(cleanTopic, ignoreCase = true)
                    }
                    onSubmit(
                        matchedUser?.id,
                        cleanTopic,
                        selectedBadge,
                        messageText.trim().take(maxChars),
                        isPinned
                    )
                },
                enabled = messageText.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = DietaryTealPrimary),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("submit_kudo_btn")
            ) {
                Text("Post Shout-Out")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text("Cancel")
            }
        }
    )
}
