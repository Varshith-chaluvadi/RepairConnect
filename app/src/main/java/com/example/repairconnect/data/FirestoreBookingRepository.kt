
package com.example.repairconnect.data

import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.FirestoreRepairBooking
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairBookingEntity
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import java.util.Date

class FirestoreBookingRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(),
    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
) {

    private val bookingsCollection = db.collection("bookings")
    private val professionalsCollection = db.collection("professionals")
    private val conversationsCollection = db.collection("conversations")

    companion object {
        const val STATUS_PENDING = "Pending"
        const val STATUS_ACCEPTED = "Accepted"
        const val STATUS_COMPLETED = "Completed"
        const val STATUS_CANCELLED = "Cancelled"
    }

    // Listen to registered professionals and map normalized fullName -> Firebase UID
    fun listenToProfessionalUids(
        onResult: (Map<String, String>) -> Unit,
        onError: (String?) -> Unit = {}
    ): ListenerRegistration? {
        if (auth.currentUser == null) {
            onResult(emptyMap())
            return null
        }

        return professionalsCollection.addSnapshotListener { snapshot, error ->
            if (error != null) {
                onError(error.message)
                return@addSnapshotListener
            }

            val uidMap = buildMap {
                snapshot?.documents?.forEach { document ->
                    val name = document.getString("fullName")
                        ?.trim()
                        ?.lowercase()
                        ?.takeIf { it.isNotEmpty() }
                        ?: document.getString("name")
                            ?.trim()
                            ?.lowercase()
                            ?.takeIf { it.isNotEmpty() }

                    if (name != null) {
                        put(name, document.id)
                    }
                }
            }

            onResult(uidMap)
        }
    }

    // Look up a professional's Firebase UID from Firestore by full name
    fun resolveProfessionalUidByName(
        providerName: String,
        onResult: (String?) -> Unit
    ) {
        val trimmedName = providerName.trim()
        if (trimmedName.isEmpty()) {
            onResult(null)
            return
        }

        professionalsCollection
            .whereEqualTo("fullName", trimmedName)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                val exactMatch = snapshot.documents.firstOrNull()?.id
                if (!exactMatch.isNullOrBlank()) {
                    onResult(exactMatch)
                } else {
                    // Fallback: case-insensitive trimmed match across professionals
                    professionalsCollection.get()
                        .addOnSuccessListener { allDocs ->
                            val matchedDoc = allDocs.documents.firstOrNull { doc ->
                                val fullName = doc.getString("fullName")?.trim()
                                val name = doc.getString("name")?.trim()
                                trimmedName.equals(fullName, ignoreCase = true) ||
                                    trimmedName.equals(name, ignoreCase = true)
                            }
                            onResult(matchedDoc?.id)
                        }
                        .addOnFailureListener {
                            onResult(null)
                        }
                }
            }
            .addOnFailureListener {
                onResult(null)
            }
    }

    // Save a new customer booking to Firestore, resolving professionalUid if needed
    fun addBooking(
        booking: RepairBooking,
        onResult: (Boolean, String?) -> Unit
    ) {
        val customer = auth.currentUser
        if (customer == null) {
            onResult(false, "Please log in to book a service.")
            return
        }

        if (booking.professionalUid.isNotBlank()) {
            writeBookingDocument(
                booking = booking,
                customerUid = customer.uid,
                professionalUid = booking.professionalUid,
                onResult = onResult
            )
        } else {
            resolveProfessionalUidByName(booking.providerName) { resolvedUid ->
                if (resolvedUid.isNullOrBlank()) {
                    onResult(
                        false,
                        "Could not find ${booking.providerName}'s professional account in Firestore."
                    )
                } else {
                    writeBookingDocument(
                        booking = booking,
                        customerUid = customer.uid,
                        professionalUid = resolvedUid,
                        onResult = onResult
                    )
                }
            }
        }
    }

    private fun writeBookingDocument(
        booking: RepairBooking,
        customerUid: String,
        professionalUid: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        val bookingRef = bookingsCollection.document()

        val bookingData = hashMapOf<String, Any>(
            "id" to bookingRef.id,
            "customerName" to booking.customerName,
            "customerUid" to customerUid,
            "phoneNumber" to booking.phoneNumber,
            "address" to booking.address,
            "preferredDate" to booking.preferredDate,
            "problemDescription" to booking.problemDescription,
            "providerName" to booking.providerName,
            "providerPhone" to booking.providerPhone,
            "providerRating" to booking.providerRating,
            "providerImage" to booking.providerImage,
            "providerCategory" to booking.providerCategory,
            "professionalUid" to professionalUid,
            "status" to STATUS_PENDING,
            "createdAt" to FieldValue.serverTimestamp()
        )

        bookingRef.set(bookingData)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message ?: "Failed to save booking.")
            }
    }

    // Listen to bookings created by the logged-in customer
    fun listenToCustomerBookings(
        onBookingsChanged: (List<RepairBooking>) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        val customer = auth.currentUser
        if (customer == null) {
            onBookingsChanged(emptyList())
            return null
        }

        return bookingsCollection
            .whereEqualTo("customerUid", customer.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.message)
                    return@addSnapshotListener
                }

                val bookings = parseAndSortBookings(snapshot?.documents.orEmpty())
                onBookingsChanged(bookings)
            }
    }

    // Listen to bookings assigned to the logged-in professional
    fun listenToProfessionalBookings(
        onBookingsChanged: (List<RepairBooking>) -> Unit,
        onError: (String?) -> Unit
    ): ListenerRegistration? {
        val professional = auth.currentUser
        if (professional == null) {
            onError("Please log in as a professional.")
            return null
        }

        return bookingsCollection
            .whereEqualTo("professionalUid", professional.uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    onError(error.message)
                    return@addSnapshotListener
                }

                val bookings = parseAndSortBookings(snapshot?.documents.orEmpty())
                onBookingsChanged(bookings)
            }
    }

    // Update booking status on the shared Firestore document
    fun updateBookingStatus(
        bookingId: String,
        newStatus: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        if (bookingId.isBlank()) {
            onResult(false, "Missing booking ID.")
            return
        }

        bookingsCollection.document(bookingId)
            .update("status", newStatus)
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                onResult(false, exception.message ?: "Could not update booking status.")
            }
    }

    /**
     * Atomically accepts a Pending booking and creates/activates its deterministic
     * conversation document (`conversations/{bookingId}`).
     */
    fun acceptBookingAndActivateConversation(
        booking: RepairBooking,
        professionalNameOverride: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        val professional = auth.currentUser
        if (professional == null) {
            onResult(false, "Please log in as a professional.")
            return
        }

        val bookingId = booking.firestoreId
        if (bookingId.isBlank()) {
            onResult(false, "Invalid booking ID.")
            return
        }

        val bookingRef = bookingsCollection.document(bookingId)
        val conversationRef = conversationsCollection.document(bookingId)

        db.runTransaction { transaction ->
            val bookingSnap = transaction.get(bookingRef)
            if (!bookingSnap.exists()) {
                throw FirebaseFirestoreException(
                    "Booking no longer exists.",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            val assignedProUid = bookingSnap.getString("professionalUid").orEmpty()
            if (assignedProUid != professional.uid) {
                throw FirebaseFirestoreException(
                    "You are not authorized to accept this booking.",
                    FirebaseFirestoreException.Code.PERMISSION_DENIED
                )
            }

            val customerUid = bookingSnap.getString("customerUid").orEmpty()
            if (customerUid.isBlank()) {
                throw FirebaseFirestoreException(
                    "Booking is missing customer information.",
                    FirebaseFirestoreException.Code.FAILED_PRECONDITION
                )
            }

            val currentStatus = bookingSnap.getString("status").orEmpty()
            if (currentStatus != STATUS_PENDING && currentStatus != STATUS_ACCEPTED) {
                throw FirebaseFirestoreException(
                    "Booking cannot be accepted from status '$currentStatus'.",
                    FirebaseFirestoreException.Code.FAILED_PRECONDITION
                )
            }

            val conversationSnap = transaction.get(conversationRef)

            if (currentStatus == STATUS_PENDING) {
                transaction.update(bookingRef, "status", STATUS_ACCEPTED)
            }

            if (!conversationSnap.exists()) {
                val hydratedBooking = bookingSnap.toFirestoreRepairBookingOrNull()
                    ?.toRepairBooking()
                    ?: booking
                transaction.set(
                    conversationRef,
                    buildInitialConversationData(
                        booking = hydratedBooking,
                        status = ChatConversation.STATUS_ACTIVE,
                        professionalNameOverride = professionalNameOverride
                    )
                )
            }

            null
        }
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                android.util.Log.e(
                    "FirestoreBookingRepo",
                    "acceptBookingAndActivateConversation failed for $bookingId",
                    exception
                )
                onResult(false, exception.message ?: "Could not accept booking.")
            }
    }

    /**
     * Atomically marks an Accepted booking as Completed and closes its conversation
     * (`conversations/{bookingId}.status = "Closed"`) so messaging becomes read-only.
     */
    fun completeBookingAndCloseConversation(
        bookingId: String,
        professionalNameOverride: String = "",
        onResult: (Boolean, String?) -> Unit
    ) {
        val professional = auth.currentUser
        if (professional == null) {
            onResult(false, "Please log in as a professional.")
            return
        }

        if (bookingId.isBlank()) {
            onResult(false, "Invalid booking ID.")
            return
        }

        val bookingRef = bookingsCollection.document(bookingId)
        val conversationRef = conversationsCollection.document(bookingId)

        db.runTransaction { transaction ->
            val bookingSnap = transaction.get(bookingRef)
            if (!bookingSnap.exists()) {
                throw FirebaseFirestoreException(
                    "Booking no longer exists.",
                    FirebaseFirestoreException.Code.NOT_FOUND
                )
            }

            val assignedProUid = bookingSnap.getString("professionalUid").orEmpty()
            if (assignedProUid != professional.uid) {
                throw FirebaseFirestoreException(
                    "You are not authorized to complete this booking.",
                    FirebaseFirestoreException.Code.PERMISSION_DENIED
                )
            }

            val customerUid = bookingSnap.getString("customerUid").orEmpty()
            val currentStatus = bookingSnap.getString("status").orEmpty()
            if (currentStatus != STATUS_ACCEPTED) {
                throw FirebaseFirestoreException(
                    "Only accepted bookings can be marked as completed.",
                    FirebaseFirestoreException.Code.FAILED_PRECONDITION
                )
            }

            val conversationSnap = transaction.get(conversationRef)

            transaction.update(bookingRef, "status", STATUS_COMPLETED)

            if (conversationSnap.exists()) {
                val convStatus = conversationSnap.getString("status").orEmpty()
                if (convStatus != ChatConversation.STATUS_CLOSED) {
                    transaction.update(conversationRef, "status", ChatConversation.STATUS_CLOSED)
                }
            } else if (customerUid.isNotBlank()) {
                val hydratedBooking = bookingSnap.toFirestoreRepairBookingOrNull()
                    ?.toRepairBooking()
                if (hydratedBooking != null) {
                    transaction.set(
                        conversationRef,
                        buildInitialConversationData(
                            booking = hydratedBooking,
                            status = ChatConversation.STATUS_CLOSED,
                            professionalNameOverride = professionalNameOverride
                        )
                    )
                }
            }

            null
        }
            .addOnSuccessListener {
                onResult(true, null)
            }
            .addOnFailureListener { exception ->
                android.util.Log.e(
                    "FirestoreBookingRepo",
                    "completeBookingAndCloseConversation failed for $bookingId",
                    exception
                )
                onResult(false, exception.message ?: "Could not complete booking.")
            }
    }

    private fun parseAndSortBookings(documents: List<DocumentSnapshot>): List<RepairBooking> {
        return documents.mapNotNull { document ->
            val firestoreBooking = document.toFirestoreRepairBookingOrNull()
                ?: return@mapNotNull null
            val sortTime = extractSortTimeMillis(document)
            sortTime to firestoreBooking.toRepairBooking()
        }
            .sortedByDescending { it.first }
            .map { it.second }
    }

    private fun extractSortTimeMillis(document: DocumentSnapshot): Long {
        return when (val raw = document.get("createdAt")) {
            is Timestamp -> raw.toDate().time
            is Date -> raw.time
            is Number -> raw.toLong()
            // Pending local serverTimestamp write before server ack should stay at top
            else -> Long.MAX_VALUE
        }
    }

    private fun DocumentSnapshot.toFirestoreRepairBookingOrNull(): FirestoreRepairBooking? {
        if (!exists()) return null

        val timestamp = when (val raw = get("createdAt")) {
            is Timestamp -> raw
            is Date -> Timestamp(raw)
            is Number -> Timestamp(Date(raw.toLong()))
            else -> null
        }

        return FirestoreRepairBooking(
            id = getString("id").orEmpty().ifBlank { id },
            customerUid = getString("customerUid").orEmpty(),
            professionalUid = getString("professionalUid").orEmpty(),
            customerName = getString("customerName").orEmpty(),
            phoneNumber = getString("phoneNumber").orEmpty(),
            address = getString("address").orEmpty(),
            preferredDate = getString("preferredDate").orEmpty(),
            problemDescription = getString("problemDescription").orEmpty(),
            providerName = getString("providerName").orEmpty(),
            providerPhone = getString("providerPhone").orEmpty(),
            providerRating = getDouble("providerRating") ?: 0.0,
            providerImage = getString("providerImage").orEmpty(),
            providerCategory = getString("providerCategory").orEmpty(),
            status = getString("status").orEmpty().ifBlank { STATUS_PENDING },
            createdAt = timestamp
        )
    }
}

fun FirestoreRepairBooking.toRepairBooking(): RepairBooking = RepairBooking(
    id = 0,
    firestoreId = id,
    customerName = customerName,
    phoneNumber = phoneNumber,
    address = address,
    preferredDate = preferredDate,
    problemDescription = problemDescription,
    providerName = providerName,
    providerPhone = providerPhone,
    providerRating = providerRating,
    providerImage = providerImage,
    providerCategory = providerCategory,
    professionalUid = professionalUid,
    customerUid = customerUid,
    status = status
)

fun RepairBookingEntity.toRepairBooking(): RepairBooking = RepairBooking(
    id = id,
    firestoreId = "",
    customerName = customerName,
    phoneNumber = phoneNumber,
    address = address,
    preferredDate = preferredDate,
    problemDescription = problemDescription,
    providerName = providerName,
    providerPhone = providerPhone,
    providerRating = providerRating,
    providerImage = providerImage,
    providerCategory = providerCategory,
    status = status
)