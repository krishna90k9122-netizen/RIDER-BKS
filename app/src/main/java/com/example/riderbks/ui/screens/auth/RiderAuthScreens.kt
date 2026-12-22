package com.example.riderbks.ui.screens.auth

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.TwoWheeler
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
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
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var otp by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BksTopBar(title = "Rider Email Verification", onBack = onBack)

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
                text = "Verify your email address with a 4-digit OTP",
                color = BksTheme.colors.textSecondary,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(28.dp))

            BksCard(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Email Address",
                    color = BksTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it.trim() },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("name@gmail.com") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Email, contentDescription = null, tint = BksYellow)
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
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
                        text = "Enter 4-Digit Email OTP",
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
                    text = if (otpSent) "Verify Email OTP" else "Send Email OTP",
                    enabled = !isLoading,
                    onClick = {
                        if (otpSent) onVerifyOtp(otp) else onSendOtp(email)
                    }
                )
            }
        }
    }
}

@Composable
fun RiderKycFormScreen(
    initialEmail: String = "",
    isLoading: Boolean,
    onUploadDocument: (docType: String, base64: String, onDone: (Boolean) -> Unit) -> Unit = { _, _, cb -> cb(false) },
    onSubmit: (
        name: String,
        phone: String,
        email: String,
        serviceType: ServiceType,
        plate: String,
        model: String,
        dl: String,
        rc: String,
        aadhaar4: String,
        bankAccount: String,
        bankIfsc: String
    ) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf(initialEmail) }
    var serviceType by remember { mutableStateOf(ServiceType.BIKE_DELIVERY) }
    var plate by remember { mutableStateOf("") }
    var model by remember { mutableStateOf("") }
    var dl by remember { mutableStateOf("") }
    var rc by remember { mutableStateOf("") }
    var aadhaar4 by remember { mutableStateOf("") }
    var bankAccount by remember { mutableStateOf("") }
    var bankIfsc by remember { mutableStateOf("") }

    var dlUploaded by remember { mutableStateOf(false) }
    var rcUploaded by remember { mutableStateOf(false) }
    var aadhaarUploaded by remember { mutableStateOf(false) }
    var selfieUploaded by remember { mutableStateOf(false) }
    var uploadingDoc by remember { mutableStateOf<String?>(null) }
    var pendingDocType by remember { mutableStateOf<String?>(null) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        val docType = pendingDocType ?: return@rememberLauncherForActivityResult
        if (uri == null) return@rememberLauncherForActivityResult
        uploadingDoc = docType
        scope.launch {
            val encoded = withContext(Dispatchers.IO) {
                compressImageUriToBase64(context, uri)
            }
            if (encoded == null) {
                uploadingDoc = null
                return@launch
            }
            onUploadDocument(docType, encoded) { ok ->
                uploadingDoc = null
                if (ok) {
                    when (docType) {
                        "dl" -> dlUploaded = true
                        "rc" -> rcUploaded = true
                        "aadhaar" -> aadhaarUploaded = true
                        "selfie" -> selfieUploaded = true
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BksTheme.colors.background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        BksTopBar(title = "Rider Registration", onBack = onBack)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Fill your personal, vehicle, document & bank details to register as a BKS Delivery Partner.",
                color = BksTheme.colors.textSecondary,
                fontSize = 13.sp
            )

            // 1. Personal Details
            BksCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.Person, "Personal Details")
                Spacer(Modifier.height(12.dp))
                BksTextField(label = "Full Name", value = name, onValueChange = { name = it })
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "Mobile Number (10 digits)",
                    value = phone,
                    onValueChange = { if (it.length <= 10) phone = it.filter(Char::isDigit) },
                    keyboardType = KeyboardType.Phone
                )
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "Email Address (Optional)",
                    value = email,
                    onValueChange = { email = it },
                    keyboardType = KeyboardType.Email
                )
            }

            // 2. Vehicle Details
            BksCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.TwoWheeler, "Vehicle Details")
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    ServiceType.entries.forEach { type ->
                        val selected = serviceType == type
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (selected) BksYellowSoft else BksTheme.colors.background)
                                .clickable { serviceType = type }
                                .padding(vertical = 12.dp, horizontal = 10.dp),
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
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "Vehicle Number (e.g. JH05 DQ 4821)",
                    value = plate,
                    onValueChange = { plate = it.uppercase() }
                )
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "Vehicle Model (e.g. Hero Splendor)",
                    value = model,
                    onValueChange = { model = it }
                )
            }

            // 3. Documents / KYC
            BksCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.Description, "Documents (KYC)")
                Spacer(Modifier.height(12.dp))
                BksTextField(
                    label = "Driving License (DL) Number",
                    value = dl,
                    onValueChange = { dl = it.uppercase() }
                )
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "RC Number",
                    value = rc,
                    onValueChange = { rc = it.uppercase() }
                )
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "Aadhaar Last 4 Digits",
                    value = aadhaar4,
                    onValueChange = { if (it.length <= 4) aadhaar4 = it.filter(Char::isDigit) },
                    keyboardType = KeyboardType.Number
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "Upload Document Photos",
                    color = BksTheme.colors.textSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DocUploadChip(
                        label = "DL Front",
                        uploaded = dlUploaded,
                        uploading = uploadingDoc == "dl",
                        onClick = {
                            pendingDocType = "dl"
                            imagePicker.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DocUploadChip(
                        label = "RC Book",
                        uploaded = rcUploaded,
                        uploading = uploadingDoc == "rc",
                        onClick = {
                            pendingDocType = "rc"
                            imagePicker.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    DocUploadChip(
                        label = "Aadhaar Card",
                        uploaded = aadhaarUploaded,
                        uploading = uploadingDoc == "aadhaar",
                        onClick = {
                            pendingDocType = "aadhaar"
                            imagePicker.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    )
                    DocUploadChip(
                        label = "Rider Selfie",
                        uploaded = selfieUploaded,
                        uploading = uploadingDoc == "selfie",
                        onClick = {
                            pendingDocType = "selfie"
                            imagePicker.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. Bank Details
            BksCard(modifier = Modifier.fillMaxWidth()) {
                SectionHeader(Icons.Rounded.AccountBalance, "Bank Details (For Payouts)")
                Spacer(Modifier.height(12.dp))
                BksTextField(
                    label = "Bank Account Number (Optional)",
                    value = bankAccount,
                    onValueChange = { bankAccount = it.filter(Char::isDigit) },
                    keyboardType = KeyboardType.Number
                )
                Spacer(Modifier.height(10.dp))
                BksTextField(
                    label = "IFSC Code (Optional)",
                    value = bankIfsc,
                    onValueChange = { bankIfsc = it.uppercase() }
                )
            }

            Spacer(Modifier.height(4.dp))
            BksPrimaryButton(
                text = "Submit Registration",
                enabled = !isLoading,
                onClick = {
                    onSubmit(
                        name,
                        phone,
                        email,
                        serviceType,
                        plate,
                        model,
                        dl,
                        rc,
                        aadhaar4,
                        bankAccount,
                        bankIfsc
                    )
                }
            )
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SectionHeader(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = BksYellow, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            color = BksTheme.colors.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun DocUploadChip(
    label: String,
    uploaded: Boolean,
    uploading: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (uploaded) BksGreen.copy(alpha = 0.16f) else BksTheme.colors.background)
            .clickable(enabled = !uploading, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (uploading) {
            CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = BksYellow,
                strokeWidth = 2.dp
            )
        } else {
            Icon(
                imageVector = if (uploaded) Icons.Rounded.CheckCircle else Icons.Rounded.UploadFile,
                contentDescription = null,
                tint = if (uploaded) BksGreen else BksYellow,
                modifier = Modifier.size(16.dp)
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(
            text = when {
                uploading -> "Uploading..."
                uploaded -> "$label ✓"
                else -> label
            },
            color = if (uploaded) BksGreen else BksTheme.colors.textPrimary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun compressImageUriToBase64(context: android.content.Context, uri: Uri): String? {
    return runCatching {
        val input = context.contentResolver.openInputStream(uri) ?: return null
        val original = input.use { BitmapFactory.decodeStream(it) } ?: return null
        val maxSide = 800f
        val scale = minOf(maxSide / original.width, maxSide / original.height, 1f)
        val targetW = (original.width * scale).toInt().coerceAtLeast(1)
        val targetH = (original.height * scale).toInt().coerceAtLeast(1)
        val scaled = if (scale < 1f) {
            Bitmap.createScaledBitmap(original, targetW, targetH, true)
        } else {
            original
        }
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, 72, out)
        Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
    }.getOrNull()
}

@Composable
fun RiderKycPendingScreen(
    riderName: String,
    isLoading: Boolean,
    onCheckStatus: () -> Unit,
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
            text = "Check Verification Status",
            enabled = !isLoading,
            onClick = onCheckStatus,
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
