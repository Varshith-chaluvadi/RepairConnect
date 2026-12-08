package com.example.repairconnect.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.data.FirestoreBookingRepository
import com.example.repairconnect.model.RepairProvider
import com.example.repairconnect.model.RepairBooking
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

@Composable
fun SavedProfessionalsScreen(
    onBack: () -> Unit,
    onBookingSubmit: (RepairBooking, (Boolean, String?) -> Unit) -> Unit
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()
    val firestoreBookingRepository = remember { FirestoreBookingRepository() }

    var savedProviders by remember {
        mutableStateOf<List<RepairProvider>>(emptyList())
    }

    var professionalUidsByName by remember {
        mutableStateOf<Map<String, String>>(emptyMap())
    }

    var isLoading by remember {
        mutableStateOf(true)
    }

    var errorMessage by remember {
        mutableStateOf<String?>(null)
    }

    var selectedProvider by remember {
        mutableStateOf<RepairProvider?>(null)
    }

    BackHandler {
        if (selectedProvider != null) {
            selectedProvider = null
        } else {
            onBack()
        }
    }

    DisposableEffect(auth.currentUser?.uid) {
        val userId = auth.currentUser?.uid

        if (userId == null) {
            savedProviders = emptyList()
            professionalUidsByName = emptyMap()
            isLoading = false
            errorMessage = "Please log in to view saved professionals."

            onDispose { }
        } else {
            val proUidRegistration = firestoreBookingRepository.listenToProfessionalUids(
                onResult = { uidMap ->
                    professionalUidsByName = uidMap
                }
            )

            val registration = db.collection("users")
                .document(userId)
                .collection("savedProfessionals")
                .addSnapshotListener { snapshot, error ->

                    if (error != null) {
                        errorMessage = error.localizedMessage
                        isLoading = false
                    } else {
                        savedProviders = snapshot?.documents?.mapNotNull { document ->
                            val name = document.getString("name")
                                ?: return@mapNotNull null

                            RepairProvider(
                                name = name,
                                service = document.getString("service") ?: "",
                                rating = document.getString("rating") ?: "",
                                price = document.getString("price") ?: "",
                                icon = document.getString("icon") ?: "👨‍🔧",
                                phoneNumber = document.getString("phoneNumber") ?: "",
                                imageUrl = document.getString("imageUrl") ?: "",
                                professionalUid = document.getString("professionalUid") ?: ""
                            )
                        } ?: emptyList()

                        errorMessage = null
                        isLoading = false
                    }
                }

            onDispose {
                registration.remove()
                proUidRegistration?.remove()
            }
        }
    }

    val enrichedSavedProviders = remember(savedProviders, professionalUidsByName) {
        savedProviders.map { provider ->
            val resolvedUid = professionalUidsByName[provider.name.trim().lowercase()]
                ?: provider.professionalUid
            if (resolvedUid != provider.professionalUid) {
                provider.copy(professionalUid = resolvedUid)
            } else {
                provider
            }
        }
    }

    if (selectedProvider != null) {
        val activeProvider = enrichedSavedProviders.firstOrNull {
            it.name == selectedProvider!!.name && it.service == selectedProvider!!.service
        } ?: selectedProvider!!

        ProfessionalProfileScreen(
            provider = activeProvider,
            onBack = {
                selectedProvider = null
            },
            onBookingSubmit = onBookingSubmit
        )
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FB))
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 32.dp,
                bottom = 32.dp
            )
    ) {

        // Header styled like Edit Profile
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color(0xFF172B4D)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            Text(
                text = "Saved Professionals",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2563EB)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        Text(
            text = "Your favourite repair professionals",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF2563EB)
                    )
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Something went wrong.",
                        color = Color.Red
                    )
                }
            }

            savedProviders.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "♡",
                            fontSize = 55.sp,
                            color = Color(0xFFFFB6C8)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "No saved professionals yet",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF172B4D)
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text = "Tap the heart on a professional card to save it.",
                            fontSize = 13.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        top = 12.dp,
                        bottom = 24.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(
                        items = enrichedSavedProviders,
                        key = { "${it.name}_${it.service}" }
                    ) { provider ->

                        ProviderCard(
                            provider = provider,
                            onViewProfile = { selected ->
                                selectedProvider = selected
                            },
                            isSaved = true,
                            onFavoriteClick = {
                                val currentUserId = auth.currentUser?.uid

                                if (currentUserId != null) {
                                    db.collection("users")
                                        .document(currentUserId)
                                        .collection("savedProfessionals")
                                        .document(provider.savedDocumentId())
                                        .delete()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}