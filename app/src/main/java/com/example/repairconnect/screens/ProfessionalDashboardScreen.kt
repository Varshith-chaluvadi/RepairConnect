
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.HeaderSection
import com.example.repairconnect.SearchSection
import com.example.repairconnect.SectionHeader
import com.example.repairconnect.model.RepairCategory

private val ProfessionalPurple = Color(0xFF7041B8)
private val ProfessionalDarkPurple = Color(0xFF512A91)
private val ProfessionalLightPurple = Color(0xFFF1E9FA)
private val ProfessionalBackground = Color(0xFFF8F5FC)
private val ProfessionalText = Color(0xFF24202B)

@Composable
fun ProfessionalDashboardScreen(
    professionalName: String,
    onBookingsClick: () -> Unit,
    onServicesClick: () -> Unit,
    onProfileClick: () -> Unit,
    onMessagesClick: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }

    val categories = listOf(
        RepairCategory("Mobile", "📱"),
        RepairCategory("Laptop", "💻"),
        RepairCategory("AC", "❄️"),
        RepairCategory("Plumbing", "🚰"),
        RepairCategory("Electrical", "💡"),
        RepairCategory("Home Appliances", "🧺"),
        RepairCategory("Carpenter", "🪚"),
        RepairCategory("Painting", "🎨")
    )

    Scaffold(
        containerColor = ProfessionalBackground,
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Text("🏠") },
                    label = { Text("Home") },
                    colors = professionalNavigationColors()
                )

                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                        onBookingsClick()
                    },
                    icon = { Text("📋") },
                    label = { Text("Bookings") },
                    colors = professionalNavigationColors()
                )

                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = {
                        selectedTab = 2
                        onMessagesClick()
                    },
                    icon = { Text("💬") },
                    label = { Text("Messages") },
                    colors = professionalNavigationColors()
                )

                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Text("👤") },
                    label = { Text("Account") },
                    colors = professionalNavigationColors()
                )
            }
        }
    ) { padding ->

        when (selectedTab) {

            // HOME
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    item {
                        HeaderSection(userName = professionalName)
                    }

                    item {
                        SearchSection(
                            onSearchChange = {
                                searchQuery = it
                            }
                        )
                    }

                    item {
                        ProfessionalBanner(
                            onClick = {
                                selectedTab = 1
                                onBookingsClick()
                            }
                        )
                    }

                    item {
                        SectionHeader(
                            title = "My Repair Services",
                            subtitle = "Manage the services you provide"
                        )
                    }

                    item {
                        com.example.repairconnect.CategoriesSection(
                            categories = categories,
                            onCategoryClick = {
                                onServicesClick()
                            }
                        )
                    }

                    item {
                        SectionHeader(
                            title = "Quick Actions",
                            subtitle = "Manage your professional account"
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "My Bookings",
                            description = "View and manage customer requests",
                            onClick = {
                                selectedTab = 1
                                onBookingsClick()
                            }
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "My Services",
                            description = "Update the repair services you offer",
                            onClick = onServicesClick
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "Messages",
                            description = "Chat with your customers",
                            onClick = {
                                selectedTab = 2
                                onMessagesClick()
                            }
                        )
                    }

                    item {
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }

            // BOOKINGS
            1 -> {
                ProfessionalSimpleTab(
                    title = "My Bookings",
                    subtitle = "Manage customer repair requests.",
                    actionTitle = "View Booking Requests",
                    onClick = onBookingsClick,
                    padding = padding
                )
            }

            // MESSAGES
            2 -> {
                ProfessionalSimpleTab(
                    title = "Messages",
                    subtitle = "Communicate with your customers.",
                    actionTitle = "Open Messages",
                    onClick = onMessagesClick,
                    padding = padding
                )
            }

            // ACCOUNT
            3 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        SectionHeader(
                            title = "My Account",
                            subtitle = "Manage your professional account"
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "My Professional Profile",
                            description = "View and edit your information",
                            onClick = onProfileClick
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "My Services",
                            description = "Manage your repair services",
                            onClick = onServicesClick
                        )
                    }

                    item {
                        ProfessionalActionCard(
                            title = "Settings",
                            description = "Professional account settings",
                            onClick = {}
                        )
                    }

                    item {
                        Button(
                            onClick = onLogout,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ProfessionalPurple
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Logout")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun professionalNavigationColors() =
    NavigationBarItemDefaults.colors(
        selectedIconColor = ProfessionalPurple,
        selectedTextColor = ProfessionalPurple,
        indicatorColor = ProfessionalLightPurple,
        unselectedIconColor = Color.Gray,
        unselectedTextColor = Color.Gray
    )

@Composable
private fun ProfessionalBanner(
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = ProfessionalLightPurple
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "Grow Your Repair Business",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = ProfessionalDarkPurple
                )

                Text(
                    "Stay on top of customer requests and manage your work.",
                    fontSize = 13.sp,
                    color = Color(0xFF6D5B83)
                )

                Button(
                    onClick = onClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ProfessionalPurple
                    )
                ) {
                    Text("View Bookings")
                }
            }

            Text("👨‍🔧", fontSize = 48.sp)
        }
    }
}

@Composable
private fun ProfessionalActionCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                title,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = ProfessionalDarkPurple
            )

            Text(
                description,
                fontSize = 13.sp,
                color = Color.Gray
            )
        }
    }
}

@Composable
private fun ProfessionalSimpleTab(
    title: String,
    subtitle: String,
    actionTitle: String,
    onClick: () -> Unit,
    padding: PaddingValues
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SectionHeader(
            title = title,
            subtitle = subtitle
        )

        ProfessionalActionCard(
            title = actionTitle,
            description = subtitle,
            onClick = onClick
        )
    }
}