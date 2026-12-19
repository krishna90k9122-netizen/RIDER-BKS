package com.example.riderbks.ui.screens.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.riderbks.data.ServiceType
import com.example.riderbks.ui.components.BksCard
import com.example.riderbks.ui.components.BksOutlinedButton
import com.example.riderbks.ui.components.BksPrimaryButton
import com.example.riderbks.ui.components.BksTopBar
import com.example.riderbks.ui.components.BksWordmark
import com.example.riderbks.ui.theme.BksGreen
import com.example.riderbks.ui.theme.BksTheme
import com.example.riderbks.ui.theme.BksYellow
import com.example.riderbks.ui.theme.BksYellowSoft

@Composable
fun RiderAuthLoginScreen(
    otpSent: Boolean,
    isLoading: Boolean,
    bannerMessage: String?,
    onSendOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onContinueDemo: () -> Unit,
    onBack: () -> Unit
) {
    var phone by remember { mutableStateOf("9097543210") }
    var otp by remember { mutableStateOf("1234") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BksTopBar(title = "Rider Login", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            BksWordmark(bksFontSize = 36, riderFontSize = 34, horizontal = true)
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Sign in with your registered mobile number",
                color = BksTheme.colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            BksCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Mobile Number",
                    color = BksTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    prefix = { Text("+91 ", color = BksYellow, fontWeight = FontWeight.Bold) },
                    leadingIcon = {
                        Icon(Icons.Rounded.PhoneAndroid, contentDescription = null, tint = BksYellow)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BksYellow,
                        unfocusedBorderColor = BksTheme.colors.border,
                        focusedTextColor = BksTheme.colors.textPrimary,
                        unfocusedTextColor = BksTheme.colors.textPrimary
                    )
                )

                if (otpSent) {
                    Spacer(Modifier.height(18.dp))
                    Text(
                        text = "Enter 4-Digit OTP",
                        color = BksTheme.colors.textSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = otp,
                        onValueChange = { if (it.length <= 4) otp = it.filter(Char::isDigit) },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        placeholder = { Text("• • • •") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = BksYellow,
                            unfocusedBorderColor = BksTheme.colors.border,
                            focusedTextColor = BksTheme.colors.textPrimary,
                            unfocusedTextColor = BksTheme.colors.textPrimary
                        )
                    )
                }

                if (!bannerMessage.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = bannerMessage,
                        color = BksYellow,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(Modifier.height(20.dp))

                BksPrimaryButton(
                    text = if (otpSent) "Verify & Login" else "Send OTP",
                    enabled = !isLoading,
                    onClick = {
                        if (otpSent) onVerifyOtp(otp) else onSendOtp(phone)
                    }
                )
            }

            Spacer(Modifier.height(20.dp))

            BksOutlinedButton(
                text = "Explore Demo Rider Dashboard",
                onClick = onContinueDemo,
                borderColor = BksYellow.copy(alpha = 0.55f),
                textColor = BksYellow
            )

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Demo Mode pre-loads Krishna Gupta (BKS12345), live Jamshedpur offers & mock PIN 4829.",
                color = BksTheme.colors.textMuted,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun RiderKycFormScreen(
    isLoading: Boolean,
    onSubmit: (
        name: String,
        serviceType: ServiceType,
        plate: String,
        model: String,
        dl: String,
        rc: String,
        aadhaar4: String
    ) -> Unit,
    onBack: () -> Unit
) {
    var name by remember { mutableStateOf("Krishna Gupta") }
    var serviceType by remember { mutableStateOf(ServiceType.BIKE_DELIVERY) }
    var plate by remember { mutableStateOf("JH05 DQ 4821") }
    var model by remember { mutableStateOf("Hero Splendor Plus") }
    var dl by remember { mutableStateOf("JH05 2022 0014821") }
    var rc by remember { mutableStateOf("JH05RC998812") }
    var aadhaar4 by remember { mutableStateOf("4821") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BksTopBar(title = "Rider KYC & Vehicle", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Complete your vehicle & document details to get verified and start receiving orders.",
                color = BksTheme.colors.textSecondary,
                fontSize = 13.sp
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ServiceType.entries.forEach { type ->
                    val selected = serviceType == type
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) BksYellowSoft else BksTheme.colors.card)
                            .clickable { serviceType = type }
                            .padding(vertical = 14.dp, horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (type == ServiceType.BIKE_DELIVERY) Icons.Rounded.TwoWheeler else Icons.Rounded.DirectionsCar,
                                contentDescription = null,
                                tint = if (selected) BksYellow else BksTheme.colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (type == ServiceType.BIKE_DELIVERY) "Bike" else "Auto",
                                color = if (selected) BksYellow else BksTheme.colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            BksTextField(label = "Full Name", value = name, onValueChange = { name = it })
            BksTextField(label = "Vehicle Number (e.g. JH05 DQ 4821)", value = plate, onValueChange = { plate = it.uppercase() })
            BksTextField(label = "Vehicle Model", value = model, onValueChange = { model = it })
            BksTextField(label = "Driving License (DL) Number", value = dl, onValueChange = { dl = it.uppercase() })
            BksTextField(label = "RC Number", value = rc, onValueChange = { rc = it.uppercase() })
            BksTextField(
                label = "Aadhaar Last 4 Digits",
                value = aadhaar4,
                onValueChange = { if (it.length <= 4) aadhaar4 = it.filter(Char::isDigit) },
                keyboardType = KeyboardType.Number
            )

            Spacer(Modifier.height(6.dp))
            BksPrimaryButton(
                text = "Submit for Verification",
                enabled = !isLoading,
                onClick = { onSubmit(name, serviceType, plate, model, dl, rc, aadhaar4) }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
fun RiderKycPendingScreen(
    riderName: String,
    onDemoApprove: () -> Unit,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(CircleShape)
                .background(BksYellowSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.HourglassTop,
                contentDescription = null,
                tint = BksYellow,
                modifier = Modifier.size(48.dp)
            )
        }
        Spacer(Modifier.height(22.dp))
        Text(
            text = "Verification Pending",
            color = BksTheme.colors.textPrimary,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = "Thanks $riderName! Our BKS ops team is verifying your DL, RC & vehicle details. Go Online unlocks once approved.",
            color = BksTheme.colors.textSecondary,
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(28.dp))
        BksPrimaryButton(
            text = "Approve Demo Rider & Go Online",
            onClick = {
                onDemoApprove()
                onGoHome()
            },
            leadingIcon = Icons.Rounded.VerifiedUser,
            containerColor = BksGreen,
            contentColor = Color.White
        )
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onGoHome) {
            Text("Continue to Home Dashboard", color = BksYellow)
        }
    }
}

@Composable
private fun BksTextField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = BksYellow,
            unfocusedBorderColor = BksTheme.colors.border,
            focusedLabelColor = BksYellow,
            unfocusedLabelColor = BksTheme.colors.textSecondary,
            focusedTextColor = BksTheme.colors.textPrimary,
            unfocusedTextColor = BksTheme.colors.textPrimary
        )
    )
}
