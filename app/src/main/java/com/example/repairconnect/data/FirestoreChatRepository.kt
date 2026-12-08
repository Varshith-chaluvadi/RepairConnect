package com.example.repairconnect.data

import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.ChatMessage
import com.example.repairconnect.model.RepairBooking
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import java.util.Date

class FirestoreChatRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private val conversationsCollection = db.collection("conversations")
    private val bookingsCollection = db.collection("bookings")

    companion object {
        private const val MAX_MESSAGE_LENGTH = 2000
    }

    /**
     * Listen to all conversations for the current user (customer or professional),
     * ordered by most recent activity.
     */
    fun listenToConversations(
        isProfessional: Boolean,
        onConversationsChanged: (List<ChatConversation>) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onConversationsChanged(emptyList())
            return null
        }

        val field = if (isProfessional) "professionalUid" else "customerUid"

        return conversationsCollection
            .whereEqualTo(field, currentUser.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(mapFirestoreError(error))
                    return@addSnapshotListener
                }

                val conversations = snapshot?.documents
                    ?.mapNotNull { it.toChatConversationOrNull() }
                    ?.sortedByDescending {
                        if (it.lastMessageAtMillis > 0L) it.lastMessageAtMillis else it.createdAtMillis
                    }
                    ?: emptyList()

                onConversationsChanged(conversations)
            }
    }

    /**
     * Listen to a single conversation document in real time (status, unread counts, etc.).
     */
    fun listenToConversation(
        conversationId: String,
        onConversationChanged: (ChatConversation?) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        if (conversationId.isBlank() || auth.currentUser == null) {
            onConversationChanged(null)
            return null
        }

        return conversationsCollection
            .document(conversationId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(mapFirestoreError(error))
                    return@addSnapshotListener
                }

                onConversationChanged(snapshot?.toChatConversationOrNull())
            }
    }

    /**
     * Listen to the linked booking status in real time so an open chat locks
     * immediately if the booking becomes Completed or Cancelled.
     */
    fun listenToBookingStatus(
        bookingId: String,
        onStatusChanged: (String?) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        if (bookingId.isBlank() || auth.currentUser == null) {
            onStatusChanged(null)
            return null
        }

        return bookingsCollection
            .document(bookingId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(mapFirestoreError(error))
                    return@addSnapshotListener
                }

                onStatusChanged(snapshot?.getString("status"))
            }
    }

    /**
     * Listen to messages in a conversation ordered chronologically.
     */
    fun listenToMessages(
        conversationId: String,
        onMessagesChanged: (List<ChatMessage>) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        if (conversationId.isBlank() || auth.currentUser == null) {
            onMessagesChanged(emptyList())
            return null
        }

        return conversationsCollection
            .document(conversationId)
            .collection("messages")
            .orderBy("timestamp", Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(mapFirestoreError(error))
                    return@addSnapshotListener
                }

                val messages = snapshot?.documents
                    ?.mapNotNull { it.toChatMessageOrNull() }
                    ?: emptyList()

                onMessagesChanged(messages)
            }
    }

    /**
     * Ensures a conversation exists for an already-Accepted booking (e.g. bookings
     * accepted before the chat feature was added). Never creates or reopens a
     * conversation for Pending, Completed, or Cancelled bookings.
     */
    fun syncAcceptedBookingsConversations(
        bookings: List<RepairBooking>,
        existingConversationIds: Set<String>
    ) {
        val currentUser = auth.currentUser ?: return
        val acceptedMissing = bookings.filter { booking ->
            booking.firestoreId.isNotBlank() &&
                booking.status == FirestoreBookingRepository.STATUS_ACCEPTED &&
                !existingConversationIds.contains(booking.firestoreId) &&
                booking.customerUid.isNotBlank() &&
                booking.professionalUid.isNotBlank() &&
                (booking.customerUid == currentUser.uid || booking.professionalUid == currentUser.uid)
        }

        acceptedMissing.forEach { booking ->
            val convRef = conversationsCollection.document(booking.firestoreId)
            db.runTransaction { transaction ->
                val existing = transaction.get(convRef)
                if (!existing.exists()) {
                    val bookingSnap = transaction.get(bookingsCollection.document(booking.firestoreId))
                    if (bookingSnap.getString("status") == FirestoreBookingRepository.STATUS_ACCEPTED) {
                        transaction.set(
                            convRef,
                            buildInitialConversationData(
                                booking = booking,
                                status = ChatConversation.STATUS_ACTIVE
                            )
                        )
                    }
                }
                null
            }.addOnFailureListener { e ->
                android.util.Log.w("FirestoreChatRepo", "Could not sync accepted booking conversation", e)
            }
        }
    }

    /**
     * Send a text message atomically: writes the message document and updates
     * conversation preview + recipient unread counter.
     */
    fun sendMessage(
        conversationId: String,
        messageText: String,
        senderName: String,
        isProfessional: Boolean,
        onResult: (Boolean, String?) -> Unit
    ) {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            onResult(false, "Please sign in to send messages.")
            return
        }

        if (conversationId.isBlank()) {
            onResult(false, "Invalid conversation.")
            return
        }

        val trimmedText = messageText.trim()
        if (trimmedText.isEmpty()) {
            onResult(false, "Message cannot be empty.")
            return
        }

        if (trimmedText.length > MAX_MESSAGE_LENGTH) {
            onResult(false, "Message must be $MAX_MESSAGE_LENGTH characters or fewer.")
            return
        }

        val convRef = conversationsCollection.document(conversationId)
        val msgRef = convRef.collection("messages").document()

        val messageData = hashMapOf<String, Any>(
            "id" to msgRef.id,
            "senderUid" to currentUser.uid,
            "senderName" to senderName.ifBlank {
                currentUser.displayName ?: if (isProfessional) "Professional" else "Customer"
            },
            "senderRole" to if (isProfessional) {
                ChatMessage.ROLE_PROFESSIONAL
            } else {
                ChatMessage.ROLE_CUSTOMER
            },
            "messageText" to trimmedText,
            "timestamp" to FieldValue.serverTimestamp(),
            "messageType" to ChatMessage.MESSAGE_TYPE_TEXT
        )

        val conversationUpdate = hashMapOf<String, Any>(
            "lastMessage" to trimmedText,
            "lastMessageAt" to FieldValue.serverTimestamp(),
            "lastSenderUid" to currentUser.uid
        )

        if (isProfessional) {
            conversationUpdate["unreadCountForCustomer"] = FieldValue.increment(1)
            conversationUpdate["unreadCountForProfessional"] = 0
        } else {
            conversationUpdate["unreadCountForProfessional"] = FieldValue.increment(1)
            conversationUpdate["unreadCountForCustomer"] = 0
        }

        val batch = db.batch()
        batch.set(msgRef, messageData)
        batch.update(convRef, conversationUpdate)

        batch.commit()
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, mapFirestoreError(exception))
            }
    }

    /**
     * Marks a conversation as read for the current participant.
     */
    fun markConversationAsRead(
        conversationId: String,
        isProfessional: Boolean
    ) {
        if (conversationId.isBlank() || auth.currentUser == null) return

        val unreadField = if (isProfessional) {
            "unreadCountForProfessional"
        } else {
            "unreadCountForCustomer"
        }

        conversationsCollection
            .document(conversationId)
            .update(unreadField, 0)
            .addOnFailureListener { e ->
                android.util.Log.w("FirestoreChatRepo", "Failed to clear unread count", e)
            }
    }

    private fun mapFirestoreError(exception: Exception): String {
        if (exception is FirebaseFirestoreException) {
            return when (exception.code) {
                FirebaseFirestoreException.Code.PERMISSION_DENIED ->
                    "This booking is completed or you do not have permission to send messages."
                FirebaseFirestoreException.Code.UNAVAILABLE ->
                    "Network unavailable. Please check your internet connection."
                FirebaseFirestoreException.Code.NOT_FOUND ->
                    "Conversation or booking no longer exists."
                else -> exception.localizedMessage ?: "Unable to complete chat operation."
            }
        }
        return exception.localizedMessage ?: "Unable to complete chat operation."
    }

    private fun DocumentSnapshot.toChatConversationOrNull(): ChatConversation? {
        if (!exists()) return null
        return ChatConversation(
            conversationId = getString("conversationId").orEmpty().ifBlank { id },
            bookingId = getString("bookingId").orEmpty().ifBlank { id },
            customerUid = getString("customerUid").orEmpty(),
            professionalUid = getString("professionalUid").orEmpty(),
            customerName = getString("customerName").orEmpty(),
            professionalName = getString("professionalName").orEmpty(),
            customerImage = getString("customerImage").orEmpty(),
            professionalImage = getString("professionalImage").orEmpty(),
            serviceCategory = getString("serviceCategory").orEmpty(),
            preferredDate = getString("preferredDate").orEmpty(),
            status = getString("status").orEmpty().ifBlank { ChatConversation.STATUS_ACTIVE },
            lastMessage = getString("lastMessage").orEmpty(),
            lastMessageAtMillis = extractMillis(get("lastMessageAt")),
            lastSenderUid = getString("lastSenderUid").orEmpty(),
            unreadCountForCustomer = (getLong("unreadCountForCustomer") ?: 0L).toInt().coerceAtLeast(0),
            unreadCountForProfessional = (getLong("unreadCountForProfessional") ?: 0L).toInt().coerceAtLeast(0),
            createdAtMillis = extractMillis(get("createdAt"))
        )
    }

    private fun DocumentSnapshot.toChatMessageOrNull(): ChatMessage? {
        if (!exists()) return null
        val rawTimestamp = get("timestamp")
        val millis = extractMillis(rawTimestamp)
        return ChatMessage(
            id = getString("id").orEmpty().ifBlank { id },
            senderUid = getString("senderUid").orEmpty(),
            senderName = getString("senderName").orEmpty(),
            senderRole = getString("senderRole").orEmpty(),
            messageText = getString("messageText").orEmpty(),
            timestampMillis = millis,
            isPendingLocalWrite = rawTimestamp == null && metadata.hasPendingWrites(),
            messageType = getString("messageType").orEmpty().ifBlank { ChatMessage.MESSAGE_TYPE_TEXT }
        )
    }

    private fun extractMillis(raw: Any?): Long {
        return when (raw) {
            is Timestamp -> raw.toDate().time
            is Date -> raw.time
            is Number -> raw.toLong()
            else -> 0L
        }
    }
}

internal fun buildInitialConversationData(
    booking: RepairBooking,
    status: String,
    professionalNameOverride: String = ""
): HashMap<String, Any> {
    val resolvedProName = booking.providerName.ifBlank { professionalNameOverride }
    return hashMapOf(
        "conversationId" to booking.firestoreId,
        "bookingId" to booking.firestoreId,
        "customerUid" to booking.customerUid,
        "professionalUid" to booking.professionalUid,
        "customerName" to booking.customerName,
        "professionalName" to resolvedProName,
        "customerImage" to "",
        "professionalImage" to booking.providerImage,
        "serviceCategory" to booking.providerCategory,
        "preferredDate" to booking.preferredDate,
        "status" to status,
        "lastMessage" to "",
        "lastMessageAt" to FieldValue.serverTimestamp(),
        "lastSenderUid" to "",
        "unreadCountForCustomer" to 0,
        "unreadCountForProfessional" to 0,
        "createdAt" to FieldValue.serverTimestamp()
    )
}
