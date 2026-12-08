
package com.example.repairconnect

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import androidx.credentials.exceptions.GetCredentialException
import com.example.repairconnect.data.BookingRepository
import com.example.repairconnect.data.CustomerAddressRepository
import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.data.FirestoreChatRepository
import com.example.repairconnect.data.RepairConnectDatabase
import com.example.repairconnect.data.toRepairBooking
import com.example.repairconnect.model.ChatConversation
import com.example.repairconnect.model.CustomerAddress
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairCategory
import com.example.repairconnect.screens.*
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.app.Activity
import android.content.Intent
import androidx.compose.ui.platform.LocalContext

class MainActivity : ComponentActivity() {

    private val database by lazy {
        RepairConnectDatabase.getDatabase(this)
    }

    private val bookingRepository by lazy {
        BookingRepository(database.bookingDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            RepairConnectApp()
        }
    }
}

val PrimaryBlue = Color(0xFF2563EB)
private val BackgroundColor = Color(0xFFF5F7FB)

@Composable
fun RepairConnectApp() {

    val context = LocalContext.current
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var currentScreen by remember {
        mutableStateOf("splash")
    }

    val activityContext = LocalContext.current

    LaunchedEffect(currentScreen) {
        if (currentScreen == "professionalHome") {
            activityContext.startActivity(
                Intent(
                    activityContext,
                    ProfessionalMainActivity::class.java
                )
            )

            (activityContext as? Activity)?.finish()
        }
    }

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    var selectedRole by remember {
        mutableStateOf("customer")
    }

    var currentUserName by remember {
        mutableStateOf("there")
    }

    var selectedBooking by remember {
        mutableStateOf<RepairBooking?>(null)
    }

    var editName by remember {
        mutableStateOf("")
    }

    var editEmail by remember {
        mutableStateOf("")
    }

    var editPhone by remember {
        mutableStateOf("")
    }

    // SELECTED CUSTOMER ADDRESS
    var selectedCustomerAddress by remember {
        mutableStateOf<CustomerAddress?>(null)
    }

    // PERSISTENT CURRENT DEVICE LOCATION
    var detectedCurrentLocation by remember {
        mutableStateOf("")
    }

    val scope = rememberCoroutineScope()

    val database = remember {
        RepairConnectDatabase.getDatabase(context)
    }

    val bookingRepository = remember {
        BookingRepository(database.bookingDao())
    }

    val firestoreBookingRepository = remember {
        FirestoreBookingRepository()
    }

    val firestoreChatRepository = remember {
        FirestoreChatRepository()
    }

    val addressRepository = remember {
        CustomerAddressRepository()
    }

    val credentialManager = remember {
        CredentialManager.create(context)
    }

    var currentUserUid by remember {
        mutableStateOf(auth.currentUser?.uid)
    }

    var firestoreBookings by remember {
        mutableStateOf<List<RepairBooking>>(emptyList())
    }

    var customerConversations by remember {
        mutableStateOf<List<ChatConversation>>(emptyList())
    }

    var hasLoadedConversations by remember {
        mutableStateOf(false)
    }

    var conversationsError by remember {
        mutableStateOf<String?>(null)
    }

    var selectedConversation by remember {
        mutableStateOf<ChatConversation?>(null)
    }

    val savedBookings by bookingRepository
        .getAllBookings()
        .collectAsState(initial = emptyList())

    val allCustomerBookings = remember(firestoreBookings, savedBookings) {
        firestoreBookings + savedBookings.map { it.toRepairBooking() }
    }

    DisposableEffect(auth) {
        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            currentUserUid = firebaseAuth.currentUser?.uid
        }
        auth.addAuthStateListener(authListener)
        onDispose {
            auth.removeAuthStateListener(authListener)
        }
    }

    // LISTEN TO THE CUSTOMER'S SAVED ADDRESSES AND LIVE FIRESTORE BOOKINGS
    // This keeps the selected address and booking statuses updated from Firebase.

    DisposableEffect(currentUserUid) {

        val uid = currentUserUid

        var addressListener: ListenerRegistration? = null
        var bookingListener: ListenerRegistration? = null
        var conversationListener: ListenerRegistration? = null

        if (uid != null) {

            addressListener = addressRepository.listenToAddresses(
                onAddressesChanged = { addresses ->

                    val selectedAddress = addresses.firstOrNull { it.isSelected }

                    selectedCustomerAddress = selectedAddress
                },
                onError = { error ->

                    if (error != null) {
                        android.util.Log.e(
                            "CustomerAddresses",
                            error
                        )
                    }
                }
            )

            bookingListener = firestoreBookingRepository.listenToCustomerBookings(
                onBookingsChanged = { bookings ->
                    firestoreBookings = bookings
                },
                onError = { error ->
                    if (error != null) {
                        android.util.Log.e(
                            "CustomerBookings",
                            error
                        )
                    }
                }
            )

            conversationListener = firestoreChatRepository.listenToConversations(
                isProfessional = false,
                onConversationsChanged = { conversations ->
                    customerConversations = conversations
                    hasLoadedConversations = true
                    conversationsError = null
                },
                onError = { error ->
                    hasLoadedConversations = true
                    conversationsError = error
                    if (error != null) {
                        android.util.Log.e("CustomerChat", error)
                    }
                }
            )
        } else {
            selectedCustomerAddress = null
            firestoreBookings = emptyList()
            customerConversations = emptyList()
            hasLoadedConversations = false
            conversationsError = null
            selectedConversation = null
        }

        onDispose {
            addressListener?.remove()
            bookingListener?.remove()
            conversationListener?.remove()
        }
    }

    LaunchedEffect(currentUserUid, firestoreBookings, hasLoadedConversations) {
        if (currentUserUid != null && hasLoadedConversations && firestoreBookings.isNotEmpty()) {
            firestoreChatRepository.syncAcceptedBookingsConversations(
                bookings = firestoreBookings,
                existingConversationIds = customerConversations.map { it.conversationId }.toSet()
            )
        }
    }

    val submitBookingAction: (RepairBooking, (Boolean, String?) -> Unit) -> Unit = { booking, onResult ->
        firestoreBookingRepository.addBooking(booking) { success, error ->
            if (!success) {
                Toast.makeText(
                    context,
                    error ?: "Could not submit booking.",
                    Toast.LENGTH_LONG
                ).show()
            }
            onResult(success, error)
        }
    }

    val cancelBookingAction: (RepairBooking) -> Unit = { booking ->
        if (booking.firestoreId.isNotBlank()) {
            firestoreBookingRepository.updateBookingStatus(
                bookingId = booking.firestoreId,
                newStatus = FirestoreBookingRepository.STATUS_CANCELLED
            ) { success, error ->
                if (!success) {
                    Toast.makeText(
                        context,
                        error ?: "Unable to cancel booking.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        } else if (booking.id > 0) {
            scope.launch {
                bookingRepository.cancelBooking(booking.id)
            }
        }
    }

    // GOOGLE SIGN-IN
    val googleSignIn: () -> Unit = {

        scope.launch {

            try {

                val googleSignInOption =
                    GetSignInWithGoogleOption.Builder(
                        context.getString(R.string.default_web_client_id)
                    ).build()

                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleSignInOption)
                    .build()

                val result = credentialManager.getCredential(
                    context = context,
                    request = request
                )

                val credential = result.credential

                if (
                    credential is CustomCredential &&
                    credential.type ==
                    GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
                ) {

                    val googleCredential =
                        GoogleIdTokenCredential.createFrom(
                            credential.data
                        )

                    val firebaseCredential =
                        GoogleAuthProvider.getCredential(
                            googleCredential.idToken,
                            null
                        )

                    auth.signInWithCredential(firebaseCredential)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                val user = auth.currentUser

                                if (user != null) {

                                    val collection =
                                        if (selectedRole == "professional") {
                                            "professionals"
                                        } else {
                                            "users"
                                        }

                                    val profileData = hashMapOf(
                                        "fullName" to (user.displayName ?: ""),
                                        "email" to (user.email ?: ""),
                                        "phone" to "",
                                        "role" to selectedRole
                                    )

                                    db.collection(collection)
                                        .document(user.uid)
                                        .get()
                                        .addOnSuccessListener { document ->

                                            if (document.exists()) {

                                                currentScreen =
                                                    if (selectedRole == "professional") {
                                                        "professionalHome"
                                                    } else {
                                                        "home"
                                                    }

                                            } else {

                                                db.collection(collection)
                                                    .document(user.uid)
                                                    .set(profileData)
                                                    .addOnSuccessListener {

                                                        currentScreen =
                                                            if (selectedRole == "professional") {
                                                                "professionalHome"
                                                            } else {
                                                                "home"
                                                            }
                                                    }
                                                    .addOnFailureListener { exception ->

                                                        auth.signOut()

                                                        Toast.makeText(
                                                            context,
                                                            "Unable to save profile: ${exception.message}",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                            }
                                        }
                                        .addOnFailureListener { exception ->

                                            auth.signOut()

                                            Toast.makeText(
                                                context,
                                                "Unable to verify account: ${exception.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                }

                            } else {

                                Toast.makeText(
                                    context,
                                    task.exception?.message
                                        ?: "Google sign-in failed.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }

                } else {

                    Toast.makeText(
                        context,
                        "Invalid Google account credential.",
                        Toast.LENGTH_LONG
                    ).show()
                }

            } catch (e: GetCredentialException) {

                android.util.Log.e(
                    "GoogleSignIn",
                    "Credential Manager error",
                    e
                )

                Toast.makeText(
                    context,
                    "Google Sign-In error: ${e.javaClass.simpleName}: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()

            } catch (e: Exception) {

                android.util.Log.e(
                    "GoogleSignIn",
                    "Unexpected Google Sign-In error",
                    e
                )

                Toast.makeText(
                    context,
                    "Google Sign-In failed: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // BACK BUTTON
    BackHandler(enabled = currentScreen != "splash") {

        when (currentScreen) {

            "selectLocation" -> {
                currentScreen = "home"
            }

            "addAddress" -> {
                currentScreen = "selectLocation"
            }

            "editProfile" -> {
                selectedTab = 3
                currentScreen = "home"
            }

            "login" -> {
                currentScreen = "welcome"
            }

            "changePassword" -> {
                currentScreen = "accountSettings"
            }

            "deleteAccount" -> {
                currentScreen = "accountSettings"
            }

            "accountSettings" -> {
                selectedTab = 3
                currentScreen = "home"
            }

            "bookingDetails" -> {
                selectedTab = 1
                currentScreen = "home"
            }

            "chat" -> {
                selectedConversation = null
                selectedTab = 2
                currentScreen = "home"
            }

            "professionalHome" -> {
                auth.signOut()
                currentScreen = "welcome"
            }

            "professionalServices" -> {
                currentScreen = "professionalHome"
            }

            else -> {
                if (selectedTab != 0) {
                    selectedTab = 0
                }
            }
        }
    }

    // SPLASH SCREEN
    LaunchedEffect(Unit) {

        delay(2000)

        val user = auth.currentUser

        if (user != null) {

            db.collection("professionals")
                .document(user.uid)
                .get()
                .addOnSuccessListener { professionalDocument ->

                    if (professionalDocument.exists()) {
                        selectedRole = "professional"
                        currentScreen = "professionalHome"
                    } else {
                        selectedRole = "customer"
                        currentScreen = "home"
                    }
                }
                .addOnFailureListener {
                    selectedRole = "customer"
                    currentScreen = "home"
                }

        } else {
            currentScreen = "welcome"
        }
    }

    // LOAD CUSTOMER NAME
    LaunchedEffect(currentUserUid) {

        val user = auth.currentUser

        if (user != null) {

            currentUserName = user.displayName
                ?: user.email?.substringBefore("@")
                        ?: "there"

            db.collection("users")
                .document(user.uid)
                .get()
                .addOnSuccessListener { document ->

                    val savedName = document.getString("fullName")

                    if (!savedName.isNullOrBlank()) {
                        currentUserName = savedName
                    }
                }
        } else {
            currentUserName = "there"
        }
    }

    MaterialTheme {

        // SPLASH
        if (currentScreen == "splash") {

            SplashScreen()
        }

        // WELCOME / ROLE SELECTION
        else if (currentScreen == "welcome") {

            WelcomeScreen(
                onCustomerClick = {
                    selectedRole = "customer"
                    currentScreen = "login"
                },
                onProfessionalClick = {
                    selectedRole = "professional"
                    currentScreen = "login"
                }
            )
        }

        // CUSTOMER AND PROFESSIONAL AUTHENTICATION
        else if (currentScreen == "login") {

            AuthenticationScreen(
                role = selectedRole,

                onBack = {
                    currentScreen = "welcome"
                },

                // EMAIL SIGN-IN
                onSignIn = { email, password, onResult ->

                    auth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                val user = auth.currentUser

                                if (user == null) {

                                    onResult("Login failed. Please try again.")

                                } else {

                                    val collection =
                                        if (selectedRole == "professional") {
                                            "professionals"
                                        } else {
                                            "users"
                                        }

                                    db.collection(collection)
                                        .document(user.uid)
                                        .get()
                                        .addOnSuccessListener { document ->

                                            if (document.exists()) {

                                                onResult(null)

                                                currentScreen =
                                                    if (selectedRole == "professional") {
                                                        "professionalHome"
                                                    } else {
                                                        "home"
                                                    }

                                            } else {

                                                auth.signOut()

                                                onResult(
                                                    if (selectedRole == "professional") {
                                                        "No professional account found for this email."
                                                    } else {
                                                        "No customer account found for this email."
                                                    }
                                                )
                                            }
                                        }
                                        .addOnFailureListener {

                                            auth.signOut()

                                            onResult(
                                                "Unable to verify account."
                                            )
                                        }
                                }

                            } else {

                                onResult(
                                    task.exception?.message
                                        ?: "Invalid email or password."
                                )
                            }
                        }
                },

                // EMAIL SIGN-UP
                onSignUp = {
                        fullName, email, phone, password, onResult ->

                    auth.createUserWithEmailAndPassword(email, password)
                        .addOnCompleteListener { task ->

                            if (task.isSuccessful) {

                                val user = auth.currentUser

                                if (user != null) {

                                    val profileData = hashMapOf(
                                        "fullName" to fullName,
                                        "email" to email,
                                        "phone" to phone
                                    )

                                    val collection =
                                        if (selectedRole == "professional") {
                                            "professionals"
                                        } else {
                                            "users"
                                        }

                                    if (selectedRole == "professional") {
                                        profileData["role"] = "professional"
                                    }

                                    user.updateProfile(
                                        com.google.firebase.auth
                                            .userProfileChangeRequest {
                                                displayName = fullName
                                            }
                                    ).addOnCompleteListener {

                                        db.collection(collection)
                                            .document(user.uid)
                                            .set(profileData)
                                            .addOnSuccessListener {

                                                onResult(null)

                                                Toast.makeText(
                                                    context,
                                                    if (selectedRole == "professional") {
                                                        "Professional account created successfully!"
                                                    } else {
                                                        "Account created successfully!"
                                                    },
                                                    Toast.LENGTH_LONG
                                                ).show()

                                                currentScreen =
                                                    if (selectedRole == "professional") {
                                                        "professionalHome"
                                                    } else {
                                                        "home"
                                                    }
                                            }
                                            .addOnFailureListener { exception ->

                                                onResult(
                                                    "Failed to save profile: ${exception.message}"
                                                )
                                            }
                                    }

                                } else {

                                    onResult(
                                        "Account created, but user details could not be loaded."
                                    )
                                }

                            } else {

                                onResult(
                                    task.exception?.message
                                        ?: "Account creation failed."
                                )
                            }
                        }
                },

                // GOOGLE SIGN-IN BUTTON
                onGoogleSignIn = {
                    googleSignIn()
                }
            )
        }

        // PROFESSIONAL DASHBOARD
        else if (currentScreen == "professionalHome") {

            ProfessionalDashboardScreen(

                professionalName = auth.currentUser?.displayName
                    ?: auth.currentUser?.email?.substringBefore("@")
                    ?: "Professional",

                onBookingsClick = {
                    currentScreen = "professionalBookings"
                },

                onServicesClick = {
                    currentScreen = "professionalServices"
                },

                onProfileClick = {
                    currentScreen = "professionalProfile"
                },

                onMessagesClick = {
                    currentScreen = "professionalMessages"
                },

                onLogout = {
                    auth.signOut()
                    currentScreen = "welcome"
                    selectedTab = 0
                }
            )
        }

        // PROFESSIONAL SERVICES SCREEN
        else if (currentScreen == "professionalServices") {

            ProfessionalServicesScreen(
                onBack = {
                    currentScreen = "professionalHome"
                }
            )
        }

        // SELECT LOCATION SCREEN
        else if (currentScreen == "selectLocation") {

            SelectLocationScreen(

                onBack = {
                    currentScreen = "home"
                },

                onAddressSelected = { address ->

                    addressRepository.selectAddress(address) { success, error ->

                        if (success) {

                            selectedCustomerAddress = address.copy(
                                isSelected = true
                            )

                            currentScreen = "home"

                        } else {

                            Toast.makeText(
                                context,
                                error ?: "Unable to select address.",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                },

                onAddAddress = {
                    currentScreen = "addAddress"
                },

                onUseCurrentLocation = { location ->

                    detectedCurrentLocation = location

                    // Give the newly detected GPS location priority
                    selectedCustomerAddress = null

                    // Return to Home
                    currentScreen = "home"
                }
            )
        }

        // ADD ADDRESS SCREEN
        else if (currentScreen == "addAddress") {

            AddAddressScreen(

                onBack = {
                    currentScreen = "selectLocation"
                },

                onAddressSaved = {
                    currentScreen = "selectLocation"
                }
            )
        }

        // EDIT PROFILE
        else if (currentScreen == "editProfile") {

            EditProfileScreen(

                currentName = editName,
                currentEmail = editEmail,
                currentPhone = editPhone,

                onBack = {
                    selectedTab = 3
                    currentScreen = "home"
                },

                onSave = { newName, newPhone ->

                    val user = auth.currentUser

                    if (user != null) {

                        val updatedData = hashMapOf(
                            "fullName" to newName,
                            "phone" to newPhone
                        )

                        db.collection("users")
                            .document(user.uid)
                            .update(updatedData as Map<String, Any>)
                            .addOnSuccessListener {

                                user.updateProfile(
                                    com.google.firebase.auth
                                        .userProfileChangeRequest {
                                            displayName = newName
                                        }
                                ).addOnCompleteListener {

                                    Toast.makeText(
                                        context,
                                        "Profile updated successfully!",
                                        Toast.LENGTH_SHORT
                                    ).show()

                                    currentScreen = "home"
                                }
                            }
                            .addOnFailureListener { exception ->

                                Toast.makeText(
                                    context,
                                    "Failed to update profile: ${exception.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                    }
                }
            )
        }

        // SETTINGS
        else if (currentScreen == "settings") {

            SettingsScreen(
                onBack = {
                    selectedTab = 3
                    currentScreen = "home"
                }
            )
        }

        // ACCOUNT SETTINGS
        else if (currentScreen == "accountSettings") {

            AccountSettingsScreen(

                onBack = {
                    selectedTab = 3
                    currentScreen = "home"
                },

                onChangePassword = {
                    currentScreen = "changePassword"
                },

                onDeleteAccount = {
                    currentScreen = "deleteAccount"
                }
            )
        }

        // CHANGE PASSWORD
        else if (currentScreen == "changePassword") {

            ChangePasswordScreen(

                onBack = {
                    currentScreen = "accountSettings"
                },

                onSave = { currentPassword, newPassword ->

                    val user = auth.currentUser

                    if (user != null && user.email != null) {

                        val credential = EmailAuthProvider.getCredential(
                            user.email!!,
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

                                        currentScreen = "accountSettings"
                                    }
                                    .addOnFailureListener { exception ->

                                        Toast.makeText(
                                            context,
                                            exception.message
                                                ?: "Failed to update password.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                            }
                            .addOnFailureListener {

                                Toast.makeText(
                                    context,
                                    "Current password is incorrect.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }

                    } else {

                        Toast.makeText(
                            context,
                            "Please log in again.",
                            Toast.LENGTH_LONG
                        ).show()

                        currentScreen = "login"
                    }
                }
            )
        }

        // DELETE ACCOUNT
        else if (currentScreen == "deleteAccount") {

            DeleteAccountScreen(

                onBack = {
                    currentScreen = "accountSettings"
                },

                onDeleteAccount = {
                    // Account deletion will be connected separately.
                }
            )
        }

        // BOOKING DETAILS
        else if (currentScreen == "bookingDetails") {

            val liveBooking = selectedBooking?.let { current ->
                if (current.firestoreId.isNotBlank()) {
                    allCustomerBookings.firstOrNull {
                        it.firestoreId == current.firestoreId
                    } ?: current
                } else {
                    allCustomerBookings.firstOrNull {
                        it.id == current.id && it.firestoreId.isBlank()
                    } ?: current
                }
            }

            liveBooking?.let { booking ->

                BookingDetailsScreen(

                    booking = booking,

                    onBack = {
                        selectedTab = 1
                        currentScreen = "home"
                    },

                    onCancelBooking = { targetBooking ->
                        cancelBookingAction(targetBooking)
                        selectedTab = 1
                        currentScreen = "home"
                    }
                )
            }
        }

        // SAVED PROFESSIONALS
        else if (currentScreen == "savedProfessionals") {

            SavedProfessionalsScreen(

                onBack = {
                    selectedTab = 3
                    currentScreen = "home"
                },

                onBookingSubmit = submitBookingAction
            )
        }

        // CUSTOMER CHAT CONVERSATION
        else if (currentScreen == "chat" && selectedConversation != null) {

            ChatScreen(
                initialConversation = selectedConversation!!,
                currentUserUid = currentUserUid.orEmpty(),
                currentUserName = currentUserName,
                isProfessional = false,
                chatRepository = firestoreChatRepository,
                onBack = {
                    selectedConversation = null
                    selectedTab = 2
                    currentScreen = "home"
                }
            )
        }

        // CUSTOMER MAIN APP
        else {

            val totalUnreadMessages = customerConversations.sumOf {
                it.unreadCountForCustomer
            }

            Scaffold(

                containerColor = BackgroundColor,

                bottomBar = {

                    NavigationBar(
                        containerColor = Color.White
                    ) {

                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            icon = { Text("🏠") },
                            label = { Text("Home") }
                        )

                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            icon = { Text("📋") },
                            label = { Text("Bookings") }
                        )

                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = { selectedTab = 2 },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (totalUnreadMessages > 0) {
                                            Badge {
                                                Text(
                                                    text = if (totalUnreadMessages > 99) "99+" else totalUnreadMessages.toString()
                                                )
                                            }
                                        }
                                    }
                                ) {
                                    Text("💬")
                                }
                            },
                            label = { Text("Messages") }
                        )

                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 },
                            icon = { Text("👤") },
                            label = { Text("Account") }
                        )
                    }
                }

            ) { padding ->

                // HOME TAB
                if (selectedTab == 0) {

                    HomeScreen(

                        userName = currentUserName,

                        currentLocation =
                            selectedCustomerAddress?.fullAddress
                                ?: detectedCurrentLocation.ifBlank {
                                    "Add your location"
                                },

                        onCurrentLocationDetected = { location ->
                            detectedCurrentLocation = location
                        },

                        onLocationClick = {
                            currentScreen = "selectLocation"
                        },

                        modifier = Modifier.padding(padding),

                        onBookingSubmit = submitBookingAction
                    )
                }

                // BOOKINGS TAB
                else if (selectedTab == 1) {

                    BookingsScreen(

                        bookings = allCustomerBookings,

                        onCancelBooking = cancelBookingAction,

                        onViewDetails = { booking ->

                            selectedBooking = booking
                            currentScreen = "bookingDetails"
                        },

                        modifier = Modifier.padding(padding)
                    )
                }

                // PROFILE TAB
                else if (selectedTab == 3) {

                    ProfileScreen(

                        onLogout = {
                            auth.signOut()
                            currentScreen = "login"
                            selectedRole = "customer"
                            selectedTab = 0
                            selectedCustomerAddress = null
                            detectedCurrentLocation = ""
                        },

                        onEditProfile = { name, userEmail, userPhone ->

                            editName = name
                            editEmail = userEmail
                            editPhone = userPhone

                            currentScreen = "editProfile"
                        },

                        onSettingsClick = {
                            currentScreen = "settings"
                        },

                        onAccountSettingsClick = {
                            currentScreen = "accountSettings"
                        },

                        onMyBookingsClick = {
                            selectedTab = 1
                            currentScreen = "home"
                        },

                        onSavedProfessionalsClick = {
                            currentScreen = "savedProfessionals"
                        }
                    )
                }

                // MESSAGES TAB
                else {

                    MessagesScreen(
                        conversations = customerConversations,
                        isProfessional = false,
                        errorMessage = conversationsError,
                        modifier = Modifier.padding(padding),
                        onConversationClick = { conversation ->
                            selectedConversation = conversation
                            currentScreen = "chat"
                        }
                    )
                }
            }
        }
    }
}

// HEADER SECTION

@Composable
fun HeaderSection(userName: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color(0xFF1769E0),
                shape = RoundedCornerShape(24.dp)
            )
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Hello, $userName! 👋",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )

        Text(
            text = "Find trusted repair professionals near you",
            fontSize = 15.sp,
            color = Color.White.copy(alpha = 0.9f)
        )
    }
}


// SEARCH SECTION
@Composable
fun SearchSection(
    onSearchChange: (String) -> Unit
) {
    var searchText by remember { mutableStateOf("") }

    OutlinedTextField(
        value = searchText,
        onValueChange = {
            searchText = it
            onSearchChange(it)
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(60.dp),
        placeholder = {
            Text(
                text = "Search for services (e.g., AC, Plumbing...)",
                color = Color.Gray,
                fontSize = 14.sp
            )
        },
        leadingIcon = {
            Text(
                text = "🔍",
                fontSize = 21.sp
            )
        },
        trailingIcon = {
            if (searchText.isNotEmpty()) {
                IconButton(
                    onClick = {
                        searchText = ""
                        onSearchChange("")
                    }
                ) {
                    Text("✕", fontSize = 18.sp)
                }
            }
        },
        shape = RoundedCornerShape(18.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White,
            focusedBorderColor = Color(0xFF1769E0),
            unfocusedBorderColor = Color(0xFFE5E7EB),
            cursorColor = Color(0xFF1769E0)
        )
    )
}

// BANNER SECTION
@Composable
fun BannerSection(
    onBookClick: () -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE5F0FF)
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),

            verticalAlignment = Alignment.CenterVertically
        ) {

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {

                Text(
                    text = "Home Repairs\nMade Easy",
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF102A56),
                    lineHeight = 29.sp
                )

                Text(
                    text = "Book trusted professionals for all your repair needs.",
                    fontSize = 14.sp,
                    color = Color(0xFF52627A),
                    lineHeight = 20.sp
                )

                Button(
                    onClick = onBookClick,

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF1769E0)
                    )
                ) {

                    Text(
                        text = "Book a Service →",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Text(
                text = "🧑‍🔧",
                fontSize = 65.sp
            )
        }
    }
}

// CATEGORIES SECTION
@Composable
fun CategoriesSection(
    categories: List<RepairCategory>,
    onCategoryClick: (String) -> Unit
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        SectionHeader(
            title = "Service Categories",
            subtitle = "What needs fixing?"
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            items(categories) { category ->

                val tileColor = when (category.name.lowercase()) {

                    "mobile" -> Color(0xFFE3F2FD)
                    "laptop" -> Color(0xFFF0E6FF)
                    "ac" -> Color(0xFFE0F7FA)
                    "plumbing" -> Color(0xFFE0F2F1)
                    "electrical" -> Color(0xFFFFF3D6)

                    else -> Color(0xFFFFE8E8)
                }

                Card(

                    modifier = Modifier
                        .width(105.dp)
                        .height(130.dp)
                        .clickable {
                            onCategoryClick(category.name)
                        },

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = tileColor
                    ),

                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 2.dp
                    )
                ) {

                    Column(

                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),

                        horizontalAlignment = Alignment.CenterHorizontally,

                        verticalArrangement = Arrangement.Center
                    ) {

                        Text(
                            text = category.icon,
                            fontSize = 35.sp
                        )

                        Spacer(
                            modifier = Modifier.height(12.dp)
                        )

                        Text(
                            text = category.name,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF172B4D)
                        )
                    }
                }
            }
        }
    }
}

// SECTION HEADER
@Composable
fun SectionHeader(
    title: String,
    subtitle: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = title,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = Color.Gray
        )
    }
}

// PLACEHOLDER SCREEN
@Composable
fun PlaceholderScreen(
    tabName: String,
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        Text(
            text = "$tabName screen coming soon!",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
    }
}