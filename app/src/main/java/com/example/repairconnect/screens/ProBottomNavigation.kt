
package com.example.repairconnect.screens

import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ProPrimary = Color(0xFF7041B8)
private val ProLight = Color(0xFFF1E9FA)
private val ProUnselected = Color(0xFF88838F)

@Composable
fun ProBottomNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    unreadMessagesCount: Int = 0
) {
    NavigationBar(
        containerColor = Color.White
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Text("🏠") },
            label = { Text("Home") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ProPrimary,
                selectedTextColor = ProPrimary,
                unselectedIconColor = ProUnselected,
                unselectedTextColor = ProUnselected,
                indicatorColor = ProLight
            )
        )

        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Text("📋") },
            label = { Text("Bookings") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ProPrimary,
                selectedTextColor = ProPrimary,
                unselectedIconColor = ProUnselected,
                unselectedTextColor = ProUnselected,
                indicatorColor = ProLight
            )
        )

        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onTabSelected(2) },
            icon = {
                BadgedBox(
                    badge = {
                        if (unreadMessagesCount > 0) {
                            Badge(containerColor = ProPrimary, contentColor = Color.White) {
                                Text(
                                    text = if (unreadMessagesCount > 99) "99+" else unreadMessagesCount.toString()
                                )
                            }
                        }
                    }
                ) {
                    Text("💬")
                }
            },
            label = { Text("Messages") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = ProPrimary,
                selectedTextColor = ProPrimary,
                unselectedIconColor = ProUnselected,
                unselectedTextColor = ProUnselected,
                indicatorColor = ProLight
            )
        )

        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { onTabSelected(3) },
            icon = { Text("👤") },
            label = { Text("Account") },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFF7041B8),
                selectedTextColor = ProPrimary,
                unselectedIconColor = Color(0xFF88838F),
                unselectedTextColor = ProUnselected,
                indicatorColor = ProLight
            )
        )
    }
}