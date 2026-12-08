
package com.example.repairconnect

import android.Manifest
import android.content.pm.PackageManager
import android.location.Geocoder
import android.os.Looper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.repairconnect.data.CustomerAddressRepository
import com.example.repairconnect.model.CustomerAddress
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Locale

private val LocationGreen = Color(0xFF008F5A)
private val LocationBackground = Color.White
private val LocationCard = Color(0xFFF5F6F8)
private val LocationText = Color(0xFF202124)
private val LocationMuted = Color(0xFF73777F)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectLocationScreen(
    onBack: () -> Unit,
    onAddressSelected: (CustomerAddress) -> Unit,
    onAddAddress: () -> Unit,
    onUseCurrentLocation: (String) -> Unit,
    currentLocation: String = "Current device location"
) {
    val context = LocalContext.current
    val repository = remember { CustomerAddressRepository() }
    val scope = rememberCoroutineScope()

    val fusedLocationClient = remember {
        LocationServices.getFusedLocationProviderClient(context)
    }

    var searchQuery by remember { mutableStateOf("") }
    var addresses by remember { mutableStateOf<List<CustomerAddress>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var detectingLocation by remember { mutableStateOf(false) }

    // GET THE PHONE'S CURRENT GPS LOCATION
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
            detectingLocation = false
            Toast.makeText(
                context,
                "Please allow location permission.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        detectingLocation = true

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
                    detectingLocation = false
                    Toast.makeText(
                        context,
                        "Unable to detect location. Please try again.",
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
                        detectingLocation = false

                        Toast.makeText(
                            context,
                            "Current location detected!",
                            Toast.LENGTH_SHORT
                        ).show()

                        onUseCurrentLocation(detectedAddress)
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

                detectingLocation = false

                Toast.makeText(
                    context,
                    "Location error: ${exception.message}",
                    Toast.LENGTH_LONG
                ).show()
            }

        } catch (exception: SecurityException) {

            detectingLocation = false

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

    // LISTEN TO FIREBASE SAVED ADDRESSES
    DisposableEffect(Unit) {
        val listener = repository.listenToAddresses(
            onAddressesChanged = {
                addresses = it
                loading = false
            },
            onError = {
                loading = false
                Toast.makeText(
                    context,
                    it ?: "Unable to load addresses",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )

        onDispose {
            listener?.remove()
        }
    }

    val filteredAddresses = addresses.filter {
        it.addressName.contains(searchQuery, ignoreCase = true) ||
                it.fullAddress.contains(searchQuery, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(LocationBackground)
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {

        // TOP BAR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp, bottom = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = LocationText,
                modifier = Modifier
                    .size(30.dp)
                    .clickable { onBack() }
            )

            Spacer(modifier = Modifier.width(18.dp))

            Text(
                text = "Select a location",
                color = LocationText,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        // SEARCH FIELD
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text(
                    "Search for area, street name...",
                    color = LocationMuted
                )
            },
            leadingIcon = {
                Icon(
                    Icons.Default.Search,
                    contentDescription = null,
                    tint = LocationMuted
                )
            },
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = LocationText,
                unfocusedTextColor = LocationText,
                focusedBorderColor = LocationGreen,
                unfocusedBorderColor = Color(0xFFE0E2E5),
                cursorColor = LocationGreen,
                focusedContainerColor = LocationCard,
                unfocusedContainerColor = LocationCard
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // LOCATION ACTIONS
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(LocationCard, RoundedCornerShape(20.dp))
        ) {

            LocationActionRow(
                icon = {
                    Icon(
                        Icons.Default.MyLocation,
                        contentDescription = null,
                        tint = LocationGreen,
                        modifier = Modifier.size(27.dp)
                    )
                },
                title = if (detectingLocation) {
                    "Detecting your location..."
                } else {
                    "Use current location"
                },
                subtitle = currentLocation,
                onClick = {
                    if (!detectingLocation) {
                        locationPermissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                }
            )

            HorizontalDivider(color = Color(0xFFE3E5E8))

            LocationActionRow(
                icon = {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = LocationGreen,
                        modifier = Modifier.size(27.dp)
                    )
                },
                title = "Add Address",
                onClick = onAddAddress
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "SAVED ADDRESSES",
            color = LocationMuted,
            style = MaterialTheme.typography.labelLarge,
            letterSpacing = androidx.compose.ui.unit.TextUnit(
                2f,
                androidx.compose.ui.unit.TextUnitType.Sp
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // SAVED ADDRESSES
        if (loading) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(30.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = LocationGreen)
            }

        } else if (filteredAddresses.isEmpty()) {

            Text(
                text = if (searchQuery.isBlank()) {
                    "No saved addresses yet. Tap Add Address to save one."
                } else {
                    "No matching addresses found."
                },
                color = LocationMuted,
                modifier = Modifier.padding(vertical = 20.dp)
            )

        } else {

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 30.dp)
            ) {
                items(filteredAddresses, key = { it.id }) { address ->

                    AddressCard(
                        address = address,
                        onClick = {
                            onAddressSelected(address)
                        },
                        onDelete = {
                            repository.deleteAddress(address.id) { success, error ->
                                if (!success) {
                                    Toast.makeText(
                                        context,
                                        error ?: "Unable to delete address",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationActionRow(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        icon()

        Spacer(modifier = Modifier.width(20.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = LocationGreen,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (subtitle != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = LocationMuted,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Text(
            text = "›",
            color = LocationMuted,
            style = MaterialTheme.typography.headlineMedium
        )
    }
}

@Composable
private fun AddressCard(
    address: CustomerAddress,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(LocationCard, RoundedCornerShape(22.dp))
            .clickable { onClick() }
            .padding(20.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = if (address.addressName.equals("Home", true)) {
                Icons.Default.Home
            } else {
                Icons.Default.LocationOn
            },
            contentDescription = null,
            tint = LocationMuted,
            modifier = Modifier.size(27.dp)
        )

        Spacer(modifier = Modifier.width(18.dp))

        Column(modifier = Modifier.weight(1f)) {

            Text(
                text = address.addressName,
                color = LocationText,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = address.fullAddress,
                color = LocationMuted,
                style = MaterialTheme.typography.bodyMedium
            )

            if (address.phoneNumber.isNotBlank()) {
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Phone number: ${address.phoneNumber}",
                    color = LocationMuted,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {

                if (address.isSelected) {
                    Text(
                        text = "Selected",
                        color = LocationGreen,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium
                    )

                    Spacer(modifier = Modifier.width(14.dp))
                }

                TextButton(
                    onClick = onDelete,
                    contentPadding = PaddingValues(
                        horizontal = 4.dp,
                        vertical = 0.dp
                    )
                ) {
                    Text(
                        text = "Delete",
                        color = Color(0xFFD32F2F),
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}