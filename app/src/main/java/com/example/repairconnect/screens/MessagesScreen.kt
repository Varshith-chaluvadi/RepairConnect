package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.repairconnect.model.ChatConversation
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val ChatPurple = Color(0xFF7041B8)
private val ChatDarkPurple = Color(0xFF512A91)
private val ChatLightPurple = Color(0xFFF1E9FA)
private val ChatBackground = Color(0xFFF8F6FC)
private val ChatMuted = Color(0xFF777080)

@Composable
fun MessagesScreen(
    conversations: List<ChatConversation>,
    isProfessional: Boolean,
    errorMessage: String? = null,
    modifier: Modifier = Modifier,
    onConversationClick: (ChatConversation) -> Unit
) {
    var selectedFilter by remember { mutableIntStateOf(0) }

    val activeConversations = conversations.filter { it.isActive }
    val completedConversations = conversations.filter { it.isClosed }
    val totalUnread = conversations.sumOf {
        if (isProfessional) it.unreadCountForProfessional else it.unreadCountForCustomer
    }

    val displayedConversations = when (selectedFilter) {
        1 -> activeConversations
        2 -> completedConversations
        else -> conversations
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ChatBackground)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Messages",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatDarkPurple
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (isProfessional) {
                            "Chat with customers for accepted bookings"
                        } else {
                            "Chat with professionals for accepted bookings"
                        },
                        fontSize = 14.sp,
                        color = ChatMuted
                    )
                }

                if (totalUnread > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = ChatPurple
                    ) {
                        Text(
                            text = "$totalUnread unread",
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Filter tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(ChatBackground)
                    .padding(4.dp)
            ) {
                MessageFilterTab(
                    title = "All (${conversations.size})",
                    selected = selectedFilter == 0,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = 0 }
                )

                MessageFilterTab(
                    title = "Active (${activeConversations.size})",
                    selected = selectedFilter == 1,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = 1 }
                )

                MessageFilterTab(
                    title = "Completed (${completedConversations.size})",
                    selected = selectedFilter == 2,
                    modifier = Modifier.weight(1f),
                    onClick = { selectedFilter = 2 }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFFEE2E2)
            ) {
                Text(
                    text = errorMessage,
                    modifier = Modifier.padding(12.dp),
                    color = Color(0xFFB91C1C),
                    fontSize = 13.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (displayedConversations.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "💬",
                        fontSize = 52.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = when (selectedFilter) {
                            1 -> "No Active Conversations"
                            2 -> "No Completed Conversations"
                            else -> "No Messages Yet"
                        },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatDarkPurple
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (isProfessional) {
                            "Accept a customer booking request to unlock real-time chat."
                        } else {
                            "Messaging becomes available as soon as a professional accepts your booking."
                        },
                        fontSize = 14.sp,
                        color = ChatMuted
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = displayedConversations,
                    key = { it.conversationId }
                ) { conversation ->
                    ConversationCard(
                        conversation = conversation,
                        isProfessional = isProfessional,
                        onClick = { onConversationClick(conversation) }
                    )
                }
            }
        }
    }
}

@Composable
private fun MessageFilterTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) ChatPurple else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 10.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else ChatMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ConversationCard(
    conversation: ChatConversation,
    isProfessional: Boolean,
    onClick: () -> Unit
) {
    val otherName = if (isProfessional) {
        conversation.customerName.ifBlank { "Customer" }
    } else {
        conversation.professionalName.ifBlank { "Professional" }
    }

    val otherImage = if (isProfessional) {
        conversation.customerImage
    } else {
        conversation.professionalImage
    }

    val unreadCount = if (isProfessional) {
        conversation.unreadCountForProfessional
    } else {
        conversation.unreadCountForCustomer
    }

    val previewText = conversation.lastMessage.ifBlank {
        if (conversation.isClosed) {
            "Booking completed • No messages sent"
        } else {
            "Booking accepted • Tap to start chatting"
        }
    }

    val timeMillis = if (conversation.lastMessageAtMillis > 0L) {
        conversation.lastMessageAtMillis
    } else {
        conversation.createdAtMillis
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (otherImage.isNotBlank()) {
                AsyncImage(
                    model = otherImage,
                    contentDescription = "$otherName avatar",
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ChatLightPurple),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = otherName.firstOrNull()?.uppercase() ?: "U",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatPurple
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = otherName,
                        modifier = Modifier.weight(1f),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24202B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = formatConversationTimestamp(timeMillis),
                        fontSize = 11.sp,
                        color = if (unreadCount > 0) ChatPurple else ChatMuted,
                        fontWeight = if (unreadCount > 0) FontWeight.Bold else FontWeight.Normal
                    )
                }

                val bookingContext = buildString {
                    append(conversation.serviceCategory.ifBlank { "Repair Service" })
                    if (conversation.preferredDate.isNotBlank()) {
                        append(" • ")
                        append(conversation.preferredDate)
                    }
                }

                Text(
                    text = bookingContext,
                    fontSize = 12.sp,
                    color = ChatPurple,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = previewText,
                        modifier = Modifier.weight(1f),
                        fontSize = 13.sp,
                        color = if (unreadCount > 0) Color(0xFF24202B) else ChatMuted,
                        fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (unreadCount > 0) {
                            Box(
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 22.dp, minHeight = 22.dp)
                                    .clip(CircleShape)
                                    .background(ChatPurple)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        ConversationStatusBadge(isClosed = conversation.isClosed)
                    }
                }
            }
        }
    }
}

@Composable
fun ConversationStatusBadge(isClosed: Boolean) {
    val bgColor = if (isClosed) Color(0xFFDCFCE7) else ChatLightPurple
    val textColor = if (isClosed) Color(0xFF15803D) else ChatDarkPurple
    val label = if (isClosed) "Completed" else "Active"

    Surface(
        shape = RoundedCornerShape(50),
        color = bgColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

internal fun formatConversationTimestamp(millis: Long): String {
    if (millis <= 0L) return ""

    val now = Calendar.getInstance()
    val target = Calendar.getInstance().apply { timeInMillis = millis }

    val sameDay = now.get(Calendar.YEAR) == target.get(Calendar.YEAR) &&
        now.get(Calendar.DAY_OF_YEAR) == target.get(Calendar.DAY_OF_YEAR)

    return if (sameDay) {
        SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(millis))
    } else {
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))
    }
}
