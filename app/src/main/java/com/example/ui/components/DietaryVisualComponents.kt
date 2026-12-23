package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CarbonFiberBase
import com.example.ui.theme.CarbonFiberWeaveDark
import com.example.ui.theme.CarbonFiberWeaveLight
import com.example.ui.theme.CarbonFiberWeaveMid
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.CondensedArialFamily
import com.example.ui.theme.DietaryFlatBlackBg
import com.example.ui.theme.DietaryOnFlatBlack
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.TranslucentTealBlue
import com.example.ui.theme.TranslucentTealBlueStrong

/**
 * Draws a woven dark carbon-fiber steel pattern behind menu bars, top/bottom navigation, and tab rails.
 */
fun Modifier.carbonFiberSteelBackground(
    topBorder: Boolean = false,
    bottomBorder: Boolean = false
): Modifier = composed {
    drawBehind {
        // Metallic steel base vertical gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    CarbonFiberWeaveLight.copy(alpha = 0.72f),
                    CarbonFiberBase,
                    CarbonFiberWeaveDark
                )
            )
        )

        // Interlocking 2x2 woven carbon-fiber twill tiles
        val cell = 4.dp.toPx()
        val half = cell / 2f
        var y = 0f
        var row = 0
        while (y < size.height) {
            var x = 0f
            var col = 0
            while (x < size.width) {
                val isEvenTile = (row + col) % 2 == 0
                if (isEvenTile) {
                    drawRect(
                        color = CarbonFiberWeaveLight.copy(alpha = 0.55f),
                        topLeft = Offset(x, y),
                        size = Size(cell - 0.6f, half)
                    )
                    drawRect(
                        color = CarbonFiberWeaveMid.copy(alpha = 0.9f),
                        topLeft = Offset(x, y + half),
                        size = Size(cell - 0.6f, half)
                    )
                } else {
                    drawRect(
                        color = CarbonFiberWeaveDark.copy(alpha = 0.85f),
                        topLeft = Offset(x, y),
                        size = Size(half, cell - 0.6f)
                    )
                    drawRect(
                        color = CarbonFiberWeaveLight.copy(alpha = 0.30f),
                        topLeft = Offset(x + half, y),
                        size = Size(half, cell - 0.6f)
                    )
                }
                x += cell
                col++
            }
            y += cell
            row++
        }

        // Subtle brushed steel specular highlight across bar
        drawRect(
            brush = Brush.horizontalGradient(
                colors = listOf(
                    Color.Transparent,
                    Color.White.copy(alpha = 0.06f),
                    DietaryTealAccent.copy(alpha = 0.04f),
                    Color.Transparent
                )
            )
        )

        if (topBorder) {
            drawLine(
                color = CarbonSteelBorder,
                start = Offset(0f, 0f),
                end = Offset(size.width, 0f),
                strokeWidth = 1.dp.toPx()
            )
        }
        if (bottomBorder) {
            drawLine(
                color = CarbonSteelBorder,
                start = Offset(0f, size.height - 0.5.dp.toPx()),
                end = Offset(size.width, size.height - 0.5.dp.toPx()),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

/**
 * Standardized Salmon Pink section title across screens.
 */
@Composable
fun DietarySectionTitle(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 15.sp
) {
    Text(
        text = text,
        fontFamily = CondensedArialFamily,
        fontWeight = FontWeight.Bold,
        fontSize = fontSize,
        color = DietarySalmonPink,
        letterSpacing = 0.3.sp,
        modifier = modifier
    )
}

/**
 * Reusable Dark Carbon-Fiber Steel Tab Menu Bar with Translucent Teal Blue selected word highlighting.
 */
@Composable
fun DietaryCarbonTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
    leadingContent: @Composable ((Int) -> Unit)? = null
) {
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .carbonFiberSteelBackground(topBorder = true, bottomBorder = true)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        itemsIndexed(tabs) { index, title ->
            val isSelected = index == selectedIndex
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (isSelected) TranslucentTealBlueStrong
                        else Color.White.copy(alpha = 0.05f)
                    )
                    .border(
                        width = 1.dp,
                        color = if (isSelected) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    .clickable { onSelectTab(index) }
                    .padding(horizontal = 12.dp, vertical = 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (leadingContent != null) {
                        leadingContent(index)
                    }
                    Text(
                        text = title,
                        fontFamily = CondensedArialFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Color.White else DietaryOnFlatBlackMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Selectable filter/option pill styled with Translucent Teal Blue highlight when selected.
 */
@Composable
fun TealHighlightPill(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isSelected) TranslucentTealBlue
                else Color.White.copy(alpha = 0.06f)
            )
            .border(
                width = 1.dp,
                color = if (isSelected) DietaryTealAccent else CarbonSteelBorder.copy(alpha = 0.65f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            fontFamily = CondensedArialFamily,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) Color.White else DietaryOnFlatBlackMuted,
            maxLines = 1
        )
    }
}

/**
 * Highlights matching words/terms inside text with Translucent Teal Blue.
 */
fun highlightWordsTealBlue(fullText: String, query: String): AnnotatedString {
    if (query.isBlank()) return AnnotatedString(fullText)
    return buildAnnotatedString {
        append(fullText)
        val lowerText = fullText.lowercase()
        val lowerQuery = query.trim().lowercase()
        if (lowerQuery.isNotEmpty()) {
            var startIndex = lowerText.indexOf(lowerQuery)
            while (startIndex >= 0) {
                val endIndex = startIndex + lowerQuery.length
                addStyle(
                    style = SpanStyle(
                        background = TranslucentTealBlueStrong,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    ),
                    start = startIndex,
                    end = endIndex
                )
                startIndex = lowerText.indexOf(lowerQuery, endIndex)
            }
        }
    }
}

/**
 * Editorial Culinary & Healthcare Dietary Photo Banner with flat-black gradient scrim.
 */
@Composable
fun DietaryFoodThemeBanner(
    @DrawableRes imageRes: Int,
    imageDescription: String,
    eyebrow: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    heightDp: Int = 132,
    onClick: (() -> Unit)? = null
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DietaryFlatBlackBg),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .border(1.dp, CarbonSteelBorder.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = imageDescription,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                Color(0xD8425B5F),
                                Color(0xA6425B5F),
                                Color(0x30425B5F)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(14.dp),
                verticalArrangement = Arrangement.Bottom
            ) {
                Box(
                    modifier = Modifier
                        .background(TranslucentTealBlue, RoundedCornerShape(6.dp))
                        .border(0.8.dp, DietaryTealAccent, RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = eyebrow,
                        fontFamily = CondensedArialFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        letterSpacing = 0.6.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = title,
                    fontFamily = CondensedArialFamily,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = DietarySalmonPink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    fontFamily = CondensedArialFamily,
                    fontSize = 12.sp,
                    color = DietaryOnFlatBlack.copy(alpha = 0.92f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
