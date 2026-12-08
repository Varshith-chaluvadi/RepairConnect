
package com.example.repairconnect

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.data.FirestoreChatRepository
import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.CustomerAddress
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.screens.*
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import java.util.Locale

private val ProPurple = Color(0xFF7041B8)
private val ProBackground = Color(0xFFF8F5FC)

class ProfessionalMainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            var selectedTab by remember { mutableIntStateOf(0) }
            var accountPage by remember { mutableStateOf("account") }

            // Professional location navigation
            var locationPage by remember { mutableStateOf("home") }

            val auth = FirebaseAuth.getInstance()
            val db = FirebaseFirestore.getInstance()
            val context = this@ProfessionalMainActivity

            var uid by remember {
                mutableStateOf(auth.currentUser?.uid)
            }

            var professionalName by remember {
                mutableStateOf(
                    auth.currentUser?.displayName
                        ?: auth.currentUser?.email?.substringBefore("@")
                        ?: "Professional"
                )
            }

            var professionalEmail by remember {
                mutableStateOf(auth.currentUser?.email ?: "")
            }

            var professionalPhone by remember {
                mutableStateOf("")
            }

            var serviceLocation by remember {
                mutableStateOf("Tap to detect your current location")
            }

            var isGettingLocation by remember {
                mutableStateOf(false)
            }

            val firestoreBookingRepository = remember {
                FirestoreBookingRepository()
            }

            val firestoreChatRepository = remember {
                FirestoreChatRepository()
            }

            var proBookings by remember {
                mutableStateOf<List<RepairBooking>>(emptyList())
            }

            var selectedBookingDetails by remember {
                mutableStateOf<RepairBooking?>(null)
            }

            var proConversations by remember {
                mutableStateOf<List<ChatConversation>>(emptyList())
            }

            var hasLoadedConversations by remember {
                mutableStateOf(false)
            }

            var conversationsError by remember {
                mutableStateOf<String?>(null)
            }

            var activeConversation by remember {
                mutableStateOf<ChatConversation?>(null)
            }

            // Observe Firebase authentication
            DisposableEffect(auth) {
                val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                    uid = firebaseAuth.currentUser?.uid
                }

                auth.addAuthStateListener(authListener)

                onDispose {
                    auth.removeAuthStateListener(authListener)
                }
            }

            // Load professional profile
            LaunchedEffect(uid) {
                val currentUid = uid

                if (currentUid != null) {
                    db.collection("professionals")
                        .document(currentUid)
                        .get()
                        .addOnSuccessListener { document ->

                            professionalName =
                                document.getString("fullName")
                                    ?: professionalName

                            professionalEmail =
                                document.getString("email")
                                    ?: auth.currentUser?.email
                                            ?: ""

                            professionalPhone =
                                document.getString("phone")
                                    ?: document.getString("phoneNumber")
                                            ?: ""

                            serviceLocation =
                                document.getString("serviceLocation")
                                    ?: "Tap to detect your current location"
                        }
                }
            }

            // Listen to professional bookings and chat conversations
            DisposableEffect(uid) {
                val currentUid = uid
                var bookingListener: ListenerRegistration? = null
                var conversationListener: ListenerRegistration? = null

                if (currentUid != null) {
                    bookingListener =
                        firestoreBookingRepository.listenToProfessionalBookings(
                            onBookingsChanged = { bookings ->
                                proBookings = bookings
                            },
                            onError = { error ->
                                if (!error.isNullOrBlank()) {
                                    android.util.Log.e("ProBookings", error)

                                    Toast.makeText(
                                        context,
                                        "Could not load bookings: $error",
                                        Toast.LENGTH_LONG
                                    ).show()
                                }
                            }
                        )

                    conversationListener =
                        firestoreChatRepository.listenToConversations(
                            isProfessional = true,
                            onConversationsChanged = { conversations ->
                                proConversations = conversations
                                hasLoadedConversations = true
                                conversationsError = null
                            },
                            onError = { error ->
                                hasLoadedConversations = true
                                conversationsError = error
                                if (!error.isNullOrBlank()) {
                                    android.util.Log.e("ProChat", error)
                                }
                            }
                        )
                } else {
                    proBookings = emptyList()
                    proConversations = emptyList()
                    hasLoadedConversations = false
                    conversationsError = null
                    activeConversation = null
                }

                onDispose {
                    bookingListener?.remove()
                    conversationListener?.remove()
                }
            }

            LaunchedEffect(uid, proBookings, hasLoadedConversations) {
                if (uid != null && hasLoadedConversations && proBookings.isNotEmpty()) {
                    firestoreChatRepository.syncAcceptedBookingsConversations(
                        bookings = proBookings,
                        existingConversationIds = proConversations.map { it.conversationId }.toSet()
                    )
                }
            }

            // Back navigation
            BackHandler(
                enabled = activeConversation != null ||
                        locationPage != "home" ||
                        selectedBookingDetails != null ||
                        selectedTab != 0 ||
                        (selectedTab == 3 && accountPage != "account")
            ) {
                when {
                    activeConversation != null ->
                        activeConversation = null

                    locationPage == "add" ->
                        locationPage = "select"

                    locationPage == "select" ->
                        locationPage = "home"

                    selectedBookingDetails != null ->
                        selectedBookingDetails = null

                    selectedTab == 3 && accountPage == "password" ->
                        accountPage = "settings"

                    selectedTab == 3 && accountPage == "delete" ->
                        accountPage = "settings"

                    selectedTab == 3 && accountPage == "editProfile" ->
                        accountPage = "account"

                    selectedTab == 3 && accountPage != "account" ->
                        accountPage = "account"

                    selectedTab != 0 ->
                        selectedTab = 0
                }
            }

            fun navigateToWelcome() {
                startActivity(Intent(context, MainActivity::class.java))
                finish()
            }

            // Save professional profile
            fun saveProfessionalProfile(
                name: String,
                phone: String
            ) {
                val currentUid = uid

                if (currentUid == null) {
                    Toast.makeText(
                        context,
                        "Please sign in again.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                db.collection("professionals")
                    .document(currentUid)
                    .set(
                        mapOf(
                            "fullName" to name,
                            "phone" to phone
                        ),
                        SetOptions.merge()
                    )
                    .addOnSuccessListener {
                        professionalName = name
                        professionalPhone = phone
                        accountPage = "account"

                        Toast.makeText(
                            context,
                            "Profile updated successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { error ->
                        Toast.makeText(
                            context,
                            "Could not update profile: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            // Save detected current location
            fun saveProfessionalLocation(
                address: String,
                latitude: Double,
                longitude: Double
            ) {
                val currentUid = uid

                if (currentUid == null) {
                    isGettingLocation = false

                    Toast.makeText(
                        context,
                        "Please sign in again.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                db.collection("professionals")
                    .document(currentUid)
                    .set(
                        mapOf(
                            "serviceLocation" to address,
                            "latitude" to latitude,
                            "longitude" to longitude
                        ),
                        SetOptions.merge()
                    )
                    .addOnSuccessListener {
                        serviceLocation = address
                        isGettingLocation = false

                        Toast.makeText(
                            context,
                            "Current location saved!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { error ->
                        isGettingLocation = false

                        Toast.makeText(
                            context,
                            "Could not save location: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            // Convert coordinates into a readable address
            fun getReadableAddress(
                latitude: Double,
                longitude: Double
            ) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    Geocoder(context, Locale.getDefault())
                        .getFromLocation(latitude, longitude, 1) { addresses ->

                            val address = addresses.firstOrNull()
                                ?.getAddressLine(0)
                                ?: "Lat: $latitude, Lon: $longitude"

                            runOnUiThread {
                                saveProfessionalLocation(
                                    address,
                                    latitude,
                                    longitude
                                )
                            }
                        }
                } else {
                    Thread {
                        val address = try {
                            @Suppress("DEPRECATION")
                            Geocoder(context, Locale.getDefault())
                                .getFromLocation(latitude, longitude, 1)
                                ?.firstOrNull()
                                ?.getAddressLine(0)
                                ?: "Lat: $latitude, Lon: $longitude"
                        } catch (e: Exception) {
                            "Lat: $latitude, Lon: $longitude"
                        }

                        runOnUiThread {
                            saveProfessionalLocation(
                                address,
                                latitude,
                                longitude
                            )
                        }
                    }.start()
                }
            }

            // Detect current location
            fun detectCurrentLocation() {
                try {
                    val locationManager =
                        context.getSystemService(
                            Context.LOCATION_SERVICE
                        ) as LocationManager

                    val provider = when {
                        locationManager.isProviderEnabled(
                            LocationManager.NETWORK_PROVIDER
                        ) -> LocationManager.NETWORK_PROVIDER

                        locationManager.isProviderEnabled(
                            LocationManager.GPS_PROVIDER
                        ) -> LocationManager.GPS_PROVIDER

                        else -> null
                    }

                    if (provider == null) {
                        isGettingLocation = false

                        Toast.makeText(
                            context,
                            "Please turn on your device location.",
                            Toast.LENGTH_LONG
                        ).show()
                        return
                    }

                    locationManager.getCurrentLocation(
                        provider,
                        null,
                        context.mainExecutor
                    ) { location ->

                        if (location == null) {
                            isGettingLocation = false

                            Toast.makeText(
                                context,
                                "Unable to detect location. Please try again.",
                                Toast.LENGTH_LONG
                            ).show()
                        } else {
                            getReadableAddress(
                                location.latitude,
                                location.longitude
                            )
                        }
                    }
                } catch (error: SecurityException) {
                    isGettingLocation = false

                    Toast.makeText(
                        context,
                        "Location permission is required.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            val locationPermissionLauncher =
                rememberLauncherForActivityResult(
                    ActivityResultContracts.RequestMultiplePermissions()
                ) { permissions ->

                    val granted =
                        permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

                    if (granted) {
                        detectCurrentLocation()
                    } else {
                        isGettingLocation = false

                        Toast.makeText(
                            context,
                            "Please allow location permission.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }

            fun requestCurrentLocation() {
                isGettingLocation = true

                val fineGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_FINE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                val coarseGranted =
                    ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ) == PackageManager.PERMISSION_GRANTED

                if (fineGranted || coarseGranted) {
                    detectCurrentLocation()
                } else {
                    locationPermissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            }

            // Select an address already saved by the professional
            fun selectProfessionalAddress(
                address: CustomerAddress
            ) {
                val currentUid = uid

                if (currentUid == null) {
                    Toast.makeText(
                        context,
                        "Please sign in again.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val addressCollection = db.collection("professionals")
                    .document(currentUid)
                    .collection("savedAddresses")

                addressCollection.get()
                    .addOnSuccessListener { snapshot ->

                        val batch = db.batch()

                        snapshot.documents.forEach { document ->
                            batch.update(
                                document.reference,
                                "isSelected",
                                document.id == address.id
                            )
                        }

                        batch.set(
                            db.collection("professionals")
                                .document(currentUid),
                            mapOf(
                                "selectedAddressId" to address.id,
                                "selectedAddressName" to address.addressName,
                                "serviceLocation" to address.fullAddress,
                                "selectedAddressPhone" to address.phoneNumber,
                                "latitude" to address.latitude,
                                "longitude" to address.longitude
                            ),
                            SetOptions.merge()
                        )

                        batch.commit()
                            .addOnSuccessListener {
                                serviceLocation = address.fullAddress
                                locationPage = "home"

                                Toast.makeText(
                                    context,
                                    "Professional location updated!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                            .addOnFailureListener { error ->
                                Toast.makeText(
                                    context,
                                    "Could not update location: ${error.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                    .addOnFailureListener { error ->
                        Toast.makeText(
                            context,
                            "Could not load saved addresses: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            // Change password using Firebase re-authentication
            fun updateProfessionalPassword(
                currentPassword: String,
                newPassword: String
            ) {
                val user = auth.currentUser
                val email = user?.email

                if (user == null || email == null) {
                    Toast.makeText(
                        context,
                        "Please sign in again.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }

                val credential = EmailAuthProvider.getCredential(
                    email,
                    currentPassword
                )

                user.reauthenticate(credential)
                    .addOnSuccessListener {
                        user.updatePassword(newPassword)
                            .addOnSuccessListener {
                                Toast.makeText(
                                    context,
                                    "Password updated successfully!",
                                    Toast.LENGTH_LONG
                                ).show()

                                accountPage = "account"
                            }
                            .addOnFailureListener { error ->
                                Toast.makeText(
                                    context,
                                    "Password update failed: ${error.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                    .addOnFailureListener {
                        Toast.makeText(
                            context,
                            "Current password is incorrect. Please try again.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            // Delete professional account and profile
            fun deleteProfessionalAccount() {
                val user = auth.currentUser
                val professionalUid = user?.uid

                if (user == null || professionalUid == null) {
                    Toast.makeText(
                        context,
                        "Please sign in again.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }

                user.delete()
                    .addOnSuccessListener {
                        db.collection("professionals")
                            .document(professionalUid)
                            .delete()
                            .addOnSuccessListener {
                                auth.signOut()

                                Toast.makeText(
                                    context,
                                    "Professional account deleted.",
                                    Toast.LENGTH_LONG
                                ).show()

                                navigateToWelcome()
                            }
                            .addOnFailureListener { error ->
                                auth.signOut()

                                Toast.makeText(
                                    context,
                                    "Account deleted, but profile cleanup failed: ${error.message}",
                                    Toast.LENGTH_LONG
                                ).show()

                                navigateToWelcome()
                            }
                    }
                    .addOnFailureListener { error ->
                        Toast.makeText(
                            context,
                            "Could not delete account. You may need to sign in again. ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }

            // Accept booking and activate conversation
            val acceptBookingAction: (RepairBooking) -> Unit = { booking ->
                firestoreBookingRepository.acceptBookingAndActivateConversation(
                    booking = booking,
                    professionalNameOverride = professionalName
                ) { success, error ->

                    Toast.makeText(
                        context,
                        if (success) {
                            "Booking accepted! Chat is now open."
                        } else {
                            error ?: "Could not accept booking."
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            // Complete booking and close conversation
            val completeBookingAction: (RepairBooking) -> Unit = { booking ->
                firestoreBookingRepository.completeBookingAndCloseConversation(
                    bookingId = booking.firestoreId,
                    professionalNameOverride = professionalName
                ) { success, error ->

                    Toast.makeText(
                        context,
                        if (success) {
                            "Booking marked as completed! Messaging is now closed."
                        } else {
                            error ?: "Could not complete booking."
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            // Booking details dialog
            selectedBookingDetails?.let { currentDetail ->

                val liveDetail = proBookings.firstOrNull {
                    it.firestoreId == currentDetail.firestoreId
                } ?: currentDetail

                ProBookingDetailsDialog(
                    booking = liveDetail,
                    onDismiss = {
                        selectedBookingDetails = null
                    },
                    onAccept = {
                        acceptBookingAction(liveDetail)
                    },
                    onComplete = {
                        completeBookingAction(liveDetail)
                    }
                )
            }

            val currentChat = activeConversation
            if (currentChat != null) {
                ChatScreen(
                    initialConversation = currentChat,
                    currentUserUid = uid.orEmpty(),
                    currentUserName = professionalName,
                    isProfessional = true,
                    chatRepository = firestoreChatRepository,
                    onBack = {
                        activeConversation = null
                        selectedTab = 2
                    }
                )
            } else {
                val totalUnreadMessages = proConversations.sumOf {
                    it.unreadCountForProfessional
                }

                Scaffold(
                    containerColor = ProBackground,
                    bottomBar = {
                        ProBottomNavigation(
                            selectedTab = selectedTab,
                            onTabSelected = {
                                selectedTab = it

                                // Return to the home page when changing tabs
                                locationPage = "home"

                                if (it == 3) {
                                    accountPage = "account"
                                }
                            },
                            unreadMessagesCount = totalUnreadMessages
                        )
                    }
                ) { padding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .background(ProBackground)
                    ) {

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .weight(1f)
                        ) {

                            when (selectedTab) {

                                // HOME AND LOCATION SCREENS
                                0 -> {
                                    when (locationPage) {

                                        "home" -> ProHomeScreen(
                                            professionalName = professionalName,
                                            currentLocation = serviceLocation,
                                            isGettingLocation = isGettingLocation,
                                            onLocationClick = {
                                                locationPage = "select"
                                            },
                                            modifier = Modifier.fillMaxSize(),
                                            onBookingsClick = {
                                                selectedTab = 1
                                            },
                                            onServicesClick = {
                                                selectedTab = 3
                                                accountPage = "services"
                                            },
                                            onMessagesClick = {
                                                selectedTab = 2
                                            },
                                            onProfileClick = {
                                                selectedTab = 3
                                                accountPage = "account"
                                            }
                                        )

                                        "select" -> ProfessionalSelectLocationScreen(
                                            onBack = {
                                                locationPage = "home"
                                            },
                                            onAddressSelected = { address ->
                                                selectProfessionalAddress(address)
                                            },
                                            onAddAddress = {
                                                locationPage = "add"
                                            },
                                            onUseCurrentLocation = {
                                                locationPage = "home"
                                                requestCurrentLocation()
                                            },
                                            currentLocation = serviceLocation
                                        )

                                        "add" -> ProfessionalAddAddressScreen(
                                            onBack = {
                                                locationPage = "select"
                                            },
                                            onAddressSaved = { address ->
                                                selectProfessionalAddress(address)
                                            }
                                        )
                                    }
                                }

                                // BOOKINGS
                                1 -> ProBookingsScreen(
                                    bookings = proBookings,
                                    onAcceptBooking = acceptBookingAction,
                                    onCompleteBooking = completeBookingAction,
                                    onViewDetails = { booking ->
                                        selectedBookingDetails = booking
                                    }
                                )

                                // MESSAGES
                                2 -> MessagesScreen(
                                    conversations = proConversations,
                                    isProfessional = true,
                                    errorMessage = conversationsError,
                                    onConversationClick = { conversation ->
                                        activeConversation = conversation
                                    }
                                )

                                // ACCOUNT
                                3 -> {
                                    when (accountPage) {

                                        "account" -> ProSettingsScreen(
                                            onSettingsClick = {
                                                accountPage = "settings"
                                            },
                                            onEditProfile = {
                                                accountPage = "editProfile"
                                            },
                                            onMyBookings = {
                                                selectedTab = 1
                                            },
                                            onMyServices = {
                                                accountPage = "services"
                                            },
                                            onLogout = {
                                                auth.signOut()
                                                navigateToWelcome()
                                            }
                                        )

                                        "editProfile" -> ProfessionalEditProfileScreen(
                                            currentName = professionalName,
                                            currentEmail = professionalEmail,
                                            currentPhone = professionalPhone,
                                            onBack = {
                                                accountPage = "account"
                                            },
                                            onSave = { name, phone ->
                                                saveProfessionalProfile(name, phone)
                                            }
                                        )

                                        "settings" -> ProAccountSettingsScreen(
                                            onBack = {
                                                accountPage = "account"
                                            },
                                            onChangePassword = {
                                                accountPage = "password"
                                            },
                                            onDeleteAccount = {
                                                accountPage = "delete"
                                            }
                                        )

                                        "services" -> ProfessionalServicesScreen(
                                            onBack = {
                                                accountPage = "account"
                                            }
                                        )

                                        "password" -> ChangePasswordScreen(
                                            onBack = {
                                                accountPage = "settings"
                                            },
                                            onSave = { current, new ->
                                                updateProfessionalPassword(current, new)
                                            }
                                        )

                                        "delete" -> DeleteAccountScreen(
                                            onBack = {
                                                accountPage = "settings"
                                            },
                                            onDeleteAccount = {
                                                deleteProfessionalAccount()
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProPlaceholderScreen(
    title: String,
    subtitle: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = title,
            color = ProPurple,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = subtitle,
            color = Color.Gray
        )
    }
}

@Composable
private fun ProBookingDetailsDialog(
    booking: RepairBooking,
    onDismiss: () -> Unit,
    onAccept: () -> Unit,
    onComplete: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Booking Details",
                color = ProPurple,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ProDetailLine("Status", booking.status)
                ProDetailLine("Customer", booking.customerName)
                ProDetailLine("Phone", booking.phoneNumber)
                ProDetailLine("Date", booking.preferredDate)
                ProDetailLine("Address", booking.address)
                ProDetailLine("Service", booking.providerCategory)
                ProDetailLine("Problem", booking.problemDescription)
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (booking.status == FirestoreBookingRepository.STATUS_PENDING) {
                    Button(
                        onClick = onAccept,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProPurple
                        )
                    ) {
                        Text("Accept")
                    }
                } else if (booking.status == FirestoreBookingRepository.STATUS_ACCEPTED) {
                    Button(
                        onClick = onComplete,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF15803D)
                        )
                    ) {
                        Text("Complete")
                    }
                }

                TextButton(onClick = onDismiss) {
                    Text("Close", color = ProPurple)
                }
            }
        }
    )
}

@Composable
private fun ProDetailLine(
    label: String,
    value: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.Gray
        )

        Text(
            text = value.ifBlank { "Not provided" },
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF24202B)
        )
    }
}