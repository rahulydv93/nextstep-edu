package com.example.ui.screens

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.StudentEnquiryEntity
import com.example.data.UpiConfigStore
import com.example.data.UpiIntentResult
import com.example.data.buildUpiPaymentUri
import com.example.data.generateTxnRef
import com.example.data.parseUpiResponse
import com.example.firebase.SUPPORT_EMAIL
import com.example.ui.components.DemoNoticeBanner
import com.example.ui.components.PillBadge
import com.example.ui.components.SubScreenTopBar
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberHighlight
import com.example.ui.theme.BrandBlue
import com.example.ui.theme.BrandNavy
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldSuccess
import java.util.Locale

private data class CounsellingPlan(
    val id: String,
    val title: String,
    val subtitle: String,
    val amountInr: Double?,
)

private val counsellingPlans = listOf(
    CounsellingPlan(
        id = "class10",
        title = "Class 10 Stream Session",
        subtitle = "30-min call + personalized PCM/PCB/Commerce/Arts roadmap",
        amountInr = 299.0,
    ),
    CounsellingPlan(
        id = "shortlist",
        title = "College Shortlist & ROI Review",
        subtitle = "45-min call + Dream, Target & Safe college list",
        amountInr = 499.0,
    ),
    CounsellingPlan(
        id = "family",
        title = "Parent & Family Counselling",
        subtitle = "60-min complete admission, exam & scholarship plan",
        amountInr = 799.0,
    ),
    CounsellingPlan(
        id = "custom",
        title = "Custom Amount",
        subtitle = "Enter any fee amount from ₹1 to ₹1,00,000",
        amountInr = null,
    ),
)

