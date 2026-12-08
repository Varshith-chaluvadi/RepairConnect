
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.SectionHeader
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

private val ProViolet = Color(0xFF7041B8)
private val ProDarkViolet = Color(0xFF512A91)
private val ProLightViolet = Color(0xFFF1E9FA)
private val ProBackground = Color(0xFFF8F5FC)

private data class ProfessionalService(
    val name: String,
    val emoji: String,
    val description: String
)

private fun getProfessionalService(name: String): ProfessionalService {
    return when (name) {
        "Mobile" -> ProfessionalService(
            "Mobile", "📱",
            "Mobile phone repair and troubleshooting"
        )
        "Laptop" -> ProfessionalService(
            "Laptop", "💻",
            "Laptop repair and technical support"
        )
        "AC" -> ProfessionalService(
            "AC", "❄️",
            "Air conditioner repair and servicing"
        )
        "Plumbing" -> ProfessionalService(
            "Plumbing", "🚰",
            "Pipe, tap and plumbing repairs"
        )
        "Electrical" -> ProfessionalService(
            "Electrical", "💡",
            "Electrical repairs and installations"
        )
        "Home Appliances" -> ProfessionalService(
            "Home Appliances", "🧺",
            "Home appliance repair and maintenance"
        )
        "Carpenter" -> ProfessionalService(
            "Carpenter", "🪚",
            "Furniture and woodwork repairs"
        )
        "Painting" -> ProfessionalService(
            "Painting", "🎨",
            "Painting and wall repair services"
        )
        else -> ProfessionalService(
            name, "🔧",
            "Professional repair and maintenance services"
        )
    }
}

