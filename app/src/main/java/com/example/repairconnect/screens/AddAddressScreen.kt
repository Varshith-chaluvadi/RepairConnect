package com.example.repairconnect

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.repairconnect.data.CustomerAddressRepository
import com.example.repairconnect.model.CustomerAddress

private val AddressGreen = Color(0xFF008F5A)
private val AddressBackground = Color(0xFF171719)
private val AddressCard = Color(0xFF222326)
private val AddressWhite = Color.White
private val AddressMuted = Color(0xFFB8B8BE)

@Composable
fun AddAddressScreen(
    onBack: () -> Unit,
    onAddressSaved: (CustomerAddress) -> Unit
) {
    val context = LocalContext.current
    val repository = remember { CustomerAddressRepository() }

    var addressName by remember { mutableStateOf("Home") }
    var fullAddress by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var saving by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AddressBackground)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 22.dp, bottom = 30.dp),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.Default.ArrowBack,
                    contentDescription = "Back",
                    tint = AddressWhite
                )
            }

            Text(
                text = "Add Address",
                color = AddressWhite,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            text = "Save your address",
            color = AddressWhite,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Add your details so professionals can find your location.",
            color = AddressMuted,
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "ADDRESS TYPE",
            color = AddressMuted,
            style = MaterialTheme.typography.labelLarge
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AddressTypeButton(
                title = "Home",
                selected = addressName == "Home",
                onClick = { addressName = "Home" },
                modifier = Modifier.weight(1f)
            )

            AddressTypeButton(
                title = "Work",
                selected = addressName == "Work",
                onClick = { addressName = "Work" },
                modifier = Modifier.weight(1f)
            )

            AddressTypeButton(
                title = "Other",
                selected = addressName == "Other",
                onClick = { addressName = "Other" },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        AddressInputLabel("Full address")

        OutlinedTextField(
            value = fullAddress,
            onValueChange = { fullAddress = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("House number, street, area, city...", color = AddressMuted)
            },
            minLines = 3,
            maxLines = 4,
            shape = RoundedCornerShape(14.dp),
            colors = addressTextFieldColors()
        )

        Spacer(modifier = Modifier.height(22.dp))

        AddressInputLabel("Phone number")

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Enter contact number", color = AddressMuted)
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = addressTextFieldColors()
        )

        Spacer(modifier = Modifier.height(35.dp))

        Button(
            onClick = {
                when {
                    fullAddress.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Please enter your full address",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    phoneNumber.isBlank() -> {
                        Toast.makeText(
                            context,
                            "Please enter your phone number",
                            Toast.LENGTH_SHORT
                        ).show()
                    }

                    else -> {
                        saving = true

                        val address = CustomerAddress(
                            addressName = addressName,
                            fullAddress = fullAddress.trim(),
                            phoneNumber = phoneNumber.trim()
                        )

                        repository.addAddress(address) { success, error ->
                            saving = false

                            if (success) {
                                onAddressSaved(address)
                            } else {
                                Toast.makeText(
                                    context,
                                    error ?: "Unable to save address",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(55.dp),
            enabled = !saving,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = AddressGreen,
                contentColor = AddressWhite
            )
        ) {
            if (saving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = AddressWhite,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    "Save Address",
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
private fun AddressTypeButton(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val icon = when (title) {
        "Home" -> Icons.Default.Home
        "Work" -> Icons.Default.Work
        else -> Icons.Default.LocationOn
    }

    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (selected) AddressGreen.copy(alpha = 0.16f)
            else AddressCard,
            contentColor = if (selected) AddressGreen else AddressWhite
        ),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) AddressGreen else Color(0xFF414146)
        )
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(5.dp))
        Text(title)
    }
}

@Composable
private fun AddressInputLabel(title: String) {
    Text(
        text = title,
        color = AddressWhite,
        fontWeight = FontWeight.SemiBold,
        style = MaterialTheme.typography.titleSmall
    )

    Spacer(modifier = Modifier.height(10.dp))
}

@Composable
private fun addressTextFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = AddressWhite,
        unfocusedTextColor = AddressWhite,
        focusedBorderColor = AddressGreen,
        unfocusedBorderColor = Color(0xFF414146),
        cursorColor = AddressGreen,
        focusedContainerColor = AddressCard,
        unfocusedContainerColor = AddressCard
    )
