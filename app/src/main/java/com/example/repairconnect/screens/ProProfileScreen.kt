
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import com.example.repairconnect.model.RepairBooking
import com.example.repairconnect.model.RepairProvider

private val ProProfileViolet = Color(0xFF7041B8)
private val ProProfileDarkViolet = Color(0xFF512A91)
private val ProProfileLightViolet = Color(0xFFF1E9FA)

@Composable
fun ProProfileScreen(
    provider: RepairProvider,
    onBack: () -> Unit,
    onBookingSubmit: (RepairBooking, (Boolean, String?) -> Unit) -> Unit,
    modifier: Modifier = Modifier
) {
    var showBookingForm by remember { mutableStateOf(false) }

    if (showBookingForm) {
        BookingFormScreen(
            provider = provider,
            onBack = { showBookingForm = false },
            onBookingSubmit = onBookingSubmit
        )
    } else {

        val services = when {
            provider.service.contains("Mobile", ignoreCase = true) ->
                listOf(
                    "Screen Replacement",
                    "Battery Replacement",
                    "Charging Port Repair",
                    "Speaker Repair"
                )

            provider.service.contains("Laptop", ignoreCase = true) ->
                listOf(
                    "Laptop Repair",
                    "Screen Replacement",
                    "Keyboard Repair",
                    "Software Installation"
                )

            provider.service.contains("AC", ignoreCase = true) ->
                listOf(
                    "AC Installation",
                    "AC Servicing",
                    "Gas Refilling",
                    "Cooling Problem Repair"
                )

            provider.service.contains("Plumbing", ignoreCase = true) ->
                listOf(
                    "Pipe Leakage Repair",
                    "Tap Repair",
                    "Drain Cleaning",
                    "Bathroom Fittings"
                )

            provider.service.contains("Electric", ignoreCase = true) ->
                listOf(
                    "Wiring Repair",
                    "Fan Installation",
                    "Switchboard Repair",
                    "Electrical Inspection"
                )

            provider.service.contains("Home Appliance", ignoreCase = true) ->
                listOf(
                    "Washing Machine Repair",
                    "Refrigerator Repair",
                    "Microwave Repair",
                    "Appliance Servicing"
                )

            provider.service.contains("Carpenter", ignoreCase = true) ->
                listOf(
                    "Furniture Repair",
                    "Door Repair",
                    "Furniture Assembly",
                    "Woodwork"
                )

            provider.service.contains("Painting", ignoreCase = true) ->
                listOf(
                    "Wall Painting",
                    "Wall Crack Repair",
                    "Putty Work",
                    "Wall Touch-ups"
                )

            else -> listOf(
                "Inspection and Diagnosis",
                "Repair and Maintenance",
                "Service Consultation"
            )
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(Color(0xFFFAF8FD))
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Page heading
            Column(
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "Professional Details",
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProProfileDarkViolet
                )

                Text(
                    text = "Explore the professional and available services",
                    fontSize = 13.sp,
                    color = Color(0xFF81778E)
                )
            }

            // Professional information card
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
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(
                                ProProfileLightViolet,
                                CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = provider.icon,
                            fontSize = 52.sp
                        )
                    }

                    Text(
                        text = provider.name,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24202B)
                    )

                    Text(
                        text = provider.service,
                        fontSize = 14.sp,
                        color = Color(0xFF81778E)
                    )

                    Text(
                        text = "✓ Professional",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProProfileDarkViolet,
                        modifier = Modifier
                            .background(
                                ProProfileLightViolet,
                                RoundedCornerShape(20.dp)
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 7.dp
                            )
                    )

                    Text(
                        text = "⭐ ${provider.rating} / 5.0",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFD58A00),
                        modifier = Modifier
                            .background(
                                Color(0xFFFFF4D6),
                                RoundedCornerShape(20.dp)
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 8.dp
                            )
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Starting Price",
                        fontSize = 12.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = provider.price,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProProfileViolet
                    )
                }
            }

            // About professional section
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "About Professional",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProProfileDarkViolet
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Text(
                        text = "${provider.name} provides ${provider.service.lowercase()} services. Explore the services offered below and book the repair service you need.",
                        modifier = Modifier.padding(18.dp),
                        fontSize = 14.sp,
                        color = Color(0xFF6F6879),
                        lineHeight = 22.sp
                    )
                }
            }

            // Services offered section
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Services Offered",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProProfileDarkViolet
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        services.forEach { service ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            ProProfileLightViolet,
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "✓",
                                        color = ProProfileDarkViolet,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp
                                    )
                                }

                                Text(
                                    text = service,
                                    fontSize = 14.sp,
                                    color = Color(0xFF625A6D)
                                )
                            }
                        }
                    }
                }
            }

            // Booking section
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = ProProfileLightViolet
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Need a repair service?",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProProfileDarkViolet
                    )

                    Text(
                        text = "Book ${provider.name} and get your repair service started.",
                        fontSize = 13.sp,
                        color = Color(0xFF625A6D)
                    )

                    Button(
                        onClick = {
                            showBookingForm = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ProProfileViolet
                        )
                    ) {
                        Text(
                            text = "Book a Service  →",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}