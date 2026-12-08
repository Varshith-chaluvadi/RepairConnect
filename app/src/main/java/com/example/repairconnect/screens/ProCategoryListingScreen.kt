
package com.example.repairconnect.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

private val ProCategoryViolet = Color(0xFF7041B8)
private val ProCategoryDarkViolet = Color(0xFF512A91)
private val ProCategoryBackground = Color(0xFFFAF8FD)

@Composable
fun ProCategoryListingScreen(
    category: String,
    providers: List<RepairProvider>,
    onBack: () -> Unit,
    onBookingSubmit: (RepairBooking, (Boolean, String?) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedProvider by remember {
        mutableStateOf<RepairProvider?>(null)
    }

    var savedProviderIds by remember {
        mutableStateOf<Set<String>>(emptySet())
    }

    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    val firestore = remember {
        FirebaseFirestore.getInstance()
    }

    // Listen for saved professionals.
    DisposableEffect(currentUserId) {
        if (currentUserId == null) {
            savedProviderIds = emptySet()
            onDispose { }
        } else {
            val registration = firestore
                .collection("users")
                .document(currentUserId)
                .collection("savedProfessionals")
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        savedProviderIds = snapshot.documents
                            .map { it.id }
                            .toSet()
                    }
                }

            onDispose {
                registration.remove()
            }
        }
    }

    // Add or remove a saved professional.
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
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        "Could not remove saved professional.",
                        Toast.LENGTH_SHORT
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
                "savedAt" to FieldValue.serverTimestamp()
            )

            savedReference.set(providerData)
                .addOnFailureListener { exception ->
                    Toast.makeText(
                        context,
                        "Save failed: ${exception.message}",
                        Toast.LENGTH_LONG
                    ).show()

                    android.util.Log.e(
                        "RepairConnect",
                        "Failed to save professional",
                        exception
                    )
                }
        }
    }

    // Handle device back button.
    BackHandler {
        if (selectedProvider != null) {
            selectedProvider = null
        } else {
            onBack()
        }
    }

    if (selectedProvider != null) {

        ProProfileScreen(
            provider = selectedProvider!!,
            onBack = {
                selectedProvider = null
            },
            onBookingSubmit = onBookingSubmit,
            modifier = modifier
        )

    } else {

        val filteredProviders = providers.filter {
            when (category) {
                "Mobile" ->
                    it.service.contains("Mobile", ignoreCase = true)

                "Laptop", "Laptop & Computer" ->
                    it.service.contains("Laptop", ignoreCase = true)

                "AC", "AC & Cooling" ->
                    it.service.contains("AC", ignoreCase = true)

                "Plumbing" ->
                    it.service.contains("Plumbing", ignoreCase = true)

                "Electrical" ->
                    it.service.contains("Electrician", ignoreCase = true)

                "Home Appliances" ->
                    it.service.contains("Home Appliance", ignoreCase = true)

                "Carpenter" ->
                    it.service.contains("Carpenter", ignoreCase = true)

                "Painting & Wall Repair" ->
                    it.service.contains(
                        "Painting & Wall Repair",
                        ignoreCase = true
                    )

                else -> false
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(ProCategoryBackground)
                .padding(16.dp)
        ) {

            Text(
                text = "$category Services",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = ProCategoryDarkViolet
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Find trusted ${category.lowercase()} repair professionals",
                fontSize = 13.sp,
                color = Color(0xFF81778E)
            )

            Spacer(modifier = Modifier.height(20.dp))

            if (filteredProviders.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No professionals found yet.",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

            } else {

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(filteredProviders) { provider ->

                        ProviderCard(
                            provider = provider,
                            onViewProfile = { selected ->
                                selectedProvider = selected
                            },
                            isSaved = savedProviderIds.contains(
                                provider.savedDocumentId()
                            ),
                            onFavoriteClick = { selected ->
                                toggleSavedProvider(selected)
                            }
                        )
                    }
                }
            }
        }
    }
}