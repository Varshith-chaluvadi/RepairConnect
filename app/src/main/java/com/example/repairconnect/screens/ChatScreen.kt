package com.example.repairconnect.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.outlined.Lock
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
import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.data.FirestoreChatRepository
import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.ChatMessage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val ChatScreenPurple = Color(0xFF7041B8)
private val ChatScreenDarkPurple = Color(0xFF512A91)
private val ChatScreenLightPurple = Color(0xFFF1E9FA)
private val ChatScreenBackground = Color(0xFFF8F6FC)
private val ChatScreenMuted = Color(0xFF777080)

@Composable
fun ChatScreen(
    initialConversation: ChatConversation,
    currentUserUid: String,
    currentUserName: String,
    isProfessional: Boolean,
    chatRepository: FirestoreChatRepository,
    onBack: () -> Unit
) {
    var liveConversation by remember(initialConversation.conversationId) {
        mutableStateOf(initialConversation)
    }
    var liveBookingStatus by remember(initialConversation.conversationId) {
        mutableStateOf<String?>(null)
    }
    var messages by remember(initialConversation.conversationId) {
        mutableStateOf<List<ChatMessage>>(emptyList())
    }
    var messageInput by remember(initialConversation.conversationId) {
        mutableStateOf("")
    }
    var isSending by remember(initialConversation.conversationId) {
        mutableStateOf(false)
    }
    var errorMessage by remember(initialConversation.conversationId) {
        mutableStateOf<String?>(null)
    }

    val listState = rememberLazyListState()

    BackHandler(onBack = onBack)

    // Real-time listeners for conversation, booking status, and messages
    DisposableEffect(initialConversation.conversationId, currentUserUid) {
        val conversationId = initialConversation.conversationId
        val bookingId = initialConversation.bookingId.ifBlank { conversationId }

        val convListener = chatRepository.listenToConversation(
            conversationId = conversationId,
            onConversationChanged = { updated ->
                if (updated != null) {
                    liveConversation = updated
                }
            },
            onError = { err ->
                if (!err.isNullOrBlank()) {
                    errorMessage = err
                }
            }
        )

        val bookingListener = chatRepository.listenToBookingStatus(
            bookingId = bookingId,
            onStatusChanged = { status ->
                liveBookingStatus = status
            },
            onError = { err ->
                if (!err.isNullOrBlank()) {
                    errorMessage = err
                }
            }
        )

        val messagesListener = chatRepository.listenToMessages(
            conversationId = conversationId,
            onMessagesChanged = { updatedMessages ->
                messages = updatedMessages
                errorMessage = null
            },
            onError = { err ->
                if (!err.isNullOrBlank()) {
                    errorMessage = err
                }
            }
        )

        onDispose {
            convListener?.remove()
            bookingListener?.remove()
            messagesListener?.remove()
        }
    }

    val myUnreadCount = if (isProfessional) {
        liveConversation.unreadCountForProfessional
    } else {
        liveConversation.unreadCountForCustomer
    }

    // Clear unread messages whenever the user opens or receives messages while viewing
    LaunchedEffect(liveConversation.conversationId, myUnreadCount) {
        if (myUnreadCount > 0) {
            chatRepository.markConversationAsRead(
                conversationId = liveConversation.conversationId,
                isProfessional = isProfessional
            )
        }
    }

    // Auto-scroll to the latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.lastIndex)
        }
    }

    val isBookingCompleted = liveBookingStatus == FirestoreBookingRepository.STATUS_COMPLETED
    val isBookingCancelled = liveBookingStatus == FirestoreBookingRepository.STATUS_CANCELLED
    val isClosed = liveConversation.isClosed || isBookingCompleted || isBookingCancelled
    val canSend = !isClosed &&
        (liveBookingStatus == null || liveBookingStatus == FirestoreBookingRepository.STATUS_ACCEPTED)

    val otherName = if (isProfessional) {
        liveConversation.customerName.ifBlank { "Customer" }
    } else {
        liveConversation.professionalName.ifBlank { "Professional" }
    }

    val otherImage = if (isProfessional) {
        liveConversation.customerImage
    } else {
        liveConversation.professionalImage
    }

    Scaffold(
        containerColor = ChatScreenBackground,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = Color.White,
                shadowElevation = 2.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back to messages",
                            tint = ChatScreenDarkPurple
                        )
                    }

                    if (otherImage.isNotBlank()) {
                        AsyncImage(
                            model = otherImage,
                            contentDescription = "$otherName avatar",
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ChatScreenLightPurple),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = otherName.firstOrNull()?.uppercase() ?: "U",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = ChatScreenPurple
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = otherName,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF24202B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        val subtitle = buildString {
                            append(liveConversation.serviceCategory.ifBlank { "Repair Service" })
                            if (liveConversation.preferredDate.isNotBlank()) {
                                append(" • ")
                                append(liveConversation.preferredDate)
                            }
                        }

                        Text(
                            text = subtitle,
                            fontSize = 12.sp,
                            color = ChatScreenPurple,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ConversationStatusBadge(isClosed = isClosed)
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color.White,
                shadowElevation = 4.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    if (!errorMessage.isNullOrBlank()) {
                        Text(
                            text = errorMessage.orEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFEE2E2))
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                            color = Color(0xFFB91C1C),
                            fontSize = 12.sp
                        )
                    }

                    if (isClosed) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFF3F4F6))
                                .padding(horizontal = 16.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = null,
                                tint = ChatScreenMuted,
                                modifier = Modifier.size(18.dp)
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = if (isBookingCancelled) {
                                    "This booking was cancelled. Messaging is now closed."
                                } else {
                                    "This booking has been completed. Messaging is now closed."
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF4B5563)
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            OutlinedTextField(
                                value = messageInput,
                                onValueChange = {
                                    messageInput = it
                                    if (errorMessage != null) errorMessage = null
                                },
                                modifier = Modifier.weight(1f),
                                placeholder = {
                                    Text(
                                        text = "Type a message...",
                                        color = ChatScreenMuted
                                    )
                                },
                                maxLines = 4,
                                enabled = canSend && !isSending,
                                shape = RoundedCornerShape(24.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = ChatScreenPurple,
                                    unfocusedBorderColor = Color(0xFFE2DCEB),
                                    focusedContainerColor = ChatScreenBackground,
                                    unfocusedContainerColor = ChatScreenBackground,
                                    cursorColor = ChatScreenPurple
                                )
                            )

                            Spacer(modifier = Modifier.width(10.dp))

                            val sendEnabled = canSend && !isSending && messageInput.isNotBlank()

                            FilledIconButton(
                                onClick = {
                                    val draft = messageInput.trim()
                                    if (draft.isEmpty() || !sendEnabled) return@FilledIconButton

                                    isSending = true
                                    errorMessage = null
                                    messageInput = ""

                                    chatRepository.sendMessage(
                                        conversationId = liveConversation.conversationId,
                                        messageText = draft,
                                        senderName = currentUserName,
                                        isProfessional = isProfessional
                                    ) { success, err ->
                                        isSending = false
                                        if (!success) {
                                            if (messageInput.isBlank()) {
                                                messageInput = draft
                                            }
                                            errorMessage = err ?: "Unable to send message."
                                        }
                                    }
                                },
                                enabled = sendEnabled,
                                modifier = Modifier.size(50.dp),
                                colors = IconButtonDefaults.filledIconButtonColors(
                                    containerColor = ChatScreenPurple,
                                    contentColor = Color.White,
                                    disabledContainerColor = Color(0xFFE2DCEB),
                                    disabledContentColor = Color.White
                                )
                            ) {
                                if (isSending) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.Send,
                                        contentDescription = "Send message"
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        if (messages.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (isClosed) "🔒" else "👋",
                        fontSize = 44.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isClosed) {
                            "No messages were exchanged for this booking."
                        } else {
                            "Start your conversation with $otherName"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ChatScreenDarkPurple
                    )

                    if (!isClosed) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Discuss repair details, arrival time, or questions.",
                            fontSize = 13.sp,
                            color = ChatScreenMuted
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 14.dp
                ),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(
                    items = messages,
                    key = { it.id }
                ) { message ->
                    val isMine = message.senderUid == currentUserUid
                    ChatMessageBubble(
                        message = message,
                        isMine = isMine
                    )
                }
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    isMine: Boolean
) {
    val alignment = if (isMine) Alignment.End else Alignment.Start
    val bubbleColor = if (isMine) ChatScreenPurple else Color.White
    val textColor = if (isMine) Color.White else Color(0xFF24202B)
    val timeColor = if (isMine) Color.White.copy(alpha = 0.8f) else ChatScreenMuted

    val bubbleShape = if (isMine) {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 18.dp, bottomEnd = 4.dp)
    } else {
        RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp, bottomStart = 4.dp, bottomEnd = 18.dp)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = alignment
    ) {
        Surface(
            modifier = Modifier.widthIn(max = 290.dp),
            shape = bubbleShape,
            color = bubbleColor,
            shadowElevation = if (isMine) 0.dp else 1.dp
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isMine && message.senderName.isNotBlank()) {
                    Text(
                        text = message.senderName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChatScreenPurple
                    )
                }

                Text(
                    text = message.messageText,
                    fontSize = 15.sp,
                    color = textColor,
                    lineHeight = 20.sp
                )

                Text(
                    text = formatMessageTime(message),
                    fontSize = 10.sp,
                    color = timeColor,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}

internal fun formatMessageTime(message: ChatMessage): String {
    if (message.isPendingLocalWrite || message.timestampMillis <= 0L) {
        return "Sending..."
    }
    return SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(message.timestampMillis))
}
