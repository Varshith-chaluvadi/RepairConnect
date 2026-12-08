
package com.example.repairconnect.screens

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.repairconnect.BannerSection
import com.example.repairconnect.CategoriesSection
import com.example.repairconnect.HeaderSection
import com.example.repairconnect.SearchSection
import com.example.repairconnect.SectionHeader
import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairCategory
import com.example.repairconnect.model.RepairProvider
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

@Composable
fun HomeScreen(
    userName: String,
    modifier: Modifier = Modifier,
    currentLocation: String = "Add your location",
    onLocationClick: () -> Unit = {},
    onCurrentLocationDetected: (String) -> Unit = {},
    onBookingSubmit: (RepairBooking, (Boolean, String?) -> Unit) -> Unit
) {
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var selectedProvider by remember { mutableStateOf<RepairProvider?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var savedProviderIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var professionalUidsByName by remember { mutableStateOf<Map<String, String>>(emptyMap()) }

    val context = LocalContext.current

    // Save the detected location on this device
    val locationPreferences = remember {
        context.getSharedPreferences(
            "repair_connect_preferences",
            android.content.Context.MODE_PRIVATE
        )
    }

    var savedLocation by remember {
        mutableStateOf(
            locationPreferences.getString("saved_location", "").orEmpty()
        )
    }

// Prefer the latest location, otherwise use the saved location
    val selectedLocation =
        if (currentLocation.isNotBlank() &&
            currentLocation != "Add your location"
        ) {
            currentLocation
        } else {
            savedLocation.ifBlank { "Add your location" }
        }
    // Split the address into locality and remaining address.
    val locationParts = selectedLocation.split(",", limit = 2)

    val locationTitle = locationParts.firstOrNull()
        ?.trim()
        ?.ifBlank { "Add your location" }
        ?: "Add your location"

    val locationSubtitle = locationParts.getOrNull(1)
        ?.trim()
        ?.ifBlank { "Tap to choose your location" }
        ?: if (selectedLocation == "Add your location") {
            "Tap to choose your service location"
        } else {
            "Tap to change your location"
        }

    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
    val firestore = remember { FirebaseFirestore.getInstance() }
    val firestoreBookingRepository = remember { FirestoreBookingRepository() }

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    // GET CURRENT DEVICE LOCATION
    fun fetchCurrentLocation() {

        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (!fineGranted && !coarseGranted) {
            Toast.makeText(
                context,
                "Please allow location permission.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val locationRequest = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            1000L
        )
            .setWaitForAccurateLocation(false)
            .setMaxUpdates(1)
            .build()

        val locationCallback = object : LocationCallback() {

            override fun onLocationResult(result: LocationResult) {

                fusedLocationClient.removeLocationUpdates(this)

                val location = result.lastLocation

                if (location == null) {
                    Toast.makeText(
                        context,
                        "GPS could not find your location. Check emulator GPS.",
                        Toast.LENGTH_LONG
                    ).show()
                    return
                }

                scope.launch(Dispatchers.IO) {

                    val address = try {
                        @Suppress("DEPRECATION")
                        Geocoder(context, Locale.getDefault())
                            .getFromLocation(
                                location.latitude,
                                location.longitude,
                                1
                            )
                            ?.firstOrNull()
                            ?.getAddressLine(0)
                    } catch (e: Exception) {
                        null
                    }

                    val detectedAddress = address
                        ?: "${location.latitude}, ${location.longitude}"

                    withContext(Dispatchers.Main) {

                        savedLocation = detectedAddress

                        locationPreferences.edit()
                            .putString("saved_location", detectedAddress)
                            .apply()

                        onCurrentLocationDetected(detectedAddress)

                        Toast.makeText(
                            context,
                            "Location detected successfully!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            ).addOnFailureListener { exception ->

                Toast.makeText(
                    context,
                    "GPS error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (exception: SecurityException) {

            Toast.makeText(
                context,
                "Location permission is required.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    // LOCATION PERMISSION
    val locationPermissionLauncher =
        rememberLauncherForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->

            val granted =
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                        permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true

            if (granted) {
                fetchCurrentLocation()
            } else {
                Toast.makeText(
                    context,
                    "Location permission was denied.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }

    // AUTOMATICALLY DETECT LOCATION WHEN HOME OPENS
    LaunchedEffect(Unit) {

        val fineGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        val coarseGranted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (fineGranted || coarseGranted) {
            fetchCurrentLocation()
        } else {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    // LISTEN TO SAVED PROFESSIONALS & PROFESSIONAL UIDS FROM FIRESTORE
    DisposableEffect(currentUserId) {

        if (currentUserId == null) {
            savedProviderIds = emptySet()
            professionalUidsByName = emptyMap()
            onDispose { }

        } else {

            val proUidRegistration = firestoreBookingRepository.listenToProfessionalUids(
                onResult = { uidMap ->
                    professionalUidsByName = uidMap
                },
                onError = { errorMessage ->
                    if (errorMessage != null) {
                        android.util.Log.e(
                            "RepairConnect",
                            "Could not load professionals: $errorMessage"
                        )
                    }
                }
            )

            val registration = firestore
                .collection("users")
                .document(currentUserId)
                .collection("savedProfessionals")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {

                        android.util.Log.e(
                            "RepairConnect",
                            "Could not load saved professionals",
                            error
                        )

                    } else if (snapshot != null) {

                        savedProviderIds = snapshot.documents
                            .map { it.id }
                            .toSet()
                    }
                }

            onDispose {
                registration.remove()
                proUidRegistration?.remove()
            }
        }
    }

    // REPAIR CATEGORIES
    val categories = listOf(
        RepairCategory("Mobile", "📱"),
        RepairCategory("Laptop", "💻"),
        RepairCategory("AC", "❄️"),
        RepairCategory("Plumbing", "🚰"),
        RepairCategory("Electrical", "💡"),
        RepairCategory("Home Appliances", "🧺"),
        RepairCategory("Carpenter", "🪚"),
        RepairCategory("Painting & Wall Repair", "🎨")
    )

    val baseProviders = remember {
        listOf(
            RepairProvider("Rahul Sharma", "Mobile Repair Specialist", "4.8", "From ₹299", "📱"),
            RepairProvider("Amit Verma", "Mobile Repair Specialist", "4.7", "From ₹399", "📱"),
            RepairProvider("Rohit Kumar", "Mobile Repair Specialist", "4.9", "From ₹499", "📱"),
            RepairProvider("Vikas Mobile Care", "Mobile Repair Specialist", "4.6", "From ₹249", "📱"),
            RepairProvider("Deepak Singh", "Mobile Repair Specialist", "4.8", "From ₹349", "📱"),

            RepairProvider("Aman Electronics", "Laptop & Computer Repair", "4.7", "From ₹499", "💻"),
            RepairProvider("TechFix Solutions", "Laptop Repair Specialist", "4.8", "From ₹599", "💻"),
            RepairProvider("Gaurav Mehta", "Laptop Repair Specialist", "4.9", "From ₹699", "💻"),
            RepairProvider("Smart Laptop Care", "Laptop Repair Specialist", "4.6", "From ₹399", "💻"),
            RepairProvider("Arjun Technologies", "Laptop Repair Specialist", "4.8", "From ₹549", "💻"),

            RepairProvider("CoolCare Services", "AC Repair Specialist", "4.8", "From ₹399", "❄️"),
            RepairProvider("Arctic Cooling", "AC Repair Specialist", "4.7", "From ₹499", "❄️"),
            RepairProvider("AirPro Services", "AC Repair Specialist", "4.9", "From ₹599", "❄️"),
            RepairProvider("ChillZone Repairs", "AC Repair Specialist", "4.6", "From ₹349", "❄️"),
            RepairProvider("CoolTech Solutions", "AC Repair Specialist", "4.8", "From ₹449", "❄️"),

            RepairProvider("QuickFix Plumbing", "Plumbing Specialist", "4.6", "From ₹199", "🚰"),
            RepairProvider("AquaFlow Services", "Plumbing Specialist", "4.8", "From ₹249", "🚰"),
            RepairProvider("Suresh Kumar", "Plumbing Specialist", "4.9", "From ₹299", "🚰"),
            RepairProvider("PipeCare Experts", "Plumbing Specialist", "4.7", "From ₹199", "🚰"),
            RepairProvider("WaterWorks Solutions", "Plumbing Specialist", "4.8", "From ₹349", "🚰"),

            RepairProvider("Vikash Services", "Electrician", "4.9", "From ₹199", "💡"),
            RepairProvider("PowerFix Electricals", "Electrician", "4.8", "From ₹249", "💡"),
            RepairProvider("Ramesh Electric Works", "Electrician", "4.7", "From ₹199", "💡"),
            RepairProvider("BrightSpark Services", "Electrician", "4.8", "From ₹299", "💡"),
            RepairProvider("SafeVolt Solutions", "Electrician", "4.9", "From ₹349", "💡"),

            RepairProvider("Home Appliance Care", "Home Appliance Repair", "4.8", "From ₹299", "🧺"),
            RepairProvider("Quick Appliance Fix", "Home Appliance Repair", "4.7", "From ₹349", "🧺"),
            RepairProvider("SmartHome Repairs", "Home Appliance Repair", "4.9", "From ₹399", "🧺"),
            RepairProvider("EasyFix Appliances", "Home Appliance Repair", "4.6", "From ₹249", "🧺"),
            RepairProvider("Reliable Home Services", "Home Appliance Repair", "4.8", "From ₹299", "🧺"),

            RepairProvider("WoodCraft Services", "Carpenter", "4.8", "From ₹299", "🪚"),
            RepairProvider("Expert Furniture Care", "Carpenter", "4.7", "From ₹399", "🪚"),
            RepairProvider("Ravi Wood Works", "Carpenter", "4.9", "From ₹499", "🪚"),
            RepairProvider("Perfect Carpentry", "Carpenter", "4.6", "From ₹349", "🪚"),
            RepairProvider("HomeWood Solutions", "Carpenter", "4.8", "From ₹299", "🪚"),

            RepairProvider("ColorCraft Painters", "Painting & Wall Repair", "4.8", "From ₹499", "🎨"),
            RepairProvider("FreshWall Services", "Painting & Wall Repair", "4.7", "From ₹599", "🎨"),
            RepairProvider("Perfect Paint Works", "Painting & Wall Repair", "4.9", "From ₹699", "🎨"),
            RepairProvider("WallCare Experts", "Painting & Wall Repair", "4.6", "From ₹399", "🎨"),
            RepairProvider("BrightHome Painters", "Painting & Wall Repair", "4.8", "From ₹549", "🎨")
        )
    }

    val providers = remember(baseProviders, professionalUidsByName) {
        baseProviders.map { provider ->
            val uid = professionalUidsByName[provider.name.trim().lowercase()]
            if (!uid.isNullOrBlank()) {
                provider.copy(professionalUid = uid)
            } else {
                provider
            }
        }
    }

    // SAVE OR REMOVE A PROFESSIONAL
    fun toggleSavedProvider(provider: RepairProvider) {

        val userId = FirebaseAuth.getInstance().currentUser?.uid

        if (userId == null) {
            Toast.makeText(
                context,
                "Please log in to save professionals.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val documentId = provider.savedDocumentId()

        val savedReference = firestore
            .collection("users")
            .document(userId)
            .collection("savedProfessionals")
            .document(documentId)

        if (savedProviderIds.contains(documentId)) {

            savedReference.delete()
                .addOnFailureListener { exception ->

                    Toast.makeText(
                        context,
                        "Could not remove professional: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }

        } else {

            val providerData = hashMapOf(
                "name" to provider.name,
                "service" to provider.service,
                "rating" to provider.rating,
                "price" to provider.price,
                "icon" to provider.icon,
                "phoneNumber" to provider.phoneNumber,
                "imageUrl" to provider.imageUrl,
                "professionalUid" to provider.professionalUid,
                "savedAt" to FieldValue.serverTimestamp()
            )

            savedReference.set(providerData)
                .addOnFailureListener { exception ->

                    Toast.makeText(
                        context,
                        "Could not save professional: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
        }
    }

    BackHandler(enabled = selectedProvider != null) {
        selectedProvider = null
    }

    // PROVIDER PROFILE FROM HOME SCREEN
    if (selectedProvider != null) {

        val activeProvider = providers.firstOrNull {
            it.name == selectedProvider!!.name && it.service == selectedProvider!!.service
        } ?: selectedProvider!!

        ProfessionalProfileScreen(
            provider = activeProvider,
            onBack = {
                selectedProvider = null
            },
            onBookingSubmit = onBookingSubmit,
            modifier = modifier
        )

    } else if (selectedCategory != null) {

        CategoryListingScreen(
            category = selectedCategory!!,
            providers = providers,
            onBack = {
                selectedCategory = null
            },
            onBookingSubmit = onBookingSubmit,
            modifier = modifier
        )

    } else {

        LazyColumn(
            state = listState,
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 24.dp
            ),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {


            // REPAIRCONNECT APP TITLE
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 8.dp,
                            bottom = 2.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "🔧",
                        fontSize = 30.sp
                    )

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text = "RepairConnect",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
            }

            // ZOMATO-STYLE LOCATION HEADER

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onLocationClick()
                        }
                        .padding(
                            top = 6.dp,
                            bottom = 2.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    // GREEN LOCATION PIN
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Selected location",
                        tint = Color(0xFF00A86B),
                        modifier = Modifier.size(24.dp)
                    )

                    // LOCATION NAME AND ADDRESS
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 7.dp, end = 4.dp)
                    ) {

                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Text(
                                text = locationTitle,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1
                            )

                            Spacer(modifier = Modifier.width(2.dp))

                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = "Choose location",
                                tint = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.size(21.dp)
                            )
                        }

                        Text(
                            text = locationSubtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1
                        )
                    }

                    // CURRENT LOCATION BUTTON
                    IconButton(
                        onClick = {
                            val fineGranted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            val coarseGranted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED

                            if (fineGranted || coarseGranted) {
                                fetchCurrentLocation()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        },
                        modifier = Modifier.size(38.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MyLocation,
                            contentDescription = "Detect current location",
                            tint = Color(0xFF00A86B),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // WELCOME HEADER
            item {
                HeaderSection(userName = userName)
            }

            // SEARCH
            item {
                SearchSection(
                    onSearchChange = {
                        searchQuery = it
                    }
                )
            }

            // BANNER
            item {
                BannerSection(
                    onBookClick = {
                        scope.launch {
                            listState.animateScrollToItem(4)
                        }
                    }
                )
            }

            // CATEGORIES
            item {
                CategoriesSection(
                    categories = categories,
                    onCategoryClick = {
                        selectedCategory = it
                    }
                )
            }

            // POPULAR PROFESSIONALS HEADING
            item {
                SectionHeader(
                    title = "Popular Professionals",
                    subtitle = "Trusted repair experts"
                )
            }

            val filteredProviders = providers
                .filter {
                    it.name.contains(searchQuery, ignoreCase = true) ||
                            it.service.contains(searchQuery, ignoreCase = true)
                }
                .groupBy { provider ->

                    when {
                        provider.service.contains("Mobile", ignoreCase = true) -> "Mobile"
                        provider.service.contains("Laptop", ignoreCase = true) -> "Laptop"
                        provider.service.contains("AC", ignoreCase = true) -> "AC"
                        provider.service.contains("Plumbing", ignoreCase = true) -> "Plumbing"
                        provider.service.contains("Electric", ignoreCase = true) -> "Electrical"
                        provider.service.contains("Home Appliance", ignoreCase = true) -> "Home Appliances"
                        provider.service.contains("Carpenter", ignoreCase = true) -> "Carpenter"
                        provider.service.contains("Painting", ignoreCase = true) -> "Painting"
                        else -> provider.service
                    }
                }
                .values
                .mapNotNull { categoryProviders ->

                    categoryProviders.maxByOrNull {
                        it.rating.toDoubleOrNull() ?: 0.0
                    }
                }

            // PROFESSIONAL CARDS
            items(filteredProviders) { provider ->

                ProviderCard(
                    provider = provider,
                    onViewProfile = {
                        selectedProvider = it
                    },
                    isSaved = savedProviderIds.contains(
                        provider.savedDocumentId()
                    ),
                    onFavoriteClick = {
                        toggleSavedProvider(it)
                    }
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}