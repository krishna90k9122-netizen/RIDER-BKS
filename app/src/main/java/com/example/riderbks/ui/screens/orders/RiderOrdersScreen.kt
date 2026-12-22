package com.example.riderbks.ui.screens.orders

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.DeliveryOrder
import com.example.riderbks.data.RiderUiState
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderOrdersScreen(
    state: RiderUiState,
    onOpenOffer: (DeliveryOrder) -> Unit,
    onResumeActive: () -> Unit,
    onRefreshHistory: () -> Unit = {},
    onRefreshAll: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val activeCount = if (state.activeOrder != null) 1 else 0
    val tabs = listOf(
        "Offers" to state.availableOffers.size,
        "Active" to activeCount,
        "Done" to state.completedOrdersList.size
    )

    LaunchedEffect(selectedTab) {
        if (selectedTab == 2) onRefreshHistory()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
    ) {
        BksTopBar(title = "Orders")

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 6.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(BksTheme.colors.card)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEachIndexed { idx, (label, count) ->
                val active = selectedTab == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (active) BksYellow else Color.Transparent)
                        .clickable { selectedTab = idx }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (count > 0) "$label ($count)" else label,
                        color = if (active) Color(0xFF0A0C0F) else BksTheme.colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        PullToRefreshBox(
            isRefreshing = state.isLoading,
            onRefresh = onRefreshAll,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        if (state.availableOffers.isEmpty()) {
                            item {
                                EmptyOrdersState(
                                    title = "No pending offers",
                                    subtitle = "Stay Online and pull down to refresh. New nearby orders ring automatically."
                                )
                            }
                        } else {
                            items(state.availableOffers, key = { it.id }) { order ->
                                OrderSummaryCard(
                                    order = order,
                                    ctaLabel = "View & Accept ₹${order.riderEarning.toInt()}",
                                    onClick = { onOpenOffer(order) }
                                )
                            }
                        }
                    }
                    1 -> {
                        val active = state.activeOrder
                        if (active == null) {
                            item {
                                EmptyOrdersState(
                                    title = "No active delivery",
                                    subtitle = "Accept an order from Offers to start live navigation."
                                )
                            }
                        } else {
                            item {
                                OrderSummaryCard(
                                    order = active,
                                    ctaLabel = "Open Live Tracking (${active.status.label})",
                                    onClick = onResumeActive
                                )
                            }
                        }
                    }
                    else -> {
                        if (state.completedOrdersList.isEmpty()) {
                            item {
                                EmptyOrdersState(
                                    title = "No completed trips yet",
                                    subtitle = "Your finished deliveries and payouts will appear here."
                                )
                            }
                        } else {
                            items(state.completedOrdersList, key = { it.id }) { order ->
                                BksCard(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = BksGreen, modifier = Modifier.size(20.dp))
                                            Spacer(Modifier.width(8.dp))
                                            Text(order.orderCode, color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold)
                                        }
                                        Text(
                                            text = "+₹${order.riderEarning.toInt()}",
                                            color = BksGreen,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 16.sp
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = "${order.pickupArea} → ${order.dropArea}",
                                        color = BksTheme.colors.textSecondary,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "${order.tripDistanceKm} km • ${order.paymentMethod}",
                                        color = BksTheme.colors.textMuted,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun OrderSummaryCard(
    order: DeliveryOrder,
    ctaLabel: String,
    onClick: () -> Unit
) {
    BksCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = BksYellow.copy(alpha = 0.3f),
        cornerRadius = 20.dp
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(BksYellowSoft),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.TwoWheeler, contentDescription = null, tint = BksYellow, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(order.orderCode, color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text("${order.tripDistanceKm} km • ${order.parcelWeightKg} kg • ${order.paymentMethod}", color = BksTheme.colors.textSecondary, fontSize = 12.sp)
                }
            }
            Text(
                text = "₹${order.riderEarning.toInt()}",
                color = BksYellow,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp
            )
        }

        Spacer(Modifier.height(14.dp))

        // Vertical dashed Pickup -> Drop timeline
        Row(verticalAlignment = Alignment.Top) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 2.dp)) {
                Icon(Icons.Rounded.RadioButtonChecked, contentDescription = null, tint = BksYellow, modifier = Modifier.size(16.dp))
                Canvas(modifier = Modifier.width(2.dp).height(20.dp)) {
                    drawLine(
                        color = Color(0xFF3E4656),
                        start = Offset(size.width / 2, 2f),
                        end = Offset(size.width / 2, size.height - 2f),
                        strokeWidth = 3f,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                    )
                }
                Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = BksRed, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(order.pickupArea, color = BksTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                Text(order.dropArea, color = BksTheme.colors.textPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        Spacer(Modifier.height(14.dp))
        BksPrimaryButton(text = ctaLabel, onClick = onClick, height = 46.dp)
    }
}

@Composable
private fun EmptyOrdersState(title: String, subtitle: String) {
    BksCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(vertical = 36.dp, horizontal = 24.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(BksYellowSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Inbox, contentDescription = null, tint = BksYellow, modifier = Modifier.size(30.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(title, color = BksTheme.colors.textPrimary, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(subtitle, color = BksTheme.colors.textSecondary, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
    }
}
