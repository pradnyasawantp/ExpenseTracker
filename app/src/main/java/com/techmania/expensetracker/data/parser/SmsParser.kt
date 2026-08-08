package com.techmania.expensetracker.data.parser

import com.techmania.expensetracker.data.local.TransactionType
import java.util.regex.Pattern

/**
 * Result of parsing a single SMS. Null fields mean "couldn't confidently extract" -
 * the caller decides whether to still save it as an uncategorized transaction.
 */
data class ParsedSms(
    val amount: Double,
    val type: TransactionType,
    val merchant: String?,
    val bankName: String?
)

object SmsParser {

    // Amount pattern shared across most Indian bank SMS formats: "Rs.500", "INR 500.00", "Rs 1,234.50"
    private val AMOUNT_REGEX = Pattern.compile(
        "(?:Rs\\.?|INR)\\s?([0-9,]+(?:\\.[0-9]{1,2})?)",
        Pattern.CASE_INSENSITIVE
    )

    private val DEBIT_KEYWORDS = listOf("debited", "spent", "paid", "withdrawn", "purchase of")
    private val CREDIT_KEYWORDS = listOf("credited", "received", "deposited")

    // merchant usually appears after "to", "at", or "on" in bank SMS
    private val MERCHANT_REGEX = Pattern.compile(
        "(?:to|at|on)\\s+([A-Za-z0-9@_.\\- ]{3,30})(?:\\s+on|\\s+dated|\\.|,|$)",
        Pattern.CASE_INSENSITIVE
    )

    // Map of known sender IDs / keywords -> friendly bank name.
    // Extend this list as you test against real SMS from more banks.
    private val BANK_SENDERS = mapOf(
        "HDFCBK" to "HDFC Bank",
        "SBIINB" to "SBI",
        "ICICIB" to "ICICI Bank",
        "AXISBK" to "Axis Bank",
        "KOTAKB" to "Kotak Bank",
        "PAYTM" to "Paytm",
        "YESBNK" to "Yes Bank"
    )

    /**
     * Returns null if the message doesn't look like a bank transaction SMS at all
     * (e.g. OTP messages, promotional SMS).
     */
    fun parse(sender: String, body: String): ParsedSms? {
        val lowerBody = body.lowercase()

        // Skip OTP / promotional messages early
        if (lowerBody.contains("otp") || lowerBody.contains("do not share")) return null

        val amountMatcher = AMOUNT_REGEX.matcher(body)
        if (!amountMatcher.find()) return null
        val amount = amountMatcher.group(1)?.replace(",", "")?.toDoubleOrNull() ?: return null

        val type = when {
            DEBIT_KEYWORDS.any { lowerBody.contains(it) } -> TransactionType.DEBIT
            CREDIT_KEYWORDS.any { lowerBody.contains(it) } -> TransactionType.CREDIT
            else -> return null // Not a recognizable transaction pattern
        }

        val merchant = MERCHANT_REGEX.matcher(body).let {
            if (it.find()) it.group(1)?.trim() else null
        }

        val bankName = BANK_SENDERS.entries.firstOrNull {
            sender.contains(it.key, ignoreCase = true)
        }?.value ?: sender

        return ParsedSms(amount = amount, type = type, merchant = merchant, bankName = bankName)
    }
}
