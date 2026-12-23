package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DragIndicator
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.BASE_BODY_FONT_PT
import com.example.ui.theme.CarbonSteelBorder
import com.example.ui.theme.CondensedArialFamily
import com.example.ui.theme.DietaryFlatBlackCard
import com.example.ui.theme.DietaryOnFlatBlack
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealAccent
import com.example.ui.theme.TranslucentTealBlue
import kotlin.math.roundToInt

const val DEFAULT_FONT_ZOOM_SCALE = 13f / 12f

/**
 * Draggable Floating Font Zoom Widget allowing instant scaling from 10pt to 21pt (0.85x to 1.75x of 12pt base).
 * Default zoom is 13pt (13f / 12f). Keeps its own chrome at standard 1.0x UI density so zoom controls remain easy to tap at all zoom levels.
 */
@Composable
fun FloatingZoomControl(
    zoomScale: Float,
    baseDensity: Density,
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    var dragOffsetX by remember { mutableFloatStateOf(0f) }
    var dragOffsetY by remember { mutableFloatStateOf(0f) }

    val effectivePt = (BASE_BODY_FONT_PT * zoomScale).roundToInt()

    CompositionLocalProvider(LocalDensity provides baseDensity) {
        Box(
            modifier = modifier
                .offset { IntOffset(dragOffsetX.roundToInt(), dragOffsetY.roundToInt()) }
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        dragOffsetX = (dragOffsetX + dragAmount.x).coerceIn(-40f, 520f)
                        dragOffsetY = (dragOffsetY + dragAmount.y).coerceIn(-900f, 40f)
                    }
                }
                .testTag("floating_zoom_control")
        ) {
            if (!expanded) {
                Surface(
                    onClick = { expanded = true },
                    shape = RoundedCornerShape(24.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(24.dp))
                        .clip(RoundedCornerShape(24.dp))
                        .carbonFiberSteelBackground()
                        .border(1.2.dp, DietaryTealAccent, RoundedCornerShape(24.dp))
                        .testTag("floating_zoom_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = "Open Font Zoom Control",
                            tint = DietaryTealAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${effectivePt}pt",
                            fontFamily = CondensedArialFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = DietarySalmonPink
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color.Transparent,
                    modifier = Modifier
                        .width(236.dp)
                        .shadow(12.dp, RoundedCornerShape(18.dp))
                        .clip(RoundedCornerShape(18.dp))
                        .carbonFiberSteelBackground()
                        .border(1.2.dp, DietaryTealAccent, RoundedCornerShape(18.dp))
                        .testTag("floating_zoom_panel")
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DragIndicator,
                                    contentDescription = "Drag Zoom Widget",
                                    tint = DietaryOnFlatBlack.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Font Zoom • ${effectivePt}pt",
                                    fontFamily = CondensedArialFamily,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DietarySalmonPink
                                )
                            }
                            IconButton(
                                onClick = { expanded = false },
                                modifier = Modifier.size(26.dp).testTag("close_zoom_panel_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Minimize Zoom Panel",
                                    tint = DietaryOnFlatBlack,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Slider(
                            value = zoomScale,
                            onValueChange = { onZoomChange(it.coerceIn(0.85f, 1.75f)) },
                            valueRange = 0.85f..1.75f,
                            colors = SliderDefaults.colors(
                                thumbColor = DietarySalmonPink,
                                activeTrackColor = DietaryTealAccent,
                                inactiveTrackColor = CarbonSteelBorder
                            ),
                            modifier = Modifier.height(26.dp).testTag("zoom_slider")
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(DietaryFlatBlackCard)
                                    .border(1.dp, CarbonSteelBorder, CircleShape)
                                    .clickable {
                                        onZoomChange((zoomScale - 0.1f).coerceIn(0.85f, 1.75f))
                                    }
                                    .testTag("zoom_out_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = "Decrease Font Size",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(TranslucentTealBlue)
                                    .border(1.dp, DietaryTealAccent, RoundedCornerShape(10.dp))
                                    .clickable { onZoomChange(DEFAULT_FONT_ZOOM_SCALE) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("zoom_reset_btn")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.RestartAlt,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reset 13pt",
                                        fontFamily = CondensedArialFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(DietaryFlatBlackCard)
                                    .border(1.dp, CarbonSteelBorder, CircleShape)
                                    .clickable {
                                        onZoomChange((zoomScale + 0.1f).coerceIn(0.85f, 1.75f))
                                    }
                                    .testTag("zoom_in_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = "Increase Font Size",
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
