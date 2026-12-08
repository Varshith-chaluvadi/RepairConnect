
package com.example.repairconnect

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.model.CustomerAddress
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration

private val ProLocationPurple = Color(0xFF7041B8)
private val ProLocationBackground = Color(0xFFF8F5FC)

@Composable
fun ProfessionalSelectLocationScreen(
    onBack: () -> Unit,
    onAddressSelected: (CustomerAddress) -> Unit,
    onAddAddress: () -> Unit,
    onUseCurrentLocation: (String) -> Unit,
    currentLocation: String = "Current device location"
) {
    val auth = FirebaseAuth.getInstance()
    val db = FirebaseFirestore.getInstance()

    var addresses by remember { mutableStateOf<List<CustomerAddress>>(emptyList()) }
    var searchText by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(true) }

    DisposableEffect(auth.currentUser?.uid) {
        val uid = auth.currentUser?.uid
        var registration: ListenerRegistration? = null

        if (uid != null) {
            registration = db.collection("professionals")
                .document(uid)
                .collection("savedAddresses")
                .addSnapshotListener { snapshot, error ->
                    if (error == null && snapshot != null) {
                        addresses = snapshot.documents.mapNotNull { document ->
                            document.toObject(CustomerAddress::class.java)?.copy(
                                id = document.id
                            )
                        }
                    }
                    isLoading = false
                }
        } else {
            addresses = emptyList()
            isLoading = false
        }

        onDispose {
            registration?.remove()
        }
    }

    val filteredAddresses = addresses.filter {
        it.addressName.contains(searchText, ignoreCase = true) ||
                it.fullAddress.contains(searchText, ignoreCase = true)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProLocationBackground)
            .padding(20.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "‹",
                fontSize = 34.sp,
                color = ProLocationPurple,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Select Location",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF24202B)
            )
        }

        Spacer(modifier = Modifier.height(22.dp))

        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search area, street or address") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = ProLocationPurple,
                unfocusedBorderColor = Color.LightGray,
                focusedLabelColor = ProLocationPurple,
                cursorColor = ProLocationPurple
            )
        )

        Spacer(modifier = Modifier.height(18.dp))

        LocationOption(
            title = "Use current location",
            subtitle = "Detect your current device location",
            onClick = { onUseCurrentLocation(currentLocation) }
        )

        Spacer(modifier = Modifier.height(12.dp))

        LocationOption(
            title = "＋  Add Address",
            subtitle = "Save a new professional service location",
            onClick = onAddAddress
        )

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = "Saved Addresses",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF24202B)
        )

        Spacer(modifier = Modifier.height(12.dp))

        when {
            isLoading -> {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = ProLocationPurple)
                }
            }

            filteredAddresses.isEmpty() -> {
                Text(
                    text = if (searchText.isBlank()) {
                        "No saved addresses yet. Add an address to get started."
                    } else {
                        "No matching addresses found."
                    },
                    color = Color.Gray,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
            }

            else -> {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredAddresses, key = { it.id }) { address ->
                        ProfessionalSavedAddressCard(
                            address = address,
                            onSelect = {
                                val uid = auth.currentUser?.uid
                                if (uid != null) {
                                    val addressCollection = db.collection("professionals")
                                        .document(uid)
                                        .collection("savedAddresses")

                                    db.runBatch { batch ->
                                        addresses.forEach { item ->
                                            batch.update(
                                                addressCollection.document(item.id),
                                                "isSelected",
                                                item.id == address.id
                                            )
                                        }

                                        batch.set(
                                            db.collection("professionals").document(uid),
                                            mapOf(
                                                "selectedAddressId" to address.id,
                                                "selectedAddressName" to address.addressName,
                                                "serviceLocation" to address.fullAddress,
                                                "selectedAddressPhone" to address.phoneNumber,
                                                "latitude" to address.latitude,
                                                "longitude" to address.longitude
                                            ),
                                            com.google.firebase.firestore.SetOptions.merge()
                                        )
                                    }.addOnSuccessListener {
                                        onAddressSelected(address.copy(isSelected = true))
                                    }
                                } else {
                                    onAddressSelected(address)
                                }
                            },
                            onDelete = {
                                val uid = auth.currentUser?.uid
                                if (uid != null) {
                                    db.collection("professionals")
                                        .document(uid)
                                        .collection("savedAddresses")
                                        .document(address.id)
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

@Composable
private fun LocationOption(
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(14.dp))
            .clickable { onClick() }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("📍", fontSize = 23.sp)

        Spacer(modifier = Modifier.width(14.dp))

        Column {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold,
                fontSize = 15.sp,
                color = ProLocationPurple
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ProfessionalSavedAddressCard(
    address: CustomerAddress,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White, RoundedCornerShape(14.dp))
            .clickable { onSelect() }
            .padding(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = address.addressName,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color(0xFF24202B)
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = address.fullAddress,
                fontSize = 13.sp,
                color = Color.Gray
            )

            if (address.isSelected) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Selected location",
                    color = ProLocationPurple,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = "Delete",
            color = Color(0xFFD14343),
            fontSize = 12.sp,
            modifier = Modifier
                .clickable { onDelete() }
                .padding(start = 10.dp)
        )
    }
}