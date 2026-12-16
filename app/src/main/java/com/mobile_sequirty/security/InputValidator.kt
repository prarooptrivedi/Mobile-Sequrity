package com.mobile_sequirty.security

import java.math.BigDecimal

/**
 * MASVS-CODE-4: validate all input before using it.
 *
 * ⚠️ Checking in the app gives the user quick feedback. The SERVER must check
 * everything again — an attacker can skip the app and call the API directly.
 */
object InputValidator {

    private val ACCOUNT_NUMBER = Regex("^[0-9]{9,18}$")         // Indian bank accounts: 9–18 digits
    private val IFSC = Regex("^[A-Z]{4}0[A-Z0-9]{6}$")          // e.g. SBIN0001234
    private val MAX_AMOUNT = BigDecimal("100000")               // demo limit: ₹1,00,000

    fun isValidAccountNumber(value: String): Boolean = ACCOUNT_NUMBER.matches(value)

    fun isValidIfsc(value: String): Boolean = IFSC.matches(value)

    /** Returns the amount if it is positive, at most 2 decimals and within the limit — else null. */
    fun parseAmount(value: String): BigDecimal? {
        val amount = value.trim().toBigDecimalOrNull() ?: return null
        if (amount <= BigDecimal.ZERO) return null                 // no zero or negative amounts
        if (amount.scale() > 2) return null                        // no ₹10.999
        if (amount > MAX_AMOUNT) return null
        return amount
    }
}
