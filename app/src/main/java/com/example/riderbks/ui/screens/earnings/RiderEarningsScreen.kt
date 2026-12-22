package com.example.riderbks.ui.screens.earnings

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CurrencyRupee
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.EarningsRange
import com.example.riderbks.data.RiderTransaction
import com.example.riderbks.data.RiderUiState
import com.example.riderbks.data.TransactionKind
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.theme.BksBlue
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksPurple
import com.example.riderbks.ui.theme.BksRed
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RiderEarningsScreen(
    state: RiderUiState,
    onSelectRange: (EarningsRange) -> Unit,
    onRequestPayout: (Int) -> Unit = {},
    onSettleCod: (Int) -> Unit = {},
    onRefresh: () -> Unit = {}
) {
    val snapshot = state.earnings
    var showPayoutDialog by remember { mutableStateOf(false) }
    var showSettleCodDialog by remember { mutableStateOf(false) }

    PullToRefreshBox(
        isRefreshing = state.isLoading,
        onRefresh = onRefresh,
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = BksTheme.colors.textPrimary,
                modifier = Modifier.size(26.dp)
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "Earnings",
                color = BksTheme.colors.textPrimary,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // Segmented Range Tabs (Today | This Week | This Month)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            EarningsRange.entries.forEach { range ->
                val selected = state.selectedEarningsRange == range
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (selected) BksYellow else BksTheme.colors.card)
                        .clickable { onSelectRange(range) }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = range.label,
                        color = if (selected) Color(0xFF0A0C0F) else BksTheme.colors.textSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Earnings Big Total + Mini Green Ascending Bar Chart inside Gradient Hero Card
        BksCard(
            modifier = Modifier.fillMaxWidth(),
            borderColor = BksGreen.copy(alpha = 0.3f),
            cornerRadius = 22.dp,
            contentPadding = PaddingValues(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "${state.selectedEarningsRange.label} Total",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "₹${snapshot.totalEarnings.toInt()}",
                            color = BksTheme.colors.textPrimary,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Black
                        )
                        Spacer(Modifier.width(10.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(bottom = 8.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(BksGreen.copy(alpha = 0.16f))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowUpward,
                                contentDescription = null,
                                tint = BksGreen,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "${snapshot.trendPercent}%",
                                color = BksGreen,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "Cash in hand: ₹${snapshot.cashInHand.toInt()}",
                        color = BksYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.Bottom,
                    modifier = Modifier.height(68.dp)
                ) {
                    snapshot.chartBars.forEachIndexed { idx, frac ->
                        Box(
                            modifier = Modifier
                                .width(11.dp)
                                .height((64.dp * frac.coerceIn(0.18f, 1f)))
                                .clip(RoundedCornerShape(topStart = 5.dp, topEnd = 5.dp))
                                .background(if (idx == snapshot.chartBars.lastIndex) BksGreen else BksGreen.copy(alpha = 0.55f))
                        )
                    }
                }
            }
        }

        // 2-Stat Row (Completed Orders | Avg. per Order)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BksCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                Text("Completed Orders", color = BksTheme.colors.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = BksGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = snapshot.completedOrders.toString(),
                        color = BksTheme.colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            BksCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                Text("Avg. per Order", color = BksTheme.colors.textSecondary, fontSize = 12.sp)
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(BksYellowSoft),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CurrencyRupee,
                            contentDescription = null,
                            tint = BksYellow,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "₹${snapshot.avgPerOrder.toInt()}",
                        color = BksTheme.colors.textPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Wallet Payout & COD Settlement Action Card
        BksCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Wallet Balance", color = BksTheme.colors.textSecondary, fontSize = 11.sp)
                    Text(
                        text = "₹${state.profile.walletBalance.toInt()}",
                        color = BksGreen,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Pending COD", color = BksTheme.colors.textSecondary, fontSize = 11.sp)
                    Text(
                        text = "₹${state.profile.cashInHand.toInt()}",
                        color = BksYellow,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showPayoutDialog = true },
                    enabled = !state.isLoading && state.profile.walletBalance >= 50.0,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BksYellow,
                        contentColor = Color(0xFF0A0C0F)
                    ),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text("Withdraw Payout", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showSettleCodDialog = true },
                    enabled = !state.isLoading && state.profile.cashInHand > 0.0,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(vertical = 10.dp)
                ) {
                    Text("Settle COD", color = BksTheme.colors.textPrimary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Recent Transactions Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Transactions",
                color = BksTheme.colors.textPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "See All >",
                color = BksYellow,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        // Transaction List
        if (snapshot.transactions.isEmpty()) {
            BksCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(22.dp)) {
                Text(
                    text = "No transactions for ${state.selectedEarningsRange.label.lowercase()} yet. Complete a delivery to see payouts here.",
                    color = BksTheme.colors.textSecondary,
                    fontSize = 13.sp
                )
            }
        } else Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            snapshot.transactions.forEach { tx ->
                TransactionRow(tx = tx)
            }
        }

        Spacer(Modifier.height(10.dp))
    }
    }

    if (showPayoutDialog) {
        var amountText by remember { mutableStateOf(state.profile.walletBalance.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showPayoutDialog = false },
            containerColor = BksTheme.colors.surface,
            title = { Text("Request Bank Payout", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Available balance: ₹${state.profile.walletBalance.toInt()} (min ₹50)",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it.filter(Char::isDigit) },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amt = amountText.toIntOrNull() ?: 0
                        onRequestPayout(amt)
                        showPayoutDialog = false
                    }
                ) {
                    Text("Request Withdraw", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPayoutDialog = false }) {
                    Text("Cancel", color = BksTheme.colors.textSecondary)
                }
            }
        )
    }

    if (showSettleCodDialog) {
        var codText by remember { mutableStateOf(state.profile.cashInHand.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { showSettleCodDialog = false },
            containerColor = BksTheme.colors.surface,
            title = { Text("Settle COD Cash", color = BksTheme.colors.textPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Pending cash in hand: ₹${state.profile.cashInHand.toInt()}",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 13.sp
                    )
                    OutlinedTextField(
                        value = codText,
                        onValueChange = { codText = it.filter(Char::isDigit) },
                        label = { Text("Amount to settle (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amt = codText.toIntOrNull() ?: 0
                        onSettleCod(amt)
                        showSettleCodDialog = false
                    }
                ) {
                    Text("Mark Settled", color = BksYellow, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showSettleCodDialog = false }) {
                    Text("Cancel", color = BksTheme.colors.textSecondary)
                }
            }
        )
    }
}

@Composable
private fun TransactionRow(tx: RiderTransaction) {
    val (icon, bgColor, tint) = when (tx.kind) {
        TransactionKind.BONUS -> Triple(Icons.Rounded.CheckCircle, BksGreen, Color.White)
        TransactionKind.ORDER_PAYMENT -> Triple(Icons.Rounded.ShoppingBag, BksBlue, Color.White)
        TransactionKind.INCENTIVE -> Triple(Icons.Rounded.Star, BksPurple, Color.White)
        TransactionKind.COD_COLLECTED -> Triple(Icons.Rounded.Payments, BksYellow, Color(0xFF0A0C0F))
        TransactionKind.COMMISSION -> Triple(Icons.Rounded.CurrencyRupee, BksRed, Color.White)
        TransactionKind.PAYOUT -> Triple(Icons.Rounded.AccountBalanceWallet, BksBlue, Color.White)
    }

    BksCard(
        modifier = Modifier.fillMaxWidth(),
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
                    .background(bgColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title,
                    color = BksTheme.colors.textPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = tx.subtitle,
                    color = BksTheme.colors.textSecondary,
                    fontSize = 12.sp
                )
            }
            Text(
                text = if (tx.isCredit) "+₹${tx.amount.toInt()}" else "-₹${tx.amount.toInt()}",
                color = if (tx.isCredit) BksGreen else BksRed,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
