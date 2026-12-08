package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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

private val PrimaryBlue = Color(0xFF2563EB)
private val DarkText = Color(0xFF172554)
private val BackgroundColor = Color(0xFFF3F6FC)
private val SecondaryText = Color(0xFF64748B)

@Composable
fun BookingsScreen(
    bookings: List<RepairBooking>,
    modifier: Modifier = Modifier,
    onCancelBooking: (RepairBooking) -> Unit,
    onViewDetails: (RepairBooking) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val openBookings = bookings.filter {
        it.status == "Pending" || it.status == "Accepted"
    }

    val closedBookings = bookings.filter {
        it.status == "Completed" || it.status == "Cancelled"
    }

    val displayedBookings =
        if (selectedTab == 0) openBookings else closedBookings

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundColor)
    ) {
        // Header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 20.dp, vertical = 22.dp)
        ) {
            Text(
                text = "My Bookings",
                fontSize = 27.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Track and manage your repair services",
                fontSize = 14.sp,
                color = SecondaryText
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Booking summary
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                SummaryCard(
                    title = "Open Bookings",
                    count = openBookings.size,
                    color = Color(0xFFEFF6FF),
                    modifier = Modifier.weight(1f)
                )

                SummaryCard(
                    title = "Closed Bookings",
                    count = closedBookings.size,
                    color = Color(0xFFF0FDF4),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Open / Closed tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(5.dp)
        ) {
            BookingTab(
                title = "Open (${openBookings.size})",
                selected = selectedTab == 0,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = 0 }
            )

            BookingTab(
                title = "Closed (${closedBookings.size})",
                selected = selectedTab == 1,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = 1 }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Booking list
        if (displayedBookings.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "📋",
                        fontSize = 52.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Text(
                        text = if (selectedTab == 0)
                            "No Open Bookings"
                        else
                            "No Closed Bookings",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (selectedTab == 0)
                            "Your upcoming repair bookings will appear here."
                        else
                            "Your completed and cancelled bookings will appear here.",
                        fontSize = 14.sp,
                        color = SecondaryText
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 24.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(
                    items = displayedBookings,
                    key = { it.firestoreId.ifBlank { "local_${it.id}" } }
                ) { booking ->
                    BookingCard(
                        booking = booking,
                        onCancelBooking = onCancelBooking,
                        onViewDetails = onViewDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = color
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = count.toString(),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = SecondaryText
            )
        }
    }
}

@Composable
private fun BookingTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) PrimaryBlue else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else SecondaryText
            )
        }
    }
}

@Composable
private fun BookingCard(
    booking: RepairBooking,
    onCancelBooking: (RepairBooking) -> Unit,
    onViewDetails: (RepairBooking) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp)
        ) {
            // Booking heading and status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Repair Booking",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }

                StatusBadge(booking.status)
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(color = Color(0xFFE8EDF5))

            Spacer(modifier = Modifier.height(16.dp))

            // Professional section
            Text(
                text = "YOUR PROFESSIONAL",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (booking.providerName.isBlank()) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = Color(0xFFF8FAFC)
                ) {
                    Text(
                        text = "Professional not yet allotted",
                        modifier = Modifier.padding(14.dp),
                        fontSize = 14.sp,
                        color = SecondaryText
                    )
                }
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (booking.providerImage.isNotBlank()) {
                        AsyncImage(
                            model = booking.providerImage,
                            contentDescription = "Professional profile photo",
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEFF6FF)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = booking.providerName
                                    .firstOrNull()?.uppercase() ?: "P",
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryBlue
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(13.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = booking.providerName,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )

                        if (booking.providerCategory.isNotBlank()) {
                            Text(
                                text = booking.providerCategory,
                                fontSize = 13.sp,
                                color = SecondaryText
                            )
                        }

                        if (booking.providerRating > 0.0) {
                            Text(
                                text = "⭐ ${booking.providerRating}",
                                fontSize = 13.sp,
                                color = Color(0xFFD97706)
                            )
                        }
                    }
                }

                if (booking.providerPhone.isNotBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "☎  ${booking.providerPhone}",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(color = Color(0xFFE8EDF5))

            Spacer(modifier = Modifier.height(16.dp))

            // Customer and booking details
            Text(
                text = "BOOKING DETAILS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            DetailRow("Customer", booking.customerName)
            DetailRow("Phone", booking.phoneNumber)
            DetailRow("Date", booking.preferredDate)
            DetailRow("Address", booking.address)

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Problem Description",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = DarkText
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = booking.problemDescription,
                fontSize = 14.sp,
                color = SecondaryText,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    onViewDetails(booking)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("View Details")
            }

            // Cancel button
            if (booking.status == "Pending") {
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = {
                        onCancelBooking(booking)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFDC2626)
                    )
                ) {
                    Text(
                        text = "Cancel Booking",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 9.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = label,
            modifier = Modifier.width(85.dp),
            fontSize = 13.sp,
            color = SecondaryText
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = DarkText
        )
    }
}

@Composable
private fun StatusBadge(status: String) {
    val backgroundColor = when (status) {
        "Pending" -> Color(0xFFFFF7E6)
        "Accepted" -> Color(0xFFEFF6FF)
        "Completed" -> Color(0xFFDCFCE7)
        "Cancelled" -> Color(0xFFFEE2E2)
        else -> Color(0xFFF1F5F9)
    }

    val textColor = when (status) {
        "Pending" -> Color(0xFFB45309)
        "Accepted" -> Color(0xFF1D4ED8)
        "Completed" -> Color(0xFF15803D)
        "Cancelled" -> Color(0xFFB91C1C)
        else -> SecondaryText
    }

    Surface(
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(
                horizontal = 12.dp,
                vertical = 7.dp
            ),
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}