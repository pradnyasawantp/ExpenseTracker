package com.techmania.expensetracker.data.parser

import com.techmania.expensetracker.data.local.CategoryRule

/**
 * Simple keyword-based categorizer. Default rules cover common Indian merchants;
 * users can add their own via CategoryRule which take priority.
 */
object Categorizer {

    const val UNCATEGORIZED = "Uncategorized"

    private val DEFAULT_RULES: Map<String, String> = mapOf(
        "swiggy" to "Food",
        "zomato" to "Food",
        "uber" to "Transport",
        "ola" to "Transport",
        "rapido" to "Transport",
        "amazon" to "Shopping",
        "flipkart" to "Shopping",
        "myntra" to "Shopping",
        "netflix" to "Entertainment",
        "spotify" to "Entertainment",
        "hotstar" to "Entertainment",
        "irctc" to "Travel",
        "makemytrip" to "Travel",
        "electricity" to "Utilities",
        "recharge" to "Utilities",
        "rent" to "Housing",
        "pharmacy" to "Health",
        "hospital" to "Health",
        "apollo" to "Health"
    )

    fun categorize(merchant: String?, userRules: List<CategoryRule> = emptyList()): String {
        if (merchant.isNullOrBlank()) return UNCATEGORIZED
        val lowerMerchant = merchant.lowercase()

        // User-defined rules take priority over defaults
        userRules.firstOrNull { lowerMerchant.contains(it.keyword.lowercase()) }
            ?.let { return it.category }

        DEFAULT_RULES.entries.firstOrNull { lowerMerchant.contains(it.key) }
            ?.let { return it.value }

        return UNCATEGORIZED
    }
}
