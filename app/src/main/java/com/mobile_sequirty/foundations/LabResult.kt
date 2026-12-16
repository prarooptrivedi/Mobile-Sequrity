package com.mobile_sequirty.foundations

/**
 * One line of output on the lab screen.
 *
 * @param title   what we checked
 * @param result  what we found
 * @param meaning what it teaches you
 */
data class LabResult(
    val title: String,
    val result: String,
    val meaning: String,
)
