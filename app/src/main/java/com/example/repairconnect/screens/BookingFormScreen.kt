
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.PrimaryBlue
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairProvider
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BookingFormScreen(
    provider: RepairProvider,
    onBack: () -> Unit,
    onBookingSubmit: (RepairBooking, (Boolean, String?) -> Unit) -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var phoneNumber by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var preferredDate by remember { mutableStateOf("") }
    var problemDescription by remember { mutableStateOf("") }
    var bookingSubmitted by remember { mutableStateOf(false) }
    var isSubmitting by remember { mutableStateOf(false) }
    var submitError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = null,
        selectableDates = object : SelectableDates {

            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val today = java.time.LocalDate.now()
                val selectedDate = java.time.Instant
                    .ofEpochMilli(utcTimeMillis)
                    .atZone(java.time.ZoneOffset.UTC)
                    .toLocalDate()

                return !selectedDate.isBefore(today)
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year >= java.time.LocalDate.now().year
            }
        }
    )

    val isFormValid =
        customerName.isNotBlank() &&
                phoneNumber.length == 10 &&
                address.isNotBlank() &&
                isValidBookingDate(preferredDate) &&
                problemDescription.isNotBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FC))
            .verticalScroll(rememberScrollState())
            .padding(
                start = 18.dp,
                end = 18.dp,
                top = 30.dp,
                bottom = 120.dp
            ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {

        if (bookingSubmitted) {

            // SUCCESS SCREEN
            Spacer(modifier = Modifier.height(25.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(26.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 4.dp
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {

                    // Success icon
                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFFE2F7EC),
                                CircleShape
                            )
                            .padding(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "✓",
                            fontSize = 48.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15965B)
                        )
                    }

                    Text(
                        text = "Booking Confirmed!",
                        fontSize = 25.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172B4D)
                    )

                    Text(
                        text = "Your repair service request has been submitted successfully.",
                        fontSize = 14.sp,
                        color = Color(0xFF778397),
                        lineHeight = 21.sp
                    )

                    // Status
                    Box(
                        modifier = Modifier
                            .background(
                                Color(0xFFE2F7EC),
                                RoundedCornerShape(50.dp)
                            )
                            .padding(
                                horizontal = 18.dp,
                                vertical = 9.dp
                            )
                    ) {
                        Text(
                            text = "✓  Request Submitted",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF168653)
                        )
                    }
                }
            }

            // Professional details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "YOUR PROFESSIONAL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )

                    Text(
                        text = provider.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172B4D)
                    )

                    Text(
                        text = provider.service,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "⭐ ${provider.rating}  •  ${provider.price}",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }

            // Booking summary
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 2.dp
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(15.dp)
                ) {
                    Text(
                        text = "Booking Summary",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172B4D)
                    )

                    SummaryRow("Customer", customerName)
                    SummaryRow("Phone", phoneNumber)
                    SummaryRow("Service Date", preferredDate)
                    SummaryRow("Address", address)
                }
            }

            // Next step message
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEAF2FF)
                )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Text(
                        text = "What's Next?",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF174A91)
                    )

                    Text(
                        text = "Your request has been recorded. Please wait for the professional to contact you regarding your repair service.",
                        fontSize = 13.sp,
                        color = Color(0xFF52627A),
                        lineHeight = 20.sp
                    )
                }
            }

            // Done button
            Button(
                onClick = onBack,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue
                )
            ) {
                Text(
                    text = "Done  →",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            // BOOKING FORM
            Column(
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Text(
                    text = "Book Your Repair Service",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF102A56)
                )

                Text(
                    text = "Fill in your details to request a professional repair service.",
                    fontSize = 13.sp,
                    color = Color(0xFF778397)
                )
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "SELECTED PROFESSIONAL",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Gray
                    )

                    Text(
                        text = provider.name,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF172B4D)
                    )

                    Text(
                        text = provider.service,
                        fontSize = 13.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = "⭐ ${provider.rating}  •  ${provider.price}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryBlue
                    )
                }
            }

            Text(
                text = "Your Information",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF172B4D)
            )

            OutlinedTextField(
                value = customerName,
                onValueChange = { value ->
                    customerName = value.filter {
                        it.isLetter() || it == ' '
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                ),
                label = { Text("Full Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = phoneNumber,
                onValueChange = { value ->
                    phoneNumber = value.filter {
                        it.isDigit()
                    }.take(10)
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                label = { Text("Phone Number") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )

            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Service Address") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(14.dp)
            )

            Text(
                text = "Service Details",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF172B4D)
            )

            OutlinedTextField(
                value = preferredDate,
                onValueChange = { value ->
                    preferredDate = value
                        .filter { it.isDigit() || it == '/' }
                        .take(10)
                },
                label = { Text("Preferred Service Date") },
                placeholder = { Text("DD/MM/YYYY") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text
                ),
                trailingIcon = {
                    IconButton(onClick = {
                        showDatePicker = true
                    }) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Choose date"
                        )
                    }
                }
            )

            if (showDatePicker) {
                DatePickerDialog(
                    onDismissRequest = {
                        showDatePicker = false
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis?.let { millis ->
                                val formatter = SimpleDateFormat(
                                    "dd/MM/yyyy",
                                    Locale.getDefault()
                                ).apply {
                                    timeZone = java.util.TimeZone.getTimeZone("UTC")
                                }

                                preferredDate = formatter.format(Date(millis))
                            }

                            showDatePicker = false
                        }) {
                            Text("Confirm")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showDatePicker = false
                        }) {
                            Text("Cancel")
                        }
                    }
                ) {
                    DatePicker(state = datePickerState)
                }
            }

            OutlinedTextField(
                value = problemDescription,
                onValueChange = { problemDescription = it },
                label = { Text("Describe Your Problem") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4,
                shape = RoundedCornerShape(14.dp)
            )

            if (submitError != null) {
                Text(
                    text = submitError.orEmpty(),
                    color = Color(0xFFDC2626),
                    fontSize = 13.sp
                )
            }

            Button(
                onClick = {
                    if (isSubmitting || bookingSubmitted) return@Button
                    isSubmitting = true
                    submitError = null

                    onBookingSubmit(
                        RepairBooking(
                            customerName = customerName.trim(),
                            phoneNumber = phoneNumber.trim(),
                            address = address.trim(),
                            preferredDate = preferredDate.trim(),
                            problemDescription = problemDescription.trim(),
                            providerName = provider.name,
                            providerPhone = provider.phoneNumber,
                            providerRating = provider.rating.toDoubleOrNull() ?: 0.0,
                            providerImage = provider.imageUrl,
                            providerCategory = provider.service,
                            professionalUid = provider.professionalUid
                        )
                    ) { success, error ->
                        isSubmitting = false
                        if (success) {
                            bookingSubmitted = true
                        } else {
                            submitError = error ?: "Failed to submit booking. Please try again."
                        }
                    }
                },
                enabled = isFormValid && !isSubmitting && !bookingSubmitted,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(15.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryBlue,
                    disabledContainerColor = Color(0xFFD9DEE8)
                )
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Submit Booking Request  →",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(25.dp))
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            fontSize = 12.sp,
            color = Color.Gray
        )

        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF26364D)
        )
    }
}

fun isValidBookingDate(date: String): Boolean {
    return try {
        val formatter = SimpleDateFormat(
            "dd/MM/yyyy",
            Locale.getDefault()
        )
        formatter.isLenient = false

        val parsedDate = formatter.parse(date)

        parsedDate != null &&
                formatter.format(parsedDate) == date
    } catch (e: Exception) {
        false
    }
}