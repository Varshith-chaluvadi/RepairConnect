package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val RepairBlue = Color(0xFF1769D2)
private val RepairViolet = Color(0xFF7546C8)
private val PageBackground = Color(0xFFF5F9FF)

@Composable
fun WelcomeScreen(
    onCustomerClick: () -> Unit,
    onProfessionalClick: () -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFE5F1FF),
                        Color.White,
                        Color(0xFFF4F8FF)
                    )
                )
            )
    ) {
        val compact = maxHeight < 700.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(if (compact) 8.dp else 20.dp))

            // App logo
            Box(
                modifier = Modifier
                    .size(if (compact) 76.dp else 92.dp)
                    .shadow(10.dp, RoundedCornerShape(26.dp))
                    .background(Color.White, RoundedCornerShape(26.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🛠️",
                    fontSize = if (compact) 40.sp else 48.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // App name
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Repair",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF153B70)
                )
                Text(
                    text = "Connect",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = RepairViolet
                )
            }

            Text(
                text = "Home Repair & Service Platform",
                fontSize = 14.sp,
                color = Color(0xFF78869A)
            )

            Spacer(modifier = Modifier.height(if (compact) 22.dp else 34.dp))

            // Illustration area
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 125.dp else 165.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 120.dp else 150.dp)
                        .background(
                            Color(0xFFE4F1FF),
                            CircleShape
                        )
                )

                Text(
                    text = "👨‍🔧",
                    fontSize = if (compact) 90.sp else 112.sp
                )

                FloatingTool(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 30.dp, top = 15.dp),
                    emoji = "🔌",
                    color = RepairViolet
                )

                FloatingTool(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 30.dp, top = 15.dp),
                    emoji = "🚰",
                    color = RepairBlue
                )

                FloatingTool(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp, bottom = 5.dp),
                    emoji = "🔧",
                    color = Color(0xFF8063C7)
                )

                FloatingTool(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 12.dp, bottom = 5.dp),
                    emoji = "📱",
                    color = Color(0xFF36A99B)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Welcome to RepairConnect!",
                fontSize = if (compact) 23.sp else 26.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF142D50),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Choose how you want to use the app",
                fontSize = 15.sp,
                color = Color(0xFF7B8797),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(if (compact) 24.dp else 32.dp))

            // Customer card
            RoleCard(
                emoji = "👩‍💼",
                title = "I'm a Customer",
                description = "Find trusted professionals and book repair services.",
                accent = RepairBlue,
                background = Color(0xFFEAF4FF),
                onClick = onCustomerClick
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Professional card
            RoleCard(
                emoji = "👨‍🔧",
                title = "I'm a Professional",
                description = "Register your services and receive customer bookings.",
                accent = RepairViolet,
                background = Color(0xFFF2EBFF),
                onClick = onProfessionalClick
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = "Your home, in trusted hands.",
                fontSize = 13.sp,
                color = Color(0xFF9AA6B5),
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun FloatingTool(
    modifier: Modifier = Modifier,
    emoji: String,
    color: Color
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .shadow(5.dp, CircleShape)
            .background(color, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(text = emoji, fontSize = 22.sp)
    }
}

@Composable
private fun RoleCard(
    emoji: String,
    title: String,
    description: String,
    accent: Color,
    background: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 126.dp)
            .shadow(5.dp, RoundedCornerShape(25.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(25.dp),
        colors = CardDefaults.cardColors(
            containerColor = background
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .background(Color.White.copy(alpha = 0.8f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(text = emoji, fontSize = 43.sp)
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = description,
                    fontSize = 13.sp,
                    lineHeight = 19.sp,
                    color = Color(0xFF596779)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(
                        accent.copy(alpha = 0.13f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "➜",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
            }
        }
    }
}