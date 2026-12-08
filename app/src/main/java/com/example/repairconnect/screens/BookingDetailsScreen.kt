package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.repairconnect.model.RepairBooking

@Composable
fun BookingDetailsScreen(
    booking: RepairBooking,
    onBack: () -> Unit,
    onCancelBooking: (RepairBooking) -> Unit
) {
    val blue = Color(0xFF2563EB)
    val dark = Color(0xFF172554)
    val grey = Color(0xFF64748B)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF3F6FC))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Booking Details",
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
                color = dark
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Text(
                        "Repair Booking",
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = dark
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Booking Status",
                        color = grey,
                        fontSize = 13.sp
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        booking.status,
                        color = when (booking.status) {
                            "Pending" -> Color(0xFFB45309)
                            "Accepted" -> blue
                            "Completed" -> Color(0xFF15803D)
                            "Cancelled" -> Color(0xFFB91C1C)
                            else -> grey
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Professional Information",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = blue
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    if (booking.providerName.isBlank()) {
                        Text(
                            "Professional not yet allotted",
                            color = grey
                        )
                    } else {
                        Row(
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (booking.providerImage.isNotBlank()) {
                                AsyncImage(
                                    model = booking.providerImage,
                                    contentDescription = "Professional photo",
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFEFF6FF)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        booking.providerName
                                            .firstOrNull()?.uppercase() ?: "P",
                                        color = blue,
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    booking.providerName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = dark
                                )

                                Text(
                                    booking.providerCategory,
                                    color = grey,
                                    fontSize = 14.sp
                                )

                                if (booking.providerRating > 0.0) {
                                    Text(
                                        "⭐ ${booking.providerRating}",
                                        color = Color(0xFFD97706)
                                    )
                                }
                            }
                        }

                        if (booking.providerPhone.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            DetailItem(
                                "Professional Phone",
                                booking.providerPhone
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Customer Information",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = blue
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DetailItem("Customer Name", booking.customerName)
                    DetailItem("Phone Number", booking.phoneNumber)
                    DetailItem("Address", booking.address)
                    DetailItem("Preferred Date", booking.preferredDate)

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider()
                    Spacer(modifier = Modifier.height(20.dp))

                    Text(
                        "Repair Problem",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = blue
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        booking.problemDescription,
                        fontSize = 14.sp,
                        color = grey,
                        lineHeight = 22.sp
                    )

                    if (booking.status == "Pending") {
                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                onCancelBooking(booking)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFFDC2626)
                            )
                        ) {
                            Text("Cancel Booking")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailItem(
    label: String,
    value: String
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp)
    ) {
        Text(
            label,
            fontSize = 12.sp,
            color = Color(0xFF64748B)
        )

        Spacer(modifier = Modifier.height(3.dp))

        Text(
            value.ifBlank { "Not provided" },
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF172554)
        )
    }
}