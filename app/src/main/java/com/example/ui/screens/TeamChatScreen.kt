package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChatMessage
import com.example.data.model.UserAccount
import com.example.data.model.UserRole
import com.example.ui.components.AddEmergencyAlertDialog
import com.example.ui.components.DietaryCarbonTabRow
import com.example.ui.components.DietarySectionTitle
import com.example.ui.theme.ComplianceAlertRed
import com.example.ui.theme.ComplianceAlertRedBg
import com.example.ui.theme.DietaryOnFlatBlackMuted
import com.example.ui.theme.DietarySalmonPink
import com.example.ui.theme.DietaryTealPrimary
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@androidx.compose.material3.ExperimentalMaterial3Api
@Composable
fun TeamChatScreen(
    currentUser: UserAccount?,
    messages: List<ChatMessage>,
    selectedChannel: String,
    onSelectChannel: (String) -> Unit,
    onSendMessage: (String, Boolean) -> Unit,
    onPostEmergencyAlert: (String) -> Unit = {}
) {
    val channels = listOf("General Kitchen", "Urgent Alerts", "Shift Coverage", "Food Prep Line")
    var messageText by remember { mutableStateOf("") }
    var sendAsUrgentAlert by remember { mutableStateOf(false) }
    var showAddEmergencyAlertDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("team_chat_screen")
    ) {
        // Carbon Fiber Steel Channel Tabs
        DietaryCarbonTabRow(
            tabs = channels,
            selectedIndex = channels.indexOf(selectedChannel).coerceAtLeast(0),
            onSelectTab = { idx -> onSelectChannel(channels[idx]) },
            leadingContent = { idx ->
                if (channels[idx] == "Urgent Alerts") {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = ComplianceAlertRed,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }
        )

        // Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (selectedChannel == "Urgent Alerts") {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_emergency_alert_section")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = ComplianceAlertRed,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                DietarySectionTitle(
                                    text = "Emergency Alerts",
                                    fontSize = 14.sp
                                )
                            }
                            Text(
                                text = "Post an urgent alert to notify staff on the department board.",
                                fontSize = 12.sp,
                                color = DietaryOnFlatBlackMuted
                            )
                            Button(
                                onClick = { showAddEmergencyAlertDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = ComplianceAlertRed),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("chat_add_emergency_alert_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                    tint = Color.White
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Add Emergency Alert", fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        }
                    }
                }
            }

            if (messages.isEmpty()) {
                item {
                    EmptyLogsView(
                        if (selectedChannel == "Urgent Alerts") "No active emergency alerts."
                        else "No messages yet in #$selectedChannel."
                    )
                }
            } else {
                items(messages) { msg ->
                    val isMe = msg.senderId == currentUser?.id
                    ChatMessageBubble(message = msg, isMe = isMe)
                }
            }
        }

        // Message Input Box with Manager Urgent Broadcast Option
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // If Dietary Manager, allow urgent broadcast toggle
                if (currentUser?.role == UserRole.MANAGER) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 6.dp)
                    ) {
                        Checkbox(
                            checked = sendAsUrgentAlert,
                            onCheckedChange = { sendAsUrgentAlert = it }
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Campaign,
                            contentDescription = null,
                            tint = if (sendAsUrgentAlert) ComplianceAlertRed else Color.Gray,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Broadcast as Urgent Kitchen Alert (Pins to staff dashboard)",
                            fontSize = 11.sp,
                            fontWeight = if (sendAsUrgentAlert) FontWeight.Bold else FontWeight.Normal,
                            color = if (sendAsUrgentAlert) ComplianceAlertRed else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Message #$selectedChannel...") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("chat_input_field"),
                        shape = RoundedCornerShape(24.dp),
                        maxLines = 3
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(messageText, sendAsUrgentAlert)
                                messageText = ""
                                sendAsUrgentAlert = false
                            }
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(
                                if (sendAsUrgentAlert) ComplianceAlertRed else MaterialTheme.colorScheme.primary
                            )
                            .testTag("send_chat_btn")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = Color.White
                        )
                    }
                }
            }
        }
    }

    if (showAddEmergencyAlertDialog) {
        AddEmergencyAlertDialog(
            onDismiss = { showAddEmergencyAlertDialog = false },
            onPost = { alertBody ->
                onPostEmergencyAlert(alertBody)
                showAddEmergencyAlertDialog = false
            }
        )
    }
}

@Composable
fun ChatMessageBubble(message: ChatMessage, isMe: Boolean) {
    val dateStr = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestamp))

    if (message.isUrgentAlert) {
        // High visibility Alert Box
        Card(
            colors = CardDefaults.cardColors(containerColor = ComplianceAlertRedBg),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = ComplianceAlertRed,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "URGENT BROADCAST • ${message.senderName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = DietarySalmonPink
                        )
                        Text(dateStr, fontSize = 10.sp, color = DietaryOnFlatBlackMuted)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = message.messageText,
                        fontSize = 12.sp,
                        color = Color.White,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(0.85f),
                horizontalAlignment = if (isMe) Alignment.End else Alignment.Start
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = message.senderName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("(${message.senderRole}) • $dateStr", fontSize = 10.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .background(
                            if (isMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            RoundedCornerShape(12.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = message.messageText,
                        fontSize = 13.sp,
                        color = if (isMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}
