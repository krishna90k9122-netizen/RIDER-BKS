package com.example.riderbks.ui.screens.order

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.R
import com.example.riderbks.data.DeliveryOrder
import com.example.riderbks.notifications.RiderNotificationManager
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksGreenSoft
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksRedSoft
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@Composable
fun IncomingOrderOverlay(
    order: DeliveryOrder,
    countdownSec: Int,
    onAccept: () -> Unit,
    onReject: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    DisposableEffect(order.orderCode) {
        RiderNotificationManager.startIncomingOrderAlertSoundAndVibration(context)
        onDispose {
            RiderNotificationManager.stopIncomingOrderAlertSoundAndVibration()
        }
    }

    val isUrgent = countdownSec <= 8
    val accentColor by animateColorAsState(
        targetValue = if (isUrgent) BksRed else BksYellow,
        animationSpec = tween(300),
        label = "accentColor"
    )
    val progress = (countdownSec / 30f).coerceIn(0f, 1f)
    val totalKm = order.distanceToPickupKm + order.tripDistanceKm
    val isCash = order.paymentMethod.equals("CASH", ignoreCase = true)

    val pulseTransition = rememberInfiniteTransition(label = "incomingPulse")
    val liveDotScale by pulseTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Reverse),
        label = "liveDot"
    )
    val acceptPulse by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Reverse),
        label = "acceptPulse"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090B0E))
            .clickable(enabled = false) {}
    ) {
        // Full-bleed top hero banner fading seamlessly into dark background
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .align(Alignment.TopCenter)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_new_order_banner),
                contentDescription = "New order banner",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Subtle warm top vignette + smooth bottom fade into #090B0E
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colorStops = arrayOf(
                                0.0f to Color(0xBB090B0E),
                                0.35f to Color(0x33090B0E),
                                0.78f to Color(0xCC090B0E),
                                1.0f to Color(0xFF090B0E)
                            )
                        )
                    )
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // ---------- TOP BAR (Live Badge + Close) ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Pulsing Live Offer Pill
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xCC11141A),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .scale(liveDotScale)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "NEW OFFER • ${order.orderCode}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }

                    // Close Button
                    Surface(
                        shape = CircleShape,
                        color = Color(0xCC141820),
                        border = BorderStroke(1.dp, Color(0xFF2B313D))
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Compact Countdown Strip right under header
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = accentColor,
                    trackColor = Color.White.copy(alpha = 0.14f)
                )
            }

            // ---------- MAIN CONTENT (Tight, Balanced, High-Contrast) ----------
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Hero Earning Card with Service Type & Payment Chip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xF013171F),
                    border = BorderStroke(1.2.dp, accentColor.copy(alpha = 0.45f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        accentColor.copy(alpha = 0.16f),
                                        Color.Transparent
                                    ),
                                    center = Offset(220f, 40f),
                                    radius = 520f
                                )
                            )
                            .padding(horizontal = 20.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(BksYellowSoft)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (order.serviceType.apiValue.contains("AUTO")) {
                                        Icons.Rounded.DirectionsCar
                                    } else {
                                        Icons.Rounded.TwoWheeler
                                    },
                                    contentDescription = null,
                                    tint = BksYellow,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = order.serviceType.displayName,
                                    color = BksYellow,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(if (isCash) BksYellowSoft else BksGreenSoft)
                                    .padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = if (isCash) BksYellow else BksGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (isCash && order.riderPayableAmount > 0) {
                                        "COD • ₹${order.riderPayableAmount.toInt()}"
                                    } else {
                                        "PREPAID"
                                    },
                                    color = if (isCash) BksYellow else BksGreen,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            Column {
                                Text(
                                    text = "Estimated Earning",
                                    color = Color(0xFF9CA3AF),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = "₹${order.riderEarning.toInt()}",
                                    color = Color.White,
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.Black,
                                    lineHeight = 52.sp
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                val ratePerKm = if (totalKm > 0) order.riderEarning / totalKm else 0.0
                                Text(
                                    text = "₹${String.format("%.1f", ratePerKm)}/km",
                                    color = BksGreen,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Total fare ₹${order.fareAmount.toInt()}",
                                    color = Color(0xFF8B93A1),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        Spacer(Modifier.height(14.dp))

                        // 3-Chip Trip Meta Strip
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MetaPill(
                                icon = Icons.Rounded.Route,
                                label = "${String.format("%.1f", totalKm)} km",
                                modifier = Modifier.weight(1f)
                            )
                            MetaPill(
                                icon = Icons.Rounded.AccessTime,
                                label = "~${order.etaMinutes} min",
                                modifier = Modifier.weight(1f)
                            )
                            MetaPill(
                                icon = Icons.Rounded.Inventory2,
                                label = "${order.parcelWeightKg} kg",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Route Timeline Card (Pickup -> dashed vertical line -> Drop)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF13171F),
                    border = BorderStroke(1.dp, Color(0xFF252B36))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(BksYellowSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.RadioButtonChecked,
                                        contentDescription = "Pickup",
                                        tint = BksYellow,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Canvas(
                                    modifier = Modifier
                                        .width(2.dp)
                                        .height(42.dp)
                                ) {
                                    drawLine(
                                        color = Color(0xFF3E4656),
                                        start = Offset(size.width / 2, 4f),
                                        end = Offset(size.width / 2, size.height - 4f),
                                        strokeWidth = 3f,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f), 0f)
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(BksRedSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = "Drop",
                                        tint = BksRed,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            Spacer(Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                // Pickup block
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "PICKUP",
                                        color = BksYellow,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                    DistanceBadge(text = "${order.distanceToPickupKm} km away")
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = order.pickupArea,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = order.pickupAddress,
                                    color = Color(0xFF8B93A1),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )

                                Spacer(Modifier.height(22.dp))

                                // Drop block
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "DROP",
                                        color = BksRed,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp
                                    )
                                    DistanceBadge(text = "${order.tripDistanceKm} km trip")
                                }
                                Spacer(Modifier.height(3.dp))
                                Text(
                                    text = order.dropArea,
                                    color = Color.White,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = order.dropAddress,
                                    color = Color(0xFF8B93A1),
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (order.parcelNote.isNotBlank()) {
                            Spacer(Modifier.height(14.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF1A1F29))
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Inventory2,
                                    contentDescription = null,
                                    tint = BksYellow,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = order.parcelNote,
                                    color = Color(0xFFD1D5DB),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // ---------- BOTTOM ACTION DOCK (Timer Ring + Reject / Accept) ----------
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = Color(0xFF11141A),
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                border = BorderStroke(1.dp, Color(0xFF232833))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Countdown Ring Integrated Cleanly into Dock
                        Box(
                            modifier = Modifier
                                .size(58.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                drawArc(
                                    color = Color(0xFF252B36),
                                    startAngle = 0f,
                                    sweepAngle = 360f,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx())
                                )
                                drawArc(
                                    color = accentColor,
                                    startAngle = -90f,
                                    sweepAngle = 360f * progress,
                                    useCenter = false,
                                    style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                                )
                            }
                            Text(
                                text = "${countdownSec}s",
                                color = if (isUrgent) BksRed else Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        // Reject Button (Sleek Dark-Outlined Red)
                        Button(
                            onClick = onReject,
                            modifier = Modifier
                                .weight(0.9f)
                                .height(58.dp),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BksRedSoft,
                                contentColor = BksRed
                            ),
                            border = BorderStroke(1.4.dp, BksRed.copy(alpha = 0.65f)),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(5.dp))
                            Text("Reject", fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        }

                        // Accept Button (Vibrant Pulsing Gold Primary CTA)
                        Button(
                            onClick = onAccept,
                            modifier = Modifier
                                .weight(1.35f)
                                .height(58.dp)
                                .scale(acceptPulse),
                            shape = RoundedCornerShape(18.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BksYellow,
                                contentColor = Color(0xFF0A0C0F)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp)
                        ) {
                            Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Accept Order", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isUrgent) "Hurry! Offer expires in $countdownSec seconds"
                        else "Accept to lock this delivery • Ringing active",
                        color = if (isUrgent) BksRed else Color(0xFF6B7280),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }
    }
}

@Composable
private fun MetaPill(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF1A1F29))
            .border(1.dp, Color(0xFF262D3A), RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = BksYellow, modifier = Modifier.size(15.dp))
        Spacer(Modifier.width(5.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DistanceBadge(text: String) {
    Text(
        text = text,
        color = Color(0xFFD1D5DB),
        fontSize = 11.sp,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1E2430))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    )
}
