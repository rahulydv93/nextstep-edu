package com.example.data

import android.content.Context
import android.net.Uri
import java.util.Locale
import java.util.UUID

private const val PREFS_NAME = "nextstepedu_upi_config"
private const val KEY_UPI_ID = "payee_upi_id"
private const val KEY_PAYEE_NAME = "payee_name"
private const val DEFAULT_PAYEE_NAME = "NextStepEdu Counselling"

val UPI_ID_REGEX = Regex("^[a-zA-Z0-9._-]{2,256}@[a-zA-Z]{2,64}$")

data class UpiPayeeConfig(
    val upiId: String,
    val payeeName: String,
) {
    val isConfigured: Boolean
        get() = UPI_ID_REGEX.matches(upiId.trim())
}

data class UpiIntentResult(
    val status: String, // "SUCCESS", "SUBMITTED", "FAILURE", "CANCELLED", "UNKNOWN"
    val txnId: String,
    val approvalRefNo: String,
    val txnRef: String,
    val rawMessage: String,
)

class UpiConfigStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun load(): UpiPayeeConfig = UpiPayeeConfig(
        upiId = prefs.getString(KEY_UPI_ID, "").orEmpty().trim(),
        payeeName = prefs.getString(KEY_PAYEE_NAME, DEFAULT_PAYEE_NAME).orEmpty().trim()
            .ifBlank { DEFAULT_PAYEE_NAME },
    )

    fun save(upiId: String, payeeName: String): Result<UpiPayeeConfig> {
        val cleanId = upiId.trim()
        val cleanName = payeeName.trim().ifBlank { DEFAULT_PAYEE_NAME }.take(60)
        if (!UPI_ID_REGEX.matches(cleanId)) {
            return Result.failure(IllegalArgumentException("Enter a valid UPI ID (example: name@bank)."))
        }
        prefs.edit()
            .putString(KEY_UPI_ID, cleanId)
            .putString(KEY_PAYEE_NAME, cleanName)
            .apply()
        return Result.success(UpiPayeeConfig(upiId = cleanId, payeeName = cleanName))
    }
}

fun generateTxnRef(): String {
    val suffix = UUID.randomUUID().toString().replace("-", "").take(10).uppercase(Locale.US)
    return "NSE$suffix"
}

fun buildUpiPaymentUri(
    payeeUpiId: String,
    payeeName: String,
    amountInr: Double,
    txnRef: String,
    note: String,
): Result<Uri> {
    val cleanId = payeeUpiId.trim()
    if (!UPI_ID_REGEX.matches(cleanId)) {
        return Result.failure(IllegalArgumentException("Payee UPI ID is missing or invalid."))
    }
    if (amountInr <= 0.0 || amountInr > 100_000.0 || amountInr.isNaN() || amountInr.isInfinite()) {
        return Result.failure(IllegalArgumentException("Enter an amount between ₹1 and ₹1,00,000."))
    }
    val formattedAmount = String.format(Locale.US, "%.2f", amountInr)
    val safeName = payeeName.trim().ifBlank { DEFAULT_PAYEE_NAME }.take(60)
    val safeNote = note.trim().ifBlank { "NextStepEdu Counselling" }.take(80)
    val safeRef = txnRef.trim().take(35).ifBlank { generateTxnRef() }

    val uri = Uri.Builder()
        .scheme("upi")
        .authority("pay")
        .appendQueryParameter("pa", cleanId)
        .appendQueryParameter("pn", safeName)
        .appendQueryParameter("tr", safeRef)
        .appendQueryParameter("tn", safeNote)
        .appendQueryParameter("am", formattedAmount)
        .appendQueryParameter("cu", "INR")
        .build()

    return Result.success(uri)
}

fun parseUpiResponse(rawResponse: String?, fallbackTxnRef: String, isCancelled: Boolean): UpiIntentResult {
    if (isCancelled && rawResponse.isNullOrBlank()) {
        return UpiIntentResult(
            status = "CANCELLED",
            txnId = "",
            approvalRefNo = "",
            txnRef = fallbackTxnRef,
            rawMessage = "Payment cancelled before completion.",
        )
    }
    if (rawResponse.isNullOrBlank()) {
        return UpiIntentResult(
            status = "UNKNOWN",
            txnId = "",
            approvalRefNo = "",
            txnRef = fallbackTxnRef,
            rawMessage = "No response received from the UPI app. Check your UPI app history before retrying.",
        )
    }

    val params = mutableMapOf<String, String>()
    rawResponse.split("&").forEach { part ->
        val idx = part.indexOf('=')
        if (idx > 0) {
            val key = part.substring(0, idx).trim().lowercase(Locale.US)
            val value = part.substring(idx + 1).trim()
            params[key] = value
        }
    }

    val statusRaw = params["status"].orEmpty().uppercase(Locale.US)
    val normalizedStatus = when {
        statusRaw == "SUCCESS" -> "SUCCESS"
        statusRaw == "SUBMITTED" || statusRaw == "PENDING" -> "SUBMITTED"
        statusRaw == "FAILURE" || statusRaw == "FAILED" -> "FAILURE"
        else -> "UNKNOWN"
    }
    val txnId = params["txnid"].orEmpty()
    val approvalRef = params["approvalrefno"].orEmpty()
    val txnRef = params["txnref"].orEmpty().ifBlank { fallbackTxnRef }

    val message = when (normalizedStatus) {
        "SUCCESS" -> "UPI app reported success (not yet server-verified). Please save your UTR/screenshot and send booking confirmation."
        "SUBMITTED" -> "Payment submitted/pending. Check your UPI app before attempting again."
        "FAILURE" -> "The UPI app reported a failed payment. No retry was made automatically."
        else -> "Status could not be confirmed from the app response. Check your UPI app transaction history."
    }

    return UpiIntentResult(
        status = normalizedStatus,
        txnId = txnId,
        approvalRefNo = approvalRef,
        txnRef = txnRef,
        rawMessage = message,
    )
}
