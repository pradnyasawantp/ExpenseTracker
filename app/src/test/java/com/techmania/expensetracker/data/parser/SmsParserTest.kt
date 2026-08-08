package com.techmania.expensetracker.data.parser

import com.techmania.expensetracker.data.local.TransactionType
import org.junit.Assert.*
import org.junit.Test

class SmsParserTest {

    @Test
    fun `parses standard HDFC debit SMS`() {
        val sms = "Rs.500.00 debited from A/c XX1234 on 15-Jul-26 to SWIGGY. Avl bal Rs.10,500.00"
        val result = SmsParser.parse("HDFCBK", sms)

        assertNotNull(result)
        assertEquals(500.00, result!!.amount, 0.01)
        assertEquals(TransactionType.DEBIT, result.type)
        assertEquals("HDFC Bank", result.bankName)
    }

    @Test
    fun `parses credit SMS`() {
        val sms = "INR 2500 credited to your account XX5678 on 20-Jul-26 from RAHUL SHARMA"
        val result = SmsParser.parse("SBIINB", sms)

        assertNotNull(result)
        assertEquals(2500.0, result!!.amount, 0.01)
        assertEquals(TransactionType.CREDIT, result.type)
    }

    @Test
    fun `ignores OTP messages`() {
        val sms = "123456 is your OTP for transaction of Rs.500. Do not share with anyone."
        val result = SmsParser.parse("HDFCBK", sms)

        assertNull(result)
    }

    @Test
    fun `ignores promotional messages without transaction keywords`() {
        val sms = "Get Rs.500 cashback on your next purchase! Limited time offer."
        val result = SmsParser.parse("HDFCPR", sms)

        assertNull(result)
    }

    @Test
    fun `handles comma-formatted amounts`() {
        val sms = "Rs.1,25,000.00 debited from A/c XX1234 to LANDLORD RENT on 01-Jul-26"
        val result = SmsParser.parse("ICICIB", sms)

        assertNotNull(result)
        assertEquals(125000.00, result!!.amount, 0.01)
    }

    @Test
    fun `categorizer maps known merchants correctly`() {
        assertEquals("Food", Categorizer.categorize("SWIGGY"))
        assertEquals("Transport", Categorizer.categorize("UBER TRIP"))
        assertEquals(Categorizer.UNCATEGORIZED, Categorizer.categorize("RANDOM SHOP XYZ"))
        assertEquals(Categorizer.UNCATEGORIZED, Categorizer.categorize(null))
    }
}