@Composable
fun ProHomeScreen(
    professionalName: String,
    currentLocation: String,
    isGettingLocation: Boolean,
    onLocationClick: () -> Unit,
    modifier: Modifier = Modifier,
    onBookingsClick: () -> Unit,
    onServicesClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val locationParts = currentLocation.split(",", limit = 2)

    val locationTitle = locationParts.firstOrNull()
        ?.trim()
        ?.ifBlank { "Add your location" }
        ?: "Add your location"

    val locationSubtitle = when {
        isGettingLocation -> "Detecting your current location..."

        currentLocation == "Tap to detect your current location" ||
                currentLocation == "Add your location" ->
            "Tap to select your service location"

        locationParts.size > 1 ->
            locationParts[1].trim()

        else ->
            "Tap to change your service location"
    }

    // Load the professional's saved services from Firestore.
    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    val professionalUid = auth.currentUser?.uid

    var selectedServices by remember {
        mutableStateOf<List<String>>(emptyList())
    }

    var isLoadingServices by remember {
        mutableStateOf(true)
    }

    var servicesLoadError by remember {
        mutableStateOf(false)
    }

    LaunchedEffect(professionalUid) {
        if (professionalUid == null) {
            selectedServices = emptyList()
            isLoadingServices = false
            servicesLoadError = true
            return@LaunchedEffect
        }

        isLoadingServices = true
        servicesLoadError = false

        firestore.collection("professionals")
            .document(professionalUid)
            .get()
            .addOnSuccessListener { document ->

                val savedServices =
                    document.get("serviceCategories") as? List<*>

                selectedServices = savedServices
                    ?.filterIsInstance<String>()
                    ?: emptyList()

                isLoadingServices = false
            }
            .addOnFailureListener {
                isLoadingServices = false
                servicesLoadError = true
            }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ProBackground),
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
                    .padding(top = 8.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("🔧", fontSize = 30.sp)

                Spacer(modifier = Modifier.width(10.dp))

                Text(
                    text = "RepairConnect",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF252525)
                )
            }
        }

        // PROFESSIONAL LOCATION HEADER
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onLocationClick() }
                    .padding(top = 6.dp, bottom = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = "Service location",
                    tint = ProViolet,
                    modifier = Modifier.size(27.dp)
                )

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
                            color = Color(0xFF252525),
                            maxLines = 1
                        )

                        Spacer(modifier = Modifier.width(2.dp))

                        Icon(
                            imageVector = Icons.Outlined.KeyboardArrowDown,
                            contentDescription = "Choose location",
                            tint = ProViolet,
                            modifier = Modifier.size(21.dp)
                        )
                    }

                    Text(
                        text = locationSubtitle,
                        fontSize = 12.sp,
                        color = Color(0xFF858585),
                        maxLines = 2
                    )
                }

                if (isGettingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(21.dp),
                        color = ProViolet,
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        // PROFESSIONAL WELCOME HEADER
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ProViolet
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Welcome, $professionalName! 👋",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Text(
                        text = "Grow your business with trusted repair requests",
                        fontSize = 14.sp,
                        color = Color.White
                    )
                }
            }
        }

        // PROFESSIONAL BANNER
        item {
            ProBanner(onClick = onBookingsClick)
        }

        // MY REPAIR SERVICES
        item {
            SectionHeader(
                title = "My Repair Services",
                subtitle = "An overview of the services you provide"
            )
        }

        // SAVED SERVICE COUNT
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ProLightViolet
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 1.dp
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Your active services",
                            fontSize = 14.sp,
                            color = ProDarkViolet
                        )

                        Text(
                            text = if (isLoadingServices) {
                                "Loading..."
                            } else {
                                "${selectedServices.size} services selected"
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProDarkViolet
                        )
                    }

                    Text("🛠️", fontSize = 35.sp)
                }
            }
        }

        // SERVICE OVERVIEW CARDS
        if (isLoadingServices) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ProViolet)
                }
            }
        } else if (servicesLoadError) {
            item {
                Text(
                    text = "Unable to load your services. Please try again.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }
        } else if (selectedServices.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("🧰", fontSize = 38.sp)

                        Text(
                            text = "No services added yet",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = ProDarkViolet
                        )

                        Text(
                            text = "Choose the repair services you provide to show them here.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }
        } else {
            items(selectedServices.size) { index ->
                val service = getProfessionalService(
                    selectedServices[index]
                )

                ProfessionalServiceCard(
                    service = service,
                    onClick = onServicesClick
                )
            }
        }

        // MANAGE SERVICES BUTTON
        item {
            Button(
                onClick = onServicesClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProViolet
                )
            ) {
                Text(
                    text = "Manage My Services",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // QUICK ACTIONS HEADING
        item {
            SectionHeader(
                title = "Quick Actions",
                subtitle = "Manage your professional account"
            )
        }

        // MY BOOKINGS
        item {
            ProActionCard(
                title = "My Bookings",
                description = "View and manage customer repair requests",
                onClick = onBookingsClick
            )
        }

        // MY SERVICES
        item {
            ProActionCard(
                title = "My Services",
                description = "Update the repair services you offer",
                onClick = onServicesClick
            )
        }

        // MESSAGES
        item {
            ProActionCard(
                title = "Messages",
                description = "Chat with your customers",
                onClick = onMessagesClick
            )
        }

        // PROFESSIONAL PROFILE
        item {
            ProActionCard(
                title = "My Professional Profile",
                description = "View and edit your professional information",
                onClick = onProfileClick
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun ProfessionalServiceCard(
    service: ProfessionalService,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(17.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .background(
                        color = ProLightViolet,
                        shape = RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = service.emoji,
                    fontSize = 28.sp
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = service.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProDarkViolet
                )

                Text(
                    text = service.description,
                    fontSize = 12.sp,
                    color = Color.Gray
                )

                Text(
                    text = "Tap to modify",
                    fontSize = 11.sp,
                    color = ProViolet,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Text(
                text = "›",
                fontSize = 28.sp,
                color = ProViolet
            )
        }
    }
}

@Composable
private fun ProBanner(
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = ProLightViolet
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
                    text = "Grow Your Repair Business",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProDarkViolet
                )

                Text(
                    text = "Stay on top of customer requests and manage your work.",
                    fontSize = 13.sp,
                    color = Color(0xFF665879)
                )

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProViolet
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("View Bookings")
                }
            }

            Text(
                text = "👨‍🔧",
                fontSize = 48.sp
            )
        }
    }
}

@Composable
private fun ProActionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ProDarkViolet
            )

            Text(
                text = description,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}