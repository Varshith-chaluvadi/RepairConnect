
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ProfessionalEditBlue = Color(0xFF7041B8)
private val ProfessionalEditBackground = Color(0xFFF8F5FC)

@Composable
fun ProfessionalEditProfileScreen(
    currentName: String,
    currentEmail: String,
    currentPhone: String,
    onBack: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var fullName by remember(currentName) {
        mutableStateOf(currentName)
    }

    var phone by remember(currentPhone) {
        mutableStateOf(currentPhone)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProfessionalEditBackground)
            .padding(horizontal = 20.dp)
            .padding(top = 40.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = ProfessionalEditBlue
                )
            }

            Text(
                text = "Edit Profile",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = ProfessionalEditBlue
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "Update your profile",
            fontSize = 19.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text = "Keep your personal information up to date.",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Profile form card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {

                // Full Name
                OutlinedTextField(
                    value = fullName,
                    onValueChange = {
                        fullName = it
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Full Name")
                    },
                    placeholder = {
                        Text("Enter your full name")
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Email Address
                OutlinedTextField(
                    value = currentEmail,
                    onValueChange = {},
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Email Address")
                    },
                    enabled = false,
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Phone Number
                OutlinedTextField(
                    value = phone,
                    onValueChange = { value ->
                        phone = value.filter { it.isDigit() }.take(10)
                        errorMessage = ""
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = {
                        Text("Phone Number")
                    },
                    placeholder = {
                        Text("Enter your phone number")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone
                    ),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Validation message
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = Color.Red,
                fontSize = 14.sp
            )

            Spacer(modifier = Modifier.height(10.dp))
        }

        // Save button
        Button(
            onClick = {
                when {
                    fullName.trim().isEmpty() -> {
                        errorMessage = "Please enter your full name."
                    }

                    phone.length != 10 -> {
                        errorMessage = "Please enter a valid 10-digit phone number."
                    }

                    else -> {
                        errorMessage = ""
                        onSave(
                            fullName.trim(),
                            phone.trim()
                        )
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = ProfessionalEditBlue
            )
        ) {
            Text(
                text = "Save Changes",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}