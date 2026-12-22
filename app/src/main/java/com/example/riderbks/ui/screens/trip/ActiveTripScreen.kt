package com.example.riderbks.ui.screens.trip

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.view.WindowManager
import androidx.compose.foundation.background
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Directions
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.DeliveryOrder
import com.example.riderbks.data.OrderStatus
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.OsmLiveTrackingMap
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@Composable
fun ActiveTripScreen(
    order: DeliveryOrder,
    riderLat: Double,
    riderLng: Double,
    isLoading: Boolean = false,
    pinError: String?,
    showSuccessModal: Boolean,
    lastEarned: Double,
    onAdvanceStatus: (deliveryPin: String?) -> Unit,
    onOpenChat: () -> Unit,
    onDismissSuccess: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    var recenterTick by remember { mutableIntStateOf(0) }
    var pinInput by remember { mutableStateOf("") }

    // Keep screen awake while navigating an active delivery
    DisposableEffect(Unit) {
        val window = (context as? Activity)?.window
        window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
    }

    val isHeadingToDrop = order.status in listOf(
        OrderStatus.PARCEL_PICKED_UP,
        OrderStatus.IN_TRANSIT,
        OrderStatus.NEAR_DESTINATION
    )

    val progress = when (order.status) {
        OrderStatus.RIDER_ASSIGNED -> 0.22f
        OrderStatus.RIDER_REACHED_PICKUP -> 0.42f
        OrderStatus.PARCEL_PICKED_UP -> 0.60f
        OrderStatus.IN_TRANSIT -> 0.78f
        OrderStatus.NEAR_DESTINATION -> 0.92f
        OrderStatus.DELIVERED -> 1f
        else -> 0.1f
    }

    val targetLat = if (isHeadingToDrop) order.dropLat else order.pickupLat
    val targetLng = if (isHeadingToDrop) order.dropLng else order.pickupLng
    val targetLabel = if (isHeadingToDrop) order.dropArea else order.pickupArea

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-Screen Live Tracking Map
        OsmLiveTrackingMap(
            pickupLat = order.pickupLat,
            pickupLng = order.pickupLng,
            dropLat = order.dropLat,
            dropLng = order.dropLng,
            riderLat = riderLat,
            riderLng = riderLng,
            isHeadingToDrop = isHeadingToDrop,
            recenterTick = recenterTick
        )

        // Top Overlay Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xCC0A0C0F)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.White
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xEE14181F)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .clip(CircleShape)
                            .background(BksGreen)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (isHeadingToDrop) "On the Way" else order.status.label,
                        color = Color.White,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Surface(
                shape = CircleShape,
                color = Color(0xCC0A0C0F)
            ) {
                IconButton(
                    onClick = {
                        val geoUri = Uri.parse("geo:$targetLat,$targetLng?q=$targetLat,$targetLng(${Uri.encode(targetLabel)})")
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, geoUri)) }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Directions,
                        contentDescription = "Navigate in Google Maps",
                        tint = BksYellow
                    )
                }
            }
        }

        // Right Floating Action Buttons (Recenter, Call, Chat)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 14.dp, bottom = 90.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            FloatingMapAction(
                icon = Icons.Rounded.MyLocation,
                contentDesc = "Recenter",
                onClick = { recenterTick++ }
            )
            FloatingMapAction(
                icon = Icons.AutoMirrored.Rounded.Chat,
                contentDesc = "Chat Customer",
                tint = BksYellow,
                onClick = onOpenChat
            )
            FloatingMapAction(
                icon = Icons.Rounded.Call,
                contentDesc = "Call Customer",
                tint = BksGreen,
                onClick = {
                    val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${order.customerPhone}"))
                    runCatching { context.startActivity(dialIntent) }
                }
            )
        }

        // Bottom Delivery Stepper Sheet
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = BksTheme.colors.surface,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            shadowElevation = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // Status & Distance Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(BksYellowSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = null,
                            tint = BksYellow,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = order.status.label,
                            color = BksTheme.colors.textPrimary,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${if (isHeadingToDrop) order.tripDistanceKm else order.distanceToPickupKm} km • ${order.etaMinutes} min • ${order.customerName}",
                            color = BksTheme.colors.textSecondary,
                            fontSize = 13.sp
                        )
                    }
                    Text(
                        text = "₹${order.riderEarning.toInt()}",
                        color = BksYellow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }

                Spacer(Modifier.height(14.dp))

                // Progress Line (Pickup -> Deliver)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = BksGreen,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = BksGreen,
                        trackColor = BksTheme.colors.border
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = if (isHeadingToDrop) BksYellow else BksTheme.colors.textMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Pickup", color = BksTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Deliver", color = BksTheme.colors.textSecondary, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }

                Spacer(Modifier.height(12.dp))

                // Current Target Address & Parcel Summary Card
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(BksTheme.colors.card)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = null,
                            tint = if (isHeadingToDrop) BksRed else BksYellow,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isHeadingToDrop) "DROP: ${order.dropAddress}" else "PICKUP: ${order.pickupAddress}",
                            color = BksTheme.colors.textPrimary,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 2
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = Icons.Rounded.Inventory2,
                                contentDescription = null,
                                tint = BksYellow,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "${order.parcelWeightKg} kg • ${order.parcelNote}",
                                color = BksTheme.colors.textSecondary,
                                fontSize = 11.sp,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = if (order.paymentMethod.equals("CASH", true)) "COD ₹${order.riderPayableAmount.toInt()}" else "PREPAID",
                            color = if (order.paymentMethod.equals("CASH", true)) BksYellow else BksGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Cash Collect & 4-Digit Delivery PIN Card (Only shown at NEAR_DESTINATION)
                if (order.status == OrderStatus.NEAR_DESTINATION) {
                    Spacer(Modifier.height(14.dp))
                    if (order.riderPayableAmount > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(BksYellowSoft)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Payments, contentDescription = null, tint = BksYellow)
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = "Collect ₹${order.riderPayableAmount.toInt()} Cash from Customer",
                                color = BksYellow,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    OutlinedTextField(
                        value = pinInput,
                        onValueChange = { if (it.length <= 4) pinInput = it.filter(Char::isDigit) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = {
                            Text("Enter Customer's 4-digit Delivery PIN")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BksYellow,
                            unfocusedBorderColor = BksTheme.colors.border,
                            focusedLabelColor = BksYellow,
                            focusedTextColor = BksTheme.colors.textPrimary,
                            unfocusedTextColor = BksTheme.colors.textPrimary
                        )
                    )
                    if (!pinError.isNullOrBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(pinError, color = BksRed, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }

                Spacer(Modifier.height(16.dp))

                BksPrimaryButton(
                    text = if (isLoading) "Updating..." else order.status.nextCtaLabel(),
                    enabled = !isLoading,
                    onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        if (order.status == OrderStatus.NEAR_DESTINATION) {
                            onAdvanceStatus(pinInput)
                        } else {
                            onAdvanceStatus(null)
                        }
                    }
                )
            }
        }
    }

    if (showSuccessModal) {
        AlertDialog(
            onDismissRequest = onDismissSuccess,
            containerColor = BksTheme.colors.surface,
            title = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = BksGreen,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "Delivery Completed!",
                        color = BksTheme.colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            text = {
                Text(
                    text = "PIN verified successfully. ₹${lastEarned.toInt()} has been credited to your BKS Rider wallet.",
                    color = BksTheme.colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissSuccess) {
                    Text("Back to Home", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun FloatingMapAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDesc: String,
    tint: Color = Color.White,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier.size(48.dp),
        shape = CircleShape,
        color = Color(0xEE14181F),
        shadowElevation = 6.dp
    ) {
        IconButton(onClick = onClick) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(22.dp))
        }
    }
}
