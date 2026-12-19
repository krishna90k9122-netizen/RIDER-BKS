package com.example.riderbks.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.DeliveryOrder
import com.example.riderbks.data.RiderUiState
import com.example.riderbks.ui.components.BksAvatarInitials
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@Composable
fun RiderHomeScreen(
    state: RiderUiState,
    onToggleOnline: (Boolean) -> Unit,
    onOpenOrderOffer: (DeliveryOrder) -> Unit,
    onSeeAllOrders: () -> Unit,
    onResumeActiveTrip: () -> Unit,
    onOpenEarnings: () -> Unit,
    onOpenFeatures: () -> Unit,
    onMarkNotificationsRead: () -> Unit,
    onSimulateIncomingOrder: () -> Unit
) {
    var showNotifications by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Top Header Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onOpenFeatures) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Key Features",
                    tint = BksTheme.colors.textPrimary,
                    modifier = Modifier.size(28.dp)
                )
            }

            Box {
                IconButton(
                    onClick = {
                        showNotifications = true
                        onMarkNotificationsRead()
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Notifications,
                        contentDescription = "Notifications",
                        tint = BksTheme.colors.textPrimary,
                        modifier = Modifier.size(26.dp)
                    )
                }
                if (state.unreadNotificationCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 6.dp)
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(BksRed),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = state.unreadNotificationCount.toString(),
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Profile Greeting Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BksAvatarInitials(name = state.profile.name, isOnline = state.isOnline, size = 54.dp)
            Spacer(Modifier.width(14.dp))
            Column {
                Text(
                    text = state.profile.name,
                    color = BksTheme.colors.textPrimary,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onToggleOnline(!state.isOnline) }
                        .padding(vertical = 2.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (state.isOnline) BksGreen else BksTheme.colors.textMuted)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (state.isOnline) "Online" else "Offline",
                        color = if (state.isOnline) BksGreen else BksTheme.colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = null,
                        tint = BksTheme.colors.textSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        // Today's Earnings Hero Card
        BksCard(
            modifier = Modifier.fillMaxWidth(),
            onClick = onOpenEarnings,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Today's Earnings",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹${state.earnings.totalEarnings.toInt()}",
                            color = BksTheme.colors.textPrimary,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.width(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(bottom = 5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = BksGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${state.earnings.trendPercent}%",
                                color = BksGreen,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(BksYellow),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = "Wallet",
                        tint = Color(0xFF0A0C0F),
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
        }

        // 3-Column KPI Stat Cards
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            HomeStatTile(
                icon = Icons.Rounded.TwoWheeler,
                value = state.deliveredToday.toString(),
                label = "Delivered",
                modifier = Modifier.weight(1f)
            )
            HomeStatTile(
                icon = Icons.Rounded.Schedule,
                value = state.inProgressCount.toString(),
                label = "In Progress",
                modifier = Modifier.weight(1f)
            )
            HomeStatTile(
                icon = Icons.Rounded.Star,
                value = String.format("%.1f", state.profile.rating),
                label = "Rating",
                modifier = Modifier.weight(1f)
            )
        }

        // Go Online Switch Card
        BksCard(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (state.isOnline) "Go Online" else "Currently Offline",
                        color = BksTheme.colors.textPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state.isOnline) "Receiving nearby delivery orders" else "Start receiving orders",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = state.isOnline,
                    onCheckedChange = onToggleOnline,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = BksYellow,
                        uncheckedThumbColor = BksTheme.colors.textSecondary,
                        uncheckedTrackColor = BksTheme.colors.border
                    )
                )
            }
        }

        // Active Trip Resume Banner
        if (state.activeOrder != null) {
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = BksYellowSoft,
                borderColor = BksYellow.copy(alpha = 0.7f),
                onClick = onResumeActiveTrip,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(BksYellow),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = null,
                            tint = Color(0xFF0A0C0F),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Active Trip • ${state.activeOrder.orderCode}",
                            color = BksYellow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${state.activeOrder.status.label} • ${state.activeOrder.dropArea}",
                            color = BksTheme.colors.textPrimary,
                            fontSize = 12.sp
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Open Trip",
                        tint = BksYellow
                    )
                }
            }
        }

        // New Orders Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "New Orders",
                color = BksTheme.colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "See All >",
                color = BksYellow,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAllOrders)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }

        // Featured Offer Cards
        state.availableOffers.take(2).forEach { offer ->
            BksCard(
                modifier = Modifier.fillMaxWidth(),
                onClick = { onOpenOrderOffer(offer) },
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(BksYellowSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TwoWheeler,
                            contentDescription = null,
                            tint = BksYellow,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${offer.distanceToPickupKm} km • ${offer.pickupArea}",
                            color = BksTheme.colors.textPrimary,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "₹${offer.riderEarning.toInt()}  •  Drop: ${offer.dropArea}",
                            color = BksYellow,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = BksTheme.colors.textSecondary
                    )
                }
            }
        }

        // Quick Demo Alert Trigger Button
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onSimulateIncomingOrder),
            color = BksTheme.colors.cardElevated,
            shape = RoundedCornerShape(14.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = BksYellow,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Preview Incoming Order Ring Alert (30s)",
                    color = BksTheme.colors.textPrimary,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(10.dp))
    }

    if (showNotifications) {
        AlertDialog(
            onDismissRequest = { showNotifications = false },
            containerColor = BksTheme.colors.surface,
            title = {
                Text("Notifications", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    state.notifications.forEach { n ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(BksTheme.colors.card)
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(n.title, color = BksYellow, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(n.timeAgo, color = BksTheme.colors.textMuted, fontSize = 11.sp)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(n.message, color = BksTheme.colors.textSecondary, fontSize = 12.sp)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showNotifications = false }) {
                    Text("Close", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun HomeStatTile(
    icon: ImageVector,
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    BksCard(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = BksYellow,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = value,
                color = BksTheme.colors.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = label,
                color = BksTheme.colors.textSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
