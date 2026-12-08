
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val ProAccountBlue = Color(0xFF7041B8)
private val ProAccountBackground = Color(0xFFF8F5FC)
private val ProAccountLightPurple = Color(0xFFF1E9FA)

@Composable
fun ProSettingsScreen(
    onSettingsClick: () -> Unit,
    onEditProfile: () -> Unit,
    onMyBookings: () -> Unit,
    onMyServices: () -> Unit,
    onLogout: () -> Unit
) {
    var fullName by remember { mutableStateOf("Loading...") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    val auth = com.google.firebase.auth.FirebaseAuth.getInstance()
    val db = com.google.firebase.firestore.FirebaseFirestore.getInstance()
    val uid = auth.currentUser?.uid

    LaunchedEffect(uid) {
        if (uid != null) {
            db.collection("professionals")
                .document(uid)
                .get()
                .addOnSuccessListener { document ->
                    fullName = document.getString("fullName")
                        ?: auth.currentUser?.displayName
                                ?: "Professional"

                    email = document.getString("email")
                        ?: auth.currentUser?.email.orEmpty()

                    phone = document.getString("phone")
                        ?: document.getString("phoneNumber")
                                ?: ""
                }
                .addOnFailureListener {
                    fullName = auth.currentUser?.displayName ?: "Professional"
                    email = auth.currentUser?.email.orEmpty()
                }
        } else {
            fullName = "Not logged in"
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Are you sure you want to logout?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        onLogout()
                    }
                ) {
                    Text("Logout", color = ProAccountBlue)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProAccountBackground)
            .verticalScroll(rememberScrollState())
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 50.dp,
                bottom = 100.dp
            )
    ) {
        // Account header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Account",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )

            IconButton(onClick = onSettingsClick) {
                Icon(
                    Icons.Outlined.Settings,
                    contentDescription = "Account Settings",
                    tint = Color.DarkGray,
                    modifier = Modifier.size(28.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Professional profile card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .background(
                            ProAccountLightPurple,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        fullName.firstOrNull()?.uppercase() ?: "P",
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProAccountBlue
                    )
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    fullName,
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(Modifier.height(6.dp))

                Text(
                    email,
                    fontSize = 14.sp,
                    color = Color.Gray
                )

                Spacer(Modifier.height(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.Phone,
                        contentDescription = null,
                        tint = ProAccountBlue,
                        modifier = Modifier.size(17.dp)
                    )

                    Spacer(Modifier.width(6.dp))

                    Text(
                        phone,
                        fontSize = 14.sp,
                        color = Color.Gray
                    )
                }

                Spacer(Modifier.height(18.dp))

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = ProAccountLightPurple
                ) {
                    Text(
                        "RepairConnect Professional",
                        color = ProAccountBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
                    )
                }
            }
        }

        Spacer(Modifier.height(22.dp))

        // Account menu
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(2.dp)
        ) {
            Column(
                Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            ) {
                ProProfileMenuRow(
                    Icons.Outlined.Person,
                    "Edit Profile"
                ) {
                    onEditProfile()
                }

                ProProfileMenuRow(
                    Icons.Outlined.CalendarMonth,
                    "My Bookings"
                ) {
                    onMyBookings()
                }

                ProProfileMenuRow(
                    Icons.Outlined.Build,
                    "My Services"
                ) {
                    onMyServices()
                }

                ProProfileMenuRow(
                    Icons.Outlined.Logout,
                    "Logout",
                    showDivider = false
                ) {
                    showLogoutDialog = true
                }
            }
        }
    }
}

@Composable
private fun ProProfileMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    showDivider: Boolean = true,
    onClick: () -> Unit
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(65.dp)
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = Color.DarkGray,
                modifier = Modifier.size(25.dp)
            )

            Spacer(Modifier.width(20.dp))

            Text(
                title,
                fontSize = 16.sp,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color.Gray
            )
        }

        if (showDivider) {
            HorizontalDivider(color = Color(0xFFF1F1F1))
        }
    }
}

@Composable
fun ProAccountSettingsScreen(
    onBack: () -> Unit,
    onChangePassword: () -> Unit,
    onDeleteAccount: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ProAccountBackground)
            .padding(horizontal = 20.dp)
            .padding(top = 40.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back"
                )
            }

            Text(
                "Account Settings",
                fontSize = 25.sp,
                fontWeight = FontWeight.Bold,
                color = ProAccountBlue
            )
        }

        Spacer(Modifier.height(28.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(3.dp)
        ) {
            Column(
                Modifier.padding(
                    horizontal = 20.dp,
                    vertical = 8.dp
                )
            ) {
                ProSettingsRow(
                    Icons.Outlined.Lock,
                    "Change Password",
                    onChangePassword
                )

                ProSettingsRow(
                    Icons.Outlined.Delete,
                    "Delete Account",
                    onDeleteAccount,
                    showDivider = false
                )
            }
        }
    }
}

@Composable
private fun ProSettingsRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    onClick: () -> Unit,
    showDivider: Boolean = true
) {
    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(90.dp)
                .clickable { onClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                tint = Color.DarkGray
            )

            Spacer(Modifier.width(28.dp))

            Text(
                title,
                fontSize = 19.sp,
                modifier = Modifier.weight(1f)
            )

            Icon(
                Icons.Outlined.ChevronRight,
                contentDescription = null,
                tint = Color.Gray,
                modifier = Modifier.size(28.dp)
            )
        }

        if (showDivider) {
            HorizontalDivider(color = Color(0xFFF1F1F1))
        }
    }
}
