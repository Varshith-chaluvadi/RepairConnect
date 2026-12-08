
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.data.ProfessionalAddressRepository
import com.example.repairconnect.model.CustomerAddress

private val ProAddPurple = Color(0xFF7041B8)
private val ProAddBackground = Color(0xFF171719)
private val ProAddCard = Color(0xFF222326)

@Composable
fun ProfessionalAddAddressScreen(
    onBack: () -> Unit,
    onAddressSaved: (CustomerAddress) -> Unit
) {
    var addressName by remember { mutableStateOf("Home") }
    var fullAddress by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val addressTypes = listOf("Home", "Work", "Other")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProAddBackground)
            .padding(20.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "‹",
                fontSize = 34.sp,
                color = ProAddPurple,
                modifier = Modifier.clickable { onBack() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Add Professional Address",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Address Type",
            color = Color.White,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            addressTypes.forEach { type ->
                val selected = addressName == type

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (selected) ProAddPurple else ProAddCard,
                            RoundedCornerShape(12.dp)
                        )
                        .clickable {
                            addressName = type
                        }
                        .padding(vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = type,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))

        Text(
            text = "Full Address",
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(9.dp))

        OutlinedTextField(
            value = fullAddress,
            onValueChange = {
                fullAddress = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Enter your complete service address")
            },
            minLines = 3,
            shape = RoundedCornerShape(12.dp),
            colors = proAddressFieldColors()
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Contact Phone Number",
            color = Color.White,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(9.dp))

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = {
                phoneNumber = it
                errorMessage = ""
            },
            modifier = Modifier.fillMaxWidth(),
            placeholder = {
                Text("Enter phone number")
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            shape = RoundedCornerShape(12.dp),
            colors = proAddressFieldColors()
        )

        if (errorMessage.isNotBlank()) {
            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = errorMessage,
                color = Color(0xFFFF7777),
                fontSize = 13.sp
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = {
                if (fullAddress.isBlank()) {
                    errorMessage = "Please enter your full address."
                    return@Button
                }

                if (phoneNumber.isBlank()) {
                    errorMessage = "Please enter your contact number."
                    return@Button
                }

                isSaving = true
                errorMessage = ""

                val address = CustomerAddress(
                    addressName = addressName,
                    fullAddress = fullAddress.trim(),
                    phoneNumber = phoneNumber.trim()
                )

                // Matches the actual repository function:
                // addAddress(address, onResult)
                ProfessionalAddressRepository().addAddress(
                    address = address
                ) { success, error ->

                    isSaving = false

                    if (success) {
                        onAddressSaved(address)
                    } else {
                        errorMessage =
                            error ?: "Could not save address."
                    }
                }
            },
            enabled = !isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ProAddPurple
            )
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    color = Color.White,
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Save Address",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun proAddressFieldColors() =
    OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedContainerColor = ProAddCard,
        unfocusedContainerColor = ProAddCard,
        focusedBorderColor = ProAddPurple,
        unfocusedBorderColor = Color.DarkGray,
        focusedPlaceholderColor = Color.Gray,
        unfocusedPlaceholderColor = Color.Gray,
        cursorColor = ProAddPurple
    )
