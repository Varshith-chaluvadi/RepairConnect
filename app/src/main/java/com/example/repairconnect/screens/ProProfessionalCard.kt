
package com.example.repairconnect.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.repairconnect.model.RepairProvider

private val ProCardViolet = Color(0xFF7041B8)
private val ProCardDarkViolet = Color(0xFF512A91)
private val ProCardLightViolet = Color(0xFFF1E9FA)

@Composable
fun ProProfessionalCard(
    provider: RepairProvider,
    onViewProfile: (RepairProvider) -> Unit,
    isSaved: Boolean = false,
    onFavoriteClick: (RepairProvider) -> Unit = {}
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {

                Card(
                    modifier = Modifier.size(72.dp),
                    shape = CircleShape,
                    colors = CardDefaults.cardColors(
                        containerColor = ProCardLightViolet
                    ),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = 0.dp
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = provider.icon,
                            fontSize = 34.sp
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(
                        text = provider.name,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF24202B)
                    )

                    Text(
                        text = provider.service,
                        fontSize = 12.sp,
                        color = Color(0xFF81778E)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(
                            text = "⭐ ${provider.rating}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFD58A00),
                            modifier = Modifier
                                .background(
                                    Color(0xFFFFF4D6),
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(
                                    horizontal = 9.dp,
                                    vertical = 5.dp
                                )
                        )

                        Text(
                            text = "Professional",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProCardDarkViolet,
                            modifier = Modifier
                                .background(
                                    ProCardLightViolet,
                                    RoundedCornerShape(8.dp)
                                )
                                .padding(
                                    horizontal = 9.dp,
                                    vertical = 5.dp
                                )
                        )
                    }
                }

                IconButton(
                    onClick = {
                        onFavoriteClick(provider)
                    },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = if (isSaved) {
                            Icons.Filled.Favorite
                        } else {
                            Icons.Outlined.FavoriteBorder
                        },
                        contentDescription = if (isSaved) {
                            "Remove from saved professionals"
                        } else {
                            "Save professional"
                        },
                        tint = if (isSaved) {
                            Color(0xFFE91E63)
                        } else {
                            Color(0xFF9AA3AF)
                        },
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = "Starting Price",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    Text(
                        text = provider.price,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProCardViolet
                    )
                }

                Text(
                    text = "View details",
                    fontSize = 12.sp,
                    color = Color(0xFF81778E)
                )
            }

            Button(
                onClick = {
                    onViewProfile(provider)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(13.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProCardViolet
                )
            ) {
                Text(
                    text = "View Profile",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}