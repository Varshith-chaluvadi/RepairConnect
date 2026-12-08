package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.model.RepairBooking

private val ProBookingViolet = Color(0xFF7041B8)
private val ProBookingDark = Color(0xFF512A91)
private val ProBookingBackground = Color(0xFFF8F6FC)
private val ProBookingSecondary = Color(0xFF777080)

@Composable
fun ProBookingsScreen(
    bookings: List<RepairBooking>,
    modifier: Modifier = Modifier,
    onAcceptBooking: (RepairBooking) -> Unit,
    onCompleteBooking: (RepairBooking) -> Unit,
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
            .background(ProBookingBackground)
    ) {
        // HEADER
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
                color = ProBookingDark
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = "Review and manage customer repair requests",
                fontSize = 14.sp,
                color = ProBookingSecondary
            )

            Spacer(modifier = Modifier.height(20.dp))

            // BOOKING SUMMARY
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProSummaryCard(
                    title = "Open Bookings",
                    count = openBookings.size,
                    color = Color(0xFFF1E9FA),
                    modifier = Modifier.weight(1f)
                )

                ProSummaryCard(
                    title = "Closed Bookings",
                    count = closedBookings.size,
                    color = Color(0xFFEFEAF7),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // OPEN / CLOSED TABS
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White)
                .padding(5.dp)
        ) {
            ProBookingTab(
                title = "Open (${openBookings.size})",
                selected = selectedTab == 0,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = 0 }
            )

            ProBookingTab(
                title = "Closed (${closedBookings.size})",
                selected = selectedTab == 1,
                modifier = Modifier.weight(1f),
                onClick = { selectedTab = 1 }
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // BOOKING LIST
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
                        color = ProBookingDark
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = if (selectedTab == 0)
                            "New customer requests will appear here."
                        else
                            "Your completed and cancelled bookings will appear here.",
                        fontSize = 14.sp,
                        color = ProBookingSecondary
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
                    key = { it.firestoreId.ifBlank { "pro_${it.id}" } }
                ) { booking ->
                    ProBookingCard(
                        booking = booking,
                        onAcceptBooking = onAcceptBooking,
                        onCompleteBooking = onCompleteBooking,
                        onViewDetails = onViewDetails
                    )
                }
            }
        }
    }
}

@Composable
private fun ProSummaryCard(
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
                color = ProBookingDark
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = title,
                fontSize = 12.sp,
                color = ProBookingSecondary
            )
        }
    }
}

@Composable
private fun ProBookingTab(
    title: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(11.dp),
        color = if (selected) ProBookingViolet else Color.Transparent
    ) {
        Box(
            modifier = Modifier.padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) Color.White else ProBookingSecondary
            )
        }
    }
}

@Composable
private fun ProBookingCard(
    booking: RepairBooking,
    onAcceptBooking: (RepairBooking) -> Unit,
    onCompleteBooking: (RepairBooking) -> Unit,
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
            // BOOKING HEADING AND STATUS
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Customer Request",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProBookingDark
                    )
                }

                ProStatusBadge(booking.status)
            }

            Spacer(modifier = Modifier.height(18.dp))

            HorizontalDivider(color = Color(0xFFECE7F3))

            Spacer(modifier = Modifier.height(16.dp))

            // CUSTOMER DETAILS
            Text(
                text = "CUSTOMER DETAILS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ProBookingViolet,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            DetailRow(
                label = "Customer",
                value = booking.customerName
            )

            DetailRow(
                label = "Phone",
                value = booking.phoneNumber
            )

            DetailRow(
                label = "Date",
                value = booking.preferredDate
            )

            DetailRow(
                label = "Address",
                value = booking.address
            )

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color(0xFFECE7F3))

            Spacer(modifier = Modifier.height(16.dp))

            // SERVICE DETAILS
            Text(
                text = "SERVICE DETAILS",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = ProBookingViolet,
                letterSpacing = 1.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            DetailRow(
                label = "Service",
                value = booking.providerCategory
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Problem Description",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ProBookingDark
            )

            Spacer(modifier = Modifier.height(5.dp))

            Text(
                text = booking.problemDescription,
                fontSize = 14.sp,
                color = ProBookingSecondary,
                lineHeight = 21.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedButton(
                onClick = {
                    onViewDetails(booking)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = ProBookingViolet
                )
            ) {
                Text("View Details")
            }

            // ACCEPT PENDING REQUEST
            if (booking.status == "Pending") {
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onAcceptBooking(booking)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProBookingViolet
                    )
                ) {
                    Text(
                        text = "Accept Booking",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // COMPLETE ACCEPTED REQUEST
            if (booking.status == "Accepted") {
                Spacer(modifier = Modifier.height(10.dp))

                Button(
                    onClick = {
                        onCompleteBooking(booking)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF15803D)
                    )
                ) {
                    Text(
                        text = "Mark as Completed",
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
            color = ProBookingSecondary
        )

        Text(
            text = value,
            modifier = Modifier.weight(1f),
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = ProBookingDark
        )
    }
}

@Composable
private fun ProStatusBadge(status: String) {
    val backgroundColor = when (status) {
        "Pending" -> Color(0xFFFFF7E6)
        "Accepted" -> Color(0xFFF1E9FA)
        "Completed" -> Color(0xFFDCFCE7)
        "Cancelled" -> Color(0xFFFEE2E2)
        else -> Color(0xFFF1F5F9)
    }

    val textColor = when (status) {
        "Pending" -> Color(0xFFB45309)
        "Accepted" -> ProBookingDark
        "Completed" -> Color(0xFF15803D)
        "Cancelled" -> Color(0xFFB91C1C)
        else -> ProBookingSecondary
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