@Composable
fun UpiPaymentScreen(
    defaultName: String,
    defaultEmail: String,
    isAdmin: Boolean,
    onSubmitBooking: (StudentEnquiryEntity) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val configStore = remember(context) { UpiConfigStore(context) }

    var payeeConfig by remember { mutableStateOf(configStore.load()) }
    var showConfigDialog by remember { mutableStateOf(false) }

    var selectedPlanId by remember { mutableStateOf("class10") }
    var customAmountText by remember { mutableStateOf("199") }
    var payerName by remember { mutableStateOf(defaultName) }
    var payerEmail by remember { mutableStateOf(defaultEmail) }
    var paymentNote by remember { mutableStateOf("1-on-1 Counselling Booking") }
    var activeTxnRef by remember { mutableStateOf(generateTxnRef()) }

    var paymentResult by remember { mutableStateOf<UpiIntentResult?>(null) }
    var launchError by remember { mutableStateOf<String?>(null) }
    var manualUtr by remember { mutableStateOf("") }
    var bookingSubmitted by remember { mutableStateOf(false) }

    val selectedPlan = counsellingPlans.firstOrNull { it.id == selectedPlanId } ?: counsellingPlans.first()
    val effectiveAmount = selectedPlan.amountInr ?: (customAmountText.trim().toDoubleOrNull() ?: 0.0)
    val formattedAmount = String.format(Locale.US, "%.2f", effectiveAmount.coerceAtLeast(0.0))

    val upiLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val rawResponse = result.data?.getStringExtra("response")
            ?: result.data?.getStringExtra("Status")
        val parsed = parseUpiResponse(
            rawResponse = rawResponse,
            fallbackTxnRef = activeTxnRef,
            isCancelled = result.resultCode == Activity.RESULT_CANCELED,
        )
        paymentResult = parsed
        if (parsed.txnId.isNotBlank() && manualUtr.isBlank()) {
            manualUtr = parsed.txnId
        }
        bookingSubmitted = false
    }

    fun copyToClipboard(label: String, text: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
        onShowMessage("$label copied to clipboard.")
    }

    fun launchUpiPayment() {
        launchError = null
        paymentResult = null
        val newRef = generateTxnRef()
        activeTxnRef = newRef
        bookingSubmitted = false

        val note = "${selectedPlan.title} - ${paymentNote.trim()}".take(80)
        val uriResult = buildUpiPaymentUri(
            payeeUpiId = payeeConfig.upiId,
            payeeName = payeeConfig.payeeName,
            amountInr = effectiveAmount,
            txnRef = newRef,
            note = note,
        )
        if (uriResult.isFailure) {
            launchError = uriResult.exceptionOrNull()?.localizedMessage ?: "Invalid payment details."
            return
        }

        val upiUri = uriResult.getOrThrow()
        val intent = Intent(Intent.ACTION_VIEW, upiUri)
        val chooser = Intent.createChooser(intent, "Pay with UPI app")
        try {
            if (intent.resolveActivity(context.packageManager) != null) {
                upiLauncher.launch(chooser)
            } else {
                launchError = "No UPI app (GPay, PhonePe, Paytm, BHIM) was detected on this device. Copy the UPI ID below or try on a phone with a UPI app installed."
            }
        } catch (_: ActivityNotFoundException) {
            launchError = "No UPI app found to handle this payment link."
        } catch (e: Exception) {
            launchError = e.localizedMessage ?: "Unable to open UPI app."
        }
    }

    fun emailConfirmation() {
        val subject = "NextStepEdu UPI Booking Confirmation ($activeTxnRef)"
        val body = buildString {
            appendLine("Hello NextStepEdu Team,")
            appendLine()
            appendLine("Plan: ${selectedPlan.title}")
            appendLine("Amount: ₹$formattedAmount")
            appendLine("Name: ${payerName.trim()}")
            appendLine("Email: ${payerEmail.trim()}")
            appendLine("Reference ID: $activeTxnRef")
            appendLine("UTR / Transaction ID: ${manualUtr.trim().ifBlank { "Pending" }}")
            appendLine("App-reported Status: ${paymentResult?.status ?: "Manual Transfer"}")
            appendLine()
            appendLine("Please verify this payment and share available counselling slots.")
        }
        val mailIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:$SUPPORT_EMAIL")
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        try {
            context.startActivity(mailIntent)
        } catch (_: ActivityNotFoundException) {
            onShowMessage("No email app found. Please email $SUPPORT_EMAIL.")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        SubScreenTopBar(
            title = "Pay via UPI",
            subtitle = "1-on-1 counselling & guidance booking",
            onBack = onBack,
            trailing = {
                PillBadge(
                    text = "UPI",
                    containerColor = EmeraldContainer,
                    contentColor = EmeraldSuccess,
                    modifier = Modifier.padding(end = 12.dp),
                )
            },
        )

        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            LazyColumn(
                modifier = Modifier.fillMaxSize().widthIn(max = 840.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // Hero Banner
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = BrandNavy,
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.AccountBalanceWallet,
                                    contentDescription = "UPI Payment",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Direct UPI Payment",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                                Text(
                                    text = "Opens GPay, PhonePe, Paytm, or BHIM directly. Never stores card or bank PIN details.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                )
                            }
                        }
                    }
                }

                // Payee UPI Configuration Status Card
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = if (payeeConfig.isConfigured) MaterialTheme.colorScheme.surface else AmberContainer,
                        border = BorderStroke(
                            1.dp,
                            if (payeeConfig.isConfigured) MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)
                            else AmberHighlight.copy(alpha = 0.5f),
                        ),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (payeeConfig.isConfigured) "Paying To" else "Setup Required: Payee UPI ID",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (payeeConfig.isConfigured) MaterialTheme.colorScheme.onSurfaceVariant else AmberHighlight,
                                    )
                                    Text(
                                        text = if (payeeConfig.isConfigured) payeeConfig.payeeName else "No UPI ID configured yet",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    if (payeeConfig.isConfigured) {
                                        Text(
                                            text = payeeConfig.upiId,
                                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = BrandBlue,
                                        )
                                    } else {
                                        Text(
                                            text = "Enter your real merchant/counselling UPI ID before accepting payments. Never use an unverified ID.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                Row {
                                    if (payeeConfig.isConfigured) {
                                        IconButton(onClick = { copyToClipboard("UPI ID", payeeConfig.upiId) }) {
                                            Icon(Icons.Rounded.ContentCopy, "Copy UPI ID", tint = BrandBlue)
                                        }
                                    }
                                    if (isAdmin || !payeeConfig.isConfigured) {
                                        IconButton(
                                            onClick = { showConfigDialog = true },
                                            modifier = Modifier.testTag("upi_configure_button"),
                                        ) {
                                            Icon(Icons.Rounded.Edit, "Configure UPI ID", tint = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                            if (!payeeConfig.isConfigured) {
                                OutlinedButton(
                                    onClick = { showConfigDialog = true },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Rounded.Edit, null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Set Payee UPI ID")
                                }
                            }
                        }
                    }
                }

                // Plans Selection
                item {
                    Text("Choose a Counselling Session", style = MaterialTheme.typography.titleLarge)
                }
                items(counsellingPlans, key = { it.id }) { plan ->
                    val selected = selectedPlanId == plan.id
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { selectedPlanId = plan.id }
                            .testTag("upi_plan_${plan.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) BrandBlue else MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(plan.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    plan.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            PillBadge(
                                text = plan.amountInr?.let { "₹${it.toInt()}" } ?: "Custom",
                                containerColor = if (selected) BrandBlue else EmeraldContainer,
                                contentColor = if (selected) Color.White else EmeraldSuccess,
                            )
                        }
                    }
                }

                if (selectedPlan.amountInr == null) {
                    item {
                        OutlinedTextField(
                            value = customAmountText,
                            onValueChange = { customAmountText = it },
                            label = { Text("Amount in INR (₹1 – ₹1,00,000)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("upi_custom_amount_input"),
                        )
                    }
                }

                // Booking Details
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Booking Details", style = MaterialTheme.typography.titleMedium)
                            OutlinedTextField(
                                value = payerName,
                                onValueChange = { payerName = it },
                                label = { Text("Student / Parent Name *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("upi_payer_name_input"),
                            )
                            OutlinedTextField(
                                value = payerEmail,
                                onValueChange = { payerEmail = it },
                                label = { Text("Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth().testTag("upi_payer_email_input"),
                            )
                            OutlinedTextField(
                                value = paymentNote,
                                onValueChange = { paymentNote = it },
                                label = { Text("Payment Note") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }

                // Launch Error Banner
                if (launchError != null) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Icon(Icons.Rounded.ErrorOutline, "Error", tint = MaterialTheme.colorScheme.error)
                                Text(
                                    text = launchError ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }
                }

                // Primary Pay CTA
                item {
                    Button(
                        onClick = { launchUpiPayment() },
                        enabled = payeeConfig.isConfigured &&
                            effectiveAmount >= 1.0 &&
                            effectiveAmount <= 100_000.0 &&
                            payerName.isNotBlank() &&
                            payerEmail.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = BrandBlue, contentColor = Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("upi_pay_button"),
                    ) {
                        Icon(Icons.Rounded.Lock, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (effectiveAmount >= 1.0) "Pay ₹$formattedAmount via UPI App" else "Enter Valid Amount",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                    }
                }

                // Status / Result Card (honest client-reported status)
                if (paymentResult != null) {
                    val res = paymentResult!!
                    item {
                        val (bg, fg, icon) = when (res.status) {
                            "SUCCESS" -> Triple(EmeraldContainer, EmeraldSuccess, Icons.Rounded.CheckCircle)
                            "SUBMITTED" -> Triple(AmberContainer, AmberHighlight, Icons.Rounded.HourglassTop)
                            else -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.error, Icons.Rounded.ErrorOutline)
                        }
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = bg,
                            border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(icon, null, tint = fg)
                                    Text(
                                        text = when (res.status) {
                                            "SUCCESS" -> "App Reported Success (Unverified)"
                                            "SUBMITTED" -> "Payment Pending Confirmation"
                                            "CANCELLED" -> "Payment Cancelled"
                                            "FAILURE" -> "Payment Failed"
                                            else -> "Check Your UPI App"
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = fg,
                                    )
                                }
                                Text(res.rawMessage, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "Ref: ${res.txnRef}" +
                                        (if (res.txnId.isNotBlank()) " · Txn: ${res.txnId}" else "") +
                                        (if (res.approvalRefNo.isNotBlank()) " · Approval: ${res.approvalRefNo}" else ""),
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                )
                            }
                        }
                    }
                }

                // Manual UTR Submission & Email Receipt
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("Confirm Your Payment Reference", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Already paid using a UPI app or QR? Enter your 12-digit UTR / transaction ID to log your booking for manual verification.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedTextField(
                                value = manualUtr,
                                onValueChange = { manualUtr = it },
                                label = { Text("UTR / Transaction Reference ID") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth().testTag("upi_utr_input"),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Button(
                                    onClick = {
                                        onSubmitBooking(
                                            StudentEnquiryEntity(
                                                enquiryType = "Student",
                                                fullName = payerName.trim(),
                                                email = payerEmail.trim(),
                                                phone = "",
                                                currentClassOrStream = "UPI Booking",
                                                targetGoal = "${selectedPlan.title} - ₹$formattedAmount",
                                                message = "UPI Payment Ref: $activeTxnRef | UTR: ${manualUtr.trim()} | App status (unverified): ${paymentResult?.status ?: "MANUAL_ENTRY"} | Payee: ${payeeConfig.upiId}",
                                            )
                                        )
                                        bookingSubmitted = true
                                    },
                                    enabled = manualUtr.trim().length >= 6 &&
                                        payerName.isNotBlank() &&
                                        payerEmail.isNotBlank() &&
                                        !bookingSubmitted,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp).testTag("upi_confirm_booking_button"),
                                ) {
                                    Icon(Icons.Rounded.Send, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(if (bookingSubmitted) "Saved" else "Log Booking")
                                }
                                OutlinedButton(
                                    onClick = { emailConfirmation() },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                ) {
                                    Icon(Icons.Rounded.Email, null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Email Proof")
                                }
                            }
                        }
                    }
                }

                // Transparency Notice
                item {
                    DemoNoticeBanner(
                        text = "Security Note: Payments open your installed UPI app directly via the standard upi://pay link. Because no backend payment gateway webhook is connected, app return statuses are unverified until checked against the bank statement/UTR by $SUPPORT_EMAIL.",
                        isWarning = true,
                    )
                }
            }
        }
    }

    if (showConfigDialog) {
        var editId by remember(payeeConfig) { mutableStateOf(payeeConfig.upiId) }
        var editName by remember(payeeConfig) { mutableStateOf(payeeConfig.payeeName) }
        var configError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            title = { Text("Configure Payee UPI ID") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        "Enter the verified UPI ID (VPA) that should receive counselling payments. Saved locally on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedTextField(
                        value = editId,
                        onValueChange = { editId = it; configError = null },
                        label = { Text("UPI ID (e.g. name@bank) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("upi_config_id_input"),
                    )
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Payee Display Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (configError != null) {
                        Text(
                            text = configError ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val saved = configStore.save(editId, editName)
                        if (saved.isSuccess) {
                            payeeConfig = saved.getOrThrow()
                            showConfigDialog = false
                            onShowMessage("UPI ID saved successfully.")
                        } else {
                            configError = saved.exceptionOrNull()?.localizedMessage
                        }
                    },
                    modifier = Modifier.testTag("upi_config_save_button"),
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showConfigDialog = false }) { Text("Cancel") }
            },
        )
    }
}
